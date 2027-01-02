/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.utils.fix.mediasession

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.youtube.utils.navigation.YOUTUBE_MAIN_ACTIVITY_CLASS_TYPE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val MEDIA_SESSION_OWNER_FEATURE_FLAG = 45857115L

/**
 * 21.42+
 *
 * A/B flag: a player stops the media session only if the session was started by that player.
 */
internal object MediaSessionOwnerFeatureFlagFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        literal(MEDIA_SESSION_OWNER_FEATURE_FLAG)
    )
)

/**
 * Starts the media session shared by all players.
 */
internal object MediaSessionStartFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("MediaSession setActive(true)")
    )
)

/**
 * Stops the media session shared by all players (the parameter is true if the playback is destroyed).
 */
internal object MediaSessionStopFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("MediaSession setActive(false)")
    )
)

/**
 * Stops the background playback: removes the media notification and stops the background player service.
 */
internal object BackgroundPlaybackStopFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // 21.04+ starts with "%s: ".
        string("About to stop background service while in a pending state.", StringComparisonType.ENDS_WITH)
    )
)

/**
 * Identifies the transition state without making it a requirement for the existing stop guard.
 */
internal object BackgroundTransitionStateFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, definingClass = "this", type = "I"),
        opcode(Opcode.IF_NE, location = MatchAfterWithin(4)),
        string("About to stop background service while in a pending state.", StringComparisonType.ENDS_WITH)
    )
)

internal object BackgroundPlaybackToForegroundFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "bindService",
            parameters = listOf("Landroid/content/Intent;", "Landroid/content/ServiceConnection;", "I"),
            returnType = "Z"
        ),
        // The native eligibility check, then the playing and app visibility checks.
        methodCall(definingClass = "this", parameters = listOf(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN, definingClass = "this", type = "Z", location = MatchAfterImmediately()
        ),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z", location = MatchAfterImmediately()),
        // 21.45+ can defer promotion under a lock after this branch, before the actual foreground call.
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately())
    )
)

internal fun backgroundPlaybackPrepareFingerprint(eligibility: MethodReference, promote: MethodReference) =
    Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        returnType = "V",
        parameters = listOf(),
        filters = listOf(
            methodCall(reference = eligibility),
            // 21.13 adds a feature flag and a second eligibility check before promotion.
            methodCall(reference = promote, location = MatchAfterWithin(10))
        )
    )

internal fun backgroundPlaybackConstructorFingerprint(transitionState: FieldReference) = Fingerprint(
    name = "<init>",
    filters = listOf(
        opcode(Opcode.CONST_4),
        fieldAccess(opcode = Opcode.IPUT, reference = transitionState, location = MatchAfterImmediately())
    )
)

// The complete stop also resets the player's playing flag. Only reuse the two service cleanup calls.
internal object BackgroundServiceCleanupFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT, definingClass = "this", type = "I"),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT, definingClass = "this", returnType = "V",
            location = MatchAfterImmediately()
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL, definingClass = "this", returnType = "V",
            parameters = listOf(), location = MatchAfterImmediately()
        )
    )
)

internal fun unbindServiceFingerprint(name: String) = Fingerprint(
    name = name,
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Context;", name = "stopService"),
        methodCall(definingClass = "Landroid/content/Context;", name = "unbindService")
    )
)

internal fun pictureInPictureChangedFingerprint(parameters: List<String>) = Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY_CLASS_TYPE,
    name = "onPictureInPictureModeChanged",
    returnType = "V",
    parameters = parameters
)

internal fun backgroundServiceConnectedFingerprint(visibility: FieldReference) = Fingerprint(
    name = "onServiceConnected",
    parameters = listOf("Landroid/content/ComponentName;", "Landroid/os/IBinder;"),
    returnType = "V",
    filters = listOf(
        string("onServiceConnected called for player service, but the service shouldn't be started."),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, reference = visibility)
    )
)

internal fun alternatePromotionFingerprint(
    transition: FieldReference,
    visibility: FieldReference,
    eligibility: MethodReference
) = Fingerprint(
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, reference = transition),
        opcode(Opcode.CONST_4, location = MatchAfterImmediately()),
        opcode(Opcode.IF_NE, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, reference = visibility),
        methodCall(reference = eligibility)
    )
)

internal fun serviceActionFingerprint(action: String) = Fingerprint(
    filters = listOf(string("com.google.android.libraries.youtube.player.background.service.$action"))
)

internal object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY_CLASS_TYPE,
    name = "onResume",
    returnType = "V",
    parameters = listOf()
)

internal object MediaSessionActiveCheckFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this"),
        methodCall(returnType = "Z", parameters = listOf()),
        string("MediaSession setActive(true)")
    )
)

internal object MediaSessionConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_DIRECT, definingClass = "Ljava/lang/Object;", name = "<init>")
    )
)

internal object MediaSessionOwnerChangedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("MediaSession owner changed: %s -> %s"),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Ljava/lang/Object;")
    )
)

internal object MainActivityOnPauseFingerprint : Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY_CLASS_TYPE,
    name = "onPause",
    returnType = "V",
    parameters = listOf()
)

internal object MainActivityOnStopFingerprint : Fingerprint(
    definingClass = YOUTUBE_MAIN_ACTIVITY_CLASS_TYPE,
    name = "onStop",
    returnType = "V",
    parameters = listOf()
)

/**
 * Method of the player that starts the media session.
 */
internal fun playerMediaSessionStartFingerprint(sessionClass: String, startMethodName: String) = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = sessionClass,
            name = startMethodName,
            parameters = listOf(),
            returnType = "V"
        )
    )
)

/**
 * Every method that calls a method of the media session or of the background playback.
 * Use with [Fingerprint.matchAll].
 */
internal fun methodCallFingerprint(
    definingClass: String,
    methodName: String,
    parameters: List<String>
) = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = definingClass,
            name = methodName,
            parameters = parameters,
            returnType = "V"
        )
    )
)
