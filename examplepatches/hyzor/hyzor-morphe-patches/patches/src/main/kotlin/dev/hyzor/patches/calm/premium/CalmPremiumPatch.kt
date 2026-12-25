/*
 * Copyright 2026 rushiforai
 * https://github.com/rushiforai/morphe-patches
 *
 * Ported from the Calm "Unlock Premium" patch in rushiforai/morphe-patches (GPLv3),
 * re-resolved for 7.8.
 */

package dev.hyzor.patches.calm.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.calm.shared.Constants.CALM
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch

/**
 * Calm stores the subscription state in one `Subscription` object (`valid` field) and every
 * premium surface either reads `Subscription.getValid()` directly or goes through the
 * repository helper. 7.8 kept that shape but R8 renamed the classes again: the user
 * repository is now `Lt5g;` (`u()` is the cached-subscription getter, `B()` the former
 * `isSubscribed()` delegation) and the program repository is `Lttb;` (`I(Guide)` is the
 * former `isGuideInFreeAccessLimit(Guide)`).
 *
 * ### What this patch changes
 *
 * 1. `Subscription.getValid()` → `true`. This is the root decision: the player, home tabs,
 *    upsell screens, billing refresh and account-deletion flow all read it, in 7.8 mostly
 *    through `Lt5g;->u()`. The second repository helper `getHasValidSubscription()` from
 *    7.6.1 stayed deleted — the similarly shaped `Lt5g;->A()` is a free-trial-eligibility
 *    composite, and forcing this getter already flips it.
 * 2. `Lt5g;->B()` → `true`. The former `UserRepository.isSubscribed()` delegation
 *    `u().getValid()`; pack cells, the player banner and the free-access gate all read it.
 * 3. `Lttb;->I(Guide)` → `false`. The former `isGuideInFreeAccessLimit(Guide)`. The 7.6.1
 *    `isFreeAccessSessionLocked(String, boolean)` hook has no successor method: the player
 *    view model now calls this gate first and only then counts completed free sessions, so
 *    forcing it stops both the in-player banner and the session lock.
 * 4. `Ljt0;->x(PackCell)` hides the card when its `PackItem` URL starts with
 *    `calm://upsell`, which is what the server-sent "Special Offer" cards on Home, Sleep and
 *    Discover use. The subscriber-only "Set a Bedtime Reminder" is also a BannerPromo but
 *    uses a Deeplink.BedtimeReminder URL, so it is left visible.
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
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        val returnTrue = "const/4 v0, 0x1\nreturn v0"
        val returnFalse = "const/4 v0, 0x0\nreturn v0"

        // 1. Subscription validity — the root entitlement flag.
        SubscriptionGetValidFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnTrue)
        }

        // 2. The repository helper delegating to it (Lt5g;->B()Z in 7.8).
        UserRepositoryIsSubscribedFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnTrue)
        }

        // 3. Free-access limit: never report a guide as limited. The player view model
        //    only counts free sessions after this gate passes, so this also lifts the
        //    session lock that 7.6.1 handled with a separate Single-returning hook.
        IsGuideInFreeAccessLimitFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, returnFalse)
        }

        // 4. Hide only server-sent upsell BannerPromo cards after they are bound. Their PackItem
        //    URL is `calm://upsell?context=special_offer`; the subscriber-only bedtime reminder
        //    is also a BannerPromo but uses a Deeplink.BedtimeReminder URL, so it stays visible.
        //    Returning before the original bind would leave the holder's cell view model unset
        //    (the adapter reads it when the row attaches), so the check is inserted before the
        //    method's single return-void and reads the cell from the view model installed by
        //    Laka;->y(Ldka;)V into Laka.R0 (whose `a` field is the PackCell). The bind method's
        //    tail also holds a monitor/catchall block after the return, hence the opcode search
        //    instead of counting from the end. v0/v1 are scratch locals (.locals 4); the item
        //    view is Lpac;->d, the base holder's RecyclerView.ViewHolder view field.
        val onBind = BannerPromoOnBindViewFingerprint.method
        val returnVoidIndices = onBind.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        val insertIdx = returnVoidIndices.singleOrNull()
            ?: throw PatchException(
                "BannerPromo bind Ljt0;->x(PackCell) has ${returnVoidIndices.size} " +
                    "return-void instructions; expected the single normal exit to insert " +
                    "the upsell hide before it.",
            )
        onBind.addInstructions(
            insertIdx,
            """
                iget-object v0, p0, Laka;->R0:Ldka;
                if-eqz v0, :not_upsell
                iget-object v0, v0, Ldka;->a:Lcom/calm/android/data/packs/PackCell;
                if-eqz v0, :not_upsell
                invoke-virtual {v0}, Lcom/calm/android/data/packs/PackCell;->getPackItem()Lcom/calm/android/data/packs/PackItem;
                move-result-object v0
                if-eqz v0, :not_upsell
                invoke-virtual {v0}, Lcom/calm/android/data/packs/PackItem;->getUrl()Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :not_upsell
                const-string v1, "calm://upsell"
                invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :not_upsell
                iget-object v0, p0, Lpac;->d:Landroid/view/View;
                const/16 v1, 0x8
                invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                move-result-object v1
                if-nez v1, :have_layout_params
                new-instance v1, Landroid/view/ViewGroup${'$'}LayoutParams;
                const/4 v0, 0x0
                invoke-direct {v1, v0, v0}, Landroid/view/ViewGroup${'$'}LayoutParams;-><init>(II)V
                iget-object v0, p0, Lpac;->d:Landroid/view/View;
                invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                goto :after_layout_params
                :have_layout_params
                const/4 v0, 0x0
                iput v0, v1, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                iget-object v0, p0, Lpac;->d:Landroid/view/View;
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
