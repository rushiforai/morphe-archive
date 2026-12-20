/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.jigar.patches.universal

import app.jigar.patches.universal.OriginalApp
import app.jigar.patches.universal.recordOriginalAppPatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

/** Manifest attributes whose value is a component class name, which the manifest may write relative to the package. */
private val CLASS_ATTRIBUTES = listOf("name", "targetActivity", "backupAgent", "appComponentFactory", "zygotePreloadName")

@Suppress("unused")
val clonePatch = resourcePatch(
    name = "Change package name",
    description = "Adds a suffix (\".jigar\" by default) to the package name, so the app installs next to the " +
        "original. Some apps need an extra patch to run.",
    default = false,
) {
    dependsOn(recordOriginalAppPatch)
    dependsOn(menuPatch)

    val suffix by stringOption(
        key = "suffix",
        default = ".jigar",
        title = "Package suffix",
        description = "Appended to the original package name. Must start with a dot.",
        required = true,
    ) { it != null && Regex("""\.[A-Za-z][A-Za-z0-9_]*""").matches(it) }

    execute {
        renamePackage(suffix!!)
        // Only this patch records the flag: an app's own install-alongside patch (Gboard, Google Photos) renames the
        // package too, but must not show "Change package name" as applied when the user never ticked it.
        document("AndroidManifest.xml").use { document ->
            (document.getElementsByTagName("application").item(0) as Element).appendChild(
                document.createElement("meta-data").also {
                    it.setAttribute("android:name", "app.jigar.menu.clone")
                    it.setAttribute("android:value", "true")
                },
            )
        }
    }
}

/**
 * Renames the app's package to its original name plus [suffix], with everything that would clash with the original
 * app (provider authorities, the app's own permissions). Returns the provider authorities it renamed, old to new, so
 * an app-specific patch can rewrite the same names where the app's code spells them out. Does nothing, and returns
 * nothing, if the package was already renamed.
 */
internal fun app.morphe.patcher.patch.ResourcePatchContext.renamePackage(suffix: String): Map<String, String> {
    val old = OriginalApp.packageName
    val new = old + suffix
    val authorities = mutableMapOf<String, String>()
    document("AndroidManifest.xml").use { document ->
        val root = document.documentElement
        if (old.isEmpty() || root.getAttribute("package") != old) return@use // nothing safe to rename
        val all = document.getElementsByTagName("*")
        val elements = (0 until all.length).map { all.item(it) as Element }

        // Names written as ".Foo" resolve against the package, so spell them out before the package changes.
        for (element in elements) for (attribute in CLASS_ATTRIBUTES) {
            val value = element.getAttribute("android:$attribute")
            if (value.startsWith(".")) element.setAttribute("android:$attribute", old + value)
        }

        // What would clash with the original app, which stays installed: content provider authorities and
        // the app's own permissions.
        for (element in elements) when (element.tagName) {
            "provider" -> element.setAttribute(
                "android:authorities",
                element.getAttribute("android:authorities").split(";").joinToString(";") { authority ->
                    authority.renameIn(old, new).also { if (it != authority) authorities[authority] = it }
                },
            )
            "permission", "uses-permission", "uses-permission-sdk-23" -> element.setAttribute(
                "android:name", element.getAttribute("android:name").renameIn(old, new),
            )
        }
        for (element in elements) {
            val guard = element.getAttribute("android:permission")
            if (guard.isNotEmpty()) element.setAttribute("android:permission", guard.renameIn(old, new))
        }

        root.setAttribute("package", new)
    }
    return authorities
}

/** Renames [old] where it is the whole value or a dotted prefix of it. */
private fun String.renameIn(old: String, new: String) =
    if (this == old || startsWith("$old.")) new + removePrefix(old) else this
