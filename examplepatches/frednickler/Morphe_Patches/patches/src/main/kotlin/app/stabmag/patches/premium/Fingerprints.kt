package app.stabmag.patches.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private const val PURCHASE_HELPER = "Lcore2/maz/com/core2/features/purchases/PurchaseHelper;"
private const val BASE_CLASS = "Lcore2/maz/com/core2/ui/activities/BaseClass;"
private const val GENERIC_UTILS = "Lcore2/maz/com/core2/utills/GenericUtilsKt;"
private const val MENU = "Lcore2/maz/com/core2/data/model/Menu;"
private const val BASE_ITEM_MODEL = "Lcore2/maz/com/core2/data/api/responsemodel/BaseItemResponseModel;"

/** Matches `PurchaseHelper.checkSubscriber()Z`. */
internal object CheckSubscriberFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == PURCHASE_HELPER && method.name == "checkSubscriber"
    },
)

/** Matches `PurchaseHelper.checkOnlyDigitalSubscriber()Z`. */
internal object CheckOnlyDigitalSubscriberFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == PURCHASE_HELPER && method.name == "checkOnlyDigitalSubscriber"
    },
)

/** Matches `PurchaseHelper.isAnySubcriptionPurchasedByUser()Z`. */
internal object IsAnySubscriptionPurchasedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == PURCHASE_HELPER && method.name == "isAnySubcriptionPurchasedByUser"
    },
)

/** Matches `PurchaseHelper.isLocked(Menu)Z`. */
internal object PurchaseHelperIsLocked1Fingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(MENU),
    custom = { method, classDef ->
        classDef.type == PURCHASE_HELPER && method.name == "isLocked"
    },
)

/** Matches `PurchaseHelper.isLocked(Menu, boolean)Z`. */
internal object PurchaseHelperIsLocked2Fingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(MENU, "Z"),
    custom = { method, classDef ->
        classDef.type == PURCHASE_HELPER && method.name == "isLocked"
    },
)

/** Matches `PurchaseHelper.isLockedCheckedForDisplayCta(Menu, boolean)Z`. */
internal object PurchaseHelperIsLockedCtaFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(MENU, "Z"),
    custom = { method, classDef ->
        classDef.type == PURCHASE_HELPER && method.name == "isLockedCheckedForDisplayCta"
    },
)

/** Matches `BaseClass.isLocked(Menu)Z`. */
internal object BaseClassIsLockedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(MENU),
    custom = { method, classDef ->
        classDef.type == BASE_CLASS && method.name == "isLocked"
    },
)

/** Matches `BaseClass.isRegistrationLocked(Menu)Z`. */
internal object BaseClassIsRegLockedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(MENU),
    custom = { method, classDef ->
        classDef.type == BASE_CLASS && method.name == "isRegistrationLocked"
    },
)

/** Matches `BaseClass.isViewedCountEqualToFreeViews()Z`. */
internal object BaseClassFreeViewsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == BASE_CLASS && method.name == "isViewedCountEqualToFreeViews"
    },
)

/** Matches `GenericUtilsKt.isSubscriptionOnFromEntitlements(...)Z`. */
internal object IsSubscriptionOnFromEntitlementsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    custom = { method, classDef ->
        classDef.type == GENERIC_UTILS && method.name == "isSubscriptionOnFromEntitlements"
    },
)

/** Matches `GenericUtilsKt.isItemFreeToWatch(Menu)Z`. */
internal object IsItemFreeToWatchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(MENU),
    custom = { method, classDef ->
        classDef.type == GENERIC_UTILS && method.name == "isItemFreeToWatch"
    },
)

/** Matches `GenericUtilsKt.isTVODLocked(Menu)Z`. */
internal object IsTvodLockedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(MENU),
    custom = { method, classDef ->
        classDef.type == GENERIC_UTILS && method.name == "isTVODLocked"
    },
)

/** Matches `Menu.isShowAd()Z`. */
internal object MenuIsShowAdFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == MENU && method.name == "isShowAd"
    },
)

/** Matches `Menu.isShowVideoAd()Z`. */
internal object MenuIsShowVideoAdFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == MENU && method.name == "isShowVideoAd"
    },
)

/** Matches `BaseItemResponseModel.isShowAd()Z`. */
internal object BaseItemIsShowAdFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == BASE_ITEM_MODEL && method.name == "isShowAd"
    },
)

/** Matches `BaseItemResponseModel.isShowVideoAd()Z`. */
internal object BaseItemIsShowVideoAdFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.type == BASE_ITEM_MODEL && method.name == "isShowVideoAd"
    },
)
