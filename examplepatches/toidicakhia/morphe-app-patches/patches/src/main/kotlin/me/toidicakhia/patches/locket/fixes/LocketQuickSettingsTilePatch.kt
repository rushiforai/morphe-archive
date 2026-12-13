package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val TILE_CLASS = "me.toidicakhia.extension.locket.tile.LocketSnapTile"

private val quickSettingsTileResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")

            val service = manifest.createElement("service")
            service.setAttribute("android:name", TILE_CLASS)
            service.setAttribute("android:exported", "true")
            service.setAttribute("android:icon", "@android:drawable/ic_menu_camera")
            service.setAttribute("android:label", "Locket Snap")
            service.setAttribute(
                "android:permission",
                "android.permission.BIND_QUICK_SETTINGS_TILE"
            )

            val intentFilter = manifest.createElement("intent-filter")
            val action = manifest.createElement("action")
            action.setAttribute(
                "android:name",
                "android.service.quicksettings.action.QS_TILE"
            )
            intentFilter.appendChild(action)
            service.appendChild(intentFilter)
            application.appendChild(service)
        }
    }
}

/**
 * Registers a Quick Settings "Locket Snap" tile that opens the camera.
 * The tile service lives in the extension; it is declared here in the
 * manifest. Add it from the Quick Settings edit panel.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketQuickSettingsTilePatch = bytecodePatch(
    name = "Quick Settings tile",
    description = "Registers a Quick Settings 'Locket Snap' tile that opens the camera.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.SYSTEM)
    dependsOn(quickSettingsTileResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Manifest-only feature; the tile service ships in the extension.
    }
}
