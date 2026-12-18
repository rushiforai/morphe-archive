package app.morphe.patches.happymod

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

// Hosts de telemetria vistos como texto no código do app.
private val TELEMETRY_HOSTS_SEEN_IN_APP = listOf(
    "app-measurement.com",              // Firebase / Google Analytics
    "google-analytics.com",
    "crashlytics.com",                  // firebase-settings.crashlytics.com
    "log.apkomega.com",                 // logs dos sites irmãos do mesmo desenvolvedor
    "log1.apkomega.com",
    "logt.apkomega.com",
    "api.frostclick.com",               // estatísticas/atualização da lib de torrent (FrostWire)
    "static.frostclick.com",
    "update.frostwire.com",
    "bugreport.bangcle.com",            // relatório de erro do empacotador SecShell
)

// Endpoints dos SDKs presentes (Firebase, Crashlytics, Umeng, Unity) que não aparecem em
// texto claro. Conhecidos pela documentação pública dos SDKs.
private val TELEMETRY_HOSTS_KNOWN_SDKS = listOf(
    "firebaselogging-pa.googleapis.com",
    "crashlyticsreports-pa.googleapis.com",
    "umeng.com",
    "umengcloud.com",
    "cloud.unity3d.com",
)

private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

// Interruptores oficiais dos SDKs, lidos do manifest. Os do Firebase estão no dex visível
// (não empacotado), então são respeitados de verdade.
private val ANALYTICS_SWITCHES = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

@Suppress("unused")
val happyModRemoveTrackersPatch = resourcePatch(
    name = "HappyMod Remove Trackers",
    description = "Disables Firebase Analytics and Crashlytics collection, drops the advertising-ID " +
        "permissions and blocks the telemetry hosts the app contacts (Umeng, Firebase, torrent-library stats).",
) {
    compatibleWith(HAPPYMOD_COMPATIBILITY)
    dependsOn(happyModUnpackDexPatch, happyModUnpackResourcesPatch, happyModResidualSdkPatch)

    execute {
        document("AndroidManifest.xml").use { doc ->
            for ((name, value) in ANALYTICS_SWITCHES) {
                if (!doc.setApplicationMetaData(name, value)) {
                    throw PatchException("HappyMod: <application> não encontrado no AndroidManifest.xml.")
                }
            }
            if (doc.removeUsesPermissions(TRACKING_PERMISSIONS) == 0) {
                throw PatchException("HappyMod: permissões de ID de anúncio não encontradas. Versão do app diferente de 3.4.5?")
            }
        }

        document("res/xml/network_security_config.xml").use { doc ->
            doc.blockDomainsInNetworkConfig(TELEMETRY_HOSTS_SEEN_IN_APP + TELEMETRY_HOSTS_KNOWN_SDKS)
        }
    }
}
