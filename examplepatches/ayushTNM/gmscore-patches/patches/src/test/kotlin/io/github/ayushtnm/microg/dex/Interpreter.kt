package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals

/** Stands for an exception of [type], thrown by a faked call. */
internal class Thrown(val type: String) : RuntimeException(type)

/**
 * Runs one method of the written output DEX without Android. [create], [field] and [call] fake everything outside it.
 * Zero, false and null are all the null register value. Declared reference types are tracked like ART's verifier does:
 * a null from a String call is still a String, and may not be returned as a Bundle.
 */
internal fun interpret(
    type: String,
    member: String,
    arguments: List<Any?>,
    create: (String) -> Any,
    field: (FieldReference, Any?) -> Any?,
    output: DexHarness.Output = DexHarness.output,
    put: (FieldReference, Any?, Any?) -> Unit = { field, _, _ -> error(field) },
    call: (MethodReference, List<Any?>) -> Any?,
): Any? {
    val method = output.classes.getValue(type).second.methods.single { memberKey(it) == member }
    val code = method.implementation!!
    val list = code.instructions.toList()
    val address = list.runningFold(0) { at, instruction -> at + instruction.codeUnits }
    val r = arrayOfNulls<Any>(code.registerCount)
    arguments.forEachIndexed { index, value -> r[r.size - arguments.size + index] = value }
    val types = arrayOfNulls<String>(r.size)
    val declared = method.parameterTypes.map { it.toString() }
    declared.forEachIndexed { index, parameter -> types[r.size - declared.size + index] = parameter }

    fun set(register: Int) = r[register] != null && r[register] != 0 && r[register] != false

    fun number(register: Int) = r[register] as Int? ?: 0

    /** A float constant is loaded as its bits. */
    fun decimal(register: Int) = r[register] as? Float ?: Float.fromBits(number(register))
    var pc = 0
    var result: Any? = null
    var resultType: String? = null
    repeat(200) {
        val at = pc
        val op = list[pc++]
        val a = (op as? OneRegisterInstruction)?.registerA ?: -1
        val b = (op as? TwoRegisterInstruction)?.registerB ?: -1
        val c = (op as? ThreeRegisterInstruction)?.registerC ?: -1

        fun branch(taken: Boolean) {
            if (taken) pc = address.indexOf(address[at] + (op as OffsetInstruction).codeOffset)
        }
        val reference = (op as? ReferenceInstruction)?.reference
        val written =
            when {
                op.opcode == Opcode.MOVE_RESULT_OBJECT -> resultType
                op.opcode == Opcode.MOVE_OBJECT -> types[b]
                op.opcode == Opcode.AGET_OBJECT -> types[b]?.removePrefix("[")
                reference is StringReference -> "Ljava/lang/String;"
                reference is FieldReference -> reference.type
                reference is TypeReference -> reference.type
                else -> null
            }
        if (op.opcode == Opcode.RETURN_OBJECT && types[a] != null) assertEquals(member, method.returnType, types[a])
        if (op.opcode.setsRegister()) types[a] = written
        when (op.opcode) {
            Opcode.NOP -> Unit
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> r[a] = (op as WideLiteralInstruction).wideLiteral.toInt().takeIf { it != 0 }
            Opcode.CONST_WIDE_16 -> r[a] = (op as WideLiteralInstruction).wideLiteral.toInt()
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> r[a] = (reference as StringReference).string
            Opcode.MOVE_OBJECT -> r[a] = r[b]
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT -> r[a] = result
            Opcode.MOVE_EXCEPTION -> r[a] = "exception"
            Opcode.NEW_INSTANCE -> r[a] = create((reference as TypeReference).type)
            Opcode.ARRAY_LENGTH -> r[a] = (r[b] as List<*>).size
            Opcode.AGET_OBJECT -> r[a] = (r[b] as List<*>)[number(c)]
            Opcode.REM_INT -> r[a] = number(b) % number(c)
            Opcode.ADD_INT_LIT8 -> r[a] = number(b) + (op as WideLiteralInstruction).wideLiteral.toInt()
            Opcode.ADD_INT_2ADDR -> r[a] = number(a) + number(b)
            Opcode.RSUB_INT_LIT8 -> r[a] = (op as WideLiteralInstruction).wideLiteral.toInt() - number(b)
            Opcode.USHR_INT_LIT8 -> r[a] = number(b) ushr (op as WideLiteralInstruction).wideLiteral.toInt()
            Opcode.MUL_FLOAT_2ADDR -> r[a] = decimal(a) * decimal(b)
            Opcode.SUB_FLOAT_2ADDR -> r[a] = decimal(a) - decimal(b)
            Opcode.FLOAT_TO_INT -> r[a] = decimal(b).toInt()
            Opcode.INT_TO_FLOAT -> r[a] = number(b).toFloat()
            Opcode.AND_INT_LIT8 -> r[a] = number(b) and (op as WideLiteralInstruction).wideLiteral.toInt()
            Opcode.GOTO -> branch(true)
            Opcode.IF_EQZ -> branch(!set(a))
            Opcode.IF_NEZ -> branch(set(a))
            Opcode.IF_EQ -> branch(number(a) == number(b))
            Opcode.IF_NE -> branch(number(a) != number(b))
            Opcode.IF_GE -> branch(number(a) >= number(b))
            Opcode.IF_LEZ -> branch(number(a) <= 0)
            Opcode.INSTANCE_OF -> r[a] = if ((reference as TypeReference).type == r[b]) 1 else null
            Opcode.IF_LT -> branch(number(a) < number(b))
            Opcode.RETURN, Opcode.RETURN_OBJECT -> return r[a]
            Opcode.RETURN_VOID -> return Unit
            Opcode.SGET, Opcode.SGET_OBJECT -> r[a] = field(reference as FieldReference, null)
            Opcode.IGET, Opcode.IGET_OBJECT -> r[a] = field(reference as FieldReference, r[b])
            Opcode.IPUT, Opcode.IPUT_OBJECT -> put(reference as FieldReference, r[b], r[a])
            Opcode.CHECK_CAST -> Unit
            Opcode.INVOKE_INTERFACE, Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC, Opcode.INVOKE_DIRECT -> {
                val i = op as FiveRegisterInstruction
                val v = listOf(i.registerC, i.registerD, i.registerE, i.registerF, i.registerG).take(i.registerCount).map { r[it] }
                val target = reference as MethodReference
                resultType = target.returnType
                try {
                    result = call(target, v)
                } catch (e: Thrown) {
                    val block = code.tryBlocks.single { address[at] in it.startCodeAddress until it.startCodeAddress + it.codeUnitCount }
                    val handler = block.exceptionHandlers.single()
                    assertEquals(e.type, handler.exceptionType)
                    pc = address.indexOf(handler.handlerCodeAddress)
                }
            }
            else -> error("unexpected ${op.opcode}")
        }
    }
    error("did not terminate")
}
