package com.vertx.music.ui.screens

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.VideoView
import com.vertx.music.MainActivity
import com.vertx.music.R

class IntroActivity : Activity() {

    private var hasNavigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setBackgroundDrawableResource(android.R.color.black)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )

        // Detect device orientation and type
        val configuration = resources.configuration

        val isLandscape =
            configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        val isTablet =
            configuration.smallestScreenWidthDp >= 600

        val isTV =
            (configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
                    Configuration.UI_MODE_TYPE_TELEVISION

        // Select the correct intro video
        val videoResource = if (isLandscape || isTablet || isTV) {
            R.raw.intro2
        } else {
            R.raw.intro
        }

        setContentView(R.layout.activity_intro)

        val videoView = findViewById<VideoView>(R.id.videoView)

        // Start playback after the video is prepared
        videoView.setOnPreparedListener {
            Log.d("VertXIntro", "Intro video prepared successfully")
            videoView.start()
        }

        // Open the main app when playback finishes
        videoView.setOnCompletionListener {
            Log.d("VertXIntro", "Intro video completed")
            openMainApp()
        }

        // Handle playback errors
        videoView.setOnErrorListener { _, what, extra ->
            Log.e(
                "VertXIntro",
                "Video playback failed. what=$what, extra=$extra"
            )

            openMainApp()
            true
        }

        // Load the selected video resource
        val videoUri = Uri.parse(
            "android.resource://$packageName/$videoResource"
        )

        videoView.setVideoURI(videoUri)
    }

    private fun openMainApp() {
        if (hasNavigated) return

        hasNavigated = true

        startActivity(
            Intent(this, MainActivity::class.java)
        )

        finish()
    }
}
