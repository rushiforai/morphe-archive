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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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
private const val CONVERSATION = "Ldy3;"
private const val CONVERSATION_FIELD = "U1"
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
    // The chat presenter (rd4) holds the current conversation.
    check(mutableClassDefBy(CHAT_PRESENTER).fields.any { it.name == CONVERSATION_FIELD && it.type == CONVERSATION })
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
    description = "Sends a long text typed in a 1-1 chat as a .txt file instead of splitting it into many messages, and raises the input limit to 100000 characters.",
    default = true,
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
        //    method goes on to clear the composer exactly as after a normal send. The null `gvl` register (vS+4,
        //    a literal 0 here) carries the chat presenter (rd4, which holds the current conversation in U1) into the
        //    call and is zeroed again. (A high register cannot be the target of iget-object, hence the move.)
        check(ChatSendClickFingerprint.matchAll(1..1).size == 1)
        val send = ChatSendClickFingerprint.method
        check(send.definingClass == CHAT_PRESENTER) { "Unexpected send handler owner ${send.definingClass}" }
        val code = send.implementation!!.instructions.toList()
        val calls = code.indices.filter { index ->
            val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
            code[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE && ref != null && ref.definingClass == SEND_PRESENTER &&
                "${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == SEND_TEXT_DESCRIPTOR
        }
        check(calls.size == 1) { "Expected one nr4.r call in rd4.u7, found ${calls.size}" }
        val callIndex = calls.single()
        val call = code[callIndex] as RegisterRangeInstruction
        val first = call.startRegister
        check(call.registerCount == 10) { "Unexpected nr4.r argument count ${call.registerCount}" }
        check(send.implementation!!.registerCount > first + 9)
        val conversationRegister = first + 4

        // The composer's conversation is read into a register just before: reuse that `this` register.
        val conversationRead = (callIndex - 1 downTo 0).first { index ->
            val ref = (code[index] as? ReferenceInstruction)?.reference as? FieldReference
            code[index].opcode == Opcode.IGET_OBJECT && ref != null && ref.definingClass == CHAT_PRESENTER &&
                ref.name == CONVERSATION_FIELD && ref.type == CONVERSATION
        }
        val thisRegister = (code[conversationRead] as TwoRegisterInstruction).registerB
        fun writesRegister(index: Int, register: Int) =
            code[index].opcode.setsRegister() && (code[index] as? OneRegisterInstruction)?.registerA == register
        check((conversationRead + 1 until callIndex).none { writesRegister(it, thisRegister) }) {
            "rd4.u7: the presenter register is overwritten before the send call"
        }
        // vS+4 is the literal null `gvl` argument: its last write before the call must be `const vN, 0`.
        val gvlWrite = (callIndex - 1 downTo 0).first { writesRegister(it, conversationRegister) }
        val gvlLiteral = code[gvlWrite]
        check(gvlLiteral.opcode == Opcode.CONST_16 || gvlLiteral.opcode == Opcode.CONST_4 || gvlLiteral.opcode == Opcode.CONST)
        check((gvlLiteral as NarrowLiteralInstruction).narrowLiteral == 0) { "rd4.u7: nr4.r quote argument is not null" }
        // Nothing may read vS+4 between its null write and the call except the call itself.
        check((gvlWrite + 1 until callIndex).none { index ->
            val instruction = code[index]
            (instruction as? OneRegisterInstruction)?.registerA == conversationRegister ||
                (instruction as? TwoRegisterInstruction)?.registerB == conversationRegister
        })
        send.requireFallThrough(callIndex)

        send.addInstructionsWithLabels(callIndex, """
            move-object/from16 v$conversationRegister, v$thisRegister
            invoke-static/range {v$first .. v${first + 9}}, $LONG_TEXT_FILE->$HANDLE_SEND
            move-result v$conversationRegister
            if-eqz v$conversationRegister, :nezumi_run
            const/16 v$conversationRegister, 0x0
            goto :nezumi_handled
            :nezumi_run
            const/16 v$conversationRegister, 0x0
        """.trimIndent(), ExternalLabel("nezumi_handled", send.getInstruction(callIndex + 1)))

        check(send.getInstruction(callIndex).opcode == Opcode.MOVE_OBJECT_FROM16) { "rd4.u7: hook was not inserted" }
        check(send.getInstruction(callIndex + 1).opcode == Opcode.INVOKE_STATIC_RANGE) { "rd4.u7: hook call was not inserted" }
        registerHooks(PatchId.SEND_LONG_TEXT_AS_FILE, limit, send)
        attachNezumiSettings("attachSendLongTextAsFile")
    }
}
