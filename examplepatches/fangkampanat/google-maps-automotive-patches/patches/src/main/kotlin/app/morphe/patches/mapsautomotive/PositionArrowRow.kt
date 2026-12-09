package app.morphe.patches.mapsautomotive

import app.morphe.patcher.patch.BytecodePatchContext

// The "Position and arrow" row in Maps' Settings (PositionArrow): one row for the switches of Smooth arrow, Tunnel
// arrow, Tunnel rhythm, Position priority and Location in the background, added once by whichever of them is included.

internal const val POSITION_ARROW_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/PositionArrow;"

internal fun BytecodePatchContext.addPositionArrowRow() {
    requireExtensionMethod(POSITION_ARROW_CLASS, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
    requireExtensionMethod(POSITION_ARROW_CLASS, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
    requireExtensionMethod(
        POSITION_ARROW_CLASS, "getSettingsAction",
        listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;",
    )
    if (POSITION_ARROW_CLASS !in IncludedFeatures.settingsRows) IncludedFeatures.settingsRows += POSITION_ARROW_CLASS
}
