// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.imgur

import app.edbfi.behaviour.imgur.options.ImgurOptions
import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogOption
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.returnIf
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.facade
import app.edbfi.patches.syncforreddit.imageClientHookPatch
import app.edbfi.patches.syncforreddit.volleyPatch

private val IMGUR = facade("Imgur")

@Suppress("unused")
val fixImgurPatch =
    catalogPatch(Catalog.IMGUR) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch, imageClientHookPatch)

        val clientId by catalogOption(Catalog.IMGUR_IMGURCLIENTID, ImgurOptions.SYNC_DEFAULT_CLIENT_ID) { ImgurOptions.clientIdProblem(it) == null }

        execute {
            // Newer Imgur links put a title before the ID (/a/funny-cat-AbC1234), which the app would cut to "funny".
            SyncMembers.IMGUR_ID.mutable().pass(0, "p0", IMGUR.method("withoutTitle"), "p0")
            // A post that links an album and got no thumbnail from Reddit takes the album's cover.
            SyncMembers.POST_THUMBNAIL.mutable()
                .returnIf(0, locals = 1, "invoke-static/range { p0 .. p0 }, ${IMGUR["postThumbnail"]}")
            fillStandIn(IMGUR.method("clientId"), ImgurOptions.clientId(clientId!!))
            answerRequests("Imgur")
            addToImageClient("Imgur")
        }
    }
