package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.*
import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal fun interface GboardPointerOwnerTransformation { fun apply(ownerClass: MutableClass, selectedFeatures: Collection<GboardPointerOwnerFeatureSpec>) }
internal enum class GboardPointerOwnerFeature { ENGLISH_QWERTY, LONG_PRESS_QUICK_ACTIONS, TOP_ROW_SWIPE, ZHUYIN_SLIDE }
internal data class GboardPointerOwnerFeatureSpec(val feature: GboardPointerOwnerFeature, val transformation: GboardPointerOwnerTransformationAdapter)
internal val GBOARD_POINTER_OWNER_COMPOSITION_ORDER = listOf(
    GboardPointerOwnerFeature.ENGLISH_QWERTY, GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS,
    GboardPointerOwnerFeature.TOP_ROW_SWIPE, GboardPointerOwnerFeature.ZHUYIN_SLIDE,
)
internal fun interface GboardPointerOwnerTransformationAdapter { fun apply(context: GboardPointerOwnerTransformationContext) }

internal val gboardPointerOwnerTransformation = GboardPointerOwnerTransformation { ownerClass, specs ->
    if (specs.isEmpty()) return@GboardPointerOwnerTransformation
    GboardPointerOwnerTransformationPlan.preflight(ownerClass, specs.validatePointerOwnerSpecs()).commit()
}

private data class GboardPointerOwnerTransformationPlan(val ownerClass: MutableClass, val fields: List<MutableField>?, val methods: List<MutableMethod>?) {
    fun commit() {
        val committedFields = fields ?: return
        ownerClass.fields.clear(); ownerClass.fields.addAll(committedFields)
        ownerClass.methods.clear(); ownerClass.methods.addAll(checkNotNull(methods))
    }

    companion object {
        fun preflight(ownerClass: MutableClass, selected: Map<GboardPointerOwnerFeature, GboardPointerOwnerFeatureSpec>): GboardPointerOwnerTransformationPlan {
            ownerClass.validatePointerOwnerBindings(selected.keys)
            selected.keys.verifyPointerOwnerRuntimeAbis()
            val live = GboardPointerOwnerTransformationContext.from(ownerClass)
            if (live.hasAnyTransformationState()) {
                live.verifyCompleteTransformation(selected.keys); live.verifyExactNormalizedLifecycleState(selected.keys)
                return GboardPointerOwnerTransformationPlan(ownerClass, null, null)
            }
            live.pointerOwnerMethod.requireSupportedPointerOwnerStock()
            live.requireExactSelectedLifecycleStock(selected.keys)
            val candidate = MutableClass(ownerClass)
            val ctx = GboardPointerOwnerTransformationContext.from(candidate)
            GBOARD_POINTER_OWNER_COMPOSITION_ORDER.forEach { selected[it]?.transformation?.apply(ctx) }
            ctx.verifyCompleteTransformation(selected.keys); ctx.verifyExactNormalizedLifecycleState(selected.keys)
            return GboardPointerOwnerTransformationPlan(ownerClass, candidate.fields.toList(), candidate.methods.toList())
        }
    }
}

private fun Collection<GboardPointerOwnerFeatureSpec>.validatePointerOwnerSpecs(): Map<GboardPointerOwnerFeature, GboardPointerOwnerFeatureSpec> {
    check(GBOARD_POINTER_OWNER_COMPOSITION_ORDER.distinct().size == GBOARD_POINTER_OWNER_COMPOSITION_ORDER.size &&
        GBOARD_POINTER_OWNER_COMPOSITION_ORDER.toSet() == GboardPointerOwnerFeature.entries.toSet()) { "Invalid canonical pointer-owner composition order" }
    val grouped = groupBy(GboardPointerOwnerFeatureSpec::feature)
    grouped.forEach { (feature, matching) ->
        check(matching.map(GboardPointerOwnerFeatureSpec::transformation).distinct().size == 1) { "Conflicting pointer-owner feature spec for $feature" }
        check(matching.size == 1) { "Duplicate pointer-owner feature intent for $feature" }
    }
    return GBOARD_POINTER_OWNER_COMPOSITION_ORDER.mapNotNull { f -> grouped[f]?.singleOrNull()?.let { f to it } }.toMap(LinkedHashMap())
}

