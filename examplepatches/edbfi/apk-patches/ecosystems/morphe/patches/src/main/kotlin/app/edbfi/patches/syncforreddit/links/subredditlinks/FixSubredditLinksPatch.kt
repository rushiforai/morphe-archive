// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.subredditlinks

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.pass
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade

/**
 * Sync's checks and what reads the names see such a link without its query and on https://www.reddit.com. Every
 * other check still gets it whole.
 */
@Suppress("unused")
val fixSubredditLinksPatch =
    catalogPatch(Catalog.SUBREDDITLINKS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            val plain = facade("SubredditLinks").method("plain")
            SyncMembers.NAMED_LINKS.forEach { it.mutable().pass(0, "p0", plain) }
        }
    }
