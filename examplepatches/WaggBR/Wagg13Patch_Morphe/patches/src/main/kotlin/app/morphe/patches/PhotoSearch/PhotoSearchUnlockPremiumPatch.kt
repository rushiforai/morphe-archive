package app.morphe.patches.photosearch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Só insere instruções no índice 0 (nunca apaga), mesma regra dos outros patches do repo,
// para não gerar VerifyError por blocos try/catch órfãos.
//
// v0 é registrador local nos três métodos (todos têm 3+ registradores e só 1 parâmetro:
// "this"), então const/4 v0 + return v0 é seguro.
private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

// Como o app decide quem é Premium (2.1.50):
//  - O SDK BigQ guarda "IS_VIP_ACCOUNT" nas SharedPreferences; a compra real (Google Play
//    Billing) chama setVipMember(true) em NewBillingClientLifecycle.recomputeVipFromUnion().
//  - isVipMember() é lido por: splash (pula direto para a tela inicial), handButtonPremium
//    (libera o recurso sem paywall nem anúncio recompensado), todos os pontos de anúncio e
//    BillingActivity (mostra "você é VIP").
//  Forçar isVipMember() = true cobre tudo isso; não é preciso tocar nas telas do app.
//
// Os recursos que dependem de validação no servidor do app (PhotoQ / PlantQ) continuam
// sujeitos às regras do servidor.
@Suppress("unused")
val photoSearchUnlockPremiumPatch = bytecodePatch(
    name = "Photo Search Unlock Premium",
    description = "Unlocks all Premium features without a subscription and removes the paywalls.",
    default = true,
) {
    compatibleWith(PHOTOSEARCH_COMPATIBILITY)

    execute {
        IsVipMemberFingerprint.method.addInstructions(0, RETURN_TRUE)

        // Reforço: VIP temporário (por prazo). Fail-soft, ninguém a chama nesta versão.
        IsVipActiveFingerprint.methodOrNull?.addInstructions(0, RETURN_TRUE)

        // Sem isso, um APK instalado fora da Play Store faz o SDK recusar a inicialização
        // ("instale pela Google Play") e o app não passa da splash.
        IsInstalledFromGooglePlayFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
