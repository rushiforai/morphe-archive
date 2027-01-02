package dev.hyzor.patches.chesscom.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal fun Method.instructionList(): List<Instruction> = implementation?.instructions?.toList()
    ?: throw PatchException("$name has no implementation")

internal fun Method.indexOfFirst(startIndex: Int = 0, predicate: (Instruction) -> Boolean): Int {
    val instructions = instructionList()
    for (index in startIndex until instructions.size) {
        if (predicate(instructions[index])) return index
    }
    return -1
}

internal fun Method.indexOfFirstOrThrow(
    startIndex: Int = 0,
    description: String,
    predicate: (Instruction) -> Boolean,
): Int = indexOfFirst(startIndex, predicate).also {
    if (it < 0) throw PatchException("Could not find $description in $name")
}

internal fun Method.indexOfLast(endIndex: Int, predicate: (Instruction) -> Boolean): Int {
    val instructions = instructionList()
    for (index in (endIndex - 1) downTo 0) {
        if (predicate(instructions[index])) return index
    }
    return -1
}

internal fun MutableMethod.returnString(value: String) {
    replaceInstruction(0, "const-string v0, \"$value\"")
}

/* Compose state helpers for the Arrows bars, adapted from Showshin-Patches (GPL-3.0). */
private const val PARCELABLE_STATE = "Landroidx/compose/runtime/ParcelableSnapshotMutableState;"

/** How to create a Compose state: the call and how many arguments it takes. */
internal data class ArrowsStateFactory(val call: String, val arguments: Int)

/**
 * The Compose runtime's mutableStateOf factory. It prefers the one-argument form the newer app
 * keeps (value only, default policy); the older form takes the value, the policy, a defaults mask
 * and a marker.
 */
internal fun mutableStateFactory(): ArrowsStateFactory? {
    val simple = mutableListOf<String>()
    val full = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.substringBeforeLast('/') != "Landroidx/compose/runtime") return@classDefForEach
        classDef.methods.forEach { method ->
            if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@forEach
            val parameters = method.parameterTypes.map(CharSequence::toString)
            val returnType = method.returnType
            if (!returnType.startsWith("L")) return@forEach
            val createsState = method.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference.let { reference ->
                    reference is TypeReference && reference.type == PARCELABLE_STATE
                }
            } == true
            if (parameters.size == 1 && parameters[0] == "Ljava/lang/Object;" && createsState) {
                simple += "${classDef.type}->${method.name}(Ljava/lang/Object;)$returnType"
            }
            if (createsState &&
                parameters.size == 4 &&
                parameters[0] == "Ljava/lang/Object;" &&
                parameters[2] == "I" &&
                parameters[3] == "Ljava/lang/Object;"
            ) {
                full += "${classDef.type}->${method.name}(${parameters.joinToString("")})$returnType"
            }
        }
    }
    simple.minOrNull()?.let { return ArrowsStateFactory(it, 1) }
    full.minOrNull()?.let { return ArrowsStateFactory(it, 4) }
    return null
}

/**
 * Binds a Compose state of ours into this composable, once: the bars read it so they redraw when
 * drawing turns on or off.
 */
internal fun MutableMethod.addArrowsState(factory: ArrowsStateFactory) {
    if (implementation!!.registerCount - parameterTypes.size < 5) {
        throw PatchException("Too few registers for the arrows state in $name")
    }
    val create = if (factory.arguments == 1) {
        """
            const/4 v0, 0x0
            invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            invoke-static { v0 }, ${factory.call}
        """
    } else {
        """
            const/4 v0, 0x0
            invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            const/4 v1, 0x0
            const/4 v2, 0x2
            const/4 v3, 0x0
            invoke-static { v0, v1, v2, v3 }, ${factory.call}
        """
    }
    addInstructions(
        0,
        """
            invoke-static { }, ${Constants.EXTENSION_PACKAGE}/arrows/ArrowsBar;->needsState()Z
            move-result v0
            if-eqz v0, :morphe_arrows_state
            $create
            move-result-object v0
            invoke-static { v0 }, ${Constants.EXTENSION_PACKAGE}/arrows/ArrowsBar;->bind(Ljava/lang/Object;)V
            :morphe_arrows_state
            nop
        """,
    )
}
