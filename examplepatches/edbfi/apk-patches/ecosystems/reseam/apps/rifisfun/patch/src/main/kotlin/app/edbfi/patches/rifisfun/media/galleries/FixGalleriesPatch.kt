// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.media.galleries

import app.edbfi.extension.rifisfun.galleries.bindings.GalleryPages
import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.ClassTarget
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val URI = "android.net.Uri"
private const val INPUT_STREAM = "java.io.InputStream"

private val galleryLoader = klass("rif Reddit gallery loader") {
    strings("com.andrewshu.android.reddit.KEY_GALLERY_ID", "Missing gallery ID")
}

private val galleryUrl = method("rif gallery lookup") {
    inClass(galleryLoader)
    params(Type.String)
    returns(URI)
    strings("t3", "id")
}

private val videoUrl = method("rif inline Reddit video lookup") {
    params(URI)
    returns(URI)
    strings("link", "video", "api", "info.json", "id", "t3")
}

private val galleryParser = method("Parse Reddit gallery listing") {
    params(INPUT_STREAM)
    returns("com.andrewshu.android.reddit.browser.redditgallery.GalleryThreadThing")
    calls { owner("com.andrewshu.android.reddit.browser.redditgallery.GalleryInfoApiListingWrapper") }
}

private val galleryBody = galleryParser.points("Gallery listing body") {
    invokeStatic {
        owner("com.bluelinelabs.logansquare.LoganSquare")
        name("parse")
        params(INPUT_STREAM, "java.lang.Class")
    }
}.single().captureArgumentAs("body", 0)

private val videoParser = method("Parse Reddit inline video listing") {
    params(INPUT_STREAM)
    returns("com.andrewshu.android.reddit.things.objects.ThreadMediaRedditVideo")
    strings("media_metadata")
}

private val galleryTask = classTarget("rif gallery request") { galleryParser.method.classDef }
private val videoTask = classTarget("rif inline video request") { videoParser.method.classDef }

// The URI a request loader was made with, in their obfuscated common superclass: its one protected final getter
// of a Uri.
private fun loaderUri(task: ClassTarget, name: String) = method(name) {
    inClass(task, inherited = true)
    flags(AccessFlags.PROTECTED or AccessFlags.FINAL)
    params()
    returns(URI)
}

private val galleryRequestUri = loaderUri(galleryTask, "rif gallery request URI")
private val videoRequestUri = loaderUri(videoTask, "rif inline video request URI")

// One loader asks /api/info.json for things by name: for a post opened from a link, a post you edited and the reply
// screen's lock check. Reddit refuses it (403), and rif then also drops the account's token, asks for a new one and
// sends the request again. Replying to a comment asks for the comment and its post together, which the post's page
// can't answer, so that request stays.
private val thingsUrl = method("rif lookup of things by name") {
    params("[Ljava/lang/String;")
    returns(URI)
    strings(",", "id")
}
private val thingsLoader = classTarget("rif loader of things by name") { thingsUrl.method.classDef }
private val requestLoader = classTarget("rif request loader") {
    klass(checkNotNull(thingsLoader.classDef.superclass)).classDef
}

private val thingsParser = method("Parse things by name") {
    inClass(thingsLoader)
    params(INPUT_STREAM)
    returns("java.util.List")
}

private val requestLoaderConstructor = method("rif request loader constructor") {
    inClass(requestLoader)
    name("<init>")
    params("android.content.Context", URI, "java.util.List", Type.Boolean)
}
private val thingsRequestUri = requestLoaderConstructor.field("rif request loader URI") {
    owner(requestLoader.descriptor)
    type(URI)
}

val fixGalleries = patch(RifPatchStrings.fixGalleries) {
    description(RifPatchStrings.fixGalleriesDescription)
    compatibleWith(rifIsFun)

    execute {
        galleryUrl.method
        videoUrl.method
        galleryBody.index
        videoParser.method
        thingsUrl.method
        thingsParser.method
        thingsRequestUri.ref
        check(videoParser.owner == videoUrl.owner) { "Expected rif's inline video URL and parser in one request class" }
        check(galleryRequestUri.descriptor == videoRequestUri.descriptor) {
            "Expected rif's gallery and inline video requests to share one URI getter"
        }

        galleryUrl.after { result.assign(GalleryPages.pageUri(result)) }
        videoUrl.after { result.assign(GalleryPages.pageUri(result)) }
        galleryBody.before {
            capture("body").assign(GalleryPages.galleryListing(capture("body"), thisObject.call(galleryRequestUri)))
        }
        videoParser.before { param(0).assign(GalleryPages.listing(param(0), thisObject.call(videoRequestUri))) }
        thingsUrl.after { result.assign(GalleryPages.pageUri(result)) }
        thingsParser.before { param(0).assign(GalleryPages.thingsListing(param(0), thisObject.field(thingsRequestUri))) }
    }
}
