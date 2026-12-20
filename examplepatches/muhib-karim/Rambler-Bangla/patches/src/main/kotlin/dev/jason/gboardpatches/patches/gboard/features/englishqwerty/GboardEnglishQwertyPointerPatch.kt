package dev.jason.gboardpatches.patches.gboard.features.englishqwerty

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private val pointerTrackerClass get() = GboardVersionBindings.pointerOwnerType.descriptor
private val SOFT_KEY_VIEW_TYPE get() = GboardVersionBindings.softKeyViewType.descriptor
private const val ENGLISH_ANCHOR_FIELD_NAME = "jasondevEnglishAnchorKey"

internal val gboardEnglishQwertyPointerTransformation = GboardPointerOwnerTransformationAdapter { context ->
    context.ownerClass.apply {
        addFieldIfMissing(ENGLISH_ANCHOR_FIELD_NAME, SOFT_KEY_VIEW_TYPE, AccessFlags.PRIVATE.value)
        val helperFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
        addHelperMethodIfMissing("jasondevShouldSuppressEnglishRetarget", listOf(SOFT_KEY_VIEW_TYPE, "F", "F"), "Z", helperFlags, 9, SHOULD_SUPPRESS_ENGLISH_RETARGET_BODY)
        addHelperMethodIfMissing("jasondevClearEnglishAnchor", emptyList(), "V", helperFlags, 2, CLEAR_ENGLISH_POINTER_ANCHOR_BODY)
    }
    context.injectEnglishPointerOwner()
    context.pointerCancelMethod.addInstructions(0, CLEAR_ENGLISH_POINTER_ANCHOR_DELEGATE)
    context.pointerResetMethod.addInstructions(0, CLEAR_ENGLISH_POINTER_ANCHOR_DELEGATE)
}

internal val gboardEnglishQwertyPointerPatch = gboardPointerOwnerFeaturePatch(
    description = "在 18.5.4 qin reset 前固定 English 上滑起始 key 並抑制 retarget。",
    spec = GboardPointerOwnerFeatureSpec(GboardPointerOwnerFeature.ENGLISH_QWERTY, gboardEnglishQwertyPointerTransformation),
)

private fun GboardPointerOwnerTransformationContext.injectEnglishPointerOwner() {
    val finish = GboardVersionBindings.pointerFinish; val preReset = GboardVersionBindings.pointerPreReset
    val rCallIndex = pointerOwnerMethod.indexOfFirstMethodCall(finish.ownerDescriptor, finish.name, finish.returnType, finish.parameterTypes)
    val acCallIndex = pointerOwnerMethod.indexOfFirstMethodCall(preReset.ownerDescriptor, preReset.name, preReset.returnType, preReset.parameterTypes)
    check(rCallIndex >= 0) { "Unable to find ${finish.reference} inside pointer owner" }
    check(acCallIndex >= 0) { "Unable to find ${preReset.reference} inside pointer owner" }
    check(rCallIndex < acCallIndex) { "Target pointer owner must finish the prior session before resetting tracker state" }
    pointerOwnerMethod.addInstructions(rCallIndex, "nop")
    pointerOwnerMethod.addInstructionsWithLabels(
        rCallIndex, ENGLISH_POINTER_OWNER_PRE_RESET_DELEGATE,
        ExternalLabel("jasondev_continue_english_pointer_owner", pointerOwnerMethod.implementation!!.instructions[rCallIndex]),
    )
}

private val ENGLISH_POINTER_OWNER_PRE_RESET_DELEGATE by lazy {
    "invoke-direct {p0, p1, v0, v1}, $pointerTrackerClass->jasondevShouldSuppressEnglishRetarget(${SOFT_KEY_VIEW_TYPE}FF)Z\nmove-result v4\nif-eqz v4, :jasondev_continue_english_pointer_owner\nreturn-void"
}
private val CLEAR_ENGLISH_POINTER_ANCHOR_DELEGATE by lazy { "invoke-direct {p0}, $pointerTrackerClass->jasondevClearEnglishAnchor()V" }
private val CLEAR_ENGLISH_POINTER_ANCHOR_BODY by lazy { "const/4 v0, 0x0\niput-object v0, p0, $pointerTrackerClass->$ENGLISH_ANCHOR_FIELD_NAME:$SOFT_KEY_VIEW_TYPE\nreturn-void" }

private val SHOULD_SUPPRESS_ENGLISH_RETARGET_BODY by lazy { """
    :try_start_0
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED, "")}
    move-result v0
    if-nez v0, :cond_enabled
    const/4 v0, 0x0
    iput-object v0, p0, $pointerTrackerClass->jasondevEnglishAnchorKey:$SOFT_KEY_VIEW_TYPE
    goto :cond_return_false
    :cond_enabled
    iget-object v0, p0, $pointerTrackerClass->jasondevEnglishAnchorKey:$SOFT_KEY_VIEW_TYPE
    if-nez v0, :cond_have_anchor
    iget-object v1, p0, $pointerTrackerClass->m:$SOFT_KEY_VIEW_TYPE
    if-nez v1, :cond_return_false
    if-eqz p1, :cond_return_false
    iget-object v1, p1, $SOFT_KEY_VIEW_TYPE->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    if-eqz v1, :cond_return_false
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA, "v1")}
    move-result v2
    if-eqz v2, :cond_return_false
    move-object v0, p1
    iput-object v0, p0, $pointerTrackerClass->jasondevEnglishAnchorKey:$SOFT_KEY_VIEW_TYPE
    :cond_have_anchor
    iget-object v1, v0, $SOFT_KEY_VIEW_TYPE->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    if-eqz v1, :cond_return_false
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA, "v1")}
    move-result v2
    if-eqz v2, :cond_return_false
    invoke-virtual {p0}, $pointerTrackerClass->i()Lqae;
    move-result-object v2
    invoke-virtual {p0, p2, p3, v2}, $pointerTrackerClass->h(FFLqae;)Lqae;
    move-result-object v2
    sget-object v3, Lqae;->c:Lqae;
    if-ne v2, v3, :cond_return_false
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g(Lqae;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    move-result-object v1
    if-eqz v1, :cond_return_false
    const/4 v0, 0x1
    return v0
    :cond_return_false
    const/4 v0, 0x0
    return v0
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0
    :catch_0
    const/4 v0, 0x0
    return v0
""".trimIndent() }
