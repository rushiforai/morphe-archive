// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.volley

import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/** Volley, which Sync bundles with its class names kept, sends every API, Redgifs and Imgur request from here. */
internal object PerformRequestFingerprint : Fingerprint(
    definingClass = "Lcom/android/volley/toolbox/BasicNetwork;",
    name = "performRequest",
    returnType = "Lcom/android/volley/NetworkResponse;",
    parameters = listOf("Lcom/android/volley/Request;"),
)

/** The extension's stand-in for the client Volley sends with. */
internal object ClientFingerprint : Fingerprint(
    definingClass = "$EXTENSION/VolleyHook;",
    name = "client",
    returnType = "Lokhttp3/OkHttpClient;",
    parameters = listOf(),
    custom = { method, _ -> method.hasFlags(AccessFlags.STATIC) },
)
