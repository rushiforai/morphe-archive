#!/usr/bin/env python3
"""
Re-check the patch fingerprints against an APK, without running Gradle, Morphe
or a disassembler.

Morphe's `Fingerprint(name = ...)` matches the *exact DEX method name*, and
`definingClass` is compared exactly when written as a full class descriptor, so all
this needs to read is class descriptor + method name + return type + parameters.
Fingerprints anchored only on a string literal (`STRINGS`) are checked by scanning the
DEX string tables.

Usage:
    python3 tools/verify_fingerprints.py <app.apk|app.apkm|app.xapk>

The app is detected from the class descriptors that are present, so the command is
the same for every supported app. Bundles (APKM/XAPK/APKS) are opened through their
nested `base.apk`. Exit code 0 means every required fingerprint for the detected app
resolved.
"""
import io
import struct
import sys
import zipfile

# App -> class descriptor prefix used to pick the target set below.
MARKERS = {
    "1Weather": "Lcom/oneweather/",
    "atvTools": "Ldev/vodik7/atvtools/",
    "Calm": "Lcom/calm/android/",
    "Sleep as Android": "Lcom/urbandroid/sleep/",
    "SnoreLab": "Lcom/snorelab/",
    "NYT Games": "Lcom/nytimes/games/",
    "Duolingo": "Lcom/duolingo/",
    "Nova Launcher": "Lcom/teslacoilsw/launcher/",
    "FolderSync": "Ldk/tacit/",
    "Projectivy Launcher": "Lcom/spocky/projengmenu/",
    "Solid Explorer": "Lpl/solidexplorer/licensing/",
    "nzb360": "Lcom/kevinforeman/nzb360/",
    "Trakt": "Ltv/trakt/trakt/",
    "Sparkle TV": "Lse/hedekonsult/sparkle/",
    "Chess.com": "Lcom/chess/",
    "Notesnook": "Lcom/streetwriters/notesnook/",
    "IMDb": "Lcom/imdb/",
    "Symfonium": "Lapp/symfonik/",
    "Yahoo Finance": "Lcom/yahoo/mobile/client/android/finance/",
}