private fun MutableMethod.requireSupportedPointerOwnerStock() {
    check(GboardVersionBindings.targetVersion in SUPPORTED_VERSIONS) { "Unsupported Gboard pointer-owner stock contract for ${GboardVersionBindings.targetVersion}" }
    val impl = implementation ?: error("No instructions in formal 18.0.3 pointer-owner target")
    val finishIdx = indexOfTargetCall(GboardVersionBindings.pointerFinish)
    val preResetIdx = indexOfTargetCall(GboardVersionBindings.pointerPreReset)
    check(accessFlags == AccessFlags.FINAL.value && impl.registerCount == GboardPointerOwnerRegisterContract.stockRegisterCount &&
        finishIdx >= 0 && preResetIdx == finishIdx + 1 && returnInstructionIndices().isNotEmpty() &&
        impl.instructions.count { it.methodReference()?.let(GboardVersionBindings.pointerFinish::matches) == true } == 1 &&
        impl.instructions.count { it.methodReference()?.let(GboardVersionBindings.pointerPreReset::matches) == true } == 1,
    ) { "18.0.3 pointer-owner semantic shape drift in $definingClass->$name: finish=$finishIdx preReset=$preResetIdx registers=${impl.registerCount}" }
}

private fun GboardPointerOwnerTransformationContext.requireExactSelectedLifecycleStock(selected: Set<GboardPointerOwnerFeature>) {
    if (GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected || GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected) {
        pointerFinishMethod.requireSupportedPointerLifecycleStock("pointer finish")
    }
    if (selected.isNotEmpty()) {
        pointerCancelMethod.requireSupportedPointerLifecycleStock("pointer cancel")
        pointerResetMethod.requireSupportedPointerLifecycleStock("pointer reset")
    }
}

private fun MutableMethod.requireSupportedPointerLifecycleStock(role: String) {
    check(GboardVersionBindings.targetVersion in SUPPORTED_VERSIONS) { "Unsupported Gboard $role stock contract for ${GboardVersionBindings.targetVersion}" }
    val insns = implementation?.instructions ?: error("No instructions in formal 18.0.3 $role target")
    check(accessFlags == PUBLIC_FINAL) { "18.0.3 $role access drift in $definingClass->$name" }
    when (role) {
        "pointer finish" -> {
            val ownerCls = if (GboardVersionBindings.targetVersion == "18.5.4") "Lqio;" else "Lpvj;"
            val dispatches = insns.mapNotNull { it.methodReference() }.count {
                it.definingClass == ownerCls && it.name == "f" && it.parameterTypes == GboardVersionBindings.gestureDispatch.parameterTypes &&
                    it.returnType == GboardVersionBindings.gestureDispatch.returnType
            }
            check(parameterTypes == listOf("J", "I") && dispatches == 1) { "18.0.3 pointer finish dispatch shape drift in $definingClass->$name" }
        }
        "pointer cancel" -> {
            check(parameterTypes == listOf("J") && returnInstructionIndices().isNotEmpty()) { "Pointer cancel shape drift in $definingClass->$name" }
            if (GboardVersionBindings.targetVersion == "18.5.4") {
                val first = insns.firstOrNull() as? TwoRegisterInstruction
                check(implementation!!.registerCount == 4 && insns.size == 8 && insns[0].opcode == Opcode.IGET_OBJECT &&
                    first?.registerA == 0 && first.registerB == 1 && insns[0].isFieldReference("Lqin;->q:Lqsl;") &&
                    insns[1].opcode == Opcode.IF_EQZ && insns[2].isMethodReference("Lqsl;->a(J)V") &&
                    insns[3].isFieldReference("Lqin;->r:Lqio;") && insns[4].isMethodReference("Lqio;->k()V") &&
                    insns[5].isLiteralWrite(2, 0) && insns[6].isFieldReference("Lqin;->O:Z") && insns[7].opcode == Opcode.RETURN_VOID,
                ) { "18.5.4 cancel timestamp/delegate/reset sequence drift" }
            }
        }
        "pointer reset" -> {
            val cancelIdx = indexOfTargetCall(GboardVersionBindings.pointerCancel)
            val preResetIdx = indexOfTargetCall(GboardVersionBindings.pointerPreReset)
            check(parameterTypes.isEmpty() && cancelIdx >= 0 && preResetIdx == cancelIdx + 1 && insns.lastOrNull()?.opcode == Opcode.RETURN_VOID) {
                "18.0.3 pointer reset shape drift in $definingClass->$name"
            }
        }
    }
}

