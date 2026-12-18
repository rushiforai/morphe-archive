package app.morphe.patches.speedtest

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

// O estado de anúncios é recalculado em AdsManager (ads.e) por um método privado `h()I`. Ele só
// devolve 1 quando o usuário é "ad-free"; caso contrário devolve 2 e o app inicializa o Google
// Mobile Ads (e, a partir daí, banner e anúncio nativo pós-teste). Forçamos 1 logo na entrada:
// o SDK nunca é iniciado e todas as telas leem o app como sem anúncios, inclusive depois que a
// config remota ou o billing atualizarem o estado. Isso não concede a compra do add-on.
//
// Registradores: h() tem `.locals 6`, então v0 é livre.
private const val RETURN_AD_FREE_STATE = """
    const/4 v0, 0x1
    return v0
"""

@Suppress("unused")
val speedtestRemoveAdsPatch = bytecodePatch(
    name = "Speedtest Remove Ads",
    description = "Hides the banner and the ad shown after a speed test, and stops the ad SDK from starting.",
    default = true,
) {
    compatibleWith(SpeedtestCompatibility.SPEEDTEST)

    // Resíduos de anúncio no manifest. O MobileAdsInitProvider inicia o SDK de ads na abertura do app
    // mesmo com o estado "sem anúncios"; AdService e as permissões de ID de publicidade só servem
    // aos anúncios. Se algo no aparelho reclamar de ID de publicidade, desmarque só este trecho.
    dependsOn(
        resourcePatch(description = "Removes the Google Mobile Ads provider, service and ad-ID permissions.") {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    val missing = doc.removeManifestEntries("provider", setOf("com.google.android.gms.ads.MobileAdsInitProvider")) +
                        doc.removeManifestEntries("service", setOf("com.google.android.gms.ads.AdService")) +
                        doc.removeManifestEntries(
                            "uses-permission",
                            setOf(
                                "android.permission.ACCESS_ADSERVICES_AD_ID",
                                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                                "android.permission.ACCESS_ADSERVICES_TOPICS",
                                "com.google.android.gms.permission.AD_ID",
                            ),
                        )
                    if (missing.isNotEmpty()) {
                        throw PatchException("Speedtest: entradas de anúncio não encontradas no manifest (versão diferente da 7.1.6?): $missing")
                    }
                }
            }
        },
    )

    execute {
        AdsStateFingerprint.method.addInstructions(0, RETURN_AD_FREE_STATE)
    }
}
