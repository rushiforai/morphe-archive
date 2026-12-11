package app.nopro200.patches.carly

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private const val APPLICATION_CLASS = "Lcom/ivini/application/CarlyApplication;"
private const val APP_FEATURE_CLASS = "Lcom/ivini/carly2/appfeatures/AppFeatureKt;"
private const val PREFERENCE_HELPER = "Lcom/ivini/carly2/preference/PreferenceHelper;"

/**
 * The analytics SDKs are all initialised from these private methods on the application class.
 * Emptying them leaves the surrounding coroutine intact, so the vehicle manager and the update
 * check still run.
 */
object SetupAnalyticServicesFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupAnalyticServices",
    returnType = "V",
)

object SetupAdjustFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupAdjust",
    returnType = "V",
)

object SetupCrashlyticsFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupCrashlytics",
    returnType = "V",
)

object SetupCustomerIOFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupCustomerIO",
    returnType = "V",
)

/**
 * `setupAnalyticServices` calls this one directly instead of going through the
 * `setupCustomerIO` helper, so it needs its own fingerprint.
 */
object CustomerIOServiceSetupFingerprint : Fingerprint(
    definingClass = "Lcom/ivini/analytics/CustomerIOService;",
    name = "setup",
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
)

object SetupFacebookFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupFacebook",
    returnType = "V",
)

object SetupFirebaseFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupFirebase",
    returnType = "V",
)

object SetupMixpanelFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupMixpanel",
    returnType = "V",
)

object SetupSegmentFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupSegment",
    returnType = "V",
)

object SetupTikTokFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupTikTok",
    returnType = "V",
)

object SetupZendeskFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "setupZendesk",
    returnType = "V",
)

/** Gates a single feature (Pro, battery check, ...). */
object IsLicensedFingerprint : Fingerprint(
    definingClass = APP_FEATURE_CLASS,
    name = "isLicensed",
    returnType = "Z",
    parameters = listOf("Lcom/ivini/carly2/appfeatures/AppFeature;", PREFERENCE_HELPER),
)

/** Gates the "all car makes" bundle. */
object AllCarMakesUnlockedFingerprint : Fingerprint(
    definingClass = APP_FEATURE_CLASS,
    name = "allCarMakesUnlocked",
    returnType = "Z",
    parameters = listOf("Ljava/util/List;", PREFERENCE_HELPER),
)

/** Gates a single car brand. */
object IsAnyBrandUnlockedFingerprint : Fingerprint(
    definingClass = APP_FEATURE_CLASS,
    name = "isAnyBrandUnlocked",
    returnType = "Z",
    parameters = listOf("Ljava/util/List;", PREFERENCE_HELPER),
)

private const val COLOURS_CLASS = "Lcom/ivini/ui/theme/ColorsKt;"

/** Background colours, used by the AMOLED patch. All are plain getters returning a packed colour. */
object CarlyBackgroundDarkFingerprint : Fingerprint(
    definingClass = COLOURS_CLASS,
    name = "getCarlyBackgroundDark",
    returnType = "J",
)

object CarlyBackgroundGreyLightFingerprint : Fingerprint(
    definingClass = COLOURS_CLASS,
    name = "getCarlyBackgroundGreyLight",
    returnType = "J",
)

object CarlyBackgroundLightFingerprint : Fingerprint(
    definingClass = COLOURS_CLASS,
    name = "getCarlyBackgroundLight",
    returnType = "J",
)

object CarlyGrey85Fingerprint : Fingerprint(
    definingClass = COLOURS_CLASS,
    name = "getCarlyGrey85",
    returnType = "J",
)

object CarlyGrey50Fingerprint : Fingerprint(
    definingClass = COLOURS_CLASS,
    name = "getCarlyGrey50",
    returnType = "J",
)

object CarlyGrey80Fingerprint : Fingerprint(
    definingClass = COLOURS_CLASS,
    name = "getCarlyGrey80",
    returnType = "J",
)

object CarlySeparatorBackgroundFingerprint : Fingerprint(
    definingClass = COLOURS_CLASS,
    name = "getCarlySeparatorBackground",
    returnType = "J",
)

/** The single check the rest of the app asks to decide between the Lite and Pro feature set. */
object IsFullVersionOrEquivalentFingerprint : Fingerprint(
    definingClass = "Lcom/ivini/maindatamanager/MainDataManager;",
    name = "isFullVersionOrEquivalent_allMakes",
    returnType = "Z",
)

/**
 * The Play Services availability check every caller funnels through. Returning 0
 * reports SUCCESS, so no Play Services installation and no signature match is required.
 *
 * This is deliberately the two-argument overload: the `zzae.zzb(Context)` metadata
 * reader is a red herring, because returning 0 from it makes this method throw
 * `GooglePlayServicesMissingManifestValueException`.
 */
object GooglePlayUtilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("L", "I"),
)

/** Throws "Google Play Services not available" when the availability check failed. */
object ServiceCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

/** The launcher activity, where the GmsCore presence is checked. */
object LoginMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/ivini/login/ui/LoginMainActivity;",
    accessFlags = listOf(AccessFlags.PROTECTED),
    name = "onCreate",
    returnType = "V",
    parameters = listOf("L"),
)
