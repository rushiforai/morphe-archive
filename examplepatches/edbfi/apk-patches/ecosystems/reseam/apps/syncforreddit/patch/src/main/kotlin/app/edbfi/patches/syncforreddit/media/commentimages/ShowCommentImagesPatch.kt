// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.commentimages

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.CommentImages
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.opcode
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo

/** Where Sync saves the HTML of a comment. Its Markdown is saved just before. */
private val saveHtml = SyncMembers.PARSE_POST.target().points("Save the comment's HTML") {
    invokeVirtual { owner("android.content.ContentValues"); name("put"); params(Type.String, Type.String) }
    argument(1) { string("body_processed") }
}.single().captureArgumentAs("html", 2)

private val readWidth = SyncMembers.RENDER_HTML.target().points("Read the image's width") {
    invokeVirtual { owner("android.net.Uri"); name("getQueryParameter") }
    argument(1) { string("width") }
}.single()

/** Sync's check before it redraws a text for an image that has loaded. */
private val checkLaidOut = SyncMembers.REDRAW_IMAGE.target().points("Check that the text is laid out") {
    invokeVirtual { name("isLaidOut") }
    then { resultOf(Type.Boolean) }
    then { opcode(Opcode.IF_EQZ) }
}.single().previous { invokeVirtual { name("isLaidOut") } }

val showCommentImages = patch(SyncPatchStrings.commentimages) {
    description(SyncPatchStrings.commentimagesDescription)
    compatibleWith(syncForReddit)

    execute {
        saveHtml.before { capture("html").assign(CommentImages.addSizes(param(2), capture("html"))) }
        // The one way to Sync's HTML renderer. Its options say whether it draws images here.
        SyncMembers.SHOW_HTML.target().before { param(2).assign(CommentImages.show(param(1), param(2))) }
        CommentImages.imageWidth.implement {
            returnValue(param(0).cast(SyncMembers.IMAGE_WIDTH.owner).field(SyncMembers.IMAGE_WIDTH.target()))
        }
        CommentImages.showsPreviews.implement {
            returnValue(call(SyncMembers.SETTINGS_NOW.target()).field(SyncMembers.INLINE_PREVIEWS.target()))
        }
        checkLaidOut.redirectTo(CommentImages.canRedraw)
        readWidth.redirectTo(CommentImages.drawnWidth)
    }
}
