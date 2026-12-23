/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.patches.music.player.components

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.music.utils.playservice.is_9_39_or_greater
import app.morphe.patches.music.utils.playservice.is_9_50_or_greater
import app.morphe.util.Utils.printInfo
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val GUARD = "Lapp/morphe/extension/music/patches/player/WarmStartQueueGuard;"
private const val OBJECT = "Ljava/lang/Object;"
private const val LIST_IS_EMPTY = "Ljava/util/List;->isEmpty()Z"
private const val SKIPPED_RESTORE = "shouldRestoreQueue() is false after warm-start resume queue was fetched."
private const val EMPTY_SERVER_QUEUE = "Server queue has a non-null response but is empty."
private const val FINISHED = "onWarmStartResumeQueueFinished"
private const val INLINE_EMPTY_CHECK = "rvxIsServerQueueEmpty"
private const val FINISH_WITH_RESTORE = "rvxFinishWithRestore"
private const val WARM_START_ENTRY = "warmStartResumeQueueFromOtherDevice"
private const val SKIP_QUEUE_TIMESTAMP_FLAG = 45895552L
private const val MAX_FOUR_BIT_REGISTER = 15

/**
 * Gives the warm start restore a way out of its dead end.
 *
 * The restore runs when the app starts without a player: the server returns the account's last queue and a callback
 * either applies it or ends with a "finished" helper. A failed fetch (offline start, a request that fails before
 * the network is up) and a response without queue entries both end with no queue, no track and no retry, which
 * leaves a miniplayer without art, title or Play, a Replay button and disabled next and previous for the whole
 * process. Stock 9.40 applies an empty response as if it was a queue, and later versions skip it behind a flag.
 *
 * An empty response now ends like a failed fetch, and a failed fetch is followed by the restore the app already
 * runs when it starts with the player open. It takes the local queue into account and does not use this callback.
 * With nothing saved either, it ends as the app does without a queue.
 * Versions without a warm start restore (8.12 and older) restore the last queue another way and are skipped.
 */
internal fun BytecodePatchContext.installWarmStartQueueGuard() {
    val onSuccess = Fingerprint(
        returnType = "V",
        parameters = listOf(OBJECT),
        strings = listOf(SKIPPED_RESTORE),
    ).matchOrNull()?.method

    if (onSuccess == null) {
        printInfo("WarmStartQueueGuard: this version has no warm start queue restore, nothing to guard")
        return
    }

    val callback = mutableClassDefBy(onSuccess.definingClass)
    val finish = callback.methods.single { it.finishesWarmStart() }
    val responseType = finish.parameterTypes.first().toString()

    val code = onSuccess.implementation!!.instructions.toList()
    val gateCheck = code.indexOfFirstReversed(code.indexOfString(SKIPPED_RESTORE)) { it.opcode == Opcode.IF_NEZ }
    val gate = (code[gateCheck] as OneRegisterInstruction).registerA
    val abandon = code.drop(gateCheck).first { it.callsMethod(finish) } as FiveRegisterInstruction
    check(maxOf(gate, abandon.registerC, abandon.registerD) <= MAX_FOUR_BIT_REGISTER) { "registers are out of reach" }

    val entry = Fingerprint(strings = listOf(WARM_START_ENTRY)).method
    val localRestore = checkNotNull(findLocalRestore(entry, code, gateCheck, gate)) { "no stock restore from the device" }
    val controllerField = finish.implementation!!.instructions.firstNotNullOf { instruction ->
        instruction.getReference<FieldReference>()?.takeIf {
            instruction.opcode == Opcode.IGET_OBJECT && it.definingClass == callback.type
        }
    }
    val isEmpty = findEmptyServerQueueCheck(callback, responseType)

    val finishWithRestore = addFinishWithRestore(callback, finish, controllerField, localRestore)
    callback.methods.filter { it !== finishWithRestore }.forEach { it.redirectFinish(finish, finishWithRestore) }

    // The gate is true here: stock goes on to apply the queue. An empty queue ends like a failed fetch, and a
    // queue with entries falls through to the stock code.
    onSuccess.addInstructionsWithLabels(
        gateCheck,
        """
            if-eqz v$gate, :stock
            invoke-static {v${abandon.registerD}}, $isEmpty
            move-result v$gate
            invoke-static {v$gate}, $GUARD->shouldSkipRestore(Z)Z
            move-result v$gate
            if-eqz v$gate, :restore
            const/4 v$gate, 0x0
            invoke-direct {v${abandon.registerC}, v$gate, v$gate}, $finishWithRestore
            return-void
            :restore
            const/4 v$gate, 0x1
        """,
        ExternalLabel("stock", onSuccess.getInstruction(gateCheck)),
    )

    printInfo("WarmStartQueueGuard: failed or empty warm start restores from the device in ${callback.type}")
    if (is_9_39_or_greater) entry.restoreColdStart(localRestore)

    if (is_9_50_or_greater) {
        // Music 9.50 can skip both the initial and periodic timestamp writes when offline progress tracking
        // is enabled. The queue still saves, but the paused restore then reads zero for the current song.
        val skipTimestamp = Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            filters = listOf(literal(SKIP_QUEUE_TIMESTAMP_FLAG)),
        ).method
        skipTimestamp.insertLiteralOverride(SKIP_QUEUE_TIMESTAMP_FLAG, false)
        printInfo("WarmStartQueueGuard: keeping local playback timestamps in ${skipTimestamp.definingClass}")
    }
}

