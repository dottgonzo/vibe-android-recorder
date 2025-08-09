package com.example.audiostreamer

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import android.widget.TextView
import android.widget.ToggleButton
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import net.majorkernelpanic.streaming.Session
import net.majorkernelpanic.streaming.SessionBuilder
import net.majorkernelpanic.streaming.audio.AudioQuality
import net.majorkernelpanic.streaming.rtsp.RtspServer

class MainActivity : Activity(), Session.Callback {

    private lateinit var toggleButton: ToggleButton
    private lateinit var serverAddress: TextView
    private lateinit var session: Session

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        toggleButton = findViewById(R.id.toggle_streaming)
        serverAddress = findViewById(R.id.tv_server_address)
        toggleButton.isEnabled = false

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                PERMISSION_REQUEST_AUDIO
            )
        } else {
            init()
        }
    }

    private fun init() {
        toggleButton.isEnabled = true
        // Sets the port of the RTSP server to 1234
        getSharedPreferences("net.majorkernelpanic.streaming.rtsp.RtspServer", MODE_PRIVATE).edit()
            .putString(RtspServer.KEY_PORT, 1234.toString())
            .apply()

        // Configures the SessionBuilder
        session = SessionBuilder.getInstance()
            .setCallback(this)
            .setAudioEncoder(SessionBuilder.AUDIO_AMRNB)
            .setAudioQuality(AudioQuality(8000, 16000))
            .setContext(applicationContext)
            .build()

        toggleButton.setOnClickListener {
            if (toggleButton.isChecked) {
                session.start()
            } else {
                session.stop()
            }
        }

        // Starts the RTSP server
        startService(Intent(this, RtspServer::class.java))
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == PERMISSION_REQUEST_AUDIO) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                init()
            } else {
                toggleButton.isEnabled = false
                serverAddress.text = "Permission denied to record audio"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::session.isInitialized && session.isStreaming) {
            toggleButton.isChecked = true
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::session.isInitialized) {
            session.release()
        }
        stopService(Intent(this, RtspServer::class.java))
    }

    override fun onBitrateUpdate(bitrate: Long) = Unit

    override fun onSessionError(reason: Int, streamType: Int, e: Exception) {
        when (reason) {
            Session.ERROR_CONNECTION_FAILED -> {
                serverAddress.text = "Connection failed: ${e.message}"
            }
            Session.ERROR_WRONG_CREDENTIALS -> {
                serverAddress.text = "Wrong credentials"
            }
        }
    }

    override fun onPreviewStarted() = Unit

    override fun onSessionConfigured() = Unit

    override fun onSessionStarted() {
        serverAddress.text = "Streaming at rtsp://${getIpAddress()}:1234"
    }

    override fun onSessionStopped() {
        serverAddress.text = "Server address"
    }

    private fun getIpAddress(): String {
        return try {
            RtspServer.getIPAddress(true)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    companion object {
        private const val PERMISSION_REQUEST_AUDIO = 1
    }
}
