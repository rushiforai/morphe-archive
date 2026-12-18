/*
 * Based on the "Fix login" patch from ReVanced Patches.
 * https://gitlab.com/ReVanced/revanced-patches
 */

package app.d3vv3.patches.mifitness.login

import app.d3vv3.patches.mifitness.shared.Constants.COMPATIBILITY_MI_FITNESS
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

val fixLoginPatch = patch(
    name = "Fix login",
    description = "Fixes login for the patched app, which is no longer signed by Xiaomi.",
) {
    compatibleWith(COMPATIBILITY_MI_FITNESS)

    execute {
        // Forces the second constructor parameter to false, so the app does not
        // try to use the system Xiaomi account, which rejects the re-signed app.
        XiaomiAccountManagerConstructorFingerprint.method.addInstruction(0, "const/4 p2, 0x0")
    }
}