# App -> (class descriptor, method name) -> (return type, required, patch, description)
TARGETS = {
    # Symfonium (Android TV):
    #   The license manager is R8-renamed to Lffc;; its class anchor is the Base64
    #   "S2V5Q2hlY2s=" ("KeyCheck") literal, and the native verdict handler keeps its
    #   unobfuscated app.symfonik.init package. The method names below are the current
    #   target's fast exact-name pre-check; the Kotlin fingerprints match by string and
    #   instruction shape.
    "Symfonium": {
        ("Lffc;", "o"):
            ("Z", True, "Unlock Premium", "root is-licensed predicate; reads state 42 (0x2a)"),
        ("Lffc;", "x"):
            ("V", True, "Unlock Premium", "synchronized license-state writer; forced to 42"),
        ("Lffc;", "b"):
            ("Ljava/lang/Object;", True, "Unlock Premium", "suspend native key check; forced to Boolean.TRUE"),
        ("Lffc;", "A"):
            ("Ljava/lang/Object;", True, "Unlock Premium", "trial-expiry banner text; returns null"),
        ("Lapp/symfonik/init/HandlerInitializable$handler$1;", "init"):
            ("V", True, "Unlock Premium", "native license verdict callback; returns early"),
    },
    # atvTools 2.0.0 build 66:
    #   The billing helper and Play Billing Purchase model are R8-renamed; the Kotlin
    #   fingerprints match them by constructor shape + error strings and by the
    #   "Purchase. Json: " literal, so the names below are the current target's fast pre-check
    #   only. PremiumActivity ships unobfuscated.
    "atvTools": {
        ("LN8/e;", "<init>"):
            ("V", True, "Unlock Premium", "billing helper constructor; seeds the purchases StateFlow with a fake Purchase"),
        ("LH4/j;", "toString"):
            ("Ljava/lang/String;", True, "Unlock Premium", "Play Billing Purchase model, anchored by the Purchase. Json: literal"),
        ("Ldev/vodik7/atvtools/PremiumActivity;", "onCreate"):
            ("V", True, "Unlock Premium", "premium upsell activity; finished before it renders"),
        ("Lcom/google/android/gms/internal/consent_sdk/Y0;", "c"):
            ("V", True, "Disable tracking", "UMP consent request/forms entry; made a no-op"),
        ("LI8/j;", "invokeSuspend"):
            ("Ljava/lang/Object;", True, "Disable tracking", "MobileAds init coroutine; returns Unit"),
        ("LI8/l;", "b"):
            ("V", True, "Disable tracking", "app Crashlytics non-fatal reporter; made a no-op"),
        ("Ldev/vodik7/atvtools/MainActivity;", "n"):
            ("V", True, "Disable tracking", "app-open ad loader; made a no-op"),
        ("LS8/k;", "e"):
            ("V", True, "Disable tracking", "Compose native-ad slot; hidden"),
    },
    # 1Weather:
    #   The R8 pass renames every CommonPrefManager / EntitlementsPrefManager getter to a
    #   one-letter id (they move with the release); the Kotlin fingerprints anchor on the
    #   "isPremiumUser" / "user_plan" literals instead, so the names below are the current
    #   target's fast pre-check only.
    #   The SyncPremiumDataUseCase.b and AppsFlyerSdk.g names are equally obfuscated; their
    #   fingerprints match class + return type + exact parameter list, which is unique.
    #   TodayCardsOderMap and SkylaRemoteConfig ship unobfuscated.
    "1Weather": {
        ("Lcom/oneweather/common/others/AppsFlyerSdk;", "g"):
            ("V", True, "Disable tracking", "the wrapper that starts AppsFlyer with its conversion listener"),
        ("Lcom/oneweather/blendadsdk/GoogleMobileAdsConsentManager;", "f"):
            ("V", True, "Disable tracking", "UMP consent gather: requestConsentInfoUpdate + consent dialog, no-op"),
        ("Lcom/oneweather/blendadsdk/BlendAdSdkManager;", "F"):
            ("Ljava/lang/Object;", True, "Disable tracking", "Blend/InMobi/CloudX ad SDK init, forced to Unit"),
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "logEvent"):
            ("V", True, "Disable tracking", "every app event (FireBaseEventCollection, AppEventDiary, owlabs funnel)"),
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "setUserProperty"):
            ("V", True, "Disable tracking", "user properties from the funnel and app diagnostics"),
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "setUserId"):
            ("V", True, "Disable tracking", "analytics user id"),
        ("Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;", "b"):
            ("V", True, "Disable tracking", "owlabs funnel -> MoEngage events"),
        ("Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;", "a"):
            ("V", True, "Disable tracking", "owlabs funnel -> MoEngage user attribute"),
        ("Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;", "d"):
            ("V", True, "Disable tracking", "owlabs funnel -> MoEngage user attribute map"),
        ("Lcom/moengage/core/analytics/MoEAnalyticsHelper;", "trackEvent"):
            ("V", True, "Disable tracking", "MoEngage SDK event funnel incl. internal lifecycle events"),
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "b"):
            ("V", True, "Disable tracking", "owlabs funnel -> Swish/DataStore backend events"),
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "a"):
            ("V", True, "Disable tracking", "owlabs funnel -> DataStore user attribute"),
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "d"):
            ("V", True, "Disable tracking", "owlabs funnel -> DataStore user attribute map"),
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "c"):
            ("V", True, "Disable tracking", "owlabs funnel -> DataStore user attribute HashMap"),
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreInitiator;", "b"):
            ("Z", True, "Disable tracking", "Swish AnalyticsSDK build step, skipped (INSTALL beacon source)"),
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "d"):
            ("V", True, "Disable tracking", "crash log message"),
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "e"):
            ("V", True, "Disable tracking", "recordException"),
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "f"):
            ("V", True, "Disable tracking", "crashlytics key/value"),
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "g"):
            ("V", True, "Disable tracking", "crashlytics user id"),
        ("Lcom/oneweather/common/preference/CommonPrefManager;", "H2"):
            ("Z", True, "Unlock Premium", "isPremiumUser flag getter, the root entitlement check"),
        ("Lcom/oneweather/common/preference/CommonPrefManager;", "I2"):
            ("Lkotlinx/coroutines/flow/Flow;", True, "Unlock Premium", "isPremiumUser Flow getter for the Compose UI"),
        ("Lcom/oneweather/premium/domain/usecase/SyncPremiumDataUseCase;", "b"):
            ("Ljava/lang/Object;", True, "Unlock Premium", "purchase sync suspend function, forced to Result.success(true)"),
        ("Lcom/oneweather/premium/data/pref/EntitlementsPrefManager;", "B"):
            ("Lcom/oneweather/premium/domain/model/UserPlan;", True, "Unlock Premium", "stored user_plan getter, short-circuited to LifetimePlan"),
        ("Lcom/oneweather/remotelibrary/sources/firebase/models/TodayCardsOderMap;", "getTodayCards"):
            ("Ljava/util/Map;", True, "Hide Shorts", "Today card order; SHORTS key removed"),
        ("Lcom/oneweather/remotelibrary/sources/firebase/models/SkylaRemoteConfig;", "isSkylaFeatureEnabled"):
            ("Z", True, "Hide Skyla", "AI assistant remote-config gate, forced false"),
    },
    # Calm:
    #   Subscription.getValid()Z is still the root entitlement flag; 7.8 mostly reads it
    #   through the obfuscated repository (Lt5g;->u()).
    #   7.8 R8-renamed both repositories again: UserRepository is now Lt5g; (B()Z is the
    #   former isSubscribed() delegation; the second 7.6.1 helper getHasValidSubscription()
    #   is gone) and ProgramRepository is Lttb; (I(Guide)Z is the former
    #   isGuideInFreeAccessLimit). The former isFreeAccessSessionLocked(String, Z)Single has
    #   no successor method: the player view model calls Lttb;->I first and only then counts
    #   free sessions. The Home/Sleep/Discover "Special Offer" is a BannerPromo whose PackItem
    #   URL is calm://upsell?context=special_offer; Ljt0;->x hides only that variant at bind
    #   time, leaving the subscriber-only Bedtime Reminder BannerPromo visible.
    "Calm": {
        ("Lcom/calm/android/data/subscription/Subscription;", "getValid"):
            ("Z", True, "Unlock Premium", "root entitlement flag; player, home tabs, upsell"),
        ("Lt5g;", "B"):
            ("Z", True, "Unlock Premium", "UserRepository.isSubscribed successor; u().getValid() delegation"),
        ("Lttb;", "I"):
            ("Z", True, "Unlock Premium", "free-session gate; isGuideInFreeAccessLimit successor"),
        ("Ljt0;", "x"):
            ("V", True, "Unlock Premium", "BannerPromo bind successor; hides calm://upsell cards"),
        ("Lcom/calm/android/data/packs/PackItem;", "isUnlocked"):
            ("Z", True, "Unlock Premium", "server-set card lock flag"),
        ("Lcom/calm/android/data/packs/ActionData;", "isLocked"):
            ("Z", True, "Unlock Premium", "per-tap lock flag"),
    },
    # Sleep as Android:
    #   All nine anchors unchanged from 20261125. TrialFilter, PreferencesUtils and
    #   FirebaseAnalytics decompile identical to 20261125; FirebaseAnalyticsManager
    #   differs only by MonetizationSegmentation06 -> 07 and the event build number.
    #   Invoke counts across all dexes are unchanged (isTrial 71, hasUnlock 5).
    "Sleep as Android": {
        ("Lcom/urbandroid/sleep/TrialFilter;", "isTrial"):
            ("Z", True, "Enable Premium", "the paywall; 64 external call sites and isTrialExpired()"),
        ("Lcom/urbandroid/sleep/TrialFilter;", "hasUnlock"):
            ("Z", True, "Enable Premium", "drawer / unlock UI"),
        ("Lcom/urbandroid/common/util/PreferencesUtils;", "isUnlockAcked"):
            ("Z", True, "Enable Premium", "disables the Play Billing re-query"),
        ("Lcom/urbandroid/sleep/TrialFilter;", "isOurSignature"):
            ("Z", True, "Enable Premium", "unknown-signature warning strip"),
        ("Lcom/urbandroid/sleep/TrialFilter;", "isUnknownSource"):
            ("Z", True, "Enable Premium", "pirate icon / AI assistant block"),
        ("Lcom/urbandroid/common/util/PreferencesUtils;", "isCloudPremiumStatus"):
            ("Z", False, "Enable Cloud Premium", "cloud subscription flag"),
        ("Lcom/urbandroid/common/util/PreferencesUtils;", "isCloudPremiumStatusUnknown"):
            ("Z", False, "Enable Cloud Premium", "cloud state unresolved sentinel"),
        ("Lcom/urbandroid/sleep/share/analytics/FirebaseAnalyticsManager;", "canEnableAnalyticsGlobally"):
            ("Z", True, "Disable tracking", "app analytics gate; every event and the startup collection toggle"),
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "setAnalyticsCollectionEnabled"):
            ("V", True, "Disable tracking", "SDK collection switch; no-op keeps the manifest default off"),
    },
    # SnoreLab:
    #   igc.<init>(ZZZZZZL…;L…;Z)V
    #                     SnoreLabPremiumStatus, the merged premium status the UI reads (303
    #                     references, most of them field reads). 2.34.0 removed the
    #                     `remotePremiumActive` getter the 2.33.x patch hooked (R8 inlined the
    #                     delegated property) and the merged status object replaced the
    #                     repository merge, so the patch now forces the constructor's flags.
    #                     The obfuscated name moves (`igc` here); STRINGS below pins the real
    #                     anchor, its `toString()` literal.
    #   wde.<init>/wde.a()  UserDataSharedPreferences: the constructor now stores
    #                     `remotePremiumActive=true` and the expiry getter returns a far-future
    #                     date, because the `()Z` active-flag getter no longer exists.
    #   AFa1tSDK.*        AppsFlyer's SDK implementation; every method is on the class that
    #                     extends AppsFlyerLib, so the renamed impl class only affects this
    #                     exact-name pre-check. `g53` is Customer.io's DataPipelinesModuleConfig.
    "SnoreLab": {
        ("Ligc;", "<init>"):
            ("V", True, "Enable Premium", "SnoreLabPremiumStatus constructor, premium flags"),
        ("Lwde;", "<init>"):
            ("V", True, "Enable Premium", "UserDataSharedPreferences, stores remotePremiumActive"),
        ("Lwde;", "a"):
            ("Lij7;", True, "Enable Premium", "remotePremiumExpirationDate getter, future date"),
        ("Lcom/appsflyer/internal/AFa1tSDK;", "init"):
            ("Lcom/appsflyer/AppsFlyerLib;", True, "Disable tracking", "AppsFlyer SDK start"),
        ("Lcom/appsflyer/internal/AFa1tSDK;", "start"):
            ("V", True, "Disable tracking", "AppsFlyer session start"),
        ("Lcom/appsflyer/internal/AFa1tSDK;", "logEvent"):
            ("V", True, "Disable tracking", "AppsFlyer event sink"),
        ("Lg53;", "<init>"):
            ("V", True, "Disable tracking", "Customer.io DataPipelines config toggles"),
        ("Lgee;", "<init>"):
            ("V", True, "Disable tracking", "user-data model; Third Party Tracking forced off"),
    },
    # NYT Games:
    #   SubauthEntitlementClientImpl  the subauth bridge; class is not obfuscated but all of
    #                                 its members are one letter. P() = isSubscribedForGames,
    #                                 D() = isSubscribedAndLinked, J() = isSubscribedViaGooglePlay,
    #                                 R() = hasUnlinkedSubscription (see the in-app dev settings).
    #                                 Only P() executes an iget-boolean (of NYTUserState.f),
    #                                 which the patch's IGET_BOOLEAN filter relies on. The
    #                                 letters move: 6.48.0 had E()/K() for the linked/Play checks.
    "NYT Games": {
        #                                            6.53.0 restored the delegate chain in P(),
        #                                            still the only iget-boolean of NYTUserState.f.
        ("Lcom/nytimes/games/integrations/subauth/library/SubauthEntitlementClientImpl;", "P"):
            ("Z", True, "Unlock Subscription", "isSubscribedForGames; only iget-boolean of NYTUserState.f"),
        ("Lcom/nytimes/games/designsystem/theme/ExtendedColorsKt;", "<clinit>"):
            ("V", True, "AMOLED Black", "static light/dark palette; dark greys rewritten to #000000"),
        # Disable tracking (third-party SDKs):
        #   Datadog.b(ReleaseAppCrosswordApplication, Configuration)SdkCore
        #                                            R8-renamed Datadog.initialize; starts RUM,
        #                                            logs and the OkHttp tracing interceptor.
        #                                            6.51.0 was b(Application, Configuration)V;
        #                                            6.52.0 narrowed the parameter to the app's
        #                                            Application subclass and returns the core.
        #                                            6.53.0 kept it unchanged.
        #   DataCollectionArbiter.isAutomaticDataCollectionEnabled()Z
        #                                            Crashlytics' upload gate; the app forces the
        #                                            collection flag to true in onCreate.
        #   AFb1tSDK.init(String, AppsFlyerConversionListener, Context)
        #                                            AppsFlyer SDK entry point; the NYT wrapper is
        #                                            inlined into CrosswordApplication.onCreate.
        #   AFb1tSDK.start(Context)V                 the session that sends attribution events.
        #   AFb1tSDK.getAppsFlyerUID(Context)String  the ID the app stores in its ET2 analytics.
        ("Lcom/datadog/android/Datadog;", "b"):
            ("Lcom/datadog/android/api/SdkCore;", True, "Disable tracking", "Datadog.initialize; RUM/logs/tracing are no-ops without it"),
        ("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;", "isAutomaticDataCollectionEnabled"):
            ("Z", True, "Disable tracking", "Crashlytics upload gate; app force-enables collection"),
        ("Lcom/appsflyer/internal/AFb1tSDK;", "init"):
            ("Lcom/appsflyer/AppsFlyerLib;", True, "Disable tracking", "AppsFlyer SDK init"),
        ("Lcom/appsflyer/internal/AFb1tSDK;", "start"):
            ("V", True, "Disable tracking", "AppsFlyer session start; sends install/open events"),
        ("Lcom/appsflyer/internal/AFb1tSDK;", "getAppsFlyerUID"):
            ("Ljava/lang/String;", True, "Disable tracking", "AppsFlyer device ID read by CrosswordApplication"),
    },
    # Nova Launcher:
    #   ve0.m1.b()                   the static "is Prime or Prime APK" gate; the patch
    #                                replaces its body with return true
    #   jj0.g2.a(SharedPreferences)  derives Prime (jj0.g2.h) from the persisted "1" value;
    #                                the patch overwrites the getInt() result with 0x200
    #   ag0.h1.A(Context)            subscription-on-record check, which also gates the
    #                                licence revocation path; the patch returns true. 9.0.1
    #                                split 8.9.7's xx.b0.w() in two and every later release
    #                                keeps that split (9.0.9: A() is the subscription check,
    #                                B() additionally requires the Plus tier).
    #   vm.e0.R(Context)             "consent NOT granted": 9.0.5 inverted the 9.0.2 consent
    #                                predicate and 9.0.7 factored the positive form into
    #                                vm.e0.D() (optIn && !R), so Disable telemetry forces
    #                                R to true and vm.e0.F() applies the declined state
    #                                (GA4, Crashlytics, Amplitude, the reporting flag).
    #   wf0.b.c(Context, Z, Lwf0/a;, Z)
    #                                the Amplitude initialiser; forced to return early.
    #   rj0.b.a(...)Object           the Novalytics raw-data upload (a Kotlin suspend
    #                                function, in classes5.dex); returns Boolean.TRUE so the
    #                                worker deletes the local batch instead of retrying.
    #   sx0.p0.b(Activity)           starts the Novalytics recorder, whose Wi-Fi callback
    #                                includes location info; forced to return early.
    #   bf0.d.a()Lbf0/n;             the ad-mediation config fetch (classes5.dex); returns null.
    # The class and method names are obfuscated and change with every release. They are pinned
    # here only as a fast exact-name pre-check; the fingerprints themselves match instruction
    # shapes (field access, literal sequence, string + opcode) or a unique string literal, so
    # re-resolve these anchors when bumping the supported version.
    "Nova Launcher": {
        ("Lve0/m1;", "b"):
            ("Z", True, "Enable Prime", "static isPrime gate"),
        ("Ljj0/g2;", "a"):
            ("V", True, "Enable Prime", "prime state initialiser"),
        ("Lag0/h1;", "A"):
            ("Z", True, "Enable Prime", "subscription-on-record check"),
        ("Lvm/e0;", "R"):
            ("Z", True, "Disable telemetry", "consent-not-granted predicate, forced true"),
        ("Lwf0/b;", "c"):
            ("V", True, "Disable telemetry", "Amplitude initialiser, early return"),
        ("Lrj0/b;", "a"):
            ("Ljava/lang/Object;", True, "Disable telemetry", "Novalytics raw upload, returns TRUE"),
        ("Lsx0/p0;", "b"):
            ("V", True, "Disable telemetry", "Novalytics recorder start, early return"),
        ("Lbf0/d;", "a"):
            ("Lbf0/n;", True, "Disable telemetry", "ad-mediation config fetch, returns null"),
        ("Lxg0/d;", "b"):
            ("Ljava/lang/String;", True, "Remove AI and promotions", "local switch override, answers false"),
        ("La00/c;", "run"):
            ("V", True, "Remove AI and promotions", "adds or removes the Nova Agents icon"),
        ("Lix/a;", "m"):
            ("V", True, "Remove AI and promotions", "promo cards in settings"),
        ("Laj0/k1;", "a"):
            ("Ljava/lang/Object;", True, "Remove AI and promotions", "settings rows"),
        ("Lsi0/c;", "c"):
            ("Z", True, "Remove AI and promotions", "beta feature check, false for AI widgets"),
    },
    # Duolingo:
    #   Most Duolingo fingerprints are structural (toString literals, field-usage shapes,
    #   opcode windows) and are validated by building and applying the bundle, not by method
    #   names here. The rows below are the pinned class/method anchors: the login request
    #   constructor, both EnergyConfig constructors and the two RampUp timer states.
    #   `Lus90` (was `Lss90`), `Lj3o` (was `Lk3o`), `Lgo3`, `Lz22` and the other short names
    #   change with every obfuscation pass,
    #   so they are deliberately not pinned here.
    "Duolingo": {
        ("Lcom/duolingo/data/signuplogin/LoginRequest$EmailLoginRequest;", "<init>"):
            ("V", True, "Disable login integrity", "constructor whose signal parameter is replaced"),
        ("Lcom/duolingo/core/energy/models/EnergyConfig;", "<init>"):
            ("V", True, "Enable Premium", "primary and Kotlinx default-args constructors"),
        ("Lcom/duolingo/data/session/state/RampupTimerState$Paused;", "<init>"):
            ("V", True, "Unlimited RampUp time", "timer state keeps the remaining seconds"),
        ("Lcom/duolingo/data/session/state/RampupTimerState$Tick;", "<init>"):
            ("V", True, "Unlimited RampUp time", "per-second tick state"),
    },
    # FolderSync:
    #   VersionFeaturesConfig(...ZZZ)   the data class holding isPaidVersion, webhooksAllowed
    #                                   and automationAllowed; every premium consumer reads
    #                                   them and the billing flow rebuilds the config, so the
    #                                   patch forces the constructor arguments instead of the
    #                                   preference
    #   p()Z                            the "premium_version" preference read (the name is
    #                                   obfuscated in 4.17.0; the real fingerprint anchors on
    #                                   the key string); seeds the initial config and backs the
    #                                   direct readers (ads, About screen)
    "FolderSync": {
        ("Ldk/tacit/foldersync/services/VersionFeaturesConfig;", "<init>"):
            ("V", True, "Unlock Premium", "the three premium boolean stores; single 4-arg constructor"),
        ("Ldk/tacit/foldersync/services/AppPreferenceManager;", "p"):
            ("Z", True, "Unlock Premium", "the \"premium_version\" preference"),
        #   Disable tracking:
        #   q()Z                 the "send_error_reports" preference (Crash reporting)
        #   a(Z)V                Crashlytics collection switch
        #   AdManagerAdMob d/c/e UMP consent form and the two ad-request paths
        #   SettingsViewModel.e  the Privacy list; the patch forces the Usage Analytics row off
        ("Ldk/tacit/foldersync/services/AppPreferenceManager;", "q"):
            ("Z", True, "Disable tracking", "the \"send_error_reports\" preference"),
        ("Ldk/tacit/foldersync/services/AppErrorReportingManager;", "a"):
            ("V", True, "Disable tracking", "Crashlytics collection switch"),
        ("Ldk/tacit/android/foldersync/ads/AdManagerAdMob;", "d"):
            ("V", True, "Disable tracking", "UMP consent form"),
        ("Ldk/tacit/android/foldersync/ads/AdManagerAdMob;", "c"):
            ("V", True, "Disable tracking", "interstitial ad request"),
        ("Ldk/tacit/android/foldersync/ads/AdManagerAdMob;", "e"):
            ("V", True, "Disable tracking", "second ad-request path"),
        ("Ldk/tacit/android/foldersync/ui/settings/SettingsViewModel;", "e"):
            ("Ljava/util/ArrayList;", True, "Disable tracking", "Privacy settings list"),
        ("Ldk/tacit/foldersync/ui/screens/settings/SettingsViewModel;", "e"):
            ("Ljava/util/ArrayList;", True, "Disable tracking", "Privacy settings list"),
    },
    # Projectivy Launcher:
    #   PTApplication.<init>   seeds the Boolean StateFlow with Boolean.TRUE ("locked");
    #                          the patch swaps that one constant for FALSE
    #   PTApplication.d(Z)     the only later writer (billing + startup re-check); the patch
    #                          makes it return immediately. The name is obfuscated and moves
    #                          with the release, so it is pinned here only as a fast exact-name
    #                          pre-check; the real fingerprint matches the (Z)V shape plus the
    #                          PTApplication.x flow field and eight-day constant (the obfuscated
    #                          helper names differ between the APK and the APKM).
    "Projectivy Launcher": {
        ("Lcom/spocky/projengmenu/PTApplication;", "<init>"):
            ("V", True, "Unlock Premium", "premium StateFlow seed (Boolean.TRUE)"),
        ("Lcom/spocky/projengmenu/PTApplication;", "d"):
            ("V", True, "Unlock Premium", "licence re-check writer"),
    },
    # Solid Explorer:
    #   3.7.x renames the licence classes and 3.6.x does not, so the patch finds them by the
    #   literals in STRINGS. Only names that every build keeps are pinned here.
    "Solid Explorer": {
        ("Lpl/solidexplorer/licensing/LicenseState;", "<clinit>"):
            ("V", True, "Enable Pro", "declares the SUBSCRIBER and PREMIUM_PRO constants"),
        ("Lpl/solidexplorer/SEApp;", "onCreate"):
            ("V", True, "Disable telemetry", "class that owns the analytics switch"),
    },
    # nzb360:
    #   NZB360LicenseHelper    the singleton that owns both licence states: the All Access
    #                          flag and the per-service status list. isUnlocked(Service, Z)
    #                          combines them, and the two isLocked overloads are its inverted
    #                          delegating wrappers (153 call sites). The patch replaces all
    #                          five boolean bodies, so the exact names are pinned here as the
    #                          fast pre-check; they are not obfuscated in 25.5.1.
    #   Contract$UIState       the upgrade-center view state; isSubscribed() picks the paywall
    #                          vs the "already subscribed" UI.
    #   UpgradeCenterKt        SubscriptionSection seeds the plan toggle with "Monthly".
    #   AnalyticsManager$Companion.applyDataCollectionEnabled
    #                          the app's own collection switch, called from MyApp.onCreate and
    #                          from the "Crash logs and analytics" toggle. Disable tracking
    #                          forces its boolean to false.
    #   FirebaseAnalytics.logEvent(String, Bundle)V
    #                          R8 renames the SDK method too (`a` in 25.5.1). The patch matches
    #                          class + shape, not the letter, so a MISS on the name below only
    #                          means the letter moved; the argument list still has to resolve.
    #   SettingsSectionsViewModel.reload
    #                          builds the settings map; the patch clears the analytics toggle
    #                          value in it so the screen shows off.
    "nzb360": {
        ("Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper;", "isAASubscriptionActive"):
            ("Z", True, "Unlock All Access", "cached All Access flag"),
        ("Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper;", "isUnlocked"):
            ("Z", True, "Unlock All Access", "the service gate (20 direct + 4 default call sites)"),
        ("Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper;", "isLocked"):
            ("Z", True, "Unlock All Access", "both inverted wrappers (153 call sites)"),
        ("Lcom/kevinforeman/nzb360/upgradecenter/Contract$UIState;", "isSubscribed"):
            ("Z", True, "Unlock All Access", "upgrade-center subscribed state"),
        ("Lcom/kevinforeman/nzb360/upgradecenter/UpgradeCenterKt;", "SubscriptionSection"):
            ("V", True, "Unlock All Access", "plan toggle, seeded from \"Monthly\""),
        ("Lcom/kevinforeman/nzb360/helpers/AnalyticsManager$Companion;", "applyDataCollectionEnabled"):
            ("V", True, "Disable tracking", "collection switch; forced false"),
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "a"):
            ("V", True, "Disable tracking", "logEvent(String, Bundle); one no-op covers every event"),
        ("Lcom/kevinforeman/nzb360/settings/common/SettingsSectionsViewModel;", "reload"):
            ("V", True, "Disable tracking", "settings map; analytics toggle forced off"),
    },
    # Trakt:
    #   User.<init>              the public 17-arg primary constructor; the app's API model is
    #                            mapped to User through it (User.Companion.a / UserKt.a)
    #   User.<init>(I, ...)      the synthetic Kotlinx-serialization constructor used when a
    #                            User is decoded from JSON (cached sessions, list responses).
    #                            Since 3.28.0 it stores the fields itself instead of delegating to the
    #                            primary constructor, so both are patched.
    #   yu3.u(Object)            the OAuth state-machine coroutine; `Fix sign-in` forces the
    #                            Remote Config flag on and makes its inlined AuthTab
    #                            `IntentFilter.hasCategory` query answer false, so the flow uses
    #                            a regular Custom Tab and the app's
    #                            https://app.trakt.tv/callback/app/trakt filter receives the code.
    # 3.32.0 inserted `k: vipYears` (Integer) between `j` and `l` in the model, and 3.34.1
    # appended `q: joinedAt` (String); both constructor argument lists carry those types.
    # `User.h` (isVip) and the stores the patch rewrites did not move.
    # `User.h` (isVip) is obfuscated; REQUIRED_PARAMS pins both exact argument lists.
    #   FirebaseAnalytics.logEvent(String, Bundle)V
    #                            R8 renames the SDK method too (`a` in 3.34.3). The patch
    #                            matches class + shape, not the letter, so a MISS on the name
    #                            below only means the letter moved; the argument list still has
    #                            to resolve.
    #   m43.p()Z                 Crashlytics' isCollectionEnabled(). The app force-enables
    #                            collection in TraktApplication.onCreate, so the patch hooks the
    #                            SDK gate instead of the manifest flag alone.
    "Trakt": {
        ("Ltv/trakt/trakt/common/model/User;", "<init>"):
            ("V", True, "Unlock VIP", "public + serializer constructors; isVip store into User.h"),
        ("Lyu3;", "u"):
            ("Ljava/lang/Object;", True, "Fix sign-in", "OAuth coroutine; HTTPS redirect flag + inlined AuthTab query"),
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "a"):
            ("V", True, "Disable tracking", "logEvent(String, Bundle); one no-op covers every tracker"),
        ("Lm43;", "p"):
            ("Z", True, "Disable tracking", "Crashlytics isCollectionEnabled; the app force-enables collection"),
    },
    # Sparkle TV:
    #   `LibUtils` is the JNI wrapper; its method names are pinned by the native library and
    #   were identical in 2.3.1, 2.4.0 and 2.4.1. The gatekeeper and the sync distributor live in
    #   obfuscated classes (`kh/y` and `MainActivity.I` in 2.4.1; `kh/x` and `MainActivity.K` in
    #   2.4.0), so the patch finds them by shape and this check cannot pin them — re-resolve
    #   those against a new build with the patch itself.
    "Sparkle TV": {
        ("Lse/hedekonsult/sparkle/MainActivity;", "onCreate"):
            ("V", True, "Enable Plus", "startup_time seed for the native anti-tamper traps"),
        ("Lse/hedekonsult/utils/LibUtils;", "x"):
            ("V", True, "Enable Plus", "native anti-tamper handshake, skipped"),
        ("Lse/hedekonsult/utils/LibUtils;", "h"):
            ("I", True, "Enable Plus", "billing mask, forced to 0xFF"),
        ("Lse/hedekonsult/utils/LibUtils;", "w"):
            ("Z", True, "Enable Plus", "anti-debug check, forced false"),
        ("Lse/hedekonsult/utils/LibUtils;", "y"):
            ("Z", True, "Enable Plus", "purchase signature verify, forced true"),
        ("Lse/hedekonsult/utils/LibUtils;", "f"): ("I", True, "Enable Plus", "multi-source flag 0x1"),
        ("Lse/hedekonsult/utils/LibUtils;", "e"): ("I", True, "Enable Plus", "EPG cache flag 0x2"),
        ("Lse/hedekonsult/utils/LibUtils;", "c"): ("I", True, "Enable Plus", "live preview flag 0x4"),
        ("Lse/hedekonsult/utils/LibUtils;", "u"): ("I", True, "Enable Plus", "timeshift flag 0x8"),
        ("Lse/hedekonsult/utils/LibUtils;", "a"): ("I", True, "Enable Plus", "DVR flag 0x10"),
        ("Lse/hedekonsult/utils/LibUtils;", "v"): ("I", True, "Enable Plus", "VOD flag 0x20"),
        ("Lse/hedekonsult/utils/LibUtils;", "g"): ("I", True, "Enable Plus", "multiview flag 0x40"),
        ("Lse/hedekonsult/utils/LibUtils;", "b"): ("I", True, "Enable Plus", "editing flag 0x80"),
        ("Lse/hedekonsult/utils/LibUtils;", "i"): ("Ljava/lang/String;", True, "Enable Plus", "plan label"),
        ("Lse/hedekonsult/utils/LibUtils;", "j"): ("Ljava/lang/String;", True, "Enable Plus", "plan label"),
        ("Lse/hedekonsult/utils/LibUtils;", "k"): ("Ljava/lang/String;", True, "Enable Plus", "contribution SKU 1"),
        ("Lse/hedekonsult/utils/LibUtils;", "l"): ("Ljava/lang/String;", True, "Enable Plus", "contribution SKU 2"),
        ("Lse/hedekonsult/utils/LibUtils;", "m"): ("Ljava/lang/String;", True, "Enable Plus", "contribution SKU 3"),
        ("Lse/hedekonsult/utils/LibUtils;", "n"): ("Ljava/lang/String;", True, "Enable Plus", "Plus SKU"),
        ("Lse/hedekonsult/utils/LibUtils;", "o"): ("Ljava/lang/String;", True, "Enable Plus", "Plus connected SKU"),
        ("Lse/hedekonsult/utils/LibUtils;", "r"): ("Ljava/lang/String;", True, "Enable Plus", "monthly subscription id"),
        ("Lse/hedekonsult/utils/LibUtils;", "s"): ("Ljava/lang/String;", True, "Enable Plus", "yearly subscription id"),
        ("Lse/hedekonsult/utils/LibUtils;", "t"): ("Ljava/lang/String;", True, "Enable Plus", "shared-plan label"),
        ("Lse/hedekonsult/utils/LibUtils;", "p"): ("Ljava/lang/String;", True, "Enable Plus", "native string getter, blanked"),
        ("Lse/hedekonsult/utils/LibUtils;", "q"): ("Ljava/lang/String;", True, "Enable Plus", "native string getter, blanked"),
        # Crashlytics' merged DataCollectionArbiter. The class is R8 output and moves between
        # builds; the patch finds it through the "Crashlytics automatic data collection " log
        # literal, so this one entry is only valid for the current target.
        ("Li9/d0;", "a"):
            ("Z", True, "Disable tracking", "Crashlytics collection gate, forced false"),
    },
    # Chess.com:
    #   Only the anchors the patches name by class and method are listed; the rest are `custom`
    #   predicates (class shape, parameter types, string literals) that this script cannot
    #   evaluate, so the authoritative check for this app stays a `--validate` apply.
    #   Names that R8 has mangled are the current target's, not stable across builds.
    "Chess.com": {
        ("Lcom/chess/MainApplication;", "onCreate"):
            ("V", True, "hyzor's Patches settings", "extension hook: Application context and lifecycle"),
        ("Lcom/chess/features/more/themes/settings/ThemeSettingsActivity;", "onCreate"):
            ("V", True, "Board colors", "the app's own theme screen: the override notice hook"),
        # 4.10.42 added a premium-status Flow getter at F() and moved the sync tier getter to G();
        # the fingerprint matches it by return type, not name.
        ("Lcom/chess/net/v1/users/SessionStore;", "G"):
            ("Lcom/chess/entities/PremiumStatus;", True, "Unlock Premium content",
             "account tier getter; every tier check reads it"),
        ("Lcom/chess/net/model/LoginData;", "getShow_ads"):
            ("Z", True, "No ads", "account show-ads flag"),
        ("Lcom/chess/features/appsflyer/impl/AppsFlyerManager;", "initialize"):
            ("V", True, "Disable tracking", "starts the AppsFlyer SDK"),
        ("Lcom/chess/entities/GameAnalysisPermissions;", "getCanCreate"):
            ("Z", True, "Unlimited Game Review", "can-review gate"),
        ("Lcom/chess/entities/GameAnalysisPermissions;", "getCanMoveFeedback"):
            ("Z", True, "Unlimited Game Review", "move feedback"),
        ("Lcom/chess/entities/GameAnalysisPermissions;", "getCanMoveStrength"):
            ("Z", True, "Unlimited Game Review", "move strength"),
        ("Lcom/chess/entities/GameAnalysisPermissions;", "getCanViewAccuracyAndMoves"):
            ("Z", True, "Unlimited Game Review", "accuracy and moves"),
        ("Lcom/chess/entities/GameAnalysisPermissions;", "getCanViewCoachCommentary"):
            ("Z", True, "Unlimited Game Review", "coach commentary"),
        ("Lcom/chess/entities/GameTimeKt;", "toCompactLabel"):
            ("Ljava/lang/String;", True, "Time controls under a minute", "0:30+1 label"),
        ("Lchesscom/bots/v1/BotPersonality;", "getCan_play"):
            ("Ljava/lang/Boolean;", True, "Unlock all bots", "bot playable flag"),
        ("Lchesscom/bots/v1/BotPersonality;", "getEnabled"):
            ("Z", True, "Unlock all bots", "bot enabled flag"),
        ("Lchesscom/bots/v1/BotPersonality;", "getPremium"):
            ("Ljava/lang/Boolean;", True, "Unlock all bots", "bot premium flag"),
    },
    # Notesnook 3.4.19 — a React Native app; the hooks sit in unobfuscated third-party
    # module code, not in Notesnook's own Kotlin.
    #   RN networking (Unlock Pro):
    #     The patch anchors on any `onResponse(okhttp3.Call, okhttp3.Response)V` whose body
    #     calls `NetworkingModule$ResponseHandler.toResponseData([B)` (ends-with class
    #     match). RN's Kotlin rewrite moved that callback: in the RN build 3.4.19 ships it
    #     lives in the anonymous class `NetworkingModule$sendRequestInternal$2` — the class
    #     below is the current target's fast pre-check only and moves with RN updates.
    #   react-native-mmkv-storage (Material You theme):
    #     The patch anchors on any `install()Z` calling `nativeInstall(J, String)V`; the
    #     module's generated spec also declares an abstract `install()Z` that must not
    #     match, which the filter excludes.
    "Notesnook": {
        ("Lcom/facebook/react/modules/network/NetworkingModule$sendRequestInternal$2;", "onResponse"):
            ("V", True, "Unlock Pro", "OkHttp response callback; feeds the body bytes to the rewrite"),
        ("Lcom/facebook/react/modules/network/NetworkingModule$ResponseHandler;", "toResponseData"):
            ("Lcom/facebook/react/bridge/WritableMap;", True, "Unlock Pro", "the wrapped byte[] call the hook rewrites around"),
        ("Lcom/ammarahmed/mmkv/RNMMKVModule;", "install"):
            ("Z", True, "Material You theme", "MMKV module init; injects after the nativeInstall call"),
        ("Lcom/ammarahmed/mmkv/RNMMKVModule;", "nativeInstall"):
            ("V", True, "Material You theme", "the MMKV JSI binding the hook follows"),
    },
    # IMDb:
    #   IMDb keeps its own class and method names (com.imdb.*), so the fingerprints pin
    #   those class/method anchors directly and fail loudly if a future build renames one.
    #   The Play services availability check is the exception: its class/method are
    #   Minified GMS internals, so GmsCore support anchors it on the
    #   (Context, int)I signature plus a unique log string; STRINGS below checks that
    #   literal.
    "IMDb": {
        ("Lcom/imdb/advertising/AmazonAdInitter;", "init"):
            ("V", True, "Hide ads", "ad-network init entry: Amazon Publisher Services and Google Mobile Ads"),
        ("Lcom/imdb/advertising/amazonpublisherservice/AmazonPublisherServiceCoordinator;", "updateThirdPartyAdsEligibility"):
            ("V", True, "Hide ads", "server-gated third-party ad eligibility writer, pinned false"),
        ("Lcom/imdb/advertising/network/ConsumerIMDbAdsZukoDataService;", "displayAdsForApp"):
            ("Lkotlinx/coroutines/flow/Flow;", True, "Hide ads", "IMDb's own DisplayAdsForApp query, answered with emptyFlow"),
        ("Lcom/imdb/advertising/network/IMDbAdsDataService;", "videoPlayback"):
            ("Lkotlinx/coroutines/flow/Flow;", True, "Hide ads", "video ad request before trailers, showPreroll forced false"),
        ("Lcom/imdb/mobile/metrics/Comscore;", "notifyStart"):
            ("V", True, "Block tracking", "comScore Analytics.start(context) entry"),
        ("Lcom/imdb/mobile/metrics/BranchInjectable;", "initSessionWhenSafe"):
            ("Ljava/lang/Object;", True, "Block tracking", "Branch session init (suspend), forced to Unit"),
        ("Lcom/imdb/mobile/notifications/PinpointCoordinator;", "isActive"):
            ("Z", True, "Block tracking", "AWS Pinpoint on/off gate, forced false"),
        ("Lcom/imdb/mobile/notifications/PinpointCoordinator;", "getPinpointManager"):
            ("Lcom/amazonaws/mobileconnectors/pinpoint/PinpointManager;", True, "Block tracking", "lazy Pinpoint manager getter, forced null"),
        ("Lcom/imdb/mobile/notifications/PinpointEventCoordinator;", "firstLaunch"):
            ("V", True, "Block tracking", "first-launch Pinpoint analytics event"),
        ("Lcom/imdb/mobile/notifications/PinpointCoordinator;", "reportSubscriptionMetrics"):
            ("V", True, "Block tracking", "Amazon Pmet subscription metrics report"),
        ("Lcom/imdb/mobile/metrics/ClickStreamBufferImpl;", "add"):
            ("V", True, "Block tracking", "Amazon clickstream buffer writer"),
        ("Lcom/imdb/mobile/imdbloggingsystem/tr/ClickstreamTimer;", "start"):
            ("V", True, "Block tracking", "Amazon clickstream periodic timer"),
        ("Lcom/imdb/mobile/metrics/InstallReferrerRetriever;", "retrieve"):
            ("V", True, "Block tracking", "Play install-referrer lookup"),
        ("Lcom/imdb/mobile/user/privacy/UserPrivacy;", "isBrazeAllowed"):
            ("Z", True, "Disable Braze", "Braze start gate; forced false"),
        ("Lcom/imdb/mobile/rateapp/RateAppDialog;", "shouldAlwaysShow"):
            ("Z", True, "Hide rating prompt", "startup rating dialog, always-show check"),
        ("Lcom/imdb/mobile/rateapp/RateAppDialog;", "wantToShow"):
            ("Z", True, "Hide rating prompt", "startup rating dialog, scheduling check"),
        ("Lcom/imdb/mobile/IMDbApplication;", "onCreate"):
            ("V", True, "GmsCore support", "application start hook: MicroG-RE presence check"),
    },
    # Yahoo Finance:
    #   Only the anchors the patches name by class and method are listed. The Sponsored Moments
    #   ad-shape methods, the quote-tab modules, the pop-up arbiter step and the WebView clients
    #   are found by structural predicates or signatures, which this script cannot evaluate;
    #   the authoritative check for those stays a `--validate` apply.
    "Yahoo Finance": {
        ("Lcom/yahoo/mobile/client/android/finance/config/c;", "a"):
            ("Z", True, "Disable AI / Hide Plus upsells / Hide pop-ups / Skip ads / Block analytics",
             "feature flag value accessor with overrides; offFlags gate"),
        ("Lcom/yahoo/mobile/client/android/finance/config/c;", "c"):
            ("Z", True, "Disable AI / Hide Plus upsells / Hide pop-ups / Skip ads / Block analytics",
             "feature flag server value; offFlags gate"),
        ("Lcom/vzmedia/android/videokit/config/VideoKitAdsConfig;", "<init>"):
            ("V", True, "Skip ads", "Video 2.0 pencil ad config; ads flag forced off"),
        ("Lcom/verizondigitalmedia/mobile/client/android/sapiMediaItemProvider/config/SapiMediaItemProviderConfig;",
         "isAdsOptOut"):
            ("Z", True, "Skip ads", "video player ads opt-out; forced true"),
        ("Lcom/verizondigitalmedia/mobile/client/android/sapiMediaItemProvider/config/SapiMediaItemProviderConfig;",
         "getThunderballAdbreaksEndpoint"):
            ("Ljava/lang/String;", True, "Skip ads", "video ad-break URL; pointed at an unresolvable host"),
        ("Lcom/verizondigitalmedia/mobile/client/android/sapiMediaItemProvider/config/SapiMediaItemProviderConfig;",
         "getThunderballAdsEndpoint"):
            ("Ljava/lang/String;", True, "Skip ads", "video ads URL; pointed at an unresolvable host"),
    },
}

