package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.patch.patch
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed

@Suppress("unused")
val profileTabsPatch = patch(
    name = "Customize profile and Search tabs",
    description = "Lets you reorder or hide profile and Search tabs, stay on your active tab when searching a profile, and allow empty searches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(recoveryCorePatch, profileTabsCorePatch)

    executeNamed("Customize profile and Search tabs") {
        installProfileSearchTab()
        installSearchTabSnap()
        installQuerylessSearch()
        enablePatch("profileTabs")
    }
}
