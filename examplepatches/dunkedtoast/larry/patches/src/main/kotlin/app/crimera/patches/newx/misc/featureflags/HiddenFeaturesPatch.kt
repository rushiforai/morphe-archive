package app.crimera.patches.newx.misc.featureflags

import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.patch

/** The extension's HiddenFeatures class ties each setting to X's own switches. */
@Suppress("unused")
val hiddenFeaturesPatch =
    patch(
        name = "NewX: Hidden features",
        description = "Adds options for features that are finished in X but switched off: keep the screen on while reading, " +
            "undo and redo in the composer, and profile tabs that stay visible.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(featureFlagPatch)

        newXToggle(
            id = "newx.timeline.keep_screen_on",
            category = Categories.TIMELINE,
            strings = settingStrings("piko_newx_keep_screen_on_title", summary = "piko_newx_keep_screen_on_summary"),
            order = 200,
            defaultValue = true,
            rebootApp = true,
        )
        newXToggle(
            id = "newx.post_actions_media.composer_undo",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_composer_undo_title", summary = "piko_newx_composer_undo_summary"),
            order = 200,
            defaultValue = true,
            rebootApp = true,
        )
        newXToggle(
            id = "newx.navigation.sticky_profile_tabs",
            category = Categories.NAVIGATION,
            strings = settingStrings("piko_newx_sticky_profile_tabs_title", summary = "piko_newx_sticky_profile_tabs_summary"),
            order = 210,
            defaultValue = true,
            rebootApp = true,
        )
    }
