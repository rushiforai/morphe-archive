package app.southstar21.patches.youtubemusic.misc.notification

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * The media session controller's method that builds the playback state's custom buttons: it
 * asks for the list of buttons, then turns each one that is switched on into a CustomAction.
 * Its error messages come from the support library's CustomAction builder, inlined here.
 */
internal object CustomActionsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf(),
    strings = listOf(
        "You must specify an action to build a CustomAction",
        "You must specify an icon resource id to build a CustomAction",
    ),
)

/** The support library's MediaSessionCompat setMetadata: the one call to MediaSession.setMetadata. */
internal object SessionMetadataFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/support/v4/media/MediaMetadataCompat;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/media/session/MediaSession;", name = "setMetadata"),
    ),
)

/**
 * The playback notification's builder: it sets the delete intent (this action) and the album
 * art as the large icon, read from the player with a ()Bitmap call.
 */
internal object PlaybackNotificationFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("com.google.android.libraries.youtube.player.action.controller_notification_delete"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.returnType == "Landroid/graphics/Bitmap;" && reference.parameterTypes.isEmpty()
        } == true
    },
)

/** The player's event for its Stats for nerds, with the formats it turned to: video, audio, text. */
internal object FormatChangeFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("currentVideoFormat=", " currentAudioFormat="),
)
