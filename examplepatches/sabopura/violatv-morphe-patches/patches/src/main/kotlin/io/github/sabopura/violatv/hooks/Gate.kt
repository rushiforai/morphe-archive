package io.github.sabopura.violatv.hooks

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream
import org.antlr.runtime.tree.TreeNodeStream
import java.io.StringReader

/**
 * Morphe's inline smali compiler counts only parser and lexer errors. The tree walker reports
 * semantic errors (such as p0 mapping above v15 in a non-range invoke) and drops the instruction,
 * so the patch applies without it. This compiles the same way and fails on those errors.
 */
internal fun compileChecked(smali: String, method: MutableMethod): List<BuilderInstruction> {
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val source = """
        .class LHookCheck;
        .super Ljava/lang/Object;
        .method ${if (isStatic) "static" else ""} check(${method.parameterTypes.joinToString("")})V
            .registers ${method.registerCount}
            $smali
        .end method
    """.trimIndent()
    val lexer = smaliFlexLexer(StringReader(source), 15)
    val tokens = CommonTokenStream(lexer as TokenSource)
    val parser = smaliParser(tokens)
    val tree = parser.smali_file()
    if (parser.numberOfSyntaxErrors > 0 || lexer.numberOfSyntaxErrors > 0) {
        throw PatchException("${method.describe()}: injected smali has syntax errors:\n$smali")
    }
    val errors = mutableListOf<String>()
    val nodes = CommonTreeNodeStream(tree.tree).apply { tokenStream = tokens }
    val walker = object : smaliTreeWalker(nodes as TreeNodeStream) {
        override fun emitErrorMessage(msg: String) {
            errors += msg
        }
    }
    walker.setDexBuilder(DexBuilder(Opcodes.getDefault()))
    val classDef = walker.smali_file()
    if (errors.isNotEmpty() || walker.numberOfSyntaxErrors > 0) {
        throw PatchException("${method.describe()}: injected smali would lose instructions: ${errors.joinToString("; ")}")
    }
    return classDef.methods.first().implementation!!.instructions.map { it as BuilderInstruction }
}

/** Every register exists, non-range invokes stay at v15 or below, and only [writable] registers are written. */
internal fun MutableMethod.checkInstruction(instruction: Instruction, writable: Set<Int>, frame: Frame?) {
    val text = instruction.opcode.name
    for (register in instruction.registers()) {
        if (register >= registerCount) {
            throw PatchException("${describe()}: injected $text uses v$register but the method has $registerCount registers")
        }
    }
    if (instruction is FiveRegisterInstruction && instruction.registers().any { it > 15 }) {
        throw PatchException("${describe()}: injected $text passes a register above v15 to a non-range invoke")
    }
    if (instruction.opcode.setsRegister()) {
        val a = (instruction as OneRegisterInstruction).registerA
        val written = if (instruction.opcode.setsWideRegister()) listOf(a, a + 1) else listOf(a)
        written.firstOrNull { it !in writable }?.let { register ->
            throw PatchException(
                "${describe()}: injected $text writes ${nameOf(register, frame)}; a hook may write only its own scratch registers",
            )
        }
    }
}

private fun MutableMethod.nameOf(register: Int, frame: Frame?): String {
    val params = frame?.params ?: (p0 until registerCount)
    fun describeParam(offset: Int) = if (!isStatic && offset == 0) "this" else "a parameter"
    return when {
        register in params -> "p${register - params.first} (${describeParam(register - params.first)})"
        frame != null && register in frame.protectedOriginal ->
            "v$register (${describeParam(register - frame.protectedOriginal.first)} for the original code)"
        else -> "v$register (a register of the original code)"
    }
}

internal fun Instruction.registers(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}
