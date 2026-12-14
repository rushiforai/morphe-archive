package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Notification keyword filter: a notification whose content contains one of the user's keywords is not
// shown. Four hooks, all gated by the extension (switch on and at least one keyword):
//  1. Chat (primary), q44.f right after the p44 holder is built: on a match (and not a mention of me)
//     jump to the native "no notification" tail, skipping chat head, in-app banner and system notification.
//  2. Chat (fallback), fj.b right after the rendered preview: on a match return before anything is posted
//     or updated (covers the og1 and refresh paths that do not go through q44.f).
//  3. System (non-chat), mcu.f at the start: on a match return before NotificationManager.notify.
//  4. Firebase self-displayed notifications, dq7.e0 after the gcm.n.body read: on a match report the
//     message as handled without displaying it.
// Every Zalo reference is resolved at execute time from strings, SDK types and the p44 holder layout.

private const val CONTACT_PROFILE = "Lcom/zing/zalo/control/ContactProfile;"
private const val STRING = "Ljava/lang/String;"

// Chat-notification entry (q44.f(ContactProfile, vv3, Z, Z)V). Mute @All and Hide OA accounts hook the
// same method, so every index is re-scanned at execute time instead of reusing match indices.
private object KeywordChatEntryFingerprint : Fingerprint(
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
private object KeywordHolderToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("InputDataHolder(isOffNotiSetting="),
        string(", isAllowedByMuteMentionException="),
    ),
)

// fj.b "pushNotifMsg" (ContactProfile, vv3, p44, I, Z, String, Z)V. Its first static call taking one
// object and returning String is shz.o(vv3), the rendered preview (p2 is above v15, hence /range).
private object KeywordChatPushFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(CONTACT_PROFILE, "L", "L", "I", "Z", STRING, "Z"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, parameters = listOf("L"), returnType = STRING),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
        string("pushNotifMsgWhileMuting: muteDefault="),
        string("pushNotifMsg messageId="),
    ),
)

// mcu.f(int id, Notification, kbu): every app notification is posted through it. The first no-arg
// String getter after "uid_changed" is kbu.Q(), the notification type.
private object KeywordNotificationPostFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "Landroid/app/Notification;", "L"),
    filters = listOf(
        string("notify_skipped"),
        string("uid_changed"),
        methodCall(returnType = STRING, parameters = emptyList()),
        string("com.zing.zalo.intent.action.DELETE_NOTIFICATION"),
        string("EXTRA_DATA_WRAP_NOTIFICATION_PENDING_INTENT"),
    ),
)

// Firebase DisplayNotification.handleNotification (R8-merged, dq7.e0()Z): NotificationParams
// .getLocalizationAwareString(res, pkg, "gcm.n.body") then its result. Not matched by class name.
private object FcmDisplayNotificationFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    filters = listOf(
        string("gcm.n.noui"),
        string("gcm.n.body"),
        methodCall(
            parameters = listOf("Landroid/content/res/Resources;", STRING, STRING),
            returnType = STRING,
            location = InstructionLocation.MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
        string("FCM-Notification:"),
    ),
)

