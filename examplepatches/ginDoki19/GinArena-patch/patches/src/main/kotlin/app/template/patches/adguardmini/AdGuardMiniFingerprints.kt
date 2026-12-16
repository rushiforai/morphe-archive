package app.template.patches.adguardmini

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * AdGuard Mini 3.1.1 fingerprints.
 *
 * Verified instruction-by-instruction against the official
 * adguard-mini-3.1.1.apk
 * (SHA-256 ab9a435296bed150cfde6246d2d05c1b07e55d40ac1c928d9a16684c551e2d8c,
 * GitHub release AdguardTeam/ContentBlocker v3.1.1).
 *
 * 3.1.1 obfuscated-name map (R8 renames these every release):
 *   LicenseKeyStatus          LB/b      companion LB/b$a
 *   MobileLicenseType         LB/c      companion LB/c$a
 *   MobileStatus              LB/d      companion LB/d$a
 *   MobileStatusResponse      LB/e      companion LB/e$a
 *   SubscriptionStatus        LB/h$c    companion LB/h$c$a
 *   SubscriptionPeriod        LB/h$b
 *   SubscriptionStatusResponse LB/h
 *   ActivationSource          Lz/a      {License, Trial}
 *   CheckLicenseActivationState LP/d$c
 *   LicenseActivationState    Lz/m2$e
 *   PromoFragment state handler LO/n$m   (display enum LO/n$h)
 *   LicenseNotificationAssistant LI/a
 *   CrashReportingSettings    LL/w      (implements LL/v)
 *   TelemetrySettings         LL/w0     (implements LL/v0)
 *
 * Anchors that survive re-obfuscation — R8 cannot strip them:
 *   - wire protocol strings of the license enums ("MAX_COMPUTERS_EXCEED",
 *     "BONUS", "FREE", "PastDue", "Monthly", ...)
 *   - kotlinx JSON keys of MobileStatusResponse ("license_max_devices_count", ...)
 *   - constructor parameter shapes
 *
 * Every companion / constructor fingerprint is cross-checked at patch time
 * against its string-anchored sibling enum (assertEnumConstants + forgeFactory
 * in AdGuardMiniLicenseForgePatch.kt), so a wholesale rename of 3.1.2 fails
 * loudly at the exact anchor instead of silently forging the wrong class.
 */

// ---------------------------------------------------------------------------
// License response enums + their string->enum companion factories.
// Forging the factory makes every parsed / locally-built model Premium.
// ---------------------------------------------------------------------------

/** LicenseKeyStatus enum (LB/b) — anchors on its unique wire names. */
internal val LicenseKeyStatusEnum = Fingerprint(strings = listOf("MAX_COMPUTERS_EXCEED", "NOT_EXISTS"))

/** `LicenseKeyStatus.a(String)` — the companion factory the mod early-returns. */
internal val LicenseKeyStatusFactory = Fingerprint(
    definingClass = "LB/b\$a;",
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
)

/** MobileLicenseType enum (LB/c). */
internal val MobileLicenseTypeEnum = Fingerprint(strings = listOf("BETA", "BONUS", "FAMILY"))

/** `MobileLicenseType.a(String)`. */
internal val MobileLicenseTypeFactory = Fingerprint(
    definingClass = "LB/c\$a;",
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
)

/** MobileStatus enum (LB/d). */
internal val MobileStatusEnum = Fingerprint(strings = listOf("FREE", "TRIAL", "EXPIRED", "ERROR"))

/** `MobileStatus.a(String)`. */
internal val MobileStatusFactory = Fingerprint(
    definingClass = "LB/d\$a;",
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
)

/** SubscriptionStatus enum (LB/h$c) — {Active, PastDue, Deleted}. */
internal val SubscriptionStatusEnum = Fingerprint(strings = listOf("PastDue", "Deleted"))

/** `SubscriptionStatus.a(String)`. */
internal val SubscriptionStatusFactory = Fingerprint(
    definingClass = "LB/h\$c\$a;",
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
)

/** SubscriptionPeriod enum is the period type in the guarded LB/h constructor.
 *  Another 3.1.1 enum shares the Monthly/Yearly strings, so require the exact type too. */
internal val SubscriptionPeriodEnum = Fingerprint(
    definingClass = "LB/h\$b;",
    strings = listOf("Monthly", "Yearly"),
)

// ---------------------------------------------------------------------------
// License response model constructors (param-overwrite seams).
// ---------------------------------------------------------------------------

/** MobileStatusResponse companion — anchored by its kotlinx JSON keys. */
internal val MobileStatusResponseCompanion = Fingerprint(
    strings = listOf("license_max_devices_count", "license_devices_count", "lifetime"),
)

/**
 * MobileStatusResponse 13-param constructor.
 * (status, keyStatus, key, keyOwner, type, devices, maxDevices, lifetime,
 *  trial, country, expiration, subscription, extTrialInfo)
 */
internal val MobileStatusResponseCtor = Fingerprint(
    definingClass = "LB/e;",
    name = "<init>",
    parameters = listOf(
        "LB/d;", "LB/b;", "Ljava/lang/String;", "Ljava/lang/String;", "LB/c;",
        "I", "I", "Z", "Z", "Ljava/lang/String;", "Ljava/util/Date;", "LB/h;", "Lz/u1;",
    ),
)

