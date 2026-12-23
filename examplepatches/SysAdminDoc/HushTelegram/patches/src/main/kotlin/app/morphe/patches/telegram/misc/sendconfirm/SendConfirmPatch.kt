/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendconfirm

import app.morphe.util.names.origString
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.inTelegramPackage
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.enableCapability
import app.morphe.patches.telegram.misc.extension.enableStatus
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlCallable
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.definitionReaches
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origInterfaces
import app.morphe.util.names.origName
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgClassDefByOrNull

internal const val SEND_CONFIRM = "$EXTENSION_PACKAGE/misc/SendConfirm;"
private const val NAME = "Ask before sending a sticker"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val DIALOG_INTERFACE = "Landroid/content/DialogInterface;"
private const val VIEW = "Landroid/view/View;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val DOCUMENT = "Lorg/telegram/tgnet/TLRPC\$Document;"
private const val USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val USER_FULL = "Lorg/telegram/tgnet/TLRPC\$UserFull;"
private const val ACCOUNT_INSTANCE = "Lorg/telegram/messenger/AccountInstance;"
private const val SEND_ANIMATION = "Lorg/telegram/messenger/MessageObject\$SendAnimationData;"
private const val PHOTO_ENTRY = "Lorg/telegram/messenger/MediaController\$PhotoEntry;"
private const val MEDIA_CONTROLLER = "Lorg/telegram/messenger/MediaController;"
private const val ENTER_VIEW = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val LAUNCH_ACTIVITY = "Lorg/telegram/ui/LaunchActivity;"
internal const val CAMERA_ALLOWED = "Lorg/telegram/messenger/camera/CameraView;->isCameraAllowed()Z"
internal const val SEND_HELPER = "Lorg/telegram/messenger/SendMessagesHelper;"
internal const val CALLBACK = "Lorg/telegram/messenger/Utilities\$Callback;"
private const val TL_DOCUMENT = "Lorg/telegram/tgnet/TLRPC\$TL_document;"
private const val VIDEO_INFO = "Lorg/telegram/messenger/VideoEditedInfo;"
private const val VIDEO_LENGTH = "estimatedDuration"
private const val LONG = "Ljava/lang/Long;"
private const val SET_FIELD_TEXT = "$ENTER_VIEW->setFieldText(Ljava/lang/CharSequence;)V"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val TEXT_LENGTH = "$CHAR_SEQUENCE->length()I"
private const val BOOLEAN = "Ljava/lang/Boolean;"
private const val CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val VOIP_SERVICE = "Lorg/telegram/messenger/voip/VoIPService;"
private const val FRAGMENT_PACKAGE = "Lorg/telegram/ui/ActionBar/"
private const val VOICE_PAUSED = "$MEDIA_CONTROLLER->isRecordingPaused()Z"
private const val PAUSE_VOICE = "$MEDIA_CONTROLLER->toggleRecordingPause(Z)V"

/**
 * How far before a strip's send its sticker and its paid-message answer are cast, and how soon after it the typed emoji is cleared.
 * Plus Messenger asks its own sticker question between the casts and the send, which puts the casts 82 back.
 */
private const val STRIP_BEFORE = 100
private const val STRIP_AFTER = 12

/** What each hook takes, in the order the method it stands in front of takes its arguments. */
private val STICKER_TARGET = listOf(DOCUMENT, STRING, OBJECT, SEND_ANIMATION, "Z", "Z", "I", "I")
private val STICKER_HOOK = listOf(OBJECT, OBJECT, OBJECT, OBJECT, OBJECT, "Z", "Z", "I", "I")
private val GIF_TARGET = listOf(VIEW, OBJECT, STRING, OBJECT, "Z", "I", "I", PHOTO_ENTRY, "Z")
private val GIF_HOOK = listOf(OBJECT, OBJECT, OBJECT, OBJECT, OBJECT, "Z", "I", "I", OBJECT, "Z")
private val VOICE_TARGET = listOf("I", "Z", "I", "Z", "J")
/**
 * 13.2's end of a recording: R8 drops the stars, which every caller passes as none, and puts the
 * two ints first, so it takes send, scheduleDate, notify and once.
 */
internal val VOICE_TARGET_R8 = listOf("I", "I", "Z", "Z")
private val VOICE_HOOK = listOf(OBJECT, "I", "Z", "I", "Z", "J")
private val CALL_TARGET = listOf(USER, "Z", "Z", ACTIVITY, USER_FULL, ACCOUNT_INSTANCE)
private val CALL_HOOK = listOf(OBJECT, "Z", "Z", OBJECT, OBJECT, OBJECT)
/** Telegram's join of a voice chat: the chat, its invite hash, whether it starts one, a join-as flag, the window, the screen and the account. */
private val JOIN_HOOK = listOf(OBJECT, OBJECT, "I", OBJECT, OBJECT, OBJECT, OBJECT)
private val RESUME_JOIN = listOf(OBJECT, OBJECT, "Z", OBJECT, OBJECT, OBJECT, OBJECT)

/** The chat bar's send of what it holds: date, sound, a flag, whether its paid-message question may ask, stars. */
private val BAR_SEND = listOf("I", "Z", "I", "Z", "J")
/** The same send as 13.2 orders it: sound, date, flag, stars, then the paid-message question. */
private val BAR_SEND_R8 = listOf("Z", "I", "I", "J", "Z")
private val PREVIEW_HOOK = listOf(OBJECT, "I", "I", "I", "I", "J")
/** The preview question for 13.2's order, its stars a wide pair before the last flag, as the send passes them. */
private val PREVIEW_HOOK_R8 = listOf(OBJECT, "I", "I", "I", "J", "I")

/** How far after the chat bar's send reads a clip from its preview it tests the clip for null. */
private const val PREVIEW_TEST = 4

/** The round video recorder's entry in the chat, which the two builds give their arguments in a different order. */
internal enum class VideoShape(val target: List<String>, val hook: String, val resume: String) {
    /** State, sound, date, timer, effect, stars. */
    SOUND_SECOND(listOf("I", "Z", "I", "I", "J", "J"), "video", "resumeVideo"),

    /** State, date, timer, effect, stars, sound. */
    SOUND_LAST(listOf("I", "I", "I", "J", "J", "Z"), "videoReordered", "resumeVideoReordered"),
}

