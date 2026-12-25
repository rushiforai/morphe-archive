// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.extension.syncforreddit.bindings.ImageServer
import app.edbfi.patches.shared.target
import app.reseam.patch.ExtMethod
import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.points

private val imageClientBuild = SyncMembers.IMAGE_CLIENT.target().points("Build the image client") {
    invokeVirtual { owner("okhttp3.OkHttpClient\$Builder"); name("build") }
}.single().captureArgumentAs("builder", 0)

/**
 * Adds a part to Sync's image client: [addTo] is a static `(OkHttpClient$Builder)V` that adds it to the builder, just
 * before the client is built. Both branches of the DNS-over-HTTPS setting land there. Each part answers some of the image
 * server links Sync sends, `https://ap.syncforreddit.com/image?url=<link>`, and passes the rest on, in any order.
 */
internal fun addToImageClient(addTo: ExtMethod) = imageClientBuild.before { call(addTo, capture("builder")) }

/**
 * Adds `ImageServer` after every other part. It fails the image server links none of them answered: that server refuses
 * them, and the links people scroll past never leave the phone.
 */
val imageClient = patch {
    compatibleWith(syncForReddit)
    afterDependents { addToImageClient(ImageServer.addTo) }
}
