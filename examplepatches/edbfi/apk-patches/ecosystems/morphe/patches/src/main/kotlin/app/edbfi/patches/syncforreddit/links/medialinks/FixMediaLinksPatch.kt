// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.medialinks

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade

/**
 * Unwraps the link at the start of the app's link router (see Fix /s/ links), before the app classifies it. The app
 * opens a video player link (`reddit.com/link/<id>/video/<media ID>/player`) in a browser tab, where Reddit redirects
 * it to a post that doesn't exist, and back into the app.
 */
@Suppress("unused")
val fixMediaLinksPatch =
    catalogPatch(Catalog.MEDIALINKS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            // The URL is p3, which may be above v15. Its order beside Fix /s/ links' hook doesn't matter: a share
            // link's path is never one this unwraps.
            SyncMembers.ROUTE_LINK.mutable().insert(
                0,
                """
                    invoke-static/range { p3 .. p3 }, ${facade("MediaLinks")["unwrap"]}
                    move-result-object v0
                    move-object/from16 p3, v0
                """,
                locals = 1,
            )
        }
    }
