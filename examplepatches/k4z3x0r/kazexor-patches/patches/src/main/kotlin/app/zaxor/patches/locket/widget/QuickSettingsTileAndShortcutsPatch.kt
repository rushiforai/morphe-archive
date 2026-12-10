/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/widget/QuickSettingsTileAndShortcutsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Non-root Android Quick Settings 'Locket Snap' Tile & 4 Dynamic Launcher Shortcuts

package app.zaxor.patches.locket.widget

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_QUICK_SNAP_TILE_SERVICE_NAME
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.ensureQuickSettingsTileService
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Registers a 100% non-root Android Quick Settings `TileService` (`Locket Snap`) in
 * `AndroidManifest.xml` using Locket's monochrome vector `@drawable/ic_locket_logomark`, and
 * unlocks 4 dynamic Android launcher app-icon shortcuts (Quick Camera, History, Chat, Locket X0R)
 * with direct deep-link tab routing.
 */
@Suppress("unused")
val quickSettingsTileAndShortcutsPatch = patch(
    name = "Quick Settings tile & launcher shortcuts",
    description = "Registers a non-root Android Quick Settings 'Locket Snap' tile in the status shade and 4 app-icon long-press shortcuts (Quick Camera, History, Chat, Locket Settings). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.QUICK_TILE_SHORTCUTS)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureQuickSettingsTileService(
                serviceName = LOCKET_QUICK_SNAP_TILE_SERVICE_NAME,
                label = "Locket Snap",
                iconRes = "@drawable/ic_locket_logomark",
            )
        }
    }
}
