package arpit.morphe.patches.healthifyme.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.healthifyme.shared.Constants.COMPATIBILITY_HEALTHIFYME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description =        "Unlocks premium and freemium features in the app, including the full macro " +
        "and micronutrient breakdown, dashboard freemium card locks, locked-state CTAs " +
        "(e.g. \"Unlock Macros\"), expired-trial tag chips, Insights upsell banners and " +
        "\"out of free Suggestions\" cards, the SnapHome expired-trial banner, and the " +
        "meal/calorie-budget editor and budget edit lock states, and the food-log " +
        "\"Unlock Suggestions\" meal-suggestion lock. Server-delivered content such as " +
        "diet plans, coaching, and AI features may still require a real subscription.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEALTHIFYME)

    execute {
        //
        // Target 1 — premium flags (BaseProfile, `Lcom/healthifyme/base/utils/a0;`).
        //
        // `isPremiumUser()` (`isOnTrial() || isPaidUser()`) gates the ≈40 premium UI
        // surfaces; `isPaidUser()` is also read directly by some flows (`DpUtils`).
        // Both are pure local SharedPreferences reads, so forcing `true` flips every
        // UI gate; a server profile refetch only overwrites the stored preference,
        // never these methods. Returning before the `isOnTrial()` call is safe —
        // the forced `true` covers both branches of the original expression.
        //
        BaseProfileIsPremiumUserFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        BaseProfileIsPaidUserFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        //
        // Target 2 — freemium feature locks (`FeatureConfig.getLocked()`).
        //
        // Covers all six server-configured freemium features (`food_tracking`, `pfcf`,
        // `snap`, `active_choices`, `ria`, `timeline_insight`): the getter is read
        // locally by the dashboard/assistant consumers, so forcing `false` unlocks the
        // UI regardless of the cached payload.
        //
        FeatureConfigIsLockedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 6 — freemium locked-state payload (`FeatureConfig.getLockedStateInfo()`).
        //
        // The new-generation dashboard does not gate the CTA on `getLocked()`: it builds
        // `NutritionTrackerData.Pfcf.lockedCta` from `locked_state_info.cta_button_config`
        // whenever the payload exists (`NewGenTrackersHelper.m48003v()`), and the Compose
        // nutrition card draws the "Unlock Macros" pill whenever that CTA is non-null.
        // Nulling this getter removes the pill (and the equivalent locked banners/CTAs
        // for Ria, active choices, and timeline insights) while keeping the rest of the
        // config intact.
        //
        FeatureConfigLockedStateInfoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        //
        // Target 7 — freemium tag chip (`FeatureConfig.getTagButtonInfo()`).
        //
        // The dashboard renders the tag as the "Free trial Expired" / "Premium Feature"
        // chip (`FreemiumDivider(pfcf.getFreemiumTag())`); nulling the getter drops the
        // expired-trial chip without touching the card content.
        //
        FeatureConfigTagButtonInfoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        //
        // Target 8 — dashboard "Free Trial Expired" status chip
        // (`NextGenDashboardResponseItem.getUserStatusTag()`).
        //
        // The header chip is dashboard_v3 server config (`user_state_tag_info`), separate
        // from the freemium `FeatureConfig` payload. `DashboardResponseUseCase` maps it to
        // a `FreemiumHeader`; returning `null` drops the chip and its paywall deeplink
        // while leaving the profile header, tabs, and tracker cards unchanged.
        //
        NextGenDashboardUserStatusTagFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        //
        // Target 9 — Ria insight page locked state (`UiModelV3.getShouldShowLockState()`).
        //
        // The "Today's Insights" page forwards this one flag into every insight card
        // holder (macro, micro, foods, meal suggestions, charts). The server payload marks
        // the account locked after the trial, which renders the "Detailed Premium
        // Analysis", "Unlock All Micronutrients", and "out of free Suggestions" variants.
        // Forcing the flag `false` selects the unlocked card variants instead.
        //
        RiaInsightShouldShowLockStateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 10 — "All Nutrients" screen lock (`AllNutrientsViewModel.K()`).
        //
        // The detail screen builds its adapter unlocked but, 450 ms after binding, flips it
        // to locked when this getter is `true`: `NutrientsAdapter` then blurs every row after
        // position 0 and the screen shows its upgrade footer. The getter is a local
        // preference read (`!FaPreference.B1()`), so forcing it `false` leaves the adapter
        // unlocked and skips the footer, with all nutrient values readable.
        //
        AllNutrientsLockedStateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 11 — "Today's Logs" timeline food card (`TimelineFood`).
        //
        // The meal card draws a "Premium" divider from `freemiumTag` and blurs the four
        // PFCF values when `freemiumLocked` is true. Both are plain model getters read only
        // by `TimelineFoodCard`, so forcing the flag `false` and the tag `null` unlocks the
        // macro values and drops the divider while leaving the card content untouched.
        //
        TimelineFoodFreemiumLockedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        TimelineFoodFreemiumTagFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        //
        // Target 4 — food-item micronutrient lock (`MicroNutrientsLockInfo.getIsLocked()`).
        //
        // The single gate behind the "Unlock micronutrient breakdown with HealthifyTrack+"
        // overlay and the 4-of-5 micro-value blanking in both food quantity pickers.
        // Forcing `false` removes the overlay and renders all five micronutrients.
        //
        val micronutrientsLockGetter = MicroNutrientsIsLockedFingerprint.method

        // Two readers in 31.5/31.6 (`FoodQuantityPickerFragment` and
        // `OnlineFoodQuantityPickerFragment$Companion`); v32.0 removed the offline picker,
        // so only `OnlineFoodQuantityPickerFragment` remains (1 call site). Fail loudly
        // on any other count, so a future build cannot silently keep a lock path
        // unpatched.
        val callSites = countCallSitesOf(micronutrientsLockGetter)
        check(callSites == 1 || callSites == 2) {
            "Expected the micronutrient lock getter to have 1 (v32.0) or 2 (v31.5/v31.6) " +
                "call sites, found $callSites."
        }

        micronutrientsLockGetter.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 5 — dashboard freemium card lock.
        //
        // `FoodTrackerCardView` locks the dashboard food card on
        // `Profile.isFreemiumUser() && FreemiumLockStateConfigPref.shouldShowLockState()`:
        // the lock icon replaces the add button and the card tap is redirected to the
        // server's `lock_icon_cta_url` instead of opening the tracker. `shouldShowLockState`
        // and the separate PFCF lock (`PfcfLockInfo.isLocked`) both come from the dashboard
        // `food_card_states` payload, so they are the server-controlled halves of the gate.
        //
        // Forcing both lock getters `false` removes the locked branches. `isFreemiumUser`
        // is additionally forced `false` so the other `isFreemiumUser()`-gated freemium
        // branches (food logs, quick track, snap eligibility, timeline cards) take their
        // non-freemium path; that also flips the `is_user_freemium` analytics label to
        // "false" (see the fingerprint doc).
        //
        BaseProfileIsFreemiumUserFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        FoodCardStatesShouldShowLockStateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        PfcfLockInfoIsLockedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 12 — Insights locked PFCF banner
        // (`InsightBannerCard.getViewType()I`).
        //
        // `RiaInsightFragment.z0()` switches on the card's `viewType`: `0x2d` is the
        // unlocked payable PFCF banner and `0x2e` is the locked banner ("Insights is now
        // a paid feature." / "Upgrade Now"). The switch has no `0` case, so forcing the
        // getter to `0` skips both banner holders while leaving every sibling insight card
        // untouched. This hides both banner variants (the intended remove-paywall
        // behaviour).
        //
        InsightBannerCardViewTypeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 13 — Insights "You're out of free Suggestions" UnlockCard
        // (`RiaInsightFragment.C0`).
        //
        // The header is built by `UnlockCardVH` (`Llx0/p0;` in 32.0) and is created only
        // when `C0()`'s `instance-of p1, v8, <UnlockCard>` test succeeds; there is no
        // boolean getter gate. Replacing that `instance-of` with `const/4 p1, 0x0` takes
        // the existing `if-eqz :cond_ed` branch so no UnlockCardVH is created while
        // sibling cards remain intact. `p1` is scratch here (the next branch reuses it
        // right away). The obfuscated card/holder types are resolved from their stable
        // toString/source fingerprints so v31.5/v31.6 (`yw0`/`hx0`, `qw0`/`zw0`) keep
        // working.
        //
        val unlockCardType = RiaInsightUnlockCardClassFingerprint.originalClassDef.type
        val unlockCardVhType = RiaInsightUnlockCardVhClassFingerprint.originalClassDef.type
        val riaInsightCards =
            riaInsightUnlockCardCreationFingerprint(unlockCardType, unlockCardVhType).method

        val unlockCardChecks = riaInsightCards.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INSTANCE_OF &&
                ((instruction as? ReferenceInstruction)?.reference as? TypeReference)
                    ?.type == unlockCardType
        }
        check(unlockCardChecks.size == 1) {
            "Expected exactly one instance-of $unlockCardType in RiaInsightFragment.C0, " +
                "found ${unlockCardChecks.size}."
        }

        val (unlockCardIndex, unlockCardInstanceOf) = unlockCardChecks.single()
        val unlockCardRegister = (unlockCardInstanceOf as OneRegisterInstruction).registerA
        check(unlockCardRegister in 0..15) {
            "UnlockCard instance-of destination is v$unlockCardRegister, outside const/4 range."
        }

        // Replacing the 2-code-unit `instance-of` with `const/4` (1 code unit) lets
        // dexlib2 re-layout the following code and labels; the result is `false` in the
        // existing scratch register, so `if-eqz p1, :cond_ed` skips the UnlockCardVH.
        riaInsightCards.replaceInstruction(
            unlockCardIndex,
            BuilderInstruction11n(Opcode.CONST_4, unlockCardRegister, 0),
        )

        //
        // Target 14 — SnapHome expired-trial banner (`SnapHomeUiData.getBottomBanner()`).
        //
        // Renders "Your Free Trial has expired" + "View" from the server `bottom_banner`
        // payload. Its two consumers (`SnapHomeScreenContentV2Kt`, smali lines 8093 and
        // 8137) both null-guard the result before composing `InfoBanner`, so returning
        // `null` hides the banner cleanly. The shared `ly0/d` model used by SnapReview is
        // untouched.
        //
        val bottomBannerType = SnapHomeBottomBannerUiDataClassFingerprint.originalClassDef.type
        snapHomeUiDataBottomBannerFingerprint(bottomBannerType).method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        //
        // Target 15 — meal editor lock-state upsell (`MealEditorResponse`).
        //
        // `MealEditorUseCase` copies `shouldShowLockState` / `lockStateInfo` into
        // `MealEditorUiModel`; the boolean gates the locked editor UI and
        // `MealEditorActivity.s6()` opens `UpSellBottomSheetFragment` ("meal_editing"
        // source) whenever `lockStateInfo` is non-null. Forcing the getters `false` /
        // `null` removes the upsell while leaving the response content intact. Runtime
        // visibility of this upsell on the test account is unverified.
        //
        MealEditorShouldShowLockStateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        MealEditorLockStateInfoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        //
        // Target 16 — calorie-budget editor lock-state upsell
        // (`CalorieBudgetEditorResponse`).
        //
        // Mirrors the meal editor: the use case forwards both lock fields into
        // `CalorieBudgetEditorUiModel`, and `CalorieBudgetEditActivity` opens the lock
        // upsell (`pk0/b.f0(LockStateInfo)`) when the response is locked. Forcing the
        // getters `false` / `null` removes the client-side lock/upsell. Runtime
        // visibility of this upsell on the test account is unverified.
        //
        CalorieBudgetEditorShouldShowLockStateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        CalorieBudgetEditorLockStateInfoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        //
        // Target 17 — budget edit lock (`UserBudgetResponse.isLocked()`).
        //
        // `EditBudgetActivity` reads this flag at two sites to toggle the locked budget
        // UI. Forcing it `false` removes the client-side lock; saving may still be
        // validated/rejected by the server for a non-entitled account.
        //
        UserBudgetIsLockedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 18 — food-log "Unlock Suggestions" meal-suggestion lock
        // (`MealSuggestionUiModel` shouldShowLockState getter).
        //
        // `MealSuggestionsAdapter` (`dk0/e0`, smali line 2373) passes this flag into
        // `K(w0, FoodInfo, Z)` (smali line 939), which renders the locked overlay
        // ("Unlock Suggestions" / `tv_locked_title` with `onLockClick` opening the
        // DiyFeaturesV5Activity / HealthifySmart paywall) when true and the normal
        // suggestion cards + click handler when false. `FoodLogsActivity.x8` (smali line
        // 32086) only uses the same flag for the "locked"/"unlocked" analytics label,
        // not as a functional gate, so forcing it false shows the normal cards.
        //
        MealSuggestionShouldShowLockFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}

/**
 * Counts instructions across all app classes that invoke [reference].
 */
private fun BytecodePatchContext.countCallSitesOf(reference: MethodReference): Int {
    var callSites = 0
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                if (instruction is ReferenceInstruction) {
                    val target = instruction.reference
                    if (target is MethodReference &&
                        target.definingClass == reference.definingClass &&
                        target.name == reference.name &&
                        target.returnType == reference.returnType &&
                        target.parameterTypes == reference.parameterTypes
                    ) {
                        callSites++
                    }
                }
            }
        }
    }
    return callSites
}
