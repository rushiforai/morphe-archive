package app.noam.patches.bump.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val BUMP_PACKAGE = "co.amo.android.location"

    // The version the patches are verified against (versionCode 2141000).
    const val BUMP_VERSION = "2.141.0"

    val COMPATIBILITY = Compatibility(
        packageName = BUMP_PACKAGE,
        name = "Bump",
        targets = listOf(
            AppTarget(
                version = BUMP_VERSION,
                minSdk = 32,
                description = "Works without root, with a free map. With root (Root mount mode) it keeps Google's map.",
            ),
        ),
    )

    const val EXTENSION_FILE = "extensions/bump.mpe"
    const val EXTENSION_PACKAGE = "Lapp/noam/extension/bump"

    const val UTILS = "$EXTENSION_PACKAGE/Utils;"
    const val FEATURES = "$EXTENSION_PACKAGE/Features;"
    const val BATTERY = "$EXTENSION_PACKAGE/Battery;"
    const val CALLS = "$EXTENSION_PACKAGE/Calls;"
    const val CLOSED_LOCATION = "$EXTENSION_PACKAGE/ClosedLocation;"
    const val FAKE_LOCATION = "$EXTENSION_PACKAGE/FakeLocation;"
    const val FREE_MAP = "$EXTENSION_PACKAGE/FreeMap;"
    const val GHOST = "$EXTENSION_PACKAGE/Ghost;"
    const val CORE_ANSWERS = "$EXTENSION_PACKAGE/CoreAnswers;"
    const val GHOST_BUTTON = "$EXTENSION_PACKAGE/GhostButton;"
    const val STICKER_SPAM = "$EXTENSION_PACKAGE/StickerSpam;"
    const val FRIEND_STICKERS = "$EXTENSION_PACKAGE/FriendStickers;"
    const val BRIDGE = "$EXTENSION_PACKAGE/Bridge;"
    const val SUSPEND = "$EXTENSION_PACKAGE/Suspend;"
    const val MAP_PICK = "$EXTENSION_PACKAGE/MapPick;"
    const val VIEWS = "$EXTENSION_PACKAGE/Views;"
    const val MESSAGES = "$EXTENSION_PACKAGE/Messages;"
    const val MUSIC = "$EXTENSION_PACKAGE/Music;"
    const val HIDDEN = "$EXTENSION_PACKAGE/Hidden;"
    const val PREMIUM = "$EXTENSION_PACKAGE/Premium;"
    const val SETTINGS_ITEM = "$EXTENSION_PACKAGE/SettingsItem;"
    const val SETTINGS_ACTIVITY = "app.noam.extension.bump.NoamSettingsActivity"

    const val APPLICATION = "Lco/amo/location/store/LocationApplication;"
}
