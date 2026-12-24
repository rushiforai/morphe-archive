package app.morphe.extension.shared.patches.creations

import java.util.Locale
import kotlin.math.abs

/** Reads keys and URLs out of the toString() of Photos' obfuscated media models. */
internal object MediaText {
    private const val MIN_KEY_LENGTH = 5
    private val ITEM_KEY = Regex("""(?:mediaKey='|dedupKey='|itm:)([A-Za-z0-9_-]{10,})""")
    private val FIFE_URL = Regex("""https?://[a-zA-Z0-9.-]*googleusercontent\.com/[^'"\s,\]\}]+""")
    private val ANY_URL = Regex("""https?://[^'"\s,\]\}]+""")
    private val MEDIA_KEY = Regex("""(?:mediaKey='|itm:)([A-Za-z0-9_-]{20,})""")
    private val URL_GETTER_HINTS = listOf("url", "uri", "link", "fife")

    fun itemKeyIn(text: String): String? =
        ITEM_KEY.find(text)?.groupValues?.get(1)?.let { "key_$it" }

    fun fifeUrlIn(text: String): String? = FIFE_URL.find(text)?.value

    /** A Fife URL, any URL, or a Fife URL built from a media key, in that order. */
    fun urlIn(text: String): String? =
        fifeUrlIn(text)
            ?: ANY_URL.find(text)?.value
            ?: MEDIA_KEY.find(text)?.groupValues?.get(1)?.let {
                "https://lh3.googleusercontent.com/$it=d"
            }

    fun isUsableKey(value: String): Boolean =
        value.length > MIN_KEY_LENGTH && !value.contains("com.google") && !value.contains("@")

    fun isKeyName(name: String): Boolean =
        name.lowercase(Locale.US).let { it.contains("key") || it.contains("dedup") }

    fun isTimeName(name: String): Boolean =
        name.lowercase(Locale.US).let { it.contains("time") || it.contains("date") }

    fun isHttpUrl(text: String): Boolean = text.startsWith("http://") || text.startsWith("https://")

    fun isHttpScheme(scheme: String?): Boolean =
        scheme.equals("http", ignoreCase = true) || scheme.equals("https", ignoreCase = true)

    fun isUrlGetterName(name: String): Boolean =
        name.lowercase(Locale.US).let { lower ->
            URL_GETTER_HINTS.any(lower::contains) || lower == "a" || lower == "b"
        }

    fun hashKey(prefix: String, text: String): String = prefix + abs(text.hashCode())
}
