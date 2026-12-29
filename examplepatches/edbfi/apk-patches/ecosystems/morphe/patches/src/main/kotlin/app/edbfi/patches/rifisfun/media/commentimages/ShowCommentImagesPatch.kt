// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.media.commentimages

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.find
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private val COMMENT_IMAGES = facade("CommentImages")

@Suppress("unused")
val showCommentImagesPatch =
    catalogPatch(Catalog.COMMENTIMAGES) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // CommentImage calls the app's Glide through compile-only stubs.
            RifMembers.GLIDE.forEach { it.find() }
            // The extension sets the row's text instead, whether it is ready or still the comment's markdown.
            for (bind in RifMembers.BIND_COMMENTS) {
                bind.mutable().run {
                    val setText = only(
                        "text of the comment",
                        callOf(RifMembers.COMMENT_BODY),
                        opcode(Opcode.MOVE_RESULT_OBJECT),
                        methodCall("Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"),
                    ) + 2
                    replace(setText, "invoke-static { ${registers(setText).joinToString { "v$it" }} }, ${COMMENT_IMAGES["setText"]}")
                }
            }
            fillStandIn(COMMENT_IMAGES.method("showsThumbnails"), RifMembers.SHOWS_THUMBNAILS)
        }
    }
