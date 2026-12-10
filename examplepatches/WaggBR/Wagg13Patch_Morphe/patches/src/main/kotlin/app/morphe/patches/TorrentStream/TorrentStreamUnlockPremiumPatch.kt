package app.morphe.patches.torrentstream

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 2.0.4 (versionCode 13), NÃO TESTADO em aparelho.
//
// O app não tem um "isPremium()" espalhado: o estado de assinatura é um objeto imutável
// (classe `fr4` na 2.0.4) criado pelo fluxo do Google Play Billing:
//
//   class Subscription(val isPremium: Boolean, val plan: Plan?, <Z>, <I>) // Z = "checked"
//   toString() = "Subscription(isPremium=" + a + ", plan=" + b + ", fromDebug=false, checked=" + c + ")"
//
// `fr4.a` (isPremium) é lido em todos os pontos que importam:
//   - xp0.p  : combina AppRemoteConfig + fr4 -> e9 (estado de anúncios). Anúncio só liga se !fr4.a
//   - d0 / g0 / jb0 / jj5 / pg2 / vp0 / wu9 / pe1 : telas, limites e a tela Premium
// `fr4.b` (plan) NÃO é lido fora da própria classe (só equals/hashCode/toString), então
// deixar plan = null com isPremium = true é seguro.
//
// Só existe UM construtor (ZLfq3;ZI)V, chamado em cj3, hg4, i0, lq3 e m91 (estado inicial,
// "carregando", resultado do Billing). Forçar p1 = true nele cobre todos os caminhos, inclusive
// o estado inicial antes do Billing responder.
//
// REGRA (aprendida no BuzzCast): addInstructions só em índice 0 e sem labels/desvios dentro do trecho.
// O construtor tem .locals 1 e p1 é o registrador v2, então `const/4 p1, 0x1` cabe.
// ============================================================================

/**
 * Âncora: toString() da classe de assinatura. O literal "Subscription(isPremium=" vem do nome
 * do campo no código-fonte, então sobrevive ao R8 (que só renomeia identificadores).
 */
private object SubscriptionToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("Subscription(isPremium="),
)

@Suppress("unused")
val torrentStreamUnlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks all premium features and hides premium offers.",
    default = true,
) {
    compatibleWith(TorrentStreamCompatibility.TORRENT_STREAM)

    execute {
        val constructor = SubscriptionToStringFingerprint.classDef.methods
            .singleOrNull { it.name == "<init>" }
            ?: throw PatchException("Torrent Stream: could not find the subscription state constructor")

        // Sanidade: (boolean, Plan, boolean, int). Se a assinatura mudar, é melhor falhar do que
        // escrever no registrador errado.
        val params = constructor.parameterTypes.map { it.toString() }
        if (params.size != 4 || params[0] != "Z" || params[2] != "Z" || params[3] != "I") {
            throw PatchException("Torrent Stream: unexpected subscription constructor $params")
        }

        // p1 = isPremium. Escrever em parâmetro antes do super-init é válido (só `this` fica não inicializado).
        constructor.addInstructions(0, "const/4 p1, 0x1")
    }
}
