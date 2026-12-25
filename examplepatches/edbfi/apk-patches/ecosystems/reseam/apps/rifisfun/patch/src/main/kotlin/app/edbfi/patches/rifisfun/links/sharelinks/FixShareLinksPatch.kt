// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.sharelinks

import app.edbfi.behaviour.app.AppMethod
import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.ShareLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.patch
import app.reseam.patch.points

private fun created(activity: AppMethod) = activity.target().points("super.onCreate") {
    invoke(Opcode.INVOKE_SUPER) { name("onCreate"); params("android.os.Bundle") }
}.single()

val fixShareLinks = patch(RifPatchStrings.sharelinks) {
    description(RifPatchStrings.sharelinksDescription)
    compatibleWith(rifIsFun)
    execute {
        // The link is the opener's first parameter, and its context the ninth.
        RifMembers.OPEN_LINK.target().before {
            whenTrue(ShareLinks.open(param(0), param(8))) { returnVoid() }
        }
        RifMembers.OPEN_INTENT.target().before {
            whenTrue(ShareLinks.forward(thisObject)) { returnVoid() }
        }
        created(RifMembers.USER_LINK_CREATED).after {
            whenTrue(ShareLinks.forward(thisObject)) { returnVoid() }
        }
        created(RifMembers.ROUTER_CREATED).after {
            // The router stays open while the share link resolves, and opens the result through itself.
            whenTrue(ShareLinks.resolve(thisObject, call(RifMembers.USER_AGENT.target()))) { returnVoid() }
        }
    }
}
