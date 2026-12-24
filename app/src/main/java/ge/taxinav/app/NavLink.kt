package ge.taxinav.app

import java.net.URLDecoder

/** Extracts the destination from the links apps use to open Google Maps, Waze or any map app. */
object NavLink {
    private val coordinates = Regex("^\\s*(-?\\d{1,2}(?:\\.\\d+)?)\\s*,\\s*(-?\\d{1,3}(?:\\.\\d+)?)\\s*(?:\\(.*\\))?\\s*$")
    // Destination parameters only: never an origin such as "saddr".
    private val keys = listOf("destination", "daddr", "ll", "q", "query")

    /** An address, or "lat,lng". Null when the link has no usable destination. */
    fun destination(link: String): String? {
        val scheme = link.substringBefore(':').lowercase()
        val body = link.substringAfter(':', "").substringBefore('#')
        // google.navigation:q=... has no question mark.
        val query = if (scheme == "google.navigation") body.removePrefix("//").removePrefix("?")
            else body.substringAfter('?', "")
        val params = query.split('&').filter { '=' in it }
            .associate { it.substringBefore('=').lowercase() to decode(it.substringAfter('=')) }

        keys.firstNotNullOfOrNull { params[it]?.let(::clean) }?.let { return it }
        return if (scheme == "geo") clean(body.substringBefore('?').substringBefore(';')) else null
    }

    fun isCoordinates(s: String) = coordinates.matches(s)

    private fun clean(s: String): String? {
        val t = s.trim()
        val m = coordinates.find(t) ?: return t.ifEmpty { null }
        val lat = m.groupValues[1].toDouble()
        val lng = m.groupValues[2].toDouble()
        // geo:0,0 means "no position given".
        if (lat == 0.0 && lng == 0.0 || lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
        return "${m.groupValues[1]},${m.groupValues[2]}"
    }

    private fun decode(s: String) = try { URLDecoder.decode(s, "UTF-8") } catch (e: IllegalArgumentException) { s }
}
