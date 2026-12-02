/*
 * Copyright 2026 rushiforai
 * https://github.com/rushiforai/morphe-patches
 *
 * Ported from the Calm "Unlock Premium" patch in rushiforai/morphe-patches (GPLv3),
 * re-resolved for 7.6.1.
 */

package dev.hyzor.patches.calm.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.calm.shared.Constants.CALM

/**
 * Calm stores the subscription state in one `Subscription` object (`valid` field) and every
 * premium surface either reads `Subscription.getValid()` directly or goes through one of two
 * one-line `UserRepository` helpers.
 *
 * ### What this patch changes
 *
 * 1. `Subscription.getValid()` → `true`. This is the root decision: the player, home tabs,
 *    upsell screens, billing refresh and account-deletion flow all read it. 6.102 needed a
 *    second hook on `SubscriptionRefreshResponse.getValid()`; 7.6.1 deleted that DTO and
 *    `UserRepository.refreshSubscription()` now parses the refreshed `getMe` user straight back
 *    into `Subscription`, so this one getter covers the refresh too.
 * 2. `UserRepository.isSubscribed()` and `getHasValidSubscription()` → `true`. Both are simple
 *    `getCurrentSubscription().getValid()` delegations; hooking them as well covers call sites
 *    that were inlined by R8.
 * 3. `ProgramRepository.isGuideInFreeAccessLimit(Guide)` → `false`, and
 *    `ProgramRepository.isFreeAccessSessionLocked(String, boolean)` → `Single.just(false)`.
 *    Together they stop the free-session counter from routing premium sessions to the upsell;
 *    the second one must emit a value rather than return early because its caller passes the
 *    lock flag as an argument.
 * 4. `BannerPromoViewHolder.onBindView()` hides the card when its `PackItem` carries an
 *    `upsell_location`, which is what the server-sent "Special Offer" cards on Home, Sleep and
 *    Discover use. The subscriber-only "Set a Bedtime Reminder" is also a `BannerPromo` but has
 *    no upsell location, so it is left visible.
 * 5. `PackItem.isUnlocked()` → `true` and `ActionData.isLocked()` → `false`. The feed card lock
 *    flag comes from the server, and the builder copies it into `ActionData`; forcing both keeps
 *    locked cards and locked taps from redirecting to the upsell screen.
 *
 * Client-side only: nothing server-side changes. The Daily Move video is one example — its
 * `content.calm.com` m3u8 request still returns HTTP 401 — and the stock app must be
 * uninstalled first because Morphe re-signs the APK.
 */
@Suppress("unused")
val calmPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Calm Premium: removes subscription gates, upsell banners, " +
        "video session locks and content locks. Server-side entitlements and CDN checks are " +
        "unchanged, so some media (for example Daily Move) can still return HTTP 401.",
    default = true,
) {
    compatibleWith(CALM)

    execute {
        val returnTrue = "const/4 v0, 0x1\nreturn v0"
        val returnFalse = "const/4 v0, 0x0\nreturn v0"

        // 1. Subscription validity — the root entitlement flag.
        SubscriptionGetValidFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnTrue)
        }

        // 2. The two repository helpers that delegate to it.
        UserRepositoryIsSubscribedFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnTrue)
        }
        UserRepositoryGetHasValidSubscriptionFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnTrue)
        }

        // 3a. Free-access limit: never report a guide as limited.
        IsGuideInFreeAccessLimitFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnFalse)
        }

        // 3b. Session lock: the method returns Single<Boolean>, so emit Single.just(false).
        IsFreeAccessSessionLockedFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                    move-result-object v0
                    invoke-static {v0}, Lio/reactivex/Single;->just(Ljava/lang/Object;)Lio/reactivex/Single;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }

        // 4. Hide only server-sent upsell BannerPromo cards after they are bound. Their PackItem
        //    URL is `calm://upsell?context=special_offer`; the subscriber-only bedtime reminder
        //    is also a BannerPromo but uses a Deeplink.BedtimeReminder URL, so it stays visible.
        //    Returning before the original bind would leave the holder's cell null (the adapter
        //    reads it in onViewAttachedToWindow), so the check is inserted before the final
        //    return-void. v0/v1 are scratch locals (`.registers 4` / `.ins 2`).
        val onBind = BannerPromoOnBindViewFingerprint.method
        val insertIdx = onBind.implementation!!.instructions.count() - 1
        onBind.addInstructionsWithLabels(
            insertIdx,
            """
                invoke-virtual {p0}, Lcom/calm/android/packs/utils/PackCellViewHolder;->getPackCell()Lcom/calm/android/data/packs/PackCell;
                move-result-object v0
                if-eqz v0, :not_upsell
                invoke-virtual {v0}, Lcom/calm/android/data/packs/PackCell;->getPackItem()Lcom/calm/android/data/packs/PackItem;
                move-result-object v0
                invoke-virtual {v0}, Lcom/calm/android/data/packs/PackItem;->getUrl()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :not_upsell
                const-string v1, "calm://upsell"
                invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :not_upsell
                iget-object v0, p0, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                move-result-object v1
                if-nez v1, :have_layout_params
                new-instance v1, Landroid/view/ViewGroup${'$'}LayoutParams;
                const/4 v0, 0x0
                invoke-direct {v1, v0, v0}, Landroid/view/ViewGroup${'$'}LayoutParams;-><init>(II)V
                iget-object v0, p0, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
                invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                goto :after_layout_params
                :have_layout_params
                const/4 v0, 0x0
                iput v0, v1, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                iget-object v0, p0, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
                invoke-virtual {v0}, Landroid/view/View;->requestLayout()V
                :after_layout_params
                :not_upsell
                nop
            """.trimIndent(),
        )

        // 5. Content lock flags.
        PackItemIsUnlockedFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnTrue)
        }
        ActionDataIsLockedFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnFalse)
        }
    }
}
