package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.*
import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val TOP_ROW_HELPER_NAME = "jasondevDispatchWithTopRow"
private const val TOGGLE_HELPER_NAME = "jasondevDispatchOrToggle"
private const val LONG_PRESS_HELPER_NAME = "jasondevDispatchGlobeDrag"
private val GESTURE_HELPER_NAMES = setOf(LONG_PRESS_HELPER_NAME, TOP_ROW_HELPER_NAME, TOGGLE_HELPER_NAME)
private val GESTURE_HELPER_ACCESS_FLAGS = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
private val GESTURE_PUBLIC_FINAL = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value

internal enum class GboardGestureFamilyFeature { LONG_PRESS_QUICK_ACTIONS, TOP_ROW_SWIPE, ZHUYIN_TOGGLE }

private enum class GboardGestureFamilyStage(
    val feature: GboardGestureFamilyFeature, val order: Int, val call: RuntimeCallId, val operandSlots: IntArray,
) {
    LONG_PRESS_QUICK_ACTIONS(GboardGestureFamilyFeature.LONG_PRESS_QUICK_ACTIONS, 50, RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_HANDLE_GLOBE_GESTURE, intArrayOf(0, 1, 2, 3)),
    TOP_ROW_SWIPE(GboardGestureFamilyFeature.TOP_ROW_SWIPE, 100, RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_MAYBE_CONSUME_TOP_ROW_SWIPE, intArrayOf(-1, 0, 1, 3)),
    QUICK_JS_TOP_ROW_PRESS(GboardGestureFamilyFeature.TOP_ROW_SWIPE, 200, RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_MAYBE_CONSUME_QUICK_JS_TOP_ROW_PRESS, intArrayOf(-1, 0, 1, 2, 3)),
    ZHUYIN_TOGGLE(GboardGestureFamilyFeature.ZHUYIN_TOGGLE, 300, RuntimeCallId.ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_MAYBE_TOGGLE, intArrayOf(-1, 1, 3)),
}

internal fun interface GboardGestureFamilyTransformation { fun apply(ownerClass: MutableClass, selectedFeatures: Collection<GboardGestureFamilyFeature>) }

internal val gboardGestureFamilyTransformation = GboardGestureFamilyTransformation { ownerClass, features ->
    if (features.isEmpty()) return@GboardGestureFamilyTransformation
    val selected = features.toSet()
    check(selected.size == features.size) { "Duplicate Gesture-family feature intent" }
    GboardGestureFamilyTransformationPlan.preflight(ownerClass, selected).commit()
}

private val gboardGestureFamilyComposerPatch = bytecodePatch(description = "Compose selected Gboard gesture dispatch policies in one verified transformation.") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch); execute { }
    finalize { GboardGestureFamilyFeatureSelections.take(this).takeIf { it.isNotEmpty() }?.let { gboardGestureFamilyTransformation.apply(GboardVersionBindings.gestureDispatch.ownerClass(this), it) } }
}

internal fun gboardGestureFamilyFeaturePatch(description: String, feature: GboardGestureFamilyFeature) = bytecodePatch(description = description) {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardGestureFamilyComposerPatch); execute { GboardGestureFamilyFeatureSelections.add(this, feature) }
}

internal class GboardGestureFamilySelectionStore<K : Any> : ContextSetSelectionStore<K, GboardGestureFamilyFeature>()

private object GboardGestureFamilyFeatureSelections {
    private val store = GboardGestureFamilySelectionStore<BytecodePatchContext>()
    fun add(context: BytecodePatchContext, feature: GboardGestureFamilyFeature) = store.add(context, feature)
    fun take(context: BytecodePatchContext) = store.take(context)
}

private data class GestureRegisterLayout(val parameterWordOffsets: List<Int>, val rangeRegisterCount: Int) {
    val rangeEndParameterRegister: Int get() = rangeRegisterCount - 1
    val helperRegisterCount: Int get() = rangeRegisterCount + 1
    fun render(slots: IntArray) = slots.joinToString(", ") { if (it < 0) "p0" else "p${parameterWordOffsets[it]}" }

