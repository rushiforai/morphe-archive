/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.linkedin.patches.theme

import app.linkedin.patches.shared.Constants.COMPATIBILITY_LINKEDIN
import app.linkedin.patches.shared.settingsPatch
import app.loki.patches.universal.menuFlagPatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

/** The extension ships no manifest entries: this one starts the glass with the app. */
private val glassProviderPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val pkg = manifest.documentElement.getAttribute("package")
            val provider = manifest.createElement("provider")
            provider.setAttribute("android:name", "app.loki.extension.GlassProvider")
            provider.setAttribute("android:authorities", "$pkg.loki.glass")
            provider.setAttribute("android:exported", "false")
            manifest.getElementsByTagName("application").item(0).appendChild(provider)
        }
    }
}

@Suppress("unused")
val linkedInLiquidGlassPatch = bytecodePatch(
    name = "Liquid Glass",
    description = "The bottom bar floats as glass that blurs and bends the feed behind it, shrinks on scroll, with sliders.",
    default = false,
) {
    category("Appearance")
    compatibleWith(COMPATIBILITY_LINKEDIN)
    dependsOn(settingsPatch, glassProviderPatch, menuFlagPatch("app.loki.menu.liquidglass"))
}
