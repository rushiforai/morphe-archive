// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.fixvideodownloads

import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.smali
import app.edbfi.patches.shared.string
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ELEMENT = "Lorg/w3c/dom/Element;"

@Suppress("unused")
val fixVideoDownloadsPatch =
    patch(
        name = "Fix video downloads",
        description = "Fixes downloaded Reddit videos having only audio.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch)

        execute {
            val method = ManifestParserFingerprint.matchSingle().method
            val code = method.instructions
            // Each check is set.getTextContent().contains(<literal>). v.redd.it now names its audio files
            // CMAF_AUDIO_*.mp4, so neither matches and the audio set is read as the video. The extension reads the
            // manifest's own contentType or mimeType instead, and answers with the text both checks look for.
            val edits = listOf("DASH_audio", "audio").map { literal ->
                val at = code.indices.filter { code[it].string == literal }.one("\"$literal\" in ${method.name}")
                val text = code.getOrNull(at - 2) as? FiveRegisterInstruction
                val result = code.getOrNull(at - 1)
                val contains = code.getOrNull(at + 1) as? FiveRegisterInstruction
                if (text?.getReference<MethodReference>()?.smali() != "$ELEMENT->getTextContent()Ljava/lang/String;" ||
                    contains?.getReference<MethodReference>()?.smali() != "Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z" ||
                    result?.opcode != Opcode.MOVE_RESULT_OBJECT || contains.registerC != (result as OneRegisterInstruction).registerA ||
                    contains.registerD != (code[at] as OneRegisterInstruction).registerA
                ) {
                    throw PatchException("The \"$literal\" check in ${method.name} has changed")
                }
                method.replace(at - 2, "invoke-static { v${text.registerC} }, $EXTENSION/Mpd;->text($ELEMENT)Ljava/lang/String;")
            }
            edits.forEach { it.apply() }
        }
    }
