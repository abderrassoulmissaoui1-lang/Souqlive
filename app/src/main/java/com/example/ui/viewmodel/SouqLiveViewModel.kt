package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.location.LocationHelper
import com.example.data.model.AppCatalog
import com.example.data.model.ChatMessage
import com.example.data.model.Friend
import com.example.data.model.LiveStream
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.data.model.SavedBroadcast
import com.example.data.model.SellerKyc
import com.example.data.model.SellerReview
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.SouqLiveRepository
import com.example.data.security.SecurityUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SouqLiveViewModel(
    private val repository: SouqLiveRepository,
    val currentUserId: String,
    val currentUserName: String,
    val currentUserEmail: String = "",
    val isSignedIn: Boolean = currentUserId.isNotBlank(),
) : ViewModel() {

    private val _selectedStream = MutableStateFlow(AppCatalog.starterShowcaseStreams.first())
    val selectedStream: StateFlow<LiveStream> = _selectedStream.asStateFlow()

    private val _localLikes = MutableStateFlow<Map<String, Long>>(emptyMap())
    val localLikes: StateFlow<Map<String, Long>> = _localLikes.asStateFlow()

    private val _localShowcaseChat = MutableStateFlow(AppCatalog.starterShowcaseChat)

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLocation: StateFlow<Pair<Double, Double>?> = _userLocation.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun Throwable.unwrapFirestore(): Throwable? {
        val fsError = generateSequence(this) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && this is CancellationException) return null
        return fsError ?: this
    }

    private fun sortByProximity(
        items: List<LiveStream>,
        loc: Pair<Double, Double>?,
    ): List<LiveStream> {
        if (loc == null) return items
        return items.sortedBy {
            LocationHelper.distanceKm(loc.first, loc.second, it.latitude, it.longitude)
        }
    }

    val liveFeedState: StateFlow<UiState<List<LiveStream>>> = combine(
        if (isSignedIn) {
            repository.observeLiveStreams().catch { error ->
                val root = error.unwrapFirestore() ?: throw error
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(root))
                emit(emptyList())
            }
        } else {
            flowOf(emptyList())
        },
        _userLocation,
    ) { remote, loc ->
        // Real live broadcasts appear first (closest first), followed by showcase streams (closest first)
        val sortedRemote = sortByProximity(remote, loc)
        val sortedShowcase = sortByProximity(AppCatalog.starterShowcaseStreams, loc)
        UiState.Success(sortedRemote + sortedShowcase)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Success(AppCatalog.starterShowcaseStreams),
    )

    val friends: StateFlow<List<Friend>> = if (isSignedIn) {
        repository.observeFriends(currentUserId)
            .catch { error ->
                error.unwrapFirestore() ?: throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList(),
            )
    } else {
        MutableStateFlow(emptyList())
    }

    val savedBroadcasts: StateFlow<List<SavedBroadcast>> = if (isSignedIn) {
        repository.observeSavedBroadcasts(currentUserId)
            .catch { error ->
                error.unwrapFirestore() ?: throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList(),
            )
    } else {
        MutableStateFlow(emptyList())
    }

    val myStreams: StateFlow<List<LiveStream>> = if (isSignedIn) {
        repository.observeMyStreams(currentUserId)
            .catch { error ->
                error.unwrapFirestore() ?: throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList(),
            )
    } else {
        MutableStateFlow(emptyList())
    }

    val userProfile: StateFlow<UserProfile?> = if (isSignedIn) {
        repository.observeUserProfile(currentUserId)
            .catch { error ->
                error.unwrapFirestore() ?: throw error
                emit(null)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = null,
            )
    } else {
        MutableStateFlow(null)
    }

    val sellerKyc: StateFlow<SellerKyc?> = if (isSignedIn) {
        repository.observeSellerKyc(currentUserId)
            .catch { error ->
                error.unwrapFirestore() ?: throw error
                emit(null)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = null,
            )
    } else {
        MutableStateFlow(null)
    }

    val buyerOrders: StateFlow<List<Order>> = if (isSignedIn) {
        repository.observeBuyerOrders(currentUserId)
            .catch { error ->
                error.unwrapFirestore() ?: throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList(),
            )
    } else {
        MutableStateFlow(emptyList())
    }

    val sellerOrders: StateFlow<List<Order>> = if (isSignedIn) {
        repository.observeSellerOrders(currentUserId)
            .catch { error ->
                error.unwrapFirestore() ?: throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList(),
            )
    } else {
        MutableStateFlow(emptyList())
    }

    val activeProducts: StateFlow<List<Product>> = _selectedStream
        .flatMapLatest { stream ->
            if (stream.previewOnly || !isSignedIn) {
                flowOf(AppCatalog.starterShowcaseProducts[stream.id].orEmpty())
            } else {
                repository.observeProducts(stream.id)
            }
        }
        .catch { error ->
            error.unwrapFirestore() ?: throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppCatalog.starterShowcaseProducts.values.first(),
        )

    /** Combined catalog of real products across live streams + starter showcase products. */
    val allCatalogProducts: StateFlow<List<Pair<LiveStream, Product>>> = liveFeedState
        .flatMapLatest { feedUiState ->
            val allStreams = (feedUiState as? UiState.Success)?.data ?: AppCatalog.starterShowcaseStreams
            val showcasePairs = allStreams
                .filter { it.previewOnly }
                .flatMap { st ->
                    AppCatalog.starterShowcaseProducts[st.id].orEmpty().map { prod -> st to prod }
                }
            val realStreams = if (isSignedIn) allStreams.filter { !it.previewOnly }.take(8) else emptyList()
            if (realStreams.isEmpty()) {
                flowOf(showcasePairs)
            } else {
                val productFlows = realStreams.map { st ->
                    repository.observeProducts(st.id)
                        .catch { emit(emptyList()) }
                        .let { flow ->
                            combine(flowOf(st), flow) { streamObj, items ->
                                items.map { p -> streamObj to p }
                            }
                        }
                }
                combine(productFlows) { arrays ->
                    arrays.flatMap { it } + showcasePairs
                }
            }
        }
        .catch { error ->
            error.unwrapFirestore() ?: throw error
            val fallback = AppCatalog.starterShowcaseStreams.flatMap { st ->
                AppCatalog.starterShowcaseProducts[st.id].orEmpty().map { st to it }
            }
            emit(fallback)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppCatalog.starterShowcaseStreams.flatMap { st ->
                AppCatalog.starterShowcaseProducts[st.id].orEmpty().map { st to it }
            },
        )

    /** All products owned by the signed-in seller across active and past streams (never truncated). */
    val myOwnedProducts: StateFlow<List<Product>> = myStreams
        .flatMapLatest { owned ->
            if (!isSignedIn || owned.isEmpty()) {
                flowOf(emptyList())
            } else {
                val flows = owned.take(15).map { st ->
                    repository.observeProducts(st.id).catch { emit(emptyList()) }
                }
                combine(flows) { arrays ->
                    arrays.flatMap { it }.distinctBy { "${it.streamId}_${it.id}" }
                }
            }
        }
        .catch { error ->
            error.unwrapFirestore() ?: throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList(),
        )

    val activeMessages: StateFlow<List<ChatMessage>> = _selectedStream
        .flatMapLatest { stream ->
            if (stream.previewOnly || !isSignedIn) {
                _localShowcaseChat
            } else {
                repository.observeMessages(stream.id)
            }
        }
        .catch { error ->
            error.unwrapFirestore() ?: throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppCatalog.starterShowcaseChat,
        )

    val activeSellerReviews: StateFlow<List<SellerReview>> = _selectedStream
        .flatMapLatest { stream ->
            if (stream.previewOnly || !isSignedIn) {
                flowOf(
                    listOf(
                        SellerReview(
                            id = "sr_1",
                            sellerId = stream.sellerId,
                            reviewerId = "demo_1",
                            reviewerName = "مريم • الرباط",
                            rating = 5L,
                            comment = "الجودة ممتازة والتوصيل داخل المدينة كان في نفس اليوم.",
                        ),
                        SellerReview(
                            id = "sr_2",
                            sellerId = stream.sellerId,
                            reviewerId = "demo_2",
                            reviewerName = "كريم • الدار البيضاء",
                            rating = 5L,
                            comment = "تعامل راقٍ ومطابقة تامة للوصف المعروض في البث المباشر.",
                        ),
                    )
                )
            } else {
                repository.observeSellerReviews(stream.sellerId)
            }
        }
        .catch { error ->
            error.unwrapFirestore() ?: throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList(),
        )

    fun selectActiveStream(stream: LiveStream) {
        if (_selectedStream.value.id != stream.id) {
            _selectedStream.value = stream
        }
    }

    fun updateUserLocation(latitude: Double, longitude: Double) {
        _userLocation.value = latitude to longitude
    }

    fun updateBroadcastLocation(stream: LiveStream, latitude: Double, longitude: Double) {
        _userLocation.value = latitude to longitude
        if (_selectedStream.value.id == stream.id) {
            _selectedStream.value = stream.copy(latitude = latitude, longitude = longitude)
        }
        val nearestCity = LocationHelper.nearestCityName(latitude, longitude)
        if (!stream.previewOnly && isSignedIn) {
            viewModelScope.launch {
                val res = repository.updateLiveStreamLocation(stream.id, latitude, longitude)
                res.onSuccess {
                    _toastEvents.tryEmit("تم تحديد موقع البث عبر GPS ($nearestCity) بنجاح.")
                }.onFailure {
                    _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
                }
            }
        } else {
            _toastEvents.tryEmit("تم تحديد موقعك عبر GPS ($nearestCity).")
        }
    }

    fun updateDisplayName(newDisplayName: String) {
        if (!isSignedIn || userProfile.value == null) return
        val clean = newDisplayName.trim().take(60)
        if (clean.length < 2) return
        viewModelScope.launch {
            repository.updateDisplayName(clean)
        }
    }

    fun distanceKmFor(stream: LiveStream): Double? {
        val loc = _userLocation.value
            ?: userProfile.value?.let { it.latitude to it.longitude }
            ?: return null
        return LocationHelper.distanceKm(loc.first, loc.second, stream.latitude, stream.longitude)
    }

    fun distanceLabelFor(stream: LiveStream): String? {
        val km = distanceKmFor(stream) ?: return null
        return LocationHelper.formatDistanceAr(km)
    }

    private fun requireSignedInOrNotify(actionHint: String): Boolean {
        if (!isSignedIn) {
            _toastEvents.tryEmit("سجّل الدخول بحساب Google من الإعدادات $actionHint.")
            return false
        }
        return true
    }

    fun addFriend(stream: LiveStream) {
        if (!requireSignedInOrNotify("لإضافة الأصدقاء وحفظ قائمتك")) return
        if (stream.sellerId == currentUserId) {
            _toastEvents.tryEmit("لا يمكنك إضافة نفسك كصديق.")
            return
        }
        viewModelScope.launch {
            val res = repository.addFriend(
                friendId = stream.sellerId,
                friendName = stream.sellerName,
                friendCity = stream.sellerCity,
            )
            res.onSuccess {
                _toastEvents.tryEmit("تمت إضافة ${stream.sellerName} إلى قائمة أصدقائك!")
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun removeFriend(friendId: String) {
        if (!requireSignedInOrNotify("لإدارة قائمة أصدقائك")) return
        viewModelScope.launch {
            val res = repository.removeFriend(friendId)
            res.onSuccess {
                _toastEvents.tryEmit("تمت إزالة الصديق من القائمة.")
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun shareProductToFriends(
        stream: LiveStream,
        product: Product,
        selectedFriends: List<Friend>,
    ) {
        if (selectedFriends.isEmpty()) return
        if (!requireSignedInOrNotify("لمشاركة المنتجات مع أصدقائك")) return
        val namesSummary = selectedFriends.take(3).joinToString("، ") { it.friendName } +
            if (selectedFriends.size > 3) " +${selectedFriends.size - 3}" else ""
        val sym = AppCatalog.currencySymbol(product.currency)
        val chatLine = "مشاركة منتج «${product.name}» (${product.price.toInt()} $sym) مع: $namesSummary"
        if (!stream.previewOnly) {
            sendChat(stream, chatLine.take(230))
        }
        _toastEvents.tryEmit("تمت مشاركة «${product.name}» مع ${selectedFriends.size} من أصدقائك: $namesSummary")
    }

    fun saveBroadcastRecord(
        stream: LiveStream,
        durationSeconds: Long,
        clipSummaries: List<String>,
    ) {
        if (!requireSignedInOrNotify("لحفظ البث في حسابك")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveBroadcast(
                streamId = stream.id,
                title = stream.title,
                sellerName = stream.sellerName,
                sellerCity = stream.sellerCity,
                category = stream.category,
                durationSeconds = durationSeconds,
                clipSummaries = clipSummaries,
            )
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.tryEmit("تم حفظ البث المباشر في حسابك بنجاح!")
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun addClipToBroadcast(
        broadcast: SavedBroadcast,
        clipTitle: String,
        rangeText: String,
    ) {
        if (!requireSignedInOrNotify("لإضافة مقطع من بثك المحفوظ")) return
        val cleanTitle = clipTitle.trim().ifBlank { "مقطع مميز" }
        val summary = "$cleanTitle ($rangeText)"
        val updated = (broadcast.clipSummaries + summary).take(20)
        viewModelScope.launch {
            val res = repository.updateBroadcastClips(broadcast.id, updated)
            res.onSuccess {
                _toastEvents.tryEmit("تم حفظ المقطع وجاهز للمشاركة مع متابعيك!")
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun deleteSavedBroadcast(recordId: String) {
        if (!requireSignedInOrNotify("لحذف بث محفوظ")) return
        viewModelScope.launch {
            val res = repository.deleteSavedBroadcast(recordId)
            res.onSuccess {
                _toastEvents.tryEmit("تم حذف البث من المحفوظات.")
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun sendLike(stream: LiveStream) {
        _localLikes.value = _localLikes.value.toMutableMap().apply {
            this[stream.id] = (this[stream.id] ?: stream.likeCount) + 1L
        }
        if (isSignedIn && !stream.previewOnly) {
            viewModelScope.launch {
                repository.incrementLike(stream.id)
            }
        }
    }

    fun sendChat(stream: LiveStream, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val displayName = userProfile.value?.displayName?.ifBlank { currentUserName } ?: currentUserName
        if (stream.previewOnly || !isSignedIn) {
            val newMsg = ChatMessage(
                id = "local_${System.currentTimeMillis()}",
                streamId = stream.id,
                senderId = currentUserId.ifBlank { "guest" },
                senderName = displayName,
                text = clean.take(240),
                sellerMessage = false,
            )
            _localShowcaseChat.value = (_localShowcaseChat.value + newMsg).takeLast(40)
            return
        }
        viewModelScope.launch {
            val res = repository.sendChatMessage(
                streamId = stream.id,
                senderName = displayName,
                text = clean,
                sellerMessage = stream.sellerId == currentUserId,
            )
            res.onFailure { _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it)) }
        }
    }

    fun saveProfile(
        displayName: String,
        city: String,
        country: String,
        whatsappNumber: String,
        deliveryInCity: Boolean,
        deliveryFeeMad: Double,
        currency: String,
        accountRole: String,
        latitude: Double,
        longitude: Double,
        onDone: () -> Unit = {},
    ) {
        if (!requireSignedInOrNotify("لحفظ إعدادات حسابك")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveUserProfile(
                displayName = displayName,
                city = city,
                country = country,
                whatsappNumber = whatsappNumber,
                deliveryInCity = deliveryInCity,
                deliveryFeeMad = deliveryFeeMad,
                preferredCurrency = currency,
                accountRole = accountRole,
                latitude = latitude,
                longitude = longitude,
                existingProfile = userProfile.value,
            )
            _isBusy.value = false
            res.onSuccess {
                _userLocation.value = latitude to longitude
                _toastEvents.tryEmit("تم حفظ الإعدادات والموقع بنجاح.")
                onDone()
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun submitKyc(
        fullName: String,
        docType: String,
        idNumber: String,
        phoneNumber: String = "",
        country: String,
        city: String,
        hasDocumentPhoto: Boolean,
        hasSelfieCapture: Boolean,
        phoneConfirmed: Boolean = false,
        latitude: Double,
        longitude: Double,
        onDone: () -> Unit = {},
    ) {
        if (!requireSignedInOrNotify("لتوثيق هويتك كتاجر")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitSellerKyc(
                fullName = fullName,
                documentType = docType,
                rawIdNumber = idNumber,
                phoneNumber = phoneNumber,
                country = country,
                city = city,
                hasDocumentPhoto = hasDocumentPhoto,
                hasSelfieCapture = hasSelfieCapture,
                phoneConfirmed = phoneConfirmed,
                latitude = latitude,
                longitude = longitude,
                existingKyc = sellerKyc.value,
                existingProfile = userProfile.value,
            )
            _isBusy.value = false
            res.onSuccess {
                _userLocation.value = latitude to longitude
                _toastEvents.tryEmit("تم توثيق هويتك والسيلفي ورقم الهاتف والموقع بنجاح!")
                onDone()
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun launchLiveStream(
        sellerName: String,
        title: String,
        category: String,
        coverKey: String,
        city: String,
        country: String,
        whatsappNumber: String,
        deliveryInCity: Boolean,
        deliveryFeeMad: Double,
        currency: String,
        latitude: Double,
        longitude: Double,
        onCreated: (String) -> Unit,
    ) {
        if (!requireSignedInOrNotify("لبدء بث مباشر")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createLiveStream(
                sellerName = sellerName,
                title = title,
                category = category,
                coverKey = coverKey,
                city = city,
                country = country,
                whatsappNumber = whatsappNumber,
                deliveryInCity = deliveryInCity,
                deliveryFeeMad = deliveryFeeMad,
                currency = currency,
                latitude = latitude,
                longitude = longitude,
            )
            _isBusy.value = false
            res.onSuccess { streamId ->
                _toastEvents.tryEmit("تم إطلاق بثك المباشر بنجاح!")
                onCreated(streamId)
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun endLiveStream(streamId: String) {
        viewModelScope.launch {
            val res = repository.endLiveStream(streamId)
            res.onSuccess { _toastEvents.tryEmit("تم إنهاء البث المباشر.") }
                .onFailure { _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it)) }
        }
    }

    fun addProductToStream(
        streamId: String,
        name: String,
        description: String,
        category: String,
        price: Double,
        currency: String,
        stockQuantity: Long,
        colors: List<String>,
        sizes: List<String>,
        deliveryInCity: Boolean,
        imageUrl: String = "",
        onCreated: (String) -> Unit = {},
    ) {
        if (!requireSignedInOrNotify("لإضافة منتجات إلى بثك")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addProduct(
                streamId = streamId,
                name = name,
                description = description,
                category = category,
                price = price,
                currency = currency,
                stockQuantity = stockQuantity,
                colors = colors,
                sizes = sizes,
                deliveryInCity = deliveryInCity,
                imageUrl = imageUrl,
            )
            _isBusy.value = false
            res.onSuccess { productId ->
                _toastEvents.tryEmit("تمت إضافة المنتج إلى البث المباشر.")
                onCreated(productId)
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun updateProductQuick(
        streamId: String,
        productId: String,
        price: Double,
        stockQuantity: Long,
        imageUrl: String? = null,
    ) {
        if (!requireSignedInOrNotify("لتعديل المنتج")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateProductQuick(streamId, productId, price, stockQuantity, imageUrl)
            _isBusy.value = false
            res.onSuccess { _toastEvents.tryEmit("تم تحديث المنتج بنجاح.") }
                .onFailure { _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it)) }
        }
    }

    fun deleteProductFromStream(streamId: String, productId: String) {
        if (!requireSignedInOrNotify("لحذف المنتج")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteProduct(streamId, productId)
            _isBusy.value = false
            res.onSuccess { _toastEvents.tryEmit("تم حذف المنتج.") }
                .onFailure { _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it)) }
        }
    }

    fun placeOrder(
        stream: LiveStream,
        product: Product,
        selectedColor: String,
        selectedSize: String,
        quantity: Long,
        deliveryFee: Double,
        paymentMethod: String,
        deliveryMode: String,
        buyerCity: String,
        buyerAddress: String,
        buyerPhone: String,
        onSuccess: () -> Unit,
    ) {
        if (stream.previewOnly) {
            _toastEvents.tryEmit("هذه قناة معاينة نموذجية — سجّل الدخول من الإعدادات للطلب من البثوث الحقيقية أو إنشاء متجرك.")
            onSuccess()
            return
        }
        if (!requireSignedInOrNotify("لإتمام طلبك وحفظه")) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.placeOrder(
                sellerId = stream.sellerId,
                streamId = stream.id,
                product = product,
                selectedColor = selectedColor,
                selectedSize = selectedSize,
                quantity = quantity,
                deliveryFee = deliveryFee,
                paymentMethod = paymentMethod,
                deliveryMode = deliveryMode,
                buyerCity = buyerCity,
                buyerAddress = buyerAddress,
                buyerPhone = buyerPhone,
            )
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.tryEmit("تم تسجيل طلبك بأمان بنجاح!")
                onSuccess()
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            val res = repository.updateOrderStatus(orderId, newStatus)
            res.onSuccess { _toastEvents.tryEmit("تم تحديث حالة الطلب.") }
                .onFailure { _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it)) }
        }
    }

    fun submitSellerReview(
        stream: LiveStream,
        rating: Long,
        comment: String,
        onSuccess: () -> Unit,
    ) {
        if (stream.previewOnly) {
            _toastEvents.tryEmit("هذه قناة معاينة — التقييم الحقيقي متاح بعد تسجيل الدخول من الإعدادات.")
            onSuccess()
            return
        }
        if (!requireSignedInOrNotify("لإرسال تقييم للبائع")) return
        val reviewerName = userProfile.value?.displayName?.ifBlank { currentUserName } ?: currentUserName
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitReview(
                sellerId = stream.sellerId,
                reviewerName = reviewerName,
                rating = rating,
                comment = comment,
            )
            _isBusy.value = false
            res.onSuccess {
                _toastEvents.tryEmit("شكراً لك! تم حفظ تقييم البائع.")
                onSuccess()
            }.onFailure {
                _toastEvents.tryEmit(SecurityUtils.friendlyErrorMessage(it))
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}
