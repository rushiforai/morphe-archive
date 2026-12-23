// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.imgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.extension.syncforreddit.imgur.bindings.Imgur
import app.edbfi.patches.syncforreddit.ImageClientPart
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.media.thumbnails.postThumbnail
import app.edbfi.patches.syncforreddit.performRequest
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch

/**
 * Sync's Imgur requests and the URL each holds: album and single image through the mirror, the upload, the upload switch
 * it checks first, and album previews in comments and posts through its image server. Each must still hold the URL the
 * extension answers.
 */
private val imgurRequests = mapOf(
    "ExternalGallery.java" to "https://images.syncforreddit.com/a/",
    "SingleImage.java" to "https://images.syncforreddit.com/image/",
    "UploadImgurRequest.java" to "https://imgur-apiv3.p.rapidapi.com/3/image",
    "CheckUploadStatusRequest.java" to
        "https://raw.githubusercontent.com/laurencedawson/reddit-sync-development/master/api/upload.json",
    "SpannableTextViewStringBuilder.java" to "https://ap.syncforreddit.com/image?url=imgur-album-",
).map { (source, url) ->
    method("Sync Imgur request to $url") {
        strings(url)
        custom { classDef.sourceFile == source }
    }
}

// Cuts one path segment of an Imgur link down to the ID; it logs "Error: " if that fails.
private val imgurId = method("Stock Imgur ID cleanup") {
    inClass(klass("Stock Imgur link helper") { sourceFile("ImgurImageHelper.java") })
    flags(AccessFlags.PRIVATE or AccessFlags.STATIC)
    params(Type.String)
    returns(Type.String)
    strings("Error: ")
}

val fixImgur = patch(SyncPatchStrings.fixImgur) {
    description(SyncPatchStrings.fixImgurDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley, imageClient)
    val clientId = stringOption(
        "imgurClientId",
        SyncPatchStrings.imgurClientId,
        SyncPatchStrings.imgurClientIdDescription,
        // RedReader's public Imgur client, as in the Morphe bundle.
        default = "c3713d9e7674477",
        required = true,
    )

    execute {
        val id = ImgurOptions.clientId(options[clientId])
        imgurRequests.forEach { it.method }
        imgurId.method
        postThumbnail.method
        performRequest.method

        Imgur.clientId.implement { returnValue(string(id)) }
        // Answered before Volley sends them, failures included, so Sync's old Imgur keys never leave the phone.
        answerRequests(Imgur.answer)
        addToImageClient(ImageClientPart.IMGUR, Imgur.addTo)
        // Newer Imgur links put a title before the ID (/a/funny-cat-AbC1234), which Sync would cut to "funny".
        imgurId.before { param(0).assign(Imgur.withoutTitle(param(0))) }
        // A post that links an album and got no thumbnail from Reddit takes the album's cover.
        postThumbnail.before {
            val cover = Imgur.postThumbnail(param(0))
            whenNotNull(cover) { returnValue(cover) }
        }
    }
}
