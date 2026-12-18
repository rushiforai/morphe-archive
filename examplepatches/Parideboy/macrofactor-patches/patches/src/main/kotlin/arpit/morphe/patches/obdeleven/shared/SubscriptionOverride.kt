package arpit.morphe.patches.obdeleven.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/**
 * Replaces the body of `SubscriptionType.fromValue(String)` with `SubscriptionType.Ultimate`.
 *
 * Every subscription value OBDeleven parses — the `/v1` profile payload, the cached repository
 * copy and the bonus/redemption responses — goes through this one mapper, so forcing it here puts
 * the whole app in the top tier: `isPaid` is true, every `!= SubscriptionType.None` gate passes
 * and the `== SubscriptionType.Ultimate` gates (online one-click apps, crash-data and mileage
 * checks, the ULTIMATE badge) unlock too.
 *
 * `Enum.valueOf(Class, String)` is used instead of `sget-object` on the enum field: R8 obfuscates
 * the enum instance fields (`c`, `d`, `e` …) differently per build, while the constant name
 * `Ultimate` survives because `valueOf(String)`/`toString()` depend on it.
 */
internal fun MutableMethod.forceUltimateSubscription() {
    val registers = implementation?.registerCount ?: 0
    check(registers >= 2) {
        "Subscription mapper has $registers registers; the patch needs 2 (plus the String parameter)."
    }

    replaceInstructions(
        0,
        """
            const-string v0, "Ultimate"
            const-class v1, $SUBSCRIPTION_TYPE
            invoke-static {v1, v0}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;
            move-result-object v0
            check-cast v0, $SUBSCRIPTION_TYPE
            return-object v0
        """,
    )
}
