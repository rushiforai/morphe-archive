/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.fantalab.patches.hbc.HbcV96Patcher
import io.github.fantalab.patches.shared.COMPATIBILITY

/**
 * Patches `lockState`, the premium selectors and the module-local boolean lock readers in
 * `assets/index.android.bundle`. Those functions only decide what the UI shows, so opening them
 * unlocks the gated screens while the API and server checks stay in place.
 */
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the client-side premium gates of FantaLab Manager: the data tables " +
        "that the app hides behind its `locks` map and the Redux premium selectors. Server " +
        "entitlements and server-side operations are untouched.",
) {
    compatibleWith(COMPATIBILITY)

    execute {
        val bundle = resourceFile("assets/index.android.bundle")
        val original = bundle.readBytes()
        val patched = HbcV96Patcher.patch(
            original,
            HbcV96Patcher.HbcOptions(unlockPremium = true),
        )
        check(patched.size == original.size) {
            "The Hermes patcher changed the bundle size (${original.size} -> ${patched.size})"
        }
        bundle.writeBytes(patched)
        println("  [hbc] patched ${patched.size} bytes of assets/index.android.bundle")
    }
}
