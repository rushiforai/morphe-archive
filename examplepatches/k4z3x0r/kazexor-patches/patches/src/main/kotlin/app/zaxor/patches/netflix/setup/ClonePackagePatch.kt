/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/setup/ClonePackagePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Side-by-side non-root clone package

package app.zaxor.patches.netflix.setup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETUP
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.PACKAGE_NAME
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val clonePackagePatch = patch(
    name = "Side-by-Side Netflix Clone Package",
    description = "[Opt-In] • Renames package ID (default: com.netflix.mediaclient.x0r) so patched Netflix installs beside stock Netflix.",
    default = false,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "$PACKAGE_NAME.x0r",
        title = "Clone package name",
        description = "Target Android applicationId for side-by-side installation.",
        required = true,
    ) { !it.isNullOrBlank() && it.contains('.') }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.CLONE_PACKAGE)
        val targetPkg = clonePackageName?.trim()?.takeUnless { it.isEmpty() } ?: "$PACKAGE_NAME.x0r"

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("Netflix: AndroidManifest.xml missing root <manifest>.")
            val originalPkg = root.getAttribute("package").takeIf { it.isNotBlank() } ?: PACKAGE_NAME

            // 1. Expand all relative component class names (e.g. ".ui.launch.UIWebViewActivity")
            //    to their original FQN before changing <manifest package="...">, otherwise Android
            //    resolves them against targetPkg and crashes with ClassNotFoundException on launch.
            val componentTags = listOf("application", "activity", "activity-alias", "service", "receiver", "provider")
            for (tag in componentTags) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    for (attr in listOf("android:name", "android:targetActivity")) {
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
                    val perm = el.getAttribute("android:permission")
                    if (perm.startsWith("$originalPkg.")) {
                        el.setAttribute("android:permission", targetPkg + perm.removePrefix(originalPkg))
                    }
                    val affinity = el.getAttribute("android:taskAffinity")
                    if (affinity == originalPkg || affinity.startsWith("$originalPkg.")) {
                        el.setAttribute("android:taskAffinity", targetPkg + affinity.removePrefix(originalPkg))
                    }
                }
            }

            // 2. Rename <manifest package="...">
            root.setAttribute("package", targetPkg)

            // 3. Rewrite all ContentProvider authorities so clone coexists cleanly with stock Netflix
            val providers = manifest.getElementsByTagName("provider")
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

            // 4. Rewrite custom app-scoped permissions (e.g. DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION)
            for (tag in listOf("permission", "uses-permission")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name.startsWith("$originalPkg.")) {
                        el.setAttribute("android:name", targetPkg + name.removePrefix(originalPkg))
                    }
                }
            }
        }
    }
}
