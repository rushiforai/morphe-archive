/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 460 (2026-12-21).
 */
package app.morphe.patches.threads.misc.seen

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireFreeAt
import app.morphe.patches.threads.misc.extension.requireLocals
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.screenshot.holdsString
import app.morphe.patches.threads.misc.settings.settingsPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH = "Hide that you've seen messages"
internal const val SEEN_RECEIPTS = "$EXTENSION_PACKAGE/misc/SeenReceipts;"
internal const val HOLD_SEEN = "$SEEN_RECEIPTS->hold()Z"

/** The mutation that tells Meta's servers how far you've read a chat. */
internal const val SEEN_MUTATION = "BcnMarkThreadReadMutation"

/** The name that request goes out under, which a catalog of mutation names doesn't hold. */
internal const val SEEN_REQUEST = "slide_mark_thread_read"

/**
 * One-sided: the people in a chat aren't told you've seen their messages, and you still see when
 * they've seen yours.
 *
 * Opening a chat queues a task that marks it read. The inbox and the tab's badge read the chat as
 * read off that task right away, and one suspending method sends it to Meta's servers, which pass
 * the receipt on. The extension is asked first in that method, and on a yes it answers null without
 * sending. Threads takes null for an answer with nothing in it and finishes the task, so the chat
 * stays read on this phone and nothing is retried. It keeps a finished task for a day, and a chat
 * with nothing newer can turn unread again after that, since the server never heard.
 */
@Suppress("unused")
val hideSeenReceiptsPatch = patch(
    name = PATCH,
    description = "Stops the people you're chatting with from seeing that you've seen their messages. You still see " +
        "when they've seen yours. Starts off. Turn it on in HushThreads settings > Privacy.",
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideSeen")
        val sender = seenSender()
        sender.requireLocals(PATCH, 1)
        sender.requireFreeAt(PATCH, 0, listOf(0))
        sender.askFirst()
        enableStatus("hideSeen")
    }
}

/** Whether [this] is the receipt's sender: it names the mutation and its request, and answers an object. */
internal fun Method.sendsSeen(): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) && returnType == "Ljava/lang/Object;" &&
        holdsString(SEEN_MUTATION) && holdsString(SEEN_REQUEST)

/** The one method that sends [SEEN_MUTATION]. */
internal fun seenSender(): MutableMethod {
    val senders = classDefByStrings(SEEN_MUTATION, StringComparisonType.EQUALS)
        .distinctBy { it.type }
        .flatMap { classDef -> mutableClassDefBy(classDef.type).methods.filter { it.sendsSeen() } }
    return senders.singleOrNull()
        ?: throw PatchException("$PATCH: expected one method sending \"$SEEN_MUTATION\", found ${senders.size}")
}

/**
 * Puts [HOLD_SEEN] first: on a yes the method answers null before doing anything. It borrows v0,
 * which holds nothing before the method's own first instruction runs. The method starts over when
 * its request comes back, and a yes then answers null for a receipt that already went out.
 */
private fun MutableMethod.askFirst() = addInstructions(
    0,
    """
        invoke-static {}, $HOLD_SEEN
        move-result v0
        if-eqz v0, :send
        const/4 v0, 0x0
        return-object v0
    """,
    ExternalLabel("send", getInstruction(0)),
)
