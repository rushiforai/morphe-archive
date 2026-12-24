package app.morphe.extension.shared

/** Localized strings by resource name. */
object StringRef {
    /** The string resource [id], or [id] itself if there is none. */
    @JvmStatic fun str(id: String): String = ResourceUtils.getString(id)

    /** The string resource [id] formatted with [args]. */
    @JvmStatic fun str(id: String, vararg args: Any?): String = String.format(str(id), *args)

    /** Strings for apps whose resources the patches cannot add. */
    class StringKeyLookup(private val stringMap: Map<String, String>) {
        fun getString(key: String, vararg args: Any?): String {
            val format = stringMap[key]
            if (format == null) {
                Logger.printException { "Unknown string key: $key" }
                return key
            }
            return String.format(format, *args)
        }
    }
}
