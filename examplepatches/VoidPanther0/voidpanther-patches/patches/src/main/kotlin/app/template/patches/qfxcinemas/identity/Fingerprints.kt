package app.template.patches.qfxcinemas.identity

import app.morphe.patcher.Fingerprint

object OneSignalLoginFingerprint : Fingerprint(
    definingClass = "Lcom/onesignal/OneSignal;",
    name = "login",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

object OneSignalLoginWithJwtFingerprint : Fingerprint(
    definingClass = "Lcom/onesignal/OneSignal;",
    name = "login",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

object OneSignalLogoutFingerprint : Fingerprint(
    definingClass = "Lcom/onesignal/OneSignal;",
    name = "logout",
    returnType = "V",
    parameters = emptyList(),
)
