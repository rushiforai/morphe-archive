// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.redgifs

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.Redgifs
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.before
import app.reseam.patch.field
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo
import app.reseam.patch.replace

private val stockUserAgent = RifMembers.REDGIFS_HEADERS.target().points("rif stock User-Agent in the Redgifs lookup") {
    calls(RifMembers.USER_AGENT.target())
}.single()

val fixRedgifs = patch(RifPatchStrings.redgifs) {
    description(RifPatchStrings.redgifsDescription)
    compatibleWith(rifIsFun)

    execute {
        // rif's Redgifs lookup takes temporary tokens: the getter learns of a rejection from the status the lookup
        // kept, and sets the new-token flag as rif's own token request does, so a rejected new token ends the lookup.
        RifMembers.REDGIFS_TOKEN.target().replace {
            val status = thisObject.field(RifMembers.REDGIFS_STATUS.target())
            whenTrue(status) { thisObject.set(RifMembers.REDGIFS_NEW_TOKEN.target(), bool(true)) }
            returnValue(Redgifs.token(status))
        }
        // A temporary token is bound to the User-Agent it was issued to: the lookup sends that one, not Reddit's.
        stockUserAgent.redirectTo(Redgifs.userAgent)
        // The API knows gif IDs only in lowercase; rif keeps the case of the link it took one from.
        RifMembers.REDGIFS_PATH.target().before { param(0).assign(Redgifs.gifId(param(0))) }
        // rif's player asks each video whether it has sound before it plays, and always heard no for Redgifs. The API's
        // reply says so: the extension takes it from there, on the reply's way to rif's parser, and answers with it.
        RifMembers.PARSE_REDGIFS.target().before { param(0).assign(Redgifs.reply(param(0))) }
        RifMembers.REDGIFS_GIF_ID.target().ref
        RifMembers.REDGIFS_HAS_SOUND.target().replace {
            returnValue(Redgifs.hasSound(thisObject.field(RifMembers.REDGIFS_GIF.target())))
        }
        // rif pins api.redgifs.com to keys Redgifs no longer uses. The builder's add filters every host's pins; nothing
        // else in rif calls it.
        RifMembers.ADD_PINS.target().before { param(1).assign(Redgifs.pins(param(0), param(1))) }
    }
}
