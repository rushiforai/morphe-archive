/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/StorageArtworkCleanerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Symlink-safe artwork cache cleaner preserving DRM & offline downloads

package app.zaxor.patches.netflix.appearance

import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.morphe.patcher.patch.patch

@Suppress("unused")
val storageArtworkCleanerPatch = patch(
    name = "Artwork Cache Cleaner & Error 12001 Fix",
    description = "Symlink-safe artwork cache cleaner preserving DRM & offline downloads, plus 1-tap Soft Reload for Error 12001.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.STORAGE_ARTWORK_CLEANER)
        ensureApplicationOnCreateHooked()
    }
}
