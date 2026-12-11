/*
 * Copyright 2026 wchill.
 *
 * See the included NOTICE file for GPLv3 section 7 terms.
 */

package app.morphe.patches.reddit.customclients

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.all.misc.PatchCategory
import app.morphe.patches.reddit.customclients.redditisfun.misc.settings.rifMorpheSettingsPatch
import app.morphe.util.inputStreamFromBundledResource

private fun universalContentFiltering(menu: Patch, compatible: Array<Compatibility>) = patch(
    name = "Universal content filtering",
    description = "Adds configurable local filters for posts and comment branches.",
    default = true,
) {
    category(PatchCategory.CONTENT_FILTERING)
    compatibleWith(*compatible)
    dependsOn(menu)

    execute {
        Fingerprint(
            definingClass = "Lapp/morphe/extension/shared/settings/FeedFilterSettings;",
            name = "isPatchIncluded",
            returnType = "Z",
            parameters = emptyList(),
        ).method.returnEarly(true)

        val packageName = document("AndroidManifest.xml").use { it.documentElement.getAttribute("package") }
        checkNotNull(inputStreamFromBundledResource("settings", "xml/morphe_feed_filters.xml")).use { input ->
            document(input).use { options ->
                document("res/xml/${morpheMenuResource(packageName)}.xml").use {
                    addFeedFilterPreferences(it, options)
                }
            }
        }
    }
}

@Suppress("unused")
val rifContentFiltering = universalContentFiltering(rifMorpheSettingsPatch, AppCompatibility.RedditIsFun)
