package com.rdlifechanger.rdjarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
        val params = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(12)
        }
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

        val (_, sessions) = card("CAMERA & MICROPHONE", "No active session. Remote streaming is not configured.")
        sessionStatus = sessions
        root.addView(actionButton("Open sensor permission settings") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        card("SESSION SAFETY", "A shared device must show a clear active-session notice and provide a Stop Sharing control locally. Android privacy indicators must remain enabled.")
        card("ACTIVITY LOG", "No activity recorded. A future connected service should record pairing approvals, session start/stop, and permission changes without collecting private call or message content.")
        card("SERVICE STATUS", "UI dashboard: available\nSecure account service: not connected\nDevice pairing: not connected\nWebRTC media: not connected\nLocation sync: not connected")

        root.addView(label("Privacy rule: RD-Jarvis does not secretly activate sensors, hide indicators, capture WhatsApp calls, or read private messages.", 12f, 0xFFFFD28A.toInt()))
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun refresh() {
        if (!::permissionStatus.isInitialized) return
        fun allowed(permission: String): Boolean =
            checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

        permissionStatus.text = "Camera: ${if (allowed(Manifest.permission.CAMERA)) "Allowed" else "Not allowed"}\nMicrophone: ${if (allowed(Manifest.permission.RECORD_AUDIO)) "Allowed" else "Not allowed"}\nLocation: ${if (allowed(Manifest.permission.ACCESS_FINE_LOCATION) || allowed(Manifest.permission.ACCESS_COARSE_LOCATION)) "Allowed" else "Not allowed"}"
        pairingStatus.text = "No devices paired. Secure pairing service is not connected."
        locationStatus.text = "Not sharing. Permission alone does not start tracking or transmit location."
        sessionStatus.text = "No active camera/microphone session. No remote streaming service is connected."
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refresh()
    }
}
