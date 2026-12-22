// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.links.sharelinks

import app.edbfi.extension.syncforreddit.sharelinks.bindings.ShareLinks
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"

/** Sync's link router, which every link Sync opens passes through. The link is its fourth parameter. */
internal val routeLink = method("Sync link router") {
    strings("Opening link: ", "Was shortened")
    returns("Z")
    param(0, CONTEXT)
    param(3, STRING)
    paramCount(10)
}

private val openLink = method("Sync link router entry point") {
    params(CONTEXT, STRING)
    returns("Z")
    calls(routeLink)
}

private val accountSingleton = klass("Sync account singleton") {
    sourceFile("AccountSingleton.java")
    strings("Logged out")
}

// The User-Agent Sync sends Reddit, which Spoof client makes return its option. Found through the headers Sync sends
// Reddit, since Spoof client replaces its body.
private val userAgent = method("Sync Reddit request headers") {
    inClass(accountSingleton)
    flags(AccessFlags.STATIC)
    params()
    returns("java.util.HashMap")
    strings("User-Agent")
}.points("Sync Reddit User-Agent") {
    invokeStatic { owner(accountSingleton.descriptor); params(); returns(Type.String) }
}.single().callee()

val fixShareLinks = patch(SyncPatchStrings.fixShareLinks) {
    description(SyncPatchStrings.fixShareLinksDescription)
    compatibleWith(syncForReddit)

    execute {
        routeLink.method
        openLink.method
        userAgent.method
        ShareLinks.openResolved.implement {
            call(openLink, param(0), param(1))
            returnVoid()
        }
        routeLink.before {
            // The share link is requested with the User-Agent Sync sends Reddit, Spoof client's when it is applied.
            whenTrue(ShareLinks.resolve(param(0), param(3), call(userAgent))) {
                returnTrue()
            }
        }
    }
}
