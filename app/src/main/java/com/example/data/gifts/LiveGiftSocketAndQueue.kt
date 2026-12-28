package com.example.data.gifts

import com.example.ui.components.GiftAnimationFormat
import com.example.ui.components.LiveGiftOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class GiftSocketStatus(val labelAr: String) {
    LOCAL_MODE("بث محلي فوري"),
    CONNECTING("جارٍ الاتصال بالخادم..."),
    CONNECTED("متصل مباشرة WebSocket"),
    RTC_DATA_CHANNEL("متصل عبر RTC DataChannel"),
    RECONNECTING("إعادة الاتصال..."),
}

/**
 * Optional WebRTC / LiveKit / Agora DataChannel adapter so gift events can be broadcasted
 * over low-latency RTC data channels in addition to OkHttp WebSockets.
 */
interface GiftRtcDataChannelAdapter {
    val isReady: Boolean
    fun sendJson(payload: String): Boolean
}

/**
 * Real-time gift event broadcasted to the streamer and all viewers in the same live room
 * (with sender name, gift details, combo count ×1, ×5..., dynamic animation/audio URLs,
 * and server timestamp).
 */
data class LiveGiftEvent(
    val eventId: String,
    val roomId: String,
    val senderId: String,
    val senderName: String,
    val gift: LiveGiftOption,
    val comboCount: Int = 1,
    val timestampMs: Long = System.currentTimeMillis(),
)

/**
 * Real OkHttp WebSocket + RTC DataChannel client for instant room synchronization of live gifts.
 * Expects JSON messages:
 *  - Outgoing join: {"type":"join_room","roomId":"...","userId":"..."}
 *  - Outgoing gift: {"type":"send_gift","eventId":"...","roomId":"...","senderId":"...","senderName":"...","giftId":"armored_lion","price":200,"comboCount":1,"animationFormat":"CUTOUT_ALPHA","timestampMs":...}
 *  - Incoming broadcast: {"type":"gift_broadcast","eventId":"...","roomId":"...","senderId":"...","senderName":"...","giftId":"armored_lion","comboCount":3,"animationUrl":"https://.../lion.webm","audioUrl":"https://.../roar.mp3","durationMs":5200,"timestampMs":...}
 *  - Incoming wallet ack: {"type":"balance_updated","balance":1250}
 *
 * When no external WebSocket URL or RTC DataChannel is attached, operates cleanly in LOCAL_MODE
 * so gifts still flow through the full priority queue, right-to-left overlay, and synchronized SFX engine.
 */
