// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.thumbnails

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.insertOnEveryPath
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val REPLACE = "Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;"

@Suppress("unused")
val fixPostThumbnailsPatch =
    catalogPatch(Catalog.THUMBNAILS) {
        compatibleWith(SYNC_FOR_REDDIT)

        execute {
            // Listings escape & as &amp; in the URL. Every listing's thumbnail URL reaches the method's last return, where v0
            // and v1 are free; where it is read, only one register is.
            val method = SyncMembers.POST_THUMBNAIL.mutable()
            val end = 3 + method.only(
                "return of the thumbnail's URL",
                string("https://"),
                methodCall(smali = REPLACE),
                opcode(Opcode.MOVE_RESULT_OBJECT),
                opcode(Opcode.RETURN_OBJECT),
            )
            val url = "v${method.registers(end).first()}"
            method.insertOnEveryPath(
                end,
                """
                    const-string v0, "&amp;"
                    const-string v1, "&"
                    invoke-virtual { $url, v0, v1 }, $REPLACE
                    move-result-object $url
                """,
                locals = 2,
            )
        }
    }
