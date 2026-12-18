package app.morphe.patches.rootchecker

import app.morphe.patcher.patch.bytecodePatch

// Llk0;->try é o "Remove Ads comprado". Todo caminho de anúncio (banner, intersticial, nativo, consentimento
// UMP) já checa a flag e desiste; ver RootCheckerPurchaseFlags.kt. Não precisa de segunda camada.
@Suppress("unused")
val rootCheckerRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Marks the Remove Ads purchase as owned: no banners, interstitials, native ads or consent prompts.",
    default = true,
) {
    compatibleWith(RootCheckerCompatibility.ROOT_CHECKER)

    execute {
        PurchaseFlagsFingerprint.method.setPurchaseFlags("try")
    }
}