# App -> (class, method) -> parameter lists that must each be present.
# Fingerprint `parameters` are matched with startswith(), so "L" pins any reference type.
REQUIRED_PARAMS = {
    "Symfonium": {
        ("Lffc;", "o"): [[]],
        ("Lffc;", "x"): [["J"]],
        ("Lffc;", "b"): [["Lnr2;"]],
        ("Lffc;", "A"): [["Lnr2;"]],
        ("Lapp/symfonik/init/HandlerInitializable$handler$1;", "init"): [["I"]],
    },
    "atvTools": {
        ("LN8/e;", "<init>"): [["Ldev/vodik7/atvtools/App;", "Ljava/util/List;"]],
        ("LH4/j;", "toString"): [[]],
        ("Ldev/vodik7/atvtools/PremiumActivity;", "onCreate"): [["Landroid/os/Bundle;"]],
        ("Lcom/google/android/gms/internal/consent_sdk/Y0;", "c"): [
            ["Landroid/app/Activity;", "L", "L", "L"],
        ],
        ("LI8/j;", "invokeSuspend"): [["Ljava/lang/Object;"]],
        ("LI8/l;", "b"): [["Ljava/lang/Exception;"]],
        ("Ldev/vodik7/atvtools/MainActivity;", "n"): [[]],
        ("LS8/k;", "e"): [["L", "L", "I"]],
    },
    "1Weather": {
        ("Lcom/oneweather/common/preference/CommonPrefManager;", "H2"): [[]],
        ("Lcom/oneweather/common/preference/CommonPrefManager;", "I2"): [[]],
        ("Lcom/oneweather/premium/domain/usecase/SyncPremiumDataUseCase;", "b"): [
            [
                "Z",
                "Ljava/lang/String;",
                "Lcom/oneweather/premium/data/model/PurchaseTokenDetails;",
                "Lkotlin/coroutines/Continuation;",
            ],
        ],
        ("Lcom/oneweather/premium/data/pref/EntitlementsPrefManager;", "B"): [[]],
        ("Lcom/oneweather/remotelibrary/sources/firebase/models/TodayCardsOderMap;", "getTodayCards"): [
            [],
        ],
        ("Lcom/oneweather/remotelibrary/sources/firebase/models/SkylaRemoteConfig;", "isSkylaFeatureEnabled"): [
            [],
        ],
        ("Lcom/oneweather/common/others/AppsFlyerSdk;", "g"): [
            [
                "Landroid/content/Context;",
                "Lcom/oneweather/common/preference/CommonPrefManager;",
                "Ljava/lang/String;",
                "Z",
                "Lcom/appsflyer/AppsFlyerConversionListener;",
                "Lcom/oneweather/flavour/FlavourManager;",
            ],
        ],
        ("Lcom/oneweather/blendadsdk/GoogleMobileAdsConsentManager;", "f"): [
            ["Landroid/app/Activity;", "L"],
        ],
        ("Lcom/oneweather/blendadsdk/BlendAdSdkManager;", "F"): [
            ["Lkotlin/coroutines/Continuation;"],
        ],
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "logEvent"): [
            ["Ljava/lang/String;", "Landroid/os/Bundle;"],
        ],
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "setUserProperty"): [
            ["Ljava/lang/String;", "Ljava/lang/String;"],
        ],
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "setUserId"): [
            ["Ljava/lang/String;"],
        ],
        ("Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;", "b"): [
            ["Lcom/owlabs/analytics/events/Event;"],
        ],
        ("Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;", "a"): [
            ["Ljava/lang/String;", "Ljava/lang/Object;"],
        ],
        ("Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;", "d"): [
            ["Ljava/util/Map;"],
        ],
        ("Lcom/moengage/core/analytics/MoEAnalyticsHelper;", "trackEvent"): [
            ["Landroid/content/Context;", "Ljava/lang/String;", "Lcom/moengage/core/Properties;"],
        ],
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "b"): [
            ["Lcom/owlabs/analytics/events/Event;"],
        ],
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "a"): [
            ["Ljava/lang/String;", "Ljava/lang/Object;"],
        ],
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "d"): [
            ["Ljava/util/Map;"],
        ],
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;", "c"): [
            ["Ljava/util/HashMap;"],
        ],
        ("Lcom/oneweather/common/dataStore/tracker/DataStoreInitiator;", "b"): [
            [],
        ],
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "d"): [
            ["Ljava/lang/String;"],
        ],
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "e"): [
            ["Ljava/lang/Throwable;"],
        ],
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "f"): [
            ["Ljava/lang/String;", "Ljava/lang/String;"],
        ],
        ("Lcom/oneweather/core/crashlytics/CrashlyticsManager;", "g"): [
            ["Ljava/lang/String;"],
        ],
    },
    "Calm": {
        ("Lcom/calm/android/data/subscription/Subscription;", "getValid"): [[]],
        ("Lt5g;", "B"): [[]],
        ("Lttb;", "I"): [
            ["Lcom/calm/android/data/Guide;"],
        ],
        ("Ljt0;", "x"): [
            ["Lcom/calm/android/data/packs/PackCell;"],
        ],
        ("Lcom/calm/android/data/packs/PackItem;", "isUnlocked"): [[]],
        ("Lcom/calm/android/data/packs/ActionData;", "isLocked"): [[]],
    },
    "Sleep as Android": {
        ("Lcom/urbandroid/sleep/share/analytics/FirebaseAnalyticsManager;", "canEnableAnalyticsGlobally"):
            [["Landroid/content/Context;"]],
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "setAnalyticsCollectionEnabled"):
            [["Z"]],
    },
    "SnoreLab": {
        # The premium-status constructor: six booleans, then the expiry date and order id
        # reference types, then freeTrialAvailable.
        ("Ligc;", "<init>"):
            [["Z", "Z", "Z", "Z", "Z", "Z", "L", "L", "Z"]],
        ("Lwde;", "<init>"):
            [["Landroid/content/SharedPreferences;", "L"]],
        ("Lwde;", "a"):
            [[]],
        # AppsFlyer: the listener typealias resolves to com.appsflyer.share in DEX.
        ("Lcom/appsflyer/internal/AFa1tSDK;", "init"):
            [[
                "Ljava/lang/String;",
                "Lcom/appsflyer/share/AppsFlyerConversionListener;",
                "Landroid/content/Context;",
            ]],
        ("Lcom/appsflyer/internal/AFa1tSDK;", "start"):
            [[], ["Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;"]],
        ("Lcom/appsflyer/internal/AFa1tSDK;", "logEvent"):
            [
                ["Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"],
                [
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "Ljava/util/Map;",
                    "Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;",
                ],
            ],
        ("Lg53;", "<init>"):
            [["L", "L", "I", "I", "Ljava/util/List;", "Z", "Z", "Z", "L"]],
        # The user-data model has the 18-argument constructor (also used by the generated
        # copy) and the 19-argument masked synthetic for default arguments; both default
        # permissionThirdPartyTracking to true and both are patched.
        ("Lgee;", "<init>"):
            [
                [
                    "L", "L", "L", "L", "L", "L", "Z",
                    "L", "L", "L", "L",
                    "Z", "Z", "Z", "Z", "L", "Z", "Z",
                ],
                [
                    "I", "L", "L", "L", "L", "L", "L", "Z",
                    "L", "L", "L", "L",
                    "Z", "Z", "Z", "Z", "L", "Z", "Z",
                ],
            ],
    },
    "NYT Games": {
        ("Lcom/nytimes/games/integrations/subauth/library/SubauthEntitlementClientImpl;", "P"): [[]],
        ("Lcom/nytimes/games/designsystem/theme/ExtendedColorsKt;", "<clinit>"): [[]],
        ("Lcom/datadog/android/Datadog;", "b"): [
            [
                "Lcom/nytimes/games/core/ReleaseAppCrosswordApplication;",
                "Lcom/datadog/android/core/configuration/Configuration;",
            ],
        ],
        ("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;", "isAutomaticDataCollectionEnabled"): [
            [],
        ],
        ("Lcom/appsflyer/internal/AFb1tSDK;", "init"): [
            [
                "Ljava/lang/String;",
                "Lcom/appsflyer/AppsFlyerConversionListener;",
                "Landroid/content/Context;",
            ],
        ],
        # start() has three overloads; the app calls start(Context)V.
        ("Lcom/appsflyer/internal/AFb1tSDK;", "start"): [["Landroid/content/Context;"]],
        ("Lcom/appsflyer/internal/AFb1tSDK;", "getAppsFlyerUID"): [["Landroid/content/Context;"]],
    },
    "Chess.com": {
        # Activity.onCreate is overloaded in the framework; the screen's override takes a Bundle.
        ("Lcom/chess/features/more/themes/settings/ThemeSettingsActivity;", "onCreate"): [
            ["Landroid/os/Bundle;"],
        ],
    },
    "Notesnook": {
        ("Lcom/facebook/react/modules/network/NetworkingModule$sendRequestInternal$2;", "onResponse"): [
            ["Lokhttp3/Call;", "Lokhttp3/Response;"],
        ],
        ("Lcom/facebook/react/modules/network/NetworkingModule$ResponseHandler;", "toResponseData"): [
            ["[B"],
        ],
        ("Lcom/ammarahmed/mmkv/RNMMKVModule;", "install"): [[]],
        ("Lcom/ammarahmed/mmkv/RNMMKVModule;", "nativeInstall"): [
            ["J", "Ljava/lang/String;"],
        ],
    },
    "Nova Launcher": {
        ("Lve0/m1;", "b"): [[]],
        ("Ljj0/g2;", "a"): [["Landroid/content/SharedPreferences;"]],
        ("Lag0/h1;", "A"): [["Landroid/content/Context;"]],
        ("Lvm/e0;", "R"): [["Landroid/content/Context;"]],
        ("Lwf0/b;", "c"): [["Landroid/content/Context;", "Z", "L", "Z"]],
        ("Lrj0/b;", "a"): [["J", "J", "[B", "L"]],
        ("Lbf0/d;", "a"): [[]],
        ("Lxg0/d;", "b"): [["Ljava/lang/String;"]],
        ("La00/c;", "run"): [[]],
        ("Lix/a;", "m"): [["Ljava/lang/String;", "Z", "L", "L", "F", "F", "F", "L", "I"]],
        ("Laj0/k1;", "a"): [["Ljava/lang/Object;", "Ljava/lang/Object;"]],
        ("Lsi0/c;", "c"): [["Z", "Z", "Z", "Z", "Z"]],
    },
    "Yahoo Finance": {
        ("Lcom/yahoo/mobile/client/android/finance/config/c;", "a"): [[]],
        ("Lcom/yahoo/mobile/client/android/finance/config/c;", "c"): [[]],
        ("Lcom/vzmedia/android/videokit/config/VideoKitAdsConfig;", "<init>"): [
            ["Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z"],
        ],
        ("Lcom/verizondigitalmedia/mobile/client/android/sapiMediaItemProvider/config/SapiMediaItemProviderConfig;",
         "isAdsOptOut"): [[]],
        ("Lcom/verizondigitalmedia/mobile/client/android/sapiMediaItemProvider/config/SapiMediaItemProviderConfig;",
         "getThunderballAdbreaksEndpoint"): [[]],
        ("Lcom/verizondigitalmedia/mobile/client/android/sapiMediaItemProvider/config/SapiMediaItemProviderConfig;",
         "getThunderballAdsEndpoint"): [[]],
    },
    "Duolingo": {
        ("Lcom/duolingo/data/signuplogin/LoginRequest$EmailLoginRequest;", "<init>"): [
            ["Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "L"],
        ],
        ("Lcom/duolingo/core/energy/models/EnergyConfig;", "<init>"): [
            ["I", "I", "J", "J", "J", "I", "J", "Ljava/lang/Integer;"],
            ["I", "I", "I", "J", "J", "J", "I", "J", "Ljava/lang/Integer;", "Z"],
        ],
        ("Lcom/duolingo/data/session/state/RampupTimerState$Paused;", "<init>"): [
            ["I", "L"],
        ],
        ("Lcom/duolingo/data/session/state/RampupTimerState$Tick;", "<init>"): [
            ["I"],
        ],
    },
    "FolderSync": {
        ("Ldk/tacit/foldersync/services/VersionFeaturesConfig;", "<init>"): [
            ["Ldk/tacit/foldersync/services/VersionIdentifier;", "Z", "Z", "Z"],
        ],
        ("Ldk/tacit/foldersync/services/AppPreferenceManager;", "p"): [
            [],
        ],
        ("Ldk/tacit/foldersync/services/AppPreferenceManager;", "q"): [
            [],
        ],
        ("Ldk/tacit/foldersync/services/AppErrorReportingManager;", "a"): [
            ["Z"],
        ],
        ("Ldk/tacit/android/foldersync/ads/AdManagerAdMob;", "d"): [
            [
                "Ldk/tacit/android/foldersync/activity/MainActivity;",
                "Z",
                "Ldk/tacit/android/foldersync/activity/a;",
            ],
        ],
        ("Ldk/tacit/android/foldersync/ads/AdManagerAdMob;", "c"): [
            ["Landroid/app/Activity;"],
        ],
        ("Ldk/tacit/android/foldersync/ads/AdManagerAdMob;", "e"): [
            ["Landroid/app/Activity;"],
        ],
        ("Ldk/tacit/android/foldersync/ui/settings/SettingsViewModel;", "e"): [
            [],
        ],
        ("Ldk/tacit/foldersync/ui/screens/settings/SettingsViewModel;", "e"): [
            [],
        ],
    },
    "Projectivy Launcher": {
        ("Lcom/spocky/projengmenu/PTApplication;", "<init>"): [[]],
        ("Lcom/spocky/projengmenu/PTApplication;", "d"): [["Z"]],
    },
    "nzb360": {
        ("Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper;", "isAASubscriptionActive"): [[]],
        ("Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper;", "isUnlocked"): [
            ["Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper$Service;", "Z"],
        ],
        # Both overloads of the inverted wrapper.
        ("Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper;", "isLocked"): [
            ["Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper$Service;"],
            ["Lcom/kevinforeman/nzb360/helpers/NZB360LicenseHelper$Service;", "Z"],
        ],
        ("Lcom/kevinforeman/nzb360/upgradecenter/Contract$UIState;", "isSubscribed"): [[]],
        ("Lcom/kevinforeman/nzb360/helpers/AnalyticsManager$Companion;", "applyDataCollectionEnabled"): [
            ["Landroid/content/Context;", "Z"],
        ],
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "a"): [
            ["Ljava/lang/String;", "Landroid/os/Bundle;"],
        ],
    },
    "Sparkle TV": {
        ("Lse/hedekonsult/sparkle/MainActivity;", "onCreate"):
            [["Landroid/os/Bundle;"]],
        ("Lse/hedekonsult/utils/LibUtils;", "x"): [["Lse/hedekonsult/sparkle/MainActivity;"]],
        ("Lse/hedekonsult/utils/LibUtils;", "h"):
            [["Landroid/content/Context;", "Ljava/util/ArrayList;"]],
        ("Lse/hedekonsult/utils/LibUtils;", "y"):
            [["Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"]],
        ("Lse/hedekonsult/utils/LibUtils;", "p"): [["Landroid/content/Context;"]],
        ("Lse/hedekonsult/utils/LibUtils;", "q"): [["Landroid/content/Context;"]],
        ("Li9/d0;", "a"): [[]],
    },
    "IMDb": {
        ("Lcom/imdb/advertising/AmazonAdInitter;", "init"): [[]],
        ("Lcom/imdb/advertising/amazonpublisherservice/AmazonPublisherServiceCoordinator;", "updateThirdPartyAdsEligibility"): [
            ["Ljava/lang/Boolean;"],
        ],
        ("Lcom/imdb/advertising/network/ConsumerIMDbAdsZukoDataService;", "displayAdsForApp"): [
            [
                "Lcom/imdb/advertising/InlineAdLayout;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Lcom/imdb/mobile/consts/Identifier;",
                "Ljava/util/List;",
                "Ljava/lang/String;",
            ],
        ],
        ("Lcom/imdb/advertising/network/IMDbAdsDataService;", "videoPlayback"): [
            [
                "Ljava/lang/String;",
                "Ltype/AdParametersApp;",
                "Z",
                "Z",
                "Z",
            ],
        ],
        ("Lcom/imdb/mobile/metrics/Comscore;", "notifyStart"): [[]],
        ("Lcom/imdb/mobile/metrics/BranchInjectable;", "initSessionWhenSafe"): [
            [
                "Lkotlinx/coroutines/CoroutineScope;",
                "Lkotlin/coroutines/Continuation;",
            ],
        ],
        ("Lcom/imdb/mobile/notifications/PinpointCoordinator;", "isActive"): [[]],
        ("Lcom/imdb/mobile/notifications/PinpointCoordinator;", "getPinpointManager"): [[]],
        ("Lcom/imdb/mobile/notifications/PinpointEventCoordinator;", "firstLaunch"): [[]],
        ("Lcom/imdb/mobile/notifications/PinpointCoordinator;", "reportSubscriptionMetrics"): [[]],
        ("Lcom/imdb/mobile/metrics/ClickStreamBufferImpl;", "add"): [
            ["Lcom/imdb/mobile/metrics/ClickStreamInfo;"],
        ],
        ("Lcom/imdb/mobile/imdbloggingsystem/tr/ClickstreamTimer;", "start"): [[]],
        ("Lcom/imdb/mobile/metrics/InstallReferrerRetriever;", "retrieve"): [[]],
        ("Lcom/imdb/mobile/user/privacy/UserPrivacy;", "isBrazeAllowed"): [[]],
        ("Lcom/imdb/mobile/rateapp/RateAppDialog;", "shouldAlwaysShow"): [[]],
        ("Lcom/imdb/mobile/rateapp/RateAppDialog;", "wantToShow"): [[]],
        ("Lcom/imdb/mobile/IMDbApplication;", "onCreate"): [[]],
    },
    "Trakt": {
        ("Lrt3;", "u"): [
            ["Ljava/lang/Object;"],
        ],
        ("Lcom/google/firebase/analytics/FirebaseAnalytics;", "a"): [
            ["Ljava/lang/String;", "Landroid/os/Bundle;"],
        ],
        ("Li33;", "p"): [
            [],
        ],
        ("Ltv/trakt/trakt/common/model/User;", "<init>"): [
            [
                "Ltv/trakt/trakt/common/model/Ids;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Z", "Z", "Z", "Z",
                "Ljava/lang/Integer;",
                "Z",
                "Ltv/trakt/trakt/common/model/User$Images;",
                "Ltv/trakt/trakt/common/model/User$Streamings;",
                "Ltv/trakt/trakt/common/model/User$Settings;",
                "Ltv/trakt/trakt/common/model/VipVeteran;",
                "Ljava/lang/String;",
            ],
            [
                "I",
                "Ltv/trakt/trakt/common/model/Ids;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Z", "Z", "Z", "Z",
                "Ljava/lang/Integer;",
                "Z",
                "Ltv/trakt/trakt/common/model/User$Images;",
                "Ltv/trakt/trakt/common/model/User$Streamings;",
                "Ltv/trakt/trakt/common/model/User$Settings;",
                "Ltv/trakt/trakt/common/model/VipVeteran;",
                "Ljava/lang/String;",
            ],
        ],
    },
}


