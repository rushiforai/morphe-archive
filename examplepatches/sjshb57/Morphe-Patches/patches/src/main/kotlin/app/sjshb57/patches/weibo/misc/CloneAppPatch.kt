package app.sjshb57.patches.weibo.misc

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.misc.clone.renameCloneManifest
import app.sjshb57.patches.shared.misc.clone.renameClonePackageStrings

private const val ORIGINAL_PACKAGE = "com.weico.international"
private const val CLONE_PACKAGE = "com.sina.weibo"

@Suppress("unused")
val cloneWeiboAppPatch = patch(
    name = "Clone App",
    description = "Changes the installation package, matching DEX strings, and required manifest identifiers.",
    default = false
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Misc")

    finalize {
        renameCloneManifest(ORIGINAL_PACKAGE, CLONE_PACKAGE)
        renameClonePackageStrings(ORIGINAL_PACKAGE, CLONE_PACKAGE)
    }
}
