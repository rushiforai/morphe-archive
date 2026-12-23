package io.github.slyakotdev.patches.logicgames.theme

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.logicgames.shared.Constants.COMPATIBILITY_LOGICGAMES_FAMILY

@Suppress("unused")
val trueBlackOledPatch = patch(
    name = "True black OLED",
    description = "Uses pure black (#000000) as the window background instead of the Holo " +
        "theme gradient, so pages that do not paint their own background (such as the " +
        "first-launch info page) are fully black on OLED screens. The main and board " +
        "pages already use pure black from the app's dark theme.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            application.setAttribute(
                "android:theme",
                "@android:style/Theme.Black.NoTitleBar.Fullscreen",
            )
        }
    }
}
