package ge.taxinav.app

import android.content.Context
import java.io.File

/** Raw notification text, kept only in the app's private storage. Newest entry first. */
object CaptureLog {
    private const val SEPARATOR = "\n----------\n"
    private const val MAX = 100
    private fun file(c: Context) = File(c.filesDir, "captures.txt")

    @Synchronized fun read(c: Context): String = file(c).takeIf { it.exists() }?.readText().orEmpty()

    @Synchronized fun add(c: Context, entry: String) {
        val old = read(c).split(SEPARATOR).filter { it.isNotBlank() }
        file(c).writeText((listOf(entry) + old).take(MAX).joinToString(SEPARATOR))
    }

    @Synchronized fun clear(c: Context) { file(c).delete() }
}
