package app.template.patches.freenotes

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_FREENOTES

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Freenotes Pro entitlements and bypasses the consent prompt via classes2.dex shadow classes.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FREENOTES)

    extendWith("extensions/freenotes-pro.mpe")

    execute {
        // Shadow classes in extensions/freenotes-pro.mpe are merged into classes2.dex
        // without touching the NEProtect-protected classes.dex.
    }
}
