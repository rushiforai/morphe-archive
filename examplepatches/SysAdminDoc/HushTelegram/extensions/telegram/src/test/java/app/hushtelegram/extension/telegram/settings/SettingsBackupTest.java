/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from:
 * https://github.com/SysAdminDoc/hushfeed/blob/bcc57ee555f4346c4eb1cbdae9f6ca8a3fa6fef4/extensions/tiktok/src/test/java/app/hushtelegram/extension/tiktok/settings/SettingsBackupTest.java
 * Copyright 2026 Hushfeed contributors (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026: rewritten around the list of switches a file may
 * carry, the preview an import shows first, and the picker round trip through Hushfacebook's
 * settings dialog, the activity rebuilt behind the picker included.
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.SwitchPreference;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.WorkerPoolForTests;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.FailingStore;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.IntegerSetting;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtelegram.extension.shared.settings.preference.LogBufferManager;
import app.hushtelegram.extension.shared.settings.preference.SharedPrefCategory;
import app.hushtelegram.extension.telegram.misc.RecordChats;

/**
 * Export settings and Import settings: what a file may carry, what an import refuses, the preview
 * it shows first and the one commit it writes, and the round trip through Android's file picker.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class SettingsBackupTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /**
     * Switches in {@link Settings} that are meant to stay out of a settings file, each with the
     * reason. A switch that shows up in neither this nor the list fails the test below, so it's a
     * decision someone makes rather than one that happens. Keyed by the switch's key as text: a
     * static that loads Settings here would load it before the rule sets a context, and that
     * poisons the sandbox for every class after this one (SettingsContextRule).
     */
    private static final Map<String, String> STAYS_OUT = staysOut();

    private static Map<String, String> staysOut() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("hushtelegram_check_releases",
                "It puts the phone online, and the import preview gives only a count of the switches it "
                        + "changes, so a file someone shared could turn it on unseen. It's switched on from the "
                        + "phone's own screen.");
        out.put("hushtelegram_chat_type_folders",
                "Flipping it makes or removes folders on the Telegram account. An import would flip it "
                        + "without doing either, so it would say folders are there that aren't.");
        out.put("hushtelegram_admin_folder",
                "Flipping it makes or removes the Admin folder on the Telegram account, so an import would "
                        + "flip it without doing either, the same as Folders by chat type.");
        out.put("hushtelegram_unified_push",
                "On, it signs Telegram up with a push app at the next start and routes every wake-up through "
                        + "that app, picking the only one installed on its own. Like the release check, that's a "
                        + "choice for the phone's own screen, not for a file someone shared.");
        out.put("hushtelegram_free_proxies",
                "It downloads proxy lists and connects Telegram through strangers' proxies, so like the "
                        + "release check it's turned on from the phone's own screen, never by a file someone shared.");
        out.put("hushtelegram_duress_wipe",
                "On, a second passcode logs out every account on the phone. A file someone shared could turn "
                        + "it on unseen, and a file that carries it says a duress passcode is set, so it's only "
                        + "switched on from the phone's own screen.");
        out.put("hushtelegram_decoy_accounts",
                "It changes what the duress passcode does, and which accounts it shows is picked on this phone. A file "
                        + "someone shared could switch it on unseen, and a file that carries it says some accounts are "
                        + "meant to stay out of sight.");
        out.put("hushtelegram_v2ray_proxies",
                "On, it starts a proxy inside Telegram and connects through the servers in the links pasted on "
                        + "this phone, and the links themselves never go in a file. A file someone shared could "
                        + "otherwise turn it on with no servers, or send Telegram through servers the file named.");
        return Collections.unmodifiableMap(out);
    }

    /** HushTelegram's own state and its diagnostics. None of them is ever in a file. */
    private static List<Setting<?>> neverInAFile() {
        return Arrays.asList(BaseSettings.PAUSED, BaseSettings.SAFE_MODE, BaseSettings.DEBUG,
                BaseSettings.DEBUG_LOG_FILTERS, BaseSettings.DEBUG_STACKTRACE, BaseSettings.DEBUG_TOAST_ON_ERROR,
                BaseSettings.CAPTURE_JAVA_CRASHES, BaseSettings.MORPHE_LANGUAGE, BaseSettings.SHOW_MENU_ICONS,
                BaseSettings.FIRST_TIME_APP_LAUNCHED, BaseSettings.EXPERIMENTAL_APP_CONFIRMED,
                BaseSettings.CHECK_ENVIRONMENT_WARNINGS_ISSUED);
    }

    /** What someone moving to another phone sets up again by hand, as Export settings names it. */
    private static final List<String> STAYS_ON_THIS_PHONE = Arrays.asList("the chats and accounts you picked",
            "the pictures you picked", "Font file", "Forwarding rules", "Tracked people", "Recordings folder",
            "Device in Active sessions", "Assistant service", "Assistant prompts");

    private static final String EXPORT_ROW = "action_export_settings";
    private static final String IMPORT_ROW = "action_import_settings";
    /** The app behind every file the tests pick. */
    private static final String AUTHORITY = "settings-test";

    @Before
    public void startClean() {
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) setting.resetToDefault();
        for (StringSetting list : SettingsBackup.FILTER_LISTS) list.resetToDefault();
        for (IntegerSetting number : SettingsBackup.NUMBERS) number.resetToDefault();
        for (StringSetting text : SettingsBackup.TEXTS) text.resetToDefault();
        Settings.BOOKMARKS.resetToDefault();
        PatchFamily.inBuildForTests = java.util.EnumSet.allOf(PatchFamily.class);
        ShadowToast.reset();
        ShadowAlertDialog.reset();
        SettingsFileProvider.install(AUTHORITY);
    }

    @After
    public void restore() throws Exception {
        // A test that stopped while the app still held its file would leave that run holding a
        // worker and the rows for the tests after it. Letting the open go ends the run, and the
        // rows come back the way they do in the app.
        CountDownLatch held = SettingsFileProvider.stall;
        if (held != null) held.countDown();
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) setting.resetToDefault();
        for (StringSetting list : SettingsBackup.FILTER_LISTS) list.resetToDefault();
        for (IntegerSetting number : SettingsBackup.NUMBERS) number.resetToDefault();
        for (StringSetting text : SettingsBackup.TEXTS) text.resetToDefault();
        // The release check stays out of every file, so the list above doesn't reach it.
        Settings.CHECK_FOR_RELEASES.resetToDefault();
        Settings.BOOKMARKS.resetToDefault();
        BaseSettings.PAUSED.resetToDefault();
        BaseSettings.DEBUG.resetToDefault();
        BaseSettings.DEBUG_LOG_FILTERS.resetToDefault();
        PauseForTests.resume();
        PatchFamily.inBuildForTests = null;
        AbstractPreferenceFragment.settingImportInProgress = false;
        HookStatus.clear();
        LogBufferManager.clearLogBuffer();
    }

    // ---- What a file carries ------------------------------------------------------------------

    /**
     * Every switch in Settings is either on the list or stays out with a reason. A new switch
     * fails here until someone decides which, so it can't slip into files, or out of them, unseen.
     */
    @Test
    public void theListIsEverySwitchInSettings() throws Exception {
        Set<String> switches = new TreeSet<>();
        for (BooleanSetting setting : PausedHooksTest.settingsSwitches()) switches.add(setting.key);
        Set<String> expected = new TreeSet<>(switches);
        expected.removeAll(STAYS_OUT.keySet());
        for (BooleanSetting way : SettingsRoutes.all()) expected.add(way.key);
        assertEquals("a switch in Settings has no decision: add it to SettingsBackup.ALLOWLIST, or to STAYS_OUT "
                + "here with the reason it stays out of a settings file", expected, keys(SettingsBackup.ALLOWLIST));
        assertTrue("STAYS_OUT names a switch Settings no longer has", switches.containsAll(STAYS_OUT.keySet()));
        assertEquals("the list names a switch twice", SettingsBackup.ALLOWLIST.size(),
                new HashSet<>(SettingsBackup.ALLOWLIST).size());
        // A file carries true or false, the message filters as lists of lines, the sticker size
        // as one of its choices and the title emoji as short text. Any other setting in Settings
        // that isn't a switch needs a format that can carry it before it can be decided on.
        List<String> notSwitches = new ArrayList<>();
        for (Setting<?> setting : declaredSettings(Settings.class)) {
            if (!(setting instanceof BooleanSetting) && !SettingsBackup.FILTER_LISTS.contains(setting)
                    && !SettingsBackup.NUMBERS.contains(setting) && !SettingsBackup.TEXTS.contains(setting)
                    && setting != Settings.RECEIVE_ONLY_ACCOUNTS && setting != Settings.POWERED_OFF_ACCOUNTS
                    && setting != Settings.AUTO_FORWARDING_RULES
                    // The recordings folder is a permission this phone holds, which another phone can't use.
                    && setting != Settings.RECORD_CALLS_FOLDER
                    // The device in Active sessions names this phone, so another phone doesn't take it.
                    && setting != Settings.SESSION_DEVICE_NAME && setting != Settings.SESSION_SYSTEM_VERSION
                    // Bookmarks travel as a list of their own, added to the phone's rather than in place of them.
                    && setting != Settings.BOOKMARKS
                    // The font file stays on this phone, so its name doesn't travel either.
                    && setting != Settings.CUSTOM_FONT
                    // The bots you picked View as messages for go with the chats on this phone, not with its settings.
                    && setting != Settings.BOT_TOPICS_AS_CHAT
                    // A file can't make the duress passcode delete accounts on a phone where nobody picked that.
                    && setting != Settings.DURESS_ACTION)
                notSwitches.add(setting.key);
        }
        assertEquals("a setting in Settings isn't a switch, and a settings file has no format for it",
                Collections.emptyList(), notSwitches);
        assertEquals(Arrays.asList(Settings.MESSAGE_FILTERS_GROUPS, Settings.MESSAGE_FILTERS_CHANNELS), SettingsBackup.FILTER_LISTS);
        assertEquals(Arrays.asList(Settings.STICKER_SIZE, Settings.RECORD_CALLS_KEEP_DAYS, Settings.CHAT_LIST_AVATAR_SIZE, Settings.LIST_BACKGROUND_DIM,
                Settings.KEEP_DELETED_DAYS, Settings.STICKER_PANEL_SIZE, Settings.CHAT_LIST_BANNER_OPACITY, Settings.CHAT_LIST_BANNER_ZOOM,
                Settings.VIDEO_SEEK_SECONDS, Settings.RECENT_STICKERS, Settings.CACHE_SIZE_LIMIT, Settings.CALL_VOICE_PITCH, Settings.KEEP_EDIT_FILES_MB,
                Settings.KEEP_EDIT_HOURS, Settings.DOWNLOAD_LIMIT_WIFI, Settings.DOWNLOAD_LIMIT_MOBILE), SettingsBackup.NUMBERS);
        assertEquals(Arrays.asList(Settings.TITLE_EMOJI, Settings.GALLERY_FOLDER, Settings.TRANSLATE_TARGET, Settings.TRANSLATE_TYPED_TARGET, Settings.FOLDER_ICON_PACK, Settings.STORAGE_FOLDER_NAME,
                Settings.SAVE_KINDS_LEFT_OUT, Settings.RECORD_CALLS_WHICH, Settings.CHAT_LIST_TITLE_TEXT, Settings.LINK_PREVIEW_RULE_LIST, Settings.TEXT_REPLACEMENT_LIST, Settings.KEPT_REMOVED_CHATS, Settings.CHAT_LIST_BANNER, Settings.VOICE_CHANGER,
                Settings.LOCAL_NAME_LIST, Settings.IGNORED_USERS, Settings.PICKED_FILTERS, Settings.IGNORED_IN_GROUPS, Settings.HIDDEN_VOICES, Settings.HIDDEN_PROFILE_PICTURES, Settings.STORAGE_KINDS_LEFT_OUT, Settings.REACTION_CHATS_LEFT_OUT, Settings.READ_AS_TEXT_LANGUAGE, Settings.CALL_VOICE, Settings.CODE_FONT,
                Settings.KEEP_EDIT_KINDS_LEFT_OUT, Settings.DELETED_MARK, Settings.EDITED_MARK, Settings.IP_FIRST), SettingsBackup.TEXTS);
        assertEquals(Arrays.asList(Settings.HIDE_ADS, Settings.HIDE_STORIES, Settings.STORIES_JOINED_ONLY, Settings.HIDE_RECOMMENDATIONS, Settings.HIDE_KEYBOARD_FEATURED, Settings.HIDE_COMMERCE, Settings.HIDE_EMOJI_STATUS, Settings.MOVING_EMOJI_STATUS,
                        Settings.HIDE_PROMOTIONAL_BANNERS, Settings.HIDE_SPONSORED_PROXY, Settings.HIDE_POPULAR_APPS, Settings.SEARCH_ONLY_MY_CHATS, Settings.SEARCH_STYLED_NAMES, Settings.BLOCK_NEW_CHATS, Settings.DISABLE_SECRET_CHATS, Settings.HIDE_CONTACTS_BLOCK,
                        Settings.HIDE_GREETING_STICKERS, Settings.DISABLE_CHAT_SWIPE, Settings.CHAT_PREVIEW_BUTTONS, Settings.DISABLE_CHANNEL_PULL, Settings.DISABLE_TOPIC_PULL, Settings.PINNED_RETURN, Settings.NORMAL_PASTE, Settings.MENTION_BY_ID, Settings.TEXT_REPLACEMENTS, Settings.LENGTH_COUNTER, Settings.MESSAGE_UNDO, Settings.SHOW_LOCAL_IDS, Settings.PROFILE_DATA_CENTER, Settings.REGISTRATION_DATE, Settings.MEMBER_JOIN_DATES, Settings.FORWARD_DATES, Settings.FORWARD_COUNTS, Settings.MEDIA_SIZES, Settings.STICKER_SIZES,
                        Settings.SPECIAL_CONTACTS, Settings.LOCAL_NAMES, Settings.HIDE_PROFILE_PICTURES, Settings.COPY_PROFILE_NAME, Settings.ADMIN_LIST, Settings.SHOW_PACK_CREATOR, Settings.DISABLE_DOUBLE_TAP_REACTIONS, Settings.HIDE_REACTION_ROWS, Settings.HIDE_REACTION_PICKER, Settings.HIDE_EMOJI_PACK_NOTE, Settings.QUIET_CONTACTS_NAG, Settings.HOLIDAY_LOOK, Settings.CHAT_LIST_TITLE, Settings.CENTERED_TITLES, Settings.USE_SYSTEM_FONT, Settings.USE_SYSTEM_EMOJI, Settings.AMOLED_BLACK, Settings.LIST_BACKGROUND, Settings.IGNORE_CHAT_WALLPAPERS, Settings.PLAIN_REPLIES, Settings.DYNAMIC_COLORS,
                        Settings.HIDE_TRANSLATE_BAR, Settings.HIDE_PINNED_BAR, Settings.ALWAYS_SHOW_TRANSLATE_BAR, Settings.EXACT_NUMBERS, Settings.REVEAL_SPOILERS, Settings.REVEAL_MENU, Settings.SEARCH_OPENS_QUOTES, Settings.REVEAL_TIMED_MEDIA, Settings.FILTER_ZALGO, Settings.HIDE_KEYBOARD_ON_SCROLL, Settings.KEEP_VIDEOS_MUTED, Settings.VIDEO_EITHER_LANDSCAPE, Settings.VIDEO_ONLY_FROM_BUTTON, Settings.VIDEO_STARTS_SILENT, Settings.VIDEO_TRACKS, Settings.VIDEO_MUTE_BUTTON, Settings.EXTERNAL_PLAYER, Settings.VIDEO_FILES, Settings.PAUSE_BACKGROUND_VIDEO, Settings.STOP_VIDEO_DOWNLOADS, Settings.SWIPE_BACK_ON_PROFILES,
                        Settings.HIDE_PHONE_NUMBER, Settings.SHARE_NUMBER_UNTICKED, Settings.MESSAGE_SECONDS, Settings.ALLOW_CHAT_BLUR, Settings.SLOWER_PHONE, Settings.LIMIT_60_HZ, Settings.PHONE_LAYOUT, Settings.VOICE_ONE_AT_A_TIME, Settings.LOCKED_VOICE_GUARD, Settings.PROFILE_MUSIC_KEEPS_PLAYING, Settings.NO_HAPTICS, Settings.REACTION_EFFECTS_OFF,
                        Settings.HIDE_FOLDER_COUNTERS, Settings.LAUNCH_FOLDER, Settings.HIDE_ALL_CHATS, Settings.HIDDEN_CHATS, Settings.SORT_BY_DATE, Settings.SORT_OLDEST_FIRST, Settings.HIDDEN_CHATS_PASSCODE, Settings.CHAT_LOCK,
                        Settings.ADMIN_CHATS, Settings.HIDE_ACCOUNTS, Settings.HIDDEN_ACCOUNTS_LOCK, Settings.FIT_ALL_TABS, Settings.FOLDER_TABS_BOTTOM, Settings.FOLDER_TAB_ICONS, Settings.CHAT_LIST_AVATAR, Settings.SAVED_MEDIA_FIRST, Settings.FORWARD_HIDE_SENDER, Settings.VOICE_MUSIC_PLAYER, Settings.PLAYBACK_POSITION, Settings.VOICE_SKIP, Settings.LYRICS, Settings.SONG_DATES, Settings.SLEEP_TIMER, Settings.SELECT_BETWEEN, Settings.SELECTION_SCREENSHOT, Settings.SELECTION_REDACTION, Settings.SELECT_ALL, Settings.SELECTION_HIDE,
                        Settings.SILENCE_NON_CONTACTS, Settings.READ_NOTICES, Settings.READ_NOTICES_GROUPS, Settings.READ_NOTICES_PICKED, Settings.REACTION_ALERTS, Settings.REACTION_SOUND, Settings.DISABLE_ARCHIVE_PULL, Settings.REAR_CAMERA_FIRST, Settings.MUTE_CAMERA_SHUTTER, Settings.HIDE_GALLERY_CAMERA_TILE, Settings.HIDE_STICKER_TIME, Settings.CHANGE_STICKER_SIZE, Settings.KEEP_STICKER_CACHE,
                        Settings.IGNORE_MUTED_MENTIONS, Settings.HIDE_BLOCKED_IN_GROUPS, Settings.IGNORE_LIST, Settings.HIDE_BLOCKED_REPLIES, Settings.UNBLOCK_ALL, Settings.HIDE_BY_KEYWORD, Settings.HIDE_FEATURES_AND_INVITE, Settings.MESSAGE_MENU_REPEAT, Settings.KEEP_DELETED_MESSAGES, Settings.RED_DELETED_LABEL, Settings.FADE_DELETED, Settings.KEEP_OWN_DELETED, Settings.KEEP_DELETED_SKIP_BOTS, Settings.KEEP_EDIT_HISTORY,
                        Settings.KEEP_TIMED_MEDIA, Settings.KEEP_TIMED_OPENED, Settings.KEEP_SECRET_TIMED, Settings.KEEP_REMOVED_CHATS, Settings.ASK_BEFORE_STICKER, Settings.OUTSIDE_TRANSLATE, Settings.TRANSLATE_MARK, Settings.TRANSLATE_TYPED, Settings.HIDE_CHANNEL_BUTTONS, Settings.HIDE_CHANNEL_MUTE, Settings.HIDE_CHANNEL_SHARE, Settings.CLASSIC_CHANNEL_BAR, Settings.HIDE_SEND_AS, Settings.HIDE_GIFT_BUTTON, Settings.HIDE_COMMANDS_BUTTON, Settings.HIDE_SILENT_BELL, Settings.HIDE_AI_BUTTONS, Settings.HIDE_CONTACTS_TAB,
                        Settings.HIDE_NEWS_TAB, Settings.COMPACT_TAB_BAR, Settings.SIDE_MENU, Settings.HIDE_NEW_MESSAGE, Settings.BAR_OUTLINE, Settings.HIDE_DOWNLOADS_BUTTON, Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON, Settings.KEEP_SEARCH_FIELD, Settings.TEST_SERVER_SIGN_IN, Settings.BOT_TOKEN_SIGN_IN,
                        SettingsRoutes.SETTINGS_ROW, SettingsRoutes.TITLE_PRESS, SettingsRoutes.SIDE_MENU_ROW, SettingsRoutes.SHORTCUT, Settings.FASTER_DOWNLOADS, Settings.DATA_SAVER_DOWNLOADS, Settings.FASTER_UPLOADS, Settings.DOWNLOAD_MANAGER, Settings.BEST_QUALITY_MEDIA, Settings.BEST_QUALITY_STORIES, Settings.BEST_QUALITY_STORY_POSTS, Settings.ULTRA_LITE, Settings.ULTRA_LITE_BUTTON, Settings.SAVE_DOWNLOADS,
                        Settings.SAVE_RESTRICTED_DOWNLOADS, Settings.SAVE_TIMED_MEDIA, Settings.SAVE_SECRET_CHATS, Settings.STORAGE_FOLDER, Settings.PLUS_STORAGE_ROWS, Settings.FILE_ICONS, Settings.FILE_TYPES, Settings.KNOWN_FILES, Settings.SAME_NAME_FILES, Settings.ASK_BEFORE_GIF, Settings.ASK_BEFORE_VOICE_VIDEO, Settings.ASK_BEFORE_ROUND_VIDEO, Settings.ASK_BEFORE_MESSAGE, Settings.ASK_BEFORE_CALL, Settings.ASK_BEFORE_JOIN, Settings.HIDE_RECORD_BUTTON, Settings.RECORD_VOICE_ONLY, Settings.RECORD_ROUND_ONLY, Settings.SEND_SILENTLY, Settings.ASK_BEFORE_COMMAND, Settings.MESSAGE_MENU_COPY_PHOTO, Settings.MESSAGE_MENU_DETAILS,
                        Settings.MESSAGE_MENU_QUICK_FORWARD, Settings.MESSAGE_MENU_COPY_PROTECTED, Settings.MESSAGE_MENU_SAVE_PROTECTED, Settings.MESSAGE_MENU_FORWARD_COPY, Settings.ALLOW_SCREENSHOTS, Settings.SECRET_CHAT_SCREENSHOTS, Settings.TIMED_MEDIA_SCREENSHOTS, Settings.MESSAGE_MENU_FAST_FORWARD, Settings.MESSAGE_MENU_FORWARD_SAVED, Settings.MESSAGE_MENU_SAVE_COVER,
                        Settings.MESSAGE_MENU_SAVE_ART, Settings.MESSAGE_MENU_CLEAR_CACHE, Settings.MESSAGE_MENU_HIDE, Settings.MESSAGE_MENU_PLAIN_FORWARD, Settings.MESSAGE_MENU_DELETE_FOR_THEM, Settings.MESSAGE_MENU_BOOKMARKS, Settings.MESSAGE_MENU_REMIND, Settings.MESSAGE_MENU_HISTORY, Settings.MESSAGE_MENU_EDIT_COPY, Settings.MESSAGE_MENU_READ_AS_TEXT, Settings.READ_AS_TEXT_SERVICE, Settings.LINK_PREVIEW_PHOTO, Settings.VIEW_JSON, Settings.MESSAGE_MENU_ASSISTANT, Settings.MESSAGE_MENU_ASSISTANT_FILES, Settings.MESSAGE_MENU_ASSISTANT_UNREAD, Settings.MESSAGE_COMBINE, Settings.HIDE_PICKED, Settings.MESSAGE_MENU_ADD_FILTER, Settings.MESSAGE_MENU_RELOAD, Settings.MESSAGE_MENU_VIEW_THREAD, Settings.CHAT_SEARCH_BUTTON, Settings.CHAT_MEDIA_BUTTON, Settings.MESSAGE_MENU_GROUP, Settings.ALSO_DELETE_CHECKED, Settings.DISABLE_ANALYTICS, Settings.GHOST_MODE, Settings.GHOST_READS, Settings.GHOST_STORIES, Settings.GHOST_TYPING, Settings.GHOST_ONLINE, Settings.GHOST_BUTTON, Settings.GHOST_READ_AFTER_SEND, Settings.GHOST_READS_BUTTON, Settings.GHOST_CHATS, Settings.FAKE_TYPING,
                        Settings.RECEIVE_ONLY, Settings.POWER_OFF_ACCOUNTS, Settings.INSTANT_LOCK, Settings.QUIET_SIGN_UP, Settings.CLEAN_SENT_PHOTOS, Settings.DISABLE_CALL_DEBUG, Settings.RECORD_CALLS, Settings.RECORD_CALL_BUTTON, Settings.RECORD_CALLS_NOTIFY, Settings.CALL_VOICE_CHANGER, Settings.RECORD_CALLS_OPUS, Settings.RECORD_CALLS_VIDEO, Settings.DISABLE_DRAFT_PREVIEWS, Settings.LOCAL_DRAFTS, Settings.LOCAL_SEARCH, Settings.ADVANCED_SEARCH, Settings.LINK_PREVIEW_RULES,
                        Settings.GALLERY_CAMERA_ON_TAP, Settings.OPEN_EXTERNAL_LINKS, Settings.MINI_APP_LOCATION_OFF, Settings.SKIP_LINK_CONFIRM, Settings.INSTANT_VIEW_LINKS, Settings.STRIP_LINK_TRACKING, Settings.SKIP_AUTOLOGIN, Settings.STRIP_LINK_COPY_PASTE, Settings.CLEAN_SENT_LINKS, Settings.CLEARURLS_RULES, Settings.UNWRAP_REDIRECTS, Settings.DISABLE_UPDATE_CHECKS, Settings.REPAIR_FIREBASE_PUSH, Settings.KEEP_ALIVE_RUNNING,
                        Settings.SUPPRESS_SCREENSHOT_NOTIFICATION, Settings.HIDE_FROM_SCREENSHOTS, Settings.BYPASS_CHANNEL_RESTRICTIONS,
                        Settings.OPEN_RESTRICTED_CHATS, Settings.BYPASS_INTEGRITY_CHECK, Settings.AUTO_FORWARDING, Settings.CROP_GUARD, Settings.CAPTION_ORDER, Settings.PROXY_MENU,
                        Settings.DND_MENU, Settings.SIGN_IN_PROXY, Settings.VPN_PROXY_OFF, Settings.PROXY_CHECK_ALL, Settings.MY_MESSAGES, Settings.ADMIN_TOOLS, Settings.BOT_TOPICS, Settings.FIRST_MESSAGE, Settings.DELETE_MY_MESSAGES, Settings.TEXT_DIRECTION),
                SettingsBackup.ALLOWLIST);
    }

    @Test
    public void nothingOfHushTelegramsOwnIsOnTheList() throws Exception {
        List<Setting<?>> own = declaredSettings(BaseSettings.class);
        assertTrue("the scan of BaseSettings found nothing", own.size() >= neverInAFile().size());
        for (Setting<?> setting : own) {
            assertFalse(setting.key + " is HushTelegram's own and is on the list", SettingsBackup.ALLOWLIST.contains(setting));
        }
        for (Setting<?> setting : neverInAFile()) {
            assertFalse(setting.key + " is on the list", SettingsBackup.ALLOWLIST.contains(setting));
        }
    }

    /**
     * A file is a format name, a version and one true or false per switch, whatever else the phone
     * holds: not the pause, not debug logging or safe mode, not the log, the diagnostic counts or
     * anything that names the phone or the person.
     */
    @Test
    public void aFileIsItsFormatItsVersionAndOneValuePerSwitch() throws Exception {
        Settings.HIDE_ADS.save(false);
        Settings.DISABLE_UPDATE_CHECKS.save(false);
        Settings.CHECK_FOR_RELEASES.save(true);
        BaseSettings.PAUSED.save(true);
        BaseSettings.DEBUG.save(true);
        BaseSettings.DEBUG_LOG_FILTERS.save("feed");
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        String cookie = "sessionid=100012345678901%3Asecret-session; ds_user_id=100012345678901";
        LogBufferManager.appendToLogBuffer("sentinel line " + cookie);
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        Context app = RuntimeEnvironment.getApplication();

        String text = SettingsBackup.create();
        JSONObject root = new JSONObject(text);
        assertEquals(new TreeSet<>(Arrays.asList("format", "schema", "settings")), names(root));
        assertEquals("hushtelegram-settings", root.get("format"));
        assertEquals(1, root.get("schema"));
        JSONObject switches = root.getJSONObject("settings");
        Set<String> carried = keys(SettingsBackup.ALLOWLIST);
        carried.addAll(keys(SettingsBackup.FILTER_LISTS));
        carried.addAll(keys(SettingsBackup.NUMBERS));
        carried.addAll(keys(SettingsBackup.TEXTS));
        assertEquals(carried, names(switches));
        assertEquals("", switches.get(Settings.TITLE_EMOJI.key));
        for (StringSetting list : SettingsBackup.FILTER_LISTS) {
            assertEquals(list.key, 0, switches.getJSONArray(list.key).length());
        }
        assertEquals(75, switches.get(Settings.STICKER_SIZE.key));
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) {
            // Saved, not what a paused Telegram is answered: paused, every switch answers false.
            if (!Arrays.asList(SettingsRoutes.all()).contains(setting)) assertFalse(setting.get());
            assertEquals(setting.key, setting.savedValue(), switches.get(setting.key));
        }
        assertEquals(false, switches.get(Settings.HIDE_ADS.key));
        assertEquals(true, switches.get(Settings.DISABLE_ANALYTICS.key));
        for (Setting<?> setting : Setting.allLoadedSettings()) {
            if (SettingsBackup.ALLOWLIST.contains(setting) || SettingsBackup.FILTER_LISTS.contains(setting)
                    || SettingsBackup.NUMBERS.contains(setting) || SettingsBackup.TEXTS.contains(setting)) continue;
            assertFalse(setting.key + " is in the file", text.contains(setting.key));
        }
        for (String leak : new String[]{"sentinel", "sessionid", "ds_user_id", "100012345678901", "secret-session",
                app.getPackageName(), FamilyNames.HIDE_ADS, "feed"}) {
            assertFalse("the file carries " + leak + ":\n" + text, text.contains(leak));
        }
    }

    @Test
    public void everySwitchRoundTripsBothWays() throws Exception {
        for (int pattern = 0; pattern < 2; pattern++) {
            Map<BooleanSetting, Boolean> chosen = new LinkedHashMap<>();
            int index = 0;
            for (BooleanSetting setting : SettingsBackup.ALLOWLIST) {
                boolean value = (index++ + pattern) % 2 == 0;
                setting.save(value);
                chosen.put(setting, value);
            }
            String file = SettingsBackup.create();
            for (BooleanSetting setting : SettingsBackup.ALLOWLIST) setting.save(!setting.savedValue());

            SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
            assertEquals(0, snapshot.unknown);
            assertEquals(SettingsBackup.ALLOWLIST.size(), snapshot.changes().size());
            assertEquals(SettingsBackup.ALLOWLIST.size(), SettingsBackup.apply(snapshot));
            for (Map.Entry<BooleanSetting, Boolean> entry : chosen.entrySet()) {
                BooleanSetting setting = entry.getKey();
                assertEquals(setting.key, entry.getValue(), setting.savedValue());
                // What the next start reads: a switch at its default is absent from the store.
                assertEquals(setting.key, entry.getValue(),
                        Setting.preferences.preferences.getBoolean(setting.key, setting.defaultValue));
            }
            assertEquals("a file read back is the file", file, SettingsBackup.create());
        }
    }

    // ---- Writing ---------------------------------------------------------------------------

    @Test
    public void anImportIsOneCommit() throws Exception {
        Settings.HIDE_ADS.save(false);
        String file = SettingsBackup.create();
        Settings.HIDE_ADS.save(true);
        Settings.DISABLE_UPDATE_CHECKS.save(false);
        Settings.DISABLE_ANALYTICS.save(false);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(3, snapshot.changes().size());

        Counts counts = new Counts();
        withStore(counting(Setting.preferences.preferences, counts, () -> false, false), () -> {
            assertEquals(3, SettingsBackup.apply(snapshot));
            return null;
        });
        assertEquals("editors opened", 1, counts.edits.get());
        assertEquals("commits", 1, counts.commits.get());
        assertEquals("asynchronous applies", 0, counts.applies.get());
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertTrue(Settings.DISABLE_UPDATE_CHECKS.savedValue());
        assertTrue(Settings.DISABLE_ANALYTICS.savedValue());

        // A file that changes nothing writes nothing.
        Counts none = new Counts();
        withStore(counting(Setting.preferences.preferences, none, () -> false, false), () -> {
            assertEquals(0, SettingsBackup.apply(SettingsBackup.parse(file)));
            return null;
        });
        assertEquals(0, none.edits.get());
    }

    /**
     * Translate with an outside service forgets its chats as it goes off, from its row or from a
     * file. Off from one file and on from another, with no message drawn between them, still
     * leaves nothing turned on and sends nothing that was queued.
     */
    @Test
    public void aFileThatTurnsTheTranslatorOffForgetsItsChatsAndWhatWasQueued() throws Exception {
        Settings.OUTSIDE_TRANSLATE.save(true);
        app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.reset();
        try {
            assertTrue(app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.toggleChat(7, 10));
            java.util.function.IntSupplier send = app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.queueOne(7, 10);
            assertEquals(1, SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.OUTSIDE_TRANSLATE, false))));
            assertEquals(1, SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.OUTSIDE_TRANSLATE, true))));
            assertTrue(Settings.OUTSIDE_TRANSLATE.savedValue());
            assertEquals("a request queued before the file turned translation off went out", 0, send.getAsInt());
            assertFalse(app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.chatOn(7, 10));
        } finally {
            Settings.OUTSIDE_TRANSLATE.resetToDefault();
            app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.reset();
        }
    }

    /** A file that changes the Data Saver switch runs Telegram's download check, as the row does. */
    @Test
    public void aFileThatChangesTheDataSaverSwitchRunsTelegramsCheck() throws Exception {
        Object downloads = new Object();
        List<String> checks = new ArrayList<>();
        app.hushtelegram.extension.telegram.misc.DataSaverDownloadsForTests.checkWith(
                checked -> checks.add((checked == downloads) + " " + Settings.DATA_SAVER_DOWNLOADS.get()), downloads);
        try {
            assertEquals(1, SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.DATA_SAVER_DOWNLOADS, true))));
            ShadowLooper.idleMainLooper();
            assertEquals(Collections.singletonList("true true"), checks);
            // A file that leaves the switch as it is doesn't run it.
            assertEquals(1, SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false))));
            ShadowLooper.idleMainLooper();
            assertEquals(Collections.singletonList("true true"), checks);
            // Nor does one that names it at the value it already has.
            assertEquals(1, SettingsBackup.apply(SettingsBackup.parse(
                    fileWith(Settings.DATA_SAVER_DOWNLOADS, true, Settings.HIDE_ADS, true))));
            ShadowLooper.idleMainLooper();
            assertEquals(Collections.singletonList("true true"), checks);
        } finally {
            Settings.DATA_SAVER_DOWNLOADS.resetToDefault();
            Settings.HIDE_ADS.resetToDefault();
            app.hushtelegram.extension.telegram.misc.DataSaverDownloadsForTests.reset();
        }
    }

    /**
     * A file that changes a switch does what the switch's row does as it's flipped: Do Not Disturb
     * starts off again and the accounts picked to power off follow Power off accounts. A file that
     * leaves those switches as they are does neither.
     */
    @Test
    public void aFileThatChangesASwitchDoesWhatItsRowDoes() throws Exception {
        List<Integer> reached = app.hushtelegram.extension.telegram.misc.AccountGuardForTests.record();
        app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.on(true);
        Settings.POWERED_OFF_ACCOUNTS.save("0,2");
        try {
            assertEquals(2, SettingsBackup.apply(SettingsBackup.parse(
                    fileWith(Settings.DND_MENU, true, Settings.POWER_OFF_ACCOUNTS, true))));
            ShadowLooper.idleMainLooper();
            assertFalse("Do Not Disturb starts off as its switch changes",
                    app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.isOn());
            assertEquals("each account picked to power off follows the switch", Arrays.asList(0, 2), reached);

            app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.on(true);
            reached.clear();
            assertEquals(1, SettingsBackup.apply(SettingsBackup.parse(
                    fileWith(Settings.DND_MENU, true, Settings.POWER_OFF_ACCOUNTS, true, Settings.HIDE_ADS, false))));
            ShadowLooper.idleMainLooper();
            assertTrue(app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.isOn());
            assertEquals(new ArrayList<Integer>(), reached);
        } finally {
            Settings.DND_MENU.resetToDefault();
            Settings.POWER_OFF_ACCOUNTS.resetToDefault();
            Settings.POWERED_OFF_ACCOUNTS.resetToDefault();
            Settings.HIDE_ADS.resetToDefault();
            app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.forget();
            app.hushtelegram.extension.telegram.misc.AccountGuardForTests.reset();
        }
    }

    /**
     * An import that puts the hidden chats and accounts behind the passcode shows their rows locked
     * at once, as their own switches do, rather than naming them until the page opens again.
     */
    @Test
    public void anImportThatLocksTheHiddenListsShowsTheirRowsLocked() throws Exception {
        app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.use("2468");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            String locked = "Locked with your Telegram passcode.";
            Preference chats = page.findPreference(HushTelegramPreferenceFragment.HIDDEN_CHATS_ROW);
            Preference accounts = page.findPreference(HushTelegramPreferenceFragment.HIDDEN_ACCOUNTS_ROW);
            assertFalse(locked.equals(String.valueOf(chats.getSummary())));
            assertFalse(locked.equals(String.valueOf(accounts.getSummary())));

            importFile(activity, page, fileWith(Settings.HIDDEN_CHATS_PASSCODE, true, Settings.HIDDEN_ACCOUNTS_LOCK, true));
            assertTrue(Settings.HIDDEN_CHATS_PASSCODE.savedValue());
            assertEquals(locked, String.valueOf(chats.getSummary()));
            assertEquals(locked, String.valueOf(accounts.getSummary()));
        } finally {
            app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.restore();
            Settings.HIDDEN_CHATS_PASSCODE.resetToDefault();
            Settings.HIDDEN_ACCOUNTS_LOCK.resetToDefault();
        }
    }

    @Test
    public void aFailedCommitIsPutBackAndSaysSo() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false, Settings.DISABLE_UPDATE_CHECKS, false);
        Map<String, ?> before = store();
        Counts counts = new Counts();
        SettingsBackup.ApplyFailed failure = withStore(
                counting(Setting.preferences.preferences, counts, () -> counts.commits.get() == 1, false), () -> {
                    try {
                        SettingsBackup.apply(SettingsBackup.parse(file));
                        fail("a failed commit was reported as written");
                        return null;
                    } catch (SettingsBackup.ApplyFailed failed) {
                        return failed;
                    }
                });
        assertTrue("the switches are back, and the failure says they aren't", failure.rolledBack);
        assertEquals(before, store());
        assertTrue(Settings.HIDE_ADS.savedValue());
        assertTrue(Settings.DISABLE_UPDATE_CHECKS.savedValue());
    }

    @Test
    public void aRollbackThatFailsTooSaysSomeSwitchesMayHaveChanged() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false);
        Counts counts = new Counts();
        // The first commit lands and reports failure; the one putting it back never lands.
        SettingsBackup.ApplyFailed failure = withStore(
                counting(Setting.preferences.preferences, counts, () -> true, true), () -> {
                    try {
                        SettingsBackup.apply(SettingsBackup.parse(file));
                        fail("a failed commit was reported as written");
                        return null;
                    } catch (SettingsBackup.ApplyFailed failed) {
                        return failed;
                    }
                });
        assertFalse("a store left changed was reported as put back", failure.rolledBack);
        assertEquals(2, counts.commits.get());
    }

    /**
     * A rollback puts back what the file named and nothing else. A switch the file doesn't name,
     * saved the way its row saves it while the import's commit was still out, keeps that value in
     * the store and in the process.
     */
    @Test
    public void aRollbackLeavesASwitchSavedSinceAlone() throws Exception {
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        SharedPreferences real = Setting.preferences.preferences;
        SettingsBackup.ApplyFailed failure;
        try (FailingStore store = FailingStore.holding(FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING)) {
            Future<SettingsBackup.ApplyFailed> applied = Utils.submitOnBackgroundThread(() -> {
                try {
                    SettingsBackup.apply(snapshot);
                    return null;
                } catch (SettingsBackup.ApplyFailed failed) {
                    return failed;
                }
            });
            assertTrue("the import never reached its commit", store.awaitHeld());
            assertTrue(real.edit().putBoolean(Settings.NORMAL_PASTE.key, true).commit());
            BooleanSetting.privateSetValue(Settings.NORMAL_PASTE, true);
            store.letGo();
            failure = applied.get(5, TimeUnit.SECONDS);
        }
        assertNotNull("a failed commit was reported as written", failure);
        assertTrue("the switch the file named isn't back", failure.rolledBack);
        assertTrue(Settings.HIDE_ADS.savedValue());
        assertFalse(store().containsKey(Settings.HIDE_ADS.key));
        assertEquals("the rollback took a later write to another switch with it",
                true, store().get(Settings.NORMAL_PASTE.key));
        assertTrue(Settings.NORMAL_PASTE.savedValue());
    }

    /**
     * An editor that won't open, a value it refuses, a commit that answers false or throws, before
     * or after landing: each leaves both switches on the value the store still holds, which is what
     * a restart loads, and only then does the failure say nothing changed.
     */
    @Test
    public void everyFailedWriteLeavesTheLiveSwitchesOnWhatTheStoreKeeps() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false, Settings.DISABLE_UPDATE_CHECKS, false);
        Map<String, ?> before = store();
        for (FailingStore.Fault fault : new FailingStore.Fault[]{FailingStore.Fault.EDIT_THROWS,
                FailingStore.Fault.STAGE_THROWS, FailingStore.Fault.COMMIT_FALSE, FailingStore.Fault.COMMIT_THROWS,
                FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING}) {
            SettingsBackup.ApplyFailed failure = failedApply(file, fault);
            assertTrue(fault + " said the switches may have changed", failure.rolledBack);
            assertEquals(fault + " left the store changed", before, store());
            assertTrue(fault + " left a live switch changed", Settings.HIDE_ADS.savedValue());
            assertTrue(fault + " left a live switch changed", Settings.DISABLE_UPDATE_CHECKS.savedValue());
        }
    }

    /**
     * A rollback that doesn't land either says so, and the switches then hold what the store kept,
     * so the screen and the next start agree.
     */
    @Test
    public void aRollbackThatFailsSaysSoAndTheSwitchesHoldWhatTheStoreKept() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false, Settings.DISABLE_UPDATE_CHECKS, false);
        FailingStore.Fault[][] scripts = {
                {FailingStore.Fault.COMMIT_FALSE, FailingStore.Fault.LOST},
                {FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING, FailingStore.Fault.COMMIT_THROWS},
                {FailingStore.Fault.COMMIT_FALSE, FailingStore.Fault.EDIT_THROWS},
                {FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING, FailingStore.Fault.STAGE_THROWS}};
        for (FailingStore.Fault[] script : scripts) {
            String name = Arrays.toString(script);
            SettingsBackup.ApplyFailed failure = failedApply(file, script);
            assertFalse(name + " said the switches are back", failure.rolledBack);
            assertEquals(name, false, store().get(Settings.HIDE_ADS.key));
            assertFalse(name + " runs a switch the store doesn't hold", Settings.HIDE_ADS.savedValue());
            assertFalse(name + " runs a switch the store doesn't hold", Settings.DISABLE_UPDATE_CHECKS.savedValue());
            Settings.HIDE_ADS.resetToDefault();
            Settings.DISABLE_UPDATE_CHECKS.resetToDefault();
        }
    }

    /** What a failed import says is what the screen shows and the store holds. */
    @Test
    public void aFailedImportSaysWhatTheStoreKeptAndTheScreenShowsIt() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_ADS.key);

            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_THROWS)) {
                shownPreview().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                settle();
            }
            assertEquals("Couldn't import the settings. Nothing was changed.", ShadowToast.getTextOfLatestToast());
            assertTrue("the process runs a switch the file never managed to set", Settings.HIDE_ADS.savedValue());
            assertTrue(row.isChecked());
            assertFalse(store().containsKey(Settings.HIDE_ADS.key));

            ShadowToast.reset();
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_FALSE, FailingStore.Fault.LOST)) {
                shownPreview().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                settle();
            }
            assertEquals("Couldn't import or restore old settings. Check the switches.",
                    ShadowToast.getTextOfLatestToast());
            assertEquals(false, store().get(Settings.HIDE_ADS.key));
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertFalse("the screen shows a switch the store doesn't hold", row.isChecked());
        }
    }

    /**
     * The message filters go out as an array of their lines and come back as the list they were,
     * and a file from before them, or one that leaves a list out, leaves that list alone.
     */
    @Test
    public void theMessageFiltersRoundTripAsLines() throws Exception {
        Settings.MESSAGE_FILTERS_GROUPS.save("free crypto\n/\\bgiveaway\\b/\nÜberweisung");
        Settings.MESSAGE_FILTERS_CHANNELS.save("sponsored");
        String file = SettingsBackup.create();
        JSONObject settings = new JSONObject(file).getJSONObject("settings");
        org.json.JSONArray groups = settings.getJSONArray(Settings.MESSAGE_FILTERS_GROUPS.key);
        assertEquals(3, groups.length());
        assertEquals(Arrays.asList("free crypto", "/\\bgiveaway\\b/", "Überweisung"),
                Arrays.asList(groups.getString(0), groups.getString(1), groups.getString(2)));
        assertEquals(1, settings.getJSONArray(Settings.MESSAGE_FILTERS_CHANNELS.key).length());

        Settings.MESSAGE_FILTERS_GROUPS.save("");
        Settings.MESSAGE_FILTERS_CHANNELS.save("something else");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(0, snapshot.unknown);
        assertEquals(0, snapshot.switchChanges());
        assertEquals(2, snapshot.listChanges());
        SettingsBackup.Snapshot kept = SettingsBackup.Snapshot.fromBundle(snapshot.toBundle());
        assertEquals(snapshot.lists, kept.lists);
        assertEquals(2, SettingsBackup.apply(kept));
        assertEquals("free crypto\n/\\bgiveaway\\b/\nÜberweisung", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        assertEquals("sponsored", Settings.MESSAGE_FILTERS_CHANNELS.savedValue());
        assertEquals("a file read back is the file", file, SettingsBackup.create());

        // Blank and padded lines come in the way the editor saves them.
        JSONObject padded = new JSONObject(file);
        padded.getJSONObject("settings").put(Settings.MESSAGE_FILTERS_CHANNELS.key, new org.json.JSONArray(Arrays.asList("  spam ", "", "ads")));
        SettingsBackup.apply(SettingsBackup.parse(padded.toString()));
        assertEquals("spam\nads", Settings.MESSAGE_FILTERS_CHANNELS.savedValue());

        SettingsBackup.Snapshot older = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        assertTrue(older.lists.isEmpty());
        SettingsBackup.apply(older);
        assertEquals("a file without the lists left them alone", "spam\nads", Settings.MESSAGE_FILTERS_CHANNELS.savedValue());
    }

    @Test
    public void aFilterListThatIsNotAShortListOfShortLinesIsRefused() throws Exception {
        List<String> tooMany = new ArrayList<>();
        for (int i = 0; i <= app.hushtelegram.extension.telegram.misc.MessageFilters.MAX_FILTERS; i++) tooMany.add("word" + i);
        // Half as many lines as a list holds, each as long as a line may be, but three bytes a
        // character: past a list's limit with room left in the file, whose other settings keep growing.
        List<String> tooBig = new ArrayList<>();
        for (int i = 0; i < app.hushtelegram.extension.telegram.misc.MessageFilters.MAX_FILTERS / 2; i++) {
            tooBig.add(repeat('字', app.hushtelegram.extension.telegram.misc.MessageFilters.MAX_FILTER_CHARS));
        }
        for (Object bad : new Object[]{"spam", true, 1, JSONObject.NULL, new JSONObject(),
                new org.json.JSONArray(Arrays.asList("spam", 1)),
                new org.json.JSONArray(Collections.singletonList("two\nlines")),
                new org.json.JSONArray(Collections.singletonList("carriage\rreturn")),
                new org.json.JSONArray(Collections.singletonList(repeat('x', app.hushtelegram.extension.telegram.misc.MessageFilters.MAX_FILTER_CHARS + 1))),
                new org.json.JSONArray(tooMany), new org.json.JSONArray(tooBig)}) {
            JSONObject file = new JSONObject(SettingsBackup.create());
            file.getJSONObject("settings").put(Settings.MESSAGE_FILTERS_GROUPS.key, bad);
            assertEquals(printable(String.valueOf(bad)), SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
        }

        // A list stored too big to carry is left out of a file rather than making one the import refuses.
        Settings.MESSAGE_FILTERS_GROUPS.save(String.join("\n", tooBig));
        Settings.MESSAGE_FILTERS_CHANNELS.save(String.join("\n", tooBig.subList(0, 30)));
        SettingsBackup.Snapshot carried = SettingsBackup.parse(SettingsBackup.create());
        assertFalse(carried.lists.containsKey(Settings.MESSAGE_FILTERS_GROUPS));
        assertTrue(carried.lists.containsKey(Settings.MESSAGE_FILTERS_CHANNELS));
        Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
        Settings.MESSAGE_FILTERS_CHANNELS.resetToDefault();
        // A line that isn't a working filter, such as an expression edited by hand, still comes in:
        // the editor shows it and a chat leaves it out.
        JSONObject file = new JSONObject(SettingsBackup.create());
        file.getJSONObject("settings").put(Settings.MESSAGE_FILTERS_GROUPS.key,
                new org.json.JSONArray(Arrays.asList("/(unclosed/", "/(a+)+/", "/(?:(?=x)){16777215}(?!x)/")));
        assertEquals("/(unclosed/\n/(a+)+/\n/(?:(?=x)){16777215}(?!x)/",
                SettingsBackup.parse(file.toString()).lists.get(Settings.MESSAGE_FILTERS_GROUPS));
    }

    /**
     * Bookmarks (#79) go out as an array of their lines and come back added to the phone's own:
     * each message once, the phone's copy kept, newest first. A file without them leaves them alone,
     * and a phone with none writes no list.
     */
    @Test
    public void theBookmarksRoundTripAndJoinThePhonesOwn() throws Exception {
        assertFalse("no bookmarks, no list", new JSONObject(SettingsBackup.create()).getJSONObject("settings")
                .has(Settings.BOOKMARKS.key));
        String older = "5\t-100\t7\t3\t1700000000\t1000\tAnna\tFriends\thello";
        String newer = "5\t200\t9\t0\t1700000100\t3000\t\tBob\ta photo";
        Settings.BOOKMARKS.save(newer + "\n" + older);
        String file = SettingsBackup.create();
        org.json.JSONArray marks = new JSONObject(file).getJSONObject("settings").getJSONArray(Settings.BOOKMARKS.key);
        assertEquals(2, marks.length());
        assertEquals(Arrays.asList(newer, older), Arrays.asList(marks.getString(0), marks.getString(1)));

        // Since the file: one bookmark gone, one made, and one of the file's read again with a new preview.
        String since = "6\t300\t4\t0\t1700000200\t2000\tCara\tWork\tlater";
        String reread = "5\t200\t9\t0\t1700000100\t500\t\tBob\tedited";
        Settings.BOOKMARKS.save(since + "\n" + reread);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(0, snapshot.unknown);
        SettingsBackup.Snapshot kept = SettingsBackup.Snapshot.fromBundle(snapshot.toBundle());
        assertEquals(snapshot.bookmarks, kept.bookmarks);
        assertEquals(1, SettingsBackup.apply(kept));
        assertEquals(since + "\n" + older + "\n" + reread, Settings.BOOKMARKS.savedValue());
        assertEquals("the same file again changes nothing", 0, SettingsBackup.apply(SettingsBackup.parse(file)));

        SettingsBackup.Snapshot without = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        assertNull(without.bookmarks);
        SettingsBackup.apply(without);
        assertEquals("a file without bookmarks left them alone", since + "\n" + older + "\n" + reread,
                Settings.BOOKMARKS.savedValue());
    }

    @Test
    public void aBookmarkListThatIsNotOneIsRefused() throws Exception {
        String good = "5\t-100\t7\t3\t1700000000\t1000\tAnna\tFriends\thello";
        List<String> tooMany = new ArrayList<>();
        for (int i = 1; i <= app.hushtelegram.extension.telegram.misc.Bookmarks.MAX + 1; i++) {
            tooMany.add("5\t-100\t" + i + "\t0\t1700000000\t" + i + "\t\tFriends\thello");
        }
        for (Object bad : new Object[]{good, true, 1, JSONObject.NULL, new JSONObject(),
                new org.json.JSONArray(Arrays.asList(good, 1)),
                new org.json.JSONArray(Collections.singletonList("not a bookmark")),
                new org.json.JSONArray(Collections.singletonList("5\t0\t7\t0\t1\t1\t\tA\tb")),
                new org.json.JSONArray(Collections.singletonList(good + "\n" + good)),
                new org.json.JSONArray(Collections.singletonList(good.replace("hello", "hel\rlo"))),
                new org.json.JSONArray(tooMany)}) {
            JSONObject file = new JSONObject(SettingsBackup.create());
            file.getJSONObject("settings").put(Settings.BOOKMARKS.key, bad);
            assertEquals(printable(String.valueOf(bad)), SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
        }
        // Exactly as many as the list keeps come in.
        JSONObject full = new JSONObject(SettingsBackup.create());
        full.getJSONObject("settings").put(Settings.BOOKMARKS.key, new org.json.JSONArray(tooMany.subList(0, tooMany.size() - 1)));
        SettingsBackup.apply(SettingsBackup.parse(full.toString()));
        assertEquals(app.hushtelegram.extension.telegram.misc.Bookmarks.MAX,
                app.hushtelegram.extension.telegram.misc.Bookmarks.count(Settings.BOOKMARKS.savedValue()));
    }

    /**
     * The sticker size goes out as its number and comes back only as one of the choices, and a
     * file from before it leaves the size alone.
     */
    @Test
    public void theStickerSizeRoundTripsAsOneOfItsChoices() throws Exception {
        Settings.STICKER_SIZE.save(150);
        String file = SettingsBackup.create();
        assertEquals(150, new JSONObject(file).getJSONObject("settings").get(Settings.STICKER_SIZE.key));

        Settings.STICKER_SIZE.save(50);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(0, snapshot.switchChanges());
        assertEquals(0, snapshot.listChanges());
        assertTrue(snapshot.sizeChanges());
        SettingsBackup.Snapshot kept = SettingsBackup.Snapshot.fromBundle(snapshot.toBundle());
        assertEquals(snapshot.numbers, kept.numbers);
        assertEquals(1, SettingsBackup.apply(kept));
        assertEquals(150, (int) Settings.STICKER_SIZE.savedValue());
        assertEquals("a file read back is the file", file, SettingsBackup.create());
        assertFalse(SettingsBackup.parse(file).sizeChanges());

        SettingsBackup.Snapshot older = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        assertTrue(older.numbers.isEmpty());
        SettingsBackup.apply(older);
        assertEquals("a file without the size left it alone", 150, (int) Settings.STICKER_SIZE.savedValue());

        for (Object bad : new Object[]{100, 0, -75, 1000, 75.5, "75", true, JSONObject.NULL, new org.json.JSONArray()}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.STICKER_SIZE.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        // A saved state is read back as strictly: a size that isn't a choice is left out, and only the
        // days recordings stay, the avatar size, the background's dim, the days kept messages stay, the
        // sticker panel's size, the banner's opacity and zoom, the double tap skip, the recent

        // stickers count, the cache size limit, the pitch in calls and the edit history's file size and hours come back.
        Set<Object> others = new HashSet<>(Arrays.asList(Settings.RECORD_CALLS_KEEP_DAYS, Settings.CHAT_LIST_AVATAR_SIZE,
                Settings.LIST_BACKGROUND_DIM, Settings.KEEP_DELETED_DAYS, Settings.STICKER_PANEL_SIZE,
                Settings.CHAT_LIST_BANNER_OPACITY, Settings.CHAT_LIST_BANNER_ZOOM, Settings.VIDEO_SEEK_SECONDS, Settings.RECENT_STICKERS,
                Settings.CACHE_SIZE_LIMIT, Settings.CALL_VOICE_PITCH, Settings.KEEP_EDIT_FILES_MB, Settings.KEEP_EDIT_HOURS,
                Settings.DOWNLOAD_LIMIT_WIFI, Settings.DOWNLOAD_LIMIT_MOBILE));
        Bundle state = snapshot.toBundle();
        state.getBundle("numbers").putInt(Settings.STICKER_SIZE.key, 100);
        assertEquals(others, new HashSet<Object>(SettingsBackup.Snapshot.fromBundle(state).numbers.keySet()));
        state.getBundle("numbers").putString(Settings.STICKER_SIZE.key, "150");
        assertEquals(others, new HashSet<Object>(SettingsBackup.Snapshot.fromBundle(state).numbers.keySet()));
    }

    /** The chat list's avatar size goes out as its number, comes back only as one of its choices and shows in the preview (#89). */
    @Test
    public void theAvatarSizeRoundTripsAsOneOfItsChoicesAndShowsInThePreview() throws Exception {
        Settings.CHAT_LIST_AVATAR_SIZE.save(120);
        String file = SettingsBackup.create();
        assertEquals(120, new JSONObject(file).getJSONObject("settings").get(Settings.CHAT_LIST_AVATAR_SIZE.key));
        for (Object bad : new Object[]{100, 0, -80, 75, 1000, 80.5, "80", true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CHAT_LIST_AVATAR_SIZE.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.CHAT_LIST_AVATAR_SIZE.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Avatar size: 80% to 120%", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(120, (int) Settings.CHAT_LIST_AVATAR_SIZE.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.CHAT_LIST_AVATAR_SIZE.resetToDefault();
        }
    }

    /**
     * The chat list banner's opacity and picture zoom (#116) go out as their numbers, come back only
     * as percents their rows offer and show in the preview.
     */
    @Test
    public void theBannerOpacityAndZoomRoundTripAsTheirChoicesAndShowInThePreview() throws Exception {
        Settings.CHAT_LIST_BANNER_OPACITY.save(60);
        Settings.CHAT_LIST_BANNER_ZOOM.save(150);
        String file = SettingsBackup.create();
        JSONObject written = new JSONObject(file).getJSONObject("settings");
        assertEquals(60, written.get(Settings.CHAT_LIST_BANNER_OPACITY.key));
        assertEquals(150, written.get(Settings.CHAT_LIST_BANNER_ZOOM.key));
        for (Object bad : new Object[]{0, 10, 50, 110, -60, 60.5, "60", true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CHAT_LIST_BANNER_OPACITY.key, bad);
            assertEquals("opacity " + bad, SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        for (Object bad : new Object[]{0, 50, 110, 130, 250, 150.5, "150", true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CHAT_LIST_BANNER_ZOOM.key, bad);
            assertEquals("zoom " + bad, SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.CHAT_LIST_BANNER_OPACITY.resetToDefault();
        Settings.CHAT_LIST_BANNER_ZOOM.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            String message = String.valueOf(shadowOf(preview).getMessage());
            assertTrue(message, message.contains("Banner opacity: 100% to 60%"));
            assertTrue(message, message.contains("Banner picture zoom: 100% to 150%"));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(60, (int) Settings.CHAT_LIST_BANNER_OPACITY.savedValue());
            assertEquals(150, (int) Settings.CHAT_LIST_BANNER_ZOOM.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.CHAT_LIST_BANNER_OPACITY.resetToDefault();
            Settings.CHAT_LIST_BANNER_ZOOM.resetToDefault();
        }
    }

    /**
     * How far a double tap skips a video (#160) goes out as its seconds, comes back only as a length
     * the row offers and shows by name in the preview.
     */
    @Test
    public void theDoubleTapSkipRoundTripsAsItsChoicesAndShowsInThePreview() throws Exception {
        Settings.VIDEO_SEEK_SECONDS.save(5);
        String file = SettingsBackup.create();
        assertEquals(5, new JSONObject(file).getJSONObject("settings").get(Settings.VIDEO_SEEK_SECONDS.key));
        for (Object bad : new Object[]{0, 1, 4, 15, 31, 60, -5, 5.5, "5", true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.VIDEO_SEEK_SECONDS.key, bad);
            assertEquals("seek " + bad, SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.VIDEO_SEEK_SECONDS.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            String message = String.valueOf(shadowOf(preview).getMessage());
            assertTrue(message, message.contains("Double tap skips: 10 seconds, like Telegram to 5 seconds"));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(5, (int) Settings.VIDEO_SEEK_SECONDS.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.VIDEO_SEEK_SECONDS.resetToDefault();
        }
    }

    /**
     * The title emoji goes out as the text it is and comes back only as text the editor would have
     * saved, and a file from before it leaves the text alone.
     */
    @Test
    public void theTitleEmojiRoundTripsAsTextTheTitleCanShow() throws Exception {
        String tree = new String(Character.toChars(0x1F384));
        Settings.TITLE_EMOJI.save(tree);
        String file = SettingsBackup.create();
        assertEquals(tree, new JSONObject(file).getJSONObject("settings").get(Settings.TITLE_EMOJI.key));

        Settings.TITLE_EMOJI.save("");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(0, snapshot.switchChanges());
        assertEquals("it isn't a filter list", 0, snapshot.listChanges());
        assertFalse(snapshot.sizeChanges());
        assertTrue(snapshot.titleEmojiChanges());
        SettingsBackup.Snapshot kept = SettingsBackup.Snapshot.fromBundle(snapshot.toBundle());
        assertEquals(snapshot.texts, kept.texts);
        assertEquals(1, SettingsBackup.apply(kept));
        assertEquals(tree, Settings.TITLE_EMOJI.savedValue());
        assertEquals("a file read back is the file", file, SettingsBackup.create());
        assertFalse(SettingsBackup.parse(file).titleEmojiChanges());

        SettingsBackup.Snapshot older = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        assertTrue(older.texts.isEmpty());
        SettingsBackup.apply(older);
        assertEquals("a file without the text left it alone", tree, Settings.TITLE_EMOJI.savedValue());

        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i <= app.hushtelegram.extension.telegram.misc.TitleEmoji.MAX_CODE_POINTS; i++) tooLong.append(tree);
        String turned = new String(Character.toChars(0x202E)) + tree;
        for (Object bad : new Object[]{tooLong.toString(), " " + tree, "a\nb", turned, 1, true, JSONObject.NULL, new org.json.JSONArray()}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.TITLE_EMOJI.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        // Empty is a choice: it clears the text.
        JSONObject cleared = new JSONObject(file);
        cleared.getJSONObject("settings").put(Settings.TITLE_EMOJI.key, "");
        assertEquals("", SettingsBackup.parse(cleared.toString()).texts.get(Settings.TITLE_EMOJI));

        // A saved state is read back as strictly: text the title can't show is left out, and only
        // the file's other texts come back.
        Bundle state = snapshot.toBundle();
        state.getBundle("texts").putString(Settings.TITLE_EMOJI.key, tooLong.toString());
        Set<StringSetting> others = new java.util.HashSet<>(Arrays.asList(Settings.GALLERY_FOLDER, Settings.TRANSLATE_TARGET, Settings.TRANSLATE_TYPED_TARGET, Settings.STORAGE_FOLDER_NAME, Settings.FOLDER_ICON_PACK,
                Settings.SAVE_KINDS_LEFT_OUT, Settings.RECORD_CALLS_WHICH, Settings.CHAT_LIST_TITLE_TEXT, Settings.LINK_PREVIEW_RULE_LIST, Settings.TEXT_REPLACEMENT_LIST, Settings.KEPT_REMOVED_CHATS, Settings.CHAT_LIST_BANNER, Settings.VOICE_CHANGER,
                Settings.LOCAL_NAME_LIST, Settings.IGNORED_USERS, Settings.PICKED_FILTERS, Settings.IGNORED_IN_GROUPS, Settings.HIDDEN_VOICES, Settings.HIDDEN_PROFILE_PICTURES, Settings.STORAGE_KINDS_LEFT_OUT, Settings.REACTION_CHATS_LEFT_OUT, Settings.READ_AS_TEXT_LANGUAGE, Settings.CALL_VOICE, Settings.CODE_FONT,
                Settings.KEEP_EDIT_KINDS_LEFT_OUT, Settings.DELETED_MARK, Settings.EDITED_MARK, Settings.IP_FIRST));
        assertEquals(others, SettingsBackup.Snapshot.fromBundle(state).texts.keySet());
        state.getBundle("texts").putInt(Settings.TITLE_EMOJI.key, 1);
        assertEquals(others, SettingsBackup.Snapshot.fromBundle(state).texts.keySet());
    }

    /** Telegram's folder name goes out as typed and only comes back as one the row would save (#7). */
    @Test
    public void theStorageFolderNameRoundTripsOnlyAsAFolderUnderInternalStorage() throws Exception {
        try {
            Settings.STORAGE_FOLDER_NAME.save("Plus");
            JSONObject file = new JSONObject(SettingsBackup.create());
            assertEquals("Plus", file.getJSONObject("settings").get(Settings.STORAGE_FOLDER_NAME.key));

            Settings.STORAGE_FOLDER_NAME.resetToDefault();
            assertEquals("Plus", SettingsBackup.parse(file.toString()).texts.get(Settings.STORAGE_FOLDER_NAME));

            for (String bad : new String[] {"../../data", "Android/data", "a/../b", "a:b"}) {
                file.getJSONObject("settings").put(Settings.STORAGE_FOLDER_NAME.key, bad);
                assertEquals(bad, SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
            }

            file.getJSONObject("settings").put(Settings.STORAGE_FOLDER_NAME.key, "Plus");
            assertTrue("a file that only moves the folder says so", SettingsBackup.parse(file.toString()).storageFolderNameChanges());
        } finally {
            Settings.STORAGE_FOLDER_NAME.resetToDefault();
        }
    }

    /** What to copy goes out as the kinds left out and only comes back as a list the row could save (#57). */
    @Test
    public void whatToCopyRoundTripsOnlyAsAListTheRowWouldSave() throws Exception {
        try {
            Settings.SAVE_KINDS_LEFT_OUT.save("MUSIC,VOICE");
            JSONObject file = new JSONObject(SettingsBackup.create());
            assertEquals("MUSIC,VOICE", file.getJSONObject("settings").get(Settings.SAVE_KINDS_LEFT_OUT.key));

            Settings.SAVE_KINDS_LEFT_OUT.resetToDefault();
            assertEquals("MUSIC,VOICE", SettingsBackup.parse(file.toString()).texts.get(Settings.SAVE_KINDS_LEFT_OUT));

            for (String bad : new String[] {"ALL", "VOICE,MUSIC", "DOCUMENTS,MUSIC,PHOTOS,VIDEOS,VOICE", "../x", "MUSIC,"}) {
                file.getJSONObject("settings").put(Settings.SAVE_KINDS_LEFT_OUT.key, bad);
                assertEquals(bad, SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
            }
        } finally {
            Settings.SAVE_KINDS_LEFT_OUT.resetToDefault();
        }
    }

    /** Where to hide reactions goes out as the kinds of chats left alone and only comes back as a list the row could save. */
    @Test
    public void whereToHideReactionsRoundTripsOnlyAsAListTheRowWouldSave() throws Exception {
        try {
            Settings.REACTION_CHATS_LEFT_OUT.save("PRIVATE,GROUPS");
            JSONObject file = new JSONObject(SettingsBackup.create());
            assertEquals("PRIVATE,GROUPS", file.getJSONObject("settings").get(Settings.REACTION_CHATS_LEFT_OUT.key));

            Settings.REACTION_CHATS_LEFT_OUT.resetToDefault();
            assertEquals("PRIVATE,GROUPS", SettingsBackup.parse(file.toString()).texts.get(Settings.REACTION_CHATS_LEFT_OUT));

            for (String bad : new String[] {"ALL", "GROUPS,PRIVATE", "PRIVATE,GROUPS,CHANNELS", "GROUPS,"}) {
                file.getJSONObject("settings").put(Settings.REACTION_CHATS_LEFT_OUT.key, bad);
                assertEquals(bad, SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
            }

            file.getJSONObject("settings").remove(Settings.REACTION_CHATS_LEFT_OUT.key);
            assertFalse("a file from before still imports", SettingsBackup.parse(file.toString()).texts.containsKey(Settings.REACTION_CHATS_LEFT_OUT));
        } finally {
            Settings.REACTION_CHATS_LEFT_OUT.resetToDefault();
        }
    }

    /**
     * Folders to keep in shared storage goes out as the folders kept back and only comes back as a
     * list the row could save (#164). A file from before it has no such line and still imports.
     */
    @Test
    public void sharedStorageFoldersRoundTripOnlyAsAListTheRowWouldSave() throws Exception {
        try {
            Settings.STORAGE_KINDS_LEFT_OUT.save("VIDEO,STORIES");
            JSONObject file = new JSONObject(SettingsBackup.create());
            assertEquals("VIDEO,STORIES", file.getJSONObject("settings").get(Settings.STORAGE_KINDS_LEFT_OUT.key));

            Settings.STORAGE_KINDS_LEFT_OUT.resetToDefault();
            assertEquals("VIDEO,STORIES", SettingsBackup.parse(file.toString()).texts.get(Settings.STORAGE_KINDS_LEFT_OUT));

            for (String bad : new String[] {"ALL", "STORIES,VIDEO", "IMAGES,VIDEO,AUDIO,DOCUMENTS,FILES,STORIES", "MUSIC", "VIDEO,"}) {
                file.getJSONObject("settings").put(Settings.STORAGE_KINDS_LEFT_OUT.key, bad);
                assertEquals(bad, SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
            }

            file.getJSONObject("settings").remove(Settings.STORAGE_KINDS_LEFT_OUT.key);
            assertFalse("a file from before still imports, keeping every folder moving",
                    SettingsBackup.parse(file.toString()).texts.containsKey(Settings.STORAGE_KINDS_LEFT_OUT));
        } finally {
            Settings.STORAGE_KINDS_LEFT_OUT.resetToDefault();
        }
    }

    /** The gallery folder goes out as its choice and comes back only as one, never as a path (#30). */
    @Test
    public void theGalleryFolderRoundTripsOnlyAsOneOfItsChoices() throws Exception {
        String dcim = app.hushtelegram.extension.telegram.misc.GalleryFolder.DCIM;
        Settings.GALLERY_FOLDER.save(dcim);
        String file = SettingsBackup.create();
        assertEquals(dcim, new JSONObject(file).getJSONObject("settings").get(Settings.GALLERY_FOLDER.key));

        Settings.GALLERY_FOLDER.resetToDefault();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(0, snapshot.switchChanges());
        assertEquals("it isn't a filter list", 0, snapshot.listChanges());
        assertFalse(snapshot.titleEmojiChanges());
        assertTrue(snapshot.galleryFolderChanges());
        assertEquals(1, SettingsBackup.apply(SettingsBackup.Snapshot.fromBundle(snapshot.toBundle())));
        assertEquals(dcim, Settings.GALLERY_FOLDER.savedValue());
        assertEquals("a file read back is the file", file, SettingsBackup.create());

        for (Object bad : new Object[]{"DCIM/Telegram/", "../../Android/data/", "/storage/emulated/0/DCIM", "Dcim", " dcim", 1, true,
                JSONObject.NULL, new org.json.JSONArray()}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.GALLERY_FOLDER.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        // Empty is a choice: Telegram's own folders.
        JSONObject telegrams = new JSONObject(file);
        telegrams.getJSONObject("settings").put(Settings.GALLERY_FOLDER.key, "");
        assertEquals("", SettingsBackup.parse(telegrams.toString()).texts.get(Settings.GALLERY_FOLDER));

        Bundle state = snapshot.toBundle();
        state.getBundle("texts").putString(Settings.GALLERY_FOLDER.key, "../DCIM");
        assertFalse(SettingsBackup.Snapshot.fromBundle(state).texts.containsKey(Settings.GALLERY_FOLDER));
    }

    /** The translation language goes out as its code and comes back only as one of the codes (#35). */
    @Test
    public void theTranslationLanguageRoundTripsOnlyAsOneOfItsCodes() throws Exception {
        Settings.TRANSLATE_TARGET.save("fa");
        String file = SettingsBackup.create();
        assertEquals("fa", new JSONObject(file).getJSONObject("settings").get(Settings.TRANSLATE_TARGET.key));

        Settings.TRANSLATE_TARGET.resetToDefault();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(0, snapshot.switchChanges());
        assertEquals("it isn't a filter list", 0, snapshot.listChanges());
        assertFalse(snapshot.galleryFolderChanges());
        assertTrue(snapshot.translateTargetChanges());
        assertEquals(1, SettingsBackup.apply(SettingsBackup.Snapshot.fromBundle(snapshot.toBundle())));
        assertEquals("fa", Settings.TRANSLATE_TARGET.savedValue());
        assertEquals("a file read back is the file", file, SettingsBackup.create());

        for (Object bad : new Object[]{"xx", "FA", " fa", "fa-IR", "../fa", 1, true, JSONObject.NULL, new org.json.JSONArray()}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.TRANSLATE_TARGET.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        // Empty is a choice: Telegram's language.
        JSONObject telegrams = new JSONObject(file);
        telegrams.getJSONObject("settings").put(Settings.TRANSLATE_TARGET.key, "");
        assertEquals("", SettingsBackup.parse(telegrams.toString()).texts.get(Settings.TRANSLATE_TARGET));

        Bundle state = snapshot.toBundle();
        state.getBundle("texts").putString(Settings.TRANSLATE_TARGET.key, "xx");
        assertFalse(SettingsBackup.Snapshot.fromBundle(state).texts.containsKey(Settings.TRANSLATE_TARGET));
    }

    /** The language Read as text listens for goes out as its tag and comes back only as one (#124). */
    @Test
    public void theReadAsTextLanguageRoundTripsOnlyAsALanguageTag() throws Exception {
        Settings.READ_AS_TEXT_LANGUAGE.save("de-DE");
        String file = SettingsBackup.create();
        assertEquals("de-DE", new JSONObject(file).getJSONObject("settings").get(Settings.READ_AS_TEXT_LANGUAGE.key));
        Settings.READ_AS_TEXT_LANGUAGE.resetToDefault();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(1, SettingsBackup.apply(SettingsBackup.Snapshot.fromBundle(snapshot.toBundle())));
        assertEquals("de-DE", Settings.READ_AS_TEXT_LANGUAGE.savedValue());
        for (Object bad : new Object[]{"d", "de_DE", " de", "de-", "../de", 1, true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.READ_AS_TEXT_LANGUAGE.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        // Empty is a choice: the phone's language.
        JSONObject phones = new JSONObject(file);
        phones.getJSONObject("settings").put(Settings.READ_AS_TEXT_LANGUAGE.key, "");
        assertEquals("", SettingsBackup.parse(phones.toString()).texts.get(Settings.READ_AS_TEXT_LANGUAGE));
    }

    // ---- Refusals ------------------------------------------------------------------------------

    @Test
    public void aFileThatIsNotOneJsonObjectIsDamaged() throws Exception {
        String good = SettingsBackup.create();
        for (String bad : new String[]{good.substring(0, good.length() / 2), "[]", good + "{}", good + " x",
                "just some text", good.replace("\"schema\"", "schema"), good + '\0', "",
                // Numbers past what BigDecimal can hold: these used to escape every refusal.
                "{\"format\":\"hushtelegram-settings\",\"schema\":1,\"settings\":{\"later\":1e9999999999}}",
                "{\"format\":\"hushtelegram-settings\",\"schema\":1e9999999999,\"settings\":{}}"}) {
            assertEquals(printable(bad), SettingsBackup.Reason.DAMAGED, reasonFor(bad));
        }
        // An editor's byte order mark isn't damage.
        assertEquals(0, SettingsBackup.parse((char) 0xFEFF + good).unknown);
    }

    @Test
    public void anOversizedFileIsRefusedWithoutBeingReadWhole() throws Exception {
        String good = SettingsBackup.create();
        int room = SettingsBackup.MAX_BYTES - good.getBytes(StandardCharsets.UTF_8).length;
        String full = good + repeat(' ', room);
        assertEquals("a file of exactly the limit is refused", SettingsBackup.MAX_BYTES,
                full.getBytes(StandardCharsets.UTF_8).length);
        assertEquals(0, SettingsBackup.parse(full).unknown);
        assertEquals(SettingsBackup.Reason.SIZE, reasonFor(full + " "));

        byte[] atTheLimit = full.getBytes(StandardCharsets.UTF_8);
        assertEquals(full, SettingsBackup.read(new ByteArrayInputStream(atTheLimit)));
        byte[] over = (full + " ").getBytes(StandardCharsets.UTF_8);
        assertEquals(SettingsBackup.Reason.SIZE, readReason(new ByteArrayInputStream(over)));

        // A stream that never ends is given up on just past the limit, not read into memory.
        AtomicInteger pulled = new AtomicInteger();
        InputStream endless = new InputStream() {
            @Override public int read() {
                pulled.incrementAndGet();
                return ' ';
            }

            @Override public int read(byte[] buffer, int offset, int length) {
                Arrays.fill(buffer, offset, offset + length, (byte) ' ');
                pulled.addAndGet(length);
                return length;
            }
        };
        assertEquals(SettingsBackup.Reason.SIZE, readReason(endless));
        assertTrue("read " + pulled.get() + " bytes of an endless stream",
                pulled.get() <= SettingsBackup.MAX_BYTES + 8192);
    }

    @Test
    public void aNameGivenTwiceIsRefused() throws Exception {
        String key = Settings.HIDE_ADS.key;
        String twice = "{\"format\":\"hushtelegram-settings\",\"schema\":1,\"settings\":{\"" + key + "\":false,\""
                + key + "\":true}}";
        assertEquals(SettingsBackup.Reason.DUPLICATE, reasonFor(twice));
        assertEquals(SettingsBackup.Reason.DUPLICATE, reasonFor(
                "{\"format\":\"hushtelegram-settings\",\"format\":\"hushtelegram-settings\",\"schema\":1,\"settings\":{}}"));
        assertEquals("a name repeated inside a name this build doesn't know", SettingsBackup.Reason.DUPLICATE,
                reasonFor("{\"format\":\"hushtelegram-settings\",\"schema\":1,\"settings\":{\"later\":{\"a\":1,\"a\":2}}}"));
        // The same name in two different objects is two names.
        assertEquals(0, SettingsBackup.parse(
                "{\"format\":\"hushtelegram-settings\",\"schema\":1,\"settings\":{\"" + key + "\":false}}").unknown);
    }

    @Test
    public void aValueThatIsNotTrueOrFalseIsRefused() throws Exception {
        for (Object bad : new Object[]{"false", "true", 0, 1, JSONObject.NULL, new JSONObject(), new org.json.JSONArray(),
                1.5}) {
            JSONObject file = new JSONObject(SettingsBackup.create());
            file.getJSONObject("settings").put(Settings.DISABLE_ANALYTICS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
        }
    }

    @Test
    public void aFileFromANewerVersionIsRefused() throws Exception {
        JSONObject newer = new JSONObject(SettingsBackup.create()).put("schema", SettingsBackup.SCHEMA + 1);
        assertEquals(SettingsBackup.Reason.SCHEMA, reasonFor(newer.toString()));
        assertEquals(SettingsBackup.Reason.SCHEMA, reasonFor(new JSONObject(SettingsBackup.create()).put("schema", 99).toString()));
        // Anything else where the version goes was never written by HushTelegram.
        String good = SettingsBackup.create();
        for (String version : new String[]{"0", "-1", "\"1\"", "1.0", "1.5", "4294967297", "null", "true", "[1]"}) {
            String bad = good.replace("\"schema\": 1", "\"schema\": " + version);
            assertTrue("the replacement missed", !bad.equals(good));
            assertEquals(version, SettingsBackup.Reason.FORMAT, reasonFor(bad));
        }
        JSONObject none = new JSONObject(good);
        none.remove("schema");
        assertEquals(SettingsBackup.Reason.FORMAT, reasonFor(none.toString()));
    }

    @Test
    public void aFileThatIsNotHushTelegramsIsRefused() throws Exception {
        String good = SettingsBackup.create();
        assertEquals(SettingsBackup.Reason.FORMAT, reasonFor(new JSONObject(good).put("format", "hushfeed-settings").toString()));
        assertEquals(SettingsBackup.Reason.FORMAT, reasonFor(new JSONObject(good).put("format", 1).toString()));
        JSONObject noFormat = new JSONObject(good);
        noFormat.remove("format");
        assertEquals(SettingsBackup.Reason.FORMAT, reasonFor(noFormat.toString()));
        assertEquals(SettingsBackup.Reason.FORMAT, reasonFor(new JSONObject(good).put("settings", "all of them").toString()));
        JSONObject noSettings = new JSONObject(good);
        noSettings.remove("settings");
        assertEquals(SettingsBackup.Reason.FORMAT, reasonFor(noSettings.toString()));
    }

    @Test
    public void bytesThatAreNotUtf8AreRefused() {
        assertEquals(SettingsBackup.Reason.ENCODING,
                readReason(new ByteArrayInputStream(new byte[]{'{', (byte) 0xC3, (byte) 0x28, '}'})));
        assertEquals(SettingsBackup.Reason.UNREADABLE, readReason(null));
        assertEquals(SettingsBackup.Reason.UNREADABLE, readReason(new InputStream() {
            @Override public int read() throws java.io.IOException {
                throw new java.io.IOException("content://provider/document/private-name.json went away");
            }
        }));
    }

    /**
     * A name this build doesn't know is counted for the preview and left alone, Pause and debug
     * logging included: naming them in a file changes neither.
     */
    @Test
    public void unknownNamesAreCountedAndLeftAlone() throws Exception {
        JSONObject file = new JSONObject(SettingsBackup.create()).put("exported_by", "a newer build");
        file.getJSONObject("settings")
                .put(Settings.DISABLE_ANALYTICS.key, false)
                .put(BaseSettings.PAUSED.key, true)
                .put(BaseSettings.DEBUG.key, true)
                .put("hushtelegram_kept_by_a_later_version", "whatever that version keeps here");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file.toString());
        assertEquals(4, snapshot.unknown);
        assertEquals(1, snapshot.changes().size());
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertFalse(Settings.DISABLE_ANALYTICS.savedValue());
        assertFalse("a file paused HushTelegram", BaseSettings.PAUSED.savedValue());
        assertFalse("a file turned on debug logging", BaseSettings.DEBUG.savedValue());
    }

    /** Keys of switches that unlocked paid Telegram features, and the lists they kept, which no build has any more. */
    private static final List<String> REMOVED_PAID_SWITCHES = Arrays.asList(
            "hushtelegram_unlock_premium", "hushtelegram_story_save_button", "hushtelegram_local_emoji_status",
            "hushtelegram_unlock_premium_icons", "hushtelegram_move_all_chats", "hushtelegram_keep_more_favorites",
            "hushtelegram_local_pins", "hushtelegram_local_pinned_chats", "hushtelegram_local_pins_order");

    /**
     * A file saved while the paid-feature switches still existed imports: their names are left out
     * like any unknown one, nothing writes them, and every other value in the file lands.
     */
    @Test
    public void aFileWithTheRemovedPaidSwitchesStillImports() throws Exception {
        JSONObject file = new JSONObject(fileWith(Settings.DISABLE_ANALYTICS, false, Settings.HIDE_ADS, false));
        for (String removed : REMOVED_PAID_SWITCHES) file.getJSONObject("settings").put(removed, true);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file.toString());
        assertEquals(REMOVED_PAID_SWITCHES.size(), snapshot.unknown);
        assertEquals(2, SettingsBackup.apply(snapshot));
        assertFalse(Settings.DISABLE_ANALYTICS.savedValue());
        assertFalse(Settings.HIDE_ADS.savedValue());
        Map<String, ?> saved = store();
        for (String removed : REMOVED_PAID_SWITCHES) assertFalse(removed + " was written", saved.containsKey(removed));
    }

    @Test
    public void aFileThatNamesSomeSwitchesLeavesTheRestAlone() throws Exception {
        Settings.DISABLE_UPDATE_CHECKS.save(false);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        assertEquals(1, snapshot.values.size());
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertFalse("a switch the file didn't name was reset", Settings.DISABLE_UPDATE_CHECKS.savedValue());
        assertTrue(Settings.DISABLE_ANALYTICS.savedValue());
    }

    @Test
    public void aWaitingImportSurvivesAsABundle() throws Exception {
        JSONObject file = new JSONObject(fileWith(Settings.DISABLE_ANALYTICS, false, Settings.DISABLE_UPDATE_CHECKS, true));
        file.getJSONObject("settings").put("later_switch", true);
        SettingsBackup.Snapshot read = SettingsBackup.parse(file.toString());
        SettingsBackup.Snapshot back = SettingsBackup.Snapshot.fromBundle(read.toBundle());
        assertNotNull(back);
        assertEquals(read.values, back.values);
        assertEquals(1, back.unknown);

        // A saved state is read back as strictly as a file: only switches on the list, as true or false.
        Bundle state = read.toBundle();
        Bundle switches = state.getBundle("switches");
        switches.putBoolean(BaseSettings.PAUSED.key, true);
        switches.putString(Settings.HIDE_ADS.key, "false");
        SettingsBackup.Snapshot filtered = SettingsBackup.Snapshot.fromBundle(state);
        assertEquals(read.values, filtered.values);
        assertNull(SettingsBackup.Snapshot.fromBundle(null));
        assertNull(SettingsBackup.Snapshot.fromBundle(new Bundle()));
        Bundle negative = read.toBundle();
        negative.putInt("unknown", -1);
        assertNull(SettingsBackup.Snapshot.fromBundle(negative));
    }

    @Test
    public void everyRefusalHasItsOwnSentence() {
        Set<String> sentences = new HashSet<>();
        for (SettingsBackup.Reason reason : SettingsBackup.Reason.values()) {
            String sentence = SettingsBackupPreference.refusal(reason);
            assertTrue(reason + ": " + sentence, sentence.endsWith("Nothing was changed."));
            sentences.add(sentence);
        }
        assertEquals("two refusals read the same", SettingsBackup.Reason.values().length, sentences.size());
    }

    // ---- The screen and the picker ------------------------------------------------------------

    @Test
    @Config(sdk = {28, 30, 33, 36})
    public void exportWritesTheFileThroughTheSystemPicker() throws Exception {
        Settings.DISABLE_ANALYTICS.save(false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            ShadowActivity.IntentForResult started = tap(activity, page, EXPORT_ROW);
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, started.intent.getAction());
            assertEquals(SettingsBackupPreference.EXPORT, started.requestCode);
            assertEquals("application/json", started.intent.getType());
            assertTrue(started.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            String name = started.intent.getStringExtra(Intent.EXTRA_TITLE);
            assertTrue("the picker would suggest " + name, name.matches("hushtelegram-settings-\\d{8}-\\d{6}\\.json"));

            Uri uri = SettingsFileProvider.put(AUTHORITY, "export.json", new byte[0]);
            shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, new Intent().setData(uri));
            settle();

            assertEquals("Settings exported.", ShadowToast.getTextOfLatestToast());
            assertEquals(SettingsBackup.create(), new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8));
            assertTrue(page.findPreference(EXPORT_ROW).isEnabled());
        }
    }

    /** What Export writes is what Import takes back, through both pickers, every switch included. */
    @Test
    @Config(sdk = {28, 30, 33, 36})
    public void aFileExportedThroughThePickerImportsBackThroughIt() throws Exception {
        Settings.HIDE_ADS.save(false);
        Settings.DISABLE_UPDATE_CHECKS.save(false);
        Map<BooleanSetting, Boolean> exported = new LinkedHashMap<>();
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) exported.put(setting, setting.savedValue());
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Uri uri = SettingsFileProvider.put(AUTHORITY, "round-trip.json", new byte[0]);
            shadowOf(activity).receiveResult(tap(activity, page, EXPORT_ROW).intent, Activity.RESULT_OK,
                    new Intent().setData(uri));
            settle();

            for (BooleanSetting setting : SettingsBackup.ALLOWLIST) setting.save(!setting.savedValue());
            deliver(activity, tap(activity, page, IMPORT_ROW), new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8));
            AlertDialog preview = shownPreview();
            String[] said = String.valueOf(shadowOf(preview).getMessage()).split("\n");
            assertEquals(SettingsBackup.ALLOWLIST.size() + " switches will change.", said[0]);
            assertEquals("every switch gets its own line", SettingsBackup.ALLOWLIST.size() + 2, said.length);
            assertEquals("Hide ads turns off", said[2]);
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            for (Map.Entry<BooleanSetting, Boolean> entry : exported.entrySet()) {
                assertEquals(entry.getKey().key, entry.getValue(), entry.getKey().savedValue());
            }
        }
    }

    /** With nothing on the phone to answer either picker, both rows say so and stay usable. */
    @Test
    public void aPhoneWithNoFilePickerSaysSo() throws Exception {
        org.robolectric.shadows.ShadowApplication application = shadowOf(RuntimeEnvironment.getApplication());
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            application.checkActivities(true);
            for (String row : new String[]{EXPORT_ROW, IMPORT_ROW}) {
                ShadowToast.reset();
                click(page.findPreference(row));
                ShadowLooper.idleMainLooper();
                assertEquals(row, "This phone has no file picker, so you can't choose a file here.",
                        ShadowToast.getTextOfLatestToast());
                assertTrue(row + " stayed out of reach", page.findPreference(row).isEnabled());
            }
        } finally {
            application.checkActivities(false);
        }
    }

    @Test
    public void importShowsHowManySwitchesChangeAndWritesThemOnImport() throws Exception {
        JSONObject file = new JSONObject(fileWith(Settings.HIDE_ADS, false,
                Settings.DISABLE_UPDATE_CHECKS, false, Settings.DISABLE_ANALYTICS, true));
        file.getJSONObject("settings").put("later_switch", true);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            ShadowActivity.IntentForResult started = tap(activity, page, IMPORT_ROW);
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, started.intent.getAction());
            assertEquals(SettingsBackupPreference.IMPORT, started.requestCode);
            assertTrue(started.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            assertEquals("*/*", started.intent.getType());
            assertTrue(Arrays.asList(started.intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES)).contains("application/json"));

            Map<String, ?> before = store();
            deliver(activity, started, file.toString());
            AlertDialog preview = shownPreview();
            assertEquals("Import settings", String.valueOf(shadowOf(preview).getTitle()));
            assertEquals("2 switches will change.\n\nHide ads turns off\nTurn off Telegram's update checks turns off"
                    + "\n\n1 item in that file isn't a setting this version of HushTelegram knows, so it'll be left out.",
                    String.valueOf(shadowOf(preview).getMessage()));
            assertEquals("the preview wrote something", before, store());
            assertEquals("Import", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            assertEquals("Cancel", String.valueOf(preview.getButton(AlertDialog.BUTTON_NEGATIVE).getText()));

            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported. 2 switches changed.", ShadowToast.getTextOfLatestToast());
            String row = String.valueOf(page.findPreference(IMPORT_ROW).getSummary());
            assertTrue("the import row doesn't say how it went: " + row, row.startsWith("Settings imported. 2 switches changed.\n"));
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertFalse(Settings.DISABLE_UPDATE_CHECKS.savedValue());
            assertTrue(Settings.DISABLE_ANALYTICS.savedValue());
            assertFalse("the page still shows the switch on",
                    ((SwitchPreference) page.findPreference(Settings.HIDE_ADS.key)).isChecked());
            assertNull(page.pendingImport);
            assertFalse(AbstractPreferenceFragment.settingImportInProgress);
        }
    }

    @Test
    public void aFileThatChangesNothingSaysSoAndOffersNoImport() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), SettingsBackup.create());
            AlertDialog preview = shownPreview();
            assertEquals("Your switches already match that file, so nothing will change.",
                    String.valueOf(shadowOf(preview).getMessage()));
            assertEquals("OK", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            assertFalse(preview.getButton(AlertDialog.BUTTON_NEGATIVE).isShown());
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertNull(page.pendingImport);
        }
    }

    @Test
    public void aFileThatChangesOnlyTheSizeSaysSoAndImportsIt() throws Exception {
        Settings.STICKER_SIZE.save(125);
        String file = SettingsBackup.create();
        Settings.STICKER_SIZE.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("The sticker size will change.\n\nSticker size: 75% to 125%", String.valueOf(shadowOf(preview).getMessage()));
            assertEquals("Import", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(125, (int) Settings.STICKER_SIZE.savedValue());
            assertEquals("the row shows the imported size", "125% of Telegram's size",
                    String.valueOf(page.findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW).getSummary()));
        }
    }

    @Test
    public void aFileThatChangesOnlyTheTitleEmojiSaysSoAndImportsIt() throws Exception {
        String tree = new String(Character.toChars(0x1F384));
        Settings.TITLE_EMOJI.save(tree);
        String file = SettingsBackup.create();
        Settings.TITLE_EMOJI.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("The emoji next to the chat list title will change.\n\nEmoji next to the chat list title: none to "
                    + app.hushtelegram.extension.shared.L10n.isolate(tree), String.valueOf(shadowOf(preview).getMessage()));
            assertEquals("Import", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(tree, Settings.TITLE_EMOJI.savedValue());
            assertTrue("the row shows the imported text",
                    String.valueOf(page.findPreference(TitleEmojiEditor.KEY).getSummary()).contains(tree));
            // The title only changes at the next start, like a switch that waits for one, and an
            // import used to leave it off the restart row.
            assertEquals(Collections.singleton(Settings.TITLE_EMOJI.key), new TreeSet<>(AbstractPreferenceFragment.restartPending));
            assertEquals("Restart Telegram to apply this change", restartRow(page));
        }
    }

    /** The text in place of Telegram's name comes back only as a title the editor would have saved (#86). */
    @Test
    public void theChatListTitleTextRoundTripsOnlyAsATitleTheEditorWouldSave() throws Exception {
        Settings.CHAT_LIST_TITLE.save(true);
        Settings.CHAT_LIST_TITLE_TEXT.save("My chats");
        String file = SettingsBackup.create();
        JSONObject written = new JSONObject(file).getJSONObject("settings");
        assertEquals(true, written.get(Settings.CHAT_LIST_TITLE.key));
        assertEquals("My chats", written.get(Settings.CHAT_LIST_TITLE_TEXT.key));

        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i <= app.hushtelegram.extension.telegram.misc.TitleEmoji.MAX_TITLE_CODE_POINTS; i++) tooLong.append('a');
        String turned = new String(Character.toChars(0x202E)) + "My chats";
        for (Object bad : new Object[]{tooLong.toString(), " My chats", "My\nchats", turned, 1, true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CHAT_LIST_TITLE_TEXT.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        // Longer than the emoji may be, and still a title.
        JSONObject longer = new JSONObject(file);
        longer.getJSONObject("settings").put(Settings.CHAT_LIST_TITLE_TEXT.key, "Seventeen letters");
        assertEquals("Seventeen letters", SettingsBackup.parse(longer.toString()).texts.get(Settings.CHAT_LIST_TITLE_TEXT));

        Settings.CHAT_LIST_TITLE_TEXT.resetToDefault();
        Settings.CHAT_LIST_TITLE.resetToDefault();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(1, snapshot.switchChanges());
        assertEquals(2, SettingsBackup.apply(SettingsBackup.Snapshot.fromBundle(snapshot.toBundle())));
        assertTrue(Settings.CHAT_LIST_TITLE.savedValue());
        assertEquals("My chats", Settings.CHAT_LIST_TITLE_TEXT.savedValue());
    }

    @Test
    public void aFileThatChangesOnlyTheChatListTitleTextShowsItAndImportsIt() throws Exception {
        Settings.CHAT_LIST_TITLE_TEXT.save("My chats");
        String file = SettingsBackup.create();
        Settings.CHAT_LIST_TITLE_TEXT.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Text for the chat list title: none to " + app.hushtelegram.extension.shared.L10n.isolate("My chats"),
                    String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("My chats", Settings.CHAT_LIST_TITLE_TEXT.savedValue());
            assertTrue("the row shows the imported text",
                    String.valueOf(page.findPreference(TitleEmojiEditor.TITLE_KEY).getSummary()).contains("My chats"));
            // The chat list builds its title once, so the new text waits for a restart.
            assertEquals(Collections.singleton(Settings.CHAT_LIST_TITLE_TEXT.key), new TreeSet<>(AbstractPreferenceFragment.restartPending));
        }
    }

    /** Link preview rules (#79): the preview counts the rules before and after, and the row follows the import. */
    @Test
    public void aFileThatChangesOnlyTheLinkPreviewRulesCountsThemAndImportsThem() throws Exception {
        Settings.LINK_PREVIEW_RULE_LIST.save("x.com -> fixupx.com");
        String file = SettingsBackup.create();
        Settings.LINK_PREVIEW_RULE_LIST.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Link preview rules: 14 rules to 1 rule", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("x.com -> fixupx.com", Settings.LINK_PREVIEW_RULE_LIST.savedValue());
            assertEquals("Rules: 1. Fix link previews follows these for the links you send.",
                    String.valueOf(page.findPreference(LinkPreviewRulesEditor.KEY).getSummary()));
        }

        // Only rules the editor would save come in.
        JSONObject odd = new JSONObject(file);
        for (String bad : new String[] {"X.com->fixupx.com", "x.com -> fixupx.com\nnot a rule", "x.com -> x.com", "x.com -> fixupx.com\n"}) {
            odd.getJSONObject("settings").put(Settings.LINK_PREVIEW_RULE_LIST.key, bad);
            assertEquals(bad, SettingsBackup.Reason.VALUE, reasonFor(odd.toString()));
        }
    }

    /** Text replacements: the preview says how many, never what they are, and only a list the editor would save comes in. */
    @Test
    public void aFileThatChangesOnlyTheReplacementListCountsItAndImportsIt() throws Exception {
        Settings.TEXT_REPLACEMENT_LIST.save("adr -> 1 Main St\\nVenice\nomw -> On my way");
        String file = SettingsBackup.create();
        Settings.TEXT_REPLACEMENT_LIST.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Replacement list: 0 to 2", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("adr -> 1 Main St\\nVenice\nomw -> On my way", Settings.TEXT_REPLACEMENT_LIST.savedValue());
            assertEquals("Replacements: 2", String.valueOf(page.findPreference(TextReplacementsEditor.KEY).getSummary()));
        } finally {
            Settings.TEXT_REPLACEMENT_LIST.resetToDefault();
        }
        JSONObject odd = new JSONObject(file);
        for (String bad : new String[] {"omw->On my way", "omw -> x\nnot one", "/cmd -> x", "omw -> x\n"}) {
            odd.getJSONObject("settings").put(Settings.TEXT_REPLACEMENT_LIST.key, bad);
            assertEquals(bad, SettingsBackup.Reason.VALUE, reasonFor(odd.toString()));
        }
    }

    @Test
    public void aFileThatChangesOnlyTheGalleryFolderSaysSoAndImportsIt() throws Exception {
        Settings.GALLERY_FOLDER.save(app.hushtelegram.extension.telegram.misc.GalleryFolder.DCIM_APART);
        String file = SettingsBackup.create();
        Settings.GALLERY_FOLDER.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("The gallery folder will change.\n\nGallery folder: Pictures/Telegram and Movies/Telegram (Telegram's own)"
                    + " to DCIM/Telegram/Photos and DCIM/Telegram/Videos", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(app.hushtelegram.extension.telegram.misc.GalleryFolder.DCIM_APART, Settings.GALLERY_FOLDER.savedValue());
            assertTrue("the row shows the imported folders", String.valueOf(page.findPreference(
                    HushTelegramPreferenceFragment.GALLERY_FOLDER_ROW).getSummary()).contains("DCIM/Telegram/Photos"));
            // Each save reads the choice, so nothing waits for a restart.
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        }
    }

    /** IPv4 or IPv6 first goes out with the switches, comes back only as one of its three choices, and shows by name in the preview. */
    @Test
    public void ipv4OrIpv6FirstRoundTripsAsOneOfItsThreeChoicesAndShowsInThePreview() throws Exception {
        Settings.IP_FIRST.save("ipv6");
        String file = SettingsBackup.create();
        assertEquals("ipv6", new JSONObject(file).getJSONObject("settings").get(Settings.IP_FIRST.key));
        for (Object bad : new Object[]{"ipv5", "IPV6", 6, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.IP_FIRST.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        Settings.IP_FIRST.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("IPv4 or IPv6: Telegram's own choice to IPv6 first", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("ipv6", Settings.IP_FIRST.savedValue());
        } finally {
            Settings.IP_FIRST.resetToDefault();
        }
    }

    /**
     * Which calls Record calls saves and how long recordings stay go out with the switches, come
     * back only as choices their rows offer, and show by name in the preview (#72).
     */
    @Test
    public void theRecordCallsChoicesRoundTripAndShowInThePreview() throws Exception {
        Settings.RECORD_CALLS_WHICH.save(RecordChats.PRIVATE);
        Settings.RECORD_CALLS_KEEP_DAYS.save(30);
        String file = SettingsBackup.create();
        JSONObject written = new JSONObject(file).getJSONObject("settings");
        assertEquals(RecordChats.PRIVATE, written.get(Settings.RECORD_CALLS_WHICH.key));
        assertEquals(30, written.get(Settings.RECORD_CALLS_KEEP_DAYS.key));

        for (Object bad : new Object[]{45, -7, 366, "30", true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.RECORD_CALLS_KEEP_DAYS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        for (Object bad : new Object[]{"everything", "PRIVATE", 1}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.RECORD_CALLS_WHICH.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.RECORD_CALLS_WHICH.resetToDefault();
        Settings.RECORD_CALLS_KEEP_DAYS.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Keep recordings: Until you delete them to 30 days\nCalls to record: Every call to Private calls only",
                    String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(RecordChats.PRIVATE, Settings.RECORD_CALLS_WHICH.savedValue());
            assertEquals(30, (int) Settings.RECORD_CALLS_KEEP_DAYS.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.RECORD_CALLS_WHICH.resetToDefault();
            Settings.RECORD_CALLS_KEEP_DAYS.resetToDefault();
        }
    }

    /**
     * Keep edit history's file size, hours and kinds of chats go out with the switches, come back
     * only as something their rows offer, and show in the preview by name (#137).
     */
    @Test
    public void theEditHistoryChoicesRoundTripAsWhatTheirRowsOfferAndShowInThePreview() throws Exception {
        Settings.KEEP_EDIT_FILES_MB.save(20);
        Settings.KEEP_EDIT_HOURS.save(168);
        Settings.KEEP_EDIT_KINDS_LEFT_OUT.save("GROUPS,BOTS");
        String file = SettingsBackup.create();
        JSONObject written = new JSONObject(file).getJSONObject("settings");
        assertEquals(20, written.get(Settings.KEEP_EDIT_FILES_MB.key));
        assertEquals(168, written.get(Settings.KEEP_EDIT_HOURS.key));
        assertEquals("GROUPS,BOTS", written.get(Settings.KEEP_EDIT_KINDS_LEFT_OUT.key));
        Object[][] wrong = {{Settings.KEEP_EDIT_FILES_MB.key, 21}, {Settings.KEEP_EDIT_FILES_MB.key, "20"},
                {Settings.KEEP_EDIT_HOURS.key, 48}, {Settings.KEEP_EDIT_HOURS.key, -1},
                {Settings.KEEP_EDIT_KINDS_LEFT_OUT.key, "GROUPS,EVERYONE"}, {Settings.KEEP_EDIT_KINDS_LEFT_OUT.key, "groups"}};
        for (Object[] bad : wrong) {
            JSONObject changed = new JSONObject(file);
            changed.getJSONObject("settings").put((String) bad[0], bad[1]);
            assertEquals(Arrays.toString(bad), SettingsBackup.Reason.VALUE, reasonFor(changed.toString()));
        }

        Settings.KEEP_EDIT_FILES_MB.resetToDefault();
        Settings.KEEP_EDIT_HOURS.resetToDefault();
        Settings.KEEP_EDIT_KINDS_LEFT_OUT.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals(new HashSet<>(Arrays.asList("Replaced media to keep: Photos only to All media up to 20 MB",
                            "Remove edit history after: Never to 7 days", "Where to keep edits: All chats to Private chats and Channels")),
                    new HashSet<>(Arrays.asList(String.valueOf(shadowOf(preview).getMessage()).split("\n"))));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(20, (int) Settings.KEEP_EDIT_FILES_MB.savedValue());
            assertEquals(168, (int) Settings.KEEP_EDIT_HOURS.savedValue());
            assertEquals("GROUPS,BOTS", Settings.KEEP_EDIT_KINDS_LEFT_OUT.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.KEEP_EDIT_FILES_MB.resetToDefault();
            Settings.KEEP_EDIT_HOURS.resetToDefault();
            Settings.KEEP_EDIT_KINDS_LEFT_OUT.resetToDefault();
        }
    }

    /**
     * How long kept deleted messages stay goes out with the switches, comes back only as one of the
     * days its row offers, and shows in the preview (#91).
     */
    @Test
    public void theKeptMessageDaysRoundTripAsOneOfTheirChoicesAndShowInThePreview() throws Exception {
        Settings.KEEP_DELETED_DAYS.save(7);
        String file = SettingsBackup.create();
        assertEquals(7, new JSONObject(file).getJSONObject("settings").get(Settings.KEEP_DELETED_DAYS.key));
        for (Object bad : new Object[]{2, -7, 366, "7", true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.KEEP_DELETED_DAYS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.KEEP_DELETED_DAYS.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Remove kept messages after: Never to 7 days", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(7, (int) Settings.KEEP_DELETED_DAYS.savedValue());
        } finally {
            Settings.KEEP_DELETED_DAYS.resetToDefault();
        }
    }

    /**
     * The sticker panel's size goes out with the switches, comes back only as one of the sizes its
     * row offers, and shows in the preview by name (#110).
     */
    @Test
    public void theStickerPanelSizeRoundTripsAsOneOfItsChoicesAndShowsInThePreview() throws Exception {
        Settings.STICKER_PANEL_SIZE.save(96);
        String file = SettingsBackup.create();
        assertEquals(96, new JSONObject(file).getJSONObject("settings").get(Settings.STICKER_PANEL_SIZE.key));
        for (Object bad : new Object[]{100, 0, 71, -96, 1000, 96.5, "96", true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.STICKER_PANEL_SIZE.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.STICKER_PANEL_SIZE.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Sticker panel size: Telegram's size to Large", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(96, (int) Settings.STICKER_PANEL_SIZE.savedValue());
        } finally {
            Settings.STICKER_PANEL_SIZE.resetToDefault();
        }
    }

    /**
     * How many recent stickers the panel shows goes out with the switches, comes back only as one of
     * the numbers its row offers, and shows in the preview (#141).
     */
    @Test
    public void theRecentStickersCountRoundTripsAsOneOfItsChoicesAndShowsInThePreview() throws Exception {
        Settings.RECENT_STICKERS.save(100);
        String file = SettingsBackup.create();
        assertEquals(100, new JSONObject(file).getJSONObject("settings").get(Settings.RECENT_STICKERS.key));
        for (Object bad : new Object[]{0, 19, 21, 75, 150, -100, 1000, 100.5, "100", true, JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.RECENT_STICKERS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.RECENT_STICKERS.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Recent stickers to keep: Telegram's 20 to 100", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(100, (int) Settings.RECENT_STICKERS.savedValue());
        } finally {
            Settings.RECENT_STICKERS.resetToDefault();
        }
    }

    /**
     * The cache size limit goes out with the switches, comes back only as one of the sizes its row
     * offers, and shows in the preview (#166).
     */
    @Test
    public void theCacheSizeLimitRoundTripsAsOneOfItsChoicesAndShowsInThePreview() throws Exception {
        Settings.CACHE_SIZE_LIMIT.save(3000);
        String file = SettingsBackup.create();
        assertEquals(3000, new JSONObject(file).getJSONObject("settings").get(Settings.CACHE_SIZE_LIMIT.key));
        for (Object bad : new Object[]{1, 3, 299, 301, 1024, 4000, 32000, -300, Integer.MAX_VALUE - 1, 3000.5, "3000", true,
                JSONObject.NULL}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CACHE_SIZE_LIMIT.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.CACHE_SIZE_LIMIT.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Cache size limit: Telegram's size to 3 GB", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(3000, (int) Settings.CACHE_SIZE_LIMIT.savedValue());
        } finally {
            Settings.CACHE_SIZE_LIMIT.resetToDefault();
        }
    }

    /**
     * Both download speed limits go out with the switches, come back only as a speed their rows
     * offer, and each shows in the preview under its own name.
     */
    @Test
    public void theDownloadSpeedLimitsRoundTripAsTheirChoicesAndShowInThePreview() throws Exception {
        Settings.DOWNLOAD_LIMIT_WIFI.save(5120);
        Settings.DOWNLOAD_LIMIT_MOBILE.save(256);
        String file = SettingsBackup.create();
        JSONObject saved = new JSONObject(file).getJSONObject("settings");
        assertEquals(5120, saved.get(Settings.DOWNLOAD_LIMIT_WIFI.key));
        assertEquals(256, saved.get(Settings.DOWNLOAD_LIMIT_MOBILE.key));
        for (String key : new String[]{Settings.DOWNLOAD_LIMIT_WIFI.key, Settings.DOWNLOAD_LIMIT_MOBILE.key}) {
            for (Object bad : new Object[]{1, 63, 100, 1000, 10241, -64, Integer.MAX_VALUE, 256.5, "256", true, JSONObject.NULL}) {
                JSONObject wrong = new JSONObject(file);
                wrong.getJSONObject("settings").put(key, bad);
                assertEquals(key + " " + bad, SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
            }
        }

        Settings.DOWNLOAD_LIMIT_WIFI.resetToDefault();
        Settings.DOWNLOAD_LIMIT_MOBILE.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            String shown = String.valueOf(shadowOf(preview).getMessage());
            assertTrue(shown, shown.contains("Download speed limit on Wi-Fi: No limit to 5 MB/s"));
            assertTrue(shown, shown.contains("Download speed limit on mobile data: No limit to 256 KB/s"));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(5120, (int) Settings.DOWNLOAD_LIMIT_WIFI.savedValue());
            assertEquals(256, (int) Settings.DOWNLOAD_LIMIT_MOBILE.savedValue());
        } finally {
            Settings.DOWNLOAD_LIMIT_WIFI.resetToDefault();
            Settings.DOWNLOAD_LIMIT_MOBILE.resetToDefault();
        }
    }

    /** The voice and pitch for calls go out with the switches and come back only as a voice and a pitch their rows offer (#132). */
    @Test
    public void theVoiceInCallsAndItsPitchRoundTripAndShowInThePreview() throws Exception {
        Settings.CALL_VOICE.save("robot");
        Settings.CALL_VOICE_PITCH.save(-4);
        String file = SettingsBackup.create();
        assertEquals("robot", new JSONObject(file).getJSONObject("settings").get(Settings.CALL_VOICE.key));
        assertEquals(-4, new JSONObject(file).getJSONObject("settings").get(Settings.CALL_VOICE_PITCH.key));
        for (Object bad : new Object[]{"", "chipmunk", "ROBOT", 1}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CALL_VOICE.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        for (Object bad : new Object[]{-7, 7, "2", 1.5}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CALL_VOICE_PITCH.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.CALL_VOICE.resetToDefault();
        Settings.CALL_VOICE_PITCH.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals(new HashSet<>(Arrays.asList("Voice in calls: Man to Robot", "Pitch in calls: The voice's own pitch to Lower by 4")),
                    new HashSet<>(Arrays.asList(String.valueOf(shadowOf(preview).getMessage()).split("\n"))));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("robot", Settings.CALL_VOICE.savedValue());
            assertEquals(-4, (int) Settings.CALL_VOICE_PITCH.savedValue());
        } finally {
            Settings.CALL_VOICE.resetToDefault();
            Settings.CALL_VOICE_PITCH.resetToDefault();
        }
    }

    /** The voice changer's voice goes out with the switches and comes back only as a voice its row offers (#79). */
    @Test
    public void theVoiceChangerRoundTripsAndShowsInThePreview() throws Exception {
        Settings.VOICE_CHANGER.save("robot");
        String file = SettingsBackup.create();
        assertEquals("robot", new JSONObject(file).getJSONObject("settings").get(Settings.VOICE_CHANGER.key));
        for (Object bad : new Object[]{"chipmunk", "ROBOT", 1}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.VOICE_CHANGER.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.VOICE_CHANGER.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Voice changer: Off to Robot", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("robot", Settings.VOICE_CHANGER.savedValue());
        } finally {
            Settings.VOICE_CHANGER.resetToDefault();
        }
    }

    /**
     * The picture behind the lists (#88) goes out as its switch and its dim, never as the picture,
     * comes back only as a dim its row offers, and shows in the preview without a restart owed.
     * Android 13, where its row is drawn for the preview to name.
     */
    @Test @Config(sdk = 33)
    public void theListBackgroundSwitchAndDimRoundTripWithoutThePicture() throws Exception {
        Settings.LIST_BACKGROUND.save(true);
        Settings.LIST_BACKGROUND_DIM.save(60);
        String file = SettingsBackup.create();
        JSONObject written = new JSONObject(file).getJSONObject("settings");
        assertEquals(true, written.get(Settings.LIST_BACKGROUND.key));
        assertEquals(60, written.get(Settings.LIST_BACKGROUND_DIM.key));
        assertFalse("the picture stays on the phone", file.contains("list_background.img"));

        for (Object bad : new Object[]{50, 5, 90, -20, "60", true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.LIST_BACKGROUND_DIM.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.LIST_BACKGROUND.resetToDefault();
        Settings.LIST_BACKGROUND_DIM.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("1 switch will change.\n\nPicture behind the lists turns on\nBackground dim: 40% to 60%",
                    String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertTrue(Settings.LIST_BACKGROUND.savedValue());
            assertEquals(60, (int) Settings.LIST_BACKGROUND_DIM.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.LIST_BACKGROUND.resetToDefault();
            Settings.LIST_BACKGROUND_DIM.resetToDefault();
        }
    }

    /**
     * The names given on this phone go out with the switches a line at a time, so no string in the
     * file runs past what the import reads. They come back only as a list Rename on this phone
     * would write, and show as a count in the preview, never as names (#104).
     */
    @Test
    public void theNamesGivenOnThisPhoneRoundTripAndShowAsACount() throws Exception {
        String names = "12\tAnn\n-34\tBook club";
        Settings.LOCAL_NAME_LIST.save(names);
        String file = SettingsBackup.create();
        assertEquals("[\"12\\tAnn\",\"-34\\tBook club\"]",
                new JSONObject(file).getJSONObject("settings").getJSONArray(Settings.LOCAL_NAME_LIST.key).toString());
        Settings.LOCAL_NAME_LIST.save("");
        assertEquals(0, new JSONObject(SettingsBackup.create()).getJSONObject("settings")
                .getJSONArray(Settings.LOCAL_NAME_LIST.key).length());
        Settings.LOCAL_NAME_LIST.save(names);

        List<String> tooMany = new ArrayList<>();
        for (int i = 1; i <= app.hushtelegram.extension.telegram.misc.LocalNames.MAX_NAMES + 1; i++) tooMany.add(i + "\tA");
        StringBuilder tooLong = new StringBuilder("12\t");
        for (int i = 0; i <= app.hushtelegram.extension.telegram.misc.LocalNames.MAX_NAME_CHARS; i++) tooLong.append('a');
        for (Object bad : new Object[]{lines("12\tAnn", "12\tBob"), lines("0\tAnn"), lines("12\t"), lines("12\t Ann"),
                lines("+12\tAnn"), lines("12Ann"), lines("12\tAnn", ""), lines("4611686018427387904\tSecret"),
                new org.json.JSONArray(tooMany), lines(tooLong.toString()), lines("12\tAnn\n-34\tBook club"),
                new org.json.JSONArray(Arrays.asList(12)), names, 12, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.LOCAL_NAME_LIST.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        // The longest list a phone can save still reads back.
        List<String> longest = new ArrayList<>();
        String name = new String(new char[app.hushtelegram.extension.telegram.misc.LocalNames.MAX_NAME_CHARS]).replace('\0', 'n');
        for (int i = 0; i < app.hushtelegram.extension.telegram.misc.LocalNames.MAX_NAMES; i++) {
            longest.add((-1000000000000L - i) + "\t" + name);
        }
        JSONObject full = new JSONObject(file);
        full.getJSONObject("settings").put(Settings.LOCAL_NAME_LIST.key, new org.json.JSONArray(longest));
        assertEquals(String.join("\n", longest), SettingsBackup.parse(full.toString()).texts.get(Settings.LOCAL_NAME_LIST));
        Settings.LOCAL_NAME_LIST.save(String.join("\n", longest));
        assertEquals(longest.size(), new JSONObject(SettingsBackup.create()).getJSONObject("settings")
                .getJSONArray(Settings.LOCAL_NAME_LIST.key).length());

        Settings.LOCAL_NAME_LIST.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Names given on this phone: 0 names to 2 names", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals(names, Settings.LOCAL_NAME_LIST.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.LOCAL_NAME_LIST.resetToDefault();
        }
    }

    /**
     * The chats kept after you were removed go out with the switches, come back only as a list
     * Keep chats you're removed from would write, and show as a count in the preview (#71).
     */
    @Test
    public void theChatsKeptAfterARemovalRoundTripAndShowAsACount() throws Exception {
        Settings.KEPT_REMOVED_CHATS.save("-1001234567890,-42");
        String file = SettingsBackup.create();
        assertEquals("-1001234567890,-42", new JSONObject(file).getJSONObject("settings").get(Settings.KEPT_REMOVED_CHATS.key));

        StringBuilder tooMany = new StringBuilder("-1");
        for (int i = 2; i <= app.hushtelegram.extension.telegram.misc.KeepRemoved.MAX_CHATS + 1; i++) tooMany.append(",-").append(i);
        for (Object bad : new Object[]{"-42,-42", "42", "0", "-42,abc", "-042", "-42,", tooMany.toString(), -42, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.KEPT_REMOVED_CHATS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.KEPT_REMOVED_CHATS.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Chats you were removed from: 0 chats to 2 chats", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("-1001234567890,-42", Settings.KEPT_REMOVED_CHATS.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.KEPT_REMOVED_CHATS.resetToDefault();
        }
    }

    /**
     * The stickers and sources picked to hide (#128) go out with the switches, come back only as a
     * list Hide this sticker would write, and show as a count in the preview, never as what they are.
     */
    @Test
    public void thePickedListRoundTripsAndShowsAsACount() throws Exception {
        Settings.PICKED_FILTERS.save("s\t55\tx\nf\t-77\tNews");
        String file = SettingsBackup.create();
        assertEquals("s\t55\tx\nf\t-77\tNews", new JSONObject(file).getJSONObject("settings").get(Settings.PICKED_FILTERS.key));

        for (Object bad : new Object[]{"s\t55\tx\ns\t55\ty", "q\t1\t", "s\t0\t", "s\t1\tx\n", "s\t1", 42, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.PICKED_FILTERS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.PICKED_FILTERS.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Hidden stickers and sources: 0 entries to 2 entries", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("s\t55\tx\nf\t-77\tNews", Settings.PICKED_FILTERS.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.PICKED_FILTERS.resetToDefault();
        }
    }

    /**
     * The ignore list (#127) goes out with the switches, comes back only as a list Ignore in groups
     * would write, and shows as a count in the preview, never as who is on it.
     */
    @Test
    public void theIgnoreListRoundTripsAndShowsAsACount() throws Exception {
        Settings.IGNORED_USERS.save("42,43");
        String file = SettingsBackup.create();
        assertEquals("42,43", new JSONObject(file).getJSONObject("settings").get(Settings.IGNORED_USERS.key));

        StringBuilder tooMany = new StringBuilder("1");
        for (int i = 2; i <= app.hushtelegram.extension.telegram.misc.IgnoredUsers.LIMIT + 1; i++) tooMany.append(',').append(i);
        for (Object bad : new Object[]{"42,42", "-42", "0", "42,abc", "+42", " 42", "42,", ",42", "99999999999999999999", tooMany.toString(), 42, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.IGNORED_USERS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.IGNORED_USERS.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Ignored users: 0 people to 2 people", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("42,43", Settings.IGNORED_USERS.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.IGNORED_USERS.resetToDefault();
        }
    }

    /**
     * The longest lists the ignore list keeps still travel (#127): 200 people with ten-digit IDs,
     * and 200 group:person pairs from supergroups, each far past the 1,024 characters a file's
     * text used to be held to, which made the import call the file damaged.
     */
    @Test
    public void fullIgnoreListsRoundTrip() throws Exception {
        String people = fullPeople();
        String pairs = fullPairs();
        assertTrue(pairs.length() > 5000 && pairs.length() <= SettingsBackup.MAX_TEXT_CHARS);
        try {
            Settings.IGNORED_USERS.save(people);
            Settings.IGNORED_IN_GROUPS.save(pairs);
            String file = SettingsBackup.create();
            assertEquals(people, SettingsBackup.parse(file).texts.get(Settings.IGNORED_USERS));
            assertEquals(pairs, SettingsBackup.parse(file).texts.get(Settings.IGNORED_IN_GROUPS));
        } finally {
            Settings.IGNORED_USERS.resetToDefault();
            Settings.IGNORED_IN_GROUPS.resetToDefault();
        }
    }

    /** As many people as the ignore list keeps, each with a ten-digit ID. */
    static String fullPeople() {
        StringBuilder people = new StringBuilder();
        for (int i = 0; i < app.hushtelegram.extension.telegram.misc.IgnoredUsers.LIMIT; i++) {
            if (i > 0) people.append(',');
            people.append(9_000_000_000L + i);
        }
        return people.toString();
    }

    /** As many group:person pairs as a one-group list keeps, each a supergroup and a ten-digit ID. */
    static String fullPairs() {
        StringBuilder pairs = new StringBuilder();
        for (int i = 0; i < app.hushtelegram.extension.telegram.misc.IgnoredUsers.LIMIT; i++) {
            if (i > 0) pairs.append(',');
            pairs.append(-1_009_000_000_000L - i).append(':').append(9_000_000_000L + i);
        }
        return pairs.toString();
    }

    /** Whose picture is hidden travels as the account:person pairs the profile menu saves, and the preview counts people, never names one. */
    @Test
    public void hiddenProfilePicturesRoundTripAndArePreviewedAsACount() throws Exception {
        Settings.HIDDEN_PROFILE_PICTURES.save("7:42,8:42,7:43");
        String file = SettingsBackup.create();
        assertEquals("7:42,8:42,7:43", new JSONObject(file).getJSONObject("settings").get(Settings.HIDDEN_PROFILE_PICTURES.key));
        StringBuilder tooMany = new StringBuilder("7:1");
        for (int i = 2; i <= app.hushtelegram.extension.telegram.misc.HiddenPhotos.LIMIT + 1; i++) tooMany.append(",7:").append(i);
        for (Object bad : new Object[]{"42", "7:42,7:42", "-7:42", "7:-42", "0:42", "7:42,", "7:4a", "7:42:1", " 7:42", tooMany.toString(), 42, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.HIDDEN_PROFILE_PICTURES.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        Settings.HIDDEN_PROFILE_PICTURES.save("7:42");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            // Three pairs, two people: one hidden on two accounts.
            assertEquals("Hidden profile pictures: 1 person to 2 people", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("7:42,8:42,7:43", Settings.HIDDEN_PROFILE_PICTURES.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.HIDDEN_PROFILE_PICTURES.resetToDefault();
        }
    }

    /**
     * The people ignored in one group (#127) are a second list beside the first, so a 0.0.28 file
     * still reads the same: it comes back with its list and leaves the one-group list alone. A
     * newer file carries the pairs, held to what a long press would write, and the preview counts
     * people, never names a group.
     */
    @Test
    public void theOneGroupListRoundTripsAndAnOlderFileStillImports() throws Exception {
        Settings.IGNORED_USERS.save("42");
        Settings.IGNORED_IN_GROUPS.save("-5:42,-1001234567890:43,-7:42");
        String file = SettingsBackup.create();
        assertEquals("42", new JSONObject(file).getJSONObject("settings").get(Settings.IGNORED_USERS.key));
        assertEquals("-5:42,-1001234567890:43,-7:42",
                new JSONObject(file).getJSONObject("settings").get(Settings.IGNORED_IN_GROUPS.key));

        StringBuilder tooMany = new StringBuilder("-1:1");
        for (int i = 2; i <= app.hushtelegram.extension.telegram.misc.IgnoredUsers.LIMIT + 1; i++) tooMany.append(",-1:").append(i);
        for (Object bad : new Object[]{"-5:42,-5:42", "5:42", "-5:-42", "-5:0", "-0:42", "-5", "42", "-5:42,", ",-5:42", "-5:4a",
                " -5:42", "-5: 42", "--5:42", "-5:42:1", "-99999999999999999999:42", tooMany.toString(), 42, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.IGNORED_IN_GROUPS.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }

        // The format 0.0.28 wrote: the same file without the one-group list.
        JSONObject older = new JSONObject(file);
        older.getJSONObject("settings").remove(Settings.IGNORED_IN_GROUPS.key);
        older.getJSONObject("settings").put(Settings.IGNORED_USERS.key, "42,43");
        assertEquals("42,43", SettingsBackup.parse(older.toString()).texts.get(Settings.IGNORED_USERS));
        assertFalse(SettingsBackup.parse(older.toString()).texts.containsKey(Settings.IGNORED_IN_GROUPS));

        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), older.toString());
            AlertDialog preview = shownPreview();
            assertEquals("Ignored users: 1 person to 2 people", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("42,43", Settings.IGNORED_USERS.savedValue());
            assertEquals("left alone", "-5:42,-1001234567890:43,-7:42", Settings.IGNORED_IN_GROUPS.savedValue());

            Settings.IGNORED_USERS.save("42");
            Settings.IGNORED_IN_GROUPS.resetToDefault();
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            preview = shownPreview();
            // Three pairs, two people: Ann in two groups and Bob in one.
            assertEquals("Ignored in one group: 0 people to 2 people", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("-5:42,-1001234567890:43,-7:42", Settings.IGNORED_IN_GROUPS.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.IGNORED_USERS.resetToDefault();
            Settings.IGNORED_IN_GROUPS.resetToDefault();
        }
    }

    /**
     * The groups where someone's voice messages are hidden (#177) are a third list, written as the
     * one-group list's pairs and held to the same rules, so a file from before it leaves it alone
     * and the preview counts people, never names a group.
     */
    @Test
    public void theVoiceListRoundTripsAndAnOlderFileLeavesItOut() throws Exception {
        // A full list travels too.
        Settings.HIDDEN_VOICES.save(fullPairs());
        assertEquals(fullPairs(), SettingsBackup.parse(SettingsBackup.create()).texts.get(Settings.HIDDEN_VOICES));

        Settings.HIDDEN_VOICES.save("-5:42,-1001234567890:43,-7:42");
        String file = SettingsBackup.create();
        assertEquals("-5:42,-1001234567890:43,-7:42",
                new JSONObject(file).getJSONObject("settings").get(Settings.HIDDEN_VOICES.key));
        for (Object bad : new Object[]{"-5:42,-5:42", "5:42", "-5:0", "-5", "42", "-5:42,", " -5:42", 42, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.HIDDEN_VOICES.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        JSONObject older = new JSONObject(file);
        older.getJSONObject("settings").remove(Settings.HIDDEN_VOICES.key);
        assertFalse(SettingsBackup.parse(older.toString()).texts.containsKey(Settings.HIDDEN_VOICES));

        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Settings.HIDDEN_VOICES.resetToDefault();
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            // Three pairs, two people: Ann in two groups and Bob in one.
            assertEquals("Voice messages hidden in groups: 0 people to 2 people", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("-5:42,-1001234567890:43,-7:42", Settings.HIDDEN_VOICES.savedValue());
            assertEquals("the ignore lists stay", "", Settings.IGNORED_IN_GROUPS.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.HIDDEN_VOICES.resetToDefault();
        }
    }

    /**
     * The chat list banner (#86) goes out as its choice, never as its picture, comes back only as a
     * choice its row offers, and shows in the preview by name without a restart owed.
     */
    @Test
    public void theChatListBannerRoundTripsAsItsChoiceWithoutThePicture() throws Exception {
        Settings.CHAT_LIST_BANNER.save("ocean");
        String file = SettingsBackup.create();
        assertEquals("ocean", new JSONObject(file).getJSONObject("settings").get(Settings.CHAT_LIST_BANNER.key));
        assertFalse("the picture stays on the phone", file.contains("chat_list_banner.img"));

        for (Object bad : new Object[]{"sunset", "Ocean", " ocean", "picture2", 1, true}) {
            JSONObject wrong = new JSONObject(file);
            wrong.getJSONObject("settings").put(Settings.CHAT_LIST_BANNER.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(wrong.toString()));
        }
        for (String good : new String[]{"", "picture", "dusk", "slate"}) {
            JSONObject right = new JSONObject(file);
            right.getJSONObject("settings").put(Settings.CHAT_LIST_BANNER.key, good);
            assertEquals(good, SettingsBackup.parse(right.toString()).texts.get(Settings.CHAT_LIST_BANNER));
        }

        Settings.CHAT_LIST_BANNER.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Chat list banner: None to Ocean", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("ocean", Settings.CHAT_LIST_BANNER.savedValue());
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.CHAT_LIST_BANNER.resetToDefault();
        }
    }

    @Test
    public void aFileThatChangesOnlyWhereToHideReactionsSaysSoAndImportsIt() throws Exception {
        Settings.REACTION_CHATS_LEFT_OUT.save("PRIVATE");
        String file = SettingsBackup.create();
        Settings.REACTION_CHATS_LEFT_OUT.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("Where to hide reactions: Every chat to Groups and Channels", String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("PRIVATE", Settings.REACTION_CHATS_LEFT_OUT.savedValue());
            assertEquals("the row shows the imported chats", "Only Groups and Channels. Goes for the reactions under messages and the picker.",
                    String.valueOf(page.findPreference(HushTelegramPreferenceFragment.REACTION_CHATS_ROW).getSummary()));
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.REACTION_CHATS_LEFT_OUT.resetToDefault();
        }
    }

    @Test
    public void aFileThatChangesOnlyWhatToCopySaysSoAndImportsIt() throws Exception {
        Settings.SAVE_KINDS_LEFT_OUT.save("MUSIC,VIDEOS,VOICE");
        String file = SettingsBackup.create();
        Settings.SAVE_KINDS_LEFT_OUT.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertEquals("What to copy: Every kind to Documents and Photos", String.valueOf(shadowOf(preview).getMessage()));
            assertEquals("Import", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("MUSIC,VIDEOS,VOICE", Settings.SAVE_KINDS_LEFT_OUT.savedValue());
            assertEquals("the row shows the imported kinds", "Only Documents and Photos. The rest stay in Telegram.",
                    String.valueOf(page.findPreference(HushTelegramPreferenceFragment.SAVE_KINDS_ROW).getSummary()));
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.SAVE_KINDS_LEFT_OUT.resetToDefault();
        }
    }

    /** The code font comes back from a file by its name, and a file can't name one the list doesn't have. */
    @Test
    public void theCodeFontTravelsInAFileAndOnlyAListedOneComesBack() throws Exception {
        assertTrue(SettingsBackup.allowed(Settings.CODE_FONT, ""));
        assertTrue(SettingsBackup.allowed(Settings.CODE_FONT, "telegram"));
        assertFalse(SettingsBackup.allowed(Settings.CODE_FONT, "comic"));
        Settings.CODE_FONT.save("serif");
        String file = SettingsBackup.create();
        Settings.CODE_FONT.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            String says = String.valueOf(shadowOf(preview).getMessage());
            assertTrue(says, says.startsWith("Code font: Your phone's monospace to Typewriter"));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("serif", Settings.CODE_FONT.savedValue());
        } finally {
            Settings.CODE_FONT.resetToDefault();
        }
    }

    /** A file that only picks other folder icons used to say nothing would change and offer no import. */
    @Test
    public void aFileThatChangesOnlyTheFolderIconsOffersTheImport() throws Exception {
        Settings.FOLDER_ICON_PACK.save(app.hushtelegram.extension.telegram.misc.FolderIcons.BOLD);
        String file = SettingsBackup.create();
        Settings.FOLDER_ICON_PACK.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertTrue(String.valueOf(shadowOf(preview).getMessage()), String.valueOf(shadowOf(preview).getMessage()).startsWith("Folder icons: "));
            assertEquals("Import", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals(app.hushtelegram.extension.telegram.misc.FolderIcons.BOLD, Settings.FOLDER_ICON_PACK.savedValue());
        } finally {
            Settings.FOLDER_ICON_PACK.resetToDefault();
        }
    }

    @Test
    public void aFileThatChangesOnlyTheTranslationLanguageSaysSoAndImportsIt() throws Exception {
        Settings.TRANSLATE_TARGET.save("fa");
        String file = SettingsBackup.create();
        Settings.TRANSLATE_TARGET.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            String message = String.valueOf(shadowOf(preview).getMessage());
            assertTrue(message, message.startsWith("The translation language will change.\n\nTranslate into: Telegram's language to "));
            assertTrue(message, message.endsWith("(Persian)"));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("fa", Settings.TRANSLATE_TARGET.savedValue());
            assertTrue("the row shows the imported language", String.valueOf(page.findPreference(
                    TranslateTargetPicker.KEY).getSummary()).contains("(Persian)"));
            // Each translation reads the choice, so nothing waits for a restart.
            assertTrue(AbstractPreferenceFragment.restartPending.isEmpty());
        }
    }

    @Test
    public void cancellingThePreviewChangesNothing() throws Exception {
        String file = fileWith(Settings.DISABLE_UPDATE_CHECKS, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Map<String, ?> before = store();

            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            shownPreview().getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            settle();
            assertNull(page.pendingImport);

            // Back, or a tap outside it, is a cancel too.
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            shownPreview().cancel();
            settle();
            assertNull(page.pendingImport);

            assertEquals(before, store());
            assertTrue(Settings.DISABLE_UPDATE_CHECKS.savedValue());
            assertNull("a cancelled import said something", ShadowToast.getTextOfLatestToast());
        }
    }

    @Test
    @Config(sdk = {28, 30, 33, 36})
    public void aCancelledPickerChangesNothingAndSaysNothing() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            for (String row : new String[]{EXPORT_ROW, IMPORT_ROW}) {
                shadowOf(activity).receiveResult(tap(activity, page, row).intent, Activity.RESULT_CANCELED, null);
                settle();
            }
            assertNull(ShadowToast.getTextOfLatestToast());
            assertNull(ShadowAlertDialog.getLatestAlertDialog());
            assertTrue(page.findPreference(IMPORT_ROW).isEnabled());
        }
    }

    /**
     * The picker is an activity of its own, and Android may rebuild Telegram's behind it, the
     * settings dialog and its page with it. The answer still reaches the rebuilt page: Android
     * finds it by the name the framework gave the page that asked, which the rebuilt one keeps.
     */
    @Test
    @Config(sdk = {28, 30, 33, 36})
    public void thePickersAnswerReachesThePageRebuiltBehindIt() throws Exception {
        String file = fileWith(Settings.DISABLE_UPDATE_CHECKS, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment asked = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            ShadowActivity.IntentForResult started = tap(controller.get(), asked, IMPORT_ROW);

            controller.recreate();
            ShadowLooper.idleMainLooper();
            Activity rebuilt = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(dialogOf(rebuilt));
            assertNotSame("the page wasn't rebuilt", asked, page);

            deliver(rebuilt, started, file);
            AlertDialog preview = shownPreview();
            assertEquals("1 switch will change.\n\nTurn off Telegram's update checks turns off",
                    String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(Settings.DISABLE_UPDATE_CHECKS.savedValue());
            assertEquals("Settings imported. 1 switch changed.", ShadowToast.getTextOfLatestToast());
        }
    }

    @Test
    public void anExportAnswerReachesThePageRebuiltBehindIt() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment asked = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            ShadowActivity.IntentForResult started = tap(controller.get(), asked, EXPORT_ROW);
            controller.recreate();
            ShadowLooper.idleMainLooper();

            Uri uri = SettingsFileProvider.put(AUTHORITY, "rebuilt-export.json", new byte[0]);
            shadowOf(controller.get()).receiveResult(started.intent, Activity.RESULT_OK, new Intent().setData(uri));
            settle();
            assertEquals("Settings exported.", ShadowToast.getTextOfLatestToast());
            assertEquals(SettingsBackup.create(), new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8));
        }
    }

    /**
     * A preview on screen when the activity is rebuilt comes back on the rebuilt page, still
     * unanswered, and the old one goes with the old window.
     */
    @Test
    public void thePreviewComesBackWhenThePageIsRebuilt() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false, Settings.DISABLE_ANALYTICS, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            deliver(controller.get(), tap(controller.get(), page, IMPORT_ROW), file);
            AlertDialog first = shownPreview();
            String message = String.valueOf(shadowOf(first).getMessage());
            assertEquals("2 switches will change.\n\nHide ads turns off\nStop usage reports turns off", message);

            controller.recreate();
            ShadowLooper.idleMainLooper();
            assertFalse("the old preview stayed up over a window that's gone", first.isShowing());
            AlertDialog again = shownPreview();
            assertNotSame(first, again);
            assertEquals(message, String.valueOf(shadowOf(again).getMessage()));
            assertTrue("the rebuild answered the preview", Settings.HIDE_ADS.savedValue());

            again.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertFalse(Settings.DISABLE_ANALYTICS.savedValue());
            assertNull(SettingsL10nTest.pageOf(dialogOf(controller.get())).pendingImport);
        }
    }

    /**
     * Malformed, oversized, duplicate-name, wrong-type and newer-version files each say why and
     * change nothing: no preview, no write, the switches as they were.
     */
    @Test
    public void aRefusedFileSaysWhyAndChangesNothing() throws Exception {
        String good = SettingsBackup.create();
        String key = Settings.HIDE_ADS.key;
        JSONObject wrongType = new JSONObject(good);
        wrongType.getJSONObject("settings").put(key, "false");
        Map<String, SettingsBackup.Reason> files = new LinkedHashMap<>();
        files.put(good.substring(0, good.length() - 3), SettingsBackup.Reason.DAMAGED);
        files.put(good + repeat(' ', SettingsBackup.MAX_BYTES), SettingsBackup.Reason.SIZE);
        files.put(good.replace("\"" + key + "\": true", "\"" + key + "\": false, \"" + key + "\": false"),
                SettingsBackup.Reason.DUPLICATE);
        files.put(wrongType.toString(), SettingsBackup.Reason.VALUE);
        files.put(new JSONObject(good).put("schema", 2).toString(), SettingsBackup.Reason.SCHEMA);
        files.put(new JSONObject(good).put("format", "something else").toString(), SettingsBackup.Reason.FORMAT);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Map<String, ?> before = store();
            for (Map.Entry<String, SettingsBackup.Reason> entry : files.entrySet()) {
                ShadowToast.reset();
                ShadowAlertDialog.reset();
                Counts counts = new Counts();
                withStore(counting(Setting.preferences.preferences, counts, () -> false, false), () -> {
                    deliver(activity, tap(activity, page, IMPORT_ROW), entry.getKey());
                    return null;
                });
                assertEquals(entry.getValue() + " said", SettingsBackupPreference.refusal(entry.getValue()),
                        ShadowToast.getTextOfLatestToast());
                assertNull(entry.getValue() + " showed a preview", ShadowAlertDialog.getLatestAlertDialog());
                assertNull(page.pendingImport);
                assertEquals(entry.getValue() + " opened an editor", 0, counts.edits.get());
                assertEquals(entry.getValue() + " changed the store", before, store());
                assertTrue(page.findPreference(IMPORT_ROW).isEnabled());
            }
            assertTrue(Settings.HIDE_ADS.savedValue());
        }
    }

    /**
     * Export settings names what a file leaves out, from the same decisions this class checks:
     * every switch STAYS_OUT names, by the title its row shows, along with Pause and Debug logging.
     * A build without a feature doesn't name it, and the row never promises a backup of Telegram
     * itself.
     */
    @Test
    public void theExportRowNamesWhatAFileLeavesOut() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            String summary = String.valueOf(page.findPreference(EXPORT_ROW).getSummary());
            List<String> named = new ArrayList<>(STAYS_OUT.keySet());
            named.add(BaseSettings.PAUSED.key);
            named.add(BaseSettings.DEBUG.key);
            for (String key : named) {
                Preference row = page.findPreference(key);
                assertNotNull(key, row);
                assertTrue(key + " isn't named: " + summary, summary.contains(String.valueOf(row.getTitle())));
            }
            assertTrue(summary, summary.contains("the translation service, its key and the chats you turned translation on for"));
            assertTrue(summary, summary.contains("Your chats, drafts and kept messages aren't in it."));
            // What was picked or typed on this phone and never travels, by the title of its row where it has one.
            for (String stays : STAYS_ON_THIS_PHONE) assertTrue(stays + " isn't named: " + summary, summary.contains(stays));
            // Bookmarks go in the file as a list of their own.
            assertFalse(summary, summary.contains("Bookmarks"));
        }
        String partial = HushTelegramPreferenceFragment.exportSummary(java.util.EnumSet.noneOf(PatchFamily.class));
        assertTrue(partial, partial.contains("Left out of the file: Pause HushTelegram"));
        assertTrue(partial, partial.contains("Check for new HushTelegram releases"));
        // The lock and the settings look keep their own state, which a file doesn't carry.
        assertTrue(partial, partial.contains("Lock HushTelegram settings"));
        assertTrue(partial, partial.contains("Settings look"));
        for (String missing : new String[]{"UnifiedPush", "Folders by chat type", "translation service"}) {
            assertFalse("a build without it named " + missing, partial.contains(missing));
        }
        for (String missing : STAYS_ON_THIS_PHONE) assertFalse("a build without it named " + missing, partial.contains(missing));
    }

    /**
     * While a file is read, both rows are out of reach and the one acting says what it's doing,
     * which is also what a screen reader hears as its state. A second picker can't be opened.
     */
    @Test
    public void theRowsAreOutOfReachWhileAFileIsRead() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Preference export = page.findPreference(EXPORT_ROW);
            Preference importRow = page.findPreference(IMPORT_ROW);
            String exportSummary = String.valueOf(export.getSummary());
            String importSummary = String.valueOf(importRow.getSummary());

            CountDownLatch release = new CountDownLatch(1);
            SettingsFileProvider.stall = release;
            Uri uri = SettingsFileProvider.put(AUTHORITY, "slow.json", SettingsBackup.create().getBytes(StandardCharsets.UTF_8));
            ShadowActivity.IntentForResult started = tap(activity, page, IMPORT_ROW);
            shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, new Intent().setData(uri));
            try {
                assertFalse(export.isEnabled());
                assertFalse(importRow.isEnabled());
                assertEquals("Reading the settings file", String.valueOf(importRow.getSummary()));
                assertEquals("the other row explains why it is unavailable", "Reading the settings file", String.valueOf(export.getSummary()));

                click(export);
                assertNull("a tap during a read opened a picker", shadowOf(activity).getNextStartedActivityForResult());
            } finally {
                release.countDown();
            }
            settle();
            assertTrue(export.isEnabled());
            assertTrue(importRow.isEnabled());
            assertEquals(exportSummary, String.valueOf(export.getSummary()));
            assertEquals(importSummary, String.valueOf(importRow.getSummary()));
            shownPreview().cancel();
            settle();
        }
    }

    /**
     * A full worker queue runs nothing, says so, and leaves the rows usable for another try.
     *
     * <p>The pool is one static executor for every test in the JVM, and a worker left finishing
     * something else when the fill stops hands its slot to the read (the full suite saw that on
     * 2026-09-26, with the pool drained first). WorkerPoolForTests holds it full until every worker
     * holds a filler.
     */
    @Test
    @Config(sdk = {28, 30, 33, 36})
    public void aFullWorkerQueueLeavesTheRowsUsable() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            byte[] bytes = fileWith(Settings.HIDE_ADS, false).getBytes(StandardCharsets.UTF_8);
            Uri uri = SettingsFileProvider.put(AUTHORITY, "queued.json", bytes);
            ShadowActivity.IntentForResult started = tap(activity, page, IMPORT_ROW);

            try (WorkerPoolForTests full = WorkerPoolForTests.fill()) {
                shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, new Intent().setData(uri));
                ShadowLooper.idleMainLooper();
                assertEquals("Couldn't start that. Try again in a moment.", ShadowToast.getTextOfLatestToast());
                assertEquals("the file was read anyway", 0, SettingsFileProvider.opened.get());
                assertTrue(page.findPreference(IMPORT_ROW).isEnabled());
                assertTrue(page.findPreference(EXPORT_ROW).isEnabled());
            }
            settle();
            // And it works once the queue has room.
            deliver(activity, tap(activity, page, IMPORT_ROW), fileWith(Settings.HIDE_ADS, false));
            shownPreview().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(Settings.HIDE_ADS.savedValue());
        }
    }

    /**
     * An import whose worker can't start, after it has claimed the rows, gives them back and
     * changes nothing. That path has no wait to run out, so nothing else would: the rows would
     * stay out of reach until Telegram restarts. Here the worker queue fills up while the preview
     * is on screen, so Import finds no room.
     */
    @Test
    public void anImportWhoseWorkerCantStartGivesTheRowsBack() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            RuntimeException escaped = null;
            try (WorkerPoolForTests full = WorkerPoolForTests.fill()) {
                try {
                    preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                    ShadowLooper.idleMainLooper();
                } catch (RuntimeException failure) {
                    escaped = failure;
                }
                assertTrue("the rows stayed out of reach", page.findPreference(IMPORT_ROW).isEnabled());
                assertTrue(page.findPreference(EXPORT_ROW).isEnabled());
                assertFalse(AbstractPreferenceFragment.settingImportInProgress);
                assertNull("the failure reached Telegram", escaped);
                assertEquals("Couldn't start that. Try again in a moment.", ShadowToast.getTextOfLatestToast());
                assertTrue("a switch changed", Settings.HIDE_ADS.savedValue());
            }
            settle();

            // And the next import goes through.
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            shownPreview().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(Settings.HIDE_ADS.savedValue());
        }
    }

    /**
     * A switch that takes effect at the next start owes a restart when a file changes it, the same
     * as when its row does. The card and the restart row say so, on the page and on one rebuilt
     * afterwards, until a file puts back the value Telegram is running with, and then only for that
     * switch. A file that names the switch as it is, or whose write is put back, owes nothing new.
     * Nothing is asked along the way: the preview is the only dialog.
     *
     * <p>An import used to skip that bookkeeping, and the card said "Your switches are working."
     * over a font, a theme or a tab bar that hadn't changed yet.
     */
    @Test
    public void anImportedSwitchThatWaitsForARestartSaysSoUntilItsRunningValueIsBack() throws Exception {
        List<BooleanSetting> gated = Arrays.asList(Settings.USE_SYSTEM_FONT, Settings.AMOLED_BLACK,
                Settings.DISABLE_ARCHIVE_PULL, Settings.HIDE_CONTACTS_TAB);
        String on = fileWith(Settings.USE_SYSTEM_FONT, true, Settings.AMOLED_BLACK, true,
                Settings.DISABLE_ARCHIVE_PULL, true, Settings.HIDE_CONTACTS_TAB, true);
        String off = fileWith(Settings.USE_SYSTEM_FONT, false, Settings.AMOLED_BLACK, false,
                Settings.DISABLE_ARCHIVE_PULL, false, Settings.HIDE_CONTACTS_TAB, false);
        String working = "Your switches are working.";
        String waiting = "A change here applies after Telegram restarts.";
        Set<String> owed = AbstractPreferenceFragment.restartPending;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            for (BooleanSetting setting : gated) assertTrue(setting.key + " takes effect at once", setting.rebootApp);

            // Named as they are, next to a switch that does change.
            JSONObject asTheyAre = new JSONObject(off);
            asTheyAre.getJSONObject("settings").put(Settings.HIDE_ADS.key, false);
            importFile(controller.get(), page, asTheyAre.toString());
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertEquals("a switch a file left as it was owes a restart", Collections.emptySet(), new TreeSet<>(owed));
            assertEquals(working, overview(page));

            // A write that's put back changed nothing.
            importFile(controller.get(), page, on, FailingStore.Fault.COMMIT_THROWS);
            assertEquals("Couldn't import the settings. Nothing was changed.", ShadowToast.getTextOfLatestToast());
            assertEquals("a write that was put back owes a restart", Collections.emptySet(), new TreeSet<>(owed));
            assertEquals(working, overview(page));

            importFile(controller.get(), page, on);
            assertEquals("Settings imported. 4 switches changed.", ShadowToast.getTextOfLatestToast());
            assertFalse("the import asked something after its preview", ShadowAlertDialog.getLatestAlertDialog().isShowing());
            assertEquals(keys(gated), new TreeSet<>(owed));
            assertEquals(waiting, overview(page));
            assertEquals("Restart Telegram to apply 4 changes", restartRow(page));

            // The page is rebuilt. Telegram runs what it ran, so it owes what it owed.
            controller.recreate();
            ShadowLooper.idleMainLooper();
            page = SettingsL10nTest.pageOf(dialogOf(controller.get()));
            assertEquals(keys(gated), new TreeSet<>(owed));
            assertEquals(waiting, overview(page));
            assertEquals("Restart Telegram to apply 4 changes", restartRow(page));

            // A file that would put them back, whose write doesn't land.
            importFile(controller.get(), page, off, FailingStore.Fault.COMMIT_THROWS);
            assertEquals(keys(gated), new TreeSet<>(owed));
            assertEquals(waiting, overview(page));

            // Back to the running value one at a time: each takes its own debt off and no other.
            Set<String> left = keys(gated);
            for (BooleanSetting setting : gated) {
                importFile(controller.get(), page, fileWith(setting, false));
                left.remove(setting.key);
                assertEquals("after " + setting.key + " went back", left, new TreeSet<>(owed));
                assertEquals("after " + setting.key + " went back", left.isEmpty() ? working : waiting, overview(page));
            }
            assertNull("the restart row outlived the changes it was for", restartRow(page));
        }
    }

    // ---- The app holding the file ------------------------------------------------------------

    private static final String EXPORT_TIMEOUT = "That app is slow. It may still save the file, so check it.";
    private static final String IMPORT_TIMEOUT = "That app is slow to answer. Nothing was changed. Try again.";
    private static final String STALLED = "That file's app still hasn't answered. Try again later.";
    private static final String MISMATCH = "Saved, but the file doesn't match. Save it again as a new file.";
    private static final String UNCHECKED = "Settings exported but not checked. Open the file to make sure.";

    /**
     * An app that turns "wt" down gets "w", which here keeps the old file's longer tail. The file is
     * read back and the export says it doesn't read as what was written, rather than claiming
     * success. An app that truncates gets the plain answer.
     */
    @Test
    public void anExportThatKeepsOldBytesIsReadBackAndSaysSo() throws Exception {
        SettingsFileProvider.refusesTruncate = true;
        String now = SettingsBackup.create();
        Uri uri = SettingsFileProvider.put(AUTHORITY, "old.json",
                (now + repeat(' ', 64) + "{\"old\":true}").getBytes(StandardCharsets.UTF_8));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            String resting = String.valueOf(page.findPreference(EXPORT_ROW).getSummary());
            export(activity, page, uri);
            assertEquals(MISMATCH, ShadowToast.getTextOfLatestToast());
            assertEquals("the row keeps the answer a two-line toast cuts off at large text",
                    MISMATCH + "\n" + resting, String.valueOf(page.findPreference(EXPORT_ROW).getSummary()));
            String kept = new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8);
            assertTrue("the app truncated after all", kept.startsWith(now) && kept.endsWith("{\"old\":true}"));
            assertEquals(SettingsBackup.Reason.DAMAGED, reasonFor(kept));
            assertTrue(page.findPreference(EXPORT_ROW).isEnabled());

            SettingsFileProvider.refusesTruncate = false;
            export(activity, page, uri);
            assertEquals("Settings exported.", ShadowToast.getTextOfLatestToast());
            assertEquals("the newer answer replaces the older one", "Settings exported.\n" + resting,
                    String.valueOf(page.findPreference(EXPORT_ROW).getSummary()));
            assertEquals(now, new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8));
        }
    }

    /** An app that won't open the file for reading leaves the export unchecked, and the export says so. */
    @Test
    public void anExportTheAppWontReadBackSaysItWasNotChecked() throws Exception {
        SettingsFileProvider.readFailure = new SecurityException("no read grant");
        Uri uri = SettingsFileProvider.put(AUTHORITY, "write-only.json", new byte[0]);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            export(activity, page, uri);
            assertEquals(UNCHECKED, ShadowToast.getTextOfLatestToast());
            assertEquals(SettingsBackup.create(), new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8));
            assertTrue(page.findPreference(EXPORT_ROW).isEnabled());
        }
    }

    /** A runtime failure partway through a read is refused like an IOException, with a message and the rows back. */
    @Test
    public void aRuntimeFailureWhileReadingIsUnreadable() throws Exception {
        InputStream failing = new InputStream() {
            private int given;

            @Override public int read() {
                if (given++ < 3) return '{';
                throw new IllegalStateException("the app went away");
            }
        };
        assertEquals(SettingsBackup.Reason.UNREADABLE, readReason(failing));

        SettingsFileProvider.readFailure = new IllegalStateException("the app went away");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            ShadowAlertDialog.reset();
            String resting = String.valueOf(page.findPreference(IMPORT_ROW).getSummary());
            String exportResting = String.valueOf(page.findPreference(EXPORT_ROW).getSummary());
            deliver(activity, tap(activity, page, IMPORT_ROW), SettingsBackup.create());
            String refused = SettingsBackupPreference.refusal(SettingsBackup.Reason.UNREADABLE);
            assertEquals(refused, ShadowToast.getTextOfLatestToast());
            assertEquals(refused + "\n" + resting, String.valueOf(page.findPreference(IMPORT_ROW).getSummary()));
            assertEquals("only the acting row says it", exportResting, String.valueOf(page.findPreference(EXPORT_ROW).getSummary()));
            assertNull(ShadowAlertDialog.getLatestAlertDialog());
            assertTrue(page.findPreference(IMPORT_ROW).isEnabled());
            assertTrue(page.findPreference(EXPORT_ROW).isEnabled());
        }
    }

    /**
     * An app that never answers: after the wait the rows come back, the cancel reaches the app and
     * the message says only that HushTelegram stopped waiting. While the app still holds a worker
     * nothing new starts, and its late answer shows no preview and says nothing.
     */
    @Test
    @Config(sdk = {28, 30, 33, 36})
    public void aStalledAppGivesTheRowsBackAndItsLateAnswerChangesNothing() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        SettingsFileProvider.stall = release;
        SettingsFileProvider.ignoresCancel = true;
        Uri uri = SettingsFileProvider.put(AUTHORITY, "stalled.json",
                fileWith(Settings.HIDE_ADS, false).getBytes(StandardCharsets.UTF_8));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            ShadowAlertDialog.reset();
            Preference importRow = page.findPreference(IMPORT_ROW);
            try {
                shadowOf(activity).receiveResult(tap(activity, page, IMPORT_ROW).intent, Activity.RESULT_OK,
                        new Intent().setData(uri));
                ShadowLooper.idleMainLooper();
                assertFalse(importRow.isEnabled());
                awaitHeldOpen();
                waitOut();
                assertEquals(IMPORT_TIMEOUT, ShadowToast.getTextOfLatestToast());
                assertTrue(importRow.isEnabled());
                assertTrue(page.findPreference(EXPORT_ROW).isEnabled());
                assertEquals("the cancel never reached the app", 1, SettingsFileProvider.cancels.get());

                ShadowToast.reset();
                click(page.findPreference(EXPORT_ROW));
                assertNull("a picker opened while a stuck app held a worker",
                        shadowOf(activity).getNextStartedActivityForResult());
                assertEquals(STALLED, ShadowToast.getTextOfLatestToast());
            } finally {
                release.countDown();
            }
            settle();
            assertNull("the late answer showed a preview", ShadowAlertDialog.getLatestAlertDialog());
            assertNull(page.pendingImport);
            assertEquals("the late answer said something", STALLED, ShadowToast.getTextOfLatestToast());
            assertTrue(Settings.HIDE_ADS.savedValue());

            // Once the app has answered, a new read starts.
            deliver(activity, tap(activity, page, IMPORT_ROW), fileWith(Settings.HIDE_ADS, false));
            shownPreview().cancel();
            settle();
        }
    }

    /**
     * An export whose app honours the cancel ends when the screen stops waiting, so the next one
     * starts at once. One whose app ignores it keeps a second export off the file until it has
     * answered, and its late answer is neither written to nor called a success.
     */
    @Test
    public void aStalledExportIsCancelledOrKeepsASecondWriteOffItsFile() throws Exception {
        Uri uri = SettingsFileProvider.put(AUTHORITY, "busy.json", new byte[0]);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            SettingsFileProvider.stall = new CountDownLatch(1);
            shadowOf(activity).receiveResult(tap(activity, page, EXPORT_ROW).intent, Activity.RESULT_OK,
                    new Intent().setData(uri));
            ShadowLooper.idleMainLooper();
            awaitHeldOpen();
            waitOut();
            assertEquals(EXPORT_TIMEOUT, ShadowToast.getTextOfLatestToast());
            assertEquals(1, SettingsFileProvider.cancels.get());
            settle();
            assertEquals("the cancelled export said more", EXPORT_TIMEOUT, ShadowToast.getTextOfLatestToast());
            assertEquals(0, SettingsFileProvider.get(uri).length);

            CountDownLatch release = new CountDownLatch(1);
            SettingsFileProvider.stall = release;
            SettingsFileProvider.ignoresCancel = true;
            try {
                shadowOf(activity).receiveResult(tap(activity, page, EXPORT_ROW).intent, Activity.RESULT_OK,
                        new Intent().setData(uri));
                ShadowLooper.idleMainLooper();
                awaitHeldOpen();
                waitOut();
                assertEquals(EXPORT_TIMEOUT, ShadowToast.getTextOfLatestToast());
                ShadowToast.reset();
                click(page.findPreference(EXPORT_ROW));
                assertNull("a second write could reach the file", shadowOf(activity).getNextStartedActivityForResult());
                assertEquals(STALLED, ShadowToast.getTextOfLatestToast());
            } finally {
                release.countDown();
            }
            settle();
            // Handed over after the cancel, the file is closed unwritten, and nothing is said.
            assertEquals(0, SettingsFileProvider.get(uri).length);
            assertEquals("the late answer was called a success", STALLED, ShadowToast.getTextOfLatestToast());

            SettingsFileProvider.stall = null;
            export(activity, page, uri);
            assertEquals("Settings exported.", ShadowToast.getTextOfLatestToast());
        }
    }

    /**
     * A test that stops while the app still holds its file, as a failed assertion does, leaves the
     * next test nothing busy. The cleanup lets the open go, so the run ends and gives the rows back
     * the way it does in the app. A held open used to outlast the cleanup's wait for background
     * work, which skipped the rest of the cleanup and kept the rows claimed for every later test.
     */
    @Test
    public void aTestThatStopsWhileTheAppHoldsItsFileLeavesTheNextOneFree() throws Exception {
        SettingsFileProvider.stall = new CountDownLatch(1);
        Uri held = SettingsFileProvider.put(AUTHORITY, "held.json", SettingsBackup.create().getBytes(StandardCharsets.UTF_8));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            shadowOf(activity).receiveResult(tap(activity, page, IMPORT_ROW).intent, Activity.RESULT_OK,
                    new Intent().setData(held));
            assertFalse(page.findPreference(EXPORT_ROW).isEnabled());
            awaitHeldOpen();
        }
        // What runs after a failed test and before the next one.
        restore();
        startClean();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            assertTrue("the next test started with the rows busy", page.findPreference(EXPORT_ROW).isEnabled());
            export(activity, page, SettingsFileProvider.put(AUTHORITY, "next.json", new byte[0]));
            assertEquals("Settings exported.", ShadowToast.getTextOfLatestToast());
        }
    }

    // ---- Helpers -------------------------------------------------------------------------------

    /** Taps a row and hands back the picker it opened. */
    private static ShadowActivity.IntentForResult tap(Activity activity, HushTelegramPreferenceFragment page, String row) {
        Preference control = page.findPreference(row);
        assertNotNull("no such row", control);
        assertEquals(L10n.t("Settings backup"), control.getParent().getTitle());
        assertTrue("the backup page wasn't reachable", page.navigation.open(control));
        android.widget.ListView list = page.getView().findViewById(android.R.id.list);
        int position = -1;
        for (int i = 0; i < list.getCount(); i++) if (list.getItemAtPosition(i) == control) position = i;
        assertTrue("the backup control wasn't visible", position >= 0);
        android.view.View view = list.getAdapter().getView(position, null, list);
        assertTrue(list.performItemClick(view, position, list.getAdapter().getItemId(position)));
        ShadowActivity.IntentForResult started = shadowOf(activity).getNextStartedActivityForResult();
        assertNotNull(row + " opened no picker", started);
        return started;
    }

    private static void click(Preference row) {
        assertNotNull("no such row", row);
        row.getOnPreferenceClickListener().onPreferenceClick(row);
    }

    /** Exports through the picker to [uri], and waits for what that sets off. */
    private static void export(Activity activity, HushTelegramPreferenceFragment page, Uri uri) throws Exception {
        shadowOf(activity).receiveResult(tap(activity, page, EXPORT_ROW).intent, Activity.RESULT_OK, new Intent().setData(uri));
        settle();
    }

    /** Lets the screen's wait for the file's app run out. */
    private static void waitOut() {
        ShadowLooper.idleMainLooper(SettingsBackupPreference.timeoutMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Waits until the app holds the open with its cancel listener in place, as it has long before
     * 30 seconds run out on a phone. waitOut moves only the main thread's clock, so without this the
     * worker may not have reached the app when the cancel goes out, and the app never counts it.
     */
    private static void awaitHeldOpen() throws InterruptedException {
        assertTrue("the app never got the open", SettingsFileProvider.holding.tryAcquire(5, TimeUnit.SECONDS));
    }

    /** Answers a picker with a file holding [text], and waits for what that sets off. */
    private static void deliver(Activity activity, ShadowActivity.IntentForResult started, String text) throws Exception {
        Uri uri = SettingsFileProvider.put(AUTHORITY, System.nanoTime() + ".json", text.getBytes(StandardCharsets.UTF_8));
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, new Intent().setData(uri));
        settle();
    }

    /**
     * A file can't show the hidden chats or accounts again past their passcode: an import that
     * would turn one of them off, or its lock, asks for Telegram's passcode first and writes
     * nothing until it's typed, as the switches themselves do.
     */
    @Test
    public void anImportThatWouldShowHiddenChatsOrAccountsAsksForThePasscodeFirst() throws Exception {
        app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.use("2468");
        BooleanSetting[][] locks = {{Settings.HIDDEN_CHATS, Settings.HIDDEN_CHATS_PASSCODE},
                {Settings.HIDE_ACCOUNTS, Settings.HIDDEN_ACCOUNTS_LOCK}};
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTelegramPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            for (BooleanSetting[] lock : locks) {
                for (BooleanSetting turnedOff : lock) {
                    lock[0].save(true);
                    lock[1].save(true);
                    ShadowAlertDialog.reset();
                    importFile(activity, page, fileWith(turnedOff, false));
                    AlertDialog prompt = ShadowAlertDialog.getLatestAlertDialog();
                    assertNotNull(turnedOff.key + ": nothing asked", prompt);
                    assertEquals(turnedOff.key, "Passcode needed", String.valueOf(shadowOf(prompt).getTitle()));
                    assertTrue(turnedOff.key + ": written before the passcode", turnedOff.savedValue());
                    ((android.widget.EditText) prompt.findViewById(android.R.id.edit)).setText("2468");
                    prompt.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                    settle();
                    assertFalse(turnedOff.key + ": the passcode lets the file in", turnedOff.savedValue());
                    assertEquals("Settings imported. 1 switch changed.", ShadowToast.getTextOfLatestToast());
                }
            }

            // Lock picked chats is the same: off, every locked chat opens freely.
            PatchFamily.capabilitiesForTests = java.util.EnumSet.of(PatchFamily.Capability.CHAT_LOCK);
            Settings.CHAT_LOCK.save(true);
            ShadowAlertDialog.reset();
            importFile(activity, page, fileWith(Settings.CHAT_LOCK, false));
            AlertDialog locked = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("the chat lock: nothing asked", locked);
            assertEquals("Passcode needed", String.valueOf(shadowOf(locked).getTitle()));
            locked.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            settle();
            assertTrue("a cancel keeps the chats locked", Settings.CHAT_LOCK.savedValue());
            PatchFamily.capabilitiesForTests = null;

            // Cancel leaves the whole file out.
            Settings.HIDDEN_CHATS.save(true);
            Settings.HIDDEN_CHATS_PASSCODE.save(true);
            boolean hideAds = Settings.HIDE_ADS.savedValue();
            ShadowAlertDialog.reset();
            importFile(activity, page, fileWith(Settings.HIDDEN_CHATS, false, Settings.HIDE_ADS, !hideAds));
            AlertDialog prompt = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("nothing asked", prompt);
            assertEquals("Passcode needed", String.valueOf(shadowOf(prompt).getTitle()));
            prompt.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            settle();
            assertTrue(Settings.HIDDEN_CHATS.savedValue());
            assertEquals("nothing of the file is written", hideAds, Settings.HIDE_ADS.savedValue());

            // With the lock off, a file turns them off like any other switch.
            Settings.HIDDEN_CHATS_PASSCODE.save(false);
            ShadowAlertDialog.reset();
            importFile(activity, page, fileWith(Settings.HIDDEN_CHATS, false));
            assertFalse(Settings.HIDDEN_CHATS.savedValue());
            assertEquals("Settings imported. 1 switch changed.", ShadowToast.getTextOfLatestToast());
        } finally {
            app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.restore();
            PatchFamily.capabilitiesForTests = null;
            for (BooleanSetting setting : new BooleanSetting[]{Settings.HIDDEN_CHATS, Settings.HIDDEN_CHATS_PASSCODE,
                    Settings.HIDE_ACCOUNTS, Settings.HIDDEN_ACCOUNTS_LOCK, Settings.HIDE_ADS, Settings.CHAT_LOCK}) {
                setting.resetToDefault();
            }
        }
    }

    /**
     * Imports [file] the whole way: the picker, the preview and its Import button, through a store
     * with [faults], and waits for it to end.
     */
    private static void importFile(Activity activity, HushTelegramPreferenceFragment page, String file,
                                   FailingStore.Fault... faults) throws Exception {
        deliver(activity, tap(activity, page, IMPORT_ROW), file);
        try (FailingStore ignored = FailingStore.install(faults)) {
            shownPreview().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
        }
    }

    /**
     * What the status card says. The home list draws the card only while paused or a newer release
     * is news, so with nothing paused the restart row (see {@link #restartRow}) is what shows a
     * change that's owed, and the card's line stays right for when it is drawn.
     */
    private static String overview(HushTelegramPreferenceFragment page) {
        while (page.navigation.back()) { }
        return String.valueOf(page.getPreferenceScreen().getPreference(0).getSummary());
    }

    /** What Tap to apply changes waits to apply, as the screen reads it, or null when the bar isn't up. */
    private static String restartRow(HushTelegramPreferenceFragment page) {
        android.view.View screen = page.getParentFragment().getView();
        if (screen.findViewWithTag(SettingsDialog.RESTART_BAR).getVisibility() != android.view.View.VISIBLE) return null;
        return String.valueOf(((android.widget.TextView) screen.findViewWithTag(SettingsDialog.RESTART_STATUS)).getText());
    }

    private static AlertDialog shownPreview() {
        AlertDialog preview = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("no preview", preview);
        assertTrue("the preview isn't showing", preview.isShowing());
        return preview;
    }

    private static SettingsDialog dialogOf(Activity activity) {
        SettingsDialog dialog = (SettingsDialog) activity.getFragmentManager().findFragmentByTag("hushtelegram_settings");
        assertNotNull("the settings didn't come back", dialog);
        return dialog;
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            ShadowLooper.idleMainLooper();
        }
    }

    /** A list's lines as a file holds them. */
    private static org.json.JSONArray lines(String... each) {
        return new org.json.JSONArray(Arrays.asList(each));
    }

    private static SettingsBackup.Reason reasonFor(String text) {
        try {
            SettingsBackup.parse(text);
        } catch (SettingsBackup.Rejected refused) {
            return refused.reason;
        }
        throw new AssertionError("accepted: " + printable(text));
    }

    private static SettingsBackup.Reason readReason(InputStream input) {
        try {
            SettingsBackup.read(input);
        } catch (SettingsBackup.Rejected refused) {
            return refused.reason;
        }
        throw new AssertionError("read without a refusal");
    }

    /** A file naming only these switches, as [setting, value] pairs. */
    private static String fileWith(Object... pairs) throws Exception {
        JSONObject switches = new JSONObject();
        for (int index = 0; index < pairs.length; index += 2) {
            switches.put(((BooleanSetting) pairs[index]).key, pairs[index + 1]);
        }
        return new JSONObject().put("format", SettingsBackup.FORMAT).put("schema", SettingsBackup.SCHEMA)
                .put("settings", switches).toString();
    }

    private static Map<String, ?> store() {
        return new HashMap<>(Setting.preferences.preferences.getAll());
    }

    /** Applies [file] through a store with [faults], and hands back the failure it has to end in. */
    private static SettingsBackup.ApplyFailed failedApply(String file, FailingStore.Fault... faults) throws Exception {
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        try (FailingStore ignored = FailingStore.install(faults)) {
            SettingsBackup.apply(snapshot);
        } catch (SettingsBackup.ApplyFailed failed) {
            return failed;
        }
        throw new AssertionError("a failed write was reported as written: " + Arrays.toString(faults));
    }

    private static Set<String> keys(List<? extends Setting<?>> settings) {
        Set<String> keys = new TreeSet<>();
        for (Setting<?> setting : settings) keys.add(setting.key);
        return keys;
    }

    private static Set<String> names(JSONObject object) {
        Set<String> names = new TreeSet<>();
        for (Iterator<String> iterator = object.keys(); iterator.hasNext(); ) names.add(iterator.next());
        return names;
    }

    private static List<Setting<?>> declaredSettings(Class<?> owner) throws IllegalAccessException {
        List<Setting<?>> found = new ArrayList<>();
        for (Field field : owner.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && Setting.class.isAssignableFrom(field.getType())) {
                found.add((Setting<?>) field.get(null));
            }
        }
        return found;
    }

    private static String repeat(char character, int count) {
        char[] run = new char[count];
        Arrays.fill(run, character);
        return new String(run);
    }

    private static String printable(String text) {
        String shown = text.length() > 80 ? text.substring(0, 80) + "..." : text;
        return shown.replace("\0", "\\0");
    }

    private static final class Counts {
        final AtomicInteger edits = new AtomicInteger();
        final AtomicInteger commits = new AtomicInteger();
        final AtomicInteger applies = new AtomicInteger();
    }

    private interface Body<T> {
        T run() throws Exception;
    }

    /** Runs [body] with Setting's store swapped for [store], and puts the real one back after. */
    private static <T> T withStore(SharedPreferences store, Body<T> body) throws Exception {
        Field field = SharedPrefCategory.class.getDeclaredField("preferences");
        field.setAccessible(true);
        Object original = field.get(Setting.preferences);
        field.set(Setting.preferences, store);
        try {
            return body.run();
        } finally {
            field.set(Setting.preferences, original);
        }
    }

    /**
     * [target], counting editors and their commits. While [fail] answers true, a commit reports
     * failure: after landing, or, with [landThenLose], the first lands and the rest never do.
     */
    private static SharedPreferences counting(SharedPreferences target, Counts counts, BooleanSupplier fail,
                                              boolean landThenLose) {
        return (SharedPreferences) Proxy.newProxyInstance(target.getClass().getClassLoader(),
                new Class<?>[]{SharedPreferences.class}, (proxy, method, args) -> {
                    if (!method.getName().equals("edit")) return method.invoke(target, args);
                    counts.edits.incrementAndGet();
                    SharedPreferences.Editor editor = target.edit();
                    return Proxy.newProxyInstance(editor.getClass().getClassLoader(),
                            new Class<?>[]{SharedPreferences.Editor.class}, (editorProxy, call, values) -> {
                                if (call.getName().equals("apply")) {
                                    counts.applies.incrementAndGet();
                                    return call.invoke(editor, values);
                                }
                                if (call.getName().equals("commit")) {
                                    int commit = counts.commits.incrementAndGet();
                                    if (landThenLose && commit > 1 && fail.getAsBoolean()) return false;
                                    Object landed = call.invoke(editor, values);
                                    return !fail.getAsBoolean() && (Boolean) landed;
                                }
                                Object result = call.invoke(editor, values);
                                return result instanceof SharedPreferences.Editor ? editorProxy : result;
                            });
                });
    }
}