@Suppress("unused")
val sendConfirmPatch = bytecodePatch(
    name = NAME,
    description = "Asks you to confirm before a sticker, GIF, voice or video message, or call goes out, so a stray tap " +
        "doesn't send it. All four start off. Turn them on in HushTelegram settings > Conversations.",
    default = true,
) {
    category("Conversations")
    dependsOn(settingsPatch, telegramExtensionPatch)
    compatibleWith(*AppCompatibilities.telegram())
    execute {
        val site = resolveSendConfirm()
        val record = resolveRecordButton(site.videoTouch)
        val silent = resolveSilentSend()
        val command = resolveCommand()
        // The older recorder's paused clip with no preview: without it the questions stay as they are.
        val held = try {
            resolveHeldVoice(site.voice)
        } catch (unfit: PatchException) {
            patchLog.warning("$NAME: ${unfit.message}. The patch goes on without the older recorder's last try at a paused clip.")
            null
        }
        // Assembled on copies first, so a refusal leaves the app untouched.
        site.insert { target, apply -> apply(MutableMethod(ImmutableMethod.of(target))) }
        record.hide?.rehearse()
        record.voiceOnly?.rehearse()
        record.roundOnly?.rehearse()
        silent.rehearse()
        command.rehearse()
        command.writeStubs(this, install = false)
        writeSendConfirmStubs(site)
        command.writeStubs(this, install = true)
        held?.let { writeHeldVoiceStubs(it) }
        // The questions go in at the indices they were found at, before the record button's own hooks move anything.
        site.insert { target, apply -> apply(target) }
        record.voiceOnly?.apply()
        record.hide?.apply()
        record.roundOnly?.apply()
        silent.apply()
        command.apply()
        for ((missing, what) in listOf(record.hideMissing to "Hide the record button", record.voiceOnlyMissing to "Record voice messages only",
                record.roundOnlyMissing to "Record round video messages only", silent.missing to "Send without sound",
                command.missing to "Ask before sending a tapped command")) {
            if (missing != null) patchLog.warning("$NAME: $missing. The patch goes on without $what.")
        }
        if (record.hide != null) enableCapability("hideRecordButton")
        if (record.voiceOnly != null) enableCapability("recordVoiceOnly")
        if (record.roundOnly != null) enableCapability("recordRoundOnly")
        if (silent.missing == null) enableCapability("sendSilently")
        if (command.missing == null) enableCapability("askBeforeCommand")
        enableCapability("askBeforeText")
        enableCapability("askBeforeJoin")
        enableStatus("askBeforeSending")
    }
}

/** A method of the app and, for a call site, the one instruction in it to change. */
internal class SendConfirmSite(
    val sticker: MutableMethod, val gif: MutableMethod, val voice: MutableMethod, val video: MutableMethod,
    val shape: VideoShape, val recorder: String, val videoPaused: String, val pauseVideo: String,
    val header: MutableMethod, val headerCall: Int, val profile: MutableMethod, val profileCall: Int,
    val startCall: String, val launchField: String, val strips: List<StripSite>,
    val barSend: String, val voiceClip: String, val videoClip: String,
    val barSendMethod: MutableMethod, val voicePreview: PreviewSite, val videoPreview: PreviewSite,
    val text: PreviewSite, val join: MutableMethod, val videoTouch: MutableMethod, val videoTaps: List<TapSite>,
) {
    /** The extension's round video question, which takes the recorder's entry's own arguments after the chat. */
    val videoHook get() = "$SEND_CONFIRM->${shape.hook}(${listOf(OBJECT).plus(shape.target).joinToString("")})Z"

    /** Hands each place that gets code to [change] with the edit that does it, copy or real. */
    fun insert(change: (MutableMethod, (MutableMethod) -> Unit) -> Unit) {
        change(sticker) { gate(it, "$SEND_CONFIRM->sticker(${STICKER_HOOK.joinToString("")})Z") }
        change(gif) { gate(it, "$SEND_CONFIRM->gif(${GIF_HOOK.joinToString("")})Z") }
        change(voice) {
            val hook = "$SEND_CONFIRM->voice(${VOICE_HOOK.joinToString("")})Z"
            if (voice.origParameterTypes == VOICE_TARGET_R8) reorderedVoiceGate(it, hook) else gate(it, hook)
        }
        change(video) { gate(it, videoHook) }
        // The later one first, so the earlier one's index still holds.
        change(videoTouch) { method -> videoTaps.sortedByDescending { it.at }.forEach { tapGate(method, it, videoHook) } }
        change(header) { replaceCall(it, headerCall) }
        change(profile) { replaceCall(it, profileCall) }
        strips.forEach { strip -> change(strip.method) { stripGate(it, strip) } }
        // The later one first, so the earlier one's index still holds.
        change(barSendMethod) { method ->
            listOf(voicePreview, videoPreview, text).sortedByDescending { it.at }.forEach { previewGate(method, it) }
        }
        change(join) { staticGate(it, "$SEND_CONFIRM->join(${JOIN_HOOK.joinToString("")})Z") }
    }
}

/**
 * The start of the chat bar's send of the clip waiting in its preview, right after its test that
 * the clip is there, with a local nothing reads from there on. [hook] is the extension's question,
 * which takes [params]: the send's own parameters in the send's order, so each register lands in a
 * parameter of its own width.
 */
internal class PreviewSite(val at: Int, val answer: Int, val hook: String, val params: List<String>) {
    val ref get() = "$SEND_CONFIRM->$hook(${params.joinToString("")})Z"
}

/**
 * Asks in front of the send of the clip in the preview, with `this` and every parameter, which sit
 * together in the top seven registers. On true the send goes on; on false the extension has asked,
 * and the method returns false as that send does, with the preview left as it was.
 */
private fun previewGate(target: MutableMethod, preview: PreviewSite) {
    val top = target.implementation!!.registerCount
    target.addInstructionsWithLabels(
        preview.at,
        """
            invoke-static/range {v${top - 7} .. v${top - 1}}, ${preview.ref}
            move-result v${preview.answer}
            if-nez v${preview.answer}, :hush_send
            return v${preview.answer}
        """,
        ExternalLabel("hush_send", target.getInstruction(preview.at)),
    )
}

/**
 * One of the record button's sends of a round video: the call at [at] that hands the recorder
 * state 1 through its entry in the chat, with [answer], a local nothing reads from there on.
 */
internal class TapSite(val at: Int, val answer: Int)

/**
 * Asks in front of the record button's send of a round video, with the call's own registers, the
 * chat and the entry's arguments in the entry's order. On true the call goes on; on false the
 * extension has paused the recorder and asked, and the touch handler returns true, as Telegram's
 * own paid-message question does there, so the chat bar keeps the paused clip in its preview.
 */
private fun tapGate(target: MutableMethod, tap: TapSite, hook: String) {
    val call = target.getInstruction(tap.at) as RegisterRangeInstruction
    target.addInstructionsWithLabels(
        tap.at,
        """
            invoke-static/range {v${call.startRegister} .. v${call.startRegister + call.registerCount - 1}}, $hook
            move-result v${tap.answer}
            if-nez v${tap.answer}, :hush_record
            const/16 v${tap.answer}, 0x1
            return v${tap.answer}
        """,
        ExternalLabel("hush_record", target.getInstruction(tap.at)),
    )
}

