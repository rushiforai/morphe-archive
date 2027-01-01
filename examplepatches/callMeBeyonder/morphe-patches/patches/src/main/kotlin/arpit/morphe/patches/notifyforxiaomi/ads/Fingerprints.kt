package arpit.morphe.patches.notifyforxiaomi.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the banner creation method of the app's AdMob manager
 * (`Lnx9;->a(Lmx;Landroid/view/ViewGroup;Ljava/lang/Runnable;Ljava/lang/Runnable;)Z`,
 * classes3, `nx9.smali:199`, `.registers 7`).
 *
 * The first parameter type is the app's obfuscated base-activity class, declared as
 * `"L"`. All filter anchors are SDK calls in smali order: `iget-object` of the AdView
 * field (line 203), `new-instance AdView` (215), `BaseAdView.setAdSize` (262),
 * `BaseAdView.setAdUnitId` (275), `ViewGroup.addView` (284),
 * `BaseAdView.setAdListener` (310).
 * This fingerprint also pins the manager class for [BannerLoadFingerprint] and
 * [InterstitialPreShowDialogFingerprint] via `classFingerprint`.
 */
object BannerCreationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L", "Landroid/view/ViewGroup;", "Ljava/lang/Runnable;", "Ljava/lang/Runnable;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Lcom/google/android/gms/ads/AdView;",
        ),
        newInstance("Lcom/google/android/gms/ads/AdView;"),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/BaseAdView;",
            name = "setAdSize",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/BaseAdView;",
            name = "setAdUnitId",
        ),
        methodCall(
            definingClass = "Landroid/view/ViewGroup;",
            name = "addView",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/BaseAdView;",
            name = "setAdListener",
        ),
    ),
)

/**
 * Matches the banner load method of the same AdMob manager
 * (`Lnx9;->c()V`, classes3, `nx9.smali:1061`, `.registers 2`): `iget-object` of the
 * AdView field (line 1066) then `BaseAdView.loadAd` (1091). Scoped to the manager
 * class found by [BannerCreationFingerprint] because the empty parameter list alone
 * would be too weak.
 */
object BannerLoadFingerprint : Fingerprint(
    classFingerprint = BannerCreationFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Lcom/google/android/gms/ads/AdView;",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/BaseAdView;",
            name = "loadAd",
        ),
    ),
)

/**
 * Matches the interstitial loaded callback
 * (`Lkx9;->onAdLoaded(Ljava/lang/Object;)V`, classes3, `kx9.smali:1064`,
 * `.registers 10`), an `InterstitialAdLoadCallback` override. The SDK override name
 * is stable. Filter order: `check-cast` to `InterstitialAd` (line 1068),
 * `InterstitialAd.setOnPaidEventListener` (1102),
 * `InterstitialAd.setFullScreenContentCallback` (1132), then the throttled
 * `System.currentTimeMillis` / 120000 ms comparison and `InterstitialAd.show` at
 * line 1186 (last filter, used as the patch site). The `ApplicationMC.U` field is
 * not referenced (app class, not an SDK anchor).
 */
object InterstitialLoadedCallbackFingerprint : Fingerprint(
    name = "onAdLoaded",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        checkCast("Lcom/google/android/gms/ads/interstitial/InterstitialAd;"),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
            name = "setOnPaidEventListener",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
            name = "setFullScreenContentCallback",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
            name = "show",
            parameters = listOf("Landroid/app/Activity;"),
            returnType = "V",
        ),
    ),
)

/**
 * Matches the pre-loaded interstitial dialog method of the AdMob manager
 * (`Lnx9;->e(Landroid/app/Activity;)V`, classes3, `nx9.smali:1176`, `.registers 6`):
 * `iget-object` of the pre-loaded interstitial field (line 1180),
 * `new-instance MaterialAlertDialogBuilder` (1210), resource literal `0x7f141315`
 * (1219), then `setTitle` / `setMessage` / `setPositiveButton` (1232/1248/1293).
 * Scoped to the manager class found by [BannerCreationFingerprint].
 */
object InterstitialPreShowDialogFingerprint : Fingerprint(
    classFingerprint = BannerCreationFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
        ),
        newInstance("Lcom/google/android/material/dialog/MaterialAlertDialogBuilder;"),
        literal(0x7f141315),
        methodCall(
            definingClass = "Lcom/google/android/material/dialog/MaterialAlertDialogBuilder;",
            name = "setTitle",
        ),
        methodCall(
            definingClass = "Lcom/google/android/material/dialog/MaterialAlertDialogBuilder;",
            name = "setMessage",
        ),
        methodCall(
            definingClass = "Lcom/google/android/material/dialog/MaterialAlertDialogBuilder;",
            name = "setPositiveButton",
        ),
    ),
)
