package app.morphe.patches.youtube.layout

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.ads.installLithoComponentFilter
import app.morphe.patches.youtube.settings.PATCHLAB_PREFS_DESCRIPTOR
import app.morphe.patches.youtube.settings.patchLabSettingsPatch

@Suppress("unused")
val customFilterPatch = patch(
    name = "Custom filter",
    description = "Hides the components whose path contains a text entered in PatchLab settings, " +
        "under Custom filters (one text a line). Hides nothing until a text is entered.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        installLithoComponentFilter(
            helperMethodName = "patchlab_filterCustomComponent",
            predicateDescriptor = PATCHLAB_PREFS_DESCRIPTOR,
            predicateMethodName = "matchesCustomFilter",
            enabledCheckDescriptor = PATCHLAB_PREFS_DESCRIPTOR,
            enabledCheckMethodName = "hasCustomFilters",
        )
    }
}
