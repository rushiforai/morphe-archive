/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.deleted

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.apps.SECRET_HELPER
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val KEEP_SECRET_TIMED = "$EXTENSION_PACKAGE/misc/KeepSecretTimed;"
private const val SECRET_LIST = "Ljava/util/ArrayList;"
internal const val SECRET_TIMED_TASK = "$KEEP_SECRET_TIMED->task(${SECRET_LIST}J)$SECRET_LIST"

/** The deletion the self-destruct timer runs for each chat, with no random IDs and no secret chat. */
internal const val TIMED_DELETE = "$MESSAGES_CONTROLLER->deleteMessages($SECRET_LIST$SECRET_LIST" +
    "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;JZIZJLorg/telegram/tgnet/TLObject;I)V"

/**
 * Where one chat's due messages are read out of the timer's task: right after both the list, in
 * [list], and the chat ID, in [chat] and the one above it. The hook goes in at [at].
 */
internal class SecretTimedSpot(val at: Int, val list: Int, val chat: Int)

/** The timer's runnable and its two spots, the deleting and the media emptying; or why there's none. */
internal class KeepSecretTimedPlan(val method: MutableMethod?, val spots: List<SecretTimedSpot>, val missing: String?)

private class SecretTimedUnbuilt(why: String) : Exception(why)

private fun secretNeed(ok: Boolean, why: String) {
    if (!ok) throw SecretTimedUnbuilt(why)
}

/**
 * MessagesController.checkDeletingTask posts one runnable once a self-destruct timer is due, built
 * from the task's two sparse arrays of due messages per chat: the ones to delete and the ones whose
 * media to empty. In its run(), each array is walked chat by chat, the list and the chat ID read
 * out next to each other, before the deleting ([TIMED_DELETE]) or the emptying. Each spot hands
 * that list over and goes on with what comes back. A build where that can't be found keeps the
 * rest of Keep deleted messages, without the switch.
 */
internal fun BytecodePatchContext.resolveKeepSecretTimed(): KeepSecretTimedPlan {
    requireStatusMethod("keepSecretTimed")
    controlHook(KEEP_SECRET_TIMED, "task", listOf(SECRET_LIST, "J"), SECRET_LIST)
    controlHook(KEEP_SECRET_TIMED, "secretDialog", listOf("J"), "Z")
    return try {
        requireReachable(TIMED_IS_ENCRYPTED, true)
        val (method, spots) = secretTimedSpots()
        KeepSecretTimedPlan(method, spots, null)
    } catch (missing: SecretTimedUnbuilt) {
        KeepSecretTimedPlan(null, emptyList(), missing.message)
    } catch (missing: PatchException) {
        KeepSecretTimedPlan(null, emptyList(), missing.message)
    }
}

/** Hooks each spot, on a copy first so a refusal leaves the app untouched, then writes the stub. */
internal fun BytecodePatchContext.applyKeepSecretTimed(plan: KeepSecretTimedPlan) {
    val method = plan.method ?: throw PatchException("Keep self-destructing secret chat messages has no plan: ${plan.missing}")
    insertSecretTimed(MutableMethod(ImmutableMethod.of(method)), plan.spots)
    insertSecretTimed(method, plan.spots)
    writeStub(KEEP_SECRET_TIMED, "secretDialog", 3, """
        invoke-static {p0, p1}, $TIMED_IS_ENCRYPTED
        move-result v0
        return v0
    """)
}

/** Later spots first, so each index still points where it was found. */
private fun insertSecretTimed(method: MutableMethod, spots: List<SecretTimedSpot>) {
    for (spot in spots.sortedByDescending { it.at }) {
        method.addInstructions(spot.at, """
            invoke-static {v${spot.list}, v${spot.chat}, v${spot.chat + 1}}, $SECRET_TIMED_TASK
            move-result-object v${spot.list}
        """)
    }
}

