package io.github.kubkain.patches.rutube.backgroundplayback

import app.morphe.patcher.Fingerprint

/**
 * The check that decides whether background playback is available.
 *
 * In 31.14.2 it is
 * `ru/rutube/player/plugin/rutube/backgroundplayback/presentation/a0;->i()Z`. It folds
 * together *two* conditions, which is why forcing the subscription flag on its own did
 * not do the job:
 *
 *  1. a use case that reads a boolean from a preferences object (the user-facing
 *     toggle), and
 *  2. the subscription flag for the account, taken from a state flow.
 *
 * The class name is minified but the package is not, so the package does the
 * anchoring. It is the sole no-argument boolean method in that package, and that alone
 * makes the match unambiguous without any instruction filters.
 */
object BackgroundPlaybackAvailableFingerprint : Fingerprint(
    definingClass = "ru/rutube/player/plugin/rutube/backgroundplayback/presentation/",
    returnType = "Z",
    parameters = emptyList(),
)
