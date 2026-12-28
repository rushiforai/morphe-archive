/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONTACT_PROFILE = "Lcom/zing/zalo/control/ContactProfile;"

// The notification entry has an optional trailing completion callback. Other patches can hook
// the same method, so resolve instruction indices against the current implementation.
private object MuteAllNotificationEntryFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("checkShowNotificationInternal ignore noti: "),
        string("Skip noti for msg ("),
        // o44.a(ContactProfile, vv3, r1h) builds the notification input holder (p44).
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(CONTACT_PROFILE, "L", "L")),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
    ),
)

// p44 "InputDataHolder" toString: its iget-boolean order names every field of the holder.
private object NotificationInputHolderToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("InputDataHolder(isOffNotiSetting="),
        string(", isAllowedByMuteMentionException="),
    ),
)

// q44.a canEnterNotificationFlow: the server forceNotify getter (vv3.t3) follows the MessagesView flag.
private object CanEnterNotificationFlowFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("canEnterNotificationFlow skip by empty uid: "),
        fieldAccess(definingClass = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;", type = "Z"),
        methodCall(returnType = "Z", parameters = emptyList(), location = InstructionLocation.MatchAfterWithin(10)),
    ),
)

private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference

private val GOTO_OPCODES = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
/** Registers an instruction reads and writes (wide sources are not tracked; none are used here). */
private fun Instruction.registerAccess(): Pair<List<Int>, List<Int>> {
    val reads = mutableListOf<Int>()
    val writes = mutableListOf<Int>()
    when (this) {
        is RegisterRangeInstruction -> reads += (startRegister until startRegister + registerCount)
        is FiveRegisterInstruction ->
            reads += listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is ThreeRegisterInstruction -> {
            if (opcode.setsRegister()) writes += registerA else reads += registerA
            reads += listOf(registerB, registerC)
        }
        is TwoRegisterInstruction -> {
            if (opcode.setsRegister()) writes += registerA else reads += registerA
            reads += registerB
        }
        is OneRegisterInstruction -> {
            if (opcode.setsRegister() && opcode != Opcode.CHECK_CAST) writes += registerA else reads += registerA
        }
    }
    if (opcode.setsWideRegister()) writes += writes.map { it + 1 }
    return reads to writes
}

