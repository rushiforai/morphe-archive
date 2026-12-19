// Adapted under GPLv3 from https://github.com/sjshb57/Morphe-Patches
package app.trespssr.patches.batteryguru.cleanup

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.trespssr.patches.batteryguru.ads.disableAdConsentPatch
import app.trespssr.patches.batteryguru.ads.disableMobileAdsInitPatch
import app.trespssr.patches.batteryguru.privacy.disableAnalyticsPatch
import app.trespssr.patches.batteryguru.privacy.disableCrashGuardPatch
import app.trespssr.patches.batteryguru.privacy.disableCrashReportingPatch
import app.trespssr.patches.shared.compat.AppCompatibilities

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

@Suppress("unused")
val cleanManifestPatch = patch(
    name = "Clean Manifest",
    description = "Removes selected advertising, telemetry, billing and CrashGuard declarations. May affect purchases and integrations.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Cleanup")
    dependsOn(
        disableAdConsentPatch,
        disableMobileAdsInitPatch,
        disableAnalyticsPatch,
        disableCrashReportingPatch,
        disableCrashGuardPatch,
    )

    execute {
        val components = commonComponents + batteryGuruComponents
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            root.children("uses-permission")
                .filter { it.attribute("android:name") in commonPermissions }
                .forEach { it.remove() }
            root.children("queries").forEach { queries ->
                queries.children.filter { node ->
                    when (node.tag) {
                        "package" -> node.attribute("android:name") == "com.android.vending"
                        "intent" -> node.children("action").any {
                            it.attribute("android:name") in billingActions
                        }
                        else -> false
                    }
                }.forEach { it.remove() }
            }
            val application = root.children("application").single()
            application.removeAttribute("android:extractNativeLibs")
            application.children.filter { node ->
                node.attribute("android:name") in components
            }.forEach { it.remove() }
        }
    }
}