/** The stock helper that logs the end of the restore: (response, abandoned) -> void. */
private fun Method.finishesWarmStart() = returnType == "V" && parameterTypes.size == 2 && parameterTypes[1] == "Z" &&
        implementation?.instructions?.any { it.getReference<StringReference>()?.string == FINISHED } == true

/** The stock paused restore that considers the queue saved on this device. */
private class LocalRestore(val controllerType: String, val mode: String, val method: String, val callIndex: Int)

/**
 * A minimized player can be the first screen of a new process. The warm restore only reads the server's
 * timestamp, often zero. Before testing the age of the last interaction, send a cold start to the same
 * paused restore as a non-minimized player. Music compares the queues and uses local progress only for
 * the same track. The playback and restore-in-progress guards above this point still apply.
 */
private fun MutableMethod.restoreColdStart(restore: LocalRestore) {
    val code = implementation!!.instructions
    val logPrefix = "activityStartTimestamp: %d, lastInteractionTimestamp:"
    val ageLog = code.indexOfFirst { it.getReference<StringReference>()?.string?.startsWith(logPrefix) == true }
    val age = code.indexOfFirstReversed(ageLog) {
        it.opcode == Opcode.SUB_LONG || it.opcode == Opcode.SUB_LONG_2ADDR
    }
    val timestamp = when (val sub = code[age]) {
        is ThreeRegisterInstruction -> sub.registerC
        else -> (sub as TwoRegisterInstruction).registerB
    }
    val read = code.indexOfFirstReversed(age) {
        it.opcode == Opcode.MOVE_RESULT_WIDE && (it as OneRegisterInstruction).registerA == timestamp
    }
    val getter = code[read - 1].getReference<MethodReference>()
    check(getter.toString() == "Ljava/util/concurrent/atomic/AtomicLong;->get()J")
    val call = code[restore.callIndex] as FiveRegisterInstruction
    val mode = code.indexOfFirstReversed(restore.callIndex) {
        it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>().toString() == restore.mode
    }
    check(mode > ageLog && restore.callIndex - mode in 1..2)
    val scratch = findFreeRegister(read + 1, call.registerC, call.registerE)
    addInstructionsWithLabels(
        read + 1,
        """
            invoke-static/range {v$timestamp .. v${timestamp + 1}}, Ljava/lang/Long;->signum(J)I
            move-result v$scratch
            if-eqz v$scratch, :paused_restore
        """,
        ExternalLabel("paused_restore", getInstruction(mode)),
    )
    printInfo("WarmStartQueueGuard: cold start compares local and server progress in $definingClass")
}

