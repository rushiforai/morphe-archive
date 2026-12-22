package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.Filters

/** The settings, the permissions and the security section. */
private const val SECTIONS = 3

val fixAccountMenu = patch(PatchStrings.fixAccountMenu) {
    description(PatchStrings.fixAccountMenuDescription)
    compatibleWith(VODAFONE)

    execute {
        // The app finds the entries of a section by comparing the name that the server sent with its own title.
        // Those differ if the app has to fall back to English titles. Each comparison is an inline
        // Intrinsics.areEqual call, so only an instruction point can reach it.
        val comparisons =
            fillAccountMenu
                .points("sectionName") { invokeVirtual { owner(MENU_ITEM); name("getAccountType") } }.all
                .map { it.next { invokeStatic { name("areEqual") } } }
        check(comparisons.size == SECTIONS && comparisons.map { it.index }.distinct().size == SECTIONS) {
            "Expected $SECTIONS sections in the account menu, found ${comparisons.size}"
        }
        comparisons.forEach { it.redirectTo(Filters.isMenuSection) }
        log.info("Account menu: ${fillAccountMenu.descriptor} matches sections in Turkish and English.")
    }
}
