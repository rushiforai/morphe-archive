/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/shared/WaveUManifestHelper.kt
// Kotlin / Morphe Patcher 2.7 / Hardened Launcher-Verified Single-Attach Non-BROWSABLE Deep-Link & Settings Hub Helper

package app.zaxor.patches.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Registers [settingsActivityClass] (`android:exported="false"`) and attaches a single internal,
 * non-BROWSABLE `ACTION_VIEW` + `CATEGORY_DEFAULT` deep link (`[scheme]://settings`) exclusively
 * onto the app's verified primary launcher `<activity>` (matched via `ACTION_MAIN` +
 * `LAUNCHER`/`LEANBACK_LAUNCHER`, including enabled `<activity-alias>` launcher indirection).
 */
internal fun attachVerifiedSettingsHubManifest(
    doc: Document,
    scheme: String,
    settingsActivityClass: String,
) {
    val apps = doc.getElementsByTagName("application")
    if (apps.length == 0) return
    val appEl = apps.item(0) as Element

    fun hasMainLauncherFilter(el: Element): Boolean {
        val filters = el.getElementsByTagName("intent-filter")
        for (i in 0 until filters.length) {
            val flt = filters.item(i) as Element
            var hasMain = false
            var hasLauncher = false
            val actions = flt.getElementsByTagName("action")
            for (a in 0 until actions.length) {
                if ((actions.item(a) as Element).getAttribute("android:name") == "android.intent.action.MAIN") {
                    hasMain = true
                }
            }
            val cats = flt.getElementsByTagName("category")
            for (c in 0 until cats.length) {
                val cn = (cats.item(c) as Element).getAttribute("android:name")
                if (cn == "android.intent.category.LAUNCHER" || cn == "android.intent.category.LEANBACK_LAUNCHER") {
                    hasLauncher = true
                }
            }
            if (hasMain && hasLauncher) return true
        }
        return false
    }

    fun hasSchemeFilter(el: Element): Boolean {
        val filters = el.getElementsByTagName("intent-filter")
        for (i in 0 until filters.length) {
            val dataNodes = (filters.item(i) as Element).getElementsByTagName("data")
            for (d in 0 until dataNodes.length) {
                val dataEl = dataNodes.item(d) as Element
                if (dataEl.getAttribute("android:scheme") == scheme &&
                    dataEl.getAttribute("android:host") == "settings"
                ) {
                    return true
                }
            }
        }
        return false
    }

    // Collect the first enabled <activity-alias> acting as the app's launcher entry
    var primaryLauncherAlias: Element? = null
    val aliases = appEl.getElementsByTagName("activity-alias")
    for (i in 0 until aliases.length) {
        val alias = aliases.item(i) as Element
        if (alias.getAttribute("android:enabled") == "false") continue
        if (hasMainLauncherFilter(alias)) {
            val tgt = alias.getAttribute("android:targetActivity")
            if (tgt.isNotEmpty() && primaryLauncherAlias == null) {
                primaryLauncherAlias = alias
            }
        }
    }

    var hasSettings = false
    var primaryLauncher: Element? = null
    val acts = appEl.getElementsByTagName("activity")
    for (i in 0 until acts.length) {
        val act = acts.item(i) as Element
        val name = act.getAttribute("android:name")
        if (name == settingsActivityClass) hasSettings = true
        if (primaryLauncher == null && hasMainLauncherFilter(act)) {
            primaryLauncher = act
        }
    }
    // Prefer attaching to the verified enabled launcher <activity-alias> directly when
    // MAIN/LAUNCHER lives on an alias so the underlying target <activity>'s export surface
    // is never widened and Android 12+ (targetSdk >= 31) never rejects install.
    val attachTarget: Element? = primaryLauncher ?: primaryLauncherAlias

    attachTarget?.let { launcher ->
        if (!hasSchemeFilter(launcher)) {
            if (!launcher.hasAttribute("android:exported") ||
                launcher.getAttribute("android:exported").isNullOrEmpty()
            ) {
                launcher.setAttribute("android:exported", "false")
            }
            val filter = doc.createElement("intent-filter")
            filter.appendChild(doc.createElement("action").apply { setAttribute("android:name", "android.intent.action.VIEW") })
            filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") })
            filter.appendChild(doc.createElement("data").apply {
                setAttribute("android:scheme", scheme)
                setAttribute("android:host", "settings")
            })
            launcher.appendChild(filter)
        }
    }

    if (!hasSettings) {
        appEl.appendChild(doc.createElement("activity").apply {
            setAttribute("android:name", settingsActivityClass)
            setAttribute("android:exported", "false")
            setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
            setAttribute("android:configChanges", "orientation|screenSize|smallestScreenSize|screenLayout|uiMode|locale|layoutDirection")
        })
    }
}
