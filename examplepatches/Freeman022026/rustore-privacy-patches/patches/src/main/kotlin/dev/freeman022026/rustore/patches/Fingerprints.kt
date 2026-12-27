package dev.freeman022026.rustore.patches

import app.morphe.patcher.Fingerprint

internal fun methodFingerprint(
    definingClass: String,
    name: String,
    returnType: String,
    parameters: List<String> = emptyList(),
    strings: List<String> = emptyList()
) = Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = returnType,
    parameters = parameters,
    // An empty list would reject methods that contain no string constants at all.
    strings = strings.ifEmpty { null }
)

internal val appMetricaActivateFingerprint = Fingerprint(
    definingClass = "Lio/appmetrica/analytics/AppMetrica;",
    name = "activate",
    returnType = "V",
    custom = { method, _ -> method.implementation != null }
)

internal val myTrackerInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/my/tracker/MyTracker;",
    name = "initTracker",
    returnType = "V",
    custom = { method, _ -> method.implementation != null }
)

private val settingClassFingerprint = Fingerprint(
    strings = listOf("Setting(settingId=", ", iconUrl=", ", value=")
)

private val agreementSettingClassFingerprint = Fingerprint(
    strings = listOf("AgreementSetting(id=", ", value=")
)

internal val settingConstructorFingerprint = Fingerprint(
    classFingerprint = settingClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "J",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z"
    )
)

internal val agreementSettingConstructorFingerprint = Fingerprint(
    classFingerprint = agreementSettingClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf("J", "Z")
)

internal val rawAdvertisementRepositoryGetFingerprint = methodFingerprint(
    "Le41/z0;",
    "a",
    "Ljava/lang/Object;",
    listOf(
        "Ljava/util/List;",
        "Lz31/c;",
        "Ljava/util/List;",
        "Lw31/c;",
        "Ljava/util/UUID;",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Lru/vk/store/lib/benchmark/score/PerformanceRating;",
        "Lqp0/d;"
    )
)

private val advertisementIdsClassFingerprint = Fingerprint(
    strings = listOf("AdvertisementIds(gaid=", ", hoaid=", ", androidId=")
)

internal val advertisementIdsConstructorFingerprint = Fingerprint(
    classFingerprint = advertisementIdsClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = List(6) { "Ljava/lang/String;" }
)

internal val appVersionInfoListFingerprint = methodFingerprint(
    "Lle2/p;",
    "c",
    "Ljava/io/Serializable;",
    listOf("Lle2/p;", "Ljava/lang/String;", "Lqp0/d;")
)

internal val requestDeviceIdFingerprint = methodFingerprint(
    "Lrw2/e;",
    "b",
    "Ljava/lang/String;",
    strings = listOf("android_id")
)

internal val altCraftSendFingerprint = methodFingerprint(
    "Lpu2/a;",
    "b",
    "V",
    listOf(
        "Z",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    )
)

internal val altCraftScheduleFingerprint = methodFingerprint(
    "Lru/vk/store/lib/analytics/system/altcraft/presentation/AltCraftFlushEventsWorker\$a;",
    "a",
    "V",
    listOf("Lrb/j0;", "J"),
    listOf("AltCraftFlushEventsWorker")
)

internal val altCraftWorkerFingerprint = methodFingerprint(
    "Lru/vk/store/lib/analytics/system/altcraft/presentation/AltCraftFlushEventsWorker;",
    "b",
    "Ljava/lang/Object;",
    listOf("Lop0/d;")
)

internal val radarScheduleFingerprint = methodFingerprint(
    "Lru/vk/store/lib/analytics/system/radar/presentation/RadarFlushSnapshotWorker\$a;",
    "a",
    "V",
    listOf("Lrb/j0;", "J"),
    listOf("RadarFlushSnapshotsWorker")
)

