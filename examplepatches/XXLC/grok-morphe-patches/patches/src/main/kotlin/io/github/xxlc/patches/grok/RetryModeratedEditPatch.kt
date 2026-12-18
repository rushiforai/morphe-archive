package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

private object CanRetryFailedPlaceholderFingerprint : Fingerprint(
    definingClass = GrokNames.FAILED_PLACEHOLDER_POLICY,
    name = GrokNames.FAILED_PLACEHOLDER_CAN_RETRY_METHOD,
    isStatic = true,
    returnType = "Z",
    parameters = listOf(
        "Lai/x/grok/image/api/error/ImagineGenerationException;",
        GrokNames.FAILED_PLACEHOLDER_CTAS,
    ),
    filters = listOf(
        fieldAccess(
            definingClass = GrokNames.FAILED_PLACEHOLDER_CTAS,
            name = GrokNames.FAILED_PLACEHOLDER_NEEDS_UPGRADE_NAME,
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
        ),
        fieldAccess(
            definingClass = GrokNames.FAILED_PLACEHOLDER_CTAS,
            name = GrokNames.FAILED_PLACEHOLDER_MODERATED_PROMPT_NAME,
            type = GrokNames.MODERATED_PROMPT,
            opcode = Opcode.IGET_OBJECT,
        ),
        opcode(Opcode.INSTANCE_OF),
    ),
)

@Suppress("unused")
val retryModeratedEditPatch = bytecodePatch(
    name = "Retry moderated generations",
    description = "Show the app's own Retry button next to Copy prompt and Dismiss on moderated Imagine image-edit and generation error screens, reusing Grok's built-in retry flow. Server-side moderation is unchanged, so a retried request can be moderated again. Not tested on a device.",
    default = true,
) {
    compatibleWith(grokCompatibility)
    val enabled by enabledOption(default = true)

    execute {
        if (enabled != true) return@execute
        CanRetryFailedPlaceholderFingerprint.method.apply {
            // .locals 3, static with p0 (v3 = exception) and p1 (v4 = FailedPlaceholderCtas?).
            requireRegisterCount(5)
            val needsUpgradeIndex = indexOfReference(Opcode.IGET_BOOLEAN, GrokNames.FAILED_PLACEHOLDER_NEEDS_UPGRADE)
            val moderatedPromptIndex = indexOfReference(Opcode.IGET_OBJECT, GrokNames.FAILED_PLACEHOLDER_MODERATED_PROMPT)
            requireRegisters(needsUpgradeIndex, 2, 4)
            requireRegisters(moderatedPromptIndex, 4, 4)
            check(
                implementation!!.instructions[moderatedPromptIndex + 1].opcode == Opcode.GOTO &&
                    implementation!!.instructions[moderatedPromptIndex + 3].opcode == Opcode.IF_EQZ,
            ) {
                "Moderated prompt branch in failed-placeholder retry policy does not match original smali: $this"
            }
            requireRegisters(moderatedPromptIndex + 3, 4)
            // The policy returns false whenever ctas.moderatedPrompt is non-null, which hides the built-in
            // Retry button. Clear p1 right after that read so moderated items continue to the original
            // checks (upgrade-required and non-retryable exception types still return false).
            addInstruction(moderatedPromptIndex + 1, "const/4 p1, 0x0")
        }
    }
}
