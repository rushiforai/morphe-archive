package app.danielthemaniel.patches.campfire

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val EXT = "Lapp/danielthemaniel/patches/campfire/extension/AccountSwitcher;"

/**
 * Keeps multiple Campfire accounts signed in on the device. Long-press the profile avatar in the
 * tab bar, or use the "Switch account" button under Add Friends, to switch or add an account
 * (added accounts sign in through the app's normal login screen). Implemented in the injected page
 * script (see AccountSwitcher), so it also works on OTA web bundles.
 */
@Suppress("unused")
val accountSwitcherPatch = patch(
    name = "Account switcher",
    description = "Keeps multiple accounts signed in. Long-press your profile picture in the tab bar, " +
        "or use the button under Add Friends, to switch accounts or add another.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMPFIRE)
    dependsOn(sharedPermissionFixPatch, campfireExtensionPatch)

    execute {
        mutableClassDefBy(JS_INJECTOR).methods.firstOrNull {
            it.name == "getScriptString" && it.parameterTypes.isEmpty() && it.returnType == STRING
        }.orScriptStringNotFound()
            .filterReturns("$EXT->appendScript($STRING)$STRING")
    }
}
