// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.links.sharelinks

import app.edbfi.extension.rifisfun.bindings.ShareLinks
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.api.spoofclient.userAgent
import app.edbfi.patches.rifisfun.links.medialinks.openLink
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.MethodTarget
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val PACKAGE = "com.andrewshu.android.reddit"

/** `MainActivity`'s method that opens the link of the intent it was started with. */
private val dispatchIncoming = method("dispatch incoming Reddit link") {
    inClass(klass("$PACKAGE.MainActivity"))
    strings("reddit url type %s")
    params()
    returns(Type.Void)
    calls { owner("android.content.Intent"); name("getData") }
}

private fun onCreate(activity: String): MethodTarget = method("$activity.onCreate") {
    inClass(klass("$PACKAGE.intentfilter.$activity"))
    name("onCreate")
    params("android.os.Bundle")
    returns(Type.Void)
}

private fun created(activity: String) = onCreate(activity).points("$activity's super.onCreate") {
    invoke(Opcode.INVOKE_SUPER) { name("onCreate"); params("android.os.Bundle") }
}.single()

// The activity that takes /u/ and /user/ links from other apps.
private val userPathCreated = created("UserPathDummyActivity")

// The invisible activity that routes a Reddit URL to the activity for its type.
private val routerCreated = created("RedditMailClickDummyActivity")

val fixShareLinks = patch(RifPatchStrings.fixShareLinks) {
    description(RifPatchStrings.fixShareLinksDescription)
    compatibleWith(rifIsFun)
    execute {
        // The link is the opener's first parameter, and its context the ninth.
        openLink.before {
            whenTrue(ShareLinks.open(param(0), param(8))) { returnVoid() }
        }
        dispatchIncoming.before {
            whenTrue(ShareLinks.forward(thisObject)) { returnVoid() }
        }
        userPathCreated.after {
            whenTrue(ShareLinks.forward(thisObject)) { returnVoid() }
        }
        routerCreated.after {
            // The router stays open while the share link resolves, and opens the result through itself.
            whenTrue(ShareLinks.resolve(thisObject, call(userAgent))) { returnVoid() }
        }
    }
}
