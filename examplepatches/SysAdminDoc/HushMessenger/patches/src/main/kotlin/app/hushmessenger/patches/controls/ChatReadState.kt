package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * #312: Jump to's "The first unread message". A chat's message list (ProcessedMessagesStreamImpl, LX/5ot on 591) carries
 * where the account had read the chat up to when it opened, before Messenger marks it read: its toString prints it after
 * ", initialLastReadWatermarkTimeStampMs=" from a long field (A01:J). Each constructor that fills that field hands it to
 * the extension right before it returns, so Jump to knows the read point of the list built last, the chat on screen:
 *
 *     iget-wide v0, p0, LX/5ot;->A01:J
 *     invoke-static {v0, v1}, ChatJump;->readState(J)V
 *
 * 591 builds the list from one builder constructor, <init>(LX/5oU;)V; 588 and 589 also had one taking every field.
 */
internal const val CHAT_READ_STATE = "chat_read_state"

internal const val CHAT_READ_HELPER = "Lapp/hushmessenger/extension/ChatJump;->readState(J)V"
internal const val READ_WATERMARK_MARK = ", initialLastReadWatermarkTimeStampMs="

/** The read point's field as smali names it, LX/5ot;->A01:J on 591, from the last findChatReadState. */
internal var chatReadField: String = ""

/** The message list's toString, before its class is known. */
internal val readWatermarkPrinters = MethodCheck(loadsString(READ_WATERMARK_MARK))

/** The long field this toString prints right after the read point's label: the first iget-wide of its own class after it. */
private fun Method.readWatermarkField(): FieldReference? {
    if (name != "toString" || AccessFlags.STATIC.isSet(accessFlags) || parameterTypes.isNotEmpty()) return null
    val code = implementation?.instructions?.toList() ?: return null
    val label = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == READ_WATERMARK_MARK }
    if (label < 0) return null
    return code.drop(label + 1).take(4).firstOrNull { it.opcode == Opcode.IGET_WIDE }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?.takeIf { it.definingClass == definingClass && it.type == "J" }
}

private fun FieldReference.id() = "$definingClass->$name:$type"

private fun Method.fills(field: String) = implementation?.instructions?.any {
    it.opcode == Opcode.IPUT_WIDE && ((it as ReferenceInstruction).reference as FieldReference).id() == field
} == true

/** Every constructor of the message list that fills the read point, LX/5ot;-><init>(LX/5oU;)V on 591. */
internal fun findChatReadState(classes: Iterable<ClassDef>): List<Method> {
    chatReadField = ""
    val field = readWatermarkPrinters.methods(classes).mapNotNull { it.readWatermarkField() }.map { it.id() }.distinct().singleOrNull()
        ?: return emptyList()
    val stream = classes.classesByType()[field.substringBefore("->")] ?: return emptyList()
    val constructors = stream.methods.filter { it.name == "<init>" && it.fills(field) }
    if (constructors.isNotEmpty()) chatReadField = field
    return constructors
}

private fun Method.parameterWords() = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
    if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

/** A constructor of the class whose read point was found, filling it, with one return-void and two locals below this. */
internal fun MutableMethod.validateChatReadState() {
    val code = implementation?.instructions?.toList() ?: throw PatchException("Messenger controls: ${hookId()} has no code")
    if (name != "<init>" || chatReadField.substringBefore("->") != definingClass || !fills(chatReadField) ||
        code.count { it.opcode == Opcode.RETURN_VOID } != 1) {
        throw PatchException("Messenger controls: the message list's constructor ${hookId()} changed its shape")
    }
    val self = implementation!!.registerCount - parameterWords()
    if (self < 2 || self > 15) throw PatchException("Messenger controls: no room for the read point in ${hookId()}")
}

/** Hands the read point over right before the constructor returns; a branch onto the return goes through it too. */
internal fun MutableMethod.injectChatReadState() {
    validateChatReadState()
    val self = implementation!!.registerCount - parameterWords()
    val end = implementation!!.instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
    addInstructionsAtControlFlowLabel(end, """
        iget-wide v0, v$self, $chatReadField
        invoke-static {v0, v1}, $CHAT_READ_HELPER
    """.trimIndent())
}
