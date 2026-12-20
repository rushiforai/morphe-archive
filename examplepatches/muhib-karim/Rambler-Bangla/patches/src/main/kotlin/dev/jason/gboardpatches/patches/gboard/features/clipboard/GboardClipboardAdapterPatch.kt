package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private val TRIM_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_AFTER_ADAPTER_TRIM
private val ITEM_BIND_BEFORE_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_BEFORE_ITEM_BIND
private val ITEM_BIND_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_AFTER_ITEM_BIND
private val TRIM_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(TRIM_RUNTIME_CALL).reference
private val ITEM_BIND_BEFORE_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(ITEM_BIND_BEFORE_RUNTIME_CALL).reference
private val ITEM_BIND_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(ITEM_BIND_RUNTIME_CALL).reference
private const val ITEM_BIND_STOCK_REGISTER_COUNT = 15
private const val ITEM_BIND_EXPANDED_REGISTER_COUNT = 18
private const val ITEM_BIND_LEGACY_P0_REGISTER = 12
private const val ITEM_BIND_RETURN_COUNT = 5

internal val gboardClipboardAdapterTrimPatch = bytecodePatch(description = "調整 clipboard adapter trim 保險") {
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { findMutableMethodOrThrow(CLIPBOARD_ADAPTER_CLASS, "F", "V", emptyList()).applyClipboardAdapterTrimDelegate() }
}

internal val gboardClipboardItemBindPatch = bytecodePatch(description = "調整 clipboard countdown / creation time / preview lines bind。") {
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        val target = findMutableMethodOrThrow(CLIPBOARD_ADAPTER_CLASS, "p", "V", listOf(RECYCLER_VIEW_HOLDER_CLASS, "I"))
        applyClipboard1853ItemBindWrapper(mutableClass(CLIPBOARD_ADAPTER_CLASS), target)
    }
}

internal fun MutableMethod.applyClipboardAdapterTrimDelegate() {
    requireExactClipboardTarget(CLIPBOARD_ADAPTER_CLASS, "F", "V", emptyList())
    applyVerified(VerifiedTransformationPlan("$CLIPBOARD_ADAPTER_CLASS->F()V", { m ->
        val insns = m.implementation?.instructions ?: error("No instructions in ${m.definingClass}->${m.name}")
        val returns = m.returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }
        check(returns.isNotEmpty()) { "Could not resolve return instructions in ${m.definingClass}->${m.name}" }
        val delegateCount = insns.count { it.isMethodReference(TRIM_METHOD_DESCRIPTOR) }; val runtimeCount = insns.clipboardRuntimeReferenceCount()
        when {
            runtimeCount == 0 -> VerifiedTransformationState.STOCK
            delegateCount == returns.size && runtimeCount == delegateCount &&
                returns.all { insns.getOrNull(it - 1)?.isExactRangeInvoke(TRIM_METHOD_DESCRIPTOR, m.p0Register(), 1) == true } -> VerifiedTransformationState.PATCHED
            else -> VerifiedTransformationState.MALFORMED
        }
    }) { m ->
        val insns = m.implementation?.instructions ?: error("No instructions in ${m.definingClass}->${m.name}")
        m.returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }.sortedDescending().forEach { m.addInstructions(it, TRIM_DELEGATE) }
        m
    })
}

internal fun MutableMethod.applyClipboardItemBindDelegate(): MutableMethod {
    requireExactClipboardTarget(CLIPBOARD_ADAPTER_CLASS, "p", "V", listOf(RECYCLER_VIEW_HOLDER_CLASS, "I"))
    return applyVerified(VerifiedTransformationPlan("$CLIPBOARD_ADAPTER_CLASS->p(${RECYCLER_VIEW_HOLDER_CLASS}I)V", MutableMethod::classifyClipboardItemBind) { stock ->
        stock.expandClipboardItemBindRegisters().also { expanded ->
            expanded.addInstructions(0, ITEM_BIND_ENTRY)
            val insns = expanded.implementation!!.instructions
            val returns = expanded.returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }
            check(returns.size == ITEM_BIND_RETURN_COUNT) { "Expected $ITEM_BIND_RETURN_COUNT Clipboard item-bind returns" }
            returns.sortedDescending().forEach { expanded.addInstructions(it, ITEM_BIND_DELEGATE) }
        }
    })
}

private fun MutableMethod.expandClipboardItemBindRegisters() = expandRegisterCount(ITEM_BIND_EXPANDED_REGISTER_COUNT)