class LiveGiftSocketClient(
    private val roomId: String,
    private val userId: String,
    private val serverUrl: String,
    private val giftLookup: (String) -> LiveGiftOption?,
    private val rtcAdapter: GiftRtcDataChannelAdapter? = null,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var closedManually = false
    private var reconnectJob: Job? = null

    private val _status = MutableStateFlow(
        when {
            rtcAdapter?.isReady == true -> GiftSocketStatus.RTC_DATA_CHANNEL
            serverUrl.startsWith("ws://") || serverUrl.startsWith("wss://") -> GiftSocketStatus.CONNECTING
            else -> GiftSocketStatus.LOCAL_MODE
        }
    )
    val status: StateFlow<GiftSocketStatus> = _status.asStateFlow()

    private val _incomingEvents = MutableSharedFlow<LiveGiftEvent>(extraBufferCapacity = 32)
    val incomingEvents: SharedFlow<LiveGiftEvent> = _incomingEvents.asSharedFlow()

    private val _serverBalanceUpdates = MutableSharedFlow<Long>(extraBufferCapacity = 8)
    val serverBalanceUpdates: SharedFlow<Long> = _serverBalanceUpdates.asSharedFlow()

    fun connect() {
        val url = serverUrl.trim()
        if (!url.startsWith("ws://") && !url.startsWith("wss://")) {
            _status.value = if (rtcAdapter?.isReady == true) {
                GiftSocketStatus.RTC_DATA_CHANNEL
            } else {
                GiftSocketStatus.LOCAL_MODE
            }
            return
        }
        closedManually = false
        _status.value = GiftSocketStatus.CONNECTING
        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(ws: WebSocket, response: Response) {
                    _status.value = GiftSocketStatus.CONNECTED
                    val join = JSONObject().apply {
                        put("type", "join_room")
                        put("roomId", roomId)
                        put("userId", userId)
                    }
                    ws.send(join.toString())
                }

                override fun onMessage(ws: WebSocket, text: String) {
                    handleIncomingPayload(text)
                }

                override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                    if (!closedManually) scheduleReconnect()
                }

                override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                    if (!closedManually) scheduleReconnect()
                }
            },
        )
    }

    /** Feed raw JSON frames received from an RTC DataChannel straight into the same room queue. */
    fun onRtcDataMessage(text: String) {
        if (rtcAdapter?.isReady == true && _status.value != GiftSocketStatus.CONNECTED) {
            _status.value = GiftSocketStatus.RTC_DATA_CHANNEL
        }
        handleIncomingPayload(text)
    }

    private fun handleIncomingPayload(text: String) {
        runCatching {
            val json = JSONObject(text)
            when (json.optString("type")) {
                "gift_broadcast", "gift_sent" -> {
                    val targetRoom = json.optString("roomId", roomId)
                    if (targetRoom == roomId) {
                        val giftId = json.optString("giftId")
                        val baseGift = giftLookup(giftId) ?: return
                        val overrideAnim = json.optString("animationUrl", "").trim()
                        val overrideAudio = json.optString("audioUrl", "").trim()
                        val overrideDuration = json.optLong("durationMs", baseGift.durationMs)
                            .coerceIn(1800L, 10_000L)
                        val resolvedGift = baseGift.copy(
                            animationUrl = overrideAnim.ifBlank { baseGift.animationUrl },
                            audioUrl = overrideAudio.ifBlank { baseGift.audioUrl },
                            durationMs = overrideDuration,
                        )
                        _incomingEvents.tryEmit(
                            LiveGiftEvent(
                                eventId = json.optString("eventId", "${giftId}_${System.currentTimeMillis()}"),
                                roomId = targetRoom,
                                senderId = json.optString("senderId", "viewer"),
                                senderName = json.optString("senderName", "مشاهد"),
                                gift = resolvedGift,
                                comboCount = json.optInt("comboCount", 1).coerceAtLeast(1),
                                timestampMs = json.optLong("timestampMs", System.currentTimeMillis()),
                            )
                        )
                    }
                }

                "balance_updated" -> {
                    if (json.has("balance")) {
                        _serverBalanceUpdates.tryEmit(json.optLong("balance", 0L).coerceAtLeast(0L))
                    }
                }
            }
        }
    }

    private fun scheduleReconnect() {
        _status.value = if (rtcAdapter?.isReady == true) {
            GiftSocketStatus.RTC_DATA_CHANNEL
        } else {
            GiftSocketStatus.RECONNECTING
        }
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(4000L)
            if (!closedManually) connect()
        }
    }

    /** Sends a gift event over WebSocket or RTC DataChannel (returns true if dispatched over network). */
    fun sendGiftEvent(event: LiveGiftEvent): Boolean {
        val payload = JSONObject().apply {
            put("type", "send_gift")
            put("eventId", event.eventId)
            put("roomId", event.roomId)
            put("senderId", event.senderId)
            put("senderName", event.senderName)
            put("giftId", event.gift.id)
            put("giftName", event.gift.titleAr)
            put("giftNameEn", event.gift.titleEn)
            put("price", event.gift.coinsCost)
            put("priority", event.gift.priority.code)
            put("animationFormat", GiftAnimationFormat.fromUrl(event.gift.animationUrl).code)
            put("animationUrl", event.gift.animationUrl)
            put("audioUrl", event.gift.audioUrl)
            put("durationMs", event.gift.durationMs)
            put("comboCount", event.comboCount)
            put("timestampMs", event.timestampMs)
        }.toString()

        val ws = webSocket
        if (ws != null && _status.value == GiftSocketStatus.CONNECTED) {
            if (ws.send(payload)) return true
        }
        val rtc = rtcAdapter
        if (rtc != null && rtc.isReady) {
            if (rtc.sendJson(payload)) return true
        }
        return false
    }

    fun disconnect() {
        closedManually = true
        reconnectJob?.cancel()
        runCatching { webSocket?.close(1000, "Left live room") }
        webSocket = null
        _status.value = GiftSocketStatus.LOCAL_MODE
    }
}

