// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.subredditlinks

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.SubredditLinks
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.before
import app.reseam.patch.patch

val fixSubredditLinks = patch(SyncPatchStrings.subredditlinks) {
    description(SyncPatchStrings.subredditlinksDescription)
    compatibleWith(syncForReddit)
    execute {
        // Sync's checks and what reads the names see such a link without its query and on https://www.reddit.com. Every
        // other check still gets it whole.
        SyncMembers.NAMED_LINKS.forEach { link ->
            link.target().before { param(0).assign(SubredditLinks.plain(param(0))) }
        }
    }
}
