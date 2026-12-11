/*
 * Copyright 2026 nullfieldloop.
 * Derived from wchill/patcheddit (GPLv3 with Section 7 terms; see NOTICE).
 */

package app.morphe.patches.reddit.customclients

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.customclients.http.httpClientExtensionPatch

object ExtensionPatches {
    private fun httpHook(client: ThingMetadataClient, extensionName: String, vararg hookedClasses: String): Patch =
        httpClientExtensionPatch(extensionName, *hookedClasses).withThingMetadata(client)

    internal val RIF: Patch = patch(default = false) {
        dependsOn(
            httpHook(
                ThingMetadataClient.RIF,
                "redditisfun",
                "Lcom/andrewshu/android/reddit/RedditIsFunApplication;",
            ),
        )
    }
}
