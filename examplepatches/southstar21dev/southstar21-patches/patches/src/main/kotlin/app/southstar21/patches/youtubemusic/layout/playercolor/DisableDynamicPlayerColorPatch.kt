package app.southstar21.patches.youtubemusic.layout.playercolor

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.markYouTubeMusicPatchIncluded
import app.southstar21.patches.youtubemusic.misc.extension.requireGmsCoreSupport
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/playercolor/PlayerColorPatch;"

@Suppress("unused")
val youTubeMusicDisableDynamicPlayerColorPatch = bytecodePatch(
    name = "Disable dynamic player color",
    description = "Keeps the full player's background one neutral color instead of changing with each " +
        "song's album art, and the Up next sheet and the lyrics too if you like. Switch it on and pick the color " +
        "(YouTube Music's default, black, dark grey or your own) in the southstar21 Patches menu in the top bar. " +
        "Requires Morphe Patches with GmsCore support, applied together in Expert mode.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        // Both colors through the extension before the method uses them: the neutral color
        // while the patch is on. It also keeps the controller, to color the player again when
        // the setting changes.
        PlayerColorsFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1, p2 }, $EXTENSION_CLASS->onColors(Ljava/lang/Object;II)V
                invoke-static { p1 }, $EXTENSION_CLASS->color(I)I
                move-result p1
                invoke-static { p2 }, $EXTENSION_CLASS->color(I)I
                move-result p2
            """,
        )

        // The Up next sheet's color, right before it's set: the sheet and the color go through
        // the extension, which keeps the sheet to color it again when the setting changes.
        QueueSheetColorFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.name == "setBackgroundColor" &&
                    ref.definingClass == "Lcom/google/android/apps/youtube/music/watchpage/ui/PlayerBottomSheet;"
            }
            val call = instructions[index] as FiveRegisterInstruction
            val sheet = call.registerC
            val color = call.registerD
            if (sheet > 15 || color > 15) throw PatchException("Unexpected registers in the Up next sheet's color")
            addInstructions(
                index,
                """
                    invoke-static { v$sheet, v$color }, $EXTENSION_CLASS->queueColor(Landroid/view/View;I)I
                    move-result v$color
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