private fun MutableClass.validatePointerOwnerBindings(selected: Set<GboardPointerOwnerFeature>) {
    val owner = GboardVersionBindings.pointerOwner.resolveExact(this, "Pointer binding", AccessFlags.FINAL.value)
    check(owner.implementation?.registerCount in setOf(GboardPointerOwnerRegisterContract.stockRegisterCount, GboardPointerOwnerRegisterContract.expandedRegisterCount)) {
        "Unexpected pointer-owner register contract"
    }
    check(GboardVersionBindings.pointerOwner.parameterTypes.firstOrNull() == GboardVersionBindings.softKeyViewType.descriptor) {
        "Pointer owner SoftKeyView binding relation drift"
    }
    if (selected.isEmpty()) return
    GboardVersionBindings.pointerFinish.resolveExact(this, "Pointer binding", PUBLIC_FINAL)
    GboardVersionBindings.pointerPreReset.resolveExact(this, "Pointer binding", AccessFlags.PRIVATE.value or AccessFlags.FINAL.value)
    GboardVersionBindings.pointerCancel.resolveExact(this, "Pointer binding", PUBLIC_FINAL)
    GboardVersionBindings.pointerReset.resolveExact(this, "Pointer binding", PUBLIC_FINAL)
}

private fun Set<GboardPointerOwnerFeature>.verifyPointerOwnerRuntimeAbis() {
    flatMapTo(linkedSetOf()) { POINTER_RUNTIME_CALLS_BY_FEATURE.getValue(it) }.forEach { (call, params, ret) ->
        val actual = RuntimeAbiCatalog.abi(call)
        check(actual.parameters == params && actual.returnType == ret) { "Pointer Runtime ABI drift for $call: ${actual.reference}" }
    }
}

private val POINTER_RUNTIME_CALLS_BY_FEATURE = mapOf(
    GboardPointerOwnerFeature.ENGLISH_QWERTY to listOf(
        Triple(RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED, emptyList(), "Z"),
        Triple(RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA, listOf("Ljava/lang/Object;"), "Z"),
    ),
    GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS to listOf(
        Triple(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_ENSURE_LONG_PRESS_SCHEDULED, listOf("Ljava/lang/Object;", "Landroid/view/View;"), "V"),
        Triple(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_FINISH, listOf("Ljava/lang/Object;"), "V"),
        Triple(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_CANCEL, listOf("Ljava/lang/Object;"), "V"),
    ),
    GboardPointerOwnerFeature.TOP_ROW_SWIPE to listOf(
        Triple(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_MAYBE_ARM_AND_RESOLVE_TOP_ROW_OWNER, listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "F", "F"), "Ljava/lang/Object;"),
        Triple(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_FINISH_SWIPE_SESSION, listOf("Ljava/lang/Object;"), "V"),
        Triple(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_CLEAR_SWIPE_SESSION, listOf("Ljava/lang/Object;"), "V"),
    ),
    GboardPointerOwnerFeature.ZHUYIN_SLIDE to listOf(
        Triple(RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_MAYBE_CAPTURE_AND_SHOULD_SUPPRESS_RETARGET, listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "F", "F"), "Z"),
        Triple(RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_CLEAR_POINTER_STATE, listOf("Ljava/lang/Object;"), "V"),
    ),
)

