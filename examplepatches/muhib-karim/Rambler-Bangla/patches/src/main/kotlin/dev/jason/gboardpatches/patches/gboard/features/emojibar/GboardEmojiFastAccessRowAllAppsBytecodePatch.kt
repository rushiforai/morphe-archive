package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isInvoke
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val FAST_ACCESS_EXTENSION_CLASS = "Ljkw;"
private const val ACTIVATION_METHOD_NAME = "ai"
private val ACTIVATION_PARAMETER_TYPES = listOf(
    "Lpev;",
    "Lqch;",
    "Landroid/view/inputmethod/EditorInfo;",
)
private const val ACTIVATION_METHOD_DESCRIPTOR =
    "$FAST_ACCESS_EXTENSION_CLASS->$ACTIVATION_METHOD_NAME" +
        "(Lpev;Lqch;Landroid/view/inputmethod/EditorInfo;)Z"
private const val WHITELIST_CHECK_DESCRIPTOR =
    "Lobk;->w(Lrbd;Landroid/view/inputmethod/EditorInfo;)Z"
private const val CONTEXT_PROVIDER_DESCRIPTOR = "Lhcp;->A()Landroid/content/Context;"
private const val ACTIVATION_PARAMETER_WORDS = 4
private const val MAX_ACTIVATION_REGISTER_COUNT = 16
private const val WHITELIST_VERDICT_PARAMETER_INDEX = 1

private val ALL_APPS_RUNTIME_CALL =
    RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_WHITELIST_OR_ALL_APPS
private val ALL_APPS_RUNTIME_DESCRIPTOR =
    RuntimeAbiCatalog.abi(ALL_APPS_RUNTIME_CALL).reference

internal val gboardEmojiFastAccessRowAllAppsBytecodePatch = bytecodePatch(
    description = "讓快速表情列在 Gboard 白名單以外的 App 也能啟用。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        mutableClass(FAST_ACCESS_EXTENSION_CLASS).methods
            .single { method ->
                method.definingClass == FAST_ACCESS_EXTENSION_CLASS &&
                    method.name == ACTIVATION_METHOD_NAME &&
                    method.parameterTypes.map { it.toString() } == ACTIVATION_PARAMETER_TYPES &&
                    method.returnType == "Z"
            }
            .applyAllAppsActivation()
    }
}

internal fun MutableMethod.applyAllAppsActivation(): MutableMethod {
    requireExactActivationTarget()
    return applyVerified(
        VerifiedTransformationPlan(
            targetName = ACTIVATION_METHOD_DESCRIPTOR,
            classify = MutableMethod::classifyAllAppsActivation,
            mutate = { method ->
                val verdictIndex = method.whitelistVerdictIndex()
                method.addInstructions(
                    verdictIndex + 1,
                    buildString {
                        append("invoke-virtual {p0}, ").append(CONTEXT_PROVIDER_DESCRIPTOR).append('\n')
                        append("move-result-object v0").append('\n')
                        append(RuntimeCallEmitter.invoke(ALL_APPS_RUNTIME_CALL, "p1, v0")).append('\n')
                        append("move-result p1")
                    },
                )
                method
            },
        ),
    )
}

