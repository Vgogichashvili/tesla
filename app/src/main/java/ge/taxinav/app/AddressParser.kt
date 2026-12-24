package ge.taxinav.app

data class Ride(val pickup: String?, val dropoff: String?) {
    /** Where the car should go first. */
    val next: String? get() = pickup ?: dropoff
}

/**
 * Best guess at the addresses in a ride notification.
 * The real Bolt format is not known yet: adjust this, and its tests, once real samples are captured.
 */
object AddressParser {
    private const val PICKUP = "pick-?\\s?up(?: address| location)?|from|აყვანა|საიდან|откуда|подача"
    private const val DROPOFF = "drop-?\\s?off(?: address| location)?|destination|to|დანიშნულება|სად|куда|назначение"
    private val pickupLabel = Regex("^(?:$PICKUP)\\s*[:–-]\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val dropoffLabel = Regex("^(?:$DROPOFF)\\s*[:–-]\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val arrow = Regex("\\s*(?:→|➔|->)\\s*")
    private val streetWord = Regex(
        "(?<!\\p{L})(?:street|st|avenue|ave|road|rd|highway|hwy|square|lane|kucha|gamziri|" +
            "ქუჩა|ქ|გამზირი|გამზ|მოედანი|ჩიხი|გზატკეცილი|улица|ул|проспект|пр|площадь|шоссе)(?!\\p{L})",
        RegexOption.IGNORE_CASE,
    )

    fun parse(texts: List<String>): Ride? {
        val lines = texts.flatMap { it.lines() }.map { it.trim() }.filter { it.isNotEmpty() }.distinct()

        val pickup = lines.firstNotNullOfOrNull { pickupLabel.find(it)?.groupValues?.get(1)?.trim() }
        val dropoff = lines.firstNotNullOfOrNull { dropoffLabel.find(it)?.groupValues?.get(1)?.trim() }
        if (pickup != null || dropoff != null) return Ride(pickup, dropoff)

        for (line in lines) {
            val parts = line.split(arrow).filter { it.isNotBlank() }
            if (parts.size == 2 && parts.any { looksLikeAddress(it) }) return Ride(parts[0], parts[1])
        }

        val found = lines.filter { looksLikeAddress(it) }
        return if (found.isEmpty()) null else Ride(found[0], found.getOrNull(1))
    }

    /** Needs both a street word and a number, so ordinary messages are not mistaken for addresses. */
    private fun looksLikeAddress(s: String) =
        s.length <= 150 && s.any { it.isDigit() } && streetWord.containsMatchIn(s)
}
