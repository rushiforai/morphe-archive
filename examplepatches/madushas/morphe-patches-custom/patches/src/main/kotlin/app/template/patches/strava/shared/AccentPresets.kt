package app.template.patches.strava.shared

/**
 * Accent presets: label → internal value. Static presets rewrite the brand
 * family hexes (base tables + v31 overlays so every consumer — including
 * Compose screens that qualify other tables — picks them up). "Material You"
 * points the same entries at the bundled Material Components dynamic palette
 * (m3_sys_color_dynamic_*), which Android 12+ resolves to the wallpaper.
 */
internal val ACCENT_PRESETS = linkedMapOf(
    "Strava orange" to "FC5200",
    "Material You (Android 12+)" to "MATERIAL_YOU",
    "Blue" to "2F80ED",
    "Green" to "27AE60",
    "Purple" to "9B51E0",
    "Pink" to "E91E63",
    "Teal" to "00897B",
    "Red" to "D32F2F",
    "Mono" to "607D8B",
)

/**
 * Resolved accent preset label, published by the resource patch's execute and
 * consumed by the bytecode patch (`extraSettingsPatch` dependsOn it, so this is
 * always set first). Null only if the resource patch did not run.
 */
internal var morpheAccentSelection: String? = null

// Resolved share-overlay unlock switch (build-time option, resource patch).
internal var morpheUnlockShareOverlays: Boolean = false

// DEBUG-only: export + unlock the SuperUserTools console (read by the
// bytecode patch from the suConsoleExport option).
internal var morpheSuConsole: Boolean = false

/** Reset per-run Strava settings globals so values never leak between apps/runs. */
internal fun resetStravaSettingsState() {
    morpheAccentSelection = null
    morpheUnlockShareOverlays = false
    morpheSuConsole = false
}
