// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.tenor

import app.edbfi.extension.syncforreddit.tenor.bindings.TenorImages
import app.edbfi.patches.syncforreddit.ImageClientPart
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.patch

val fixTenorPreviews = patch(SyncPatchStrings.fixTenorPreviews) {
    description(SyncPatchStrings.fixTenorPreviewsDescription)
    compatibleWith(syncForReddit)
    dependsOn(imageClient)

    execute { addToImageClient(ImageClientPart.TENOR, TenorImages.addTo) }
}
