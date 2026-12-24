// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.galleries

import app.edbfi.extension.syncforreddit.bindings.Galleries
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.VOLLEY_RESPONSE
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.method
import app.reseam.patch.patch

private val galleryUrl = method("Sync Reddit gallery lookup") {
    params(Type.String)
    returns(Type.String)
    strings("https://oauth.reddit.com/api/info.json?id=t3_", "?is_gallery=true")
}

private val galleryResponse = method("Parse Sync Reddit gallery") {
    name("parseNetworkResponse")
    params(VOLLEY_RESPONSE)
    returns("com.android.volley.Response")
    strings("media_metadata", "gallery_data", "Could not load gallery")
}

val fixGalleries = patch(SyncPatchStrings.fixGalleries) {
    description(SyncPatchStrings.fixGalleriesDescription)
    compatibleWith(syncForReddit)
    dependsOn(volley)

    execute {
        check(galleryResponse.owner == galleryUrl.owner) { "Expected Sync's gallery URL and parser in one request class" }

        galleryUrl.after { result.assign(Galleries.pageUrl(result)) }
        // Before the parser makes its cache entry: the cache then holds the repaired listing.
        galleryResponse.before { param(0).assign(Galleries.read(thisObject, param(0))) }
    }
}
