package dev.jason.gboardpatches.patches.gboard.features.settingshomepage

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val SETTINGS_ACTIVITY_CLASS = "Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;"
private val SETTINGS_HOMEPAGE_RUNTIME_CALL = RuntimeCallId.SETTINGS_HOMEPAGE_RUNTIME_APPLY_SETTINGS_HOMEPAGE_POLICY
private val SETTINGS_HOMEPAGE_RUNTIME_ABI = RuntimeAbiCatalog.abi(SETTINGS_HOMEPAGE_RUNTIME_CALL)
private val SETTINGS_HOMEPAGE_RUNTIME_CLASS = SETTINGS_HOMEPAGE_RUNTIME_ABI.owner
private val SETTINGS_HOMEPAGE_RUNTIME_DESCRIPTOR = SETTINGS_HOMEPAGE_RUNTIME_ABI.reference
private const val TARGET_METHOD_NAME = "onCreate"
private val TARGET_PARAMETER_TYPES = listOf("Landroid/os/Bundle;")
private const val TARGET_RETURN_TYPE = "V"
private const val TARGET_DESCRIPTOR = "$SETTINGS_ACTIVITY_CLASS->onCreate(Landroid/os/Bundle;)V"
private const val STOCK_REGISTER_COUNT = 7
private const val STOCK_RECEIVER_REGISTER = 5
private val TARGET_ACCESS_FLAGS = AccessFlags.PROTECTED.value or AccessFlags.FINAL.value

internal val gboardSettingsHomepageBytecodePatch = bytecodePatch(description = "允許覆蓋 Gboard 設定頁新舊版樣式選擇") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { selectSettingsActivityOnCreate(mutableClass(SETTINGS_ACTIVITY_CLASS).methods.toList()).applySettingsHomepageOverride() }
}

internal fun selectSettingsActivityOnCreate(methods: List<MutableMethod>): MutableMethod = methods.filter {
    it.definingClass == SETTINGS_ACTIVITY_CLASS && it.name == TARGET_METHOD_NAME && it.parameterTypes == TARGET_PARAMETER_TYPES && it.returnType == TARGET_RETURN_TYPE && it.accessFlags == TARGET_ACCESS_FLAGS
}.also { check(it.size == 1) { "Expected exactly one protected final instance void $TARGET_DESCRIPTOR target" } }.single()

internal fun MutableMethod.applySettingsHomepageOverride(): MutableMethod {
    requireExactTarget()
    return applyVerified(VerifiedTransformationPlan(TARGET_DESCRIPTOR, MutableMethod::classifySettingsHomepageOverride) { method ->
        method.addInstructions(0, RuntimeCallEmitter.invoke(SETTINGS_HOMEPAGE_RUNTIME_CALL, "p0")); method
    })
}

private fun MutableMethod.classifySettingsHomepageOverride(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions in $TARGET_DESCRIPTOR")
    val runtimeRefs = insns.filter { it.isMethodReferenceInClass(SETTINGS_HOMEPAGE_RUNTIME_CLASS) }
    return when {
        runtimeRefs.isEmpty() -> VerifiedTransformationState.STOCK.also { validateStockBody() }
        runtimeRefs.size == 1 && runtimeRefs.single().isMethodReference(SETTINGS_HOMEPAGE_RUNTIME_DESCRIPTOR) -> VerifiedTransformationState.PATCHED.also { validateCompletedPatch() }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.requireExactTarget() = check(
    definingClass == SETTINGS_ACTIVITY_CLASS && name == TARGET_METHOD_NAME && parameterTypes == TARGET_PARAMETER_TYPES && returnType == TARGET_RETURN_TYPE && accessFlags == TARGET_ACCESS_FLAGS,
) { "Refusing non-target Settings Homepage method $definingClass->$name(${parameterTypes.joinToString("")})$returnType" }

private fun MutableMethod.validateStockBody() {
    val impl = implementation ?: error("No instructions in $TARGET_DESCRIPTOR")
    check(impl.registerCount == STOCK_REGISTER_COUNT) { "Unexpected register count in $TARGET_DESCRIPTOR: ${impl.registerCount}" }
    check(impl.tryBlocks.isEmpty()) { "Unexpected try blocks in exact $TARGET_DESCRIPTOR" }
    check(impl.instructions.none { it.isMethodReferenceInClass(SETTINGS_HOMEPAGE_RUNTIME_CLASS) }) { "$TARGET_DESCRIPTOR contains an orphan Settings Homepage delegate" }
    validateControlFlow(impl.instructions)
}

private fun MutableMethod.validateCompletedPatch() {
    requireExactTarget()
    val impl = implementation ?: error("No instructions in $TARGET_DESCRIPTOR")
    check(impl.registerCount == STOCK_REGISTER_COUNT && impl.tryBlocks.isEmpty())
    val insns = impl.instructions
    check(insns.firstOrNull()?.isInvoke("INVOKE_STATIC", SETTINGS_HOMEPAGE_RUNTIME_DESCRIPTOR, STOCK_RECEIVER_REGISTER) == true) { "$TARGET_DESCRIPTOR entry delegate is missing, misplaced, or malformed" }
    check(insns.count { it.isMethodReference(SETTINGS_HOMEPAGE_RUNTIME_DESCRIPTOR) } == 1) { "$TARGET_DESCRIPTOR must contain exactly one Settings Homepage delegate" }
    check(insns.count { it.isMethodReferenceInClass(SETTINGS_HOMEPAGE_RUNTIME_CLASS) } == 1) { "$TARGET_DESCRIPTOR contains an orphan Settings Homepage runtime reference" }
    validateControlFlow(insns.drop(1))
}

private fun validateControlFlow(insns: List<Instruction>) {
    check(insns.firstOrNull()?.isMethodReference("$SETTINGS_ACTIVITY_CLASS->getIntent()Landroid/content/Intent;") == true) { "$TARGET_DESCRIPTOR must retain getIntent as its first stock instruction" }
    check(insns.count { it.isMethodReference("Lfce;->onCreate(Landroid/os/Bundle;)V") } == 1) { "$TARGET_DESCRIPTOR must retain its exact super onCreate call" }
    check(insns.indices.filter { insns[it].isOpcode("RETURN_VOID") } == listOf(insns.lastIndex)) { "$TARGET_DESCRIPTOR must retain its single final RETURN_VOID" }
}
