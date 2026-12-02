/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.nav

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.fantalab.patches.hbc.HbcV96Patcher
import io.github.fantalab.patches.shared.COMPATIBILITY

/**
 * Removes the floating Manager entry from the bottom navigation. The button is a React
 * component; returning `null` from it leaves the four tabs in place.
 */
val hideManagerButtonPatch = patch(
    name = "Hide Manager button",
    description = "Removes the floating FLM button from the bottom-right corner of the FantaLab " +
        "main screens.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)

    execute {
        val bundle = resourceFile("assets/index.android.bundle")
        val original = bundle.readBytes()
        val patched = HbcV96Patcher.patch(
            original,
            HbcV96Patcher.HbcOptions(hideManagerButton = true),
        )
        check(patched.size == original.size) {
            "The Hermes patcher changed the bundle size (${original.size} -> ${patched.size})"
        }
        bundle.writeBytes(patched)
        println("  [hbc] patched ${patched.size} bytes of assets/index.android.bundle")
    }
}
