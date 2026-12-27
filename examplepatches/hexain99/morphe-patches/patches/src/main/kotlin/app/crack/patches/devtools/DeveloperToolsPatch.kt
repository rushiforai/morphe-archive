package app.crack.patches.devtools

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Shows Crack's own developer tools in Settings, whose Storybook opens the design system's example
 * screens.
 */
@Suppress("unused")
val developerToolsPatch = patch(
    name = "Show developer tools",
    description = "Adds the internal \"개발자 도구\" menu and Storybook to Settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Developer")

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("developer-tools")
    }
}
