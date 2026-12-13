package app.ayufa.patches.simeji.billing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import app.ayufa.patches.simeji.shared.Constants.COMPATIBILITY_SIMEJI
import app.ayufa.patches.simeji.shared.returnFalseIfSpoofVipWithContext
import app.ayufa.patches.simeji.shared.returnStringIfSpoofVipWithContext
import app.ayufa.patches.simeji.shared.returnTrueIfEnabled
import app.ayufa.patches.simeji.shared.returnTrueIfSpoofVipWithContext

/**
 * The central paid-state query. Every VIP check in the app derives
 * from the Baidu Passport account data (or the Play subscription
 * state) through this method. Verified against Simeji 22.5.
 */
internal object UserInfoHelperGetPayStatusFingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/cloudservices/UserInfoHelper;",
    name = "getPayStatus",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * VIP tier 1 check, derived from the pay status. Verified against
 * Simeji 22.5.
 */
internal object UserInfoHelperIsVipLv1Fingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/cloudservices/UserInfoHelper;",
    name = "isVipLv1",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * VIP tier 2 check, derived from the pay status and the subscribed
 * level string. Verified against Simeji 22.5 / 23.8.
 */
internal object UserInfoHelperIsVipLv2Fingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/cloudservices/UserInfoHelper;",
    name = "isVipLv2",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * Direct VIP status query (bypasses getPayStatus and queries SubscriptionPurchaseManager
 * and UserInfo directly). Verified against Simeji 23.8 (regs=4, ins=1, p0=v3).
 */
internal object UserInfoHelperGetVipStatusFingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/cloudservices/UserInfoHelper;",
    name = "getVipStatus",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * VIP level string ("lv2" / "lv1" / "no_vip"). Reads UserInfo directly even when
 * isPayed() is true, returning "no_vip" for non-VIP accounts unless patched.
 * Verified against Simeji 23.8 (regs=3, ins=1, p0=v2).
 */
internal object UserInfoHelperGetUserVipLevelFingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/cloudservices/UserInfoHelper;",
    name = "getUserVipLevel",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * SubscriptionPurchaseManager VIP flag (checked directly by getVipStatus and
 * SubscriptionBaseActivity). Verified against Simeji 23.8 (regs=10, ins=0).
 */
internal object SubscriptionPurchaseManagerIsVipFingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/billing/subscription/SubscriptionPurchaseManager;",
    name = "isSubscriptionVipUser",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/** Pro tier check introduced in newer Simeji builds (23.8: regs=2, ins=1, p0=v1). */
internal object UserInfoHelperIsProFingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/cloudservices/UserInfoHelper;",
    name = "isPro",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/** Paid Pro tier check introduced in newer Simeji builds (23.8: regs=3, ins=1, p0=v2). */
internal object UserInfoHelperIsPaidProFingerprint : Fingerprint(
    definingClass = "Ljp/baidu/simeji/cloudservices/UserInfoHelper;",
    name = "isPaidPro",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

@Suppress("unused")
val spoofVipPatch = bytecodePatch(
    name = "VIPを偽装",
    description = "端末内のVIP判定を有効化します。ツールバーのカスタマイズや" +
        "自作きせかえのVIPパーツなど、端末内で完結する機能が使えるように" +
        "なります。クラウドきせかえ・クラウド定型文・AIチャットなど、" +
        "サーバー側で判定される特典は使えません。有効・無効はアプリ内設定" +
        "（Ayufaパッチ設定）で切り替えます（初期値はオフです）。",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMEJI)

    extendWith("extensions/simeji.mpe")

    execute {
        // While the spoof toggle is on: pay/VIP status reports PAYED (0),
        // VIP tiers and Pro flags report true, and VIP level reports "lv2".
        // Context-aware gates pass p0 directly into SimejiSettings so early
        // or cross-process calls on Android 8 never miss the settings file.
        UserInfoHelperGetPayStatusFingerprint.method
            .returnFalseIfSpoofVipWithContext("ayufa_spoof_pay_status")
        UserInfoHelperIsVipLv1Fingerprint.method
            .returnTrueIfSpoofVipWithContext("ayufa_spoof_vip_lv1")
        UserInfoHelperIsVipLv2Fingerprint.method
            .returnTrueIfSpoofVipWithContext("ayufa_spoof_vip_lv2")
        UserInfoHelperGetVipStatusFingerprint.methodOrNull
            ?.returnFalseIfSpoofVipWithContext("ayufa_spoof_vip_status")
        UserInfoHelperGetUserVipLevelFingerprint.methodOrNull
            ?.returnStringIfSpoofVipWithContext("lv2", "ayufa_spoof_vip_level")
        SubscriptionPurchaseManagerIsVipFingerprint.methodOrNull
            ?.returnTrueIfEnabled("spoofVip", "ayufa_spoof_sub_vip")
        UserInfoHelperIsProFingerprint.methodOrNull
            ?.returnTrueIfSpoofVipWithContext("ayufa_spoof_pro")
        UserInfoHelperIsPaidProFingerprint.methodOrNull
            ?.returnTrueIfSpoofVipWithContext("ayufa_spoof_paid_pro")
    }
}
