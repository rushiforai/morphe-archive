/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/ThermalPlaybackGovernorPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Thermal-aware UI refresh governor during playback (Wave V)

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val thermalPlaybackGovernorPatch = bytecodePatch(
    name = "Thermal-aware UI refresh governor during playback",
    description = "Monitors Android thermal status during playback and steps UI display refresh down to 60Hz under moderate+ thermal load to preserve battery and smooth Widevine L1 decoding, restoring automatically when cool or OFF. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.NF_THERMAL_PLAYBACK_GOVERNOR)
        ensureApplicationOnCreateHooked()
    }
}
