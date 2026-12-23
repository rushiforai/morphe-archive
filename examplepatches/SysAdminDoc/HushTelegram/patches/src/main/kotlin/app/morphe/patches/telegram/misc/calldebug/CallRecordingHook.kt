/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.calldebug

import app.morphe.util.names.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.branchTarget
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.refusedByVerifier
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origInterfaces
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull

internal const val CALL_RECORDER = "$EXTENSION_PACKAGE/misc/CallRecorder;"
/** Telegram's own choice between Android's audio and the phone's native kind (OpenSL ES), asked as each call starts. */
internal const val CALL_AUDIO_DEVICE = "Lorg/telegram/messenger/voip/CallAudioDevice;"
/** The static helper added to each engine's recorder, which reads its private fields for the hook. */
internal const val CALL_AUDIO_HELPER = "hushCallAudio"
internal const val AUDIO_RECORD = "Landroid/media/AudioRecord;"
internal const val AUDIO_TRACK = "Landroid/media/AudioTrack;"
internal const val BYTE_BUFFER = "Ljava/nio/ByteBuffer;"
internal const val RECORDED_NATIVE = "dataIsRecorded"
internal val CALL_RECORDER_RECORDED = listOf(AUDIO_RECORD, BYTE_BUFFER, "I")
internal val CALL_RECORDER_PLAYED = listOf(AUDIO_TRACK, BYTE_BUFFER, "I")
internal const val CALL_RECORD_BUTTON = "$EXTENSION_PACKAGE/misc/CallRecordButton;"
internal const val VIEW = "Landroid/view/View;"
internal const val CALL_STATE_LISTENER = "Lorg/telegram/messenger/voip/VoIPService\$StateListener;"
internal const val PHONE_CALL = "Lorg/telegram/tgnet/tl/TL_phone\$PhoneCall;"
/** VoIPFragment logs this, so it's how the call screen is found once R8 has renamed it. */
internal const val CALL_SCREEN_STRING = "self-muted"
internal const val CHAT_CALL = "Lorg/telegram/messenger/ChatObject\$Call;"
internal const val LINEAR_LAYOUT = "Landroid/widget/LinearLayout;"
private const val LAYOUT_PARAMS = "Landroid/view/ViewGroup\$LayoutParams;"
/** Gravity.TOP | Gravity.RIGHT, where the voice chat screen pins its row of buttons. */
private const val TOP_RIGHT = 53
private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val TRACK_WRITE_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
private val RECORDED_CALLS = setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)
private val SWITCHES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)

/**
 * Each WebRTC audio engine Telegram ships gets its own pair of taps: the microphone block on its
 * way to WebRTC and the other side's block on its way to the speaker. Since 13.4 only the newer
 * engine is left; the older one (org.webrtc.voiceengine) is gone from the app.
 */
internal enum class CallAudioEngine(private val root: String, private val prefix: String, val label: String) {
    NEWER("Lorg/webrtc/audio/", "modern", "newer");

    val record get() = "${root}WebRtcAudioRecord;"
    /** Since 13.4 the recorder's thread hands each block to WebRTC itself, through the generated JNI bridge. */
    val recordThread get() = "${root}WebRtcAudioRecord\$AudioRecordThread;"
    val natives get() = "${root}WebRtcAudioRecord\$Natives;"
    val playout get() = "${root}WebRtcAudioTrack\$AudioTrackThread;"
    val recorded get() = "${prefix}Recorded"
    val played get() = "${prefix}Played"
}

/**
 * Where one engine is tapped. [recordMethod] hands WebRTC each recorded block through a call at
 * [recordIndex], with the recorder in [recorder] and the block's length in [bytes]. [playMethod]
 * hands the speaker each block through `AudioTrack.write` at [playIndex].
 */