/**
 * Finds the stock call "controller.restore(START_PAUSED, true)" that the homepage restore makes when the player
 * is not minimized, with the controller found as the receiver of the callback's own shouldRestoreQueue(true) call.
 * Returns null when any step differs.
 */
private fun findLocalRestore(entry: MutableMethod, code: List<Instruction>, gateCheck: Int, gate: Int): LocalRestore? {
    val gateResult = code.indexOfFirstReversed(gateCheck) {
        it.opcode == Opcode.MOVE_RESULT && (it as OneRegisterInstruction).registerA == gate
    }
    val gateMethod = code[gateResult - 1].getReference<MethodReference>() ?: return null

    val entryCode = entry.implementation!!.instructions.toList()
    val restores = entryCode.indices.mapNotNull { index ->
        val call = entryCode[index] as? FiveRegisterInstruction ?: return@mapNotNull null
        val method = call.getReference<MethodReference>()
        val isRestore = call.opcode == Opcode.INVOKE_VIRTUAL && call.registerCount == 3 && method != null &&
                method.definingClass == gateMethod.definingClass && method.returnType == "Z" &&
                method.parameterTypes.size == 2 && method.parameterTypes[1] == "Z"
        if (!isRestore || method == null) return@mapNotNull null

        // The mode is a constant of its enum: a call that takes the mode from a field is another restore.
        val modeLoad = (index - 1 downTo 0).map { entryCode[it] }.firstOrNull {
            it is OneRegisterInstruction && it.registerA == call.registerD
        }
        val mode = modeLoad?.takeIf { it.opcode == Opcode.SGET_OBJECT }?.getReference<FieldReference>()
        if (mode == null || mode.type != method.parameterTypes[0].toString()) return@mapNotNull null

        LocalRestore(method.definingClass, mode.toString(), method.toString(), index)
    }

    // The homepage restore ends with the stock call that starts the saved queue.
    return restores.lastOrNull()
}

/**
 * Adds "finish, then restore from the device when nothing was fetched": the stock helper runs unchanged, and when it
 * ends a failed fetch (no response, not abandoned) the saved queue is restored after it has cleared the fetch.
 */
private fun addFinishWithRestore(
    callback: MutableClass, finish: Method, controllerField: FieldReference, restore: LocalRestore,
): MutableMethod {
    val responseType = finish.parameterTypes.first().toString()
    val helper = ImmutableMethod(
        callback.type, FINISH_WITH_RESTORE,
        listOf(ImmutableMethodParameter(responseType, null, null), ImmutableMethodParameter("Z", null, null)), "V",
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, null,
        // Three locals, then this, the response and the abandoned flag.
        MutableMethodImplementation(6),
    ).toMutable()

    helper.addInstructionsWithLabels(
        0,
        """
            invoke-direct {p0, p1, p2}, $finish
            if-nez p1, :done
            if-nez p2, :done
            iget-object v0, p0, $controllerField
            check-cast v0, ${restore.controllerType}
            sget-object v1, ${restore.mode}
            const/4 v2, 0x1
            invoke-virtual {v0, v1, v2}, ${restore.method}
            :done
            return-void
        """,
    )
    callback.methods.add(helper)

    return helper
}

/** Points every call of the stock finish helper in this method at [replacement], which takes the same arguments. */
private fun MutableMethod.redirectFinish(finish: Method, replacement: MutableMethod) {
    val instructions = implementation?.instructions?.toList().orEmpty()
    instructions.forEachIndexed { index, instruction ->
        if (!instruction.callsMethod(finish)) return@forEachIndexed

        val call = instruction as FiveRegisterInstruction
        val arguments = "v${call.registerC}, v${call.registerD}, v${call.registerE}"
        replaceInstruction(index, "invoke-direct {$arguments}, $replacement")
    }
}

/**
 * Finds the stock check "the server response has no queue entries" as a static method call.
 *
 * 9.15 and newer have it as a static method that the other restore path calls just before it logs that the
 * server queue is empty. It is private in 9.15 and 9.40, so it becomes public for the callback. 8.30 and 8.28
 * inline it there, so the same steps are copied into a static helper.
 */
