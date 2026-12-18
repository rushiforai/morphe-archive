package app.morphe.patches.snaptube

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val RETURN_VOID = "return-void"

private const val RETURN_EMPTY_STRING = """
    const-string v0, ""
    return-object v0
"""

private const val RETURN_NULL_OBJECT = """
    const/4 v0, 0x0
    return-object v0
"""

// Flags oficiais do Firebase/Google Analytics lidas do manifest antes de qualquer código do
// app rodar, então valem mesmo para o que o app não controla.
private val FIREBASE_FLAGS = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
)

// Receivers declarados no manifest que nenhum código do app referencia (a busca por nome
// só acha o próprio manifest). Ficam acordando o app para atribuir instalação a anúncio.
private val UNUSED_AD_RECEIVERS = listOf(
    "com.snaptube.ads.selfbuild.request.verify.StaticAppInstalledReceiver",
    "com.snaptube.ads.infomobi.receiver.InitReceiver",
)

private val manifestPrivacyPatch = resourcePatch {
    compatibleWith(SNAPTUBE_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("No <application> element in the manifest")

            fun meta(name: String, value: String) {
                val metas = doc.getElementsByTagName("meta-data")
                for (i in 0 until metas.length) {
                    val e = metas.item(i) as? Element ?: continue
                    if (e.getAttribute("android:name") == name) {
                        e.setAttribute("android:value", value)
                        return
                    }
                }
                val e = doc.createElement("meta-data")
                e.setAttribute("android:name", name)
                e.setAttribute("android:value", value)
                application.appendChild(e)
            }
            FIREBASE_FLAGS.forEach { (name, value) -> meta(name, value) }

            // ID de publicidade: sem a permissão o Android entrega só zeros ao app e aos SDKs.
            val permissions = doc.getElementsByTagName("uses-permission")
            val permissionElements = (0 until permissions.length).mapNotNull { permissions.item(it) as? Element }
            permissionElements.forEach { permission ->
                val name = permission.getAttribute("android:name")
                if (name.endsWith("permission.AD_ID") || name.contains("ADSERVICES_")) {
                    permission.parentNode?.removeChild(permission)
                }
            }

            val receivers = doc.getElementsByTagName("receiver")
            val receiverElements = (0 until receivers.length).mapNotNull { receivers.item(it) as? Element }
            var removedReceivers = 0
            receiverElements.forEach { receiver ->
                if (receiver.getAttribute("android:name") in UNUSED_AD_RECEIVERS) {
                    receiver.parentNode?.removeChild(receiver)
                    removedReceivers++
                }
            }
            if (removedReceivers == 0) {
                throw PatchException("Ad tracking receivers not found in the manifest")
            }
        }
    }
}

// p59.f/g e trackData só agendam envio e devolvem void, sem retorno que alguém espere, então
// return-void na primeira instrução é seguro: o app continua chamando o rastreador como
// sempre, só que nada é enviado. Não mexemos no init do Sensors Analytics de propósito: o
// resto do app usa o objeto dele (qn9.b()) sem checar nulo. Por isso as URLs do gdfsnt são
// cortadas em Config.K1/J1 (o init roda, o endpoint fica vazio), não em p59.H.
//
// Os SDKs de mediação inicializam mesmo com os anúncios bloqueados, então os uploads deles
// também são cortados nas entradas que só servem para isso: applist/installapps do selfbuild,
// staticAd, app_log da mediação do Pangle, flush de métricas/erros do Vungle e fetch/push do
// ID unificado do InMobi. Os pedidos de anúncio que os SDKs fazem na inicialização também
// são cortados (request do Vungle, tokens do core do Pangle, URLs de config/exchange da
// mediação do Pangle), senão eles continuam enviando bid-requests com dados do aparelho.
// Cada alvo devolve o que já devolvia no caminho "nada para enviar".
@Suppress("unused")
val snaptubeBlockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Stops the app from sending your usage data and from tracking you for ads.",
    default = true,
) {
    compatibleWith(SNAPTUBE_COMPATIBILITY)
    dependsOn(snaptubeSpoofSignaturePatch)
    dependsOn(snaptubeDisableUpdatesPatch)

    dependsOn(manifestPrivacyPatch)
    dependsOn(snaptubeSpoofOfficialPatch)
    dependsOn(snaptubeDisableCrackScreenPatch)

    execute {
        TrackEventFingerprint.method.addInstructions(0, RETURN_VOID)
        TrackNamedEventFingerprint.method.addInstructions(0, RETURN_VOID)
        AdInsightsTrackDataFingerprint.method.addInstructions(0, RETURN_VOID)
        SensorAnalyticsServerUrlFingerprint.method.addInstructions(0, RETURN_EMPTY_STRING)
        SensorAnalyticsConfigUrlFingerprint.method.addInstructions(0, RETURN_EMPTY_STRING)
        SelfbuildAppListUploadFingerprint.method.addInstructions(0, RETURN_VOID)
        SelfbuildInstalledAppsUploadFingerprint.method.addInstructions(0, RETURN_VOID)
        SnaptubeStaticAdRequestFingerprint.method.addInstructions(0, RETURN_VOID)
        PangleMediationLogUploadFingerprint.method.addInstructions(0, RETURN_NULL_OBJECT)
        VungleFlushMetricsFingerprint.method.addInstructions(0, RETURN_VOID)
        VungleFlushErrorsFingerprint.method.addInstructions(0, RETURN_VOID)
        InMobiFetchUnifiedIdsFingerprint.method.addInstructions(0, RETURN_VOID)
        InMobiPushUserDataFingerprint.method.addInstructions(0, RETURN_VOID)
        VungleBaseRequestFingerprint.method.addInstructions(0, RETURN_VOID)
        PangleCoreTokenFetchFingerprint.method.addInstructions(0, RETURN_VOID)
        PangleMediationConfigUrlFingerprint.method.addInstructions(0, RETURN_EMPTY_STRING)
        PangleMediationExchangeUrlFingerprint.method.addInstructions(0, RETURN_EMPTY_STRING)
        PangleCoreGetAdsFingerprint.method.addInstructions(0, RETURN_NULL_OBJECT)
        PangleCoreAdRequestFingerprint.method.addInstructions(0, RETURN_VOID)
    }
}
