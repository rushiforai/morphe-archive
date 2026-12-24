package at.libmatti.morphe.patches.cities

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_CITIES
import at.libmatti.morphe.patches.shared.replaceValue

val changeStringsPatch = patch(name = "Change home screen values", "For now just change \"Für mich\" to \"Für Papa\"", default = true) {
    compatibleWith(COMPATIBILITY_CITIES)
    execute {
        replaceValue("forme_title", "Für Papa", "de")
        replaceValue("forme_title", "For Dad", "en")
    }
}