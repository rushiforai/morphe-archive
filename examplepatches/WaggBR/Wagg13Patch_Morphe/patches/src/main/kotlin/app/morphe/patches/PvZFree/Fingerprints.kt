package app.morphe.patches.pvzfree

import app.morphe.patcher.Fingerprint

// GoogleImaDriver (classes5.dex, pacote com.popcap.pcsp.marketing) nao e ofuscado: classe +
// nome + assinatura bastam. Os dois metodos sao chamados pelo codigo nativo via JNI.

// public boolean ShowAd()  - mostra o anuncio de video e avisa o nativo (clicked/closed).
internal object ImaShowAdFingerprint : Fingerprint(
    definingClass = "Lcom/popcap/pcsp/marketing/GoogleImaDriver;",
    name = "ShowAd",
    returnType = "Z",
    parameters = emptyList(),
)

// public void loadAd(Context, String) - pede o anuncio de video e dispara o callback
// que o codigo nativo usa para sair da tela de carregamento.
internal object ImaLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/popcap/pcsp/marketing/ima/GoogleImaAgent;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

// Anuncios do ironSource (mediacao do GluAds). O config do 3.19.0 manda interstitial e
// rewardedInterstitial para o ironSource, e o placement "Pre_Level" e o anuncio que
// aparece antes da partida. As classes csdk.gluads.ironsource nao sao ofuscadas, entao
// classe + nome + assinatura ja identificam o metodo (o mesmo nome existe na base, por
// isso definingClass e obrigatorio).
internal object IronSourceRvShowFingerprint : Fingerprint(
    definingClass = "Lcsdk/gluads/ironsource/EAIronSourceRVManager;",
    name = "show",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

internal object IronSourceRvLoadFingerprint : Fingerprint(
    definingClass = "Lcsdk/gluads/ironsource/EAIronSourceRVManager;",
    name = "load",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

internal object IronSourceRvIsLoadedFingerprint : Fingerprint(
    definingClass = "Lcsdk/gluads/ironsource/EAIronSourceRVManager;",
    name = "isLoaded",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

internal object IronSourceInterstitialShowFingerprint : Fingerprint(
    definingClass = "Lcsdk/gluads/ironsource/EAIronSourceInterstitialManager;",
    name = "show",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

internal object IronSourceInterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcsdk/gluads/ironsource/EAIronSourceInterstitialManager;",
    name = "load",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

internal object IronSourceInterstitialIsLoadedFingerprint : Fingerprint(
    definingClass = "Lcsdk/gluads/ironsource/EAIronSourceInterstitialManager;",
    name = "isLoaded",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

// Em aparelhos sem o servico C2DM do Google, a lista de servicos vem vazia e o
// metodo original chama get(0), lancando IndexOutOfBoundsException dentro da GLThread.
internal object NotificationRegistrationFingerprint : Fingerprint(
    definingClass = "Lcom/ea/blast/NotificationAndroid;",
    name = "RegisterApplicationForNotifications",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)
