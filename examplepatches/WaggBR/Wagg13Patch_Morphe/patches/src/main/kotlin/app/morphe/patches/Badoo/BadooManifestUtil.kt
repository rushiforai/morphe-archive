/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import org.w3c.dom.Document
import org.w3c.dom.Element

internal fun Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

// Cria ou atualiza <meta-data android:name=... android:value=...> dentro de <application>.
internal fun Document.setMeta(name: String, value: String) {
    val existing = elements("meta-data").firstOrNull { it.getAttribute("android:name") == name }
    if (existing != null) {
        existing.setAttribute("android:value", value)
        return
    }
    val application = elements("application").firstOrNull() ?: return
    val meta = createElement("meta-data")
    meta.setAttribute("android:name", name)
    meta.setAttribute("android:value", value)
    application.appendChild(meta)
}

internal fun Document.removePermissions(matches: (String) -> Boolean) {
    elements("uses-permission")
        .filter { matches(it.getAttribute("android:name")) }
        .forEach { it.parentNode?.removeChild(it) }
}
