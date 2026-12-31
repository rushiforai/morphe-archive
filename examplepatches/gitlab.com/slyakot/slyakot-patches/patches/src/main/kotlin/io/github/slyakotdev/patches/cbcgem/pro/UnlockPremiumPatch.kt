package io.github.slyakotdev.patches.cbcgem.pro

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_TRUE
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.classFrom
import io.github.slyakotdev.patches.cbcgem.shared.insertBefore
import io.github.slyakotdev.patches.cbcgem.shared.isFrom
import io.github.slyakotdev.patches.cbcgem.shared.isTvApp
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.typeFrom

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock 1080p and CBC News Network",
    description = "Offers the High (1080p) video quality to free accounts and removes the app's own Premium " +
        "lock from CBC News Network and other Premium programmes. A free CBC account is still required to " +
        "watch. CBC's servers make the final decision and may still refuse a Premium programme. The Android " +
        "TV app has no quality list, so there only the lock changes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch)

    execute {
        // TierHelper has a single private eligibility decision behind every Premium lock, badge and
        // playback gate. Only Premium content is answered up front; member-only content keeps the
        // app's own check.
        val tier = typeFrom("Tier.kt")
        methodFrom("TierHelper.kt", "the premium eligibility helper") {
            returnType.isFrom("EligibleType.kt") && args.size == 2
        }.apply {
            val permission = args.first()
            val getTier = classDefBy(permission).methods.single { it.returnType == tier && it.args.isEmpty() }
            val eligible = classFrom("EligibleType.kt", "the eligible result") {
                returnType in interfaces && staticFields.any { it.type == type }
            }.let { result -> result.staticFields.single { it.type == result.type } }
            insertBefore(
                0,
                """
                    invoke-virtual {p1}, $permission->${getTier.name}()$tier
                    move-result-object t0
                    sget-object t1, $tier->PREMIUM:$tier
                    if-ne t0, t1, :app
                    sget-object t0, ${eligible.definingClass}->${eligible.name}:${eligible.type}
                    return-object t0
                """,
            )
        }

        // hasHD: GetAvailableVideoQualitiesUseCase drops the 1080p tracks while this is false. The TV
        // app has no quality list and no such check; it picks the quality by itself.
        if (!isTvApp) {
            methodFrom("UserMembershipStatusServiceImpl.kt", "the has-HD check") {
                returnType == "Z" && args.isEmpty() && calls.any { it.definingClass == tier && it.name == "isPremium" }
            }.prepend(RETURN_TRUE)
        }
    }
}
