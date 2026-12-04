// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.medialinks

import app.edbfi.extension.rifisfun.medialinks.bindings.MediaLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.method
import app.reseam.patch.patch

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

val fixMediaLinks = patch(RifPatchStrings.fixMediaLinks) {
    description(RifPatchStrings.fixMediaLinksDescription)
    compatibleWith(rifIsFun)
    execute {
        // Before rif classifies the link. Its order beside Fix share links' hook doesn't matter: a media link's path is
        // /media, never a share link's.
        openLink.before { param(0).assign(MediaLinks.unwrap(param(0))) }
    }
}
