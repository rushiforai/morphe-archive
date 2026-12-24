package app.x70ny0.patches.pressreader

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.returnFalse
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.returnTrue

// Service holds the resolved account kind for the active session. Reporting it as RegisteredUser
// makes account and profile screens treat the app as signed in with a real account, matching the
// local article and print-edition access the other patches provide.
private const val SERVICE = "Lcom/newspaperdirect/pressreader/android/core/Service;"

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Reports a registered local account on the device so account screens treat the app as signed in.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_PRESSREADER)

    execute {
        // JN and O Jogo expose i() (DeviceAccount) and k() (RegisteredUser). TSF has k()
        // (DeviceAccount) and m() (RegisteredUser) instead.
        if (runCatching { method(SERVICE, "i", "Z") }.isSuccess) {
            returnTrue(SERVICE, "k")
            returnFalse(SERVICE, "i")
        } else {
            returnFalse(SERVICE, "k")
            returnTrue(SERVICE, "m")
        }
    }
}
