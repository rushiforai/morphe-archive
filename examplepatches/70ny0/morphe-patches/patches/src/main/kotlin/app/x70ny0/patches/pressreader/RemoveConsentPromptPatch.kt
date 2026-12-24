package app.x70ny0.patches.pressreader

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// TSF (7.4 line) has two consent prompts configured by default: the custom "How we use your
// data" GDPR screen read through zl.a.p.H in pp.w, and the Google consent screen read through
// zl.a.p.I0 in pp.a. Clearing both flags at their consumers makes the app behave as if both
// were already accepted. JN and O Jogo use the legacy GDPR consumer only (RemoveConsentPromptLegacyPatch).
@Suppress("unused")
val removeConsentPromptPatch = patch(
    name = "Remove consent prompt",
    description = "Skips the GDPR and Google consent prompts, so the app opens straight to its " +
        "content without a consent screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TSF)

    execute {
        val gdpr = method("Lpp/w;", "invoke", "Ljava/lang/Object;", "Ljava/lang/Object;")
        val gdprFlag = gdpr.indexOfOnly("show_gdpr_consent_banner read") {
            it.accessesField("Lzl/a\$p;", "H")
        }
        // Clear into the same register the flag was read into, rather than a hardcoded one.
        val gdprReg = gdpr.getInstruction<OneRegisterInstruction>(gdprFlag).registerA
        gdpr.replaceInstruction(gdprFlag, "const/4 v$gdprReg, 0x0")

        val google = method("Lpp/a;", "c", "V", "Ljava/lang/Object;")
        val googleFlag = google.indexOfOnly("show_google_consent read") {
            it.accessesField("Lzl/a\$p;", "I0")
        }
        val googleReg = google.getInstruction<OneRegisterInstruction>(googleFlag).registerA
        google.replaceInstruction(googleFlag, "const/4 v$googleReg, 0x0")
    }
}
