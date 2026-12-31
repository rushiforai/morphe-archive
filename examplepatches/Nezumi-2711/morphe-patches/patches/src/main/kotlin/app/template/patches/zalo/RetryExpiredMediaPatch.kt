package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Retry expired media (issue 130). Zalo's age test (`a84.k` / `a84.l`) and its large file rule for My Documents
// (`l530`) keep their real answer: Chat File Keeper decides by it when to restore, and zCloud relies on it. Only the
// calls that hide media from the user are pointed at the extension.

private const val CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"
private const val VOICE_ROLLED_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowVoiceRolled;"
private const val CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
private const val MEDIA_STORE_ITEM = "Lcom/zing/zalo/control/MediaStoreItem;"
private const val FILE_MODULE_VIEW = "Lcom/zing/zalo/ui/mediastore/file/MediaStoreItemFileModuleView;"
private const val ALBUM_ITEM = "Lcom/zing/zalo/control/ItemAlbumMobile;"
private const val VIEWER_ITEM = "Lcom/zing/zalo/mediaviewer/data/model/MediaItem;"
private const val MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"

/** `a84.m(h04, zek)`: the state a file row shows. */
private object FileStateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "UPLOADING"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BIG_FILE_EXPIRED"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BIG_FILE_NOT_EXPIRED"),
    ),
)

/** `y1i.I(h04, o95)`: the zCloud status of a message. */
private object CloudStatusFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "DEFAULT_EXPIRED"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "OUT_CLOUD_FULL_QUOTA"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "OUT_CLOUD_FILE_SIZE"),
    ),
)

/** `ChatView.je(h04)`: Zalo's "expired" sheet; every tap on expired media in a chat ends here. */
private object ExpiredSheetFingerprint : Fingerprint(
    definingClass = CHAT_VIEW,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(string("RolledMediaBottomSheet"), string("CONVERSATION_ID")),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun Method.parameters() = parameterTypes.map { it.toString() }
private fun Method.calls(smali: String) = code().any { it.methodRef()?.toString() == smali }
private fun Method.hasString(text: String) =
    code().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text }

private fun mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single { it.smali() == method.smali() }

/** Points each one-argument call of [target] in [this] at the extension's static `(Object)Z` [hook]. */
private fun MutableMethod.redirect(target: String, hook: String) {
    val calls = code().withIndex().filter { (_, instruction) -> instruction.methodRef()?.toString() == target }
    check(calls.isNotEmpty()) { "${smali()} no longer calls $target" }
    calls.forEach { (index, instruction) ->
        check(instruction is FiveRegisterInstruction && instruction.registerCount == 1) { "Unexpected call of $target in ${smali()}" }
        replaceInstruction(index, "invoke-static {v${instruction.registerC}}, $EXPIRED_MEDIA->$hook(Ljava/lang/Object;)Z")
    }
}

private fun messageClass(): ClassDef {
    check(MediaDownloadDispatchFingerprint.matchAll(1..1).size == 1)
    return classDefBy(MediaDownloadDispatchFingerprint.originalMethod.definingClass)
}

/** `l530.e(h04)`: the large file rule for a message; found as the only rule zCloud's status asks. */
private fun bigFileRule(message: String): MethodReference {
    check(CloudStatusFingerprint.matchAll(1..1).size == 1)
    val rules = CloudStatusFingerprint.originalMethod.code().filter { it.opcode == Opcode.INVOKE_STATIC }
        .mapNotNull { it.methodRef() }
        .filter { ref ->
            ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == listOf(message) &&
                classDefBy(ref.definingClass).methods.any { it.parameters() == listOf(MEDIA_STORE_ITEM) && it.returnType == "Z" }
        }
    check(rules.size == 1) { "Expected one large file rule in the zCloud status, found ${rules.size}" }
    return rules.single()
}

/**
 * Hidden dependency of Retry expired media and Chat File Keeper: Zalo's own expiry rule for large files in
 * My Documents. `ExpiredMedia` decides at runtime which of the two patches is applied and on.
 */
