// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.morecomments

import app.edbfi.extension.syncforreddit.morecomments.bindings.MoreComments
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.performRequest
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.method
import app.reseam.patch.patch

/** Sync's "View more" request, which must still post to the endpoint the extension answers. */
private val moreCommentsRequest = method("Sync more comments request constructor") {
    name("<init>")
    strings("api/morechildren?always_show_media=1&profile_img=true", "link_id", "children", "api_type")
}

val fixViewMoreComments = patch(SyncPatchStrings.fixViewMoreComments) {
    description(SyncPatchStrings.fixViewMoreCommentsDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley)

    execute {
        moreCommentsRequest.method
        performRequest.method

        // Reddit refuses the endpoint.
        answerRequests(MoreComments.answer)
    }
}