internal class CallAudioTap(
    val engine: CallAudioEngine,
    val recordMethod: MutableMethod,
    val recordIndex: Int,
    val recorder: Int,
    val bytes: Int,
    val helper: MutableMethod,
    val playMethod: MutableMethod,
    val playIndex: Int,
    val track: Int,
    val buffer: Int,
    val size: Int,
) {
    val recordCode get() = "invoke-static {v$recorder, v$bytes}, ${engine.record}->$CALL_AUDIO_HELPER(${engine.record}I)V"
    val playCode get() = "invoke-static {v$track, v$buffer, v$size}, $CALL_RECORDER->${engine.played}" +
        "(${CALL_RECORDER_PLAYED.joinToString("")})V"
}

/** The engines that can be tapped, and why each of the others can't. Nothing is edited here. */
internal class CallAudioPlan(val taps: List<CallAudioTap>, val missing: Map<CallAudioEngine, String>)

internal class CallAudioMissing(reason: String) : Exception(reason)

internal fun missingCallAudio(reason: String): Nothing = throw CallAudioMissing(reason)

internal fun BytecodePatchContext.resolveCallAudio(): CallAudioPlan {
    val taps = mutableListOf<CallAudioTap>()
    val missing = linkedMapOf<CallAudioEngine, String>()
    for (engine in CallAudioEngine.entries) {
        try {
            taps += callAudioTap(engine)
        } catch (why: CallAudioMissing) {
            missing[engine] = why.message.orEmpty()
        }
    }
    return CallAudioPlan(taps, missing)
}

/** Adds each engine's helper and both taps. Every tap was already assembled on a copy. */
internal fun BytecodePatchContext.applyCallAudio(plan: CallAudioPlan) {
    for (tap in plan.taps) {
        tgMutableClassDefBy(tap.engine.record).methods.add(tap.helper)
        tap.recordMethod.addInstructions(tap.recordIndex, tap.recordCode)
        tap.playMethod.addInstructions(tap.playIndex, tap.playCode)
    }
}

/**
 * Where Telegram settles on the audio a call uses: `CallAudioDevice.getMode`, right before it gets
 * the choice in [mode] ready. On the native kind libtmessages reads the microphone and plays the
 * other side itself, past every tap, so the extension answers for a call it has to hear.
 */
internal class CallAudioDeviceHook(val method: MutableMethod, val index: Int, val mode: Int) {
    val code get() = "invoke-static {v$mode}, $CALL_RECORDER->audioDevice(I)I\nmove-result v$mode"
}

/** The choice's hook, or why there isn't one. Nothing is edited here. */
internal class CallAudioDevicePlan(val hook: CallAudioDeviceHook?, val missing: String?)

internal fun BytecodePatchContext.resolveCallAudioDevice(): CallAudioDevicePlan = try {
    CallAudioDevicePlan(callAudioDeviceHook(), null)
} catch (why: CallAudioMissing) {
    CallAudioDevicePlan(null, why.message.orEmpty())
}

/** Adds the choice's hook, already assembled on a copy. Answers whether there was one. */
internal fun applyCallAudioDevice(plan: CallAudioDevicePlan): Boolean {
    val hook = plan.hook ?: return false
    hook.method.addInstructionsAtControlFlowLabel(hook.index, hook.code)
    return true
}

private fun BytecodePatchContext.callAudioDeviceHook(): CallAudioDeviceHook {
    val owner = tgMutableClassDefByOrNull(CALL_AUDIO_DEVICE) ?: missingCallAudio("Telegram's choice of call audio is gone")
    val choose = owner.methods.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.origName == "getMode" &&
        it.origReturnType == "I" && it.origParameterTypes == listOf("I") } ?: missingCallAudio("Telegram's choice of call audio changed")
    val body = choose.body()
    val ready = body.indices.filter { body[it].call()?.let { call -> call.origDefiningClass == CALL_AUDIO_DEVICE &&
        call.origName == "prepare" && call.origReturnType == "I" && call.origParameterTypes == listOf("I") } == true }
    if (ready.size != 1) missingCallAudio("Telegram gets its choice of call audio ready in ${ready.size} places")
    val index = ready.single()
    val mode = body[index].namedRegisters().single()
    val result = body.getOrNull(index + 1)
    // What prepare answers is the method's own answer, so the choice handed to it is the one that counts.
    if (mode > 15 || result?.opcode != Opcode.MOVE_RESULT || body.getOrNull(index + 2)?.opcode != Opcode.RETURN ||
        body[index + 2].namedRegisters() != result.namedRegisters()) missingCallAudio("Telegram's choice of call audio changed")
    val hook = CallAudioDeviceHook(choose, index, mode)
    // With logging off Telegram jumps straight here, so the hook takes over the label.
    try {
        MutableMethod(ImmutableMethod.of(choose)).addInstructionsAtControlFlowLabel(index, hook.code)
    } catch (refused: Exception) {
        missingCallAudio("the choice of call audio doesn't assemble: ${refused.message}")
    }
    return hook
}

