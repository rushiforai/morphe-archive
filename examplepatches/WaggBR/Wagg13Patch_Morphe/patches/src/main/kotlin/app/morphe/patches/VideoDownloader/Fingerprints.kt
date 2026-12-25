package app.morphe.patches.videodownloader

import app.morphe.patcher.Fingerprint

// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam entre versões.

// Lew0;->a(Context)Lew0;  — singleton de configuração/estado do app (2.8.0).
// Na primeira chamada ele lê o JSON salvo no MMKV/SharedPreferences, preenche os campos e
// faz "sput-object v0, Lew0;->T". O campo inteiro Lew0;->A é o estado de compra:
//   0 = grátis (mostra anúncios)   2 = comprou "video.downloader.videodownloader.removeads"
//   4 = assinatura monthly         1 = assinatura yearly
// Quem grava A = 2/4/1 é j44.onQueryPurchasesResponse (2.8.0); todo o resto (anúncios,
// menu "Remove Ads", diálogo de desbloqueio por vídeo) só lê "A != 0" direto do campo
// (banner ep4.F/G, menu em MainTabsActivity.onCreateOptionsMenu, splash...).
internal object AppStateSingletonFingerprint : Fingerprint(
    definingClass = "Lew0;",
    name = "a",
    returnType = "Lew0;",
    parameters = listOf("Landroid/content/Context;"),
)

// Lep4;->F(Activity)Z — carrega o banner. Já devolve false quando A != 0; este patch só
// reforça (camada extra) e evita a requisição ao SDK de anúncios.
internal object BannerLoadFingerprint : Fingerprint(
    definingClass = "Lep4;",
    name = "F",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;"),
)

// Lep4;->G(Activity, ViewGroup)Z — anexa o banner à tela. Mesmo critério.
internal object BannerShowFingerprint : Fingerprint(
    definingClass = "Lep4;",
    name = "G",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;", "Landroid/view/ViewGroup;"),
)
