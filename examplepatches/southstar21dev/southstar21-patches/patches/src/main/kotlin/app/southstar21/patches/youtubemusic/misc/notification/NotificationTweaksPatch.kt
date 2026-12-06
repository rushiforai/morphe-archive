package app.southstar21.patches.youtubemusic.misc.notification

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.markYouTubeMusicPatchIncluded
import app.southstar21.patches.youtubemusic.misc.extension.requireGmsCoreSupport
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/notification/NotificationTweaksPatch;"

@Suppress("unused")
val youTubeMusicNotificationTweaksPatch = bytecodePatch(
    name = "Notification tweaks",
    description = "Puts the repeat button in the playback notification where the like button was, and can " +
        "leave the album art out of the notification and the lock screen, with a plain color in its place. " +
        "Pick them in the southstar21 Patches menu in the top bar. " +
        "Requires Morphe Patches with GmsCore support, applied together in Expert mode.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        // The custom buttons: the list is read once, then walked. Pass it through the extension
        // right after it's read, and tell the extension how to ask each button for its name.
        CustomActionsFingerprint.method.apply {
            val listIndex = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == Opcode.INVOKE_INTERFACE && ref != null &&
                    ref.returnType == "Ljava/util/List;" && ref.parameterTypes.isEmpty()
            }
            val moveResult = instructions.getOrNull(listIndex + 1)
            if (listIndex < 0 || moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Couldn't find the list of notification buttons")
            }
            val nameCall = instructions.drop(listIndex).firstNotNullOfOrNull { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.takeIf {
                    instruction.opcode == Opcode.INVOKE_INTERFACE &&
                        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
                }
            } ?: throw PatchException("Couldn't find the notification buttons' names")
            val list = (moveResult as OneRegisterInstruction).registerA
            addInstructions(
                listIndex + 2,
                """
                    invoke-static/range { v$list .. v$list }, $EXTENSION_CLASS->customActions(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$list
                """,
            )
            Fingerprint(
                definingClass = EXTENSION_CLASS,
                name = "actionNameMethod",
                returnType = "Ljava/lang/String;",
                parameters = listOf(),
            ).method.addInstructions(
                0,
                """
                    const-string v0, "${nameCall.name}"
                    return-object v0
                """,
            )
        }

        // The session's metadata, right before it's handed to the system.
        SessionMetadataFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == "Landroid/media/session/MediaSession;" && ref.name == "setMetadata"
            }
            val metadata = (instructions[index] as FiveRegisterInstruction).registerD
            addInstructions(
                index,
                """
                    invoke-static/range { v$metadata .. v$metadata }, $EXTENSION_CLASS->metadata(Landroid/media/MediaMetadata;)Landroid/media/MediaMetadata;
                    move-result-object v$metadata
                """,
            )
        }

        // The notification's large icon: the art is read from the player and set only if not null.
        PlaybackNotificationFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.returnType == "Landroid/graphics/Bitmap;" && ref.parameterTypes.isEmpty()
            }
            val moveResult = instructions.getOrNull(index + 1)
            if (moveResult?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Couldn't find the notification's album art")
            }
            val art = (moveResult as OneRegisterInstruction).registerA
            addInstructions(
                index + 2,
                """
                    invoke-static/range { v$art .. v$art }, $EXTENSION_CLASS->largeIcon(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                    move-result-object v$art
                """,
            )
        }

        markYouTubeMusicPatchIncluded(EXTENSION_CLASS)
    }

    // Stops the build without Morphe Patches' GmsCore support (see requireGmsCoreSupport).
    finalize {
        requireGmsCoreSupport()
    }
}
