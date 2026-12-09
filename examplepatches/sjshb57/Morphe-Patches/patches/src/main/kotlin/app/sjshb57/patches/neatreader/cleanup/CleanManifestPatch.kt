package app.sjshb57.patches.neatreader.cleanup

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.neatreader.privacy.disableAnalyticsPatch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val cleanManifestPatch = patch(
    name = "Clean Manifest",
    description = "Removes selected telemetry, advertising and unused integration declarations. May affect purchases, WeChat and background tasks.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Cleanup")
    dependsOn(disableAnalyticsPatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val permissions = setOf(
                "com.android.vending.BILLING",
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
                "android.permission.RECEIVE_BOOT_COMPLETED"
            )
            manifest.root.children("uses-permission")
                .filter { it.attribute("android:name") in permissions }.forEach { it.remove() }
            manifest.root.children("queries").forEach { it.remove() }

            val application = manifest.root.children("application").single()
            application.removeAttribute("android:extractNativeLibs")
            val components = setOf(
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
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver"
            )
            application.children.filter { it.attribute("android:name") in components }.forEach { it.remove() }
        }
    }
}
