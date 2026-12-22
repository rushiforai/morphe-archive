// SPDX-License-Identifier: AGPL-3.0-or-later
// Named like every patch's fingerprint file, however many it holds.
@file:Suppress("ktlint:standard:filename")

package app.edbfi.patches.rifisfun.misc.fixmedialinks

import app.edbfi.patches.shared.hasFlags
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** rif's Reddit video metadata, which it reads from the API's `reddit_video` with LoganSquare. */
internal const val REDDIT_VIDEO = "Lcom/andrewshu/android/reddit/things/objects/ThreadMediaRedditVideo;"

/**
 * The Reddit video cache's key: `https://v.redd.it/<id>` for a v.redd.it, `/video/<id>` or `/link/…/video/<id>` link.
 * It logs the links it can't read.
 */
internal object VideoKeyFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Bad reddit video URL: %s", "https://v.redd.it/"),
    custom = { method, _ -> method.hasFlags(AccessFlags.PRIVATE) },
)

/**
 * The cache's lookup, which every Reddit video player, both link paths and downloads call first: the metadata kept
 * under the link's key, else null, and the player asks Reddit's API.
 */
internal class CachedVideoFingerprint(cache: String) :
    Fingerprint(
        definingClass = cache,
        isStatic = false,
        returnType = REDDIT_VIDEO,
        parameters = listOf("Ljava/lang/String;"),
    )

/**
 * The two Reddit video players' setup, for v.redd.it and `/link/…/video/…` links, which are alike but for their names:
 * `h(link, …, context, player)` takes the cache's video, or starts the app's lookup through Reddit's API, which calls
 * the player back when it has the video.
 */
internal class VideoHostFingerprint(cache: String) :
    Fingerprint(
        isStatic = false,
        returnType = "V",
        parameters = listOf("Landroid/net/Uri;", "Landroid/net/Uri;", "Landroid/content/Context;", "L"),
        custom = { method, _ ->
            method.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference.let { it is MethodReference && it.definingClass == cache && it.returnType == REDDIT_VIDEO }
            } == true
        },
    )