    companion object {
        fun from(binding: GboardMethodTarget): GestureRegisterLayout {
            var next = 1
            val offsets = binding.parameterTypes.map { type ->
                next.also { next += when (type) { "J", "D" -> 2; "V" -> error("Void is not a valid gesture parameter type"); else -> 1 } }
            }
            return GestureRegisterLayout(offsets, next)
        }
    }
}

private data class GboardGestureFamilyTransformationPlan(val ownerClass: MutableClass, val committedMethods: Set<MutableMethod>?) {
    fun commit() {
        val methods = committedMethods ?: return
        ownerClass.methods.clear(); ownerClass.methods.addAll(methods)
    }

    companion object {
        fun preflight(ownerClass: MutableClass, selected: Set<GboardGestureFamilyFeature>): GboardGestureFamilyTransformationPlan {
            val orders = GboardGestureFamilyStage.entries.map(GboardGestureFamilyStage::order)
            check(orders.size == orders.distinct().size) { "Duplicate Gesture-family stage order" }
            check(GboardGestureFamilyStage.entries.map(GboardGestureFamilyStage::feature).toSet() == GboardGestureFamilyFeature.entries.toSet()) { "Incomplete Gesture-family feature inventory" }
            check(GboardGestureFamilyStage.entries.any { it.feature in selected }) { "Selected Gesture-family feature has no canonical stage" }
            val binding = GboardVersionBindings.gestureDispatch
            val target = binding.resolveExact(ownerClass, "Gesture dispatch")
            check(binding.matches(target) && target.accessFlags == GESTURE_PUBLIC_FINAL && target.implementation != null) { "Unexpected gesture dispatch target shape: ${target.definingClass}->${target.name}" }
            val layout = GestureRegisterLayout.from(binding)
            check(target.implementation!!.registerCount == layout.rangeRegisterCount) { "Gesture dispatch register layout drift: expected ${layout.rangeRegisterCount}, found ${target.implementation!!.registerCount}" }
            ownerClass.verifyGestureBindingRelations()
            GboardGestureFamilyStage.entries.filter { it.feature in selected }.sortedBy(GboardGestureFamilyStage::order).forEach { stage ->
                val abi = RuntimeAbiCatalog.abi(stage.call)
                check(abi.parameters == List(stage.operandSlots.size) { "Ljava/lang/Object;" } && abi.returnType == "Z") { "Unexpected Gesture Runtime ABI for ${stage.call}: ${abi.reference}" }
                emitGestureRuntimeCall(stage.call, layout.render(stage.operandSlots))
            }
            if (ownerClass.hasAnyGestureFamilyState(target)) {
                ownerClass.verifyExactGestureFamilyState(selected, layout)
                return GboardGestureFamilyTransformationPlan(ownerClass, null)
            }
            target.requireSupportedGestureStock()
            val candidate = MutableClass(ownerClass).apply { applySelectedGestureFamily(selected, layout); verifyExactGestureFamilyState(selected, layout) }
            val committed = LinkedHashSet(ownerClass.methods).apply {
                remove(target); removeAll { it.name in GESTURE_HELPER_NAMES }
                add(MutableMethod(GboardVersionBindings.gestureDispatch.resolve(candidate)))
                candidate.methods.filter { it.name in GESTURE_HELPER_NAMES }.mapTo(this, ::MutableMethod)
            }
            return GboardGestureFamilyTransformationPlan(ownerClass, committed)
        }
    }
}

