package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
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

// Lock chats (issue 85, part A): per-chat lock with the device's biometrics / screen lock. "Always"
// covers the chat with an authentication gate when it opens or comes back from the background; the
// share sheet mode, notification masking and previews are separate parts.
// Evidence: analysis/zalo-26.11.01/notes/issue-85-spec.md, ChatView.j5 / ChatView.z5 (Zalo 26.11.01).
private const val LOCK_CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"

/**
 * `ChatView.j5(Bundle)`: the view's onCreate. Starts with `ka6.C("onCreate", 3)`, calls `super.j5`, then builds
 * the chat's `om4` model from the arguments (`extra_chat_profile_uid`, `extra_chat_profile_dpn`, ...).
 * `ChatView.T5(Bundle)` reads only the uid, so the dpn string tells them apart.
 */
private object ChatViewCreateFingerprint : Fingerprint(
    definingClass = LOCK_CHAT_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("onCreate"),
        string("extra_chat_profile_uid"),
        string("extra_chat_profile_dpn"),
    ),
)

/**
 * `ChatView.z5()`: the view's onResume. Calls `super.z5`, then registers the chat's event listeners
 * (`hn8.a().a(this, ...)`); the strings are in the order the method reads them (filters match in the order of the bytecode):
 * the contact-profile extra, the camera attachment parameters, then the group call member limit.
 */
private object ChatViewResumeFingerprint : Fingerprint(
    definingClass = LOCK_CHAT_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("extra_input_contact_profile"),
        string("csc_attachment_camera"),
        string("LIMIT_MEMBER_IN_GROUP_CALL"),
    ),
)

private const val LOCK_CONTACT_PROFILE = "Lcom/zing/zalo/control/ContactProfile;"
private const val LOCK_STRING = "Ljava/lang/String;"

/**
 * `mcu.f(int, Notification, kbu)V`: every app notification is posted through it (same method as the keyword
 * filter's system hook; repeated here so the two patches stay independent). The hook sits right before the
 * `psh.d(int, Notification)` call, after any other patch's gate at the start of the method.
 */
private object LockNotificationPostFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "Landroid/app/Notification;", "L"),
    filters = listOf(
        string("notify_skipped"),
        string("uid_changed"),
        string("com.zing.zalo.intent.action.DELETE_NOTIFICATION"),
        string("EXTRA_DATA_WRAP_NOTIFICATION_PENDING_INTENT"),
    ),
)

/**
 * `qwc.b(Object, Continuation)`: the in-app notification banner's state collector. Its chat branch shows
 * `bg8.A(ga20.x(contactProfile.C))`, the message text, under the `<b>name</b>` title.
 */
private object LockBannerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"),
    filters = listOf(
        string("recommened.calltime"),
        string("recommened.misscall"),
        string("ENABLE_CALL_BACK_CHAT_LIST_%s"),
    ),
)

/**
 * `TabMsgCommonItemModuleView.N(pup, int)`: binds a Messages tab row (title, avatar, time, then the preview
 * through `R(pup, Z)`); its only return is the last instruction.
 */
private object LockMessageRowFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("L", "I"),
)

/**
 * `uom.a(String, String, int, int, kb3)`: the database message search; returns a result object that wraps the
 * `ArrayList` of hits (one per conversation).
 */
private object LockMessageSearchFingerprint : Fingerprint(
    returnType = "L",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(LOCK_STRING, LOCK_STRING, "I", "I", "L"),
    filters = listOf(
        string("ownerId"),
        string("max_ts"),
        string("match_count"),
    ),
)

private object LockMessagePopupIntentFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/MessagePopupActivity;",
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

private object LockRetryPopupCreateFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/RetryMsgPopupActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * `ShareView.U7(npn)`: sends the message to the selected targets (`P2`). Every send path of the sheet ends
 * here (send button, single tap, confirm dialogs, `s7`/`V6`). Only it logs the `iqn.SEND_MSG` event.
 */
private object LockShareSendFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/zviews/share/ShareView;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "SEND_MSG"),
    ),
)

private val Instruction.lockMethodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.lockFieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference

private val LOCK_END_OPCODES = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
)
private val LOCK_UNCONDITIONAL_GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/** Registers an instruction reads and writes. Wide-looking opcodes also count the high half as read. */
private fun Instruction.lockReadsAndWrites(): Pair<Set<Int>, Set<Int>> {
    val reads = mutableSetOf<Int>()
    val writes = mutableSetOf<Int>()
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
    val name = opcode.name
    if ("WIDE" in name || "LONG" in name || "DOUBLE" in name) reads += reads.map { it + 1 }
    if (opcode.setsWideRegister()) writes += writes.map { it + 1 }
    return reads to writes
}

