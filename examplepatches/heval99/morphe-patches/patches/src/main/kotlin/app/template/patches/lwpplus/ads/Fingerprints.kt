package app.template.patches.lwpplus.ads

import app.morphe.patcher.Fingerprint

// The ad SDKs' startup providers, declared in the merged manifest (so R8 keeps the names) and run on
// every cold start before Application.onCreate, whether or not an ad is ever shown: Yandex Mobile
// Ads (which also brings AppMetrica), the AdMob-Yandex mediation integrity check, Meta Audience
// Network's dynamic loader and Liftoff Vungle. 3.83, 2026-12-15.

internal object YandexAdsProviderFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/core/initializer/YandexAdsInitializeProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

internal object AdMobIntegrityProviderFingerprint : Fingerprint(
    definingClass = "Lcom/admob/mobileads/AdMobIntegrityCheckProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

internal object AudienceNetworkProviderFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/AudienceNetworkContentProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

internal object VungleProviderFingerprint : Fingerprint(
    definingClass = "Lcom/vungle/ads/VungleProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)
