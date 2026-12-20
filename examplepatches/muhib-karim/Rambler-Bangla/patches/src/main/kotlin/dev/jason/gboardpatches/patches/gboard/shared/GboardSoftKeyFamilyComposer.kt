package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.*
import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.features.englishqwerty.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal enum class GboardSoftKeyFamilyFeature(
    val beforeOrder: Int?, val afterOrder: Int?,
    val beforeRuntimeCalls: List<RuntimeCallId> = emptyList(), val afterRuntimeCalls: List<RuntimeCallId> = emptyList(),
) {
    ZHUYIN_TOGGLE(100, 400, listOf(RuntimeCallId.ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_PATCH_INCOMING_SOFT_KEY_METADATA), listOf(RuntimeCallId.ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_AFTER_SOFT_KEY_BOUND)),
    TOP_ROW_SWIPE(200, 200, listOf(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_PATCH_INCOMING_SOFT_KEY_METADATA), listOf(RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_AFTER_SOFT_KEY_BOUND)),
    HIDE_LONG_PRESS_ACCENTS(250, null, listOf(RuntimeCallId.HIDE_LONG_PRESS_ACCENTS_RUNTIME_MAYBE_PATCH_METADATA)),
    LONG_PRESS_QUICK_ACTIONS(300, null, listOf(RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_PATCH_METADATA)),
    SPACEBAR_LOGO(400, 100, listOf(RuntimeCallId.SPACEBAR_LOGO_RUNTIME_BEFORE_SOFT_KEY_BOUND), listOf(RuntimeCallId.SPACEBAR_LOGO_RUNTIME_AFTER_SOFT_KEY_BOUND)),
    ENGLISH_QWERTY(500, null, listOf(
        RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_CACHE_PATCHED_METADATA, RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_GET_CACHED_PATCHED_METADATA,
        RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED, RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA,
    )),
    ZHUYIN_SLIDE(600, null, listOf(RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_PATCH_INCOMING_SOFT_KEY_METADATA)),
    CUSTOM_SYMBOLS(700, null, listOf(RuntimeCallId.ADD_SYMBOLS_SOFT_KEY_RUNTIME_PATCH_SOFT_KEY_METADATA)),
    ZHUYIN_BOTTOM_ROW(null, 300, afterRuntimeCalls = listOf(RuntimeCallId.ZHUYIN_BOTTOM_ROW_WEIGHT_RUNTIME_AFTER_SOFT_KEY_BOUND));

    val runtimeCalls: List<RuntimeCallId> get() = beforeRuntimeCalls + afterRuntimeCalls
}

internal fun interface GboardSoftKeyFamilyTransformation { fun apply(ownerClass: MutableClass, selectedFeatures: Collection<GboardSoftKeyFamilyFeature>) }

internal val gboardSoftKeyFamilyTransformation = GboardSoftKeyFamilyTransformation { ownerClass, features ->
    if (features.isEmpty()) return@GboardSoftKeyFamilyTransformation
    val selected = features.toSet()
    check(selected.size == features.size) { "Duplicate SoftKey-family feature intent" }
    GboardSoftKeyFamilyTransformationPlan.preflight(ownerClass, selected).commit()
}

private val gboardSoftKeyFamilyComposerPatch = bytecodePatch(description = "Compose selected Gboard SoftKey bind policies in one verified transformation.") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch); execute { }
    finalize { GboardSoftKeyFamilyFeatureSelections.take(this).takeIf { it.isNotEmpty() }?.let { gboardSoftKeyFamilyTransformation.apply(GboardVersionBindings.softKeyBind.ownerClass(this), it) } }
}

internal fun gboardSoftKeyFamilyFeaturePatch(description: String, feature: GboardSoftKeyFamilyFeature) = bytecodePatch(description = description) {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardSoftKeyFamilyComposerPatch); execute { GboardSoftKeyFamilyFeatureSelections.add(this, feature) }
}

internal class GboardSoftKeyFamilySelectionStore<K : Any> : ContextSetSelectionStore<K, GboardSoftKeyFamilyFeature>()

