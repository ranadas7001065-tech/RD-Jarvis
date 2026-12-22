package com.rdlifechanger.rdjarvis

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.provider.Settings
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var cameraButton: Button
    private lateinit var micButton: Button
    private lateinit var locationButton: Button
    private val requestCode = 501

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
        refreshStatus()
    }

    private fun render() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 28)
            setBackgroundColor(0xFF101820.toInt())
        }

        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 8, 0, 8)
            }

        root.addView(text("RD JARVIS", 30f, 0xFFFFFFFF.toInt(), true))
        root.addView(text("CONSENT-BASED DEVICE COMPANION", 12f, 0xFF63C7C7.toInt(), true))
        root.addView(text("Privacy-first controls for devices you own or are authorized to use.", 15f, 0xFFD5DEE5.toInt()))

        status = text("", 14f, 0xFFB8C7D1.toInt())
        status.setPadding(14, 14, 14, 14)
        status.setBackgroundColor(0xFF1B2A35.toInt())
        root.addView(status)

        root.addView(text("DEVICE PERMISSIONS", 16f, 0xFFFFFFFF.toInt(), true))
        cameraButton = button("Enable camera permission") { request(Manifest.permission.CAMERA) }
        micButton = button("Enable microphone permission") { request(Manifest.permission.RECORD_AUDIO) }
        locationButton = button("Enable location while app is open") {
            request(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        root.addView(cameraButton)
        root.addView(micButton)
        root.addView(locationButton)

        root.addView(text("DEVICE PAIRING", 16f, 0xFFFFFFFF.toInt(), true))
        root.addView(text("Secure pairing is not connected yet. A real pairing service must verify both devices and require approval on the second device. No device can be accessed silently.", 14f, 0xFFD5DEE5.toInt()))
        root.addView(button("Pairing service: not configured") {
            Toast.makeText(this, "Secure pairing backend is not configured yet.", Toast.LENGTH_LONG).show()
        }.apply { isEnabled = false })

        root.addView(text("CAMERA & MICROPHONE SESSION", 16f, 0xFFFFFFFF.toInt(), true))
        root.addView(text("Camera or microphone access must be started by the person holding that device, with Android permission and a visible active-session indicator. Remote streaming is not implemented in this build.", 14f, 0xFFD5DEE5.toInt()))
        root.addView(button("Open Android app permissions") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        root.addView(text("LOCATION SHARING", 16f, 0xFFFFFFFF.toInt(), true))
        root.addView(text("This build can request location permission only. Live sharing, server sync, and a stop-sharing control on the paired device still need a secure backend and foreground location service.", 14f, 0xFFD5DEE5.toInt()))
        root.addView(button("Review app permissions") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        root.addView(text("SAFETY", 16f, 0xFFFFFFFF.toInt(), true))
        root.addView(text("RD-Jarvis will not hide camera/microphone use, bypass Android privacy indicators, capture another person's calls, or read private messages. Sharing must be visible, authorized, and stoppable from the device being shared.", 13f, 0xFFFFD28A.toInt()))

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun request(vararg permissions: String) {
        val missing = permissions.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) {
            Toast.makeText(this, "Permission already granted.", Toast.LENGTH_SHORT).show()
            refreshStatus()
        } else {
            requestPermissions(missing.toTypedArray(), requestCode)
        }
    }

    private fun refreshStatus() {
        fun granted(permission: String) =
            checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
        status.text = "Permission status\nCamera: ${if (granted(Manifest.permission.CAMERA)) "Allowed" else "Not allowed"}\nMicrophone: ${if (granted(Manifest.permission.RECORD_AUDIO)) "Allowed" else "Not allowed"}\nLocation: ${if (granted(Manifest.permission.ACCESS_FINE_LOCATION) || granted(Manifest.permission.ACCESS_COARSE_LOCATION)) "Allowed" else "Not allowed"}"
        cameraButton.text = if (granted(Manifest.permission.CAMERA)) "Camera permission: allowed" else "Enable camera permission"
        micButton.text = if (granted(Manifest.permission.RECORD_AUDIO)) "Microphone permission: allowed" else "Enable microphone permission"
        locationButton.text = if (granted(Manifest.permission.ACCESS_FINE_LOCATION) || granted(Manifest.permission.ACCESS_COARSE_LOCATION)) "Location permission: allowed" else "Enable location while app is open"
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == this.requestCode) refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }
}
