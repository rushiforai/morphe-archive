// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.galleries

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.Galleries
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.patch

val fixGalleries = patch(SyncPatchStrings.galleries) {
    description(SyncPatchStrings.galleriesDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley)

    execute {
        SyncMembers.GALLERY_URL.target().after { result.assign(Galleries.pageUrl(result)) }
        // Before the parser makes its cache entry: the cache then holds the repaired listing.
        SyncMembers.PARSE_GALLERY.target().before { param(0).assign(Galleries.read(thisObject, param(0))) }
    }
}
