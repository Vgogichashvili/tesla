package ge.taxinav.app

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var log: TextView
    private lateinit var link: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        fun <T : View> add(v: T): T { col.addView(v, LinearLayout.LayoutParams(-1, -2)); return v }
        fun button(label: String, run: () -> Unit) =
            add(Button(this).apply { text = label; isAllCaps = false; setOnClickListener { run() } })
        fun heading(s: String) = add(TextView(this).apply { text = s; textSize = 18f; setPadding(0, pad, 0, 0) })

        heading("Setup")
        status = add(TextView(this))
        button("1. Allow notification access") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        button("2. Allow this app's notifications") {
            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
        }
        button("3. Allow display over other apps (auto-send only)") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }

        heading("Sending")
        add(CheckBox(this).apply {
            text = "Auto-send the address to Tesla when a ride arrives"
            isChecked = Prefs.autoSend(context)
            setOnCheckedChangeListener { _, v -> Prefs.setAutoSend(context, v) }
        })
        add(CheckBox(this).apply {
            text = "Send addresses as a Google Maps link (untick if Tesla does not accept it)"
            isChecked = Prefs.mapsLink(context)
            setOnCheckedChangeListener { _, v -> Prefs.setMapsLink(context, v) }
        })

        heading("Test")
        val address = add(EditText(this).apply { setText("Rustaveli Avenue 8, Tbilisi"); setSingleLine() })
        button("Send this address to Tesla") {
            val a = address.text.toString().trim()
            if (a.isEmpty()) toast("Enter an address") else share(Tesla.shareIntent(this, a), "Tesla app not found")
        }
        button("Simulate a ride in 5 seconds (switch to another app)") {
            val app = applicationContext
            Handler(Looper.getMainLooper()).postDelayed({ Notifier.postSample(app) }, 5000)
        }

        button("Simulate a navigation button (choose Taxi Nav)") {
            share(Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=41.6971,44.7990")), "No map app found")
        }

        heading("Last navigation link received")
        link = add(TextView(this).apply { setTextIsSelectable(true) })

        heading("Captured notifications")
        button("Refresh") { refresh() }
        button("Share captured text") {
            val t = CaptureLog.read(this)
            if (t.isEmpty()) toast("Nothing captured yet")
            else share(Intent.createChooser(
                Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, t), null), "No app found")
        }
        button("Clear all") { CaptureLog.clear(this); Prefs.setLastLink(this, null); refresh() }
        log = add(TextView(this).apply { setTextIsSelectable(true) })

        setContentView(ScrollView(this).apply { fitsSystemWindows = true; addView(col) })
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val nm = getSystemService(NotificationManager::class.java)
        fun mark(ok: Boolean) = if (ok) "OK" else "MISSING"
        val access = Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
            .split(":").any { ComponentName.unflattenFromString(it)?.packageName == packageName }
        status.text = "Notification access: ${mark(access)}\n" +
            "Own notifications: ${mark(nm.areNotificationsEnabled())}\n" +
            "Display over other apps: ${mark(Settings.canDrawOverlays(this))}\n" +
            "Tesla app: ${mark(Tesla.isInstalled(this))}"
        link.text = Prefs.lastLink(this) ?: "Nothing received yet."
        log.text = CaptureLog.read(this).ifEmpty { "Nothing captured yet." }
    }

    private fun share(i: Intent, error: String) =
        try { startActivity(i) } catch (e: Exception) { toast(error) }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
