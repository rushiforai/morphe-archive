// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.media.youtube

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.behaviour.rifisfun.app.RifUrls
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.rewriteStrings

@Suppress("unused")
val fixYouTubePatch =
    catalogPatch(Catalog.YOUTUBE) {
        compatibleWith(RIF_IS_FUN)

        execute {
            // The one origin is the player's `origin` var and the base URL, and so the Referer, of its page.
            RifMembers.YOUTUBE_OPTIONS.mutable().rewriteStrings(1, "origin") { if (it == RifUrls.STOCK_YOUTUBE_ORIGIN) RifUrls.YOUTUBE_ORIGIN else null }
        }
    }