private fun MutableMethod.classifyClipboardItemBind(): VerifiedTransformationState {
    val impl = implementation ?: error("No instructions in $definingClass->$name")
    return when (impl.registerCount) {
        ITEM_BIND_STOCK_REGISTER_COUNT -> {
            check(returnInstructionIndices().count { impl.instructions[it].isOpcode("RETURN_VOID") } == ITEM_BIND_RETURN_COUNT) { "Unexpected stock Clipboard item-bind return shape in $definingClass->$name" }
            VerifiedTransformationState.STOCK
        }
        ITEM_BIND_EXPANDED_REGISTER_COUNT -> VerifiedTransformationState.PATCHED.also { validateExpandedClipboardItemBind() }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.validateExpandedClipboardItemBind() {
    val impl = implementation ?: error("No instructions in $definingClass->$name")
    check(impl.registerCount == ITEM_BIND_EXPANDED_REGISTER_COUNT)
    val insns = impl.instructions; val savedP0 = p0Register()
    check(insns.getOrNull(0).isExactMove("MOVE_OBJECT_FROM16", ITEM_BIND_LEGACY_P0_REGISTER, savedP0) &&
        insns.getOrNull(1).isExactMove("MOVE_OBJECT_FROM16", ITEM_BIND_LEGACY_P0_REGISTER + 1, savedP0 + 1) &&
        insns.getOrNull(2).isExactMove("MOVE_FROM16", ITEM_BIND_LEGACY_P0_REGISTER + 2, savedP0 + 2) &&
        insns.getOrNull(3)?.isExactRangeInvoke(ITEM_BIND_BEFORE_METHOD_DESCRIPTOR, savedP0, 3) == true) { "Clipboard item-bind entry preparation is missing or malformed" }
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }
    check(returns.size == ITEM_BIND_RETURN_COUNT && insns.clipboardRuntimeReferenceCount() == ITEM_BIND_RETURN_COUNT + 1 &&
        returns.all { insns.getOrNull(it - 1)?.isExactRangeInvoke(ITEM_BIND_METHOD_DESCRIPTOR, savedP0, 3) == true }) { "Clipboard item-bind return delegates are missing or malformed" }
}

internal fun applyClipboard1853ItemBindWrapper(owner: MutableClass, target: MutableMethod) {
    target.requireExactClipboardTarget(CLIPBOARD_ADAPTER_CLASS, "p", "V", listOf(RECYCLER_VIEW_HOLDER_CLASS, "I"))
    check(target.implementation?.registerCount == 15 && target.returnInstructionIndices().size == 5) { "1853 Clipboard item-bind stock register/return drift" }
    val helper = "jasondevClipboardStockBind"
    check(owner.methods.none { it.name == helper }) { "Clipboard bind helper collision" }
    owner.methods.add(ImmutableMethod(
        target.definingClass, helper, target.parameters, target.returnType,
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, target.annotations, target.hiddenApiRestrictions, target.implementation,
    ).toMutable())
    owner.methods.remove(target)
    owner.addHelperMethodIfMissing(
        target.name, target.parameterTypes.map { it.toString() }, target.returnType, target.accessFlags, 4,
        """
            ${RuntimeCallEmitter.invoke(ITEM_BIND_BEFORE_RUNTIME_CALL, "p0 .. p2")}
            :clipboard_try
            invoke-direct {p0, p1, p2}, ${target.definingClass}->$helper(Lkr;I)V
            :clipboard_end
            .catchall {:clipboard_try .. :clipboard_end} :clipboard_failed
            ${RuntimeCallEmitter.invoke(ITEM_BIND_RUNTIME_CALL, "p0 .. p2")}
            return-void
            :clipboard_failed
            move-exception v0
            ${RuntimeCallEmitter.invoke(RuntimeCallId.CLIPBOARD_RUNTIME_ABORT_ITEM_BIND, "")}
            throw v0
        """.trimIndent(),
    )
}

private val TRIM_DELEGATE = RuntimeCallEmitter.invoke(TRIM_RUNTIME_CALL, "p0 .. p0")
private val ITEM_BIND_DELEGATE = RuntimeCallEmitter.invoke(ITEM_BIND_RUNTIME_CALL, "p0 .. p2")
private val ITEM_BIND_ENTRY = "move-object/from16 v12, p0\nmove-object/from16 v13, p1\nmove/from16 v14, p2\n${RuntimeCallEmitter.invoke(ITEM_BIND_BEFORE_RUNTIME_CALL, "p0 .. p2")}"
