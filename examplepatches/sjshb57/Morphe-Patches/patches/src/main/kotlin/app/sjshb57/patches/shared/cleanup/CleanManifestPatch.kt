package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement
import app.sjshb57.patches.batteryguru.ads.disableAdConsentPatch
import app.sjshb57.patches.batteryguru.privacy.disableAnalyticsPatch as disableBatteryGuruAnalyticsPatch
import app.sjshb57.patches.batteryguru.privacy.disableCrashGuardPatch
import app.sjshb57.patches.batteryguru.privacy.disableCrashReportingPatch
import app.sjshb57.patches.neatreader.privacy.disableAnalyticsPatch as disableNeatReaderAnalyticsPatch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.ads.disableAdsPatch as disableVomicAdsPatch
import app.sjshb57.patches.vomic.cleanup.removeWeiboSdkPatch
import app.sjshb57.patches.vomic.privacy.disableAdvertisingIdPatch
import app.sjshb57.patches.vomic.privacy.disableAnalyticsPatch as disableVomicAnalyticsPatch

private val commonPermissions = setOf(
    "com.android.vending.BILLING",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

private val commonComponents = setOf(
    "com.google.firebase.components.ComponentDiscoveryService",
    "com.google.android.play.billingclient.version",
    "com.android.billingclient.api.ProxyBillingActivity",
    "com.android.billingclient.api.ProxyBillingActivityV2",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.common.api.GoogleApiActivity",
    "android.ext.adservices",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
)

private val batteryGuruComponents = setOf(
    "google_analytics_default_allow_analytics_storage",
    "google_analytics_default_allow_ad_storage",
    "google_analytics_default_allow_ad_user_data",
    "google_analytics_default_allow_ad_personalization_signals",
    "com.google.android.gms.ads.APPLICATION_ID",
    "com.google.android.libraries.ads.mobile.sdk.common.AdActivity",
    "crashguard.android.library.CrashGuardActivity",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.google.firebase.provider.FirebaseInitProvider",
    "com.google.android.gms.version",
    "com.google.android.play.core.common.PlayCoreDialogWrapperActivity",
    "crashguard.android.library.SystemAlarmService",
    "crashguard.android.library.SystemJobService",
    "crashguard.android.library.SchedulerReceiver",
    "crashguard.android.library.PowerReceiver",
    "crashguard.android.library.NetworkReceiver",
)

private val billingActions = setOf(
    "com.android.vending.billing.InAppBillingService.BIND",
    "com.google.android.apps.play.billingtestcompanion.BillingOverrideService.BIND",
)

private val vomicPermissions = setOf(
    "com.asus.msa.SupplementaryDID.ACCESS",
    "com.google.android.gms.permission.AD_ID",
    "freemme.permission.msa",
    "vomic.v1.openadsdk.permission.TT_PANGOLIN",
)

private val vomicComponents = setOf(
    "com.google.android.gms.common.api.GoogleApiActivity",
    "com.google.android.gms.version",
    "com.google.android.play.core.common.PlayCoreDialogWrapperActivity",
    "com.huawei.hms.client.service.name:ads-identifier",
)

private val vomicComponentPrefixes = setOf(
    "com.byazt.",
    "com.byted.live.lite.",
    "com.bytedance.android.openliveplugin.",
    "com.bytedance.msdk.api.activity.",
    "com.bytedance.sdk.openadsdk.",
    "com.qq.e.ads.",
    "com.qq.e.comm.",
    "com.sina.weibo.sdk.",
    "com.ss.android.downloadlib.",
    "com.ss.android.socialbase.appdownloader.",
)

private fun removeUnityAdsInitializer(application: XmlElement) {
    application.children("provider").filter {
        it.attribute("android:name") == "androidx.startup.InitializationProvider"
    }.forEach { provider ->
        provider.children("meta-data").filter {
            it.attribute("android:name") == "com.unity3d.services.core.configuration.AdsSdkInitializer"
        }.forEach { it.remove() }
    }
}

private enum class QueryCleanup {
    BILLING,
    PACKAGES,
    ALL,
}

private fun cleanManifest(
    permissions: Set<String> = commonPermissions,
    components: Set<String> = commonComponents,
    queryCleanup: QueryCleanup = QueryCleanup.BILLING,
    componentPrefixes: Set<String> = emptySet(),
) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val root = manifest.root
        root.children("uses-permission").filter { it.attribute("android:name") in permissions }.forEach { it.remove() }
        root.children("queries").forEach { queries ->
            if (queryCleanup == QueryCleanup.ALL) {
                queries.remove()
            } else {
                queries.children.filter { node ->
                    when (node.tag) {
                        "package" -> queryCleanup == QueryCleanup.PACKAGES || node.attribute("android:name") == "com.android.vending"
                        "intent" -> queryCleanup == QueryCleanup.BILLING && node.children("action").any { it.attribute("android:name") in billingActions }
                        else -> false
                    }
                }.forEach { it.remove() }
            }
        }
        val application = root.children("application").single()
        application.removeAttribute("android:extractNativeLibs")
        application.children.filter { node ->
            val name = node.attribute("android:name") ?: return@filter false
            name in components || componentPrefixes.any { name.startsWith(it) }
        }.forEach { it.remove() }
    }
}

