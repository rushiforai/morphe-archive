package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Hide read receipts' reaction bar hook (#287). A reaction picked from a chat's reaction bar goes to one of the chat's
 * reaction senders, and most of them hand it straight to the Mailbox SDK, past the mutation sender [REACTION_READ] sits
 * in. The sender holds its chat, so the hook hands the extension the sender itself before anything goes out.
 */
internal const val REACTION_BAR_READ = "reaction_bar_read"

internal const val REACTION_BAR_READ_CALL = "$SETTINGS->reactionSentBy(Ljava/lang/Object;)V"

/** What a reaction sender's add takes: the chat's capabilities, the reaction, then its flags, ids and message. */
internal val REACTION_ADD_PARAMS = listOf(
    "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;",
    "Lcom/facebook/xapp/messaging/reactions/model/Reaction;",
    "Ljava/lang/Boolean;", "Ljava/lang/Long;", "Ljava/lang/Long;", "Ljava/lang/String;", "Ljava/lang/String;",
)

/** The flag the senders log a reaction with; only the two that send it themselves log it. */
private const val REACTION_REMOVAL_FLAG = "is_removal"

/**
 * A reaction sender's add: an instance method taking [REACTION_ADD_PARAMS] and returning nothing that logs
 * [REACTION_REMOVAL_FLAG] itself. The senders that pass the reaction on to another sender don't.
 */
internal fun Method.isReactionBarSend() =
    !AccessFlags.STATIC.isSet(accessFlags) && !AccessFlags.ABSTRACT.isSet(accessFlags) && implementation != null &&
        returnType == "V" && parameterTypes.map { it.toString() } == REACTION_ADD_PARAMS &&
        implementation!!.instructions.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == REACTION_REMOVAL_FLAG }

/** Every sender that sends a reaction itself: 590 has two, the Mailbox one and the encrypted one. */
internal fun findReactionBarRead(classes: Iterable<ClassDef>): List<Method> =
    classes.flatMap { it.methods }.filter { it.isReactionBarSend() }

/** A second pass over a method this already went into leaves it as it is. */
private fun Method.reactionBarRouted() = implementation?.instructions?.any {
    (it as? ReferenceInstruction)?.reference?.toString() == REACTION_BAR_READ_CALL
} == true

internal fun MutableMethod.validateReactionBarRead() {
    if (!isReactionBarSend()) throw PatchException("Messenger controls: ${hookId()} isn't a reaction sender's add")
    // The call goes in first, ahead of anything that could jump back to the method's start.
    if (0 in jumpTargets()) throw PatchException("Messenger controls: the reaction sender jumps back to its start")
}

/** The sender goes to the extension, which reads its chat, before the reaction leaves. */
internal fun MutableMethod.injectReactionBarRead() {
    validateReactionBarRead()
    if (reactionBarRouted()) return
    val sender = parameterRegister(0)
    addInstructions(0, "invoke-static/range {v$sender .. v$sender}, $REACTION_BAR_READ_CALL")
}
