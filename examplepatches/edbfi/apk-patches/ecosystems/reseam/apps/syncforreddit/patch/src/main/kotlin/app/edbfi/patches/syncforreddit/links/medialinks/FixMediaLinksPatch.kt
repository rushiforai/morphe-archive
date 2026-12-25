// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.medialinks

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.MediaLinks
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.before
import app.reseam.patch.patch

val fixMediaLinks = patch(SyncPatchStrings.medialinks) {
    description(SyncPatchStrings.medialinksDescription)
    compatibleWith(syncForReddit)
    execute {
        // Before Sync classifies the link: it opens a video player link (reddit.com/link/<id>/video/<media ID>/player)
        // in a browser tab, where Reddit redirects it to a post that doesn't exist, and back into Sync. Its order
        // beside Fix share links' hook doesn't matter: a share link's path is never one this unwraps.
        SyncMembers.ROUTE_LINK.target().before { param(3).assign(MediaLinks.unwrap(param(3))) }
    }
}
