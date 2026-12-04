package app.docbt.patched_up.kleinanzeigen.notifications

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val NOTIFICATION_MANAGER_COMPAT = "Landroidx/core/app/NotificationManagerCompat;"

/**
 * True for `NotificationManagerCompat.notify(String tag, int id, Notification)`.
 * The method name is obfuscated by R8 ("a" in 2026.48.1), so only the class and descriptor are used.
 */
internal fun MethodReference.isCompatNotifyWithTag() =
    definingClass == NOTIFICATION_MANAGER_COMPAT &&
        returnType == "V" &&
        parameterTypes.map { it.toString() } ==
        listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;")

internal fun Method.callsCompatNotifyWithTag() =
    implementation?.instructions?.any { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            ((instruction as ReferenceInstruction).reference as MethodReference).isCompatNotifyWithTag()
    } == true

/**
 * App push displayer (2026.48.1: `ebk.core.notifications.displayer.f.a(Context, PushNotification, callback, Continuation)`).
 * Builds and posts every non-2FA, non-Braze app push. The notification tag is the raw server `activity` type
 * (observed on device: tag=SAVED_SEARCH, tag=CONVERSATION).
 *
 * Identified only by stable string literals (channel ids, intent extras), the Context parameter and the
 * NotificationManagerCompat notify call. No obfuscated class or method names.
 */
internal object PushNotificationDisplayerFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(
        "NOTIFICATION_CHANNEL_ID_LOW_PRIO",
        "NOTIFICATION_CHANNEL_ID_DEFAULT",
        "notification_tracking_data",
        "utm_map",
    ),
    custom = { method, _ ->
        method.parameterTypes.size >= 2 &&
            method.parameterTypes.first().toString() == "Landroid/content/Context;" &&
            method.callsCompatNotifyWithTag()
    },
)

/**
 * Braze SDK push display (SDK class names are kept by the app's R8 configuration):
 * `com.braze.push.BrazePushReceiver$Companion.handlePushNotificationPayload(Context, Intent)`.
 * Braze checks POST_NOTIFICATIONS right before posting with tag "appboy_notification".
 */
internal object BrazePushNotificationPayloadFingerprint : Fingerprint(
    definingClass = "Lcom/braze/push/BrazePushReceiver\$Companion;",
    name = "handlePushNotificationPayload",
    strings = listOf("appboy_notification", "android.permission.POST_NOTIFICATIONS"),
)

/**
 * Firebase Messaging entry point `FirebaseMessagingService.handleIntent(Intent)`. Public SDK API, kept by the
 * Firebase consumer R8 rules and therefore stable across app updates. Every FCM message (app pushes, Braze pushes
 * and notification payloads the SDK would display itself in the background) passes through it with its data keys
 * as Intent extras.
 */
internal object FirebaseMessagingHandleIntentFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/messaging/FirebaseMessagingService;",
    name = "handleIntent",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Intent;")
    },
)
