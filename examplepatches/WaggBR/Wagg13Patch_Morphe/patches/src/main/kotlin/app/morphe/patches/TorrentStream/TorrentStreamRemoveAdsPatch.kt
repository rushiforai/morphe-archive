package app.morphe.patches.torrentstream

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 2.0.4 (versionCode 13), NÃO TESTADO em aparelho.
//
// Os anúncios (AdMob: banner, intersticial, recompensado) são ligados/desligados por quatro
// flags do AppRemoteConfig (Remote Config do Firebase, classe com nome limpo porque é
// @Serializable e o R8 mantém o nome). Os getters têm `.locals 0`, então p0 == v0:
//   isAdEnabled() / isBannerAdEnabled() / isInterstitialAdEnabled() / isRewardedAdEnabled()
//
// Único consumidor das quatro: xp0.p (combina config + estado de assinatura -> e9). Com todas
// false, e9 sai sem banner, sem intersticial e sem o botão de "assistir anúncio para ganhar
// Pro" (rewarded). Complementa o "Unlock premium" (que também apaga os anúncios), mas este
// patch funciona sozinho, sem mexer em nada de assinatura.
// ============================================================================

private const val APP_REMOTE_CONFIG = "Lcom/inceptionapps/torrentstream/core/config/AppRemoteConfig;"

private object IsAdEnabledFingerprint : Fingerprint(
    definingClass = APP_REMOTE_CONFIG,
    name = "isAdEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private object IsBannerAdEnabledFingerprint : Fingerprint(
    definingClass = APP_REMOTE_CONFIG,
    name = "isBannerAdEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private object IsInterstitialAdEnabledFingerprint : Fingerprint(
    definingClass = APP_REMOTE_CONFIG,
    name = "isInterstitialAdEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private object IsRewardedAdEnabledFingerprint : Fingerprint(
    definingClass = APP_REMOTE_CONFIG,
    name = "isRewardedAdEnabled",
    returnType = "Z",
    parameters = listOf(),
)

// p0 == v0 (.locals 0): devolver false sem depender de registrador extra e sem labels.
private const val RETURN_FALSE = """
    const/4 p0, 0x0
    return p0
"""

@Suppress("unused")
val torrentStreamRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes banner, full-screen and rewarded ads.",
    default = true,
) {
    compatibleWith(TorrentStreamCompatibility.TORRENT_STREAM)

    execute {
        listOf(
            IsAdEnabledFingerprint,
            IsBannerAdEnabledFingerprint,
            IsInterstitialAdEnabledFingerprint,
            IsRewardedAdEnabledFingerprint,
        ).forEach { it.method.addInstructions(0, RETURN_FALSE) }
    }
}
