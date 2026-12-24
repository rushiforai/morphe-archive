// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.tenor

import app.edbfi.behaviour.syncforreddit.media.MediaLiteral
import app.edbfi.extension.syncforreddit.bindings.Tenor
import app.edbfi.patches.syncforreddit.ImageClientPart
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.media.mediaMethods
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.patch

private val tenorPreviews = mediaMethods(MediaLiteral.TENOR)

val fixTenorPreviews = patch(SyncPatchStrings.fixTenorPreviews) {
    description(SyncPatchStrings.fixTenorPreviewsDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley, imageClient)

    execute {
        tenorPreviews.forEach { it.method }
        addToImageClient(ImageClientPart.TENOR, Tenor.addTo)
    }
}
