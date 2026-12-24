package at.libmatti.morphe.patches.minesweeper

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_MINESWEEPER

@Suppress("unused")
val getSubscriptionPatch = patch(name = "Enable Pro", description = "Enables the Pro plan for the user", default = true) {
    compatibleWith(COMPATIBILITY_MINESWEEPER)
    execute {
        MyBillingConstantsGetSubscriptionFingerprint.method.returnEarly("life_time")
    }
}