private object GboardSoftKeyFamilyFeatureSelections {
    private val store = GboardSoftKeyFamilySelectionStore<BytecodePatchContext>()
    fun add(context: BytecodePatchContext, feature: GboardSoftKeyFamilyFeature) = store.add(context, feature)
    fun take(context: BytecodePatchContext) = store.take(context)
}

private data class GboardSoftKeyFamilyTransformationPlan(val ownerClass: MutableClass, val committedMethods: Set<MutableMethod>?) {
    fun commit() {
        val methods = committedMethods ?: return
        ownerClass.methods.clear(); ownerClass.methods.addAll(methods)
    }

    companion object {
        fun preflight(ownerClass: MutableClass, selected: Set<GboardSoftKeyFamilyFeature>): GboardSoftKeyFamilyTransformationPlan {
            val target = GboardVersionBindings.softKeyBind.resolveExact(ownerClass, "SoftKey bind")
            check(target.parameterTypes == listOf(GboardVersionBindings.softKeyMetadataType.descriptor, "J") && target.returnType == "Z" && target.implementation != null) {
                "Unexpected SoftKey bind target shape: ${target.definingClass}->${target.name}"
            }
            selected.mapNotNull { it.beforeOrder }.also { check(it.size == it.distinct().size) { "Duplicate SoftKey before order" } }
            selected.mapNotNull { it.afterOrder }.also { check(it.size == it.distinct().size) { "Duplicate SoftKey after order" } }
            selected.filter { it != GboardSoftKeyFamilyFeature.ENGLISH_QWERTY }.forEach { f ->
                f.runtimeCalls.forEach { c ->
                    val abi = RuntimeAbiCatalog.abi(c)
                    check(abi.returnType in setOf("V", "Ljava/lang/Object;")) { "Unexpected SoftKey Runtime ABI for $c: ${abi.reference}" }
                }
            }
            if (target.implementation!!.instructions.any { it.softKeyFamilyCall() != null } || ownerClass.methods.any { it.name in GBOARD_ENGLISH_SOFT_KEY_HELPER_NAMES }) {
                ownerClass.verifyExactSoftKeyFamilyState(selected)
                return GboardSoftKeyFamilyTransformationPlan(ownerClass, null)
            }
            target.requireSupportedSoftKeyStock()
            val candidate = MutableClass(ownerClass)
            if (GboardSoftKeyFamilyFeature.ENGLISH_QWERTY in selected) candidate.installGboardEnglishQwertySoftKeyHelpers()
            val candidateTarget = GboardVersionBindings.softKeyBind.resolve(candidate).apply { applySelectedSoftKeyFamily(selected) }
            candidate.verifyExactSoftKeyFamilyState(selected)
            val committed = ownerClass.methods.toMutableSet().apply {
                remove(target); removeAll { it.name in GBOARD_ENGLISH_SOFT_KEY_HELPER_NAMES }
                add(MutableMethod(candidateTarget))
                candidate.methods.filter { it.name in GBOARD_ENGLISH_SOFT_KEY_HELPER_NAMES }.mapTo(this, ::MutableMethod)
            }
            return GboardSoftKeyFamilyTransformationPlan(ownerClass, committed)
        }
    }
}

