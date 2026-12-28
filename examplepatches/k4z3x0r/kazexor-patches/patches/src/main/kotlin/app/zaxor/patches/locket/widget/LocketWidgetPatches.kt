/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/widget/LocketWidgetPatches.kt
// Kotlin / Morphe Patcher 2.7 / Home Widget & Packaging patches (4 patches) for Locket 2.6.0

package app.zaxor.patches.locket.widget

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_WIDGET
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketConstants.PACKAGE_LOCKET
import app.zaxor.patches.locket.shared.LocketConstants.QUICK_TILE_SERVICE_CLASS
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import app.zaxor.patches.locket.shared.installWidgetImageStyling
import app.zaxor.patches.locket.shared.installWidgetUpdates
import app.zaxor.patches.locket.shared.installWidgetFrameScope
import org.w3c.dom.Element

internal val widgetScope = bytecodePatch {
    dependsOn(locketAuroraHubPatch)
    execute { installWidgetFrameScope() }
}

internal val widgetUpdates = bytecodePatch {
    dependsOn(locketAuroraHubPatch)
    execute { installWidgetUpdates() }
}

@Suppress("unused")
val locketWidgetBatteryGuardPatch = bytecodePatch(
    name = "Locket Widget Refresh & Battery Guard",
    description = "Limit repeated updates separately for each home widget while battery saver is active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGET)
    dependsOn(widgetUpdates)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_BATTERY)
    }
}

@Suppress("unused")
val locketWidgetMinimalPrivacyPatch = bytecodePatch(
    name = "Locket Private Widget Placeholder",
    description = "Replace the next widget update with a private placeholder until disabled and refreshed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGET)
    dependsOn(widgetUpdates)
    execute {
        markLocketFeatureApplied(LocketFeatureId.WIDGET_PRIVACY)
    }
}

@Suppress("unused")
val locketWidgetImageStylingPatch = bytecodePatch(
    name = "Locket Widget Image Styling",
    description = "Round widget photo corners or dim photos at night on their next update.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(
            version = "2.6.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688),
            minSdk = 32,
        )),
    ))
    category(CATEGORY_WIDGET)
    dependsOn(widgetScope)
    execute {
        installWidgetImageStyling()
        markLocketFeatureApplied(LocketFeatureId.WIDGET_IMAGE_STYLE)
    }
}

private val locketQuickTileManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val services = appNode.getElementsByTagName("service")
            for (i in 0 until services.length) {
                val el = services.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == QUICK_TILE_SERVICE_CLASS) return@use
            }
            val svc = doc.createElement("service")
            svc.setAttribute("android:name", QUICK_TILE_SERVICE_CLASS)
            svc.setAttribute("android:exported", "true")
            svc.setAttribute("android:label", "Locket X0R")
            svc.setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.service.quicksettings.action.QS_TILE")
            filter.appendChild(action)
            svc.appendChild(filter)
            appNode.appendChild(svc)
        }
    }
}

@Suppress("unused")
val locketQuickTileLauncherPatch = bytecodePatch(
    name = "Locket Quick Tile & Shortcut Launcher",
    description = "Registers a Quick Settings tile and dynamic launcher shortcut for 1-tap Locket Aurora Hub access.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGET)
    dependsOn(locketAuroraHubPatch, locketQuickTileManifestPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.QUICK_TILE)
    }
}

@Suppress("unused")
val locketPlayStoreUpdateShieldPatch = resourcePatch(
    name = "Locket Play Store Update Shield",
    description = "Raises the APK version code to discourage automatic replacement by the Play Store.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGET)
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement ?: return@use
            manifest.setAttribute("android:versionCode", "2147483647")
        }
    }
}
