package com.example.ui.components

import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Full-screen live-gift video overlay player using Android's native TextureView + MediaPlayer.
 * Plays real remote MP4 / WebM / M3U8 gift videos (e.g., roaring lion or supercar clip) right
 * over the live broadcast, syncing volume strictly with the user's Mute toggle and releasing
 * cleanly the moment the gift ends or the user exits the live stream.
 */
@Composable
fun GiftVideoOverlayPlayer(
    videoUrl: String,
    isMuted: Boolean,
    onVideoError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activePlayer by remember(videoUrl) { mutableStateOf<MediaPlayer?>(null) }

    // Immediately honor Mute/Unmute changes while video is playing
    LaunchedEffect(activePlayer, isMuted) {
        val vol = if (isMuted) 0f else 1f
        runCatching { activePlayer?.setVolume(vol, vol) }
    }

    DisposableEffect(videoUrl) {
        onDispose {
            val mp = activePlayer
            activePlayer = null
            if (mp != null) {
                runCatching {
                    if (mp.isPlaying) mp.stop()
                    mp.reset()
                    mp.release()
                }
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = false
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        runCatching {
                            val player = MediaPlayer().apply {
                                setSurface(Surface(surfaceTexture))
                                setAudioAttributes(
                                    AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                        .build()
                                )
                                isLooping = true
                                setDataSource(videoUrl)
                                setOnPreparedListener { ready ->
                                    val vol = if (isMuted) 0f else 1f
                                    runCatching {
                                        ready.setVolume(vol, vol)
                                        ready.start()
                                    }
                                    activePlayer = ready
                                }
                                setOnErrorListener { failed, _, _ ->
                                    runCatching { failed.release() }
                                    if (activePlayer === failed) activePlayer = null
                                    onVideoError()
                                    true
                                }
                                prepareAsync()
                            }
                            activePlayer = player
                        }.onFailure {
                            onVideoError()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) = Unit

                    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                        val mp = activePlayer
                        activePlayer = null
                        if (mp != null) {
                            runCatching {
                                if (mp.isPlaying) mp.stop()
                                mp.reset()
                                mp.release()
                            }
                        }
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                }
            }
        },
    )
}

/** Returns true when a configured animationUrl points to a real streamable MP4/WebM/MOV/M3U8 video clip. */
fun isGiftVideoUrl(url: String): Boolean {
    val clean = url.trim().lowercase()
    if (!clean.startsWith("http://") && !clean.startsWith("https://")) return false
    return clean.contains(".mp4") || clean.contains(".webm") || clean.contains(".mov") || clean.contains(".m3u8")
}
