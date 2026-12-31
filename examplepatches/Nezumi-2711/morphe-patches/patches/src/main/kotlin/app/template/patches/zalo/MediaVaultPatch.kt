package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ZVault: chat media (photo, video, voice, file) is backed up, encrypted, to the user's own S3
// server and shown again from there after Zalo deletes it from its servers ("rolled" media).
// Targets T1..T11 come from Zalo 26.11.01 research.
// Every obfuscated member is resolved here from the fingerprints below, never named directly.

private const val MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"
private const val ZCLOUD_ALBUM_THUMB_REQUEST =
    "Lcom/zing/zalo/data/zalocloud/zalophoto/model/ZaloPhotoGenerateAlbumVideoThumbRequest;"

/** T1, `h04.E6(ay7, Z)`: the non-video chat download dispatch; also anchors the message class. */
internal object MediaDownloadDispatchFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Z"),
    filters = listOf(
        string("chat_forward"),
        string("csc_message"),
        // S0(Boolean): the local path the dispatch checks; its result register is the restore target.
        methodCall(parameters = listOf("Ljava/lang/Boolean;"), returnType = "Ljava/lang/String;"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "ROLLED"),
        string("Check storage limit: Avail="),
        literal(2510077),
    ),
)

/** T2, `h04.D6(ay7, Z)`: the video (ZMedia) download dispatch. */
private object VideoDownloadDispatchFingerprint : Fingerprint(
    classFingerprint = MediaDownloadDispatchFingerprint,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L", "Z"),
    filters = listOf(
        string("chat_forward"),
        string("csc_message"),
        literal(2510073),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "SECTION_TYPE_INTERNAL"),
    ),
)

/** T3, `a84.l(tk7)`: the age-based rolled test (14 days, 7 days for large files). Also matches `dov.e`; filtered in execute. */
private object RolledMediaCheckFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = MESSAGE_ID),
        literal(8.64E7),
        string("ROLLED_LARGE_MEDIA_THRESHOLD_\${UserID}"),
    ),
)

/** zCloud's ZaloPhoto album-thumbnail request, the one zCloud caller of `a84.l`; kept on the real answer. */
private object ZCloudAlbumThumbFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(ZCLOUD_ALBUM_THUMB_REQUEST, "Lkotlin/coroutines/Continuation;"),
    filters = listOf(
        methodCall(name = "<init>", parameters = listOf("Z", "J", "Z", "J", MESSAGE_ID)),
        methodCall(returnType = "Z", parameters = listOf("L"), location = MatchAfterImmediately()),
    ),
)

/** T4, `h04.V(I)`: the server-error rolled test (2510077 / 1505404 / HTTP 404). */
private object ServerRolledCheckFingerprint : Fingerprint(
    classFingerprint = MediaDownloadDispatchFingerprint,
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    filters = listOf(
        methodCall(returnType = "Z", parameters = listOf("I")),
        literal(404, location = MatchAfterWithin(3)),
        fieldAccess(opcode = Opcode.IGET_WIDE),
        methodCall(returnType = "Z", parameters = listOf("I", "J")),
    ),
)

/** T5, `h04.V6(String, Z, Z, Z, Z)`: writes rolled status 6/7; backstop only. */
private object MarkRolledFingerprint : Fingerprint(
    classFingerprint = MediaDownloadDispatchFingerprint,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "Z", "Z", "Z", "Z"),
    filters = listOf(
        string("Mark ROLLED for zCloud: msg="),
        string(", status=6"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "ROLLED_DOWNLOAD"),
    ),
)

/** T7, `tbl.b(String, h04, zo)`: per-message handler for every received message batch. */
private object IncomingMessageProcessFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "L", "L"),
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        string("AUTO_MESSAGE_PARSE_BACKGROUND"),
        string("newest_theme_chat_id"),
        string("checkE2eeSessionWhenReceivedMsg missing client: threadId="),
    ),
)

/** T8/T9, static `h04.m(h04, String, Z)`: video download success; gives `i7` and the tracker `hk0.N`. */
private object VideoDownloadSuccessFingerprint : Fingerprint(
    classFingerprint = MediaDownloadDispatchFingerprint,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "Ljava/lang/String;", "Z"),
    filters = listOf(
        methodCall(parameters = listOf("Ljava/lang/String;", "Z"), returnType = "V"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "CACHE_DOWNLOAD"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "NEW_DOWNLOAD"),
        methodCall(parameters = listOf("L", "L", "Ljava/lang/String;"), returnType = "V"),
        string("gallery_save_video_detail"),
    ),
)

/** T10, `a1c.E()Z`: group-type threshold; gives the group class and its member-count field. */
private object GroupTypeThresholdFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, type = "I"),
        string("community@grouptype_threshold", location = MatchAfterImmediately()),
        literal(100, location = MatchAfterImmediately()),
    ),
)

/**
 * Static `fr4.S(fr4, zj4 row, hrs source)`: opens chat media (photo/video/file rows) in the viewer;
 * a chat video is streamed from there, never downloaded first. Evidence: zvault-video-targets.md (R1).
 */
internal object ChatMediaOpenFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "L", "L"),
    filters = listOf(
        methodCall(name = "getMessage", parameters = emptyList()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        instanceOf("Lcom/zing/zalo/ui/chat/chatrow/ChatRowVideoInline;"),
        instanceOf("Lcom/zing/zalo/ui/chat/chatrow/ChatRowVideo;"),
        instanceOf("Lcom/zing/zalo/ui/chat/chatrow/ChatRowMultiPhotos;"),
        instanceOf("Lcom/zing/zalo/ui/chat/chatrow/ChatRowVideoMask;"),
        string("medialist"),
        string("extra_enable_build_original_msg"),
    ),
)

private const val INLINE_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowVideoInline;"
private const val ZVIDEO_VIEW = "Lcom/zing/zalo/zmedia/view/ZVideoView;"
private const val MEDIA_ITEM = "Lcom/zing/zalo/mediaviewer/data/model/MediaItem;"

/**
 * `ZVideoView.n(I)`: "open video with seek position"; its one `()V` call on the view is `m()`, ZMedia's
 * open (turns the view's video model into a data source). Evidence: zvault-video-targets-3.md (Z1).
 */
private object ZVideoOpenSeekFingerprint : Fingerprint(
    definingClass = ZVIDEO_VIEW,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        string("Open video with seek pos: %d"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, definingClass = ZVIDEO_VIEW, returnType = "V", parameters = emptyList()),
    ),
)

/**
 * `fgg.b0(ggg)`: the media viewer (ChatDecorMediaViewer) prepares a video page; logs
 * "prepareVideo: msgId=". Evidence: zvault-video-targets-3.md (A1).
 */
private object ViewerVideoPrepareFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        string("MediaViewerVideoPlayer"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = MEDIA_ITEM, type = MESSAGE_ID),
        string("prepareVideo: msgId="),
    ),
)

/** `nl4.c()`: name of the background task `ChatRowVideoInline.setVideo` runs; anchors `nl4`. */
private object InlineVideoTaskNameFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("ChatRowVideoInline.setVideo")),
)

private const val ZADB = "Lcom/zing/zalo/db/zadb/Zadb;"
private const val ZDB_API_CODE = "Lcom/zing/zalo/db/zadb/wrapper/ZdbApiCode;"
private const val CORE_UTILITY = "Lcom/zing/zalocore/CoreUtility;"

/**
 * Backfill B1, static `u17.C(u17, owner, offset, limit, types, sinceTs, mask)`: media rows of one
 * conversation newer than sinceTs, `ORDER BY rowid ASC`. Evidence: zvault-backfill-targets.md.
 */
private object MessagesSinceFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "Ljava/lang/String;", "I", "I", "[J", "J", "I"),
    filters = listOf(
        string("TimeStamp > "),
        string(" WHERE ", location = MatchAfterImmediately()),
        string("MsgType"),
        string(" ORDER BY rowid ASC"),
        methodCall(definingClass = ZADB, parameters = listOf("I", "Z", "Ljava/lang/String;", "I", "I", ZDB_API_CODE)),
    ),
)

/** Backfill B2, `u17.q()`: every thread of the current user as (Integer id, Integer isGroup) pairs. */
private object ChatThreadListFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = CORE_UTILITY, type = "Ljava/lang/String;"),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "parseInt", location = MatchAfterImmediately()),
        methodCall(definingClass = ZADB, name = "getUidThreads"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(name = "<init>", parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;")),
        string("DatabaseChat"),
    ),
)

/** Message backup, `u17.S(offset, limit, newestFirst, owner)`: rows of one conversation, every type, by time. */
private object MessagePageFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "I", "Z", "Ljava/lang/String;"),
    filters = listOf(string("fromLast="), string("loadMessages->getChatContentAPI")),
)

/** `u17.e(message)`: deletes one message; every single-message delete and recall goes through it. */
private object MessageDeleteFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(methodCall(definingClass = ZADB, name = "delMsg")),
)

/** `u17.f(owner, messageIds)`: deletes several messages of one conversation. */
private object MessagesDeleteFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    filters = listOf(methodCall(definingClass = ZADB, name = "deleteMsgs")),
)

