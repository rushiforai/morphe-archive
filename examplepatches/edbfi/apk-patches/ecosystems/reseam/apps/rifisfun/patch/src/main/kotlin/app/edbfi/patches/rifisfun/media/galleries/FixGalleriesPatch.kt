// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.galleries

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.Galleries
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.field
import app.reseam.patch.patch

val fixGalleries = patch(RifPatchStrings.galleries) {
    description(RifPatchStrings.galleriesDescription)
    compatibleWith(rifIsFun)

    execute {
        for (url in listOf(RifMembers.GALLERY_URL, RifMembers.VIDEO_URL, RifMembers.THINGS_URL)) {
            url.target().after { result.assign(Galleries.pageUri(result)) }
        }
        val taskUri = RifMembers.TASK_URI.target()
        RifMembers.PARSE_GALLERY.target().before { param(0).assign(Galleries.galleryListing(param(0), thisObject.call(taskUri))) }
        RifMembers.PARSE_VIDEO.target().before { param(0).assign(Galleries.listing(param(0), thisObject.call(taskUri))) }
        RifMembers.PARSE_THINGS.target().before { param(0).assign(Galleries.listing(param(0), thisObject.field(RifMembers.LOADER_URI.target()))) }
    }
}
