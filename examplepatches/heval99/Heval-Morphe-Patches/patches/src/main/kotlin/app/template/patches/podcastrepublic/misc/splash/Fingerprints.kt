package app.template.patches.podcastrepublic.misc.splash

import app.morphe.patcher.Fingerprint

// MainPresenter.checkLaunchSplashScreen(context): true when the remote "splash_display_interval"
// has passed since "prefSplashLastLaunchTime" (it then stores the new time). MainActivity.onCreate,
// its only caller, then starts FirstScreenAdsActivity, a full-screen splash that waits for and
// shows a splash interstitial and finishes; it does no setup of its own.
internal object CheckLaunchSplashFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("splash_display_interval", "MainActivityPrefs", "prefSplashLastLaunchTime"),
)