/** `u17.P(messages, mode)`: inserts several messages of one conversation. */
private object MessagesInsertFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Ljava/util/List;", "L"),
    filters = listOf(string("InsertMessage"), string("Success msgIds | ")),
)

/** `m6q.t()`: Zalo's own restore has inserted every message and refreshes the chats. */
private object RestoreDoneFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        string("SMLBackup"),
        methodCall(parameters = listOf("Z", "Z"), returnType = "V"),
        string("DURATION_TIME_RESTORE_MSG_PROCESSED"),
    ),
)

/**
 * `k6q.a()`: Zalo's own restore ends with it. Gives every conversation in the message database that is missing from
 * the conversation table, or older there, its last message.
 */
private object RebuildConversationsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("SyncHandlerThread#resetNewMessageData")),
)

/** Static `bf7.c0(owner)`: deletes a whole conversation. */
private object ThreadDeleteFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(methodCall(definingClass = ZADB, name = "deleteThread")),
)

private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun FieldReference.smali() = "$definingClass->$name:$type"
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Method.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** Registers [this] instruction reads or writes (enough for the scratch-register checks here). */
private fun Instruction.registers(): Set<Int> = buildSet {
    val instruction = this@registers
    if (instruction is RegisterRangeInstruction) addAll(instruction.startRegister until instruction.startRegister + instruction.registerCount)
    if (instruction is FiveRegisterInstruction) {
        addAll(listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF,
            instruction.registerG).take(instruction.registerCount))
    }
    if (instruction is OneRegisterInstruction) add(instruction.registerA)
    if (instruction is TwoRegisterInstruction) add(instruction.registerB)
    if (instruction is ThreeRegisterInstruction) add(instruction.registerC)
}

/** Number of registers taken by [method]'s parameters, `this` included. */
private fun parameterRegisters(method: Method): Int =
    (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
        method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2.toInt() else 1.toInt() }

/**
 * Replaces the body of the placeholder [name] in [bridge] (default `ZVaultBridge`) with [body], using [locals] local registers.
 *
 * When the stub declares a specific reference return type (e.g. `String`), [body] must not merge
 * registers of different reference types before a shared `return-object`. Older ART (Android 10)
 * does not narrow a register to null after `if-eqz`, so the merged type becomes `Object` and the
 * whole `ZVaultBridge` class is rejected. Return from each branch instead.
 */
internal fun rewriteBridge(name: String, locals: Int, body: String, bridge: String = ZVAULT_BRIDGE) {
    val stub = mutableClassDefBy(bridge).methods.single { it.name == name }
    val implementation = stub.implementation as MutableMethodImplementation
    check(implementation.tryBlocks.isEmpty()) { "$bridge.$name has try blocks" }
    val registerCount = MutableMethodImplementation::class.java.getDeclaredField("registerCount")
    registerCount.isAccessible = true
    registerCount.setInt(implementation, locals + parameterRegisters(stub))
    repeat(implementation.instructions.size) { implementation.removeInstruction(0) }
    stub.addInstructionsWithLabels(0, body.trimIndent())
}

/** Register number of parameter [index] (0 = `this` for instance methods). */
private fun parameterRegister(method: MutableMethod, index: Int): Int =
    method.implementation!!.registerCount - parameterRegisters(method) + index

/** Calls [hook], a static `(Object)V`, with every chat message new from the network; returns the hooked method. */
internal fun hookIncomingMessage(hook: String): MutableMethod {
    check(IncomingMessageProcessFingerprint.matchAll(1..1).size == 1)
    val incoming = IncomingMessageProcessFingerprint.method
    val instructions = incoming.implementation!!.instructions.toList()
    val messageParameter = parameterRegister(incoming, 2)
    val messageCopy = instructions.take(4).single {
        it.opcode == Opcode.MOVE_OBJECT_FROM16 && (it as TwoRegisterInstruction).registerB == messageParameter
    }
    val messageRegister = (messageCopy as TwoRegisterInstruction).registerA
    // Right after `if-eqz (source instanceof NewMessage)`.
    val newMessageBranch = IncomingMessageProcessFingerprint.instructionMatches[1].index
    check(messageRegister < 16)
    (instructions.indexOf(messageCopy) + 1..newMessageBranch).forEach { index ->
        val instruction = instructions[index]
        check(!(instruction.opcode.setsRegister() && instruction is OneRegisterInstruction &&
            instruction.registerA == messageRegister)) { "xvk.b overwrites the message register at $index" }
    }
    incoming.addInstructions(newMessageBranch + 1, "invoke-static {v$messageRegister}, $hook")
    return incoming
}

/** Declares the extension's upload JobService, so the queue runs while Zalo's process is dead. */
private val vaultJobServicePatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0)
            val service = document.createElement("service")
            service.setAttribute("android:name", ZVAULT_JOB_SERVICE_CLASS)
            service.setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
            service.setAttribute("android:exported", "false")
            application.appendChild(service)
        }
    }
}