private fun MutableMethod.requireSupportedSoftKeyStock() {
    check(GboardVersionBindings.targetVersion in setOf("18.0.3", "18.5.4")) { "Unsupported Gboard SoftKey stock contract for ${GboardVersionBindings.targetVersion}" }
    val impl = implementation ?: error("No instructions in formal 18.0.3 SoftKey bind target")
    val insns = impl.instructions
    check(accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.FINAL.value)) { "18.0.3 SoftKey bind access drift in $definingClass->$name" }
    if (GboardVersionBindings.targetVersion == "18.5.4") {
        check(impl.registerCount == 8 && returnInstructionIndices().size == 2 && impl.tryBlocks.isNotEmpty()) { "18.5.4 SoftKey bind register/return/exception boundary drift" }
    }
    val ownerDesc = GboardVersionBindings.softKeyBind.ownerDescriptor; val metaDesc = GboardVersionBindings.softKeyMetadataType.descriptor
    val traces = insns.count { (it as? ReferenceInstruction)?.reference?.toString()?.contains("SoftKeyView.setSoftKeyDef") == true }
    val tokenWrites = insns.count { it.opcode == Opcode.IPUT_WIDE && it.fieldReference()?.let { f -> f.definingClass == ownerDesc && f.name == "f" && f.type == "J" } == true }
    val metaReads = insns.count { it.opcode == Opcode.IGET_OBJECT && it.fieldReference()?.let { f -> f.definingClass == ownerDesc && f.name == "e" && f.type == metaDesc } == true }
    check(traces == 1 && tokenWrites == 1 && metaReads >= 1 && returnInstructionIndices().isNotEmpty()) {
        "18.0.3 SoftKey bind semantic shape drift in $definingClass->$name: trace=$traces tokenWrites=$tokenWrites metadataReads=$metaReads"
    }
}

internal fun MutableMethod.applySelectedSoftKeyFamily(selected: Set<GboardSoftKeyFamilyFeature>) {
    val before = selected.filter { it.beforeOrder != null }.sortedBy { it.beforeOrder }.joinToString("\n", transform = GboardSoftKeyFamilyFeature::beforeDelegate)
    val after = selected.filter { it.afterOrder != null }.sortedBy { it.afterOrder }.joinToString("\n", transform = GboardSoftKeyFamilyFeature::afterDelegate)
    if (before.isNotEmpty()) addInstructions(0, before)
    if (after.isNotEmpty()) {
        val returns = returnInstructionIndices()
        check(returns.isNotEmpty()) { "SoftKey after chain requires at least one normal return" }
        returns.asReversed().forEach { addInstructions(it, after) }
    }
}

internal fun GboardSoftKeyFamilyFeature.beforeDelegate(): String = when (this) {
    GboardSoftKeyFamilyFeature.ZHUYIN_TOGGLE, GboardSoftKeyFamilyFeature.TOP_ROW_SWIPE,
    GboardSoftKeyFamilyFeature.HIDE_LONG_PRESS_ACCENTS, GboardSoftKeyFamilyFeature.ZHUYIN_SLIDE,
    GboardSoftKeyFamilyFeature.CUSTOM_SYMBOLS -> metadataTransformDelegate(beforeRuntimeCalls.single(), "p0, p1")
    GboardSoftKeyFamilyFeature.LONG_PRESS_QUICK_ACTIONS -> metadataTransformDelegate(beforeRuntimeCalls.single(), "p1, p0")
    GboardSoftKeyFamilyFeature.SPACEBAR_LOGO -> emitSoftKeyRuntimeCall(beforeRuntimeCalls.single(), "p0, p1")
    GboardSoftKeyFamilyFeature.ENGLISH_QWERTY ->
        "invoke-direct {p0, p1}, ${GboardVersionBindings.softKeyBind.ownerDescriptor}->jasondevPatchIncomingMetadata(${GboardVersionBindings.softKeyMetadataType.descriptor})${GboardVersionBindings.softKeyMetadataType.descriptor}\nmove-result-object p1"
    GboardSoftKeyFamilyFeature.ZHUYIN_BOTTOM_ROW -> emitSoftKeyRuntimeCall(beforeRuntimeCalls.single(), "p0")
}

internal fun GboardSoftKeyFamilyFeature.afterDelegate(): String = when (this) {
    GboardSoftKeyFamilyFeature.SPACEBAR_LOGO -> emitSoftKeyRuntimeCall(afterRuntimeCalls.single(), "p0, p1")
    GboardSoftKeyFamilyFeature.TOP_ROW_SWIPE, GboardSoftKeyFamilyFeature.ZHUYIN_BOTTOM_ROW, GboardSoftKeyFamilyFeature.ZHUYIN_TOGGLE -> emitSoftKeyRuntimeCall(afterRuntimeCalls.single(), "p0")
    else -> error("$this has no after-stock contribution")
}

