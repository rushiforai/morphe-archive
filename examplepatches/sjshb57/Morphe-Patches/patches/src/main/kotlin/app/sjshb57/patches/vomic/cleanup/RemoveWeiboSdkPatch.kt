package app.sjshb57.patches.vomic.cleanup

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.vomic.removeFlutterPlugins

@Suppress("unused")
val removeWeiboSdkPatch = patch(
    name = "Disable Weibo Integration",
    description = "Disables the Weibo Flutter plugin. Weibo login and sharing may be unavailable.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Cleanup")
    execute {
        removeFlutterPlugins("weibo_kit")
    }
}
