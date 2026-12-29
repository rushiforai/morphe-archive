// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.api.random

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.extension.rifisfun.bindings.RandomFeed
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.edbfi.patches.shared.target
import app.reseam.patch.before
import app.reseam.patch.patch

val fixRandom = patch(RifPatchStrings.random) {
    description(RifPatchStrings.randomDescription)
    compatibleWith(rifIsFun)

    execute {
        // rif keeps the URI it asked for, so a refresh asks for another subreddit.
        RifMembers.LOADER_HEADERS.target().before { RandomFeed.redirect(param(1), param(2), param(3)) }
        RandomFeed.userAgent.implement { returnValue(call(RifMembers.USER_AGENT.target())) }
        RandomFeed.setUrl.implement {
            val setUrl = RifMembers.SET_URL.target()
            param(0).cast(setUrl.owner).call(setUrl, param(1))
            returnVoid()
        }
    }
}
