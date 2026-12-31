package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STRING = "Ljava/lang/String;"

// Composer cap getter ba00.a(): `vpl.f("features@messages@max_char", 10000)`, 10000 when the config is below 100.
private object ComposerMaxCharFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(string("features@messages@max_char"), literal(10000)),
)

// Send-button handler rd4.u7(): the only method that tracks the "qm_send_from_chatbar" quick-message event, which it
// does before it flattens the composer and calls nr4.r(text, convId, mentions, quote, extras, ...).
private object ChatSendClickFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(string("qm_send_from_chatbar")),
)

private const val CHAT_PRESENTER = "Lrd4;"
private const val SEND_PRESENTER = "Lnr4;"
private const val SEND_TEXT_DESCRIPTOR = "r(Ljava/lang/String;Ljava/lang/String;Lljg;Lgvl;Llng;ZZLaro;Lymn;)V"

private const val HANDLE_SEND = "handleSend(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;" +
    "Ljava/lang/Object;Ljava/lang/Object;ZZLjava/lang/Object;Ljava/lang/Object;)Z"

/** Inserted code must be reached by fall-through: a jump to [index] would bypass it. */
private fun MutableMethod.requireFallThrough(index: Int) {
    val targeted = implementation!!.instructions.any { instruction ->
        when (instruction) {
            is BuilderOffsetInstruction -> instruction.target.location.index == index
            is BuilderSwitchPayload -> instruction.switchElements.any { it.target.location.index == index }
            else -> false
        }
    }
    check(!targeted) { "Send long text as file: $definingClass->$name instruction $index is a branch target" }
}

private fun hasMethod(type: String, name: String, params: List<String>, returns: String, static: Boolean? = null) =
    mutableClassDefBy(type).methods.any {
        it.name == name && it.returnType == returns && it.parameterTypes.map { p -> p.toString() } == params &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            (static == null || AccessFlags.STATIC.isSet(it.accessFlags) == static)
    }

private fun hasField(type: String, name: String, fieldType: String, static: Boolean = false) =
    mutableClassDefBy(type).fields.any {
        it.name == name && it.type == fieldType && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            AccessFlags.STATIC.isSet(it.accessFlags) == static
    }

private fun isPublicClass(type: String) = AccessFlags.PUBLIC.isSet(mutableClassDefBy(type).accessFlags)

/**
 * Every Zalo class, method and field the extension reflects on, so a Zalo update fails the patch instead of
 * failing on the user's device. LongTextFile keeps the matching names in one place.
 */
private fun checkReflectedMembers() {
    listOf("Lnr4;", "Ldy3;", "Lh04;", "Lymn;", "Lljg;", "Llng;", "Lvpl;", "Laak;", "Lmkn;", "Lcm6;", "Ljca;",
        "Lbm6;", "Lugl;", "Lkz4;", "Ln84;").forEach { type ->
        check(isPublicClass(type)) { "Send long text as file: $type is not public" }
    }
    // nr4 holds the current conversation.
    check(hasField(SEND_PRESENTER, "i", "Ljava/lang/Object;"))
    // Chat presenter: send a built message, chat kind (page chats keep Zalo's own send).
    check(hasMethod("Lnr4;", "t", listOf("Ldy3;", "Lh04;", "Lymn;"), "V", static = false))
    check(hasMethod("Lnr4;", "h", emptyList(), "Ln84;", static = false))
    check(mutableClassDefBy("Ln84;").fields.any {
        it.name == "SINGLE_PAGE" && AccessFlags.ENUM.isSet(it.accessFlags)
    })
    check(hasField("Lymn;", "c", "Lymn;", static = true))
    check(hasMethod("Lljg;", "j", emptyList(), "I", static = false))
    // Remote config int (max_byte) and the "conversation rejects sending" guard.
    check(hasMethod("Lvpl;", "f", listOf(STRING, "I"), "I", static = true))
    check(hasMethod("Laak;", "q", listOf(STRING), "Z", static = true))
    // Send-file use case, shared with call recording auto-send: file info -> params -> message.
    check(hasMethod("Lcom/zing/zalo/MainApplication;", "a", listOf("Lkz4;"), "Ljava/lang/Object;", static = false))
    check(hasMethod("Lugl;", "a", listOf("Ljava/lang/Class;"), "Lkz4;", static = true))
    check(hasField("Lmkn;", "s", "Lcm6;"))
    check(hasMethod("Lcm6;", "C", listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"), "Ljava/lang/Object;",
        static = false))
    check(hasMethod("Ljca;", "<init>", listOf(STRING, STRING, STRING, "J", "J", "J", STRING), "V"))
    check(hasMethod("Lbm6;", "<init>", listOf(STRING, "Ljca;", "I"), "V"))
}

