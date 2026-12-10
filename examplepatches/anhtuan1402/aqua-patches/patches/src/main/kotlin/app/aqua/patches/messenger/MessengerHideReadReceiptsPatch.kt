package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object MarkAsReadThreadMsysFingerprint : Fingerprint(
    parameters = listOf("J"),
    filters = listOf(
        string("markAsReadThread"),
    ),
    custom = { _, classDef ->
        classDef.superclass == "Lcom/facebook/msys/mca/MailboxFeature;"
    },
)

private object MarkAsReadThreadWithIdFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/Long;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
    ),
    filters = listOf(
        string("markAsReadThreadWithThreadIdentifier"),
    ),
)

private object MDCoreMarkThreadReadStateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/messaging/model/threadkey/ThreadKey;",
        "Ljava/lang/Long;",
        "Lkotlin/jvm/functions/Function1;",
    ),
    filters = listOf(
        string("mark_read"),
        string("MDCoreMarkThreadReadStateMutationHandler"),
    ),
)

private object ThreadMutationMarkReadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/messaging/model/threadkey/ThreadKey;",
        "Ljava/lang/String;",
        "J",
        "Z",
    ),
    filters = listOf(
        string("mark_read"),
    ),
)

@Suppress("unused")
val messengerHideReadReceiptsPatch = patch(
    name = "Hide read receipts",
    description = "Prevent Messenger from sending \"Seen\" read receipts when viewing conversations " +
        "(toggleable live in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. MSYS MailboxFeature markAsReadThread(J) -> return the newly allocated future without dispatching.
        check(MarkAsReadThreadMsysFingerprint.matchAll(1..1).size == 1)
        val msysMarkRead = MarkAsReadThreadMsysFingerprint.method
        val msysInsns = msysMarkRead.implementation!!.instructions.toList()
        val strIdx = msysInsns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.let { ref ->
                ref is StringReference && ref.string == "markAsReadThread"
            }
        }
        check(strIdx >= 1)
        val moveFuture = msysInsns[strIdx - 1]
        check(moveFuture.opcode == Opcode.MOVE_RESULT_OBJECT)
        val futureReg = (moveFuture as OneRegisterInstruction).registerA
        val tmpReg = if (futureReg == 0) 1 else 0
        msysMarkRead.addInstructions(
            strIdx,
            """
                invoke-static {}, $MESSENGER_PRIVACY->hideReadReceipts()Z
                move-result v$tmpReg
                if-eqz v$tmpReg, :aqua_continue
                return-object v$futureReg
                :aqua_continue
                nop
            """.trimIndent(),
        )

        // 2. markAsReadThreadWithThreadIdentifier (void) -> early return.
        check(MarkAsReadThreadWithIdFingerprint.matchAll(1..1).size == 1)
        MarkAsReadThreadWithIdFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_PRIVACY->hideReadReceipts()Z
                move-result v0
                if-eqz v0, :aqua_continue
                return-void
                :aqua_continue
                nop
            """.trimIndent(),
        )

        // 3. MDCoreMarkThreadReadStateMutationHandler (void) -> early return.
        check(MDCoreMarkThreadReadStateFingerprint.matchAll(1..1).size == 1)
        MDCoreMarkThreadReadStateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_PRIVACY->hideReadReceipts()Z
                move-result v0
                if-eqz v0, :aqua_continue
                return-void
                :aqua_continue
                nop
            """.trimIndent(),
        )

        // 4. ThreadMutationDispatcherImpl mark_read (void) -> early return.
        check(ThreadMutationMarkReadFingerprint.matchAll(1..1).size == 1)
        ThreadMutationMarkReadFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_PRIVACY->hideReadReceipts()Z
                move-result v0
                if-eqz v0, :aqua_continue
                return-void
                :aqua_continue
                nop
            """.trimIndent(),
        )

        attachMessengerSettings("attachReadReceipts")
    }
}
