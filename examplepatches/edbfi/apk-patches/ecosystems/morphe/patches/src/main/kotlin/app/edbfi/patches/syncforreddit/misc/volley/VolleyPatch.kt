// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.volley

import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.callee
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.prototype
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.extension.extensionPatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode

/** Gives the extension the client Volley sends Sync's requests with, for the patches whose code sends its own. */
internal val volleyPatch =
    patch {
        dependsOn(extensionPatch)

        execute {
            // performRequest asks Sync's helper for its client just before it sends.
            val performRequest = PerformRequestFingerprint.matchSingle().originalMethod
            val getter = performRequest.callee("client getter", Opcode.INVOKE_STATIC) { it.prototype == "()Lokhttp3/OkHttpClient;" }

            fillStandIn(
                "$EXTENSION/Volley;->client()Lokhttp3/OkHttpClient;",
                locals = 1,
                """
                    invoke-static { }, ${getter.smali()}
                    move-result-object v0
                    return-object v0
                """,
            ).apply()
        }
    }

/**
 * Lets the static `answer(Request)` of the extension class [className] answer the Volley requests it owns before the
 * app sends them, failures included. It returns null for every other request, which goes on as before.
 */
internal fun answerRequests(className: String): Edit {
    val answer = "$EXTENSION/$className;->answer(Lcom/android/volley/Request;)Lcom/android/volley/NetworkResponse;"
    return PerformRequestFingerprint.matchSingle().method.insert(
        0,
        """
            invoke-static/range { p1 .. p1 }, $answer
            move-result-object v0
            if-eqz v0, :original
            return-object v0
        """,
        locals = 1,
    )
}
