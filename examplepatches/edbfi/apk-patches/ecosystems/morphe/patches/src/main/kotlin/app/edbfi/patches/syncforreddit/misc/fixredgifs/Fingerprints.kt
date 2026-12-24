// SPDX-License-Identifier: AGPL-3.0-or-later
// Named like every patch's fingerprint file, however many it holds.
@file:Suppress("ktlint:standard:filename")

package app.edbfi.patches.syncforreddit.misc.fixredgifs

import app.edbfi.behaviour.syncforreddit.media.MediaLiteral
import app.edbfi.patches.syncforreddit.declaredIn
import app.edbfi.patches.syncforreddit.mediaFingerprints
import app.morphe.patcher.Fingerprint

internal val redgifsRequestFingerprints = mediaFingerprints(MediaLiteral.REDGIFS)

/** `ExoplayerFactorySingleton`'s constructor builds the video sources every player in the app reads from. */
internal object VideoSourcesFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(),
    custom = declaredIn("ExoplayerFactorySingleton.java"),
)
