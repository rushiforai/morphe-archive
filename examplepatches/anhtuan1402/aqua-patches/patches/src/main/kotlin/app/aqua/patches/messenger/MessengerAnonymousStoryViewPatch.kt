package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object StorySeenDirectInvokeFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, name = "\$markStorySeen"),
        methodCall(
            definingClass = "Lkotlin/jvm/functions/Function1;",
            name = "invoke",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Ljava/lang/Object;",
        ),
    ),
    custom = { _, classDef ->
        classDef.fields.any { it.name == "\$markStorySeen" } &&
            classDef.fields.none { it.name == "\$seenDwellMs" }
    },
)

private object StorySeenDwellTimerFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, name = "\$markStorySeen"),
        fieldAccess(opcode = Opcode.IGET_WIDE, name = "\$seenDwellMs"),
        methodCall(
            definingClass = "Landroid/os/Handler;",
            name = "postDelayed",
            parameters = listOf("Ljava/lang/Runnable;", "J"),
            returnType = "Z",
        ),
    ),
)

@Suppress("unused")
val messengerAnonymousStoryViewPatch = patch(
    name = "Anonymous story viewing",
    description = "View Messenger Stories without sending seen receipts to the author " +
        "(toggleable live in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Guard direct $markStorySeen.invoke(story) call without disrupting story playback progress.
        check(StorySeenDirectInvokeFingerprint.matchAll(1..1).size == 1)
        val directMethod = StorySeenDirectInvokeFingerprint.method
        val directInsns = directMethod.implementation!!.instructions.toList()
        val getSeenIdx = directInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "\$markStorySeen"
        }
        check(getSeenIdx >= 0 && getSeenIdx + 1 < directInsns.size)
        val getSeenInsn = directInsns[getSeenIdx] as TwoRegisterInstruction
        val seenField = (directInsns[getSeenIdx] as ReferenceInstruction).reference as FieldReference
        val invokeSeenInsn = directInsns[getSeenIdx + 1] as FiveRegisterInstruction
        val invokeSeenRef = (directInsns[getSeenIdx + 1] as ReferenceInstruction).reference as MethodReference
        check(invokeSeenInsn.opcode == Opcode.INVOKE_INTERFACE)

        val fnReg = getSeenInsn.registerA
        val selfReg = getSeenInsn.registerB
        val argReg = invokeSeenInsn.registerD
        check(fnReg < 16 && selfReg < 16 && argReg < 16)

        directMethod.removeInstruction(getSeenIdx + 1)
        directMethod.removeInstruction(getSeenIdx)
        directMethod.addInstructions(
            getSeenIdx,
            """
                invoke-static {}, $MESSENGER_PRIVACY->anonymousStoryView()Z
                move-result v$fnReg
                if-nez v$fnReg, :aqua_skip_seen
                iget-object v$fnReg, v$selfReg, $seenField
                invoke-interface {v$fnReg, v$argReg}, $invokeSeenRef
                :aqua_skip_seen
                nop
            """.trimIndent(),
        )

        // 2. Skip scheduling the dwell timer that posts $markStorySeen.
        check(StorySeenDwellTimerFingerprint.matchAll(1..1).size == 1)
        StorySeenDwellTimerFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_PRIVACY->anonymousStoryView()Z
                move-result v0
                if-eqz v0, :aqua_continue
                const/4 v0, 0x0
                return-object v0
                :aqua_continue
                nop
            """.trimIndent(),
        )

        attachMessengerSettings("attachAnonymousStory")
    }
}
