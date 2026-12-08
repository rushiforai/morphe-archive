package dev.hyzor.patches.duolingo.misc.tracking

import app.morphe.patcher.Fingerprint

/**
 * `SentryAndroid.init(Context, ILogger, OptionsConfiguration)V` — the base overload every
 * `SentryAndroid.init` convenience funnels into (`io.sentry.Sentry.init` + the Android
 * integrations).
 *
 * Sentry is Duolingo's crash/error reporter, performance tracer and **session replay**
 * backend (`io.sentry.android.core`, `com.duolingo.data.sentry.replay`); the app wires its
 * DSN, sample rates and replay options through `nr.configure(...)` and calls `init` from a
 * coroutine in `fn20`. Returning early leaves Sentry uninitialised, and the SDK's disabled
 * scopes make every app-side `Sentry.*` call (`addBreadcrumb`, `configureScope`,
 * `getExtendedAppStartSpan`, `replay`) a safe no-op. Crash reporting then falls back to the
 * Play Console's own ANR/vitals data.
 */
object SentryAndroidInitFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryAndroid;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lio/sentry/ILogger;",
        "Lio/sentry/Sentry\$OptionsConfiguration;",
    ),
)

/**
 * `AdjustInstance.initSdk(AdjustConfig)V` — the Adjust SDK's bootstrap.
 *
 * Adjust is the install/attribution tracker (app token `13rwqporryqo`, invite-attribution
 * listener in `com.duolingo.core.adjust.a`); the app's only bootstrap call site is the
 * coroutine state machine `u10` (`jadx` fails to decompile that method — this anchor was
 * resolved in smali). With `initSdk` returning early no activity handler is ever created, so
 * `Adjust.trackAdRevenue`, attribution reads and every session/background event become the
 * SDK's `checkActivityHandler` no-ops. The manifest half additionally disables Adjust's
 * auto-init content provider.
 */
object AdjustInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/AdjustInstance;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)
