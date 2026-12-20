package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val FAST_ACCESS_EXTENSION_CLASS = "Ljkw;"
private const val ACTIVATION_METHOD_NAME = "ai"
private val ACTIVATION_PARAMETER_TYPES = listOf("Lpev;", "Lqch;", "Landroid/view/inputmethod/EditorInfo;")
private const val ACTIVATION_METHOD_DESCRIPTOR = "$FAST_ACCESS_EXTENSION_CLASS->$ACTIVATION_METHOD_NAME(Lpev;Lqch;Landroid/view/inputmethod/EditorInfo;)Z"
private const val WHITELIST_CHECK_DESCRIPTOR = "Lobk;->w(Lrbd;Landroid/view/inputmethod/EditorInfo;)Z"
private const val CONTEXT_PROVIDER_DESCRIPTOR = "Lhcp;->A()Landroid/content/Context;"
private const val ACTIVATION_PARAMETER_WORDS = 4
private const val MAX_ACTIVATION_REGISTER_COUNT = 16
private val ALL_APPS_RUNTIME_CALL = RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_WHITELIST_OR_ALL_APPS
private val ALL_APPS_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(ALL_APPS_RUNTIME_CALL).reference

internal val gboardEmojiFastAccessRowAllAppsBytecodePatch = bytecodePatch(description = "讓快速表情列在 Gboard 白名單以外的 App 也能啟用。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        mutableClass(FAST_ACCESS_EXTENSION_CLASS).methods.single {
            it.definingClass == FAST_ACCESS_EXTENSION_CLASS && it.name == ACTIVATION_METHOD_NAME && it.parameterTypes.map { p -> p.toString() } == ACTIVATION_PARAMETER_TYPES && it.returnType == "Z"
        }.applyAllAppsActivation()
    }
}

internal fun MutableMethod.applyAllAppsActivation(): MutableMethod {
    requireExactActivationTarget()
    return applyVerified(VerifiedTransformationPlan(ACTIVATION_METHOD_DESCRIPTOR, MutableMethod::classifyAllAppsActivation) { method ->
        method.addInstructions(method.whitelistVerdictIndex() + 1, "invoke-virtual {p0}, $CONTEXT_PROVIDER_DESCRIPTOR\nmove-result-object v0\n${RuntimeCallEmitter.invoke(ALL_APPS_RUNTIME_CALL, "p1, v0")}\nmove-result p1")
        method
    })
}

private fun MutableMethod.classifyAllAppsActivation(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    return when (insns.count { it.isMethodReference(ALL_APPS_RUNTIME_DESCRIPTOR) }) {
        0 -> VerifiedTransformationState.STOCK.also { validateStockActivation(insns) }
        1 -> VerifiedTransformationState.PATCHED.also { validateCompletedActivation(insns) }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.requireExactActivationTarget() = check(
    definingClass == FAST_ACCESS_EXTENSION_CLASS && name == ACTIVATION_METHOD_NAME && parameterTypes.map { it.toString() } == ACTIVATION_PARAMETER_TYPES && returnType == "Z",
) { "Refusing non-target fast-access activation method $definingClass->$name" }

private fun MutableMethod.validateCommonShape() {
    val impl = implementation ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    check(impl.tryBlocks.isEmpty()) { "Unexpected try blocks in exact $ACTIVATION_METHOD_DESCRIPTOR" }
    check(impl.registerCount in (ACTIVATION_PARAMETER_WORDS + 1)..MAX_ACTIVATION_REGISTER_COUNT) { "Unexpected register count in $ACTIVATION_METHOD_DESCRIPTOR: ${impl.registerCount}" }
}

private fun MutableMethod.validateStockActivation(insns: List<Instruction>) {
    validateCommonShape()
    check(insns.count { it.isMethodReference(WHITELIST_CHECK_DESCRIPTOR) } == 1) { "$ACTIVATION_METHOD_DESCRIPTOR must call the app whitelist check exactly once" }
    val verdictIndex = whitelistVerdictIndex()
    check(insns[verdictIndex].isOpcode("MOVE_RESULT")) { "$ACTIVATION_METHOD_DESCRIPTOR whitelist verdict is not stored by move-result" }
    check((insns[verdictIndex] as OneRegisterInstruction).registerA == verdictRegister()) { "$ACTIVATION_METHOD_DESCRIPTOR whitelist verdict is not stored in the expected register" }
}

private fun MutableMethod.validateCompletedActivation(insns: List<Instruction>) {
    requireExactActivationTarget(); validateCommonShape()
    val verdictIndex = whitelistVerdictIndex()
    check(verdictIndex + 4 < insns.size) { "$ACTIVATION_METHOD_DESCRIPTOR patched activation sequence is truncated" }
    val verdictReg = verdictRegister()
    val receiverReg = (implementation ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")).registerCount - ACTIVATION_PARAMETER_WORDS
    check(insns[verdictIndex].isOpcode("MOVE_RESULT") && (insns[verdictIndex] as? OneRegisterInstruction)?.registerA == verdictReg) { "$ACTIVATION_METHOD_DESCRIPTOR lost the stock whitelist verdict store" }
    check(insns[verdictIndex + 1].isInvoke("INVOKE_VIRTUAL", CONTEXT_PROVIDER_DESCRIPTOR, receiverReg)) { "$ACTIVATION_METHOD_DESCRIPTOR patched context lookup is missing or malformed" }
    check(insns[verdictIndex + 2].isOpcode("MOVE_RESULT_OBJECT") && (insns[verdictIndex + 2] as? OneRegisterInstruction)?.registerA == 0) { "$ACTIVATION_METHOD_DESCRIPTOR patched context result is missing or malformed" }
    check(insns[verdictIndex + 3].isInvoke("INVOKE_STATIC", ALL_APPS_RUNTIME_DESCRIPTOR, verdictReg, 0)) { "$ACTIVATION_METHOD_DESCRIPTOR patched runtime delegate is missing or malformed" }
    check(insns[verdictIndex + 4].isOpcode("MOVE_RESULT") && (insns[verdictIndex + 4] as? OneRegisterInstruction)?.registerA == verdictReg) { "$ACTIVATION_METHOD_DESCRIPTOR patched verdict store is missing or malformed" }
    check(insns.count { it.isMethodReference(WHITELIST_CHECK_DESCRIPTOR) } == 1) { "$ACTIVATION_METHOD_DESCRIPTOR must keep the stock app whitelist check" }
}

private fun MutableMethod.whitelistVerdictIndex(): Int {
    val insns = implementation?.instructions ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    val invokeIndices = insns.indices.filter { insns[it].isMethodReference(WHITELIST_CHECK_DESCRIPTOR) }
    check(invokeIndices.size == 1) { "$ACTIVATION_METHOD_DESCRIPTOR must call the app whitelist check exactly once" }
    val invokeIndex = invokeIndices.single()
    check(invokeIndex + 1 < insns.size) { "$ACTIVATION_METHOD_DESCRIPTOR whitelist call has no verdict instruction" }
    return invokeIndex + 1
}

private fun MutableMethod.verdictRegister() = (implementation ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")).registerCount - ACTIVATION_PARAMETER_WORDS + 1
