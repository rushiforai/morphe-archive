package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The message log's way to an encrypted chat's video or voice clip (#239). Messenger turns an encrypted chat's push into
 * a Message in its notification translator, and only a picture gets the in-app address its file is read from: the
 * translator asks whether the attachment's type is an image, and only then builds that address and an ImageData to hold
 * it. A video or voice clip leaves with its type and id and nothing to fetch.
 */
internal const val MESSAGE_LOG_MEDIA = "message_log_media"

/** The translator's own log tag, which another method of its class loads. */
internal const val ENCRYPTED_TRANSLATOR_TAG = "MsysNotPresentedNotificationToMessageTranslator"
internal const val ENCRYPTED_ATTACHMENT = "Lcom/facebook/messaging/model/attachment/Attachment;"
internal const val ENCRYPTED_IMAGE_DATA = "Lcom/facebook/messaging/model/attachment/ImageData;"
internal const val ENCRYPTED_MEDIA_NOTE = "$SETTINGS->encryptedMediaAttachment(Ljava/lang/Object;)V"
internal const val ENCRYPTED_MEDIA_DECISION = "$SETTINGS->encryptedMediaAddress(I)I"
internal const val ENCRYPTED_MEDIA_PICTURE = "$SETTINGS->encryptedMediaImage(Ljava/lang/Object;)Ljava/lang/Object;"
/**
 * #239: the translator, the account-holding object it is, and the push it was handed, at its entry. A voice clip's push
 * names its message by the crypto layer's key and nothing else, so the extension asks the media prefetcher with that key.
 */
internal const val ENCRYPTED_NOTIFICATION = "$SETTINGS->encryptedNotification(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
private val ENCRYPTED_STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

/**
 * One of the block's checks that a field the address needs is there, which Messenger answers by throwing: the register
 * it tests, and [load], the field read right before it that fills that register, when the register isn't already
 * holding the field at the decision.
 */
private class EncryptedMediaGuard(val register: Int, val load: Instruction?)

/**
 * Where the translator picks the picture block: [check] is the image check's call, made on the attachment in
 * [attachment], [decision] the if-eqz on its answer in [register], [store] the block's last instruction (the ImageData
 * put from [register] into the attachment's builder) and [landing] the branch's target right after it. [guards] are
 * the block's own null checks that throw.
 */
private class EncryptedMediaSite(
    val check: Int,
    val attachment: Int,
    val decision: Int,
    val store: Int,
    val landing: Int,
    val register: Int,
    val guards: List<EncryptedMediaGuard>,
)

private fun Instruction.encryptedMediaCall(parameters: List<String?>, returnType: String): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    val types = reference.parameterTypes.map(CharSequence::toString)
    return reference.returnType == returnType && types.size == parameters.size &&
        types.indices.all { parameters[it] == null || parameters[it] == types[it] }
}

/** Whether this writes [register], either half of a wide pair included. */
private fun Instruction.encryptedMediaWrites(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as OneRegisterInstruction).registerA
    return written == register || opcode.setsWideRegister() && written + 1 == register
}

/** Whether [at] starts a made-and-thrown exception: a static call, its result, and a throw of that result. */
private fun List<Instruction>.encryptedMediaThrowAt(at: Int): Boolean {
    val made = getOrNull(at + 1) ?: return false
    val thrown = getOrNull(at + 2) ?: return false
    return this[at].opcode in ENCRYPTED_STATIC_INVOKES && made.opcode == Opcode.MOVE_RESULT_OBJECT &&
        thrown.opcode == Opcode.THROW && (made as OneRegisterInstruction).registerA == (thrown as OneRegisterInstruction).registerA
}

/** The one register a one-argument call passes, or null for any other call. */
private fun Instruction.encryptedMediaArgument(): Int? = when (this) {
    is FiveRegisterInstruction -> registerC.takeIf { registerCount == 1 }
    is RegisterRangeInstruction -> startRegister.takeIf { registerCount == 1 }
    else -> null
}

