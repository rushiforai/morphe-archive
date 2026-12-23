// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.api.fixgalleries

import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.syncforreddit.declaredIn
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private const val SOURCE = "OAuthGalleryRequest.java"

/** Builds the gallery request's URL, which must still ask the endpoint the extension moves to the post's page. */
internal object GalleryUrlFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("https://oauth.reddit.com/api/info.json?id=t3_"),
    custom = declaredIn(SOURCE) { it.hasFlags(AccessFlags.STATIC) },
)

/** Reads the gallery and makes its cache entry, from the response of the request or of the cache. */
internal object GalleryParserFingerprint : Fingerprint(
    name = "parseNetworkResponse",
    returnType = "Lcom/android/volley/Response;",
    parameters = listOf("Lcom/android/volley/NetworkResponse;"),
    strings = listOf("media_metadata", "gallery_data", "Could not load gallery"),
    custom = declaredIn(SOURCE),
)
