/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0.
 */

package dev.hyzor.patches.oneweather.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.oneweather.shared.Constants.LIFETIME_PLAN
import dev.hyzor.patches.oneweather.shared.Constants.ONE_WEATHER
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks premium and removes ads.",
) {
    compatibleWith(ONE_WEATHER)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // The persisted flag every direct premium check reads.
        PremiumUserFingerprint.method.returnEarly(true)

        // The reactive flag the Compose UI collects: emit flowOf(true) instead of reading
        // the preference.
        PremiumUserFlowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static { v0 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                invoke-static { v0 }, Lkotlinx/coroutines/flow/FlowKt;->flowOf(Ljava/lang/Object;)Lkotlinx/coroutines/flow/Flow;
                move-result-object v0
                return-object v0
            """,
        )

        // The purchase reconciliation is a suspend function returning Result<Boolean>;
        // a boxed Result.success(true) makes every sync path a no-op success.
        SyncPremiumDataFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static { v0 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                invoke-static { v0 }, Lkotlin/Result;->constructor-impl(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
        )

        // The stored plan getter is short-circuited to the LifetimePlan singleton, so the
        // persisted plan JSON is never read. The singleton's static field is found by type,
        // not by name — the field id is not stable.
        val lifetimePlan = classDefBy(LIFETIME_PLAN).staticFields
            .singleOrNull { it.type == LIFETIME_PLAN }
            ?: throw PatchException("$LIFETIME_PLAN has no singleton field")

        UserPlanFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $LIFETIME_PLAN->${lifetimePlan.name}:$LIFETIME_PLAN
                return-object v0
            """,
        )
    }
}
