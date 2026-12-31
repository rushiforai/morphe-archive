package dev.jason.gboardpatches.patches.shared

internal object PatchBuildInfo {
    /** Shown as "Patch Version" on Gboard's About page; keep in step with `gradle.properties`. */
    const val VERSION = "2.0.2"
    /** Debug builds may use debug-only labels and icon tinting. */
    const val DEBUG = false
}
