package app.template.patches.wsj.misc.telemetry

import app.morphe.patcher.Fingerprint

private const val REPORTERS = "Lcom/dowjones/analytics/reporters/"

// Each analytics or crash SDK sits behind its own reporter, which the app's consent layer (one
// Hilt-provided com.dowjones.consent.component.*Component per SDK) starts through
// ConsentCompliance.initialize(granted). The reporters are kept classes; each declares exactly one
// initialize(Z)V, the ConsentCompliance implementation. With false every reporter takes the app's own
// "consent declined" path: the SDK is not started, or collection is switched off.
internal open class ConsentInitializeFingerprint(reporter: String) : Fingerprint(
    definingClass = reporter,
    name = "initialize",
    returnType = "V",
    parameters = listOf("Z"),
)

// AdobeComponent: Adobe Analytics (false = applyConsentDenied, Adobe's privacy opt-out).
internal object AdobeInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}AdobeAnalyticsReporter;")

// AppsFlyerComponent: attribution (false = AppsFlyerLib is never started, or is stopped).
internal object AppsFlyerInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}AppsFlyerAnalyticsReporter;")

// ComscoreComponent: audience measurement (false = Analytics.start is skipped).
internal object ComscoreInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}ComscoreAnalyticsReporter;")

// HeartbeatComponent: Adobe media (video) heartbeat tracking (false = tracking flag off).
internal object HeartbeatInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}HeartbeatReporter;")

// ParselyComponent: content analytics (false = ParselyTracker is never initialised).
internal object ParselyInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}ParselyAnalyticsReporter;")

// PermutiveComponent: audience profiling for articles, video and the advertising-ID alias.
internal object PermutiveInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}PermutiveAnalyticsReporter;")
internal object PermutiveVideoInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}PermutiveVideoAnalyticsReporter;")
internal object PermutiveAaidAliasInitializeFingerprint :
    ConsentInitializeFingerprint("Lcom/dowjones/analytics/mediator/PermutiveAaidAliasProvider;")

// SnowplowComponent: event tracking (false = applyConsentDenied).
internal object SnowplowInitializeFingerprint : ConsentInitializeFingerprint("${REPORTERS}SnowplowAnalyticsReporter;")

// Firebase*Component: collection switched off through the SDKs' own setters.
internal object FirebaseAnalyticsInitializeFingerprint :
    ConsentInitializeFingerprint("${REPORTERS}firebase/FirebaseAnalyticsReporter;")
internal object FirebaseCrashlyticsInitializeFingerprint :
    ConsentInitializeFingerprint("${REPORTERS}firebase/FirebaseCrashlyticsReporter;")
internal object FirebasePerformanceInitializeFingerprint :
    ConsentInitializeFingerprint("${REPORTERS}firebase/FirebasePerformanceAnalyticsReporter;")
internal object FirebaseIndexingInitializeFingerprint :
    ConsentInitializeFingerprint("${REPORTERS}firebase/FirebaseIndexingAnalyticsReporter;")

internal val consentInitializeFingerprints: List<ConsentInitializeFingerprint> = listOf(
    AdobeInitializeFingerprint,
    AppsFlyerInitializeFingerprint,
    ComscoreInitializeFingerprint,
    HeartbeatInitializeFingerprint,
    ParselyInitializeFingerprint,
    PermutiveInitializeFingerprint,
    PermutiveVideoInitializeFingerprint,
    PermutiveAaidAliasInitializeFingerprint,
    SnowplowInitializeFingerprint,
    FirebaseAnalyticsInitializeFingerprint,
    FirebaseCrashlyticsInitializeFingerprint,
    FirebasePerformanceInitializeFingerprint,
    FirebaseIndexingInitializeFingerprint,
)
