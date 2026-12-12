package patches.universal.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

/**
 * No-ops every void overload matched by [fingerprint], with a single-method
 * fallback. Init and show-ad methods only need their own parameter slots for
 * a leading return-void, so no register expansion is required.
 */
internal fun BytecodePatchContext.killVoidFingerprint(fingerprint: Fingerprint): Int {
    val matches: List<Match> = try {
        with(this) { fingerprint.matchAll() }
    } catch (_: Exception) {
        emptyList()
    }
    var patched = 0
    for (match in matches) {
        val method = match.method
        if (method.implementation == null || method.returnType != "V") continue
        try {
            method.addInstructions(0, "return-void")
            patched++
        } catch (_: Exception) {
        }
    }
    if (patched > 0) return patched
    val single = try {
        fingerprint.methodOrNull
    } catch (_: Exception) {
        null
    }
    if (single?.implementation != null && single.returnType == "V") {
        try {
            single.addInstructions(0, "return-void")
            return 1
        } catch (_: Exception) {
        }
    }
    return 0
}
