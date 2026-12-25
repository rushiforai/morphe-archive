// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.media.redgifs

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.replaceBody
import app.edbfi.patches.shared.smali

private val REDGIFS = facade("Redgifs")

@Suppress("unused")
val fixRedgifsPatch =
    catalogPatch(Catalog.REDGIFS) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // The lookup's token getter hands out Redgifs' temporary tokens. The lookup tries again once with a new token
            // when Redgifs rejects one, unless its flag says the token was new already; the getter learns of a rejection
            // from the status the lookup kept, and sets that flag as the app's own token request does, so a rejected new
            // token ends the lookup instead of trying forever.
            RifMembers.REDGIFS_TOKEN.mutable().replaceBody(
                """
                    iget v0, p0, ${RifMembers.REDGIFS_STATUS.smali()}
                    if-eqz v0, :first_try
                    const/4 v1, 0x1
                    iput-boolean v1, p0, ${RifMembers.REDGIFS_NEW_TOKEN.smali()}
                    :first_try
                    invoke-static { v0 }, ${REDGIFS["token"]}
                    move-result-object v0
                    return-object v0
                """,
                locals = 2,
            )
            // Temporary tokens are bound to the User-Agent they were issued to: the lookup sends that one, not Reddit's.
            RifMembers.REDGIFS_HEADERS.mutable().run {
                replace(only("User-Agent", callOf(RifMembers.USER_AGENT)), "invoke-static { }, ${REDGIFS["userAgent"]}")
            }
            // The API knows gif IDs only in lowercase; the app keeps the case of the link it took one from.
            RifMembers.REDGIFS_PATH.mutable().pass(0, "p0", REDGIFS.method("gifId"))
            // The app pins api.redgifs.com to keys Redgifs no longer uses, so every request there fails. OkHttp's method
            // that adds a host's pins passes them all through the extension, which drops only that host's: it is still
            // checked against the system's CAs.
            RifMembers.ADD_PINS.mutable().pass(0, "p2", REDGIFS.method("pins"), "p1 .. p2")
        }
    }
