package app.crimera.patches.newx.misc.updates

import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.patch

/** The settings screen looks for updates itself, so this patch only adds the setting that allows it. */
@Suppress("unused")
val updateNoticePatch =
    patch(
        name = "NewX: Update notice",
        description = "Shows a line in the settings when a newer version of Larry is out. Looks on GitHub at most once a day, " +
            "and only when you open the settings.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.advanced.update_notice",
            category = Categories.ADVANCED,
            strings = settingStrings("piko_newx_update_notice_title", summary = "piko_newx_update_notice_summary"),
            order = 50,
            defaultValue = true,
        )
    }
