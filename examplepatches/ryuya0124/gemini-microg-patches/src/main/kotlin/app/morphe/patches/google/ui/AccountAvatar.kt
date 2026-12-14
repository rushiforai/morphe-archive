package app.morphe.patches.google.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.google.common.TargetSpec
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Reuse the child fragment only within the same account. Never change the selected account. */
internal fun scopeAvatarFragments(methods: Collection<MutableMethod>, spec: TargetSpec) {
    val targets = methods.filter { it.toString() in spec.methodSignatures }
    check(targets.size == spec.expectedMatches)
    for (method in targets) {
        check(AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation!!.registerCount in 5..6)
        val code = method.instructions.toList()
        val i = code.indices.single {
            ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == spec.anchorStrings.single()
        }
        val lookup = code[i + 1] as FiveRegisterInstruction
        check((code[i] as OneRegisterInstruction).registerA == 1 &&
            lookup.opcode == Opcode.INVOKE_VIRTUAL && lookup.registerCount == 2 &&
            lookup.registerC == 0 && lookup.registerD == 1 &&
            code[i + 2].opcode == Opcode.MOVE_RESULT_OBJECT && code[i + 3].opcode == Opcode.INSTANCE_OF &&
            (code[i + 3] as OneRegisterInstruction).registerA == 2)
        // v2 is dead until the instance-of. p1 is the native local AccountId, never an address or token.
        method.addInstructions(i + 1, """
            invoke-virtual {p1}, Lcom/google/apps/tiktok/account/AccountId;->a()I
            move-result v2
            invoke-static {v2}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
            move-result-object v2
            invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
        """)
    }
}
