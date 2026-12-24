// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.media.videodownloads

import app.edbfi.extension.syncforreddit.bindings.Mpd
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.dex.invokeRegisters
import app.reseam.patch.dex.regA
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo

private const val ELEMENT = "Lorg/w3c/dom/Element;"

/** `RedditVideoRequest` reads a v.redd.it DASH manifest into the video and audio URLs a download muxes. */
private val downloadManifest = method("Reddit video download manifest parser") {
    params("com.android.volley.NetworkResponse")
    returns("com.android.volley.Response")
    strings("AdaptationSet", "DASH_audio", "audio", "Video url: ", "Audio url: ")
}

val fixVideoDownloads = patch(SyncPatchStrings.fixVideoDownloads) {
    description(SyncPatchStrings.fixVideoDownloadsDescription)
    compatibleWith(syncForReddit)

    execute {
        // The parser tests each AdaptationSet's text twice: set.getTextContent().contains(<literal>). v.redd.it now names
        // its audio files CMAF_AUDIO_*.mp4, so neither matches and the audio set is read as the video. The extension
        // reads the manifest's own contentType or mimeType instead, and answers with the text both checks look for.
        val texts = listOf("DASH_audio", "audio").map { literal ->
            val contains = downloadManifest.points("\"$literal\" audio check") {
                invokeVirtual { owner(Type.String); name("contains"); params("Ljava/lang/CharSequence;") }
                argument(1) { string(literal) }
            }.single()
            val text = contains.previous { invokeInterface { owner(ELEMENT); name("getTextContent"); params(); returns(Type.String) } }
            // getTextContent, its result, the literal, contains.
            val code = downloadManifest.method.instructions
            check(text.index == contains.index - 3 && contains.instruction.invokeRegisters?.firstOrNull() == code[text.index + 1].regA) {
                "The \"$literal\" check in ${downloadManifest.descriptor} has changed"
            }
            text
        }
        texts.forEach { it.redirectTo(Mpd.text) }
    }
}
