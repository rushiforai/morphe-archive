package app.zdrgon.patches.nonogram.misc

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object SetRemoveAdsPurchasedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/ads/unity/AdsPlugin;",
    name = "SetRemoveAdsPurchased",
)

object ShowInterstitialFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/ads/unity/AdsPlugin;",
    name = "ShowInterstitial",
)

object ShowBannerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/ads/unity/AdsPlugin;",
    name = "ShowBanner",
)

object ShowBannerOffsetFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "I"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/ads/unity/AdsPlugin;",
    name = "ShowBanner",
)

object RateDialogShowFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/rate/unity/RateDialogPlugin;",
    name = "RateDialogShow",
)

object RateDialogShowParamsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/rate/unity/RateDialogPlugin;",
    name = "RateDialogShow",
)

object ShowRateUsDialogFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    definingClass = "Lcom/easybrain/unity/RateUsHelper;",
    name = "ShowRateUsDialog",
)

object CrossPromoShowFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/crosspromo/unity/CrossPromoPlugin;",
    name = "CrossPromoShow",
)

object CrossPromoShowRewardedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    definingClass = "Lcom/easybrain/crosspromo/unity/CrossPromoPlugin;",
    name = "CrossPromoShowRewarded",
)
