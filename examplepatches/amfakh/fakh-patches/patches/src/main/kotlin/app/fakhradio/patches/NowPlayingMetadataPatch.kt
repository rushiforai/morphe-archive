/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.patches

import app.fakhradio.patches.shared.Constants.COMPATIBILITY_RADIO_ID
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SERVICE = "Lcom/appgeneration/ituner/media/service2/MediaService2;"
private const val METADATA = "Landroid/support/v4/media/MediaMetadataCompat;"
private const val EXTENSION = "Lapp/fakhradio/extension/NowPlaying;"

/** The call that hands metadata to the media session: a `void` method of one `MediaMetadataCompat`. */
private fun isSetMetadata(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean =
    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(METADATA)
    } == true

/**
 * The service method that hands new metadata to its media session, found by the call (R8 renamed the session class
 * and its methods). The app puts the station in DISPLAY_TITLE, the song in TITLE/ARTIST, and only http URLs for the
 * artwork, which SystemUI does not download, so the media card shows the station and no picture.
 */
private val setSessionMetadataFingerprint = Fingerprint(
    definingClass = SERVICE,
    returnType = "V",
    custom = { method, _ -> method.implementation?.instructions?.any(::isSetMetadata) == true },
)

@Suppress("unused")
val nowPlayingMetadataPatch = patch(
    name = "Song info in media notification",
    description = "Shows the song title and album art in the media notification, instead of the station name.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RADIO_ID)
    category("Feature")
    extendWith("extensions/extension.mpe")

    execute {
        val method = setSessionMetadataFingerprint.method
        val index = method.instructions.indexOfFirst(::isSetMetadata)
        val call = method.getInstruction<FiveRegisterInstruction>(index)
        // The call is `session.setMetadata(metadata)`: registers C and D, both low enough for invoke-static.
        method.addInstructions(
            index,
            """
                invoke-static { v${call.registerC}, v${call.registerD} }, $EXTENSION->decorate(Ljava/lang/Object;Landroid/os/Parcelable;)Landroid/os/Parcelable;
                move-result-object v${call.registerD}
                check-cast v${call.registerD}, $METADATA
            """,
        )
    }
}
