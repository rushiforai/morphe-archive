/*
 * Copyright 2026 rushiforai
 * https://github.com/rushiforai/morphe-patches
 *
 * Ported from the Calm "Unlock Premium" patch in rushiforai/morphe-patches (GPLv3),
 * re-resolved for 7.6.1.
 */

package dev.hyzor.patches.calm.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import dev.hyzor.patches.calm.shared.Constants.ACTION_DATA
import dev.hyzor.patches.calm.shared.Constants.BANNER_PROMO_VIEW_HOLDER
import dev.hyzor.patches.calm.shared.Constants.PACK_ITEM
import dev.hyzor.patches.calm.shared.Constants.PROGRAM_REPOSITORY
import dev.hyzor.patches.calm.shared.Constants.SUBSCRIPTION
import dev.hyzor.patches.calm.shared.Constants.USER_REPOSITORY

// ── Subscription validity ─────────────────────────────────────────────────────

object SubscriptionGetValidFingerprint : Fingerprint(
    definingClass = SUBSCRIPTION,
    name = "getValid",
    returnType = "Z",
    parameters = emptyList(),
)

// ── User subscription checks ──────────────────────────────────────────────────

object UserRepositoryIsSubscribedFingerprint : Fingerprint(
    definingClass = USER_REPOSITORY,
    name = "isSubscribed",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = USER_REPOSITORY, name = "getCurrentSubscription"),
        methodCall(definingClass = SUBSCRIPTION, name = "getValid"),
    ),
)

object UserRepositoryGetHasValidSubscriptionFingerprint : Fingerprint(
    definingClass = USER_REPOSITORY,
    name = "getHasValidSubscription",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = USER_REPOSITORY, name = "getCurrentSubscription"),
        methodCall(definingClass = SUBSCRIPTION, name = "getValid"),
    ),
)

// ── Free access gates ─────────────────────────────────────────────────────────

// Fixes the "Unlock everything" in-player banner via SessionPlayerViewModel.shouldShowBanner().
object IsGuideInFreeAccessLimitFingerprint : Fingerprint(
    definingClass = PROGRAM_REPOSITORY,
    name = "isGuideInFreeAccessLimit",
    returnType = "Z",
    parameters = listOf("Lcom/calm/android/data/Guide;"),
)

// Fixes videos not playing. Returns Single<Boolean> and must emit Single.just(false):
// returning early would still leave the caller's `isLocked` argument in play.
object IsFreeAccessSessionLockedFingerprint : Fingerprint(
    definingClass = PROGRAM_REPOSITORY,
    name = "isFreeAccessSessionLocked",
    returnType = "Lio/reactivex/Single;",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

// ── Upsell banner cards ───────────────────────────────────────────────────────

// The home/sleep/discover "Special Offer" card is a BannerPromo cell whose PackItem carries an
// `upsell_location`. Hiding every BannerPromo at the factory would also remove the
// subscriber-only "Set a Bedtime Reminder" (a BannerPromo whose PackItem type is Url), so the
// hide happens at bind time and only for a cell with an upsell location.
object BannerPromoOnBindViewFingerprint : Fingerprint(
    definingClass = BANNER_PROMO_VIEW_HOLDER,
    name = "onBindView",
    returnType = "V",
    parameters = listOf("Lcom/calm/android/data/packs/PackCell;"),
)

// ── Content lock flags ────────────────────────────────────────────────────────

// Simple field getter. `PackItem.isLocked()` does not exist; the unlocked flag is the field.
object PackItemIsUnlockedFingerprint : Fingerprint(
    definingClass = PACK_ITEM,
    name = "isUnlocked",
    returnType = "Z",
    parameters = emptyList(),
)

// Simple field getter set via ActionData.Builder.setIsLocked().
object ActionDataIsLockedFingerprint : Fingerprint(
    definingClass = ACTION_DATA,
    name = "isLocked",
    returnType = "Z",
    parameters = emptyList(),
)
