
/**
 * Vertx Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vertx.music.ui.screens.ambient

import android.app.Activity
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.vertx.music.LocalPlayerConnection
import com.vertx.music.R
import com.vertx.music.ui.player.InlineLyricsView
import kotlin.math.abs

@Composable
fun AmbientModeScreen(navController: NavController) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

    DisposableEffect(Unit) {
        val activity = context as? Activity

        // Allow the device and system orientation settings to control rotation.
        val originalOrientation =
            activity?.requestedOrientation
                ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        activity?.requestedOrientation =
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        val window = activity?.window
        var windowInsetsController: WindowInsetsControllerCompat? = null

        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            windowInsetsController =
                WindowInsetsControllerCompat(window, window.decorView)

            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        }

        onDispose {
            activity?.requestedOrientation = originalOrientation

            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                windowInsetsController?.show(
                    WindowInsetsCompat.Type.systemBars()
                )
            }
        }
    }

    BackHandler {
        navController.popBackStack()
    }

    var swipeThresholdX by remember { mutableStateOf(0f) }
    var swipeThresholdY by remember { mutableStateOf(0f) }

    val audioManager =
        context.getSystemService(android.content.Context.AUDIO_SERVICE)
                as AudioManager

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        // Horizontal swipe: skip to the previous or next track.
                        if (
                            abs(swipeThresholdX) > 150f &&
                            abs(swipeThresholdX) > abs(swipeThresholdY)
                        ) {
                            if (swipeThresholdX > 0) {
                                playerConnection.player.seekToPreviousMediaItem()
                            } else {
                                playerConnection.player.seekToNext()
                            }
                        }

                        swipeThresholdX = 0f
                        swipeThresholdY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()

                        swipeThresholdX += dragAmount.x
                        swipeThresholdY += dragAmount.y

                        // Vertical swipe: adjust music volume.
                        if (
                            abs(dragAmount.y) > 10f &&
                            abs(dragAmount.y) > abs(dragAmount.x)
                        ) {
                            val currentVolume =
                                audioManager.getStreamVolume(
                                    AudioManager.STREAM_MUSIC
                                )

                            val maxVolume =
                                audioManager.getStreamMaxVolume(
                                    AudioManager.STREAM_MUSIC
                                )

                            if (dragAmount.y < 0 && currentVolume < maxVolume) {
                                audioManager.adjustStreamVolume(
                                    AudioManager.STREAM_MUSIC,
                                    AudioManager.ADJUST_RAISE,
                                    AudioManager.FLAG_SHOW_UI
                                )
                            } else if (
                                dragAmount.y > 0 && currentVolume > 0
                            ) {
                                audioManager.adjustStreamVolume(
                                    AudioManager.STREAM_MUSIC,
                                    AudioManager.ADJUST_LOWER,
                                    AudioManager.FLAG_SHOW_UI
                                )
                            }

                            // Require another swipe chunk for further adjustment.
                            swipeThresholdY = 0f
                        }
                    }
                )
            }
    ) {
        // Preserve the existing ambient background.
        AmbientGlowBackground(
            mediaMetadata = mediaMetadata,
            modifier = Modifier.fillMaxSize()
        )

        // Adapt the content arrangement to the available screen dimensions.
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                // LANDSCAPE: stationary album cover on the left,
                // lyrics area on the right.
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = mediaMetadata?.thumbnailUrl,
                            contentDescription = "Album Art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxHeight(0.85f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            playerConnection.togglePlayPause()
                                        }
                                    )
                                }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(
                                start = 16.dp,
                                end = 32.dp,
                                top = 24.dp,
                                bottom = 24.dp
                            )
                    ) {
                        InlineLyricsView(
                            mediaMetadata = mediaMetadata,
                            showLyrics = true,
                            positionProvider = {
                                playerConnection.player.currentPosition
                            }
                        )
                    }
                }
            } else {
                // PORTRAIT: stationary album cover on top,
                // lyrics area below.
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxWidth()
                            .padding(
                                start = 24.dp,
                                end = 24.dp,
                                top = 16.dp,
                                bottom = 12.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = mediaMetadata?.thumbnailUrl,
                            contentDescription = "Album Art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            playerConnection.togglePlayPause()
                                        }
                                    )
                                }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(
                                start = 24.dp,
                                end = 24.dp,
                                top = 8.dp,
                                bottom = 16.dp
                            )
                    ) {
                        InlineLyricsView(
                            mediaMetadata = mediaMetadata,
                            showLyrics = true,
                            positionProvider = {
                                playerConnection.player.currentPosition
                            }
                        )
                    }
                }
            }
        }

        // Preserve the existing back button overlay.
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopStart)
                .safeDrawingPadding()
                .padding(16.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.arrow_back),
                contentDescription = "Back",
                tint = Color.White
            )
        }
    }
}
