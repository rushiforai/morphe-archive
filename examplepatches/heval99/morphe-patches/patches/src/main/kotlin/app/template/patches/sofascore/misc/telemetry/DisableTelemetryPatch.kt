package app.template.patches.sofascore.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.telemetry.forceAnalyticsDeactivated

// The concrete AppsFlyer implementation (AFa1tSDK in 26.10.12) subclasses the public
// AppsFlyerLib, which only declares abstract methods. These are the entry points that send
// data; the push APIs (sendPushNotificationData, ...) are left alone.
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private val APPSFLYER_METHODS = setOf("start", "logEvent", "logSession", "logAdRevenue")

// The settings class is R8-renamed, so its getter is located by the SharedPreferences key it uses.
private const val CRASHLYTICS_COLLECTION_KEY = "firebase_crashlytics_collection_enabled"

// The public Crashlytics API is a kept class again since 26.11.23 (R8-renamed in 26.09.07 to 26.11.16).
private const val FIREBASE_CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
private val CRASHLYTICS_API_METHODS = setOf("recordException", "log", "setCustomKey")
private const val FIREBASE_CRASHLYTICS_NDK = "Lcom/google/firebase/crashlytics/ndk/FirebaseCrashlyticsNdk;"
private val CRASHLYTICS_NDK_METHODS = setOf("prepareNativeSession", "installSignalHandler")

// Firebase Analytics: in this build FirebaseAnalytics no longer declares logEvent, so every event
// funnels through the underlying Google Measurement SDK entry point (a stable library class).
private const val GMS_MEASUREMENT_SDK = "Lcom/google/android/gms/measurement/api/AppMeasurementSdk;"

