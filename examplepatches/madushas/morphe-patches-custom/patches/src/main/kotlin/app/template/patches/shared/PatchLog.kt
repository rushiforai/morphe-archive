package app.template.patches.shared

/**
 * Single patch-time diagnostic logger.
 *
 * Patch execution runs inside the patcher's JVM; these messages are serialized
 * into the patcher's patch log, never into the patched app. Keeping every
 * diagnostic behind these two functions makes it possible to route, prefix,
 * test or silence them in one place instead of scattering raw `println` calls
 * across ~40 files.
 */
internal fun patchLog(message: Any?) {
    println("[morphe] $message")
}

internal fun patchLogError(message: Any?) {
    System.err.println("[morphe] $message")
}
