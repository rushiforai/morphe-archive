/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.feedmute

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val TT_VIDEO_ENGINE = "Lcom/ss/ttvideoengine/TTVideoEngine;"
internal const val SIM_AUDIO_CHECK_START =
    "Lcom/ss/android/ugc/aweme/player/sdk/audio/SimAudioFocusManager\$checkStart\$1;"
internal const val PLAYER_CONTROLLER = "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;"
internal const val PLAYED_AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
internal const val AUDIO_MANAGER = "Landroid/media/AudioManager;"
internal const val AUDIO_LISTENER = "Landroid/media/AudioManager\$OnAudioFocusChangeListener;"
internal const val FOCUS_CONTEXT = "Landroid/content/Context;"

/**
 * The feed player's engine starting: PineDrama's TTVideoEngine subclass that logs as
 * "MTTVideoEngine" (48.2.3 `LX/0WRP;`). Its play() keeps its real name and opens with the call to
 * TTVideoEngine's own, which tells it from the other play() methods carrying the same log tag.
 */
internal object FeedEnginePlayFingerprint : Fingerprint(
    name = "play",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("MTTVideoEngine"),
    custom = { method, _ ->
        method.implementation?.instructions?.firstOrNull()?.let {
            it.opcode == Opcode.INVOKE_SUPER &&
                (it as ReferenceInstruction).reference.toString() == "$TT_VIDEO_ENGINE->play()V"
        } == true
    },
)

/**
 * The engine's setIsMute, by its log line (48.2.3 `LX/0WDR;->LJII(Z)V`). The one to call is
 * TTVideoEngine's public forwarder to it.
 */
internal object EngineSetIsMuteFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("setIsMute:%s"),
)

/**
 * SimAudioFocusManager's request, keyed by the player session asking (48.2.3
 * `LX/0V1t;->LJII(Object, LX/0V1z;, Handler)V`): the key, the session's listener, and a Handler.
 */
internal object SimAudioFocusRequestFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("SimAudioFocusManager"),
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.parameterTypes.first().toString() == "Ljava/lang/Object;" &&
            method.parameterTypes.last().toString() == "Landroid/os/Handler;"
    },
)

/**
 * A player session's give-up of that focus (48.2.3 `LX/0Wa0;->LIZJ()V`), the one method with the
 * manager's log tag that builds its checkStart callback.
 */
internal object SimAudioSessionAbandonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("SimAudioFocusManager"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE &&
                (it as ReferenceInstruction).reference.toString() == SIM_AUDIO_CHECK_START
        } == true
    },
)

/**
 * PlayerController's play, the one that logs "resumePlay, initialStartTimeMs:" (48.2.3
 * `b3(Aweme, int, boolean, boolean)String`). Its name and parameter order move between builds and
 * its log line doesn't.
 */
internal object PlayerPlayFingerprint : Fingerprint(
    definingClass = PLAYER_CONTROLLER,
    returnType = "Ljava/lang/String;",
    strings = listOf("resumePlay, initialStartTimeMs:"),
    custom = { method, _ -> method.parameterTypes.count { it.toString() == PLAYED_AWEME } == 1 },
)

/**
 * The p-register of the one Aweme parameter: past `this` in p0 when the method has one, and past
 * every parameter before it, wide ones twice.
 */
internal fun Method.awemeParameterRegister(): Int {
    val parameters = parameterTypes.map(CharSequence::toString)
    val index = parameters.indexOf(PLAYED_AWEME)
    check(index >= 0) { "Mute feed videos: the play method takes no Aweme." }
    val receiver = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return receiver + parameters.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }
}

/**
 * The page focus helper's give-up: an instance `(Context)V` that abandons focus, through the
 * platform call or the static wrapper R8 outlines it into (the manager in front of the listener).
 * Either call lets the patcher's member index pick the few classes to look at.
 */
internal object AbandonAudioFocusFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(FOCUS_CONTEXT),
    filters = listOf(
        anyInstruction(
            methodCall(name = "abandonAudioFocus"),
            methodCall(parameters = listOf(AUDIO_MANAGER, AUDIO_LISTENER), returnType = "I"),
        ),
    ),
    custom = { method, _ -> method.name != "<init>" && !AccessFlags.STATIC.isSet(method.accessFlags) },
)
