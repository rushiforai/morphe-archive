package app.d0nj.patches.firefox

import app.d0nj.patches.firefox.Constants.COMPATIBILITY_FIREFOX
import app.d0nj.patches.shared.elementByName
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption

private const val DEFAULT_APP_NAME = "Firefox"

@Suppress("unused")
val customAppNamePatch = resourcePatch(
    name = "Custom app name",
    description = "Changes the label on your device. Does not change the app package or release channel.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    val appNameOption = stringOption(
        key = "appName",
        default = DEFAULT_APP_NAME,
        title = "App name",
        description = "Name shown under the icon.",
        required = true,
    )

    execute {
        document("res/values/strings.xml").use { strings ->
            strings.elementByName("app_name").textContent = appNameOption.value!!
        }
    }
}
