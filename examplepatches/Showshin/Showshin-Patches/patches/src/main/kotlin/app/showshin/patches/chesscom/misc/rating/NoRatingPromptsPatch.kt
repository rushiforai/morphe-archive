package app.showshin.patches.chesscom.misc.rating

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.AccessFlags

private const val RATING_PROMPTS = "${Constants.EXTENSION_PACKAGE}/misc/RatingPrompts;"

@Suppress("unused")
val noRatingPromptsPatch = bytecodePatch(
    name = "No rating prompts",
    description = "The app doesn't ask you to rate it on Google Play. Switch it in Showshin's Patches.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("noRatingPromptsPatched")

        val manager = mutableClassDefBy("Lcom/chess/ratedialog/PleaseRateManager;")

        // 4.10.18: the public "should we ask now" check.
        val shouldAsk = manager.methods.singleOrNull {
            AccessFlags.PUBLIC.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
        if (shouldAsk != null) {
            shouldAsk.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $RATING_PROMPTS->allowed()Z
                    move-result v0
                    if-nez v0, :morphe_rating
                    return v0
                """,
                ExternalLabel("morphe_rating", shouldAsk.getInstruction(0)),
            )
        } else {
            // 4.10.23: the after-game hook that arms the prompt instead.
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
}