private fun MutableClass.verifyGestureBindingRelations() {
    val dispatch = GboardVersionBindings.gestureDispatch; val field = GboardVersionBindings.gestureStockDelegateField; val stock = GboardVersionBindings.gestureStockDispatch
    check(field.ownerDescriptor == dispatch.ownerDescriptor) { "Gesture stock field owner does not match gesture dispatch owner" }
    check(field.type == stock.ownerDescriptor) { "Gesture stock field type does not match stock dispatch owner" }
    check(stock.parameterTypes == dispatch.parameterTypes && stock.returnType == dispatch.returnType) { "Gesture stock dispatch prototype does not match gesture dispatch" }
    val exact = fields.filter(field::matches)
    check(exact.size == 1 && exact.single().accessFlags == GESTURE_PUBLIC_FINAL) { "Could not uniquely resolve exact instance field ${field.reference}" }
}

private fun MutableMethod.requireSupportedGestureStock() {
    check(GboardVersionBindings.targetVersion in setOf("18.0.3", "18.5.4")) { "Unsupported Gboard gesture stock contract for ${GboardVersionBindings.targetVersion}" }
    val impl = implementation ?: error("No instructions in formal 18.0.3 gesture dispatch target")
    val insns = impl.instructions; val layout = GestureRegisterLayout.from(GboardVersionBindings.gestureDispatch)
    val fRead = insns.getOrNull(0) as? TwoRegisterInstruction; val dRange = insns.getOrNull(1) as? RegisterRangeInstruction
    check(accessFlags == GESTURE_PUBLIC_FINAL && impl.registerCount == layout.rangeRegisterCount && insns.size == 3 &&
        insns[0].opcode == Opcode.IGET_OBJECT && fRead?.registerA == 0 && fRead.registerB == 0 &&
        insns[0].fieldReference()?.let(GboardVersionBindings.gestureStockDelegateField::matches) == true &&
        insns[1].opcode == Opcode.INVOKE_INTERFACE_RANGE && dRange?.startRegister == 0 && dRange.registerCount == layout.rangeRegisterCount &&
        insns[1].methodReference()?.let(GboardVersionBindings.gestureStockDispatch::matches) == true && insns[2].opcode == Opcode.RETURN_VOID) {
        "18.0.3 gesture stock forwarding boundary drift in $definingClass->$name"
    }
}

private fun MutableClass.hasAnyGestureFamilyState(target: MutableMethod) =
    methods.any { it.name in GESTURE_HELPER_NAMES } || target.implementation!!.instructions.any { it.gestureHelperCallName() != null } ||
        methods.any { m -> m.implementation?.instructions.orEmpty().any { it.gestureRuntimeCallNearMatch() != null || it.gestureHelperCallName() != null } }

private fun MutableClass.applySelectedGestureFamily(selected: Set<GboardGestureFamilyFeature>, layout: GestureRegisterLayout) {
    if (GboardGestureFamilyFeature.ZHUYIN_TOGGLE in selected) addGestureHelper(TOGGLE_HELPER_NAME, layout, renderToggleHelperBody(layout))
    if (GboardGestureFamilyFeature.TOP_ROW_SWIPE in selected) addGestureHelper(TOP_ROW_HELPER_NAME, layout, renderTopRowHelperBody(layout, GboardGestureFamilyFeature.ZHUYIN_TOGGLE in selected))
    if (GboardGestureFamilyFeature.LONG_PRESS_QUICK_ACTIONS in selected) addGestureHelper(LONG_PRESS_HELPER_NAME, layout, renderLongPressHelperBody(selected, layout))
    GboardVersionBindings.gestureDispatch.resolve(this).addInstructions(0, renderHelperCall(selected.entryHelperName(), layout))
}

private fun MutableClass.addGestureHelper(name: String, layout: GestureRegisterLayout, body: String) =
    addHelperMethodIfMissing(name, GboardVersionBindings.gestureDispatch.parameterTypes, GboardVersionBindings.gestureDispatch.returnType,
        GESTURE_HELPER_ACCESS_FLAGS, layout.helperRegisterCount, body)

private fun renderHelperCall(helperName: String, layout: GestureRegisterLayout) =
    "invoke-direct/range {p0 .. p${layout.rangeEndParameterRegister}}, ${GboardVersionBindings.gestureDispatch.referenceNamed(helperName)}\nreturn-void"

