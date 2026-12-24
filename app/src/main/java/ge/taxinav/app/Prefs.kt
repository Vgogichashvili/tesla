package ge.taxinav.app

import android.content.Context

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("settings", Context.MODE_PRIVATE)
    fun autoSend(c: Context) = p(c).getBoolean("auto", false)
    fun setAutoSend(c: Context, v: Boolean) = p(c).edit().putBoolean("auto", v).apply()
    /** Only the most recent link, to see what Bolt really sends. */
    fun lastLink(c: Context) = p(c).getString("link", null)
    fun setLastLink(c: Context, v: String?) = p(c).edit().putString("link", v).apply()
    fun mapsLink(c: Context) = p(c).getBoolean("maps", true)
    fun setMapsLink(c: Context, v: Boolean) = p(c).edit().putBoolean("maps", v).apply()
}
