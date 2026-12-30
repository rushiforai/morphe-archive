package at.libmatti.morphe.patches.solarweb

import app.morphe.patcher.patch.patch
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_SOLARWEB
import at.libmatti.morphe.patches.shared.setText
import at.libmatti.morphe.patches.shared.setTextAll

val replaceStringsPatch = patch(name = "Replace Strings", description = "Replace Fronius with Onkel", default = true) {
    compatibleWith(COMPATIBILITY_SOLARWEB)
    execute {
        setText("welcome_title", "Onkel", "de,en")
    }
}