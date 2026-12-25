package com.hfbauman.patches.waze

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.waze"
private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val COMPONENT_TAGS = setOf(
    "application",
    "activity",
    "activity-alias",
    "service",
    "receiver",
    "provider",
)
private val CLASS_NAME_ATTRS = listOf(
    "android:name",
    "android:targetActivity",
    "android:backupAgent",
    "android:manageSpaceActivity",
)

private fun qualifyRelativeClassName(raw: String, originalPkg: String): String {
    if (raw.isEmpty()) return raw
    if (raw.startsWith(".")) return "$originalPkg$raw"
    if (!raw.contains('.')) return "$originalPkg.$raw"
    return raw
}

@Suppress("unused", "DEPRECATION")
val wazeChangePackageNamePatch = resourcePatch(
    name = "Change package name",
    description = "Changes the Waze package name, ContentProvider authorities, and package-scoped permissions so the patched app can be installed side-by-side with the official Waze app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Privacy & Updates")

    val newPackageName by stringOption(
        key = "packageName",
        default = "com.waze.patched",
        title = "Package name",
        description = "New Android package name (e.g. com.waze.patched).",
    )

    // Run in finalize so any manifest entries added by other Waze patches during execute
    // (such as activities, services, providers, or permissions) are also rewritten cleanly.
    finalize {
        val targetPkg = newPackageName?.trim()
        if (targetPkg.isNullOrEmpty() || targetPkg == ORIGINAL_PACKAGE) {
            println("Change package name (Waze): stock package kept, nothing changed")
            return@finalize
        }
        if (!PACKAGE_NAME_REGEX.matches(targetPkg)) {
            throw PatchException(
                "Change package name: '$targetPkg' is not a valid Android package name (e.g. com.waze.patched)",
            )
        }

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val allElements = doc.getElementsByTagName("*")

            for (i in 0 until allElements.length) {
                val node = allElements.item(i)
                if (node !is Element) continue
                val tag = node.tagName

                // Expand relative component class names before changing <manifest package="...">
                // so Android still resolves the real com.waze.* classes at runtime.
                if (tag in COMPONENT_TAGS) {
                    for (attr in CLASS_NAME_ATTRS) {
                        if (node.hasAttribute(attr)) {
                            val current = node.getAttribute(attr)
                            val qualified = qualifyRelativeClassName(current, ORIGINAL_PACKAGE)
                            if (qualified != current) {
                                node.setAttribute(attr, qualified)
                            }
                        }
                    }
                }

                // Rewrite ContentProvider authorities to avoid INSTALL_FAILED_CONFLICTING_PROVIDER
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

                // Rewrite explicit package-prefixed process names (leave ":remote" relative names intact)
                if (node.hasAttribute("android:process")) {
                    val proc = node.getAttribute("android:process")
                    if (proc == ORIGINAL_PACKAGE || proc.startsWith("$ORIGINAL_PACKAGE.") || proc.startsWith("$ORIGINAL_PACKAGE:")) {
                        node.setAttribute("android:process", proc.replaceFirst(ORIGINAL_PACKAGE, targetPkg))
                    }
                }

                // Rewrite component-level android:permission references scoped to com.waze.*
                if (node.hasAttribute("android:permission")) {
                    val perm = node.getAttribute("android:permission")
                    if (perm.startsWith("$ORIGINAL_PACKAGE.")) {
                        node.setAttribute("android:permission", perm.replaceFirst(ORIGINAL_PACKAGE, targetPkg))
                    }
                }

                // Rewrite package-scoped permission, uses-permission, and action names
                if (tag == "permission" || tag == "uses-permission" || tag == "action") {
                    if (node.hasAttribute("android:name")) {
                        val name = node.getAttribute("android:name")
                        if (name.startsWith("$ORIGINAL_PACKAGE.")) {
                            node.setAttribute("android:name", name.replaceFirst(ORIGINAL_PACKAGE, targetPkg))
                        }
                    }
                }
            }

            manifest.setAttribute("package", targetPkg)
        }

        println("Change package name (Waze): package '$ORIGINAL_PACKAGE' -> '$targetPkg'")
    }
}