private fun MutableMethod.classifyAllAppsActivation(): VerifiedTransformationState {
    val instructions = implementation?.instructions
        ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    return when (instructions.count { it.isMethodReference(ALL_APPS_RUNTIME_DESCRIPTOR) }) {
        0 -> {
            validateStockActivation(instructions)
            VerifiedTransformationState.STOCK
        }
        1 -> {
            validateCompletedActivation(instructions)
            VerifiedTransformationState.PATCHED
        }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.requireExactActivationTarget() {
    check(
        definingClass == FAST_ACCESS_EXTENSION_CLASS &&
            name == ACTIVATION_METHOD_NAME &&
            parameterTypes.map { it.toString() } == ACTIVATION_PARAMETER_TYPES &&
            returnType == "Z",
    ) {
        "Refusing non-target fast-access activation method " + definingClass + "->" + name
    }
}

private fun MutableMethod.validateStockActivation(instructions: List<Instruction>) {
    val implementation = implementation
        ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    check(implementation.tryBlocks.isEmpty()) {
        "Unexpected try blocks in exact $ACTIVATION_METHOD_DESCRIPTOR"
    }
    check(
        implementation.registerCount in
            (ACTIVATION_PARAMETER_WORDS + 1)..MAX_ACTIVATION_REGISTER_COUNT,
    ) {
        "Unexpected register count in $ACTIVATION_METHOD_DESCRIPTOR: " +
            implementation.registerCount
    }
    check(instructions.count { it.isMethodReference(WHITELIST_CHECK_DESCRIPTOR) } == 1) {
        "$ACTIVATION_METHOD_DESCRIPTOR must call the app whitelist check exactly once"
    }
    val verdictIndex = whitelistVerdictIndex()
    check(instructions[verdictIndex].isOpcode("MOVE_RESULT")) {
        "$ACTIVATION_METHOD_DESCRIPTOR whitelist verdict is not stored by move-result"
    }
    check(
        (instructions[verdictIndex] as OneRegisterInstruction).registerA ==
            verdictRegister(),
    ) {
        "$ACTIVATION_METHOD_DESCRIPTOR whitelist verdict is not stored in the expected register"
    }
}

private fun MutableMethod.validateCompletedActivation(instructions: List<Instruction>) {
    requireExactActivationTarget()
    val implementation = implementation
        ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    check(implementation.tryBlocks.isEmpty()) {
        "Unexpected try blocks in exact $ACTIVATION_METHOD_DESCRIPTOR"
    }
    check(
        implementation.registerCount in
            (ACTIVATION_PARAMETER_WORDS + 1)..MAX_ACTIVATION_REGISTER_COUNT,
    ) {
        "Unexpected register count in $ACTIVATION_METHOD_DESCRIPTOR: " +
            implementation.registerCount
    }
    val verdictIndex = whitelistVerdictIndex()
    check(verdictIndex + 4 < instructions.size) {
        "$ACTIVATION_METHOD_DESCRIPTOR patched activation sequence is truncated"
    }
    val verdictReg = verdictRegister()
    val receiverReg = receiverRegister()
    check(
        instructions[verdictIndex].isOpcode("MOVE_RESULT") &&
            (instructions[verdictIndex] as? OneRegisterInstruction)?.registerA == verdictReg,
    ) {
        "$ACTIVATION_METHOD_DESCRIPTOR lost the stock whitelist verdict store"
    }
    check(
        instructions[verdictIndex + 1].isInvoke(
            "INVOKE_VIRTUAL",
            CONTEXT_PROVIDER_DESCRIPTOR,
            receiverReg,
        ),
    ) {
        "$ACTIVATION_METHOD_DESCRIPTOR patched context lookup is missing or malformed"
    }
    check(
        instructions[verdictIndex + 2].isOpcode("MOVE_RESULT_OBJECT") &&
            (instructions[verdictIndex + 2] as? OneRegisterInstruction)?.registerA == 0,
    ) {
        "$ACTIVATION_METHOD_DESCRIPTOR patched context result is missing or malformed"
    }
    check(
        instructions[verdictIndex + 3].isInvoke(
            "INVOKE_STATIC",
            ALL_APPS_RUNTIME_DESCRIPTOR,
            verdictReg,
            0,
        ),
    ) {
        "$ACTIVATION_METHOD_DESCRIPTOR patched runtime delegate is missing or malformed"
    }
    check(
        instructions[verdictIndex + 4].isOpcode("MOVE_RESULT") &&
            (instructions[verdictIndex + 4] as? OneRegisterInstruction)?.registerA == verdictReg,
    ) {
        "$ACTIVATION_METHOD_DESCRIPTOR patched verdict store is missing or malformed"
    }
    check(instructions.count { it.isMethodReference(WHITELIST_CHECK_DESCRIPTOR) } == 1) {
        "$ACTIVATION_METHOD_DESCRIPTOR must keep the stock app whitelist check"
    }
}

private fun MutableMethod.whitelistVerdictIndex(): Int {
    val instructions = implementation?.instructions
        ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    val invokeIndices = instructions.indices.filter { index ->
        instructions[index].isMethodReference(WHITELIST_CHECK_DESCRIPTOR)
    }
    check(invokeIndices.size == 1) {
        "$ACTIVATION_METHOD_DESCRIPTOR must call the app whitelist check exactly once"
    }
    val invokeIndex = invokeIndices.single()
    check(invokeIndex + 1 < instructions.size) {
        "$ACTIVATION_METHOD_DESCRIPTOR whitelist call has no verdict instruction"
    }
    return invokeIndex + 1
}

private fun MutableMethod.receiverRegister(): Int {
    val implementation = implementation
        ?: error("No instructions available in $ACTIVATION_METHOD_DESCRIPTOR")
    return implementation.registerCount - ACTIVATION_PARAMETER_WORDS
}

private fun MutableMethod.verdictRegister(): Int =
    receiverRegister() + WHITELIST_VERDICT_PARAMETER_INDEX
