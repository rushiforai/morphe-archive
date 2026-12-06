    package app.morphe.patches.nicovideo.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.ads.PremiumCheckFingerprint
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO

/**
 * Makes the settings/playback state treat the account as premium, which is
 * the gate for background playback (the settings screen otherwise shows a
 * premium invitation instead of enabling the seamless/background player)
 * and for the PiP availability flag computed in the same state.
 *
 * The premium check (see PremiumCheckFingerprint) is a suspend function
 * returning Object (a boxed Boolean), so the
 * patch returns Boolean.TRUE through the normal return path. The coroutine
 * state machine inside is bypassed entirely, which is safe here because
 * the method's only job is producing that Boolean.
 *
 * Note: media URLs and server-side entitlements are unaffected; this only
 * flips the client-side premium gate.
 */
@Suppress("unused")
val enableBackgroundPlayPatch = patch(
    name = "Enable background play and PiP",
    description = "Enable background play and PiP (Picture-in-Picture).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        PremiumCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
