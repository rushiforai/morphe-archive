package io.github.kvmy666.gboardplus.extension

/**
 * Pure JVM sizing/clamping logic for the extension. No Android imports.
 */
object ExtensionPolicy {
    @JvmStatic
    fun toolbarHeightPx(enterKeyHeightPx: Int, multiplier: Float): Int {
        if (enterKeyHeightPx <= 0 || multiplier <= 0f) {
            return 0
        }
        val scaled = (enterKeyHeightPx * multiplier).toInt()
        return if (scaled < 1) 1 else scaled
    }

    @JvmStatic
    fun clampCursor(target: Int, length: Int): Int {
        if (length <= 0) {
            return 0
        }
        if (target < 0) {
            return 0
        }
        if (target > length) {
            return length
        }
        return target
    }
}
