// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.tenor

import app.edbfi.extension.syncforreddit.bindings.Tenor
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.patch

val fixTenorPreviews = patch(SyncPatchStrings.tenor) {
    description(SyncPatchStrings.tenorDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley, imageClient)

    execute {
        addToImageClient(Tenor.addTo)
    }
}
