package dev.jason.gboardpatches.patches.gboard.features.zhuyinslide

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

internal val ZHUYIN_SLIDE_POINTER_PRE_RESET_DELEGATE by lazy { zhuyinSlidePointerPreResetDelegate(GboardPointerOwnerRegisterContract.stockRegisterCount) }
internal val ZHUYIN_SLIDE_CLEAR_POINTER_DELEGATE = RuntimeCallEmitter.invoke(RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_CLEAR_POINTER_STATE, "p0")

internal val gboardZhuyinSlidePointerAnchorTransformation = GboardPointerOwnerTransformationAdapter { context ->
    context.pointerOwnerMethod.applyZhuyinSlidePointerDelegate()
    context.pointerCancelMethod.addInstructions(0, ZHUYIN_SLIDE_CLEAR_POINTER_DELEGATE)
    context.pointerResetMethod.addInstructions(0, ZHUYIN_SLIDE_CLEAR_POINTER_DELEGATE)
}

internal val gboardZhuyinSlidePointerAnchorPatch = gboardPointerOwnerFeaturePatch(
    description = "在 18.0.3 pvi reset 前固定普通注音滑動的起始 key。",
    spec = GboardPointerOwnerFeatureSpec(GboardPointerOwnerFeature.ZHUYIN_SLIDE, gboardZhuyinSlidePointerAnchorTransformation),
)

internal fun MutableMethod.applyZhuyinSlidePointerDelegate() {
    val finish = GboardVersionBindings.pointerFinish; val preReset = GboardVersionBindings.pointerPreReset
    val rCallIndex = indexOfFirstMethodCall(finish.ownerDescriptor, finish.name, finish.returnType, finish.parameterTypes)
    val acCallIndex = indexOfFirstMethodCall(preReset.ownerDescriptor, preReset.name, preReset.returnType, preReset.parameterTypes)
    check(rCallIndex >= 0) { "Unable to find ${finish.reference} inside pointer owner" }
    check(acCallIndex >= 0) { "Unable to find ${preReset.reference} inside pointer owner" }
    check(rCallIndex < acCallIndex) { "Target pointer owner must finish the prior session before resetting tracker state" }
    addInstructions(rCallIndex, "nop")
    addInstructionsWithLabels(rCallIndex, zhuyinSlidePointerPreResetDelegate(implementation!!.registerCount),
        ExternalLabel("jasondev_continue_zhuyin_slide_pointer_owner", implementation!!.instructions[rCallIndex]))
}

private fun zhuyinSlidePointerPreResetDelegate(registerCount: Int): String {
    val regs = GboardPointerOwnerRegisterContract.delegateRegisters(registerCount)
    return "${RuntimeCallEmitter.invoke(RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_MAYBE_CAPTURE_AND_SHOULD_SUPPRESS_RETARGET, "${regs.receiver}, ${regs.softKey}, v0, v1")}\nmove-result v4\nif-eqz v4, :jasondev_continue_zhuyin_slide_pointer_owner\nreturn-void"
}
