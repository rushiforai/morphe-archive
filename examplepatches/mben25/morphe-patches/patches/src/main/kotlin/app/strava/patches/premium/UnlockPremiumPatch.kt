package app.strava.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA
import com.android.tools.smali.dexlib2.AccessFlags

private const val DETAIL = "Lcom/strava/subscriptions/data/models/SubscriptionDetail;"
private const val ACCESS = "Lcom/strava/subscriptions/data/models/StravaProductAccess;"

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Strava subscriber features (training analysis, advanced stats, " +
        "Runna-gated features) by spoofing a PAID subscription that expires in 2099.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        // Every SubscriptionDetail (REST, GraphQL and the DB cache) goes through this private
        // constructor. Forcing only isPremium left FREE state + null expiry, which renewal and
        // winback banners still nag on, so state, expiry and the product bitfield are forced too.
        // Injected after `iput-wide p1` (index 2): p1/p2 are dead from there, so the wide
        // constant reuses them and no registers need to be added.
        mutableClassDefBy(DETAIL).directMethods
            .first { it.name == "<init>" && AccessFlags.PRIVATE.isSet(it.accessFlags) }
            .addInstructions(
                2,
                """
                    const/4 p3, 0x1
                    const-wide p1, 0x3bb279d7c00L
                    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                    move-result-object p4
                    sget-object p5, Lcom/strava/subscriptions/data/models/SubscriptionState;->PAID:Lcom/strava/subscriptions/data/models/SubscriptionState;
                    const p13, -0x1
                    invoke-static {p13}, $ACCESS->box-impl(I)$ACCESS
                    move-result-object p13
                """.trimIndent(),
            )

        // Consumers that read the bitfield from raw payloads never see the constructor above.
        mutableClassDefBy(ACCESS).directMethods.forEach {
            when (it.name) {
                "hasAccess-impl", "getHasAnyAccess-impl" -> it.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
                "getHasNoAccess-impl" -> it.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }
    }
}
