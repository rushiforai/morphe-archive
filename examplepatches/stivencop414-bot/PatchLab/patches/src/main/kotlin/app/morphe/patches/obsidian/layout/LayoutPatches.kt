package app.morphe.patches.obsidian.layout

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideCommercialPromotionsPatch = patch(
    name = "Hide commercial promotions",
    description = "Hides Sync, Publish, and Catalyst promotional banners and upsell links while preserving legitimate account and service management.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("hide_commercial_promotions") }
}

@Suppress("unused")
val customAmoledThemePatch = patch(
    name = "Custom AMOLED theme",
    description = "Applies a true #000000 AMOLED dark theme across editor, menus, modals, settings, and Android system bars with customizable accent color.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("custom_amoled_theme") }
}

@Suppress("unused")
val advancedMobileLayoutPatch = patch(
    name = "Advanced mobile layout",
    description = "Adds configurable mobile editor density (compact/default/spacious), panel spacing, and quick workspace layout controls.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("advanced_mobile_layout") }
}

@Suppress("unused")
val forceTabletLayoutPatch = patch(
    name = "Force tablet layout",
    description = "Overrides Obsidian's responsive tablet breakpoint before app boot so multi-pane sidebars, backlinks, and properties panels can run on phones and large displays.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("force_tablet_layout") }
}

@Suppress("unused")
val customNavigationBarPatch = patch(
    name = "Custom navigation bar",
    description = "Adds customizable PatchLab quick actions and navigation controls to Obsidian's mobile navigation bar.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("custom_navigation_bar") }
}
