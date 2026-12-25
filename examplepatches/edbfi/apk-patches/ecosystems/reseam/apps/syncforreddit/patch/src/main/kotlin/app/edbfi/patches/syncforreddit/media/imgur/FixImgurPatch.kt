// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.imgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.Imgur
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.before
import app.reseam.patch.patch

val fixImgur = patch(SyncPatchStrings.imgur) {
    description(SyncPatchStrings.imgurDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley, imageClient)
    val clientId = stringOption(
        "imgurClientId",
        SyncPatchStrings.imgurImgurclientid,
        SyncPatchStrings.imgurImgurclientidDescription,
        default = ImgurOptions.SYNC_DEFAULT_CLIENT_ID,
        required = true,
    )

    execute {
        val id = ImgurOptions.clientId(options[clientId])

        Imgur.clientId.implement { returnValue(string(id)) }
        // Answered before Volley sends them, failures included, so Sync's old Imgur keys never leave the phone.
        answerRequests(Imgur.answer)
        addToImageClient(Imgur.addTo)
        // Newer Imgur links put a title before the ID (/a/funny-cat-AbC1234), which Sync would cut to "funny".
        SyncMembers.IMGUR_ID.target().before { param(0).assign(Imgur.withoutTitle(param(0))) }
        // A post that links an album and got no thumbnail from Reddit takes the album's cover.
        SyncMembers.POST_THUMBNAIL.target().before {
            val cover = Imgur.postThumbnail(param(0))
            whenNotNull(cover) { returnValue(cover) }
        }
    }
}
