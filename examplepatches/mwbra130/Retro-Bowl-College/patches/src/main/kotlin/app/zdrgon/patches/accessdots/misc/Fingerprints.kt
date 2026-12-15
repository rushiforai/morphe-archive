package app.zdrgon.patches.accessdots.misc

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object EntitlementReaderFingerprint : Fingerprint(
    definingClass = "Lu6/l;",
    name = "n",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Context;", "Lxh/d;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object BillingCacheReaderFingerprint : Fingerprint(
    definingClass = "Lm6/d;",
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Context;", "Lxh/d;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object EntitlementFlowEvalFingerprint : Fingerprint(
    definingClass = "Ly6/l;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ly6/m;", "Lv6/a;", "Lxh/d;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object EntitlementFlowCheckFingerprint : Fingerprint(
    definingClass = "Ly6/l;",
    name = "f",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lxh/d;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object NativeAdLoadFingerprint : Fingerprint(
    definingClass = "Lqm/h;",
    name = "e",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ltc/e;",
        "Lframework/core/NativeAdScreen;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object DoNotLoadOrShowAdFingerprint : Fingerprint(
    definingClass = "Lframework/core/BaseAndroidApplication;",
    name = "getDoNotLoadOrShowAd",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object AppOpenLoadFingerprint : Fingerprint(
    definingClass = "Lframework/managers/AppOpenAdManager;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object AppOpenShowFingerprint : Fingerprint(
    definingClass = "Lframework/managers/AppOpenAdManager;",
    name = "showAd",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object AppOpenPreloadFingerprint : Fingerprint(
    definingClass = "Lframework/managers/AdPolicyManager;",
    name = "preloadAppOpenAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object RewardedPreloadFingerprint : Fingerprint(
    definingClass = "Lframework/managers/AdPolicyManager;",
    name = "loadRewardedAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

object RewardedLoadFingerprint : Fingerprint(
    definingClass = "Lframework/managers/RewardedAdManager;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)
