package app.x70ny0.patches.pressreader

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// The 7.3 line shows a custom "How we use your data" consent dialog from the OEM splash flow.
// The state decider (qp/w) asks for the GDPR dialog when the show_gdpr_consent_banner config flag
// is set and the GdprAccepted preference is still false. Clearing the flag read here makes the
// state machine behave as if consent was already accepted, so the app opens straight to its
// content and never shows the dialog. TSF (7.4 line) uses the equivalent pp/w consumer and has
// an additional Google consent prompt in pp/a, covered by RemoveConsentPromptPatch.
@Suppress("unused")
val removeConsentPromptLegacyPatch = patch(
    name = "Remove consent prompt",
    description = "Skips the \"How we use your data\" consent dialog, so the app opens straight " +
        "to its content without a consent prompt.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JN, COMPATIBILITY_OJOGO)

    execute {
        val decide = method("Lqp/w;", "invoke", "Ljava/lang/Object;", "Ljava/lang/Object;")
        val flag = decide.indexOfOnly("show_gdpr_consent_banner read") {
            it.accessesField("Lam/a\$p;", "H")
        }
        // Clear into the same register the flag was read into, rather than a hardcoded one.
        val reg = decide.getInstruction<OneRegisterInstruction>(flag).registerA
        decide.replaceInstruction(flag, "const/4 v$reg, 0x0")
    }
}
