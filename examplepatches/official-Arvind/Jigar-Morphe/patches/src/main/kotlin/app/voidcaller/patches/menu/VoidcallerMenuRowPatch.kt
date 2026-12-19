package app.voidcaller.patches.menu

import app.morphe.patcher.patch.*
import app.voidcaller.patches.shared.Constants

val voidcallerMenuPatch = bytecodePatch(
    name = "Voidcaller menu integration",
    description = "Registers Voidcaller menu flags for Jigar Morphe status reporting.",
) {
    compatibleWith(Constants.COMPATIBILITY_VOIDCALLER)
    execute {
        // Menu flags are recorded by dependent feature patches.
    }
}
