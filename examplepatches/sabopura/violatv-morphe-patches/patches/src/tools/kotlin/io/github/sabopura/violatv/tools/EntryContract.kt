package io.github.sabopura.violatv.tools

import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import kotlin.system.exitProcess

private const val OWN = "Lio/github/sabopura/violatv/"
private const val THROWABLE = "Ljava/lang/Throwable;"

/**
 * Gate G4: every ViolaTV method that Twitch's code calls (a hook entry) catches everything it can
 * throw, so an error in ViolaTV can never escape into Twitch (goal R5).
 *
 * usage: entryContract <patched.apk> [<entries-out.txt>]
 * The optional second argument receives the entries, one per line, for gate G5 (gates/unused.py).
 */
fun main(args: Array<String>) {
    val container = DexFileFactory.loadDexContainer(File(args[0]), Opcodes.getDefault())
    val classes = container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes }
    val problems = entryProblems(classes)
    args.getOrNull(1)?.let { File(it).writeText(entries(classes).sorted().joinToString("\n", postfix = "\n")) }
    println("entries checked: ${entries(classes).size}")
    problems.forEach { println("  NOT GUARDED $it") }
    println("G4 ${if (problems.isEmpty()) "PASS" else "FAIL"} ${problems.size}")
    exitProcess(if (problems.isEmpty()) 0 else 1)
}

/** ViolaTV methods called from code that is not ViolaTV's own. */
fun entries(classes: Collection<ClassDef>): Set<String> = classes.asSequence()
    .filter { !it.type.startsWith(OWN) }
    .flatMap { it.methods.asSequence() }
    .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
    .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
    .filter { it.definingClass.startsWith(OWN) }
    .map { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
    .toSet()

/** Entries that are missing or do not catch everything from their first instruction. */
fun entryProblems(classes: Collection<ClassDef>): List<String> {
    val methods = classes.filter { it.type.startsWith(OWN) }.flatMap { it.methods }
        .associateBy { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
    return entries(classes).sorted().mapNotNull { entry ->
        val method = methods[entry] ?: return@mapNotNull "$entry (no such method)"
        if (catchesEverythingFromStart(method)) null else entry
    }
}

/**
 * Every instruction that can throw, up to the first catch-all handler, lies in a catch-all try block.
 * R8 moves constants in front of the try, so the try need not start at the first instruction;
 * code from the handler on is the recovery path itself.
 */
private fun catchesEverythingFromStart(method: Method): Boolean {
    val implementation = method.implementation ?: return false
    val catchAll = implementation.tryBlocks.filter { block ->
        block.exceptionHandlers.any { it.exceptionType == null || it.exceptionType == THROWABLE }
    }
    if (catchAll.isEmpty()) return false
    val firstHandler = catchAll.minOf { block -> block.exceptionHandlers.minOf { it.handlerCodeAddress } }
    var address = 0
    for (instruction in implementation.instructions) {
        if (address >= firstHandler) break
        val opcode = instruction.opcode
        val covered = catchAll.any { address >= it.startCodeAddress && address < it.startCodeAddress + it.codeUnitCount }
        if (opcode.canThrow() && opcode !in NEVER_THROWS && !covered) return false
        address += instruction.codeUnits
    }
    return true
}

/** Loading a string constant from the dex cannot fail. */
private val NEVER_THROWS = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
