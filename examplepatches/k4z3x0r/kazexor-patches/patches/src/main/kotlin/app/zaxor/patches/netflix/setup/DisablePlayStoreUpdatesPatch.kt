/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/setup/DisablePlayStoreUpdatesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Prevent Google Play Store from auto-overwriting patched APK

package app.zaxor.patches.netflix.setup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETUP
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val disablePlayStoreUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Bumps AndroidManifest versionCode by +10,000,000 so Google Play Store never silently overwrites your patched Netflix APK. [Patch-time]",
    default = false,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val versionCodeOffset by intOption(
        key = "versionCodeOffset",
        default = 10_000_000,
        values = mapOf(
            "+10,000,000 (Recommended)" to 10_000_000,
            "+100,000,000" to 100_000_000,
            "Max (2,147,483,647)" to Int.MAX_VALUE,
        ),
        title = "versionCode offset",
        description = "Amount added to AndroidManifest android:versionCode (capped at Int.MAX_VALUE).",
        required = true,
    ) { it != null && it > 0 }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_PLAY_STORE_UPDATES)

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("Netflix: AndroidManifest.xml missing root <manifest> element.")
            val raw = root.getAttribute("android:versionCode")
            val current = raw.toLongOrNull()
                ?: throw PatchException("Netflix: AndroidManifest.xml has non-numeric android:versionCode '$raw'.")
            val offset = (versionCodeOffset ?: 10_000_000).toLong()
            val bumped = if (offset >= Int.MAX_VALUE.toLong()) {
                Int.MAX_VALUE.toLong()
            } else {
                minOf(Int.MAX_VALUE.toLong(), current + offset)
            }
            root.setAttribute("android:versionCode", bumped.toString())
        }
    }
}
