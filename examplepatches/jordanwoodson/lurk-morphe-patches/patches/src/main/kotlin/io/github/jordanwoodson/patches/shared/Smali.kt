package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions as morpheAddInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction as morpheReplaceInstruction

/*
 * Checked versions of Morphe's smali insertions. Every patch imports these instead of Morphe's
 * (tests/verify_smali_imports.py, part of bin/test-host, fails on a Morphe import).
 *
 * Morphe's inline smali compiler rejects a register above v15 in a four-bit form (`invoke-* { ... }`,
 * `iget`/`iput`, `instance-of`, `move-object`, `const/4`, `if-eq`), which a parameter register becomes
 * once the app's method has enough locals. Before patcher 2.9 it dropped that line and only said so on
 * stderr; since 2.9 Morphe's insertions rewrite the code around it with registers of their choice. Each
 * function here compiles the smali as it is written first and fails the patch, naming the method, unless
 * every instruction line made it.
 */

/** The lines of [smali] that compile to an instruction: not blank, a comment, a label or a directive. */
private fun instructionLines(smali: String) = smali.lineSequence()
    .map { it.trim() }
    .count { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith(":") && !it.startsWith(".") }

/** Compiles [smali] for this method; fails unless every instruction line compiled. */
internal fun MutableMethod.compileChecked(smali: String): List<BuilderInstruction> {
    val expected = instructionLines(smali)
    val compiled = try {
        smali.toInstructions(this)
    } catch (e: IllegalStateException) {
        // "Could not compile the instructions:", then the compiler's messages, then the smali.
        val lines = e.message.orEmpty().lines()
        throw notCompiled("some", expected, smali, " (${(lines.getOrNull(1) ?: lines.first()).trim()})")
    }
    if (compiled.size != expected) throw notCompiled("${expected - compiled.size}", expected, smali)
    return compiled
}

private fun MutableMethod.notCompiled(missing: String, expected: Int, smali: String, reason: String = "") = PatchException(
    "Lurk: $missing of $expected injected instructions in $definingClass->$name did not " +
        "compile, most likely a register above v15 in a four-bit form (use /range, /from16 or " +
        // On one line and without the compiler's exception as its cause: bin/bump shows the last line of a failure.
        "invokeStatic()): " + smali.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("; ") + reason,
)

/** Labels of [smali]'s own only work at the start of the method; [addInstructionsWithLabels] takes them anywhere. */
internal fun MutableMethod.addInstructions(index: Int, smali: String) {
    if (index != 0 && smali.lineSequence().any { it.trim().startsWith(":") }) {
        throw PatchException("Lurk: labels injected into $definingClass->$name at $index need addInstructionsWithLabels")
    }
    morpheAddInstructions(index, compileChecked(smali))
}

internal fun MutableMethod.addInstructions(index: Int, instructions: List<BuilderInstruction>) =
    morpheAddInstructions(index, instructions)

internal fun MutableMethod.addInstruction(index: Int, smali: String) =
    morpheAddInstructions(index, compileChecked(smali).also {
        if (it.size != 1) throw PatchException("Lurk: addInstruction takes one instruction")
    })

internal fun MutableMethod.replaceInstruction(index: Int, smali: String) {
    val compiled = compileChecked(smali)
    if (compiled.size != 1) throw PatchException("Lurk: replaceInstruction takes one instruction")
    morpheReplaceInstruction(index, compiled.single())
}

internal fun MutableMethod.replaceInstruction(index: Int, instruction: BuilderInstruction) =
    morpheReplaceInstruction(index, instruction)

/**
 * Morphe's [morpheAddInstructions] with labels, after checking [smali] the way Morphe compiles it: with a
 * `nop` standing in for each label the smali jumps to but doesn't define.
 */
internal fun MutableMethod.addInstructionsWithLabels(index: Int, smali: String, vararg labels: ExternalLabel) {
    compileChecked(smali + externalLabels(smali).joinToString("") { "\n:$it\nnop" })
    morpheAddInstructions(index, smali, *labels)
}

/** Labels [smali] refers to without defining them. */
private fun externalLabels(smali: String): Set<String> {
    val lines = smali.lineSequence().map { it.substringBefore('#').trim() }.toList()
    val defined = lines.filter { it.startsWith(":") }.map { it.removePrefix(":") }.toSet()
    val used = lines.filterNot { it.startsWith(":") }.flatMap { line ->
        // A label stands after a space, comma or brace; `->field:Type` doesn't.
        Regex("(?:^|[\\s,{]):([A-Za-z_][A-Za-z0-9_]*)").findAll(line.substringBefore('"')).map { it.groupValues[1] }.toList()
    }
    return used.filterNot { it in defined }.toSet()
}
