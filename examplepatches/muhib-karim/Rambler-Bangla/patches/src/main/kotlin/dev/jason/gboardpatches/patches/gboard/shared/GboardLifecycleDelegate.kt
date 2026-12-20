package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

internal fun MutableMethod.applyVoidExitLifecycleDelegate(call: RuntimeCallId, registers: String) {
    val abi = RuntimeAbiCatalog.abi(call)
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }
    check(returns.isNotEmpty()) { "No RETURN_VOID in $definingClass->$name" }
    val existing = insns.count { it.isMethodReference(abi.reference) }
    if (existing > 0) {
        check(existing == returns.size && returns.all { insns.getOrNull(it - 1)?.isMethodReference(abi.reference) == true }) {
            "Malformed void-exit lifecycle delegate in $definingClass->$name"
        }
        return
    }
    val invoke = RuntimeCallEmitter.invoke(call, registers)
    returns.asReversed().forEach { addInstructions(it, invoke) }
}

internal fun MutableMethod.applyEntryLifecycleDelegate(call: RuntimeCallId, registers: String = "") {
    val abi = RuntimeAbiCatalog.abi(call)
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(abi.reference) }
    if (existing > 0) {
        check(existing == 1) { "Duplicate entry lifecycle delegate in $definingClass->$name" }
        return
    }
    addInstructions(0, RuntimeCallEmitter.invoke(call, registers))
}
