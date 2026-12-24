// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.redgifs

import app.edbfi.behaviour.syncforreddit.media.MediaLiteral
import app.edbfi.extension.syncforreddit.bindings.Redgifs
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.media.mediaMethods
import app.edbfi.patches.syncforreddit.syncForReddit
import app.edbfi.patches.syncforreddit.volley
import app.reseam.patch.before
import app.reseam.patch.dex.Opcode
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.points

private const val FACTORY = "Lcom/google/android/exoplayer2/upstream/DataSource\$Factory;"

private val redgifsRequests = mediaMethods(MediaLiteral.REDGIFS)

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
    dependsOn(volley)

    execute {
        redgifsRequests.forEach { it.method }

        // Sync's Redgifs requests are answered before Volley sends them, failures included, so its client
        // credentials, its address lookup and the User-Agent it sends to Reddit never reach Redgifs.
        answerRequests(Redgifs.answer)
        // Enhanced autoplay sends Redgifs videos to its developer's image server. Both of Sync's video sources, the
        // cached one and the plain one, get a resolver in front of their network source.
        cachedUpstream.before { capture("upstream").assign(Redgifs.autoplay(capture("upstream"))) }
        plainSource.before { capture("plain").assign(Redgifs.autoplay(capture("plain"))) }
    }
}
