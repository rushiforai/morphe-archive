/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.downloadspeed

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireCallable
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val ULTRA_LITE = "$EXTENSION_PACKAGE/misc/UltraLite;"
internal const val IMAGE_LOADER = "Lorg/telegram/messenger/ImageLoader;"
internal const val MESSAGES_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
internal const val NOTIFICATIONS_CONTROLLER = "Lorg/telegram/messenger/NotificationsController;"
private const val IMAGE_RECEIVER = "Lorg/telegram/messenger/ImageReceiver;"
private const val IMAGE_LOCATION = "Lorg/telegram/messenger/ImageLocation;"
private const val MESSAGE_OBJECT = "Lorg/telegram/messenger/MessageObject;"
private const val DISPATCH_QUEUE = "Lorg/telegram/messenger/DispatchQueue;"
private const val TLRPC = "Lorg/telegram/tgnet/TLRPC\$"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/ArrayList;"
private const val OPEN_CHANNELS = "needShortPollChannels"
/** The most a hook that only reads the messages takes: two moves into low registers and its call. */
private const val READER = 3

internal const val SKIP_PICTURE = "$ULTRA_LITE->skipPicture($OBJECT$STRING$STRING$STRING$OBJECT)Z"
internal const val HOLD_DIFFERENCE = "$ULTRA_LITE->holdDifference(${OBJECT}JIJ)Z"
internal const val NOTICES = "$ULTRA_LITE->notices($LIST)$LIST"

/**
 * Where Telegram asks the runtime while Ultra lite mode is on, each at the very start of a method:
 * a yes to [ask] returns with nothing done, and [lists] are handed over and come back without the
 * messages that shouldn't notify.
 */
internal enum class LiteGate(val label: String, val ask: String?, val lists: List<String>) {
    /** A picture's place on screen asks for its file. The mode leaves it with its placeholder. */
    PICTURE("where a picture starts loading", "invoke-static/range {p1 .. p5}, $SKIP_PICTURE", emptyList()),
    /** Telegram fetches everything a channel or big group got since the last time. */
    DIFFERENCE("where a channel catches up", "invoke-static/range {p0 .. p5}, $HOLD_DIFFERENCE", emptyList()),
    /** New messages about to notify. */
    NEW_MESSAGES("where new messages notify", null, listOf("p1")),
    /** The unread messages Telegram lists again after a start: the saved ones, and the pushes on top. */
    UNREAD("where unread messages are listed after a start", null, listOf("p1", "p3")),
}

/** What the runtime calls and reads by name, all of it public. A static one says so in front. */
internal val LITE_NEEDS: Map<String, List<String>> = mapOf(
    IMAGE_LOADER to listOf("static getInstance()$IMAGE_LOADER", "loadImageForImageReceiver(${IMAGE_RECEIVER}Ljava/util/List;)V"),
    "Lorg/telegram/messenger/FileLoader;" to listOf("static getDirectory(I)Ljava/io/File;"),
    MESSAGE_OBJECT to listOf("getDialogId()J", "static getDialogId(${TLRPC}Message;)J", "messageOwner:${TLRPC}Message;", "isOauthPush:Z"),
    "${TLRPC}Message;" to listOf("action:${TLRPC}MessageAction;"),
    DISPATCH_QUEUE to listOf("postRunnable(Ljava/lang/Runnable;)"),
)

/** What the runtime reads on its own, whoever may see it. */
internal val LITE_READS: Map<String, List<String>> = mapOf(
    IMAGE_RECEIVER to listOf("forceLoding", "currentParentObject", "parentView", "attachedToWindow", "uniqKeyPrefix"),
    IMAGE_LOCATION to listOf("path", "photoSize", "photoPeer"),
    MESSAGES_CONTROLLER to listOf(OPEN_CHANNELS),
)

/** Telegram's types the runtime tells apart, by the names it looks them up with. */
internal val LITE_TYPES: List<String> = listOf("User", "Chat", "Document", "Message").map { "$TLRPC$it;" }

/** Every gate's method, or [missing], why this build goes without the mode. */
internal class UltraLitePlan(val gates: Map<LiteGate, MutableMethod>, val missing: String?) {
    /** Every edit, on the methods themselves or on what [into] makes of each. */
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        for ((gate, method) in gates) insertGate(into(method), gate)
    }

    companion object {
        fun missing(why: String) = UltraLitePlan(emptyMap(), why)
    }
}

private fun insertGate(target: MutableMethod, gate: LiteGate) {
    val stock = ExternalLabel("hush_stock", target.getInstruction(0))
    val code = gate.ask?.let {
        """
            $it
            move-result v0
            if-eqz v0, :hush_stock
            return-void
        """
    } ?: gate.lists.joinToString("\n") {
        """
            invoke-static/range {$it .. $it}, $NOTICES
            move-result-object $it
        """
    }
    if (gate.ask != null) target.addInstructionsWithLabels(0, code, stock) else target.addInstructionsWithLabels(target.start(gate), code)
}

