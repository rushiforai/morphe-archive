// patches/src/main/kotlin/app/zaxor/patches/reddit/shared/RedditHookEngine.kt
// Kotlin / Morphe Patcher 2.7 / ART-verifier-safe bytecode helpers for Reddit X0R

package app.zaxor.patches.reddit.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.reddit.shared.RedditConstants.HOOKS_CLASS
import app.zaxor.patches.reddit.shared.RedditConstants.RUNTIME_CLASS
import app.zaxor.patches.reddit.shared.RedditConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal object RedditLinkToStringFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("Link(id=")),
)

internal fun Instruction.redditMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.redditFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.redditTypeRef(): TypeReference? =
    (this as? ReferenceInstruction)?.reference as? TypeReference

internal fun MutableMethod.redditParamRegisterCount(): Int {
    var count = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (p in parameterTypes) {
        val d = p.toString()
        count += if (d == "J" || d == "D") 2 else 1
    }
    return count
}

internal fun MutableMethod.redditLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - redditParamRegisterCount()).coerceAtLeast(0)
}

internal fun markRedditFeatureApplied(feature: RedditFeatureId) {
    val runtimeCls = mutableClassDefByOrNull(RUNTIME_CLASS) ?: return
    val target = runtimeCls.methods.firstOrNull {
        it.name == "onApplicationCreate" && it.parameterTypes.size == 1 && it.implementation != null
    } ?: return
    if (target.redditLocalRegisterCount() < 1) return
    val escaped = feature.id.replace("\\", "\\\\").replace("\"", "\\\"")
    target.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun hookRedditEarlyReturnVoid(method: MutableMethod, predicateMethod: String): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty()) return false
    if (method.redditLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_reddit_continue
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_reddit_continue", orig),
    )
    return true
}

internal fun hookRedditEarlyReturnBool(method: MutableMethod, predicateMethod: String, returnValue: Boolean): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty()) return false
    if (method.redditLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    val lit = if (returnValue) "0x1" else "0x0"
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_reddit_continue
            const/4 v0, $lit
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_reddit_continue", orig),
    )
    return true
}

internal fun hookRedditEarlyReturnInt(method: MutableMethod, predicateMethod: String, returnValue: Int): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty()) return false
    if (method.redditLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    val load = if (returnValue in -8..7) "const/4 v0, $returnValue" else "const v0, $returnValue"
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_reddit_continue
            $load
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_reddit_continue", orig),
    )
    return true
}

internal fun hookRedditEarlyReturnNull(method: MutableMethod, predicateMethod: String): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty()) return false
    if (method.redditLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_reddit_continue
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("zaxor_reddit_continue", orig),
    )
    return true
}

/**
 * Hooks a boolean-returning method live-toggleably, even for 0-local-register D8 getters.
 */
internal fun hookRedditReturnFilterBool(
    method: MutableMethod,
    predicateMethod: String,
    filterMethod: String,
    returnValue: Boolean,
): Boolean {
    if (hookRedditEarlyReturnBool(method, predicateMethod, returnValue)) return true
    val impl = method.implementation ?: return false
    if (impl.tryBlocks.isNotEmpty()) return false
    val returns = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (returns.isEmpty()) return false
    if (returns.any { (it.value as? OneRegisterInstruction)?.registerA?.let { r -> r >= 256 } != false }) return false
    for ((idx, insn) in returns.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethod(Z)Z")
        method.addInstructions(
            idx + 1,
            """
                move-result v$reg
                return v$reg
            """.trimIndent(),
        )
    }
    return true
}

/**
 * Hooks an int-returning method live-toggleably, even for 0-local-register D8 getters.
 */
internal fun hookRedditReturnFilterInt(
    method: MutableMethod,
    predicateMethod: String,
    filterMethod: String,
    returnValue: Int,
): Boolean {
    if (hookRedditEarlyReturnInt(method, predicateMethod, returnValue)) return true
    val impl = method.implementation ?: return false
    if (impl.tryBlocks.isNotEmpty()) return false
    val returns = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (returns.isEmpty()) return false
    if (returns.any { (it.value as? OneRegisterInstruction)?.registerA?.let { r -> r >= 256 } != false }) return false
    for ((idx, insn) in returns.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethod(I)I")
        method.addInstructions(
            idx + 1,
            """
                move-result v$reg
                return v$reg
            """.trimIndent(),
        )
    }
    return true
}

