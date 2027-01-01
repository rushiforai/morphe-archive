package app.morphe.patches.pandavpn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

internal object NightModeFingerprint : Fingerprint(
    definingClass = "Lzc2;",
    name = "a",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lke;"),
)

/** Forces the app's existing night resources on at startup and when theme settings change. */
@Suppress("unused")
val pandavpnAmoledPatch = patch(
    name = "PandaVPN: AMOLED dark mode",
    description = "Forces dark mode so the AMOLED color resources are used.",
    default = true,
) {
    compatibleWith(PANDA_VPN)

    execute {
        // PandaApplication calls zc2.a(Context, ke) during startup. Replace the
        // stored/system choice with the existing DARK enum so the original branch
        // also performs its normal persistence and configuration updates.
        NightModeFingerprint.method.addInstructions(
            0,
            "sget-object p1, Lke;->t:Lke;",
        )
    }
}
