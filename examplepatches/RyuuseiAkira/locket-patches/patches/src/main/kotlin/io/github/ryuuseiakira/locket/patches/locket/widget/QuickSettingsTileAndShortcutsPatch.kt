// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/widget/QuickSettingsTileAndShortcutsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Non-root Android Quick Settings 'Locket Snap' Tile & 4 Dynamic Launcher Shortcuts
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Quick Settings TileService & dynamic launcher shortcuts concept)

package io.github.ryuuseiakira.locket.patches.locket.widget

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_QUICK_SNAP_TILE_SERVICE_NAME
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.ensureQuickSettingsTileService
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: `AndroidManifest.xml` (`<service>` entry for `LocketQuickSnapTileService` using
 * `@drawable/media3_icon_heart_filled`), `MainActivity.onNewIntent(Intent)` (wired in base dependency
 * `locketSettingsMenuPatch` -> `LocketShortcutsManager.handleLaunchIntent`), and dynamic
 * `ShortcutManager` registration inside extension init.
 * Mechanism: Adds a non-root Quick Settings "Locket Snap" tile in Android's status shade and 4
 * launcher app-icon long-press shortcuts (Quick Camera, History, Chat, Akira Patches Settings)
 * supporting both cold-start and warm-start delivery.
 * Constraint: Live toggleable in Akira Patches Settings.
 */
@Suppress("unused")
val quickSettingsTileAndShortcutsPatch = patch(
    name = "Quick Settings tile & launcher shortcuts",
    description = "Registers a non-root Android Quick Settings 'Locket Snap' tile in the status shade and 4 app-icon long-press shortcuts (Quick Camera, History, Chat, Akira Patches Settings). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.QUICK_TILE_SHORTCUTS)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureQuickSettingsTileService(
                serviceName = LOCKET_QUICK_SNAP_TILE_SERVICE_NAME,
                label = "Locket Snap",
                iconRes = "@drawable/media3_icon_heart_filled",
            )
        }
    }
}
