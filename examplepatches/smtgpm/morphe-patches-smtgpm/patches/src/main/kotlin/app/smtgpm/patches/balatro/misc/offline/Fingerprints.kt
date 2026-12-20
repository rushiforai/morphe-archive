/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.misc.offline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * `PlayGamesInitProvider.onCreate`: the Play Games SDK starts itself from this content provider,
 * right after this message, by calling its (obfuscated) `PlayGamesSdk.initialize(Context)`.
 */
internal object PlayGamesInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/games/provider/PlayGamesInitProvider;",
    returnType = "Z",
    filters = listOf(string("No Context available. Please manually invoke PlayGamesSdk.initialize().")),
)
