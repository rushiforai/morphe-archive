package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONTACT_PROFILE = "Lcom/zing/zalo/control/ContactProfile;"
private const val CONVERSATION = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"
private const val CHAT_INFO_VIEW = "Lcom/zing/zalo/ui/chat/rightmenu/ChatInfoView;"

// Chat-notification entry (q44.f(ContactProfile, vv3, Z, Z)V). Hide OA accounts in Messages hooks the
// same method at index 0, so every index below is re-scanned at execute time instead of cached.
private object MuteAllNotificationEntryFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(CONTACT_PROFILE, "L", "Z", "Z"),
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
    parameters = listOf("L", "L"),
    filters = listOf(
        string("canEnterNotificationFlow skip by empty uid: "),
        fieldAccess(definingClass = "Lcom/zing/zalo/ui/maintab/msg/MessagesView;", type = "Z"),
        methodCall(returnType = "Z", parameters = emptyList(), location = InstructionLocation.MatchAfterWithin(3)),
    ),
)

// Group/community ChatInfo option list builder (j54.B). The strip [search, add member, background,
// mute] is wrapped in r44(ArrayList, Z) and added first; the new row goes right after it.
private object GroupChatInfoOptionsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("tip.csc.rightmenu.addmember."),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = CONVERSATION),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = CONVERSATION, name = "b",
            type = "Ljava/lang/String;", location = InstructionLocation.MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET, name = "str_setting_on_notif_newmsg_v2", type = "I"),
        methodCall(name = "<init>", parameters = listOf("Ljava/util/ArrayList;", "Z")),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "add",
            location = InstructionLocation.MatchAfterImmediately()),
    ),
)

// Group/community right menu v2 builder (l54.X, override of the abstract mf1.X()List). Section 1 is the
// strip jxl(id, [search, add member, manage, mute], isCommunity) added to an inner list, which is then
// committed to the outer list with addAll; the new switch row goes right after that commit.
private object GroupRightMenuV2ItemsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("community@grouptype_threshold"),
        string("tip.csc.rightmenu.addmember."),
        methodCall(name = "<init>", parameters = listOf("I", "Ljava/util/List;", "Z")),
        methodCall(name = "add", parameters = listOf("Ljava/lang/Object;"),
            location = InstructionLocation.MatchAfterImmediately()),
        methodCall(name = "addAll", parameters = listOf("Ljava/util/Collection;")),
        fieldAccess(opcode = Opcode.SGET, name = "TextColor2", type = "I"),
    ),
)

/** ChatInfo option id of the group row (legacy and v2); native ids stay below 100, chat heads use 0x4e7a. */
private const val MUTE_ALL_ROW_ID = 0x4e7b

/** kxl synthetic constructor mask: no value, no beta badge, no chevron, default margin; keeps subtitle, tint, switch. */
private const val V2_ROW_MASK = 0x1fe88

private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference

private val GOTO_OPCODES = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val PATH_END_OPCODES = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
)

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

/**
 * Null when every path from [start] writes each of [registers] before reading it (so they hold nothing
 * live at [start]), otherwise the reason. Fails closed on switches, try blocks and paths that end before
 * all are written.
 */
private fun MutableMethod.registersLiveAt(start: Int, registers: Set<Int>): String? {
    val implementation = implementation ?: return "no code"
    if (implementation.tryBlocks.isNotEmpty()) return "method has try blocks"
    val instructions = implementation.instructions.toList()
    val seen = HashSet<Pair<Int, Set<Int>>>()
    val pending = ArrayDeque(listOf(start to registers))
    while (pending.isNotEmpty()) {
        var (index, left) = pending.removeLast()
        while (true) {
            if (left.isEmpty()) break
            if (!seen.add(index to left)) break
            val instruction = instructions.getOrNull(index) ?: return "path falls off the end"
            val (reads, writes) = instruction.registerAccess()
            reads.filter { it in left }.let { if (it.isNotEmpty()) return "v$it read at $index (${instruction.opcode})" }
            left = left - writes.toSet()
            val opcode = instruction.opcode
            if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) return "switch at $index"
            if (opcode in PATH_END_OPCODES) {
                if (left.isNotEmpty()) return "path ends at $index with $left unwritten"
                break
            }
            if (instruction is BuilderOffsetInstruction) {
                val target = instructions.indexOfFirst { it === instruction.target.location.instruction }
                if (target < 0) return "branch at $index leaves the method"
                if (opcode in GOTO_OPCODES) {
                    index = target
                    continue
                }
                pending.addLast(target to left)
            }
            index++
        }
    }
    return null
}

