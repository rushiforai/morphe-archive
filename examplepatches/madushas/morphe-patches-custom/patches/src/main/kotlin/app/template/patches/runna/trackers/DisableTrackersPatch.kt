package app.template.patches.runna.trackers

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.template.patches.runna.RunnaKeys
import app.template.patches.runna.settings.RUNNA_HOOKS
import app.template.patches.runna.settings.markRunnaStatus
import app.template.patches.runna.settings.runnaSettingsPatch
import app.template.patches.runna.settings.wrapWithGate
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA

/**
 * Stops the five startup SDKs from initialising, each behind its own runtime
 * switch (hushgram-style: the wrappers are installed for all of them, the
 * switches decide per SDK at runtime).
 *
 * - `Embrace.start(Context)` — the APM SDK's startup entry, called from
 *   `MainApplication.onCreate` before anything else. The un-started SDK no-ops
 *   every later `logX` call with a warning.
 * - `IterableApi` init (`I.I0(Context)`, R8-renamed) — marketing messaging.
 * - `RNSentryModule.initNativeSdk` — the JS `Sentry.init()` bridge; resolved
 *   with null so the JS init completes without the native SDK.
 * - `RNAppsFlyerModule.initSdkWithCallBack` — the JS success callback fires with
 *   no arguments so the init resolves without the SDK starting.
 * - `MixpanelReactNativeModule.initialize` — resolved with null.
 *
 * Intercom is deliberately NOT disabled: it backs the Support tab (verified
 * on-device). Intercom EVENT tracking has its own switch under Privacy.
 */
@Suppress("unused")
val disableTrackersPatch = bytecodePatch(
    name = "Disable startup trackers",
    description = "Installs runtime switches for the five startup SDKs: Embrace (APM), " +
        "Iterable (marketing), AppsFlyer (attribution), Mixpanel (analytics) and the " +
        "Sentry bridge. All off by default — configure them in Morphe settings > " +
        "Startup trackers.",
    default = true,
) {
    category("Trackers")
    compatibleWith(COMPATIBILITY_RUNNA)
    dependsOn(runnaSettingsPatch)

    execute {
        val embraceClass = mutableClassDefBy("Lio/embrace/android/embracesdk/Embrace;")
        embraceClass.wrapWithGate(
            "start",
            listOf("Landroid/content/Context;"),
            "$RUNNA_HOOKS->disableEmbrace()Z",
            "return-void",
        )
        markRunnaStatus(RunnaKeys.EMBRACE)

        val iterableClass = mutableClassDefBy("Lcom/iterable/iterableapi/I;")
        iterableClass.wrapWithGate(
            "I0",
            listOf("Landroid/content/Context;"),
            "$RUNNA_HOOKS->disableIterable()Z",
            "return-void",
        )
        markRunnaStatus(RunnaKeys.ITERABLE)

        val sentryClass = mutableClassDefBy("Lio/sentry/react/RNSentryModule;")
        sentryClass.wrapWithGate(
            "initNativeSdk",
            listOf(
                "Lcom/facebook/react/bridge/ReadableMap;",
                "Lcom/facebook/react/bridge/Promise;",
            ),
            "$RUNNA_HOOKS->disableSentry()Z",
            """
            const/4 v1, 0x0
            invoke-interface {p2, v1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
            return-void
            """.trimIndent(),
        )
        markRunnaStatus(RunnaKeys.SENTRY)

        val appsFlyerClass = mutableClassDefBy("Lcom/appsflyer/reactnative/RNAppsFlyerModule;")
        appsFlyerClass.wrapWithGate(
            "initSdkWithCallBack",
            listOf(
                "Lcom/facebook/react/bridge/ReadableMap;",
                "Lcom/facebook/react/bridge/Callback;",
                "Lcom/facebook/react/bridge/Callback;",
            ),
            "$RUNNA_HOOKS->disableAppsFlyer()Z",
            """
            const/4 v1, 0x0
            new-array v1, v1, [Ljava/lang/Object;
            invoke-interface {p2, v1}, Lcom/facebook/react/bridge/Callback;->invoke([Ljava/lang/Object;)V
            return-void
            """.trimIndent(),
        )
        markRunnaStatus(RunnaKeys.APPSFLYER)

        val mixpanelClass = mutableClassDefBy("Lcom/mixpanel/reactnative/MixpanelReactNativeModule;")
        mixpanelClass.wrapWithGate(
            "initialize",
            listOf(
                "Ljava/lang/String;",
                "Z",
                "Z",
                "Lcom/facebook/react/bridge/ReadableMap;",
                "Ljava/lang/String;",
                "Z",
                "Lcom/facebook/react/bridge/Promise;",
            ),
            "$RUNNA_HOOKS->disableMixpanel()Z",
            """
            const/4 v1, 0x0
            invoke-interface {p7, v1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
            return-void
            """.trimIndent(),
        )
        markRunnaStatus(RunnaKeys.MIXPANEL)
    }
}
