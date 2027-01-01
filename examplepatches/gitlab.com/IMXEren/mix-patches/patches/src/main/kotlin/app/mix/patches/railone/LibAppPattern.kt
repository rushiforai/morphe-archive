/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.railone

import app.mix.patches.railone.shared.Constants.ARM64_LIBAPP_PATH

internal fun findUniquePattern(bytes: ByteArray, pattern: ByteArray, label: String): Int {
    require(pattern.isNotEmpty()) { "empty pattern for $label" }
    var found = -1
    outer@ for (index in 0..bytes.size - pattern.size) {
        for (offset in pattern.indices) {
            if (bytes[index + offset] != pattern[offset]) continue@outer
        }
        require(found < 0) { "Multiple matches for $label in $ARM64_LIBAPP_PATH" }
        found = index
    }
    require(found >= 0) { "No match for $label in $ARM64_LIBAPP_PATH" }
    return found
}
