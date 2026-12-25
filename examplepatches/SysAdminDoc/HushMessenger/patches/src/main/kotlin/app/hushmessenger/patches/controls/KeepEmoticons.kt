package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val EMOTICON_TABLE = "emoticon_table"
private const val EMOTICONS = "Lapp/hushmessenger/extension/Emoticons;"
private const val STRING = "Ljava/lang/String;"

/** Two of the typed faces Messenger's emoticon table knows, which only that table loads. */
internal val EMOTICON_MARKS = setOf(":trans:", "(:")

/** The static (text, hash) to face number lookup the table asks, on the table's own class. 588 kept both in one method. */
private fun MethodReference.isEmoticonIndex(owner: String) = definingClass == owner && returnType == "S" &&
    parameterTypes.map { it.toString() } == listOf(STRING, "I")

/**
 * #306: Messenger draws :) and the other typed faces as emoji wherever text is laid out, the message box, the chat and the
 * chat list, by asking one table for each word: text in, the face's emoji out, null for any other word. The characters
 * the message holds stay as typed. 591's 494, 500 and 501 builds split the table in two: this (String) to String method
 * hashes the word and asks a static (String, int) to short method on its own class, which compares the word with every
 * face, ":trans:" and "(:" among them. Its 478, 480 and 485 builds keep it in one method that compares the word itself.
 * Those two faces, in the method or in the one lookup it asks, are what find it.
 */
internal fun Method.isEmoticonTable(cls: ClassDef): Boolean {
    if (returnType != STRING || parameterTypes.map { it.toString() } != listOf(STRING)) return false
    val code = implementation?.instructions ?: return false
    if (code.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet().containsAll(EMOTICON_MARKS)) return true
    val asks = code.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref -> ref.isEmoticonIndex(cls.type) } }
    val name = asks.map { it.name }.distinct().singleOrNull() ?: return false
    val index = cls.methods.singleOrNull {
        it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "S" &&
            it.parameterTypes.map { p -> p.toString() } == listOf(STRING, "I")
    } ?: return false
    val faces = index.implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        ?.toSet() ?: return false
    return faces.containsAll(EMOTICON_MARKS)
}

private val WRITE_ONLY = setOf(
    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
)

private fun Instruction.mentions(register: Int): Boolean = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).contains(register)
    is RegisterRangeInstruction -> register in startRegister until startRegister + registerCount
    is ThreeRegisterInstruction -> register in setOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> register in setOf(registerA, registerB)
    is OneRegisterInstruction -> registerA == register
    else -> false
}

/**
 * Whether the hook may use v0 at the entry: on the straight run from the first instruction, the first one that names v0
 * only writes it. 591's table hashes its word into v0 before anything reads it.
 */
private fun List<Instruction>.entryWritesV0First(): Boolean {
    for (instruction in this) {
        if (instruction.mentions(0)) return instruction.opcode in WRITE_ONLY && (instruction as OneRegisterInstruction).registerA == 0
        if (instruction is OffsetInstruction || instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH ||
            !instruction.opcode.canContinue()) return false
    }
    return false
}

/** The table's shape the hook needs: text in, text out, v0 free at the entry and nothing jumping back onto it. */
internal fun Method.validateEmoticonTable() {
    val code = implementation?.instructions?.toList()
    if (code == null || returnType != STRING || parameterTypes.map { it.toString() } != listOf(STRING) ||
        !code.entryWritesV0First() || 0 in jumpTargets()) {
        throw PatchException("Messenger controls: the emoticon table no longer matches the tested build")
    }
}

/** While Keep typed emoticons as text is on, the table answers that no face matched, so the text stays as typed. */
internal fun MutableMethod.injectKeepEmoticons() {
    validateEmoticonTable()
    addInstructionsWithLabels(0, """
        invoke-static {}, $EMOTICONS->keepAsText()Z
        move-result v0
        if-eqz v0, :stock
        const/4 v0, 0x0
        return-object v0
    """.trimIndent(), ExternalLabel("stock", getInstruction(0)))
}
