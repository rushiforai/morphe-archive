package app.badminton.patches.unlock

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.badminton.patches.shared.Constants.COMPATIBILITY_BADMINTON

@Suppress("unused")
val removePaywallPatch = patch(
    name = "Remove paywall and ads",
    description = "Unlocks the full game (one-time purchase) and disables career ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BADMINTON)

    execute {
        StoreRequestFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lstudio/aeris/billing/BadmintonStore;->events:Ljava/util/concurrent/ConcurrentLinkedQueue;
                const-string v1, "owned"
                invoke-virtual {v0, v1}, Ljava/util/concurrent/ConcurrentLinkedQueue;->add(Ljava/lang/Object;)Z
                return-void
            """
        )
    }
}
