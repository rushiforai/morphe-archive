package app.dieroboter.patches.videotogif

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_VIDEO_TO_GIF

/**
 * Candidate 2: disable the rate-us prompts — and hide the settings row.
 *
 * Every rate prompt decision passes through Ca/c.l(Ua/h;)Z, which checks the
 * PH_ALLOWED_RATE_DIALOG_SOURCES config for the prompt's source. Its only
 * callers are the two rate-prompt drivers. Forcing it to false means no rate
 * dialog is ever considered allowed, regardless of source or counters.
 *
 * The "Rate us" row in the settings screen is a separate surface the gate
 * never controlled: it is declared in res/xml/ph_settings.xml and the
 * settings fragment only looks it up by key. So RateUsPreference's
 * constructor additionally calls Preference.setVisible(false) on itself
 * (obfuscated to x(Z)V in this build — identified by its callers: the SDK's
 * own preferences use it to show/hide themselves), which removes the row.
 */
@Suppress("unused")
val disableRatePromptsPatch = bytecodePatch(
    name = "Disable rate prompts",
    description = "Disables the in-app rate-us prompts (the SDK's rate-dialog source " +
        "gate always returns false) and hides the 'Rate us' row in the settings screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VIDEO_TO_GIF)

    execute {
        val rateDialogGate = RateDialogGateFingerprint.method
        // The prepended block writes v0; it must exist.
        if ((rateDialogGate.implementation?.registerCount ?: 0) < 1) {
            throw PatchException(
                "RateDialogGateFingerprint anchor failed: ${rateDialogGate.definingClass}->${rateDialogGate.name} " +
                    "has no registers for the v0 write"
            )
        }
        rateDialogGate.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        val rateUsConstructor = RateUsPreferenceConstructorFingerprint.method
        // v0 is the scratch register for the false literal; it must be a
        // real local, never an alias of p0 (this). The receiver itself is
        // addressed as p0 so the patch does not depend on the constructor's
        // local count.
        val impl = rateUsConstructor.implementation!!
        val paramRegisters = rateUsConstructor.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        } + 1
        if (impl.registerCount - paramRegisters < 1) {
            throw PatchException("RateUsPreference.<init> has no scratch local register")
        }
        // The inserted invoke-virtual {p0, v0} encodes registers in
        // 4 bits (v0..v15). p0 is not the last parameter, so check its
        // actual index (registerCount minus the parameter registers).
        if (impl.registerCount - paramRegisters > 15) {
            throw PatchException(
                "RateUsPreference.<init> p0 at v${impl.registerCount - paramRegisters} " +
                    "exceeds 4-bit register encoding"
            )
        }
        // Replace every return-void in place (descending, so earlier
        // indices stay valid): a branch label targeting the return then
        // lands on the hide block instead of jumping past it, and an
        // early return cannot skip the hide.
        val returnIndices = impl.instructions.indices.filter {
            impl.instructions[it].opcode == Opcode.RETURN_VOID
        }
        if (returnIndices.isEmpty()) {
            throw PatchException("RateUsPreference.<init> has no return-void")
        }
        for (index in returnIndices.asReversed()) {
            rateUsConstructor.replaceInstruction(index, "const/4 v0, 0x0")
            rateUsConstructor.addInstructions(
                index + 1,
                """
                    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->x(Z)V
                    return-void
                """
            )
        }
    }
}
