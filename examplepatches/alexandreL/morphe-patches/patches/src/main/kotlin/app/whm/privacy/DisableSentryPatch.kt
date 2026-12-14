package app.whm.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.whm.shared.Constants.COMPATIBILITY_WHM

/**
 * `sentry_flutter` initialise le SDK natif depuis Dart via JNI
 * (`package:sentry_flutter/src/native/java/sentry_native_java_init.dart`), qui appelle
 * `SentryAndroid.init(...)`. Toutes les surcharges délèguent à la version à 3 arguments,
 * donc neutraliser celle-ci coupe l'initialisation native : aucun événement n'est capturé
 * ni envoyé au DSN `o4508301980729344.ingest.de.sentry.io`.
 */
object SentryAndroidInitFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryAndroid;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lio/sentry/ILogger;",
        "Lio/sentry/Sentry\$OptionsConfiguration;"
    ),
    isStatic = true
)

@Suppress("unused")
val disableSentryPatch = patch(
    name = "Disable Sentry",
    description = "Empêche l'initialisation du SDK Sentry (crash reporting et télémétrie).",
    default = true
) {
    compatibleWith(COMPATIBILITY_WHM)

    execute {
        SentryAndroidInitFingerprint.method.returnEarly()
    }
}
