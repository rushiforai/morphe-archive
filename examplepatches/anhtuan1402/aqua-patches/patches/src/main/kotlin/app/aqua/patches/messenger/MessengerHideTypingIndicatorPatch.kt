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

private object ComposerTypingWatcherFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/presence/plugins/typingindicator/composertextwatcher/TypingIndicatorComposerTextWatcherImplementation;",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;", "I", "I", "I"),
)

private object MsysTypingIndicatorFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(
        string("setTypingIndicatorForThreadWithThreadIdentifier"),
    ),
    custom = { _, classDef ->
        classDef.superclass == "Lcom/facebook/msys/mca/MailboxFeature;"
    },
)

private object ModularSyncTypingIndicatorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/messaging/model/threadkey/ThreadKey;",
        "Lcom/facebook/xapp/messaging/modularsync/mutation/threadcontrols/data/TypingIndicatorState;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("change_typing_indicator"),
    ),
)

@Suppress("unused")
val messengerHideTypingIndicatorPatch = patch(
    name = "Hide typing indicator",
    description = "Prevent Messenger from broadcasting your \"Typing...\" status to others while composing " +
        "(toggleable live in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Composer text watcher -> skip typing events completely.
        check(ComposerTypingWatcherFingerprint.matchAll(1..1).size == 1)
        ComposerTypingWatcherFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_PRIVACY->hideTypingIndicator()Z
                move-result v0
                if-eqz v0, :aqua_continue
                return-void
                :aqua_continue
                nop
            """.trimIndent(),
        )

        // 2. MSYS MailboxFeature setTypingIndicatorForThreadWithThreadIdentifier -> return newly constructed future without dispatching.
        check(MsysTypingIndicatorFingerprint.matchAll(1..1).size == 1)
        val msysTyping = MsysTypingIndicatorFingerprint.method
        val insns = msysTyping.implementation!!.instructions.toList()
        val strIdx = insns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.let { ref ->
                ref is StringReference && ref.string == "setTypingIndicatorForThreadWithThreadIdentifier"
            }
        }
        check(strIdx >= 2)
        val newFutureIdx = (0 until strIdx).last { insns[it].opcode == Opcode.NEW_INSTANCE }
        val futureReg = (insns[newFutureIdx] as OneRegisterInstruction).registerA
        val tmpReg = if (futureReg == 0) 1 else 0
        msysTyping.addInstructions(
            strIdx,
            """
                invoke-static {}, $MESSENGER_PRIVACY->hideTypingIndicator()Z
                move-result v$tmpReg
                if-eqz v$tmpReg, :aqua_continue
                return-object v$futureReg
                :aqua_continue
                nop
            """.trimIndent(),
        )

        // 3. ModularSync ThreadMutationDispatcherImpl change_typing_indicator -> early return.
        check(ModularSyncTypingIndicatorFingerprint.matchAll(1..1).size == 1)
        ModularSyncTypingIndicatorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_PRIVACY->hideTypingIndicator()Z
                move-result v0
                if-eqz v0, :aqua_continue
                return-void
                :aqua_continue
                nop
            """.trimIndent(),
        )

        attachMessengerSettings("attachTypingIndicator")
    }
}
