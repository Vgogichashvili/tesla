package ge.taxinav.app

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Reads Bolt Driver notifications. It never taps, answers or dismisses anything in Bolt. */
class RideListener : NotificationListenerService() {
    private var lastTexts: List<String>? = null
    private var lastRide: Ride? = null

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val sample = sbn.packageName == packageName && sbn.notification.channelId == Notifier.SAMPLE
        if (sbn.packageName != BOLT && !sample) return
        // Otherwise Android bundles our sample with the ride notification, unlike with real Bolt ones.
        if (sample) cancelNotification(sbn.key)

        val fields = readFields(sbn.notification)
        val texts = fields.map { it.second }
        if (texts.isEmpty() || texts == lastTexts) return // Bolt may re-post the same notification
        lastTexts = texts

        val ride = AddressParser.parse(texts)
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        CaptureLog.add(this, buildString {
            append(time).append(if (sample) "  SAMPLE" else "  BOLT")
            fields.forEach { (k, v) -> append("\n$k: $v") }
            append("\n=> pickup: ${ride?.pickup ?: "not found"}")
            append("\n=> drop-off: ${ride?.dropoff ?: "not found"}")
        })

        if (ride == null || ride == lastRide) return
        lastRide = ride
        Notifier.showRide(this, ride)
        if (Prefs.autoSend(this) && Settings.canDrawOverlays(this)) {
            try {
                startActivity(Tesla.shareIntent(this, ride.next!!))
            } catch (e: Exception) {
                Log.w("TaxiNav", "Could not open the Tesla app", e)
            }
        }
    }

    /** Every text field in the notification, since we do not know which one Bolt uses. */
    @Suppress("DEPRECATION")
    private fun readFields(n: Notification): List<Pair<String, String>> {
        val fields = mutableListOf<Pair<String, String>>()
        for (key in n.extras.keySet().sorted()) {
            when (val v = n.extras.get(key)) {
                is CharSequence -> if (v.isNotBlank()) fields += key to v.toString()
                is Array<*> -> v.filterIsInstance<CharSequence>().forEach { fields += key to it.toString() }
            }
        }
        n.tickerText?.let { if (it.isNotBlank()) fields += "ticker" to it.toString() }
        // Class names and similar metadata, not visible text.
        return fields.filterNot { it.first == Notification.EXTRA_TEMPLATE }
    }

    private companion object { const val BOLT = "ee.mtakso.driver" }
}

object Notifier {
    const val SAMPLE = "sample"
    private const val RIDE = "ride"

    private fun manager(c: Context) = c.getSystemService(NotificationManager::class.java)

    private fun channel(c: Context, id: String, name: String) = manager(c).createNotificationChannel(
        android.app.NotificationChannel(id, name, NotificationManager.IMPORTANCE_DEFAULT))

    fun showRide(c: Context, ride: Ride) {
        channel(c, RIDE, "Ride addresses")
        val b = Notification.Builder(c, RIDE)
            .setSmallIcon(R.drawable.ic_nav)
            .setContentTitle("Send to Tesla")
            .setContentText(ride.next)
            .setStyle(Notification.BigTextStyle().bigText(
                listOfNotNull(ride.pickup?.let { "Pickup: $it" }, ride.dropoff?.let { "Drop-off: $it" })
                    .joinToString("\n")))
            .setContentIntent(send(c, 0, ride.next!!))
            .setAutoCancel(true)
        ride.pickup?.let { b.addAction(Notification.Action.Builder(null, "Pickup", send(c, 1, it)).build()) }
        ride.dropoff?.let { b.addAction(Notification.Action.Builder(null, "Drop-off", send(c, 2, it)).build()) }
        manager(c).notify(1, b.build())
    }

    private fun send(c: Context, code: Int, address: String) = PendingIntent.getActivity(
        c, code, Tesla.shareIntent(c, address),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    /** Imitation ride for testing the chain. The wording is invented, not Bolt's. */
    fun postSample(c: Context) {
        channel(c, SAMPLE, "Test notifications")
        val number = (1..99).random()
        val text = "Pickup: Rustaveli Avenue $number, Tbilisi\nDrop-off: Chavchavadze Avenue 37, Tbilisi"
        manager(c).notify(2, Notification.Builder(c, SAMPLE)
            .setSmallIcon(R.drawable.ic_nav)
            .setContentTitle("Sample ride")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .build())
    }
}
