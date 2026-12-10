package app.morphe.patches.ometv

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 605116, NÃO TESTADO em aparelho.
//
// Telemetria presente no app (conferida no smali e no manifest):
//   - Firebase Analytics + Crashlytics + Sessions (o app só chama logEvent para eventos de compra
//     e setCustomKey em FirebaseAnalitycsUtils, mas o SDK coleta sozinho assim que inicia)
//   - Facebook SDK (usado só para login social; ainda coleta eventos de app e Advertising ID)
//   - 4 permissões do AdServices (ATTRIBUTION, AD_ID, CUSTOM_AUDIENCE, TOPICS), vindas das libs
//     do Google; o app não tem nenhum SDK de anúncio
//
// Os interruptores abaixo são lidos pelos próprios SDKs a partir do <meta-data> do manifest
// (cada string foi encontrada no código dos SDKs embutidos no dex). Não há bytecode para
// casar, então o patch não depende dos nomes que o R8 trocou.
//
// NÃO mexemos de propósito em:
//   - Firebase Remote Config / Messaging: o app busca daqui sua configuração (API_URLS,
//     servidores TURN etc.) e as notificações push.
//   - firebase_data_collection_default_enabled: também derruba coisas que o app usa.
//   - READ_PHONE_STATE e ACCESS_COARSE_LOCATION: o app EXIGE a de telefone para iniciar o
//     videochat (VideoChatActivity.I pede CAMERA + RECORD_AUDIO + READ_PHONE_STATE e só segue se
//     todas estiverem concedidas) e trata pedido negado como "negado permanentemente", com
//     diálogo de configurações. Tirar do manifest trava o app em "Conectando...". A localização
//     tem o mesmo tratamento. O código que lê IMEI/número (UserPhoneState) é morto, então manter
//     a permissão não expõe nada hoje.
//   - Impressão digital do aparelho (DeviceInfoUtil.deviceInfo2), detecção de rosto e Yoti /
//     Age Signals: fazem parte da moderação e da verificação de idade do OmeTV.
// ============================================================================

private val TELEMETRY_SWITCHES = linkedMapOf(
    // Firebase Analytics
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    // Crashlytics e Firebase Sessions
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    // Facebook SDK: continua funcionando para login, sem eventos nem Advertising ID
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

private val AD_SERVICES_PERMISSIONS = setOf(
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

@Suppress("unused")
val omeTVDisableTelemetryPatch = resourcePatch(
    name = "Disable telemetry",
    description = "Turns off analytics (Firebase, Crashlytics, Facebook) and removes unused ad permissions.",
    default = true,
) {
    compatibleWith(OmeTVCompatibility.OMETV)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("OmeTV: AndroidManifest.xml has no <application> element")

            fun upsertMetaData(name: String, value: String) {
                for (index in 0 until application.childNodes.length) {
                    val node = application.childNodes.item(index)
                    if (node is Element && node.tagName == "meta-data" &&
                        node.getAttribute("android:name") == name
                    ) {
                        node.setAttribute("android:value", value)
                        return
                    }
                }
                val metaData = doc.createElement("meta-data") as Element
                metaData.setAttribute("android:name", name)
                metaData.setAttribute("android:value", value)
                application.appendChild(metaData)
            }

            TELEMETRY_SWITCHES.forEach { (name, value) -> upsertMetaData(name, value) }

            val permissions = doc.getElementsByTagName("uses-permission")
            val removed = mutableSetOf<String>()
            // Percorre de trás para frente: NodeList é "vivo" e removeChild muda os índices.
            for (index in permissions.length - 1 downTo 0) {
                val element = permissions.item(index) as? Element ?: continue
                val name = element.getAttribute("android:name")
                if (name in AD_SERVICES_PERMISSIONS) {
                    element.parentNode.removeChild(element)
                    removed += name
                }
            }

            // Se nenhuma existir, a versão do app é outra: melhor falhar do que não fazer nada.
            if (removed.isEmpty()) {
                throw PatchException(
                    "OmeTV: nenhuma permissão AdServices encontrada no manifest. " +
                        "Versão do app diferente de 605116?",
                )
            }
        }
    }
}
