package dev.jason.gboardpatches.patches.gboard.features.englishqwerty

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import dev.jason.gboardpatches.patches.gboard.shared.GboardPointerOwnerFeature
import dev.jason.gboardpatches.patches.gboard.shared.GboardPointerOwnerFeatureSpec
import dev.jason.gboardpatches.patches.gboard.shared.GboardPointerTargets
import dev.jason.gboardpatches.patches.gboard.shared.GboardPointerOwnerTransformationContext
import dev.jason.gboardpatches.patches.gboard.shared.GboardPointerOwnerTransformationAdapter
import dev.jason.gboardpatches.patches.gboard.shared.addFieldIfMissing
import dev.jason.gboardpatches.patches.gboard.shared.addHelperMethodIfMissing
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.indexOfFirstMethodCall
import dev.jason.gboardpatches.patches.gboard.shared.gboardPointerOwnerFeaturePatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId

/**
 * The stock pointer-tracker members the English helper body drives. Every release renames them, so
 * the pair is stated per owner class instead of coming from the 18.6.3 projection: the helper is
 * emitted into the APK's own tracker, and an unlisted tracker is refused rather than guessed.
 */
private data class EnglishPointerContract(
    val ownerDescriptor: String,
    /** Enum the tracker's event-resolve overload takes and its parameterless getter returns. */
    val eventType: String,
    /** Field holding the SoftKeyView the tracker is currently bound to. */
    val currentSoftKeyField: String,
    /** Parameterless getter for the tracker's current event value. */
    val eventGetterMethod: String,
    /** `(F, F, event) -> event` overload the tracker resolves a directional pointer with. */
    val eventResolveMethod: String,
)

private val ENGLISH_POINTER_CONTRACTS = mapOf(
    "Lqck;" to EnglishPointerContract("Lqck;", "Lpuc;", "m", "i", "h"),
    // 18.8.0 and 18.8.1: the tracker is `Lagyw;`, the event enum `Lagkl;`, the bound view moved
    // from m to n and the resolver pair shifted one letter (getter i -> j, resolve h -> i).
    "Lagyw;" to EnglishPointerContract("Lagyw;", "Lagkl;", "n", "j", "i"),
    // 18.8.3 release: the tracker is `Lqmf;`, the event enum `Lqdz;`, bound view field is `n`,
    // getter is `j()`, resolver is `i(FFLqdz;)Lqdz;`.
    "Lqmf;" to EnglishPointerContract("Lqmf;", "Lqdz;", "n", "j", "i"),
)

/** Selected by the transformation before anything is emitted; the helper bodies read it lazily. */
private var activeEnglishPointerContract: EnglishPointerContract? = null

private val activeEnglishPointerContractValue: EnglishPointerContract
    get() = checkNotNull(activeEnglishPointerContract) {
        "English pointer contract must be selected before the helper bodies are emitted"
    }

private val pointerTrackerClass: String
    get() = activeEnglishPointerContractValue.ownerDescriptor
private val POINTER_EVENT_TYPE: String
    get() = activeEnglishPointerContractValue.eventType
private val CURRENT_SOFT_KEY_FIELD: String
    get() = activeEnglishPointerContractValue.currentSoftKeyField
private val EVENT_GETTER: String
    get() = activeEnglishPointerContractValue.eventGetterMethod
private val EVENT_RESOLVER: String
    get() = activeEnglishPointerContractValue.eventResolveMethod

private fun englishPointerContract(targets: GboardPointerTargets): EnglishPointerContract =
    ENGLISH_POINTER_CONTRACTS[targets.pointerOwner.ownerDescriptor]
        ?: error(
            "No audited English pointer contract for ${targets.pointerOwner.ownerDescriptor}. " +
                "Dump that tracker and add its event enum, bound SoftKeyView field and resolver to " +
                "ENGLISH_POINTER_CONTRACTS.",
        )
private val SOFT_KEY_VIEW_TYPE: String
    get() = GboardVersionBindings.softKeyViewType.descriptor
private val ENGLISH_UPPERCASE_RUNTIME_CLASS = RuntimeAbiCatalog.abi(
    RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED,
).owner
private const val ENGLISH_ANCHOR_FIELD_NAME = "jasondevEnglishAnchorKey"

internal val gboardEnglishQwertyPointerTransformation =
    GboardPointerOwnerTransformationAdapter { context ->
        activeEnglishPointerContract = englishPointerContract(context.targets)
        context.addEnglishAnchorField()
        context.addEnglishPointerHelpers()
        context.injectEnglishPointerOwner()
        context.injectEnglishPointerCleanup()
    }

private val gboardEnglishQwertyPointerSpec = GboardPointerOwnerFeatureSpec(
    feature = GboardPointerOwnerFeature.ENGLISH_QWERTY,
    transformation = gboardEnglishQwertyPointerTransformation,
)

internal val gboardEnglishQwertyPointerPatch = gboardPointerOwnerFeaturePatch(
    name = "English QWERTY Flick Case",
    description = "在 18.5.4 qin reset 前固定 English 上滑起始 key 並抑制 retarget。",
    spec = gboardEnglishQwertyPointerSpec,
)

private fun GboardPointerOwnerTransformationContext.addEnglishAnchorField() {
    ownerClass.addFieldIfMissing(
        fieldName = ENGLISH_ANCHOR_FIELD_NAME,
        fieldType = SOFT_KEY_VIEW_TYPE,
        accessFlags = AccessFlags.PRIVATE.value
    )
}

