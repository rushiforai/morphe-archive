package app.dan.patches.chotot.performance

import app.morphe.patcher.Fingerprint

object MobileAdsInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

object MobileAdsInitializeWithListenerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;",
    ),
)

// Home feed scroll listener: finds the first fully visible listing with a video and starts its preview.
object TryUpdatingFirstVisibleItemPositionFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/sd/features/homepage/commons/HomePageAutoPlayGifOnScrollListener;",
    name = "tryUpdatingFirstVisibleItemPosition",
    returnType = "V",
    parameters = listOf("Landroidx/recyclerview/widget/RecyclerView;"),
)
