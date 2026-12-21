package app.focusguard.patches.firefox.bloat

import app.morphe.patcher.Fingerprint

/** Glean's ping upload interface. The glean SDK ships its own keep rules, so it survives R8. */
internal const val PING_UPLOADER = "Lmozilla/telemetry/glean/net/PingUploader;"

/** The upload request type of [PING_UPLOADER]'s upload method. */
internal const val CAPABLE_PING_UPLOAD_REQUEST =
    "Lmozilla/telemetry/glean/net/CapablePingUploadRequest;"

/** Glean's `UploadResult.HttpStatus`, the successful-upload variant. */
internal const val UPLOAD_RESULT_HTTP_STATUS =
    "Lmozilla/telemetry/glean/internal/UploadResult\$HttpStatus;"

/** The Adjust marketing SDK. It ships its own keep rules, so it survives R8. */
internal const val ADJUST = "Lcom/adjust/sdk/Adjust;"

/**
 * Fenix's own settings class. Present under its name in the verified builds; renamed by R8 on
 * builds that obfuscate Fenix, where the component is skipped with a warning.
 */
internal const val FENIX_SETTINGS = "Lorg/mozilla/fenix/utils/Settings;"

/**
 * The AC crash reporter service interface. Renamed by R8 on builds that obfuscate
 * mozilla-components (Firefox 162 on).
 */
internal const val CRASH_REPORTER_SERVICE =
    "Lmozilla/components/lib/crash/service/CrashReporterService;"

/**
 * The AC Sentry crash service. Renamed by R8 on builds that obfuscate mozilla-components
 * (Firefox 162 on).
 */
internal const val SENTRY_SERVICE = "Lmozilla/components/lib/crash/sentry/SentryService;"

/**
 * The WorkManager worker that fetches Nimbus experiments and posts Nimbus messages. Present
 * under its name in the verified builds, kept through the manifest; skipped with a warning when
 * a build renames it.
 */
internal const val MESSAGE_NOTIFICATION_WORKER =
    "Lorg/mozilla/fenix/messaging/MessageNotificationWorker;"

/**
 * The AC provider that fetches sponsored top sites from Mozilla's ad service. Renamed by R8 on
 * builds that obfuscate mozilla-components (Firefox 162 on).
 */
internal const val MAC_TOP_SITES_PROVIDER = "Lmozilla/components/service/mars/MacTopSitesProvider;"

/**
 * The Fenix helper that gates Pocket sponsored stories. Present under its name in the verified
 * builds; skipped with a warning when a build renames it.
 */
internal const val POCKET_STORIES_HELPER =
    "Lorg/mozilla/fenix/home/pocket/ContentRecommendationsFeatureHelper;"

/**
 * The method that submits crash reports to Socorro.
 *
 * In every Firefox build this is `MozillaSocorroService.sendReport` (the only upload path of the
 * Socorro crash service; its `report` overloads all funnel into it), but Firefox 162 renames it
 * with R8. The fingerprint therefore matches the one thing that survives renaming and identifies
 * it beyond doubt: the exact `const-string` of the Socorro submission URL, which only this upload
 * funnel contains (GeckoView's `CrashHandler` uses a different URL with query parameters). The
 * string is compared for equality, so a URL change fails the match instead of hooking the wrong
 * method.
 */
internal object SocorroUploadFingerprint :
    Fingerprint(
        strings = listOf("https://crash-reports.mozilla.com/submit"),
    )
