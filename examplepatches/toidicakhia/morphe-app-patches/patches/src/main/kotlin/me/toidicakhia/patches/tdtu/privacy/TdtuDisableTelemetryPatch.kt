package me.toidicakhia.patches.tdtu.privacy

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.patchLibAppHex
import me.toidicakhia.patches.tdtu.patchLibAppHexAcrossAbis
import me.toidicakhia.patches.tdtu.patchLibAppHexFile
import java.io.File

// Plain text (55 ASCII bytes each): RFC 2606 .invalid domain preserves Dart AOT snapshot layout.
internal const val ACTIVITY_LOG_ENDPOINT = "https://mobile-api.tdtu.edu.vn/TDT/ActivityLog/WriteLog"
internal const val BLOCKED_ACTIVITY_LOG_ENDPOINT = "https://blocked.invalid/tdtu/activity-log-blocked-00000"

private val PATTERN_BYTES = ACTIVITY_LOG_ENDPOINT.toByteArray(Charsets.US_ASCII)
private val REPLACEMENT_BYTES = BLOCKED_ACTIVITY_LOG_ENDPOINT.toByteArray(Charsets.US_ASCII)

internal fun patchTelemetryInLibApp(file: File, entryPath: String) =
    patchLibAppHexFile(file, entryPath, PATTERN_BYTES, REPLACEMENT_BYTES, "ActivityLog telemetry endpoint")

internal fun patchTelemetryAcrossAbis(resolveFile: (String) -> File): Int =
    patchLibAppHexAcrossAbis(
        patternBytes = PATTERN_BYTES,
        replacementBytes = REPLACEMENT_BYTES,
        label = "ActivityLog telemetry endpoint",
        requirePresent = true,
        resolveFile = resolveFile,
    )

@Suppress("unused")
val tdtuDisableTelemetryPatch = patch(
    name = "Disable activity telemetry",
    description = "Blocks client usage telemetry uploads (ActivityLog/WriteLog) inside libapp.so. Requires a merged APK or arm64-v8a split containing libapp.so.",
    default = false,
) {
    compatibleWith(TDTU_COMPATIBILITY)

    execute {
        patchLibAppHex(
            patternBytes = PATTERN_BYTES,
            replacementBytes = REPLACEMENT_BYTES,
            label = "ActivityLog telemetry endpoint",
            requirePresent = true,
        )
    }
}
