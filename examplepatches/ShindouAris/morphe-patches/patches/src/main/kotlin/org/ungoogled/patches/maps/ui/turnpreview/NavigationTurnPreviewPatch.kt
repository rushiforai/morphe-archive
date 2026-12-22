package org.ungoogled.patches.maps.ui.turnpreview

import app.morphe.patcher.patch.bytecodePatch
import org.ungoogled.patches.maps.ui.activityContextHookPatch
import org.ungoogled.patches.maps.ui.customization.customizationScreenPatch
import org.ungoogled.patches.maps.ui.markPatched
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

@Suppress("unused")
val navigationTurnPreviewPatch = bytecodePatch(
    name = "Navigation turn preview",
    description = "Replaces the phone navigation turn banner with a compact turn-preview card (without street names) " +
        "showing ahead junction geometry and distance, while keeping the next-step pill and native lane guidance. " +
        "Two styles are selectable under Customization > UI: an offline junction diagram (V1, default) and a 2D " +
        "heading-up map snapshot (V2, loads online map tiles via Maps' proxy setting if configured and falls back " +
        "to V1 when offline). Long-press the card, pill, lane strip, or stock banner to temporarily switch back " +
        "and forth for the current trip. Off by default: switch it on on the Customization screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, customizationScreenPatch, navigationGuidanceHookPatch)

    execute {
        markPatched("turnPreviewPatched")
    }
}
