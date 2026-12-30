package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val FLAG_MANAGER_MARKER = "FlagManager (V5):"
private const val FLAG_MANAGER_IGNORED_MARKER = "Ignored flag names: "
private const val HERMETIC_FLAGS_CLASS = "Ldev/jason/gboardpatches/extension/hermetic/GboardHermeticFlags;"
private const val APPLY_OVERRIDE = "applyOverride"
private const val APPLY_OVERRIDE_DESCRIPTOR = "(Ljava/lang/Object;Ljava/lang/String;)V"
// Confirmed on Gboard 18.8.3.1022711984-release-arm64-v8a.
private const val FLAG_MANAGER_1883_CLASS = "Lomq;"

/**
 * Hooks Gboard's FlagManager (V5) flag factories so GLYPHCHEMY can apply typed
 * HERMETRIC_OVERRIDE values by flag name without per-build obfuscated class bindings.
 */
internal val gboardHermeticFlagHooksPatch = bytecodePatch(
    description = "Hook Gboard FlagManager (V5) factories for typed hermetic flag overrides."
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        injectHermeticFlagHooks()
    }
}

context(context: BytecodePatchContext)
private fun injectHermeticFlagHooks() = with(context) {
    val mutableFlagManager = findFlagManagerClassOrThrow()

    val createFlag = mutableFlagManager.methods.firstOrNull { it.isCreateFlagCandidate() }
        ?: error("Could not locate FlagManager (V5) CreateFlag factory in ${mutableFlagManager.type}")
    val resourceFlag = mutableFlagManager.methods.firstOrNull { it.isResourceFlagCandidate() }

    createFlag.injectCreateFlagOverride()
    resourceFlag?.injectResourceFlagOverride()
}

context(context: BytecodePatchContext)
private fun findFlagManagerClassOrThrow() = with(context) {
    val known = mutableClassOrNull(FLAG_MANAGER_1883_CLASS)
    if (known != null && known.hasFlagManagerMarkers()) return@with known

    // Fallback: scan mutable classes that are already loaded by probing common package-less names is not possible.
    // If this fails on a future build, update FLAG_MANAGER_1883_CLASS after confirming the marker string owner.
    error("Could not locate Gboard FlagManager (V5) class (expected $FLAG_MANAGER_1883_CLASS on 18.8.3)")
}

private fun app.morphe.patcher.util.proxy.mutableTypes.MutableClass.hasFlagManagerMarkers(): Boolean {
    var hasManager = false
    var hasIgnored = false
    for (method in methods) {
        val instructions = method.implementation?.instructions ?: continue
        for (instruction in instructions) {
            val value = ((instruction as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)
                ?.string ?: continue
            if (value == FLAG_MANAGER_MARKER) hasManager = true
            if (value == FLAG_MANAGER_IGNORED_MARKER) hasIgnored = true
            if (hasManager && hasIgnored) return true
        }
    }
    return hasManager && hasIgnored
}

private fun MutableMethod.isCreateFlagCandidate(): Boolean {
    val impl = implementation ?: return false
    val params = parameterTypes.toList()
    if (params != listOf("Ljava/lang/Class;", "Ljava/lang/String;", "Ljava/lang/Object;", "Z")) return false
    if (returnType == "V" || returnType.startsWith("[")) return false
    val instructions = impl.instructions
    val last = instructions.lastOrNull() ?: return false
    return last.opcode == Opcode.RETURN_OBJECT
}

private fun MutableMethod.isResourceFlagCandidate(): Boolean {
    val impl = implementation ?: return false
    val params = parameterTypes.toList()
    if (params != listOf("Ljava/lang/String;", "Z")) return false
    if (returnType == "V" || returnType.startsWith("[")) return false
    val instructions = impl.instructions
    return instructions.any { instruction ->
        if (instruction.opcode != Opcode.INVOKE_DIRECT) return@any false
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
        ref.parameterTypes.toList() == listOf("Ljava/lang/Class;", "Ljava/lang/String;")
    }
}

private fun MutableMethod.parameterRegister(indexFromP0: Int): Int {
    val impl = implementation ?: error("No implementation for $definingClass->$name")
    val isStatic = (accessFlags and AccessFlags.STATIC.value) != 0
    val widths = ArrayList<Int>(parameterTypes.size + 1)
    if (!isStatic) widths.add(1)
    for (p in parameterTypes) {
        widths.add(if (p == "J" || p == "D") 2 else 1)
    }
    val p0 = impl.registerCount - widths.sum()
    var reg = p0
    var i = 0
    while (i < indexFromP0) {
        reg += widths[i]
        i++
    }
    return reg
}

private fun MutableMethod.injectCreateFlagOverride() {
    val impl = implementation ?: error("No implementation for $definingClass->$name")
    val instructions = impl.instructions
    val returnIndex = instructions.indices.lastOrNull { instructions[it].opcode == Opcode.RETURN_OBJECT }
        ?: error("CreateFlag has no return-object: $definingClass->$name")
    val returnInstruction = instructions[returnIndex] as OneRegisterInstruction
    val flagRegister = returnInstruction.registerA
    val nameRegister = parameterRegister(2) // p0=this, p1=Class, p2=name
    addInstructions(
        returnIndex,
        """
            invoke-static {v$flagRegister, v$nameRegister}, $HERMETIC_FLAGS_CLASS->$APPLY_OVERRIDE$APPLY_OVERRIDE_DESCRIPTOR
        """.trimIndent(),
    )
}

private fun MutableMethod.injectResourceFlagOverride() {
    val impl = implementation ?: error("No implementation for $definingClass->$name")
    val instructions = impl.instructions
    val invokeIndex = instructions.indexOfFirst { instruction ->
        if (instruction.opcode != Opcode.INVOKE_DIRECT) return@indexOfFirst false
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
        ref.parameterTypes.toList() == listOf("Ljava/lang/Class;", "Ljava/lang/String;")
    }
    if (invokeIndex < 0) error("ResourceFlag has no flag-constructor invoke-direct: $definingClass->$name")
    val moveIndex = invokeIndex + 1
    val move = instructions.getOrNull(moveIndex) as? OneRegisterInstruction
        ?: error("ResourceFlag invoke-direct not followed by move-result-object: $definingClass->$name")
    if (move.opcode != Opcode.MOVE_RESULT_OBJECT) {
        error("ResourceFlag invoke-direct not followed by move-result-object: $definingClass->$name")
    }
    val flagRegister = move.registerA
    val invoke = instructions[invokeIndex] as FiveRegisterInstruction
    val nameRegister = invoke.registerE
    addInstructions(
        moveIndex + 1,
        """
            invoke-static {v$flagRegister, v$nameRegister}, $HERMETIC_FLAGS_CLASS->$APPLY_OVERRIDE$APPLY_OVERRIDE_DESCRIPTOR
        """.trimIndent(),
    )
}
