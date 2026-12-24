package patches.sggmega

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.planPatchPass
import patches.common.startsWithConstReturn
import patches.common.startsWithReturnVoid

/*
 * I Love Crosswords 1.0.10 ships Google Mobile Ads 25.4.0 (AdMob) plus a home-grown "Monkey" ad layer:
 *
 *   - defpackage/z70 ("Monkey NetworkAdManager", singleton vz.m): `e()` loads the AdMob interstitial
 *     (ca-app-pub-6764139555330277/8779443072) via c00.a and `f(String)` loads the AdMob rewarded ad
 *     (ca-app-pub-6764139555330277/2349766090) via s92.a. `d()` is the "rewarded ad ready" query.
 *   - defpackage/pn0 ("Monkey UMPManager"): UMP consent gather/form (`e()` loads the form, `f()`
 *     requests ConsentInformation; nn0 dispatches them on the UI thread).
 *   - defpackage/bu0: `a()` walks the "ads" array from the remote cloud config
 *     (https://apps.secondgeargames.com/sggads/com.sgg.mega.1, live JSON: networkAds=true, 39 promos)
 *     to pick the next Second Gear Games cross-promo house ad, rendered by zt0 / c.N().
 *
 * Killing the two loaders makes the interstitial never load (c.T() takes the "not ready" branch and
 * continues) and the rewarded button stay disabled. The UMP no-op stops the consent network handshake
 * and MobileAds init path. Picking a house ad always returns false, so zt0 stays hidden and the promo
 * dialog is never built. No manifest resource change is needed, so the stock resource table is untouched.
 *
 * Re-patch safety: each anchor is checked for its exact post-patch entry stub (`return-void` or
 * `const/4 v0, 0; return v0`) before applying. An APK that already went through this patch (or a
 * hand-patched build with the same stubs) skips the whole patch with a log line instead of stacking
 * duplicate stubs.
 */
private const val PATCH_NAME = "Remove ads (I Love Crosswords)"
private const val NETWORK_AD_MANAGER = "Lz70;"
private const val UMP_MANAGER = "Lpn0;"
private const val CLOUD_CONFIG_STORE = "Lbu0;"

@Suppress("unused")
val xwordsRemoveAdsPatch = patch(
    name = PATCH_NAME,
    description = "Blocks AdMob, UMP consent, and Second Gear Games house ads.",
) {
    compatibleWith(COMPATIBILITY_XWORDS)

    execute {
        val adManager = mutableClassDefBy(NETWORK_AD_MANAGER)
        val loadInterstitial = adManager.methods.firstOrNull {
            it.name == "e" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: error("I Love Crosswords: interstitial loader z70.e() not found")
        val loadRewarded = adManager.methods.firstOrNull {
            it.name == "f" && it.returnType == "V" && it.parameterTypes == listOf("Ljava/lang/String;")
        } ?: error("I Love Crosswords: rewarded loader z70.f(String) not found")

        val ump = mutableClassDefBy(UMP_MANAGER)
        val loadConsentForm = ump.methods.firstOrNull {
            it.name == "e" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: error("I Love Crosswords: UMP form loader pn0.e() not found")
        val requestConsentInfo = ump.methods.firstOrNull {
            it.name == "f" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: error("I Love Crosswords: UMP consent request pn0.f() not found")

        val houseAds = mutableClassDefBy(CLOUD_CONFIG_STORE)
        val nextHouseAd = houseAds.methods.firstOrNull {
            it.name == "a" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: error("I Love Crosswords: house-ad picker bu0.a() not found")

        val anchors = linkedMapOf(
            "z70.e()" to if (loadInterstitial.startsWithReturnVoid()) {
                AnchorState.ALREADY_PATCHED
            } else {
                AnchorState.STOCK
            },
            "z70.f(String)" to if (loadRewarded.startsWithReturnVoid()) {
                AnchorState.ALREADY_PATCHED
            } else {
                AnchorState.STOCK
            },
            "pn0.e()" to if (loadConsentForm.startsWithReturnVoid()) {
                AnchorState.ALREADY_PATCHED
            } else {
                AnchorState.STOCK
            },
            "pn0.f()" to if (requestConsentInfo.startsWithReturnVoid()) {
                AnchorState.ALREADY_PATCHED
            } else {
                AnchorState.STOCK
            },
            "bu0.a()" to if (nextHouseAd.startsWithConstReturn(0)) {
                AnchorState.ALREADY_PATCHED
            } else {
                AnchorState.STOCK
            },
        )
        if (planPatchPass(PATCH_NAME, anchors) == PatchPass.ALREADY_APPLIED) return@execute

        if (anchors["z70.e()"] == AnchorState.STOCK) loadInterstitial.addInstructions(0, "return-void")
        if (anchors["z70.f(String)"] == AnchorState.STOCK) loadRewarded.addInstructions(0, "return-void")
        if (anchors["pn0.e()"] == AnchorState.STOCK) loadConsentForm.addInstructions(0, "return-void")
        if (anchors["pn0.f()"] == AnchorState.STOCK) requestConsentInfo.addInstructions(0, "return-void")
        if (anchors["bu0.a()"] == AnchorState.STOCK) {
            nextHouseAd.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}