private val gboardPointerOwnerComposerPatch = bytecodePatch(description = "Compose the admitted Gboard pointer-owner transformations in a verified order.") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch); execute { }
    finalize { GboardPointerOwnerFeatureSelections.take(this).takeIf { it.isNotEmpty() }?.let { gboardPointerOwnerTransformation.apply(GboardVersionBindings.pointerOwner.ownerClass(this), it) } }
}

internal fun gboardPointerOwnerFeaturePatch(description: String, spec: GboardPointerOwnerFeatureSpec) = bytecodePatch(description = description) {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPointerOwnerComposerPatch); execute { GboardPointerOwnerFeatureSelections.add(this, spec) }
}

internal class GboardPointerOwnerFeatureSelectionStore<K : Any> : ContextMapSelectionStore<K, GboardPointerOwnerFeature, GboardPointerOwnerFeatureSpec>("pointer-owner") {
    fun add(context: K, spec: GboardPointerOwnerFeatureSpec) = add(context, spec.feature, spec)
}

private object GboardPointerOwnerFeatureSelections {
    private val store = GboardPointerOwnerFeatureSelectionStore<BytecodePatchContext>()
    fun add(context: BytecodePatchContext, spec: GboardPointerOwnerFeatureSpec) = store.add(context, spec)
    fun take(context: BytecodePatchContext) = store.take(context)
}

internal class GboardPointerOwnerTransformationContext private constructor(val ownerClass: MutableClass, pointerOwnerMethod: MutableMethod) {
    var pointerOwnerMethod: MutableMethod = pointerOwnerMethod; private set
    val pointerFinishMethod: MutableMethod by lazy { GboardVersionBindings.pointerFinish.resolve(ownerClass) }
    val pointerCancelMethod: MutableMethod by lazy { GboardVersionBindings.pointerCancel.resolve(ownerClass) }
    val pointerResetMethod: MutableMethod by lazy { GboardVersionBindings.pointerReset.resolve(ownerClass) }
    fun replacePointerOwnerMethod(replacement: MutableMethod) {
        if (replacement === pointerOwnerMethod) return
        check(ownerClass.methods.remove(pointerOwnerMethod) && ownerClass.methods.add(replacement)) { "Could not replace expanded pointer owner method" }
        pointerOwnerMethod = replacement
    }
    companion object { fun from(ownerClass: MutableClass) = GboardPointerOwnerTransformationContext(ownerClass, GboardVersionBindings.pointerOwner.resolve(ownerClass)) }
}

private fun GboardPointerOwnerTransformationContext.hasAnyTransformationState(): Boolean =
    ownerClass.fields.any { it.name == ENGLISH_ANCHOR_FIELD_NAME } || ownerClass.methods.any { it.name in ENGLISH_HELPER_METHOD_NAMES } ||
        ownerClass.methods.any { m -> ALL_TRANSFORMATION_CALLS.any { m.countCalls(it) > 0 } }

