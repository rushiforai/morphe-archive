package app.southstar21.util

/*
 * Optional hooks: parts a patch leaves out when an app build doesn't have what they hook, so the
 * rest of the patch still applies. Each one prints its outcome as one line,
 *
 *   HOOK <patch>/<hook>: ok
 *   HOOK <patch>/<hook>: missing (<why>)
 *
 * which the verify workflow compares with the outcomes expected for each supported build
 * (.github/hooks), so a hook that stops matching fails the check instead of going unnoticed.
 * Patch and hook names hold no colon, and a hook's name stays the same across builds.
 */

/** Prints the outcome of the optional hook [hook] of [patch]. */
fun reportHook(patch: String, hook: String, found: Boolean, why: String? = null) {
    val reason = why?.lineSequence()?.firstOrNull()?.takeIf { it.isNotBlank() }
    val outcome = if (found) "ok" else "missing" + (reason?.let { " ($it)" } ?: "")
    println("HOOK $patch/$hook: $outcome")
}

/**
 * Runs the optional hook [hook] of [patch] and reports it: missing when [block] throws, which
 * the patch then goes on without. Returns what [block] returned, or null when it threw.
 */
inline fun <T> optionalHook(patch: String, hook: String, block: () -> T): T? = try {
    block().also { reportHook(patch, hook, true) }
} catch (e: Exception) {
    reportHook(patch, hook, false, e.message ?: e.toString())
    null
}

/** Reports the optional hook [hook] of [patch] as found when this isn't null. Returns this. */
fun <T> T?.reportedAsHook(patch: String, hook: String): T? = also { reportHook(patch, hook, it != null) }
