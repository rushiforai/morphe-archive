package app.template.patches.aquamail.attachments

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_AQUAMAIL
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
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
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Warn about forgotten attachments"
internal const val ATTACHMENT_REMINDER = "Lapp/template/extension/aquamail/AttachmentReminder;"
internal const val SEND_OPTIONS = "Lorg/kman/AquaMail/mail/SendOptions;"
internal const val WEB_EDITOR = "Lorg/kman/AquaMail/newmessage/MessageEditorWebView;"
internal const val PLAIN_EDITOR = "Lcom/commonsware/cwac/richedit/RichEditText;"
private const val PART_ENTITY = "Lorg/kman/AquaMail/data/MailDbHelpers\$PART\$Entity;"
private const val MAIL_ACCOUNT_ALIAS = "Lorg/kman/AquaMail/mail/MailAccountAlias;"
private const val CONTEXT = "Landroid/content/Context;"
private const val LIST = "Ljava/util/List;"
private const val OBJECT = "Ljava/lang/Object;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val STRING = "Ljava/lang/String;"

/** AttachmentReminder.INLINE: the part type of an image inside the text. */
private const val INLINE_PART = 3

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference
private fun Instruction.method() = reference() as? MethodReference
private fun Instruction.field() = reference() as? FieldReference
private fun FieldReference.smali() = "$definingClass->$name:$type"
private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun Method.code() = implementation?.instructions?.toList().orEmpty()

private fun <T> List<T>.only(what: String): T = singleOrNull() ?: throw PatchException("$PATCH: found $what $size times, expected 1")

/** What the extension needs of the app, read from the send method and the compose screen. */
private class SendAnchors(
    /** The instruction the send options are made at: every check of the app has passed. */
    val index: Int,
    /** Holds the activity there. */
    val activity: Int,
    /** Written before it is read after that point. */
    val scratch: Int,
    val parts: FieldReference,
    val partList: MethodReference,
    val removed: FieldReference,
    val type: FieldReference,
)

private fun sendAnchors(send: Method): SendAnchors {
    val code = send.code()
    val options = code.indices.filter {
        code[it].opcode == Opcode.NEW_INSTANCE && (code[it].reference() as TypeReference).type == SEND_OPTIONS
    }.only("the send options")
    val self = send.implementation!!.registerCount - 3

    // new-instance, its constructor, then a field of the screen into a register that is free until then.
    val next = code[options + 2] as? TwoRegisterInstruction
    if (code[options + 1].method()?.name != "<init>" || next == null || next.opcode != Opcode.IGET_OBJECT || next.registerB != self) {
        throw PatchException("$PATCH: the code behind the send options changed")
    }

    // getActivity() opens the method; the dialog made from the options still gets that register as its context.
    val activity = (code[1] as? OneRegisterInstruction)?.registerA ?: throw PatchException("$PATCH: the activity is not read first")
    val dialog = (options until code.size).filter { index ->
        code[index].opcode == Opcode.INVOKE_STATIC &&
            code[index].method()?.parameterTypes?.map(CharSequence::toString)?.take(2) == listOf(CONTEXT, SEND_OPTIONS)
    }.only("the dialog for the send options")
    if (code[0].method()?.name != "getActivity" || code[1].opcode != Opcode.MOVE_RESULT_OBJECT ||
        (code[dialog] as FiveRegisterInstruction).registerC != activity
    ) {
        throw PatchException("$PATCH: the activity is not kept in one register")
    }
    if (activity == next.registerA) throw PatchException("$PATCH: v$activity is no free register")

    // The loop over the message's parts that looks for missing files: it skips removed parts and inline images.
    val list = (1 until options).filter { index ->
        code[index].opcode == Opcode.INVOKE_VIRTUAL && code[index].method()?.let { it.returnType == LIST && it.parameterTypes.isEmpty() } == true
    }.only("the message's parts")
    val parts = code[list - 1].field()
    if (parts == null || code[list - 1].opcode != Opcode.IGET_OBJECT || parts.definingClass != send.definingClass) {
        throw PatchException("$PATCH: the parts are not read from the compose screen")
    }
    val cast = (list until options).first { code[it].opcode == Opcode.CHECK_CAST }
    val part = (code[cast].reference() as TypeReference).type
    val removed = code[cast + 1].field()
    if (removed == null || code[cast + 1].opcode != Opcode.IGET_BOOLEAN || removed.definingClass != part || code[cast + 2].opcode != Opcode.IF_NEZ) {
        throw PatchException("$PATCH: the parts loop does not skip removed parts first")
    }
    val type = code[cast + 3].field()
    if (type == null || type.definingClass != PART_ENTITY || type.name != "type" || type.type != "I" ||
        (code[cast + 4] as? NarrowLiteralInstruction)?.narrowLiteral != INLINE_PART || code[cast + 5].opcode != Opcode.IF_EQ
    ) {
        throw PatchException("$PATCH: the parts loop does not skip inline images next")
    }
    return SendAnchors(options, activity, next.registerA, parts, code[list].method()!!, removed, type)
}

