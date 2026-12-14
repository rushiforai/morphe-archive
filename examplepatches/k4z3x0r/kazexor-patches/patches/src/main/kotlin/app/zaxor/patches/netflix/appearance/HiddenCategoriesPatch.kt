/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/HiddenCategoriesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Genre Explorer & Surprise Me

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
import org.w3c.dom.Document
import org.w3c.dom.Element

private object GenreCatalogAnchor

private const val RESOURCE_CATALOG_PATH = "/netflix/kazexor_genre_catalog.json"
private const val ASSET_CATALOG_PATH = "assets/kazexor_genre_catalog.json"

private data class ActivityDecl(
    val fqcn: String,
    val label: String,
    val theme: String,
)

private fun ensureActivitiesRegistered(manifest: Document, decls: List<ActivityDecl>) {
    val application = manifest.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Netflix AndroidManifest.xml missing <application> element")
    val existing = buildSet {
        val nodes = application.getElementsByTagName("activity")
        for (i in 0 until nodes.length) {
            val name = (nodes.item(i) as? Element)?.getAttribute("android:name")
            if (!name.isNullOrBlank()) add(name)
        }
    }
    for (decl in decls) {
        if (decl.fqcn in existing) continue
        application.appendChild(
            manifest.createElement("activity").apply {
                setAttribute("android:name", decl.fqcn)
                setAttribute("android:exported", "true")
                setAttribute("android:label", decl.label)
                setAttribute("android:theme", decl.theme)
            },
        )
    }
}

@Suppress("unused")
val hiddenCategoriesPatch = patch(
    name = "382 Hidden Genre Codes & IMDb/TMDB",
    description = "Explores 382 secret Netflix micro-genre category codes offline with Surprise Me randomizer and 1-tap IMDb/TMDB/SubDL lookup.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDDEN_CATEGORIES)
        markNetflixFeatureApplied(NetflixFeatureId.RANDOM_EPISODE_PICKER)

        val catalogStream = GenreCatalogAnchor::class.java.getResourceAsStream(RESOURCE_CATALOG_PATH)
            ?: throw PatchException("Missing bundled resource $RESOURCE_CATALOG_PATH")
        val assetTarget = resourceFile(ASSET_CATALOG_PATH)
        assetTarget.parentFile?.mkdirs()
        catalogStream.use { input ->
            assetTarget.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        document("AndroidManifest.xml").use { manifest ->
            ensureActivitiesRegistered(
                manifest,
                listOf(
                    ActivityDecl(
                        fqcn = HIDDEN_CATEGORIES_ACTIVITY,
                        label = "Genre Explorer",
                        theme = "@android:style/Theme.Material.NoActionBar",
                    ),
                    ActivityDecl(
                        fqcn = SURPRISE_ME_ACTIVITY,
                        label = "Surprise Me",
                        theme = "@android:style/Theme.Translucent.NoTitleBar",
                    ),
                ),
            )
        }
    }
}