private fun BytecodePatchContext.callAudioTap(engine: CallAudioEngine): CallAudioTap {
    val record = tgMutableClassDefByOrNull(engine.record) ?: missingCallAudio("the ${engine.label} engine's recorder is gone")
    val recordThread = tgMutableClassDefByOrNull(engine.recordThread) ?: missingCallAudio("the ${engine.label} engine's recorder thread is gone")
    val sites = recordThread.methods.flatMap { method ->
        val body = method.body()
        body.indices.filter { body[it].call()?.let { call ->
            call.origDefiningClass == engine.natives && call.origName == RECORDED_NATIVE
        } == true }.map { method to it }
    }
    if (sites.size != 1) missingCallAudio("the ${engine.label} engine hands recorded audio to WebRTC from ${sites.size} places")
    val (recordMethod, recordIndex) = sites.single()
    val handOver = recordMethod.getInstruction(recordIndex)
    val types = handOver.call()!!.origParameterTypes
    val ints = types.withIndex().filter { it.value == "I" }
    if (handOver.opcode !in RECORDED_CALLS || ints.size != 1) {
        missingCallAudio("the ${engine.label} engine's recorded audio no longer goes to WebRTC with its length")
    }
    val recorders = types.withIndex().filter { it.value == record.origType }
    if (recorders.size != 1) missingCallAudio("the ${engine.label} engine's recorded audio no longer goes to WebRTC with its recorder")
    val handed = handOver.namedRegisters()
    // The bridge comes first, then each parameter, two registers for a long.
    fun handedAt(parameter: Int) = handed[1 + types.take(parameter).sumOf { width(it) }]
    val recorder = handedAt(recorders.single().index)
    val bytes = handedAt(ints.single().index)
    if (recorder > 15 || bytes > 15) missingCallAudio("the ${engine.label} engine's recorder moved to registers a hook can't reach")
    if (recordMethod.jumpedOnto(recordIndex)) missingCallAudio("a branch now lands on the ${engine.label} engine's recorded audio")

    for ((name, type) in listOf("audioRecord" to AUDIO_RECORD, "byteBuffer" to BYTE_BUFFER)) {
        val found = record.fields.filter { it.origName == name && it.origType == type && !AccessFlags.STATIC.isSet(it.accessFlags) }
        if (found.size != 1) missingCallAudio("the ${engine.label} engine's recorder has no $name")
    }
    if (record.methods.any { it.origName == CALL_AUDIO_HELPER }) missingCallAudio("the ${engine.label} engine's recorder is already tapped")
    val helper = recordHelper(engine)

    val thread = tgMutableClassDefByOrNull(engine.playout) ?: missingCallAudio("the ${engine.label} engine's speaker thread is gone")
    val writes = thread.methods.flatMap { method ->
        val body = method.body()
        body.indices.filter { body[it].trackWrite() }.map { method to it }
    }
    if (writes.size != 1) missingCallAudio("the ${engine.label} engine plays call audio from ${writes.size} places")
    val (playMethod, playIndex) = writes.single()
    val (track, buffer, size) = playMethod.getInstruction(playIndex).namedRegisters()
    if (maxOf(track, buffer, size) > 15) missingCallAudio("the ${engine.label} engine's speaker moved to registers a hook can't reach")
    if (playMethod.jumpedOnto(playIndex)) missingCallAudio("a branch now lands on the ${engine.label} engine's speaker write")

    val tap = CallAudioTap(engine, recordMethod, recordIndex, recorder, bytes, helper, playMethod, playIndex, track, buffer, size)
    // Assembled on copies, so a snippet the compiler refuses leaves the app untouched.
    try {
        MutableMethod(ImmutableMethod.of(recordMethod)).addInstructions(recordIndex, tap.recordCode)
        MutableMethod(ImmutableMethod.of(playMethod)).addInstructions(playIndex, tap.playCode)
    } catch (refused: Exception) {
        missingCallAudio("the ${engine.label} engine's taps don't assemble: ${refused.message}")
    }
    return tap
}

