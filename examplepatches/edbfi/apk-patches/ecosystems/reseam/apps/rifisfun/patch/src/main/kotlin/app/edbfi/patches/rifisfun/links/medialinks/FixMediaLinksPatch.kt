// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.medialinks

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.MediaLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.addMethod
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.patch

val fixMediaLinks = patch(RifPatchStrings.medialinks) {
    description(RifPatchStrings.medialinksDescription)
    compatibleWith(rifIsFun)
    execute {
        // Before rif classifies the link. Its order beside Fix share links' hook doesn't matter: a media link's path is
        // /media or /link/…, never a share link's.
        RifMembers.OPEN_LINK.target().before { param(0).assign(MediaLinks.unwrap(param(0))) }
        // rif looks a video up through Reddit's API, which finds no video embedded in a comment. The extension answers its
        // two lookups, for v.redd.it and /link/…/video/… links, from the video's DASH playlist instead, on the same
        // background thread. Any other link goes on to Reddit.
        val background = RifMembers.TASK_BACKGROUND.target()
        for (parse in listOf(RifMembers.PARSE_HOSTED_VIDEO, RifMembers.PARSE_VIDEO)) {
            val task = klass(parse.target().owner)
            check(task.classDef.method(background.name, background.proto) == null) { "rif's lookup of a video already has its own background method" }
            task.addMethod(background.name, background.proto, accessFlags = AccessFlags.PROTECTED or AccessFlags.VARARGS) {
                val link = if (parse == RifMembers.PARSE_VIDEO) thisObject.field(RifMembers.VIDEO_LINK.target()) else thisObject.call(RifMembers.TASK_URI.target())
                val video = MediaLinks.load(link)
                whenNotNull(video) { returnValue(video) }
                returnValue(thisObject.callSuper(background.owner, background.name, background.proto, param(0)))
            }
        }
    }
}