/**
 * The picture block of an encrypted chat's translator: one static (Attachment)Z check whose answer goes straight to an
 * if-eqz, a block under it that builds Messenger's in-app (session, kind, preview, file, pk) address once, and ends by
 * putting its ImageData into the builder right where the if-eqz lands. Nothing jumps onto the check, its answer, the
 * if-eqz or anywhere in the block, so the block is only ever entered past the if-eqz. The ImageData goes in from the
 * register the check's answer was in: where both ways meet, it holds a yes or no on one and a picture on the other,
 * which Messenger can't read before writing it again, so whatever it holds there changes nothing after.
 *
 * The block's only branches are its null checks on the address's fields, each an if-eqz onto a throw. Each is either
 * on a register nothing in the block writes before it, so it holds the same field at the decision, or right after the
 * field read that fills it from an object nothing in the block writes before that, so the read can be made at the
 * decision too. A read made there takes the answer's register, so both registers must fit the read's four bits.
 */
private fun Method.encryptedMediaSite(): EncryptedMediaSite? {
    if (returnType != MESSAGE || parameterTypes.firstOrNull()?.toString() != PARTICIPANT_INFO) return null
    val code = implementation?.instructions?.toList() ?: return null
    val checks = code.indices.filter { at ->
        code[at].opcode in ENCRYPTED_STATIC_INVOKES && code[at].encryptedMediaCall(listOf(ENCRYPTED_ATTACHMENT), "Z") &&
            code.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT && code.getOrNull(at + 2)?.opcode == Opcode.IF_EQZ &&
            (code[at + 1] as OneRegisterInstruction).registerA == (code[at + 2] as OneRegisterInstruction).registerA
    }
    val check = checks.singleOrNull() ?: return null
    val attachment = code[check].encryptedMediaArgument() ?: return null
    val decision = check + 2
    val register = (code[decision] as OneRegisterInstruction).registerA
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    fun target(at: Int) = code.indices.firstOrNull { addresses[it] == addresses[at] + (code[at] as OffsetInstruction).codeOffset }
    val landing = target(decision) ?: return null
    val store = landing - 1
    if (store <= decision) return null
    val put = code[store]
    if (put.opcode != Opcode.IPUT_OBJECT || ((put as ReferenceInstruction).reference as FieldReference).type != ENCRYPTED_IMAGE_DATA ||
        (put as TwoRegisterInstruction).registerA != register) return null
    val uris = (decision + 1 until store).count {
        code[it].encryptedMediaCall(listOf(FB_USER_SESSION, null, "Ljava/lang/String;", "Ljava/lang/String;", "J"), "Landroid/net/Uri;")
    }
    if (uris != 1) return null
    val targets = jumpTargets()
    if ((check..store).any { it in targets }) return null
    // move-result, if-gez and const/16 name their register in eight bits.
    if (register > 255) return null
    val guards = mutableListOf<EncryptedMediaGuard>()
    for (at in decision + 1 until store) {
        val instruction = code[at]
        if (instruction.opcode == Opcode.THROW) return null
        if (instruction !is OffsetInstruction) continue
        if (instruction.opcode != Opcode.IF_EQZ || !code.encryptedMediaThrowAt(target(at) ?: return null)) return null
        val tested = (instruction as OneRegisterInstruction).registerA
        if (tested == register) return null
        val before = code[at - 1]
        val load = before.takeIf {
            at - 1 > decision && it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerA == tested
        }
        val read = (load as? TwoRegisterInstruction)?.registerB ?: tested
        val filled = if (load == null) decision + 1 until at else decision + 1 until at - 1
        if (filled.any { code[it].encryptedMediaWrites(read) }) return null
        if (load != null && (register > 15 || read > 15)) return null
        guards += EncryptedMediaGuard(tested, load)
    }
    return EncryptedMediaSite(check, attachment, decision, store, landing, register, guards)
}

