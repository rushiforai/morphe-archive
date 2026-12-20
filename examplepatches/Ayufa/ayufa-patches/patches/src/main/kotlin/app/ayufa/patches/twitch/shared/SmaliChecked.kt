package app.ayufa.patches.twitch.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Counts executable Smali instruction lines (ignoring blank lines, comments, labels, and directives).
 */
internal fun expectedInstructionCount(smali: String): Int =
    smali.lineSequence()
        .map { it.substringBefore('#').trim() }
        .count { it.isNotEmpty() && !it.startsWith(":") && !it.startsWith(".") }

/**
 * Finds label names referenced by [smali] that are not defined inside [smali] itself.
 */
private fun externalLabelNames(smali: String): Set<String> {
    val lines = smali.lineSequence().map { it.substringBefore('#').trim() }.toList()
    val defined = lines.filter { it.startsWith(":") }.map { it.removePrefix(":") }.toSet()
    val used = lines.filterNot { it.startsWith(":") }.flatMap { line ->
        Regex("(?:^|[\\s,{]):([A-Za-z_][A-Za-z0-9_]*)")
            .findAll(line.substringBefore('"'))
            .map { it.groupValues[1] }
            .toList()
    }
    return used.filterNot { it in defined }.toSet()
}

/**
 * Compiles [smali] against this method BEFORE insertion and verifies every instruction line compiled.
 * Unlike comparing method instruction counts before/after insertion, this is immune to dexlib2
 * adding or removing switch/array payload alignment `nop` instructions.
 */
internal fun MutableMethod.addCheckedInstructions(index: Int, smali: String) {
    val expected = expectedInstructionCount(smali)
    val compiled = smali.toInstructions(this)
    if (compiled.size != expected) {
        throw PatchException(
            "Twitch: ${expected - compiled.size} of $expected Smali instructions failed to compile in $definingClass->$name: " +
                smali.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("; "),
        )
    }
    addInstructions(index, compiled)
}

/**
 * Verifies [smali] compiles cleanly (with dummy `nop` targets for external labels), then inserts
 * via Morphe's [addInstructionsWithLabels].
 */
internal fun MutableMethod.addCheckedInstructionsWithLabels(
    index: Int,
    smali: String,
    vararg labels: ExternalLabel,
) {
    val extNames = externalLabelNames(smali)
    val probeSmali = smali + extNames.joinToString("") { "\n:$it\nnop" }
    val expected = expectedInstructionCount(probeSmali)
    val compiled = probeSmali.toInstructions(this)
    if (compiled.size != expected) {
        throw PatchException(
            "Twitch: ${expected - compiled.size} of $expected labeled Smali instructions failed to compile in $definingClass->$name: " +
                smali.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("; "),
        )
    }
    addInstructionsWithLabels(index, smali, *labels)
}

internal fun Method.isStaticMethod(): Boolean = AccessFlags.STATIC.isSet(accessFlags)

private fun registerWidthOf(type: CharSequence): Int =
    if (type.toString() == "J" || type.toString() == "D") 2 else 1

internal fun Method.totalParameterRegisters(): Int =
    (if (isStaticMethod()) 0 else 1) + parameterTypes.sumOf { registerWidthOf(it) }

internal fun Method.localsCount(): Int =
    implementation!!.registerCount - totalParameterRegisters()

internal fun Method.thisRegister(): Int {
    if (isStaticMethod()) {
        throw PatchException("Twitch: expected instance method, but $definingClass->$name is static")
    }
    return localsCount()
}

/**
 * Returns the `vN` register number for declared signature parameter [index] (0-based, excluding `this`).
 */
internal fun Method.argumentRegister(index: Int): Int {
    if (index !in parameterTypes.indices) {
        throw PatchException("Twitch: $definingClass->$name has no argument $index")
    }
    return localsCount() +
        (if (isStaticMethod()) 0 else 1) +
        parameterTypes.take(index).sumOf { registerWidthOf(it) }
}

/**
 * Formats register [reg] as `vN` for local registers and `pK` for parameter registers.
 */
internal fun Method.registerName(reg: Int): String {
    val locals = localsCount()
    return if (reg >= locals) "p${reg - locals}" else "v$reg"
}

internal fun Method.thisParam(): String = registerName(thisRegister())

internal fun Method.argumentParam(index: Int): String = registerName(argumentRegister(index))
