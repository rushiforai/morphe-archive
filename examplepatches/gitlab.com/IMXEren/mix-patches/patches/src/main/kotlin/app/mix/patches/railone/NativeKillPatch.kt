/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.railone

import app.mix.native.executeNative
import app.mix.patches.railone.shared.Constants.COMPATIBILITY_RAILONE
import app.morphe.patcher.patch.patch

@Suppress("unused")
val neutralizeNativeKillPatch = patch(
    name = "Disable native kill checks",
    description = "Disables native data-wipe, anti-Frida, and crash routines in RailOne.",
) {
    compatibleWith(COMPATIBILITY_RAILONE)

    executeNative(ZMAFCCXQ, XZGZORUC) {
        requireNotNull(library(ZMAFCCXQ)).stringDecoder = xorStringDecoder(0x80)
        requireNotNull(library(XZGZORUC)).stringDecoder = xorStringDecoder(0x7E)

        listOf(
            ZmafccxqWipeFingerprint.match(this),
            ZmafccxqSignatureWipeFingerprint.match(this),
            ZmafccxqFdScanFingerprint.match(this),
            ZmafccxqTaskScanFingerprint.match(this),
            XzgzorucWipeFingerprint.match(this),
            XzgzorucKillDispatcherFingerprint.match(this),
        ).forEach { match ->
            match.function.returnEarly()
        }
    }
}
