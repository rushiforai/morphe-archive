package io.github.slyakotdev.patches.cbcgem.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.indexOfCall
import io.github.slyakotdev.patches.cbcgem.shared.isTopLevel
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.registerAt
import io.github.slyakotdev.patches.cbcgem.shared.takes

@Suppress("unused")
val developerMenuPatch = patch(
    name = "Unlock the developer menu",
    description = "Opens CBC Gem's hidden developer menu when you tap the version number at the bottom of " +
        "the settings. For the curious: some of its tools clear settings, sign you out, switch servers or " +
        "crash the app on purpose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CBCGEM)
    dependsOn(appCodePatch)

    execute {
        // Only this check, in the settings screen's constructor. The app-wide flag behind it would also
        // replace Google Play billing with a mock and select a different Cast receiver.
        methodFrom("OttSettingsViewModel.kt", "the settings screen") {
            name == "<init>" && definingClass.isTopLevel && args.size > 5
        }.apply {
            val result = indexOfCall("the developer check") { returnType == "Z" && takes() } + 1
            replaceInstruction(result, "const/4 v${registerAt(result)}, 0x1")
        }
    }
}
