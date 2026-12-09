package app.zaxor.patches.maps.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.microg.MicrogSelection
import app.zaxor.patches.shared.isParamIntact

internal val hideSignInButtonPatch = bytecodePatch(
    description = "Removes the \"Sign in\" pill from the account sheet.",
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        if (MicrogSelection.replaces(this, "Remove sign-in prompts")) return@execute
        // Every constructor ends by hiding the view. p1 is the Context in all of
        // them and is dead by the time the constructor returns, so it can hold
        // the GONE constant without adding a register.
        SignInButtonWrapperFingerprint.classDef.methods
            .filter { it.name == "<init>" && it.isParamIntact(0) }
            .forEach { constructor ->
                if (app.zaxor.patches.shared.isParamRegisterClobbered(constructor, 0)) return@forEach
                val returns = constructor.implementation!!.instructions
                    .withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                // Insert back to front so earlier indices stay valid.
                returns.reversed().forEach { index ->
                    constructor.addInstructions(
                        index,
                        """
                            const/16 p1, 0x8
                            invoke-virtual { p0, p1 }, Landroid/view/View;->setVisibility(I)V
                        """,
                    )
                }
            }
    }
}
