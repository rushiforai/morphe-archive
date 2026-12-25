// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.sharelinks

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.ShareLinks
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.before
import app.reseam.patch.patch

val fixShareLinks = patch(SyncPatchStrings.sharelinks) {
    description(SyncPatchStrings.sharelinksDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley)

    execute {
        ShareLinks.openResolved.implement {
            call(SyncMembers.OPEN_LINK.target(), param(0), param(1))
            returnVoid()
        }
        SyncMembers.ROUTE_LINK.target().before {
            // The share link is requested with the User-Agent Sync sends Reddit, Spoof client's when it is applied.
            whenTrue(ShareLinks.open(param(0), param(3), call(SyncMembers.USER_AGENT.target()))) {
                returnTrue()
            }
        }
    }
}