internal val myDocumentsExpiryPatch = patch {
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val message = messageClass().type
        val rule = bigFileRule(message)
        val ruleClass = mutableClassDefBy(rule.definingClass)
        // l530.f(J, String): whether the rule applies to a file of this size in this chat.
        val applies = ruleClass.methods.single { it.parameters() == listOf("J", "Ljava/lang/String;") && it.returnType == "Z" }
        val checks = ruleClass.methods.filter { it.returnType == "Z" && it.calls(applies.smali()) }
        check(checks.size == 2) { "Expected two large file checks, found ${checks.size}" }
        checks.forEach { method ->
            val code = method.code()
            val call = code.indices.single { code[it].methodRef()?.toString() == applies.smali() }
            check(code[call + 1].opcode == Opcode.MOVE_RESULT && code[call + 2].opcode == Opcode.IF_NEZ)
            val result = (code[call + 1] as OneRegisterInstruction).registerA
            // p0 is the message: the parameter itself, or the item's message read into the same register.
            val first = method.implementation!!.registerCount - method.parameters().size
            check(result != first && (method.parameters()[0] == message || code.take(call).any {
                it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.type == message &&
                    (it as TwoRegisterInstruction).registerA == first
            })) { "${method.smali()}: message register not found" }
            method.addInstructions(call + 2, """
                invoke-static {v$result, p0}, $EXPIRED_MEDIA->bigFileExpired(ZLjava/lang/Object;)Z
                move-result v$result
            """.trimIndent())
        }

        // a84.m repeats the rule inline: `if-ltz elapsed - limit`, then `move expired, true`.
        check(FileStateFingerprint.matchAll(1..1).size == 1)
        val fileState = FileStateFingerprint.method
        check(fileState.parameters()[0] == message)
        val stateCode = fileState.code()
        val expiredIndex = stateCode.indices.single {
            stateCode[it].opcode == Opcode.IF_LTZ && stateCode[it + 1].opcode == Opcode.MOVE
        } + 1
        val expired = (stateCode[expiredIndex] as TwoRegisterInstruction).registerA
        val messageRegister = fileState.implementation!!.registerCount - 2
        check(expired != messageRegister && stateCode.drop(expiredIndex).any {
            it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == message &&
                (it as TwoRegisterInstruction).registerB == messageRegister
        }) { "a84.m: message register reused" }
        fileState.addInstructions(expiredIndex + 1, """
            invoke-static {v$expired, p0}, $EXPIRED_MEDIA->bigFileExpired(ZLjava/lang/Object;)Z
            move-result v$expired
        """.trimIndent())

        // zCloud decides by the real rule.
        val cloudStatus = CloudStatusFingerprint.method
        cloudStatus.redirect(rule.toString(), "bigFileExpiredRaw")
        rewriteBridge("bigFileExpired", 1, """
            check-cast p0, $message
            invoke-static {p0}, $rule
            move-result v0
            return v0
        """, EXPIRED_MEDIA_BRIDGE)

        // Shared by two patches, so attributed to shared code rather than one of them.
        (checks + fileState + cloudStatus).forEach { registerTouched(PatchId.CORE, it) }
    }
}

/** Redirections made after every patch has run: Chat File Keeper locates its hooks by the original calls. */
private val redirections = mutableListOf<() -> Unit>()

