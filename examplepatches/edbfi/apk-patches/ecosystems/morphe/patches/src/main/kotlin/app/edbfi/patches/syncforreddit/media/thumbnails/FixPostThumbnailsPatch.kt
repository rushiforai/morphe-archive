// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.thumbnails

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.registers
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val fixPostThumbnailsPatch =
    catalogPatch(Catalog.THUMBNAILS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            val method = SyncMembers.POST_THUMBNAIL.mutable()
            val result = 2 + method.only(
                "read of the thumbnail's URL",
                string("thumbnail"),
                methodCall(smali = "Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;"),
                opcode(Opcode.MOVE_RESULT_OBJECT),
            )
            // Listings escape & as &amp; in the URL. Decoding it here, as it is read, leaves titles and other text
            // to the app, which decodes them itself.
            method.pass(result + 1, "v${method.registers(result).first()}", facade("Thumbnails").method("decode"))
        }
    }