/**
 * Where [gate] goes in: first, or right after a HushTelegram hook already there that only reads the
 * messages. Auto forwarding takes every new one, whether or not it may notify.
 */
private fun Method.start(gate: LiteGate): Int = if (gate.ask != null) 0 else controlBody().take(READER).indexOfLast {
    val call = it.call()
    call != null && call.definingClass.startsWith("$EXTENSION_PACKAGE/") && call.returnType == "V"
} + 1

/**
 * The four places are found by their names and parameters. The one that lists unread messages after a
 * start is a lambda R8 left in NotificationsController without a name of its own, the only instance
 * method there that takes two lists of messages with the unread counts and the people between them.
 * Automatic downloads, GIFs, the next song and story preloads need no place of their own: the Data
 * Saver hold already asks for each, and the mode answers there too. A build that lost any part goes
 * without the whole mode, since half of it would look like Telegram failing to load.
 */
internal fun BytecodePatchContext.resolveUltraLite(): UltraLitePlan = try {
    controlHook(ULTRA_LITE, "skipPicture", listOf(OBJECT, STRING, STRING, STRING, OBJECT), "Z")
    controlHook(ULTRA_LITE, "holdDifference", listOf(OBJECT, "J", "I", "J"), "Z")
    controlHook(ULTRA_LITE, "notices", listOf(LIST), LIST)
    for ((owner, members) in LITE_NEEDS) for (member in members) requireCallable(owner, member)
    for ((owner, fields) in LITE_READS) for (field in fields) {
        controlShape(tgClassDefByOrNull(owner)?.fields?.count { it.origName == field && !AccessFlags.STATIC.isSet(it.accessFlags) } == 1,
            "$owner no longer has $field")
    }
    for (type in LITE_TYPES) controlShape(tgClassDefByOrNull(type) != null, "$type is missing")
    catchesUp()
    UltraLitePlan(LiteGate.entries.associateWith { gate(it) }, null).also { it.apply { method -> MutableMethod(ImmutableMethod.of(method)) } }
} catch (unfit: PatchException) {
    UltraLitePlan.missing(unfit.message!!)
}

/** What the runtime needs to fetch a held channel later and to see which channels are open. */
private fun BytecodePatchContext.catchesUp() {
    val controller = tgClassDefByOrNull(MESSAGES_CONTROLLER)!!
    controlShape(controller.methods.any { it.origName == "getChannelDifference" && it.origParameterTypes == listOf("J") && it.implementation != null &&
        !AccessFlags.STATIC.isSet(it.accessFlags) }, "$MESSAGES_CONTROLLER no longer has getChannelDifference(J)V")
    val open = tgClassDefByOrNull(controller.fields.single { it.origName == OPEN_CHANNELS }.type)
    controlShape(open != null && open.methods.count { it.returnType == "I" && it.parameterTypes.map(CharSequence::toString) == listOf("J") &&
        AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) } == 1,
        "the list of open channels no longer has the one lookup by channel")
    controlShape(tgClassDefByOrNull("Lorg/telegram/messenger/Utilities;")?.fields?.any { it.origName == "stageQueue" &&
        AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) } == true, "Telegram's stage queue is out of reach")
}

private fun BytecodePatchContext.gate(gate: LiteGate): MutableMethod {
    val (owner, fits) = when (gate) {
        LiteGate.PICTURE -> IMAGE_LOADER to { it: Method -> it.origName == "createLoadOperationForImageReceiver" &&
            it.origParameterTypes.take(5) == listOf(IMAGE_RECEIVER, STRING, STRING, STRING, IMAGE_LOCATION) }
        LiteGate.DIFFERENCE -> MESSAGES_CONTROLLER to { it: Method -> it.origName == "getChannelDifference" &&
            it.origParameterTypes == listOf("J", "I", "J", "${TLRPC}InputChannel;") }
        LiteGate.NEW_MESSAGES -> NOTIFICATIONS_CONTROLLER to { it: Method -> it.origName == "processNewMessages" &&
            it.origParameterTypes == listOf(LIST, "Z", "Z", "Ljava/util/concurrent/CountDownLatch;") }
        LiteGate.UNREAD -> NOTIFICATIONS_CONTROLLER to { it: Method -> it.origParameterTypes.let { takes ->
            takes.size == 4 && takes[0] == LIST && takes[2] == LIST && takes[3] == "Ljava/util/Collection;" } }
    }
    val type = tgMutableClassDefByOrNull(owner)
    controlShape(type != null, "$owner is missing")
    val method = type!!.methods.filter { fits(it) && it.origReturnType == "V" && it.implementation != null && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .controlSingle(gate.label)
    controlShape(gate.ask == null || method.localRegisterCount() >= 1, "${gate.label} has no local to answer in")
    val flow = ControlFlow.of(method)
    val start = method.start(gate)
    controlShape(flow.normal.withIndex().none { (at, next) -> start in next && at != start - 1 } && flow.exceptional.none { start in it },
        "something jumps back to the start of ${gate.label}")
    return method
}
