package app.southstar21.patches.youtubemusic.layout.playercolor

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicPatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/playercolor/PlayerColorPatch;"

private const val PATCH_NAME = "Disable dynamic player color"

@Suppress("unused")
val youTubeMusicDisableDynamicPlayerColorPatch = youTubeMusicPatch(
    name = PATCH_NAME,
    description = "Keeps the full player's background one neutral color instead of changing with each " +
        "song's album art, and the Up next sheet and the lyrics too if you like. Switch it on and pick the color " +
        "(YouTube Music's default, black, dark grey or your own) in the southstar21 Patches menu in the top bar.",
    default = false,
) {
    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        // Both colors through the extension before the method uses them: the neutral color
        // while the patch is on. It also keeps the controller, to color the player again when
        // the setting changes.
        // p0 to p2 are the method's last registers: a non-range call reaches v15 at most.
        if (PlayerColorsFingerprint.method.implementation!!.registerCount > 16) {
            throw PatchException("Unexpected registers in the player's colors")
        }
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

        // The shade over a cover as wide as the player takes the song's colors on its own.
        optionalHook(PATCH_NAME, "cover shade") {
            CoverShadeFingerprint.method.apply {
                val colors = parameterTypes[0]
                addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->shadeColors(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object p1
                        check-cast p1, $colors
                    """,
                )
            }
        }

        // The Up next sheet's color, right before it's set: the sheet and the color go through
        // the extension, which keeps the sheet to color it again when the setting changes.
        QueueSheetColorFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.name == "setBackgroundColor" &&
                    ref.definingClass == "Lcom/google/android/apps/youtube/music/watchpage/ui/PlayerBottomSheet;"
            }
            if (index < 0) throw PatchException("Couldn't find the Up next sheet's color")
            val call = instructions[index] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected call for the Up next sheet's color")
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

        // The name of each panel shown over the player, which tells the lyrics from the others, read
        // where YouTube Music checks it for the comments.
        optionalHook(PATCH_NAME, "panel name") {
            PanelShownFingerprint.method.apply {
                val index = instructions.indexOfFirst(::isPanelName) + 1
                val name = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructions(
                    index + 1,
                    "invoke-static/range { v$name .. v$name }, $EXTENSION_CLASS->panelShown(Ljava/lang/String;)V",
                )
            }
        }

        markExtensionIncluded(EXTENSION_CLASS)
    }
}
