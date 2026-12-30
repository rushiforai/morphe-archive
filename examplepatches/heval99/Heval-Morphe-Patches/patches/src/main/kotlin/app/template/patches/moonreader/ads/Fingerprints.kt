package app.template.patches.moonreader.ads

import app.morphe.patcher.Fingerprint
import app.template.patches.moonreader.holdsString
import app.template.patches.moonreader.ownBooleanCalls
import app.template.patches.moonreader.staticFieldReads
import com.android.tools.smali.dexlib2.AccessFlags

// The single ad gate every ad path consults (MrAd.disableAds() up to 10.8; 11.0 renames the class and
// the method, r3.e.t()): subscribeAdFree || inRewardedVideoRemoveAdTime() || runCount < 3. The ad
// manager's constructor returns before initializing the ad SDK when it is true, and the interstitial,
// exit and rewarded show paths check it first. The ad manager is the only app class that touches the
// ad SDK, so forcing this one gate disables every ad without touching the SDK classes or billing.
// Found in the class that logs the rewarded ad-free time, as the static ()Z that reads one boolean and
// one int and asks one other ()Z of its own class.
object DisableAdsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        method.staticFieldReads().map { it.type } == listOf("Z", "I") && method.ownBooleanCalls() == 1 &&
            classDef.holdsString("in rewarded video to remove ad time, left: ")
    },
)

// Google Mobile Ads' manifest content provider (the class name is fixed by the merged manifest).
// At process start its attachInfo checks the AdMob app id and starts the SDK's app-measurement
// thread (flag load plus measurement start), whether or not the app ever shows an ad.
object MobileAdsInitProviderAttachInfoFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "attachInfo",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
)
