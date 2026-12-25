package arpit.morphe.patches.mifitness.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.mifitness.shared.Constants.COMPATIBILITY_MIFITNESS
import arpit.morphe.util.requireSideload

/**
 * Disables the app's analytics and telemetry paths at their smali-verified choke points.
 *
 * Standard non-root re-signed sideload installs only (`requireSideload`): the patch is
 * unavailable for root mount installs. Signature-gated Xiaomi system services (account
 * token/profile avatar, system Mi Connect service) remain unavailable under non-root
 * re-signing; the local-core device connection patch is what keeps band Connect
 * working without root.
 *
 * - Firebase Analytics app facade: `report(String, Map)` (all events), `init()`
 *   (prevents `initializeApp` + `setAnalyticsCollectionEnabled(true)` and the privacy
 *   preference listener from the facade) and `setCommonProperty()` (health/demographic
 *   user properties). Firebase Messaging/FCM is unaffected: `PushUtils` initializes
 *   `FirebaseApp` itself (`classes11/.../PushUtils.smali:203`).
 * - Xiaomi OneTrack SDK: `OneTrack.isDisable()` forced `true` stops every OneTrack
 *   upload path, `DfxTrack.initOneTrack()` early return disables the DFX event/FDS
 *   archive pipeline while keeping `DfxTrack.init`'s logger assignment intact, and
 *   `MiWearTrack.init(Context)` early return is optional local hardening that skips
 *   the wrapper's OneTrack instance/crash-hook side effects (`reportEvent` already
 *   returns while `isOneTrackInit` is false).
 * - Sentry: `ExceptionCapture.initExceptionMonitor(Context)` early return skips manual
 *   initialization (auto-init is already off via `io.sentry.auto-init=false`).
 *
 * Three independent boolean options (all default `false` = the behavior above):
 * `keepFirebaseAnalytics` skips the Firebase facade patches, `keepOneTrack` skips the
 * OneTrack/DFX/MiWearTrack hardening, and `keepSentry` skips the Sentry early return.
 *
 * Firebase Crashlytics is handled separately by `disableCrashlyticsPatch`
 * (`analytics/DisableCrashlyticsPatch.kt`).
 */
@Suppress("unused")
val removeAnalyticsPatch = bytecodePatch(
    name = "Remove analytics and telemetry",
    description = "Stops the app's Firebase Analytics event and user-property reporting, " +
        "disables the Xiaomi OneTrack SDK and DFX log upload pipeline, skips the " +
        "MiWearTrack wrapper init (local hardening), and skips Sentry initialization. " +
        "Firebase is still initialized for FCM push; Crashlytics is handled by the " +
        "separate Disable Crashlytics patch. Options keepFirebaseAnalytics, keepOneTrack " +
        "and keepSentry independently skip each group to keep the stock behavior " +
        "(all off by default). For standard non-root re-signed installs only " +
        "(unavailable on root mount installs); signature-gated Xiaomi account and " +
        "system services remain unavailable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MIFITNESS)

    // Standard non-root re-signed sideload only; never offered for root mount installs.
    availability(requireSideload)

    val keepFirebaseAnalytics by booleanOption(
        key = "keepFirebaseAnalytics",
        default = false,
        title = "Keep Firebase Analytics",
        description = "Skip the Firebase Analytics facade patches (report, init, " +
            "setCommonProperty) so the app's Firebase Analytics event and user-property " +
            "reporting stays stock. FCM push still works; Crashlytics is still governed " +
            "by the separate Disable Crashlytics patch. Privacy: sends app usage events " +
            "and health/demographic user properties to Google.",
    )

    val keepOneTrack by booleanOption(
        key = "keepOneTrack",
        default = false,
        title = "Keep Xiaomi OneTrack and DFX telemetry",
        description = "Skip forcing OneTrack.isDisable, the DfxTrack.initOneTrack early " +
            "return and the MiWearTrack.init early return, restoring stock OneTrack " +
            "event tracking and DFX/FDS log uploads. Privacy: sends device and health " +
            "events plus DFX logs to Xiaomi.",
    )

    val keepSentry by booleanOption(
        key = "keepSentry",
        default = false,
        title = "Keep Sentry crash reporting",
        description = "Skip the ExceptionCapture.initExceptionMonitor early return so " +
            "Sentry initializes manually as stock (auto-init remains off via manifest " +
            "io.sentry.auto-init=false). Privacy: sends exception/ANR reports with " +
            "sendDefaultPii=true to Xiaomi's cn/sg Sentry DSNs.",
    )

    execute {
        val keepFirebase = keepFirebaseAnalytics ?: false
        val keepOneTrackTelemetry = keepOneTrack ?: false
        val keepSentryReporting = keepSentry ?: false

        if (!keepFirebase) {
            // Firebase Analytics facade — single dispatch of every app event.
            FirebaseAnalyticsReportFingerprint.method.returnEarly()

            // Firebase Analytics facade init — stops initializeApp/setAnalyticsCollectionEnabled
            // and the privacy preference listener from this class (FCM push initializes Firebase
            // through PushUtils.ensureFirebaseInitialized instead).
            FirebaseAnalyticsInitFingerprint.method.returnEarly()

            // Firebase Analytics facade — PII user-property upload.
            FirebaseAnalyticsSetCommonPropertyFingerprint.method.returnEarly()
        }

        if (!keepOneTrackTelemetry) {
            // Xiaomi OneTrack SDK global disable flag — `.registers 1`, v0 is available.
            OneTrackIsDisableFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )

            // DFX pipeline — skip creating the DFX OneTrack instance/FDS uploads; leave
            // DfxTrack.init() alone so the logger field is still assigned before early returns
            // in reportDfxEvent/reportDfxEventFromFirmware dereference it.
            DfxTrackInitOneTrackFingerprint.method.returnEarly()

            // MiWearTrack wrapper — skip the optional OneTrack instance/crash hook; reportEvent
            // already returns while isOneTrackInit is false.
            MiWearTrackInitFingerprint.method.returnEarly()
        }

        if (!keepSentryReporting) {
            // Sentry manual init — skip DSN/options setup and uncaught/ANR handlers.
            SentryInitExceptionMonitorFingerprint.method.returnEarly()
        }
    }
}
