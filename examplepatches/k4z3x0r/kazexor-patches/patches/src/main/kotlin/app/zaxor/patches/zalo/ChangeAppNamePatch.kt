/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

@Suppress("unused")
val changeAppNamePatch = patch(
    name = "Change app name",
    description = "Changes Zalo's launcher display name (for example 'Zalo X0R') without cloning the package.",
    default = false,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    val appName by stringOption(
        key = "appName",
        default = "Zalo X0R",
        title = "Launcher app name",
        description = "Custom home-screen display name for Zalo.",
        required = true,
    ) { value ->
        val trimmed = value?.trim().orEmpty()
        trimmed.isNotEmpty() && trimmed.length <= 40 &&
            !trimmed.startsWith("@") && !trimmed.startsWith("?") &&
            trimmed.none { ch ->
                ch.isISOControl() || ch == '\u200E' || ch == '\u200F' || ch == '\u061C' ||
                    ch in '\u202A'..'\u202E' || ch in '\u2066'..'\u2069'
            }
    }

    execute {
        val resolved = appName?.trim().orEmpty()
        if (resolved.isEmpty() || resolved.length > 40 || resolved.startsWith("@") || resolved.startsWith("?")) {
            throw PatchException("Launcher app name must be 1..40 safe literal characters.")
        }
        registerApplied(PatchId.CHANGE_APP_NAME, mapOf("appName" to resolved), selfReportedHook = true)
    }

    // Run in finalize so CustomAppIconPatch's generated launcher activity-aliases inherit the new label too.
    finalize {
        val resolved = appName?.trim().orEmpty()
        document("AndroidManifest.xml").use { doc ->
            val elements = doc.getElementsByTagName("*")
            var updated = 0
            for (index in 0 until elements.length) {
                val element = elements.item(index) as Element
                val isLauncherActivity = element.tagName == "activity" &&
                    element.getElementsByTagName("intent-filter").let { filters ->
                        (0 until filters.length).any { fi ->
                            val categories = (filters.item(fi) as Element).getElementsByTagName("category")
                            (0 until categories.length).any { ci ->
                                (categories.item(ci) as Element).getAttribute("android:name") ==
                                    "android.intent.category.LAUNCHER"
                            }
                        }
                    }
                if (element.tagName == "application" || element.tagName == "activity-alias" || isLauncherActivity) {
                    element.setAttribute("android:label", resolved)
                    updated++
                }
            }
            if (updated == 0) {
                throw PatchException("AndroidManifest.xml missing <application> / launcher entries")
            }
        }
    }
}
