package app.stabmag.patches.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.returnEarly
import app.shared.extractNativeLibsPatch
import app.stabmag.patches.shared.Constants.COMPATIBILITY_STABMAG

/**
 * **Stab Premium / StabMag — Premium Unlock & Ad-Free (`com.maz.combo3891` v5.2)**
 *
 * StabMag uses the MAZ Systems (`core2.maz.com.core2`) Android framework, which performs
 * client-side subscription, lock-screen, free-view-limit, and ad-visibility checks through
 * `PurchaseHelper`, `BaseClass`, `GenericUtilsKt`, `Menu`, and `BaseItemResponseModel`.
 *
 * This patch:
 * 1. Marks the user as an active digital subscriber (`PurchaseHelper.checkSubscriber`,
 *    `checkOnlyDigitalSubscriber`, `isAnySubcriptionPurchasedByUser`,
 *    `GenericUtilsKt.isSubscriptionOnFromEntitlements`, `isItemFreeToWatch`).
 * 2. Unlocks all paywalled articles, videos, and registration gates (`PurchaseHelper.isLocked`,
 *    `isLockedCheckedForDisplayCta`, `BaseClass.isLocked`, `isRegistrationLocked`,
 *    `isViewedCountEqualToFreeViews`, `GenericUtilsKt.isTVODLocked`).
 * 3. Disables banner & pre-roll video ads (`Menu.isShowAd`, `Menu.isShowVideoAd`,
 *    `BaseItemResponseModel.isShowAd`, `BaseItemResponseModel.isShowVideoAd`).
 * 4. Sets `android:extractNativeLibs="true"` via [extractNativeLibsPatch] for 16 KB device compatibility.
 */
@Suppress("unused")
val stabMagPremiumPatch = bytecodePatch(
    name = "Unlock Premium & Remove Ads",
    description = "Unlocks Stab Premium articles and videos, removes free-view limits, and disables banner/video ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STABMAG)

    dependsOn(extractNativeLibsPatch)

    execute {
        val trueFingerprints = listOf(
            CheckSubscriberFingerprint,
            CheckOnlyDigitalSubscriberFingerprint,
            IsAnySubscriptionPurchasedFingerprint,
            IsSubscriptionOnFromEntitlementsFingerprint,
            IsItemFreeToWatchFingerprint,
        )

        val falseFingerprints = listOf(
            PurchaseHelperIsLocked1Fingerprint,
            PurchaseHelperIsLocked2Fingerprint,
            PurchaseHelperIsLockedCtaFingerprint,
            BaseClassIsLockedFingerprint,
            BaseClassIsRegLockedFingerprint,
            BaseClassFreeViewsFingerprint,
            IsTvodLockedFingerprint,
            MenuIsShowAdFingerprint,
            MenuIsShowVideoAdFingerprint,
            BaseItemIsShowAdFingerprint,
            BaseItemIsShowVideoAdFingerprint,
        )

        for (fp in trueFingerprints) {
            fp.method.returnEarly(true)
            println("[StabMag] Patched ${fp.method.definingClass}#${fp.method.name} -> return true")
        }

        for (fp in falseFingerprints) {
            fp.method.returnEarly(false)
            println("[StabMag] Patched ${fp.method.definingClass}#${fp.method.name} -> return false")
        }
    }
}