/**
 * `hushCallAudio(recorder, bytes)`: the recorder's AudioRecord and buffer are private, so a
 * static method of the recorder itself reads them and passes them on to the extension. It's
 * package-private because the recorder's thread, a class of its own, calls it.
 */
private fun BytecodePatchContext.recordHelper(engine: CallAudioEngine): MutableMethod {
    val type = engine.record
    val helper = ImmutableMethod(
        type,
        CALL_AUDIO_HELPER,
        listOf(ImmutableMethodParameter(type, null, null), ImmutableMethodParameter("I", null, null)),
        "V",
        AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable()
    try {
        helper.addInstructions(
            0,
            """
                iget-object v0, p0, $type->audioRecord:$AUDIO_RECORD
                iget-object v1, p0, $type->byteBuffer:$BYTE_BUFFER
                invoke-static {v0, v1, p1}, $CALL_RECORDER->${engine.recorded}(${CALL_RECORDER_RECORDED.joinToString("")})V
                return-void
            """,
        )
    } catch (refused: Exception) {
        missingCallAudio("the ${engine.label} engine's recorder helper doesn't assemble: ${refused.message}")
    }
    // ART verifies the whole class when it loads, and a refused helper would take WebRTC's recorder down with it.
    val refusals = try {
        refusedByVerifier(helper, { tgClassDefByOrNull(it)?.superclass },
            { tgClassDefByOrNull(it)?.let { found -> AccessFlags.INTERFACE.isSet(found.accessFlags) } })
    } catch (unreadable: IllegalArgumentException) {
        listOf("its body can't be checked: ${unreadable.message}")
    }
    if (refusals.isNotEmpty()) missingCallAudio("the ${engine.label} engine's recorder helper would fail Android's verifier: ${refusals.joinToString("; ")}")
    return helper
}

/**
 * Where the call screen gets its record button: in VoIPFragment's static `show`, which builds the
 * screen's view (createView is inlined there) and then adds it to the call window, the method's last
 * one-argument `addView`. [screen] holds that view.
 */
internal class CallRecordButtonHook(val method: MutableMethod, val index: Int, val screen: Int) {
    val code get() = "invoke-static/range {v$screen .. v$screen}, $CALL_RECORD_BUTTON->attach($VIEW)V"
}

/** The button's hook, or why the call screen can't take one. Nothing is edited here. */
internal class CallRecordButtonPlan(val hook: CallRecordButtonHook?, val missing: String?)

internal fun BytecodePatchContext.resolveCallRecordButton(): CallRecordButtonPlan = try {
    CallRecordButtonPlan(callRecordButtonHook(), null)
} catch (why: CallAudioMissing) {
    CallRecordButtonPlan(null, why.message.orEmpty())
}

/** Adds the button's hook, already assembled on a copy. Answers whether there was one. */
internal fun applyCallRecordButton(plan: CallRecordButtonPlan): Boolean {
    val hook = plan.hook ?: return false
    hook.method.addInstructionsAtControlFlowLabel(hook.index, hook.code)
    return true
}

private fun BytecodePatchContext.callRecordButtonHook(): CallRecordButtonHook {
    val screens = classDefsMentioning(Mention.string(CALL_SCREEN_STRING)).filter { classDef ->
        CALL_STATE_LISTENER in classDef.origInterfaces && classDef.methods.any { it.showsCallScreen() }
    }
    if (screens.size != 1) missingCallAudio("the call screen is ${screens.size} classes")
    val show = tgMutableClassDefBy(screens.single()).methods.singleOrNull { it.showsCallScreen() }
        ?: missingCallAudio("the call screen is shown from more than one place")
    val body = show.body()
    val video = body.indices.lastOrNull { body[it].readsVideoFlag() } ?: missingCallAudio("the call screen no longer checks for a video call")
    val adds = body.indices.filter { it > video && body[it].addsOneView() }
    if (adds.size != 1) missingCallAudio("the call screen joins its window from ${adds.size} places")
    val index = adds.single()
    val screen = body[index].namedRegisters()[1]
    val hook = CallRecordButtonHook(show, index, screen)
    // Without a call service Telegram jumps straight to the add, so the hook takes over its label.
    try {
        MutableMethod(ImmutableMethod.of(show)).addInstructionsAtControlFlowLabel(index, hook.code)
    } catch (refused: Exception) {
        missingCallAudio("the call screen's record button doesn't assemble: ${refused.message}")
    }
    return hook
}

/**
 * Where the voice chat and live stream screen gets its record button: in GroupCallActivity's
 * constructor, right before the row of top right buttons, a LinearLayout made there, joins the
 * screen pinned to its top right corner. [row] holds that row.
 */
internal class VoiceChatRecordButtonHook(val method: MutableMethod, val index: Int, val row: Int) {
    val code get() = "invoke-static/range {v$row .. v$row}, $CALL_RECORD_BUTTON->attachRow($VIEW)V"
}

/** The voice chat button's hook, or why that screen can't take one. Nothing is edited here. */
internal class VoiceChatRecordButtonPlan(val hook: VoiceChatRecordButtonHook?, val missing: String?)

internal fun BytecodePatchContext.resolveVoiceChatRecordButton(): VoiceChatRecordButtonPlan = try {
    VoiceChatRecordButtonPlan(voiceChatRecordButtonHook(), null)
} catch (why: CallAudioMissing) {
    VoiceChatRecordButtonPlan(null, why.message.orEmpty())
}

/** Adds the voice chat button's hook, already assembled on a copy. Answers whether there was one. */
internal fun applyVoiceChatRecordButton(plan: VoiceChatRecordButtonPlan): Boolean {
    val hook = plan.hook ?: return false
    hook.method.addInstructionsAtControlFlowLabel(hook.index, hook.code)
    return true
}

/** GroupCallActivity's constructor, which builds the whole voice chat screen, its menu included. */
internal fun BytecodePatchContext.voiceChatConstructor(): MutableMethod {
    // Since 13.4 a second dialog is built from a group call too, but only GroupCallActivity pins a row of buttons top right.
    val screens = classDefsMentioning(Mention.type(LINEAR_LAYOUT)).filter { classDef ->
        CALL_STATE_LISTENER in classDef.origInterfaces && classDef.methods.any { it.buildsVoiceChat() && it.pinsTopRightRow() }
    }
    if (screens.size != 1) missingCallAudio("the voice chat screen is ${screens.size} classes")
    return tgMutableClassDefBy(screens.single()).methods.singleOrNull { it.buildsVoiceChat() }
        ?: missingCallAudio("the voice chat screen is built in more than one way")
}

private fun BytecodePatchContext.voiceChatRecordButtonHook(): VoiceChatRecordButtonHook {
    val build = voiceChatConstructor()
    val body = build.body()
    val adds = body.indices.filter { body.addsTopRightRow(it) }
    if (adds.size != 1) missingCallAudio("the voice chat screen pins ${adds.size} rows of buttons top right")
    val index = adds.single()
    val hook = VoiceChatRecordButtonHook(build, index, body[index].namedRegisters()[1])
    try {
        MutableMethod(ImmutableMethod.of(build)).addInstructionsAtControlFlowLabel(index, hook.code)
    } catch (refused: Exception) {
        missingCallAudio("the voice chat screen's record button doesn't assemble: ${refused.message}")
    }
    return hook
}

/** GroupCallActivity's constructor, the one that takes the call it shows. */
private fun Method.buildsVoiceChat() = name == "<init>" && CHAT_CALL in origParameterTypes

private fun Method.pinsTopRightRow() = body().let { body -> body.indices.any { body.addsTopRightRow(it) } }

/**
 * Whether [at] adds a row of buttons made in this method to another view, pinned top right: a
 * LinearLayout turned horizontal or vertical there and given views of its own before it's added.
 */
private fun List<Instruction>.addsTopRightRow(at: Int): Boolean {
    val add = this[at]
    if (add.opcode != Opcode.INVOKE_VIRTUAL || add.call()?.let { call ->
            call.origName == "addView" && call.origReturnType == "V" &&
                call.parameterTypes.map { it.toString() } == listOf(VIEW, LAYOUT_PARAMS)
        } != true) return false
    val (_, row, params) = add.namedRegisters()
    val made = lastWrite(at, row) ?: return false
    if (this[made].opcode != Opcode.NEW_INSTANCE || (this[made] as ReferenceInstruction).reference.toString() != LINEAR_LAYOUT) return false
    val built = subList(made + 1, at)
    if (built.none { it.call()?.origName == "setOrientation" && it.namedRegisters().firstOrNull() == row }) return false
    if (built.none { it.addsOneOf(row) }) return false
    // The params come from a helper handed the gravity, as LayoutHelper.createFrame is.
    val result = lastWrite(at, params)?.takeIf { this[it].opcode == Opcode.MOVE_RESULT_OBJECT } ?: return false
    val helper = this.getOrNull(result - 1)?.takeIf { it.opcode in STATIC_CALLS } ?: return false
    return helper.namedRegisters().any { register ->
        lastWrite(result - 1, register)?.let { (this[it] as? NarrowLiteralInstruction)?.narrowLiteral } == TOP_RIGHT
    }
}

private fun Instruction.addsOneOf(row: Int) = opcode == Opcode.INVOKE_VIRTUAL && call()?.origName == "addView" &&
    namedRegisters().firstOrNull() == row

/** The closest instruction before [at] that writes [register], in straight-line order. */
internal fun List<Instruction>.lastWrite(at: Int, register: Int): Int? =
    (at - 1 downTo 0).firstOrNull { this[it].writes(register) }

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val destination = namedRegisters().firstOrNull() ?: return false
    return destination == register || opcode.setsWideRegister() && destination + 1 == register
}