@Suppress("unused")
val mediaVaultPatch = patch(
    name = "Chat File Keeper",
    description = "Experimental. Backs up chat media and files, encrypted, to your own S3 server and shows them again after Zalo deletes them. Requires S3 setup.",
    default = false,
) {
    category("Backup & export")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, vaultJobServicePatch, chatInfoRowsPatch, myDocumentsExpiryPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CHAT_FILE_KEEPER)

        // ---------- resolve Zalo's members ----------
        check(MediaDownloadDispatchFingerprint.matchAll(1..1).size == 1)
        val dispatch = MediaDownloadDispatchFingerprint.method
        val message = dispatch.definingClass
        val request = dispatch.parameterTypes[0].toString()
        check(request.startsWith("L") && dispatch.parameterTypes[1].toString() == "Z")
        val dispatchRef = dispatch.smali()

        val dispatchMatches = MediaDownloadDispatchFingerprint.instructionMatches
        val pathCall = dispatchMatches[2]
        val pathMethod = pathCall.instruction.methodRef()!!
        check(pathMethod.definingClass == message) { "S0 is not on the message class" }
        val rolledIndex = dispatchMatches[3].index

        check(VideoDownloadDispatchFingerprint.matchAll(1..1).size == 1)
        val videoDispatch = VideoDownloadDispatchFingerprint.method
        check(videoDispatch.parameterTypes.map { it.toString() } == listOf(request, "Z"))

        // a84.k: the invoke-static (message)Z right before `if-eqz` + `sget-object ROLLED` in E6.
        val dispatchInstructions = dispatch.implementation!!.instructions.toList()
        val ageCheckCall = dispatchInstructions[rolledIndex - 3]
        val ageCheck = ageCheckCall.methodRef()
        check(ageCheckCall.opcode == Opcode.INVOKE_STATIC && ageCheck != null &&
            ageCheck.parameterTypes.map { it.toString() } == listOf(message) && ageCheck.returnType == "Z") {
            "a84.k call not found before ROLLED"
        }
        check(dispatchInstructions[rolledIndex - 1].opcode == Opcode.IF_EQZ)

        // a84.l shares its class with a84.k. 26.11.01 has a second match, dov.e(message), which takes the
        // message itself rather than a request object; both filters exclude it.
        val rolledMatch = RolledMediaCheckFingerprint.matchAll(1..4).filter {
            it.originalMethod.definingClass == ageCheck.definingClass &&
                it.originalMethod.parameterTypes[0].toString() != message
        }
        check(rolledMatch.size == 1) { "Expected one a84.l in ${ageCheck.definingClass}, found ${rolledMatch.size}" }
        val rolledCheck = rolledMatch.single().method
        val rolledRequest = rolledCheck.parameterTypes[0].toString()
        val rolledRequestMessageId = rolledMatch.single().instructionMatches[0].instruction.fieldRef()!!
        check(rolledRequestMessageId.definingClass == rolledRequest && rolledRequestMessageId.type == MESSAGE_ID)

        // Threshold reads in a84.l: the const-string of the large-media key, then
        // k9o.c(String)String (key for the user) and avj.r(I, String, Z)I (stored value or fallback).
        val rolledInstructions = rolledMatch.single().originalMethod.implementation!!.instructions.toList()
        val thresholdKeyIndex = rolledInstructions.indexOfFirst {
            (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((it as ReferenceInstruction).reference as StringReference).string == "ROLLED_LARGE_MEDIA_THRESHOLD_\${UserID}"
        }
        check(thresholdKeyIndex >= 0) { "rolled threshold key not found in a84.l" }
        val thresholdKeyCall = rolledInstructions[thresholdKeyIndex + 1].methodRef()
        check(rolledInstructions[thresholdKeyIndex + 1].opcode == Opcode.INVOKE_STATIC && thresholdKeyCall != null &&
            thresholdKeyCall.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
            thresholdKeyCall.returnType == "Ljava/lang/String;") { "k9o.c not right after the threshold key" }
        val thresholdRead = rolledInstructions.drop(thresholdKeyIndex + 2).take(6).firstNotNullOfOrNull { instruction ->
            instruction.methodRef()?.takeIf {
                instruction.opcode == Opcode.INVOKE_STATIC && it.returnType == "I" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("I", "Ljava/lang/String;", "Z")
            }
        }
        check(thresholdRead != null) { "avj.r not found after the threshold key" }

        // Message fields.
        val messageClass = classDefBy(message)
        val messageIdField = messageClass.fields.filter { it.type == MESSAGE_ID && !AccessFlags.STATIC.isSet(it.accessFlags) }
        check(messageIdField.size == 1) { "Expected one MessageId field in $message" }
        val messageIdRef = "$message->${messageIdField.single().name}:$MESSAGE_ID"
        val downloadingField = dispatchInstructions.drop(pathCall.index).firstNotNullOf { instruction ->
            instruction.fieldRef()?.takeIf {
                instruction.opcode == Opcode.IGET_OBJECT && it.definingClass == message &&
                    it.type == "Ljava/util/concurrent/atomic/AtomicBoolean;"
            }
        }
        check(ServerRolledCheckFingerprint.matchAll(1..1).size == 1)
        val timestampField = ServerRolledCheckFingerprint.instructionMatches[2].instruction.fieldRef()!!
        check(timestampField.definingClass == message && timestampField.type == "J")

        // Type field: first instance getter E6 calls after ROLLED's preamble is o4() = (p == 3 || p == 4).
        val photoTest = dispatchInstructions.subList(pathCall.index, rolledIndex).firstNotNullOf { instruction ->
            instruction.methodRef()?.takeIf {
                instruction.opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == message &&
                    it.parameterTypes.isEmpty() && it.returnType == "Z" &&
                    messageClass.methods.single { m -> m.smali() == it.smali() }.implementation!!.instructions
                        .take(4).map { i -> i.opcode } == listOf(Opcode.IGET, Opcode.CONST_4, Opcode.IF_EQ, Opcode.CONST_4)
            }
        }
        val photoTestBody = messageClass.methods.single { it.smali() == photoTest.smali() }.implementation!!.instructions.toList()
        val typeField = photoTestBody[0].fieldRef()!!
        check(typeField.definingClass == message && typeField.type == "I")
        check((photoTestBody[1] as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 3)
        check((photoTestBody[3] as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 4)

        check(VideoDownloadSuccessFingerprint.matchAll(1..1).size == 1)
        val videoSuccess = VideoDownloadSuccessFingerprint.originalMethod
        check(videoSuccess.parameterTypes.map { it.toString() } == listOf(message, "Ljava/lang/String;", "Z"))
        val saveLocalPath = VideoDownloadSuccessFingerprint.instructionMatches[0].instruction.methodRef()!!
        check(saveLocalPath.definingClass == message)
        val savedPathField = messageClass.methods.single { it.smali() == saveLocalPath.smali() }.implementation!!
            .instructions.firstNotNullOf { instruction ->
                instruction.fieldRef()?.takeIf {
                    instruction.opcode == Opcode.IPUT_OBJECT && it.definingClass == message && it.type == "Ljava/lang/String;"
                }
            }
        val tracker = VideoDownloadSuccessFingerprint.instructionMatches[3].instruction.methodRef()!!
        check(tracker.parameterTypes.first().toString() == message)
        val trackerEvent = tracker.parameterTypes[1].toString()
        check(classDefBy(trackerEvent).fields.map { it.name }.containsAll(
            listOf("NEW_DOWNLOAD", "CACHE_DOWNLOAD", "ROLLED_DOWNLOAD"))) { "Download tracker event enum changed" }

        // Request class: its constructor (mode, Z, Z) and the mode enum.
        val requestClass = classDefBy(request)
        val requestInit = requestClass.methods.single {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() }.drop(1) == listOf("Z", "Z")
        }
        val mode = requestInit.parameterTypes[0].toString()
        val modeFields = classDefBy(mode).fields.map { it.name }
        check(modeFields.containsAll(listOf("VISIBLE", "AUTO_DOWNLOAD", "DOWNLOAD_TO_FORWARD_ZCLOUD", "RECOVER_MEDIA_Z_CLOUD"))) {
            "Download mode enum changed"
        }
        val modeField = requestClass.fields.single { it.type == mode && !AccessFlags.STATIC.isSet(it.accessFlags) }

        // Message cache: xng.l(MessageId) and a static accessor of its singleton.
        val messageLoader = object : Fingerprint(
            returnType = message,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            parameters = listOf(MESSAGE_ID),
            filters = listOf(
                methodCall(parameters = listOf(MESSAGE_ID), returnType = message),
                methodCall(parameters = listOf(MESSAGE_ID), returnType = message),
            ),
        ) {}
        check(messageLoader.matchAll(1..1).size == 1)
        val loader = messageLoader.originalMethod
        val loaderOwner = loader.definingClass
        val loaderInstance = object : Fingerprint(
            returnType = loaderOwner,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            parameters = emptyList(),
            filters = listOf(
                methodCall(name = "getValue", returnType = "Ljava/lang/Object;"),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                checkCast(loaderOwner, location = MatchAfterImmediately()),
            ),
        ) {}
        val loaderGetter = loaderInstance.matchAll(1..8).first().originalMethod

        // Groups: member count field, and the cache lookup by id.
        // 26.11.01 inlines the same threshold test in other classes (e.g. rd4) reading a1c's field from
        // outside; a1c.E is the one reading its own field.
        val groupMatch = GroupTypeThresholdFingerprint.matchAll(1..8).filter {
            it.instructionMatches[0].instruction.fieldRef()!!.definingClass == it.originalMethod.definingClass
        }
        check(groupMatch.size == 1) { "Expected one jrb.E, found ${groupMatch.size}" }
        val groupClass = groupMatch.single().originalMethod.definingClass
        val memberCountField = groupMatch.single().instructionMatches[0].instruction.fieldRef()!!
        val groupLookupFingerprint = object : Fingerprint(
            returnType = groupClass,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            parameters = listOf("Ljava/lang/String;"),
            filters = listOf(
                string("group_"),
                methodCall(definingClass = "Ljava/util/Map;", name = "containsKey"),
            ),
        ) {}
        check(groupLookupFingerprint.matchAll(1..1).size == 1)
        val groupLookup = groupLookupFingerprint.originalMethod
        // Group name: Conversation.c() reads it from the group it gets via f(Z) (`a1c.c`).
        check(ConversationNameFingerprint.matchAll(1..1).size == 1)
        val conversationGroup = ConversationNameFingerprint.instructionMatches[0].instruction.methodRef()!!
        check(conversationGroup.returnType == groupClass) { "Conversation.f(Z) does not return the group class" }
        val groupNameField = ConversationNameFingerprint.originalMethod.implementation!!.instructions
            .drop(ConversationNameFingerprint.instructionMatches[1].index + 1).take(3).firstNotNullOf { instruction ->
                instruction.fieldRef()?.takeIf {
                    instruction.opcode == Opcode.IGET_OBJECT && it.definingClass == groupClass && it.type == "Ljava/lang/String;"
                }
            }

        // MessageId fields a..d in constructor order (clientMsgId, globalMsgId, ownerId, senderId).
        val messageIdInit = classDefBy(MESSAGE_ID).methods.single {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == List(4) { "Ljava/lang/String;" }
        }
        val messageIdParts = messageIdInit.implementation!!.instructions
            .filter { it.opcode == Opcode.IPUT_OBJECT }.take(4).map { it.fieldRef()!! }
        check(messageIdParts.size == 4 && messageIdParts.all { it.type == "Ljava/lang/String;" })

        // Viewer open: fr4.S(delegate, row, source), the row's getMessage(), and nog.R(message) -> source.
        check(ChatMediaOpenFingerprint.matchAll(1..1).size == 1)
        val mediaOpen = ChatMediaOpenFingerprint.method
        val mediaOpenRef = mediaOpen.smali()
        val (openDelegate, openRow, openSource) = mediaOpen.parameterTypes.map { it.toString() }
        val rowGetMessage = ChatMediaOpenFingerprint.instructionMatches[0].instruction.methodRef()!!
        check(ChatMediaOpenFingerprint.instructionMatches[0].instruction.opcode == Opcode.INVOKE_INTERFACE &&
            rowGetMessage.definingClass == openRow && rowGetMessage.returnType == message) {
            "fr4.S does not start with row.getMessage()"
        }
        val playSourceFingerprint = object : Fingerprint(
            definingClass = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowVideo;",
            returnType = "Z",
            parameters = listOf("F", "F", "I", "Landroid/view/MotionEvent;"),
            filters = listOf(
                methodCall(opcode = Opcode.INVOKE_STATIC, returnType = openSource, parameters = listOf(message)),
            ),
        ) {}
        check(playSourceFingerprint.matchAll(1..1).size == 1)
        val playSource = playSourceFingerprint.instructionMatches[0].instruction.methodRef()!!
        check(playSource.returnType == openSource && playSource.parameterTypes.map { it.toString() } == listOf(message))

        // Play source path hrs.a: the setter nog.R feeds with nog.U's result (local file or URL).
        val playSourceBody = classDefBy(playSource.definingClass).methods.single { it.smali() == playSource.smali() }
            .implementation!!.instructions.toList()
        val pickIndex = playSourceBody.indexOfFirst { instruction ->
            val ref = instruction.methodRef()
            instruction.opcode == Opcode.INVOKE_STATIC && ref != null && ref.returnType == "Ljava/lang/String;" &&
                ref.parameterTypes.map { it.toString() } == listOf(message)
        }
        check(pickIndex >= 0 && playSourceBody[pickIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT) { "nog.R source pick moved" }
        val pickRegister = (playSourceBody[pickIndex + 1] as OneRegisterInstruction).registerA
        val sourceSetter = playSourceBody.drop(pickIndex + 2).firstNotNullOf { instruction ->
            instruction.methodRef()?.takeIf {
                instruction.opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == openSource && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;") &&
                    (instruction as FiveRegisterInstruction).registerD == pickRegister
            }
        }
        val sourceSetterFirst = classDefBy(openSource).methods.single { it.smali() == sourceSetter.smali() }
            .implementation!!.instructions.first()
        check(sourceSetterFirst.opcode == Opcode.IPUT_OBJECT) { "m5s path setter changed" }
        val sourcePathField = sourceSetterFirst.fieldRef()!!
        check(sourcePathField.definingClass == openSource && sourcePathField.type == "Ljava/lang/String;")

        // Universal open (Z1): ZVideoView.m(), the `()V` call of n(I); the video model (v4v) from getVideo().
        check(ZVideoOpenSeekFingerprint.matchAll(1..1).size == 1)
        val openVideo = ZVideoOpenSeekFingerprint.originalMethod
        val openCall = ZVideoOpenSeekFingerprint.instructionMatches[1].instruction.methodRef()!!
        val getVideo = classDefBy(ZVIDEO_VIEW).methods.single { it.name == "getVideo" && it.parameterTypes.isEmpty() }
        val videoModel = getVideo.returnType
        check(videoModel.startsWith("L") && !videoModel.startsWith("Ljava/") && !videoModel.startsWith("Landroid/"))
        val getVideoBody = getVideo.implementation!!.instructions.toList()
        check(getVideoBody.size == 2 && getVideoBody[0].opcode == Opcode.IGET_OBJECT &&
            getVideoBody[1].opcode == Opcode.RETURN_OBJECT) { "ZVideoView.getVideo is not a plain getter" }
        val viewVideoField = getVideoBody[0].fieldRef()!!
        check(viewVideoField.definingClass == ZVIDEO_VIEW && viewVideoField.type == videoModel)
        val videoOpenFingerprint = object : Fingerprint(
            definingClass = ZVIDEO_VIEW,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "V",
            parameters = emptyList(),
            filters = listOf(
                fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = ZVIDEO_VIEW, name = viewVideoField.name,
                    type = videoModel),
                methodCall(definingClass = "Landroid/os/Handler;", name = "removeMessages"),
                string("null"),
                methodCall(definingClass = ZVIDEO_VIEW, returnType = "V", parameters = listOf("I", "Z", "Z")),
            ),
            custom = { method, _ -> method.name == openCall.name },
        ) {}
        check(videoOpenFingerprint.matchAll(1..1).size == 1)
        val videoOpen = videoOpenFingerprint.method
        check(videoOpen.smali() == openCall.smali()) { "n(I) does not call the matched open method" }
        val videoOpenFirst = videoOpen.implementation!!.instructions.first()
        check(videoOpenFingerprint.instructionMatches[0].index == 0 &&
            (videoOpenFirst as TwoRegisterInstruction).registerA == 0 &&
            videoOpenFirst.registerB == parameterRegister(videoOpen, 0) && parameterRegister(videoOpen, 0) < 16) {
            "ZVideoView open no longer starts with `iget-object v0, p0, a`"
        }
        // v4v fields from its JSON constructor: `const-string key; invoke opt*; move-result; iput`.
        val modelClass = classDefBy(videoModel)
        val modelInitBody = modelClass.methods.single {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == listOf("Lorg/json/JSONObject;")
        }.implementation!!.instructions.toList()
        fun modelField(key: String, put: Opcode, type: String): FieldReference {
            val keyIndexes = modelInitBody.indices.filter { index ->
                val instruction = modelInitBody[index]
                instruction.opcode == Opcode.CONST_STRING &&
                    ((instruction as ReferenceInstruction).reference as StringReference).string == key
            }
            check(keyIndexes.size == 1) { "v4v JSON key $key found ${keyIndexes.size} times" }
            val store = modelInitBody[keyIndexes.single() + 3]
            val field = store.fieldRef()
            check(store.opcode == put && field != null && field.definingClass == videoModel && field.type == type) {
                "v4v JSON key $key is not stored right after its read"
            }
            return field
        }
        val modelIdField = modelField("id", Opcode.IPUT_OBJECT, "Ljava/lang/String;")
        val modelUriField = modelField("uri", Opcode.IPUT_OBJECT, "Ljava/lang/String;")
        val modelHlsField = modelField("hls_url", Opcode.IPUT_OBJECT, "Ljava/lang/String;")
        val modelTypeField = modelField("type", Opcode.IPUT, "I")
        val modelUidField = modelField("uid", Opcode.IPUT_OBJECT, "Ljava/lang/String;")
        listOf(modelUriField, modelHlsField).forEach { ref ->
            check(!AccessFlags.FINAL.isSet(modelClass.fields.single { it.name == ref.name && it.type == ref.type }.accessFlags)) {
                "v4v.${ref.name} became final"
            }
        }

        // Viewer page (A1): fgg.b0(ggg), "prepareVideo: msgId=", hooked at index 2 with v0 = this, v1 = page.
        check(ViewerVideoPrepareFingerprint.matchAll(1..1).size == 1)
        val viewerPrepare = ViewerVideoPrepareFingerprint.method
        val viewerHolder = viewerPrepare.definingClass
        val pageType = viewerPrepare.parameterTypes[0].toString()
        val viewerInstructions = viewerPrepare.implementation!!.instructions.toList()
        listOf(0, 1).forEach { index ->
            val copy = viewerInstructions[index]
            check(copy.opcode == Opcode.MOVE_OBJECT_FROM16 && (copy as TwoRegisterInstruction).registerA == index &&
                copy.registerB == parameterRegister(viewerPrepare, index)) { "fgg.b0 prologue changed at $index" }
        }
        val pageItemField = viewerInstructions.firstNotNullOf { instruction ->
            instruction.fieldRef()?.takeIf {
                instruction.opcode == Opcode.IGET_OBJECT && it.definingClass == pageType && it.type == MEDIA_ITEM
            }
        }
        val itemMessageIdField = ViewerVideoPrepareFingerprint.instructionMatches[1].instruction.fieldRef()!!
        val mediaItemClass = classDefBy(MEDIA_ITEM)
        check(mediaItemClass.fields.count { it.type == MESSAGE_ID && !AccessFlags.STATIC.isSet(it.accessFlags) } == 1)
        val itemMessageField = mediaItemClass.fields.single { it.type == message && !AccessFlags.STATIC.isSet(it.accessFlags) }
        // Page video view: `iget-object vP, v0, fgg.<player>` then `iget-object vV, vP, <player>.<view>:ZVideoView`.
        val viewRead = viewerInstructions.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.type == ZVIDEO_VIEW
        }
        check(viewRead > 0) { "fgg.b0 no longer reads the page video view" }
        val pageViewField = viewerInstructions[viewRead].fieldRef()!!
        val playerRegister = (viewerInstructions[viewRead] as TwoRegisterInstruction).registerB
        val playerRead = viewerInstructions.subList(2, viewRead).last {
            it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == playerRegister
        }
        val pagePlayerField = playerRead.fieldRef()
        check(playerRead.opcode == Opcode.IGET_OBJECT && pagePlayerField != null &&
            pagePlayerField.definingClass == viewerHolder && pagePlayerField.type == pageViewField.definingClass &&
            (playerRead as TwoRegisterInstruction).registerB == 0) { "fgg.b0 page player read moved" }

        // Inline autoplay (I1): nl4.a(), right after `nog.R(message)`'s move-result (non-zCloud path).
        val inlineSourceFingerprint = object : Fingerprint(
            classFingerprint = InlineVideoTaskNameFingerprint,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "V",
            parameters = emptyList(),
            filters = listOf(
                methodCall(opcode = Opcode.INVOKE_STATIC, definingClass = playSource.definingClass, name = playSource.name,
                    parameters = listOf(message), returnType = openSource),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                opcode(Opcode.GOTO, MatchAfterImmediately()),
                methodCall(definingClass = INLINE_ROW, returnType = "Z", parameters = listOf(INLINE_ROW, "L", "L", "L")),
                methodCall(definingClass = "Landroid/view/View;", name = "post"),
            ),
        ) {}
        check(inlineSourceFingerprint.matchAll(1..1).size == 1)
        val inlineTask = inlineSourceFingerprint.method
        val inlineMatches = inlineSourceFingerprint.instructionMatches
        val inlineInstructions = inlineTask.implementation!!.instructions.toList()
        val inlinePick = inlineMatches[0].instruction as FiveRegisterInstruction
        check(inlinePick.registerCount == 1)
        val inlineMessageRegister = inlinePick.registerC
        val inlineSourceRegister = (inlineMatches[1].instruction as OneRegisterInstruction).registerA
        val inlineHookIndex = inlineMatches[2].index
        val inlineRowField = classDefBy(inlineTask.definingClass).fields.single {
            it.type == INLINE_ROW && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val inlineRowRead = inlineInstructions.drop(inlineHookIndex).first {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.name == inlineRowField.name &&
                it.fieldRef()?.definingClass == inlineTask.definingClass
        }
        val inlineTaskRegister = (inlineRowRead as TwoRegisterInstruction).registerB
        val inlineFirst = inlineInstructions.first()
        check(inlineFirst.opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (inlineFirst as TwoRegisterInstruction).registerA == inlineTaskRegister &&
            inlineFirst.registerB == parameterRegister(inlineTask, 0)) { "nl4.a no longer copies this first" }
        // Scratch: the join copy `move-object vX, vSource; goto` that both branches reach next writes it.
        val inlineJoins = (0 until inlineHookIndex).filter { index ->
            val instruction = inlineInstructions[index]
            instruction.opcode == Opcode.MOVE_OBJECT && (instruction as TwoRegisterInstruction).registerB == inlineSourceRegister &&
                inlineInstructions[index + 1].opcode == Opcode.GOTO
        }
        check(inlineJoins.size == 1) { "nl4.a source join moved" }
        val inlineScratch = (inlineInstructions[inlineJoins.single()] as TwoRegisterInstruction).registerA
        val inlineLive = setOf(inlineMessageRegister, inlineTaskRegister, inlineSourceRegister, inlineScratch)
        check(inlineLive.size == 4 && inlineLive.all { it < 16 })

        // Backfill (B1..B6): read the chat database for media missed while the hooks were broken.
        check(MessagesSinceFingerprint.matchAll(1..1).size == 1)
        val messagesSince = MessagesSinceFingerprint.originalMethod
        val chatDb = messagesSince.parameterTypes[0].toString()
        check(messagesSince.definingClass == chatDb) { "u17.C is not on the chat database class" }
        val sinceBody = messagesSince.implementation!!.instructions.toList()
        // Defaults mask: only bit 0x20 (sinceTs defaulted to 0) is tested, so mask 0 keeps sinceTs.
        val maskTest = sinceBody.first()
        check(maskTest.opcode == Opcode.AND_INT_LIT8 &&
            (maskTest as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral == 0x20 &&
            (maskTest as TwoRegisterInstruction).registerB ==
                messagesSince.implementation!!.registerCount - parameterRegisters(messagesSince) + 7) {
            "u17.C defaults mask changed"
        }
        // Rows become messages through uty.j(row, Z), so the list holds the same message class as E6.
        check(sinceBody.any { instruction ->
            val ref = instruction.methodRef()
            instruction.opcode == Opcode.INVOKE_STATIC && ref != null && ref.returnType == message &&
                ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == "Z"
        }) { "u17.C does not build $message rows" }

        check(ChatThreadListFingerprint.matchAll(1..1).size == 1)
        val threadList = ChatThreadListFingerprint.originalMethod
        check(threadList.definingClass == chatDb) { "u17.q is not on the chat database class" }
        val threadMatches = ChatThreadListFingerprint.instructionMatches
        val uidField = threadMatches[0].instruction.fieldRef()!!
        check(uidField.definingClass == CORE_UTILITY && uidField.type == "Ljava/lang/String;")
        // u17.q starts with its "chat DB open for this uid" gate R(); u17.C uses the same one.
        val readyCall = threadList.implementation!!.instructions.first()
        val ready = readyCall.methodRef()
        check(readyCall.opcode == Opcode.INVOKE_VIRTUAL && ready != null && ready.definingClass == chatDb &&
            ready.parameterTypes.isEmpty() && ready.returnType == "Z") { "u17.q no longer starts with R()" }
        check(sinceBody.any { it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.smali() == ready.smali() }) {
            "u17.C does not use the same ready check"
        }
        // Thread pair (Kotlin Pair): fields in constructor order, first = Integer id, second = Integer group flag.
        val pairClass = threadMatches[4].instruction.methodRef()!!.definingClass
        val pairInit = classDefBy(pairClass).methods.single {
            it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } ==
                listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
        }
        val pairFields = pairInit.implementation!!.instructions.filter { it.opcode == Opcode.IPUT_OBJECT }.map { it.fieldRef()!! }
        check(pairFields.size == 2 && pairFields.all { it.definingClass == pairClass && it.type == "Ljava/lang/Object;" } &&
            pairFields[0].name != pairFields[1].name) { "Thread pair constructor changed" }

        // B3: the chat database singleton getter (opens the database for the logged-in uid when needed).
        val chatDbGetterFingerprint = object : Fingerprint(
            returnType = chatDb,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            parameters = emptyList(),
            filters = listOf(
                methodCall(name = "getValue", returnType = "Ljava/lang/Object;"),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
                checkCast(chatDb, location = MatchAfterImmediately()),
                opcode(Opcode.MONITOR_ENTER, MatchAfterImmediately()),
            ),
        ) {}
        check(chatDbGetterFingerprint.matchAll(1..1).size == 1)
        val chatDbGetter = chatDbGetterFingerprint.originalMethod
        check(chatDbGetter.implementation!!.instructions.any {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.smali() == ready.smali()
        }) { "chat database getter does not check S()" }

        // Message backup: paged reads, the message-to-row mapper and the delete functions.
        check(MessagePageFingerprint.matchAll(1..1).size == 1)
        val messagePage = MessagePageFingerprint.originalMethod
        check(messagePage.definingClass == chatDb) { "u17.S is not on the chat database class" }
        // uty.j(row, Z), the call that turns rows into messages, names the row class.
        val rowType = sinceBody.firstNotNullOf { instruction ->
            instruction.methodRef()?.takeIf {
                instruction.opcode == Opcode.INVOKE_STATIC && it.returnType == message && it.parameterTypes.size == 2
            }
        }.parameterTypes[0].toString()
        val rowMapperFingerprint = object : Fingerprint(
            returnType = rowType,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
            parameters = listOf(message, "Ljava/lang/String;"),
        ) {}
        check(rowMapperFingerprint.matchAll(1..1).size == 1)
        val rowMapper = rowMapperFingerprint.originalMethod
        val rowClass = classDefBy(rowType)
        val rowSerializer = rowClass.methods.single { it.parameterTypes.isEmpty() && it.returnType == "[B" }
        val mapperBody = rowMapper.implementation!!.instructions.toList()
        // Longs copied straight from message to row, in order: time, h04.e2, self-destruct time (h04.B).
        val rowLongs = mapperBody.zipWithNext().filter { (read, write) ->
            read.opcode == Opcode.IGET_WIDE && read.fieldRef()!!.definingClass == message &&
                write.opcode == Opcode.IPUT_WIDE && write.fieldRef()!!.definingClass == rowType
        }.map { (read, write) -> read.fieldRef()!! to write.fieldRef()!! }
        check(rowLongs.size == 3 && rowLongs[0].first.name == timestampField.name) { "nuy.a long fields changed" }
        val rowTtl = rowLongs[2].second
        // Sent/received state: the byte after "status=" in toString(). Read mark: the byte nuy.a writes twice (1 becomes 2).
        val rowToString = rowClass.methods.single { it.name == "toString" }.implementation!!.instructions.toList()
        val statusLabel = rowToString.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "\n  status="
        }
        check(statusLabel >= 0) { "w84.toString has no status" }
        val rowStatus = rowToString.drop(statusLabel).first { it.opcode == Opcode.IGET_BYTE }.fieldRef()!!
        val rowReadMark = mapperBody.filter { it.opcode == Opcode.IPUT_BYTE && it.fieldRef()!!.definingClass == rowType }
            .groupBy { it.fieldRef()!!.name }.values.single { it.size == 2 }[0].fieldRef()!!
        check(rowReadMark.name != rowStatus.name)

        check(MessageDeleteFingerprint.matchAll(1..1).size == 1)
        val messageDelete = MessageDeleteFingerprint.method
        check(messageDelete.definingClass == chatDb && messageDelete.parameterTypes[0].toString() == message)
        check(MessagesDeleteFingerprint.matchAll(1..1).size == 1)
        val messagesDelete = MessagesDeleteFingerprint.method
        check(messagesDelete.definingClass == chatDb)
        check(ThreadDeleteFingerprint.matchAll(1..1).size == 1)
        val threadDelete = ThreadDeleteFingerprint.method

        // ---------- bridges ----------
        rewriteBridge("messageId", 1, """
            check-cast p0, $message
            iget-object v0, p0, $messageIdRef
            return-object v0
        """)
        rewriteBridge("mediaType", 1, """
            check-cast p0, $message
            iget v0, p0, ${typeField.smali()}
            return v0
        """)
        rewriteBridge("timestamp", 2, """
            check-cast p0, $message
            iget-wide v0, p0, ${timestampField.smali()}
            return-wide v0
        """)
        rewriteBridge("downloadPath", 1, """
            check-cast p0, $message
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-virtual {p0, v0}, ${pathMethod.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("savedPath", 1, """
            check-cast p0, $message
            iget-object v0, p0, ${savedPathField.smali()}
            return-object v0
        """)
        rewriteBridge("isDownloading", 1, """
            check-cast p0, $message
            iget-object v0, p0, ${downloadingField.smali()}
            invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z
            move-result v0
            return v0
        """)
        rewriteBridge("rolledByAge", 1, """
            check-cast p0, $message
            invoke-static {p0}, ${ageCheck.smali()}
            move-result v0
            return v0
        """)
        rewriteBridge("rolledByAgeRequest", 1, """
            check-cast p0, $rolledRequest
            invoke-static {p0}, ${rolledCheck.smali()}
            move-result v0
            return v0
        """)
        rewriteBridge("rolledThresholdDays", 2, """
            invoke-static {p0}, ${thresholdKeyCall.smali()}
            move-result-object v0
            const/4 v1, 0x1
            invoke-static {p1, v0, v1}, ${thresholdRead.smali()}
            move-result v0
            return v0
        """)
        rewriteBridge("startDownload", 4, """
            check-cast p0, $message
            new-instance v0, $request
            sget-object v1, $mode->AUTO_DOWNLOAD:$mode
            const/4 v2, 0x1
            const/4 v3, 0x0
            invoke-direct {v0, v1, v2, v3}, ${requestInit.smali()}
            invoke-virtual {p0, v0, v3}, $dispatchRef
            return-void
        """)
        rewriteBridge("redispatch", 0, """
            check-cast p0, $message
            check-cast p1, $request
            invoke-virtual {p0, p1, p2}, $dispatchRef
            return-void
        """)
        rewriteBridge("redispatchVideo", 0, """
            check-cast p0, $message
            check-cast p1, $request
            invoke-virtual {p0, p1, p2}, ${videoDispatch.smali()}
            return-void
        """)
        rewriteBridge("videoRestored", 1, """
            check-cast p0, $message
            const/4 v0, 0x1
            invoke-static {p0, p1, v0}, ${videoSuccess.smali()}
            return-void
        """)
        rewriteBridge("requestMode", 1, """
            check-cast p0, $request
            iget-object v0, p0, $request->${modeField.name}:$mode
            return-object v0
        """)
        rewriteBridge("loadMessage", 1, """
            check-cast p0, $MESSAGE_ID
            invoke-static {}, ${loaderGetter.smali()}
            move-result-object v0
            invoke-virtual {v0, p0}, ${loader.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("messageIdParts", 3, """
            check-cast p0, $MESSAGE_ID
            const/4 v0, 0x4
            new-array v0, v0, [Ljava/lang/String;
            iget-object v1, p0, ${messageIdParts[0].smali()}
            const/4 v2, 0x0
            aput-object v1, v0, v2
            iget-object v1, p0, ${messageIdParts[1].smali()}
            const/4 v2, 0x1
            aput-object v1, v0, v2
            iget-object v1, p0, ${messageIdParts[2].smali()}
            const/4 v2, 0x2
            aput-object v1, v0, v2
            iget-object v1, p0, ${messageIdParts[3].smali()}
            const/4 v2, 0x3
            aput-object v1, v0, v2
            return-object v0
        """)
        rewriteBridge("newMessageId", 1, """
            new-instance v0, $MESSAGE_ID
            invoke-direct {v0, p0, p1, p2, p3}, ${messageIdInit.smali()}
            return-object v0
        """)
        rewriteBridge("rowMessage", 1, """
            check-cast p0, $openRow
            invoke-interface {p0}, ${rowGetMessage.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("playSource", 1, """
            check-cast p0, $message
            invoke-static {p0}, ${playSource.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("openMedia", 0, """
            check-cast p0, $openDelegate
            check-cast p1, $openRow
            check-cast p2, $openSource
            invoke-static {p0, p1, p2}, $mediaOpenRef
            return-void
        """)
        rewriteBridge("sourcePath", 1, """
            check-cast p0, $openSource
            iget-object v0, p0, ${sourcePathField.smali()}
            return-object v0
        """)
        rewriteBridge("videoOf", 1, """
            check-cast p0, $ZVIDEO_VIEW
            invoke-virtual {p0}, ${getVideo.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("videoId", 1, """
            check-cast p0, $videoModel
            iget-object v0, p0, ${modelIdField.smali()}
            return-object v0
        """)
        rewriteBridge("videoUri", 1, """
            check-cast p0, $videoModel
            iget-object v0, p0, ${modelUriField.smali()}
            return-object v0
        """)
        rewriteBridge("videoType", 1, """
            check-cast p0, $videoModel
            iget v0, p0, ${modelTypeField.smali()}
            return v0
        """)
        rewriteBridge("videoUid", 1, """
            check-cast p0, $videoModel
            iget-object v0, p0, ${modelUidField.smali()}
            return-object v0
        """)
        rewriteBridge("setVideoUri", 0, """
            check-cast p0, $videoModel
            iput-object p1, p0, ${modelUriField.smali()}
            iput-object p2, p0, ${modelHlsField.smali()}
            return-void
        """)
        rewriteBridge("openVideo", 0, """
            check-cast p0, $ZVIDEO_VIEW
            invoke-virtual {p0, p1}, ${openVideo.smali()}
            return-void
        """)
        rewriteBridge("viewerPageView", 1, """
            check-cast p0, $viewerHolder
            iget-object v0, p0, ${pagePlayerField.smali()}
            if-eqz v0, :zvault_none
            iget-object v0, v0, ${pageViewField.smali()}
            :zvault_none
            return-object v0
        """)
        rewriteBridge("pageMessageId", 1, """
            check-cast p0, $pageType
            iget-object v0, p0, ${pageItemField.smali()}
            if-eqz v0, :zvault_none
            iget-object v0, v0, ${itemMessageIdField.smali()}
            :zvault_none
            return-object v0
        """)
        rewriteBridge("pageMessage", 1, """
            check-cast p0, $pageType
            iget-object v0, p0, ${pageItemField.smali()}
            if-eqz v0, :zvault_none
            iget-object v0, v0, $MEDIA_ITEM->${itemMessageField.name}:$message
            :zvault_none
            return-object v0
        """)
        rewriteBridge("groupMemberCount", 1, """
            invoke-static {p0}, ${groupLookup.smali()}
            move-result-object v0
            if-nez v0, :zvault_known
            const/4 v0, -0x1
            return v0
            :zvault_known
            iget v0, v0, ${memberCountField.smali()}
            return v0
        """)

        rewriteBridge("groupName", 1, """
            invoke-static {p0}, ${groupLookup.smali()}
            move-result-object v0
            if-nez v0, :zvault_known
            const/4 v0, 0x0
            return-object v0
            :zvault_known
            iget-object v0, v0, ${groupNameField.smali()}
            return-object v0
        """)

        // Backfill bridges. s17.b() opens the chat database first when logged in but not opened yet.
        rewriteBridge("chatReady", 1, """
            invoke-static {}, ${chatDbGetter.smali()}
            move-result-object v0
            invoke-virtual {v0}, ${ready.smali()}
            move-result v0
            return v0
        """)
        rewriteBridge("currentUid", 1, """
            sget-object v0, ${uidField.smali()}
            return-object v0
        """)
        rewriteBridge("listThreads", 1, """
            invoke-static {}, ${chatDbGetter.smali()}
            move-result-object v0
            invoke-virtual {v0}, ${threadList.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("threadId", 1, """
            check-cast p0, $pairClass
            iget-object v0, p0, ${pairFields[0].smali()}
            return-object v0
        """)
        rewriteBridge("threadGroupFlag", 1, """
            check-cast p0, $pairClass
            iget-object v0, p0, ${pairFields[1].smali()}
            return-object v0
        """)
        // Restore. Bytes to row, w84.b(table): the row's only one-parameter method taking a FlatBuffers table, whose
        // superclass holds the (int, ByteBuffer) initialiser and, since R8 dropped the subclass's, the constructor.
        val rowMessage = sinceBody.firstNotNullOf { instruction ->
            instruction.methodRef()?.takeIf {
                instruction.opcode == Opcode.INVOKE_STATIC && it.returnType == message && it.parameterTypes.size == 2
            }
        }
        val rowReader = rowClass.methods.single {
            it.returnType == "V" && it.name != "<init>" && it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("L")
        }
        val rowTable = rowReader.parameterTypes[0].toString()
        val tableBase = classDefBy(classDefBy(rowTable).superclass!!)
        val tableInit = tableBase.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/nio/ByteBuffer;")
        }
        check(classDefBy(rowTable).methods.none { it.name == "<init>" }) { "$rowTable has its own constructor" }
        check(tableBase.methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() })
        check(rowClass.methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() })
        check(MessagesInsertFingerprint.matchAll(1..1).size == 1)
        val messagesInsert = MessagesInsertFingerprint.originalMethod
        check(messagesInsert.definingClass == chatDb) { "u17.P is not on the chat database class" }
        // qo.a, the "BackupRestore" mode: u17.P compares its mode with it.
        val restoreMode = messagesInsert.implementation!!.instructions.mapNotNull { instruction ->
            instruction.fieldRef()?.takeIf { field ->
                instruction.opcode == Opcode.SGET_OBJECT && field.type == field.definingClass &&
                    messagesInsert.parameterTypes[1].toString() in classDefBy(field.type).interfaces
            }
        }.distinctBy { it.smali() }.single()
        check(classDefBy(restoreMode.type).methods.single { it.name == "toString" }.implementation!!.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "BackupRestore"
        }) { "u17.P restore mode changed" }
        val insertResult = classDefBy(messagesInsert.returnType)
        val insertedList = insertResult.fields.single { it.type == "Ljava/util/LinkedList;" }
        // m6q.t: xng.closeAllChats(false, true), then gng.M(), which rebuilds the conversation list.
        check(RestoreDoneFingerprint.matchAll(1..1).size == 1)
        val restoreDone = RestoreDoneFingerprint.method
        val restoreDoneBody = restoreDone.implementation!!.instructions.toList()
        val closeChatsIndex = restoreDoneBody.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()!!.parameterTypes.joinToString("") == "ZZ"
        }
        check(closeChatsIndex >= 0) { "m6q.t no longer closes the chats" }
        val closeChats = restoreDoneBody[closeChatsIndex].methodRef()!!
        val chatsGetter = restoreDoneBody.take(closeChatsIndex).last { it.opcode == Opcode.INVOKE_STATIC }.methodRef()!!
        val conversationsGetterIndex = (closeChatsIndex until restoreDoneBody.size)
            .first { restoreDoneBody[it].opcode == Opcode.INVOKE_STATIC }
        val conversationsGetter = restoreDoneBody[conversationsGetterIndex].methodRef()!!
        val rebuildIndex = conversationsGetterIndex + 2
        val rebuild = restoreDoneBody[rebuildIndex].methodRef()
        check(chatsGetter.parameterTypes.isEmpty() && chatsGetter.returnType == closeChats.definingClass)
        check(conversationsGetter.parameterTypes.isEmpty() && rebuild != null && rebuild.returnType == "V" &&
            rebuild.parameterTypes.isEmpty() && rebuild.definingClass == conversationsGetter.returnType) {
            "m6q.t no longer rebuilds the conversation list"
        }
        check(RebuildConversationsFingerprint.matchAll(1..1).size == 1)
        val rebuildConversations = RebuildConversationsFingerprint.originalMethod
        val rebuilder = restoreDoneBody.firstNotNullOf { instruction ->
            instruction.fieldRef()?.takeIf {
                instruction.opcode == Opcode.SGET_OBJECT && it.type == rebuildConversations.definingClass
            }
        }
        rewriteBridge("parseRow", 3, """
            new-instance v0, $rowTable
            invoke-direct {v0}, ${tableBase.type}-><init>()V
            invoke-virtual {v0, p0, p1}, ${tableInit.smali()}
            new-instance v1, $rowType
            invoke-direct {v1}, $rowType-><init>()V
            invoke-virtual {v1, v0}, ${rowReader.smali()}
            const/4 v2, 0x0
            invoke-static {v1, v2}, ${rowMessage.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("insertRestored", 2, """
            invoke-static {}, ${chatDbGetter.smali()}
            move-result-object v0
            sget-object v1, ${restoreMode.smali()}
            invoke-virtual {v0, p0, v1}, ${messagesInsert.smali()}
            move-result-object v0
            iget-object v0, v0, ${insertResult.type}->${insertedList.name}:${insertedList.type}
            return-object v0
        """)
        rewriteBridge("refreshChats", 3, """
            sget-object v0, ${rebuilder.smali()}
            invoke-virtual {v0}, ${rebuildConversations.smali()}
            invoke-static {}, ${chatsGetter.smali()}
            move-result-object v0
            const/4 v1, 0x0
            const/4 v2, 0x1
            invoke-virtual {v0, v1, v2}, ${closeChats.smali()}
            invoke-static {}, ${conversationsGetter.smali()}
            move-result-object v0
            invoke-virtual {v0}, ${rebuild.smali()}
            return-void
        """)
        restoreDone.addInstructions(rebuildIndex + 1, "invoke-static {}, $ZVAULT->onZaloRestored()V")

        rewriteBridge("newestMessages", 5, """
            invoke-static {}, ${chatDbGetter.smali()}
            move-result-object v0
            move v1, p1
            move v2, p2
            const/4 v3, 0x1
            move-object v4, p0
            invoke-virtual/range {v0 .. v4}, ${messagePage.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("messageRow", 1, """
            check-cast p0, $message
            invoke-static {p0, p1}, ${rowMapper.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("rowBytes", 1, """
            check-cast p0, $rowType
            invoke-virtual {p0}, ${rowSerializer.smali()}
            move-result-object v0
            return-object v0
        """)
        rewriteBridge("rowTtl", 2, """
            check-cast p0, $rowType
            iget-wide v0, p0, ${rowTtl.smali()}
            return-wide v0
        """)
        rewriteBridge("rowStatus", 1, """
            check-cast p0, $rowType
            iget-byte v0, p0, ${rowStatus.smali()}
            return v0
        """)
        rewriteBridge("clearRowState", 1, """
            check-cast p0, $rowType
            const/4 v0, 0x0
            iput-byte v0, p0, ${rowStatus.smali()}
            iput-byte v0, p0, ${rowReadMark.smali()}
            return-void
        """)
        // 8 locals + 6 parameter registers (p4/p5 = sinceTs) = 14, so plain moves reach every parameter.
        rewriteBridge("messagesSince", 8, """
            invoke-static {}, ${chatDbGetter.smali()}
            move-result-object v0
            move-object v1, p0
            move v2, p1
            move v3, p2
            move-object v4, p3
            move-wide v5, p4
            const/4 v7, 0x0
            invoke-static/range {v0 .. v7}, ${messagesSince.smali()}
            move-result-object v0
            return-object v0
        """)

        // ---------- hooks ----------
        // T1: E6, after `hkv.m()`'s move-result (local file missing, not downloading). Inserting at
        // :cond_96 itself would leave the branch target on the original call, skipping the hook.
        val ageCheckIndex = rolledIndex - 3
        val zCloudGates = (pathCall.index + 1 until ageCheckIndex).filter { index ->
            val call = dispatchInstructions[index]
            val ref = call.methodRef()
            call.opcode == Opcode.INVOKE_STATIC && ref != null && ref.parameterTypes.isEmpty() && ref.returnType == "Z" &&
                dispatchInstructions[index + 1].opcode == Opcode.MOVE_RESULT &&
                dispatchInstructions[index + 2].opcode == Opcode.IF_NEZ &&
                (dispatchInstructions[index + 1] as OneRegisterInstruction).registerA ==
                    (dispatchInstructions[index + 2] as OneRegisterInstruction).registerA
        }
        check(zCloudGates.size == 1) { "Expected one zCloud gate before the rolled pre-check, found ${zCloudGates.size}" }
        val gateIndex = zCloudGates.single()
        val gateRef = dispatchInstructions[gateIndex].methodRef()!!.smali()
        val gateResult = (dispatchInstructions[gateIndex + 1] as OneRegisterInstruction).registerA

        fun prologueCopy(parameter: Int): Int {
            val source = parameterRegister(dispatch, parameter)
            val copy = dispatchInstructions.take(6).single {
                (it.opcode == Opcode.MOVE_OBJECT_FROM16 || it.opcode == Opcode.MOVE_FROM16) &&
                    (it as TwoRegisterInstruction).registerB == source
            }
            return (copy as TwoRegisterInstruction).registerA
        }
        val thisRegister = prologueCopy(0)
        val requestRegister = prologueCopy(1)
        val flagRegister = prologueCopy(2)
        val pathResult = dispatchInstructions[pathCall.index + 1]
        check(pathResult.opcode == Opcode.MOVE_RESULT_OBJECT)
        val pathRegister = (pathResult as OneRegisterInstruction).registerA
        val live = setOf(thisRegister, requestRegister, flagRegister, pathRegister)
        check(live.size == 4 && live.all { it < 16 } && gateResult < 16)
        // Nothing between the path lookup and the hook may overwrite the registers the hook reads.
        (pathCall.index + 2 until gateIndex).forEach { index ->
            val instruction = dispatchInstructions[index]
            if (!instruction.opcode.setsRegister() || instruction !is OneRegisterInstruction) return@forEach
            val written = if (instruction.opcode.setsWideRegister()) setOf(instruction.registerA, instruction.registerA + 1)
            else setOf(instruction.registerA)
            check(written.none { it in live }) { "E6 overwrites a hook register at $index" }
        }
        dispatch.addInstructionsWithLabels(gateIndex + 2, """
            invoke-static {v$thisRegister, v$requestRegister, v$flagRegister, v$pathRegister}, $ZVAULT->interceptDownload(Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/String;)Z
            move-result v$gateResult
            if-eqz v$gateResult, :zvault_continue
            return-void
            :zvault_continue
            invoke-static {}, $gateRef
            move-result v$gateResult
        """.trimIndent())

        // T2: D6 entry (its first instruction overwrites v0).
        check(parameterRegister(videoDispatch, 2) < 16)
        val videoFirst = videoDispatch.implementation!!.instructions.first()
        check(videoFirst.opcode == Opcode.IGET_BOOLEAN && (videoFirst as TwoRegisterInstruction).registerA == 0)
        videoDispatch.addInstructionsWithLabels(0, """
            invoke-static {p0, p1, p2}, $ZVAULT->interceptVideoDownload(Ljava/lang/Object;Ljava/lang/Object;Z)Z
            move-result v0
            if-eqz v0, :zvault_original
            return-void
        """.trimIndent(), ExternalLabel("zvault_original", videoFirst))

        // T3: a84.l entry; v0/v1 are free (the original starts with `move-object/from16 v0, p0`).
        check(rolledCheck.implementation!!.registerCount >= 3)
        val rolledFirst = rolledCheck.implementation!!.instructions.first()
        check(rolledFirst.opcode == Opcode.MOVE_OBJECT_FROM16 && (rolledFirst as TwoRegisterInstruction).registerA == 0)
        rolledCheck.addInstructionsWithLabels(0, """
            move-object/from16 v0, p0
            iget-object v1, v0, ${rolledRequestMessageId.smali()}
            invoke-static {v0, v1}, $ZVAULT->suppressRolled(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :zvault_original
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("zvault_original", rolledFirst))

        // zCloud's own a84.l call keeps Zalo's real answer.
        check(ZCloudAlbumThumbFingerprint.matchAll(1..1).size == 1)
        val zCloudThumb = ZCloudAlbumThumbFingerprint.method
        val zCloudCall = ZCloudAlbumThumbFingerprint.instructionMatches[1]
        val zCloudInvoke = zCloudCall.instruction as FiveRegisterInstruction
        check(zCloudCall.instruction.opcode == Opcode.INVOKE_STATIC &&
            zCloudCall.instruction.methodRef()!!.smali() == rolledCheck.smali() && zCloudInvoke.registerCount == 1)
        zCloudThumb.replaceInstruction(zCloudCall.index,
            "invoke-static {v${zCloudInvoke.registerC}}, $ZVAULT->rolledRaw(Ljava/lang/Object;)Z")

        // T4: V(I) entry (its first instruction's move-result overwrites v0).
        val serverRolled = ServerRolledCheckFingerprint.method
        check(parameterRegister(serverRolled, 1) < 16 && parameterRegister(serverRolled, 0) >= 1)
        val serverFirst = serverRolled.implementation!!.instructions.first()
        serverRolled.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $ZVAULT->suppressServerRolled(Ljava/lang/Object;I)Z
            move-result v0
            if-eqz v0, :zvault_original
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("zvault_original", serverFirst))

        // T5: V6 entry backstop (its first instruction is `const/4 v0, 0x1`).
        check(MarkRolledFingerprint.matchAll(1..1).size == 1)
        val markRolled = MarkRolledFingerprint.method
        val markFirst = markRolled.implementation!!.instructions.first()
        check(markFirst.opcode == Opcode.CONST_4 && (markFirst as OneRegisterInstruction).registerA == 0)
        check(parameterRegister(markRolled, 0) >= 1 && parameterRegister(markRolled, 2) < 16)
        markRolled.addInstructionsWithLabels(0, """
            if-eqz p2, :zvault_original
            invoke-static {p0}, $ZVAULT->keepUnrolled(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zvault_original
            return-void
        """.trimIndent(), ExternalLabel("zvault_original", markFirst))

        // Viewer open (R1): between `move-result-object vMsg` of row.getMessage() and `if-nez vMsg`.
        val openInstructions = mediaOpen.implementation!!.instructions.toList()
        fun openCopy(parameter: Int): Int {
            val source = parameterRegister(mediaOpen, parameter)
            val copy = openInstructions.take(3).single {
                it.opcode == Opcode.MOVE_OBJECT_FROM16 && (it as TwoRegisterInstruction).registerB == source
            }
            return (copy as TwoRegisterInstruction).registerA
        }
        val openDelegateRegister = openCopy(0)
        val openRowRegister = openCopy(1)
        val openSourceRegister = openCopy(2)
        val openMessageIndex = ChatMediaOpenFingerprint.instructionMatches[1].index
        val openMessageRegister = (openInstructions[openMessageIndex] as OneRegisterInstruction).registerA
        val openNullCheck = openInstructions[openMessageIndex + 1]
        check(openNullCheck.opcode == Opcode.IF_NEZ &&
            (openNullCheck as OneRegisterInstruction).registerA == openMessageRegister) { "fr4.S null check moved" }
        // Scratch: the register `move-result` of B4() writes right at the null check's branch target.
        check(openInstructions[openMessageIndex + 2].opcode == Opcode.RETURN_VOID &&
            openInstructions[openMessageIndex + 3].opcode == Opcode.INVOKE_VIRTUAL &&
            openInstructions[openMessageIndex + 4].opcode == Opcode.MOVE_RESULT) { "fr4.S rolled check moved" }
        val openScratch = (openInstructions[openMessageIndex + 4] as OneRegisterInstruction).registerA
        val openLive = setOf(openDelegateRegister, openRowRegister, openSourceRegister, openMessageRegister)
        check(openLive.size == 4 && openScratch !in openLive && (openLive + openScratch).all { it < 16 })
        mediaOpen.addInstructionsWithLabels(openMessageIndex + 1, """
            invoke-static {v$openDelegateRegister, v$openRowRegister, v$openSourceRegister, v$openMessageRegister}, $ZVAULT->interceptVideoOpen(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v$openScratch
            if-eqz v$openScratch, :zvault_original
            return-void
        """.trimIndent(), ExternalLabel("zvault_original", openNullCheck))

        // Universal open (Z1): ZVideoView.m() entry; true skips the open (a restore is running).
        videoOpen.addInstructionsWithLabels(0, """
            invoke-static {p0}, $ZVAULT->onVideoOpen(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zvault_original
            return-void
        """.trimIndent(), ExternalLabel("zvault_original", videoOpenFirst))

        // Viewer page (A1): after the `this`/page copies; records the page's message and video view.
        viewerPrepare.addInstructions(2,
            "invoke-static {v0, v1}, $ZVAULT->onViewerPage(Ljava/lang/Object;Ljava/lang/Object;)V")

        // Inline autoplay (I1): the hook returns the source unchanged and may start a quiet restore.
        inlineTask.addInstructions(inlineHookIndex, """
            iget-object v$inlineScratch, v$inlineTaskRegister, ${inlineTask.definingClass}->${inlineRowField.name}:$INLINE_ROW
            invoke-static {v$inlineScratch, v$inlineMessageRegister, v$inlineSourceRegister}, $ZVAULT->onInlineVideo(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$inlineSourceRegister
            check-cast v$inlineSourceRegister, $openSource
        """.trimIndent())

        // T7: only messages new from the network.
        val incoming = hookIncomingMessage("$ZVAULT->onIncomingMessage(Ljava/lang/Object;)V")
        check(incoming.parameterTypes[1].toString() == message)

        // T8: download tracker entry.
        val trackerMethod = mutableClassDefBy(tracker.definingClass).methods.single { it.smali() == tracker.smali() }
        check(parameterRegister(trackerMethod, 2) < 16)
        trackerMethod.addInstructions(0,
            "invoke-static {p1, p2}, $ZVAULT->onMediaEvent(Ljava/lang/Object;Ljava/lang/Object;)V")

        // Message backup: deletions, so a restore does not bring them back.
        messageDelete.addInstructions(0,
            "invoke-static/range {p1 .. p1}, $ZVAULT->onMessageDeleted(Ljava/lang/Object;)V")
        messagesDelete.addInstructions(0,
            "invoke-static/range {p1 .. p2}, $ZVAULT->onMessagesDeleted(Ljava/lang/String;Ljava/util/List;)V")
        threadDelete.addInstructions(0,
            "invoke-static/range {p0 .. p0}, $ZVAULT->onChatDeleted(Ljava/lang/String;)V")

        // Startup: after everything else in attachBaseContext.
        val attach = mainApplicationAttachBaseContext()
        val attachReturn = attach.implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(attachReturn > attachBaseContextSuperIndex(attach))
        attach.addInstructions(attachReturn, "invoke-static {p0}, $ZVAULT->install(Landroid/content/Context;)V")
        registerTouched(PatchId.CHAT_FILE_KEEPER, attach)

        registerHooks(PatchId.CHAT_FILE_KEEPER, dispatch, videoDispatch, rolledCheck, serverRolled, markRolled, incoming,
            trackerMethod, mediaOpen, videoOpen, viewerPrepare, inlineTask, messageDelete, messagesDelete, threadDelete,
            restoreDone)
        registerTouched(PatchId.CHAT_FILE_KEEPER, zCloudThumb)

        // Per-conversation switch in the conversation's ChatInfo list (shared rows hook).
        registerChatInfoRowFeature(PatchId.CHAT_FILE_KEEPER, VAULT_CHAT_ROW)

        attachNezumiSettings("attachZVault")
    }
}
