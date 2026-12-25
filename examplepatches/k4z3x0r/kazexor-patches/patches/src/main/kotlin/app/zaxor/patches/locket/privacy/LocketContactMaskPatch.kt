/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val ROW_WORDS = 14
private const val DISPLAY_WORD = 5
private const val CONTACT_RUNTIME = "Lapp/zaxor/extension/locket/LocketContactMask;"

internal data class ContactRenderCall(val index: Int, val first: Int, val renderer: MethodReference, val source: FieldReference)

/** Selects only the two account summary rows, then forwards through a local copy of their arguments. */
internal fun BytecodePatchContext.installLocketContactMask() {
    val rowEnums = mutableListOf<Pair<FieldReference, FieldReference>>()
    classDefForEach { cls ->
        if (!AccessFlags.ENUM.isSet(cls.accessFlags)) return@classDefForEach
        val init = cls.methods.singleOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val found = resolveContactRowFields(init) ?: return@classDefForEach
        rowEnums += found
    }
    val fields = rowEnums.singleOrNull() ?: throw PatchException("Expected one Locket contact row enum")
    val matches = mutableListOf<Method>()
    classDefForEach { cls ->
        cls.methods.filter { it.name == "invoke" && it.parameterTypes == listOf(OBJECT, OBJECT) && it.returnType == OBJECT }
            .forEach { method -> if (findContactRenderCalls(method, fields) != null) matches += method }
    }
    val site = matches.singleOrNull() ?: throw PatchException("Expected one Locket contact summary renderer")
    val owner = mutableClassDefBy(site.definingClass)
    val callback = owner.methods.singleOrNull {
        it.name == site.name && it.parameterTypes == site.parameterTypes && it.returnType == site.returnType
    } ?: throw PatchException("Contact summary callback changed")
    val calls = findContactRenderCalls(callback, fields) ?: throw PatchException("Contact display sites changed")
    val target = calls.first().renderer
    val bridgeName = "kxRenderProfileContact"
    if (owner.methods.any { it.name == bridgeName }) throw PatchException("Contact bridge already exists")
    val parameters = target.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) }
    val method = ImmutableMethod(
        owner.type, bridgeName, parameters, "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(ROW_WORDS),
    ).toMutable()
    val descriptor = target.parameterTypes.joinToString(separator = "", prefix = "(", postfix = ")V")
    val last = ROW_WORDS - 1
    method.addInstructions(0, """
        invoke-static/range {p$DISPLAY_WORD .. p$DISPLAY_WORD}, $CONTACT_RUNTIME->display($STRING)$STRING
        move-result-object p$DISPLAY_WORD
        invoke-static/range {p0 .. p$last}, ${target.definingClass}->${target.name}$descriptor
        return-void
    """.trimIndent())
    val bridge = "${owner.type}->$bridgeName$descriptor"
    calls.forEach { call ->
        callback.replaceInstruction(call.index, "invoke-static/range {v${call.first} .. v${call.first + last}}, $bridge")
    }
    owner.methods.add(method)
}

internal fun resolveContactRowFields(init: Method): Pair<FieldReference, FieldReference>? {
    val code = init.implementation?.instructions?.toList() ?: return null
    fun field(name: String): FieldReference? = (0 until code.size - 2).mapNotNull { i ->
        val load = code[i] as? OneRegisterInstruction ?: return@mapNotNull null
        val text = code[i].reference() as? StringReference ?: return@mapNotNull null
        if (text.string != name || load.opcode !in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)) return@mapNotNull null
        val call = code[i + 1] as? FiveRegisterInstruction ?: return@mapNotNull null
        val constructor = code[i + 1].reference() as? MethodReference ?: return@mapNotNull null
        val store = code[i + 2] as? OneRegisterInstruction ?: return@mapNotNull null
        val target = code[i + 2].reference() as? FieldReference ?: return@mapNotNull null
        target.takeIf {
            call.opcode == Opcode.INVOKE_DIRECT && call.registerCount == 4 && call.registerD == load.registerA &&
                constructor.definingClass == init.definingClass && constructor.name == "<init>" &&
                constructor.parameterTypes == listOf(STRING, "I", "I") && constructor.returnType == "V" &&
                store.opcode == Opcode.SPUT_OBJECT && store.registerA == call.registerC &&
                target.definingClass == init.definingClass && target.type == init.definingClass
        }
    }.singleOrNull()
    val phone = field("PHONE") ?: return null
    val email = field("EMAIL") ?: return null
    return if (phone != email) phone to email else null
}

