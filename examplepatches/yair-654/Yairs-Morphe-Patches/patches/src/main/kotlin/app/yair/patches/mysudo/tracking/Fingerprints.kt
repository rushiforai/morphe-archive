package app.yair.patches.mysudo.tracking

import app.morphe.patcher.Fingerprint

/** Braze: makes its settings (API key and server). Braze isn't started when this returns null. */
object BuildBrazeConfigFingerprint : Fingerprint(
    definingClass = "Lcom/anonyome/mysudo/applicationkit/engagement/internal/g;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    strings = listOf("Unable to build the provider configuration"),
)

/** Turns Firebase Crashlytics on or off. Called with the switch from Settings > Privacy. */
object SetCrashReportsFingerprint : Fingerprint(
    definingClass = "Lcom/anonyome/mysudo/features/privacy/crashreporting/a;",
    name = "c",
    returnType = "V",
    parameters = listOf("Z"),
)

/** Crashlytics asks Google for its settings at every app start, even when it's off, and sends details of the phone. */
object CrashlyticsRequestFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf(),
    strings = listOf("GET Request URL: ", "FirebaseCrashlytics"),
)

private const val INSTALL_CAPTURE = "Lcom/anonyome/mysudo/features/attribution/a;"
private const val INSTALL_SENDER = "Lcom/anonyome/mysudo/features/attribution/e;"

/** Install tracking: remembers which ad or link the app was opened from. */
object CaptureLinkFingerprint : Fingerprint(
    definingClass = INSTALL_CAPTURE,
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/net/Uri;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

/** Install tracking: asks the Play Store which ad or link led to the install. */
object CaptureInstallFingerprint : Fingerprint(
    definingClass = INSTALL_CAPTURE,
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

/** Install tracking: sends the above to MySudo, at app start and each time the app is opened. */
object SendInstallAtStartFingerprint : Fingerprint(
    definingClass = INSTALL_SENDER,
    name = "c",
    returnType = "V",
    parameters = listOf("L"),
)

object SendInstallOnOpenFingerprint : Fingerprint(
    definingClass = INSTALL_SENDER,
    name = "b",
    returnType = "V",
    parameters = listOf(),
)

/** Twilio (phone calls): the switch for its call statistics, "Insights". */
object EnableVoiceInsightsFingerprint : Fingerprint(
    definingClass = "Lcom/twilio/voice/Voice;",
    name = "enableInsights",
    returnType = "V",
    parameters = listOf("Z"),
)

/** Twilio (phone calls): sends one statistics message. Some of them ignore the switch. */
object PublishVoiceEventFingerprint : Fingerprint(
    definingClass = "Lcom/twilio/voice/EventPublisher;",
    name = "publish",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

/** Twilio (video calls): hands the call's settings to its native code. */
object CreateVideoOptionsFingerprint : Fingerprint(
    definingClass = "Lcom/twilio/video/ConnectOptions;",
    name = "createNativeConnectOptionsBuilder",
    returnType = "J",
    parameters = listOf(),
)
