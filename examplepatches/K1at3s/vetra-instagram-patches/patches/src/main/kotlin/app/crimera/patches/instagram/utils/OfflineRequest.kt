/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.utils

import app.crimera.patches.instagram.utils.Constants.UTILS_DESCRIPTOR
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

private const val CALLABLE = "Ljava/util/concurrent/Callable;"

private object LocalRequestWrapper : Fingerprint(
    isStatic = true,
    parameters = listOf("L"),
    returnType = "L",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("L", "I", "I", "Z"), returnType = "L"),
        // The local request's placeholder path is resolved through Instagram's string table.
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("I"), returnType = "Ljava/lang/String;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.NEW_INSTANCE, location = MatchAfterImmediately()),
        methodCall(name = "<init>", parameters = listOf("L", "L", "Ljava/lang/String;", "Ljava/lang/String;"), location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_OBJECT, location = MatchAfterImmediately()),
    ),
)

/** Lets a content-specific request factory deliver its ordinary offline result to its own callbacks. */
internal fun MutableMethod.returnOfflineRequestIf(index: Int, predicateCall: String) {
    // 459 builds requests through LX/03il;->A00(Callable, int, int) and LX/03Jc;->A00(LX/02V1).
    if (returnType != "LX/03h1;") throw PatchException("Expected a local content request factory: $this")
    // Both temporaries on the disabled branch die at return. Only the predicate must
    // preserve live registers on the original branch.
    addInstructionsAtControlFlowLabel(
        index,
        """
        $predicateCall
        move-result t0
        if-eqz t0, :piko_original
        sget-object t0, $UTILS_DESCRIPTOR/OfflineRequest;->REQUEST:$CALLABLE
        const/4 t1, 0x0
        invoke-static {t0, t1, t1}, LX/03il;->A00(Ljava/util/concurrent/Callable;II)LX/03ik;
        move-result-object t0
        invoke-static {t0}, LX/03Jc;->A00(LX/02V1;)LX/03h1;
        move-result-object t0
        return-object t0
        :piko_original
        nop
        """.trimIndent(),
    )
}
