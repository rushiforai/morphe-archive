// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.commentimages

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.CommentImages
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.Type
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo

val showCommentImages = patch(RifPatchStrings.commentimages) {
    description(RifPatchStrings.commentimagesDescription)
    compatibleWith(rifIsFun)
    execute {
        // CommentImage calls rif's Glide through compile-only stubs.
        RifMembers.GLIDE.forEach { it.target().ref }
        // The extension sets the row's text instead, whether it is ready or still the comment's markdown.
        for (bind in RifMembers.BIND_COMMENTS) {
            val body = bind.target().points("Read the comment's markdown") { calls(RifMembers.COMMENT_BODY.target()) }.single()
            val setText = body.next {
                invokeVirtual { owner("android.widget.TextView"); name("setText"); params("java.lang.CharSequence"); returns(Type.Void) }
            }
            check(setText.index == body.index + 2) { "Expected rif to set a comment's text right after reading it" }
            setText.redirectTo(CommentImages.setText)
        }
        CommentImages.showsThumbnails.implement { returnValue(call(RifMembers.SHOWS_THUMBNAILS.target(), param(0))) }
    }
}
