package app.stationtv.patches.shared

import app.morphe.patcher.Fingerprint

private const val COMMON = "Ljp/pixela/px02/stationtv/common/"
private const val CUSTOM = "Ljp/pixela/px02/stationtv/localtuner/custom/"
private const val FULL = "Ljp/pixela/px02/stationtv/localtuner/full/"
private const val SERVICE = "Ljp/co/pixela/px02/AirTunerService/common/"

object BaseActivityDisableScreenCaptureFingerprint : Fingerprint(
    definingClass = "${COMMON}BaseActivity;",
    name = "disableScreenCapture",
    returnType = "V"
)

object BaseListActivityDisableScreenCaptureFingerprint : Fingerprint(
    definingClass = "${COMMON}BaseListActivity;",
    name = "disableScreenCapture",
    returnType = "V"
)

object IsExternalDisplayConnectedFingerprint : Fingerprint(
    definingClass = "${CUSTOM}PxDisplayManager;",
    name = "isExternalDisplayConnected",
    returnType = "Z"
)

object CheckPlayingMusicWhileWatchingTVFingerprint : Fingerprint(
    definingClass = "${FULL}LTScreenActivity;",
    name = "checkPlayingMusicWhileWatchingTV",
    parameters = listOf("Z"),
    returnType = "Z"
)

object IsEnablePlayingMusicWhileWatchingTVFingerprint : Fingerprint(
    definingClass = "${COMMON}AppUtility;",
    name = "isEnablePlayingMusicWhileWatchingTV",
    returnType = "Z"
)

object SendLogToEventHubSendFingerprint : Fingerprint(
    definingClass = "${CUSTOM}SendLogToEventHub;",
    name = "send",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V"
)

object ViewingPointRequestFingerprint : Fingerprint(
    definingClass = "${CUSTOM}ViewingPointApiClient;",
    name = "requestViewingPoint",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "[Ljava/lang/Integer;"
    )
)

object ViewingPointClientRequestFingerprint : Fingerprint(
    definingClass = "${CUSTOM}ViewingPointApiClient;",
    name = "request",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "[Ljava/lang/Integer;"
    ),
    returnType = "Z"
)

object GetEnableGGuideCooperationFingerprint : Fingerprint(
    definingClass = "${FULL}AppGeneralSetting;",
    name = "getEnableGGuideCooperation",
    returnType = "Z"
)





object LoggerIsLoggableFingerprint : Fingerprint(
    definingClass = "Ljp/pixela/px02/stationtv/commonLib/android/log/Logger;",
    name = "isLoggable",
    parameters = listOf("I"),
    returnType = "Z"
)

object ReservationReceiverOnReceiveFingerprint : Fingerprint(
    definingClass = "${FULL}services/reservation/receivers/ReservationReceiver;",
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V"
)
