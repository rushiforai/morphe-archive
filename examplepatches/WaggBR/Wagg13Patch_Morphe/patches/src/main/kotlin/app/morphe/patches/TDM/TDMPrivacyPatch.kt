/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tdm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

// Interruptores de manifest (Firebase Analytics/Crashlytics/Sessions + ID de publicidade) e
// fechamento do provider de entitlement, que estava exported="true" e entregava o token
// (com o install_id) a qualquer app do aparelho.
private val tdmPrivacyManifestPatch = resourcePatch {
    compatibleWith(TDM_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.setMeta("firebase_analytics_collection_deactivated", "true")
            document.setMeta("google_analytics_adid_collection_enabled", "false")
            document.setMeta("google_analytics_ssaid_collection_enabled", "false")
            document.setMeta("google_analytics_default_allow_ad_personalization_signals", "false")
            document.setMeta("firebase_crashlytics_collection_enabled", "false")
            document.setMeta("firebase_sessions_enabled", "false")

            // Serviços do Firebase Analytics (app measurement) desligados.
            document.elements("receiver").plus(document.elements("service"))
                .filter { it.getAttribute("android:name").startsWith("com.google.android.gms.measurement.") }
                .forEach { it.setAttribute("android:enabled", "false") }

            document.elements("provider")
                .firstOrNull { it.getAttribute("android:name") == "com.tdm.manager.billing.EntitlementProvider" }
                ?.setAttribute("android:exported", "false")
        }
    }
}

// Todos os métodos abaixo têm registrador v0 livre ou são void sem uso de registradores.
//  - ce.x.j (.registers 5)/ce.x.n (.registers 5): sem init, ce.x.a fica null e nenhum evento
//    é gravado nem enviado; o TelemetryWorker nem chega a ser agendado.
//  - dd.j.g (.registers 11, ins 3): a única chamada HTTP do entitlement; null já é o
//    resultado de qualquer falha de rede para o chamador.
// Opcional. ld.b.e() troca o TrustManager padrão por um que ignora falha de data do
// certificado usando a hora de um HEAD em http:// puro (spoofável). Sem instalar, ld.b.c()
// já sai cedo (campos nulos) e o app usa a validação normal do Android.
// Sem `name`: dependência interna. O loader só lista patches com nome, então este some da
// seleção; os patches visíveis fazem dependsOn nele (AGENTS.md, "Patch selection").
@Suppress("unused")
val tdmStrictTlsPatch = bytecodePatch {
    compatibleWith(TDM_COMPATIBILITY)

    execute {
        ClockTolerantTlsInstallFingerprint.method.addInstructions(0, "return-void")
    }
}

@Suppress("unused")
val tdmDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Stops the app sending usage data and ad-tracking identifiers to its servers.",
    default = true,
) {
    compatibleWith(TDM_COMPATIBILITY)
    dependsOn(tdmStrictTlsPatch)

    dependsOn(tdmPrivacyManifestPatch)

    execute {
        TelemetryInitFingerprint.method.addInstructions(0, "return-void")
        TelemetryLogFingerprint.method.addInstructions(0, "return-void")
        EntitlementRequestFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}

