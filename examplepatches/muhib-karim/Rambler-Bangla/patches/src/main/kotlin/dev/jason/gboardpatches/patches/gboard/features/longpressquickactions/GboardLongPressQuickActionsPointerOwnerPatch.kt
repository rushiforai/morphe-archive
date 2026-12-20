package dev.jason.gboardpatches.patches.gboard.features.longpressquickactions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.GboardPointerOwnerRegisterContract as RegContract
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private val POINTER_OWNER_RUNTIME_CALL = RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_ENSURE_LONG_PRESS_SCHEDULED
private val POINTER_OWNER_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(POINTER_OWNER_RUNTIME_CALL).reference
internal val LONG_PRESS_QUICK_ACTIONS_POINTER_OWNER_DELEGATE = RuntimeCallEmitter.invoke(POINTER_OWNER_RUNTIME_CALL, "p0 .. p1")
internal val LONG_PRESS_QUICK_ACTIONS_POINTER_FINISH_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_FINISH, "p0")
internal val LONG_PRESS_QUICK_ACTIONS_POINTER_CANCEL_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_CANCEL, "p0")

internal val gboardLongPressQuickActionsPointerOwnerTransformation = GboardPointerOwnerTransformationAdapter { context ->
    context.replacePointerOwnerMethod(context.pointerOwnerMethod.applyLongPressQuickActionsPointerOwnerDelegate())
    context.pointerFinishMethod.returnInstructionIndices().asReversed().forEach { context.pointerFinishMethod.addInstructions(it, LONG_PRESS_QUICK_ACTIONS_POINTER_FINISH_DELEGATE) }
    context.pointerCancelMethod.addInstructions(0, LONG_PRESS_QUICK_ACTIONS_POINTER_CANCEL_DELEGATE)
    context.pointerResetMethod.addInstructions(0, LONG_PRESS_QUICK_ACTIONS_POINTER_CANCEL_DELEGATE)
}

internal val gboardLongPressQuickActionsPointerOwnerPatch = gboardPointerOwnerFeaturePatch(
    description = "在 18.0.3 pointer owner 完成後補用 Gboard stock long-press scheduler。",
    spec = GboardPointerOwnerFeatureSpec(GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS, gboardLongPressQuickActionsPointerOwnerTransformation),
)

internal fun MutableMethod.applyLongPressQuickActionsPointerOwnerDelegate(): MutableMethod {
    val impl = implementation ?: error("Long-press pointer owner has no implementation")
    if (impl.registerCount == RegContract.expandedRegisterCount) { validateLongPressPointerOwnerDelegate(); return this }
    check(impl.registerCount == RegContract.stockRegisterCount) { "Unexpected register count in ${GboardVersionBindings.pointerOwner.reference}: ${impl.registerCount}" }
    return expandRegisterCount(RegContract.expandedRegisterCount).apply {
        addInstructions(0, POINTER_OWNER_ENTRY_PARAMETER_COPIES)
        returnInstructionIndices().asReversed().forEach { addInstructions(it, LONG_PRESS_QUICK_ACTIONS_POINTER_OWNER_DELEGATE) }
        validateLongPressPointerOwnerDelegate()
    }
}

private fun MutableMethod.validateLongPressPointerOwnerDelegate() {
    val impl = implementation ?: error("Long-press pointer owner has no implementation")
    check(impl.registerCount == RegContract.expandedRegisterCount)
    val insns = impl.instructions
    check(listOf(
        Triple(0, "MOVE_OBJECT_FROM16", RegContract.legacyP0Register to RegContract.expandedP0Register),
        Triple(1, "MOVE_OBJECT_FROM16", RegContract.legacyP1Register to RegContract.expandedP1Register),
        Triple(2, "MOVE_FROM16", RegContract.legacyP2Register to RegContract.expandedP2Register),
        Triple(3, "MOVE_FROM16", RegContract.legacyP3Register to RegContract.expandedP3Register),
        Triple(4, "MOVE_WIDE_FROM16", RegContract.legacyP4Register to RegContract.expandedP4Register),
        Triple(5, "MOVE_FROM16", RegContract.legacyP6Register to RegContract.expandedP6Register),
    ).all { (i, op, regs) -> insns.getOrNull(i).isExactMove(op, regs.first, regs.second) }) { "Long-press pointer owner parameter copies are missing or malformed" }
    val returns = returnInstructionIndices().filter { insns[it].opcode == Opcode.RETURN_VOID }
    check(returns.isNotEmpty()) { "Long-press pointer owner has no RETURN_VOID" }
    check(returns.all { insns.getOrNull(it - 1)?.isInvoke("INVOKE_STATIC_RANGE", POINTER_OWNER_RUNTIME_DESCRIPTOR, RegContract.expandedP0Register, RegContract.expandedP1Register) == true }) {
        "Long-press pointer return delegates are missing or malformed"
    }
}

private val POINTER_OWNER_ENTRY_PARAMETER_COPIES = """
    move-object/from16 v${RegContract.legacyP0Register}, p0
    move-object/from16 v${RegContract.legacyP1Register}, p1
    move/from16 v${RegContract.legacyP2Register}, p2
    move/from16 v${RegContract.legacyP3Register}, p3
    move-wide/from16 v${RegContract.legacyP4Register}, p4
    move/from16 v${RegContract.legacyP6Register}, p6
""".trimIndent()
