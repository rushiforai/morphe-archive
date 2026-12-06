/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.ultra

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

val syncUltraPatch = patch(
    name = "Unlock Sync Ultra",
    description = "Unlocks Sync Ultra Lifetime.",
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        UltraHelperFingerprint.method.returnEarly(true)
        SyncUltraSubTypeFingerprint.method.returnEarly("Sync Ultra Lifetime")
        UltraLifetimeFingerprint.method.returnEarly(true)
    }
}
