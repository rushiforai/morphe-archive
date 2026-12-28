/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.netflix.setup

import app.morphe.patcher.patch.PatchException
import app.zaxor.patches.netflix.shared.NetflixConstants.PACKAGE_NAME
import org.w3c.dom.Element

internal fun rewriteNetflixManifest(manifest: org.w3c.dom.Document, targetPkg: String) {
    val root = manifest.documentElement
        ?: throw PatchException("Netflix: AndroidManifest.xml missing root <manifest>.")
    val originalPkg = root.getAttribute("package").takeIf { it.isNotBlank() } ?: PACKAGE_NAME

    if (originalPkg == targetPkg || !Regex("[A-Za-z][A-Za-z0-9_]*(?:[.][A-Za-z][A-Za-z0-9_]*)+").matches(targetPkg)) {
        throw PatchException("Netflix clone requires a distinct Android package ID")
    }
    val application = root.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Netflix manifest missing application")

    // Only permissions declared by this APK belong to the clone. Some use a
    // different prefix from the application ID, while external grants must stay intact.
    val ownedPermissions = mutableMapOf<String, String>()
    val declarations = root.getElementsByTagName("permission")
    for (index in 0 until declarations.length) {
        val declaration = declarations.item(index) as? Element ?: continue
        val name = declaration.getAttribute("android:name")
        if (name.isBlank()) continue
        ownedPermissions[name] = if (name.startsWith("$originalPkg.")) {
            targetPkg + name.removePrefix(originalPkg)
        } else {
            "$targetPkg.$name"
        }
    }

    // 1. Expand all relative component class names (e.g. ".ui.launch.UIWebViewActivity")
    //    to their original FQN before changing <manifest package="...">, otherwise Android
    //    resolves them against targetPkg and crashes with ClassNotFoundException on launch.
    val componentTags = setOf("activity", "activity-alias", "service", "receiver", "provider")
    val components = mutableListOf(application)
    val children = application.childNodes
    for (index in 0 until children.length) {
        val child = children.item(index) as? Element ?: continue
        if (child.tagName in componentTags) components.add(child)
    }
    for (el in components) {
        for (attr in listOf("android:name", "android:targetActivity", "android:parentActivityName",
            "android:appComponentFactory", "android:backupAgent", "android:zygotePreloadName", "android:manageSpaceActivity")) {
            val raw = el.getAttribute(attr)
            if (raw.isNotEmpty()) {
                val expanded = when {
                    raw.startsWith(".") -> "$originalPkg$raw"
                    !raw.contains('.') -> "$originalPkg.$raw"
                    else -> null
                }
                if (expanded != null) {
                    el.setAttribute(attr, expanded)
                }
            }
        }
        val affinity = el.getAttribute("android:taskAffinity")
        if (affinity == originalPkg || affinity.startsWith("$originalPkg.")) {
            el.setAttribute("android:taskAffinity", targetPkg + affinity.removePrefix(originalPkg))
        }
    }

    // 2. Rename <manifest package="...">
    root.setAttribute("package", targetPkg)

    // 3. Rewrite all ContentProvider authorities so clone coexists cleanly with stock Netflix
    val providers = application.getElementsByTagName("provider")
    for (i in 0 until providers.length) {
        val p = providers.item(i) as? Element ?: continue
        val auth = p.getAttribute("android:authorities")
        if (auth.isNotEmpty()) {
            val rewritten = auth.split(';').joinToString(";") { part ->
                val trimmed = part.trim()
                when {
                    trimmed.startsWith(originalPkg) -> targetPkg + trimmed.removePrefix(originalPkg)
                    trimmed.contains(originalPkg) -> trimmed.replace(originalPkg, targetPkg)
                    trimmed.isNotEmpty() -> "$targetPkg.$trimmed"
                    else -> trimmed
                }
            }
            p.setAttribute("android:authorities", rewritten)
        }
    }

    // Include path-permission on providers and permission checks on component aliases.
    val elements = root.getElementsByTagName("*")
    val permissionTags = setOf("permission", "uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m")
    for (index in 0 until elements.length) {
        val el = elements.item(index) as? Element ?: continue
        if (el.tagName in permissionTags) {
            ownedPermissions[el.getAttribute("android:name")]?.let { el.setAttribute("android:name", it) }
        }
        for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
            ownedPermissions[el.getAttribute(attr)]?.let { el.setAttribute(attr, it) }
        }
    }
}
