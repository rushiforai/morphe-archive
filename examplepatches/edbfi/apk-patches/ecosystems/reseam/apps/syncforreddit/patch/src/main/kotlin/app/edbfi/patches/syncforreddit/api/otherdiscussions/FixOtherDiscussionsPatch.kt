// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.otherdiscussions

import app.edbfi.extension.syncforreddit.otherdiscussions.bindings.OtherDiscussions
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.method
import app.reseam.patch.patch

/** Sync's check for an "Other discussions" listing key, `seen###<URL-encoded link>`. */
private val isDiscussion = method("Other discussions listing key check") {
    strings("seen###")
    params(Type.String)
    returns(Type.Boolean)
    flags(AccessFlags.STATIC)
}

/**
 * Builds every post listing's URL from its key, given twice (second and third parameters). "Other discussions" becomes
 * `submit.json?url=`; a search key, `search###<subreddit>###<query>`, becomes `search.json?q=`.
 */
private val postsUrl = method("Posts request URL builder") {
    strings("submit.json?url=", "search.json?q=")
    paramCount(6)
    param(1, Type.String)
    param(2, Type.String)
    returns(Type.String)
    flags(AccessFlags.STATIC)
    calls(isDiscussion)
}

val fixOtherDiscussions = patch(SyncPatchStrings.fixOtherDiscussions) {
    description(SyncPatchStrings.fixOtherDiscussionsDescription)
    compatibleWith(syncForReddit)

    execute {
        postsUrl.method
        // Reddit refuses submit.json?url=. As a search key, Sync's own search code builds the request: on
        // oauth.reddit.com with the token, its sort, paging and NSFW setting. The listing keeps its key and title.
        postsUrl.before {
            param(1).assign(OtherDiscussions.asSearch(param(1)))
            param(2).assign(OtherDiscussions.asSearch(param(2)))
        }
    }
}