# App -> literal strings that must be present in the app's DEX. These back fingerprints whose
# only anchor is a string literal: an obfuscated class or method name would not survive an update,
# so the name tables above cannot check them.
STRINGS = {
    "Solid Explorer": {
        "LicenseDetails(state=": "Enable Pro: toString of the licence record",
        "initialize() done: state=": "Enable Pro: licensing manager start",
    },
    # Symfonium: the license manager class and trial banner are found by literal, and the
    # shared signature patch finds the certificate header write by its header name.
    "Symfonium": {
        "S2V5Q2hlY2s=":
            "Unlock Premium: license manager class anchor (Base64 KeyCheck)",
        "Probably soon":
            "Unlock Premium: trial-expiry banner anchor",
        "X-Android-Cert":
            "signature spoof: certificate header anchor",
    },
    # atvTools: the billing helper constructor and Purchase model fingerprints anchor on
    # these literals because the class names are R8-renamed.
    "atvTools": {
        "Please provide a valid listener for purchases updates.":
            "Unlock Premium: BillingHelper constructor anchor",
        "Pending purchases for one-time products must be supported.":
            "Unlock Premium: BillingHelper constructor anchor",
        "Purchase. Json: ":
            "Unlock Premium: Purchase class anchor",
        "X-Android-Cert":
            "signature spoof: certificate header anchor",
        "6D3A016B65DB4EDF76645932523C39CB":
            "Disable tracking: MobileAds init coroutine anchor",
        "FirebaseCrashlytics component is not present.":
            "Disable tracking: app Crashlytics non-fatal reporter anchor",
        "ca-app-pub-1323206818029944/1991905103":
            "Disable tracking: app-open ad unit anchor",
        "ca-app-pub-1323206818029944/7002676903":
            "Disable tracking: native ad unit anchor",
    },
    # 1Weather: the two CommonPrefManager premium fingerprints anchor only on these
    # literals (the getters are R8-renamed), so the string table is the fast pre-check for
    # them.
    "1Weather": {
        "isPremiumUser": "Unlock Premium: CommonPrefManager premium flag anchor",
        "user_plan": "Unlock Premium: EntitlementsPrefManager stored-plan anchor",
    },
    # SnoreLab: the premium-status fingerprint finds the class through its
    # `toString()` literal because the obfuscated class name changes with every build.
    "SnoreLab": {
        " requires Google Play services, but their signature is invalid.":
            "GmsCore support: GooglePlayServicesAvailableFingerprint signature + log-string anchor",
        "androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL":
            "GmsCore support: CredentialProviderFactoryFingerprint signature + string anchor",
        "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;":
            "GmsCore support: CredentialProviderVersionCheckFingerprint class",
        "SnoreLabPremiumStatus(subscriptionPremium=":
            "Enable Premium: SnoreLabPremiumStatus class anchor",
    },
    # Projectivy Launcher: the tracking fingerprints anchor only on these literals (the
    # obfuscated class and method names move with every build), so the string table is the
    # fast pre-check for them.
    "Projectivy Launcher": {
        "item_category":
            "Disable tracking: analytics event helper (PTUtils.e)",
        "Firebase Performance is Enabled":
            "Disable tracking: Firebase Performance enable setter",
        "com.google.android.gms.ads.identifier.service.START":
            "Disable tracking: advertising-ID service bind",
        "https://firebaseinstallations.googleapis.com/v1/":
            "Disable tracking: Installations URL builder",
        "firebase-settings.crashlytics.com":
            "Disable tracking: Crashlytics settings URL builder",
    },
    "Trakt": {
        "mobile_https_auth_callback_enabled_2":
            "Fix sign-in: Remote Config key read by the auth coroutine",
        "androidx.browser.auth.category.AuthTab":
            "Fix sign-in: AuthTab capability check querying the browser filter",
    },
    "Nova Launcher": {
        "695bd40ef9ffbd57cae4c31d645e4a3d":
            "Disable telemetry: Amplitude API key, the initialiser's only anchor",
        "https://api.novalauncher.com/stats/rawDataLog/%016x/%d":
            "Disable telemetry: Novalytics raw-data upload anchor",
        "https://api.novalauncher.com/mediationconfig.json":
            "Disable telemetry: ad-mediation config fetch anchor",
    },
    "IMDb": {
        " requires Google Play services, but their signature is invalid.":
            "GmsCore support: GooglePlayServicesAvailableFingerprint signature + log-string anchor",
    },
    "Chess.com": {
        " requires Google Play services, but their signature is invalid.":
            "GmsCore support: GooglePlayServicesAvailableFingerprint signature + log-string anchor",
        "androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL":
            "GmsCore support: CredentialProviderFactoryFingerprint signature + string anchor",
        "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;":
            "GmsCore support: CredentialProviderVersionCheckFingerprint class",
    },
    "Duolingo": {
        " requires Google Play services, but their signature is invalid.":
            "GmsCore support: GooglePlayServicesAvailableFingerprint signature + log-string anchor",
        "androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL":
            "GmsCore support: CredentialProviderFactoryFingerprint signature + string anchor",
        "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;":
            "GmsCore support: CredentialProviderVersionCheckFingerprint class",
    },
    "Yahoo Finance": {
        " requires Google Play services, but their signature is invalid.":
            "GmsCore support: GooglePlayServicesAvailableFingerprint signature + log-string anchor",
        "Sponsored Moments Ad placeholder":
            "Skip ads: Google Ad Manager slot placeholder composable anchor",
        "Cache serve: ad served from queue":
            "Skip ads: Sponsored Moments ad cache serve anchor",
        "GAM_AD_REQUEST":
            "Skip ads: Google Ad Manager request type anchor",
        "PREF_HOME_DEFAULT_WATCHLIST_CREATED":
            "Disable default watchlist: legacy onboarding seed coroutine anchor",
    },
}


