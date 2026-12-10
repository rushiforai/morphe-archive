package app.morphe.patches.snaptube

import app.morphe.patcher.Fingerprint

// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam entre métodos
// (public, public final, public static, declared-synchronized).

// ---------------------------------------------------------------------------------------
// Anúncios
// ---------------------------------------------------------------------------------------

// o.ni.h(): chave geral de anúncios (implementa o serviço "IAdsManager"). Hoje devolve true
// quando o usuário já passou do período de carência e a flag remota "key.enable_ad" está
// ligada. A abertura (SplashAdManager) e os anúncios de lista, de detalhe e de download
// (PhoenixApplication.n()) consultam este método.
internal object AdsGlobalSwitchFingerprint : Fingerprint(
    definingClass = "Lo/ni;",
    name = "h",
    returnType = "Z",
    parameters = listOf(),
)

// o.t74.g(posição, extras, regra): passagem obrigatória das três decisões por posição de
// anúncio (carregar, exibir e pré-carregar: b, c e h). Devolve um o.mg: mg$c = liberado,
// mg$b = bloqueado com motivo. Quando bloqueado, o app segue o fluxo SEM o anúncio, inclusive
// no "assista a um anúncio para baixar" (ChooseFormatAdRewardViewModel.m cai em onPass).
internal object AdPositionDecisionFingerprint : Fingerprint(
    definingClass = "Lo/t74;",
    name = "g",
    returnType = "Lo/mg;",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;", "Lo/c94;"),
)

// ---------------------------------------------------------------------------------------
// Rastreamento
// ---------------------------------------------------------------------------------------

// o.p59 é o rastreador central do app (implementa o.cx4). f(evento) e g(nome, evento) são
// as duas portas de entrada de todo evento de uso; ambas só agendam o envio (Sensors Analytics
// e o resto) em uma thread própria.
internal object TrackEventFingerprint : Fingerprint(
    definingClass = "Lo/p59;",
    name = "f",
    returnType = "V",
    parameters = listOf("Lo/sw4;"),
)

internal object TrackNamedEventFingerprint : Fingerprint(
    definingClass = "Lo/p59;",
    name = "g",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lo/sw4;"),
)

// PubnativeInsightsManager.trackData: fila de "insights" de anúncios enviada ao servidor de
// mediação (impressão, clique, erro de cada anúncio).
internal object AdInsightsTrackDataFingerprint : Fingerprint(
    definingClass = "Lnet/pubnative/mediation/insights/PubnativeInsightsManager;",
    name = "trackData",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lnet/pubnative/mediation/insights/model/PubnativeInsightDataModel;",
    ),
)

// ---------------------------------------------------------------------------------------
// Atividade em segundo plano
// ---------------------------------------------------------------------------------------

// o.rx1 é o "DaemonHelper": b() liga o processo guardião (:keeper) e c() agenda o
// RebirthJobService, que reabre o app periodicamente em segundo plano.
internal object DaemonStartFingerprint : Fingerprint(
    definingClass = "Lo/rx1;",
    name = "b",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object RebirthJobFingerprint : Fingerprint(
    definingClass = "Lo/rx1;",
    name = "c",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

// ---------------------------------------------------------------------------------------
// Atualização
// ---------------------------------------------------------------------------------------

// Config.o4(): lê "key.is_upgrade_enabled" (padrão true). Só o CheckSelfUpgradeManager usa.
internal object SelfUpgradeEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/premium/configs/Config;",
    name = "o4",
    returnType = "Z",
    parameters = listOf(),
)
