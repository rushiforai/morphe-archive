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

    execute {
        // p11=switch_locked, p13=managed_mode, p14=allow_mode_switch, p17=allowed_to_leave.
        // Injection at index 0 runs before the constructor copies the parameters to fields.
        AppConfigurationConstructorFingerprint.method.addInstructions(
            0,
            """
                sget-object p11, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                sget-object p13, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                sget-object p14, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                sget-object p17, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            """.trimIndent(),
        )
    }
}
