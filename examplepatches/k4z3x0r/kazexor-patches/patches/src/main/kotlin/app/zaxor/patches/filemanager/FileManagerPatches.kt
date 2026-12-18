/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/filemanager/FileManagerPatches.kt
// Kotlin / Morphe Patcher / 4 Clean-Room Productivity Patches for File Manager Plus (com.alphainventor.filemanager)

package app.zaxor.patches.filemanager

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.filemanager.shared.FileManagerConstants.CATEGORY_DISPLAY
import app.zaxor.patches.filemanager.shared.FileManagerConstants.CATEGORY_ORGANIZER
import app.zaxor.patches.filemanager.shared.FileManagerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.filemanager.shared.FileManagerConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.filemanager.shared.FileManagerConstants.COMPATIBILITY
import app.zaxor.patches.filemanager.shared.FileManagerConstants.EXTENSION_FILE
import app.zaxor.patches.filemanager.shared.FileManagerConstants.PACKAGE_NAME
import app.zaxor.patches.filemanager.shared.FileManagerConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.filemanager.shared.FileManagerFeatureId
import app.zaxor.patches.filemanager.shared.ensureFileManagerAppCreateHook
import app.zaxor.patches.filemanager.shared.markFileManagerFeatureApplied
import org.w3c.dom.Element

private val fmSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_CLASS) return@use
            }
            val act = doc.createElement("activity")
            act.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
            act.setAttribute("android:exported", "true")
            act.setAttribute("android:label", "File Manager X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            act.setAttribute("android:configChanges", "orientation|screenSize|uiMode")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val catBrowsable = doc.createElement("category")
            catBrowsable.setAttribute("android:name", "android.intent.category.BROWSABLE")
            filter.appendChild(catBrowsable)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-filemanager")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 4 · Organizer Mode & Aurora Control Hub ──────────────────────────────

@Suppress("unused")
val fmOrganizerModeHubPatch = bytecodePatch(
    name = "File Manager Plus Organizer Mode & Aurora Hub",
    description = "Adds the 70/30 Organizer Mode split sorter (pinned folder rail, single-tap multi-select, drag-and-drop Move, double-tap preview, permanent top-bar Undo/Redo & silent auto-rename) with Android 16 safe launcher shortcut and flush Settings entry (floating pill default OFF). Pure productivity only — zero ad/IAP bypass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_ORGANIZER)
    dependsOn(fmSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureFileManagerAppCreateHook()
        markFileManagerFeatureApplied(FileManagerFeatureId.ORGANIZER_MODE_STUDIO)
        markFileManagerFeatureApplied(FileManagerFeatureId.SILENT_CONFLICT_RENAME)
    }
}

// ── 2 / 4 · Display, Wake & Double-Back Comfort Studio ───────────────────────

@Suppress("unused")
val fmDisplayComfortStudioPatch = bytecodePatch(
    name = "File Manager Plus Display, Wake & Double-Back Studio",
    description = "Enables live toggles in File Manager X0R for 120Hz High Refresh Rate lock, Keep Screen Awake during long sorting sessions, OLED Night Dimmer veil, and Double-Back Exit guard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DISPLAY)
    dependsOn(fmOrganizerModeHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFileManagerFeatureApplied(FileManagerFeatureId.REFRESH_120HZ)
        markFileManagerFeatureApplied(FileManagerFeatureId.KEEP_SCREEN_AWAKE)
        markFileManagerFeatureApplied(FileManagerFeatureId.NIGHT_DIMMER)
        markFileManagerFeatureApplied(FileManagerFeatureId.DOUBLE_BACK_EXIT)
    }
}

// ── 3 / 4 · Recents & Screenshot Privacy Shield ──────────────────────────────

@Suppress("unused")
val fmPrivacyShieldPatch = bytecodePatch(
    name = "File Manager Plus Privacy & Recents Shield",
    description = "Adds an optional FLAG_SECURE privacy shield toggle inside File Manager X0R to hide local files in Android Recents overview.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(fmOrganizerModeHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFileManagerFeatureApplied(FileManagerFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

// ── 4 / 4 · Side-by-Side Clone Package (default = false) ─────────────────────

private val fmCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side File Manager X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_NAME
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
                    el.setAttribute("android:label", "File Manager X0R")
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
                            s.contains(PACKAGE_NAME) -> s.replace(PACKAGE_NAME, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_NAME.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_NAME, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val fmClonePackageSuitePatch = bytecodePatch(
    name = "File Manager Plus Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install File Manager X0R side-by-side beside the stock Play Store app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(fmOrganizerModeHubPatch, fmCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFileManagerFeatureApplied(FileManagerFeatureId.CLONE_PACKAGE)
    }
}
