// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.videodownloads

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val ELEMENT = "Lorg/w3c/dom/Element;"

@Suppress("unused")
val fixVideoDownloadsPatch =
    catalogPatch(Catalog.VIDEODOWNLOADS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            val method = SyncMembers.PARSE_MANIFEST.mutable()
            // Each check is set.getTextContent().contains(<literal>). v.redd.it now names its audio files
            // CMAF_AUDIO_*.mp4, so neither matches and the audio set is read as the video. The extension reads the
            // manifest's own contentType or mimeType instead, and answers with the text both checks look for.
            for (literal in listOf("DASH_audio", "audio")) {
                val text = method.only(
                    "\"$literal\" check",
                    methodCall(smali = "$ELEMENT->getTextContent()Ljava/lang/String;"),
                    opcode(Opcode.MOVE_RESULT_OBJECT),
                    string(literal),
                    methodCall(smali = "Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z"),
                )
                method.replace(text, "invoke-static { v${method.registers(text).first()} }, ${facade("Mpd")["text"]}")
            }
        }
    }