internal val radarWorkerFingerprint = methodFingerprint(
    "Lru/vk/store/lib/analytics/system/radar/presentation/RadarFlushSnapshotWorker;",
    "b",
    "Ljava/lang/Object;",
    listOf("Lop0/d;")
)

private val kasperskyScannerDtoClassFingerprint = Fingerprint(
    strings = listOf("KasperskyScannerDto(isScanResultViewed=")
)

internal val kasperskyPeriodicEnabledFingerprint = Fingerprint(
    classFingerprint = kasperskyScannerDtoClassFingerprint,
    name = "isPeriodicScanEnabled",
    returnType = "Z",
    parameters = emptyList()
)

internal val kasperskyWorkerFingerprint = methodFingerprint(
    "Lru/vk/store/feature/kaspersky/impl/presentation/KasperskyScannerWorker;",
    "b",
    "Ljava/lang/Object;",
    listOf("Lop0/d;")
)

internal val mineViewModelOpenGameCenterFingerprint = methodFingerprint(
    "Lxm1/t4;",
    "l1",
    "V",
    strings = listOf("gameProfile.click")
)

internal val gameCenterV2ButtonFingerprint = methodFingerprint(
    "Lue1/i;",
    "d",
    "V",
    listOf(
        "Lkotlin/jvm/functions/Function0;",
        "Lk2/j;",
        "Lue1/l;",
        "Landroidx/compose/runtime/a;",
        "I"
    ),
    listOf("GAME_CENTER_BUTTON_V2_KEY")
)

internal val updateAuthSuggestFingerprint = methodFingerprint(
    "Lf61/f;",
    "a",
    "Ljava/lang/Object;",
    listOf("Lqp0/d;")
)

internal val metricsEventCollectionFingerprint = methodFingerprint(
    "Lt01/q0;", "invoke", "Ljava/lang/Object;",
    strings = listOf("metrics_event_table", "job_config_version")
)

internal val metricsEventSendFingerprint = methodFingerprint(
    "Lt01/g;", "a", "V", listOf("Ljava/util/List;"),
    listOf("X-Metrics-Request-Time")
)

internal val mediaScopeTrackFingerprint = methodFingerprint(
    "Lkl1/d;", "a", "Ljava/lang/Object;", listOf("Lqp0/d;"),
    listOf("mediaScopeCustomLaunch")
)

internal val inAppStoryInitializeFingerprint = methodFingerprint(
    "Ler2/j;", "c", "Ljava/lang/Object;", listOf("Lqp0/d;"),
    listOf("story.initilized", "story_user_id")
)

internal val networkPolicyLoadFingerprint = methodFingerprint(
    "Ltk0/j;",
    "a",
    "Ljava/lang/String;",
    listOf("Landroid/content/Context;"),
    strings = listOf("[Network Policy]: load remote config")
)

internal val networkPolicyConstructorFingerprint = methodFingerprint(
    "Ltk0/l;",
    "<init>",
    "V",
    listOf("Landroid/content/Context;", "Ltk0/c;", "Z"),
    strings = listOf("superappkit_network_policy", "payload", "api_endpoint")
)

internal val applicationOnCreateFingerprint = methodFingerprint(
    "Lru/vk/store/App;", "onCreate", "V",
    strings = listOf("App process started: version=")
)

internal val googleAdvertisingIdFingerprint = methodFingerprint(
    "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;",
    "getAdvertisingIdInfo",
    "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    listOf("Landroid/content/Context;"),
    listOf("Creating AdvertisingIdClient")
)

internal val rustoreSdkDeviceIdFingerprint = methodFingerprint(
    "Lv01/ua;",
    "a",
    "Ljava/lang/String;",
    strings = listOf("android_id", "value")
)

internal val vkSdkDeviceIdFingerprint = methodFingerprint(
    "Lgx/c;",
    "a",
    "Ljava/lang/String;",
    listOf("Landroid/content/Context;"),
    listOf("__vk_device_id__", "next_device_id is null or empty: ")
)

internal val autoUpdateForegroundRestrictionFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lru/vk/store/feature/installedapp/update/mobile/impl/presentation/l;" &&
            method.name == "b" &&
            method.returnType == "Z" &&
            method.parameterTypes.map(CharSequence::toString) == listOf("Lvh1/c;")
    }
)

internal val blockedCoroutineWorkerClasses = listOf(
    "Lcom/vk/push/pushsdk/work/CheckThatDeletedAppIsHostWorker;",
    "Lcom/vk/push/pushsdk/work/InitiateMasterElectionsWorker;",
    "Lcom/vk/push/pushsdk/work/NotifyOldMasterWorker;",
    "Lcom/vk/push/pushsdk/work/OneTimePushReceiveWorker;",
    "Lcom/vk/push/pushsdk/work/scheduler/DeleteTokensFromServerWorker;",
    "Lcom/vk/push/pushsdk/work/StopDeliverToRemovedAppWorker;",
    "Lcom/vk/push/pushsdk/work/StopDeliverToUninstalledWork;",
    "Lcom/vk/push/pushsdk/work/TokensHealthCheckWorker;",
    "Lru/mail/omicron/MultiAccountWorkManagerExecutor\$MultiAccountOmicronSyncWorker;",
    "Lru/rustore/sdk/pushclient/internal/work/ArbiterUpdateFallbackWorker;",
    "Lru/rustore/sdk/pushclient/internal/work/DeletePushTokenIfNoHostsWorker;",
    "Lru/vk/store/feature/connect/session/impl/presentation/ConnectDownloadWorker;",
    "Lru/vk/store/feature/install/identifier/impl/presentation/InstallIdentifierSyncWorker;",
    "Lru/vk/store/feature/launchericon/impl/presentation/LauncherIconUpdateWorker;",
    "Lru/vk/store/feature/showcase/startDestination/impl/presentation/UpdateStartDestinationWorker;",
    "Lru/vk/store/feature/showcase/tabsOrder/impl/presentation/ShowcaseTabsOrderUpdateWorker;",
    "Lru/vk/store/feature/storeapp/analytics/remote/impl/presentation/SendAnalyticsEventWorker;",
    "Lru/vk/store/feature/storeapp/install/notice/impl/presentation/InstallNotificationReminderWorker;",
    "Lru/vk/store/feature/storeapp/recommendation/start/trackingUrl/impl/data/PublisherTrackingWorker;",
    "Lru/vk/store/feature/storeapp/review/remote/impl/presentation/AddAppReviewWorker;",
    "Lru/vk/store/feature/usagestats/impl/presentation/UsageStatsCollectorWorker;"
)

internal val blockedBackgroundCoroutineWorkerFingerprints =
    blockedCoroutineWorkerClasses.map { definingClass ->
        Fingerprint(
            custom = { method, classDef ->
                classDef.type == definingClass &&
                    method.name == (if (definingClass.startsWith("Lcom/vk/push/pushsdk/work/")) "c" else "b") &&
                    method.returnType == "Ljava/lang/Object;"
            }
        )
    }

internal val blockedWorkerClasses = listOf(
    "Lru/mail/omicron/DefaultWorkManagerExecutor\$PeriodicWorker;",
    "Lru/ok/tracer/disk/usage/DiskUsageWorker;",
    "Lru/ok/tracer/heap/dumps/exceptions/ShrinkDumpWorker;",
    "Lru/ok/tracer/upload/SampleUploadWorker;"
)

internal val blockedBackgroundWorkerFingerprints = blockedWorkerClasses.map { definingClass ->
    Fingerprint(
        custom = { method, classDef ->
            classDef.type == definingClass &&
                method.name == "doWork" &&
                method.returnType == "Landroidx/work/c\$a;"
        }
    )
}

