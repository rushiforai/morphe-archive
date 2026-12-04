// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.galleries

import app.edbfi.extension.syncforreddit.galleries.bindings.GalleryPages
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val NETWORK_RESPONSE = "com.android.volley.NetworkResponse"

private val galleryUrl = method("Sync Reddit gallery lookup") {
    params(Type.String)
    returns(Type.String)
    strings("https://oauth.reddit.com/api/info.json?id=t3_", "?is_gallery=true")
}

private val galleryResponse = method("Parse Sync Reddit gallery") {
    name("parseNetworkResponse")
    params(NETWORK_RESPONSE)
    returns("com.android.volley.Response")
    strings("media_metadata", "gallery_data", "Could not load gallery")
}

// The page's text, which both of the parser's JSONObject constructions read, inside its try.
private val galleryBody = galleryResponse.points("Gallery response text") {
    invokeDirect {
        owner(Type.String)
        name("<init>")
        params("[B")
    }
}.single().captureArgumentAs("body", 0)

val fixGalleries = patch(SyncPatchStrings.fixGalleries) {
    description(SyncPatchStrings.fixGalleriesDescription)
    compatibleWith(syncForReddit)

    execute {
        galleryUrl.method
        check(galleryResponse.owner == galleryUrl.owner) { "Expected Sync's gallery URL and parser in one request class" }
        galleryBody.index

        galleryUrl.after { result.assign(GalleryPages.pageUrl(result)) }
        galleryBody.after {
            val url = thisObject.callVirtual("com.android.volley.Request", "getUrl", "()Ljava/lang/String;")
            capture("body").assign(GalleryPages.listing(capture("body"), url))
        }
    }
}
