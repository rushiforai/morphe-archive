/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/CustomAppNamePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Opt-in custom launcher app label for Locket

package app.zaxor.patches.locket.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import org.w3c.dom.Element

/**
 * Sets a custom launcher display name on `AndroidManifest.xml`'s `<application android:label>`
 * without altering the package name or breaking Firebase requests. Opt-in (`default = false`).
 */
@Suppress("unused")
val customAppNamePatch = patch(
    name = "Locket custom app name",
    description = "[Opt-In] • Changes Locket's home-screen launcher label (e.g. Locket Aurora / Locket Gold) without changing package ID",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val appName by stringOption(
        key = "appName",
        default = "Locket Aurora",
        title = "Launcher app name",
        description = "Custom display name shown under the Locket icon on your home screen.",
        required = true,
    ) { value -> !value.isNullOrBlank() && value.trim().length <= 40 }

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "",
        title = "Side-by-side clone package ID",
        description = "Optional package name (e.g. com.locket.Locket.x0r) to install a second Locket instance beside stock Locket. Leave blank to keep com.locket.Locket.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_APP_NAME)

        val resolved = appName?.trim()
            ?.takeIf { it.isNotEmpty() && it.length <= 40 }
            ?: throw PatchException("App name must be between 1 and 40 characters.")
        val targetClonePkg = clonePackageName?.trim()?.takeIf { it.isNotEmpty() }
        if (targetClonePkg != null && !Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$").matches(targetClonePkg)) {
            throw PatchException("Invalid Android clone package name: $targetClonePkg")
        }

        document("AndroidManifest.xml").use { manifest ->
            val rootEl = manifest.documentElement
            val origPkg = "com.locket.Locket"
            if (targetClonePkg != null && targetClonePkg != origPkg) {
                rootEl.setAttribute("package", targetClonePkg)
                rootEl.removeAttribute("android:isSplitRequired")
                rootEl.removeAttribute("android:requiredSplitTypes")
                rootEl.removeAttribute("android:splitTypes")
                val allNodes = manifest.getElementsByTagName("*")
                val toRemove = mutableListOf<Element>()
                for (i in 0 until allNodes.length) {
                    val el = allNodes.item(i) as? Element ?: continue
                    if (el.tagName == "application") {
                        el.removeAttribute("android:isSplitRequired")
                    }
                    if (el.tagName in listOf("activity", "activity-alias", "service", "receiver", "provider")) {
                        val compName = el.getAttribute("android:name")
                        if (compName.startsWith(".")) {
                            el.setAttribute("android:name", "$origPkg$compName")
                        }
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
                                s.contains(origPkg) -> s.replace(origPkg, targetClonePkg)
                                s.isNotEmpty() -> "$targetClonePkg.auth.$s"
                                else -> s
                            }
                        }
                        el.setAttribute("android:authorities", rewritten)
                    }
                    if (el.tagName == "permission" || el.tagName == "uses-permission") {
                        val perm = el.getAttribute("android:name")
                        if (perm.startsWith("$origPkg.")) {
                            el.setAttribute("android:name", perm.replaceFirst(origPkg, targetClonePkg))
                        }
                    }
                }
                for (el in toRemove) el.parentNode?.removeChild(el)
            }

            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")
            application.setAttribute("android:label", resolved)
            // Also rewrite explicit android:label on launcher <activity> and <activity-alias> entries
            // so custom app icons / launchers never display the stock "Locket" label instead.
            for (tag in listOf("activity", "activity-alias")) {
                val nodes = application.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    if (el.hasAttribute("android:label")) {
                        el.setAttribute("android:label", resolved)
                    }
                }
            }
        }
    }
}