/**
 * The classes with a method that loads the translator's tag: 589 as a literal, 590 through a Redex string table. It rides
 * findControls' walk, so it reads code the walk decoded once, and the build's string tables are in place before the walk.
 */
internal val encryptedTranslatorClasses = classCheck { _, method ->
    method.implementation?.instructions?.toList()?.indexOfAnchor(ENCRYPTED_TRANSLATOR_TAG)?.let { it >= 0 } == true
}

/** The translator's one method with that block, in the one class that logs as the translator. */
internal fun findMessageLogMedia(classes: Iterable<ClassDef>): List<Method> {
    val found = encryptedTranslatorClasses.classes(classes).flatMap { type -> type.methods.filter { it.encryptedMediaSite() != null } }
    return listOfNotNull(found.singleOrNull())
}

/** A second pass over a method this already went into leaves it as it is. */
private fun MutableMethod.messageLogMediaRouted() = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == ENCRYPTED_MEDIA_DECISION
} == true

internal fun MutableMethod.validateMessageLogMedia() {
    if (!messageLogMediaRouted() && encryptedMediaSite() == null) {
        throw PatchException("Messenger controls: ${hookId()} isn't the encrypted chat translator's picture block")
    }
}

/**
 * The extension sees the attachment before the image check, then answers that check for the log: Messenger's own
 * answer, or -1 for a video or voice clip while the log keeps those. A -1 runs the block's null checks first, on the
 * same fields and with the same reads, and goes past the block where one fails, so a clip whose push has no address
 * leaves as it would have, where the block would throw; a picture's own answer goes into the block as before. At the
 * block's end the extension takes the ImageData, and for an answer it changed it keeps the address and hands back
 * null, so the attachment leaves with no picture, as it would have. The calls are range calls, which take any register.
 * The push itself goes to the extension at the entry, with the translator and the participant (#239).
 */
internal fun MutableMethod.injectMessageLogMedia() {
    validateMessageLogMedia()
    if (messageLogMediaRouted()) return
    val site = encryptedMediaSite()!!
    val entry = takesTheNotification()
    val held = "v${site.register}"
    val landing = getInstruction(site.landing)
    // The later inserts first, so the earlier indexes still point where they did.
    addInstructions(site.store, """
        invoke-static/range {$held .. $held}, $ENCRYPTED_MEDIA_PICTURE
        move-result-object $held
        check-cast $held, $ENCRYPTED_IMAGE_DATA
    """.trimIndent())
    val guards = site.guards.flatMap { guard ->
        val load = guard.load
        if (load == null) listOf("if-eqz v${guard.register}, :encrypted_media_past")
        else listOf(
            "iget-object $held, v${(load as TwoRegisterInstruction).registerB}, ${(load as ReferenceInstruction).reference}",
            "if-eqz $held, :encrypted_media_past",
        )
    }
    val decision = listOf(
        "invoke-static/range {$held .. $held}, $ENCRYPTED_MEDIA_DECISION",
        "move-result $held",
        "if-gez $held, :encrypted_media_asked",
    ) + guards + listOf(
        "const/16 $held, 0x1",
        ":encrypted_media_asked",
        "nop",
    )
    addInstructionsWithLabels(site.decision, decision.joinToString("\n"), ExternalLabel("encrypted_media_past", landing))
    addInstructions(site.check, "invoke-static/range {v${site.attachment} .. v${site.attachment}}, $ENCRYPTED_MEDIA_NOTE")
    // #239: last, at the entry, where `this` and both parameters are still in their own registers.
    if (entry) addInstructions(0, "invoke-static/range {p0 .. p2}, $ENCRYPTED_NOTIFICATION")
}

/**
 * Whether the push can go to the extension at the entry: an instance method of two object parameters, the participant
 * and the push, whose first instruction nothing jumps back onto.
 */
private fun MutableMethod.takesTheNotification(): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.size == 2 &&
        parameterTypes.all { it.toString().startsWith("L") } && 0 !in jumpTargets()
