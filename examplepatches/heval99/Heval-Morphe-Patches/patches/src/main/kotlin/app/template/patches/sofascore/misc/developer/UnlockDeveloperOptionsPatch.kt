package app.template.patches.sofascore.misc.developer

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// The dialog class keeps its name (it is referenced from the About screen by name); the handler
// that opens it is R8-renamed, so the class is the anchor and the handler is found by shape.
private const val DIALOG = "Lcom/sofascore/results/settings/developer/DeveloperOptionsFullScreenDialog;"

/**
 * Sofascore's About screen hides a developer menu behind a password: the typed value is MD5'd and
 * compared with the hard-coded hashes; only a match opens [DIALOG]. The handler is one branch of a
 * large obfuscated click switch. 26.11.30 replaced the two-entry `Set.contains` lookup with a loop
 * over the hashes through kotlin.text.StringsKt.equals(..., ignoreCase = true).
 *
 * The patch finds the handler by shape (the method that instantiates the developer dialog after a
 * String,String,Z equality call) and pins the comparison result to true, so the menu opens whatever
 * is typed. The hashes and the dialog are untouched.
 *
 * Opt-in and off by default: the switches inside write the app's own `DEV_MODE_*` preferences and
 * several of them work against this bundle (ADS_TEST_MODE and FORCE_MAIN_INTERSTITIAL re-enable ad
 * paths, FORCE_TELEMETRY undoes Disable telemetry). Nothing here changes the account or the server
 * state; the menu only becomes reachable.
 */
@Suppress("unused")
val unlockDeveloperOptionsPatch = bytecodePatch(
    name = "Unlock developer options",
    description = "Opens the hidden developer menu without the password.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        val candidates = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val insns = method.implementation?.instructions?.toList() ?: return@forEach
                if (insns.none { it.isNewInstanceOfDialog() }) return@forEach
                // 26.11.30: the two-entry Set.contains lookup is gone. The typed value is still
                // MD5'd (String.getBytes), but the hash list is compared through
                // kotlin.text.StringsKt.equals (kotlin.text.b.p); only a true result opens the dialog.
                val dialog = insns.indexOfFirst { it.isNewInstanceOfDialog() }
                val compare = (0 until dialog).lastOrNull { insns[it].isHashEquals() } ?: return@forEach
                if ((0 until compare).none { insns[it].isStringGetBytes() }) return@forEach
                candidates += classDef to method
            }
        }
        val (classDef, method) = candidates.singleOrNull() ?: throw PatchException(
            "expected one method that opens $DIALOG after a password-hash comparison, found ${candidates.size}: " +
                candidates.joinToString { (cls, m) -> "${cls.type}->${m.name}" },
        )

        val mutable = mutableClassDefBy(classDef).methods.single {
            it.name == method.name && it.returnType == method.returnType &&
                it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
        }
        val insns = mutable.instructions.toList()
        val dialog = insns.indexOfFirst { it.isNewInstanceOfDialog() }
        val compare = (0 until dialog).lastOrNull { insns[it].isHashEquals() }
            ?: throw PatchException("${classDef.type}->${method.name}: no password-hash comparison before the dialog")
        val move = insns.getOrNull(compare + 1)
        if (move?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("${classDef.type}->${method.name}: the hash comparison is not followed by move-result")
        }
        val result = (move as OneRegisterInstruction).registerA
        val branch = (compare + 2..minOf(compare + 4, insns.lastIndex)).firstOrNull { index ->
            (insns[index].opcode == Opcode.IF_EQZ || insns[index].opcode == Opcode.IF_NEZ) &&
                (insns[index] as OneRegisterInstruction).registerA == result
        } ?: throw PatchException(
            "${classDef.type}->${method.name}: no branch on the hash comparison result (v$result)",
        )
        if (insns[branch].opcode != Opcode.IF_EQZ) {
            throw PatchException(
                "${classDef.type}->${method.name}: the password branch is ${insns[branch].opcode}, expected if-eqz",
            )
        }

        // The branch skips the dialog when the hash is not in the set; pinning the result to true
        // always takes the dialog path.
        mutable.requireNoBranchTargetAt(branch, "developer options password gate")
        mutable.addInstructionsChecked(branch, "const/16 v$result, 0x1")
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isNewInstanceOfDialog(): Boolean =
    opcode == Opcode.NEW_INSTANCE && (this as? ReferenceInstruction)?.reference.let {
        (it as? TypeReference)?.type == DIALOG
    }

/** `invoke-virtual String.getBytes()[B`, the first step of hashing the typed password. */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isStringGetBytes(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.definingClass == "Ljava/lang/String;" && call.name == "getBytes" && call.parameterTypes.isEmpty()
}

/**
 * `invoke-static kotlin.text.StringsKt.equals(a, b, ignoreCase)Z` (26.11.30: kotlin.text.b.p):
 * the password gate compares the typed MD5 with each hash instead of a Set.contains lookup.
 */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isHashEquals(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return call.returnType == "Z" &&
        call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z")
}
