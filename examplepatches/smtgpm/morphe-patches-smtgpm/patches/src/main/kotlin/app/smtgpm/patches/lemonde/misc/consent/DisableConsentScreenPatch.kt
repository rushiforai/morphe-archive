/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.lemonde.misc.consent

import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.lemonde.shared.Constants.COMPATIBILITY_LEMONDE
import app.smtgpm.patches.lemonde.shared.Configuration
import app.smtgpm.patches.lemonde.shared.forceInactive

/**
 * The cookie notice is Le Monde's own consent tool (CMP), a web page from cmp.lemonde.fr that the
 * app shows when its configuration has an active "cmp" section. That section is turned off, so the
 * notice and the "Cookie settings" entry are gone. With "Remove ads" and "Disable analytics and
 * tracking", the services the notice asks about are off anyway.
 */
@Suppress("unused")
val disableConsentScreenPatch = bytecodePatch(
    name = "Disable cookie notice",
    description = "Never shows the cookie and consent notice.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LEMONDE)

    execute {
        forceInactive(Configuration.CMP)
    }
}
