// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.medialinks

import app.edbfi.extension.rifisfun.medialinks.bindings.MediaLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.fieldRef
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.opcode
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.replace
import app.reseam.patch.types.MethodRef

private const val REDDIT_VIDEO = "com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo"
private const val URI = "android.net.Uri"

/** rif's in-app link opener; the link is its first parameter. Fix share links hooks it as well. */
internal val openLink = method("open in-app link") {
    flags(AccessFlags.STATIC)
    paramCount(10)
    param(0, Type.String)
    param(1, Type.String)
    param(3, Type.String)
    param(4, Type.String)
    param(5, Type.Boolean)
    param(6, "com.andrewshu.android.reddit.ads.WhitelistStatus")
    param(7, "androidx.fragment.app.FragmentManager")
    param(8, "android.content.Context")
    returns(Type.Void)
}

/** rif's cache of Reddit video metadata, which every Reddit video player, both link paths and downloads read first. */
private val videoCache = klass("rif Reddit video cache") {
    strings("Bad reddit video URL: %s", "https://v.redd.it/")
}

/** The cache's key: `https://v.redd.it/<id>` for a v.redd.it, `/video/<id>` or `/link/…/video/<id>` link. */
private val videoKey = method("rif Reddit video cache key") {
    inClass(videoCache)
    flags(AccessFlags.PRIVATE)
    params(Type.String)
    returns(Type.String)
    strings("Bad reddit video URL: %s")
}

/** The cache's lookup: the metadata kept under the link's key, else null, and the player asks Reddit's API. */
private val cachedVideo = method("rif cached Reddit video") {
    inClass(videoCache)
    params(Type.String)
    returns(REDDIT_VIDEO)
    calls(videoKey)
    calls { owner("java.util.HashMap"); name("get") }
}

private val cache = cachedVideo.field("rif Reddit video cache map") {
    owner(videoCache.descriptor)
    type("java.util.HashMap")
}

/**
 * rif's two Reddit video players' setup, for v.redd.it and `/link/…/video/…` links, alike but for their names:
 * `h(link, …, context, player)` keeps the cache's video, or starts rif's lookup through Reddit's API, which calls the
 * player back once it has the video.
 */
private val videoHosts = methods("rif Reddit video player setup") {
    paramCount(4)
    param(0, URI)
    param(1, URI)
    param(2, "android.content.Context")
    returns(Type.Void)
    calls(cachedVideo)
}

private val keptVideos = videoHosts.points("rif Reddit video player's cached video") {
    calls(cachedVideo)
    then { opcode(Opcode.MOVE_RESULT_OBJECT) }
}

private val playerCallbacks = videoHosts.points("rif Reddit video player's callback once its video is in") {
    invokeInterface { params(); returns(Type.Void) }
}

/** The setup each player had in rif's tested version, which the hooks below rely on. */
private val HOST_SETUP = listOf(
    Opcode.IGET_OBJECT,
    Opcode.IF_NEZ,
    Opcode.INVOKE_STATIC,
    Opcode.MOVE_RESULT_OBJECT,
    Opcode.INVOKE_VIRTUAL,
    Opcode.MOVE_RESULT_OBJECT,
    Opcode.INVOKE_VIRTUAL,
    Opcode.MOVE_RESULT_OBJECT,
    Opcode.IPUT_OBJECT,
    Opcode.IGET_OBJECT,
    Opcode.IF_NEZ,
    Opcode.NEW_INSTANCE,
    Opcode.INVOKE_DIRECT,
    Opcode.INVOKE_STATIC,
    Opcode.GOTO,
    Opcode.INVOKE_INTERFACE,
    Opcode.RETURN_VOID,
)

val fixMediaLinks = patch(RifPatchStrings.fixMediaLinks) {
    description(RifPatchStrings.fixMediaLinksDescription)
    compatibleWith(rifIsFun)
    execute {
        openLink.method
        videoKey.method
        // The replacement does all the lookup did: key the link, read the map, get the key's entry and return it.
        val lookup = cachedVideo.method.instructions
        check(
            lookup.map { it.opcode } == listOf(
                Opcode.INVOKE_DIRECT,
                Opcode.MOVE_RESULT_OBJECT,
                Opcode.IGET_OBJECT,
                Opcode.INVOKE_VIRTUAL,
                Opcode.MOVE_RESULT_OBJECT,
                Opcode.CHECK_CAST,
                Opcode.RETURN_OBJECT,
            ) &&
                lookup[0].methodRef == videoKey.ref &&
                lookup[2].fieldRef == cache.ref &&
                lookup[3].methodRef == MethodRef("Ljava/util/HashMap;", "get", "(Ljava/lang/Object;)Ljava/lang/Object;")
        ) { "rif's Reddit video cache lookup does more than return the link's cached entry." }
        val hosts = videoHosts.all
        check(hosts.size == 2 && hosts.all { host -> host.method.instructions.map { it.opcode } == HOST_SETUP }) {
            "Expected rif's two Reddit video players to set up as in its tested version."
        }
        val kept = keptVideos.all
        val callbacks = playerCallbacks.all
        val oneCallback = callbacks.map { it.instruction.methodRef }.distinct().size == 1
        check(kept.size == 2 && callbacks.size == 2 && oneCallback) {
            "Expected each Reddit video player to keep one cached video and to call one callback."
        }
        val reload = callbacks.first().callee("rif Reddit video player's callback")
        check(hosts.all { it.method.parameterTypes.getOrNull(3) == reload.owner }) {
            "Expected rif's Reddit video players to call back the player they're given."
        }
        // Points resolve when first read: resolve each now, before the first edit.
        val videos = kept.map { it.captureAs("video", REDDIT_VIDEO) }
        videos.forEach { it.index }
        // Before rif classifies the link. Its order beside Fix share links' hook doesn't matter: a media link's path is
        // /media or /link/…, never a share link's.
        openLink.before { param(0).assign(MediaLinks.unwrap(param(0))) }
        // rif looks a video up through Reddit's API, which finds no video embedded in a comment. The cache answers a
        // Reddit video link it holds nothing for with the video's playlists instead; a listing's post still leaves its
        // own metadata. The extension gets the link too: rif keys any link with a /video/<n> path, on any host.
        cachedVideo.replace {
            returnValue(MediaLinks.cachedVideo(thisObject.field(cache), thisObject.call(videoKey, param(0)), param(0)))
        }
        // A video the cache made up goes to the extension before the player keeps it: the extension reads its playlist
        // off the main thread, to tell a GIF without sound, then calls the player back as rif's lookup does.
        MediaLinks.reload.implement {
            param(0).cast(reload.owner).call(reload)
            returnVoid()
        }
        videos.forEach { point ->
            point.after {
                whenTrue(MediaLinks.describe(capture("video"), param(3))) { returnVoid() }
            }
        }
    }
}