@Suppress("unused")
val sendLongTextAsFilePatch = patch(
    name = "Send long text as file",
    description = "Sends a long text typed in a 1-1 or group chat as a .txt file instead of splitting it into many messages, and raises the input limit to 100000 characters.",
    default = true,
) {
    category("Chat")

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
        registerApplied(PatchId.SEND_LONG_TEXT_AS_FILE)
        checkReflectedMembers()

        // 1) Composer cap: ba00.a() returns LongTextFile.composerLimit() (100000, or 0 = Zalo's own) first.
        check(ComposerMaxCharFingerprint.matchAll(1..1).size == 1)
        val limit = ComposerMaxCharFingerprint.method
        check(limit.implementation!!.registerCount >= 1)
        limit.requireFallThrough(0)
        limit.addInstructionsWithLabels(0, """
            invoke-static {}, $LONG_TEXT_FILE->composerLimit()I
            move-result v0
            if-eqz v0, :nezumi_original
            return v0
        """.trimIndent(), ExternalLabel("nezumi_original", limit.getInstruction(0)))

        // 2) Send button: rd4.u7() ends its text path with
        //    `nr4.r(text, convId, mentions, null, extras, true, z2, stt, tracking)` (invoke-virtual/range vS..vS+9).
        //    Before it, ask LongTextFile whether to send the text as a file; if it did, jump past the call. The
        //    method goes on to clear the composer exactly as after a normal send. The literal `true` argument
        //    (vS+6) holds the hook's result, then gets its value back. Replies are sent by rd4.o1() and not hooked.
        check(ChatSendClickFingerprint.matchAll(1..1).size == 1)
        val send = ChatSendClickFingerprint.method
        check(send.definingClass == CHAT_PRESENTER) { "Unexpected send handler owner ${send.definingClass}" }
        val code = send.implementation!!.instructions.toList()
        val callIndex = code.indices.single { index ->
            val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
            code[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE && ref != null && ref.definingClass == SEND_PRESENTER &&
                "${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == SEND_TEXT_DESCRIPTOR
        }
        val call = code[callIndex] as RegisterRangeInstruction
        val first = call.startRegister
        check(call.registerCount == 10) { "Unexpected nr4.r argument count ${call.registerCount}" }
        val flag = first + 6
        val flagWrite = code.subList(0, callIndex).last {
            it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == flag
        }
        check((flagWrite as? NarrowLiteralInstruction)?.narrowLiteral == 1) { "rd4.u7: nr4.r argument 6 is not true" }
        send.requireFallThrough(callIndex)

        send.addInstructionsWithLabels(callIndex, """
            invoke-static/range {v$first .. v${first + 9}}, $LONG_TEXT_FILE->$HANDLE_SEND
            move-result v$flag
            if-nez v$flag, :nezumi_handled
            const/16 v$flag, 0x1
        """.trimIndent(), ExternalLabel("nezumi_handled", send.getInstruction(callIndex + 1)))

        check(send.getInstruction(callIndex).opcode == Opcode.INVOKE_STATIC_RANGE) { "rd4.u7: hook was not inserted" }
        registerHooks(PatchId.SEND_LONG_TEXT_AS_FILE, limit, send)
        attachNezumiSettings("attachSendLongTextAsFile")
    }
}
