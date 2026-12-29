// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.random

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.mutable

private val RANDOM = facade("RandomFeed")

@Suppress("unused")
val fixRandomPatch =
    catalogPatch(Catalog.RANDOM) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // rif keeps the URI it asked for, so a refresh asks for another subreddit.
            RifMembers.LOADER_HEADERS.mutable().insert(0, "invoke-static { p2, p3, p4 }, ${RANDOM["redirect"]}")
            fillStandIn(RANDOM.method("userAgent"), RifMembers.USER_AGENT)
            fillStandIn(RANDOM.method("setUrl"), RifMembers.SET_URL)
        }
    }
