// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.youtube

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.behaviour.rifisfun.app.RifUrls
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.patch
import app.reseam.patch.points

val fixYouTubePlayer = patch(RifPatchStrings.youtube) {
    description(RifPatchStrings.youtubeDescription)
    compatibleWith(rifIsFun)

    execute {
        // The one origin is the player's `origin` var and the base URL, and so the Referer, of its page.
        RifMembers.YOUTUBE_OPTIONS.target().points("default YouTube origin") { string(RifUrls.STOCK_YOUTUBE_ORIGIN) }.single()
            .captureAs("origin", Type.String)
            .after { capture("origin").assign(string(RifUrls.YOUTUBE_ORIGIN)) }
    }
}
