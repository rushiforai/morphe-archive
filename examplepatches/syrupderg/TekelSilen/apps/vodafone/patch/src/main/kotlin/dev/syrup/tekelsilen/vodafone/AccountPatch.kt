package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.Filters

val fixAccountMenu = patch(PatchStrings.fixAccountMenu) {
    description(PatchStrings.fixAccountMenuDescription)
    compatibleWith(VODAFONE)

    execute {
        // The app finds the entries of a section by comparing the name that the server sent with its own title.
        // Those differ if the app has to fall back to English titles, so the name is replaced by that title.
        sectionTitles.forEach { check(resources.id("string", it) != null) { "The app has no text $it" } }
        menuSectionName.after {
            val (settings, permissions, security) = sectionTitles.map { call(appText, string(it), nullObject) }
            returnValue(Filters.menuSectionName(result, settings, permissions, security))
        }
        log.info("Account menu: ${menuSectionName.descriptor} names sections as ${appText.descriptor} does.")
    }
}
