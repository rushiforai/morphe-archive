package app.musescore.patches.unlock

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.musescore.patches.shared.Constants

/**
 * Unlocks Pro/PRO+ on the device using the app's own test hook.
 *
 * devSubscriptionThunks.ts reads LaunchArguments.value().devSubscription at
 * startup and calls grantDevSubscriptionThunk({ plan }) — the same grant the
 * hidden Engineer menu (About screen -> long-press "© 2017 Musescore BVBA")
 * performs: it fills isPro, isHadProAccess, currentSubscriptionProductId and
 * currentSubscriptionProInfo, and is re-applied after every access-rights sync.
 *
 * The native launch-attribute map is built in parseIntentExtras(): a HashMap is
 * created in v0, then parseDetoxExtras/parseADBArgsExtras fill it and the method
 * returns it. We put devSubscription=pro right before the final return-object.
 * At that point v1 and v2 are dead (v2 holds `this`, unused after the return).
 *
 * Scope: this flips the client-side entitlement only. Content the server
 * authorises per account (official scores, downloads) is not touched.
 */
@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Grants Pro/PRO+ locally at launch through the app's own devSubscription launch argument.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MUSESCORE)

    execute {
        val method = LaunchArgumentsIntentExtrasFingerprint.method
        val lastInstruction = method.implementation!!.instructions.lastIndex
        method.addInstructions(
            lastInstruction,
            """
                const-string v1, "devSubscription"
                const-string v2, "pro"
                invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            """.trimIndent(),
        )
    }
}
