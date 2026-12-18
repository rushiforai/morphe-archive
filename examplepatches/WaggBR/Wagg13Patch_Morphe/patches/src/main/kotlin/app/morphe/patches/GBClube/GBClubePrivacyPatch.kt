/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gbclube

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

// Telemetria do GB Clube (Firebase Analytics via play-services-measurement, ID de publicidade
// e medição do AdMob). Tudo é controlado por meta-data do manifest, sem tocar no código.
// Ancorado nas strings e componentes presentes no APK 4.2.18: google_analytics_*,
// com.google.android.gms.measurement.* e com.google.android.gms.ads.* (MobileAdsInitProvider).
//
// NÃO mexe no RevenueCat: o diagnóstico/atribuição (AppsFlyer, OneSignal, Mixpanel) é enviado
// pelo SDK, e não há ponto de corte simples em smali sem quebrar a compra.

private fun Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
}

// Cria ou atualiza <meta-data android:name=... android:value=...> dentro de <application>.
private fun Document.setMeta(name: String, value: String) {
    val existing = elements("meta-data").firstOrNull { it.getAttribute("android:name") == name }
    if (existing != null) {
        existing.setAttribute("android:value", value)
        return
    }
    val application = elements("application").firstOrNull() ?: return
    val meta = createElement("meta-data")
    meta.setAttribute("android:name", name)
    meta.setAttribute("android:value", value)
    application.appendChild(meta)
}

private val gbClubePrivacyManifestPatch = resourcePatch {
    compatibleWith(GBCLUBE_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            // Firebase Analytics / Google Analytics desligados.
            document.setMeta("firebase_analytics_collection_deactivated", "true")
            document.setMeta("google_analytics_automatic_screen_reporting_enabled", "false")
            document.setMeta("google_analytics_adid_collection_enabled", "false")
            document.setMeta("google_analytics_ssaid_collection_enabled", "false")
            document.setMeta("google_analytics_default_allow_ad_storage", "false")
            document.setMeta("google_analytics_default_allow_ad_user_data", "false")
            document.setMeta("google_analytics_default_allow_ad_personalization_signals", "false")
            document.setMeta("google_analytics_default_allow_analytics_storage", "false")
            document.setMeta("firebase_crashlytics_collection_enabled", "false")

            // Receivers e services de medição do Google (app measurement) desligados.
            document.elements("receiver").plus(document.elements("service"))
                .filter { it.getAttribute("android:name").startsWith("com.google.android.gms.measurement.") }
                .forEach { it.setAttribute("android:enabled", "false") }
        }
    }
}

// Sem bytecode próprio: só depende do ajuste de manifest acima. Visível na seleção do Morphe.
@Suppress("unused")
val gbClubeDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off Firebase Analytics, Google Analytics, advertising ID collection and Crashlytics through the manifest.",
    default = true,
) {
    compatibleWith(GBCLUBE_COMPATIBILITY)

    dependsOn(gbClubePrivacyManifestPatch, gbClubeIntegrityFixPatch)
}