class Dex:
    def __init__(self, data):
        self.d = data
        self.n_str, self.o_str = struct.unpack_from("<II", data, 56)
        self.n_type, self.o_type = struct.unpack_from("<II", data, 64)
        self.n_proto, self.o_proto = struct.unpack_from("<II", data, 72)
        self.n_method, self.o_method = struct.unpack_from("<II", data, 88)

    def u32(self, off):
        return struct.unpack_from("<I", self.d, off)[0]

    def u16(self, off):
        return struct.unpack_from("<H", self.d, off)[0]

    def string(self, i):
        off = self.u32(self.o_str + 4 * i)
        o, length, shift = off, 0, 0
        while True:
            b = self.d[o]
            o += 1
            length |= (b & 0x7F) << shift
            shift += 7
            if not b & 0x80:
                break
        return self.d[o:o + length].decode("utf-8", "replace")

    def strings(self):
        for i in range(self.n_str):
            yield self.string(i)

    def type(self, i):
        return self.string(self.u32(self.o_type + 4 * i))

    def proto(self, i):
        _, ret_i, params_off = struct.unpack_from("<III", self.d, self.o_proto + 12 * i)
        params = []
        if params_off:
            n = self.u32(params_off)
            params = [self.type(self.u16(params_off + 4 + 2 * k)) for k in range(n)]
        return self.type(ret_i), params

    def methods(self):
        for i in range(self.n_method):
            c, p, n = struct.unpack_from("<HHI", self.d, self.o_method + 8 * i)
            yield self.type(c), self.string(n), self.proto(p)


