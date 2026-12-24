// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.fiximgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.layout.fixpostthumbnails.ThumbnailFingerprint
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.imageclient.addToImageClient
import app.edbfi.patches.syncforreddit.misc.imageclient.imageClientHookPatch
import app.edbfi.patches.syncforreddit.misc.volley.answerRequests
import app.edbfi.patches.syncforreddit.misc.volley.volleyPatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle

private const val IMGUR = "$EXTENSION/Imgur;"

@Suppress("unused")
val fixImgurPatch =
    patch(
        name = "Fix Imgur",
        description = "Fixes Imgur albums failing to open, album previews in comments and posts staying blank, and Imgur uploads failing.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch, imageClientHookPatch)

        val clientId by stringOption(
            key = "Imgur client ID",
            default = ImgurOptions.SYNC_DEFAULT_CLIENT_ID,
            description = "The Imgur API client ID to load albums and upload images with. The default is RedReader's.",
            required = true,
        ) { ImgurOptions.clientIdProblem(it) == null }

        execute {
            imgurRequestFingerprints.forEach { it.matchSingle() }
            // Newer Imgur links put a title before the ID (/a/funny-cat-AbC1234), which the app would cut to "funny".
            val withoutTitle = ImgurIdFingerprint.matchSingle().method.insert(
                0,
                """
                    invoke-static { p0 }, $IMGUR->withoutTitle(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p0
                """,
            )
            // A post that links an album and got no thumbnail from Reddit takes the album's cover.
            val albumThumbnail = ThumbnailFingerprint.matchSingle().method.insert(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $IMGUR->postThumbnail(Lorg/json/JSONObject;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :original
                    return-object v0
                """,
                locals = 1,
            )

            listOf(
                fillStandIn("$IMGUR->clientId()Ljava/lang/String;", ImgurOptions.clientId(clientId!!)),
                withoutTitle,
                albumThumbnail,
                answerRequests("Imgur"),
                addToImageClient("Imgur"),
            ).forEach { it.apply() }
        }
    }
