package patches.common

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

/*
 * Re-patch idempotency.
 *
 * Morphe patches normally assume the stock APK. If an already patched APK is fed through another
 * patch round, the stock anchors those patches look for are gone (e.g. an instruction sequence the
 * previous round replaced), and anchors that still exist get patched a second time. Both outcomes
 * are wrong: the first aborts the run, the second duplicates injected instructions.
 *
 * Every Bourbon patch therefore classifies each of its anchors first:
 *   - STOCK: the expected unpatched shape is present -> apply the edit;
 *   - ALREADY_PATCHED: the exact post-patch instruction pattern is present -> leave it alone;
 *   - UNRECOGNIZED: neither shape is present -> fail with a clear error instead of guessing.
 *
 * planPatchPass() logs and centralizes the decision: all anchors patched -> log "already patched
 * ... skipping" and return ALREADY_APPLIED; some patched -> log the split and return PARTIAL so the
 * caller applies only STOCK anchors; none patched -> FRESH.
 */

internal val bourbonLogger: Logger = Logger.getLogger("app.morphe.patches.bourbon")

internal enum class AnchorState {
    STOCK,
    ALREADY_PATCHED,
    UNRECOGNIZED,
}

internal enum class PatchPass {
    FRESH,
    PARTIAL,
    ALREADY_APPLIED,
}

internal fun logAlreadyPatched(patchName: String, detail: String) {
    bourbonLogger.info("$patchName: already patched - $detail; skipping")
}

internal fun planPatchPass(patchName: String, anchors: Map<String, AnchorState>): PatchPass {
    val alreadyPatched = anchors.filterValues { it == AnchorState.ALREADY_PATCHED }.keys
    val unknown = anchors.filterValues { it == AnchorState.UNRECOGNIZED }.keys

    if (unknown.isNotEmpty()) {
        error(
            "$patchName: unrecognized bytecode at ${unknown.sorted().joinToString(", ")} - " +
                "neither the stock nor the exact post-patch pattern matched; refusing to edit it",
        )
    }

    if (anchors.isNotEmpty() && alreadyPatched.size == anchors.size) {
        bourbonLogger.info(
            "$patchName: already patched - exact post-patch pattern found at " +
                "${alreadyPatched.sorted().joinToString(", ")}; skipping",
        )
        return PatchPass.ALREADY_APPLIED
    }

    if (alreadyPatched.isNotEmpty()) {
        val pending = anchors.keys - alreadyPatched
        bourbonLogger.info(
            "$patchName: partially patched - skipping already-patched " +
                "${alreadyPatched.sorted().joinToString(", ")}; applying remaining " +
                pending.sorted().joinToString(", "),
        )
        return PatchPass.PARTIAL
    }

    return PatchPass.FRESH
}

// --- shared instruction inspection helpers ---

internal fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.literalValue(): Int? =
    (this as? NarrowLiteralInstruction)?.narrowLiteral

internal fun isConst4(instruction: Instruction, value: Int, register: Int? = null): Boolean {
    if (instruction.opcode != Opcode.CONST_4) return false
    if (instruction.literalValue() != value) return false
    if (register == null) return true
    val dest = (instruction as? OneRegisterInstruction)?.registerA ?: return false
    return dest == register
}

internal fun MutableMethod.startsWithReturnVoid(): Boolean =
    instructions.firstOrNull()?.opcode == Opcode.RETURN_VOID

internal fun MutableMethod.startsWithConstReturn(value: Int): Boolean {
    val insns = instructions
    if (insns.size < 2) return false
    if (insns[1].opcode != Opcode.RETURN) return false
    val dest = (insns[1] as? OneRegisterInstruction)?.registerA ?: return false
    return isConst4(insns[0], value, dest)
}
