// patches/src/main/kotlin/app/zaxor/patches/tiktoklite/shared/TikTokLiteHookEngine.kt
// Kotlin / Morphe Patcher 2.7 / ART-verifier-safe bytecode helpers for TikTok Lite X0R

package app.zaxor.patches.tiktoklite.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.HOOKS_CLASS
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.RUNTIME_CLASS
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal fun MutableMethod.ttlParamRegisterCount(): Int {
    var count = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (p in parameterTypes) {
        val d = p.toString()
        count += if (d == "J" || d == "D") 2 else 1
    }
    return count
}

internal fun MutableMethod.ttlLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - ttlParamRegisterCount()).coerceAtLeast(0)
}

internal fun markTikTokLiteFeatureApplied(feature: TikTokLiteFeatureId) {
    val runtimeCls = mutableClassDefByOrNull(RUNTIME_CLASS) ?: return
    val target = runtimeCls.methods.firstOrNull {
        it.name == "onApplicationCreate" && it.parameterTypes.size == 1 && it.implementation != null
    } ?: return
    if (target.ttlLocalRegisterCount() < 1) return
    val escaped = feature.id.replace("\\", "\\\\").replace("\"", "\\\"")
    target.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Hooks every RETURN_OBJECT site in a method to pass its return value through a static filter.
 * Zero extra local registers required; preserves control-flow branch labels at return sites.
 */
internal fun hookTtlReturnFilter(
    method: MutableMethod,
    filterMethod: String,
    paramAndRetType: String,
): Boolean {
    val impl = method.implementation ?: return false
    val returns = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) return false
    if (returns.any { ((it.value as? OneRegisterInstruction)?.registerA ?: 999) >= 256 }) return false
    for ((idx, insn) in returns.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(
            idx,
            "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethod($paramAndRetType)$paramAndRetType",
        )
        method.addInstructions(
            idx + 1,
            """
                move-result-object v$reg
                return-object v$reg
            """.trimIndent(),
        )
    }
    return true
}

internal fun hookTtlEarlyReturnVoid(method: MutableMethod, predicateMethod: String): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty() || method.ttlLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_ttl_cont
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_ttl_cont", orig),
    )
    return true
}