def _dex_blobs(z):
    """Yield (label, bytes) for every DEX this archive carries.

    A plain APK has the DEX files at the top level. APKM/XAPK/APKS bundles (e.g. the
    NYT Games or SnoreLab downloads) keep the code in a nested `base.apk`, so that is
    opened too instead of silently finding no classes.
    """
    dex_names = sorted(
        n for n in z.namelist() if n.startswith("classes") and n.endswith(".dex")
    )
    if dex_names:
        for name in dex_names:
            yield name, z.read(name)
        return

    apks = sorted(
        (n for n in z.namelist() if n.endswith(".apk") and "/" not in n),
        key=lambda n: (n != "base.apk", n),
    )
    for apk in apks:
        with zipfile.ZipFile(io.BytesIO(z.read(apk))) as inner:
            for name in sorted(
                n for n in inner.namelist() if n.startswith("classes") and n.endswith(".dex")
            ):
                yield f"{apk}!{name}", inner.read(name)


def scan(path):
    """Return the class descriptors and every method signature seen per (class, name)."""
    classes = set()
    found = {}
    with zipfile.ZipFile(path) as z:
        for name, blob in _dex_blobs(z):
            dex = Dex(blob)
            for cls, meth, (ret, params) in dex.methods():
                classes.add(cls)
                # The DEX method_ids table lists every referenced method, so the same declared
                # method can appear many times (and in several DEX files); keep one entry per
                # signature, remembering the first DEX that referenced it.
                entry = (ret, tuple(params))
                found.setdefault((cls, meth), {}).setdefault(entry, name)
    return classes, found


