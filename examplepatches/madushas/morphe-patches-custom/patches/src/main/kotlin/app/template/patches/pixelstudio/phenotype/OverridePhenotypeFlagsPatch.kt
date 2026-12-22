package app.template.patches.pixelstudio.phenotype

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.PIXEL_STUDIO_COMPATIBILITY

/** Advanced selective flag overrides with an untouched fallback for every other flag. */
@Suppress("unused")
val pixelStudioOverridePhenotypeFlagsPatch = patch(
    name = "Override Phenotype flags",
    description = "Overrides selected numeric Phenotype flag IDs in pma.a(package, flagId). " +
        "Use comma-separated force-true and force-false lists; matching flags return Nwu.P " +
        "and every other flag follows the stock implementation. Off by default; incorrect " +
        "flags can break models or crash the app.",
    default = false,
) {
    compatibleWith(PIXEL_STUDIO_COMPATIBILITY)

    val forceTrue by stringOption(
        key = "forceTrueFlags",
        title = "Force-true flag IDs",
        description = "Comma-separated numeric Phenotype flag IDs, for example 45704442.",
        default = "",
    )
    val forceFalse by stringOption(
        key = "forceFalseFlags",
        title = "Force-false flag IDs",
        description = "Comma-separated numeric Phenotype flag IDs to disable.",
        default = "",
    )

    execute {
        val overrides = parseFlagOverrides(forceTrue, forceFalse)
        if (overrides.isEmpty()) {
            println("Override Phenotype flags: no IDs selected; stock flags preserved")
            return@execute
        }
        phenotypeFlagReader.method.addInstructions(0, phenotypeOverrideGate(overrides))
    }
}
