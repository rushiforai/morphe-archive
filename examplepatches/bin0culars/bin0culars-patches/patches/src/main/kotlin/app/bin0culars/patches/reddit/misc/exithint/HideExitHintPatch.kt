package app.bin0culars.patches.reddit.misc.exithint

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.APPEARANCE_POPUPS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.APPEARANCE
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/HideExitHintPatch;"

@Suppress("unused")
val hideExitHintPatch =
    patch(
        name = "Hide exit hint",
        description = "Adds an option to hide the \"If you're trying to exit the app, swipe again\" hint when pressing back on Home. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.APPEARANCE)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "hide_exit_hint",
                    section = APPEARANCE,
                    title = "Hide exit hint",
                    summary = "Pressing back on Home no longer shows \"If you're trying to exit the app, swipe again\". Press back twice to leave Reddit as before.",
                    aiHint = "Remove the popup asking you to swipe or press back again to close",
                    default = false,
                    group = APPEARANCE_POPUPS,
                ),
            )

            hookExitHint(HomeExitHintFingerprint.match())
            // BottomNavBackExitDelegate only exists in 2026.49.0+.
            BottomNavExitHintFingerprint.matchOrNull()?.let(::hookExitHint)
        }
    }

private fun hookExitHint(match: Match) {
    val method = match.method
    val matches = match.instructionMatches
    val constIndex = matches[0].index
    val reg = method.getInstruction<OneRegisterInstruction>(constIndex).registerA
    val skipTarget = method.getInstruction(matches[3].index + 1)

    val smali =
        """
            invoke-static {}, $EXTENSION_CLASS->hideExitHint()Z
            move-result v$reg
            if-nez v$reg, :hide_exit_hint
        """.trimIndent()

    method.addInstructionsWithLabels(
        constIndex,
        smali,
        ExternalLabel("hide_exit_hint", skipTarget),
    )
}
