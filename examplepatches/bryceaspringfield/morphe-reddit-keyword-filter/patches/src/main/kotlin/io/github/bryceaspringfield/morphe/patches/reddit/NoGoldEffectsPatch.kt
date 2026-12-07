package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val GOLD_EFFECTS_EXTENSION_CLASS =
    "Lio/github/bryceaspringfield/morphe/extension/reddit/GoldEffects;"

private const val GILDED_TINT = "Lcom/reddit/comments/presentation/composables/modifiers/b;"
private const val MODIFIER = "Lm6y;"
private const val COMPOSER = "Lj7l;"

private val goldEffectsLogger = Logger.getLogger("NoGoldEffectsPatch")

private fun app.morphe.patcher.patch.BytecodePatchContext.noGoldEffectsHook() {
    val method = mutableClassDefByOrNull(GILDED_TINT)?.methods?.firstOrNull {
        it.name == "a" &&
                it.parameterTypes.map { type -> type.toString() } == listOf(MODIFIER, "Z", COMPOSER) &&
                it.returnType == MODIFIER
    }
    if (method == null) {
        goldEffectsLogger.warning("Could not find the comment gilded tint modifier; the No Gold effects switch changes nothing")
        return
    }
    method.addInstructions(
        0,
        "invoke-static { p1 }, $GOLD_EFFECTS_EXTENSION_CLASS->goldFlashEnabled(Z)Z\nmove-result p1"
    )
    goldEffectsLogger.info("No Gold effects: routed the comment gilded tint through the extension")
}

@Suppress("unused")
val noGoldEffectsPatch = bytecodePatch(
    name = "No Gold effects",
    description = "Adds a switch in Settings > Morphe, off by default, that hides the gold animation, glow, " +
            "and shimmer on posts and comments given Gold.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    finalize {
        enableFeature("goldEffects")
        noGoldEffectsHook()
    }
}
