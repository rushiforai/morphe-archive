/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.gms

import app.morphe.patcher.Fingerprint
import dev.hyzor.patches.imdb.shared.Constants.IMDB_APPLICATION

/** `IMDbApplication.onCreate()V` — the place to tell the user when Morphe MicroG is missing. */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = IMDB_APPLICATION,
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)
