package app.v1b3harshal.patches.vpngate.usability

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.v1b3harshal.patches.vpngate.shared.Constants.COMPATIBILITY_VPN_GATE

/**
 * Removes the "Input secure num" robot check.
 *
 * antiRobotCheck() is a suspend function that returns Boolean: true when
 * the user typed the generated number correctly. Returning true at the
 * top makes every caller continue as if the check passed, so the dialog
 * is never shown.
 */
@Suppress("unused")
val noAntiRobotPatch = bytecodePatch(
    name = "Remove anti-robot prompt",
    description = "Skips the \"Input secure num\" robot check, so connecting, reloading " +
        "servers, opening history and adding custom servers no longer ask for the number.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VPN_GATE)

    execute {
        AntiRobotCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
