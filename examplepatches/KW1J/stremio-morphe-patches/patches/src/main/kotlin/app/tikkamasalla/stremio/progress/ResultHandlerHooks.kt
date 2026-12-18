package app.tikkamasalla.stremio.progress

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION = "Lapp/tikkamasalla/stremio/progress/ExternalProgress;"
private const val INTENT = "Landroid/content/Intent;"

private fun Instruction.callsParser(cls: String, name: String, ret: String): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == cls && ref.name == name && ref.returnType == ret
}

/**
 * Compose builds (1.10+, phone 2.x): the external player contract's parseResult(Intent?, int) is an R8-merged
 * switch whose external-player case returns null before calling the typed parser when the Intent is null:
 *     const/4 vR, 0 ; if-eqz p1, :ret ; invoke-static {p1, p2}, parser ; move-result-object vR ; ... :ret return-object vR
 * Ahead of that null check this inserts: Intent null -> ExternalProgress.parse(code, null); a non-null result
 * (journal fallback) is returned, null falls through to the stock null return. Intent present -> untouched.
 */
internal fun hookNullResultBranch(ctx: BytecodePatchContext, parserClass: String, parserName: String, parserReturn: String) {
    val callers = ctx.mutableClassDefBy(parserClass).methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "Ljava/lang/Object;" &&
            m.parameterTypes.map { it.toString() } == listOf(INTENT, "I") &&
            m.implementation?.instructions?.any { it.callsParser(parserClass, parserName, parserReturn) } == true
    }
    require(callers.size == 1) { "expected one parseResult dispatcher in $parserClass, found ${callers.size}" }
    val caller = callers.single()
    val impl = caller.implementation!!
    // ins = this + Intent + int; p1/p2 must fit a 35c invoke.
    require(impl.registerCount <= 16) { "dispatcher uses ${impl.registerCount} registers" }
    val intentReg = impl.registerCount - 3 + 1
    val insns = impl.instructions.toList()
    val callIdx = insns.indexOfFirst { it.callsParser(parserClass, parserName, parserReturn) }
    val ifIdx = (callIdx - 1 downTo maxOf(0, callIdx - 3)).firstOrNull { i ->
        val ins = insns[i]
        (ins.opcode == Opcode.IF_EQZ || ins.opcode == Opcode.IF_NEZ) &&
            (ins as OneRegisterInstruction).registerA == intentReg
    } ?: throw IllegalStateException("no Intent null check right before the parser call")
    caller.addInstructionsWithLabels(
        ifIdx,
        """
            if-nez p1, :extprogress_has_data
            invoke-static {p2, p1}, $EXTENSION->parse(ILandroid/content/Intent;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :extprogress_has_data
            return-object v0
            :extprogress_has_data
            nop
        """.trimIndent(),
    )
}

/**
 * Finds the stock handler of the external player result (the method that reads both long fields of the
 * result class, converts them to float, divides them and compares against 0.7f) and returns true when it
 * divides position by duration (2.7.1), false when inverted (2.4/2.5). Position is the field the result
 * constructor stores from its first long parameter. Throws when no handler or conflicting handlers are found.
 */
internal fun stockRatioIsPositionOverDuration(ctx: BytecodePatchContext, resultType: String): Boolean {
    val ctor = ctx.classDefBy(resultType).methods.single { m ->
        m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf("J", "J", "Z")
    }
    val ci = ctor.implementation!!
    val firstLong = ci.registerCount - 6 + 1 // ins = this + J + J + Z
    val stores = ci.instructions.filter { it.opcode == Opcode.IPUT_WIDE }
    val posField = (stores.single { (it as TwoRegisterInstruction).registerA == firstLong } as ReferenceInstruction)
        .reference.let { (it as FieldReference).name }

    val verdicts = mutableSetOf<Boolean>()
    ctx.classDefForEach { cd ->
        for (m in cd.methods) {
            val v = ratioVerdict(m, resultType, posField) ?: continue
            verdicts += v
        }
    }
    require(verdicts.size == 1) { "stock handler verdicts: $verdicts" }
    return verdicts.single()
}

/**
 * null when the method is not a handler of this shape; else true = position/duration. The division must feed
 * a cmpl/cmpg-float against a register loaded with 0.7f within the next few instructions (the 2.5.0/2.7.1
 * handlers: div -> goto -> const 0.7f -> cmpl-float), and every such division in the method must agree.
 */
private fun ratioVerdict(m: Method, resultType: String, posField: String): Boolean? {
    val insns = m.implementation?.instructions?.toList() ?: return null
    if (insns.none { it.opcode == Opcode.IGET_WIDE && ((it as ReferenceInstruction).reference as FieldReference).definingClass == resultType }) return null
    if (insns.none { (it.opcode == Opcode.CONST || it.opcode == Opcode.CONST_HIGH16) && (it as NarrowLiteralInstruction).narrowLiteral == 0x3f333333 }) return null
    // register -> "pos" / "dur" (long or float copy)
    val tag = HashMap<Int, String>()
    val verdicts = mutableSetOf<Boolean>()
    for ((idx, ins) in insns.withIndex()) {
        var divDest = -1
        var divVerdict: Boolean? = null
        when (ins.opcode) {
            Opcode.IGET_WIDE -> {
                val ref = (ins as ReferenceInstruction).reference as FieldReference
                val a = (ins as TwoRegisterInstruction).registerA
                if (ref.definingClass == resultType) tag[a] = if (ref.name == posField) "pos" else "dur" else tag.remove(a)
            }
            Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16, Opcode.LONG_TO_FLOAT -> {
                val t = ins as TwoRegisterInstruction
                val src = tag[t.registerB]
                if (src != null) tag[t.registerA] = src else tag.remove(t.registerA)
            }
            Opcode.DIV_FLOAT -> {
                val t = ins as ThreeRegisterInstruction
                val n = tag[t.registerB]; val d = tag[t.registerC]
                if (n != null && d != null && n != d) { divDest = t.registerA; divVerdict = n == "pos" }
                tag.remove(t.registerA)
            }
            Opcode.DIV_FLOAT_2ADDR -> {
                val t = ins as TwoRegisterInstruction
                val n = tag[t.registerA]; val d = tag[t.registerB]
                if (n != null && d != null && n != d) { divDest = t.registerA; divVerdict = n == "pos" }
                tag.remove(t.registerA)
            }
            else -> if (ins is OneRegisterInstruction) tag.remove(ins.registerA)
        }
        if (divVerdict != null && feedsThreshold(insns, idx, divDest)) verdicts += divVerdict
    }
    if (verdicts.size > 1) throw IllegalStateException("conflicting divisions in ${m.definingClass}->${m.name}")
    return verdicts.singleOrNull()
}

/** The ratio in [reg] (written at [divIdx]) is compared with a 0.7f constant within the next 6 instructions. */
private fun feedsThreshold(insns: List<Instruction>, divIdx: Int, reg: Int): Boolean {
    var constReg = -1
    for (i in divIdx + 1 until minOf(insns.size, divIdx + 7)) {
        val ins = insns[i]
        if ((ins.opcode == Opcode.CONST || ins.opcode == Opcode.CONST_HIGH16) &&
            (ins as NarrowLiteralInstruction).narrowLiteral == 0x3f333333
        ) constReg = (ins as OneRegisterInstruction).registerA
        if (ins.opcode == Opcode.CMPL_FLOAT || ins.opcode == Opcode.CMPG_FLOAT) {
            val t = ins as ThreeRegisterInstruction
            return constReg >= 0 && t.registerB == reg && t.registerC == constReg
        }
    }
    return false
}