private fun BytecodePatchContext.secretTimedSpots(): Pair<MutableMethod, List<SecretTimedSpot>> {
    val checks = tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.filter {
        it.origName == "checkDeletingTask" && it.origParameterTypes == listOf("Z") && it.origReturnType == "Z" &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    secretNeed(checks.size == 1, "MessagesController.checkDeletingTask is missing or ambiguous (${checks.size} found)")
    // The runnable it builds whose run() deletes: the one it posts once the timer is due.
    val runs = checks.single().controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.controlRef() }.distinct()
        .mapNotNull { type -> tgMutableClassDefByOrNull(type)?.methods?.singleOrNull { it.isSecretTimedRun() } }
        .filter { run -> run.controlBody().any { it.controlRef() == TIMED_DELETE } }
    secretNeed(runs.size == 1, "the self-destruct timer's runnable is missing or ambiguous (${runs.size} found)")
    val run = runs.single()
    secretNeed(run.controlBody().none { it.controlRef()?.startsWith(KEEP_SECRET_TIMED) == true }, "the self-destruct timer is already hooked")
    val body = run.controlBody()
    val deletes = body.indices.filter { body[it].controlRef() == TIMED_DELETE }
    secretNeed(deletes.size == 1, "the self-destruct timer deletes in ${deletes.size} places, not one")
    val spots = body.indices.mapNotNull { spotAt(body, it) }
    secretNeed(spots.size == 2, "the self-destruct timer reads ${spots.size} chats' lists, not two")
    secretNeed(spots[0].at <= deletes.single() && spots[1].at > deletes.single(),
        "the self-destruct timer's deleting isn't between its two lists")
    val flow = ControlFlow.of(run)
    for (spot in spots) {
        // Only the read right before reaches the spot, so nothing jumps past the hook.
        secretNeed(body.indices.none { from -> from != spot.at - 1 && spot.at in flow.normal[from] + flow.exceptional[from] },
            "something jumps into the self-destruct timer right where a list is read")
        secretNeed(spot.list < 16 && spot.chat + 1 < 16, "the self-destruct timer keeps a list past v15")
    }
    return run to spots
}

private fun Method.isSecretTimedRun() =
    name == "run" && parameterTypes.isEmpty() && returnType == "V" && !AccessFlags.STATIC.isSet(accessFlags)

/**
 * A spot starting at [from]: a sparse array's value at an index cast to a list, and its key at the
 * same index read as a long, one right after the other in either order.
 */
private fun spotAt(body: List<Instruction>, from: Int): SecretTimedSpot? {
    fun read(at: Int, returns: String): Pair<Int, Int>? {
        val call = body.getOrNull(at) as? FiveRegisterInstruction ?: return null
        if (body[at].opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 2) return null
        val ref = (body[at] as ReferenceInstruction).reference as? MethodReference ?: return null
        if (ref.parameterTypes.map { it.toString() } != listOf("I") || ref.returnType != returns) return null
        return call.registerC to call.registerD
    }
    fun result(at: Int, opcode: Opcode) = (body.getOrNull(at)?.takeIf { it.opcode == opcode } as? OneRegisterInstruction)?.registerA

    fun value(at: Int): Pair<Pair<Int, Int>, Int>? {
        val call = read(at, "Ljava/lang/Object;") ?: return null
        val list = result(at + 1, Opcode.MOVE_RESULT_OBJECT) ?: return null
        val cast = body.getOrNull(at + 2)?.takeIf { it.opcode == Opcode.CHECK_CAST } ?: return null
        if ((cast as OneRegisterInstruction).registerA != list || cast.controlRef() != SECRET_LIST) return null
        return call to list
    }
    fun key(at: Int): Pair<Pair<Int, Int>, Int>? {
        val call = read(at, "J") ?: return null
        return call to (result(at + 1, Opcode.MOVE_RESULT_WIDE) ?: return null)
    }
    val listFirst = value(from)?.let { (call, list) -> key(from + 3)?.takeIf { it.first == call }?.let { Triple(from + 5, list, it.second) } }
    val keyFirst = key(from)?.let { (call, chat) -> value(from + 2)?.takeIf { it.first == call }?.let { Triple(from + 5, it.second, chat) } }
    val (at, list, chat) = listFirst ?: keyFirst ?: return null
    if (list == chat || list == chat + 1) return null
    return SecretTimedSpot(at, list, chat)
}

