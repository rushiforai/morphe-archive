package dev.jason.gboardpatches.patches.gboard.features.latinglobe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val LATIN_IME_CLASS = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
private const val LATIN_RUNTIME_PARAMS_TYPE = "Lyrt;"
private val LATIN_GLOBE_RUNTIME_CALL = RuntimeCallId.LATIN_GLOBE_KEY_IGNORE_INTERVAL_RUNTIME_APPLY_OVERRIDE
private val LATIN_GLOBE_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(LATIN_GLOBE_RUNTIME_CALL).reference
private const val TARGET_METHOD_NAME = "N"
private const val TARGET_DESCRIPTOR = "$LATIN_IME_CLASS->N()$LATIN_RUNTIME_PARAMS_TYPE"
private const val STOCK_REGISTER_COUNT = 11
private const val STOCK_RETURN_REGISTER = 0
private const val TARGET_INTERVAL_FIELD = "Lyrt;->h:F"
private val TARGET_ACCESS_FLAGS = AccessFlags.PROTECTED.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value

internal val gboardLatinGlobeKeyIgnoreIntervalBytecodePatch = bytecodePatch(description = "允許覆寫英文地球鍵忽略時間。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { selectLatinGlobeFactory(mutableClass(LATIN_IME_CLASS).methods.toList()).applyLatinGlobeKeyIgnoreIntervalOverride() }
}

internal fun selectLatinGlobeFactory(methods: List<MutableMethod>): MutableMethod = methods.filter {
    it.definingClass == LATIN_IME_CLASS && it.name == TARGET_METHOD_NAME && it.returnType == LATIN_RUNTIME_PARAMS_TYPE && it.parameterTypes.isEmpty() && it.accessFlags == TARGET_ACCESS_FLAGS
}.also { check(it.size == 1) { "Expected exactly one protected static final $TARGET_DESCRIPTOR target" } }.single()

internal fun MutableMethod.applyLatinGlobeKeyIgnoreIntervalOverride(): MutableMethod {
    requireExactTarget()
    return applyVerified(VerifiedTransformationPlan(TARGET_DESCRIPTOR, MutableMethod::classifyLatinGlobeOverride) { method ->
        val insns = method.implementation?.instructions ?: error("No instructions available in $TARGET_DESCRIPTOR")
        method.addInstructions(singleReturnIndex(insns), "${RuntimeCallEmitter.invoke(LATIN_GLOBE_RUNTIME_CALL, "v$STOCK_RETURN_REGISTER")}\nmove-result-object v$STOCK_RETURN_REGISTER\ncheck-cast v$STOCK_RETURN_REGISTER, $LATIN_RUNTIME_PARAMS_TYPE")
        method
    })
}

private fun MutableMethod.classifyLatinGlobeOverride(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions available in $TARGET_DESCRIPTOR")
    return when (insns.count { it.isMethodReference(LATIN_GLOBE_RUNTIME_DESCRIPTOR) }) {
        0 -> VerifiedTransformationState.STOCK.also { validateStockBody(insns) }
        1 -> VerifiedTransformationState.PATCHED.also { validateCompletedPatch() }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.requireExactTarget() = check(
    definingClass == LATIN_IME_CLASS && name == TARGET_METHOD_NAME && returnType == LATIN_RUNTIME_PARAMS_TYPE && parameterTypes.isEmpty() && accessFlags == TARGET_ACCESS_FLAGS,
) { "Refusing non-target Latin Globe method $definingClass->$name(${parameterTypes.joinToString("")})$returnType" }

private fun MutableMethod.validateStockBody(insns: List<Instruction>) {
    val impl = implementation ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(impl.registerCount == STOCK_REGISTER_COUNT) { "Unexpected register count in $TARGET_DESCRIPTOR: ${impl.registerCount}" }
    check(impl.tryBlocks.isEmpty()) { "Unexpected try blocks in exact $TARGET_DESCRIPTOR" }
    val ret = singleReturnIndex(insns)
    check(ret == insns.lastIndex) { "$TARGET_DESCRIPTOR must end at its single RETURN_OBJECT" }
    check((insns[ret] as OneRegisterInstruction).registerA == STOCK_RETURN_REGISTER) { "$TARGET_DESCRIPTOR must return exact v$STOCK_RETURN_REGISTER" }
    check(insns.none { it.isMethodReference(LATIN_GLOBE_RUNTIME_DESCRIPTOR) }) { "$TARGET_DESCRIPTOR contains an orphan Latin Globe delegate" }
    check(insns.count { it.isFieldReference(TARGET_INTERVAL_FIELD) } == 1) { "$TARGET_DESCRIPTOR must retain exactly one globe interval field write" }
}

private fun MutableMethod.validateCompletedPatch() {
    requireExactTarget()
    val impl = implementation ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(impl.registerCount == STOCK_REGISTER_COUNT && impl.tryBlocks.isEmpty())
    val insns = impl.instructions; val ret = singleReturnIndex(insns)
    check(ret == insns.lastIndex && (insns[ret] as OneRegisterInstruction).registerA == STOCK_RETURN_REGISTER)
    check(ret >= 3 && insns[ret - 3].isInvoke("INVOKE_STATIC", LATIN_GLOBE_RUNTIME_DESCRIPTOR, STOCK_RETURN_REGISTER) &&
        insns[ret - 2].isRegisterOperation("MOVE_RESULT_OBJECT", STOCK_RETURN_REGISTER) &&
        insns[ret - 1].isRegisterOperation("CHECK_CAST", STOCK_RETURN_REGISTER) && insns[ret - 1].isReference(LATIN_RUNTIME_PARAMS_TYPE)) {
        "$TARGET_DESCRIPTOR final Latin Globe delegate is missing or malformed"
    }
    check(insns.count { it.isMethodReference(LATIN_GLOBE_RUNTIME_DESCRIPTOR) } == 1) { "$TARGET_DESCRIPTOR must contain exactly one Latin Globe delegate" }
    check(insns.filterIndexed { i, _ -> i !in (ret - 3)..(ret - 1) }.count { it.isFieldReference(TARGET_INTERVAL_FIELD) } == 1) {
        "$TARGET_DESCRIPTOR must retain exactly one globe interval field write"
    }
}

private fun singleReturnIndex(insns: List<Instruction>): Int =
    insns.indices.filter { insns[it].isOpcode("RETURN_OBJECT") }.also { check(it.size == 1) { "$TARGET_DESCRIPTOR must contain exactly one RETURN_OBJECT" } }.single()