private fun GboardPointerOwnerTransformationContext.verifyCompleteTransformation(selected: Set<GboardPointerOwnerFeature>) {
    val hasLongPress = GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected
    val expectedRegs = if (hasLongPress) GboardPointerOwnerRegisterContract.expandedRegisterCount else GboardPointerOwnerRegisterContract.stockRegisterCount
    check(pointerOwnerMethod.implementation?.registerCount == expectedRegs) { "Incomplete Gboard pointer-owner transformation: unexpected register count" }
    val englishCount = if (GboardPointerOwnerFeature.ENGLISH_QWERTY in selected) 1 else 0
    check(ownerClass.fields.count { it.name == ENGLISH_ANCHOR_FIELD_NAME } == englishCount &&
        ownerClass.fields.count { it.name == ENGLISH_ANCHOR_FIELD_NAME && it.type == SOFT_KEY_VIEW_TYPE && it.accessFlags == AccessFlags.PRIVATE.value } == englishCount) {
        "Incomplete Gboard pointer-owner transformation: English anchor field"
    }
    ENGLISH_HELPER_METHODS.forEach { (hName, hParams, hRet, hFlags, hFp) ->
        val matching = ownerClass.methods.filter { it.name == hName && it.parameterTypes == hParams && it.returnType == hRet }
        check(ownerClass.methods.count { it.name == hName } == englishCount && matching.size == englishCount) { "Incomplete Gboard pointer-owner transformation: English helper $hName" }
        if (englishCount == 1) {
            val m = matching.single()
            check(m.accessFlags == hFlags) { "Malformed Gboard English helper access flags: $hName" }
            val actual = m.gboardStructuralFingerprint()
            check(actual == hFp) { "Malformed Gboard English helper implementation: $hName: $actual != $hFp" }
        }
    }
    verifyPointerOwnerCalls(selected)
    if (hasLongPress) {
        val insns = pointerOwnerMethod.implementation!!.instructions
        check(listOf(
            Triple(Opcode.MOVE_OBJECT_FROM16, 14, 21), Triple(Opcode.MOVE_OBJECT_FROM16, 15, 22), Triple(Opcode.MOVE_FROM16, 16, 23),
            Triple(Opcode.MOVE_FROM16, 17, 24), Triple(Opcode.MOVE_WIDE_FROM16, 18, 25), Triple(Opcode.MOVE_FROM16, 20, 27),
        ).withIndex().all { (i, c) -> (insns.getOrNull(i) as? TwoRegisterInstruction)?.let { it.opcode == c.first && it.registerA == c.second && it.registerB == c.third } == true }) {
            "Malformed Gboard Long-press pointer-owner entry copies"
        }
    }
    verifyCleanupCalls(selected)
    check(GboardVersionBindings.targetVersion in SUPPORTED_VERSIONS) { "Unsupported patched pointer-owner contract for ${GboardVersionBindings.targetVersion}" }
}

private fun GboardPointerOwnerTransformationContext.verifyPointerOwnerCalls(selected: Set<GboardPointerOwnerFeature>) {
    val ownerCalls = pointerOwnerMethod.transformationCallIndices()
    val hasEnglish = GboardPointerOwnerFeature.ENGLISH_QWERTY in selected
    val hasLongPress = GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected
    mapOf(
        ENGLISH_OWNER_CALL to if (hasEnglish) 1 else 0,
        LONG_PRESS_OWNER_CALL to if (hasLongPress) 1 + (if (hasEnglish) 1 else 0) else 0,
        TOP_ROW_OWNER_CALL to if (GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected) 1 else 0,
        ZHUYIN_OWNER_CALL to if (GboardPointerOwnerFeature.ZHUYIN_SLIDE in selected) 1 else 0,
    ).forEach { (abi, count) -> check(ownerCalls.count { it.second == abi } == count) { "Malformed Gboard pointer-owner call count for ${abi.reference}" } }
    val rIdx = pointerOwnerMethod.indexOfTargetCall(GboardVersionBindings.pointerFinish)
    val acIdx = pointerOwnerMethod.indexOfTargetCall(GboardVersionBindings.pointerPreReset)
    check(rIdx >= 0 && acIdx > rIdx) { "Malformed Gboard pointer-owner anchors" }
    val englishIdx = ownerCalls.singleOrNull { it.second == ENGLISH_OWNER_CALL }?.first
    val zhuyinIdx = ownerCalls.singleOrNull { it.second == ZHUYIN_OWNER_CALL }?.first
    val topRowIdx = ownerCalls.singleOrNull { it.second == TOP_ROW_OWNER_CALL }?.first
    check((englishIdx == null || englishIdx < rIdx) && (zhuyinIdx == null || zhuyinIdx < rIdx) &&
        (englishIdx == null || zhuyinIdx == null || englishIdx < zhuyinIdx) && (topRowIdx == null || topRowIdx == acIdx + 1))
    val insns = pointerOwnerMethod.implementation!!.instructions
    ownerCalls.filter { it.second == LONG_PRESS_OWNER_CALL }.forEach { (idx, _) ->
        val inv = insns[idx] as? RegisterRangeInstruction
        check(insns[idx].opcode == Opcode.INVOKE_STATIC_RANGE && inv != null &&
            inv.startRegister == GboardPointerOwnerRegisterContract.expandedP0Register && inv.registerCount == 2 && insns[idx + 1].opcode == Opcode.RETURN_VOID)
    }
    listOfNotNull(englishIdx, zhuyinIdx, topRowIdx).forEach { idx ->
        val expectedRegs = if (idx == topRowIdx) listOf(14, 15, 3, 0, 1) else listOf(14, 15, 0, 1)
        val expectedOp = if (idx == englishIdx) Opcode.INVOKE_DIRECT else Opcode.INVOKE_STATIC
        check(insns[idx].opcode == expectedOp && (insns[idx] as FiveRegisterInstruction).registers() == expectedRegs) { "Malformed pointer-owner opcode or register wiring" }
    }
}

