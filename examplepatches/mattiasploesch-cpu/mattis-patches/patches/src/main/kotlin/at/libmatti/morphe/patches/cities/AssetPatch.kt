package at.libmatti.morphe.patches.cities

import app.morphe.patcher.patch.patch
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_CITIES
import at.libmatti.morphe.patches.shared.setText

val changeStringsPatch = patch(name = "Change home screen values", "For now just change \"Für mich\" to \"Für Papa\"", default = true) {
    compatibleWith(COMPATIBILITY_CITIES)
    execute {
        setText("forme_title", "Für Papa", "de")
        setText("forme_title", "For Dad", "en")
    }
}