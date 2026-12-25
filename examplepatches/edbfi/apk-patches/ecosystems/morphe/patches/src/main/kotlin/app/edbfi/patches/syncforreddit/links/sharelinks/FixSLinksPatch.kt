// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.sharelinks

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.returnIf
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.facade
import app.edbfi.patches.syncforreddit.volleyPatch

private val SHARE_LINKS = facade("ShareLinks")

@Suppress("unused")
val fixSLinksPatch =
    catalogPatch(Catalog.SHARELINKS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch)

        execute {
            // The extension opens the resolved link from the current screen as Sync does.
            fillStandIn(SHARE_LINKS.method("openResolved"), SyncMembers.OPEN_LINK)
            // The redirect is resolved with the User-Agent the app sends to Reddit, Spoof client's if applied.
            // The context is p0 and the URL p3; both may be above v15, which only move-object/from16 reaches.
            SyncMembers.ROUTE_LINK.mutable().returnIf(
                0,
                locals = 3,
                """
                    move-object/from16 v0, p0
                    move-object/from16 v1, p3
                    invoke-static { }, ${SyncMembers.USER_AGENT.smali()}
                    move-result-object v2
                    invoke-static/range { v0 .. v2 }, ${SHARE_LINKS["open"]}
                """,
            )
        }
    }