internal val tracerDiskUsageInitializerFingerprint = methodFingerprint(
    "Lru/ok/tracer/disk/usage/DiskUsage;",
    "initialize\$tracer_disk_usage_release",
    "V",
    listOf("Landroid/content/Context;")
)

internal val tracerSampleUploadFingerprint = methodFingerprint(
    "Lru/ok/tracer/upload/SampleUploader;",
    "upload",
    "V",
    listOf(
        "Landroid/content/Context;",
        "Lru/ok/tracer/TracerFeature;",
        "Ljava/io/File;",
        "J",
        "Ljava/lang/String;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
        "Ljava/lang/Long;",
        "Ljava/util/Map;",
        "Lru/ok/tracer/opentelemetry/util/TraceParent;"
    )
)

internal val aboutSendLogsSampleEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/about/impl/domain/AboutRemoteConfig;",
    "isSendLogsSampleEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureAboutSendLogsSampleEnabled")
)

internal val powerMetricEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/lib/analytics/system/power/domain/PowerRemoteConfig;",
    "isEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("powerMetricEnabled")
)

internal val omicronNetworkRequestFingerprint = methodFingerprint(
    "Llz0/b;",
    "b",
    "Llz0/e;",
    listOf("Lbz0/d;", "Llz0/a;", "Ldz0/d;")
)

internal val omicronDefaultScheduleFingerprint = methodFingerprint(
    "Lru/mail/omicron/DefaultWorkManagerExecutor;",
    "b",
    "V",
    listOf("J", "Z")
)

internal val omicronMultiAccountScheduleFingerprint = methodFingerprint(
    "Lru/mail/omicron/MultiAccountWorkManagerExecutor;",
    "a",
    "V",
    listOf("J", "J", "Z")
)

internal val installIdentifierInitializerFingerprint = methodFingerprint(
    "Lru/vk/store/feature/install/identifier/impl/presentation/b;",
    "a",
    "Ljava/lang/Object;",
    listOf("Lqp0/d;")
)

internal val remoteAnalyticsSchedulerFingerprint = methodFingerprint(
    "Lru/vk/store/feature/storeapp/analytics/remote/impl/presentation/b;",
    "a",
    "Ljava/lang/Object;",
    listOf("Lqp0/d;"),
    listOf("SendAnalyticsEventWorker")
)

internal val remoteAnalyticsPeriodicSchedulerFingerprint = methodFingerprint(
    "Lru/vk/store/feature/storeapp/analytics/remote/impl/presentation/b;",
    "b",
    "Ljava/lang/Object;",
    listOf("Lqp0/d;"),
    listOf("SendAnalyticsEventPeriodicWorker")
)

internal val usageStatsInitializerFingerprint = methodFingerprint(
    "Lru/vk/store/feature/usagestats/impl/presentation/a;",
    "a",
    "Ljava/lang/Object;",
    listOf("Lqp0/d;")
)

internal val launcherIconScheduleFingerprint = methodFingerprint(
    "Lak1/k;",
    "b",
    "Ljava/lang/Object;",
    listOf("Lqp0/d;"),
    listOf("LauncherIconUpdate")
)

internal val startDestinationScheduleFingerprint = methodFingerprint(
    "Lx52/e;",
    "a",
    "Ljava/lang/Object;",
    listOf("J", "Lqp0/d;"),
    listOf("PeriodicUpdateStartDestination")
)

internal val tabsOrderScheduleFingerprint = methodFingerprint(
    "Ld62/g;",
    "b",
    "Ljava/lang/Object;",
    listOf("Lrb/i;", "Lqp0/d;"),
    listOf("ShowcaseTabsOrderUpdateWorker", "NavigationTabsOrderUpdateWorker")
)

internal val publisherTrackingScheduleFingerprint = methodFingerprint(
    "Lru/vk/store/feature/storeapp/recommendation/start/trackingUrl/impl/data/a;",
    "a",
    "Ljava/lang/Object;",
    listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lqp0/d;"),
    listOf("TRACKING_URL", "PACKAGE_NAME_KEY")
)

