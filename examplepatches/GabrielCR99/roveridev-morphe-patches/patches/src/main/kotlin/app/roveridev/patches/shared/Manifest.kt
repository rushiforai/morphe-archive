/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

internal fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

/** Adds an application meta-data entry, or updates it if the app already declares it. */
internal fun Document.putMetaData(name: String, value: String) {
    val application = elements("application").single()
    val existing = elements("meta-data").firstOrNull { it.getAttribute("android:name") == name }
    val metaData = existing ?: createElement("meta-data").also {
        it.setAttribute("android:name", name)
        application.appendChild(it)
    }
    metaData.removeAttribute("android:resource")
    metaData.setAttribute("android:value", value)
}