def scan_strings(path, wanted):
    """Return the wanted literals that the archive's DEX string tables do not contain."""
    missing = set(wanted)
    with zipfile.ZipFile(path) as z:
        for _name, blob in _dex_blobs(z):
            for value in Dex(blob).strings():
                missing.discard(value)
            if not missing:
                break
    return missing


def signature_matches(signature, expected):
    """Whether a scanned signature matches an expected parameter list.

    Parameter types are compared with `startswith`, mirroring Morphe's prefix matching, so a
    short entry such as "L" pins any reference type without pinning the obfuscated class. The
    return type is compared exactly, by the caller, because a fingerprint that names a method
    by its return type has nothing else to go on.
    """
    _dexname, _ret, params = signature
    return len(params) == len(expected) and all(
        actual.startswith(prefix) for actual, prefix in zip(params, expected, strict=True)
    )


def required_signatures_present(signatures, required):
    """Whether every expected parameter list is present among the scanned signatures."""
    return all(
        any(signature_matches(signature, expected) for signature in signatures)
        for expected in required
    )


def main(path):
    classes, found = scan(path)

    apps = [app for app, marker in MARKERS.items() if any(c.startswith(marker) for c in classes)]
    if not apps:
        print("no supported app class found in", path)
        return 2

    ok = True
    for app in apps:
        print(f"[{app}]")
        for key, (ret, required, patch, why) in TARGETS[app].items():
            entries = found.get(key, {})
            signatures = [
                (dexname, ret, list(params)) for (ret, params), dexname in entries.items()
            ]
            expected = REQUIRED_PARAMS.get(app, {}).get(key)
            same_return = [signature for signature in signatures if signature[1] == ret]
            matches = bool(same_return) and (
                expected is None or required_signatures_present(same_return, expected)
            )
            status = "OK  " if matches else ("MISS" if required else "skip")
            dexname = signatures[0][0] if signatures else "-"
            sig = "; ".join(
                f"({''.join(params)}){fret}" for _dexname, fret, params in signatures
            ) or "-"
            print(f"  {status} {key[0]:<46} {key[1]:<28} {sig:<34} {dexname:<12} {patch}: {why}")
            ok = ok and (bool(signatures) and matches or not required)

        if STRINGS.get(app):
            missing = scan_strings(path, STRINGS[app])
            for literal, why in STRINGS[app].items():
                present = literal not in missing
                print(f"  {'OK  ' if present else 'MISS'} string {literal:<40} {why}")
                ok = ok and present
        print()

    print("all required fingerprints resolved" if ok else "MISSING REQUIRED FINGERPRINTS")
    return 0 if ok else 1


if __name__ == "__main__":
    if len(sys.argv) != 2:
        print(__doc__)
        sys.exit(2)
    sys.exit(main(sys.argv[1]))
