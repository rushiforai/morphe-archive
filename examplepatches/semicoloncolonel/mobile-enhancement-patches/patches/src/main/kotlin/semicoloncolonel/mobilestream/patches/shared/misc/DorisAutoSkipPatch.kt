package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.amc.shared.Constants as Amc
import semicoloncolonel.mobilestream.patches.shudder.shared.Constants as Shudder

// AMC+ 3.10.0 and Shudder 10.1.1 play through DICE's Doris player, whose UI
// keeps its names. The skip marker view (BaseSkipMarkerView in AMC+'s
// doris-ui, DorisSkipMarkerView in Shudder's custom UI) calls its private
// setActiveMarker(marker) whenever the active marker changes, then shows its
// skip button. A tap reports the marker to the player, which seeks past it.
// AMC+ markers are INTRO, RECAP, CREDITS, or CUSTOM; Shudder's are INTRO or
// CREDITS.
//
// The patch hands each new marker to DorisAutoSkip, which presses the view's
// own skip button (getSkipButton()) for an intro or recap the user chose.

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/shared/misc/DorisAutoSkip;"

@Suppress("unused")
val dorisAutoSkipPatch = bytecodePatch(
    name = AUTO_SKIP_TITLE,
    description = AUTO_SKIP_DESCRIPTION,
    default = false,
) {
    category("Playback")
    compatibleWith(Amc.PLAYER_FEATURES_COMPATIBILITY, Shudder.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val intros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Presses Skip Intro.",
        required = true,
    )
    val recaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Presses Skip Recap. Shudder has no recap markers.",
        required = true,
    )

    execute {
        setAutoSkipOptions(intros, recaps)

        val views = forEachMatchingMethod(
            classFilter = { classDef ->
                classDef.type.startsWith("Lcom/diceplatform/doris/") &&
                    classDef.methods.any { it.name == "getSkipButton" && it.parameterTypes.isEmpty() }
            },
            methodFilter = { method ->
                method.name == "setActiveMarker" && method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;")
            },
        ) { method ->
            method.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $EXTENSION->onActiveMarker(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
        if (views == 0) throw PatchException("Doris skip marker view not found")
    }
}
