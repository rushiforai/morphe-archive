// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit

import app.reseam.patch.klass
import app.reseam.patch.method

internal const val VOLLEY_REQUEST = "com.android.volley.Request"
internal const val VOLLEY_RESPONSE = "com.android.volley.NetworkResponse"

/** Volley, which Sync bundles with its class names kept, sends every API, Redgifs and Imgur request from here. */
internal val performRequest = klass("com.android.volley.toolbox.BasicNetwork").method("performRequest") {
    params(VOLLEY_REQUEST)
    returns(VOLLEY_RESPONSE)
}
