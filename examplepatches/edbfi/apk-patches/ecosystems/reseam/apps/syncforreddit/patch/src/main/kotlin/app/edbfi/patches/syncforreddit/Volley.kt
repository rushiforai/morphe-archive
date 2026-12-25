// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.Volley
import app.edbfi.patches.shared.target
import app.reseam.patch.ExtMethod
import app.reseam.patch.before
import app.reseam.patch.patch

/** Gives the extension the client Volley sends Sync's requests with, for the patches whose answers send their own. */
val volley = patch {
    compatibleWith(syncForReddit)

    execute {
        Volley.client.implement { returnValue(call(SyncMembers.API_CLIENT.target())) }
    }
}

/**
 * Lets [answer], a static `(Request)NetworkResponse`, answer the Volley requests it owns before Sync sends them, failures
 * included. It returns null for every other request, which goes on as before.
 */
internal fun answerRequests(answer: ExtMethod) = SyncMembers.PERFORM_REQUEST.target().before {
    val response = call(answer, param(0))
    whenNotNull(response) { returnValue(response) }
}
