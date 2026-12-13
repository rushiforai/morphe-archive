/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/setup/InstagramSetupPatches.kt
// Kotlin / Morphe Patcher / 3 Clean-Room Instagram Setup & Packaging patches (default = false)

package app.zaxor.patches.instagram.setup

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETUP
import app.zaxor.patches.instagram.shared.InstagramConstants.CLONE_PACKAGE_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.PACKAGE_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import org.w3c.dom.Element

private val instagramCloneManifestPatch = resourcePatch {
    val clonePackageOption = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_INSTAGRAM,
        title = "Clone package name",
        description = "Package name for side-by-side Instagram X0R installation.",
    )
    execute {
        val targetPkg = clonePackageOption.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_INSTAGRAM
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", targetPkg)
            manifest.removeAttribute("android:isSplitRequired")
            manifest.removeAttribute("android:requiredSplitTypes")
            manifest.removeAttribute("android:splitTypes")
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "application") {
                    el.setAttribute("android:label", "Instagram X0R")
                    el.removeAttribute("android:isSplitRequired")
                }
                if (el.tagName == "meta-data") {
                    val mName = el.getAttribute("android:name")
                    if (mName == "com.android.vending.splits.required" || mName == "com.android.vending.splits") {
                        toRemove += el
                    }
                }
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    val rewritten = auth.split(";").joinToString(";") { seg ->
                        val s = seg.trim()
                        when {
                            s.contains(PACKAGE_INSTAGRAM) -> s.replace(PACKAGE_INSTAGRAM, targetPkg)
                            s.startsWith("com.instagram.") -> s.replaceFirst("com.instagram.", "$targetPkg.")
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_INSTAGRAM.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_INSTAGRAM, targetPkg))
                    } else if (perm.startsWith("com.instagram.")) {
                        el.setAttribute("android:name", perm.replaceFirst("com.instagram.", "$targetPkg."))
                    }
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}

@Suppress("unused")
val instagramClonePackagePatch = bytecodePatch(
    name = "Instagram Side-by-Side Clone Package",
    description = "Renames package & authorities to com.instagram.android.x0r ('Instagram X0R') so you can install alongside stock Instagram.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, instagramCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.CLONE_PACKAGE) }
}

private val instagramCustomNameManifestPatch = resourcePatch {
    val appNameOption = stringOption(
        key = "appName",
        default = "Instagram X0R",
        title = "Custom app name",
        description = "Launcher display name for Instagram.",
    )
    execute {
        val label = appNameOption.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Instagram X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val instagramCustomAppNamePatch = bytecodePatch(
    name = "Instagram custom app name",
    description = "Changes Instagram's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, instagramCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_APP_NAME) }
}

private val instagramPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val instagramPlayStoreUpdateShieldPatch = bytecodePatch(
    name = "Instagram Play Store update shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Instagram.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, instagramPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.PLAY_STORE_UPDATE_SHIELD) }
}
