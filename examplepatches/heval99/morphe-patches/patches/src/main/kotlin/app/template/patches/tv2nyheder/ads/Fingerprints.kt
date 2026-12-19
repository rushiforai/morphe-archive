package app.template.patches.tv2nyheder.ads

import app.morphe.patcher.Fingerprint

// The video players build their media through media3's DefaultMediaSourceFactory (R8-renamed). Its
// createMediaSource(MediaItem) wraps the content in an ads media source when the item carries an ad
// tag and an ads-loader provider (the app sets an IMA loader) is configured; without the provider it
// logs one of these two lines and returns the content source. The log texts are media3's own.
internal const val NO_ADS_LOADER_LOG = "Playing media without ads, as no AdsLoader was provided."
internal const val NO_ADS_PROVIDER_LOG =
    "Playing media without ads. Configure ad support by calling setAdsLoaderProvider and setAdViewProvider."

internal object MediaSourceFactoryCreateFingerprint : Fingerprint(
    strings = listOf(NO_ADS_LOADER_LOG, NO_ADS_PROVIDER_LOG),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)
