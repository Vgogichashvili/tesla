package ge.taxinav.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.UUID

object Tesla {
    const val PACKAGE = "com.teslamotors.tesla"

    fun isInstalled(c: Context) = c.packageManager.getLaunchIntentForPackage(PACKAGE) != null

    fun shareIntent(c: Context, address: String): Intent {
        // Coordinates go as they are. Addresses go as a Maps link by default.
        val text = if (Prefs.mapsLink(c) && !NavLink.isCoordinates(address)) {
            "https://maps.google.com/maps?q=${Uri.encode(address)}"
        } else address
        return Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .setPackage(PACKAGE)
            // Android ignores extras when comparing intents. Without a unique ID, a second ride just
            // reopens the Tesla app still showing the previous address.
            .setIdentifier(UUID.randomUUID().toString())
            .putExtra(Intent.EXTRA_TEXT, text)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
