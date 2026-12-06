// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.redgifs

import app.edbfi.extension.syncforreddit.redgifs.bindings.RedgifsNetwork
import app.edbfi.extension.syncforreddit.redgifs.bindings.RedgifsPlayer
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.VOLLEY_REQUEST
import app.edbfi.patches.syncforreddit.performRequest
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val FACTORY = "Lcom/google/android/exoplayer2/upstream/DataSource\$Factory;"

/** Sync's three Volley requests to Redgifs, each of which must still hold the URL the extension answers. */
private val redgifsRequests = mapOf(
    "OAuthRedgifTokenRequest.java" to "https://api.redgifs.com/v2/oauth/client",
    "GrabIpRequest.java" to "https://api.redgifs.com/info",
    "GrabRedgifRequest.java" to "https://api.redgifs.com/v2/gifs/",
).map { (source, url) ->
    method("Sync Redgifs request to $url") {
        strings(url)
        custom { classDef.sourceFile == source }
    }
}

/** Enhanced autoplay, which must still play Redgifs through the URL the extension resolves. */
private val autoplayUrl = method("Sync Enhanced autoplay Redgifs URL") {
    strings("https://ap.syncforreddit.com/image?url=redgifs-")
    custom { classDef.sourceFile == "SimpleExoPlayerTextureView.java" }
}

/** `ExoplayerFactorySingleton`'s constructor builds the video sources every player in the app reads from. */
private val videoSources = klass("Sync ExoPlayer factory singleton") {
    sourceFile("ExoplayerFactorySingleton.java")
}.method("<init>") { params() }

/** The cached source's network source, as it is set. */
private val cachedUpstream = videoSources.points("Set the cached video source's upstream") {
    invokeVirtual { name("setUpstreamDataSourceFactory"); params(FACTORY) }
}.single().captureArgumentAs("upstream", 1, FACTORY)

/** The plain source, as it is stored. */
private val plainSource = videoSources.points("Store the plain video source") {
    opcode(Opcode.IPUT_OBJECT)
    field { type(FACTORY) }
}.single().captureArgumentAs("plain", 1, FACTORY)

val fixRedgifs = patch(SyncPatchStrings.fixRedgifs) {
    description(SyncPatchStrings.fixRedgifsDescription)
    compatibleWith(syncForReddit)

    execute {
        redgifsRequests.forEach { it.method }
        autoplayUrl.method
        performRequest.method
        cachedUpstream.instruction
        plainSource.instruction

        // Sync's Redgifs requests are answered before Volley sends them, failures included, so its client
        // credentials, its address lookup and the User-Agent it sends to Reddit never reach Redgifs.
        performRequest.before {
            val url = param(0).callVirtual(VOLLEY_REQUEST, "getUrl", "()Ljava/lang/String;")
            val answer = RedgifsNetwork.answer(url)
            whenNotNull(answer) { returnValue(answer) }
        }
        // Enhanced autoplay sends Redgifs videos to its developer's image server. Both of Sync's video sources, the
        // cached one and the plain one, get a resolver in front of their network source.
        cachedUpstream.before { capture("upstream").assign(RedgifsPlayer.wrap(capture("upstream"))) }
        plainSource.before { capture("plain").assign(RedgifsPlayer.wrap(capture("plain"))) }
    }
}
