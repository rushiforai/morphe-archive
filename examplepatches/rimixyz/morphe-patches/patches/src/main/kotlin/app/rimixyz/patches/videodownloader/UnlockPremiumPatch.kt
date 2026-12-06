package app.rimixyz.patches.videodownloader

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_VIDEODOWNLOADER
import app.rimixyz.patches.shared.verifyTarget

/**
 * Concede o estado premium local do Video Downloader 1.49.0 sem compra.
 *
 * O árbitro lido pelas telas do app é
 * `EntitlementDataWrapper.hasEntitlement()Z` (SDK AtlasV): um getter puro do
 * campo calculado no construtor como "existe entitlement válido `premium`
 * OU válido `ad_free`" na tabela Room `entitlement` (válido = lifetime com
 * expiresDateMs == 0, ou expiração no futuro).
 *
 * Consumidores confirmados (REA sobre o .apks exato):
 * - DownloadingActivity: sem entitlement exibe a imagem VIP; com, esconde e
 *   limpa o CardBannerAdContainerV2 (removeAllViews).
 * - WebFragment: com entitlement, esconde o texto do banner e destrói o
 *   BannerAdContainer; sem, mostra o banner nativo.
 * Como `ad_free` entra no mesmo booleano, o patch também entrega o remove-ads
 * de banner vendido como entitlement pago — sem patch separado.
 *
 * O patch apenas devolve `true` no getter (returnEarly): não fabrica bean,
 * token ou recibo, não chama o Play Billing e não altera o fluxo real de
 * compra (IapGeneralActivity) nem a validação remota do AtlasV
 * (ServerReceiptChecker, refresh em /entitlements) — o refresh recalcula o
 * campo, nunca o substitui. Por isso o efeito vale offline e após reload.
 *
 * Limite: consumidores que exigem o objeto EntitlementsBean (ex.:
 * getLongestEntitlement/findTopLevelEntitlement no callback interno do SDK)
 * continuam vendo null. Se o paywall reaparecer por esse caminho, é a
 * pendência registrada na análise, não defeito deste patch. Créditos do
 * AtlasV (CreditShop) não têm UI do app identificada e não são afetados.
 *
 * Sem PairIP nesta build (0 tipos pairip, sem libpairipcore.so, DEX legível).
 *
 * Evidência: análise estática com REA (jadx) — corpo do getter, fórmula do
 * construtor, isPremium/isValid e os dois observers nomeados, sobre o .apks
 * exato. Testado em aparelho real (arm64): home original exibia ivTopVip e
 * o banner "UPGRADE TO PREMIUM / Remover todos Ads"; com o patch, ambos
 * somem da hierarquia, sem crashes. Patch novo: nasce na branch dev.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Grants the local premium/ad-free entitlement state the app reads (VIP banner locked until payment).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIDEODOWNLOADER)

    execute {
        verifyTarget(COMPATIBILITY_VIDEODOWNLOADER)

        // Árbitro único do pago: equivale a const/4 v0, 0x1 ; return v0
        HasEntitlementFingerprint.method.returnEarly(true)
    }
}
