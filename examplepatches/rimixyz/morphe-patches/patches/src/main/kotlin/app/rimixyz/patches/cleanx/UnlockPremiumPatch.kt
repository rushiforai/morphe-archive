package app.rimixyz.patches.cleanx

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_CLEANX
import app.rimixyz.patches.shared.verifyTarget

/**
 * Concede o estado premium local lido pelo CleanX 1.0.10.
 *
 * Há um único entitlement vendido: o access level Adapty `"premium"`. O árbitro local é
 * `Le9;->g()Z` (classes3.dex), que lê o perfil cacheado em memória
 * (`getAccessLevels().get("premium")?.isActive()`) e é consultado por todos os gates:
 * guarda de navegação que monta `Route$Paywall`, features atrás das flags Remote Config
 * (deletePhotosPremium, deleteVideosPremium, deleteAppPremium + limit, deleteContactsPremium,
 * deleteEmailPremium, deleteSwipePremium, compressVideosPremium), paywall de sessão,
 * onboarding/review/discounted e o auto-dismiss de quem já é premium.
 *
 * O patch devolve `true` em dois pontos complementares (sem fabricar compra, token ou
 * recibo, sem chamar o Play Billing e sem alterar os fluxos reais de compra/restore do
 * Adapty nem o entitlement no servidor):
 * - `AdaptyProfile.AccessLevel.isActive()` — montante dos dois caminhos de leitura:
 *   o `g()` imperativo e a publicação no StateFlow de estado que telas assinam
 *   (`a(AdaptyProfile, int)`). Sem este ponto, UI reativa continuaria vendo free.
 * - `Le9;->g()Z` — cobre o caso de perfil ainda não carregado (`null` ⇒ false),
 *   garantindo o árbitro imperativo sempre verdadeiro;
 * - publicação do estado reativo em `Le9;->a(...)`/`f(...)`: força o objeto premium
 *   (`k98.a`) também quando o perfil não tem o nível "premium" (conta free) e quando
 *   a busca inicial do perfil falha — telas que assinam esse estado (banner de trial,
 *   cadeados reativos) passam a ver premium.
 *
 * Limite: autorizações cuja decisão final viva fora do APK (servidor Adapty/conta)
 * permanecem como estão; o binding de UI é local sobre o perfil em cache, então o patch
 * funciona inclusive offline.
 *
 * Evidência: análise estática com REA (jadx) sobre o base.apk exato — corpo do árbitro,
 * escrita do perfil, initialize com listener do Adapty e os 11 chamadores diretos.
 * Teste em aparelho real ainda pendente (patch novo: nasce na branch dev).
 */
@Suppress("unused")
val unlockPremiumInCleanXPatch = patch(
    name = "Unlock premium",
    description = "Grants the local premium state the app reads for its paywall and gated features (deleting photos, videos, apps, contacts and emails, swipe clean, video compression).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLEANX)

    execute {
        verifyTarget(COMPATIBILITY_CLEANX)

        // Entitlement do Adapty sempre ativo (alimenta g() e o StateFlow de estado).
        // Cada returnEarly equivale a: const/4 v0, 0x1 ; return v0
        AdaptyAccessLevelActiveFingerprint.method.returnEarly(true)

        // Árbitro imperativo do app (cobre perfil null/não carregado).
        PremiumArbiterFingerprint.method.returnEarly(true)

        // Estado reativo publicado por a(AdaptyProfile, int): força o booleano local
        // (v2) para 1 logo antes de carregar o StateFlow c — publica k98.a (premium)
        // mesmo quando o perfil não tem o nível "premium".
        PremiumStatePublishFingerprint.method.addInstructions(59, "const/4 v2, 0x1")

        // Inicialização: no erro da busca inicial do perfil, f publica i98.a (free);
        // troca esse sget-object pelo objeto premium k98.a.
        PremiumInitStateFingerprint.method.replaceInstruction(
            66,
            "sget-object v1, Lk98;->a:Lk98;",
        )
    }
}
