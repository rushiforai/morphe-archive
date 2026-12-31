package io.github.slyakotdev.patches.cbcgem.ui

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.prepend

@Suppress("unused")
val allowRotationPatch = patch(
    name = "Allow screen rotation",
    description = "Lets all of CBC Gem rotate with the phone, not only the player. Your phone's rotation " +
        "lock still applies.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM)
    dependsOn(appCodePatch)

    execute {
        // The preference behind the developer menu's "Enable Rotation" switch; off by default.
        methodFrom("RotationEnabledInteractor.kt", "the rotation preference") {
            returnType == "Ljava/lang/Boolean;"
        }.prepend(
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