/**
 * One of Telegram's callbacks that sends a sticker picked from the suggestion strip above the
 * keyboard, at its send, with a local nothing reads there.
 */
internal class StripSite(val method: MutableMethod, val call: Int, val answer: Int)

/**
 * Asks in front of the strip's send, with the callback and the argument Telegram ran it with, which
 * sit together in the top two registers. On true the send goes on; on false the callback returns,
 * and Send runs it again from the start with the same argument.
 */
private fun stripGate(target: MutableMethod, strip: StripSite) {
    val top = target.implementation!!.registerCount
    target.addInstructionsAtControlFlowLabel(
        strip.call,
        """
            invoke-static/range {v${top - 2} .. v${top - 1}}, $SEND_CONFIRM->stripSticker($OBJECT$OBJECT)Z
            move-result v${strip.answer}
            if-nez v${strip.answer}, :hush_send
            return-void
            :hush_send
            nop
        """,
    )
}

/**
 * Puts the extension's question in front of the method's first instruction, with `this` and every
 * parameter, which sit together in the top registers. On true the method goes on as it always did;
 * on false the extension has asked, and the method returns without doing anything yet. Borrows v0,
 * which holds nothing before the method's own first instruction.
 */
private fun gate(target: MutableMethod, hook: String) {
    val words = 1 + target.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val first = target.implementation!!.registerCount - words
    target.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {v$first .. v${first + words - 1}}, $hook
            move-result v0
            if-nez v0, :hush_stock
            return-void
        """,
        ExternalLabel("hush_stock", target.getInstruction(0)),
    )
}

/**
 * [gate] for a static method: the extension's question with every parameter, which sit together in
 * the top registers, in front of its first instruction. On false the method returns at once.
 */
private fun staticGate(target: MutableMethod, hook: String) {
    val words = target.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val first = target.implementation!!.registerCount - words
    target.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {v$first .. v${first + words - 1}}, $hook
            move-result v0
            if-nez v0, :hush_stock
            return-void
        """,
        ExternalLabel("hush_stock", target.getInstruction(0)),
    )
}

/**
 * [gate] for 13.2's end of a recording: this, send, notify, scheduleDate and once go to the
 * extension in 13.1.1's order through the first seven locals, with no stars, which 13.2 never passes.
 */
