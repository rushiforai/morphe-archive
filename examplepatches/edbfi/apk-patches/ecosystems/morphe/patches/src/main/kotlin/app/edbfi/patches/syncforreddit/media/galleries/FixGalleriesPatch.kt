// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.galleries

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.registers
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.facade
import app.edbfi.patches.syncforreddit.volleyPatch
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private val GALLERIES = facade("Galleries")

@Suppress("unused")
val fixGalleriesPatch =
    catalogPatch(Catalog.GALLERIES) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch)

        execute {
            // Reddit refuses /api/info for every post: Sync asks for the post's page instead.
            val url = SyncMembers.GALLERY_URL.mutable()
            val end = url.only("return", opcode(Opcode.RETURN_OBJECT))
            url.pass(end, "v${url.registers(end).first()}", GALLERIES.method("pageUrl"))
            // Before the parser makes its cache entry: the cache then holds the repaired listing.
            SyncMembers.PARSE_GALLERY.mutable().pass(
                0,
                "p1",
                GALLERIES.method("read"),
                "p0 .. p1",
            )
        }
    }