/** Unique WorkManager names cancelled once per process start after dependency injection. */
internal val cancelledUniqueWorkNames = listOf(
    "InstallIdentifierSyncWorker",
    "InstallIdentifierSyncWorkerImmediate",
    "tracer.disk.usage.worker",
    "UsageStatsCollectorWorker",
    "CancelSubscriptionSyncWorker",
    "SendAnalyticsEventPeriodicWorker",
    "SendAnalyticsEventWorker",
    "LauncherIconUpdate",
    "PeriodicUpdateStartDestination",
    "NavigationTabsOrderUpdate",
    "ShowcaseTabsOrderUpdateWorker"
)

internal const val WORK_MANAGER_GET_INSTANCE =
    "Lsb/t0;->l(Landroid/content/Context;)Lsb/t0;"

internal const val WORK_MANAGER_CANCEL_UNIQUE =
    "Lrb/j0;->a(Ljava/lang/String;)Lrb/z;"

internal const val APPLICATION_SUPER_ON_CREATE = "Ls21/n;->onCreate()V"

/** JobScheduler job used by the VK Push metrics sender. */
internal const val PUSH_METRICS_JOB_ID = 88517301

internal val analyticsDispatchFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lku2/g;" && method.name == "d" && method.returnType == "V"
    }
)

internal val analyticsUserIdFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lku2/g;" && method.name == "b" && method.returnType == "V"
    }
)

internal val pushProviderOnInitializedFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lt80/f;" &&
            method.name == "invokeSuspend" &&
            method.returnType == "Ljava/lang/Object;"
    }
)

internal val pushAuthOnInitializedFingerprint = Fingerprint(
    custom = { method, classDef ->
        classDef.type == "Lc60/l;" &&
            method.name == "invokeSuspend" &&
            method.returnType == "Ljava/lang/Object;"
    }
)

internal val pushLifecycleMethods = mapOf(
    "onActivityCreated" to listOf("Landroid/app/Activity;", "Landroid/os/Bundle;"),
    "onActivityDestroyed" to listOf("Landroid/app/Activity;"),
    "onActivityPaused" to listOf("Landroid/app/Activity;"),
    "onActivityResumed" to listOf("Landroid/app/Activity;"),
    "onActivitySaveInstanceState" to listOf("Landroid/app/Activity;", "Landroid/os/Bundle;"),
    "onActivityStarted" to listOf("Landroid/app/Activity;"),
    "onActivityStopped" to listOf("Landroid/app/Activity;")
)

internal val pushLifecycleFingerprints = pushLifecycleMethods.map { (name, parameters) ->
    Fingerprint(
        custom = { method, classDef ->
            classDef.type == "Lz60/a;" &&
                method.name == name &&
                method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == parameters
        }
    )
}

internal val altCraftFrequentScheduleFingerprint = methodFingerprint(
    "Lru/vk/store/lib/analytics/system/altcraft/presentation/AltCraftFlushEventsWorker\$a;",
    "b",
    "V",
    listOf("Lrb/j0;"),
    listOf("AltCraftFlushEventsWorker")
)

// VK Push SDK analytics: every host, auth-host and client sender inherits this final method.
internal val pushMetricsEventFingerprint = methodFingerprint(
    "Ls60/i;",
    "a",
    "V",
    listOf("Lm60/c;")
)

internal val pushMetricsBatchSendFingerprint = methodFingerprint(
    "Ls70/b;",
    "a",
    "V",
    listOf("Ljava/util/List;")
)

internal val reviewPromptPlacementsFingerprint = methodFingerprint(
    "Lru/vk/store/feature/storeapp/review/prompt/impl/domain/ReviewPromptRemoteConfig;",
    "placements",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureReviewPromptPlacements")
)

