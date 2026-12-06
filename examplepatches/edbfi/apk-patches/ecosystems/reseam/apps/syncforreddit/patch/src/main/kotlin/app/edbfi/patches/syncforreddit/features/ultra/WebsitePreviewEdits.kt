// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.extension.syncforreddit.websitepreviews.bindings.WebsitePreviews
import app.edbfi.patches.syncforreddit.ImageClientPart
import app.edbfi.patches.syncforreddit.addToImageClient
import app.reseam.patch.Type
import app.reseam.patch.klass
import app.reseam.patch.methods

/**
 * Sync's preview of a link: YouTube's own thumbnail for a video, and otherwise the image server's, which website
 * previews answer from the linked page.
 */
private val stockImageUrl = methods("Build the stock website preview URL") {
    inClass(klass("Website preview helper") { sourceFile("WebsitePreviewHelper.java") })
    params(Type.String)
    returns(Type.String)
    strings("https://ap.syncforreddit.com/image?url=", "https://i.ytimg.com/vi/", "/amp/s/")
}.single()

/** Website previews: Sync shows them with Ultra, under its **Website previews** switch, from [stockImageUrl]. */
internal fun resolveWebsitePreviewEdits(): () -> Unit {
    stockImageUrl.method
    return { addToImageClient(ImageClientPart.WEBSITE_PREVIEWS, WebsitePreviews.addTo) }
}