@Suppress("unused")
val muteAllNotificationsPatch = patch(
    name = "Mute @All notifications",
    description = "Blocks @All and forced notifications in muted group chats, configurable per group in the group options.",
    default = true,
) {
    category("Notifications")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.MUTE_ALL_NOTIFICATIONS)

        // p44 holder fields, in toString order: isOffNotiSetting, isMentionMe, isMentionAll, isMutedChat,
        // isAllowedByMuteMentionException, isStranger, isHiddenChat. Cross-checked against <init> iput order.
        check(NotificationInputHolderToStringFingerprint.matchAll(1..1).size == 1)
        val holderClass = NotificationInputHolderToStringFingerprint.originalClassDef
        val holderFields = NotificationInputHolderToStringFingerprint.originalMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_BOOLEAN }.map { it.fieldReference!! }
        check(holderFields.size == 7 && holderFields.all { it.definingClass == holderClass.type && it.type == "Z" })
        val holderInit = holderClass.methods.single {
            it.name == "<init>" && it.parameterTypes.size == 7 && it.parameterTypes.all { type -> type == "Z" }
        }
        val initFields = holderInit.implementation!!.instructions
            .filter { it.opcode == Opcode.IPUT_BOOLEAN }.map { it.fieldReference!!.toString() }
        check(initFields == holderFields.map { it.toString() }) { "p44 toString and constructor field order differ" }
        val mentionMe = holderFields[1]
        val mentionAll = holderFields[2]
        val mutedChat = holderFields[3]
        val allowedByException = holderFields[4]

        check(MuteAllNotificationEntryFingerprint.matchAll(1..1).size == 1)
        val notification = MuteAllNotificationEntryFingerprint.method
        val messageType = notification.parameterTypes[1].toString()
        check(notification.implementation!!.registerCount == 14)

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

        // Continue target: whatever sits right after the holder builder now. That is the native chat-head
        // field read, or the first instruction of the Notification keyword filter gate when that patch
        // inserted at the same spot first; either way this block falls through into it.
        val insertIndex = builderIndex + 2
        val resume = instructions[insertIndex]
        // Scratch registers come from the native chat-head sequence, found by scanning forward so a gate
        // inserted before it by another patch does not matter: iget-object (the k2m field, scratch A),
        // getClass null check, k2m.u(ContactProfile, vv3, p44)Z, then move-result (scratch B). Both are
        // overwritten there before any read.
        val chatHeadStart = (insertIndex until instructions.size - 3).firstOrNull { index ->
            val fieldRead = instructions[index]
            val chatHead = instructions[index + 2]
            fieldRead.opcode == Opcode.IGET_OBJECT &&
                fieldRead.fieldReference?.definingClass == notification.definingClass &&
                instructions[index + 1].opcode == Opcode.INVOKE_VIRTUAL &&
                chatHead.opcode == Opcode.INVOKE_VIRTUAL && chatHead.methodReference!!.returnType == "Z" &&
                chatHead.methodReference!!.parameterTypes.lastOrNull()?.toString() == holderClass.type &&
                (chatHead as FiveRegisterInstruction).registerC == (fieldRead as OneRegisterInstruction).registerA &&
                instructions[index + 3].opcode == Opcode.MOVE_RESULT
        }
        checkNotNull(chatHeadStart) { "Chat-head call after the notification holder builder not found" }
        val scratchA = (instructions[chatHeadStart] as OneRegisterInstruction).registerA
        val scratchB = (instructions[chatHeadStart + 3] as OneRegisterInstruction).registerA

        // Thread uid: ContactProfile's String field read from the profile parameter, written once.
        val uidRead = instructions.first {
            it.opcode == Opcode.IGET_OBJECT && it.fieldReference?.definingClass == CONTACT_PROFILE &&
                it.fieldReference?.type == "Ljava/lang/String;" && (it as TwoRegisterInstruction).registerB == profileRegister
        }
        val uidRegister = (uidRead as OneRegisterInstruction).registerA
        check(instructions.indexOf(uidRead) < builderIndex)
        check(instructions.count { instruction ->
            val register = (instruction as? OneRegisterInstruction)?.registerA ?: return@count false
            (instruction.opcode.setsRegister() && register == uidRegister) ||
                (instruction.opcode.setsWideRegister() && register + 1 == uidRegister)
        } == 1) { "Thread uid register is rewritten in the notification entry" }

        // Skip target: the instruction the canEnterNotificationFlow result branches to when it is false.
        val gateIndices = instructions.indices.filter { index ->
            val call = instructions[index].methodReference
            index > insertIndex && instructions[index].opcode == Opcode.INVOKE_VIRTUAL && call != null &&
                call.returnType == "Z" &&
                call.parameterTypes.map { it.toString() } == listOf(messageType, holderClass.type)
        }
        check(gateIndices.size == 1) { "Expected one canEnterNotificationFlow call" }
        val gateIndex = gateIndices.single()
        check(instructions[gateIndex + 1].opcode == Opcode.MOVE_RESULT)
        val gateBranch = instructions[gateIndex + 2]
        check(gateBranch.opcode == Opcode.IF_EQZ)
        val skip = (gateBranch as BuilderOffsetInstruction).target.location.instruction!!
        check(skip.opcode == Opcode.INVOKE_VIRTUAL && skip.methodReference!!.returnType == "V")

        val registers = listOf(scratchA, scratchB, uidRegister, messageRegister, holderRegister)
        check(registers.all { it < 16 } && registers.toSet().size == registers.size)
        notification.addInstructionsWithLabels(insertIndex, """
            iget-boolean v$scratchA, v$holderRegister, $mentionAll
            invoke-virtual {v$messageRegister}, $forceNotify
            move-result v$scratchB
            or-int/2addr v$scratchA, v$scratchB
            if-eqz v$scratchA, :nezumi_mute_all_continue
            iget-boolean v$scratchA, v$holderRegister, $mentionMe
            if-nez v$scratchA, :nezumi_mute_all_continue
            iget-boolean v$scratchA, v$holderRegister, $mutedChat
            iget-boolean v$scratchB, v$holderRegister, $allowedByException
            or-int/2addr v$scratchA, v$scratchB
            if-eqz v$scratchA, :nezumi_mute_all_continue
            invoke-static {v$uidRegister}, $MUTE_MENTION_ALL->shouldBlock(Ljava/lang/String;)Z
            move-result v$scratchA
            if-nez v$scratchA, :nezumi_mute_all_skip
        """.trimIndent(),
            ExternalLabel("nezumi_mute_all_continue", resume),
            ExternalLabel("nezumi_mute_all_skip", skip),
        )

        // Group ChatInfo row, directly under the action strip holding the native Mute button.
        check(GroupChatInfoOptionsFingerprint.matchAll(1..1).size == 1)
        val options = GroupChatInfoOptionsFingerprint.method
        val optionMatches = GroupChatInfoOptionsFingerprint.instructionMatches
        val optionInstructions = options.implementation!!.instructions.toList()
        val chatField = optionMatches[1].instruction.fieldReference!!
        val conversationUidField = optionMatches[2].instruction.fieldReference!!
        val chatGetter = optionInstructions[optionMatches[1].index - 2]
        check(chatGetter.opcode == Opcode.INVOKE_VIRTUAL &&
            optionInstructions[optionMatches[1].index - 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val thisRegister = (chatGetter as FiveRegisterInstruction).registerC
        val thisCopy = optionInstructions.first()
        check(thisCopy.opcode == Opcode.MOVE_OBJECT_FROM16 && (thisCopy as OneRegisterInstruction).registerA == thisRegister &&
            (thisCopy as TwoRegisterInstruction).registerB == options.implementation!!.registerCount - 1)
        val muteRowNew = optionInstructions[optionMatches[3].index - 1]
        check(muteRowNew.opcode == Opcode.NEW_INSTANCE)
        val rowType = ((muteRowNew as ReferenceInstruction).reference).toString()
        val templateRegister = (muteRowNew as OneRegisterInstruction).registerA
        val rowFlags = (optionMatches[3].index until optionMatches[4].index)
            .map { optionInstructions[it] }
            .filter { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldReference?.definingClass == rowType }
        check(rowFlags.size == 2 && rowFlags.all { (it as TwoRegisterInstruction).registerB == templateRegister })
        val hasSwitch = rowFlags[0].fieldReference!!
        val checked = rowFlags[1].fieldReference!!
        val checkedSource = optionInstructions[optionInstructions.indexOf(rowFlags[1]) - 2]
        check(checkedSource.opcode == Opcode.XOR_INT_2ADDR &&
            (checkedSource as OneRegisterInstruction).registerA == (rowFlags[1] as OneRegisterInstruction).registerA)
        val stripAdd = optionInstructions[optionInstructions.indexOf(rowFlags[1]) + 1] as FiveRegisterInstruction
        check(stripAdd.methodReference.toString() == "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z" &&
            stripAdd.registerD == templateRegister)
        val listRegister = (optionMatches[5].instruction as FiveRegisterInstruction).registerC
        val rowInsertIndex = optionMatches[5].index + 1
        val rowResume = optionInstructions[rowInsertIndex]
        val rowRegister = (rowResume as OneRegisterInstruction).registerA
        check(rowResume.opcode == Opcode.IGET_OBJECT)
        val uidScratch = (optionInstructions[rowInsertIndex + 1] as OneRegisterInstruction).registerA
        check(optionInstructions[rowInsertIndex + 1].opcode.setsRegister())
        val rowRegisters = listOf(rowRegister, uidScratch, thisRegister, templateRegister, listRegister)
        check(rowRegisters.all { it < 16 } && rowRegisters.toSet().size == rowRegisters.size)
        options.addInstructionsWithLabels(rowInsertIndex, """
            invoke-virtual {v$thisRegister}, ${chatGetter.methodReference}
            move-result-object v$uidScratch
            iget-object v$uidScratch, v$uidScratch, $chatField
            iget-object v$uidScratch, v$uidScratch, $conversationUidField
            invoke-static {v$templateRegister, v$uidScratch}, $MUTE_MENTION_ALL->createGroupRow(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v$rowRegister
            if-eqz v$rowRegister, :nezumi_mute_all_row_done
            check-cast v$rowRegister, $rowType
            invoke-static {v$uidScratch}, $MUTE_MENTION_ALL->shouldBlock(Ljava/lang/String;)Z
            move-result v$uidScratch
            iput-boolean v$uidScratch, v$rowRegister, $checked
            const/4 v$uidScratch, 0x1
            iput-boolean v$uidScratch, v$rowRegister, $hasSwitch
            invoke-virtual {v$listRegister, v$rowRegister}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        """.trimIndent(), ExternalLabel("nezumi_mute_all_row_done", rowResume))

        // Click: the group builder's option handler (j54.M(m44)V, the override of kf1.M). Our row toggles the
        // per-group override and asks ChatInfoView to rebuild the list through the base kf1.Q() forwarder.
        val groupClass = GroupChatInfoOptionsFingerprint.classDef
        val baseType = groupClass.superclass!!
        val baseClass = classDefBy(baseType)
        val optionBaseType = classDefBy(rowType).superclass!!
        val click = groupClass.methods.single { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(optionBaseType) &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                baseClass.methods.any { base ->
                    base.name == method.name && base.returnType == "V" &&
                        base.parameterTypes.map { it.toString() } == listOf(optionBaseType) &&
                        !AccessFlags.STATIC.isSet(base.accessFlags) && !AccessFlags.ABSTRACT.isSet(base.accessFlags)
                }
        }
        // kf1.Q()V: forwards to ChatInfoView, which rebuilds the option list.
        fun isChatInfoRefresh(method: Method): Boolean {
            val code = method.implementation?.instructions?.toList() ?: return false
            return method.returnType == "V" && method.parameterTypes.isEmpty() &&
                AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                !AccessFlags.FINAL.isSet(method.accessFlags) && code.size == 4 &&
                code[0].opcode == Opcode.IGET_OBJECT &&
                code[1].opcode == Opcode.CHECK_CAST && (code[1] as ReferenceInstruction).reference.toString() == CHAT_INFO_VIEW &&
                code[2].opcode == Opcode.INVOKE_VIRTUAL && code[2].methodReference?.definingClass == CHAT_INFO_VIEW &&
                code[2].methodReference?.returnType == "V" && code[2].methodReference?.parameterTypes?.isEmpty() == true &&
                code[3].opcode == Opcode.RETURN_VOID
        }
        val refresh = baseClass.methods.single(::isChatInfoRefresh)
        val clickImpl = click.implementation!!
        // Two parameter registers (this, option); v0 is a local, so it holds nothing at entry.
        check(clickImpl.registerCount >= 3)
        click.addInstructionsWithLabels(0, """
            invoke-static {p1}, $MUTE_MENTION_ALL->handleGroupOption(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :nezumi_original_group_option
            invoke-super {p0}, $baseType->${refresh.name}()V
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original_group_option", clickImpl.instructions.first()))

        // Right menu v2 (server flag chat_right_menu@new_version): group/community list builder l54.X. The
        // row is Zalo's own switch model kxl built with the synthetic constructor every row in X uses.
        check(GroupRightMenuV2ItemsFingerprint.matchAll(1..1).size == 1)
        val v2Items = GroupRightMenuV2ItemsFingerprint.method
        val v2Class = GroupRightMenuV2ItemsFingerprint.classDef
        val v2BaseType = v2Class.superclass!!
        val v2Impl = v2Items.implementation!!
        check(v2Impl.registerCount == 49 && v2Items.parameterTypes.isEmpty()) { "v2 builder frame changed" }
        val v2Instructions = v2Impl.instructions.toList()
        val v2Matches = GroupRightMenuV2ItemsFingerprint.instructionMatches
        val listAdd = v2Matches[3].instruction.methodReference!!
        val sectionCommit = v2Matches[4].instruction as FiveRegisterInstruction
        check(listAdd.definingClass == v2Matches[4].instruction.methodReference!!.definingClass &&
            listAdd.returnType == "Z") { "v2 strip add and section addAll are on different list types" }
        val v2ListRegister = sectionCommit.registerC
        val v2InsertIndex = v2Matches[4].index + 1
        val v2Resume = v2Instructions[v2InsertIndex]
        check(v2Resume.opcode == Opcode.IGET_BOOLEAN &&
            (v2Resume as TwoRegisterInstruction).registerA == sectionCommit.registerD) { "v2 continue target changed" }
        val tintAttr = v2Matches[5].instruction.fieldReference!!

        val rowCtorCalls = v2Instructions.withIndex().filter { (_, instruction) ->
            val call = instruction.methodReference
            instruction.opcode == Opcode.INVOKE_DIRECT_RANGE && call != null && call.name == "<init>" &&
                call.parameterTypes.size == 13 && call.parameterTypes[8].toString() == "Ljava/lang/Boolean;" &&
                call.parameterTypes[12].toString() == "I"
        }
        val rowCtor = rowCtorCalls.map { it.value.methodReference!! }.distinctBy { it.toString() }.single()
        val rowCtorTypes = rowCtor.parameterTypes.map { it.toString() }
        check(rowCtorTypes == listOf("I", rowCtorTypes[1], rowCtorTypes[2], rowCtorTypes[1], "I", "I", rowCtorTypes[6], "Z",
            "Ljava/lang/Boolean;", "I", "Z", "Z", "I")) { "v2 row constructor signature changed: $rowCtor" }
        val nativeRow = rowCtorCalls.first { it.index > v2InsertIndex }.value as RegisterRangeInstruction
        check(nativeRow.startRegister == 26 && nativeRow.registerCount == 14) { "v2 row register range changed" }
        val v2RowType = rowCtor.definingClass
        val resType = rowCtorTypes[2]
        val resCtor = v2Instructions.mapNotNull { it.methodReference }.first {
            it.definingClass == resType && it.name == "<init>" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("I", "Ljava/util/List;")
        }
        val conversationUid = v2Instructions.mapNotNull { it.methodReference }.first {
            it.definingClass == v2BaseType && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
        }

        // Scratch registers: v5 (uid), v6 (ints), v9/v10 (objects) and the row range v26..v39 are written
        // before any read on every path from the insertion point. v4 is the outer list, p0 is this.
        val v2Scratch = setOf(5, 6, 9, 10) + (26..39)
        check(v2ListRegister < 16 && v2ListRegister !in v2Scratch)
        v2Items.registersLiveAt(v2InsertIndex, v2Scratch)?.let { error("v2 scratch registers are live at the row insertion: $it") }
        v2Items.addInstructionsWithLabels(v2InsertIndex, """
            invoke-virtual/range {p0 .. p0}, $conversationUid
            move-result-object v5
            invoke-static {}, $MUTE_MENTION_ALL->v2TitleRes()I
            move-result v6
            if-eqz v6, :nezumi_v2_row_done
            invoke-static {}, $MUTE_MENTION_ALL->v2TitleArgs()Ljava/util/List;
            move-result-object v9
            new-instance v10, $resType
            invoke-direct {v10, v6, v9}, $resCtor
            move-object/from16 v28, v10
            invoke-static {}, $MUTE_MENTION_ALL->v2SubtitleArgs()Ljava/util/List;
            move-result-object v9
            new-instance v10, $resType
            invoke-direct {v10, v6, v9}, $resCtor
            move-object/from16 v29, v10
            invoke-static {v5}, $MUTE_MENTION_ALL->shouldBlock(Ljava/lang/String;)Z
            move-result v6
            invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v9
            move-object/from16 v35, v9
            invoke-static {}, $MUTE_MENTION_ALL->v2RowIcon()I
            move-result v6
            move/from16 v31, v6
            new-instance v26, $v2RowType
            const/16 v27, $MUTE_ALL_ROW_ID
            const/16 v30, 0x0
            sget v32, $tintAttr
            const/16 v33, 0x0
            const/16 v34, 0x0
            const/16 v36, -0x1
            const/16 v37, 0x0
            const/16 v38, 0x0
            const v39, $V2_ROW_MASK
            invoke-direct/range {v26 .. v39}, $rowCtor
            move-object/from16 v9, v26
            invoke-virtual {v$v2ListRegister, v9}, $listAdd
        """.trimIndent(), ExternalLabel("nezumi_v2_row_done", v2Resume))

        // v2 click: mf1.M(m44) reads the option id and calls b0(I)V, which l54 overrides. Our id toggles the
        // override and rebuilds through the inherited kf1.Q() forwarder (l54 overrides Q with other behavior).
        val v2Base = classDefBy(v2BaseType)
        val v2Click = v2Class.methods.single { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf("I") &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                v2Base.methods.any { base ->
                    base.name == method.name && base.returnType == "V" &&
                        base.parameterTypes.map { it.toString() } == listOf("I") &&
                        !AccessFlags.STATIC.isSet(base.accessFlags) && !AccessFlags.ABSTRACT.isSet(base.accessFlags)
                }
        }
        val v2ClickImpl = v2Click.implementation!!
        val v2ClickFirst = v2ClickImpl.instructions.first()
        // Frame (v0 local, p0 this, p1 id); v0 is written by the first instruction, so it is free at entry.
        check(v2ClickImpl.registerCount == 3 && v2ClickFirst.opcode == Opcode.CONST_16 &&
            (v2ClickFirst as OneRegisterInstruction).registerA == 0) { "v2 click handler frame changed" }
        check(v2Base.methods.none { it.name == refresh.name && it.parameterTypes.isEmpty() } &&
            v2Base.superclass == baseType && baseClass.methods.any { it.name == refresh.name && isChatInfoRefresh(it) }) {
            "v2 base does not inherit the ChatInfo refresh forwarder"
        }
        v2Click.addInstructionsWithLabels(0, """
            const/16 v0, $MUTE_ALL_ROW_ID
            if-ne p1, v0, :nezumi_original_v2_option
            invoke-virtual {p0}, $conversationUid
            move-result-object v0
            invoke-static {v0}, $MUTE_MENTION_ALL->toggleGroup(Ljava/lang/String;)V
            invoke-super {p0}, $v2BaseType->${refresh.name}()V
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original_v2_option", v2ClickFirst))

        registerHooks(PatchId.MUTE_ALL_NOTIFICATIONS, notification, options, click, v2Items, v2Click)
        attachNezumiSettings("attachMuteMentionAll")
    }
}
