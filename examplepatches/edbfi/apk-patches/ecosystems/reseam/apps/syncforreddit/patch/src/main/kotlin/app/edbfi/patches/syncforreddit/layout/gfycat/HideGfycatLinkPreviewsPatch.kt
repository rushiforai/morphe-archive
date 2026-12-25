// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.layout.gfycat

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.Gfycat
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.opcode
import app.reseam.patch.patch
import app.reseam.patch.points

val hideGfycatLinkPreviews = patch(SyncPatchStrings.gfycat) {
    description(SyncPatchStrings.gfycatDescription)
    compatibleWith(syncForReddit)

    execute {
        val commentPreviewBranch = SyncMembers.RENDER_HTML.target().points {
            invokeVirtual { owner(Type.String); name("contains") }
            argument(1) { string("tenor.com") }
        }.single().captureArgumentAs("url", 0)
            .next {
                resultOf(Type.Boolean)
                then { opcode(Opcode.IF_EQZ) }
                then { opcode(Opcode.MOVE) }
                then { opcode(Opcode.IF_EQZ) }
            }
            .captureAs("showPreview", Type.Boolean)

        Gfycat.isGfycat.implement { returnValue(call(SyncMembers.IS_GFYCAT.target(), param(0))) }

        // Sync's plain link path keeps an independent Reddit preview as type 9, or shows the bare link as type 3.
        SyncMembers.POST_MEDIA.target().before { param(1).assign(Gfycat.parsedType(param(0), param(1))) }
        commentPreviewBranch.before {
            capture("showPreview").assign(Gfycat.showsPreview(capture("url"), capture("showPreview")))
        }
    }
}
