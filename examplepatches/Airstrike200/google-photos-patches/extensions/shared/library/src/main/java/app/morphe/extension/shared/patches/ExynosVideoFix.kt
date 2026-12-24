package app.morphe.extension.shared.patches

import android.media.MediaFormat

/**
 * Replaces MediaFormat.setInteger in the video stack so max-width/max-height never fall below
 * width/height: Exynos decoders fail on a format whose size exceeds its declared maximum.
 */
object ExynosVideoFix {
    private val LIMIT_OF_SIZE = mapOf("width" to "max-width", "height" to "max-height")
    private val SIZE_OF_LIMIT = LIMIT_OF_SIZE.entries.associate { (size, limit) -> limit to size }

    @JvmStatic
    fun setInteger(format: MediaFormat?, key: String?, value: Int) {
        if (format == null || key == null) return
        format.setInteger(
            key,
            runCatching { keepLimitsAboveSize(format, key, value) }.getOrDefault(value),
        )
    }

    // Returns the value to store under key, raising the matching max-* key first if needed.
    private fun keepLimitsAboveSize(format: MediaFormat, key: String, value: Int): Int {
        val size = SIZE_OF_LIMIT[key]
        if (size != null) {
            return if (format.containsKey(size)) maxOf(value, format.getInteger(size)) else value
        }
        val limit = LIMIT_OF_SIZE[key]
        if (limit != null && format.containsKey(limit) && format.getInteger(limit) < value) {
            format.setInteger(limit, value)
        }
        return value
    }
}
