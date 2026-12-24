package ge.taxinav.app

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

/** Opened in place of Google Maps or Waze. Passes the destination to the Tesla app and closes. */
class NavActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val link = intent.dataString.orEmpty()
        val destination = NavLink.destination(link)
        Prefs.setLastLink(this, link)
        val message = when {
            destination == null -> "Taxi Nav: no destination in this link"
            else -> try {
                startActivity(Tesla.shareIntent(this, destination))
                "Sent to Tesla: $destination"
            } catch (e: Exception) { "Tesla app not found" }
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
