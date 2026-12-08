package app.plyrs1.patches.com_oceangalaxy_camera_new

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.plyrs1.patches.shared.Constants.COMPATIBILITY_TIMEMARK

// Obfuscated names are specific to v10.0.346; strings guard against matching unrelated methods.
private object PersonalVipFingerprint : Fingerprint(
    definingClass = "Lt60/j;",
    name = "d",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("key_is_vip", "key_vip_expire_time")
)

private object VipFingerprint : Fingerprint(
    definingClass = "Lt60/j;",
    name = "e",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("key_is_vip", "key_vip_expire_time")
)

@Suppress("unused")
val proUnlockPatch = patch(
    name = "Pro Unlock",
    description = "Enables local Pro membership checks; server-validated features may still require a subscription.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TIMEMARK)

    execute {
        for (fingerprint in listOf(PersonalVipFingerprint, VipFingerprint)) {
            fingerprint.method.addInstructions(0, """
                const/4 v0, 0x1
                return v0
            """)
        }
    }
}
