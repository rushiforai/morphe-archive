package at.libmatti.morphe.patches.word

import app.morphe.patcher.patch.patch
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_WORD
import at.libmatti.morphe.patches.shared.setTextsAll

val scamsungPatch = patch(name = "Replace micro****", "Replace all micro****s with Microschrott", default = true) {
    compatibleWith(COMPATIBILITY_WORD)
    execute {
        setTextsAll("Microsoft", "Microschrott")
        setTextsAll("microsoft", "microschrott")
    }
}