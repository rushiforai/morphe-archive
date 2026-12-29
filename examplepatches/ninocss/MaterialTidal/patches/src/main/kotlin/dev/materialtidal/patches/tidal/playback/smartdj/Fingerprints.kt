package dev.materialtidal.patches.tidal.playback.smartdj

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object DefaultAudioSinkSetOutputBufferFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/exoplayer/audio/DefaultAudioSink;",
    name = "setOutputBuffer",
    parameters = listOf("Ljava/nio/ByteBuffer;"),
    returnType = "V",
)

internal object DefaultAudioSinkFlushFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/exoplayer/audio/DefaultAudioSink;",
    name = "flush",
    parameters = emptyList(),
    returnType = "V",
)

internal object DefaultAudioSinkReleaseFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/exoplayer/audio/DefaultAudioSink;",
    name = "release",
    parameters = emptyList(),
    returnType = "V",
)

internal object SmartDjAudioPlayerSwitchFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/player/a;",
    parameters = listOf("Lcom/aspiro/wamp/player/PlaybackType;"),
    returnType = "V",
    custom = { method, _ -> !method.name.startsWith("<") },
)

internal object SmartDjAudioPlayerSingletonFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/player/a\$c;",
    parameters = emptyList(),
    returnType = "Lcom/aspiro/wamp/player/a;",
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object SmartDjCastCredentialsHelperFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/cast/a;",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 1 &&
            !method.name.startsWith("<")
    },
)