private fun GboardPointerOwnerTransformationContext.verifyCleanupCalls(selected: Set<GboardPointerOwnerFeature>) {
    val hasEnglish = GboardPointerOwnerFeature.ENGLISH_QWERTY in selected
    val hasLongPress = GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected
    val hasTopRow = GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected
    val hasZhuyin = GboardPointerOwnerFeature.ZHUYIN_SLIDE in selected
    fun totalCalls(abi: RuntimeAbi) = ownerClass.methods.sumOf { it.countCalls(abi) }
    check(totalCalls(TOP_ROW_FINISH_CALL) == if (hasTopRow) pointerFinishMethod.returnInstructionIndices().size else 0)
    if (hasTopRow) pointerFinishMethod.verifyCallsBeforeReturns(listOf(TOP_ROW_FINISH_CALL))
    check(totalCalls(LONG_PRESS_FINISH_CALL) == if (hasLongPress) pointerFinishMethod.returnInstructionIndices().size else 0)
    check(totalCalls(LONG_PRESS_CANCEL_CALL) == if (hasLongPress) 2 else 0)
    check(totalCalls(ENGLISH_CLEAR_CALL) == if (hasEnglish) 2 else 0)
    check(totalCalls(ZHUYIN_CLEAR_CALL) == if (hasZhuyin) 2 else 0)
    check(totalCalls(TOP_ROW_CLEAR_CALL) == if (hasTopRow) pointerCancelMethod.returnInstructionIndices().size + 1 else 0)
    if (selected.isEmpty()) return
    if (hasTopRow) pointerCancelMethod.verifyCallsBeforeReturns(listOf(TOP_ROW_CLEAR_CALL))
    val cancelEntry = selected.expectedCancelCalls()
    val resetOrder = selected.expectedResetCalls()
    pointerFinishMethod.verifyCallsBeforeReturns(listOfNotNull(LONG_PRESS_FINISH_CALL.takeIf { hasLongPress }, TOP_ROW_FINISH_CALL.takeIf { hasTopRow }))
    pointerCancelMethod.verifyEntryCalls(cancelEntry)
    pointerResetMethod.verifyEntryCalls(resetOrder)
    check(pointerCancelMethod.transformationCallIndices().map { it.second } == cancelEntry + listOfNotNull(TOP_ROW_CLEAR_CALL.takeIf { hasTopRow }))
    check(pointerResetMethod.transformationCallIndices().map { it.second } == resetOrder)
}

private fun Set<GboardPointerOwnerFeature>.expectedCancelCalls() = buildList {
    if (GboardPointerOwnerFeature.ZHUYIN_SLIDE in this@expectedCancelCalls) add(ZHUYIN_CLEAR_CALL)
    if (GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in this@expectedCancelCalls) add(LONG_PRESS_CANCEL_CALL)
    if (GboardPointerOwnerFeature.ENGLISH_QWERTY in this@expectedCancelCalls) add(ENGLISH_CLEAR_CALL)
}

