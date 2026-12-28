// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.booking

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Element

internal fun isolateProfile(root: Element) {
    val source = "com.booking"
    val clone = "$source.x0r"
    if (root.getAttribute("package") != source) throw PatchException("Booking: expected stock package")
    val nodes = root.getElementsByTagName("*")
    val elements = (0 until nodes.length).map { nodes.item(it) as Element }
    val permissions = elements.filter { it.tagName == "permission" }.map { it.getAttribute("android:name") }.toSet()
    val providers = elements.filter { it.tagName == "provider" }
    if (permissions.size != 4 || permissions.any { !it.startsWith("$source.") } || providers.size != 9 ||
        providers.any { node -> node.getAttribute("android:authorities").split(';').any { !it.startsWith("$source.") } }
    ) throw PatchException("Booking: provider or permission layout differs from 32257")
    fun rename(value: String) = clone + value.removePrefix(source)
    for (node in elements) {
        if (node.tagName == "provider") {
            node.setAttribute("android:authorities", node.getAttribute("android:authorities").split(';').joinToString(";", transform = ::rename))
        }
        val affinity = node.getAttribute("android:taskAffinity")
        if (affinity == source || affinity.startsWith("$source.")) node.setAttribute("android:taskAffinity", rename(affinity))
        for (attr in listOf("android:permission", "android:readPermission", "android:writePermission", "android:name")) {
            val value = node.getAttribute(attr)
            if (value in permissions) node.setAttribute(attr, rename(value))
        }
        if (node.tagName in setOf("application", "activity", "activity-alias", "receiver", "service", "provider")) {
            for (attr in listOf("android:name", "android:targetActivity")) {
                val name = node.getAttribute(attr)
                if (name.startsWith('.')) node.setAttribute(attr, source + name)
                else if (name.isNotEmpty() && '.' !in name) node.setAttribute(attr, "$source.$name")
            }
        }
    }
    root.setAttribute("package", clone)
}
