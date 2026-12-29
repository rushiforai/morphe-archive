package app.yair.patches.runcam.offline

import app.morphe.patcher.Fingerprint

private const val URL_LAUNCHER = "Lio/flutter/plugins/urllauncher/UrlLauncher;"

/** url_launcher plugin: "can this link be opened?" */
object CanLaunchUrlFingerprint : Fingerprint(
    definingClass = URL_LAUNCHER,
    name = "canLaunchUrl",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Ljava/lang/String;"),
)

/** url_launcher plugin: opens a link in another app (browser, Facebook...). */
object LaunchUrlFingerprint : Fingerprint(
    definingClass = URL_LAUNCHER,
    name = "launchUrl",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
)

/** url_launcher plugin: opens a link inside the app (a built-in browser screen). */
object OpenUrlInAppFingerprint : Fingerprint(
    definingClass = URL_LAUNCHER,
    name = "openUrlInApp",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Boolean;", "L", "L"),
)

/** The app's only Android screen, which hosts all the Flutter screens. */
object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/runcam/runcam/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
