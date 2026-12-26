// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.thumbnails

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.patch
import app.reseam.patch.points

private const val REPLACE_PROTO = "(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;"

private val thumbnailRead = SyncMembers.POST_THUMBNAIL.target().points("Read the listing's thumbnail URL") {
    invokeVirtual { owner("org.json.JSONObject"); name("optString"); params(Type.String) }
    argument(1) { string("thumbnail") }
    then { resultOf(Type.String) }
}.single().captureAs("url", Type.String)

val fixPostThumbnails = patch(SyncPatchStrings.thumbnails) {
    description(SyncPatchStrings.thumbnailsDescription)
    compatibleWith(syncForReddit)

    execute {
        // Listings escape & as &amp; in the URL. Decoding it here, as it is read, leaves titles and other text to Sync,
        // which decodes them itself.
        thumbnailRead.after {
            capture("url").assign(capture("url").callVirtual("java.lang.String", "replace", REPLACE_PROTO, string("&amp;"), string("&")))
        }
    }
}