/**
 * Null when no path from [start] reads any of [registers] before writing it (they hold nothing live at
 * [start]), otherwise the reason. Follows branches and, for every instruction inside a try block, its
 * handler. Fails closed on switches and on branches whose target is not in the method.
 */
private fun MutableMethod.lockDeadAt(start: Int, registers: Set<Int>): String? {
    val implementation = implementation ?: return "no code"
    val instructions = implementation.instructions.toList()
    val tries = implementation.tryBlocks.map { block ->
        Triple(block.start.location.index, block.end.location.index, block.exceptionHandler.getHandler().location.index)
    }
    val seen = HashSet<Pair<Int, Set<Int>>>()
    val pending = ArrayDeque(listOf(start to registers))
    while (pending.isNotEmpty()) {
        var (index, left) = pending.removeLast()
        while (left.isNotEmpty() && seen.add(index to left)) {
            val instruction = instructions.getOrNull(index) ?: return "path falls off the end at $index"
            tries.filter { (from, to, _) -> index in from until to }.forEach { (_, _, handler) ->
                pending.addLast(handler to left)
            }
            val (reads, writes) = instruction.lockReadsAndWrites()
            reads.firstOrNull { it in left }?.let { return "v$it read at $index (${instruction.opcode})" }
            left = left - writes
            val opcode = instruction.opcode
            if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) return "switch at $index"
            if (opcode in LOCK_END_OPCODES) break
            if (instruction is BuilderOffsetInstruction) {
                val target = instructions.indexOfFirst { it === instruction.target.location.instruction }
                if (target < 0) return "branch at $index leaves the method"
                if (opcode in LOCK_UNCONDITIONAL_GOTOS) {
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

/** Calls [hook] with `this` right after the method's `super` call; p0 may sit above register 15, hence the range form. */
private fun hookAfterSuper(method: MutableMethod, hook: String) {
    val instructions = method.implementation!!.instructions.toList()
    val superIndex = instructions.indexOfFirst {
        val called = (it as? ReferenceInstruction)?.reference as? MethodReference
        (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) && called != null && called.returnType == method.returnType &&
            called.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }
    check(superIndex >= 0) { "${method.name}: super call not found" }
    method.addInstructions(superIndex + 1, "invoke-static/range {p0 .. p0}, $hook")
}

@Suppress("unused")
val lockChatsPatch = patch(
    name = "Lock chats",
    description = "Lock individual chats behind your fingerprint or screen lock. Locked chats open only after " +
        "you authenticate, and stay open until you leave the app or turn the screen off (optionally a few " +
        "minutes longer). Adds a Lock chat row to chat info and a Locked chats list to Nezumi's Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))

    dependsOn(chatInfoRowsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.LOCK_CHATS)

        // ---------- ChatView gate ----------
        check(ChatViewCreateFingerprint.matchAll(1..1).size == 1)
        val create = ChatViewCreateFingerprint.method
        hookAfterSuper(create, "$CHAT_LOCK->onChatCreate(Ljava/lang/Object;)V")
        registerHooks(PatchId.LOCK_CHATS, create)

        check(ChatViewResumeFingerprint.matchAll(1..1).size == 1)
        val resume = ChatViewResumeFingerprint.method
        hookAfterSuper(resume, "$CHAT_LOCK->onChatResume(Ljava/lang/Object;)V")
        registerHooks(PatchId.LOCK_CHATS, resume)

        // ---------- session tracking (background / screen off), after everything else in attachBaseContext ----------
        val attach = mainApplicationAttachBaseContext()
        val attachReturn = attach.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(attachReturn > attachBaseContextSuperIndex(attach))
        attach.addInstructions(attachReturn, "invoke-static {p0}, $CHAT_LOCK->install(Landroid/content/Context;)V")
        registerTouched(PatchId.LOCK_CHATS, attach)

        // ---------- 1a. system notifications: mask just before psh.d(id, notification) posts them ----------
        check(LockNotificationPostFingerprint.matchAll(1..1).size == 1)
        val post = LockNotificationPostFingerprint.method
        val postCode = post.implementation!!.instructions.toList()
        val notifyIndices = postCode.indices.filter { index ->
            val call = postCode[index].lockMethodReference
            (postCode[index].opcode == Opcode.INVOKE_VIRTUAL || postCode[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                call != null && call.returnType == "V" &&
                call.parameterTypes.map { it.toString() } == listOf("I", "Landroid/app/Notification;") &&
                call.definingClass != "Landroid/app/NotificationManager;"
        }
        check(notifyIndices.size == 1) { "mcu.f: expected one notification post call, found ${notifyIndices.size}" }
        val notifyIndex = notifyIndices.single()
        val notifyCall = postCode[notifyIndex]
        val notificationRegister = when (notifyCall) {
            is FiveRegisterInstruction -> { check(notifyCall.registerCount == 3); notifyCall.registerE }
            is RegisterRangeInstruction -> { check(notifyCall.registerCount == 3); notifyCall.startRegister + 2 }
            else -> error("mcu.f: unexpected post call shape")
        }
        post.addInstructions(notifyIndex,
            if (notificationRegister < 16) "invoke-static {v$notificationRegister}, $LOCK_HOOKS->maskNotification(Landroid/app/Notification;)V"
            else "invoke-static/range {v$notificationRegister .. v$notificationRegister}, $LOCK_HOOKS->maskNotification(Landroid/app/Notification;)V")
        registerHooks(PatchId.LOCK_CHATS, post)

        // ---------- 1b. in-app banner: replace the message text of the chat branch ----------
        check(LockBannerFingerprint.matchAll(1..1).size == 1)
        val banner = LockBannerFingerprint.method
        val bannerCode = banner.implementation!!.instructions.toList()
        val bannerSites = bannerCode.indices.filter { index ->
            val call = bannerCode[index].lockMethodReference
            val read = bannerCode.getOrNull(index - 1)?.lockFieldReference
            bannerCode[index].opcode == Opcode.INVOKE_STATIC && call != null && call.returnType == LOCK_STRING &&
                call.parameterTypes.map { it.toString() } == listOf(LOCK_STRING) &&
                bannerCode[index - 1].opcode == Opcode.IGET_OBJECT && read != null &&
                read.definingClass == LOCK_CONTACT_PROFILE && read.type == LOCK_STRING && read.name == "C" &&
                bannerCode.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }
        check(bannerSites.size == 1) { "qwc: expected one ga20.x(contactProfile.C) site, found ${bannerSites.size}" }
        val bannerIndex = bannerSites.single()
        val profileRegister = (bannerCode[bannerIndex - 1] as TwoRegisterInstruction).registerB
        val textRegister = (bannerCode[bannerIndex + 1] as OneRegisterInstruction).registerA
        check(profileRegister < 16 && textRegister < 16 && profileRegister != textRegister)
        banner.addInstructions(bannerIndex + 2, """
            invoke-static {v$profileRegister, v$textRegister}, $LOCK_HOOKS->maskBanner(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$textRegister
        """.trimIndent())
        registerHooks(PatchId.LOCK_CHATS, banner)

        // ---------- 2. Messages tab: preview of the row ----------
        check(LockMessageRowFingerprint.matchAll(1..1).size == 1)
        val row = LockMessageRowFingerprint.method
        val rowClass = row.definingClass
        val modelType = row.parameterTypes[0].toString()
        val rowCode = row.implementation!!.instructions.toList()
        check(row.implementation!!.registerCount == 4) { "TabMsgCommonItemModuleView.N frame changed" }
        val listItemField = rowCode.mapNotNull { it.lockFieldReference }.first { it.definingClass == rowClass }
        val listItemType = listItemField.type
        // The conversation id: the model's no-argument String getter that N itself calls first.
        val threadGetter = rowCode.mapNotNull { it.lockMethodReference }.first {
            it.definingClass == modelType && it.returnType == LOCK_STRING && it.parameterTypes.isEmpty()
        }
        // The preview text view of the list item is the only list item field that a (model, Z) binder of the
        // row class reads (R colours it); the setter is the list item method that starts by reading that field.
        val rowClassDef = classDefBy(rowClass)
        val previewFields = rowClassDef.methods.filter {
            it.name != "N" && it.parameterTypes.map { type -> type.toString() } == listOf(modelType, "Z")
        }.flatMap { method ->
            method.implementation?.instructions?.toList().orEmpty().mapNotNull { it.lockFieldReference }
        }.filter { it.definingClass == listItemType }.map { it.toString() }.toSet()
        check(previewFields.size == 1) { "Messages row: preview field not identified: $previewFields" }
        val previewSetter = classDefBy(listItemType).methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;") &&
                AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.implementation?.instructions?.firstOrNull { it.opcode == Opcode.IGET_OBJECT }
                    ?.lockFieldReference?.toString() == previewFields.single()
        }
        check(previewSetter.size == 1) { "Messages row: preview setter not identified (${previewSetter.size})" }
        // The method reuses its own registers for the tail (`this.f361v.W1.o0(...)` overwrites p0), so the hook
        // goes right before the first read of the list item field, once the binders have run: p0 (row) and p1
        // (model) are still intact there, v0 and p2 (the int) are dead.
        val rowInsert = rowCode.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.lockFieldReference == listItemField }
        check(rowInsert > 0) { "Messages row: list item read not found" }
        val rowFrame = row.implementation!!.registerCount
        val rowThis = rowFrame - 3
        val rowModel = rowFrame - 2
        check((0 until rowInsert).none { index ->
            rowCode[index].lockReadsAndWrites().second.any { it == rowThis || it == rowModel }
        }) { "Messages row: this / model are rewritten before the binders finish" }
        row.lockDeadAt(rowInsert, setOf(0, rowFrame - 1))?.let { error("Messages row: scratch registers are live: $it") }
        row.addInstructionsWithLabels(rowInsert, """
            invoke-virtual {p1}, $modelType->${threadGetter.name}()$LOCK_STRING
            move-result-object v0
            invoke-static {v0}, $LOCK_HOOKS->previewMask(Ljava/lang/String;)Ljava/lang/CharSequence;
            move-result-object v0
            if-eqz v0, :nezumi_lock_row_done
            iget-object p2, p0, $rowClass->${listItemField.name}:$listItemType
            invoke-virtual {p2, v0}, $listItemType->${previewSetter.single().name}(Ljava/lang/CharSequence;)V
        """.trimIndent(), ExternalLabel("nezumi_lock_row_done", rowCode[rowInsert]))
        registerHooks(PatchId.LOCK_CHATS, row)

        // ---------- 3. Global search: no message hits of hidden chats ----------
        check(LockMessageSearchFingerprint.matchAll(1..1).size == 1)
        val searchResultType = LockMessageSearchFingerprint.method.returnType
        val searchResult = mutableClassDefBy(searchResultType)
        val searchResultInit = searchResult.methods.single {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/util/ArrayList;")
        }
        searchResultInit.addInstructions(0, "invoke-static/range {p1 .. p1}, $LOCK_HOOKS->filterSearchHits(Ljava/util/ArrayList;)V")
        registerHooks(PatchId.LOCK_CHATS, searchResultInit)

        // ---------- 4. Popups that skip the ChatView ----------
        check(LockMessagePopupIntentFingerprint.matchAll(1..1).size == 1)
        val messagePopup = LockMessagePopupIntentFingerprint.method
        messagePopup.addInstructions(0, "invoke-static/range {p0 .. p0}, $LOCK_HOOKS->filterMessagePopups(Landroid/app/Activity;)V")
        registerHooks(PatchId.LOCK_CHATS, messagePopup)

        check(LockRetryPopupCreateFingerprint.matchAll(1..1).size == 1)
        val retryPopup = LockRetryPopupCreateFingerprint.method
        retryPopup.addInstructions(0, "invoke-static/range {p0 .. p0}, $LOCK_HOOKS->guardRetryPopup(Landroid/app/Activity;)V")
        registerHooks(PatchId.LOCK_CHATS, retryPopup)

        // ---------- 5. Share sheet: authenticate before sending to a locked chat ----------
        check(LockShareSendFingerprint.matchAll(1..1).size == 1)
        val shareSend = LockShareSendFingerprint.method
        val shareSendImpl = shareSend.implementation!!
        // Two parameter registers (this, message); the locals are all dead at entry.
        check(shareSendImpl.registerCount >= 3)
        shareSend.lockDeadAt(0, setOf(0))?.let { error("ShareView.U7 scratch register is live at entry: $it") }
        shareSend.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p1}, $LOCK_HOOKS->guardShareSend(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :nezumi_lock_send
            return-void
        """.trimIndent(), ExternalLabel("nezumi_lock_send", shareSendImpl.instructions.first()))
        registerHooks(PatchId.LOCK_CHATS, shareSend)

        // "Lock chat" row in the conversation's ChatInfo list (shared rows hook).
        registerChatInfoRowFeature(PatchId.LOCK_CHATS, LOCK_CHAT_ROW)

        // Locked chats list and grace period in Nezumi's Settings.
        attachNezumiSettings("attachLockedChats")
    }
}
