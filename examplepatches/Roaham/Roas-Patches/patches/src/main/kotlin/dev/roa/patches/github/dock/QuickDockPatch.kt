package dev.roa.patches.github.dock

import app.morphe.patcher.patch.patch
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

@Suppress("unused")
val quickDockPatch = patch(
    name = "TUI Quick Dock",
    description = "Optional floating [gh+] quick dock overlay (disabled by default; all features are natively integrated into GitHub's Explore, Repository/File menus, and Settings).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        addSetting("roa_dock_enabled")
    }
}
