package app.morphe.extension.shared.patches.flags

/** A string resource id; Android ids are positive, so the only way in is [of]. */
@JvmInline
value class StringId private constructor(val value: Int) {
    companion object {
        fun from(raw: Int): StringId? = if (raw > 0) StringId(raw) else null
    }
}

/** What a hooked string lookup should do. */
sealed interface StringLookup {
    /** Return [text] from the hook; null lets Photos resolve the string itself. */
    data class Answer(val text: String?) : StringLookup

    /** The Internal item's id is not known yet: check the resource's name. */
    data class ByName(val id: StringId) : StringLookup
}

/** Decisions for the Morphe entry that replaces Photos' Internal settings item. */
object SettingsEntryRules {
    const val ENTRY_TITLE = "Morphe"
    const val INTERNAL_STRING_NAME = "photos_settings_internal"

    private val VERSION_NUMBER = Regex("""^\d+\.\d+(\.\d+)?.*""")

    /** How to answer a lookup of raw id [resId] when the Internal item's id is [internal]. */
    fun lookup(resId: Int, internal: StringId?): StringLookup {
        // 0 names no string; answering "" spares Photos a Resources.NotFoundException.
        val id = StringId.from(resId) ?: return StringLookup.Answer("")
        return if (internal == null) {
            StringLookup.ByName(id)
        } else {
            StringLookup.Answer(ENTRY_TITLE.takeIf { id == internal })
        }
    }

    /** Whether [text] is the About screen's version line. */
    fun isVersionText(text: String): Boolean {
        val trimmed = text.trim()
        return trimmed.equals("Version", ignoreCase = true) ||
            trimmed.lowercase().startsWith("version ") ||
            VERSION_NUMBER.matches(trimmed)
    }
}
