package com.rdlifechanger.rdjarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var permissionStatus: TextView
    private lateinit var pairingStatus: TextView
    private lateinit var sessionStatus: TextView
    private lateinit var locationStatus: TextView
    private lateinit var serviceStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildDashboard()
        refresh()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun label(value: String, size: Float = 14f, color: Int = 0xFFD5DEE5.toInt(), bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(4))
        }

    private fun card(title: String, body: String): Pair<LinearLayout, TextView> {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(0xFF1B2A35.toInt())
        }
        box.addView(label(title, 16f, 0xFFFFFFFF.toInt(), true))
        val detail = label(body, 13f)
        box.addView(detail)
        val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
        root.addView(box, params)
        return box to detail
    }

    private fun actionButton(caption: String, action: () -> Unit): Button =
        Button(this).apply {
            text = caption
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun buildDashboard() {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(0xFF101820.toInt())
        }
        root.addView(label("RD JARVIS", 29f, 0xFFFFFFFF.toInt(), true))
        root.addView(label("FAMILY SAFETY DASHBOARD", 12f, 0xFF63C7C7.toInt(), true))
        root.addView(label("Transparent controls • Device-owner approval • Easy stop", 13f))

        val (_, pairing) = card("DEVICE PAIRING", "No devices paired. Pairing backend is not connected.")
        pairingStatus = pairing
        root.addView(actionButton("Pair a device (setup not available)") {
            Toast.makeText(this, "A secure pairing server is not configured yet.", Toast.LENGTH_LONG).show()
        }.apply { isEnabled = false })

        val (_, permissions) = card("PERMISSION OVERVIEW", "Checking Android permissions…")
        permissionStatus = permissions
        root.addView(actionButton("Manage Android permissions") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        val (_, location) = card("LOCATION SHARING", "Not sharing. Live sharing requires explicit approval on the device being shared.")
        locationStatus = location
        root.addView(actionButton("Review location permission") {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                202
            )
        })

        val (_, sessions) = card("CAMERA & MICROPHONE", "No active in-app session. This build does not capture or stream sensors.")
        sessionStatus = sessions
        root.addView(actionButton("Open sensor permission settings") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        val (_, service) = card(
            "FOREGROUND SAFETY SERVICE",
            "Stopped. When enabled, Android shows a persistent notification. This service does not use camera, microphone or location."
        )
        serviceStatus = service
        root.addView(actionButton("Start visible safety service") { startSafetyService() })
        root.addView(actionButton("Stop safety service") { stopSafetyService() })

        card("SESSION SAFETY", "Any future camera/microphone session must be started and accepted by the person using that device, with Android privacy indicators and a local Stop control.")
        card("ACTIVITY LOG", "No activity recorded. No private call or message content is collected.")
        card("SERVICE STATUS", "Dashboard: available\nVisible foreground status service: available\nDevice pairing: not connected\nMedia sessions: not implemented\nLocation sync: not connected")

        root.addView(label("Privacy rule: RD-Jarvis does not secretly activate sensors, hide indicators, capture WhatsApp calls, or read private messages.", 12f, 0xFFFFD28A.toInt()))
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun startSafetyService() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 303)
            return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(ParentalStatusService.startIntent(this))
            } else {
                startService(ParentalStatusService.startIntent(this))
            }
            serviceStatus.text = "Start requested. Android should show the persistent RD Jarvis notification."
            Toast.makeText(this, "Visible safety service started.", Toast.LENGTH_SHORT).show()
        } catch (error: Exception) {
            serviceStatus.text = "Could not start service: ${error.javaClass.simpleName}"
            Toast.makeText(this, "Could not start service. Check notification permission.", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopSafetyService() {
        stopService(ParentalStatusService.stopIntent(this))
        serviceStatus.text = "Stop requested. The persistent notification will be removed."
        Toast.makeText(this, "Safety service stopped.", Toast.LENGTH_SHORT).show()
    }

    private fun refresh() {
        if (!::permissionStatus.isInitialized) return
        fun allowed(permission: String): Boolean =
            checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

        permissionStatus.text = "Camera: ${if (allowed(Manifest.permission.CAMERA)) "Allowed" else "Not allowed"}\nMicrophone: ${if (allowed(Manifest.permission.RECORD_AUDIO)) "Allowed" else "Not allowed"}\nLocation: ${if (allowed(Manifest.permission.ACCESS_FINE_LOCATION) || allowed(Manifest.permission.ACCESS_COARSE_LOCATION)) "Allowed" else "Not allowed"}"
        pairingStatus.text = "No devices paired. Secure pairing service is not connected."
        locationStatus.text = "Not sharing. Permission alone does not start tracking or transmit location."
        sessionStatus.text = "No active in-app camera/microphone session. Sensor capture and remote streaming are not implemented."
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 303 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startSafetyService()
        } else {
            refresh()
        }
    }
}