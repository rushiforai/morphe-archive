/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/shared/GmailConstants.kt
// Kotlin / Morphe Patcher 2.7 / Constants & multi-version compatibility for Gmail X0R
// Portions derived from https://github.com/bearinmindcat/morphe-patches and https://github.com/Mlkem/Morphe (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.gmail.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object GmailConstants {
    const val PACKAGE_GMAIL = "com.google.android.gm"
    const val EXTENSION_MPE = "extensions/gmail.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/gmail/"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/gmail/GmailSettings;"
    const val RUNTIME_CLASS = "Lapp/zaxor/extension/gmail/GmailRuntime;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/gmail/GmailHooks;"
    const val DONE_CLASS = "Lapp/zaxor/extension/gmail/GmailDone;"
    const val LINKS_CLASS = "Lapp/zaxor/extension/gmail/GmailLinks;"
    const val AVATARS_CLASS = "Lapp/zaxor/extension/gmail/GmailAvatars;"
    const val MARK_READ_CLASS = "Lapp/zaxor/extension/gmail/GmailMarkRead;"
    const val SAFE_CLASS = "Lapp/zaxor/extension/gmail/GmailSafe;"
    const val NEEDS_MICROG_CLASS = "Lapp/zaxor/extension/gmail/GmailNeedsMicrogActivity;"
    const val BG_SYNC_CLASS = "Lapp/zaxor/extension/gmail/GmailBackgroundSync;"
    const val PUSH_CLASS = "Lapp/zaxor/extension/gmail/GmailPush;"
    const val ACCOUNT_VIS_CLASS = "Lapp/zaxor/extension/gmail/GmailAccountVisibility;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.gmail.GmailSettingsActivity"
    const val NEEDS_MICROG_ACTIVITY_NAME = "app.zaxor.extension.gmail.GmailNeedsMicrogActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Security"
    const val CATEGORY_INBOX = "Inbox & AI"
    const val CATEGORY_UI = "Theme & Layout"
    const val CATEGORY_MICROG = "MicroG-RE"
    const val CATEGORY_SYSTEM = "Display & System"

    val COMPATIBILITY_GMAIL = Compatibility(
        name = "Gmail",
        packageName = PACKAGE_GMAIL,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(version = "2026.11.09.1019722178.Release", minSdk = 32),
            AppTarget(version = null, isExperimental = true, minSdk = 26),
        ),
    )
}

internal enum class GmailFeatureId(val id: String) {
    HIDE_ADS("hide_ads"),
    REMOVE_TELEMETRY("remove_telemetry"),
    BLOCK_REMOTE_IMAGES("block_remote_images"),
    STRIP_LINK_TRACKERS("strip_link_trackers"),
    TURN_OFF_SMART_COMPOSE("turn_off_smart_compose"),
    EXTERNAL_LINK_GUARD("external_link_guard"),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield"),
    BIOMETRIC_APP_LOCK("biometric_app_lock"),
    ACCOUNT_SWITCHER_VISIBILITY("account_switcher_visibility"),
    HIDE_AI("hide_ai"),
    HIDE_UPSELLS("hide_upsells"),
    HIDE_MEET_CHAT_TABS("hide_meet_chat_tabs"),
    CONFIRM_SEND_DELETE("confirm_send_delete"),
    MARK_AS_READ_NOTIFICATION("mark_as_read_notification"),
    BLACK_THEME("black_theme"),
    EXTRA_COMPACT_LIST("extra_compact_list"),
    SQUARE_AVATARS("square_avatars"),
    MICROG_SUPPORT("microg_support"),
    CHANGE_APP_NAME("change_app_name"),
    DISPLAY_COMFORT("display_comfort"),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag"),
}
