package app.morphe.patches.lightroom

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node

// ============================================================================
// PATCH INTERNO (sem nome) — Lightroom 12.1.02 SAMSUNG STORE ONLY
//
// Portado da analise do mod Galaxy Store 12.1.03 ("Lightroom Premium",
// BALA): no manifesto, o mod remove permissoes de ads/billing, servicos e
// receivers de Analytics/Transport, activities de billing (Play + Samsung
// IAP), meta-data de backend/Facebook/Crashlytics e desliga a coleta de
// Firebase/Analytics/Crashlytics via meta-data=false. Adaptado e conferido
// contra o manifesto do stock Samsung 12.1.02 (nomes exatos).
//
// Privacidade apenas: nenhum provider e removido (o mod nao remove nenhum)
// e o FirebaseInitProvider continua inicializando normalmente.
// ============================================================================

private val PERMISSIONS_TO_REMOVE = listOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.android.vending.BILLING",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.google.android.gms.permission.AD_ID",
    "com.samsung.android.iap.permission.BILLING",
)

private val SERVICES_TO_REMOVE = listOf(
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.measurement.AppMeasurementService",
)

private val RECEIVERS_TO_REMOVE = listOf(
    "androidx.work.impl.diagnostics.DiagnosticsReceiver",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
)

private val ACTIVITIES_TO_REMOVE = listOf(
    "com.android.billingclient.api.ProxyBillingActivityV2",
    "com.samsung.android.sdk.iap.lib.activity.ChangeSubscriptionPlanActivity",
    "com.samsung.android.sdk.iap.lib.activity.CheckPackageActivity",
    "com.samsung.android.sdk.iap.lib.activity.DialogActivity",
    "com.samsung.android.sdk.iap.lib.activity.PaymentActivity",
)

private val META_DATA_TO_REMOVE = listOf(
    "backend:com.google.android.datatransport.cct.CctBackendFactory",
    "com.crashlytics.ApiKey",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled",
    "com.facebook.sdk.AutoLogAppEventsEnabled",
    "com.google.android.play.billingclient.version",
)

// Todas com value=false no mod auditado.
private val META_DATA_DISABLED = listOf(
    "firebase_analytics_collection_enabled",
    "firebase_crash_collection_enabled",
    "firebase_crashlytics_collection_deactivated",
    "firebase_crashlytics_collection_enabled",
    "firebase_inapp_messaging_auto_data_collection_enabled",
    "firebase_messaging_auto_init_enabled",
    "firebase_performance_collection_enabled",
    "firebase_performance_logcat_enabled",
    "google_analytics_automatic_screen_reporting_enabled",
    "google_analytics_default_allow_ad_personalization_signals",
    "google_analytics_deferred_deep_link_enabled",
)

private fun Document.removeByName(tag: String, names: Set<String>) {
    if (names.isEmpty()) return
    val nodes = getElementsByTagName(tag)
    val toRemove = ArrayList<Node>()
    for (i in 0 until nodes.length) {
        val el = nodes.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") in names) toRemove.add(el)
    }
    for (node in toRemove) node.parentNode?.removeChild(node)
}

private fun Document.setMetaDataFalse(application: Element, name: String) {
    val nodes = getElementsByTagName("meta-data")
    for (i in 0 until nodes.length) {
        val el = nodes.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == name) {
            el.setAttribute("android:value", "false")
            return
        }
    }
    val meta = createElement("meta-data") as Element
    meta.setAttribute("android:name", name)
    meta.setAttribute("android:value", "false")
    application.appendChild(meta)
}

internal val lightroom1202SamsungPrivacyManifestPatch = resourcePatch {
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_1_02_SAMSUNG)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw RuntimeException("Lightroom 12.1.02 Samsung: <application> nao encontrado")

            doc.removeByName("uses-permission", PERMISSIONS_TO_REMOVE.toSet())
            doc.removeByName("service", SERVICES_TO_REMOVE.toSet())
            doc.removeByName("receiver", RECEIVERS_TO_REMOVE.toSet())
            doc.removeByName("activity", ACTIVITIES_TO_REMOVE.toSet())
            doc.removeByName("meta-data", META_DATA_TO_REMOVE.toSet())

            META_DATA_DISABLED.forEach { doc.setMetaDataFalse(application, it) }
        }
    }
}
