package app.morphe.patches.mifilemanager

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Anúncios do Mi File Manager Global (V1-250221)
//
// Arquitetura (nomes não ofuscados):
//   telas -> AdManagerController -> AdManager -> GlobalAdLoader -> MiGlobalAdSdk (Xiaomi)
//   que media AdMob, Meta Audience Network e Yandex. Há três tipos de anúncio: nativo
//   (aba Recentes e páginas de categoria), intersticial (ao voltar de categorias / sair do
//   visualizador de imagem) e o diálogo de consentimento CMP/UMP.
//
// Portão único: AdUtil.isShowAd() (IS_GLOBAL_PHONE && !isMiuiLiteVersion). Forçar false:
//  - AdUtil.IS_SHOW_AD (preenchido no <clinit>) vira false, então RecentAdapter/CategoryAdapter
//    não reservam mais as linhas de anúncio (nada de espaço em branco);
//  - isInterAdShow() e isCMPLibAvailable() viram false.
//
// Cinto e suspensório: o AdManager (implementação de IAdManager) vira "return-void" nos
// métodos de init/carregar/exibir/relatar, assim o SDK de anúncios nunca é inicializado nem
// faz requisições, mesmo que algum ponto não passe pelo portão. O AdCMPlibManager (diálogo
// de consentimento) também é neutralizado.
//
// Só insere instruções no índice 0 (nunca apaga), igual aos outros patches do repo.
// ============================================================================

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

@Suppress("unused")
val miFileManagerRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes native, interstitial and consent-dialog ads and stops the ad SDKs from starting.",
    default = true,
) {
    compatibleWith(MI_FILE_MANAGER_COMPATIBILITY)
    dependsOn(miFileManagerFixFileProviderPatch)
    dependsOn(miFileManagerFixOpenFilesPatch)

    execute {
        // isShowAd() é "private static ...()Z" com .registers 1: v0 é local.
        AdUtilIsShowAdFingerprint.method.addInstructions(0, RETURN_FALSE)

        listOf(
            AdManagerInitAdFingerprint,
            AdManagerLoadAdFingerprint,
            AdManagerGetAdViewFingerprint,
            AdManagerShowAdFingerprint,
            AdManagerReportPvFingerprint,
            AdCmpCreateFingerprint,
            AdCmpResumeFingerprint,
            AdCmpDestroyFingerprint,
            AdCmpReviewPrivacyFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, "return-void")
        }
    }
}
