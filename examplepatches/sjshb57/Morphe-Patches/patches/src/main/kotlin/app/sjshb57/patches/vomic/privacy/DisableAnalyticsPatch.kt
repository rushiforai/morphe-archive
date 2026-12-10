package app.sjshb57.patches.vomic.privacy

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.removeFlutterPlugins

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable Analytics",
    description = "Disables the Umeng Flutter plugin.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Privacy")
    execute {
        removeFlutterPlugins("fl_umeng")
    }
}