/** SubscriptionStatusResponse constructor (status, nextBillDate, period, inAppPaymentSystem). */
internal val SubscriptionResponseCtor = Fingerprint(
    definingClass = "LB/h;",
    name = "<init>",
    parameters = listOf("LB/h\$c;", "Ljava/util/Date;", "LB/h\$b;", "Lz/f2;"),
)

// ---------------------------------------------------------------------------
// Activation-state sources.
// ---------------------------------------------------------------------------

/** ActivationSource enum (Lz/a) — {License, Trial}; ENUM flag guard disambiguates. */
internal val ActivationSourceEnum = Fingerprint(
    strings = listOf("License", "Trial"),
    custom = { _, classDef -> classDef.accessFlags and AccessFlags.ENUM.value != 0 },
)

/** CheckLicenseActivationState ctor (LP/d$c). */
internal val CheckLicenseActivationStateCtor = Fingerprint(
    definingClass = "LP/d\$c;",
    name = "<init>",
    parameters = listOf("Lz/a;"),
)

/** LicenseActivationState ctor (Lz/m2$e). */
internal val LicenseActivationStateCtor = Fingerprint(
    definingClass = "Lz/m2\$e;",
    name = "<init>",
    parameters = listOf("Lz/a;"),
)

// ---------------------------------------------------------------------------
// Promo screen (upsell fragment).
// ---------------------------------------------------------------------------

/** Promo display-state enum (LO/n$h) — {BlockedLicense, FreeTrial*, Premium, Trial, Undefined}. */
internal val PromoDisplayStateEnum = Fingerprint(strings = listOf("FreeTrialUnavailable", "BlockedLicense"))

/** PromoFragment state-transition handler `a(Q/o0$c)` (LO/n$m). */
internal val PromoScreenStateHandler = Fingerprint(
    definingClass = "LO/n\$m;",
    returnType = "V",
    parameters = listOf("LQ/o0\$c;"),
)

// ---------------------------------------------------------------------------
// License notifications.
// ---------------------------------------------------------------------------

/** LicenseNotificationAssistant class anchor (LI/a) — developer log string
 *  (exact dex constant; Morphe string filters are equality matches). */
internal val LicenseNotificationAssistant = Fingerprint(
    strings = listOf("No needs to show 'promo' notification: only "),
)

/**
 * License state-change handler `v(Y2$k)` (LI/a). Optional: the forged models
 * already starve it of expiration data, so a rename only costs belt-and-braces.
 */
internal val LicenseStateChangeHandler = Fingerprint(
    classFingerprint = LicenseNotificationAssistant,
    name = "v",
    returnType = "V",
    parameters = listOf("Lz/Y2\$k;"),
)

// ---------------------------------------------------------------------------
// Privacy / analytics targets (second, opt-in patch).
// ---------------------------------------------------------------------------

/** CrashReportingSettingsStorageImpl getter `c()` (LL/w, implements LL/v). */
internal val CrashReportingGetter = Fingerprint(
    definingClass = "LL/w;",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
)

/** CrashReportingSettingsStorageImpl setter `e(Boolean)` (LL/w). */
internal val CrashReportingSetter = Fingerprint(
    definingClass = "LL/w;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

/** TelemetrySettingsStorageImpl getter `c()` (LL/w0, implements LL/v0). */
internal val TelemetryGetter = Fingerprint(
    definingClass = "LL/w0;",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
)

/** TelemetrySettingsStorageImpl setter `h(Boolean)` (LL/w0). */
internal val TelemetrySetter = Fingerprint(
    definingClass = "LL/w0;",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

/** Sentry client `isEnabled()` (un-obfuscated library names). */
internal val SentryClientEnabled = Fingerprint(
    definingClass = "Lio/sentry/J;",
    name = "isEnabled",
    returnType = "Z",
)

/** Sentry Android init provider — `attachInfo` early-return neuters initialization. */
internal val SentryProviderAttach = Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryInitProvider;",
    name = "attachInfo",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
)

/** Sentry NDK entry points (un-obfuscated library names). */
internal val SentryNdkInit = Fingerprint(
    definingClass = "Lio/sentry/android/ndk/SentryNdk;",
    name = "init",
    returnType = "V",
    parameters = listOf("Lio/sentry/android/core/SentryAndroidOptions;"),
)

/** Shutdown must be disabled too: clinit is skipped so its latch is uninitialized. */
internal val SentryNdkClose = Fingerprint(
    definingClass = "Lio/sentry/android/ndk/SentryNdk;",
    name = "close",
    returnType = "V",
    parameters = emptyList(),
)

internal val SentryNdkClinit = Fingerprint(
    definingClass = "Lio/sentry/android/ndk/SentryNdk;",
    name = "<clinit>",
    returnType = "V",
)

internal val SentryNdkLambda = Fingerprint(
    definingClass = "Lio/sentry/android/ndk/SentryNdk;",
    name = "lambda\$static\$0",
    returnType = "V",
)