private fun renderStockGestureDispatch(layout: GestureRegisterLayout, includeReturn: Boolean = true) =
    "iget-object p0, p0, ${GboardVersionBindings.gestureStockDelegateField.reference}\ninvoke-interface/range {p0 .. p${layout.rangeEndParameterRegister}}, ${GboardVersionBindings.gestureStockDispatch.reference}" +
        if (includeReturn) "\nreturn-void" else ""

private fun renderLongPressHelperBody(selected: Set<GboardGestureFamilyFeature>, layout: GestureRegisterLayout): String {
    val stage = GboardGestureFamilyStage.LONG_PRESS_QUICK_ACTIONS
    val next = when {
        GboardGestureFamilyFeature.TOP_ROW_SWIPE in selected -> TOP_ROW_HELPER_NAME
        GboardGestureFamilyFeature.ZHUYIN_TOGGLE in selected -> TOGGLE_HELPER_NAME
        else -> null
    }
    return "${emitGestureRuntimeCall(stage.call, layout.render(stage.operandSlots))}\nmove-result v0\nif-nez v0, :cond_return\n${next?.let { renderHelperCall(it, layout) } ?: renderStockGestureDispatch(layout)}\n:cond_return\nreturn-void"
}

private fun renderTopRowHelperBody(layout: GestureRegisterLayout, includeToggle: Boolean): String {
    val (swipe, quickJs) = GboardGestureFamilyStage.entries.filter { it.feature == GboardGestureFamilyFeature.TOP_ROW_SWIPE }.sortedBy(GboardGestureFamilyStage::order)
    val label = if (includeToggle) ":cond_dispatch_or_toggle" else ":cond_dispatch_stock"
    val cont = if (includeToggle) renderHelperCall(TOGGLE_HELPER_NAME, layout) else renderStockGestureDispatch(layout)
    return "${emitGestureRuntimeCall(swipe.call, layout.render(swipe.operandSlots))}\nmove-result v0\nif-nez v0, :cond_return\n" +
        "${emitGestureRuntimeCall(quickJs.call, layout.render(quickJs.operandSlots))}\nmove-result v0\nif-eqz v0, $label\n:cond_return\nreturn-void\n$label\n$cont"
}

private fun renderToggleHelperBody(layout: GestureRegisterLayout): String {
    val toggle = GboardGestureFamilyStage.ZHUYIN_TOGGLE
    return "${emitGestureRuntimeCall(toggle.call, layout.render(toggle.operandSlots))}\nmove-result v0\nif-nez v0, :cond_return\n" +
        "${renderStockGestureDispatch(layout, includeReturn = false)}\n:cond_return\nreturn-void"
}

private fun Set<GboardGestureFamilyFeature>.entryHelperName() = when {
    GboardGestureFamilyFeature.LONG_PRESS_QUICK_ACTIONS in this -> LONG_PRESS_HELPER_NAME
    GboardGestureFamilyFeature.TOP_ROW_SWIPE in this -> TOP_ROW_HELPER_NAME
    else -> TOGGLE_HELPER_NAME
}

