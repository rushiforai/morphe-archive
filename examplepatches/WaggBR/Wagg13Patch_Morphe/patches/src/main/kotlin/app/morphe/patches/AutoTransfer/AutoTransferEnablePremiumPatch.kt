package app.morphe.patches.autotransfer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

// No Lite, k2.i.e() ("é premium?") só retorna true quando o módulo dinâmico "Premium Module"
// (interface p043i2.a, carregado por ServiceLoader em k2.i.c()) está instalado e confirma a compra.
// Esse módulo NÃO vem no .xapk, então o campo f25460b fica null e e() é sempre false.
//
// e() é o gate de premium usado por ~15 pontos do APK base: condições de data (n2.S), mais de um
// conjunto de regras e mais de uma condição (n2.b0), backup/restauração (l2.s), status premium,
// esconder o anúncio (AdsBannerView.f), TransferItemIgnore e n2.p0. Forçar e() a retornar true
// libera todos esses recursos, que são calculados no próprio base.
//
// O que NÃO dá para liberar: a lógica que fica no módulo ausente (várias tarefas, formato de backup
// do módulo, avaliação de condições do módulo). Todo consumidor do módulo checa d() != null antes de
// usá-lo e cai no comportamento local (uma tarefa), então forçar e() não causa NullPointerException.
private object PremiumCheckFingerprint : Fingerprint(
    definingClass = "Lk2/i;",
    name = "e",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val autoTransferEnablePremiumPatch = bytecodePatch(
    name = "Enable premium",
    description = "Unlocks premium features such as date conditions, multiple rules, and backups.",
    default = true,
) {
    compatibleWith(AUTO_TRANSFER_COMPATIBILITY)

    execute {
        PremiumCheckFingerprint.method.returnEarly(true)
    }
}