private fun BytecodePatchContext.findEmptyServerQueueCheck(callback: MutableClass, responseType: String): String {
    val sites = Fingerprint(strings = listOf(EMPTY_SERVER_QUEUE)).matchAllOrNull()
        ?: throw IllegalStateException("no stock check of an empty server queue")

    val calls = sites.mapNotNull { site ->
        val code = site.method.implementation!!.instructions.toList()
        val log = code.indexOfString(EMPTY_SERVER_QUEUE)
        code.subList(0, log).lastOrNull { it.isEmptyCheckOf(responseType) }?.getReference<MethodReference>()
    }.distinctBy { it.toString() }

    if (calls.size == 1) return openToCallback(calls.single())
    check(calls.isEmpty()) { "ambiguous stock checks of an empty server queue: $calls" }

    return addInlineEmptyCheck(callback, responseType, sites.first().method)
}

private fun BytecodePatchContext.openToCallback(reference: MethodReference): String {
    val helper = mutableClassDefBy(reference.definingClass).methods.single { it.toString() == reference.toString() }
    helper.setAccessFlags((helper.accessFlags and AccessFlags.PRIVATE.value.inv()) or AccessFlags.PUBLIC.value)

    return reference.toString()
}

private fun Instruction.isEmptyCheckOf(responseType: String): Boolean {
    val call = getReference<MethodReference>() ?: return false

    return opcode == Opcode.INVOKE_STATIC && call.returnType == "Z" && call.parameterTypes.map { it.toString() } ==
            listOf(responseType)
}

/** Copies the inline steps "response -> queue -> entries.isEmpty()" of the stock check into a static helper. */
private fun addInlineEmptyCheck(callback: MutableClass, responseType: String, site: MutableMethod): String {
    val code = site.implementation!!.instructions.toList()
    val isEmpty = code.indexOfFirstReversed(code.indexOfString(EMPTY_SERVER_QUEUE)) {
        it.getReference<MethodReference>()?.toString() == LIST_IS_EMPTY
    }

    val entries = code[isEmpty - 1].also { check(it.opcode == Opcode.IGET_OBJECT) }.getReference<FieldReference>()!!
    val queueOf = code.indexOfFirstReversed(isEmpty) {
        it.opcode == Opcode.INVOKE_STATIC && it.getReference<MethodReference>()?.returnType == entries.definingClass
    }
    val queueFactory = code[queueOf].getReference<MethodReference>()!!
    val queueHolder = code.indexOfFirstReversed(queueOf) {
        it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.definingClass == responseType
    }.let { code[it].getReference<FieldReference>()!! }

    val helper = ImmutableMethod(
        callback.type, INLINE_EMPTY_CHECK, listOf(ImmutableMethodParameter(responseType, null, null)), "Z",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(2),
    ).toMutable()

    helper.addInstructionsWithLabels(
        0,
        """
            if-eqz p0, :empty
            iget-object v0, p0, $queueHolder
            invoke-static {v0}, $queueFactory
            move-result-object v0
            if-eqz v0, :empty
            iget-object v0, v0, $entries
            invoke-interface {v0}, $LIST_IS_EMPTY
            move-result v0
            return v0
            :empty
            const/4 v0, 0x1
            return v0
        """,
    )
    callback.methods.add(helper)

    return helper.toString()
}

private fun List<Instruction>.indexOfString(value: String) =
    indexOfFirst { it.getReference<StringReference>()?.string == value }.also { check(it >= 0) { "no string $value" } }

/** The nearest index before [before] that matches, so the instruction right in front of it wins. */
private fun List<Instruction>.indexOfFirstReversed(before: Int, predicate: (Instruction) -> Boolean) =
    (before - 1 downTo 0).first { predicate(this[it]) }

private fun Instruction.callsMethod(method: Method) =
    opcode == Opcode.INVOKE_DIRECT && getReference<MethodReference>()?.toString() == method.toString()
