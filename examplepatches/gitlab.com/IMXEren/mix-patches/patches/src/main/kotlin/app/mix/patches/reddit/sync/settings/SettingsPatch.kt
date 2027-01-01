/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.settings

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.fragmentActivityPatch
import app.morphe.patcher.patch.patch

internal val settingsPatch = patch {
    dependsOn(sharedExtensionPatch, settingsResourcePatch, fragmentActivityPatch)

    execute {
        installSettingsUi()
        installSettingsDeepLinkFix()
        installMorpheBackupAndReset()
    }
}
