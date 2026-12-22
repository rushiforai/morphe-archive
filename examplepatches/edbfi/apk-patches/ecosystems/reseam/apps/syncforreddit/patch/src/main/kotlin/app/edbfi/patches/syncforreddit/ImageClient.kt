// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit

import app.edbfi.extension.syncforreddit.imageserver.bindings.ImageServer
import app.reseam.patch.ExtMethod
import app.reseam.patch.RunList
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val CLIENT = "okhttp3.OkHttpClient"
private const val BUILDER = "okhttp3.OkHttpClient\$Builder"

/**
 * What patches add to Sync's image client, in the order its interceptors run: after Sync's own, which sets the
 * User-Agent it sends Reddit, and before the network. Each answers some of the image server links Sync sends,
 * `https://ap.syncforreddit.com/image?url=<link>`, and passes the rest on: [imageClient] fails what none answered.
 */
internal enum class ImageClientPart {
    /** Fix Tenor previews: Tenor links. */
    TENOR,

    /** Enable Sync Ultra: website previews, every other https link but Gfycat's. */
    WEBSITE_PREVIEWS,
}

private val parts = RunList<Pair<ImageClientPart, ExtMethod>>()

/** Adds [part] to Sync's image client: [addTo] is a static `(OkHttpClient$Builder)V` that adds it to the builder. */
internal fun addToImageClient(part: ImageClientPart, addTo: ExtMethod) = parts.add(part to addTo)

// Glide's client, which loads every preview: Sync builds it once, with DNS over HTTPS when that setting is on.
private val imageClientMethod = method("Sync image client") {
    // Its interceptors share the source file; only the helper itself sets up DNS over HTTPS.
    inClass(klass("Sync OkHttp helper") {
        sourceFile("OkHttpHelper.java")
        strings("https://dns.google/dns-query")
    })
    flags(AccessFlags.PUBLIC or AccessFlags.STATIC)
    params()
    returns(CLIENT)
    calls { owner(BUILDER); name("build"); params(); returns(CLIENT) }
}

private val imageClientBuild = imageClientMethod.points("Build the image client") {
    invokeVirtual { owner(BUILDER); name("build"); params(); returns(CLIENT) }
}.single().captureArgumentAs("builder", 0)

/**
 * Adds the parts patches register with [addToImageClient] to Sync's image client, in [ImageClientPart]'s order, just
 * before it is built, then `ImageServer`, which fails the image server links none of them answered: that server
 * refuses them, and the links people scroll past never leave the phone. `ImageServer` is added whenever a patch
 * depends on this one, even one that adds no part: Fix Imgur relies on it to fail an album preview without a cover.
 * Both branches of the DNS-over-HTTPS setting land on the build call, so both reach them.
 */
val imageClient = patch {
    compatibleWith(syncForReddit)

    execute { imageClientBuild.index }

    afterDependents {
        val added = parts.values.sortedBy { it.first }
        check(added.map { it.first }.distinct().size == added.size) { "Image client parts added twice: ${added.map { it.first }}" }
        imageClientBuild.before {
            val builder = capture("builder")
            added.forEach { (_, addTo) -> call(addTo, builder) }
            call(ImageServer.addTo, builder)
        }
    }
}
