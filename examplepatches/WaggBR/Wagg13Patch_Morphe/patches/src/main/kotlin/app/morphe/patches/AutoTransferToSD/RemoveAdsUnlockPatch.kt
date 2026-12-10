package app.morphe.patches.autotransfer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Só insere instruções no índice 0 (nunca apaga), mesma regra dos outros patches do repo,
// para não gerar VerifyError por blocos try/catch órfãos.
//
// IsAdPurchased() é método estático sem parâmetros e tem 3 registradores (todos locais),
// então const/4 v0 + return v0 é seguro.
private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

// Como o app decide quem é "Premium" (1.73):
//  - O billing (ACApplication.CheckInAppPurchase, BillingInitializer, telas de assinatura)
//    grava "REMOVE_ADS" = true/false; a cada abertura o Play Billing pode sobrescrever
//    esse valor para false. Por isso o patch força o retorno do método de leitura, em vez
//    de gravar a flag uma vez.
//  - Com IsAdPurchased() = true: nenhum anúncio é carregado (AdMob não é nem consultado),
//    a splash pula o fluxo de consentimento/anúncio de abertura e os recursos que pedem
//    "assista a um anúncio" (Auto Transfer, Add Pair, Schedule Transfer) abrem direto.
//
// Fora do alcance do patch: as telas de compra continuam existindo no menu (o app só não
// as exige mais).
@Suppress("unused")
val autoTransferRemoveAdsUnlockPatch = bytecodePatch(
    name = "Remove ads and unlock features",
    description = "Removes all ads and unlocks the features that normally ask you to watch an ad first.",
    default = true,
) {
    compatibleWith(AUTOTRANSFER_COMPATIBILITY)

    execute {
        IsAdPurchasedFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
