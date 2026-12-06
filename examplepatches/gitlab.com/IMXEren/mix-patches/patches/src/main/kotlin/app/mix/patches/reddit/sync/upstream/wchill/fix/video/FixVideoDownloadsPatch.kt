/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.wchill.fix.video

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/mix/extension/syncforreddit/media/video/FixRedditVideoDownloadPatch;"
private const val GET_LINKS_METHOD = "getLinks([B)[Ljava/lang/String;"

@Suppress("unused")
val fixVideoDownloadsPatch = patch(
    name = "Fix video downloads",
    description = "Fixes a bug in Sync's MPD parser resulting in only the audio-track being saved.",
    default = true
) {
    dependsOn(sharedExtensionPatch)

    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val scanResult = ParseRedditVideoNetworkResponseFingerprint.instructionMatches
        val newInstanceIndex = scanResult.first().index
        val invokeDirectIndex = scanResult.last().index - 1

        val buildResponseInstruction =
            ParseRedditVideoNetworkResponseFingerprint.method.getInstruction<Instruction35c>(invokeDirectIndex)

        ParseRedditVideoNetworkResponseFingerprint.method.addInstructions(
            newInstanceIndex + 1,
            """
                # Get byte array from response.
                iget-object t0, p1, Lcom/android/volley/NetworkResponse;->data:[B

                # Parse the videoUrl and audioUrl from the byte array.
                invoke-static { t0 }, $EXTENSION_CLASS_DESCRIPTOR->$GET_LINKS_METHOD
                move-result-object t0

                # Get videoUrl (Index 0).
                const/4 t1, 0x0
                aget-object v${buildResponseInstruction.registerE}, t0, t1

                # Get audioUrl (Index 1).
                const/4 t2, 0x1
                aget-object v${buildResponseInstruction.registerF}, t0, t2

                # Register E and F are used to build the response.
            """,
        )
    }
}
