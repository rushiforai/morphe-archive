/*
 * Copyright 2026 rushiforai
 * https://github.com/rushiforai/morphe-patches
 *
 * Ported from the Calm "Unlock Premium" patch in rushiforai/morphe-patches (GPLv3),
 * re-resolved for 7.8.
 */

package dev.hyzor.patches.calm.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import dev.hyzor.patches.calm.shared.Constants.ACTION_DATA
import dev.hyzor.patches.calm.shared.Constants.BANNER_PROMO_VIEW_HOLDER
import dev.hyzor.patches.calm.shared.Constants.GUIDE
import dev.hyzor.patches.calm.shared.Constants.PACK_CELL_VIEW_HOLDER
import dev.hyzor.patches.calm.shared.Constants.PACK_CELL_VIEW_MODEL
import dev.hyzor.patches.calm.shared.Constants.PACK_ITEM
import dev.hyzor.patches.calm.shared.Constants.PROGRAM_REPOSITORY
import dev.hyzor.patches.calm.shared.Constants.SUBSCRIPTION
import dev.hyzor.patches.calm.shared.Constants.USER_REPOSITORY

// ── Subscription validity ─────────────────────────────────────────────────────

// Unchanged in 7.8: still the single root flag, now mostly read through
// Lt5g;->u()Lcom/calm/android/data/subscription/Subscription; by obfuscated consumers.
object SubscriptionGetValidFingerprint : Fingerprint(
    definingClass = SUBSCRIPTION,
    name = "getValid",
    returnType = "Z",
    parameters = emptyList(),
)

// ── User subscription check ───────────────────────────────────────────────────

// 7.8 renamed UserRepository.isSubscribed() to Lt5g;->B()Z (7.7.2's name was Lz3f;).
// The name alone is an R8 id, so the body anchors it: it calls u() (the cached-
// subscription getter) and then Subscription.getValid(). The 7.6.1 second helper
// (getHasValidSubscription) stayed deleted; Lt5g;->A()Z is still a trial-eligibility
// composite over the same calls, not a delegation, and forcing getValid() already
// flips its result.
object UserRepositoryIsSubscribedFingerprint : Fingerprint(
    definingClass = USER_REPOSITORY,
    name = "B",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = USER_REPOSITORY,
            name = "u",
            returnType = SUBSCRIPTION,
        ),
        methodCall(definingClass = SUBSCRIPTION, name = "getValid"),
    ),
)

// ── Free access gate ──────────────────────────────────────────────────────────

// 7.8 renamed ProgramRepository.isGuideInFreeAccessLimit(Guide) to Lttb;->I(Guide)Z.
// Anchored on its body: Guide.getProgram(), isFreeAccessLimitOverridden(), the
// timer/free checks, and B() on its Lt5g; field m. The former
// isFreeAccessSessionLocked(String, Z)Single still has no successor method: the
// player view model calls this gate first and only then counts completed free
// sessions, so returning false here stops both the in-player banner and the lock.
object IsGuideInFreeAccessLimitFingerprint : Fingerprint(
    definingClass = PROGRAM_REPOSITORY,
    name = "I",
    returnType = "Z",
    parameters = listOf(GUIDE),
    filters = listOf(
        methodCall(
            definingClass = GUIDE,
            name = "getProgram",
            returnType = "Lcom/calm/android/data/Program;",
        ),
        methodCall(definingClass = GUIDE, name = "isFreeAccessLimitOverridden"),
        methodCall(definingClass = USER_REPOSITORY, name = "B"),
    ),
)

// ── Upsell banner cards ───────────────────────────────────────────────────────

// The home/sleep/discover "Special Offer" card is a BannerPromo cell whose PackItem URL
// starts with calm://upsell. Hiding every BannerPromo would also remove the
// subscriber-only "Set a Bedtime Reminder", so the hide happens at bind time in the
// 7.8 holder successor (Ljt0;->x(PackCell)V, the former onBindView) and only for a
// cell with that URL. The y(Ldka;)V call installs the cell view model the check reads.
object BannerPromoOnBindViewFingerprint : Fingerprint(
    definingClass = BANNER_PROMO_VIEW_HOLDER,
    name = "x",
    returnType = "V",
    parameters = listOf("Lcom/calm/android/data/packs/PackCell;"),
    filters = listOf(
        methodCall(
            definingClass = PACK_CELL_VIEW_HOLDER,
            name = "y",
            returnType = "V",
            parameters = listOf(PACK_CELL_VIEW_MODEL),
        ),
    ),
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
