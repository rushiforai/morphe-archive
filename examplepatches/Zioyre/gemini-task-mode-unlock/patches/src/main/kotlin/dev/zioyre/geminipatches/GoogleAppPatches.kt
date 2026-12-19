package dev.zioyre.geminipatches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Forces AGSA's Remy/Task-mode feature-gate checks to pass.
 *
 * In Google app 17.82.15.ve.arm64 the Gemini Chat/Task switcher and Task mode UI are gated by
 * `Lbgrb;`, which fetches a server-provided user feature-gate list and exposes:
 *   - `i()Z` — whether the current Remy mode is allowed (used across Robin UI/navigation)
 *   - `g(List, bgqq)Z` — the underlying allowlist check
 *   - `h()Z` — inverted "Remy convergence enabled" gate used to initialize `k` state
 *
 * Patching these three methods makes the Task mode UI available even when the Google app is
 * served from a region whose feature-gate list omits Task mode.
 */
@Suppress("unused")
val unlockTaskModeRegionGatePatch = bytecodePatch(
    name = "Unlock Task Mode Region Gate",
    description = "Forces the Google app's Remy/Task-mode feature-gate checks to pass so the Chat/Task switcher and Task mode UI appear even when Google withholds the regional feature gates.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE_APP)

    execute {
        val cls = mutableClassDefBy("Lbgrb;")
        val i = cls.methods.singleOrNull {
            it.name == "i" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("Could not locate Lbgrb;->i()Z")
        val g = cls.methods.singleOrNull {
            it.name == "g" && it.parameterTypes.size == 2 && it.returnType == "Z"
        } ?: throw PatchException("Could not locate Lbgrb;->g(List, bgqq)Z")
        val h = cls.methods.singleOrNull {
            it.name == "h" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("Could not locate Lbgrb;->h()Z")

        GoogleAppHooks.forceTrueReturn(i)
        GoogleAppHooks.forceTrueReturn(g)
        GoogleAppHooks.forceFalseReturn(h)
    }
}
