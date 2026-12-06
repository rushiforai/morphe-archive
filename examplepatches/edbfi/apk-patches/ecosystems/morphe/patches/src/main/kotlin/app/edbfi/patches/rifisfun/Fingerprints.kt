// SPDX-License-Identifier: AGPL-3.0-or-later
// Named like every patch's fingerprint file, however many it holds.
@file:Suppress("ktlint:standard:filename")

package app.edbfi.patches.rifisfun

import app.edbfi.patches.shared.hasFlags
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

// R8 renamed the class and the method, so these match on a literal and a signature.

/** The class that builds the app's OkHttp clients, whose cache directory is `okhttp_cache`. */
internal object OkHttpClientFactoryFingerprint : Fingerprint(
    strings = listOf("okhttp_cache"),
)

/**
 * The User-Agent of every request the app sends, `reddit is fun (Android) <version>` from a string resource. It sits
 * in the class that builds the app's OkHttp clients.
 */
internal object UserAgentFingerprint : Fingerprint(
    classFingerprint = OkHttpClientFactoryFingerprint,
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = "Landroid/content/Context;", name = "getString", parameters = listOf("I", "[Ljava/lang/Object;"))),
    custom = { method, _ -> method.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
)