private fun MutableClass.verifyExactGestureFamilyState(selected: Set<GboardGestureFamilyFeature>, layout: GestureRegisterLayout) {
    val target = GboardVersionBindings.gestureDispatch.resolveExact(this, "Gesture dispatch")
    val expectedHelpers = buildSet {
        if (GboardGestureFamilyFeature.LONG_PRESS_QUICK_ACTIONS in selected) add(LONG_PRESS_HELPER_NAME)
        if (GboardGestureFamilyFeature.TOP_ROW_SWIPE in selected) add(TOP_ROW_HELPER_NAME)
        if (GboardGestureFamilyFeature.ZHUYIN_TOGGLE in selected) add(TOGGLE_HELPER_NAME)
    }
    val actualHelpers = methods.filter { it.name in GESTURE_HELPER_NAMES }
    check(actualHelpers.mapTo(linkedSetOf()) { it.name } == expectedHelpers) { "Gesture-family patched selection mismatch: expected $expectedHelpers, found ${actualHelpers.map { it.name }}" }
    check(actualHelpers.size == expectedHelpers.size) { "Duplicate Gesture-family helper" }
    actualHelpers.forEach { h ->
        check(h.parameterTypes == GboardVersionBindings.gestureDispatch.parameterTypes && h.returnType == GboardVersionBindings.gestureDispatch.returnType &&
            h.accessFlags == GESTURE_HELPER_ACCESS_FLAGS && h.implementation?.registerCount == layout.helperRegisterCount) { "Malformed Gesture-family helper ${h.name}" }
    }
    val insns = target.implementation!!.instructions
    check(insns.size >= 2) { "Gesture-family wrapper is incomplete" }
    val inv = insns[0]; val ref = inv.methodReference(); val rng = inv as? RegisterRangeInstruction
    check(inv.opcode == Opcode.INVOKE_DIRECT_RANGE && ref != null &&
        ref.definingClass == GboardVersionBindings.gestureDispatch.ownerDescriptor && ref.name == selected.entryHelperName() &&
        ref.parameterTypes == GboardVersionBindings.gestureDispatch.parameterTypes && ref.returnType == GboardVersionBindings.gestureDispatch.returnType &&
        rng?.startRegister == target.implementation!!.registerCount - layout.rangeRegisterCount && rng.registerCount == layout.rangeRegisterCount &&
        insns[1].opcode == Opcode.RETURN_VOID) { "Malformed Gesture-family wrapper range, target, or return" }
    methods.filter { it !== target && it.name !in GESTURE_HELPER_NAMES }.forEach { m ->
        check(m.implementation?.instructions.orEmpty().none { it.gestureRuntimeCallNearMatch() != null || it.gestureHelperCallName() != null }) { "Extraneous Gesture-family call outside managed target/helpers" }
    }
    val normalized = MutableClass(this).apply {
        methods.removeAll { it.name in GESTURE_HELPER_NAMES }
        GboardVersionBindings.gestureDispatch.resolve(this).apply { implementation!!.removeInstruction(1); implementation!!.removeInstruction(0); requireSupportedGestureStock() }
    }
    check(normalized.methods.all { m -> m.implementation?.instructions.orEmpty().none { it.gestureRuntimeCallNearMatch() != null || it.gestureHelperCallName() != null } }) { "Extraneous Gesture-family state after normalization" }
    val expected = MutableClass(normalized).apply { applySelectedGestureFamily(selected, layout) }
    check(target.gboardStructuralFingerprint() == GboardVersionBindings.gestureDispatch.resolve(expected).gboardStructuralFingerprint()) { "Malformed Gesture-family target wrapper" }
    check(actualHelpers.associate { it.name to it.gboardStructuralFingerprint() } ==
        expected.methods.filter { it.name in GESTURE_HELPER_NAMES }.associate { it.name to it.gboardStructuralFingerprint() }) { "Malformed Gesture-family helper order, registers, or calls" }
}

private fun Instruction.gestureRuntimeCallNearMatch() = methodReference()?.let { ref ->
    ALL_GESTURE_RUNTIME_CALLS.firstOrNull { RuntimeAbiCatalog.abi(it).let { a -> ref.definingClass == a.owner && ref.name == a.name } }
}

private fun Instruction.gestureHelperCallName() = methodReference()?.let { ref ->
    ref.name.takeIf { ref.definingClass == GboardVersionBindings.gestureDispatch.ownerDescriptor && it in GESTURE_HELPER_NAMES }
}

private fun emitGestureRuntimeCall(call: RuntimeCallId, registers: String): String {
    check(call in ALL_GESTURE_RUNTIME_CALLS) { "Runtime call $call does not belong to the Gesture family target" }
    return RuntimeCallEmitter.invoke(call, registers)
}

private val ALL_GESTURE_RUNTIME_CALLS = GboardGestureFamilyStage.entries.mapTo(linkedSetOf(), GboardGestureFamilyStage::call)
