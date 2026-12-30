package app.template.patches.shared.misc.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Google's ad consent form (User Messaging Platform, UMP), for the "Skip ad consent form" patches. The app still asks UMP
// whether consent is needed, because its privacy options in the settings depend on that answer. Only the form itself is
// left out. Nothing is answered for the user: UMP keeps "consent required", so canRequestAds() stays false.

/**
 * For UMP's `loadAndShowConsentFormIfRequired(Activity, OnConsentFormDismissedListener)`: it tells the listener at once
 * that there is nothing left to show, with the call the method itself makes when no form is required, on the same thread.
 */
internal fun MutableMethod.neverShowRequiredConsentForm() {
    val where = "Skip ad consent form: $definingClass->$name"
    val code = implementation?.instructions?.toList() ?: throw PatchException("$where has no code")
    val registers = implementation!!.registerCount
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "V" || parameterTypes.size != 2 || registers < 3) {
        throw PatchException("$where is not a static void (Activity, listener) with a local register")
    }

    // The "no form is required" branch: listener.onConsentFormDismissed(null); return.
    val listener = registers - 1
    val (call, dismissed) = code.windowed(3).mapNotNull { (error, call, end) ->
        val isAnswer = error.opcode == Opcode.CONST_4 && (error as NarrowLiteralInstruction).narrowLiteral == 0 &&
            (call.opcode == Opcode.INVOKE_INTERFACE || call.opcode == Opcode.INVOKE_VIRTUAL) &&
            (call as FiveRegisterInstruction).registerCount == 2 && call.registerC == listener &&
            call.registerD == (error as OneRegisterInstruction).registerA && end.opcode == Opcode.RETURN_VOID
        if (isAnswer) call.opcode to (call as ReferenceInstruction).reference as MethodReference else null
    }.singleOrNull() ?: throw PatchException("$where has no single \"no form is required\" answer")
    val error = dismissed.parameterTypes.singleOrNull()?.toString()
    if (dismissed.definingClass != parameterTypes[1].toString() || dismissed.returnType != "V" || error?.startsWith("L") != true) {
        throw PatchException("$where answers its listener with $dismissed")
    }

    addInstructionsChecked(
        0,
        """
            const/4 v0, 0x0
            ${call.name} { p1, v0 }, ${dismissed.definingClass}->${dismissed.name}($error)V
            return-void
        """,
    )
}

/** The `if-eqz` at [branch] tests the boolean the call before it answered: that answer is always false now, so it always jumps. */
internal fun MutableMethod.alwaysJumpWithoutConsentForm(branch: Int) {
    val where = "Skip ad consent form: $definingClass->$name"
    val code = implementation!!.instructions.toList()
    val answer = (code[branch] as? OneRegisterInstruction)?.registerA
    val result = code.getOrNull(branch - 1)
    if (code[branch].opcode != Opcode.IF_EQZ || result?.opcode != Opcode.MOVE_RESULT || (result as OneRegisterInstruction).registerA != answer) {
        throw PatchException("$where does not test the answer of a call at instruction $branch")
    }
    requireNoBranchTargetAt(branch, "Skip ad consent form")
    addInstructionChecked(branch, "const/4 v$answer, 0x0")
}
