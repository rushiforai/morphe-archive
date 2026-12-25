// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.morecomments

import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.volleyPatch

@Suppress("unused")
val fixMoreCommentsPatch =
    catalogPatch(Catalog.MORECOMMENTS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch)

        execute { answerRequests("MoreComments") }
    }