internal val muteAllNotificationsPatch = patch {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)

    dependsOn(chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.MUTE_ALL_NOTIFICATIONS)

        // p44 holder fields, in toString order: isOffNotiSetting, isMentionMe, isMentionAll, isMutedChat,
        // isAllowedByMuteMentionException, isStranger, isHiddenChat. Cross-checked against <init> iput order.
        check(NotificationInputHolderToStringFingerprint.matchAll(1..1).size == 1)
        val holderClass = NotificationInputHolderToStringFingerprint.originalClassDef
        val holderFields = NotificationInputHolderToStringFingerprint.originalMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_BOOLEAN }.map { it.fieldReference!! }
        check(holderFields.size in 7..8 && holderFields.all { it.definingClass == holderClass.type && it.type == "Z" })
        val holderInit = holderClass.methods.single {
            it.name == "<init>" && it.parameterTypes.size == holderFields.size && it.parameterTypes.all { type -> type == "Z" }
        }
        val initFields = holderInit.implementation!!.instructions
            .filter { it.opcode == Opcode.IPUT_BOOLEAN }.map { it.fieldReference!!.toString() }
        check(initFields == holderFields.map { it.toString() }) { "p44 toString and constructor field order differ" }
        val offset = holderFields.size - 7
        val mentionMe = holderFields[1 + offset]
        val mentionAll = holderFields[2 + offset]
        val mutedChat = holderFields[3 + offset]
        val allowedByException = holderFields[4 + offset]

        check(MuteAllNotificationEntryFingerprint.matchAll(1..1).size == 1)
        val notification = MuteAllNotificationEntryFingerprint.method
        val messageType = notification.parameterTypes[1].toString()
        check(notification.implementation!!.registerCount >= 14)

        check(CanEnterNotificationFlowFingerprint.matchAll(1..1).size == 1)
        val forceNotify = CanEnterNotificationFlowFingerprint.instructionMatches[2].instruction.methodReference!!
        check(forceNotify.definingClass == messageType && forceNotify.returnType == "Z" &&
            forceNotify.parameterTypes.isEmpty()) { "forceNotify getter is not on the message type" }

        val instructions = notification.implementation!!.instructions.toList()
        val builderIndices = instructions.indices.filter { index ->
            val call = instructions[index].methodReference
            instructions[index].opcode == Opcode.INVOKE_STATIC && call != null &&
                call.returnType == holderClass.type &&
                call.parameterTypes.map { it.toString() }.let { it.size == 3 && it[0] == CONTACT_PROFILE && it[1] == messageType }
        }
        check(builderIndices.size == 1) { "Expected one notification holder builder call" }
        val builderIndex = builderIndices.single()
        val builder = instructions[builderIndex] as FiveRegisterInstruction
        val profileRegister = builder.registerC
        val messageRegister = builder.registerD
        val holderResult = instructions[builderIndex + 1]
        check(holderResult.opcode == Opcode.MOVE_RESULT_OBJECT)
        val holderRegister = (holderResult as OneRegisterInstruction).registerA

        // Continue target: the original next instruction, which overwrites the first scratch register.
        val insertIndex = builderIndex + 2
        val resume = instructions[insertIndex]
        check(resume.opcode == Opcode.IGET_OBJECT)
        val scratchA = (resume as OneRegisterInstruction).registerA
        // The null-check consumes only the fresh receiver, then the chat-head check overwrites scratchB.
        val receiverCheck = instructions[insertIndex + 1]
        check(receiverCheck.opcode == Opcode.INVOKE_VIRTUAL &&
            receiverCheck.methodReference.toString() == "Ljava/lang/Object;->getClass()Ljava/lang/Class;" &&
            receiverCheck.registerAccess().first == listOf(scratchA))
        val chatHead = instructions[insertIndex + 2]
        check(chatHead.opcode == Opcode.INVOKE_VIRTUAL &&
            chatHead.methodReference!!.returnType == "Z" &&
            chatHead.methodReference!!.parameterTypes.map { it.toString() } ==
                listOf(CONTACT_PROFILE, messageType, holderClass.type) &&
            chatHead.registerAccess().first == listOf(scratchA, profileRegister, messageRegister, holderRegister))
        check(instructions[insertIndex + 3].opcode == Opcode.MOVE_RESULT)
        val scratchB = (instructions[insertIndex + 3] as OneRegisterInstruction).registerA

        // Thread uid: ContactProfile's String field read from the profile parameter, written once.
        val uidRead = instructions.first {
            it.opcode == Opcode.IGET_OBJECT && it.fieldReference?.definingClass == CONTACT_PROFILE &&
                it.fieldReference?.type == "Ljava/lang/String;" && (it as TwoRegisterInstruction).registerB == profileRegister
        }
        val uidRegister = (uidRead as OneRegisterInstruction).registerA
        val uidIndex = instructions.indexOf(uidRead)
        check(uidIndex < builderIndex)
        check((uidIndex + 1..insertIndex).none { idx ->
            val instruction = instructions[idx]
            val register = (instruction as? OneRegisterInstruction)?.registerA ?: return@none false
            (instruction.opcode.setsRegister() && register == uidRegister) ||
                (instruction.opcode.setsWideRegister() && register + 1 == uidRegister)
        }) { "Thread uid register is rewritten before notification gate" }

        // Skip target: the instruction the canEnterNotificationFlow result branches to when it is false.
        val canEnterMethod = CanEnterNotificationFlowFingerprint.method
        val gateIndices = instructions.indices.filter { index ->
            val call = instructions[index].methodReference
            index > insertIndex && instructions[index].opcode == Opcode.INVOKE_VIRTUAL && call != null &&
                call.definingClass == canEnterMethod.definingClass &&
                call.name == canEnterMethod.name &&
                call.returnType == "Z" &&
                call.parameterTypes == canEnterMethod.parameterTypes
        }
        check(gateIndices.size == 1) { "Expected one canEnterNotificationFlow call" }
        val gateIndex = gateIndices.single()
        check(instructions[gateIndex + 1].opcode == Opcode.MOVE_RESULT)
        val gateBranch = instructions[gateIndex + 2]
        check(gateBranch.opcode == Opcode.IF_EQZ)
        val skip = (gateBranch as BuilderOffsetInstruction).target.location.instruction!!
        val skipIndex = instructions.indexOf(skip)
        check(skipIndex > gateIndex && skip.opcode == Opcode.INVOKE_VIRTUAL &&
            skip.methodReference!!.returnType == "V" && skip.methodReference!!.parameterTypes.isEmpty() &&
            skip.registerAccess().first.none { it == scratchA || it == scratchB })
        val cleanupExit = instructions[skipIndex + 1]
        check(cleanupExit.opcode in GOTO_OPCODES &&
            (cleanupExit as BuilderOffsetInstruction).target.location.instruction?.opcode == Opcode.RETURN_VOID) {
            "Notification rejection no longer reaches the stock cleanup and return"
        }

        // Newer builds pass a completion callback to the original gate. A custom rejection
        // must notify it in the same way as the gate's own no-notification branches.
        val completeRejected = if (canEnterMethod.parameterTypes.size == 3) {
            val callbackType = canEnterMethod.parameterTypes.last().toString()
            val gateCall = instructions[gateIndex] as FiveRegisterInstruction
            check(gateCall.registerCount == 4 && gateCall.registerD == messageRegister &&
                gateCall.registerE == holderRegister)
            val callback = gateCall.registerF
            val ownerCode = checkNotNull(canEnterMethod.implementation).instructions.toList()
            val reject = ownerCode.mapNotNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
                instruction.methodReference?.takeIf {
                    it.definingClass == callbackType && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
            }.distinctBy { it.toString() }.single()
            check(callback !in setOf(scratchA, scratchB, uidRegister, messageRegister, holderRegister))
            assertRegistersNotWritten(instructions.subList(insertIndex, gateIndex),
                intArrayOf(callback), "@All notification completion callback")
            """
                if-eqz v$callback, :zaxor_mute_all_skip
                invoke-virtual {v$callback}, $reject
            """.trimIndent()
        } else {
            check(canEnterMethod.parameterTypes.size == 2)
            ""
        }

        val registers = listOf(scratchA, scratchB, uidRegister, messageRegister, holderRegister)
        check(registers.all { it < 16 } && registers.toSet().size == registers.size)
        notification.addInstructionsWithLabels(insertIndex, """
            iget-boolean v$scratchA, v$holderRegister, $mentionAll
            invoke-virtual {v$messageRegister}, $forceNotify
            move-result v$scratchB
            or-int/2addr v$scratchA, v$scratchB
            if-eqz v$scratchA, :zaxor_mute_all_continue
            iget-boolean v$scratchA, v$holderRegister, $mentionMe
            if-nez v$scratchA, :zaxor_mute_all_continue
            iget-boolean v$scratchA, v$holderRegister, $mutedChat
            iget-boolean v$scratchB, v$holderRegister, $allowedByException
            or-int/2addr v$scratchA, v$scratchB
            if-eqz v$scratchA, :zaxor_mute_all_continue
            invoke-static {v$uidRegister}, $MUTE_MENTION_ALL->shouldBlock(Ljava/lang/String;)Z
            move-result v$scratchA
            if-eqz v$scratchA, :zaxor_mute_all_continue
            $completeRejected
            goto/16 :zaxor_mute_all_skip
        """.trimIndent(),
            ExternalLabel("zaxor_mute_all_continue", resume),
            ExternalLabel("zaxor_mute_all_skip", skip),
        )

        registerTouched(PatchId.MUTE_ALL_NOTIFICATIONS, notification)
        registerChatInfoRowFeature(PatchId.MUTE_ALL_NOTIFICATIONS, MUTE_MENTION_ALL)
        hookAutoMuteNewChats()
        attachZaxorSettings("attachMuteMentionAll")
    }
}
