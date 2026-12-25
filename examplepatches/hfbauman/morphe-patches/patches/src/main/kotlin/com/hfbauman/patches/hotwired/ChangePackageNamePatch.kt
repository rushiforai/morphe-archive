package com.hfbauman.patches.hotwired

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.hfbauman.patches.hotwired.HotWiredConstants.COMPATIBILITY_HOTWIRED
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.hotwired.mec"

@Suppress("unused", "DEPRECATION")
val hotWiredChangePackageNamePatch = resourcePatch(
    name = "Change package name",
    description = "Changes the HotWired package name (and optionally app label) so the patched app can be installed side-by-side with the official HotWired app.",
    default = false
) {
    compatibleWith(COMPATIBILITY_HOTWIRED)

    val newPackageName by stringOption(
        key = "packageName",
        default = "com.hotwired.mec.auto",
        title = "Package name",
        description = "New Android package name (e.g. com.hotwired.mec.auto)."
    )

    val appName by stringOption(
        key = "appName",
        default = "HotWired Auto",
        title = "App name",
        description = "Optional custom launcher/Android Auto label. Leave empty to keep the original name."
    )

    execute {
        val targetPkg = newPackageName?.trim()
        val customLabel = appName?.trim()

        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement

            if (!targetPkg.isNullOrEmpty() && targetPkg != ORIGINAL_PACKAGE) {
                manifest.setAttribute("package", targetPkg)

                val allElements = doc.getElementsByTagName("*")
                for (i in 0 until allElements.length) {
                    val node = allElements.item(i)
                    if (node !is Element) continue
                    val tag = node.tagName

                    if (node.hasAttribute("android:authorities")) {
                        val auth = node.getAttribute("android:authorities")
                        if (auth.contains(ORIGINAL_PACKAGE)) {
                            node.setAttribute("android:authorities", auth.replace(ORIGINAL_PACKAGE, targetPkg))
                        }
                    }

                    if (node.hasAttribute("android:taskAffinity")) {
                        val aff = node.getAttribute("android:taskAffinity")
                        if (aff.contains(ORIGINAL_PACKAGE)) {
                            node.setAttribute("android:taskAffinity", aff.replace(ORIGINAL_PACKAGE, targetPkg))
                        }
                    }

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

            if (!customLabel.isNullOrEmpty()) {
                val appNode = doc.getElementsByTagName("application").item(0) as? Element
                if (appNode != null) {
                    appNode.setAttribute("android:label", customLabel)
                }
            }
        }
    }
}
