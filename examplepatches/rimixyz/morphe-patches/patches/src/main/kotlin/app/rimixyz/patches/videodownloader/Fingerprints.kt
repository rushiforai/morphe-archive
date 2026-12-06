package app.rimixyz.patches.videodownloader

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint ancorada no base.apk de video.downloader.videodownloader.tube 1.49.0
 * (versionCode 336), SHA-256
 * 56BCC224730D845411989F8EB784AFBF0B6808E7A2BE5E0360CD2952825302C4.
 *
 * O método vive no SDK comercial AtlasV (com.atlasv.android.purchase2), cujos
 * nomes de classe/método NÃO são obfuscated nesta build — ao contrário das
 * classes do app. O TargetGuard e o compatibleWith com assinatura ainda
 * restringem a aplicação ao alvo exato.
 */

/**
 * Árbitro único do estado pago: getter puro do campo calculado no construtor
 * de EntitlementDataWrapper:
 *
 *   hasEntitlement = longestEntitlement != null || adFreeEntitlement != null
 *
 * onde longest/adFree são o bean válido de maior expiração com
 * entitlementId "premium" / "ad_free" (isPremium()/isAdFree() em
 * EntitlementsBean; válido = expiresDateMs == 0 ou no futuro).
 *
 * Corpo confirmado (REA/JADX):
 *   return this.hasEntitlement;
 *
 * Sem strings nem chamadas no corpo, o fingerprint casa só por
 * classe+nome+assinatura — suficiente porque o nome do SDK é descritivo e
 * único na classe. Forçar isPremium()/isValid() do bean NÃO basta: sem
 * nenhum bean na lista (usuário que nunca assinou), findLongest* devolve
 * null e este campo nasce false.
 */
internal object HasEntitlementFingerprint : Fingerprint(
    definingClass = "Lcom/atlasv/android/purchase2/data/entity/entitlement/EntitlementDataWrapper;",
    name = "hasEntitlement",
    returnType = "Z",
    parameters = emptyList(),
)
