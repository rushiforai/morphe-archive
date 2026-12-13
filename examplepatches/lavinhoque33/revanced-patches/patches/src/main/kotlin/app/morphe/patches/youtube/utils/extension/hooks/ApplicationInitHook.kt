package app.morphe.patches.youtube.utils.extension.hooks

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.extension.extensionHook

/**
 * Hooks the context when the app is launched as a regular application (and is not an embedded video playback).
 *
 * Matches the process names that onCreate of the base Application class checks, and not the
 * "Application.onCreate" trace string: 21.49 moved the trace code into a method of a class that is not a Context.
 */
// Extension context is the Application itself.
internal val applicationInitHook = extensionHook(
    fingerprint = Fingerprint(
        name = "onCreate",
        returnType = "V",
        parameters = listOf(),
        strings = listOf(":leakcanary", ":primes_lifeboat"),
    )
)
