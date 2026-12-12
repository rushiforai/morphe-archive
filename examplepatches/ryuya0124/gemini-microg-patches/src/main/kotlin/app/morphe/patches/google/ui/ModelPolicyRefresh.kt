package app.morphe.patches.google.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.google.common.TargetSpec
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal fun guardModelPolicyRefresh(method: MutableMethod, spec: TargetSpec): MutableMethod {
    val body = checkNotNull(method.implementation)
    val code = body.instructions
    val count = body.registerCount
    val policy = spec.value("policy")
    val state = policy.substringBefore("->")
    val catalog = spec.value("catalog")
    val incoming = spec.value("incomingCatalog")
    val advanced = spec.value("incomingAdvanced")
    val input = advanced.substringBefore("->")
    fun ref(i: Int) = (code[i] as? ReferenceInstruction)?.reference?.toString()
    fun literal(i: Int) = (code[i] as? WideLiteralInstruction)?.wideLiteral
    fun field(op: Opcode, id: String) = code.indices.first { code[it].opcode == op && ref(it) == id }
    val log = code.indices.single { ref(it) == spec.anchorStrings.single() }
    val clear = log + 2
    val end = log + 9
    val mask = code.indices.single { literal(it) == 33554432L }
    val offsets = code.runningFold(0) { start, inst -> start + inst.codeUnits }
    fun target(i: Int) = offsets.indexOf(offsets[i] + (code[i] as OffsetInstruction).codeOffset)
    // A present policy (including an empty message) has its own write and jumps past the clear.
    check(count in 3..14 && ref(1) == "${method.definingClass}->a:Ljava/lang/Object;" && ref(2) == state)
    check(code[1].opcode == Opcode.IGET_OBJECT && (code[1] as TwoRegisterInstruction).registerB == count - 2)
    check(code[2].opcode == Opcode.CHECK_CAST && code[log - 9].opcode == Opcode.GOTO)
    check(code[log].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
        (code[log] as OneRegisterInstruction).registerA == 1)
    check(code[clear + 1].opcode == Opcode.IGET_OBJECT && (code[clear + 1] as TwoRegisterInstruction).registerA == 1)
    check(code[mask - 2].opcode == Opcode.IF_EQZ && (code[mask - 2] as OneRegisterInstruction).registerA == 0)
    check(ref(mask - 1) == "$input->b:I" && (code[mask - 1] as TwoRegisterInstruction).registerB == 0)
    check(code[mask + 2].opcode == Opcode.IF_EQZ && target(mask - 2) == target(mask + 2))
    check(target(mask - 2) == log - 8 && target(log - 9) == end)
    check(ref(mask + 3)?.substringAfter(':') == policy.substringAfter(':'))
    check(code[log + 1].opcode == Opcode.INVOKE_INTERFACE)
    check(field(Opcode.IPUT_OBJECT, policy) in (mask + 3) until (log - 9))
    check(ref(clear)?.endsWith("->copyOnWrite()V") == true && ref(log + 5) == policy)
    check(code[log + 5].opcode == Opcode.IPUT_OBJECT && code[log + 7].opcode == Opcode.AND_INT_LIT16)
    check(ref(log + 8) == "$state->b:I" && code[log + 8].opcode == Opcode.IPUT)
    check(field(Opcode.IPUT_OBJECT, catalog) < mask && field(Opcode.IGET_OBJECT, incoming) < mask)
    check(field(Opcode.IPUT_BOOLEAN, "$state->d:Z") < mask && field(Opcode.IGET_BOOLEAN, advanced) < mask)

    // Keep this invocation's original state accessible after the app reuses both parameter registers.
    // The two extra registers are the new p0/p1. All original instruction operands remain unchanged.
    val patched = MutableMethod(ImmutableMethod(
        method.definingClass, method.name, method.parameters, method.returnType, method.accessFlags,
        method.annotations, method.hiddenApiRestrictions,
        ImmutableMethodImplementation(count + 2, code, body.tryBlocks, body.debugItems)
    ))
    // v1 held the diagnostic string and is overwritten by the app's clear block.
    patched.addInstructionsWithLabels(clear, """
        iget-object p0, p0, ${method.definingClass}->a:Ljava/lang/Object;
        check-cast p0, $state
        iget-object v1, p0, $policy
        if-eqz v1, :clear_policy
        if-eqz v0, :keep_policy
        iget-boolean v1, p0, $state->d:Z
        iget-boolean p1, v0, $advanced
        if-ne v1, p1, :clear_policy
        iget-object v1, p0, $catalog
        invoke-interface {v1}, Ljava/util/List;->isEmpty()Z
        move-result p1
        if-nez p1, :clear_policy
        iget-object p1, v0, $incoming
        invoke-virtual {v1, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
        move-result v1
        if-nez v1, :keep_policy
    """, ExternalLabel("clear_policy", patched.getInstruction(clear)),
        ExternalLabel("keep_policy", patched.getInstruction(end)))
    patched.addInstructions(0, """
        move-object v${count - 2}, p0
        move-object v${count - 1}, p1
    """)
    return patched
}
