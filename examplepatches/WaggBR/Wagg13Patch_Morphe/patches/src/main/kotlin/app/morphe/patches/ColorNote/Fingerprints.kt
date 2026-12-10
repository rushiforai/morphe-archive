package app.morphe.patches.colornote

import app.morphe.patcher.Fingerprint

// Classes e métodos são ofuscados (R8), então o encaixe é por classe + nome + tipo de retorno
// + parâmetros, conferidos contra o dex da 4.9.4 (classes.dex). Sem accessFlags: o Morphe
// exige igualdade exata e eles não acrescentam nada aqui.

// sm.cc.y.i(): "a conta está no estado PREMIUM?" (return g() == y$d.PREMIUM).
// y é o gerenciador do estado da conta; g() mistura login, validade da assinatura
// (ha.a.i() = expirada) e licença vinda do servidor. Quem chama i() diretamente:
// Main$c.a, ba.d$d.x, ta.k1.X3, ta.z$f.a e o helper ba.z.b().
internal object AccountIsPremiumFingerprint : Fingerprint(
    definingClass = "Lsm/cc/y;",
    name = "i",
    returnType = "Z",
    parameters = listOf(),
)

// sm.ba.z.b(Context): helper estático "o usuário é Premium?" (devolve false se não houver
// conta; senão d.h(ctx).i()). É o portão de ~40 pontos do app: estilo de texto no editor,
// menus extras, sincronizar ao abrir, telas de lista e do editor, FAB, etc.
internal object IsPremiumHelperFingerprint : Fingerprint(
    definingClass = "Lsm/ba/z;",
    name = "b",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)