internal val onboardingBenefitsEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/onboarding/benefits/api/domain/OnboardingBenefitsRemoteConfig;",
    "isBenefitsEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureStartFlowBenefitsEnabled")
)

internal val onboardingInterestsEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/onboarding/interests/api/domain/OnboardingInterestsRemoteConfig;",
    "isInterestsEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureStartFlowInterestsEnabled")
)

internal val promoTrackingUrlFingerprint = methodFingerprint(
    "Lcz1/m;",
    "a",
    "Ljava/lang/Object;",
    listOf("Ljava/lang/String;", "Lqp0/d;")
)

internal val directAutoInstallEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/storeapp/details/direct/impl/domain/StoreAppDetailsDirectRemoteConfig;",
    "isAutoInstallEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureStoreAppDetailsDirectAutoInstallEnabled")
)

internal val authBeforeDownloadWithoutAdIdsEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/storeapp/status/impl/domain/StoreAppStatusRemoteConfig;",
    "isAuthBeforeDownloadEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureAuthBeforeDownloadWithoutAdIdsEnabled")
)

internal val remoteTvInstallEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/rustore/tv/install/api/RemoteTvInstallRemoteConfig;",
    "featureEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureRustoreTvInstallEnabled")
)

internal val remoteTvInstallDiscoveryFingerprint = methodFingerprint(
    "Lp22/l;",
    "aa",
    "V"
)

/** Post-view ad request that loads the ad config and ads, sending the installed-app list and device IDs. */
internal val postViewAdActionFingerprint = methodFingerprint(
    "Lq41/f;",
    "a",
    "Ljava/io/Serializable;",
    listOf("Ljava/lang/String;", "Ljava/util/UUID;", "Lqp0/d;")
)

/** The VKR variant of the post-view ad request. */
internal val postViewAdActionVkrFingerprint = methodFingerprint(
    "Lq41/m;",
    "a",
    "Ljava/io/Serializable;",
    listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/UUID;", "Lqp0/d;")
)

internal val adRequestsDisabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    "areAdvertisementRequestsDisabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureAdvertisementRequestsDisabled")
)

internal val adminAdEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    "isAdminAdEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureAdvertisementAdminEnabled")
)

internal val adTunnelStateSendingEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    "isTunnelStateSendingEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureAdvertisementTunnelStateSendingEnabled")
)

internal val paymentsPromotionsEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/payments/promotion/api/domain/PaymentsPromotionRemoteConfig;",
    "isPromotionsEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featurePaymentsPromotionsEnabled")
)

internal val webGameEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/games/webgame/api/domain/WebGameRemoteConfig;",
    "isEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureWebGameEnabled")
)

internal val webGameBannerEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/games/webgame/api/domain/WebGameRemoteConfig;",
    "isWebGameBannerEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureMineWebGameBannerEnabled")
)

internal val webGameAppEnabledFingerprint = methodFingerprint(
    "Lru/vk/store/feature/games/webgame/api/domain/WebGameRemoteConfig;",
    "isWebGameAppEnabled",
    "Ljava/lang/Object;",
    listOf("Lop0/d;"),
    listOf("featureWebGameAppEnabled")
)

/** The only caller of the `v1/game-center/user/installed-apps` upload. */
internal val webGameInstalledAppsSenderFingerprint = methodFingerprint(
    "Lif1/i;",
    "a",
    "Ljava/lang/Object;",
    listOf("Lqp0/d;")
)

/** WebGameApp tracking pixel sender substituting android_id, gaid, and oaid into GET URLs. */
internal val webGameTrackingUrlSenderFingerprint = methodFingerprint(
    "Lef1/a;",
    "b",
    "Ljava/lang/Object;",
    listOf(
        "Ljava/lang/String;",
        "Lru/vk/store/feature/games/webgame/app/impl/domain/WebGameTrackingUrlType;",
        "Lqp0/d;"
    )
)
