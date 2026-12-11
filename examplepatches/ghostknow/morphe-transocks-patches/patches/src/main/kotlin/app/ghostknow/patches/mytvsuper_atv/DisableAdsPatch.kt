package app.ghostknow.patches.mytvsuper_atv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_MYTVSUPER_ATV

/**
 * Disable all client-side ads in myTV SUPER Android TV.
 *
 * The ATV app gates every ad decision through
 * RemoteConfigAdManager.Companion.isAdFreeUser(), a nullable Boolean companion
 * field populated from the Boss API (BossUserAccount.adFree).
 *
 * needCallAd() logic:
 *   isAdFreeUser() == false → return true  (call ad, show it)
 *   isAdFreeUser() == true  → check VasAdConfig for each type
 *                             → skips: preroll, midroll, postroll,
 *                                      VOD instream, liveroll, L-shape,
 *                                      GIS, keyup, offroll
 *
 * This patch replaces the getter with a stub that always returns Boolean.TRUE,
 * routing every needCallAd() call through the VasAdConfig path where all types
 * are marked as not required for subscribers.
 *
 * Important: the apktool rebuild must use --no-res to preserve the original
 * resource table; full resource re-encoding breaks the ExoPlayer drawable
 * references and causes a crash on the player screen.
 *
 * Note: server-side content access is enforced by the Authorization token.
 * This patch removes ads only; it does not unlock paid channels or VOD.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes all client-side ads by reporting the account as a subscriber everywhere the app checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYTVSUPER_ATV)
    execute {
        // Replace the getter to always return Boolean.TRUE.
        // The original reads a companion field set from the Boss API;
        // returning true routes all needCallAd() calls to the subscriber path.
        IsAdFreeUserFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x1
            invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v0
            return-object v0
            """.trimIndent(),
        )
    }
}
