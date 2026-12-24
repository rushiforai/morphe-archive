// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.fixmorecomments

import app.edbfi.patches.shared.hasFlags
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val THREAD = "Lcom/andrewshu/android/reddit/things/objects/ThreadThing;"
private const val RESPONSE = "Lcom/andrewshu/android/reddit/comments/more/MoreCommentsResponse;"

/** The more-comments loader, R8-renamed, builds its form from the thread: `link_id`, `id`, `api_type`, `children`, `sort`. */
internal object MoreCommentsFormFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/util/ArrayList;",
    strings = listOf("link_id", "id", "api_type", "children", "sort"),
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == THREAD },
)

internal class MoreCommentsConstructorFingerprint(loader: String) :
    Fingerprint(
        definingClass = loader,
        name = "<init>",
    )

/** The loader's parser, which reads the reply as `MoreCommentsResponse`, a kept JSON model. */
internal class MoreCommentsParserFingerprint(loader: String) :
    Fingerprint(
        definingClass = loader,
        returnType = "Ljava/util/List;",
        parameters = listOf("Ljava/io/InputStream;"),
        custom = { method, _ -> method.implementation?.instructions?.any { it.getReference<TypeReference>()?.type == RESPONSE } == true },
    )

/**
 * The request loader's hook that adds the token to each request its engine builds, retries included. It takes the
 * OkHttp request, the token and the URI after the engine moved it to oauth.reddit.com. A loader may override it.
 */
internal class RequestHeadersFingerprint(requestLoader: String) :
    Fingerprint(
        definingClass = requestLoader,
        returnType = "V",
        parameters = listOf("L", "L", "Ljava/lang/String;", "Landroid/net/Uri;"),
        custom = { method, _ -> method.hasFlags(AccessFlags.PROTECTED) },
    )

/** AndroidX's `AsyncTaskLoader.isLoadInBackgroundCanceled()`, R8-renamed: rif cancels a load without interrupting it. */
internal class LoadCanceledFingerprint(asyncLoader: String) :
    Fingerprint(
        definingClass = asyncLoader,
        returnType = "Z",
        parameters = listOf(),
        custom = { method, _ -> method.hasFlags(AccessFlags.PUBLIC) },
    )
