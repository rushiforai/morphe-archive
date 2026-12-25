// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.layout.gfycat

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.passOnEveryPath
import app.edbfi.patches.shared.registers
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private val GFYCAT = facade("Gfycat")
private const val STRING = "Ljava/lang/String;"

@Suppress("unused")
val hideGfycatPreviewsPatch =
    catalogPatch(Catalog.GFYCAT) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            // The app's own rule for a Gfycat link is what sends one to Gfycat's dead hosts, so it is the patch's rule.
            fillStandIn(GFYCAT.method("isGfycat"), SyncMembers.IS_GFYCAT)
            hideCommentPreview()
            // Parses a Gfycat link post as a plain link (3), as the app parses any other link: with Reddit's own preview it
            // gets type 9 and shows that, without one it shows the link. As a video (4) it would show a dead poster or the
            // link as its image, and Enhanced autoplay would ask the image server for it. The JSON comes first, then its type.
            SyncMembers.POST_MEDIA.mutable().pass(0, "p1", GFYCAT.method("parsedType"), "p0 .. p1")
        }
    }

/** Skips the preview the app adds after a Gfycat link in comments and posts, loaded from its dead image server. */
private fun hideCommentPreview() {
    val method = SyncMembers.RENDER_HTML.mutable()
    // The last test before the preview, `if (link.contains("tenor.com")) preview = true`, then `if (preview)`.
    val tenor = method.only(
        "\"tenor.com\" test",
        string("tenor.com"),
        methodCall(smali = "$STRING->contains(Ljava/lang/CharSequence;)Z"),
        opcode(Opcode.MOVE_RESULT),
        opcode(Opcode.IF_EQZ),
        opcode(Opcode.MOVE),
        opcode(Opcode.IF_EQZ),
    )
    val decision = tenor + 5
    val link = method.registers(tenor + 1).first()
    val preview = method.registers(decision).first()
    // Every branch to the decision has to ask too.
    method.passOnEveryPath(decision, "v$preview", GFYCAT.method("showsPreview"), "v$link, v$preview")
}
