/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/appearance/LocketAppearancePatches.kt
// Kotlin / Morphe Patcher 2.7 / Appearance & Performance patches (5 patches) for Locket 2.6.0

package app.zaxor.patches.locket.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketConstants.PACKAGE_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installHapticsMuteHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import org.w3c.dom.Document
import org.w3c.dom.Element

@Suppress("unused")
val locketAmoledBackdropPatch = bytecodePatch(
    name = "Locket AMOLED & Glass Backdrop Studio",
    description = "Applies pure OLED black system bars, frosted glass surfaces, and custom gold/accent palettes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AMOLED_THEME)
    }
}

@Suppress("unused")
val locketGlobalCustomFontPatch = bytecodePatch(
    name = "Locket Global Custom Font Studio",
    description = "Applies custom .ttf/.otf typefaces and live font scaling across Locket screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CUSTOM_FONT)
    }
}

@Suppress("unused")
val locketHighRefreshAwakePatch = bytecodePatch(
    name = "Locket 120Hz Refresh & Awake Engine",
    description = "Locks preferred high display refresh rates, keeps the screen awake on camera, and optionally mutes haptics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.REFRESH_AWAKE)
        installHapticsMuteHook()
    }
}

@Suppress("unused")
val locketWifiAutoplayStoragePatch = bytecodePatch(
    name = "Locket Wi-Fi Autoplay & Storage Guard",
    description = "Defers heavy HD uploads/autoplay to Wi-Fi and provides 1-tap Coil 3 cache cleanup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AUTOPLAY_STORAGE)
    }
}

@Suppress("unused")
val locketCustomLauncherLabelPatch = resourcePatch(
    name = "Locket Custom Launcher Label",
    description = "Changes the launcher label while preserving Locket’s package for sign-in. A differently signed APK cannot update the Play Store installation.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = PACKAGE_LOCKET,
        title = "Package mode",
        description = "Keep com.locket.Locket for sign-in. The diagnostic mode creates an isolated .x0r build without working sign-in on 2.6.2.",
        required = true,
    ) { it == PACKAGE_LOCKET || it == "diagnostic" || it == "$PACKAGE_LOCKET.x0r" }

    val customLabel by stringOption(
        key = "customLabel",
        default = "Locket X0R",
        title = "Launcher label",
        description = "Custom application name displayed under the Locket icon on your launcher.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        val label = customLabel?.trim().takeUnless { it.isNullOrEmpty() } ?: "Locket X0R"
        document("AndroidManifest.xml").use { doc ->
            val mode = clonePackageName ?: PACKAGE_LOCKET
            val diagnostic = mode == "diagnostic"
            applyLocketLauncherLabel(doc, label, if (diagnostic) "$PACKAGE_LOCKET.x0r" else mode, diagnostic)
        }
    }
}

internal fun applyLocketLauncherLabel(doc: Document, label: String, target: String, diagnostic: Boolean) {
    require(doc.documentElement.getAttribute("package") == PACKAGE_LOCKET)
    require(target == if (diagnostic) "$PACKAGE_LOCKET.x0r" else PACKAGE_LOCKET) {
        "Locket 2.6.2 sign-in is unavailable under .x0r. Keep com.locket.Locket or choose diagnostic for UI tests."
    }
    val app = requireNotNull(doc.getElementsByTagName("application").item(0) as? Element)
    app.setAttribute("android:label", label)
    val aliases = app.getElementsByTagName("activity-alias")
    for (i in 0 until aliases.length) {
        val alias = aliases.item(i) as Element
        val categories = alias.getElementsByTagName("category")
        if ((0 until categories.length).any {
                (categories.item(it) as Element).getAttribute("android:name") == "android.intent.category.LAUNCHER"
            }) {
            alias.setAttribute("android:label", label)
        }
    }
    if (!diagnostic) return
    doc.documentElement.setAttribute("package", target)
    val elements = doc.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        val attribute = when (element.tagName) {
            "provider" -> "android:authorities"
            "permission", "uses-permission", "activity-alias" -> "android:name"
            else -> continue
        }
        val value = element.getAttribute(attribute)
        if (value.startsWith("$PACKAGE_LOCKET.")) {
            element.setAttribute(attribute, target + value.removePrefix(PACKAGE_LOCKET))
        }
    }
}
