/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Quick Settings tile.

package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import org.w3c.dom.Element

private const val TILE_CLASS = "me.toidicakhia.extension.locket.tile.LocketSnapTile"

private val quickSettingsTileResourcePatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")

            val existingServices = manifest.getElementsByTagName("service")
            val alreadyDeclared = (0 until existingServices.length).any { i ->
                (existingServices.item(i) as? Element)?.getAttribute("android:name") == TILE_CLASS
            }
            if (alreadyDeclared) return@use

            val service = manifest.createElement("service")
            service.setAttribute("android:name", TILE_CLASS)
            service.setAttribute("android:exported", "true")
            service.setAttribute("android:icon", "@android:drawable/ic_menu_camera")
            service.setAttribute("android:label", "Locket Snap")
            service.setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")

            val intentFilter = manifest.createElement("intent-filter")
            val action = manifest.createElement("action")
            action.setAttribute("android:name", "android.service.quicksettings.action.QS_TILE")
            intentFilter.appendChild(action)
            service.appendChild(intentFilter)
            application.appendChild(service)
        }
        // 🐉 quick-settings-tile-1f3bc8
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
val locketQuickSettingsTilePatch = patch(name = "Quick Settings tile",
    description = "Registers a Quick Settings 'Locket Snap' tile that opens the camera.", default = true) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.SYSTEM)
    dependsOn(quickSettingsTileResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
    }
}
