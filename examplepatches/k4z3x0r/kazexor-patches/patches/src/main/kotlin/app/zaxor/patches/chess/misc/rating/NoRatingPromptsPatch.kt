/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.misc.rating

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched

private const val RATING_PROMPTS = "${Constants.EXTENSION_PACKAGE}/misc/RatingPrompts;"

@Suppress("unused")
val noRatingPromptsPatch = patch(
    name = "No rating prompts",
    description = "The app doesn't ask you to rate it on Google Play. Switch it in Chess X0R.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("noRatingPromptsPatched")

        val manager = mutableClassDefBy("Lcom/chess/ratedialog/PleaseRateManager;")

        // The after-game hook that arms the prompt.
        manager.methods.single {
            it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf("Z")
        }.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $RATING_PROMPTS->allowed()Z
                    move-result v0
                    if-nez v0, :morphe_rating
                    return-void
                """,
                ExternalLabel("morphe_rating", getInstruction(0)),
            )
        }
    }
}
