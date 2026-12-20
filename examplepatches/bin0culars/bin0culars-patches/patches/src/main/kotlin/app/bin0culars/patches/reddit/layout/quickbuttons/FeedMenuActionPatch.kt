package app.bin0culars.patches.reddit.layout.quickbuttons

import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.smali.ExternalLabel

internal val feedMenuActionPatch =
    patch(
        description = "Hooks Reddit feed post overflow action sheet for programmatic menu actions.",
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        extendWith("extensions/extension.mpe")

        execute {
            hookShowActionSheet()
        }
    }

private fun hookShowActionSheet() {
    val showMethod = ShowActionSheetFingerprint.method
    val (_, unitField) = findUnitReturn(showMethod)
    val originalFirst = showMethod.instructions.firstOrNull()
        ?: throw PatchException("No instructions in ${showMethod.definingClass}->${showMethod.name}")
    val invokeCall = if (showMethod.p0Register > 15) {
        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onFeedOverflowReady(Ljava/lang/Object;)Z"
    } else {
        "invoke-static { p0 }, $EXTENSION_CLASS->onFeedOverflowReady(Ljava/lang/Object;)Z"
    }
    showMethod.addInstructionsWithLabels(
        0,
        """
            $invokeCall
            move-result v0
            if-eqz v0, :show
            sget-object v0, ${unitField.definingClass}->${unitField.name}:${unitField.type}
            return-object v0
        """.trimIndent(),
        ExternalLabel("show", originalFirst),
    )
}
