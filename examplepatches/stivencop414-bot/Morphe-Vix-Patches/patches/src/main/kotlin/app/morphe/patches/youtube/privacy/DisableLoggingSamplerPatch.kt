package app.morphe.patches.youtube.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

internal const val LOG_SAMPLER_DESCRIPTOR = "Lcom/google/android/libraries/youtube/logging/sampling/LogSamplerImpl;"

/**
 * `LogSamplerImpl.a()Z` reports whether the native log sampler was configured.
 *
 * Observed in 21.46.524: returns the field `a:Z`, which the constructor sets to `false` and the
 * server config callback sets to `true` after `configureLogSampler([B)V`. When it is `false`,
 * callers fall back to their own sampling instead of the server-configured native sampler.
 *
 * `d()V` is not a flush: it calls `nativeDisableCoordination(2)`. It is left alone, because
 * returning early from it kept logging coordination enabled.
 */
internal object LogSamplerEnabledFingerprint : Fingerprint(
    definingClass = LOG_SAMPLER_DESCRIPTOR,
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val disableLoggingSamplerPatch = patch(
    name = "Disable logging sampler",
    description = "Makes YouTube treat its server-configured native log sampler as unconfigured, so the " +
        "server cannot tune which events are sampled.",
    default = false,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        LogSamplerEnabledFingerprint.method.returnEarly(false)
    }
}