// forceAnalyticsDeactivated() lives in shared/misc/telemetry/FirebaseAnalyticsDeactivated.kt
// (shared with FotMob, 2026-10-22).

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting."
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    execute {
        // 1. AppsFlyer: start, every logEvent overload, logSession and logAdRevenue (the
        // Flashscore patch's approach), so the SDK never starts sending.
        val appsFlyerPatched = mutableMapOf<String, Int>()
        classDefForEach { classDef ->
            if (classDef.superclass != APPSFLYER_LIB) return@classDefForEach
            mutableClassDefBy(classDef).methods
                .filter { it.name in APPSFLYER_METHODS && it.returnType == "V" && it.implementation != null }
                .forEach {
                    appsFlyerPatched.merge(it.name, 1, Int::plus)
                    it.returnEarly()
                }
        }
        APPSFLYER_METHODS.forEach { name ->
            if ((appsFlyerPatched[name] ?: 0) == 0) throw PatchException("No AppsFlyerLib implementation of $name() found")
        }

        // 2. Firebase Analytics: the manifest switch "firebase_analytics_collection_deactivated"
        // reads as true (see forceAnalyticsDeactivated), and every remaining app event funnels
        // through the Google Measurement SDK entry point.
        forceAnalyticsDeactivated()
        // Every concrete logEvent overload (abstract declarations have no body, rule 2).
        val measurementEvents = mutableClassDefBy(GMS_MEASUREMENT_SDK).methods
            .filter { it.name == "logEvent" && it.returnType == "V" && it.implementation != null }
        if (measurementEvents.isEmpty()) throw PatchException("No concrete AppMeasurementSdk.logEvent found")
        measurementEvents.forEach { it.returnEarly() }

        // 3. Crashlytics (re-anchored 2026-12-01 on 26.11.23, where the public FirebaseCrashlytics class is kept
        // unobfuscated again). (a) The classes holding the collection-enabled pref key include the settings
        // getter (the no-arg boolean that decides whether anything is collected): it answers false. (b) The kept
        // FirebaseCrashlytics API: recordException (both overloads), log and setCustomKey (every overload) return
        // at once. All are concrete void methods, abstract declarations are skipped (rule 2).
        val crashlyticsClasses = classDefByStrings(CRASHLYTICS_COLLECTION_KEY)
        if (crashlyticsClasses.isEmpty()) throw PatchException("No class references $CRASHLYTICS_COLLECTION_KEY")
        var crashlyticsGetters = 0
        for (classDef in crashlyticsClasses) {
            mutableClassDefBy(classDef).methods
                .filter { it.implementation != null }
                .filter { it.returnType == "Z" && it.parameterTypes.isEmpty() }
                .forEach {
                    crashlyticsGetters++
                    it.returnEarly(false)
                }
        }
        // Exactly one: the settings class is R8-merged, a second no-arg boolean would be forced false too.
        if (crashlyticsGetters != 1) throw PatchException("Expected one Crashlytics collection-enabled getter, found $crashlyticsGetters")
        classDefByOrNull(FIREBASE_CRASHLYTICS)?.let { cls ->
            val crashlyticsApiPatched = mutableMapOf<String, Int>()
            mutableClassDefBy(cls.type).methods
                .filter { it.name in CRASHLYTICS_API_METHODS && it.returnType == "V" && it.implementation != null }
                .forEach {
                    crashlyticsApiPatched.merge(it.name, 1, Int::plus)
                    it.returnEarly()
                }
            CRASHLYTICS_API_METHODS.forEach { name ->
                if ((crashlyticsApiPatched[name] ?: 0) == 0) throw PatchException("No concrete FirebaseCrashlytics.$name() found")
            }
        }

        // 3b. Crashlytics NDK (new in 26.11.23): prepareNativeSession is what builds the native session and
        // installs the signal handler / Crashpad (installSignalHandler only does so once a session exists, else
        // it merely sets a flag). Both return at once, so no native handler is installed. The Java side stays
        // consistent: the session id field stays null, hasCrashDataForCurrentSession then answers false, and
        // the core finds no native session files. Static reasoning only, not run on a device.
        classDefByOrNull(FIREBASE_CRASHLYTICS_NDK)?.let { cls ->
            val crashlyticsNdk = mutableClassDefBy(cls.type).methods
                .filter { it.name in CRASHLYTICS_NDK_METHODS && it.returnType == "V" && it.implementation != null }
            if (crashlyticsNdk.map { it.name }.toSet() != CRASHLYTICS_NDK_METHODS) {
                throw PatchException("FirebaseCrashlyticsNdk is missing a concrete ${CRASHLYTICS_NDK_METHODS}")
            }
            crashlyticsNdk.forEach { it.returnEarly() }
        }

        // 4. Sofascore NATS analytics: the app's own first-party event sender (every analytics
        // event, enriched with user_id, analytics_user_id, the account id, the advertising id,
        // device info and geo) returns at once. It is only the event entry point; the NATS
        // client and the live-update connection are not touched.
        SofascoreAnalyticsEventFingerprint.method.apply {
            if (implementation == null) throw PatchException("Sofascore analytics sender has no body")
            returnEarly()
        }

        // 5. Firebase Performance off: ConfigResolver.isPerformanceMonitoringEnabled() returns
        // false, so no traces or network metrics are collected or sent.
        PerformanceMonitoringEnabledFingerprint.method.apply {
            if (implementation == null) throw PatchException("isPerformanceMonitoringEnabled has no body")
            returnEarly(false)
        }

        // 6. Firebase In-App Messaging (2026-11-03): its data-collection getter answers false, so
        // FIAM never fetches campaigns and never logs impressions or clicks. Block marketing
        // notifications only gates the display, so with this step the campaigns never arrive at
        // all, whatever that switch says.
        InAppMessagingDataCollectionFingerprint.method.apply {
            if (implementation == null) throw PatchException("FIAM data-collection getter has no body")
            returnEarly(false)
        }

        // 7. EmojiCompat start-up (2026-11-03): its androidx.startup Initializer returns at once,
        // so no package-manager query for the emoji font provider runs at start-up and no font is
        // downloaded. Every EmojiCompat user in the app is androidx code (AppCompat text views,
        // Compose text, emoji2 views) that checks EmojiCompat.isConfigured() first and then
        // draws emoji with the system font, which is the documented result of removing this
        // initializer.
        mutableClassDefBy(EMOJI_COMPAT_INITIALIZER).methods.singleOrNull {
            it.name == "create" && it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                it.implementation != null
        }?.addInstructionsChecked(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        ) ?: throw PatchException("EmojiCompatInitializer has no create(Context)Object with a body")

        // 8. Facebook app events (2026-12-14): the app's explicit AppEventsLogger sender returns at once. Disable
        // Facebook SDK only turns automatic logging and the advertiser id off, so these explicit events (valuable
        // user and others) were still sent. Every caller ignores it (void); its own opt-out path also just returns.
        // Facebook Login does not use it, so sign-in is unaffected.
        FacebookAppEventFingerprint.method.apply {
            if (implementation == null) throw PatchException("Facebook app-event sender has no body")
            returnEarly()
        }
    }
}
