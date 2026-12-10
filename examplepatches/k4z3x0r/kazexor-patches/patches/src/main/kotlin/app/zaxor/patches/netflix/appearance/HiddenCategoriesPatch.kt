/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/HiddenCategoriesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hidden Genres Browser & Surprise Me
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.HIDDEN_CATEGORIES_ACTIVITY
import app.zaxor.patches.netflix.shared.NetflixConstants.SURPRISE_ME_ACTIVITY
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import org.w3c.dom.Element

private object HiddenCategoriesResourceAnchor

@Suppress("unused")
val hiddenCategoriesPatch = patch(
    name = "Hidden categories & Surprise Me",
    description = "Bundles Netflix's 4,799+ secret genre codes with instant search, favorites, and a Surprise Me launcher activity accessible from Netflix X0R Settings.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDDEN_CATEGORIES)

        val tsvStream = HiddenCategoriesResourceAnchor::class.java.getResourceAsStream("/netflix/hidden_genres.tsv")
            ?: throw PatchException("Missing bundled resource /netflix/hidden_genres.tsv")
        val targetAsset = resourceFile("assets/netflix_hidden_genres.tsv")
        targetAsset.parentFile?.mkdirs()
        tsvStream.use { input ->
            targetAsset.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix: AndroidManifest.xml missing <application> element.")
            val activities = application.getElementsByTagName("activity")
            val existingNames = (0 until activities.length).mapNotNull {
                (activities.item(it) as? Element)?.getAttribute("android:name")
            }.toSet()

            if (HIDDEN_CATEGORIES_ACTIVITY !in existingNames) {
                application.appendChild(
                    manifest.createElement("activity").apply {
                        setAttribute("android:name", HIDDEN_CATEGORIES_ACTIVITY)
                        setAttribute("android:exported", "true")
                        setAttribute("android:label", "Hidden Categories")
                        setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                    },
                )
            }
            if (SURPRISE_ME_ACTIVITY !in existingNames) {
                application.appendChild(
                    manifest.createElement("activity").apply {
                        setAttribute("android:name", SURPRISE_ME_ACTIVITY)
                        setAttribute("android:exported", "true")
                        setAttribute("android:label", "Surprise Me")
                        setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                    },
                )
            }
        }
    }
}
