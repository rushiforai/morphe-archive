// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.tenor

import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.imageClientHookPatch
import app.edbfi.patches.syncforreddit.volleyPatch

@Suppress("unused")
val fixTenorPatch =
    catalogPatch(Catalog.TENOR) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch, imageClientHookPatch)

        execute { addToImageClient("Tenor") }
    }
