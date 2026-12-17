/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosWave26SignatureApexPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room Wave 26 Signature Exclusive Photos Patches

package app.zaxor.patches.photos.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied

@Suppress("unused")
val photosImmichWebdavNasBridgePatch = bytecodePatch(
    name = "Immich & WebDAV local NAS backup bridge",
    description = "Checks the saved endpoint format and selects Immich or WebDAV locally. This preview does not upload or back up photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.IMMICH_WEBDAV_NAS_BRIDGE)
    }
}
