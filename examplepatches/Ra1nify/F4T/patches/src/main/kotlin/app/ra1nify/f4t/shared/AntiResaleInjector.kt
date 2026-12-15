package app.ra1nify.f4t.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction

private const val APPLICATION = "Landroid/app/Application;"
private const val ENTRY_CLASS = "Lapp/ra1nify/f4t/extension/AntiResaleAlert;"
private const val ENTRY_METHOD = "onAppCreate"

internal fun installAntiResaleAlert() {
    installExtensionEntry(ENTRY_CLASS, ENTRY_METHOD, "anti-resale notice")
}

/** Injects a static `(Application)void` entry call at the start of the host Application.onCreate. */
internal fun installExtensionEntry(entryClass: String, entryMethod: String, label: String) {
    val (targetClass, targetMethod, chosenLeaf) = findApplicationOnCreate()
    targetMethod.addInstructions(
        0,
        "invoke-static {p0}, $entryClass->$entryMethod($APPLICATION)V",
    )
    println("[f4t] $label installed into $targetClass->onCreate() (Application: $chosenLeaf)")
}

/**
 * Finds the declarer of onCreate()V in the host Application chain (leaf selection is
 * fail-closed on ambiguity). Shared by every patch that hooks Application.onCreate.
 */
internal fun findApplicationOnCreate(): Triple<String, MutableMethod, String> {
    // Walk every class' superclass chain once, then keep the classes that reach Application.
    val superclasses = LinkedHashMap<String, String?>()
    classDefForEach { classDef -> superclasses[classDef.type] = classDef.superclass }

    fun reachesApplication(type: String): Boolean {
        var current: String? = type
        var hops = 0
        while (current != null && hops++ < 64) {
            if (current == APPLICATION) return true
            current = superclasses[current]
        }
        return false
    }

    val applicationClasses = superclasses.keys.filter(::reachesApplication)
    if (applicationClasses.isEmpty()) {
        throw PatchException(
            "no class extends $APPLICATION; cannot install the anti-resale notice"
        )
    }

    val leaves = applicationClasses.filter { leaf ->
        applicationClasses.none { other -> other != leaf && superclasses[other] == leaf }
    }

    val packagePath = packageMetadata.packageName.replace('.', '/')

    // The Application class does not have to live in the host package itself (a `.lite` build
    // usually declares it in the parent package), so either package being a prefix matches.
    fun hostPackageOf(type: String): String = type.removePrefix("L").substringBeforeLast('/')

    fun matchesHost(type: String): Boolean {
        val leafPackage = hostPackageOf(type)
        return leafPackage == packagePath ||
            packagePath.startsWith("$leafPackage/") ||
            leafPackage.startsWith("$packagePath/")
    }

    val hostLeaves = leaves.filter(::matchesHost)
    val chosenLeaf = when {
        hostLeaves.size == 1 -> hostLeaves.single()
        hostLeaves.size > 1 -> throw PatchException(
            "ambiguous Application class for $packagePath: $hostLeaves (all leaves: $leaves)"
        )
        leaves.size == 1 -> leaves.single()
        else -> throw PatchException(
            "cannot pick the Application class: no leaf matches $packagePath and leaves are " +
                leaves.joinToString { "$it (package ${hostPackageOf(it)})" }
        )
    }

    // The manifest class often inherits onCreate from a base class; inject into the declarer.
    var current: String? = chosenLeaf
    var targetClass: String? = null
    var targetMethod: MutableMethod? = null
    while (current != null && current != APPLICATION) {
        val classDef = mutableClassDefByOrNull(current)
        val onCreate = classDef?.methods
            ?.filterIsInstance<MutableMethod>()
            ?.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
        if (onCreate != null) {
            targetClass = current
            targetMethod = onCreate
            break
        }
        current = superclasses[current]
    }

    if (targetMethod == null || targetClass == null) {
        throw PatchException(
            "no onCreate()V found in the Application chain of $chosenLeaf; cannot install the notice"
        )
    }

    return Triple(targetClass, targetMethod, chosenLeaf)
}

/** Inserts smali before returns and unconditional gotos to them. */
internal fun MutableMethod.addInstructionsBeforeReturns(
    returnOpcodes: Set<Opcode>,
    smaliForPoint: (pointIndex: Int, returnIndex: Int, snapshot: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>) -> String,
) {
    val body = implementation
        ?: throw PatchException("$definingClass->$name has no mutable implementation")
    val snapshot = body.instructions.toList()
    val returnIndices = snapshot.indices.filter { index ->
        snapshot[index].opcode in returnOpcodes
    }
    if (returnIndices.isEmpty()) {
        throw PatchException("$definingClass->$name has no matching return instruction")
    }
    // Goto offsets are in code units, list indices are not; map code addresses to indices.
    val addressByIndex = mutableListOf<Int>()
    var address = 0
    for (instruction in snapshot) {
        addressByIndex += address
        address += instruction.codeUnits
    }
    val indexByAddress = addressByIndex.withIndex().associate { it.value to it.index }
    // Only unconditional gotos: inserting before a conditional branch would run the hook
    // on the fall-through path too, where it can widen register types the original code
    // still relies on (e.g. an ArrayList receiver later used as ArrayList).
    val unconditionalGotos = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
    val points = mutableListOf<Pair<Int, Int>>()
    for (returnIndex in returnIndices) {
        points += returnIndex to returnIndex
        snapshot.forEachIndexed { index, instruction ->
            if (instruction.opcode !in unconditionalGotos) return@forEachIndexed
            val offset = (instruction as? OffsetInstruction)?.codeOffset ?: return@forEachIndexed
            val target = indexByAddress[addressByIndex[index] + offset]
            if (target == returnIndex) {
                points += index to returnIndex
            }
        }
    }
    for ((pointIndex, returnIndex) in points.distinct().sortedByDescending { it.first }) {
        addInstructions(pointIndex, smaliForPoint(pointIndex, returnIndex, snapshot))
    }
}
