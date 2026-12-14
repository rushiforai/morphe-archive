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
            root.setAttribute("package", targetPkg)

            val providers = manifest.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val p = providers.item(i) as? Element ?: continue
                val auth = p.getAttribute("android:authorities")
                if (auth.contains(PACKAGE_NAME)) {
                    p.setAttribute("android:authorities", auth.replace(PACKAGE_NAME, targetPkg))
                }
            }
        }
    }
}
