/*
 * Copyright 2026 sqzass.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Ported from hxreborn's morphe-patches (Copyright (C) 2026 hxreborn, GPL-3.0-only),
 * adapted to this repo's patch API and extended to the Play build.
 */

package app.morphe.patches.protonvpn.guest

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonvpn.shared.PROTON_VPN
import app.morphe.patches.protonvpn.shared.PROTON_VPN_FOSS
import org.w3c.dom.Element

private const val CREDENTIAL_LESS_FLAG = "core_feature_credential_less_enabled"

@Suppress("unused")
val enableGuestModePatch = patch(
    name = "Enable guest mode",
    description = "Shows the Continue as guest button on the welcome screen so no sign-in is needed.",
) {
    compatibleWith(PROTON_VPN, PROTON_VPN_FOSS)

    execute {
        document("res/values/bools.xml").use { bools ->
            val nodes = bools.getElementsByTagName("bool")
            var found = false
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as Element
                if (element.getAttribute("name") == CREDENTIAL_LESS_FLAG) {
                    element.textContent = "true"
                    found = true
                }
            }
            if (!found) {
                throw PatchException("$CREDENTIAL_LESS_FLAG not found in res/values/bools.xml")
            }
        }
    }
}
