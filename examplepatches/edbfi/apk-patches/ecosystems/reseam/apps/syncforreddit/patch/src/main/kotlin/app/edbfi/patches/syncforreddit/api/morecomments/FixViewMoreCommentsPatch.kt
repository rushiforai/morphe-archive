// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.morecomments

import app.edbfi.extension.syncforreddit.bindings.MoreComments
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.patch

val fixViewMoreComments = patch(SyncPatchStrings.morecomments) {
    description(SyncPatchStrings.morecommentsDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley)

    execute {
        // Reddit refuses the endpoint.
        answerRequests(MoreComments.answer)
    }
}
