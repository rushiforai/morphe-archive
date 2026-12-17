/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/setup/FbLiteSetupPatches.kt
// Kotlin / Morphe Patcher / 3 Clean-Room Facebook Lite Setup & Packaging patches (default = false)

package app.zaxor.patches.fblite.setup

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.fblite.settings.fbLiteSettingsHubPatch
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_SETUP
import app.zaxor.patches.fblite.shared.FbLiteConstants.CLONE_PACKAGE_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPATIBILITY_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.EXTENSION_FILE
import app.zaxor.patches.fblite.shared.FbLiteConstants.PACKAGE_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import app.zaxor.patches.fblite.shared.markFbLiteFeatureApplied
import org.w3c.dom.Element

private val fbLiteCloneManifestPatch = resourcePatch {
    val clonePackageOption = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_FBLITE,
        title = "Clone package name",
        description = "Package name for side-by-side Facebook Lite X0R installation.",
    )
    execute {
        val targetPkg = clonePackageOption.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_FBLITE
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val oldPkg = manifest.getAttribute("package").takeIf { it.isNotEmpty() } ?: PACKAGE_FBLITE
            manifest.setAttribute("package", targetPkg)
            manifest.removeAttribute("android:isSplitRequired")
            manifest.removeAttribute("android:requiredSplitTypes")
            manifest.removeAttribute("android:splitTypes")
            val componentTags = setOf("application", "activity", "activity-alias", "service", "receiver", "provider")
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                // Issue #240: Qualify relative component class names before/after package rename so
                // internal activities/services/receivers never throw ClassNotFoundException after login.
                if (el.tagName in componentTags) {
                    val rawName = el.getAttribute("android:name")
                    if (rawName.isNotEmpty()) {
                        val qualified = when {
                            rawName.startsWith(".") -> "$oldPkg$rawName"
                            !rawName.contains('.') -> "$oldPkg.$rawName"
                            else -> rawName
                        }
                        if (qualified != rawName) {
                            el.setAttribute("android:name", qualified)
                        }
                    }
                    if (el.tagName == "activity-alias") {
                        val rawTarget = el.getAttribute("android:targetActivity")
                        if (rawTarget.isNotEmpty()) {
                            val qTarget = when {
                                rawTarget.startsWith(".") -> "$oldPkg$rawTarget"
                                !rawTarget.contains('.') -> "$oldPkg.$rawTarget"
                                else -> rawTarget
                            }
                            if (qTarget != rawTarget) {
                                el.setAttribute("android:targetActivity", qTarget)
                            }
                        }
                    }
                }
                if (el.tagName == "application") {
                    el.setAttribute("android:label", "Facebook Lite X0R")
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
                            s.contains(PACKAGE_FBLITE) -> s.replace(PACKAGE_FBLITE, targetPkg)
                            s.startsWith("com.facebook.lite.") -> s.replaceFirst("com.facebook.lite.", "$targetPkg.")
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_FBLITE.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_FBLITE, targetPkg))
                    }
                }
                // Issue #240: Relocate component permission & process attributes scoped to com.facebook.lite.*
                // (including Android 13/14 DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION) to avoid SecurityException after login.
                for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                    val pVal = el.getAttribute(attr)
                    if (pVal.startsWith("$PACKAGE_FBLITE.")) {
                        el.setAttribute(attr, pVal.replaceFirst(PACKAGE_FBLITE, targetPkg))
                    }
                }
                val proc = el.getAttribute("android:process")
                if (proc.startsWith("$PACKAGE_FBLITE:") || proc == PACKAGE_FBLITE) {
                    el.setAttribute("android:process", proc.replaceFirst(PACKAGE_FBLITE, targetPkg))
                }
                val affinity = el.getAttribute("android:taskAffinity")
                if (affinity.startsWith("$PACKAGE_FBLITE.") || affinity == PACKAGE_FBLITE) {
                    el.setAttribute("android:taskAffinity", affinity.replaceFirst(PACKAGE_FBLITE, targetPkg))
                }
                if (el.tagName == "category" && el.getAttribute("android:name") == PACKAGE_FBLITE) {
                    el.setAttribute("android:name", targetPkg)
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}

@Suppress("unused")
val fbLiteClonePackagePatch = bytecodePatch(
    name = "Facebook Lite Side-by-Side Clone Package",
    description = "Renames package & authorities to com.facebook.lite.x0r ('Facebook Lite X0R') so you can install alongside stock Facebook Lite.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SETUP)
    dependsOn(fbLiteSettingsHubPatch, fbLiteCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.CLONE_PACKAGE) }
}

private val fbLiteCustomNameManifestPatch = resourcePatch {
    val appNameOption = stringOption(
        key = "appName",
        default = "Facebook Lite X0R",
        title = "Custom app name",
        description = "Launcher display name for Facebook Lite.",
    )
    execute {
        val label = appNameOption.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Facebook Lite X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val fbLiteCustomAppNamePatch = bytecodePatch(
    name = "Facebook Lite Custom Launcher Label",
    description = "Changes Facebook Lite's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SETUP)
    dependsOn(fbLiteSettingsHubPatch, fbLiteCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.CUSTOM_APP_NAME) }
}

private val fbLitePlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val fbLitePlayStoreUpdateShieldPatch = bytecodePatch(
    name = "Facebook Lite Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Facebook Lite.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SETUP)
    dependsOn(fbLiteSettingsHubPatch, fbLitePlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.PLAY_STORE_SHIELD) }
}

private val SHARED_META_PERMISSION_PREFIXES = listOf(
    "com.facebook.permission.",
    "com.facebook.receiver.permission.",
    "com.facebook.katana.provider.",
    "com.facebook.orca.provider.",
    "com.facebook.mlite.provider.",
    "com.facebook.wakizashi.provider.",
    "com.facebook.appmanager.",
    "com.facebook.services.identity.",
)

private val fbLiteMetaCoexistenceManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val allNodes = doc.getElementsByTagName("*")
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (SHARED_META_PERMISSION_PREFIXES.any { perm.startsWith(it) }) {
                        el.setAttribute("android:name", "$perm.fblitecoexist")
                    }
                }
                val reqPerm = el.getAttribute("android:permission")
                if (reqPerm.isNotEmpty() && SHARED_META_PERMISSION_PREFIXES.any { reqPerm.startsWith(it) }) {
                    el.setAttribute("android:permission", "$reqPerm.fblitecoexist")
                }
            }
        }
    }
}

@Suppress("unused")
val fbLiteMetaEcosystemCoexistencePatch = bytecodePatch(
    name = "Facebook Lite Meta Ecosystem Coexistence",
    description = "Namespaces shared Meta signature permissions so re-signed Facebook Lite installs cleanly alongside stock Facebook, Messenger, Instagram, and WhatsApp without duplicate-permission errors.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SETUP)
    dependsOn(fbLiteSettingsHubPatch, fbLiteMetaCoexistenceManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.META_COEXISTENCE) }
}
