package app.morphe.patches.autotransfer

import app.morphe.patcher.Fingerprint

// ACApplication.IsAdPurchased(): lê a flag "REMOVE_ADS" (FastSave) e é o ÚNICO portão do
// "Premium" do app (compra única "ad.free_remove.ads"). Ela é consultada por:
//  - banners, nativo, intersticial e anúncio de abertura (AdNetworkClass,
//    MyInterstitialAdsManager, SplashActivity);
//  - diálogos de "assista a um anúncio para liberar" (Auto Transfer, Add Pair e
//    Schedule Transfer), que só aparecem quando !IsAdPurchased() && IsGooglePlayUser();
//  - a tela de boas-vindas/pop-up de assinatura (Home_Activity).
// A classe e o método NÃO são ofuscados nesta versão, então o encaixe é por nome real.
// Sem accessFlags: o Morphe exige igualdade exata e não precisamos dela.
internal object IsAdPurchasedFingerprint : Fingerprint(
    definingClass = "Lcom/sparkapps/autotransfer/ks/ACApplication;",
    name = "IsAdPurchased",
    returnType = "Z",
    parameters = listOf(),
)
