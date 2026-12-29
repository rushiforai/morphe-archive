package app.template.patches.fctv33

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

// ---------------------------------------------------------------------------------------------
// P1 — the launch-time self-signature check
// ---------------------------------------------------------------------------------------------

internal const val SIGNATURE_UTILS_CLASS = "Lcom/rblive/common/utils/SignatureUtils;"
internal const val SPLASH_ACTIVITY_CLASS = "Lcom/rblive/launcher/splash/SplashActivity;"

/** The stock signing certificate's SHA-1, compiled into `SignatureUtils.<clinit>`. */
internal const val STOCK_SIGNATURE = "0AD61B698455C4A4A56AF6875A398BD22AF5E92F"

/**
 * Matches `SignatureUtils.getSignature(Landroid/content/Context;)Z`.
 *
 * Anchored on the class name and descriptor only - deliberately no body filters.
 *
 * A body filter here would break the patch on its own output: once the body has been replaced the
 * `getPackageInfo(...)` string is gone, so re-applying the bundle to an APK it already patched would
 * fail to match instead of recognising its own work. Identity is established inside the patch by
 * [SignatureConstantFingerprint] and by the two reference guards; see `Fctv33SignaturePatch`.
 */
internal object SignatureCheckFingerprint : Fingerprint(
    definingClass = SIGNATURE_UTILS_CLASS,
    name = "getSignature",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Matches `SignatureUtils.<clinit>`, which assigns the expected certificate SHA-1 to `SIGNATURE`.
 *
 * Stock: `const-string v0, "0AD61B69…"` / `sput-object v0, …->SIGNATURE`. Used to prove that the
 * class this patch is about to rewrite really is the one that pins the stock certificate - the
 * constant itself is not edited.
 */
internal object SignatureConstantFingerprint : Fingerprint(
    definingClass = SIGNATURE_UTILS_CLASS,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string(STOCK_SIGNATURE),
    ),
)

/**
 * Matches `SplashActivity.onCreate(Bundle)`, the only caller of the check.
 *
 * The `"signature wrong"` log line lives here and nowhere else. This patch does not edit the method;
 * the fingerprint exists so the guard can prove the caller is still present and still shaped the way
 * it was when this patch was written.
 */
internal object SplashSignatureGuardFingerprint : Fingerprint(
    definingClass = SPLASH_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("signature wrong"),
    ),
)

// ---------------------------------------------------------------------------------------------
// P2 - the player ad switch
// ---------------------------------------------------------------------------------------------

internal const val AD_MANAGER_CLASS = "Lcom/rblive/common/manager/ADManager;"
internal const val AD_MAVEN_MANAGER_CLASS = "Lcom/rblive/common/manager/AdMavenManager;"
internal const val DIRECT_LINK_MANAGER_CLASS = "Lcom/rblive/common/manager/DirectLinkManager;"

/**
 * Matches `ADManager.isEnableAD()Z`.
 *
 * Stock body is three units: `iget-boolean v0, v1, ADManager->enabledAD:Z` / `return v0`. It is the
 * app's own ad switch — the same field `disableAD()` clears for a legitimately activated user — and
 * it is read from exactly three places. Matched by class and descriptor so that re-applying this
 * bundle to an APK it already patched still resolves; the shape is checked separately in the patch.
 */
internal object AdSwitchFingerprint : Fingerprint(
    definingClass = AD_MANAGER_CLASS,
    name = "isEnableAD",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Matches `AdMavenManager.showPlayerInterstitial(Activity, callback)V`, the only method in the app
 * that puts a full-screen ad in front of a player.
 *
 * Anchored on the class and descriptor; the two reachable callers are `com.rblive.app.ui.player.
 * PlayerActivity->k` (phone, build 325) and `com.rblive.tv.ui.player.PlayerActivity->i` (TV).
 * Method names are build-specific; the guard checks the caller count, not these names. This patch does not edit it — the guard uses it to prove the ad path is still where the
 * report left it.
 */
internal object PlayerInterstitialFingerprint : Fingerprint(
    definingClass = AD_MAVEN_MANAGER_CLASS,
    name = "showPlayerInterstitial",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lsc/l;"),
)

/**
 * Matches `DirectLinkManager.handleAds(List)`, the third and last reader of the ad switch.
 *
 * The user's call on the DirectLink dialog was "do what you think best": it is behind the same
 * boolean, so clearing the switch removes it in the same stroke — the behaviour a paid user gets.
 */
internal object DirectLinkAdsFingerprint : Fingerprint(
    definingClass = DIRECT_LINK_MANAGER_CLASS,
    name = "handleAds",
    returnType = "Lgc/g;",
    parameters = listOf("Ljava/util/List;"),
)

/**
 * True when [method] already carries a body of the form `const/4 v0, <literal>; return v0`.
 *
 * Stock bodies never look like this in this app, so the literal is what distinguishes this patch's
 * work from the original code and makes a second run converge instead of nesting.
 */
internal fun Method.returnsBooleanLiteral(literal: Int): Boolean {
    val insns = implementation?.instructions?.toList() ?: return false
    if (insns.size != 2) return false
    if (insns[0].opcode != com.android.tools.smali.dexlib2.Opcode.CONST_4) return false
    if (insns[1].opcode != com.android.tools.smali.dexlib2.Opcode.RETURN) return false
    return (insns[0] as? NarrowLiteralInstruction)?.narrowLiteral == literal
}

// ---------------------------------------------------------------------------------------------
// P7 — the forced-update flag
// ---------------------------------------------------------------------------------------------

internal const val UPDATE_APP_DIALOG_CLASS = "Lcom/rblive/common/widget/UpdateAppDialog;"

/**
 * Matches `UpdateAppDialog.setForce(Z)V`, the only writer of the dialog's `isForce` field.
 *
 * Stock body is `iput-boolean p1, p0, isForce:Z` / `return-void`. `AppUpdate` passes it the
 * result of `minCode > installed versionCode`, and every forced-update behaviour reads the field.
 */
internal object SetForceFingerprint : Fingerprint(
    definingClass = UPDATE_APP_DIALOG_CLASS,
    name = "setForce",
    returnType = "V",
    parameters = listOf("Z"),
)
