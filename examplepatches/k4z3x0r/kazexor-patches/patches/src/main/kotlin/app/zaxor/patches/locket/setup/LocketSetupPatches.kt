/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/setup/LocketSetupPatches.kt
// Kotlin / Morphe Patcher 2.7 / Core & System patches for Locket 2.6.0

package app.zaxor.patches.locket.setup

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CORE_HUB
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.settings.locketConfigReaderPatch
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val locketUpdateBypassPatch = bytecodePatch(
    name = "Locket Forced-Update Bypass",
    description = "Skips mandatory version-wall prompts on patched Locket builds so updates never lock out the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.UPDATE_BYPASS)
    }
}

@Suppress("unused")
val locketEmailLoginUnlockerPatch = bytecodePatch(
    name = "Locket Email Sign-In Unlocker",
    description = "Keeps direct Email sign-in visible alongside phone authentication on Locket login screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.EMAIL_LOGIN)
    }
}

@Suppress("unused")
val locketLiveFlagLabPatch = bytecodePatch(
    name = "Locket Live Flag Lab",
    description = "Adjusts supported camera, history and widget display flags locally when Locket next reads them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FLAG_LAB)
    }
}

private val locketMultiWindowManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val apps = manifest.getElementsByTagName("application")
            for (i in 0 until apps.length) {
                (apps.item(i) as? Element)?.setAttribute("android:resizeableActivity", "true")
            }
            val activities = manifest.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                act.setAttribute("android:resizeableActivity", "true")
                if (act.hasAttribute("android:maxAspectRatio")) {
                    act.removeAttribute("android:maxAspectRatio")
                }
            }
        }
    }
}

@Suppress("unused")
val locketMultiWindowModePatch = bytecodePatch(
    name = "Locket Multi-Window & Foldable Mode",
    description = "Enables Android split-screen, freeform windows, and compact foldable layouts across all Locket activities.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CORE_HUB)
    dependsOn(locketAuroraHubPatch, locketMultiWindowManifestPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.MULTI_WINDOW)
    }
}