/**
 * Hooks an object-returning method live-toggleably, even for 0-local-register D8 getters.
 */
internal fun hookRedditReturnFilterObj(
    method: MutableMethod,
    predicateMethod: String,
    filterMethod: String,
): Boolean {
    if (hookRedditEarlyReturnNull(method, predicateMethod)) return true
    val impl = method.implementation ?: return false
    if (impl.tryBlocks.isNotEmpty()) return false
    val retType = method.returnType
    if (!retType.startsWith("L") && !retType.startsWith("[")) return false
    val returns = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) return false
    if (returns.any { (it.value as? OneRegisterInstruction)?.registerA?.let { r -> r >= 256 } != false }) return false
    val castLine = if (retType == "Ljava/lang/Object;") "" else "check-cast vREG, $retType\n"
    for ((idx, insn) in returns.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(
            idx,
            "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethod(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        val cast = castLine.replace("vREG", "v$reg")
        method.addInstructions(
            idx + 1,
            """
                move-result-object v$reg
                ${cast}return-object v$reg
            """.trimIndent(),
        )
    }
    return true
}

internal fun hookRedditEarlyReturnParamObj(method: MutableMethod, predicateMethod: String, paramReg: String): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty()) return false
    if (method.redditLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_reddit_continue
            return-object $paramReg
        """.trimIndent(),
        ExternalLabel("zaxor_reddit_continue", orig),
    )
    return true
}

/**
 * Live-toggleable field override in a data-class constructor located via its toString() fingerprint.
 * Safely handles both low (<16) and high (>=16) registers without violating ART register constraints.
 */
internal fun Fingerprint.overrideRedditFieldLive(filterMethodName: String, isBoolean: Boolean): Boolean {
    val m = matchOrNull() ?: return false
    val fieldRef = m.instructionMatches.lastOrNull()?.instruction?.redditFieldRef() ?: return false
    val ctorFp = Fingerprint(
        definingClass = m.classDef.type,
        name = "<init>",
        filters = listOf(fieldAccess(fieldRef)),
    )
    val ctorMatch = ctorFp.matchOrNull() ?: return false
    val ctor = ctorMatch.method
    val idx = ctorMatch.instructionMatches.first().index
    val reg = (ctor.getInstruction(idx) as? TwoRegisterInstruction)?.registerA ?: return false
    if (reg >= 16) {
        // Safe constant fallback when register exceeds 4-bit invoke/move-result range
        if (ctor.redditLocalRegisterCount() >= 1) {
            val sig = if (isBoolean) "(Z)Z" else "(Ljava/lang/Object;)Ljava/lang/Object;"
            val mv = if (isBoolean) "move-result v0\nmove/16 v$reg, v0" else "move-result-object v0\nmove-object/16 v$reg, v0"
            ctor.addInstructions(
                idx,
                """
                    invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethodName$sig
                    $mv
                """.trimIndent(),
            )
            return true
        }
        return false
    }
    val sig = if (isBoolean) "(Z)Z" else "(Ljava/lang/Object;)Ljava/lang/Object;"
    val moveOp = if (isBoolean) "move-result" else "move-result-object"
    ctor.addInstructions(
        idx,
        """
            invoke-static { v$reg }, $HOOKS_CLASS->$filterMethodName$sig
            $moveOp v$reg
        """.trimIndent(),
    )
    return true
}

/**
 * Resolves the Kotlin Unit singleton field name (INSTANCE or obfuscated) from any class that references Lkotlin/Unit;.
 */
internal fun resolveKotlinUnitField(method: MutableMethod): FieldReference? =
    method.instructions.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.SGET_OBJECT) {
            insn.redditFieldRef()?.takeIf { it.definingClass == "Lkotlin/Unit;" && it.type == "Lkotlin/Unit;" }
        } else null
    }

internal fun findFirstUnitFieldInMethod(method: MutableMethod): String {
    val ref = resolveKotlinUnitField(method)
    return if (ref != null) "${ref.definingClass}->${ref.name}:${ref.type}" else "Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;"
}
