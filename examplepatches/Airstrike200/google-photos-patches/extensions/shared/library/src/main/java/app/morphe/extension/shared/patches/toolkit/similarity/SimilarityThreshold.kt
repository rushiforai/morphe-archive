package app.morphe.extension.shared.patches.toolkit.similarity

/**
 * How alike two images must be to count as similar, from 0 (any two) to 1 (identical hashes), as
 * Google Photos Toolkit's "Threshold": similar when `1 - hammingDistance / hashBits >= value`.
 */
class SimilarityThreshold private constructor(val value: Double) {
    fun admits(similarity: Double): Boolean = similarity >= value

    /** The value as typed back into the field: `0.9`, `0.75`, `0`. */
    override fun toString(): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

    override fun equals(other: Any?): Boolean = other is SimilarityThreshold && other.value == value

    override fun hashCode(): Int = value.hashCode()

    companion object {
        private const val DEFAULT_VALUE = 0.9

        // A plain decimal, as JavaScript's Number() reads one: no Infinity, NaN, or "0.5f".
        private val DECIMAL = Regex("""[+-]?(\d+\.?\d*|\.\d+)([eE][+-]?\d+)?""")

        @JvmField val DEFAULT = SimilarityThreshold(DEFAULT_VALUE)

        /**
         * The threshold typed in [text], as GPTK's parseSimilaritySettings reads it: 0 is a valid
         * choice; blank, malformed (`0junk`), infinite or outside 0..1 falls back to [DEFAULT].
         */
        @JvmStatic
        fun parse(text: String?): SimilarityThreshold {
            val value = text?.trim()?.takeIf(DECIMAL::matches)?.toDouble()
            return if (value != null && value in 0.0..1.0) SimilarityThreshold(value) else DEFAULT
        }
    }
}