/**
 * Priority Gift Playback Queue ensuring large / full-screen gifts NEVER collide on screen.
 * - Orders pending gifts by priority (LEGENDARY > MEGA > NORMAL), then FIFO.
 * - Exposes [pendingQueueList] so the overlay renders the live queue gliding right-to-left.
 * - Automatically stacks combo count (×1, ×2, ×5...) when the same sender sends the same gift.
 */
class LiveGiftQueueManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val pendingQueue = mutableListOf<LiveGiftEvent>()
    private var playbackJob: Job? = null

    private val _activeEvent = MutableStateFlow<LiveGiftEvent?>(null)
    val activeEvent: StateFlow<LiveGiftEvent?> = _activeEvent.asStateFlow()

    private val _queuedCount = MutableStateFlow(0)
    val queuedCount: StateFlow<Int> = _queuedCount.asStateFlow()

    private val _pendingQueueList = MutableStateFlow<List<LiveGiftEvent>>(emptyList())
    val pendingQueueList: StateFlow<List<LiveGiftEvent>> = _pendingQueueList.asStateFlow()

    private var onEventStarted: ((LiveGiftEvent) -> Unit)? = null
    private var onQueueEmpty: (() -> Unit)? = null

    fun setListeners(
        onStart: (LiveGiftEvent) -> Unit,
        onEmpty: () -> Unit = {},
    ) {
        onEventStarted = onStart
        onQueueEmpty = onEmpty
    }

    fun enqueue(event: LiveGiftEvent) {
        val current = _activeEvent.value
        if (current != null &&
            current.senderId == event.senderId &&
            current.gift.id == event.gift.id
        ) {
            val boosted = current.copy(
                comboCount = current.comboCount + event.comboCount,
                timestampMs = System.currentTimeMillis(),
            )
            _activeEvent.value = boosted
            restartActiveTimer(boosted)
            return
        }

        val existingIdx = pendingQueue.indexOfFirst {
            it.senderId == event.senderId && it.gift.id == event.gift.id
        }
        if (existingIdx >= 0) {
            val existing = pendingQueue[existingIdx]
            pendingQueue[existingIdx] = existing.copy(
                comboCount = existing.comboCount + event.comboCount,
            )
            publishQueueSnapshot()
            return
        }

        val insertIdx = pendingQueue.indexOfFirst { it.gift.priority.rank < event.gift.priority.rank }
        if (insertIdx >= 0) {
            pendingQueue.add(insertIdx, event)
        } else {
            pendingQueue.add(event)
        }
        publishQueueSnapshot()

        if (_activeEvent.value == null) {
            playNext()
        }
    }

    private fun playNext() {
        val next = if (pendingQueue.isNotEmpty()) pendingQueue.removeAt(0) else null
        publishQueueSnapshot()
        _activeEvent.value = next
        if (next != null) {
            onEventStarted?.invoke(next)
            restartActiveTimer(next)
        } else {
            onQueueEmpty?.invoke()
        }
    }

    private fun publishQueueSnapshot() {
        _queuedCount.value = pendingQueue.size
        _pendingQueueList.value = pendingQueue.toList()
    }

    private fun restartActiveTimer(event: LiveGiftEvent) {
        playbackJob?.cancel()
        val safeDuration = event.gift.durationMs.coerceIn(1800L, 10_000L)
        playbackJob = scope.launch {
            delay(safeDuration)
            playNext()
        }
    }

    fun clear() {
        playbackJob?.cancel()
        playbackJob = null
        pendingQueue.clear()
        publishQueueSnapshot()
        _activeEvent.value = null
    }
}
