// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.commentimages

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private val COMMENT_IMAGES = facade("CommentImages")
private const val STRING = "Ljava/lang/String;"
private const val PARAMETER = "Landroid/net/Uri;->getQueryParameter($STRING)$STRING"

@Suppress("unused")
val showCommentImagesPatch =
    catalogPatch(Catalog.COMMENTIMAGES) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            saveSizes()
            // The one way to Sync's HTML renderer. Its options say whether it draws images here.
            SyncMembers.SHOW_HTML.mutable().pass(0, "p2", COMMENT_IMAGES.method("show"), "p1 .. p2")
            fillStandIn(
                COMMENT_IMAGES.method("imageWidth"),
                locals = 0,
                """
                    check-cast p0, ${SyncMembers.IMAGE_WIDTH.owner}
                    iget p0, p0, ${SyncMembers.IMAGE_WIDTH.smali()}
                    return p0
                """,
            )
            fillStandIn(
                COMMENT_IMAGES.method("showsPreviews"),
                locals = 1,
                """
                    invoke-static { }, ${SyncMembers.SETTINGS_NOW.smali()}
                    move-result-object v0
                    iget-boolean v0, v0, ${SyncMembers.INLINE_PREVIEWS.smali()}
                    return v0
                """,
            )
            // Sync's check before it redraws a text for an image that has loaded.
            val redraw = SyncMembers.REDRAW_IMAGE.mutable()
            val check = redraw.only("check that the text is laid out", methodCall(name = "isLaidOut"), opcode(Opcode.MOVE_RESULT), opcode(Opcode.IF_EQZ))
            redraw.replace(check, "invoke-static { v${redraw.registers(check).first()} }, ${COMMENT_IMAGES["canRedraw"]}")
            // The width is read first, then the height.
            val renderer = SyncMembers.RENDER_HTML.mutable()
            val width = renderer.only(
                "read of the image's width",
                methodCall(smali = PARAMETER),
                opcode(Opcode.MOVE_RESULT_OBJECT),
                methodCall(smali = "Ljava/lang/Integer;->parseInt($STRING)I"),
                opcode(Opcode.MOVE_RESULT),
                methodCall(smali = PARAMETER),
            )
            val (link, name) = renderer.registers(width)
            renderer.replace(width, "invoke-static { v$link, v$name }, ${COMMENT_IMAGES["drawnWidth"]}")
        }
    }

/** Adds the images' sizes to the HTML Sync saves of a comment. Its Markdown, saved just before, stays as it is. */
private fun saveSizes() {
    val method = SyncMembers.PARSE_POST.mutable()
    val body = method.only("read of the comment's text", string("body"), methodCall(smali = "Lorg/json/JSONObject;->getString($STRING)$STRING"))
    val save = method.only(
        "save of the comment's HTML",
        string("body_processed"),
        methodCall(smali = "Landroid/content/ContentValues;->put($STRING$STRING)V"),
    )
    // The register of the comment's JSON is set once, at the method's start.
    val comment = method.registers(body + 1).first()
    val html = method.registers(save + 1).last()
    method.pass(save, "v$html", COMMENT_IMAGES.method("addSizes"), "v$comment, v$html")
}
