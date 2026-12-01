/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.tarot.misc.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * MainActivity option change handler: for the "crashreports" option it calls
 * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(nativeWithCrashs())`.
 */
internal object CrashReportsOptionFingerprint : Fingerprint(
    definingClass = "Lcom/eryodsoft/android/cards/common/MainActivity;",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;"),
    filters = listOf(
        string("crashreports"),
        methodCall(
            smali = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;->" +
                "setCrashlyticsCollectionEnabled(Z)V",
        ),
    ),
)
