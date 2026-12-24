/*
 * Original work Copyright © 2026 hxreborn (GPL-3.0-only)
 * https://github.com/hxreborn/morphe-patches
 * Modified for DarkBytePatches structure.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.darkbyte.patches.shared.misc.pairip

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.darkbyte.patches.shared.Constants.HINDUCALENDAR_COMPATIBILITY

val removePairipProtectionPatch: Patch = patch {
    compatibleWith(HINDUCALENDAR_COMPATIBILITY)

    execute {
        if (classDefByOrNull(LICENSE_CLIENT_CLASS) == null) return@execute

        InitializeLicenseCheckFingerprint.matchSingle().method.returnEarly()
    }
}
