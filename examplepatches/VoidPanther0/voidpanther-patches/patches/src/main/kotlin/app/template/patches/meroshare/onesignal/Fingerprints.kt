package app.template.patches.meroshare.onesignal

import app.morphe.patcher.Fingerprint

/*
 * OneSignal SDK entry points called from AppController.onCreate().
 * Both are stable public SDK methods.
 */
object OneSignalInitWithContextFingerprint : Fingerprint(
    definingClass = "Lcom/onesignal/OneSignal;",
    name = "initWithContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

object OneSignalSetAppIdFingerprint : Fingerprint(
    definingClass = "Lcom/onesignal/OneSignal;",
    name = "setAppId",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/*
 * In-app message prompt display. No-opping prevents local prompt UI.
 */
object ShowMultiplePromptsFingerprint : Fingerprint(
    definingClass = "Lcom/onesignal/OSInAppMessageController;",
    name = "showMultiplePrompts",
    returnType = "V",
    parameters = listOf("Lcom/onesignal/OSInAppMessageInternal;", "Ljava/util/List;"),
)