@Suppress("unused")
val cleanNeatReaderManifestPatch = patch(
    name = "Clean Manifest",
    description = "Removes selected telemetry, advertising and unused integration declarations. May affect purchases, WeChat and background tasks.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Cleanup")
    dependsOn(disableNeatReaderAnalyticsPatch)

    execute {
        cleanManifest(
            permissions = commonPermissions + "android.permission.RECEIVE_BOOT_COMPLETED",
            queryCleanup = QueryCleanup.ALL,
        )
    }
}

@Suppress("unused")
val cleanBatteryGuruManifestPatch = patch(
    name = "Clean Manifest",
    description = "Removes selected advertising, telemetry, billing and CrashGuard declarations. May affect purchases and integrations.",
    default = true
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Cleanup")
    dependsOn(disableAdConsentPatch, disableBatteryGuruAnalyticsPatch, disableCrashReportingPatch, disableCrashGuardPatch)

    execute {
        cleanManifest(components = commonComponents + batteryGuruComponents)
    }
}

@Suppress("unused")
val cleanVomicManifestPatch = patch(
    name = "Clean Manifest",
    description = "Removes selected advertising, analytics, advertising ID and Weibo declarations. May affect related integrations.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Cleanup")
    dependsOn(disableVomicAdsPatch, disableVomicAnalyticsPatch, disableAdvertisingIdPatch, removeWeiboSdkPatch)

    execute {
        cleanManifest(
            permissions = vomicPermissions,
            components = vomicComponents,
            componentPrefixes = vomicComponentPrefixes,
            queryCleanup = QueryCleanup.PACKAGES,
        )
    }
}

@Suppress("unused")
val cleanPixelStudioManifestPatch = patch(
    name = "Clean Manifest",
    description = "Removes selected advertising, analytics, billing and unused integration declarations. May affect related features.",
    default = true,
) {
    compatibleWith(AppCompatibilities.PIXEL_STUDIO)
    category("Cleanup")

    execute {
        cleanManifest(
            permissions = commonPermissions + setOf(
                "android.permission.ACCESS_ADSERVICES_TOPICS",
                "com.google.android.c2dm.permission.RECEIVE",
            ),
            components = commonComponents + setOf(
                "android.adservices.AD_SERVICES_CONFIG",
                "com.google.android.play.core.common.PlayCoreDialogWrapperActivity",
                "com.microsoft.appcenter.loader.AppCenterLoader",
                "io.appmetrica.analytics.internal.AppMetricaService",
                "io.appmetrica.analytics.internal.PreloadInfoContentProvider",
            ),
            componentPrefixes = setOf(
                "com.unity3d.ads.",
                "com.unity3d.services.ads.",
                "com.google.firebase.",
                "com.yandex.",
                "com.google.android.gms.measurement.",
                "com.google.android.gms.ads.",
                "com.ironsource.",
                "com.google.android.datatransport.",
                "com.google.unity.ads.",
            ),
        )
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val c2dPermission = "com.PixelStudio.permission.C2D_MESSAGE"
            root.children.filter {
                (it.tag == "permission" || it.tag == "uses-permission") &&
                    it.attribute("android:name") == c2dPermission
            }.forEach { it.remove() }

            root.children("queries").forEach { queries ->
                queries.children.filter { node ->
                    when (node.tag) {
                        "package" -> {
                            val name = node.attribute("android:name").orEmpty()
                            name.startsWith("com.yandex.") || name.startsWith("ru.yandex.")
                        }
                        "intent" -> node.children("action").any { action ->
                            when (action.attribute("android:name")) {
                                "com.yandex.auth.action.YA_SDK_LOGIN",
                                "com.attribution.REFERRAL_PROVIDER" -> true
                                "android.intent.action.INSERT" -> node.children("data").any {
                                    it.attribute("android:mimeType") == "vnd.android.cursor.dir/event"
                                }
                                "android.intent.action.VIEW" -> node.children("data").any {
                                    it.attribute("android:scheme") == "sms"
                                }
                                "android.intent.action.DIAL" -> node.children("data").any {
                                    it.attribute("android:path") == "tel:"
                                }
                                else -> false
                            }
                        }
                        else -> false
                    }
                }.forEach { it.remove() }
            }

            removeUnityAdsInitializer(root.children("application").single())
        }
    }
}

@Suppress("unused")
val cleanGeometryDashAdvertisingManifestPatch = patch(
    name = "Clean Advertising Manifest",
    description = "Removes advertising and analytics declarations. May affect SDK initialization and rewarded ads.",
    default = true
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Cleanup")

    execute {
        val permissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
        )
        val prefixes = setOf(
            "com.google.android.gms.ads.",
            "com.inmobi.ads.",
            "com.yandex.mobile.ads.",
            "io.bidmachine.",
            "com.applovin.",
            "com.vungle.ads.",
            "com.unity3d.ads.",
            "com.facebook.ads.",
            "com.fyber.inneractive.sdk.",
            "com.ironsource.",
            "com.unity3d.ironsourceads.",
            "com.mbridge.msdk.",
            "io.appmetrica.analytics.",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            root.children("uses-permission").filter {
                it.attribute("android:name") in permissions
            }.forEach { it.remove() }

            val application = root.children("application").single()
            application.children.filter { node ->
                val name = node.attribute("android:name") ?: return@filter false
                name == "applovin.sdk.key" || prefixes.any { name.startsWith(it) }
            }.forEach { it.remove() }

            removeUnityAdsInitializer(application)
        }
    }
}
