/*
 * Copyright 2026 rushiforai
 * https://github.com/rushiforai/morphe-patches
 *
 * Ported from the Calm "Unlock Premium" patch in rushiforai/morphe-patches (GPLv3),
 * re-resolved for 7.8.
 */

package dev.hyzor.patches.calm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * `Subscription`: the entitlement model. `getValid()` is the root boolean in 7.6.1
     * through 7.8; in 7.8 most consumers call it through the obfuscated repository's `u()`
     * (the former `getCurrentSubscription()`), so forcing this getter covers them.
     */
    const val SUBSCRIPTION = "Lcom/calm/android/data/subscription/Subscription;"

    /**
     * The `UserRepository` successor in 7.8: R8 renamed the class (and its methods) to
     * short ids in `defpackage` again, but the body is unchanged — `u()` reads the cached
     * `Subscription` from Hawk under the `"subscription"` key and `B()` is the former
     * `isSubscribed()` one-line delegation `u().getValid()`. The `"UserRepository"` log tag
     * is still in the class, and `PackCellDependenciesBundle.getUserRepository()` now
     * returns this type. The similarly shaped `A()` is a free-trial-eligibility composite,
     * not a delegation; forcing `getValid()` already flips it.
     */
    const val USER_REPOSITORY = "Lt5g;"

    /**
     * The `ProgramRepository` successor in 7.8 (the `"ProgramRepository"` log tag is still
     * in the class, and `PackCellDependenciesBundle.getProgramRepository()` returns this
     * type). `I(Guide)` is the former `isGuideInFreeAccessLimit(Guide)`: true only for a
     * free, non-timer guide that has not overridden the limit while `B()` on its `Lt5g;`
     * field (`m`) is false. The former `isFreeAccessSessionLocked(String, Z)Single` still
     * has no successor method — the player view model calls `I(Guide)` first and only then
     * counts completed free sessions, so forcing `I()` covers both.
     */
    const val PROGRAM_REPOSITORY = "Lttb;"

    /** `Guide`, the parameter of the free-access gate. */
    const val GUIDE = "Lcom/calm/android/data/Guide;"

    /**
     * The pack factory successor in 7.8. `a(LayoutInflater, DisplayStyle, cw5, Function1)`
     * switches on the `DisplayStyle` ordinal map; case 10 (`BannerPromo`) inflates
     * `pack_cell_banner_promo` and constructs [BANNER_PROMO_VIEW_HOLDER]. Not hooked: the
     * packed switch jumps straight to the `new-instance`, so instructions inserted before it
     * are skipped (the same trap as 7.6.1's and 7.7.2's factory).
     */
    const val PACK_VIEW_HOLDER_FACTORY = "Lg44;"

    /**
     * The "Special Offer" card's holder in 7.8. `x(PackCell)` is the former
     * `BannerPromoViewHolder.onBindView(PackCell)`: it creates the `Lit0;` cell view model,
     * installs it through `Laka;->y(Ldka;)V`, binds the generated `Lija;` binding view, and
     * sets the click listener.
     */
    const val BANNER_PROMO_VIEW_HOLDER = "Ljt0;"

    /**
     * The base type every row holder extends in 7.8 (the former `PackCellViewHolder`). Its
     * `y(Ldka;)V` installs the current cell view model into `R0`, and its `Lpac;` ancestor
     * carries the item view in `d`.
     */
    const val PACK_CELL_VIEW_HOLDER = "Laka;"

    /** The cell view model base in 7.8 (the former `PackCellViewModel`); `a` is its cell. */
    const val PACK_CELL_VIEW_MODEL = "Ldka;"

    /** `PackItem.isUnlocked()Z`: the server-set content lock flag on a feed card. */
    const val PACK_ITEM = "Lcom/calm/android/data/packs/PackItem;"

    /** `ActionData.isLocked()Z`: the per-tap lock flag, set by `ActionData.Builder`. */
    const val ACTION_DATA = "Lcom/calm/android/data/packs/ActionData;"

    val CALM = Compatibility(
        name = "Calm",
        packageName = "com.calm.android",

        // The tested artifact is the 7.8 XAPK (com.calm.android.apk + arm64-v8a +
        // xxxhdpi splits from APKPure). The patched code lives in the base APK.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4A90D9,

        targets = listOf(
            // The APK declares minSdkVersion 29 and Morphe needs the target to say so.
            AppTarget(version = "7.8", versionCode = 4120490, minSdk = 29),
        ),
    )
}
