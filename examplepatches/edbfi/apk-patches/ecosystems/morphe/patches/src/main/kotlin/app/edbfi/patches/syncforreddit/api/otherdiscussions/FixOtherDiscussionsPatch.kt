// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.otherdiscussions

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.pass
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade

@Suppress("unused")
val fixOtherDiscussionsPatch =
    catalogPatch(Catalog.OTHERDISCUSSIONS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            // Reddit blocks the endpoints that list a link's posts (submit.json?url=, api/info?url=), but its search
            // still finds them with url:<link>. Turning the key into a search key lets the app's own search code build
            // the request: on oauth.reddit.com with the token, its sort, paging and NSFW setting, and a listing the
            // parser reads as it is. The listing keeps its "Other discussions" key and title.
            val method = SyncMembers.POSTS_URL.mutable()
            for (key in listOf("p2", "p1")) method.pass(0, key, facade("OtherDiscussions").method("asSearch"))
        }
    }
