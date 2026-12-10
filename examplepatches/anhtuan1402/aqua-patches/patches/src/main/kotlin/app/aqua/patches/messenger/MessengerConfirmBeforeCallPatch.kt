package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object RtcLaunchCallFingerprint : Fingerprint(
    returnType = "Lcom/google/common/util/concurrent/ListenableFuture;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/facebook/auth/usersession/FbUserSession;",
        "Lcom/facebook/rtc/interfaces/RtcCallStartParams;",
    ),
    filters = listOf(
        string("accepted_intent"),
    ),
)

@Suppress("unused")
val messengerConfirmBeforeCallPatch = patch(
    name = "Confirm before calling",
    description = "Shows a confirmation dialog before placing a voice or video call in Messenger to prevent accidental taps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachConfirmCall")

        check(RtcLaunchCallFingerprint.matchAll(1..1).size == 1)
        val method = RtcLaunchCallFingerprint.method
        val insns = method.implementation!!.instructions.toList()

        // Discover the boolean field on RtcCallStartParams read right after "accepted_intent" (isVideoCall).
        val acceptedIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                (insn as? ReferenceInstruction)?.reference?.toString() == "accepted_intent"
        }
        val videoFieldName = insns
            .drop(if (acceptedIdx >= 0) acceptedIdx else 0)
            .firstNotNullOfOrNull { insn ->
                if (insn.opcode != Opcode.IGET_BOOLEAN) return@firstNotNullOfOrNull null
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
                if (ref.definingClass == "Lcom/facebook/rtc/interfaces/RtcCallStartParams;") ref.name else null
            } ?: ""

        // Parameter registers p0..p3 may exceed 15 (method has 18 registers), so copy into v0..v3 first.
        // We need 6 arguments total (v0..v5), so invoke-static/range {v0 .. v5} is clean and always valid.
        method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                move-object/from16 v2, p2
                move-object/from16 v3, p3
                const-string v4, "${method.name}"
                const-string v5, "$videoFieldName"
                invoke-static/range {v0 .. v5}, $MESSENGER_CALL_CONFIRM->interceptCall(Ljava/lang/Object;Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :aqua_proceed_call
                check-cast v0, Lcom/google/common/util/concurrent/ListenableFuture;
                return-object v0
                :aqua_proceed_call
                nop
            """.trimIndent(),
        )
    }
}