private fun metadataTransformDelegate(call: RuntimeCallId, registers: String) =
    "${emitSoftKeyRuntimeCall(call, registers)}\nmove-result-object p1\ncheck-cast p1, ${GboardVersionBindings.softKeyMetadataType.descriptor}"

private fun emitSoftKeyRuntimeCall(call: RuntimeCallId, registers: String): String {
    check(call in ALL_SOFT_KEY_RUNTIME_CALLS) { "Runtime call $call does not belong to the SoftKey family target" }
    return RuntimeCallEmitter.invoke(call, registers)
}

private fun MutableClass.verifyExactSoftKeyFamilyState(selected: Set<GboardSoftKeyFamilyFeature>) {
    val actualTarget = GboardVersionBindings.softKeyBind.resolve(this)
    val expectedEnglish = GboardSoftKeyFamilyFeature.ENGLISH_QWERTY in selected
    val actualHelpers = methods.filter { it.name in GBOARD_ENGLISH_SOFT_KEY_HELPER_NAMES }
    check(actualHelpers.size == if (expectedEnglish) GBOARD_ENGLISH_SOFT_KEY_HELPER_NAMES.size else 0) { "Malformed or unselected English SoftKey helpers" }
    val normalized = MutableClass(this).apply { methods.removeAll { it.name in GBOARD_ENGLISH_SOFT_KEY_HELPER_NAMES } }
    GboardVersionBindings.softKeyBind.resolve(normalized).apply {
        val beforeCount = selected.sumOf {
            when {
                it.beforeOrder == null -> 0
                it == GboardSoftKeyFamilyFeature.ENGLISH_QWERTY -> 2
                it == GboardSoftKeyFamilyFeature.SPACEBAR_LOGO || it == GboardSoftKeyFamilyFeature.ZHUYIN_BOTTOM_ROW -> 1
                else -> 3
            }
        }
        val afterCount = selected.count { it.afterOrder != null }
        if (afterCount > 0) returnInstructionIndices().asReversed().forEach { retIdx ->
            check(retIdx >= afterCount) { "Incomplete SoftKey after chain" }
            repeat(afterCount) { implementation!!.removeInstruction(retIdx - afterCount) }
        }
        check(implementation!!.instructions.size >= beforeCount) { "Incomplete SoftKey before chain" }
        repeat(beforeCount) { implementation!!.removeInstruction(0) }
        check(implementation!!.instructions.none { it.softKeyFamilyCall() != null }) { "Extraneous SoftKey-family call outside selected slots" }
        requireSupportedSoftKeyStock()
    }
    val expected = MutableClass(normalized).apply { if (expectedEnglish) installGboardEnglishQwertySoftKeyHelpers() }
    val expectedTarget = GboardVersionBindings.softKeyBind.resolve(expected).apply { applySelectedSoftKeyFamily(selected) }
    check(actualTarget.gboardStructuralFingerprint() == expectedTarget.gboardStructuralFingerprint()) { "Malformed SoftKey-family target transformation" }
    check(actualHelpers.associate { it.name to it.gboardStructuralFingerprint() } ==
        expected.methods.filter { it.name in GBOARD_ENGLISH_SOFT_KEY_HELPER_NAMES }.associate { it.name to it.gboardStructuralFingerprint() }) { "Malformed English SoftKey helper implementation" }
}

private fun Instruction.softKeyFamilyCall(): String? {
    val ref = methodReference() ?: return null
    if (ref.definingClass == GboardVersionBindings.softKeyBind.ownerDescriptor && ref.name == "jasondevPatchIncomingMetadata") return "ENGLISH_QWERTY"
    return ALL_SOFT_KEY_RUNTIME_CALLS.firstOrNull { RuntimeAbiCatalog.abi(it).let { a -> ref.definingClass == a.owner && ref.name == a.name && ref.parameterTypes == a.parameters && ref.returnType == a.returnType } }?.name
}

private val ALL_SOFT_KEY_RUNTIME_CALLS = GboardSoftKeyFamilyFeature.entries.flatMapTo(linkedSetOf()) { it.runtimeCalls }
