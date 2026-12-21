package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PERSONAL_SEARCH = "Lapp/tweakbox/extension/reddit/PersonalSearch;"

private object SearchCacheKeyFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("L"),
    strings = listOf("operationId", "variables"),
)

/**
 * Forces a cache refresh in Reddit's in-memory search GraphQL client only for private local list
 * panes (`tbx_saved`, `tbx_history`) and their `tbx_list:` cursors, before `forceRefresh` is
 * persisted into the coroutine continuation across the mutex lock.
 */
internal fun installSearchCacheBypass() {
    val keyMatch = SearchCacheKeyFingerprint.match()
    val cacheClass = keyMatch.classDef.type
    val keyMethodName = keyMatch.method.name
    val keyParamType = keyMatch.method.parameterTypes.single().toString()

    val executeMatch = Fingerprint(
        definingClass = cacheClass,
        returnType = "Ljava/lang/Object;",
        parameters = listOf(
            "L",
            "Z",
            "Lkotlin/jvm/functions/Function1;",
            "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
        ),
        filters = listOf(
            methodCall(
                opcode = Opcode.INVOKE_STATIC_RANGE,
                definingClass = cacheClass,
                name = keyMethodName,
                parameters = listOf(keyParamType),
                returnType = "Ljava/lang/String;",
            ),
            opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        ),
    ).match()

    val method = executeMatch.method
    val instructions = method.instructions.toList()
    val moveResultIndex = executeMatch.instructionMatches[1].index
    val keyReg = (instructions[moveResultIndex] as OneRegisterInstruction).registerA

    val suspendIndex = (moveResultIndex + 1 until instructions.size)
        .firstOrNull { instructions[it].opcode == Opcode.INVOKE_VIRTUAL }
        ?: error("Missing mutex lock call after cache key generation in $method")
    val forceStores = (moveResultIndex + 1 until suspendIndex).filter { idx ->
        val insn = instructions[idx]
        insn.opcode == Opcode.IPUT_BOOLEAN &&
            ((insn as ReferenceInstruction).reference as? FieldReference)?.type == "Z"
    }
    check(forceStores.size == 1) {
        "Expected 1 boolean continuation store before mutex lock in $method, found ${forceStores.size}"
    }
    val forceStoreIndex = forceStores.single()
    val forceReg = (instructions[forceStoreIndex] as TwoRegisterInstruction).registerA
    check(forceReg != keyReg && forceReg < 256) {
        "Unexpected registers for search cache bypass in $method: force=v$forceReg key=v$keyReg"
    }
    val clobbered = (moveResultIndex + 1 until forceStoreIndex).any { idx ->
        val insn = instructions[idx]
        insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == forceReg
    }
    check(!clobbered) {
        "forceRefresh register v$forceReg is overwritten before continuation store in $method"
    }

    val invokeKey = if (keyReg < 16) {
        "invoke-static {v$keyReg}"
    } else {
        "invoke-static/range {v$keyReg .. v$keyReg}"
    }
    method.addInstructions(
        moveResultIndex + 1,
        """
            if-nez v$forceReg, :tweakbox_keep_force_refresh
            $invokeKey, $PERSONAL_SEARCH->bypassCache(Ljava/lang/String;)Z
            move-result v$forceReg
            :tweakbox_keep_force_refresh
            nop
        """.trimIndent(),
    )
}
