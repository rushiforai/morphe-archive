/*
 * Copyright 2026 rushiforai
 * https://github.com/rushiforai/morphe-patches
 *
 * Ported from the Calm "Unlock Premium" patch in rushiforai/morphe-patches (GPLv3),
 * re-resolved for 7.7.2.
 */

package dev.hyzor.patches.calm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * `Subscription`: the entitlement model. `getValid()` is the root boolean in both 7.6.1
     * and 7.7.2; in 7.7.2 most consumers call it through the obfuscated repository's `u()`
     * (the former `getCurrentSubscription()`), so forcing this getter covers them.
     */
    const val SUBSCRIPTION = "Lcom/calm/android/data/subscription/Subscription;"

    /**
     * The `UserRepository` successor in 7.7.2: R8 renamed the class (and its methods) to
     * short ids in `defpackage`, but the body is unchanged — `u()` reads the cached
     * `Subscription` from Hawk under the `"subscription"` key and `B()` is the former
     * `isSubscribed()` one-line delegation `u().getValid()`. The `"UserRepository"` log tag
     * is still in the class, and `PackCellDependenciesBundle.getUserRepository()` now
     * returns this type. 7.6.1's second helper, `getHasValidSubscription()`, has no
     * successor: the similarly shaped `A()` is a free-trial-eligibility composite.
     */
    const val USER_REPOSITORY = "Lz3f;"

    /**
     * The `ProgramRepository` successor in 7.7.2 (the `"ProgramRepository"` log tag is
     * still in the class). `I(Guide)` is the former `isGuideInFreeAccessLimit(Guide)`:
     * true only for a free, non-timer guide that has not overridden the limit while
     * `B()` on its `Lz3f;` field is false. The former
     * `isFreeAccessSessionLocked(String, Z)Single` no longer exists as one method — the
     * session count now lives in the player view model (`Lcpc;`), which asks `I(Guide)`
     * first, so forcing `I()` covers both.
     */
    const val PROGRAM_REPOSITORY = "Lsza;"

    /** `Guide`, the parameter of the free-access gate. */
    const val GUIDE = "Lcom/calm/android/data/Guide;"

    /**
     * The pack factory successor in 7.7.2. `a(LayoutInflater, DisplayStyle, Function3,
     * Function1)` switches on the `DisplayStyle` ordinal map; case 10 (`BannerPromo`)
     * inflates `pack_cell_banner_promo` and constructs [BANNER_PROMO_VIEW_HOLDER]. Not
     * hooked: the packed switch jumps straight to the `new-instance`, so instructions
     * inserted before it are skipped (the same trap as 7.6.1's factory).
     */
    const val PACK_VIEW_HOLDER_FACTORY = "Lmt3;"

    /**
     * The "Special Offer" card's holder in 7.7.2. `w(PackCell)` is the former
     * `BannerPromoViewHolder.onBindView(PackCell)`: it creates the `Lyp0;` cell view
     * model, stores it through `Lit9;->x(Lkt9;)V`, binds, and sets the click listener.
     */
    const val BANNER_PROMO_VIEW_HOLDER = "Lzp0;"

    /**
     * The base type every row holder extends in 7.7.2 (the former `PackCellViewHolder`).
     * Its `x(Lkt9;)V` installs the current cell view model into `L0`, and the holder
     * chain bottoms out at `Lhfb;`, whose `d` field is the item view.
     */
    const val PACK_CELL_VIEW_HOLDER = "Lit9;"

    /** The cell view model base in 7.7.2 (the former `PackCellViewModel`); `a` is its cell. */
    const val PACK_CELL_VIEW_MODEL = "Lkt9;"

    /** `PackItem.isUnlocked()Z`: the server-set content lock flag on a feed card. */
    const val PACK_ITEM = "Lcom/calm/android/data/packs/PackItem;"

    /** `ActionData.isLocked()Z`: the per-tap lock flag, set by `ActionData.Builder`. */
    const val ACTION_DATA = "Lcom/calm/android/data/packs/ActionData;"

    val CALM = Compatibility(
        name = "Calm",
        packageName = "com.calm.android",

        // The tested artifact is the 7.7.2 APKM (base.apk + arm64-v8a + xxhdpi/xxxhdpi splits).
        // The patched code lives in the base APK.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4A90D9,

        targets = listOf(
            // The APK declares minSdkVersion 29 and Morphe needs the target to say so.
            AppTarget(version = "7.7.2", versionCode = 4120489, minSdk = 29),
        ),
    )
}
