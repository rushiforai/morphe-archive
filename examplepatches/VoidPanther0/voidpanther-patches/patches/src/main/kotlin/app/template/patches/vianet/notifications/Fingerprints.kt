package app.template.patches.vianet.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/*
 * VianetCustomerFirebaseMessagingService notification builder (`e(Lye/r;)V`).
 * The class is not obfuscated; the method name is R8-renamed, so the fingerprint
 * anchors on the notification-routing literals inside the method.
 */
object FcmPushNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/service/VianetCustomerFirebaseMessagingService;",
    returnType = "V",
    filters = listOf(
        string("redirectToNotification"),
        string("pushnotification"),
    ),
)

/*
 * New-token callback (`d(Ljava/lang/String;)V`) that sends the FCM token to the
 * backend. Anchored on its log strings because the method name is R8-renamed.
 */
object FcmTokenRegistrationFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/service/VianetCustomerFirebaseMessagingService;",
    returnType = "V",
    filters = listOf(
        string("Firebase message new token: "),
        string("Firebase message send to server("),
    ),
)
