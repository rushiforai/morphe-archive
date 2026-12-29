package app.aapam.patches.hotstarmobile.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object MobileAdMetadataConstructorFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("ssaiTag", "perPodPositions"),
)

internal object MobileWatchLiveAdsInitDataFingerprint : Fingerprint(
    definingClass = "Lcom/hotstar/ads/watch/WatchLiveAdsViewModel;",
    returnType = "V",
    strings = listOf("WatchLiveAdsViewModel", "Hs-Id"),
)

internal object MobileWatchLiveAdsInitSgaiFingerprint : Fingerprint(
    definingClass = "Lcom/hotstar/ads/watch/WatchLiveAdsViewModel;",
    returnType = "V",
    strings = listOf("stream_ads_insertion:sgai", "SGAI_Prefetcher"),
)

internal object MobileLiveAdsManagerQueueFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("LiveAdsManager", "onLiveAdInfoAvailable - Queue is empty, adInfo added to Queue"),
)

internal object MobileLiveAdsManagerTickFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("LiveAdsManager", "Removed stale ad at %d"),
)

internal object MobileLiveAdsManagerRequestFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("LiveAdsManager", "AdId is empty, skipping ad fetch"),
)

internal object MobileSgaiPrefetcherFetchFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("SGAI_Prefetcher", "fetch called: ", "FuseHttpClient config is not set"),
)

internal object MobileAdCuePointsConverterFingerprint : Fingerprint(
    strings = listOf("getCuePointsList(...)"),
)

internal object MobileDisplayAdComposableFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf("DisplayAd"),
    custom = { method, _ ->
        method.parameterTypes.size == 5 &&
            method.parameterTypes[0] == "Z" &&
            method.parameterTypes[1] == "Lcom/hotstar/bff/models/widget/DisplayAdData;" &&
            method.parameterTypes[3] == "Landroidx/compose/runtime/b;" &&
            method.parameterTypes[4] == "I"
    },
)

internal object MobileSgaiManifestTailorFingerprint : Fingerprint(
    returnType = "Ljava/io/InputStream;",
    strings = listOf("SGAI_ManifestTailor", "HlsManifestTailor not initialised"),
    custom = { method, _ ->
        method.parameterTypes.size == 2 && method.parameterTypes[1] == "Ljava/io/InputStream;"
    },
)
