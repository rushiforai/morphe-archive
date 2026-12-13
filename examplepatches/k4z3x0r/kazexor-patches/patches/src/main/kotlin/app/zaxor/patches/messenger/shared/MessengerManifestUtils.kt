/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/shared/MessengerManifestUtils.kt
// Kotlin / Morphe Patcher 2.7 / Idempotent AndroidManifest.xml helpers for Messenger X0R components

package app.zaxor.patches.messenger.shared

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

internal fun Document.manifestApplication(): Element =
    getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Messenger: AndroidManifest.xml missing <application> element.")

internal fun Document.manifestPackage(): String =
    documentElement?.getAttribute("package")?.takeIf { it.isNotBlank() }
        ?: MessengerConstants.PACKAGE_NAME

internal fun Document.ensureQueriesElement(): Element {
    val existing = getElementsByTagName("queries").item(0) as? Element
    if (existing != null) return existing
    val queries = createElement("queries")
    documentElement.appendChild(queries)
    return queries
}

internal fun Document.ensureManifestActivity(
    name: String,
    exported: Boolean = false,
    attrs: Map<String, String> = emptyMap(),
) {
    val app = manifestApplication()
    val list = app.getElementsByTagName("activity")
    for (i in 0 until list.length) {
        val el = list.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == name) return
    }
    val el = createElement("activity")
    el.setAttribute("android:name", name)
    el.setAttribute("android:exported", exported.toString())
    for ((k, v) in attrs) el.setAttribute(k, v)
    app.appendChild(el)
}

internal fun Document.ensureManifestProvider(
    name: String,
    authorities: String,
    exported: Boolean = false,
    grantUriPermissions: Boolean = true,
) {
    val app = manifestApplication()
    val list = app.getElementsByTagName("provider")
    for (i in 0 until list.length) {
        val el = list.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == name) return
    }
    val el = createElement("provider")
    el.setAttribute("android:name", name)
    el.setAttribute("android:authorities", authorities)
    el.setAttribute("android:exported", exported.toString())
    el.setAttribute("android:grantUriPermissions", grantUriPermissions.toString())
    app.appendChild(el)
}

internal fun Document.ensureManifestReceiver(
    name: String,
    exported: Boolean = false,
    actions: List<String> = emptyList(),
) {
    val app = manifestApplication()
    val list = app.getElementsByTagName("receiver")
    for (i in 0 until list.length) {
        val el = list.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == name) return
    }
    val el = createElement("receiver")
    el.setAttribute("android:name", name)
    el.setAttribute("android:exported", exported.toString())
    if (actions.isNotEmpty()) {
        val filter = createElement("intent-filter")
        for (act in actions) {
            val a = createElement("action")
            a.setAttribute("android:name", act)
            filter.appendChild(a)
        }
        el.appendChild(filter)
    }
    app.appendChild(el)
}

internal fun Document.ensureManifestMetaData(name: String, value: String) {
    val app = manifestApplication()
    val children = app.childNodes
    for (i in 0 until children.length) {
        val el = children.item(i) as? Element ?: continue
        if (el.tagName == "meta-data" && el.getAttribute("android:name") == name) {
            el.setAttribute("android:value", value)
            return
        }
    }
    val el = createElement("meta-data")
    el.setAttribute("android:name", name)
    el.setAttribute("android:value", value)
    app.appendChild(el)
}

internal fun Document.ensureQueriesPackage(pkgName: String) {
    val queries = ensureQueriesElement()
    val list = queries.getElementsByTagName("package")
    for (i in 0 until list.length) {
        val el = list.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == pkgName) return
    }
    val el = createElement("package")
    el.setAttribute("android:name", pkgName)
    queries.appendChild(el)
}

internal fun Document.ensureUsesPermission(permission: String) {
    val root = documentElement
    val existing = root.getElementsByTagName("uses-permission")
    for (i in 0 until existing.length) {
        val el = existing.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == permission) return
    }
    val perm = createElement("uses-permission")
    perm.setAttribute("android:name", permission)
    root.insertBefore(perm, root.firstChild)
}

internal fun Document.ensureQueriesIntent(action: String, mimeType: String? = null) {
    val queries = ensureQueriesElement()
    val intents = queries.getElementsByTagName("intent")
    for (i in 0 until intents.length) {
        val intentEl = intents.item(i) as? Element ?: continue
        val actEl = intentEl.getElementsByTagName("action").item(0) as? Element
        val dataEl = intentEl.getElementsByTagName("data").item(0) as? Element
        val sameAct = actEl?.getAttribute("android:name") == action
        val sameMime = if (mimeType == null) {
            dataEl == null
        } else {
            dataEl?.getAttribute("android:mimeType") == mimeType
        }
        if (sameAct && sameMime) return
    }
    val intentEl = createElement("intent")
    val actEl = createElement("action")
    actEl.setAttribute("android:name", action)
    intentEl.appendChild(actEl)
    if (mimeType != null) {
        val dataEl = createElement("data")
        dataEl.setAttribute("android:mimeType", mimeType)
        intentEl.appendChild(dataEl)
    }
    queries.appendChild(intentEl)
}

internal fun Document.disableManifestComponents(patchName: String, componentNames: Set<String>): Int {
    val tags = setOf("activity", "activity-alias", "receiver", "service", "provider")
    val remaining = componentNames.toMutableSet()
    val elements = getElementsByTagName("*")
    var disabled = 0
    for (i in 0 until elements.length) {
        val el = elements.item(i) as? Element ?: continue
        if (el.tagName !in tags) continue
        val name = el.getAttribute("android:name")
        if (name in componentNames) {
            el.setAttribute("android:enabled", "false")
            // Prevent Meta's AppComponentManager from re-enabling disabled components at runtime.
            var foundDefaultState = false
            val children = el.childNodes
            for (c in 0 until children.length) {
                val child = children.item(c) as? Element ?: continue
                if (child.tagName == "meta-data" && child.getAttribute("android:name") == "default-state") {
                    child.setAttribute("android:value", "false")
                    foundDefaultState = true
                }
            }
            if (!foundDefaultState) {
                val meta = createElement("meta-data")
                meta.setAttribute("android:name", "default-state")
                meta.setAttribute("android:value", "false")
                el.appendChild(meta)
            }
            remaining.remove(name)
            disabled++
        }
    }
    if (disabled == 0) {
        throw PatchException("$patchName: none of the target manifest components were found: ${remaining.joinToString()}")
    }
    return disabled
}
