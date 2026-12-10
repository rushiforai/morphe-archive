package app.morphe.patches.stickermaker

import app.morphe.patcher.Fingerprint

// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam entre versões.
// Os nomes são de 1.30.80 (ofuscado). Fingerprints ancoram em classe + método + assinatura.

// Le61;->d()Z — "isPro" do app (1.30.80).
// Le61 é o wrapper estático de SharedPreferences; d() lê o boolean "isPro" (chave criptografada
// "OXMacm8=", padrão false). Confirmado por Lx;->onSharedPreferenceChanged: quando a chave
// "isPro" muda, ele chama Le61.d() para saber se a compra entrou. São 103 pontos de chamada
// (banner, intersticial, telas de Pro, limites de editor, AI...), e TODO acesso a anúncio
// do app (Lp03.b/a, Lxv4.a, Lg10.b, Lq10.L) passa antes por este método.
internal object IsProFingerprint : Fingerprint(
    definingClass = "Le61;",
    name = "d",
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("OXMacm8="),
)

// Lp03;->b(Activity, Lva2;)Z — mostra o anúncio (intersticial/app-open) do posicionamento.
// Devolve true se mostrou; false é o caminho "sem anúncio" e o app segue o fluxo normal.
internal object ShowAdFingerprint : Fingerprint(
    definingClass = "Lp03;",
    name = "b",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;", "Lva2;"),
)

// Lp03;->a(Lva2;)V — pré-carrega o anúncio do posicionamento.
internal object PreloadAdFingerprint : Fingerprint(
    definingClass = "Lp03;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lva2;"),
)

// Lxv4;->a(Lva2;)V — pede o anúncio ao SDK (mediação AdMob/Pangle/Meta/InMobi/...),
// chamado também pelo Handler (Lop;->handleMessage) sem checar o estado Pro.
internal object RequestAdFingerprint : Fingerprint(
    definingClass = "Lxv4;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lva2;"),
)

// Lg10;->c(Le10;, Z)V — monta e mostra o anúncio nativo dentro do container. Alguns
// chamadores (Lzx3;->s, Lsd;->run) não checam Pro por conta própria.
internal object NativeAdBindFingerprint : Fingerprint(
    definingClass = "Lg10;",
    name = "c",
    returnType = "V",
    parameters = listOf("Le10;", "Z"),
)
