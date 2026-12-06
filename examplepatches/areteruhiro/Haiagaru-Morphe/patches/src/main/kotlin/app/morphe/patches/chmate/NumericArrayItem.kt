package app.morphe.patches.chmate

/** Resource decoding can preserve or escape the existing AAPT numeric-string prefix. */
internal object NumericArrayItem {
    private val number = Regex("""(\\{0,2})([0-9]+)""")

    fun value(text: String): String = number.matchEntire(text.trim())?.groupValues?.get(2) ?: text.trim()

    fun prefix(text: String): String = number.matchEntire(text.trim())?.groupValues?.get(1).orEmpty()
}