private fun Set<GboardPointerOwnerFeature>.expectedResetCalls() = buildList {
    if (GboardPointerOwnerFeature.ZHUYIN_SLIDE in this@expectedResetCalls) add(ZHUYIN_CLEAR_CALL)
    if (GboardPointerOwnerFeature.TOP_ROW_SWIPE in this@expectedResetCalls) add(TOP_ROW_CLEAR_CALL)
    if (GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in this@expectedResetCalls) add(LONG_PRESS_CANCEL_CALL)
    if (GboardPointerOwnerFeature.ENGLISH_QWERTY in this@expectedResetCalls) add(ENGLISH_CLEAR_CALL)
}

private fun GboardPointerOwnerTransformationContext.verifyExactNormalizedLifecycleState(selected: Set<GboardPointerOwnerFeature>) {
    if (selected.isEmpty()) return
    val norm = GboardPointerOwnerTransformationContext.from(MutableClass(ownerClass))
    if (GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected) { norm.pointerFinishMethod.removeCallBeforeReturns(TOP_ROW_FINISH_CALL); norm.pointerCancelMethod.removeCallBeforeReturns(TOP_ROW_CLEAR_CALL) }
    if (GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected) norm.pointerFinishMethod.removeCallBeforeReturns(LONG_PRESS_FINISH_CALL)
    norm.pointerCancelMethod.removeEntryCalls(selected.expectedCancelCalls())
    norm.pointerResetMethod.removeEntryCalls(selected.expectedResetCalls())
    val methods = listOfNotNull(norm.pointerFinishMethod.takeIf { GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected || GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected }, norm.pointerCancelMethod, norm.pointerResetMethod)
    check(methods.all { it.transformationCallIndices().isEmpty() }) { "Extraneous Pointer-family call after lifecycle normalization" }
    norm.requireExactSelectedLifecycleStock(selected)
}

private fun MutableMethod.verifyCallsBeforeReturns(expected: List<RuntimeAbi>) {
    if (expected.isEmpty()) return
    val insns = implementation!!.instructions; val rx = p0Register()
    check(returnInstructionIndices().all { retIdx -> expected.withIndex().all { (off, abi) -> insns.getOrNull(retIdx - expected.size + off).isManagedInvoke(abi, rx) } }) {
        "Malformed pointer cleanup chain before return in $definingClass->$name"
    }
}

private fun MutableMethod.verifyEntryCalls(expected: List<RuntimeAbi>) {
    val insns = implementation!!.instructions; val rx = p0Register()
    check(expected.withIndex().all { (i, abi) -> insns.getOrNull(i).isManagedInvoke(abi, rx) }) { "Malformed entry cleanup placement in $definingClass->$name" }
}

private fun MutableMethod.removeCallBeforeReturns(abi: RuntimeAbi) {
    val rx = p0Register()
    returnInstructionIndices().asReversed().forEach { retIdx ->
        check(implementation!!.instructions.getOrNull(retIdx - 1).isManagedInvoke(abi, rx)) { "Malformed cleanup ${abi.reference} before normalization" }
        implementation!!.removeInstruction(retIdx - 1)
    }
}

private fun MutableMethod.removeEntryCalls(expected: List<RuntimeAbi>) {
    val rx = p0Register()
    expected.forEach { abi ->
        check(implementation!!.instructions.firstOrNull().isManagedInvoke(abi, rx)) { "Malformed entry cleanup ${abi.reference} before normalization" }
        implementation!!.removeInstruction(0)
    }
}

private fun Instruction?.isManagedInvoke(abi: RuntimeAbi, rx: Int): Boolean {
    val inv = this as? FiveRegisterInstruction ?: return false
    return opcode == (if (abi.isStatic) Opcode.INVOKE_STATIC else Opcode.INVOKE_DIRECT) &&
        inv.registerCount == 1 && inv.registerC == rx && methodReference()?.matches(abi) == true
}

