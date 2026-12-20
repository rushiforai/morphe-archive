package dev.jason.gboardpatches.patches.gboard.features.toprowswipe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

internal val TOP_ROW_SWIPE_POINTER_DELEGATE by lazy { topRowSwipePointerDelegate(GboardPointerOwnerRegisterContract.stockRegisterCount) }
internal val TOP_ROW_SWIPE_CLEAR_SESSION_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_CLEAR_SWIPE_SESSION, "p0")
internal val TOP_ROW_SWIPE_FINISH_SESSION_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_FINISH_SWIPE_SESSION, "p0")

internal val gboardTopRowSwipePointerTransformation = GboardPointerOwnerTransformationAdapter { context ->
    context.pointerOwnerMethod.applyTopRowSwipePointerDelegate()
    val finishReturns = context.pointerFinishMethod.returnInstructionIndices()
    check(finishReturns.isNotEmpty()) { "Unable to find return in ${GboardVersionBindings.pointerFinish.reference}" }
    finishReturns.asReversed().forEach { context.pointerFinishMethod.addInstructions(it, TOP_ROW_SWIPE_FINISH_SESSION_DELEGATE) }
    val cancelReturns = context.pointerCancelMethod.returnInstructionIndices()
    check(cancelReturns.isNotEmpty()) { "Unable to find return in target pointer cancel" }
    cancelReturns.asReversed().forEach { context.pointerCancelMethod.addInstructions(it, TOP_ROW_SWIPE_CLEAR_SESSION_DELEGATE) }
    context.pointerResetMethod.addInstructions(0, TOP_ROW_SWIPE_CLEAR_SESSION_DELEGATE)
}

internal val gboardTopRowSwipePointerPatch = gboardPointerOwnerFeaturePatch(
    description = "攔第一排水平手勢 session 並在 gesture 結束時套用 pending page。",
    spec = GboardPointerOwnerFeatureSpec(
        feature = GboardPointerOwnerFeature.TOP_ROW_SWIPE,
        transformation = gboardTopRowSwipePointerTransformation,
    ),
)

internal fun MutableMethod.applyTopRowSwipePointerDelegate() {
    val preReset = GboardVersionBindings.pointerPreReset
    val insertIndex = indexOfFirstMethodCall(preReset.ownerDescriptor, preReset.name, preReset.returnType, preReset.parameterTypes)
    check(insertIndex >= 0) { "Unable to find ${preReset.reference} inside target pointer owner" }
    val registerCount = implementation?.registerCount ?: error("Target pointer owner has no implementation")
    addInstructions(insertIndex + 1, topRowSwipePointerDelegate(registerCount))
}

private fun topRowSwipePointerDelegate(registerCount: Int): String {
    val regs = GboardPointerOwnerRegisterContract.delegateRegisters(registerCount)
    return """
        ${RuntimeCallEmitter.invoke(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_MAYBE_ARM_AND_RESOLVE_TOP_ROW_OWNER,
            "${regs.receiver}, ${regs.softKey}, v3, v0, v1")}
        move-result-object ${regs.softKey}
        check-cast ${regs.softKey}, ${GboardVersionBindings.softKeyViewType.descriptor}
    """.trimIndent()
}
