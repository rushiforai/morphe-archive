/*
 * Copyright (C) 2026 Jellyfinsta / HushGram contributors
 *
 * Derived from SysAdminDoc/HushGram PreviewChatsPatch (GPLv3).
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.direct.preview

import app.jellyfinsta.patches.instagram.misc.settings.settingsPatch
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.jellyfinsta.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.jellyfinsta.patches.instagram.utils.enableSettings
import app.jellyfinsta.patches.instagram.utils.parameterRegisterStart
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val PREVIEW_CHATS_PATCH = "Preview chats"
internal const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
private const val THREAD_KEY = "Lcom/instagram/model/direct/DirectThreadKey;"
private const val THREAD_KEY_PREFIX = "DirectThreadKey{mThreadId='"
private const val CAPABILITIES = "Lcom/instagram/direct/capabilities/Capabilities;"

private const val CHAT_PREVIEW = "$PATCHES_DESCRIPTOR/direct/ChatPreview;"
private const val PREVIEW_MESSAGES = "$PATCHES_DESCRIPTOR/direct/PreviewMessages;"
private const val PREVIEW_OFFER = "$CHAT_PREVIEW->offer(Ljava/util/List;Ljava/lang/Object;)V"
private const val PREVIEW_LABEL = "$CHAT_PREVIEW->label(Ljava/util/List;[Ljava/lang/String;)V"
private const val PREVIEW_OPEN = "$CHAT_PREVIEW->open(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"

private const val DEBUG_ROW = "THREAD_LEVEL_DEBUG"
private const val DEBUG_LABEL = "[DEBUG] Thread info"
private const val MARK_AS_UNREAD = "MARK_AS_UNREAD"
private const val MARK_AS_READ = "MARK_AS_READ"
private const val STORE_SEEN_MISSING = "Can't find thread to update seen messages."
private const val INBOX_COMPOSER = "COMPOSER_INBOX_BUCKET"
private const val MARK_READ_HANDLER = "MarkThreadAsReadRequestHandler"
private const val MARK_READ_DONE = "mark_thread_as_read_success"

private const val KEY_ID = "item_id"
private const val KEY_TIME = "timestamp"
private const val KEY_SENDER = "user_id"
private const val KEY_SENT = "is_sent_by_viewer"
private const val KEY_TEXT = "text"
private const val KEY_KIND = "item_type"
private const val VISUAL_MEDIA_KEY = "visual_media"
private const val MEDIA_ITEM_KEY = "message_item_dict"
private const val RAVEN_MEDIA_KEY = "raven_media"

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val LABELS = "[Ljava/lang/String;"
private const val ENUM = "Ljava/lang/Enum;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val PREVIEW_OPEN_WITH_ANALYTICS =
    "$CHAT_PREVIEW->open(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"

private object ChatMenuActionsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf(MARK_AS_UNREAD, MARK_AS_READ, DEBUG_ROW),
    custom = { _, classDef -> classDef.superclass == ENUM },
)

private object ChatMenuLabelsFingerprint : Fingerprint(
    returnType = LABELS,
    strings = listOf(DEBUG_LABEL),
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.count { it.toString() == LIST } == 1
    },
)

private object DirectThreadStoreFingerprint : Fingerprint(
    strings = listOf(STORE_SEEN_MISSING),
)

private object InboxComposerSenderFingerprint : Fingerprint(
    strings = listOf(INBOX_COMPOSER),
    filters = listOf(
        methodCall(
            parameters = listOf(THREAD_KEY, STRING, STRING),
            returnType = "V",
        ),
    ),
)

private object DirectMessageParserFingerprint : Fingerprint(
    strings = listOf(MEDIA_ITEM_KEY),
    custom = { method, _ -> isMessageParserShape(method) },
)

private object MarkReadRouteFingerprint : Fingerprint(
    strings = listOf(MARK_READ_HANDLER, MARK_READ_DONE),
)

private object MessagePeekUpsellCheckFingerprint : Fingerprint(
    name = "invoke",
    returnType = OBJECT,
    parameters = emptyList(),
    filters = listOf(
        literal(36333026733618413L),
        fieldAccess(
            definingClass = "Lcom/meta/foa/subs/entrypointexperience/MetaSubsEntrypointExperienceSnapshot;",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
)

private object DMSeenFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(
        string("mark_thread_seen-"),
    ),
)

private object DirectThreadLauncherBaseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    returnType = "V",
    strings = listOf("DirectThreadLauncherImpl.launch", "Missing ThreadTarget"),
)

private object DirectThreadToggleControllerFingerprint : Fingerprint(
    strings = listOf("DirectThreadToggleController.onCreateView"),
)

internal class MessageFields(
    val owner: String,
    val id: FieldReference,
    val time: FieldReference,
    val sender: FieldReference,
    val sent: FieldReference,
    val text: FieldReference,
    val kind: FieldReference?,
)

private fun refuse(why: String): Nothing = throw PatchException("$PREVIEW_CHATS_PATCH: $why")
private fun <T> List<T>.one(what: String): T = singleOrNull() ?: refuse("expected one $what, found $size")
private fun Instruction.call(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun MethodReference.signature(): String = "$name(${parameterTypes.joinToString("")})$returnType"
private fun MethodReference.key(): String = "$definingClass->${signature()}"
private fun Method.parameters(): List<String> = parameterTypes.map(Any::toString)

private fun isMessageParserShape(method: Method): Boolean {
    val ret = method.returnType
    val params = method.parameterTypes
    return (ret == OBJECT && params.size == 1) ||
        (AccessFlags.STATIC.isSet(method.accessFlags) &&
            ret == "V" &&
            params.size == 3 &&
            params.all { it.toString().startsWith("L") } &&
            params[2].toString() == STRING)
}

internal fun paramReg(method: Method, index: Int): Int {
    val start = parameterRegisterStart(method as? MutableMethod ?: return -1)
    val self = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val offset = self + method.parameterTypes.take(index).sumOf {
        val t = it.toString()
        if (t == "J" || t == "D") 2 else 1
    }
    return start + offset
}

private fun mutableMethod(method: MutableMethod): MutableMethod = method

private fun previewBridge(name: String, params: List<String>, returnType: String): MutableMethod =
    Fingerprint(
        definingClass = PREVIEW_MESSAGES,
        name = name,
        parameters = params,
        returnType = returnType,
    ).matchOrNull()?.method ?: refuse("missing extension bridge $PREVIEW_MESSAGES->$name")

internal fun findEnumFieldName(clinit: Method, enumClass: String, literal: String): String {
    val code = clinit.implementation?.instructions?.toList()
        ?: refuse("enum initializer has no code")
    val strIndex = code.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as? StringReference)?.string == literal
    }
    if (strIndex < 0) refuse("chat menu enum has no $literal row")
    val sputIndex = (strIndex + 1 until code.size).firstOrNull { at ->
        code[at].opcode == Opcode.SPUT_OBJECT &&
            code[at].field()?.let { it.definingClass == enumClass && it.type == enumClass } == true
    } ?: refuse("chat menu enum never stores $literal")
    return code[sputIndex].field()!!.name
}

private fun pooledString(pool: MethodReference, number: Int): String? {
    val owner = runCatching { classDefBy(pool.definingClass) }.getOrNull() ?: return null
    val method = owner.methods.singleOrNull {
        it.name == pool.name &&
            it.parameterTypes.map(Any::toString) == listOf("I") &&
            it.returnType == pool.returnType
    } ?: return null
    val code = method.implementation?.instructions?.toList() ?: return null
    val address = IntArray(code.size + 1)
    code.forEachIndexed { idx, ins -> address[idx + 1] = address[idx] + ins.codeUnits }
    for (sw in code.indices) {
        if (code[sw].opcode != Opcode.PACKED_SWITCH && code[sw].opcode != Opcode.SPARSE_SWITCH) continue
        val payload = code.getOrNull(
            address.indexOf(address[sw] + (code[sw] as OffsetInstruction).codeOffset),
        ) as? SwitchPayload ?: continue
        val matchCase = payload.switchElements.firstOrNull { it.key == number } ?: continue
        val load = code.getOrNull(address.indexOf(address[sw] + matchCase.offset)) ?: continue
        if (load.opcode == Opcode.CONST_STRING || load.opcode == Opcode.CONST_STRING_JUMBO) {
            return ((load as ReferenceInstruction).reference as StringReference).string
        }
    }
    return null
}

private fun stringLoadedAt(code: List<Instruction>, at: Int): String? {
    val load = code[at]
    if (load.opcode == Opcode.CONST_STRING || load.opcode == Opcode.CONST_STRING_JUMBO) {
        return ((load as ReferenceInstruction).reference as StringReference).string
    }
    val pool = load.call() ?: return null
    val num = code.getOrNull(at - 1) as? NarrowLiteralInstruction ?: return null
    if (load.opcode != Opcode.INVOKE_STATIC ||
        pool.parameterTypes.map(Any::toString) != listOf("I") ||
        pool.returnType != STRING ||
        (num as OneRegisterInstruction).registerA != (load as Instruction35c).registerC
    ) {
        return null
    }
    return pooledString(pool, num.narrowLiteral)
}

private fun loadsString(method: Method, value: String): Boolean {
    val code = method.implementation?.instructions?.toList() ?: return false
    return code.indices.any { stringLoadedAt(code, it) == value }
}

private fun messageKeyReader(builder: Method): Method? {
    if (builder.returnType != OBJECT || builder.parameterTypes.size != 1) return null
    val code = builder.implementation?.instructions?.toList() ?: return null
    val messageReg = (code.firstOrNull { it.opcode == Opcode.NEW_INSTANCE } as? OneRegisterInstruction)?.registerA
        ?: return null
    val readerReg = builder.implementation!!.registerCount - 1
    val target = code.indices.mapNotNull { at ->
        val call = code[at] as? FiveRegisterInstruction ?: return@mapNotNull null
        val ref = code[at].call() ?: return@mapNotNull null
        if (code[at].opcode == Opcode.INVOKE_STATIC &&
            call.registerCount == 3 &&
            call.registerC == readerReg &&
            call.registerD == messageReg &&
            ref.returnType == "V" &&
            ref.parameterTypes.lastOrNull()?.toString() == STRING
        ) {
            ref
        } else {
            null
        }
    }.singleOrNull() ?: return null
    val cls = runCatching { classDefBy(target.definingClass) }.getOrNull() ?: return null
    val m = cls.methods.singleOrNull {
        it.name == target.name &&
            it.returnType == "V" &&
            it.parameterTypes.map(Any::toString) == target.parameterTypes.map(Any::toString)
    } ?: return null
    return m.takeIf { isMessageParserShape(it) }
}

private fun findMessageFields(parser: Method): MessageFields {
    val parse = messageKeyReader(parser)?.takeIf { loadsString(it, KEY_ID) } ?: parser
    val code = parse.implementation?.instructions?.toList() ?: refuse("message parser has no code")
    val address = IntArray(code.size + 1)
    code.forEachIndexed { idx, ins -> address[idx + 1] = address[idx] + ins.codeUnits }

    fun keyAt(key: String): Int = code.indices.filter { stringLoadedAt(code, it) == key }
        .singleOrNull() ?: refuse("message parser does not load \"$key\" once")

    fun storeFrom(from: Int, store: Opcode, key: String): FieldReference {
        val end = minOf(code.size, from + 12)
        for (at in from until end) {
            if (code[at].opcode == store) return code[at].field()!!
            val op = code[at].opcode
            if (op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32) break
        }
        refuse("message parser has no store for \"$key\"")
    }

    fun storeFor(key: String, store: Opcode): FieldReference {
        val at = keyAt(key)
        val branch = (at + 1 until minOf(code.size, at + 8)).firstOrNull {
            code[it].opcode == Opcode.IF_NEZ || code[it].opcode == Opcode.IF_EQZ
        } ?: refuse("message parser's \"$key\" test isn't followed by a branch")
        if (code[branch].opcode == Opcode.IF_EQZ) {
            return storeFrom(branch + 1, store, key)
        }
        val target = address.indexOf(address[branch] + (code[branch] as OffsetInstruction).codeOffset)
        if (target < 0) refuse("message parser's \"$key\" branch lands between instructions")
        return storeFrom(target, store, key)
    }

    val id = storeFor(KEY_ID, Opcode.IPUT_OBJECT)
    val time = storeFor(KEY_TIME, Opcode.IPUT_OBJECT)
    val sender = storeFor(KEY_SENDER, Opcode.IPUT_OBJECT)
    val sent = storeFor(KEY_SENT, Opcode.IPUT_BOOLEAN)
    val text = storeFor(KEY_TEXT, Opcode.IPUT_OBJECT)
    val kind = storeFor(KEY_KIND, Opcode.IPUT_OBJECT)
    val owner = id.definingClass

    val ownerClass = classDefBy(owner)
    if (!AccessFlags.PUBLIC.isSet(ownerClass.accessFlags)) refuse("$owner isn't public")
    for (field in listOf(id, time, sender, sent, text, kind)) {
        if (field.definingClass != owner) refuse("${field.name} lives on ${field.definingClass}, not $owner")
        val declared = ownerClass.fields.firstOrNull { it.name == field.name && it.type == field.type }
            ?: refuse("$owner doesn't declare ${field.name}")
        if (!AccessFlags.PUBLIC.isSet(declared.accessFlags) || AccessFlags.STATIC.isSet(declared.accessFlags)) {
            refuse("${field.name} isn't a public instance field")
        }
    }
    val kindClass = runCatching { classDefBy(kind.type) }.getOrNull()
    val enumKind = kind.takeIf {
        kindClass != null && kindClass.superclass == ENUM && AccessFlags.PUBLIC.isSet(kindClass.accessFlags)
    }
    return MessageFields(owner, id, time, sender, sent, text, enumKind)
}

internal fun writeMessageBridges(
    fields: MessageFields,
    resolveStub: (String, List<String>, String) -> MutableMethod,
) {
    resolveStub("isMessage", listOf(OBJECT), "Z").addInstructions(
        0,
        """
        instance-of p0, p0, ${fields.owner}
        return p0
        """.trimIndent(),
    )
    for ((name, field) in listOf(
        "id" to fields.id,
        "sender" to fields.sender,
        "text" to fields.text,
        "time" to fields.time,
    )) {
        resolveStub(name, listOf(OBJECT), STRING).addInstructions(
            0,
            """
            check-cast p0, ${fields.owner}
            iget-object p0, p0, ${field.definingClass}->${field.name}:${field.type}
            return-object p0
            """.trimIndent(),
        )
    }
    resolveStub("sentByViewer", listOf(OBJECT), "Z").addInstructions(
        0,
        """
        check-cast p0, ${fields.owner}
        iget-boolean p0, p0, ${fields.sent.definingClass}->${fields.sent.name}:Z
        return p0
        """.trimIndent(),
    )
    val kind = fields.kind
    val kindStub = resolveStub("kind", listOf(OBJECT), STRING)
    if (kind == null) {
        kindStub.addInstructions(
            0,
            """
            const/4 p0, 0x0
            return-object p0
            """.trimIndent(),
        )
    } else {
        kindStub.addInstructions(
            0,
            """
            check-cast p0, ${fields.owner}
            iget-object p0, p0, ${kind.definingClass}->${kind.name}:${kind.type}
            if-nez p0, :named
            const/4 p0, 0x0
            return-object p0
            :named
            invoke-virtual {p0}, $ENUM->name()$STRING
            move-result-object p0
            return-object p0
            """.trimIndent(),
        )
    }
}

private fun findThreadIdReader(keyClass: ClassDef): FieldReference? {
    val toStringCode = keyClass.methods.firstOrNull {
        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == STRING
    }?.implementation?.instructions?.toList().orEmpty()
    val prefixIndex = toStringCode.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as? StringReference)?.string == THREAD_KEY_PREFIX
    }
    if (prefixIndex >= 0) {
        val fieldRef = (prefixIndex + 1 until minOf(toStringCode.size, prefixIndex + 8))
            .firstNotNullOfOrNull { idx ->
                if (toStringCode[idx].opcode == Opcode.IGET_OBJECT) toStringCode[idx].field() else null
            }
        if (fieldRef != null && fieldRef.definingClass == keyClass.type && fieldRef.type == STRING) {
            val declared = keyClass.fields.firstOrNull { it.name == fieldRef.name && it.type == STRING }
            if (declared != null && AccessFlags.PUBLIC.isSet(declared.accessFlags) && !AccessFlags.STATIC.isSet(declared.accessFlags)) {
                return fieldRef
            }
        }
    }
    val fallback = keyClass.instanceFields.firstOrNull {
        it.type == STRING && AccessFlags.PUBLIC.isSet(it.accessFlags)
    } ?: return null
    return fallback
}

internal fun installMenuOfferHook(builder: MutableMethod, rowsParamIndex: Int, menuClass: String) {
    val rowsReg = paramReg(builder, rowsParamIndex)
    builder.addInstructions(
        0,
        """
        const-class t0, $menuClass
        move-object/from16 t1, v$rowsReg
        invoke-static {t1, t0}, $PREVIEW_OFFER
        """.trimIndent(),
    )
}

internal fun installMenuLabelHook(
    labels: MutableMethod,
    rowsParamIndex: Int,
    returnIndex: Int,
    arrayReg: Int,
) {
    val rowsReg = paramReg(labels, rowsParamIndex)
    labels.addInstructionsAtControlFlowLabel(
        returnIndex,
        """
        move-object/from16 t0, v$rowsReg
        move-object/from16 t1, v$arrayReg
        invoke-static {t0, t1}, $PREVIEW_LABEL
        """.trimIndent(),
    )
}

internal fun installMenuActionHook(
    action: MutableMethod,
    chosenParamIndex: Int,
    keyParamIndex: Int,
    sessionField: FieldReference,
    analyticsField: FieldReference? = null,
) {
    val thisReg = parameterRegisterStart(action)
    val chosenReg = paramReg(action, chosenParamIndex)
    val keyReg = paramReg(action, keyParamIndex)
    if (analyticsField != null) {
        action.addInstructions(
            0,
            """
            move-object/from16 t0, v$thisReg
            iget-object t1, t0, ${analyticsField.definingClass}->${analyticsField.name}:${analyticsField.type}
            iget-object t0, t0, ${sessionField.definingClass}->${sessionField.name}:${sessionField.type}
            move-object/from16 t2, v$chosenReg
            move-object/from16 t3, v$keyReg
            invoke-static {t2, t0, t3, t1}, $PREVIEW_OPEN_WITH_ANALYTICS
            move-result t0
            if-eqz t0, :jelly_instagram
            return-void
            """.trimIndent(),
            ExternalLabel("jelly_instagram", action.getInstruction(0)),
        )
    } else {
        action.addInstructions(
            0,
            """
            move-object/from16 t0, v$thisReg
            iget-object t0, t0, ${sessionField.definingClass}->${sessionField.name}:${sessionField.type}
            move-object/from16 t1, v$chosenReg
            move-object/from16 t2, v$keyReg
            invoke-static {t1, t0, t2}, $PREVIEW_OPEN
            move-result t0
            if-eqz t0, :jelly_instagram
            return-void
            """.trimIndent(),
            ExternalLabel("jelly_instagram", action.getInstruction(0)),
        )
    }
}

internal fun installDMSeenGhostHook(method: MutableMethod, threadIdParamIndex: Int = 2) {
    val threadIdReg = paramReg(method, threadIdParamIndex)
    method.addInstructions(
        0,
        """
        move-object/from16 t0, v$threadIdReg
        invoke-static {t0}, $CHAT_PREVIEW->shouldSuppressSeen($STRING)Z
        move-result t0
        if-eqz t0, :jelly_seen_continue
        return-void
        """.trimIndent(),
        ExternalLabel("jelly_seen_continue", method.getInstruction(0)),
    )
}

internal fun installNativeThreadLaunchHook(method: MutableMethod) {
    method.addInstructions(
        0,
        "invoke-static {}, $CHAT_PREVIEW->onNativeThreadLaunch()V",
    )
}

internal fun installThreadFragmentLifecycleHooks(
    onCreateMethod: MutableMethod,
    onDestroyMethod: MutableMethod,
) {
    val createThis = parameterRegisterStart(onCreateMethod)
    onCreateMethod.addInstructions(
        0,
        "invoke-static/range {v$createThis .. v$createThis}, $CHAT_PREVIEW->onThreadFragmentCreated($OBJECT)V",
    )
    val destroyThis = parameterRegisterStart(onDestroyMethod)
    onDestroyMethod.addInstructions(
        0,
        "invoke-static/range {v$destroyThis .. v$destroyThis}, $CHAT_PREVIEW->onThreadFragmentDestroyed($OBJECT)V",
    )
}

internal fun installThreadArgsScrollHook(method: MutableMethod) {
    val code = method.instructions.toList()
    val retIndex = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
    if (retIndex < 0) return
    val retReg = (code[retIndex] as OneRegisterInstruction).registerA
    method.addInstructionsAtControlFlowLabel(
        retIndex,
        """
        move-object/from16 t0, v$retReg
        invoke-static {t0}, $CHAT_PREVIEW->applyPendingScrollTarget($BUNDLE)V
        """.trimIndent(),
    )
}

internal fun installOpenThreadBridge(
    stub: MutableMethod,
    launcherBaseClass: String,
    factoryName: String,
    factoryReturnType: String,
    analyticsType: String,
    launcherImplClass: String,
    setThreadKeyName: String,
    launchName: String,
) {
    stub.addInstructions(
        0,
        """
        check-cast p0, $ACTIVITY
        check-cast p1, $analyticsType
        check-cast p2, $USER_SESSION
        const-string t0, "inbox"
        invoke-static {p0, p1, p2, t0}, $launcherBaseClass->$factoryName($ACTIVITY$analyticsType$USER_SESSION$STRING)$factoryReturnType
        move-result-object p0
        check-cast p3, $THREAD_KEY
        invoke-virtual {p0, p3}, $launcherImplClass->$setThreadKeyName($THREAD_KEY)V
        invoke-virtual {p0}, $launcherBaseClass->$launchName()V
        const/4 t0, 0x1
        return t0
        """.trimIndent(),
    )
}

internal fun installMessagePeekUpsellHook(method: MutableMethod) {
    method.addInstructions(
        0,
        """
        invoke-static {}, $CHAT_PREVIEW->hidePlusUpsell()Z
        move-result t0
        if-eqz t0, :jelly_instagram
        sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        return-object t0
        """.trimIndent(),
        ExternalLabel("jelly_instagram", method.getInstruction(0)),
    )
}

@Suppress("unused")
val previewChatsPatch =
    patch(
        name = PREVIEW_CHATS_PATCH,
        description = "Long press a chat in your messages and tap Preview to read its newest messages without opening it or sending Seen, with configurable quick reply, mark as read, timestamps, and menu placement.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(settingsPatch)

        execute {
            val menuInit = ChatMenuActionsFingerprint.method
            val menuClass = menuInit.definingClass
            val unreadFieldName = findEnumFieldName(menuInit, menuClass, MARK_AS_UNREAD)

            val builder = Fingerprint(
                returnType = "V",
                filters = listOf(
                    fieldAccess(
                        definingClass = menuClass,
                        name = unreadFieldName,
                        opcode = Opcode.SGET_OBJECT,
                    ),
                    methodCall(
                        definingClass = LIST,
                        name = "add",
                        parameters = listOf(OBJECT),
                        returnType = "Z",
                        location = MatchAfterWithin(2),
                    ),
                ),
                custom = { method, _ ->
                    AccessFlags.STATIC.isSet(method.accessFlags) &&
                        CAPABILITIES in method.parameters() &&
                        LIST in method.parameters()
                },
            ).method
            val rowsParam = builder.parameters().indexOf(LIST)

            val labels = ChatMenuLabelsFingerprint.method
            val labelRowsParam = labels.parameters().indexOf(LIST)
            val labelCode = labels.instructions.toList()
            val labelReturnAt = labelCode.indices
                .filter { labelCode[it].opcode == Opcode.RETURN_OBJECT }
                .one("return of chat menu labels")
            val labelArrayReg = (labelCode[labelReturnAt] as OneRegisterInstruction).registerA

            val actionFingerprint = Fingerprint(
                classFingerprint = ChatMenuLabelsFingerprint,
                returnType = "V",
                filters = listOf(
                    methodCall(definingClass = ENUM, name = "ordinal"),
                ),
                custom = { method, _ ->
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.name != "<init>" &&
                        method.parameters().count { it == menuClass } == 1 &&
                        method.parameters().count { it == THREAD_KEY } == 1
                },
            )
            val action = actionFingerprint.matchOrNull()?.method
                ?: Fingerprint(
                    returnType = "V",
                    filters = listOf(
                        methodCall(definingClass = ENUM, name = "ordinal"),
                    ),
                    custom = { method, _ ->
                        !AccessFlags.STATIC.isSet(method.accessFlags) &&
                            method.name != "<init>" &&
                            method.parameters().count { it == menuClass } == 1 &&
                            method.parameters().count { it == THREAD_KEY } == 1
                    },
                ).method

            val actionParams = action.parameters()
            val chosenParam = actionParams.indexOf(menuClass)
            val keyParam = actionParams.indexOf(THREAD_KEY)
            val actionClass = classDefBy(action.definingClass)
            val sessionField = actionClass.instanceFields
                .filter { it.type == USER_SESSION }
                .toList()
                .one("UserSession field on chat menu action handler")

            // DirectThreadStore interface + full-list method + getter
            val storeImplClass = classDefBy(DirectThreadStoreFingerprint.method.definingClass)
            fun listMethods(type: ClassDef) = type.methods.filter {
                it.parameters() == listOf(THREAD_KEY, "Z") && it.returnType == LIST
            }
            val storeFace = storeImplClass.interfaces
                .mapNotNull { runCatching { classDefBy(it) }.getOrNull() }
                .filter { AccessFlags.INTERFACE.isSet(it.accessFlags) && listMethods(it).isNotEmpty() }
                .toList()
                .one("chat store interface")
            val listCandidates = listMethods(storeFace)
            val storeMessagesMethod = if (listCandidates.size == 1) {
                listCandidates.single()
            } else {
                listCandidates.filter { candidate ->
                    listCandidates.any { other ->
                        other !== candidate &&
                            storeImplClass.methods.firstOrNull { it.signature() == other.signature() }
                                ?.implementation?.instructions
                                ?.any { it.call()?.signature() == candidate.signature() } == true
                    }
                }.toList().one("full list of chat messages in store")
            }
            val storeGetterMethod = Fingerprint(
                returnType = storeFace.type,
                parameters = listOf(USER_SESSION),
                custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
            ).method

            // Inbox composer send call + getter
            val composerMethod = InboxComposerSenderFingerprint.method
            val composerCode = composerMethod.instructions.toList()
            val sendRef = composerCode.mapNotNull { it.call() }.distinctBy { it.key() }.singleOrNull {
                it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf(THREAD_KEY, STRING, STRING)
            } ?: refuse("missing inbox composer send call")
            val senderGetterRef = composerCode.mapNotNull { it.call() }.firstOrNull {
                it.definingClass == sendRef.definingClass &&
                    it.returnType == sendRef.definingClass &&
                    it.parameterTypes.map(Any::toString) == listOf(USER_SESSION)
            } ?: refuse("missing inbox composer sender getter")

            // Direct message parser fields
            val parser = Fingerprint(
                strings = listOf(MEDIA_ITEM_KEY),
                custom = { method, _ ->
                    isMessageParserShape(method) &&
                        listOf(VISUAL_MEDIA_KEY, MEDIA_ITEM_KEY, KEY_SENT, RAVEN_MEDIA_KEY).let { keys ->
                            val own = keys.filter { loadsString(method, it) }
                            own.size == keys.size ||
                                messageKeyReader(method)?.let { shared ->
                                    (keys - own.toSet()).all { loadsString(shared, it) }
                                } == true
                        }
                },
            ).matchOrNull()?.method ?: DirectMessageParserFingerprint.method
            val messageFields = findMessageFields(parser)

            // UserSession.getUserId()
            val sessionClass = classDefBy(USER_SESSION)
            val getUserIdMethod = sessionClass.methods.singleOrNull {
                it.name == "getUserId" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == STRING &&
                    !AccessFlags.STATIC.isSet(it.accessFlags)
            } ?: refuse("UserSession missing getUserId()")

            // Optional Ghost Mode thread opening (DirectThreadLauncher + DMSeenFingerprint)
            val launchMatch = DirectThreadLauncherBaseFingerprint.matchOrNull()
            val launchMethod = launchMatch?.method
            val launcherBaseClass = launchMatch?.originalClassDef
            val launcherFactory = launcherBaseClass?.methods?.singleOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size == 4 &&
                    m.parameterTypes[0].toString() == ACTIVITY &&
                    m.parameterTypes[2].toString() == USER_SESSION &&
                    m.parameterTypes[3].toString() == STRING &&
                    m.returnType != "V"
            }
            val analyticsType = launcherFactory?.parameterTypes?.get(1)?.toString()
            val analyticsField = analyticsType?.let { type ->
                actionClass.instanceFields.singleOrNull { it.type == type }
            }
            val launcherImplClass = launcherFactory?.let { runCatching { classDefBy(it.returnType) }.getOrNull() }
            val setThreadKeyMethod = launcherImplClass?.methods?.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.map(Any::toString) == listOf(THREAD_KEY) &&
                    m.returnType == "V" &&
                    loadsString(m, "DirectThreadLauncher_setThreadKey")
            }
            val seenMethod = DMSeenFingerprint.matchOrNull()?.method?.takeIf { m ->
                m.parameterTypes.size >= 3 &&
                    m.parameterTypes[0].toString() == USER_SESSION &&
                    m.parameterTypes[2].toString() == STRING
            }

            // Write core hooks
            installMenuOfferHook(builder, rowsParam, menuClass)
            installMenuLabelHook(labels, labelRowsParam, labelReturnAt, labelArrayReg)
            installMenuActionHook(
                action,
                chosenParam,
                keyParam,
                sessionField,
                if (launcherFactory != null && setThreadKeyMethod != null && launchMethod != null && seenMethod != null) analyticsField else null,
            )

            if (launchMethod != null &&
                launcherFactory != null &&
                analyticsType != null &&
                analyticsField != null &&
                launcherImplClass != null &&
                setThreadKeyMethod != null &&
                seenMethod != null
            ) {
                installDMSeenGhostHook(seenMethod, 2)
                installNativeThreadLaunchHook(launchMethod)

                val argsBundleMethod = Fingerprint(
                    definingClass = launcherImplClass.type,
                    returnType = BUNDLE,
                    strings = listOf("DirectFragment.DIRECT_FRAGMENT_ARGUMENT_SCROLL_TO_MESSAGE_ID"),
                ).matchOrNull()?.method
                if (argsBundleMethod != null) {
                    installThreadArgsScrollHook(argsBundleMethod)
                }

                if (DirectThreadToggleControllerFingerprint.matchOrNull() != null) {
                    val onCreate = Fingerprint(
                        classFingerprint = DirectThreadToggleControllerFingerprint,
                        name = "onCreate",
                        parameters = listOf(BUNDLE),
                        returnType = "V",
                    ).matchOrNull()?.method
                    val onDestroy = Fingerprint(
                        classFingerprint = DirectThreadToggleControllerFingerprint,
                        name = "onDestroy",
                        parameters = emptyList(),
                        returnType = "V",
                    ).matchOrNull()?.method
                    if (onCreate != null && onDestroy != null) {
                        installThreadFragmentLifecycleHooks(onCreate, onDestroy)
                    }
                }

                previewBridge("canOpenThread", emptyList(), "Z").addInstructions(
                    0,
                    """
                    const/4 t0, 0x1
                    return t0
                    """.trimIndent(),
                )
                installOpenThreadBridge(
                    previewBridge("openThread", listOf(OBJECT, OBJECT, OBJECT, OBJECT), "Z"),
                    launcherBaseClass!!.type,
                    launcherFactory.name,
                    launcherFactory.returnType,
                    analyticsType,
                    launcherImplClass.type,
                    setThreadKeyMethod.name,
                    launchMethod.name,
                )
            }

            val storeCallType = if (AccessFlags.INTERFACE.isSet(storeFace.accessFlags)) "invoke-interface" else "invoke-virtual"
            previewBridge("messages", listOf(OBJECT, OBJECT, "Z"), LIST).addInstructions(
                0,
                """
                check-cast p0, $USER_SESSION
                invoke-static {p0}, ${storeGetterMethod.definingClass}->${storeGetterMethod.name}(${USER_SESSION})${storeFace.type}
                move-result-object p0
                check-cast p1, $THREAD_KEY
                $storeCallType {p0, p1, p2}, ${storeFace.type}->${storeMessagesMethod.signature()}
                move-result-object p0
                return-object p0
                """.trimIndent(),
            )

            val senderClass = runCatching { classDefBy(sendRef.definingClass) }.getOrNull()
            val sendInvokeOp = if (senderClass != null && AccessFlags.INTERFACE.isSet(senderClass.accessFlags)) {
                "invoke-interface"
            } else {
                "invoke-virtual"
            }
            previewBridge("send", listOf(OBJECT, OBJECT, STRING, STRING), "V").addInstructions(
                0,
                """
                check-cast p0, $USER_SESSION
                invoke-static {p0}, ${senderGetterRef.key()}
                move-result-object p0
                check-cast p1, $THREAD_KEY
                const-string p3, "$INBOX_COMPOSER"
                $sendInvokeOp {p0, p1, p2, p3}, ${sendRef.key()}
                return-void
                """.trimIndent(),
            )

            previewBridge("accountId", listOf(OBJECT), STRING).addInstructions(
                0,
                """
                check-cast p0, $USER_SESSION
                invoke-virtual {p0}, $USER_SESSION->${getUserIdMethod.name}()$STRING
                move-result-object p0
                return-object p0
                """.trimIndent(),
            )

            writeMessageBridges(messageFields, ::previewBridge)

            // Optional Mark as read bridges (best-effort from MarkThreadAsReadRequestHandler)
            val route = MarkReadRouteFingerprint.matchOrNull()?.method
            val keyClass = runCatching { classDefBy(THREAD_KEY) }.getOrNull()
            val threadIdField = keyClass?.let { findThreadIdReader(it) }
            if (route != null && threadIdField != null) {
                val routeCode = route.instructions.toList()
                val seenSendRef = routeCode.mapNotNull { it.call() }.distinctBy { it.key() }.singleOrNull {
                    it.returnType == "V" &&
                        it.parameterTypes.size == 5 &&
                        it.parameterTypes[0].toString() == USER_SESSION &&
                        it.parameterTypes[1].toString().startsWith("L") &&
                        it.parameterTypes.drop(2).map(Any::toString) == listOf(STRING, STRING, STRING)
                }
                val markUnreadRef = routeCode.mapNotNull { it.call() }.distinctBy { it.key() }.singleOrNull {
                    it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == listOf(USER_SESSION, THREAD_KEY, "Z")
                }
                if (seenSendRef != null && markUnreadRef != null) {
                    previewBridge("threadId", listOf(OBJECT), STRING).addInstructions(
                        0,
                        """
                        check-cast p0, $THREAD_KEY
                        iget-object p0, p0, ${threadIdField.definingClass}->${threadIdField.name}:${threadIdField.type}
                        return-object p0
                        """.trimIndent(),
                    )
                    previewBridge("sendSeen", listOf(OBJECT, OBJECT, STRING, STRING, STRING), "V").addInstructions(
                        0,
                        """
                        check-cast p0, $USER_SESSION
                        check-cast p1, ${seenSendRef.parameterTypes[1]}
                        invoke-static {p0, p1, p2, p3, p4}, ${seenSendRef.key()}
                        return-void
                        """.trimIndent(),
                    )
                    previewBridge("markUnread", listOf(OBJECT, OBJECT, "Z"), "V").addInstructions(
                        0,
                        """
                        check-cast p0, $USER_SESSION
                        check-cast p1, $THREAD_KEY
                        invoke-static {p0, p1, p2}, ${markUnreadRef.key()}
                        return-void
                        """.trimIndent(),
                    )
                    previewBridge("hasMarkReadHooks", emptyList(), "Z").addInstructions(
                        0,
                        """
                        const/4 t0, 0x1
                        return t0
                        """.trimIndent(),
                    )
                }
            }

            MessagePeekUpsellCheckFingerprint.matchOrNull()?.method?.let(::installMessagePeekUpsellHook)

            placeChatMenus()
            enableSettings("previewChats")
        }
    }
