package com.hfbauman.patches.colgate

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.hfbauman.patches.colgate.ColgateConstants.COMPATIBILITY_COLGATE_CONNECT
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.colgate.hum"

@Suppress("unused")
val changePackageNamePatch = resourcePatch(
    name = "Change package name",
    description = "Changes the app package name and ContentProvider authorities so the patched app can be installed side-by-side with the official Colgate Connect app.",
    default = false
) {
    compatibleWith(COMPATIBILITY_COLGATE_CONNECT)

    val newPackageName by stringOption(
        key = "packageName",
        default = "com.colgate.hum.offline",
        title = "Package name",
        description = "New Android package name (e.g. com.colgate.hum.offline)."
    )

    execute {
        val targetPkg = newPackageName?.trim()
        if (targetPkg.isNullOrEmpty() || targetPkg == ORIGINAL_PACKAGE) return@execute

        // 1. Rewrite manifest package, permissions, authorities, taskAffinity, and custom actions
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", targetPkg)

            val allElements = doc.getElementsByTagName("*")
            for (i in 0 until allElements.length) {
                val node = allElements.item(i)
                if (node !is Element) continue
                val tag = node.tagName

                // Rewrite ContentProvider authorities
                if (node.hasAttribute("android:authorities")) {
                    val auth = node.getAttribute("android:authorities")
                    if (auth.contains(ORIGINAL_PACKAGE)) {
                        node.setAttribute("android:authorities", auth.replace(ORIGINAL_PACKAGE, targetPkg))
                    }
                }

                // Rewrite taskAffinity
                if (node.hasAttribute("android:taskAffinity")) {
                    val aff = node.getAttribute("android:taskAffinity")
                    if (aff.contains(ORIGINAL_PACKAGE)) {
                        node.setAttribute("android:taskAffinity", aff.replace(ORIGINAL_PACKAGE, targetPkg))
                    }
                }

                // Rewrite package-scoped permission / uses-permission / action names
                if (tag == "permission" || tag == "uses-permission" || tag == "action") {
                    if (node.hasAttribute("android:name")) {
                        val name = node.getAttribute("android:name")
                        if (name.startsWith("$ORIGINAL_PACKAGE.")) {
                            node.setAttribute("android:name", name.replaceFirst(ORIGINAL_PACKAGE, targetPkg))
                        }
                    }
                }
            }
        }

        // 2. Rewrite @string/file_provider_authority so FileProvider doesn't collide with stock app
        document("res/values/strings.xml").use { doc ->
            val strings = doc.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val node = strings.item(i)
                if (node !is Element) continue
                if (node.getAttribute("name") == "file_provider_authority") {
                    node.textContent = "$targetPkg.fileprovider"
                    break
                }
            }
        }
    }
}
