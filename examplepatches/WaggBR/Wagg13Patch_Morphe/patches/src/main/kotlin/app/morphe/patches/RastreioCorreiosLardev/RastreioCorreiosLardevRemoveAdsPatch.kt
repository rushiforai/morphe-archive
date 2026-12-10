package app.morphe.patches.rastreiocorreioslardev

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 3.0.1 (versionCode 84), NÃO TESTADO em aparelho.
//
// Único anúncio do app: banner AdMob adaptativo (unit ...5131738978), criado em r7.j.a() só
// quando a build NÃO é PRO. O "Unlock premium" (o7.i.c() = true) já derruba o banner e a
// inicialização do MobileAds feita pelo wrapper do AdView (hd.<init>).
//
// O que sobra é o MobileAdsInitProvider, ContentProvider declarado no manifest que sobe o SDK
// no boot do processo (antes de qualquer tela), mesmo sem nenhum anúncio. Aqui attachInfo vira
// return-void: o SDK não inicializa, não consulta o AD_ID e não fala com a rede de anúncios.
// É o mesmo corte usado no Rastreador Correios (Rastreio Black) e no CPU-Z.
//
// Depende do "Unlock premium": é ele que impede o banner de ser criado (sem ele o AdView seria
// montado sem o SDK inicializado).
//
// REGRA: só ADICIONA uma instrução no índice 0 (nunca apaga). attachInfo devolve void.
// ============================================================================

private object AdsInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "attachInfo",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
)

@Suppress("unused")
val rastreioCorreiosLardevRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner ad and stops the ad service from starting at boot. Requires \"Unlock premium\".",
    default = true,
) {
    dependsOn(rastreioCorreiosLardevUnlockPremiumPatch)
    compatibleWith(RastreioCorreiosLardevCompatibility.RASTREIO_CORREIOS_LARDEV)

    execute {
        AdsInitProviderFingerprint.method.addInstructions(0, "return-void")
    }
}
