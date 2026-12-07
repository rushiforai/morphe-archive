package app.fyfix.patches.neofilm.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.neofilm.shared.Constants.COMPATIBILITY_NEOFILM

/**
 * `UserSubscriptionRepositoryImpl.isProUser` — the `Flow<Boolean>` every view
 * model collects to decide whether NeoFilm Pro is active (camera controls,
 * film stocks, studio/contact-sheet features, settings).
 *
 * The getter only replays the persisted `is_pro_user` DataStore flag, which is
 * written from a RevenueCat `CustomerInfo`. Replacing the body with a
 * `MutableStateFlow(true)` makes every collector see an active subscription, so
 * the Pro gates open without touching the Play billing / RevenueCat path.
 */
object IsProUserFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/subscription/UserSubscriptionRepositoryImpl;",
    name = "isProUser",
    returnType = "Lcc/i;",
    parameters = emptyList(),
)

@Suppress("unused")
val neoFilmUnlockProPatch = bytecodePatch(
    name = "Unlock NeoFilm Pro",
    description = "Unlocks the NeoFilm Pro camera controls — manual focus, RAW, " +
        "HDR, aspect ratio, film stocks and the studio features — by making the " +
        "app's Pro status flow always report an active subscription.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NEOFILM)

    execute {
        val isProUser = IsProUserFingerprint.method
        isProUser.removeInstructions(0, isProUser.instructions.size)
        isProUser.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                invoke-static {v0}, Lcc/n0;->c(Ljava/lang/Object;)Lcc/w0;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
