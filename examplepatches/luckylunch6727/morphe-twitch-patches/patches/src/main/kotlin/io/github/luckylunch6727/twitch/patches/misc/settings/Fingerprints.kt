package io.github.luckylunch6727.twitch.patches.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

/**
 * Render method of the settings menu (the menu opened from the profile avatar).
 * It clears the account settings container and inflates one `settings_menu_group` per group.
 */
internal object SettingsMenuRenderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/ViewGroup;", name = "removeAllViews"),
        resourceLiteral(ResourceType.LAYOUT, "settings_menu_group"),
    ),
)

/**
 * `MainSettingsFragmentV2.onCreateView()`. The settings screen built with Compose, used instead of
 * the older menu. It returns a single ComposeView. The class and method names are not obfuscated.
 */
internal object MainSettingsOnCreateViewFingerprint : Fingerprint(
    definingClass = "Ltv/twitch/android/settings/main/MainSettingsFragmentV2;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
)
