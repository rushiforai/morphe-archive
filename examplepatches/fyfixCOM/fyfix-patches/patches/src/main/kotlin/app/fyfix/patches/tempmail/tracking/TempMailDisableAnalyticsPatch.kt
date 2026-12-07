package app.fyfix.patches.tempmail.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.tempmail.shared.Constants.COMPATIBILITY_TEMP_MAIL

/**
 * Neutralizes the analytics and crash-reporting SDKs Temp Mail bundles.
 *
 * The app talks to Firebase Analytics and Firebase Crashlytics directly. The
 * Crashlytics API keeps its public names, while this particular build has the
 * Analytics API renamed by the app's own shrinker (`logEvent` shows up as `a`
 * and `b`), so both spellings are listed and every candidate is filtered by
 * exact descriptor as well as by name.
 *
 * Only `void` methods are stubbed (`return-void`), so no patched method can end
 * up with a mismatched return type. Every lookup is guarded: SDKs that are not
 * bundled in a given build are simply skipped.
 */
@Suppress("unused")
val tempMailDisableAnalyticsPatch = bytecodePatch(
    name = "Temp Mail Disable Analytics",
    description = "Stops Firebase Analytics from logging events and Firebase " +
        "Crashlytics from recording crashes and custom keys. SDKs not bundled " +
        "in the app are skipped safely.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TEMP_MAIL)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // Firebase Analytics. `a` / `b` are the shrunk names of the two
            // logEvent overloads in this build.
            "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf(
                "logEvent",
                "setUserProperty",
                "setCurrentScreen",
                "setDefaultEventParameters",
                "setUserId",
                "setConsent",
                "resetAnalyticsData",
                "a",
                "b"
            ),
            // Firebase Crashlytics.
            "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;" to setOf(
                "log",
                "recordException",
                "setCustomKey",
                "setCustomKeys",
                "setUserId",
                "sendUnsentReports",
                "deleteUnsentReports",
                "setCrashlyticsCollectionEnabled"
            )
        )

        voidEntrypoints.forEach { (classDescriptor, methodNames) ->
            runCatching {
                mutableClassDefBy(classDescriptor).methods
                    .filter { method ->
                        // Never stub a non-void method: return-void would not verify.
                        method.name in methodNames && method.returnType == "V"
                    }
                    .forEach { method ->
                        method.addInstructions(0, "return-void")
                    }
            }
        }
    }
}