internal fun findContactRenderCalls(method: Method, fields: Pair<FieldReference, FieldReference>): List<ContactRenderCall>? {
    val impl = method.implementation ?: return null
    val code = impl.instructions.toList()
    val addresses = HashMap<Int, Int>(code.size)
    val offsets = IntArray(code.size)
    var offset = 0
    for (i in code.indices) {
        offsets[i] = offset
        addresses[offset] = i
        offset += code[i].codeUnits
    }
    fun find(field: FieldReference): ContactRenderCall? {
        val anchor = code.indices.singleOrNull { code[it].opcode == Opcode.SGET_OBJECT && code[it].reference() == field }
            ?: return null
        val row = (code[anchor] as? OneRegisterInstruction)?.registerA ?: return null
        // Stop at the next write to the row register. The argument range alone is not a fingerprint.
        val end = (anchor + 1 until minOf(anchor + 40, code.size)).firstOrNull { code[it].writes(row) }
            ?: minOf(anchor + 40, code.size)
        val calls = (anchor + 1 until end).mapNotNull { i ->
            val range = code[i] as? RegisterRangeInstruction ?: return@mapNotNull null
            val target = code[i].reference() as? MethodReference ?: return@mapNotNull null
            if (range.opcode != Opcode.INVOKE_STATIC_RANGE || range.startRegister != row || range.registerCount != ROW_WORDS ||
                range.startRegister + ROW_WORDS > impl.registerCount || !target.isContactRow(field.definingClass)
            ) return@mapNotNull null
            val source = (anchor + 1 until i - 1).mapNotNull { loadIndex ->
                val load = code[loadIndex] as? TwoRegisterInstruction ?: return@mapNotNull null
                val copy = code[loadIndex + 1] as? TwoRegisterInstruction ?: return@mapNotNull null
                val member = code[loadIndex].reference() as? FieldReference ?: return@mapNotNull null
                member.takeIf {
                    load.opcode == Opcode.IGET_OBJECT && member.type == STRING &&
                    copy.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
                    copy.registerA == row + DISPLAY_WORD && copy.registerB == load.registerA
                }
            }.singleOrNull() ?: return@mapNotNull null
            val interior = (anchor + 1)..i
            if (impl.tryBlocks.any { block -> block.exceptionHandlers.any { (addresses[it.handlerCodeAddress] ?: -1) in interior } })
                return@mapNotNull null
            if (code.indices.any { from ->
                    if (from in anchor..i) return@any false
                    val branch = code[from] as? OffsetInstruction ?: return@any false
                    val destination = offsets[from] + branch.codeOffset
                    if (branch.opcode == Opcode.PACKED_SWITCH || branch.opcode == Opcode.SPARSE_SWITCH) {
                        val payload = addresses[destination]?.let { code[it] as? SwitchPayload } ?: return@any true
                        payload.switchElements.any { (addresses[offsets[from] + it.offset] ?: -1) in interior }
                    } else (addresses[destination] ?: -1) in interior
                }) return@mapNotNull null
            ContactRenderCall(i, row, target, source)
        }
        return calls.singleOrNull()
    }
    val phone = find(fields.first) ?: return null
    val email = find(fields.second) ?: return null
    return listOf(phone, email).takeIf {
        phone.index != email.index && phone.renderer == email.renderer &&
            phone.source != email.source && phone.source.definingClass == email.source.definingClass
    }
}

private fun MethodReference.isContactRow(rowType: String): Boolean {
    val args = parameterTypes
    return returnType == "V" && args.size == 13 && args[10].startsWith("L") && args == listOf(
        rowType, "I", "F", "F", "Lkotlin/jvm/functions/Function1;", STRING, STRING,
        "J", "Z", "Z", args[10], "I", "I",
    )
}

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference
private fun Instruction.writes(register: Int): Boolean = this is OneRegisterInstruction && opcode.setsRegister() &&
    (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))
