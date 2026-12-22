// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.medialinks

import app.edbfi.extension.syncforreddit.medialinks.bindings.MediaLinks
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.links.sharelinks.routeLink
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.before
import app.reseam.patch.patch

val fixMediaLinks = patch(SyncPatchStrings.fixMediaLinks) {
    description(SyncPatchStrings.fixMediaLinksDescription)
    compatibleWith(syncForReddit)
    execute {
        // Before Sync classifies the link: it opens a video player link (reddit.com/link/<id>/video/<media ID>/player)
        // in a browser tab, where Reddit redirects it to a post that doesn't exist, and back into Sync. Its order
        // beside Fix share links' hook doesn't matter: a share link's path is never one this unwraps.
        routeLink.before { param(3).assign(MediaLinks.unwrap(param(3))) }
    }
}
