package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

@Suppress("unused")
val unlockConnectionModesPatch = patch(
    name = "Unlock managed connection modes",
    description = "Clears the managed/administrator lock fields on AppConfiguration so modes and settings stay editable.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // p11=switch_locked, p13=managed_mode, p14=allow_mode_switch, p17=allowed_to_leave.
        // Injection at index 0 runs before the constructor copies the parameters to fields.
        AppConfigurationConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p11}, $WARP_EXTRA_RUNTIME->unlockSwitchLocked(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object p11
                invoke-static/range {p13 .. p13}, $WARP_EXTRA_RUNTIME->unlockManagedMode(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object p13
                invoke-static/range {p14 .. p14}, $WARP_EXTRA_RUNTIME->unlockAllowModeSwitch(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object p14
                invoke-static/range {p17 .. p17}, $WARP_EXTRA_RUNTIME->unlockAllowedToLeave(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object p17
            """.trimIndent(),
        )
    }
}
