/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/duolingo/shared/DuolingoConstants.kt

package app.zaxor.patches.duolingo.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object DuolingoConstants {
    const val PACKAGE_NAME = "com.duolingo"
    const val CLONE_PACKAGE_NAME = "com.duolingo.x0r"
    const val EXTENSION_FILE = "extensions/duolingo.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/duolingo/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}DuolingoHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.duolingo.DuolingoSettingsActivity"
    const val APP_CLASS = "Lcom/duolingo/core/DuoApp;"

    const val CERT_1 = "1233ff6de4c70ef4d7deae54af15b167fc7cfd2539517bd2175870f3cb771731"
    const val CERT_2 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Duolingo",
        packageName = PACKAGE_NAME,
        description = "Duolingo with KazeXor 13-patch clean-room Aurora suite: Super & Max Tier Unlocker, Pangle & Multi-Network Ad Blocker, Ramp-Up Timer & Session-End Studio, Linear Non-Rive Progress Bar, League & Video Call Declutter, Static Icon & Screenshot Shield, OLED Pure Black, 120Hz, and Aurora v6.0 Control Hub.",
        appIconColor = 0x58CC02,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "6.109.5", minSdk = 32),
        ),
    )
}

internal object DuolingoFeatureId {
    const val SETTINGS_HUB = "dl_settings_hub"
    const val PANGLE_AD_BLOCKER = "dl_pangle_ad_blocker"
    const val LINK_SANITIZER = "dl_link_sanitizer"
    const val ANTIPHISHING_GUARD = "dl_antiphishing_guard"
    const val TELEMETRY_SHIELD = "dl_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "dl_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "dl_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "dl_flip_panic"
    const val OLED_BLACK = "dl_oled_black"
    const val BEDTIME_DIMMER = "dl_bedtime_dimmer"
    const val REFRESH_120HZ = "dl_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "dl_keep_awake"
    const val DOUBLE_BACK_EXIT = "dl_double_back_exit"
    const val CLONE_PACKAGE = "dl_clone_package"
    const val CUSTOM_APP_NAME = "dl_custom_app_name"
    const val PLAY_STORE_SHIELD = "dl_play_store_shield"
    const val ADJUST_TELEMETRY_BLOCKER = "dl_adjust_blocker"
    const val FOCUS_ZEN_STUDY_MODE = "dl_focus_zen_mode"
    const val POST_LESSON_NAG_HIDER = "dl_post_lesson_nag_hider"
    const val LISTENING_VOLUME_CEILING = "dl_listening_volume_ceiling"
    const val AUTO_FOCUS_KEYBOARD_STUDY = "dl_auto_focus_keyboard"
    const val SLOW_AUDIO_REPLAY_ERGONOMICS = "dl_slow_audio_replay"
    const val STUDY_POMODORO_TIMER = "dl_study_pomodoro_timer"
    const val HIDE_STREAK_GEMS_SHOP = "dl_hide_streak_gems_shop"
    const val REDUCE_CELEBRATION_LAG = "dl_reduce_celebration_lag"
    const val SKIP_MISTAKES_UPSELL = "dl_skip_mistakes_upsell"
    const val HIGH_CONTRAST_SCRIPT_READER = "dl_high_contrast_script"
    const val DAILY_GOAL_QUIET_MODE = "dl_daily_goal_quiet_mode"
    const val HIDE_XP_CHEST_POPUPS = "dl_hide_xp_chest_popups"
    const val HIDE_STREAK_WAGER_CARDS = "dl_hide_streak_wager"
    const val COMPACT_SMALL_SCREEN_CARDS = "dl_compact_small_screen"
    const val SILENT_MIC_SKIP_ERGONOMICS = "dl_silent_mic_skip"
    const val HIDE_FEED_QUEST_TABS = "dl_hide_feed_quest_tabs"
    const val TAME_VICTORY_FANFARE_AUDIO = "dl_tame_victory_fanfare"
    const val GUIDEBOOK_SCREEN_AWAKE = "dl_guidebook_screen_awake"
    const val HIDE_FAMILY_PLAN_BANNERS = "dl_hide_family_plan_banners"
    const val CALM_PRACTICE_TIMER_GUARD = "dl_calm_practice_timer"
    const val NIGHT_STUDY_OLED_SYNC = "dl_night_study_oled_sync"
    const val HIDE_SUPER_MAX_PROMOS = "dl_hide_super_max_promos"
    const val SILENCE_POST_LESSON_ADS = "dl_silence_post_lesson_ads"
    const val REDUCE_MASCOT_ANIMATIONS = "dl_reduce_mascot_animations"
    const val UPDATE_WALL_SILENCER = "dl_update_wall_silencer"
    const val LISTENING_CLARITY_BOOSTER = "dl_listening_clarity_booster"
    const val UNLIMITED_RAMPUP_TIME = "dl_unlimited_rampup_time"
    const val DISABLE_DYNAMIC_APP_ICON = "dl_disable_dynamic_icon"
    const val ENABLE_DEBUG_MODE = "dl_enable_debug_mode"
    const val BLOCK_LEAGUES_NOTIFICATIONS = "dl_block_leagues_notifications"
    const val REMOVE_LEAGUES = "dl_remove_leagues"
    const val CONSTANT_SPEED_LESSON_PROGRESS = "dl_constant_speed_progress"
    const val LINEAR_LESSON_PROGRESS = "dl_linear_lesson_progress"
    const val DISABLE_RIVE_PROGRESS_BAR = "dl_disable_rive_progress_bar"
    const val INSTANT_LESSON_END_BUTTONS = "dl_instant_lesson_end_buttons"
    const val SKIP_SESSION_END_SCREENS = "dl_skip_session_end_screens"
    const val HIDE_VIDEO_CALL_QUESTS = "dl_hide_video_call_quests"
    const val REMOVE_VIDEO_CALL_PATH_NODES = "dl_remove_video_call_path_nodes"
    const val REMOVE_VIDEO_CALLS = "dl_remove_video_calls"
    const val PREVENT_SCREENSHOT_DETECTION = "dl_prevent_screenshot_detection"
    const val DISABLE_LOGIN_INTEGRITY = "dl_disable_login_integrity"
    const val UNLOCK_SUPER_MAX = "dl_unlock_super_max"
    const val HIDDEN_LAB_HUB = "dl_hidden_lab_hub"
    const val DUOWORLD_3D_FAB = "dl_duoworld_3d_fab"
    const val PATH_LEVEL_DEBUG_NAMES = "dl_path_level_debug_names"
    const val STORIES_KEEP_CONTINUE = "dl_stories_keep_continue"
    const val FOCUS_MODE_APP_BLOCKER = "dl_focus_mode_app_blocker"
    const val STREAK_ALARM_CLOCK = "dl_streak_alarm_clock"
    const val CHESS_HIDDEN_MODES = "dl_chess_hidden_modes"
    const val MATH_CALCULATOR_SANDBOX = "dl_math_calculator_sandbox"
    const val MUSIC_SANDBOXES_SUITE = "dl_music_sandboxes_suite"
    const val EXPERIMENT_FLAGS_LAB = "dl_experiment_flags_lab"
    const val SHARD_EVENTS_AVATAR_LAB = "dl_shard_events_avatar_lab"
    const val CUSTOM_LAUNCHER_ICON_PICKER = "dl_custom_launcher_icon_picker"
}