@Suppress("unused")
val retryExpiredMediaPatch = patch(
    name = "Retry expired media",
    description = "Adds a setting to try Zalo's server for photos, videos, voice messages and files that Zalo hides " +
        "because of their age. Files the server has deleted cannot be recovered; to keep media long term, use Chat File Keeper.",
    default = true,
) {
    category("Media & files")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, myDocumentsExpiryPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.RETRY_EXPIRED_MEDIA)
        redirections.clear()

        // ---------- resolve Zalo's members ----------
        val messageClass = messageClass()
        val message = messageClass.type
        val dispatch = MediaDownloadDispatchFingerprint.originalMethod
        fun messageMethod(description: String, match: (Method) -> Boolean) =
            messageClass.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && match(it) }.let {
                check(it.size == 1) { "Retry expired media: expected one $description, found ${it.size}" }
                it.single().smali()
            }

        // a84.k, right before E6 reports ROLLED, and a84.l, which it ends in.
        val dispatchCode = dispatch.code()
        val rolledIndex = dispatchCode.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.name == "ROLLED" }
        val ageCheck = dispatchCode.take(rolledIndex).last { it.opcode == Opcode.INVOKE_STATIC }.methodRef()!!
        check(ageCheck.returnType == "Z" && ageCheck.parameterTypes.map { it.toString() } == listOf(message))
        val requestCheck = classDefBy(ageCheck.definingClass).methods.single { it.smali() == ageCheck.toString() }
            .code().last { it.opcode == Opcode.INVOKE_STATIC }.methodRef()!!
        check(requestCheck.definingClass == ageCheck.definingClass && requestCheck.returnType == "Z")

        // Type tests `return p == N`, and B4/C4/X6/w0.
        fun typeTest(type: Int) = messageMethod("test for type $type") { method ->
            val code = method.code()
            method.returnType == "Z" && method.parameterTypes.isEmpty() && code.size == 7 &&
                code[0].opcode == Opcode.IGET && code[2].opcode == Opcode.IF_NE &&
                (code[1] as? NarrowLiteralInstruction)?.narrowLiteral == type
        }
        val isFile = typeTest(22)
        val isVideo = typeTest(19)
        val setStatus = messageMethod("status setter") { method ->
            method.parameters() == listOf("I", "Z") && method.returnType == "V" &&
                method.code().first().opcode == Opcode.IPUT
        }
        val statusField = messageClass.methods.single { it.smali() == setStatus }.code().first().fieldRef()!!
        val isMarked = messageMethod("expired mark test") { method ->
            val code = method.code()
            method.returnType == "Z" && method.parameterTypes.isEmpty() && code.first().fieldRef()?.toString() == statusField.toString() &&
                code.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.containsAll(listOf(7, 6)) &&
                code.count { it.opcode == Opcode.INVOKE_VIRTUAL } == 1
        }
        val isMarkedOutsideCloud = messageMethod("expired mark test outside zCloud") { method ->
            val code = method.code()
            method.returnType == "Z" && method.parameterTypes.isEmpty() && code.size <= 9 && method.calls(isMarked)
        }
        val downloadFile = messageMethod("file download") { method ->
            method.parameters() == listOf("Z", "Z", "Z") && method.returnType == "V" && method.calls(isFile) &&
                method.calls(setStatus)
        }
        val messageId = messageClass.fields.single { it.type == MESSAGE_ID && !AccessFlags.STATIC.isSet(it.accessFlags) }

        // ---------- calls that hide media by age ----------
        val byAge = mutableListOf<Method>()
        var viewerItem: Method? = null
        val filesPage = mutableListOf<Method>()
        classDefForEach { classDef ->
            if (classDef.isExtensionClass()) return@classDefForEach
            classDef.methods.forEach { method ->
                val parameters = method.parameters()
                val callsAge = method.calls(ageCheck.toString())
                if (callsAge && (
                        // E6: the download itself. a84.a: marks media without a local file.
                        method.smali() == dispatch.smali() ||
                        (classDef.type == ageCheck.definingClass && method.returnType == "Z" && parameters == listOf(message)) ||
                        // id20.a: marks files when their row is shown. lj1.f: album items.
                        method.hasString("AutoUpdateDLStatusController on bind msg to UI") ||
                        (ALBUM_ITEM in parameters && method.returnType == "Z") ||
                        // z5g.l/m: the viewer's sources. m6g.b/h: its loader. fif.run: its video check.
                        (AccessFlags.STATIC.isSet(method.accessFlags) && parameters.size == 1 &&
                            method.returnType in listOf("Ljava/util/ArrayList;", "Ljava/util/List;")) ||
                        (method.returnType == "V" && method.hasString("http://") && method.hasString("https://") && parameters.size <= 2) ||
                        method.hasString("RolledVideo msgId:"))
                ) byAge += method
                if (classDef.fields.any { it.type == VIEWER_ITEM } && method.calls(requestCheck.toString())) {
                    check(viewerItem == null)
                    viewerItem = method
                }
                if (parameters == listOf(FILE_MODULE_VIEW, MEDIA_STORE_ITEM) && method.calls(isMarkedOutsideCloud)) filesPage += method
            }
        }
        check(byAge.size == 9) { "Expected 9 user-facing age checks, found ${byAge.map { it.smali() }}" }
        check(filesPage.size == 1) { "Expected one files page tap, found ${filesPage.size}" }

        val ageMethods = byAge.map(::mutable)
        val viewerMethod = mutable(checkNotNull(viewerItem) { "Viewer age check not found" })
        val filesPageTap = mutable(filesPage.single())

        // ---------- taps on media already marked expired ----------
        check(ExpiredSheetFingerprint.matchAll(1..1).size == 1)
        val sheet = ExpiredSheetFingerprint.method
        check(sheet.parameters() == listOf(message))
        // The presenter, read right before the sheet's conversation id; n9(h04) is its "download again".
        val presenterField = sheet.code().mapNotNull { it.fieldRef() }.last { it.definingClass == CHAT_VIEW }
        val downloadAgain = classDefBy(presenterField.type).methods.single { method ->
            method.parameters() == listOf(message) && method.returnType == "V" &&
                method.calls("Ljava/util/Set;->add(Ljava/lang/Object;)Z") && method.code().any { call ->
                    call.opcode == Opcode.INVOKE_VIRTUAL && call.methodRef()?.let {
                        it.definingClass == presenterField.type && it.returnType == "V" &&
                            it.parameterTypes.map { type -> type.toString() } == listOf(message)
                    } == true
                }
        }

        val voiceTap = mutableClassDefBy(VOICE_ROLLED_ROW).methods.single { method ->
            method.returnType == "V" && method.parameterTypes.isEmpty() && method.code().firstOrNull()?.opcode == Opcode.INVOKE_STATIC &&
                method.code().first().methodRef()!!.let { it.returnType == "Z" && it.parameterTypes.isEmpty() }
        }
        val answersVoiceTap = voiceTap.code().first().methodRef()!!
        val rowMessage = classDefBy(CHAT_ROW).methods.single { it.name == "getMessage" && it.parameterTypes.isEmpty() }
        check(rowMessage.returnType == message)

        check(ChatMediaOpenFingerprint.matchAll(1..1).size == 1)
        val mediaOpen = ChatMediaOpenFingerprint.method

        // ---------- bridge ----------
        fun bridge(name: String, locals: Int, body: String) = rewriteBridge(name, locals, body, EXPIRED_MEDIA_BRIDGE)
        fun messageTest(name: String, method: String) = bridge(name, 1, """
            check-cast p0, $message
            invoke-virtual {p0}, $method
            move-result v0
            return v0
        """)
        bridge("expiredByAge", 1, """
            check-cast p0, $message
            invoke-static {p0}, $ageCheck
            move-result v0
            return v0
        """)
        bridge("expiredByAgeRequest", 1, """
            check-cast p0, ${requestCheck.parameterTypes[0]}
            invoke-static {p0}, $requestCheck
            move-result v0
            return v0
        """)
        messageTest("isMarked", isMarked)
        messageTest("isMarkedOutsideCloud", isMarkedOutsideCloud)
        messageTest("isFile", isFile)
        messageTest("isVideo", isVideo)
        bridge("messageId", 1, """
            check-cast p0, $message
            iget-object v0, p0, $message->${messageId.name}:$MESSAGE_ID
            return-object v0
        """)
        bridge("setStatus", 1, """
            check-cast p0, $message
            const/4 v0, 0x1
            invoke-virtual {p0, p1, v0}, $setStatus
            return-void
        """)
        // The arguments of Zalo's own tap on a file row.
        bridge("downloadFile", 2, """
            check-cast p0, $message
            const/4 v0, 0x0
            const/4 v1, 0x1
            invoke-virtual {p0, v0, v1, v0}, $downloadFile
            return-void
        """)
        bridge("downloadAgain", 1, """
            check-cast p0, $CHAT_VIEW
            iget-object v0, p0, $presenterField
            check-cast p1, $message
            invoke-virtual {v0, p1}, ${downloadAgain.smali()}
            return-void
        """)
        bridge("rowMessage", 1, """
            check-cast p0, $CHAT_ROW
            invoke-virtual {p0}, ${rowMessage.smali()}
            move-result-object v0
            return-object v0
        """)
        bridge("answersVoiceTap", 1, """
            invoke-static {}, $answersVoiceTap
            move-result v0
            return v0
        """)

        // ---------- hooks ----------
        sheet.addInstructionsWithLabels(0, """
            invoke-static {p0, p1}, $EXPIRED_MEDIA->retryInChat(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :nezumi_show_sheet
            return-void
        """.trimIndent(), ExternalLabel("nezumi_show_sheet", sheet.getInstruction(0)))
        voiceTap.replaceInstruction(0, "invoke-static {p0}, $EXPIRED_MEDIA->answersVoiceTap(Ljava/lang/Object;)Z")
        filesPageTap.redirect(isMarkedOutsideCloud, "isMarkedOnFilesPage")
        redirections += { ageMethods.forEach { it.redirect(ageCheck.toString(), "expiredByAge") } }
        redirections += { viewerMethod.redirect(requestCheck.toString(), "expiredByAgeRequest") }
        redirections += { mediaOpen.redirect(isMarked, "isMarkedOnOpen") }

        // `run` and the viewer's lazy value are shared with unrelated code, so they leave no breadcrumb.
        val (shared, own) = (ageMethods + viewerMethod).partition { it.parameterTypes.isEmpty() }
        shared.forEach { registerTouched(PatchId.RETRY_EXPIRED_MEDIA, it) }
        registerHooks(PatchId.RETRY_EXPIRED_MEDIA, sheet, voiceTap, filesPageTap, mediaOpen, *own.toTypedArray())
        attachNezumiSettings("attachRetryExpiredMedia")
    }

    finalize {
        redirections.forEach { it() }
        redirections.clear()
    }
}