private fun reorderedVoiceGate(target: MutableMethod, hook: String) {
    val p = target.implementation!!.registerCount - 5
    target.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, v$p
            move/from16 v1, v${p + 1}
            move/from16 v2, v${p + 3}
            move/from16 v3, v${p + 2}
            move/from16 v4, v${p + 4}
            const-wide/16 v5, 0x0
            invoke-static/range {v0 .. v6}, $hook
            move-result v0
            if-nez v0, :hush_stock
            return-void
        """,
        ExternalLabel("hush_stock", target.getInstruction(0)),
    )
}

/** The chat header's menu: where it calls from itself, and the classes it makes, one of them Plus Messenger's call chooser. */
private class CallMenu(val type: String, val wanted: String, val calls: List<Int>, val made: Set<String>)

/** The call to Telegram's start of a call, with the same registers, goes to the extension, which makes it or asks first. */
private fun replaceCall(target: MutableMethod, index: Int) {
    val call = target.getInstruction(index) as RegisterRangeInstruction
    target.replaceInstruction(
        index,
        "invoke-static/range {v${call.startRegister} .. v${call.startRegister + call.registerCount - 1}}, " +
            "$SEND_CONFIRM->call(${CALL_HOOK.joinToString("")})V",
    )
}

/**
 * Five places, each a method that does the work only after a person asked for it: the chat bar's
 * sticker send, the GIF panel's listener, Telegram's end of a voice recording, the chat's
 * handling of the round video recorder and Telegram's join of a voice chat. The calls come from
 * the chat header's menu and the profile's call buttons, the two places that call by hand (Plus
 * Messenger's header asks how to call first and calls from that chooser). The chat bar's own send gets its questions where it sends a clip from its preview or the text typed
 * in it.
 */
internal fun BytecodePatchContext.resolveSendConfirm(): SendConfirmSite {
    requireStatusMethod("askBeforeSending")
    requireStatusMethod("askBeforeText")
    requireStatusMethod("askBeforeJoin")
    controlHook(SEND_CONFIRM, "launchActivity", listOf(), ACTIVITY)
    controlHook(SEND_CONFIRM, "sticker", STICKER_HOOK, "Z")
    controlHook(SEND_CONFIRM, "gif", GIF_HOOK, "Z")
    controlHook(SEND_CONFIRM, "voice", VOICE_HOOK, "Z")
    controlHook(SEND_CONFIRM, "call", CALL_HOOK, "V")
    controlHook(SEND_CONFIRM, "resumeSticker", STICKER_HOOK, "V")
    controlHook(SEND_CONFIRM, "resumeGif", GIF_HOOK, "V")
    controlHook(SEND_CONFIRM, "resumeVoice", VOICE_HOOK, "V")
    controlHook(SEND_CONFIRM, "startCall", CALL_HOOK, "V")
    controlHook(SEND_CONFIRM, "stripSticker", listOf(OBJECT, OBJECT), "Z")
    controlHook(SEND_CONFIRM, "resumeStripSticker", listOf(OBJECT, OBJECT), "V")
    controlHook(SEND_CONFIRM, "voicePaused", listOf(OBJECT), "Z")
    controlHook(SEND_CONFIRM, "pauseVoice", listOf(OBJECT, "Z"), "V")
    controlHook(SEND_CONFIRM, "videoPaused", listOf(OBJECT), "Z")
    controlHook(SEND_CONFIRM, "pauseVideo", listOf(OBJECT), "V")
    controlHook(SEND_CONFIRM, "chatBar", listOf(OBJECT), "Z")
    controlHook(SEND_CONFIRM, "voiceClip", listOf(OBJECT), OBJECT)
    controlHook(SEND_CONFIRM, "videoClip", listOf(OBJECT), OBJECT)
    controlHook(SEND_CONFIRM, "videoLength", listOf(OBJECT), "J")
    controlHook(SEND_CONFIRM, "sendFromBar", listOf(OBJECT), "V")
    controlHook(SEND_CONFIRM, "previewVoice", PREVIEW_HOOK, "Z")
    controlHook(SEND_CONFIRM, "previewVideo", PREVIEW_HOOK, "Z")
    controlHook(SEND_CONFIRM, "previewVoiceReordered", PREVIEW_HOOK_R8, "Z")
    controlHook(SEND_CONFIRM, "previewVideoReordered", PREVIEW_HOOK_R8, "Z")
    controlHook(SEND_CONFIRM, "text", PREVIEW_HOOK, "Z")
    controlHook(SEND_CONFIRM, "textReordered", PREVIEW_HOOK_R8, "Z")
    controlHook(SEND_CONFIRM, "join", JOIN_HOOK, "Z")
    controlHook(SEND_CONFIRM, "resumeJoin", RESUME_JOIN, "V")
    controlHook(SEND_CONFIRM, "ongoingCall", listOf(), "Z")
    controlHook(SEND_CONFIRM, "chatId", listOf(OBJECT), "J")
    controlHook(SEND_CONFIRM, "channel", listOf(OBJECT), "Z")
    for (shape in VideoShape.values()) {
        controlHook(SEND_CONFIRM, shape.hook, listOf(OBJECT).plus(shape.target), "Z")
        controlHook(SEND_CONFIRM, shape.resume, listOf(OBJECT).plus(shape.target), "V")
    }

    // The first pass reads only method headers. It finds Telegram's start of a call, the one static
    // method taking these six, its join of a voice chat, the one static method taking a chat and
    // these six, and the GIF panel's listener, which is known by its parameters alone.
    val starts = mutableListOf<Pair<String, String>>()
    val joins = mutableListOf<Pair<String, String>>()
    val gifs = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@classDefForEach
        cls.methods.forEach { m ->
            val params = m.origParameterTypes
            if (AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "V" && params == CALL_TARGET) starts += cls.type to signature(m)
            if (AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "V" && joinShape(params)) joins += cls.type to signature(m)
            if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "V" && params == GIF_TARGET) gifs += cls.type to signature(m)
        }
    }
    val (startType, startWanted) = starts.controlSingle("Telegram's start of a call")
    val startOwner = tgMutableClassDefBy(startType)
    val startMethod = startOwner.methods.single { signature(it) == startWanted }
    controlShape(AccessFlags.PUBLIC.isSet(startOwner.accessFlags) && AccessFlags.PUBLIC.isSet(startMethod.accessFlags), "the start of a call is inaccessible")
    val startRef = startWanted

    // The rest each call something: the strip's sticker send and its text clear, the camera
    // check, or the start of a call. Only classes naming one of those are read.
    val videos = mutableListOf<Triple<String, String, VideoShape>>()
    val headers = mutableListOf<CallMenu>()
    val chooserClicks = mutableListOf<Triple<String, String, List<Int>>>()
    val profiles = mutableListOf<Triple<String, String, List<Int>>>()
    val strips = mutableListOf<Triple<String, String, Int>>()
    val stripMention = Mention.member(SEND_HELPER, "sendSticker") and Mention.reference(SET_FIELD_TEXT)
    // 13.2 names a callback's run as the build names the interface's, which the table maps on the interface only.
    val callbackRun = tgMutableClassDefBy(CALLBACK).methods.filter { it.origName == "run" }.map { it.name }.toSet()
    // Plus Messenger's header menu doesn't call itself, so it's found by its own two commands.
    val menuMention = Mention.string("/help") and Mention.string("/settings")
    forEachClassMentioning(stripMention or Mention.reference(CAMERA_ALLOWED) or Mention.reference(startRef) or menuMention) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.forEach { m ->
            val params = m.origParameterTypes
            val instance = !AccessFlags.STATIC.isSet(m.accessFlags)
            if (m.implementation == null) return@forEach
            val body = m.controlBody()
            if (instance && (m.origName == "run" || m.name in callbackRun) && m.origReturnType == "V" && params == listOf(OBJECT) &&
                CALLBACK in cls.origInterfaces) {
                body.indices.filter { stripSend(m, body, it) }.forEach { strips += Triple(cls.type, signature(m), it) }
            }
            if (instance && m.origReturnType == "V") {
                val shape = VideoShape.values().firstOrNull { it.target == params }
                if (shape != null && body.any { it.controlRef() == CAMERA_ALLOWED } &&
                    body.any { it.call()?.let { c -> c.origName == "getParentActivity" && c.parameterTypes.isEmpty() && c.origReturnType == ACTIVITY } == true }) {
                    videos += Triple(cls.type, signature(m), shape)
                }
            }
            val calls = body.indices.filter { body[it].controlRef() == startRef }
            if (instance && m.origReturnType == "V" && params == listOf("I") && body.any { it.controlString() == "/help" } &&
                body.any { it.controlString() == "/settings" }) {
                val made = body.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
                headers += CallMenu(cls.type, signature(m), calls, made.toSet())
            }
            // Plus Messenger's header asks how to call first (the phone, a call or a video call), and its chooser's click calls.
            if (instance && m.origName == "onClick" && m.origReturnType == "V" && params == listOf(DIALOG_INTERFACE, "I") && calls.isNotEmpty()) {
                chooserClicks += Triple(cls.type, signature(m), calls)
            }
            // The profile's call button: an instance method, or on Plus Messenger a static one taking the profile first.
            if (m.origReturnType == "V" && calls.isNotEmpty() &&
                (instance && params == listOf("Z") || !instance && params == listOf(cls.origType, "Z"))) {
                profiles += Triple(cls.type, signature(m), calls)
            }
        }
    }

    // The chat bar's send of a picked sticker.
    val barClass = tgMutableClassDefBy(ENTER_VIEW)
    controlShape(AccessFlags.PUBLIC.isSet(barClass.accessFlags), "the chat bar is inaccessible")
    val sticker = barClass.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "V" && m.origParameterTypes == STICKER_TARGET
    }.controlSingle("the chat bar's sticker send")
    requireGateable(sticker, "the chat bar's sticker send")

    // The GIF panel's listener, which the chat bar hands the GIF that was tapped.
    val (gifType, gifWanted) = gifs.controlSingle("the GIF panel's send")
    val gifClass = tgMutableClassDefBy(gifType)
    val gif = gifClass.methods.single { signature(it) == gifWanted }
    controlShape(AccessFlags.PUBLIC.isSet(gifClass.accessFlags), "the GIF panel's listener is inaccessible")
    requireGateable(gif, "the GIF panel's send")

    // Telegram's end of a recording, by its kept name.
    val mediaClass = tgMutableClassDefBy(MEDIA_CONTROLLER)
    controlShape(AccessFlags.PUBLIC.isSet(mediaClass.accessFlags), "the media controller is inaccessible")
    val voice = mediaClass.methods.filter { m ->
        m.origName == "stopRecording" && !AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "V" &&
            (m.origParameterTypes == VOICE_TARGET || m.origParameterTypes == VOICE_TARGET_R8)
    }.controlSingle("Telegram's end of a recording")
    requireGateable(voice, "Telegram's end of a recording")
    // The reordered end puts 13.1.1's order together in seven locals before anything else runs.
    controlShape(voice.origParameterTypes == VOICE_TARGET || voice.implementation!!.registerCount - 5 >= 7,
        "Telegram's end of a recording has no room to put its arguments in order")

    // The chat's handling of the round video recorder: the one that opens the camera and names the activity.
    val (videoType, videoWanted, shape) = videos.controlSingle("the chat's handling of the round video recorder")
    val videoClass = tgMutableClassDefBy(videoType)
    val video = videoClass.methods.single { signature(it) == videoWanted }
    controlShape(AccessFlags.PUBLIC.isSet(videoClass.accessFlags), "the chat's video recorder listener is inaccessible")
    requireGateable(video, "the chat's handling of the round video recorder")

    // Telegram's own pause before a recording's question, the one its paid-message check takes:
    // the chat bar's one method that pauses a voice recording, which first asks the round video
    // recorder, through the interface the chat implements, whether it's paused and pauses it.
    for ((name, params, result) in listOf(Triple("isRecordingPaused", listOf<String>(), "Z"), Triple("toggleRecordingPause", listOf("Z"), "V"))) {
        controlShape(mediaClass.methods.any { it.origName == name && it.controlShape(params, result) && it.controlCallable(false) },
            "the media controller's $name is gone")
    }
    val paidPause = barClass.methods.filter { m -> m.implementation != null && m.controlBody().any { it.controlRef() == PAUSE_VOICE } }
        .controlSingle("the chat bar's pause before a paid message")
    val pauseBody = paidPause.controlBody()
    val voiceAsked = pauseBody.indexOfFirst { it.controlRef() == VOICE_PAUSED }
    controlShape(voiceAsked > 0, "the chat bar's paid-message pause no longer asks whether a voice recording is paused")
    val recorderCalls = pauseBody.subList(0, voiceAsked)
        .filter { it.opcode == Opcode.INVOKE_INTERFACE || it.opcode == Opcode.INVOKE_INTERFACE_RANGE }
        .mapNotNull { it.call() }.filter { it.origDefiningClass in videoClass.origInterfaces && it.parameterTypes.isEmpty() }
    val recorder = recorderCalls.map { it.definingClass }.distinct().controlSingle("the round video recorder's interface")
    val recorderClass = tgMutableClassDefBy(recorder)
    controlShape(AccessFlags.PUBLIC.isSet(recorderClass.accessFlags) && AccessFlags.INTERFACE.isSet(recorderClass.accessFlags),
        "the round video recorder's interface is inaccessible")
    val videoPaused = recorderCalls.filter { it.origReturnType == "Z" }.map(::signature).distinct().controlSingle("the round video recorder's paused check")
    val pauseVideo = recorderCalls.filter { it.origReturnType == "V" }.map(::signature).distinct().controlSingle("the round video recorder's pause")

    // The record button's two sends of a round video: its locked send button and its release. Each
    // hands the recorder state 1 through the entry the chat implements, after which the chat bar
    // lets go of the recording, so a question in the chat alone leaves nothing to send from. The
    // question goes in front of those calls, where Telegram's own paid-message question stands.
    val entryParams = video.parameterTypes.map { it.toString() }
    val entry = videoClass.interfaces.flatMap { iface ->
        tgClassDefByOrNull(iface)?.methods?.filter { m ->
            m.name == video.name && m.returnType == "V" && m.parameterTypes.map { it.toString() } == entryParams
        } ?: emptyList()
    }.controlSingle("the round video recorder's entry the chat bar calls")
    val entryRef = signature(entry)
    val touches = mutableListOf<Triple<String, String, List<Int>>>()
    forEachClassMentioning(Mention.reference(entryRef)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.forEach { m ->
            if (m.implementation == null || AccessFlags.STATIC.isSet(m.accessFlags)) return@forEach
            if (m.origName != "onTouchEvent" || m.origReturnType != "Z" || m.origParameterTypes != listOf(MOTION_EVENT)) return@forEach
            val taps = videoTapSites(m, entryRef)
            if (taps.isNotEmpty()) touches += Triple(cls.type, signature(m), taps)
        }
    }
    val (touchType, touchWanted, tapIndices) = touches.controlSingle("the record button's touch handler")
    controlShape(tapIndices.size == 2, "the record button no longer sends a round video from both its locked send button and a release")
    val videoTouch = tgMutableClassDefBy(touchType).methods.single { signature(it) == touchWanted }
    val videoTaps = tapIndices.map { TapSite(it, videoTouch.freeLocalsAt(NAME, it, 1, highest = 255).single()) }

    // That method is also the chat bar's send, the one its send button runs: it sends the voice clip
    // or the round video waiting in its preview, each in a field of its own, and closes the preview.
    // Send from a question in front of a paused recording goes through it. The stubs that read the
    // two fields get them opened when the stubs are written.
    controlShape(!AccessFlags.STATIC.isSet(paidPause.accessFlags) && AccessFlags.PUBLIC.isSet(paidPause.accessFlags) &&
        paidPause.origReturnType == "Z" && paidPause.origParameterTypes in listOf(BAR_SEND, BAR_SEND_R8),
        "the chat bar's send no longer takes a date, sound, its paid-message question and stars")
    val (voiceClip, videoClip) = listOf(TL_DOCUMENT to "voice clip", VIDEO_INFO to "round video").map { (type, what) ->
        val field = barClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.origType == type }
            .controlSingle("the chat bar's paused $what")
        val ref = field.origString()
        controlShape(pauseBody.any { it.opcode == Opcode.IGET_OBJECT && it.controlRef() == ref },
            "the chat bar's send no longer sends its paused $what")
        ref
    }
    // How long the paused round video is: the newer recorder writes its recorded length there, and
    // its send drops a clip shorter than it keeps, so that clip's question would send nothing.
    val videoInfo = tgMutableClassDefBy(VIDEO_INFO)
    controlShape(AccessFlags.PUBLIC.isSet(videoInfo.accessFlags) && videoInfo.fields.any {
        it.origName == VIDEO_LENGTH && it.origType == "J" && AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    }, "a round video clip no longer says how long it is")

    // Where that send starts sending each clip: right after it tests the field it just read for
    // null. Its own send button runs it there too, which never reaches the end of a recording.
    val barFlow = ControlFlow.of(paidPause)
    val barTop = paidPause.implementation!!.registerCount
    // 13.2's send passes its stars before the paid-message question, so its question takes them there.
    val (suffix, previewParams) = if (paidPause.origParameterTypes == BAR_SEND_R8) "Reordered" to PREVIEW_HOOK_R8 else "" to PREVIEW_HOOK
    val (voicePreview, videoPreview) = listOf(Triple(voiceClip, "voice clip", "previewVoice$suffix"), Triple(videoClip, "round video", "previewVideo$suffix"))
        .map { (field, what, hook) ->
            val at = previewStarts(paidPause, field).controlSingle("the chat bar's send of the $what in its preview")
            for (register in barTop - 7 until barTop) {
                controlShape(!writes(pauseBody[0], register) && barFlow.definitionReaches(0, at, register),
                    "the chat bar's send changes its arguments before it sends the $what in its preview")
            }
            PreviewSite(at, paidPause.freeLocalsAt(NAME, at, 1, highest = 255).single(), hook, previewParams)
        }

    // Where that send starts sending the text typed in the bar: right after its test that the text,
    // checked against the account's length limit and trimmed, isn't empty. Everything before it
    // only reads, so a question there leaves the bar as it was.
    val textAt = textStarts(paidPause).controlSingle("the chat bar's send of a typed message")
    controlShape(textAt != voicePreview.at && textAt != videoPreview.at, "the chat bar sends its typed text where it sends a clip")
    for (register in barTop - 7 until barTop) {
        controlShape(!writes(pauseBody[0], register) && barFlow.definitionReaches(0, textAt, register),
            "the chat bar's send changes its arguments before it sends a typed message")
    }
    val text = PreviewSite(textAt, paidPause.freeLocalsAt(NAME, textAt, 1, highest = 255).single(), "text$suffix", previewParams)

    // Telegram's join of a voice chat, which every Join button, link and banner goes through.
    val (joinType, joinWanted) = joins.controlSingle("Telegram's join of a voice chat")
    val joinOwner = tgMutableClassDefBy(joinType)
    val join = joinOwner.methods.single { signature(it) == joinWanted }
    controlShape(AccessFlags.PUBLIC.isSet(joinOwner.accessFlags) && join.controlCallable(true), "Telegram's join of a voice chat is inaccessible")
    controlShape(join.implementation!!.registerCount - 7 >= 1, "Telegram's join of a voice chat has no local register to ask in")
    controlShape(ControlFlow.of(join).normal.none { 0 in it }, "something jumps back to the start of Telegram's join of a voice chat")
    controlShape(AccessFlags.PUBLIC.isSet(tgMutableClassDefBy(join.origParameterTypes[5]).accessFlags),
        "the screen a voice chat is joined from is inaccessible")
    val chatClass = tgMutableClassDefBy(CHAT)
    controlShape(AccessFlags.PUBLIC.isSet(chatClass.accessFlags) && listOf("id" to "J", "broadcast" to "Z").all { (name, type) ->
        chatClass.fields.any { it.origName == name && it.origType == type && AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
    }, "a chat no longer gives its id and whether it's a channel")
    val serviceClass = tgMutableClassDefBy(VOIP_SERVICE)
    controlShape(AccessFlags.PUBLIC.isSet(serviceClass.accessFlags) && serviceClass.methods.any {
        it.origName == "getSharedInstance" && it.controlShape(listOf(), VOIP_SERVICE) && it.controlCallable(true)
    }, "Telegram no longer says which call is going on")

    // The header menu's call item, and the profile's call button, each calling once.
    val menu = headers.controlSingle("the chat header's menu")
    val (headerType, headerWanted, headerCalls) = if (menu.calls.isNotEmpty()) Triple(menu.type, menu.wanted, menu.calls)
        else chooserClicks.filter { it.first in menu.made }.controlSingle("the chat header's call chooser")
    val header = tgMutableClassDefBy(headerType).methods.single { signature(it) == headerWanted }
    val headerCall = headerCalls.controlSingle("the chat header's call")
    val (profileType, profileWanted, profileCalls) = profiles.controlSingle("the profile's call button")
    val profile = tgMutableClassDefBy(profileType).methods.single { signature(it) == profileWanted }
    val profileCall = profileCalls.controlSingle("the profile's call")
    for ((method, at, what) in listOf(Triple(header, headerCall, "the chat header's call"), Triple(profile, profileCall, "the profile's call"))) {
        val body = method.controlBody()
        val call = body[at] as? RegisterRangeInstruction
        controlShape(call != null && call.opcode == Opcode.INVOKE_STATIC_RANGE && call.registerCount == 6,
            "$what is no longer one call with six arguments")
        controlShape(body.getOrNull(at + 1)?.opcode != Opcode.MOVE_RESULT, "$what is no longer a call that gives nothing back")
    }

    // The field LaunchActivity.onCreate sets to itself, which is the app's main window.
    val launchClass = tgMutableClassDefBy(LAUNCH_ACTIVITY)
    controlShape(AccessFlags.PUBLIC.isSet(launchClass.accessFlags), "the main window is inaccessible")
    val onCreate = launchClass.methods.filter { it.origName == "onCreate" && it.origParameterTypes == listOf("Landroid/os/Bundle;") }
        .controlSingle("the main window's start")
    val own = onCreate.controlBody().filter { it.opcode == Opcode.SPUT_OBJECT && it.controlField()?.let { f -> f.origDefiningClass == LAUNCH_ACTIVITY && f.origType == LAUNCH_ACTIVITY } == true }
        .map { it.controlRef()!! }.distinct().controlSingle("the main window's own field")
    val declared = launchClass.fields.filter { it.origString() == own }.controlSingle("the main window's field")
    controlShape(AccessFlags.PUBLIC.isSet(declared.accessFlags) && AccessFlags.STATIC.isSet(declared.accessFlags), "the main window's field is inaccessible")

    // The suggestion strip's sends, each a case of a merged callback that Telegram runs once its own
    // paid-message check has answered. Send runs the callback again through the interface.
    val callback = tgMutableClassDefBy(CALLBACK)
    controlShape(AccessFlags.PUBLIC.isSet(callback.accessFlags) && AccessFlags.INTERFACE.isSet(callback.accessFlags) &&
        callback.methods.any { it.origName == "run" && it.origReturnType == "V" && it.origParameterTypes == listOf(OBJECT) },
        "Telegram's callback is no longer a public interface run with one argument")
    controlShape(strips.isNotEmpty(), "the sticker suggestion strip's send is gone")
    controlShape(strips.map { it.second }.distinct().size == strips.size, "a callback sends from the sticker strip more than once")
    val stripSites = strips.map { (type, wanted, call) ->
        val method = tgMutableClassDefBy(type).methods.single { signature(it) == wanted }
        val top = method.implementation!!.registerCount
        val flow = ControlFlow.of(method)
        for (register in listOf(top - 2, top - 1)) {
            controlShape(!writes(method.controlBody()[0], register) && flow.definitionReaches(0, call, register),
                "${signature(method)} changes its callback or its argument before the strip's send")
        }
        StripSite(method, call, method.freeLocalsAt(NAME, call, 1, highest = 255).single())
    }

    return SendConfirmSite(sticker, gif, voice, video, shape, recorder, videoPaused, pauseVideo,
        header, headerCall, profile, profileCall, startRef, own, stripSites, signature(paidPause), voiceClip, videoClip,
        paidPause, voicePreview, videoPreview, text, join, videoTouch, videoTaps)
}

/**
 * Where [method], a record button's touch handler, sends a round video: each call of the
 * recorder's [entry] that only the instruction before it reaches, with a state every path sets to
 * the literal 1, or to 1 on one path and Plus's stop-for-preview 3 on another. Plus picks between
 * those two with its own preview switch and moves the pick into the state, so a plain move of a
 * literal counts as that literal. Neither a start (state 0) nor a cancel (state 2) is one.
 */
internal fun videoTapSites(method: Method, entry: String): List<Int> {
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val into = Array(body.size) { mutableListOf<Int>() }
    body.indices.forEach { from -> (flow.normal[from] + flow.exceptional[from]).forEach { into[it] += from } }

    // The literals every definition of [register] reaching [at] loads, through plain moves, or null
    // when one path loads something else or nothing.
    fun literals(register: Int, at: Int, depth: Int = 0): Set<Int>? {
        if (depth > 2 || into[at].isEmpty()) return null
        val found = mutableSetOf<Int>()
        val pending = ArrayDeque(into[at])
        val seen = HashSet<Int>()
        while (pending.isNotEmpty()) {
            val i = pending.removeFirst()
            if (!seen.add(i)) continue
            val instruction = body[i]
            if (!writes(instruction, register)) {
                if (into[i].isEmpty()) return null
                pending += into[i]
                continue
            }
            when (instruction.opcode) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> found += (instruction as NarrowLiteralInstruction).narrowLiteral
                Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 ->
                    found += literals((instruction as TwoRegisterInstruction).registerB, i, depth + 1) ?: return null
                else -> return null
            }
        }
        return found
    }

    return body.indices.filter { at ->
        val call = body[at] as? RegisterRangeInstruction
        if (call == null || body[at].opcode != Opcode.INVOKE_INTERFACE_RANGE || body[at].controlRef() != entry) return@filter false
        val states = literals(call.startRegister + 1, at) ?: return@filter false
        into[at] == listOf(at - 1) && 1 in states && states.all { it == 1 || it == 3 }
    }
}

/** Telegram's join of a voice chat: the chat, its invite hash, whether it starts one, a join-as flag, the window, the screen and the account. */
private fun joinShape(params: List<String>) = params.size == 7 && params[0] == CHAT && params[1] == STRING &&
    params[2] == "Z" && params[3] == BOOLEAN && params[4] == ACTIVITY && params[5].inTelegramPackage(FRAGMENT_PACKAGE) &&
    params[6] == ACCOUNT_INSTANCE

/**
 * Where [method] goes on to send the text it holds: right after the `if-eqz` on that text's
 * length, the first length it takes once it has checked the text against the account's length
 * limit, where nothing but that test leads.
 */
internal fun textStarts(method: Method): List<Int> {
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val into = Array(body.size) { mutableListOf<Int>() }
    body.indices.forEach { from -> (flow.normal[from] + flow.exceptional[from]).forEach { into[it] += from } }
    return body.indices.filter { lengthCheck(body[it]) }.mapNotNull { check ->
        val length = (check + 1 until body.size).firstOrNull { body[it].controlRef() == TEXT_LENGTH } ?: return@mapNotNull null
        val result = body.getOrNull(length + 1)
        val test = body.getOrNull(length + 2)
        if (result?.opcode != Opcode.MOVE_RESULT || test?.opcode != Opcode.IF_EQZ) return@mapNotNull null
        if (test.namedRegisters().first() != result.namedRegisters().first()) return@mapNotNull null
        val at = length + 3
        if (into[length + 1] != listOf(length) || into[length + 2] != listOf(length + 1)) return@mapNotNull null
        at.takeIf { it < body.size && into[it] == listOf(it - 1) }
    }
}

/** Whether [instruction] is the chat bar's check of a text against the account's length limit: static, an int, a long, a screen and the text. */
private fun lengthCheck(instruction: Instruction): Boolean {
    if (instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val call = instruction.call() ?: return false
    val params = call.origParameterTypes
    return call.origDefiningClass == ENTER_VIEW && call.origReturnType == "Z" && params.size == 4 && params[0] == "I" &&
        params[1] == "J" && params[2].inTelegramPackage(FRAGMENT_PACKAGE) && params[3] == CHAR_SEQUENCE
}

/**
 * Where [method] goes on with what it read from [field] once it found it there: right after each
 * `if-eqz` on the register a read of the field filled, where nothing but that test leads.
 */
internal fun previewStarts(method: Method, field: String): List<Int> {
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val into = Array(body.size) { mutableListOf<Int>() }
    body.indices.forEach { from -> (flow.normal[from] + flow.exceptional[from]).forEach { into[it] += from } }
    return body.indices.filter { body[it].opcode == Opcode.IGET_OBJECT && body[it].controlRef() == field }
        .mapNotNull { read -> nullTest(body, into, read) }
        .filter { test -> test + 1 < body.size && into[test + 1] == listOf(test) }
        .map { it + 1 }
}

/**
 * The `if-eqz` that tests what instruction [read] just read, within [PREVIEW_TEST] instructions
 * that nothing else jumps into and that leave the register alone, or null.
 */
private fun nullTest(body: List<Instruction>, into: Array<MutableList<Int>>, read: Int): Int? {
    val register = body[read].namedRegisters().first()
    for (at in read + 1..minOf(read + PREVIEW_TEST, body.size - 1)) {
        if (into[at] != listOf(at - 1)) return null
        if (body[at].opcode == Opcode.IF_EQZ && body[at].namedRegisters().first() == register) return at
        if (writes(body[at], register) || !body[at].opcode.canContinue()) return null
    }
    return null
}

/**
 * Whether instruction [at] of [method] is a strip's send: Telegram's sticker send, with the picked
 * sticker and a Long, the paid-message check's answer, cast shortly before it, and the typed emoji
 * cleared with an empty text right after it.
 */
private fun stripSend(method: Method, body: List<Instruction>, at: Int): Boolean {
    val call = body[at].call() ?: return false
    if (call.origDefiningClass != SEND_HELPER || call.origName != "sendSticker") return false
    val before = body.subList(maxOf(0, at - STRIP_BEFORE), at)
    if (listOf(TL_DOCUMENT, LONG).any { type -> before.none { it.opcode == Opcode.CHECK_CAST && it.controlRef() == type } }) return false
    val flow by lazy { ControlFlow.of(method) }
    return (at + 1 until minOf(body.size, at + 1 + STRIP_AFTER)).any { clear ->
        val text = body[clear].namedRegisters().getOrNull(1)
        body[clear].controlRef() == SET_FIELD_TEXT && text != null && body.indices.any { empty ->
            body[empty].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) && body[empty].controlString() == "" &&
                body[empty].namedRegisters().first() == text && flow.definitionReaches(empty, clear, text)
        }
    }
}

/** Whether [instruction] writes [register], alone or as the second half of a wide pair. */
private fun writes(instruction: Instruction, register: Int): Boolean {
    val first = instruction.namedRegisters().firstOrNull() ?: return false
    return instruction.opcode.setsRegister() && first == register || instruction.opcode.setsWideRegister() && first == register - 1
}

/** The method takes a local to borrow at its start, nothing jumps back to its first instruction, and it can be called from outside. */
private fun requireGateable(method: Method, what: String) {
    val words = 1 + method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    controlShape(method.implementation != null && !AccessFlags.ABSTRACT.isSet(method.accessFlags), "$what has no body")
    controlShape(AccessFlags.PUBLIC.isSet(method.accessFlags), "$what is inaccessible")
    controlShape(method.implementation!!.registerCount - words >= 1, "$what has no local register to ask in")
    controlShape(ControlFlow.of(method).normal.none { 0 in it }, "something jumps back to the start of $what")
}

/** The stubs' bodies, which call the methods [site] found, each with the arguments the extension holds. */
internal fun BytecodePatchContext.writeSendConfirmStubs(site: SendConfirmSite) {
    val bar = site.sticker.definingClass
    val panel = site.gif.definingClass
    val chat = site.video.definingClass
    writeStub(SEND_CONFIRM, "launchActivity", 1, "sget-object v0, ${site.launchField}\nreturn-object v0")
    writeStub(SEND_CONFIRM, "resumeSticker", 9, """
        check-cast p0, $bar
        check-cast p1, $DOCUMENT
        check-cast p2, $STRING
        check-cast p4, $SEND_ANIMATION
        invoke-virtual/range {p0 .. p8}, ${signature(site.sticker)}
        return-void
    """)
    writeStub(SEND_CONFIRM, "resumeGif", 10, """
        check-cast p0, $panel
        check-cast p1, $VIEW
        check-cast p3, $STRING
        check-cast p8, $PHOTO_ENTRY
        invoke-virtual/range {p0 .. p9}, ${signature(site.gif)}
        return-void
    """)
    // 13.2's reordered end is named as the build has it: no source descriptor matches its shape.
    writeStub(SEND_CONFIRM, "resumeVoice", 7, """
        check-cast p0, $MEDIA_CONTROLLER
        ${if (site.voice.origParameterTypes == VOICE_TARGET_R8) "invoke-virtual {p0, p1, p3, p2, p4}, ${site.voice}"
            else "invoke-virtual/range {p0 .. p6}, ${signature(site.voice)}"}
        return-void
    """)
    writeStub(SEND_CONFIRM, site.shape.resume, 9, """
        check-cast p0, $chat
        invoke-virtual/range {p0 .. p8}, ${signature(site.video)}
        return-void
    """)
    writeStub(SEND_CONFIRM, "voicePaused", 2, """
        check-cast p0, $MEDIA_CONTROLLER
        invoke-virtual {p0}, $VOICE_PAUSED
        move-result v0
        return v0
    """)
    writeStub(SEND_CONFIRM, "pauseVoice", 2, """
        check-cast p0, $MEDIA_CONTROLLER
        invoke-virtual {p0, p1}, $PAUSE_VOICE
        return-void
    """)
    writeStub(SEND_CONFIRM, "videoPaused", 2, """
        check-cast p0, ${site.recorder}
        invoke-interface {p0}, ${site.videoPaused}
        move-result v0
        return v0
    """)
    writeStub(SEND_CONFIRM, "pauseVideo", 1, """
        check-cast p0, ${site.recorder}
        invoke-interface {p0}, ${site.pauseVideo}
        return-void
    """)
    writeStub(SEND_CONFIRM, "chatBar", 2, """
        instance-of v0, p0, $bar
        return v0
    """)
    val barFields = tgMutableClassDefBy(bar).fields
    for ((name, clip) in listOf("voiceClip" to site.voiceClip, "videoClip" to site.videoClip)) {
        barFields.single { it.origString() == clip }.apply {
            accessFlags = accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv() or AccessFlags.PUBLIC.value
        }
        writeStub(SEND_CONFIRM, name, 2, """
            check-cast p0, $bar
            iget-object v0, p0, $clip
            return-object v0
        """)
    }
    writeStub(SEND_CONFIRM, "videoLength", 3, """
        check-cast p0, $VIDEO_INFO
        iget-wide v0, p0, $VIDEO_INFO->$VIDEO_LENGTH:J
        return-wide v0
    """)
    // Now, with sound, and with Telegram's own paid-message question free to ask, as the send button sends.
    // 13.2 takes the same five as sound, date, flag, stars and the question.
    val words = if (site.barSendMethod.origParameterTypes == BAR_SEND_R8) """
        const/4 v1, 0x1
        const/4 v2, 0x0
        const/4 v3, 0x0
        const-wide/16 v4, 0x0
        const/4 v6, 0x1
    """.trimIndent() else """
        const/4 v1, 0x0
        const/4 v2, 0x1
        const/4 v3, 0x0
        const/4 v4, 0x1
        const-wide/16 v5, 0x0
    """.trimIndent()
    writeStub(SEND_CONFIRM, "sendFromBar", 8, """
        check-cast p0, $bar
        move-object v0, p0
$words
        invoke-virtual/range {v0 .. v6}, ${site.barSend}
        return-void
    """)
    writeStub(SEND_CONFIRM, "startCall", 6, """
        check-cast p0, $USER
        check-cast p3, $ACTIVITY
        check-cast p4, $USER_FULL
        check-cast p5, $ACCOUNT_INSTANCE
        invoke-static/range {p0 .. p5}, ${site.startCall}
        return-void
    """)
    writeStub(SEND_CONFIRM, "resumeStripSticker", 2, """
        check-cast p0, $CALLBACK
        invoke-interface {p0, p1}, $CALLBACK->run($OBJECT)V
        return-void
    """)
    val joinParams = site.join.origParameterTypes
    writeStub(SEND_CONFIRM, "resumeJoin", 7, """
        check-cast p0, $CHAT
        check-cast p1, $STRING
        check-cast p3, $BOOLEAN
        check-cast p4, $ACTIVITY
        check-cast p5, ${joinParams[5]}
        check-cast p6, $ACCOUNT_INSTANCE
        invoke-static/range {p0 .. p6}, ${signature(site.join)}
        return-void
    """)
    writeStub(SEND_CONFIRM, "ongoingCall", 1, """
        invoke-static {}, $VOIP_SERVICE->getSharedInstance()$VOIP_SERVICE
        move-result-object v0
        if-eqz v0, :hush_none
        const/4 v0, 0x1
        return v0
        :hush_none
        const/4 v0, 0x0
        return v0
    """)
    writeStub(SEND_CONFIRM, "chatId", 3, """
        check-cast p0, $CHAT
        iget-wide v0, p0, $CHAT->id:J
        return-wide v0
    """)
    writeStub(SEND_CONFIRM, "channel", 2, """
        check-cast p0, $CHAT
        iget-boolean v0, p0, $CHAT->broadcast:Z
        return v0
    """)
}

private fun signature(m: MethodReference) = m.origString()
