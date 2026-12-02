/*
 * Copyright 2026 rushiforai
 * https://github.com/rushiforai/morphe-patches
 *
 * Ported from the Calm "Unlock Premium" patch in rushiforai/morphe-patches (GPLv3),
 * re-resolved for 7.6.1.
 */

package dev.hyzor.patches.calm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * `Subscription`: the entitlement model. `getValid()` is the single boolean every premium
     * consumer reads, either directly (player, upsell, home tabs) or through one of the two
     * `UserRepository` helpers. 6.102 also had a `SubscriptionRefreshResponse` DTO; 7.6.1
     * removed it and `UserRepository.refreshSubscription()` parses the refreshed `getMe` user
     * back into this class, so patching this getter covers the refresh path too.
     */
    const val SUBSCRIPTION = "Lcom/calm/android/data/subscription/Subscription;"

    /**
     * `UserRepository`: the cached subscription owner. The package moved from
     * `com.calm.android.core.data.repositories` in 6.x to `com.calm.android.data.repository`
     * in 7.x. Both helpers are one-line delegations to `Subscription.getValid()`.
     */
    const val USER_REPOSITORY = "Lcom/calm/android/data/repository/UserRepository;"

    /**
     * `ProgramRepository`: owns the free-access session limit. It also moved from
     * `core.data.repositories` to `data.repository` in 7.x.
     */
    const val PROGRAM_REPOSITORY = "Lcom/calm/android/data/repository/ProgramRepository;"

    /**
     * `PackViewHolderFactory`: the base cell factory. 7.6.1 added a `PackCellDependenciesBundle`
     * constructor parameter and a second `DisplayStyle`, but the `BannerPromo` case still
     * constructs [BANNER_PROMO_VIEW_HOLDER] inline.
     */
    const val PACK_VIEW_HOLDER_FACTORY = "Lcom/calm/android/packs/PackViewHolderFactory;"

    /** The 0-height row the factory already returns for the `Blank` display style. */
    const val BLANK_CELL_VIEW_HOLDER = "Lcom/calm/android/packs/viewholders/BlankCellViewHolder;"

    /** The "Unlock everything with Calm Premium" card's holder. */
    const val BANNER_PROMO_VIEW_HOLDER = "Lcom/calm/android/packs/viewholders/BannerPromoViewHolder;"

    /** 7.6.1 moved the generated binding classes under `packs.impl.databinding`. */
    const val PACK_CELL_BLANK_BINDING = "Lcom/calm/android/packs/impl/databinding/PackCellBlankBinding;"

    /** The base type every row holder extends; the injected code returns one. */
    const val PACK_CELL_VIEW_HOLDER = "Lcom/calm/android/packs/utils/PackCellViewHolder;"

    /** `PackCell.DisplayStyle`, including `Blank`, used by the banner-skip injection. */
    const val PACK_CELL_DISPLAY_STYLE = "Lcom/calm/android/data/packs/PackCell\$DisplayStyle;"

    /** `PackCellDependenciesBundle.getUserRepository()` supplies the subscription state. */
    const val PACK_CELL_DEPENDENCIES_BUNDLE = "Lcom/calm/android/data/packs/PackCellDependenciesBundle;"

    /** `PackItem.isUnlocked()Z`: the server-set content lock flag on a feed card. */
    const val PACK_ITEM = "Lcom/calm/android/data/packs/PackItem;"

    /** `ActionData.isLocked()Z`: the per-tap lock flag, set by `ActionData.Builder`. */
    const val ACTION_DATA = "Lcom/calm/android/data/packs/ActionData;"

    val CALM = Compatibility(
        name = "Calm",
        packageName = "com.calm.android",

        // The tested artifact is the 7.6.1 APKM (base.apk + arm64-v8a + xxhdpi/xxxhdpi splits).
        // The patched code lives in the base APK.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4A90D9,

        targets = listOf(
            // The APK declares minSdkVersion 29 and Morphe needs the target to say so.
            AppTarget(version = "7.6.1", versionCode = 4120485, minSdk = 29),
        ),
    )
}
