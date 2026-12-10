package app.morphe.patches.bgeraserremovebg

import app.morphe.patcher.Fingerprint

// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam entre versões.
// Todos os três métodos estão no classes.dex principal e são únicos por classe + nome + assinatura
// (conferido no 2.381.110).

// Lly;->f(Context)Z  — "o usuário é Pro?". É o ÚNICO portão de assinatura do app (152 pontos
// de chamada: telas de IA, recorte, paywalls, selos PRO, limites). Hoje ele:
//   1. confere a assinatura do APK (vy4.b -> substring do certificado == constante) e, se não bater,
//      chama vy4.a() que lança RuntimeException (anti-adulteração);
//   2. devolve true se ly.h() (Pro temporário por prazo: chave Lly;->c guarda um instante > agora)
//      ou se a flag booleana da chave Lly;->b for true. As chaves são decodificadas em runtime pelo
//      Decoder nativo (photo.collage.decode.Decoder), então não dá para ler o nome estaticamente; a
//      compra pelo Google Play Billing (La52;->a, Loe3;->h) grava "removeads", "vip.permanent" e
//      "SubscribePro" por esses mesmos helpers.
internal object IsProFingerprint : Fingerprint(
    definingClass = "Lly;",
    name = "f",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

// Lly;->a(Context)Z  — "deve mostrar anúncio?". Devolve true quando a flag de anúncios removidos
// (chave ofuscada 'AWUJbx5lJWRz') é false E ly.f() é false. 59 pontos de chamada: onResume/
// onPause de quase todas as telas (banner), splash, resultado do recorte, Lwt;->b etc.
internal object ShouldShowAdsFingerprint : Fingerprint(
    definingClass = "Lly;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

// Ldu;->i(Context)Z  — limite diário de cliques em anúncio (proteção contra clique inválido do
// AdMob): true quando o contador do dia já passou do máximo. É chamado no início do carregamento
// de TODOS os formatos (Lc05;->m rewarded, Lzh2;->n intersticial/abertura, Llt;->l banner,
// Lt53;->m nativo). Quando devolve true o gerenciador não chama o SDK: cai no ramo normal de
// "falha de carregamento" e avisa o listener (Lst2) com um Le(erro).
internal object AdLoadBlockedFingerprint : Fingerprint(
    definingClass = "Ldu;",
    name = "i",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)