private fun MutableMethod.indexOfTargetCall(binding: GboardMethodTarget) = indexOfFirstMethodCall(binding.ownerDescriptor, binding.name, binding.returnType, binding.parameterTypes)
private fun MutableMethod.countCalls(abi: RuntimeAbi) = implementation?.instructions.orEmpty().count { it.methodReference()?.matches(abi) == true }
private fun MutableMethod.transformationCallIndices(): List<Pair<Int, RuntimeAbi>> = implementation?.instructions.orEmpty().mapIndexedNotNull { i, insn ->
    insn.methodReference()?.let { ref -> ALL_TRANSFORMATION_CALLS.firstOrNull(ref::matches)?.let { i to it } }
}
private fun MethodReference.matches(abi: RuntimeAbi) = definingClass == abi.owner && name == abi.name && parameterTypes == abi.parameters && returnType == abi.returnType

private const val ENGLISH_ANCHOR_FIELD_NAME = "jasondevEnglishAnchorKey"
private val SUPPORTED_VERSIONS = setOf("18.0.3", "18.5.4")
private val PUBLIC_FINAL = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
private val SOFT_KEY_VIEW_TYPE: String get() = GboardVersionBindings.softKeyViewType.descriptor
private data class HelperDescriptor(val name: String, val parameterTypes: List<String>, val returnType: String, val accessFlags: Int, val fingerprint: String)
private val ENGLISH_HELPER_METHODS by lazy {
    val privFinal = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
    setOf(
        HelperDescriptor("jasondevShouldSuppressEnglishRetarget", listOf(SOFT_KEY_VIEW_TYPE, "F", "F"), "Z", privFinal,
            if (GboardVersionBindings.targetVersion == "18.5.4") "9ef19d4d34512bd19e259d766bc6c82c358a55410564691f84a6602c37f4aecc" else "376f69ad84e0010204d729ce09f4092848775e875721797b3f6528723cc8b770"),
        HelperDescriptor("jasondevClearEnglishAnchor", emptyList(), "V", privFinal,
            if (GboardVersionBindings.targetVersion == "18.5.4") "72efbe3504490610a371883613263f90d684fe901ea27b9bcf6d3a3fa9691e45" else "4e12d6280912adf42d09797a759925f47bba89c612b5b3ae4d15b6b2895afd8d"),
    )
}
private val ENGLISH_HELPER_METHOD_NAMES by lazy { ENGLISH_HELPER_METHODS.mapTo(mutableSetOf()) { it.name } }
private val ENGLISH_OWNER_CALL by lazy { RuntimeAbi(GboardVersionBindings.pointerOwner.ownerDescriptor, "jasondevShouldSuppressEnglishRetarget", listOf(SOFT_KEY_VIEW_TYPE, "F", "F"), "Z", false) }
private val ENGLISH_CLEAR_CALL by lazy { RuntimeAbi(GboardVersionBindings.pointerOwner.ownerDescriptor, "jasondevClearEnglishAnchor", emptyList(), "V", false) }
private val LONG_PRESS_OWNER_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_ENSURE_LONG_PRESS_SCHEDULED)
private val TOP_ROW_OWNER_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_MAYBE_ARM_AND_RESOLVE_TOP_ROW_OWNER)
private val ZHUYIN_OWNER_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_MAYBE_CAPTURE_AND_SHOULD_SUPPRESS_RETARGET)
private val TOP_ROW_CLEAR_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_CLEAR_SWIPE_SESSION)
private val TOP_ROW_FINISH_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_FINISH_SWIPE_SESSION)
private val LONG_PRESS_CANCEL_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_CANCEL)
private val LONG_PRESS_FINISH_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_FINISH)
private val ZHUYIN_CLEAR_CALL = RuntimeAbiCatalog.abi(RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_CLEAR_POINTER_STATE)
private val ALL_TRANSFORMATION_CALLS by lazy {
    listOf(ENGLISH_OWNER_CALL, LONG_PRESS_OWNER_CALL, TOP_ROW_OWNER_CALL, ZHUYIN_OWNER_CALL,
        ENGLISH_CLEAR_CALL, TOP_ROW_CLEAR_CALL, TOP_ROW_FINISH_CALL, LONG_PRESS_CANCEL_CALL, LONG_PRESS_FINISH_CALL, ZHUYIN_CLEAR_CALL)
}
