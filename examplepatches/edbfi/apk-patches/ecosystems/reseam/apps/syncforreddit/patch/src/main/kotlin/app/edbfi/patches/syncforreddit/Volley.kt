// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit

import app.edbfi.extension.syncforreddit.volley.bindings.Volley
import app.reseam.patch.ExtMethod
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

internal const val VOLLEY_REQUEST = "com.android.volley.Request"
internal const val VOLLEY_RESPONSE = "com.android.volley.NetworkResponse"

/** Volley, which Sync bundles with its class names kept, sends every API, Redgifs and Imgur request from here. */
internal val performRequest = klass("com.android.volley.toolbox.BasicNetwork").method("performRequest") {
    params(VOLLEY_REQUEST)
    returns(VOLLEY_RESPONSE)
}

/** The client Volley sends Sync's requests with, from Sync's helper, which follows the DNS over HTTPS setting. */
private val clientGetter = performRequest.points("Get the Volley HTTP client") {
    invokeStatic { params(); returns("okhttp3.OkHttpClient") }
}.single().callee()

/** Gives the extension that client, for the patches whose answers send requests of their own. */
val volley = patch {
    compatibleWith(syncForReddit)

    execute {
        clientGetter.method
        Volley.client.implement { returnValue(call(clientGetter)) }
    }
}

/**
 * Lets [answer], a static `(Request)NetworkResponse`, answer the Volley requests it owns before Sync sends them, failures
 * included. It returns null for every other request, which goes on as before.
 */
internal fun answerRequests(answer: ExtMethod) = performRequest.before {
    val response = call(answer, param(0))
    whenNotNull(response) { returnValue(response) }
}