private fun Method.showsCallScreen() = AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
    parameterTypes.map { it.toString() } == listOf("Landroid/app/Activity;", "I")

private fun Instruction.readsVideoFlag() = opcode == Opcode.IGET_BOOLEAN &&
    ((this as ReferenceInstruction).reference as? FieldReference)?.let { field ->
        field.origDefiningClass == PHONE_CALL && field.origName == "video" && field.origType == "Z"
    } == true

private fun Instruction.addsOneView() = opcode == Opcode.INVOKE_VIRTUAL && call()?.let { call ->
    call.origDefiningClass == "Landroid/view/ViewGroup;" && call.origName == "addView" && call.origReturnType == "V" &&
        call.parameterTypes.map { it.toString() } == listOf(VIEW)
} == true

internal fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun Instruction.trackWrite() = opcode in TRACK_WRITE_CALLS && call()?.let { call ->
    call.origDefiningClass == AUDIO_TRACK && call.origName == "write" && call.origReturnType == "I" &&
        call.parameterTypes.map { it.toString() } == listOf(BYTE_BUFFER, "I", "I")
} == true

private fun width(type: CharSequence) = if (type.toString() == "J" || type.toString() == "D") 2 else 1

/**
 * Whether anything but falling through reaches [index]: a branch, a switch arm or a handler. An
 * instruction put in front of it would be skipped on that path, since a jump keeps its target.
 */
internal fun Method.jumpedOnto(index: Int): Boolean {
    val flow = try {
        ControlFlow.of(this)
    } catch (unreadable: IllegalArgumentException) {
        return true
    }
    if (flow.exceptional.any { index in it }) return true
    return flow.normal.indices.any { from ->
        index in flow.normal[from] && (from != index - 1 || flow.instructions[from].let { before ->
            before is OffsetInstruction && (before.opcode in SWITCHES ||
                flow.instructions.branchTarget(from) { missingCallAudio(it) } == index)
        })
    }
}