private fun GboardPointerOwnerTransformationContext.addEnglishPointerHelpers() {
    ownerClass.addHelperMethodIfMissing(
        name = "jasondevShouldSuppressEnglishRetarget",
        parameterTypes = listOf(SOFT_KEY_VIEW_TYPE, "F", "F"),
        returnType = "Z",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        registerCount = 9,
        body = SHOULD_SUPPRESS_ENGLISH_RETARGET_BODY
    )
    ownerClass.addHelperMethodIfMissing(
        name = "jasondevClearEnglishAnchor",
        parameterTypes = emptyList(),
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        registerCount = 2,
        body = CLEAR_ENGLISH_POINTER_ANCHOR_BODY
    )
}

private fun GboardPointerOwnerTransformationContext.injectEnglishPointerOwner() {
    val finish = targets.pointerFinish
    val rCallIndex = pointerOwnerMethod.indexOfFirstMethodCall(
        definingClass = finish.ownerDescriptor,
        name = finish.name,
        returnType = finish.returnType,
        parameterTypes = finish.parameterTypes,
    )
    val preReset = targets.pointerPreReset
    val acCallIndex = pointerOwnerMethod.indexOfFirstMethodCall(
        definingClass = preReset.ownerDescriptor,
        name = preReset.name,
        returnType = preReset.returnType,
        parameterTypes = preReset.parameterTypes,
    )
    check(rCallIndex >= 0) { "Unable to find ${finish.reference} inside pointer owner" }
    check(acCallIndex >= 0) { "Unable to find ${preReset.reference} inside pointer owner" }
    check(rCallIndex < acCallIndex) {
        "Target pointer owner must finish the prior session before resetting tracker state"
    }

    pointerOwnerMethod.addInstructions(rCallIndex, "nop")
    val continuationInstruction = pointerOwnerMethod.implementation!!.instructions[rCallIndex]
    pointerOwnerMethod.addInstructionsWithLabels(
        rCallIndex,
        ENGLISH_POINTER_OWNER_PRE_RESET_DELEGATE,
        ExternalLabel(
            "jasondev_continue_english_pointer_owner",
            continuationInstruction
        )
    )
}

private fun GboardPointerOwnerTransformationContext.injectEnglishPointerCleanup() {
    pointerCancelMethod.addInstructions(0, CLEAR_ENGLISH_POINTER_ANCHOR_DELEGATE)
    pointerResetMethod.addInstructions(0, CLEAR_ENGLISH_POINTER_ANCHOR_DELEGATE)
}

private val ENGLISH_POINTER_OWNER_PRE_RESET_DELEGATE: String get() = """
    invoke-direct {p0, p1, v0, v1}, $pointerTrackerClass->jasondevShouldSuppressEnglishRetarget(${SOFT_KEY_VIEW_TYPE}FF)Z

    move-result v4

    if-eqz v4, :jasondev_continue_english_pointer_owner

    return-void
""".trimIndent()

private val CLEAR_ENGLISH_POINTER_ANCHOR_DELEGATE: String get() = """
    invoke-direct {p0}, $pointerTrackerClass->jasondevClearEnglishAnchor()V
""".trimIndent()

private val CLEAR_ENGLISH_POINTER_ANCHOR_BODY: String get() = """
    const/4 v0, 0x0

    iput-object v0, p0, $pointerTrackerClass->$ENGLISH_ANCHOR_FIELD_NAME:$SOFT_KEY_VIEW_TYPE

    return-void
""".trimIndent()

private val SHOULD_SUPPRESS_ENGLISH_RETARGET_BODY: String get() = """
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

    iget-object v1, p0, ${pointerTrackerClass}->${CURRENT_SOFT_KEY_FIELD}:$SOFT_KEY_VIEW_TYPE

    if-nez v1, :cond_return_false

    if-eqz p1, :cond_return_false

    iget-object v1, p1, $SOFT_KEY_VIEW_TYPE->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    if-eqz v1, :cond_return_false

    ${RuntimeCallEmitter.invoke(
        RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA,
        "v1",
    )}

    move-result v2

    if-eqz v2, :cond_return_false

    move-object v0, p1

    iput-object v0, p0, $pointerTrackerClass->jasondevEnglishAnchorKey:$SOFT_KEY_VIEW_TYPE

    :cond_have_anchor
    iget-object v1, v0, $SOFT_KEY_VIEW_TYPE->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    if-eqz v1, :cond_return_false

    ${RuntimeCallEmitter.invoke(
        RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA,
        "v1",
    )}

    move-result v2

    if-eqz v2, :cond_return_false

    invoke-virtual {p0}, ${pointerTrackerClass}->$EVENT_GETTER()$POINTER_EVENT_TYPE

    move-result-object v2

    invoke-virtual {p0, p2, p3, v2}, ${pointerTrackerClass}->${EVENT_RESOLVER}(FF$POINTER_EVENT_TYPE)$POINTER_EVENT_TYPE

    move-result-object v2

    sget-object v3, $POINTER_EVENT_TYPE->c:$POINTER_EVENT_TYPE

    if-ne v2, v3, :cond_return_false

    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g($POINTER_EVENT_TYPE)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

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
""".trimIndent()