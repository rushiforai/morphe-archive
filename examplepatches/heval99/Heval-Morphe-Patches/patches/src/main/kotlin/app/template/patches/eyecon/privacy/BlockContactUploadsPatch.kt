package app.template.patches.eyecon.privacy

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val blockContactUploadsPatch = bytecodePatch(
    name = "Disable contact upload",
    description = "Stops the app from uploading your contact list to Eyecon's servers.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // 1. The upload gate answers false, which sends both callers down the app's own
        // "uploads disabled" path. Caller-ID lookups are separate requests and stay untouched.
        val gate = UploadGateFingerprint.method
        if (gate.implementation == null) throw PatchException("Disable contact upload: upload gate has no implementation")
        gate.returnEarly(false)

        // 2. The server sync posts the removed contacts (number and name) before it asks the gate. That
        // post is built as a Runnable over the removed list and handed to a static (executor, int, Runnable)V
        // dispatch; only that dispatch call goes. It returns nothing and writes no register, so the list
        // and every other register keep their stock values for the rest of the method.
        val sync = ContactsServerSyncFingerprint.method
        val impl = sync.implementation ?: throw PatchException("Disable contact upload: server sync has no implementation")
        val insns = impl.instructions.toList()
        // Instance method: p0 = this, p1 = tag, p2 = added, p3 = removed, p4 = updated, p5 = flag.
        val removed = impl.registerCount - 6 + 3
        val gateAt = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "DBContacts.updateServer:" }

        fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
        fun Instruction.args() = (this as? FiveRegisterInstruction)?.let {
            listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
        }.orEmpty()

        val dispatches = insns.indices.filter { at ->
            if (at < 1 || at + 1 >= insns.size || (gateAt in 0..at)) return@filter false
            val ctor = insns[at]
            val call = insns[at + 1]
            val ctorRef = ctor.methodRef()
            val callRef = call.methodRef()
            if (ctor.opcode != Opcode.INVOKE_DIRECT || ctorRef?.name != "<init>") return@filter false
            if (call.opcode != Opcode.INVOKE_STATIC || callRef?.returnType != "V") return@filter false
            val callParams = callRef.parameterTypes.map(CharSequence::toString)
            if (callParams.takeLast(2) != listOf("I", "Ljava/lang/Runnable;")) return@filter false
            // The Runnable handed over is the object this constructor builds...
            val instance = ctor.args().firstOrNull() ?: return@filter false
            if (call.args().lastOrNull() != instance) return@filter false
            // ...and it carries the removed list, directly or through the copy made just before.
            val prev = insns[at - 1]
            val copied = (prev.opcode == Opcode.MOVE_OBJECT || prev.opcode == Opcode.MOVE_OBJECT_FROM16 || prev.opcode == Opcode.MOVE_OBJECT_16) &&
                (prev as TwoRegisterInstruction).registerB == removed
            val carried = ctor.args().drop(1)
            removed in carried || (copied && (prev as TwoRegisterInstruction).registerA in carried)
        }
        if (gateAt < 0 || dispatches.size != 1) {
            throw PatchException("Disable contact upload: expected one removed-contacts dispatch before the gate in ${sync.name}, found ${dispatches.size}")
        }
        val callAt = dispatches.single() + 1
        sync.requireNoBranchTargetAt(callAt, "removed-contacts dispatch")
        sync.removeInstruction(callAt)
    }
}
