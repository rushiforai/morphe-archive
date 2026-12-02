package io.github.kubkain.patches.rutube.subscription

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.kubkain.patches.rutube.shared.Constants.COMPATIBILITY_RUTUBE

@Suppress("unused")
val unlockSubscriptionFeaturesPatch = bytecodePatch(
    name = "Unlock subscription features",
    description = "Makes the app treat the account as subscribed, turning on features " +
        "it keeps behind a paid plan such as background playback. Anything checked on " +
        "the server stays as it was.",
    // Off by default: this reaches wider than the name suggests, see the note below.
    default = false,
) {
    compatibleWith(COMPATIBILITY_RUTUBE)

    execute {
        // Pin the client-side subscription flag to true.
        //
        // This is the intentionally broad option. The flag is not tied to one
        // feature: every place that asks "is this account subscribed" now hears yes.
        // That is what switches on background playback, but it also reaches any other
        // screen reading the same state.
        //
        // Two things worth keeping in mind:
        //  - anything merely hidden behind this flag will open up;
        //  - anything the *server* actually checks will not, because the backend never
        //    gets asked here. A feature that needs a subscriber-only token will now be
        //    offered and then fail rather than stay hidden.
        //
        // There is a tighter option if you only want one feature: override the
        // background playback availability check in
        // ru/rutube/player/plugin/rutube/backgroundplayback/presentation/a0;->i()Z
        HasSubscriptionFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
