// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.returnIf
import app.morphe.patcher.patch.patch

/** Gives the extension the client Volley sends Sync's requests with, for the patches whose code sends its own. */
internal val volleyPatch =
    patch {
        dependsOn(extensionPatch)

        execute { fillStandIn(facade("Volley").method("client"), SyncMembers.API_CLIENT) }
    }

/**
 * Lets the static `answer(Request)` of the extension class [className] answer the Volley requests it owns before the
 * app sends them, failures included. It returns null for every other request, which goes on as before.
 */
internal fun answerRequests(className: String) {
    val answer = facade(className)["answer"]
    SyncMembers.PERFORM_REQUEST.mutable().returnIf(0, locals = 1, "invoke-static/range { p1 .. p1 }, $answer")
}