private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private val Instruction.stringValue get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private val END_OPCODES = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
)
private val UNCONDITIONAL_GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/** Registers an instruction reads and writes. Wide-looking opcodes also count the high half as read. */
private fun Instruction.readsAndWrites(): Pair<Set<Int>, Set<Int>> {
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
private fun MutableMethod.deadAt(start: Int, registers: Set<Int>): String? {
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
            val (reads, writes) = instruction.readsAndWrites()
            reads.firstOrNull { it in left }?.let { return "v$it read at $index (${instruction.opcode})" }
            left = left - writes
            val opcode = instruction.opcode
            if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) return "switch at $index"
            if (opcode in END_OPCODES) break
            if (instruction is BuilderOffsetInstruction) {
                val target = instructions.indexOfFirst { it === instruction.target.location.instruction }
                if (target < 0) return "branch at $index leaves the method"
                if (opcode in UNCONDITIONAL_GOTOS) {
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

/** Null when none of [registers] is read before being written from [start] on (see [deadAt]). */
internal fun MutableMethod.registerDeadAt(start: Int, registers: Set<Int>): String? = deadAt(start, registers)

@Suppress("unused")
val notificationKeywordFilterPatch = patch(
    name = "Notification keyword filter",
    description = "Hides notifications whose content contains one of your keywords. Messages that mention you " +
        "are still notified. Keywords are set in Nezumi Settings.",
    default = false,
) {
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
        registerApplied(PatchId.NOTIFICATION_KEYWORD_FILTER)

        // p44 holder fields, in toString order: isOffNotiSetting, isMentionMe, isMentionAll, isMutedChat,
        // isAllowedByMuteMentionException, isStranger, isHiddenChat. Cross-checked against <init> iput order.
        check(KeywordHolderToStringFingerprint.matchAll(1..1).size == 1)
        val holderClass = KeywordHolderToStringFingerprint.originalClassDef
        val holderFields = KeywordHolderToStringFingerprint.originalMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_BOOLEAN }.map { it.fieldReference!! }
        check(holderFields.size == 7 && holderFields.all { it.definingClass == holderClass.type && it.type == "Z" })
        val holderInit = holderClass.methods.single {
            it.name == "<init>" && it.parameterTypes.size == 7 && it.parameterTypes.all { type -> type == "Z" }
        }
        val initFields = holderInit.implementation!!.instructions
            .filter { it.opcode == Opcode.IPUT_BOOLEAN }.map { it.fieldReference!!.toString() }
        check(initFields == holderFields.map { it.toString() }) { "p44 toString and constructor field order differ" }
        val mentionMe = holderFields[1]

        // ---- 1. Chat (primary): q44.f right after the holder builder ----
        check(KeywordChatEntryFingerprint.matchAll(1..1).size == 1)
        val entry = KeywordChatEntryFingerprint.method
        val messageType = entry.parameterTypes[1].toString()
        check(entry.implementation!!.registerCount == 14) { "q44.f frame changed" }

        val entryInstructions = entry.implementation!!.instructions.toList()
        val builderIndices = entryInstructions.indices.filter { index ->
            val call = entryInstructions[index].methodReference
            entryInstructions[index].opcode == Opcode.INVOKE_STATIC && call != null &&
                call.returnType == holderClass.type &&
                call.parameterTypes.map { it.toString() }.let { it.size == 3 && it[0] == CONTACT_PROFILE && it[1] == messageType }
        }
        check(builderIndices.size == 1) { "Expected one notification holder builder call" }
        val builderIndex = builderIndices.single()
        val builderCall = entryInstructions[builderIndex] as FiveRegisterInstruction
        val messageRegister = builderCall.registerD
        val holderResult = entryInstructions[builderIndex + 1]
        check(holderResult.opcode == Opcode.MOVE_RESULT_OBJECT)
        val holderRegister = (holderResult as OneRegisterInstruction).registerA

        // Skip target: where the canEnterNotificationFlow result branches when it is false (qph.s()V, the
        // native "no notification" tail).
        val gateIndices = entryInstructions.indices.filter { index ->
            val call = entryInstructions[index].methodReference
            index > builderIndex && entryInstructions[index].opcode == Opcode.INVOKE_VIRTUAL && call != null &&
                call.returnType == "Z" &&
                call.parameterTypes.map { it.toString() } == listOf(messageType, holderClass.type)
        }
        check(gateIndices.size == 1) { "Expected one canEnterNotificationFlow call" }
        val gateIndex = gateIndices.single()
        check(entryInstructions[gateIndex + 1].opcode == Opcode.MOVE_RESULT)
        val gateBranch = entryInstructions[gateIndex + 2]
        check(gateBranch.opcode == Opcode.IF_EQZ)
        val skip = (gateBranch as BuilderOffsetInstruction).target.location.instruction!!
        check(skip.opcode == Opcode.INVOKE_VIRTUAL && skip.methodReference!!.returnType == "V")

        // The message's notifyTxt getter (vv3.H1): the field stored right after the "notifyTxt" JSON read,
        // returned by a two-instruction no-arg getter.
        val messageClass = classDefBy(messageType)
        val notifyTxtFields = messageClass.methods.flatMap { method ->
            val code = method.implementation?.instructions?.toList() ?: return@flatMap emptyList()
            code.indices.filter { code[it].stringValue == "notifyTxt" }.mapNotNull { stringIndex ->
                code.drop(stringIndex + 1).take(4).firstOrNull { it.opcode == Opcode.IPUT_OBJECT }?.fieldReference
            }
        }.filter { it.definingClass == messageType && it.type == STRING }.map { it.toString() }.toSet()
        check(notifyTxtFields.size == 1) { "notifyTxt field of the message not found: $notifyTxtFields" }
        val notifyTxtGetter = messageClass.methods.single { method ->
            val code = method.implementation?.instructions?.toList() ?: return@single false
            method.parameterTypes.isEmpty() && method.returnType == STRING &&
                !AccessFlags.STATIC.isSet(method.accessFlags) && code.size == 2 &&
                code[0].opcode == Opcode.IGET_OBJECT && code[0].fieldReference.toString() == notifyTxtFields.single() &&
                code[1].opcode == Opcode.RETURN_OBJECT
        }
        val notifyTxt = "$messageType->${notifyTxtGetter.name}()$STRING"

        // ---- 2. Chat (fallback) fingerprint, also the source of shz.o ----
        check(KeywordChatPushFingerprint.matchAll(1..1).size == 1)
        val push = KeywordChatPushFingerprint.method
        check(push.parameterTypes[1].toString() == messageType && push.parameterTypes[2].toString() == holderClass.type) {
            "fj.b parameters are not (profile, message, holder, ...)"
        }
        val previewCall = KeywordChatPushFingerprint.instructionMatches[0].instruction.methodReference!!
        check(previewCall.parameterTypes.map { it.toString() } == listOf(messageType) && previewCall.returnType == STRING) {
            "Preview renderer is not (message)String: $previewCall"
        }
        val preview = previewCall.toString()

        // Primary gate. v6/v8 are dead from here on every path (including both catch handlers); Mute @All
        // uses v1/v2 at the same spot, so the two gates never share scratch registers.
        val chatScratchA = 6
        val chatScratchB = 8
        val chatRegisters = listOf(chatScratchA, chatScratchB, messageRegister, holderRegister)
        check(chatRegisters.all { it < 16 } && chatRegisters.toSet().size == chatRegisters.size)
        val chatInsert = builderIndex + 2
        entry.deadAt(chatInsert, setOf(chatScratchA, chatScratchB))?.let {
            error("q44.f scratch registers are live at the keyword gate: $it")
        }
        // Continue target is whatever sits here now (the native chat-head read, or Mute @All's gate when it
        // was applied first), so both gates run in either patch order and both skip to the same tail.
        entry.addInstructionsWithLabels(chatInsert, """
            invoke-static {}, $NOTIFICATION_KEYWORD_FILTER->isEnabled()Z
            move-result v$chatScratchA
            if-eqz v$chatScratchA, :nezumi_kw_continue
            iget-boolean v$chatScratchA, v$holderRegister, $mentionMe
            if-nez v$chatScratchA, :nezumi_kw_continue
            invoke-static {v$messageRegister}, $preview
            move-result-object v$chatScratchA
            invoke-virtual {v$messageRegister}, $notifyTxt
            move-result-object v$chatScratchB
            invoke-static {v$chatScratchA, v$chatScratchB}, $NOTIFICATION_KEYWORD_FILTER->shouldSuppressChat(Ljava/lang/String;Ljava/lang/String;)Z
            move-result v$chatScratchA
            if-nez v$chatScratchA, :nezumi_kw_skip
        """.trimIndent(),
            ExternalLabel("nezumi_kw_continue", entryInstructions[chatInsert]),
            ExternalLabel("nezumi_kw_skip", skip),
        )

        // ---- 2. Chat (fallback): fj.b right after the preview is rendered ----
        // @me comes from the message itself (vv3.P3): the getter o44.a passes as the holder's isMentionMe.
        val builderRef = builderCall.methodReference!!
        val builderMethod = classDefBy(builderRef.definingClass).methods.single {
            it.name == builderRef.name && it.returnType == builderRef.returnType &&
                it.parameterTypes.map { type -> type.toString() } == builderRef.parameterTypes.map { type -> type.toString() }
        }
        val builderCode = builderMethod.implementation!!.instructions.toList()
        val holderNew = builderCode.single {
            it.opcode == Opcode.INVOKE_DIRECT_RANGE && it.methodReference?.definingClass == holderClass.type &&
                it.methodReference?.name == "<init>" && it.methodReference?.parameterTypes?.size == 7
        } as RegisterRangeInstruction
        // Range is (holder, a, b, ...): the isMentionMe argument is the third register.
        val mentionMeArgument = holderNew.startRegister + 2
        val mentionMeWrites = builderCode.indices.filter { index ->
            mentionMeArgument in builderCode[index].readsAndWrites().second
        }
        check(mentionMeWrites.size == 1 && builderCode[mentionMeWrites.single()].opcode == Opcode.MOVE_RESULT) {
            "isMentionMe argument of the holder is not a single getter result"
        }
        val mentionMeCall = builderCode[mentionMeWrites.single() - 1]
        val mentionMeGetter = mentionMeCall.methodReference!!
        check(mentionMeCall.opcode == Opcode.INVOKE_VIRTUAL && mentionMeGetter.definingClass == messageType &&
            mentionMeGetter.returnType == "Z" && mentionMeGetter.parameterTypes.isEmpty()) {
            "isMentionMe does not come from a message getter: $mentionMeGetter"
        }

        val pushImplementation = push.implementation!!
        check(pushImplementation.registerCount == 39) { "fj.b frame changed" }
        val previewMatch = KeywordChatPushFingerprint.instructionMatches[1]
        val previewRegister = (previewMatch.instruction as OneRegisterInstruction).registerA
        val pushInsert = previewMatch.index + 1
        // Match indices are only reused for methods no other patch edits; still confirm they are current.
        check(pushImplementation.instructions[previewMatch.index].opcode == Opcode.MOVE_RESULT_OBJECT &&
            pushImplementation.instructions[previewMatch.index - 1].methodReference.toString() == preview) {
            "fj.b changed since it was matched"
        }
        val pushScratchA = 2
        val pushScratchB = 3
        check(listOf(previewRegister, pushScratchA, pushScratchB).toSet().size == 3 && previewRegister < 16)
        push.deadAt(pushInsert, setOf(pushScratchA, pushScratchB))?.let {
            error("fj.b scratch registers are live at the keyword gate: $it")
        }
        push.addInstructionsWithLabels(pushInsert, """
            invoke-static {}, $NOTIFICATION_KEYWORD_FILTER->isEnabled()Z
            move-result v$pushScratchA
            if-eqz v$pushScratchA, :nezumi_kw_fb_continue
            invoke-virtual/range {p2 .. p2}, $mentionMeGetter
            move-result v$pushScratchA
            if-nez v$pushScratchA, :nezumi_kw_fb_continue
            invoke-virtual/range {p2 .. p2}, $notifyTxt
            move-result-object v$pushScratchB
            invoke-static {v$previewRegister, v$pushScratchB}, $NOTIFICATION_KEYWORD_FILTER->shouldSuppressChatFallback(Ljava/lang/String;Ljava/lang/String;)Z
            move-result v$pushScratchA
            if-eqz v$pushScratchA, :nezumi_kw_fb_continue
            return-void
        """.trimIndent(), ExternalLabel("nezumi_kw_fb_continue", pushImplementation.instructions[pushInsert]))

        // ---- 3. System notifications: mcu.f at the start ----
        check(KeywordNotificationPostFingerprint.matchAll(1..1).size == 1)
        val post = KeywordNotificationPostFingerprint.method
        val builderType = post.parameterTypes[2].toString()
        val typeGetter = KeywordNotificationPostFingerprint.instructionMatches[2].instruction
        check(typeGetter.opcode == Opcode.INVOKE_VIRTUAL && typeGetter.methodReference!!.definingClass == builderType) {
            "Notification type getter is not on the notification builder: ${typeGetter.methodReference}"
        }
        val postImplementation = post.implementation!!
        // Four parameter registers on top (this, id, Notification, builder); v0/v1 are locals.
        check(postImplementation.registerCount > 6)
        post.deadAt(0, setOf(0, 1))?.let { error("mcu.f scratch registers are live at entry: $it") }
        // The label goes on the current first instruction ("Mark as read from notifications" may have put
        // its decorate call there), so the gate works in either patch order.
        post.addInstructionsWithLabels(0, """
            const/4 v1, 0x0
            if-eqz p3, :nezumi_kw_sys_type
            invoke-virtual/range {p3 .. p3}, ${typeGetter.methodReference}
            move-result-object v1
            :nezumi_kw_sys_type
            move-object/from16 v0, p2
            invoke-static {v0, v1}, $NOTIFICATION_KEYWORD_FILTER->shouldSuppressSystem(Landroid/app/Notification;Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :nezumi_kw_sys_original
            return-void
        """.trimIndent(), ExternalLabel("nezumi_kw_sys_original", postImplementation.instructions.first()))

        // ---- 4. Firebase self-displayed notifications: dq7.e0 after the gcm.n.body read ----
        check(FcmDisplayNotificationFingerprint.matchAll(1..1).size == 1)
        val fcm = FcmDisplayNotificationFingerprint.method
        val fcmInstructions = fcm.implementation!!.instructions.toList()
        val bodyMatch = FcmDisplayNotificationFingerprint.instructionMatches[3]
        val bodyRegister = (bodyMatch.instruction as OneRegisterInstruction).registerA
        val fcmInsert = bodyMatch.index + 1
        check(fcmInstructions[bodyMatch.index].opcode == Opcode.MOVE_RESULT_OBJECT &&
            fcmInstructions[bodyMatch.index - 1].methodReference?.returnType == STRING &&
            fcmInstructions[bodyMatch.index - 2].stringValue == "gcm.n.body") { "dq7.e0 changed since it was matched" }
        val isEmptyCall = fcmInstructions[fcmInsert]
        check(isEmptyCall.opcode == Opcode.INVOKE_STATIC &&
            isEmptyCall.methodReference.toString() == "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z" &&
            (isEmptyCall as FiveRegisterInstruction).registerC == bodyRegister) { "gcm.n.body is not checked with TextUtils.isEmpty" }
        val isEmptyResult = fcmInstructions[fcmInsert + 1]
        check(isEmptyResult.opcode == Opcode.MOVE_RESULT)
        val fcmScratch = (isEmptyResult as OneRegisterInstruction).registerA
        check(fcmScratch < 16 && bodyRegister < 16 && fcmScratch != bodyRegister)
        fcm.deadAt(fcmInsert, setOf(fcmScratch))?.let { error("dq7.e0 scratch register is live at the keyword gate: $it") }

        // The notification image download (Closeable, built from a URL) already started; close it on
        // suppression like the native path does before posting. Its register is the new-instance target,
        // last set to null before that and never rewritten between it and the gate.
        val imageNews = fcmInstructions.indices.filter { index ->
            val instruction = fcmInstructions[index]
            if (index >= fcmInsert || instruction.opcode != Opcode.NEW_INSTANCE) return@filter false
            val type = (instruction as ReferenceInstruction).reference.toString()
            val register = (instruction as OneRegisterInstruction).registerA
            fcmInstructions.drop(index + 1).take(4).any { next ->
                next.opcode == Opcode.INVOKE_DIRECT && next.methodReference?.definingClass == type &&
                    next.methodReference?.name == "<init>" &&
                    next.methodReference?.parameterTypes?.map { it.toString() } == listOf("Ljava/net/URL;") &&
                    (next as FiveRegisterInstruction).registerC == register
            } && classDefBy(type).interfaces.contains("Ljava/io/Closeable;")
        }
        check(imageNews.size == 1) { "Expected one Closeable image download in the FCM display method" }
        val imageNew = imageNews.single()
        val imageRegister = (fcmInstructions[imageNew] as OneRegisterInstruction).registerA
        check(imageRegister < 16 && imageRegister !in setOf(fcmScratch, bodyRegister))
        check((imageNew + 1 until fcmInsert).none { imageRegister in fcmInstructions[it].readsAndWrites().second }) {
            "Image download register is rewritten before the gcm.n.body read"
        }
        val previousWrite = (0 until imageNew).lastOrNull { imageRegister in fcmInstructions[it].readsAndWrites().second }
        check(previousWrite != null && fcmInstructions[previousWrite].opcode == Opcode.CONST_4 &&
            (fcmInstructions[previousWrite] as NarrowLiteralInstruction).narrowLiteral == 0) {
            "Image download register is not null when there is no image"
        }
        fcm.addInstructionsWithLabels(fcmInsert, """
            invoke-static {v$bodyRegister}, $NOTIFICATION_KEYWORD_FILTER->shouldSuppressFcm(Ljava/lang/String;)Z
            move-result v$fcmScratch
            if-eqz v$fcmScratch, :nezumi_kw_fcm_continue
            if-eqz v$imageRegister, :nezumi_kw_fcm_handled
            invoke-interface {v$imageRegister}, Ljava/io/Closeable;->close()V
            :nezumi_kw_fcm_handled
            const/4 v$fcmScratch, 0x1
            return v$fcmScratch
        """.trimIndent(), ExternalLabel("nezumi_kw_fcm_continue", fcmInstructions[fcmInsert]))

        registerHooks(PatchId.NOTIFICATION_KEYWORD_FILTER, entry, push, post, fcm)
        attachNezumiSettings("attachNotificationKeywordFilter")
    }
}
