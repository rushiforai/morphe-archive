package app.sjshb57.patches.vomic.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.removeFlutterPlugins

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable Ads",
    description = "Disables the Pangle Flutter advertising plugin.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Ads")
    execute {
        removeFlutterPlugins("unionad_android")
    }
}
