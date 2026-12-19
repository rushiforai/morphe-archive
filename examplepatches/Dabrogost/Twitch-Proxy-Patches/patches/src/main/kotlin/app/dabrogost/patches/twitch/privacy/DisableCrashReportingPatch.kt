package app.dabrogost.patches.twitch.privacy

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private val CRASHLYTICS_VOID_METHODS = setOf(
    "recordException",
    "log",
    "sendUnsentReports",
    "setUserId",
    "setCustomKey",
    "setCustomKeys",
)

private val RN_SENTRY_VOID_METHODS = setOf(
    "addBreadcrumb",
    "enableNativeFramesTracking",
    "startShakeDetection",
)

@Suppress("unused")
val disableCrashReportingPatch = bytecodePatch(
    name = "Disable Bugsnag / crash reporting",
    description = "Disables crash and telemetry reporting SDKs (Sentry, Firebase Crashlytics, Crashlytics NDK, and Bugsnag if present) and blocks crash-report network uploads.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        enableGqlFilterFlag("isDisableCrashReportingEnabled")

        var patchedCount = 0

        // 1. Disable Sentry (primary native + React Native crash reporter in Twitch 32.x).
        val sentryClass = mutableClassDefByOrNull("Lio/sentry/Sentry;")
        if (sentryClass != null) {
            sentryClass.methods
                .filter { it.implementation != null && it.name == "init" && it.returnType == "V" }
                .forEach { method ->
                    replaceMethodBody(
                        targetClass = sentryClass,
                        method = method,
                        localsCount = 0,
                        smaliBody = "return-void",
                    )
                    patchedCount++
                }
            sentryClass.methods
                .firstOrNull { it.implementation != null && it.name == "isEnabled" && it.returnType == "Z" }
                ?.let { method ->
                    replaceMethodBody(
                        targetClass = sentryClass,
                        method = method,
                        localsCount = 1,
                        smaliBody = """
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                    )
                    patchedCount++
                }
        }

        val sentryAndroidClass = mutableClassDefByOrNull("Lio/sentry/android/core/SentryAndroid;")
        if (sentryAndroidClass != null) {
            sentryAndroidClass.methods
                .filter { it.implementation != null && it.name == "init" && it.returnType == "V" }
                .forEach { method ->
                    replaceMethodBody(
                        targetClass = sentryAndroidClass,
                        method = method,
                        localsCount = 0,
                        smaliBody = "return-void",
                    )
                    patchedCount++
                }
        }

        val rnSentryClass = mutableClassDefByOrNull("Lio/sentry/react/RNSentryModuleImpl;")
        if (rnSentryClass != null) {
            rnSentryClass.methods
                .firstOrNull { m ->
                    m.implementation != null &&
                        m.name == "initNativeSdk" &&
                        m.parameters.size == 2 &&
                        m.parameters[1].type == "Lcom/facebook/react/bridge/Promise;" &&
                        m.returnType == "V"
                }
                ?.let { method ->
                    replaceMethodBody(
                        targetClass = rnSentryClass,
                        method = method,
                        localsCount = 1,
                        smaliBody = """
                            if-eqz p2, :done
                            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                            invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                            :done
                            return-void
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            rnSentryClass.methods
                .firstOrNull { m ->
                    m.implementation != null &&
                        m.name == "captureEnvelope" &&
                        m.parameters.size == 3 &&
                        m.parameters[2].type == "Lcom/facebook/react/bridge/Promise;" &&
                        m.returnType == "V"
                }
                ?.let { method ->
                    replaceMethodBody(
                        targetClass = rnSentryClass,
                        method = method,
                        localsCount = 1,
                        smaliBody = """
                            if-eqz p3, :done
                            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                            invoke-interface {p3, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                            :done
                            return-void
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            rnSentryClass.methods
                .filter { it.implementation != null && it.returnType == "V" && it.name in RN_SENTRY_VOID_METHODS }
                .forEach { method ->
                    replaceMethodBody(
                        targetClass = rnSentryClass,
                        method = method,
                        localsCount = 0,
                        smaliBody = "return-void",
                    )
                    patchedCount++
                }
        }

        // 2. Disable Firebase Crashlytics + Crashlytics NDK native signal handlers.
        val crashlyticsClass = mutableClassDefByOrNull("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;")
        if (crashlyticsClass != null) {
            crashlyticsClass.methods
                .firstOrNull { m ->
                    m.implementation != null &&
                        m.name == "setCrashlyticsCollectionEnabled" &&
                        m.parameters.size == 1 &&
                        m.parameters[0].type == "Z"
                }
                ?.let { method ->
                    method.addInstructions(0, "const/4 p1, 0x0")
                    patchedCount++
                }
            crashlyticsClass.methods
                .firstOrNull { m ->
                    m.implementation != null &&
                        m.name == "setCrashlyticsCollectionEnabled" &&
                        m.parameters.size == 1 &&
                        m.parameters[0].type == "Ljava/lang/Boolean;"
                }
                ?.let { method ->
                    method.addInstructions(0, "sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
                    patchedCount++
                }
            crashlyticsClass.methods
                .filter { m ->
                    m.implementation != null &&
                        (m.name == "isCrashlyticsCollectionEnabled" || m.name == "didCrashOnPreviousExecution") &&
                        m.returnType == "Z"
                }
                .forEach { method ->
                    replaceMethodBody(
                        targetClass = crashlyticsClass,
                        method = method,
                        localsCount = 1,
                        smaliBody = """
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            crashlyticsClass.methods
                .filter { it.implementation != null && it.returnType == "V" && it.name in CRASHLYTICS_VOID_METHODS }
                .forEach { method ->
                    replaceMethodBody(
                        targetClass = crashlyticsClass,
                        method = method,
                        localsCount = 0,
                        smaliBody = "return-void",
                    )
                    patchedCount++
                }
        }

        val crashlyticsNdkClass = mutableClassDefByOrNull(
            "Lcom/google/firebase/crashlytics/ndk/FirebaseCrashlyticsNdk;",
        )
        if (crashlyticsNdkClass != null) {
            crashlyticsNdkClass.methods
                .filter { m ->
                    m.implementation != null &&
                        m.returnType == "V" &&
                        (m.name == "installSignalHandler" || m.name == "prepareNativeSession")
                }
                .forEach { method ->
                    replaceMethodBody(
                        targetClass = crashlyticsNdkClass,
                        method = method,
                        localsCount = 0,
                        smaliBody = "return-void",
                    )
                    patchedCount++
                }
        }

        // 3. Disable Bugsnag if present in the target APK.
        val bugsnagClass = mutableClassDefByOrNull("Lcom/bugsnag/android/Bugsnag;")
        if (bugsnagClass != null) {
            bugsnagClass.methods
                .filter { m ->
                    m.implementation != null &&
                        m.returnType == "V" &&
                        (m.name == "notify" || m.name == "leaveBreadcrumb")
                }
                .forEach { method ->
                    replaceMethodBody(
                        targetClass = bugsnagClass,
                        method = method,
                        localsCount = 0,
                        smaliBody = "return-void",
                    )
                    patchedCount++
                }
        }

        if (patchedCount == 0) {
            throw PatchException("Failed to patch any crash reporting SDK methods")
        }
    }
}
