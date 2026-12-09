package semicoloncolonel.mobilestream.patches.apnews.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.apnews.shared.Constants

// AP News 6.32.1. On the first launch the app shows a full-screen "WELCOME!"
// gate (com.apnews.app.ui.onboarding.PrivacyPolicyFragment) that, before you
// can reach any content, pops an "Ad Personalization" dialog (Allow / Opt out)
// and then needs an "Accept" tap. The gate records the ad-personalization
// choice as a OneTrust purpose and then marks onboarding done, so it only runs
// once.
//
// In onViewCreated the fragment:
//   - stores the ad-personalization answer in a String field: "CONFIRMED" for
//     Allow, "WITHDRAWN" for Opt out, "" until chosen;
//   - shows the dialog only while that field is still empty
//     (if (field.length() <= 0) ...);
//   - on Accept, saves the OneTrust consent (the ad-personalization purpose
//     carries that same field's value), persists it, and navigates on.
//
// This patch sets the field to "WITHDRAWN" at the top of onViewCreated, which
// is the privacy-preserving answer and also makes the app's own guard skip the
// dialog, then performs the Accept button's click at the end so the app's own
// path records the opt-out and moves straight into the content. Neither screen
// is shown. A later choice under the app's own privacy settings still applies.
//
// The welcome's class name is kept in this build; its fields are resolved by
// shape (the field read by String.length(); the one button with a click
// listener), so the patch does not depend on the obfuscated field names.

private const val FRAGMENT = "Lcom/apnews/app/ui/onboarding/PrivacyPolicyFragment;"

internal object PrivacyPolicyOnViewCreatedFingerprint : Fingerprint(
    definingClass = FRAGMENT,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setOnClickListener"
        } == true
    },
)

// The field reference of the nearest iget-object that writes [register], and
// that instruction's object (source) register, searching backward from [from].
private fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>.igetInto(
    from: Int,
    register: Int,
): Pair<FieldReference, Int> {
    for (i in from - 1 downTo 0) {
        val instruction = this[i]
        if (instruction.opcode == Opcode.IGET_OBJECT &&
            (instruction as TwoRegisterInstruction).registerA == register
        ) {
            return (instruction as ReferenceInstruction).reference as FieldReference to instruction.registerB
        }
    }
    throw PatchException("Skip ad personalization: could not resolve the field feeding register v$register")
}

@Suppress("unused")
val skipAdPersonalizationPatch = bytecodePatch(
    name = "Skip ad personalization",
    description = "Opts out of ad personalization and skips the welcome screen shown on the first launch.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = PrivacyPolicyOnViewCreatedFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // The tracking-consent String field: the one read by String.length()
        // in the dialog guard.
        val lengthIndex = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as MethodReference).let { reference ->
                    reference.definingClass == "Ljava/lang/String;" &&
                        reference.name == "length" &&
                        reference.returnType == "I"
                }
        }
        if (lengthIndex < 0) throw PatchException("Skip ad personalization: consent-field length() guard not found")
        val consentRegister = (instructions[lengthIndex] as FiveRegisterInstruction).registerC
        val (consentField, _) = instructions.igetInto(lengthIndex, consentRegister)
        if (consentField.definingClass != FRAGMENT || consentField.type != "Ljava/lang/String;") {
            throw PatchException("Skip ad personalization: consent field resolved to ${consentField.definingClass}->${consentField.name}")
        }

        // The Accept button: the single view with a click listener. Trace the
        // button back to its binding field so it can be clicked at the end.
        val clickIndex = instructions.indexOfLast {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setOnClickListener"
        }
        if (clickIndex < 0) throw PatchException("Skip ad personalization: Accept button click listener not found")
        val buttonRegister = (instructions[clickIndex] as FiveRegisterInstruction).registerC
        val (buttonField, bindingRegister) = instructions.igetInto(clickIndex, buttonRegister)
        val buttonIndex = instructions.indexOfLast {
            it.opcode == Opcode.IGET_OBJECT &&
                (it as TwoRegisterInstruction).registerA == buttonRegister &&
                (it as ReferenceInstruction).reference == buttonField
        }
        val (bindingField, _) = instructions.igetInto(buttonIndex, bindingRegister)
        if (bindingField.definingClass != FRAGMENT) {
            throw PatchException("Skip ad personalization: binding field resolved to ${bindingField.definingClass}->${bindingField.name}")
        }

        val consent = "${consentField.definingClass}->${consentField.name}:${consentField.type}"
        val binding = "${bindingField.definingClass}->${bindingField.name}:${bindingField.type}"
        val button = "${buttonField.definingClass}->${buttonField.name}:${buttonField.type}"

        // Click Accept at the end, so the app's own save + navigation run with
        // the opt-out recorded. Done first, so the index-0 insert below does not
        // shift this return's position.
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) throw PatchException("Skip ad personalization: onViewCreated has no return")
        method.addInstructions(
            returnIndex,
            """
                iget-object v0, p0, $binding
                iget-object v0, v0, $button
                invoke-virtual { v0 }, Landroid/view/View;->performClick()Z
            """,
        )

        // Opt out of ad personalization, and let the app's guard skip the dialog.
        method.addInstructions(
            0,
            """
                const-string v0, "WITHDRAWN"
                iput-object v0, p0, $consent
            """,
        )
    }
}
