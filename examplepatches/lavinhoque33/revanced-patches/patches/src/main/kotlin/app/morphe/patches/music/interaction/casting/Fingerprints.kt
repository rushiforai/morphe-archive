/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.music.interaction.casting

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val AUDIO_TRACK = "Landroid/media/AudioTrack;"
private const val MEDIA_SESSION = "Landroid/media/session/MediaSession;"
private const val EXTENSION_NAMESPACE = "Lapp/morphe/extension/"

private object MediaRouteButtonControllerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("MediaRouteButtonController", StringComparisonType.ENDS_WITH)),
)

/** Updates the availability shared by the native Cast buttons. */
internal object MediaRouteButtonControllerUpdateFingerprint : Fingerprint(
    classFingerprint = MediaRouteButtonControllerFingerprint,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        // MediaRouter.isRouteAvailable(selector, flags)
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", "I"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        fieldAccess(
            definingClass = "this",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
            location = MatchAfterImmediately(),
        ),
    ),
)

/** The shared click target for opening the native route picker or the connected Cast controller. */
internal object MdxMediaRouteButtonPerformClickFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/mdx/mediaroute/MdxMediaRouteButton;",
    name = "performClick",
    returnType = "Z",
    parameters = emptyList(),
)

/** Identifies the native player sink rather than the notification or other AudioTrack users. */
internal object AudioSinkWriteFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = AUDIO_TRACK,
            name = "write",
            parameters = listOf("Ljava/nio/ByteBuffer;", "I", "I"),
            returnType = "I",
        ),
    ),
)

internal object AudioSinkSetVolumeFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = AUDIO_TRACK, name = "setVolume", parameters = listOf("F"), returnType = "I"),
    ),
)

// Scope these to AndroidX's native publishing methods, not extension-created sessions or lyric nudges.
internal object CastingMetadataFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/MediaMetadataCompat;"),
    filters = listOf(
        methodCall(
            definingClass = MEDIA_SESSION,
            name = "setMetadata",
            parameters = listOf("Landroid/media/MediaMetadata;"),
            returnType = "V",
        ),
    ),
)

internal object CastingPlaybackStateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/session/PlaybackStateCompat;"),
    filters = listOf(
        methodCall(
            definingClass = MEDIA_SESSION,
            name = "setPlaybackState",
            parameters = listOf("Landroid/media/session/PlaybackState;"),
            returnType = "V",
        ),
    ),
)

// Native playback routing moved out of MediaSessionCompat in newer releases. Match the calls rather than their
// owners, but do not redirect the extension's own platform calls back into its wrappers.
internal object NativePlaybackToRemoteFingerprint : Fingerprint(
    custom = { _, owner -> !owner.type.startsWith(EXTENSION_NAMESPACE) },
    filters = listOf(
        methodCall(
            definingClass = MEDIA_SESSION,
            name = "setPlaybackToRemote",
            parameters = listOf("Landroid/media/VolumeProvider;"),
            returnType = "V",
        ),
    ),
)

internal object NativePlaybackToLocalFingerprint : Fingerprint(
    custom = { _, owner -> !owner.type.startsWith(EXTENSION_NAMESPACE) },
    filters = listOf(
        methodCall(
            definingClass = MEDIA_SESSION,
            name = "setPlaybackToLocal",
            parameters = listOf("Landroid/media/AudioAttributes;"),
            returnType = "V",
        ),
    ),
)
