package app.crimera.patches.newx.misc.grok

import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.misc.featureflags.setNewXFeatureFlagsWhenEnabled
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.patch

private const val HIDE_GROK_SETTING = "newx.content.hide_grok_everywhere"

private val GROK_UI_FLAGS =
    listOf(
        "grok_android_analyze_timelines_enabled",
        "grok_android_analyze_long_press_menu_enabled",
        "grok_edit_with_grok_button_under_post_preview_enabled",
        "grok_edit_with_grok_button_under_post_focal_enabled",
        "grok_android_imagine_cta_enabled",
        "grok_android_imagine_create_your_own_enabled",
        "grok_android_imagine_edit_image",
        "grok_android_imagine_cta_profile_enabled",
        "grok_android_grok_bot_post_cta_xchat_enabled",
        "grok_android_grok_bot_reply_cta_xchat_enabled",
        "grok_bot_send_to_bot_enabled",
        "grok_bot_share_sheet_enabled",
        "grok_mobile_post_composer_is_enabled",
        "grok_mobile_post_composer_image_gen_enabled",
        "grok_mobile_post_composer_meme_reply_enabled",
        "android_webview_grok_tab_enabled",
        "xchat_ask_grok_enabled",
        "xchat_grok_bots",
        "xchat_invoke_grok_bot_enabled",
        "grok_android_grok_bot_banner_xchat_enabled",
        "grok_android_native_grok_bot_banner_enabled",
    )

@Suppress("unused")
val newXHideGrokPatch =
    patch(
        name = "NewX: Hide Grok & AI UI",
        description = "Adds a unified toggle to disable Grok analysis, image editing, composer, chat, and tab UI feature switches.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(featureFlagPatch)

        newXToggle(
            id = HIDE_GROK_SETTING,
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_hide_grok_everywhere"),
            order = 410,
            defaultValue = false,
            rebootApp = true,
        )

        execute {
            setNewXFeatureFlagsWhenEnabled(
                flagNames = GROK_UI_FLAGS,
                settingId = HIDE_GROK_SETTING,
                valueWhenEnabled = false,
            )
        }
    }
