package app.error404rt.patches.anixart

import app.error404rt.patches.shared.Constants.COMPATIBILITY_ANIXART
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val anixartTelemetryPatch = bytecodePatch(
    name = "Remove telemetry",
    description = "Отключает сбор аналитики и телеметрии: AppMetrica, Firebase Analytics, телеметрию просмотров и инициализацию рекламного SDK.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANIXART)

    execute {
        fun stubVoidMethods(classType: String, methodNames: Set<String>? = null): Int {
            val cls = mutableClassDefBy(classType)
            var count = 0
            cls.methods.forEach { method ->
                if (!method.name.startsWith("<") && (methodNames == null || method.name in methodNames) &&
                    method.returnType == "V" && method.implementation != null
                ) {
                    method.addInstructions(0, "return-void")
                    count++
                }
            }
            return count
        }

        // AppMetrica analytics: never activate the SDK and drop every reporting call.
        stubVoidMethods(
            "Lio/appmetrica/analytics/AppMetrica;",
            setOf(
                "activate", "activateReporter", "enableActivityAutoTracking",
                "clearAppEnvironment", "clearErrorEnvironment",
                "reportAdRevenue", "reportAnr", "reportAppOpen", "reportECommerce",
                "reportError", "reportEvent", "reportExternalAdRevenue",
                "reportExternalAttribution", "reportRevenue", "reportUnhandledException",
                "reportUserProfile", "requestDeferredDeeplink",
                "requestDeferredDeeplinkParameters", "requestStartupParams",
                "sendEventsBuffer", "setAdvIdentifiersTracking", "setDataSendingEnabled",
                "setLocation", "setLocationTracking", "setUserProfileID",
                "putAppEnvironmentValue", "putErrorEnvironmentValue",
                "pauseSession", "resumeSession", "initWebViewReporting",
                "registerAnrListener",
            ),
        )

        // Firebase Analytics: do not register the analytics connector component so no
        // measurement client is initialized while Firebase Cloud Messaging keeps working.
        val analyticsRegistrar = mutableClassDefBy(
            "Lcom/google/firebase/analytics/connector/internal/AnalyticsConnectorRegistrar;"
        )
        analyticsRegistrar.methods.firstOrNull { it.name == "getComponents" }?.addInstructions(
            0,
            "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\n" +
                "move-result-object v0\n" +
                "return-object v0",
        )

        // All void methods on the reporter are telemetry entry points or wrappers; names vary by build.
        check(stubVoidMethods("Lcom/swiftsoft/anixartd/utils/analytics/EpisodeTelemetryReporter;") > 0) {
            "No playback telemetry methods found"
        }

        // Yandex Mobile Ads SDK initializer: do not initialize the ads SDK at all.
        val yandexAdsInitializer = mutableClassDefBy(
            "Lcom/yandex/mobile/ads/core/initializer/YandexAdsInitializeProvider;"
        )
        yandexAdsInitializer.methods.firstOrNull { it.name == "onCreate" }?.addInstructions(
            0,
            "const/4 v0, 0x0\n" +
                "return v0",
        )
    }
}
