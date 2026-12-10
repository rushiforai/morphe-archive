package app.morphe.patches.videodownloader

import app.morphe.patcher.Fingerprint

// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam entre versões.

// Luw0;->a(Context)Luw0;  — singleton de configuração/estado do app (2.7.9).
// Na primeira chamada ele lê o JSON salvo no MMKV/SharedPreferences, preenche os campos e
// faz "sput-object v0, Luw0;->T". O campo inteiro Luw0;->A é o estado de compra:
//   0 = grátis (mostra anúncios)   2 = comprou "video.downloader.videodownloader.removeads"
//   4 = assinatura monthly         1 = assinatura yearly
// Quem decide anúncio/menu "Remove Ads"/diálogo de desbloqueio por vídeo lê "A != 0" direto
// do campo (banner lr4.E/F, intersticial yj6.D/kv1.C, app-open pq4, nativo t10.z/A,
// RingtoneActivity.t, PlayerActivity.l, kk3.Q/s0/v0, MainTabsActivity menu, splash...).
internal object AppStateSingletonFingerprint : Fingerprint(
    definingClass = "Luw0;",
    name = "a",
    returnType = "Luw0;",
    parameters = listOf("Landroid/content/Context;"),
)

// Llr4;->E(Activity)Z — carrega o banner. Já devolve false quando A != 0; este patch só
// reforça (camada extra) e evita a requisição ao SDK de anúncios.
internal object BannerLoadFingerprint : Fingerprint(
    definingClass = "Llr4;",
    name = "E",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;"),
)

// Llr4;->F(Activity, ViewGroup)Z — anexa o banner à tela. Mesmo critério.
internal object BannerShowFingerprint : Fingerprint(
    definingClass = "Llr4;",
    name = "F",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;", "Landroid/view/ViewGroup;"),
)
