/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/appearance/LocketAppearancePatches.kt
// Kotlin / Morphe Patcher 2.7 / Independent Appearance & Performance patches (5 patches) for Locket 2.6.0

package app.zaxor.patches.locket.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installHapticsMuteHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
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
    description = "Changes Locket's home-screen launcher label at patch time.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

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
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}
