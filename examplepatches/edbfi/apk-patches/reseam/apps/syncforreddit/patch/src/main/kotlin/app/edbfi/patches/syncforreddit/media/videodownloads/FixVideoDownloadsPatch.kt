// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.videodownloads

import app.edbfi.extension.syncforreddit.videodownloads.bindings.Mpd
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.PointMatch
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.invokeRegisters
import app.reseam.patch.dex.jumps
import app.reseam.patch.dex.regA
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val ELEMENT = "Lorg/w3c/dom/Element;"

/** `RedditVideoRequest` reads a v.redd.it DASH manifest into the video and audio URLs a download muxes. */
private val downloadManifest = method("Reddit video download manifest parser") {
    params("com.android.volley.NetworkResponse")
    returns("com.android.volley.Response")
    strings("AdaptationSet", "DASH_audio", "audio", "Video url: ", "Audio url: ")
}

// The parser tests each AdaptationSet's text twice: contains("DASH_audio"), then contains("audio"). Each check is
// getTextContent() on the set; move-result; the literal; contains; move-result; the branch.
private val AUDIO_CHECKS = mapOf("DASH_audio" to Opcode.IF_NEZ, "audio" to Opcode.IF_EQZ)

private fun PointMatch.textContent() = invokeInterface {
    owner(ELEMENT)
    name("getTextContent")
    params()
    returns(Type.String)
}

/** The steps of a check after the result of its getTextContent() call. */
private fun PointMatch.audioCheck(literal: String, branch: Opcode) {
    then { string(literal) }
    then { invokeVirtual { owner(Type.String); name("contains"); params("Ljava/lang/CharSequence;") } }
    then { resultOf(Type.Boolean) }
    then { opcode(branch) }
}

val fixVideoDownloads = patch(SyncPatchStrings.fixVideoDownloads) {
    description(SyncPatchStrings.fixVideoDownloadsDescription)
    compatibleWith(syncForReddit)

    execute {
        val parser = downloadManifest.method
        val code = parser.instructions
        val jumpTargets = code.indices.flatMap { index ->
            val jumps = checkNotNull(parser.jumps(index)) { "Can't follow the control flow of ${parser.name}" }
            listOfNotNull(jumps.branch) + jumps.cases.values
        }.toSet()

        // Resolve and check both checks before the first edit.
        val branches = AUDIO_CHECKS.map { (literal, branchOpcode) ->
            val found = downloadManifest.points("\"$literal\" audio check") {
                textContent()
                then { resultOf(Type.String) }
                audioCheck(literal, branchOpcode)
            }.single()
            val at = found.index
            val text = found.previous { textContent() }.captureArgumentAs("set $literal", 0, ELEMENT)
            val branch = text.next {
                resultOf(Type.String)
                audioCheck(literal, branchOpcode)
            }.captureArgumentAs("isAudio $literal", 0, Type.Boolean)
            val (textCall, textResult, load, contains, result) = code.subList(at - 5, at)
            val set = textCall.invokeRegisters?.singleOrNull()
            check(
                text.index == at - 5 && branch.index == at && set != null &&
                    contains.invokeRegisters == listOf(textResult.regA, load.regA) &&
                    found.instruction.regA == result.regA &&
                    // No jump lands inside the sequence, where the set register may hold something else.
                    (at - 4..at).none { it in jumpTargets } &&
                    // Nothing between getTextContent and the branch may overwrite the set's register.
                    listOf(textResult, load, result).none { it.regA == set },
            ) { "The \"$literal\" check in ${parser.name} has changed" }
            literal to branch
        }

        // v.redd.it now names its audio files CMAF_AUDIO_*.mp4, so neither check matches and the audio set is read as
        // the video. Both branches now follow the manifest's own contentType or mimeType.
        branches.forEach { (literal, branch) ->
            branch.before { capture("isAudio $literal").assign(Mpd.isAudio(capture("set $literal"))) }
        }
    }
}
