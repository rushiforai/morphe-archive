// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.medialinks

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.MediaLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.opcode
import app.reseam.patch.field
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.replace

val fixMediaLinks = patch(RifPatchStrings.medialinks) {
    description(RifPatchStrings.medialinksDescription)
    compatibleWith(rifIsFun)
    execute {
        // Before rif classifies the link. Its order beside Fix share links' hook doesn't matter: a media link's path is
        // /media or /link/…, never a share link's.
        RifMembers.OPEN_LINK.target().before { param(0).assign(MediaLinks.unwrap(param(0))) }
        val cachedVideo = RifMembers.CACHED_VIDEO.target()
        // A video the cache made up goes to the extension before the player keeps it: the extension reads its playlist
        // off the main thread, to tell a GIF without sound, then calls the player back as rif's lookup does.
        RifMembers.SET_UP_VIDEO.map { setup ->
            setup.target().points("rif Reddit video player's cached video") {
                calls(cachedVideo)
                then { opcode(Opcode.MOVE_RESULT_OBJECT) }
            }.single().captureAs("video", RifMembers.REDDIT_VIDEO)
        }.forEach { point ->
            point.after {
                whenTrue(MediaLinks.describe(capture("video"), param(3))) { returnVoid() }
            }
        }
        MediaLinks.reload.implement {
            val loaded = RifMembers.VIDEO_LOADED.target()
            param(0).cast(loaded.owner).call(loaded)
            returnVoid()
        }
        // rif looks a video up through Reddit's API, which finds no video embedded in a comment. The cache answers a
        // Reddit video link it holds nothing for with the video's playlists instead; a listing's post still leaves its
        // own metadata. The extension gets the link too: rif keys any link with a /video/<n> path, on any host. The
        // replacement does all the lookup did: key the link, read the map, get the key's entry and return it.
        cachedVideo.replace {
            returnValue(MediaLinks.cachedVideo(
                thisObject.field(RifMembers.VIDEO_CACHE.target()), thisObject.call(RifMembers.VIDEO_KEY.target(), param(0)), param(0),
            ))
        }
    }
}
