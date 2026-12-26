package app.template.patches.myworldlink.notification

import app.morphe.patcher.Fingerprint

/*
 * App notification receivers. Names are stable app-defined Android entry points.
 */
object FcmDisplayInterceptorOnReceiveFingerprint : Fingerprint(
    definingClass = "Lnp/com/worldlink/worldlinkapp/notification/FcmDisplayInterceptor;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)

object NotificationHandlerOnReceiveFingerprint : Fingerprint(
    definingClass = "Lnp/com/worldlink/worldlinkapp/notification/NotificationHandler;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)
