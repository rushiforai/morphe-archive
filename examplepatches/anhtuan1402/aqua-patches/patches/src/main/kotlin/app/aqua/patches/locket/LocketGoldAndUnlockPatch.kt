package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

private const val LOCKET_PRIVACY = "$LOCKET_EXT/privacy/LocketPrivacy;"

@Suppress("unused")
val locketGoldAndUnlockPatch = patch(
    name = "Unlock Locket Gold & Pro Features",
    description = "Unlocks Locket Gold, Gold badge, 60s video config, all overlays, catch-up, " +
        "all share destinations, and Year of the Horse icon (configurable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("goldPatchRegistered")

        // Keep Gold badge toggle state local so it works without a server subscription.
        LocketGoldBadgeStateFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, $LOCKET_PRIVACY->goldBadgeServerValue(Ljava/lang/Boolean;Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
