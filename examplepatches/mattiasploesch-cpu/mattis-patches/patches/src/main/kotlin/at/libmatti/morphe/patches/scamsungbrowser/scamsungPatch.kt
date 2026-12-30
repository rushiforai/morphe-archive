package at.libmatti.morphe.patches.scamsungbrowser

import app.morphe.patcher.patch.patch
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_SCAMSUNGBROWSER
import at.libmatti.morphe.patches.shared.setTextsAll

val scamsungPatch = patch(name = "Replace Sam****", "Replace all Sams****s with Scamsung", default = true) {
    compatibleWith(COMPATIBILITY_SCAMSUNGBROWSER)
    execute {
        setTextsAll("Samsung", "Scamsung")
        setTextsAll("samsung", "scamsung")
    }
}