private fun BytecodePatchContext.fillStub(name: String, smali: String) {
    val stub = mutableClassDefBy(ATTACHMENT_REMINDER).methods.singleOrNull { it.name == name }
        ?: throw PatchException("$ATTACHMENT_REMINDER->$name is gone")
    if (stub.code().size > 2) throw PatchException("$ATTACHMENT_REMINDER->$name is not an empty stub")
    stub.addInstructionsWithLabelsChecked(0, smali.trimIndent())
}

private fun ClassDef.fieldOfType(type: String): String = fields.filter { it.type == type }.only("a $type of the compose screen").smali()

// 2026-12-26, 2.8.4. The question comes after the app's own checks, right before it makes the send options.
@Suppress("unused")
val warnAboutForgottenAttachmentsPatch = bytecodePatch(
    name = PATCH,
    description = "Asks before sending when your message mentions an attachment but has none.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_AQUAMAIL)
    extendWith("extensions/aquamail.mpe")

    execute {
        val send = SendMessageFingerprint.method
        val screen = mutableClassDefBy(send.definingClass)
        val anchors = sendAnchors(send)

        // 1. The signature: the one method that picks it for this message without arguments, and the plain text of what
        //    it returns, taken from the method that looks for that signature in the editor's text.
        val signature = screen.methods.filter { method ->
            method.parameterTypes.isEmpty() && method.returnType.startsWith("L") &&
                method.code().any { it.field()?.let { f -> f.definingClass == MAIL_ACCOUNT_ALIAS && f.name == "mSignature" } == true }
        }.only("the message's signature")
        val signatureText = screen.methods.filter { method ->
            method.returnType == "I" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;", signature.returnType)
        }.only("the search for the signature").code().firstOrNull { it.opcode == Opcode.IGET_OBJECT }?.field()
            ?.takeIf { it.definingClass == signature.returnType && it.type == STRING }
            ?: throw PatchException("$PATCH: the signature's text is not read first")

        // 2. The extension's accessors.
        val self = "check-cast p0, ${send.definingClass}"
        fillStub("send", "$self\ninvoke-virtual { p0, p1, p2 }, ${send.definingClass}->${send.name}(ZZ)V\nreturn-void")
        fillStub(
            "parts",
            """
                $self
                iget-object p0, p0, ${anchors.parts.smali()}
                invoke-virtual { p0 }, ${anchors.partList.smali()}
                move-result-object p0
                return-object p0
            """,
        )
        fillStub("isRemoved", "check-cast p0, ${anchors.removed.definingClass}\niget-boolean p0, p0, ${anchors.removed.smali()}\nreturn p0")
        fillStub("typeOf", "check-cast p0, ${anchors.type.definingClass}\niget p0, p0, ${anchors.type.smali()}\nreturn p0")
        fillStub("webEditor", "$self\niget-object p0, p0, ${screen.fieldOfType(WEB_EDITOR)}\nreturn-object p0")
        fillStub("plainEditor", "$self\niget-object p0, p0, ${screen.fieldOfType(PLAIN_EDITOR)}\nreturn-object p0")
        fillStub(
            "signature",
            """
                $self
                invoke-virtual { p0 }, ${signature.definingClass}->${signature.name}()${signature.returnType}
                move-result-object p0
                if-eqz p0, :none
                iget-object p0, p0, ${signatureText.smali()}
                return-object p0
                :none
                const/4 p0, 0x0
                return-object p0
            """,
        )

        // 3. Send waits for the text or for the answer. "Send anyway" runs the same method again.
        send.addInstructionsAtControlFlowLabelChecked(
            anchors.index,
            """
                invoke-static { p0, v${anchors.activity}, p1 }, $ATTACHMENT_REMINDER->hold($OBJECT${CONTEXT}Z)Z
                move-result v${anchors.scratch}
                if-eqz v${anchors.scratch}, :heval_send
                return-void
            """.trimIndent(),
            ExternalLabel("heval_send", send.getInstruction(anchors.index)),
        )

        // 4. Leaving the screen sends a waiting message at once; "asked already" survives a rotation.
        fun hook(name: String, parameters: List<String>, call: String) = screen.methods.filter {
            it.name == name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == parameters
        }.only(name).addInstructionsChecked(0, call)
        hook("onPause", emptyList(), "invoke-static/range { p0 .. p0 }, $ATTACHMENT_REMINDER->onPause($OBJECT)V")
        hook("onSaveInstanceState", listOf(BUNDLE), "invoke-static/range { p0 .. p1 }, $ATTACHMENT_REMINDER->save($OBJECT$BUNDLE)V")
        hook("onCreate", listOf(BUNDLE), "invoke-static/range { p0 .. p1 }, $ATTACHMENT_REMINDER->restore($OBJECT$BUNDLE)V")
    }
}
