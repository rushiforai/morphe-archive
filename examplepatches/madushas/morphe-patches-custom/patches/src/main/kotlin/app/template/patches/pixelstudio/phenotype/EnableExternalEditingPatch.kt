package app.template.patches.pixelstudio.phenotype

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.PIXEL_STUDIO_COMPATIBILITY

/** Enables only the 45704442 external-editor integration gate. */
@Suppress("unused")
val pixelStudioEnableExternalEditingPatch = patch(
    name = "Enable external editing",
    description = "Forces Phenotype flag 45704442 true so ikf can enable the exported " +
        "ExternalEditActivity integration. No other device or feature flag is changed. " +
        "Verify the Google Photos / external-editor flow and AiCore model support on device.",
    default = false,
) {
    compatibleWith(PIXEL_STUDIO_COMPATIBILITY)

    execute {
        phenotypeFlagReader.method.addInstructions(
            0,
            phenotypeOverrideGate(linkedMapOf("45704442" to true)),
        )
    }
}
