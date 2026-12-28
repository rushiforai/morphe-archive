package app.schweizerle.patches.beeper.clone

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEREAL

private const val DEFAULT_SUFFIX = " Liquid"

@Suppress("unused")
val changeAppNamePatch = patch(
    name = "Change app name",
    description = "Changes the name shown in the launcher, so a patched clone can be told apart from the original.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BEEPER, COMPATIBILITY_BEREAL)

    val appName by stringOption(
        key = "appName",
        default = "",
        title = "App name",
        description = "Name of the app in the launcher. Empty: the original name plus \" Liquid\".",
        required = false,
    )

    execute {
        resourceXml("res/values/strings.xml").use { strings ->
            val label = strings.resource("app_name")
            label.text = appName?.takeIf { it.isNotBlank() }
                ?: (label.text.trimEnd('.') + DEFAULT_SUFFIX)
        }
    }
}
