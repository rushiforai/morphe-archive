package app.morphe.extension.shared.patches.flags

/** The value types a phenotype override can be stored as. */
enum class ValueKind(val label: String) {
    BOOLEAN("Boolean"),
    WHOLE("Long"),
    DECIMAL("Float"),
    TEXT("String");

    /** Reads typed-in [text] as this kind, falling back to a looser kind when it does not fit. */
    fun parse(text: String): FlagValue =
        when (this) {
            BOOLEAN -> FlagValue.Bool(text.toBoolean())
            WHOLE ->
                text.toLongOrNull()?.let { FlagValue.Whole(it) }
                    ?: text.toFloatOrNull()?.let { FlagValue.Decimal(it) }
                    ?: FlagValue.Text(text)
            DECIMAL -> text.toFloatOrNull()?.let { FlagValue.Decimal(it) } ?: FlagValue.Text(text)
            TEXT -> FlagValue.Text(text)
        }
}

/** Which way a request turns flags. */
enum class FlagSwitch {
    ON,
    OFF,
}

/** A phenotype override value, typed the way SharedPreferences stores it. */
sealed interface FlagValue {
    data class Bool(val value: Boolean) : FlagValue

    data class Whole(val value: Long) : FlagValue

    data class Decimal(val value: Float) : FlagValue

    data class Text(val value: String) : FlagValue

    val kind: ValueKind
        get() =
            when (this) {
                is Bool -> ValueKind.BOOLEAN
                is Whole -> ValueKind.WHOLE
                is Decimal -> ValueKind.DECIMAL
                is Text -> ValueKind.TEXT
            }

    val display: String
        get() =
            when (this) {
                is Bool -> value.toString()
                is Whole -> value.toString()
                is Decimal -> value.toString()
                is Text -> value
            }

    /** This value turned [to] on or off, or null when its kind has no on and off. */
    fun switched(to: FlagSwitch): FlagValue? =
        when (this) {
            is Bool -> Bool(to == FlagSwitch.ON)
            is Whole -> Whole(if (to == FlagSwitch.ON) value.takeIf { it != 0L } ?: 1L else 0L)
            is Decimal,
            is Text -> null
        }

    companion object {
        private val WHOLE_NUMBER = Regex("""^-?\d+$""")
        private val DECIMAL_NUMBER = Regex("""^-?\d*\.\d+$""")
        private val COMMENT_MARKERS = listOf("#", "//", ";")
        private const val QUOTES = "\"'"

        /** Wraps a value read from SharedPreferences or JSON. */
        fun from(raw: Any?): FlagValue =
            when (raw) {
                is Boolean -> {
                    Bool(raw)
                }
                is Number -> {
                    if (raw is Float || raw is Double) {
                        Decimal(raw.toFloat())
                    } else {
                        Whole(raw.toLong())
                    }
                }
                else -> {
                    Text(raw.toString())
                }
            }

        /**
         * A stored value, with text that spells a boolean or a whole number turned into that type
         * (older imports stored those as text).
         */
        fun normalized(raw: Any?): FlagValue {
            if (raw !is String) {
                return from(raw)
            }
            return parse(raw)?.takeIf { it is Bool || it is Whole } ?: Text(raw)
        }

        /**
         * Parses a free-form value: inline comments and surrounding quotes removed, then read as a
         * boolean, whole number, decimal or text. Null when nothing is left.
         */
        fun parse(text: String): FlagValue? {
            val clean =
                stripQuotes(
                    COMMENT_MARKERS.fold(text.trim()) { acc, marker ->
                        acc.substringBefore(marker).trim()
                    }
                )
            return when {
                clean.isEmpty() -> null
                clean.equals("true", ignoreCase = true) -> Bool(true)
                clean.equals("false", ignoreCase = true) -> Bool(false)
                WHOLE_NUMBER.matches(clean) ->
                    clean.toLongOrNull()?.let { Whole(it) } ?: Text(clean)
                DECIMAL_NUMBER.matches(clean) ->
                    clean.toFloatOrNull()?.let { Decimal(it) } ?: Text(clean)
                else -> Text(clean)
            }
        }

        private fun stripQuotes(text: String): String {
            val quoted = text.length >= 2 && text.first() == text.last() && text.first() in QUOTES
            return if (quoted) text.substring(1, text.length - 1).trim() else text
        }
    }
}
