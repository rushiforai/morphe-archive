package app.template.patches.liner

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import app.template.patches.shared.HERMES_BUNDLE_PATH
import app.template.patches.shared.hermesApply

// Same-length (45-byte) unique URL literal in Liner 26.45.0's Hermes bundle. The JS
// Amplitude SDK posts here through XHRTransport; pointing it at RFC 6761 .invalid
// fails fast without changing string-table offsets.
internal const val LINER_AMPLITUDE_UPLOAD_URL =
    "https://event-hub.liner.com/amplitude2-server"
internal const val LINER_AMPLITUDE_BLOCKED_URL =
    "https://analytics.invalid/0000000000000000000"

/**
 * Blocks Liner's JavaScript-side Amplitude uploader with a static Hermes string rewrite.
 * Native telemetry hooks remain runtime-switchable; this rewrite is static (Pause or the
 * settings toggle cannot restore it) and is opt-in until device-verified.
 */
@Suppress("unused")
val linerBlockJsAnalyticsPatch = patch(
    name = "Block JavaScript analytics upload",
    description = "Statically redirects Liner's JavaScript Amplitude analytics upload URL to " +
        "an .invalid endpoint inside the Hermes bundle. This is a client-side privacy trade-off " +
        "and a static change (cannot be undone by Pause or the runtime telemetry switch); keep " +
        "it off unless you want all Amplitude JS uploads blocked.",
    default = false,
) {
    compatibleWith(LINER_COMPATIBILITY)

    execute {
        hermesApply(
            setOf(
                LINER_AMPLITUDE_UPLOAD_URL.toByteArray(Charsets.UTF_8) to
                    LINER_AMPLITUDE_BLOCKED_URL.toByteArray(Charsets.UTF_8),
            ),
            "$HERMES_BUNDLE_PATH (Liner Amplitude uploader)",
        )
    }
}
