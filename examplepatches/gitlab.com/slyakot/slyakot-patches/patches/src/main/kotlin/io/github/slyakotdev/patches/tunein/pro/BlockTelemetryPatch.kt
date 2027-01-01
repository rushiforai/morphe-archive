package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

private val DISABLED_TELEMETRY_PROVIDERS = setOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "com.applovin.sdk.AppLovinInitProvider",
    "com.mobilefuse.sdk.MobileFuseSdkInitProvider",
    "com.facebook.ads.AudienceNetworkContentProvider",
    "com.facebook.internal.FacebookInitProvider",
    "com.ironsource.lifecycle.IronsourceLifecycleProvider",
    "com.ironsource.lifecycle.LevelPlayActivityLifecycleProvider",
    "com.bugsnag.android.internal.BugsnagContentProvider",
)

private val DISABLED_TELEMETRY_SERVICES = setOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

private val DISABLED_TELEMETRY_RECEIVERS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
)

private val MANIFEST_OPT_OUT_METADATA = linkedMapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "com.facebook.sdk.AutoInitEnabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block telemetry & tracking",
    description = "Disables TuneIn's event, metric, listening-time, stream-status, and " +
        "attribution reporting; disables third-party analytics, crash, consent, attribution, " +
        "ad-verification, and ad SDKs (Comscore, Bugsnag, Crashlytics, Firebase Analytics & " +
        "Sessions, Braze, Branch.io, Lotame, OneTrust CMP, OM SDK, AdSwizz, Amazon APS, " +
        "AppLovin MAX, MobileFuse, Google Mobile Ads, Facebook SDK, AdServices Measurement); and strips " +
        "Advertising ID and ad-targeting parameters while keeping location (latlon) intact " +
        "for Local Radio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    execute {
        fun Fingerprint.returnVoid() = matchOrNull()?.method?.addInstructions(0, "return-void")

        fun Fingerprint.returnBoolean(value: Boolean) = matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, ${if (value) "0x1" else "0x0"}
                return t0
            """,
        )

        fun Fingerprint.returnEmptyString() = matchOrNull()?.method?.addInstructions(
            0,
            """
                const-string t0, ""
                return-object t0
            """,
        )

        fun Fingerprint.returnUnit() = matchOrNull()?.method?.addInstructions(
            0,
            """
                sget-object t0, LWl/K;->INSTANCE:LWl/K;
                return-object t0
            """,
        )

        fun Fingerprint.returnNullObject() = matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, 0x0
                return-object t0
            """,
        )

        fun Fingerprint.returnUnit43() = matchOrNull()?.method?.addInstructions(
            0,
            """
                sget-object t0, Lepb;->a:Lepb;
                return-object t0
            """,
        )

        // ── 1. TuneIn's own reporting ────────────────────────────────────────────
        // Unified Event Bus (event.platform.tunein.com)
        TuneInReportingEnabledFingerprint.returnBoolean(false)
        TuneInReportingStorageFailureFingerprint.returnBoolean(false)
        UnifiedEventReporterReportFingerprint.returnVoid()
        SendEventsUseCaseSendEventFingerprint.returnUnit()
        SendEventsUseCaseSendSavedFingerprint.returnUnit()

        // Local metrics consolidation
        MetricsReportingEnabledFingerprint.returnBoolean(false)
        BufferedMetricCollectFingerprint.returnVoid()
        MetricConsolidationFlushFingerprint.returnVoid()

        // Legacy events, listening time, stream buffer/status & attribution (Report.ashx / reports.radiotime.com)
        LegacyEventReportFingerprint.returnVoid()
        TuneInApiListeningReportFingerprint.returnVoid()
        WorkManagerListeningReportFingerprint.returnVoid()
        StreamBufferReportFingerprint.returnVoid()
        StreamStatusReportFingerprint.returnVoid()
        DurableAttributionEnqueueFingerprint.returnVoid()

        // ── 2. Third-party analytics, crash, attribution & ad-SDK telemetry ─────
        // Comscore
        ComScoreAllowedFingerprint.returnBoolean(false)
        ComScoreInitFingerprint.returnVoid()

        // CrashReporter (Bugsnag + Crashlytics) — leaving the engine set empty prevents
        // both SDKs from starting without breaking CrashReporter.logException callers.
        CrashReporterInitFingerprint.returnVoid()

        // Braze — invoke official persistent opt-out and no-op identification/event paths.
        BrazeInitSdkFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                iget-object t0, p0, Ldp/k;->a:Landroid/content/Context;
                invoke-static {t0}, Lcom/braze/Braze;->disableSdk(Landroid/content/Context;)V
                return-void
            """,
        )
        BrazeIdentifyAnonymousFingerprint.returnVoid()
        BrazeIdentifyUserFingerprint.returnVoid()
        BrazeLoginFingerprint.returnVoid()
        BrazeLogCustomEventFingerprint.returnVoid()
        BrazeInitLocationAttributesFingerprint.returnVoid()
        BrazeSetLocationAttributesFingerprint.returnVoid()
        BrazeTriggerLoggerFingerprint.returnVoid()
        BrazeConsentWorkerDoWorkFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                new-instance t0, Landroidx/work/c${'$'}a${'$'}c;
                invoke-direct {t0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
                return-object t0
            """,
        )

        // Branch.io
        BranchLoaderDoActionFingerprint.returnVoid()
        BranchTrackEventFingerprint.returnVoid()
        BranchTrackListeningFingerprint.returnVoid()

        // Lotame (ad.crwdcntrl.net)
        LotameSendRequestFingerprint.returnVoid()
        LotameMakeRequestsFingerprint.returnVoid()
        LotameDataCollectionFingerprint.returnVoid()

        // AdSwizz SDK — still invoke onInitialized callback so callers never stall.
        AdswizzInitFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                if-eqz p1, :skip_callback
                invoke-interface {p1}, Lnm/a;->invoke()Ljava/lang/Object;
                :skip_callback
                return-void
            """,
        )
        AdswizzRequestAdsFingerprint.returnVoid()

        // Ad-mediation SDKs (Amazon APS, AppLovin MAX, Google Mobile Ads)
        AmazonSdkInitFingerprint.returnVoid()
        MaxSdkStartFingerprint.returnUnit()
        MaxSdkUpdateFingerprint.returnVoid()
        GamSdkStartFingerprint.returnUnit()
        GamSdkUpdateFingerprint.returnVoid()

        // IAB Open Measurement (OM SDK) ad verification
        OmSdkInitFingerprint.returnVoid()
        OmSdkEnabledFingerprint.returnBoolean(false)

        // OneTrust CMP startup init (cdn.cookielaw.org) & consent banner
        OneTrustOverrideSubjectFingerprint.returnUnit()
        OneTrustDownloadCmpFingerprint.returnUnit()
        OneTrustShouldShowBannerFingerprint.returnBoolean(false)

        // Privacy Sandbox AdServices measurement binding
        AdServicesMeasurementObtainFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, 0x0
                return-object t0
            """,
        )

        // Facebook App Events activation (called from TuneInBaseActivity -> FacebookAuthenticationHelper)
        FacebookActivateAppFingerprint.returnVoid()

        // ── 3. Advertising IDs & ad-targeting params (latlon kept for Local Radio) ──
        AdsSettingsGetAdIdFingerprint.returnEmptyString()
        AdsSettingsLimitAdTrackingFingerprint.returnBoolean(true)
        AdsSettingsGetNonceFingerprint.returnEmptyString()
        AdsSettingsGetPpidFingerprint.returnEmptyString()
        AdsSettingsGetTargetingIdlFingerprint.returnEmptyString()
        NonceControllerFetchFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, 0x0
                return-object t0
            """,
        )

        // ── TuneIn 43.0.1 equivalents ─────────────────────────────────────────────
        // TuneIn's own reporting
        UnifiedEventReporterStartFingerprint43.returnVoid()
        UnifiedEventReporterQueueFingerprint43.returnVoid()
        UnifiedEventReporterBatchFingerprint43.returnVoid()
        UnifiedEventReporterSendFingerprint43.returnUnit43()
        LegacyEventReporterFingerprint43.returnVoid()
        ListeningReporterFingerprint43.returnVoid()
        WorkManagerListeningReporterFingerprint43.returnVoid()
        StreamBufferReporterFingerprint43.returnVoid()
        StreamStatusReporterFingerprint43.returnVoid()
        AttributionReporterFingerprint43.returnVoid()
        BufferedMetricCollectFingerprint43.returnVoid()
        MetricConsolidationShutdownFingerprint43.returnVoid()

        // Metrics preference gates: force analytics.metrics.enabled false in the
        // scheduler and worker lambda so consolidation never runs.
        listOf(MetricsScheduleFlushFingerprint43, MetricsWorkerLambdaFingerprint43).forEach { fingerprint ->
            fingerprint.matchOrNull()?.let { match ->
                val method = match.method
                val instructions = method.implementation!!.instructions.toList()
                val prefIndex = instructions.indices.firstOrNull { index ->
                    instructions[index].opcode == Opcode.CONST_STRING &&
                        (instructions[index] as? ReferenceInstruction)?.reference?.toString() == "analytics.metrics.enabled"
                } ?: -1
                check(prefIndex >= 0) { "Could not locate analytics.metrics.enabled in ${match.originalMethod}" }
                val getIndex = (prefIndex until instructions.size).firstOrNull { index ->
                    instructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                        (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                        "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z"
                } ?: -1
                check(getIndex >= 0) { "Could not locate analytics.metrics getBoolean in ${match.originalMethod}" }
                val result = instructions[getIndex + 1]
                check(result.opcode == Opcode.MOVE_RESULT) { "Unexpected instruction after metrics getBoolean" }
                val reg = (result as OneRegisterInstruction).registerA
                method.replaceInstructions(getIndex + 1, "const/4 v$reg, 0x0")
            }
        }

        // Comscore
        ComScoreInitFingerprint43.returnVoid()
        ComScoreToggleFingerprint43.returnVoid()
        ComScoreAnalyticsStartFingerprint43.returnVoid()

        // Crash reporter engines
        CrashReporterBugsnagInitFingerprint43.returnVoid()
        CrashReporterCrashlyticsInitFingerprint43.returnVoid()

        // Braze: disable outbound requests/SDK actions, skip login, trigger logging
        // and consent upload. Keep the init coroutine intact so its listener fires.
        BrazeSdkDisabledFingerprint43.returnBoolean(true)
        BrazeLoginFingerprint43.returnVoid()
        BrazeTriggerLoggerBFingerprint43.returnVoid()
        BrazeTriggerLoggerCFingerprint43.returnVoid()
        BrazeTriggerLoggerDFingerprint43.returnVoid()
        BrazeConsentWorkerDoWorkFingerprint43.matchOrNull()?.method?.addInstructions(
            0,
            """
                new-instance t0, Landroidx/work/c${'$'}a${'$'}c;
                invoke-direct {t0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
                return-object t0
            """,
        )
        // Branch.io: skip loader action and Branch HTTP posts / skip-list fetch.
        BranchLoaderActionFingerprint43.returnVoid()
        BranchPostDoInBackgroundFingerprint43.returnNullObject()
        BranchPostOnPostExecuteFingerprint43.returnVoid()
        BranchSkipListDoInBackgroundFingerprint43.returnNullObject()
        BranchSkipListOnPostExecuteFingerprint43.returnVoid()

        // AdSwizz init (suspend) and its OM SDK activation. Lle4 also hosts four
        // Flow-operator lambdas (r != 4); only skip its AdSwizz init lambda (r == 4).
        AdSwizzInitFingerprint43.matchOrNull()?.method?.addInstructions(
            0,
            """
                iget-byte v0, p0, Lle4;->r:B
                const/4 v1, 0x4
                if-ne v0, v1, :adswizz_orig
                sget-object v0, Lepb;->a:Lepb;
                return-object v0
            """,
            ExternalLabel("adswizz_orig", 0),
        )
        AdSwizzOmActivateFingerprint43.returnVoid()
        AdSwizzOmIsActiveFingerprint43.returnBoolean(false)

        // Privacy Sandbox AdServices measurement
        AdsServicesObtainFingerprint43.returnNullObject()

        // Facebook App Events activation
        FacebookActivateAppFingerprint43.returnVoid()

        // Ad mediation SDKs
        AmazonSdkInitFingerprint43.returnVoid()
        MobileFusePrivacyFingerprint43.returnVoid()
        MobileFuseTargetingFingerprint43.returnVoid()
        MaxSdkInitializeFingerprint43.returnVoid()
        GamMobileAdsInitializeFingerprint43.returnVoid()
        GamMobileAdsInitializeListenerFingerprint43.returnVoid()

        // OneTrust CMP
        OneTrustDownloadFingerprint43.returnUnit43()
        OneTrustOverrideFingerprint43.returnUnit43()
        OneTrustShouldShowBannerFingerprint43.returnBoolean(false)
        OneTrustShowBannerUiFingerprint43.returnVoid()

        // Advertising ID / tracking IDs
        AdsSettingsAdIdFingerprint43.returnEmptyString()
        AdsSettingsLimitTrackingFingerprint43.returnBoolean(true)
        AdsSettingsPpidFingerprint43.returnEmptyString()
        listOf(
            AdsSettingsIdlParamsPFingerprint43,
            AdsSettingsIdlParamsQFingerprint43,
        ).forEach { fingerprint ->
            fingerprint.matchOrNull()?.let { match ->
                val method = match.method
                val instructions = method.implementation!!.instructions.toList()
                val idlIndex = instructions.indices.firstOrNull { index ->
                    instructions[index].opcode == Opcode.CONST_STRING &&
                        (instructions[index] as? ReferenceInstruction)?.reference?.toString() == "ads.targeting.idl"
                } ?: -1
                check(idlIndex >= 0) { "Could not locate ads.targeting.idl in ${match.originalMethod}" }
                val reg = (instructions[idlIndex] as OneRegisterInstruction).registerA
                method.replaceInstructions(idlIndex, "const-string v$reg, \"\"")
            }
        }

        // ── 4. Manifest hardening: disable ad/crash/measurement components & opt out ──
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("provider").forEach { provider ->
                val name = provider.attribute("android:name")
                if (name in DISABLED_TELEMETRY_PROVIDERS) {
                    provider.setAttribute("android:enabled", "false")
                }
            }
            manifest.elements("service").forEach { service ->
                val name = service.attribute("android:name")
                if (name in DISABLED_TELEMETRY_SERVICES) {
                    service.setAttribute("android:enabled", "false")
                }
            }
            manifest.elements("receiver").forEach { receiver ->
                val name = receiver.attribute("android:name")
                if (name in DISABLED_TELEMETRY_RECEIVERS) {
                    receiver.setAttribute("android:enabled", "false")
                }
            }

            val application = manifest.elements("application").first()
            val existingMetadata = application.elements("meta-data")
                .mapNotNull { el -> el.attribute("android:name")?.let { it to el } }
                .toMap()

            MANIFEST_OPT_OUT_METADATA.forEach { (key, value) ->
                val existing = existingMetadata[key]
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    application.appendChild("meta-data") {
                        setAttribute("android:name", key)
                        setAttribute("android:value", value)
                    }
                }
            }
        }
    }
}
