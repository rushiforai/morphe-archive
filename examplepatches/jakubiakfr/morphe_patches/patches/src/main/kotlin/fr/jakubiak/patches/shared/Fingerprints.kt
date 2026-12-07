package fr.jakubiak.patches.shared

import app.morphe.patcher.Fingerprint

/** Qt's own class, called from native code, so its names are not obfuscated. */
object QtOpenUrlFingerprint : Fingerprint(
    definingClass = "Lorg/qtproject/qt/android/QtNative;",
    name = "openURL",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
)
