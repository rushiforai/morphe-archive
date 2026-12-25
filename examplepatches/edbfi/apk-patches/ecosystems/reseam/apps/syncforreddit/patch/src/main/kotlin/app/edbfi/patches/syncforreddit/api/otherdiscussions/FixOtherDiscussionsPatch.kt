// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.otherdiscussions

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.OtherDiscussions
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.before
import app.reseam.patch.patch

val fixOtherDiscussions = patch(SyncPatchStrings.otherdiscussions) {
    description(SyncPatchStrings.otherdiscussionsDescription)
    compatibleWith(syncForReddit)

    execute {
        // Reddit refuses submit.json?url=. As a search key, Sync's own search code builds the request: on
        // oauth.reddit.com with the token, its sort, paging and NSFW setting. The listing keeps its key and title.
        SyncMembers.POSTS_URL.target().before {
            param(1).assign(OtherDiscussions.asSearch(param(1)))
            param(2).assign(OtherDiscussions.asSearch(param(2)))
        }
    }
}
