/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 595ff5db (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Found by reading 460 (2026-12-21).
 */
package app.morphe.patches.threads.misc.typing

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
import app.morphe.patches.threads.misc.extension.parameterRegister
import app.morphe.patches.threads.misc.extension.requireFreeAt
import app.morphe.patches.threads.misc.extension.requireLocals
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.screenshot.holdsString
import app.morphe.patches.threads.misc.settings.settingsPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH = "Hide that you're typing"
internal const val TYPING_STATUS = "$EXTENSION_PACKAGE/misc/TypingStatus;"
internal const val HOLD_TYPING = "$TYPING_STATUS->hold(I)Z"

/** The mutation that tells Meta's servers you started or stopped typing in a chat. */
internal const val TYPING_MUTATION = "BcnPublishTypingIndicatorEventMutation"

/** The mutation's field for whether you're typing, which a catalog of mutation names doesn't hold. */
internal const val TYPING_FIELD = "activityStatus"

/** What the sender takes: how long to wait before a stop goes out, the chat's id, and whether you're typing. */
internal val TYPING_PARAMETERS = listOf("J", "Ljava/lang/String;", "Z")
private const val TYPING_FLAG = 2

/**
 * One-sided: your typing indicator stays home, and other people's still show.
 *
 * While you write in a chat, one method tells Meta's servers so, which pass it on to the people in
 * the chat. The same method sends the stop, either right away or after a wait it schedules itself.
 * The extension is asked first in it with the typing flag, and on a yes the method returns before
 * it sends or schedules anything. It returns nothing, so leaving early needs no answer. Seeing the
 * other person type arrives another way and isn't touched.
 */
@Suppress("unused")
val hideTypingPatch = patch(
    name = PATCH,
    description = "Stops the people you're chatting with from seeing when you're typing. You still see when they " +
        "type. Starts off. Turn it on in HushThreads settings > Privacy.",
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideTyping")
        val sender = typingSender()
        sender.requireLocals(PATCH, 1)
        sender.requireFreeAt(PATCH, 0, listOf(0))
        sender.askFirst()
        enableStatus("hideTyping")
    }
}

/** Whether [this] is the typing sender: it names the mutation and its field, and takes [TYPING_PARAMETERS]. */
internal fun Method.sendsTyping(): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.map { it.toString() } == TYPING_PARAMETERS &&
        holdsString(TYPING_MUTATION) && holdsString(TYPING_FIELD)

/** The one method that sends [TYPING_MUTATION], starts and stops alike. */
internal fun typingSender(): MutableMethod {
    val senders = classDefByStrings(TYPING_MUTATION, StringComparisonType.EQUALS)
        .distinctBy { it.type }
        .flatMap { classDef -> mutableClassDefBy(classDef.type).methods.filter { it.sendsTyping() } }
    return senders.singleOrNull()
        ?: throw PatchException("$PATCH: expected one method sending \"$TYPING_MUTATION\", found ${senders.size}")
}

/**
 * Puts [HOLD_TYPING] first, with the typing flag: on a yes the method returns before doing
 * anything. It borrows v0, which holds nothing before the method's own first instruction runs.
 */
private fun MutableMethod.askFirst() {
    val flag = parameterRegister(TYPING_FLAG)
    addInstructions(
        0,
        """
            invoke-static/range { $flag .. $flag }, $HOLD_TYPING
            move-result v0
            if-eqz v0, :send
            return-void
        """,
        ExternalLabel("send", getInstruction(0)),
    )
}