/** Where SecretChatHelper collects the random IDs of messages the other person deleted in a secret chat. */
internal const val SECRET_PENDING = "$SECRET_HELPER->pendingEncMessagesToDelete:$SECRET_LIST"
internal const val SECRET_DELETES = "$KEEP_SECRET_TIMED->deletes(${SECRET_LIST}Ljava/lang/Object;)V"
internal const val SECRET_DELETE_ACTION = "Lorg/telegram/tgnet/TLRPC\$TL_decryptedMessageActionDeleteMessages;"
private const val SECRET_LIST_CLEAR = "$SECRET_LIST->clear()V"

/** processPendingEncMessages and the register its first read puts the waiting list in; or why there's none. */
internal class KeepSecretDeletesPlan(val method: MutableMethod?, val list: Int, val missing: String?)

/**
 * A secret chat's "delete these messages" arrives as random IDs, which SecretChatHelper adds to
 * [SECRET_PENDING]. processPendingEncMessages reads that list first, marks the chat list's copies
 * deleted on the main thread, looks the IDs up and deletes the messages on the storage queue, then
 * empties the list. The hook hands the list over right after that first read, with the helper, so
 * the extension can take the IDs off it before any of that (#120). A build where that can't be
 * found keeps Keep self-destructing secret chat messages without it.
 */
internal fun BytecodePatchContext.resolveKeepSecretDeletes(): KeepSecretDeletesPlan {
    requireStatusMethod("keepSecretDeletes")
    controlHook(KEEP_SECRET_TIMED, "deletes", listOf(SECRET_LIST, "Ljava/lang/Object;"), "V")
    return try {
        val (method, list) = secretDeletesSpot()
        KeepSecretDeletesPlan(method, list, null)
    } catch (missing: SecretTimedUnbuilt) {
        KeepSecretDeletesPlan(null, -1, missing.message)
    } catch (missing: PatchException) {
        KeepSecretDeletesPlan(null, -1, missing.message)
    }
}

/** Hooks processPendingEncMessages, on a copy first so a refusal leaves the app untouched. */
internal fun applyKeepSecretDeletes(plan: KeepSecretDeletesPlan) {
    val method = plan.method ?: throw PatchException("Keep self-destructing secret chat messages has no deletions plan: ${plan.missing}")
    insertSecretDeletes(MutableMethod(ImmutableMethod.of(method)), plan.list)
    insertSecretDeletes(method, plan.list)
}

private fun insertSecretDeletes(method: MutableMethod, list: Int) {
    // Right after the list is read, while p0 still holds the helper (R8 reuses it later on).
    method.addInstructions(1, "invoke-static {v$list, p0}, $SECRET_DELETES")
}

