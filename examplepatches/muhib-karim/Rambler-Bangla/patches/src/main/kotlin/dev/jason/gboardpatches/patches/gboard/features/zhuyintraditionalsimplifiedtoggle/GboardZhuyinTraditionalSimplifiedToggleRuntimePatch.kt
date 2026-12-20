package dev.jason.gboardpatches.patches.gboard.features.zhuyintraditionalsimplifiedtoggle

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.*
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private val POPUP_RUNTIME_CALL = RuntimeCallId.ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_PATCH_POPUP_ACTION
private val POPUP_RUNTIME_ABI = RuntimeAbiCatalog.abi(POPUP_RUNTIME_CALL)
private val POPUP_RUNTIME_REFERENCE = POPUP_RUNTIME_ABI.reference
private const val GBOARD_18_5_3_POPUP_STOCK_FINGERPRINT = "91b00b861c281f7477cf45c6eec4853968bb4d0ceea598e76da5bc4a21c7c617"
private val POPUP_TARGET_ACCESS_FLAGS = AccessFlags.PUBLIC.value
private const val POPUP_VIEW_PARAMETER_INDEX = 1
private const val POPUP_ACTION_PARAMETER_INDEX = 4

internal val gboardZhuyinTraditionalSimplifiedTogglePopupPatch = bytecodePatch(description = "修改 18.5.4 注音繁簡切換 popup action。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { GboardVersionBindings.zhuyinTogglePopupAction.ownerClass(this).applyZhuyinTogglePopupActionPatch() }
}

internal fun MutableClass.applyZhuyinTogglePopupActionPatch() {
    val target = resolvePopupTargetReadOnly()
    check(target.accessFlags == POPUP_TARGET_ACCESS_FLAGS && target.implementation != null) { "Unexpected popup target access or implementation: ${GboardVersionBindings.zhuyinTogglePopupAction.reference}" }
    if (target.implementation!!.instructions.any { it.isPopupRuntimeNearMatch() }) { target.verifyExactPatchedPopupState(); return }
    target.requireExact1853PopupStockFingerprint()
    val ownerClass = this
    val candidate = MutableClass(ownerClass)
    val candidateTarget = GboardVersionBindings.zhuyinTogglePopupAction.resolve(candidate)
    candidateTarget.addInstructions(0, ZHUYIN_TOGGLE_POPUP_DELEGATE); candidateTarget.verifyExactPatchedPopupState()
    check(methods.remove(target)) { "Could not stage Zhuyin toggle popup target replacement" }
    methods.add(MutableMethod(candidateTarget))
}

private fun MutableClass.resolvePopupTargetReadOnly(): MutableMethod {
    val binding = GboardVersionBindings.zhuyinTogglePopupAction
    val exact = methods.filter(binding::matches)
    check(exact.size <= 1) { "Ambiguous popup target: ${binding.reference}" }
    exact.singleOrNull()?.let { return it }
    val near = methods.filter { it.definingClass == binding.ownerDescriptor && it.name == binding.name }
    check(near.isEmpty()) { "Popup target prototype drift: expected ${binding.reference}, found ${near.joinToString { "(${it.parameterTypes.joinToString("")})${it.returnType}" }}" }
    error("Could not find ${binding.reference}")
}

private fun MutableMethod.requireExact1853PopupStockFingerprint() {
    val actual = gboardStructuralFingerprint()
    check(actual == GBOARD_18_5_3_POPUP_STOCK_FINGERPRINT) { "18.5.4 popup stock body drift in $definingClass->$name: $actual" }
}

private fun MutableMethod.verifyExactPatchedPopupState() {
    val impl = implementation ?: error("Popup target has no implementation")
    val layout = POPUP_REGISTER_LAYOUT
    val paramBase = impl.registerCount - layout.parameterWordCount
    check(paramBase >= 0) { "Popup target register layout is smaller than its prototype" }
    val viewReg = paramBase + layout.parameterRegister(POPUP_VIEW_PARAMETER_INDEX)
    val actionReg = paramBase + layout.parameterRegister(POPUP_ACTION_PARAMETER_INDEX)
    val insns = impl.instructions
    check(insns.indices.filter { insns[it].isMethodReference(POPUP_RUNTIME_REFERENCE) } == listOf(0)) { "Popup runtime delegate must appear exactly once at method entry" }
    check(insns[0].isInvoke("INVOKE_STATIC", POPUP_RUNTIME_REFERENCE, viewReg, actionReg) &&
        insns.getOrNull(1)?.isRegisterOperation("MOVE_RESULT_OBJECT", actionReg) == true &&
        insns.getOrNull(2)?.isRegisterOperation("CHECK_CAST", actionReg) == true && insns[2].isReference(layout.actionType)) {
        "Popup runtime delegate is malformed"
    }
    val normalized = MutableMethod(this).apply { repeat(3) { implementation!!.removeInstruction(0) } }
    check(normalized.implementation!!.instructions.none { it.isPopupRuntimeNearMatch() }) { "Extraneous or near-miss popup runtime call after the managed delegate" }
    normalized.requireExact1853PopupStockFingerprint()
    val expected = MutableMethod(normalized).apply { addInstructions(0, ZHUYIN_TOGGLE_POPUP_DELEGATE) }
    check(gboardStructuralFingerprint() == expected.gboardStructuralFingerprint()) { "Malformed popup patched state" }
}

private fun Instruction.isPopupRuntimeNearMatch() =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let { it.definingClass == POPUP_RUNTIME_ABI.owner && it.name == POPUP_RUNTIME_ABI.name } == true

private data class PopupRegisterLayout(val parameterWordOffsets: List<Int>, val parameterWordCount: Int, val actionType: String) {
    fun parameterRegister(index: Int) = parameterWordOffsets[index]
    companion object {
        fun fromBinding(): PopupRegisterLayout {
            val parameters = GboardVersionBindings.zhuyinTogglePopupAction.parameterTypes
            var nextWord = 1
            val offsets = parameters.map { type -> nextWord.also { nextWord += if (type == "J" || type == "D") 2 else 1 } }
            return PopupRegisterLayout(offsets, nextWord, parameters[POPUP_ACTION_PARAMETER_INDEX])
        }
    }
}

private val POPUP_REGISTER_LAYOUT by lazy { PopupRegisterLayout.fromBinding() }
private val POPUP_VIEW_REG get() = POPUP_REGISTER_LAYOUT.parameterRegister(POPUP_VIEW_PARAMETER_INDEX)
private val POPUP_ACTION_REG get() = POPUP_REGISTER_LAYOUT.parameterRegister(POPUP_ACTION_PARAMETER_INDEX)
internal val ZHUYIN_TOGGLE_POPUP_DELEGATE by lazy {
    "${RuntimeCallEmitter.invoke(POPUP_RUNTIME_CALL, "p$POPUP_VIEW_REG, p$POPUP_ACTION_REG")}\nmove-result-object p$POPUP_ACTION_REG\ncheck-cast p$POPUP_ACTION_REG, ${POPUP_REGISTER_LAYOUT.actionType}"
}
