// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.api.fixgalleries

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val URI = "Landroid/net/Uri;"
private const val GALLERY_PACKAGE = "Lcom/andrewshu/android/reddit/browser/redditgallery"
private const val INPUT_STREAM = "Ljava/io/InputStream;"

// R8 renamed the loaders, so they are found by their URLs' literals and the JSON model classes R8 kept.

/** The gallery viewer's loader, which takes the ID of the gallery's post. */
internal object GalleryLoaderFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("com.andrewshu.android.reddit.KEY_GALLERY_ID", "Missing gallery ID"),
)

/** The gallery loader's `/api/info.json` URL for the post `t3_<id>`. */
internal class GalleryUrlFingerprint(loader: String) :
    Fingerprint(
        definingClass = loader,
        returnType = URI,
        parameters = listOf("Ljava/lang/String;"),
        strings = listOf("t3", "id"),
    )

/** The gallery reply's parser, which reads it as a listing of the post. */
internal object GalleryParserFingerprint : Fingerprint(
    returnType = "$GALLERY_PACKAGE/GalleryThreadThing;",
    parameters = listOf(INPUT_STREAM),
    custom = { method, _ ->
        method.implementation?.instructions?.any { it.getReference<TypeReference>()?.type == "$GALLERY_PACKAGE/GalleryInfoApiListingWrapper;" } == true
    },
)

/** The inline Reddit video request's `/api/info.json` URL for the post in a `/link/<id>/video/` link. */
internal object VideoUrlFingerprint : Fingerprint(
    returnType = URI,
    parameters = listOf(URI),
    strings = listOf("link", "video", "api", "info.json", "t3", "id"),
)

/** The inline Reddit video reply's parser, which looks for the video in the post's `media_metadata`. */
internal class VideoParserFingerprint(request: String) :
    Fingerprint(
        definingClass = request,
        returnType = "Lcom/andrewshu/android/reddit/things/objects/ThreadMediaRedditVideo;",
        parameters = listOf(INPUT_STREAM),
    )

/**
 * The `/api/info.json` URL of the loader of things by name: for a post opened from a link, a post you edited and the
 * reply screen's lock check. Replying to a comment asks for the comment and its post together, which the post's page
 * can't answer, so the extension leaves that request alone.
 */
internal object ThingsUrlFingerprint : Fingerprint(
    returnType = URI,
    parameters = listOf("[Ljava/lang/String;"),
    strings = listOf(",", "id"),
)

/** The parser of the things' reply. */
internal class ThingsParserFingerprint(loader: String) :
    Fingerprint(
        definingClass = loader,
        returnType = "Ljava/util/List;",
        parameters = listOf(INPUT_STREAM),
    )