private fun BytecodePatchContext.secretDeletesSpot(): Pair<MutableMethod, Int> {
    val helper = tgMutableClassDefByOrNull(SECRET_HELPER)
    secretNeed(helper != null, "SecretChatHelper is missing")
    val runs = helper!!.methods.filter {
        it.origName == "processPendingEncMessages" && it.parameterTypes.isEmpty() && it.returnType == "V" &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    secretNeed(runs.size == 1, "SecretChatHelper.processPendingEncMessages is missing or ambiguous (${runs.size} found)")
    val run = runs.single()
    val body = run.controlBody()
    secretNeed(body.none { it.controlRef()?.startsWith(KEEP_SECRET_TIMED) == true }, "the secret chat deletions are already hooked")
    // The list it reads is the one a secret chat's "delete these messages" adds its random IDs to.
    val adders = helper.methods.filter { method ->
        val code = method.controlBody()
        code.any { it.opcode == Opcode.INSTANCE_OF && it.controlRef() == SECRET_DELETE_ACTION } &&
            code.any { it.opcode == Opcode.IGET_OBJECT && it.controlRef() == SECRET_PENDING }
    }
    secretNeed(adders.isNotEmpty(), "nothing adds a secret chat's deletions to the list processPendingEncMessages reads")
    val read = body.firstOrNull()
    secretNeed(read != null && read.opcode == Opcode.IGET_OBJECT && read.controlRef() == SECRET_PENDING,
        "processPendingEncMessages doesn't start by reading the waiting deletions")
    val fields = read as TwoRegisterInstruction
    val self = run.implementation!!.registerCount - 1
    secretNeed(fields.registerB == self, "processPendingEncMessages reads another helper's deletions")
    val list = fields.registerA
    secretNeed(list < 16 && self < 16, "processPendingEncMessages keeps its list past v15")
    // Telegram empties that list itself once its two posts are out.
    secretNeed(body.any { it.opcode == Opcode.INVOKE_VIRTUAL && it.controlRef() == SECRET_LIST_CLEAR &&
        (it as FiveRegisterInstruction).registerC == list }, "processPendingEncMessages doesn't empty the list it read")
    val flow = ControlFlow.of(run)
    secretNeed(body.indices.none { from -> from != 0 && 1 in flow.normal[from] + flow.exceptional[from] },
        "something jumps into processPendingEncMessages right after it reads the list")
    return run to list
}

/** Set on a secret chat the other person ended when they deleted its history too. */
internal const val SECRET_HISTORY_DELETED = "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;->history_deleted:Z"
internal const val SECRET_DISCARDED = "Lorg/telegram/tgnet/TLRPC\$TL_encryptedChatDiscarded;"
internal const val SECRET_HISTORY = "$KEEP_SECRET_TIMED->historyDeleted(I)Z"

/** processUpdateEncryption and where it reads the deleted history flag, into [flag]; or why there's none. */
internal class KeepSecretHistoryPlan(val method: MutableMethod?, val at: Int, val flag: Int, val missing: String?)

/**
 * The other person deleting a secret chat ends it for both of you: an encryption update comes in
 * with the chat discarded and, when they deleted it for you too, history_deleted set.
 * processUpdateEncryption ends by reading that flag on a discarded chat and, when it's set, posting
 * the whole chat's deletion from this phone to the main thread. The hook answers the flag through
 * the extension right after it's read, so the ended chat can stay with its messages (#82). A build
 * where that can't be found keeps Keep self-destructing secret chat messages without it.
 */
internal fun BytecodePatchContext.resolveKeepSecretHistory(): KeepSecretHistoryPlan {
    requireStatusMethod("keepSecretHistory")
    controlHook(KEEP_SECRET_TIMED, "historyDeleted", listOf("I"), "Z")
    return try {
        val (method, at) = secretHistorySpot()
        KeepSecretHistoryPlan(method, at, (method.controlBody()[at] as TwoRegisterInstruction).registerA, null)
    } catch (missing: SecretTimedUnbuilt) {
        KeepSecretHistoryPlan(null, -1, -1, missing.message)
    } catch (missing: PatchException) {
        KeepSecretHistoryPlan(null, -1, -1, missing.message)
    }
}

/** Hooks processUpdateEncryption, on a copy first so a refusal leaves the app untouched. */
internal fun applyKeepSecretHistory(plan: KeepSecretHistoryPlan) {
    val method = plan.method ?: throw PatchException("Keep self-destructing secret chat messages has no deleted chat plan: ${plan.missing}")
    insertSecretHistory(MutableMethod(ImmutableMethod.of(method)), plan)
    insertSecretHistory(method, plan)
}

private fun insertSecretHistory(method: MutableMethod, plan: KeepSecretHistoryPlan) {
    method.addInstructions(plan.at + 1, """
        invoke-static {v${plan.flag}}, $SECRET_HISTORY
        move-result v${plan.flag}
    """)
}

private fun BytecodePatchContext.secretHistorySpot(): Pair<MutableMethod, Int> {
    val helper = tgMutableClassDefByOrNull(SECRET_HELPER)
    secretNeed(helper != null, "SecretChatHelper is missing")
    val updates = helper!!.methods.filter {
        it.origName == "processUpdateEncryption" && it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    secretNeed(updates.size == 1, "SecretChatHelper.processUpdateEncryption is missing or ambiguous (${updates.size} found)")
    val update = updates.single()
    val body = update.controlBody()
    secretNeed(body.none { it.controlRef()?.startsWith(KEEP_SECRET_TIMED) == true }, "the deleted secret chat is already hooked")
    val reads = body.indices.filter { body[it].opcode == Opcode.IGET_BOOLEAN && body[it].controlRef() == SECRET_HISTORY_DELETED }
    secretNeed(reads.size == 1, "processUpdateEncryption reads the deleted history flag ${reads.size} times, not once")
    val at = reads.single()
    val flag = (body[at] as TwoRegisterInstruction).registerA
    secretNeed(flag < 16, "processUpdateEncryption keeps the deleted history flag past v15")
    val branch = body.getOrNull(at + 1)
    secretNeed(branch != null && (branch.opcode == Opcode.IF_EQZ || branch.opcode == Opcode.IF_NEZ) &&
        (branch as OneRegisterInstruction).registerA == flag, "processUpdateEncryption doesn't branch on the deleted history flag right away")
    // Read only for a discarded chat, the way the other person ending it arrives.
    secretNeed((maxOf(0, at - 3) until at).any { body[it].opcode == Opcode.INSTANCE_OF && body[it].controlRef() == SECRET_DISCARDED },
        "processUpdateEncryption reads the deleted history flag for a chat that isn't discarded")
    val flow = ControlFlow.of(update)
    secretNeed(body.indices.none { from -> from != at && at + 1 in flow.normal[from] + flow.exceptional[from] },
        "something jumps into processUpdateEncryption right where it reads the deleted history flag")
    return update to at
}

/** The service action a secret chat's history cleared for both of you arrives as. */
internal const val SECRET_FLUSH_ACTION = "Lorg/telegram/tgnet/TLRPC\$TL_decryptedMessageActionFlushHistory;"
internal const val SECRET_CLEARED = "$KEEP_SECRET_TIMED->historyCleared(Ljava/lang/Object;J)Z"
internal const val SECRET_DIALOG_ID = "Lorg/telegram/messenger/DialogObject;->makeEncryptedDialogId(J)J"
internal const val SECRET_ON_UI = "Lorg/telegram/messenger/AndroidUtilities;->runOnUIThread(Ljava/lang/Runnable;)V"

/**
 * processDecryptedObject's clearing of a secret chat: where it builds Telegram's emptying ([at]), the
 * helper and the chat's dialog ID it hands it, the register the answer can use, and the return the
 * emptying is followed by ([skip]); or why there's none.
 */
internal class KeepSecretClearedPlan(
    val method: MutableMethod?, val at: Int, val helper: Int, val dialog: Int, val answer: Int, val skip: Int, val missing: String?,
)

/**
 * The other person clearing a secret chat's history for both of you arrives as one service message.
 * processDecryptedObject, on that action, works out the chat's dialog ID, posts Telegram's emptying of
 * the whole chat to the main thread and returns. The hook asks the extension first, with the helper
 * and that dialog ID, and a yes goes straight to the return, so the chat's messages can stay (#82). A
 * build where that can't be found keeps Keep self-destructing secret chat messages without it.
 */
internal fun BytecodePatchContext.resolveKeepSecretCleared(): KeepSecretClearedPlan {
    requireStatusMethod("keepSecretCleared")
    controlHook(KEEP_SECRET_TIMED, "historyCleared", listOf("Ljava/lang/Object;", "J"), "Z")
    return try {
        secretClearedSpot()
    } catch (missing: SecretTimedUnbuilt) {
        KeepSecretClearedPlan(null, -1, -1, -1, -1, -1, missing.message)
    } catch (missing: PatchException) {
        KeepSecretClearedPlan(null, -1, -1, -1, -1, -1, missing.message)
    }
}

/** Hooks processDecryptedObject, on a copy first so a refusal leaves the app untouched. */
internal fun applyKeepSecretCleared(plan: KeepSecretClearedPlan) {
    val method = plan.method ?: throw PatchException("Keep self-destructing secret chat messages has no cleared history plan: ${plan.missing}")
    insertSecretCleared(MutableMethod(ImmutableMethod.of(method)), plan)
    insertSecretCleared(method, plan)
}

private fun insertSecretCleared(method: MutableMethod, plan: KeepSecretClearedPlan) {
    method.addInstructionsWithLabels(plan.at, """
        invoke-static {v${plan.helper}, v${plan.dialog}, v${plan.dialog + 1}}, $SECRET_CLEARED
        move-result v${plan.answer}
        if-nez v${plan.answer}, :hush_cleared_kept
    """, ExternalLabel("hush_cleared_kept", method.getInstruction(plan.skip)))
}

private fun BytecodePatchContext.secretClearedSpot(): KeepSecretClearedPlan {
    val helper = tgMutableClassDefByOrNull(SECRET_HELPER)
    secretNeed(helper != null, "SecretChatHelper is missing")
    // Found by its check for the action, since Plus keeps no name for it.
    val found = helper!!.methods.filter { it.clearsHistory() && !AccessFlags.STATIC.isSet(it.accessFlags) }
    secretNeed(found.size == 1, "SecretChatHelper.processDecryptedObject is missing or ambiguous (${found.size} found)")
    val method = found.single()
    val body = method.controlBody()
    secretNeed(body.none { it.controlRef() == SECRET_CLEARED }, "the cleared secret chat history is already hooked")
    val checks = body.indices.filter { body[it].opcode == Opcode.INSTANCE_OF && body[it].controlRef() == SECRET_FLUSH_ACTION }
    secretNeed(checks.size == 1, "processDecryptedObject checks for a cleared history ${checks.size} times, not once")
    val check = checks.single()
    val branch = body.getOrNull(check + 1)
    secretNeed(branch != null && branch.opcode == Opcode.IF_EQZ &&
        (branch as OneRegisterInstruction).registerA == (body[check] as TwoRegisterInstruction).registerA,
        "processDecryptedObject doesn't branch on the cleared history right away")
    // That arm works out the chat's dialog ID, builds the emptying with it and posts it to the main thread, then returns.
    val at = (check + 2 until minOf(body.size, check + 10)).firstOrNull { body[it].opcode == Opcode.NEW_INSTANCE }
    secretNeed(at != null && at >= check + 4, "processDecryptedObject builds no emptying for a cleared history")
    val made = body[at!!] as OneRegisterInstruction
    val build = body.getOrNull(at + 1)
    val init = ((build as? ReferenceInstruction)?.reference as? MethodReference)
    secretNeed(build is FiveRegisterInstruction && build.opcode == Opcode.INVOKE_DIRECT && init != null && init.name == "<init>" &&
        init.definingClass == ((body[at] as ReferenceInstruction).reference.toString()) && build.registerCount >= 4 &&
        build.registerC == made.registerA, "processDecryptedObject's emptying isn't built right where it's made")
    val emptying = build as FiveRegisterInstruction
    val parameters = init!!.parameterTypes.map { it.toString() }
    secretNeed(parameters.size >= 2 && parameters[0] == helper.type && parameters[1] == "J",
        "processDecryptedObject's emptying isn't built from the helper and a dialog ID")
    val dialog = emptying.registerE
    secretNeed(emptying.registerF == dialog + 1, "processDecryptedObject's emptying takes a split dialog ID")
    val worked = body[at - 1]
    secretNeed(worked.opcode == Opcode.MOVE_RESULT_WIDE && (worked as OneRegisterInstruction).registerA == dialog &&
        body[at - 2].opcode == Opcode.INVOKE_STATIC && body[at - 2].controlRef() == SECRET_DIALOG_ID,
        "processDecryptedObject's emptying isn't handed the secret chat's own dialog ID")
    val post = body.getOrNull(at + 2)
    secretNeed(post != null && post.opcode == Opcode.INVOKE_STATIC && post.controlRef() == SECRET_ON_UI &&
        (post as FiveRegisterInstruction).registerC == made.registerA, "processDecryptedObject doesn't post the emptying to the main thread")
    val skip = at + 3
    val done = body.getOrNull(skip)
    secretNeed(done != null && done.opcode == Opcode.RETURN_OBJECT, "processDecryptedObject doesn't return right after posting the emptying")
    val answer = made.registerA
    secretNeed((done as OneRegisterInstruction).registerA != answer, "processDecryptedObject returns the emptying itself")
    val self = emptying.registerD
    secretNeed(maxOf(self, dialog + 1, answer) < 16, "processDecryptedObject keeps the helper or the dialog ID past v15")
    val flow = ControlFlow.of(method)
    secretNeed(body.indices.none { from -> from != at - 1 && at in flow.normal[from] + flow.exceptional[from] },
        "something jumps into processDecryptedObject right where it builds the emptying")
    return KeepSecretClearedPlan(method, at, self, dialog, answer, skip, null)
}

/** Whether this is SecretChatHelper's processDecryptedObject: the one place that checks for a cleared history. */
internal fun Method.clearsHistory() = controlBody().any { it.opcode == Opcode.INSTANCE_OF && it.controlRef() == SECRET_FLUSH_ACTION }
