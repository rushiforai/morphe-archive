/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from:
 * https://github.com/SysAdminDoc/hushfeed/blob/bcc57ee555f4346c4eb1cbdae9f6ca8a3fa6fef4/extensions/tiktok/src/test/java/app/hushpinterest/extension/tiktok/settings/SettingsBackupTest.java
 * Copyright 2026 Hushfeed contributors (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026: rewritten around the list of switches a file may
 * carry, the preview an import shows first, and the picker round trip through Hushfacebook's
 * settings dialog, the activity rebuilt behind the picker included.
 */
package app.hushpinterest.extension.pinterest.settings;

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
import android.os.BadParcelableException;
import android.os.Parcel;
import android.os.Parcelable;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import org.json.JSONArray;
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
import org.robolectric.util.ReflectionHelpers;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import app.hushpinterest.extension.pinterest.ads.AiPins;
import app.hushpinterest.extension.pinterest.ads.SeenPins;
import app.hushpinterest.extension.pinterest.ui.BoardSheet;
import app.hushpinterest.extension.pinterest.ui.BoardTabCovers;
import app.hushpinterest.extension.pinterest.ui.BoardTabs;
import app.hushpinterest.extension.pinterest.ui.LandingTab;
import app.hushpinterest.extension.pinterest.ui.LoadAhead;
import app.hushpinterest.extension.pinterest.ui.PinMenuRows;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.pinterest.ui.PostedDate;
import app.hushpinterest.extension.pinterest.ui.SaveSound;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.WorkerPoolForTests;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.AppLanguage;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.FailingStore;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.StringSetting;
import app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;
import app.hushpinterest.extension.shared.settings.preference.SharedPrefCategory;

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
    private static final Map<String, String> STAYS_OUT = Map.of(
            "hushpinterest_check_releases",
            "It puts the phone online. A shared settings file mustn't opt this phone into a release "
                    + "check, so it's switched on from the phone's own screen.",
            "hushpinterest_keep_backup",
            "It's on only where a backup file was picked on this phone, and an import brings none.");

    /**
     * Text settings anywhere in the extension that stay out of a settings file, each with the
     * reason, keyed by key for the same reason as {@link #STAYS_OUT}. Every StringSetting is either
     * in SettingsBackup.TEXTS or here, and the scan below fails on one that's in neither.
     */
    private static final Map<String, String> STAYS_OUT_TEXTS = staysOutTexts();

    private static Map<String, String> staysOutTexts() {
        Map<String, String> out = new LinkedHashMap<>();
        String granted = "A file this phone's files app granted, which another phone can't open, so it's picked "
                + "on each phone.";
        out.put("hushpinterest_download_folder", "A folder this phone's files app granted, which another phone "
                + "can't write to, so it's picked on each phone.");
        out.put("hushpinterest_save_sound", granted);
        out.put("hushpinterest_save_sound_name", "The name of that file, which goes with it.");
        out.put("hushpinterest_board_save_sound", granted);
        out.put("hushpinterest_board_save_sound_name", "The name of that file, which goes with it.");
        out.put("hushpinterest_board_tab_covers", "Covers picked per board: pins and photos from this phone's "
                + "files, kept under board ids of the account signed in here.");
        out.put("hushpinterest_opening_board", "Names a board on the account signed in here, so it stays out of "
                + "exported settings files.");
        out.put("hushpinterest_backup_file", granted);
        out.put("hushpinterest_backup_written", "What was last written to that file, which goes with it.");
        String release = "What this phone's own release check last found online, which only the check writes.";
        out.put("hushpinterest_release_result", release);
        out.put("hushpinterest_release_newest", release);
        out.put("hushpinterest_release_pinterest", release);
        out.put("hushpinterest_release_pinterest_targets_v2", release);
        out.put("morphe_debug_log_filters", "Part of Debug logging, which stays out of every file.");
        out.put("morphe_experimental_app_target_confirmed", "HushPinterest's note that someone on this phone "
                + "confirmed an untested Pinterest version.");
        return Collections.unmodifiableMap(out);
    }

    /** HushPinterest's own state and its diagnostics. None of them is ever in a file. */
    private static List<Setting<?>> neverInAFile() {
        return Arrays.asList(BaseSettings.PAUSED, BaseSettings.SAFE_MODE, BaseSettings.DEBUG,
                BaseSettings.DEBUG_LOG_FILTERS, BaseSettings.DEBUG_STACKTRACE, BaseSettings.DEBUG_TOAST_ON_ERROR,
                BaseSettings.CAPTURE_JAVA_CRASHES, BaseSettings.MORPHE_LANGUAGE, BaseSettings.SHOW_MENU_ICONS,
                BaseSettings.FIRST_TIME_APP_LAUNCHED, BaseSettings.EXPERIMENTAL_APP_CONFIRMED,
                BaseSettings.CHECK_ENVIRONMENT_WARNINGS_ISSUED, BaseSettings.HUSH_LANGUAGE,
                BaseSettings.RISK_NOTICE_DISMISSED);
    }

    private static final String EXPORT_ROW = "action_export_settings";
    private static final String IMPORT_ROW = "action_import_settings";
    private static final String UNDO_ROW = "action_undo_import";
    private static final String BACKUP_ROW = "hushpinterest_keep_backup";
    /** The app behind every file the tests pick. */
    private static final String AUTHORITY = "settings-test";

    @Before
    public void startClean() {
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) setting.resetToDefault();
        for (StringSetting setting : SettingsBackup.TEXTS) setting.resetToDefault();
        SettingsBackup.discardUndo();
        PatchFamily.inBuildForTests = java.util.EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = null;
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
        for (StringSetting setting : SettingsBackup.TEXTS) setting.resetToDefault();
        // These stay out of every file, so the list above doesn't reach them.
        Settings.CHECK_FOR_RELEASES.resetToDefault();
        Settings.KEEP_BACKUP.resetToDefault();
        BackupFile.forget();
        ReleaseCheck.versionForTests = null;
        ReleaseCheck.pinterestForTests = null;
        BaseSettings.PAUSED.resetToDefault();
        BaseSettings.DEBUG.resetToDefault();
        BaseSettings.DEBUG_LOG_FILTERS.resetToDefault();
        PauseForTests.resume();
        SettingsBackup.discardUndo();
        PatchFamily.inBuildForTests = null;
        PatchFamily.capabilitiesForTests = null;
        AbstractPreferenceFragment.settingImportInProgress = false;
        HookStatus.clear();
        LogBufferManager.clearLogBuffer();
    }

    // ---- What a file carries ------------------------------------------------------------------

    @Test
    public void backupsAndImportPreviewsReadStoredChoicesInsteadOfTemporaryLiveValues() throws Exception {
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) {
            Setting.privateSetValueFromString(setting, Boolean.toString(!setting.defaultValue));
            JSONObject exported = new JSONObject(SettingsBackup.create()).getJSONObject("settings");
            assertEquals(setting.key, setting.defaultValue.booleanValue(), exported.getBoolean(setting.key));
            SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(setting, !setting.defaultValue));
            assertEquals(setting.key, 1, snapshot.switchChanges());
            String transition = setting.defaultValue ? "(On to Off)" : "(Off to On)";
            assertTrue(setting.key, SettingsBackupPreference.previewMessage(snapshot).contains(transition));
            setting.resetToDefault();
        }
    }

    @Test
    public void importMatchingATemporaryLiveValuePersistsAndUndoRestoresTheStoredChoice() throws Exception {
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) {
            for (boolean explicitDefault : new boolean[]{false, true}) {
                SettingsBackup.discardUndo();
                setting.resetToDefault();
                if (explicitDefault) {
                    assertTrue(Setting.preferences.preferences.edit().putBoolean(setting.key, setting.defaultValue).commit());
                    setting.noteSavedPreferenceChange();
                }
                Setting.privateSetValueFromString(setting, Boolean.toString(!setting.defaultValue));
                SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(setting, !setting.defaultValue));
                assertEquals(setting.key, 1, SettingsBackup.apply(snapshot));
                assertEquals(setting.key, !setting.defaultValue,
                        Setting.preferences.preferences.getBoolean(setting.key, setting.defaultValue));
                assertEquals(setting.key, SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
                assertEquals(setting.key, SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
                assertEquals(setting.key, setting.defaultValue, setting.savedValue());
                assertEquals(setting.key, setting.defaultValue.booleanValue(),
                        Setting.preferences.preferences.getBoolean(setting.key, setting.defaultValue));
                assertEquals(setting.key, SettingsBackup.UndoResult.NOTHING, SettingsBackup.undo());
            }
        }
    }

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
        assertEquals("a switch in Settings has no decision: add it to SettingsBackup.ALLOWLIST, or to STAYS_OUT "
                + "here with the reason it stays out of a settings file", expected, keys(SettingsBackup.ALLOWLIST));
        assertTrue("STAYS_OUT names a switch Settings no longer has", switches.containsAll(STAYS_OUT.keySet()));
        assertEquals("the list names a switch twice", SettingsBackup.ALLOWLIST.size(),
                new HashSet<>(SettingsBackup.ALLOWLIST).size());
        // A file carries true or false per switch, an array of strings for the muted words and a
        // string for each color (the Save button's and the Notifications dot's), and nothing else.
        // A setting in Settings that's neither a switch nor in TEXTS needs a format that can carry
        // it before it can be decided on.
        List<String> notSwitches = new ArrayList<>();
        for (Setting<?> setting : declaredSettings(Settings.class)) {
            if (!(setting instanceof BooleanSetting) && !SettingsBackup.TEXTS.contains(setting)) notSwitches.add(setting.key);
        }
        assertEquals("a setting in Settings isn't a switch or a list, and a settings file has no format for it",
                Collections.emptyList(), notSwitches);
        assertEquals(Arrays.asList(AiPins.LABEL, SeenPins.FOR, SeenPins.KEEP, LandingTab.TAB, PostedDate.SIZE_SHOWS,
                PinPageArrows.PREVIOUS_SPOT, PinPageArrows.NEXT_SPOT, LoadAhead.PINS_AHEAD, SaveSound.VOLUME, SaveSound.STREAM,
                BoardTabs.POSITION, BoardTabCovers.DIMMING, PinMenuRows.PICKED, BoardSheet.SIZE,
                LongPressMenuSetting.PICKED), SettingsBackup.CHOICES);
        List<StringSetting> texts = new ArrayList<>(Arrays.asList(Settings.MUTED_WORDS,
                SaveButtonColorSetting.SAVE_BUTTON_COLOR, SaveButtonColorSetting.NAV_BADGE_COLOR));
        texts.addAll(SettingsBackup.CHOICES);
        assertEquals(texts, SettingsBackup.TEXTS);
        assertEquals(Arrays.asList(Settings.HIDE_ADS, Settings.HIDE_AI_PINS, Settings.HIDE_AI_SELF_DESCRIBED, Settings.AI_LABEL_FIRST, Settings.BLUR_AI_PINS,
                        Settings.HIDE_SHOPPING, Settings.HIDE_PAID_LINKS, Settings.HIDE_VIDEO_PINS, Settings.HIDE_SAVED_PINS, Settings.HIDE_SAVED_PINS_ELSEWHERE, Settings.HIDE_SEEN_PINS, Settings.HIDE_SEEN_PINS_SEARCH, Settings.HIDE_HOME_SUGGESTIONS, Settings.HIDE_REFINE_SEARCH, Settings.HIDE_BLOCKED_PEOPLE, Settings.BOARDS_OPEN_ON_SAVES, Settings.BLUR_MUTED_PINS, Settings.BLUR_BLOCKED_PINS, Settings.KEEP_HOME_FEED, Settings.BACK_LEAVES_HOME, Settings.HIDE_REFRESH_PILL, Settings.DISABLE_ANALYTICS, Settings.STRIP_LINK_TRACKING, Settings.PLAIN_PIN_LINKS,
                        Settings.HIDE_ADVERTISING_ID, Settings.HIDE_RECENTS_PREVIEW, Settings.LIKE_COMMENT_HISTORY, Settings.DOWNLOAD_PINS, Settings.SAVE_IN_PINTEREST_FOLDER,
                        Settings.DOWNLOAD_UNMETERED_ONLY, Settings.DOWNLOAD_NO_ROAMING, Settings.COPY_IMAGE, Settings.SHARE_IMAGE, Settings.SAVE_DOWNLOADED_PINS, Settings.DOWNLOAD_SAVED_PINS, Settings.DOWNLOAD_BOARD, Settings.BOARD_FOLDERS, Settings.SHUFFLE_BOARDS, Settings.LONG_PRESS_DOWNLOAD, Settings.LONG_PRESS_VIEW, Settings.VIEWER_ARROWS, Settings.LONG_PRESS_COPY, Settings.LONG_PRESS_DELETE, Settings.LONG_PRESS_STAYS,
                        Settings.LONG_PRESS_HIDE_SAVE, Settings.LONG_PRESS_HIDE_SEND, Settings.LONG_PRESS_HIDE_SEARCH,
                        Settings.LONG_PRESS_HIDE_SEND_APP, Settings.LONG_PRESS_HIDE_SEE_MORE,
                        Settings.EXTERNAL_BROWSER, Settings.SYSTEM_SHARE,
                        Settings.HIDE_SCREENSHOT_SHARE, Settings.HIDE_ASSISTANT, Settings.HIDE_AI_TIPS, Settings.HIDE_SEARCH_HISTORY,
                        Settings.BLANK_SEARCH_PAGE, Settings.HIDE_SEARCH_SUGGESTIONS,
                        Settings.HIDE_NAV_CREATE, Settings.HIDE_NAV_NOTIFICATIONS, Settings.HIDE_NAV_SEARCH, Settings.HIDE_HEADER_BUTTONS,
                        Settings.HIDE_CREATOR_HUB, Settings.HIDE_HOME_TABS, Settings.SEARCH_BAR_TOP, Settings.SEARCH_TAB_KEYBOARD, Settings.HIDE_NAV_BADGE,
                        Settings.MESSAGES_TAB, Settings.HIDE_BAR_NAMES,
                        Settings.BLACK_BOTTOM_BAR, Settings.BLACK_GESTURE_STRIP, Settings.BLACK_COMMENTS,
                        Settings.BLACK_PIN_MENU, Settings.BLACK_SAVE_SHEET, Settings.BLACK_SHEETS, Settings.BLACK_BOARDS, Settings.BLACK_TOASTS, Settings.BLACK_BUTTONS, Settings.TRANSPARENT_GESTURE_BAR,
                        Settings.TRANSPARENT_STATUS_BAR,
                        Settings.HIDE_CLOSEUP_BACK, Settings.HIDE_CLOSEUP_LENS, Settings.HIDE_CLOSEUP_SEARCH_LABEL,
                        Settings.HIDE_CLOSEUP_LIKE, Settings.HIDE_CLOSEUP_COMMENTS, Settings.HIDE_CLOSEUP_SHARE,
                        Settings.HIDE_CLOSEUP_MORE, Settings.HIDE_CLOSEUP_REMIX, Settings.HIDE_CLOSEUP_SHUFFLES,
                        Settings.HIDE_CLOSEUP_REMIXED_FROM, Settings.HIDE_CLOSEUP_VISIT_SITE, Settings.SMALLER_SAVE_BUTTON,
                        Settings.SAVE_COLOR_ON_RED_BUTTONS,
                        Settings.HIDE_PIN_MENU_COLLAGE, Settings.HIDE_PIN_MENU_VISUAL_SEARCH,
                        Settings.HIDE_PIN_MENU_PIN_BOOST, Settings.HIDE_PIN_MENU_ROWS, Settings.HIDE_COMMENTS, Settings.HIDE_SUGGESTED_REPLIES, Settings.HIDE_COMMENT_PREVIEWS,
                        Settings.HIDE_TOPIC_SUGGESTIONS,
                        Settings.HIDE_INBOX_UPDATES, Settings.QUIET_EMAIL_REMINDER, Settings.HIDE_SURVEY_PROMPTS, Settings.HIDE_POPUP_BANNERS, Settings.HIDE_OFFLINE_BANNER, Settings.HIDE_TIPS, Settings.HIDE_SAVE_BUTTON_HINT, Settings.HIDE_RELATED_PINS, Settings.HIDE_CREATOR_NAME, Settings.HIDE_PIN_AUTHOR, Settings.HIDE_PIN_DESCRIPTION, Settings.HIDE_GRID_TITLES, Settings.HIDE_GRID_MENU_BUTTON, Settings.SHOW_IMAGE_SIZE, Settings.SWIPE_TO_CLOSE_PINS, Settings.PIN_PAGE_ARROWS, Settings.PLAIN_ARROWS, Settings.VOLUME_KEYS_CHANGE_PINS, Settings.LOAD_PINS_AHEAD, Settings.SWIPE_BETWEEN_PINS, Settings.PIN_PAGE_FULL_SCREEN, Settings.FULL_SIZE_PROFILE_PHOTOS, Settings.BEST_VIDEO_QUALITY, Settings.HIDE_HIGHLIGHT_RING, Settings.HIDE_VISUAL_SEARCH_THUMBNAILS, Settings.FOLD_RELATED_PINS, Settings.LET_SCREEN_SLEEP, Settings.CUSTOM_SAVE_SOUND, Settings.SILENT_SAVE_TAPS, Settings.CUSTOM_SPLASH_LOGO, Settings.HIDE_HOLIDAY_ANIMATION, Settings.CUSTOM_FONT, Settings.HIDE_BOARD_TAB_BUTTON, Settings.HIDE_BOARD_TAB_SUBTITLE, Settings.BOARD_TAB_COVERS, Settings.HIDE_SAVE_TOASTS, Settings.HIDE_DOWNLOAD_TOASTS, Settings.ORIGINAL_IMAGES,
                        Settings.SHOW_POSTED_DATE, Settings.HIDE_SUGGESTED_BOARDS, Settings.EXPAND_BOARD_LIST, Settings.SAVE_RIGHT_AWAY, Settings.BOARD_SEARCH, Settings.BOARD_ORDER_WHEN_SAVING, Settings.ALWAYS_ASK_FOR_BOARD,
                        Settings.NO_PIN_VIDEO_AUTOPLAY, Settings.START_PIN_VIDEOS_MUTED, Settings.PINCH_TO_ZOOM_ONLY,
                        Settings.DISABLE_UPDATE_NAG, Settings.FIX_PUSH_NOTIFICATIONS),
                SettingsBackup.ALLOWLIST);
    }

    @Test
    public void nothingOfHushPinterestsOwnIsOnTheList() throws Exception {
        List<Setting<?>> own = declaredSettings(BaseSettings.class);
        assertTrue("the scan of BaseSettings found nothing", own.size() >= neverInAFile().size());
        for (Setting<?> setting : own) {
            assertFalse(setting.key + " is HushPinterest's own and is on the list", SettingsBackup.ALLOWLIST.contains(setting));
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
        Settings.MUTED_WORDS.save("cake, Wedding dress");
        SaveButtonColorSetting.SAVE_BUTTON_COLOR.save("#36f");
        Settings.CHECK_FOR_RELEASES.save(true);
        BaseSettings.PAUSED.save(true);
        BaseSettings.DEBUG.save(true);
        // A word no key holds: "feed" is in hushpinterest_keep_home_feed.
        BaseSettings.DEBUG_LOG_FILTERS.save("lighthouse");
        PauseForTests.pause(HushPinterestPause.Reason.CRASH_LOOP);
        String cookie = "sessionid=100012345678901%3Asecret-session; ds_user_id=100012345678901";
        LogBufferManager.appendToLogBuffer("sentinel line " + cookie);
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        Context app = RuntimeEnvironment.getApplication();

        String text = SettingsBackup.create();
        JSONObject root = new JSONObject(text);
        assertEquals(new TreeSet<>(Arrays.asList("format", "schema", "settings")), names(root));
        assertEquals("hushpinterest-settings", root.get("format"));
        assertEquals(1, root.get("schema"));
        JSONObject switches = root.getJSONObject("settings");
        assertEquals(fileKeys(), names(switches));
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) {
            // Saved, not what a paused Pinterest is answered: paused, every switch answers false.
            assertFalse(setting.get());
            assertEquals(setting.key, setting.savedValue(), switches.get(setting.key));
        }
        assertEquals(false, switches.get(Settings.HIDE_ADS.key));
        assertEquals(true, switches.get(Settings.STRIP_LINK_TRACKING.key));
        // The list too: paused it reads as empty, and the file still holds what was saved.
        assertEquals("", Settings.MUTED_WORDS.get());
        assertEquals("[\"cake\",\"Wedding dress\"]", switches.get(Settings.MUTED_WORDS.key).toString());
        assertEquals("#3366FF", switches.get(SaveButtonColorSetting.SAVE_BUTTON_COLOR.key));
        for (Setting<?> setting : Setting.allLoadedSettings()) {
            if (SettingsBackup.ALLOWLIST.contains(setting) || SettingsBackup.TEXTS.contains(setting)) continue;
            // Quoted, as a name: hushpinterest_save_sound is the start of the carried volume's key.
            assertFalse(setting.key + " is in the file", text.contains("\"" + setting.key + "\""));
        }
        for (String leak : new String[]{"sentinel", "sessionid", "ds_user_id", "100012345678901", "secret-session",
                app.getPackageName(), FamilyNames.HIDE_ADS, "lighthouse"}) {
            assertFalse("the file carries " + leak + ":\n" + text, text.contains(leak));
        }
    }

    /**
     * The language picked for HushPinterest's own text belongs to the phone, and a file carries
     * switches: one written with English picked says nothing about it, still at schema 1. A file
     * from before the choice existed imports the way it always did and leaves the choice alone, and
     * so does one that names it.
     */
    @Test
    public void theLanguageChoiceStaysOutOfFilesAndOldFilesImportUnchanged() throws Exception {
        assertTrue(BaseSettings.HUSH_LANGUAGE.save(AppLanguage.EN));
        try {
            String written = SettingsBackup.create();
            assertFalse(written, written.contains(BaseSettings.HUSH_LANGUAGE.key));
            assertFalse(written, written.toLowerCase(java.util.Locale.ROOT).contains("language"));
            assertEquals(1, new JSONObject(written).get("schema"));
            assertEquals(fileKeys(), names(new JSONObject(written).getJSONObject("settings")));

            SettingsBackup.Snapshot old = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false,
                    Settings.STRIP_LINK_TRACKING, false));
            assertEquals(0, old.unknown);
            assertEquals(2, old.changes().size());
            assertEquals(2, SettingsBackup.apply(old));
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertFalse(Settings.STRIP_LINK_TRACKING.savedValue());
            assertEquals(AppLanguage.EN, BaseSettings.HUSH_LANGUAGE.persistedValue());
            assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
            assertTrue(Settings.HIDE_ADS.savedValue());
            assertEquals(AppLanguage.EN, BaseSettings.HUSH_LANGUAGE.persistedValue());

            JSONObject naming = new JSONObject(fileWith(Settings.HIDE_ADS, false));
            naming.getJSONObject("settings").put(BaseSettings.HUSH_LANGUAGE.key, "DEFAULT");
            SettingsBackup.Snapshot named = SettingsBackup.parse(naming.toString());
            assertEquals(1, named.unknown);
            assertEquals(1, SettingsBackup.apply(named));
            assertEquals("a file changed HushPinterest's language", AppLanguage.EN, BaseSettings.HUSH_LANGUAGE.persistedValue());
        } finally {
            BaseSettings.HUSH_LANGUAGE.resetToDefault();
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
        Settings.STRIP_LINK_TRACKING.save(false);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file);
        assertEquals(2, snapshot.changes().size());

        Counts counts = new Counts();
        withStore(counting(Setting.preferences.preferences, counts, () -> false, false), () -> {
            assertEquals(2, SettingsBackup.apply(snapshot));
            return null;
        });
        assertEquals("editors opened", 1, counts.edits.get());
        assertEquals("commits", 1, counts.commits.get());
        assertEquals("asynchronous applies", 0, counts.applies.get());
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertTrue(Settings.STRIP_LINK_TRACKING.savedValue());

        // A file that changes nothing writes nothing.
        Counts none = new Counts();
        withStore(counting(Setting.preferences.preferences, none, () -> false, false), () -> {
            assertEquals(0, SettingsBackup.apply(SettingsBackup.parse(file)));
            return null;
        });
        assertEquals(0, none.edits.get());
    }

    @Test
    public void aFailedCommitIsPutBackAndSaysSo() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false, Settings.STRIP_LINK_TRACKING, false);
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
        assertTrue(Settings.STRIP_LINK_TRACKING.savedValue());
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
     * An editor that won't open, a value it refuses, a commit that answers false or throws, before
     * or after landing: each leaves both switches on the value the store still holds, which is what
     * a restart loads, and only then does the failure say nothing changed.
     */
    @Test
    public void everyFailedWriteLeavesTheLiveSwitchesOnWhatTheStoreKeeps() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false, Settings.STRIP_LINK_TRACKING, false);
        Map<String, ?> before = store();
        for (FailingStore.Fault fault : new FailingStore.Fault[]{FailingStore.Fault.EDIT_THROWS,
                FailingStore.Fault.STAGE_THROWS, FailingStore.Fault.COMMIT_FALSE, FailingStore.Fault.COMMIT_THROWS,
                FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING}) {
            SettingsBackup.ApplyFailed failure = failedApply(file, fault);
            assertTrue(fault + " said the switches may have changed", failure.rolledBack);
            assertEquals(fault + " left the store changed", before, store());
            assertTrue(fault + " left a live switch changed", Settings.HIDE_ADS.savedValue());
            assertTrue(fault + " left a live switch changed", Settings.STRIP_LINK_TRACKING.savedValue());
        }
    }

    /**
     * A rollback that doesn't land either says so, and the switches then hold what the store kept,
     * so the screen and the next start agree.
     */
    @Test
    public void aRollbackThatFailsSaysSoAndTheSwitchesHoldWhatTheStoreKept() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false, Settings.STRIP_LINK_TRACKING, false);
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
            assertFalse(name + " runs a switch the store doesn't hold", Settings.STRIP_LINK_TRACKING.savedValue());
            Settings.HIDE_ADS.resetToDefault();
            Settings.STRIP_LINK_TRACKING.resetToDefault();
        }
    }

    /** What a failed import says is what the screen shows and the store holds. */
    @Test
    public void aFailedImportSaysWhatTheStoreKeptAndTheScreenShowsIt() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
            assertEquals("Couldn't import or put back your old switches. Check them here.", ShadowToast.getTextOfLatestToast());
            assertEquals(false, store().get(Settings.HIDE_ADS.key));
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertFalse("the screen shows a switch the store doesn't hold", row.isChecked());
        }
    }

    // ---- Undo -------------------------------------------------------------------------------

    @Test
    public void undoRestoresEveryEarlierSwitchInOneCommitAndNeverExportsUndo() throws Exception {
        Map<BooleanSetting, Boolean> before = new LinkedHashMap<>();
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) before.put(setting, setting.savedValue());
        JSONObject file = new JSONObject(SettingsBackup.create());
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) {
            file.getJSONObject("settings").put(setting.key, !setting.savedValue());
        }
        Counts counts = new Counts();
        withStore(counting(Setting.preferences.preferences, counts, () -> false, false), () -> {
            assertEquals(before.size(), SettingsBackup.apply(SettingsBackup.parse(file.toString())));
            assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
            assertEquals(new TreeSet<>(Arrays.asList("format", "schema", "settings")),
                    names(new JSONObject(SettingsBackup.create())));
            assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
            assertEquals(SettingsBackup.UndoState.NONE, SettingsBackup.undoState());
            assertEquals(SettingsBackup.UndoResult.NOTHING, SettingsBackup.undo());
            return null;
        });
        assertEquals("import and Undo each commit once", 2, counts.commits.get());
        assertEquals(0, counts.applies.get());
        for (Map.Entry<BooleanSetting, Boolean> entry : before.entrySet()) {
            assertEquals(entry.getKey().key, entry.getValue(), entry.getKey().savedValue());
        }
    }

    @Test
    public void undoRowRestoresImmediatelyWithoutOpeningAnotherDialogOrPicker() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Preference undo = page.findPreference(UNDO_ROW);
            assertNotNull("the settings page needs the Undo row", undo);
            assertFalse(undo.isEnabled());
            deliver(activity, tap(activity, page, IMPORT_ROW), fileWith(Settings.HIDE_ADS, false));
            shownPreview().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertTrue(undo.isEnabled());
            ShadowAlertDialog.reset();
            click(undo);
            settle();
            assertNull("Undo opened another confirmation", ShadowAlertDialog.getLatestAlertDialog());
            assertNull("Undo opened a picker", shadowOf(activity).getNextStartedActivityForResult());
            assertEquals("Import undone. Your earlier settings are back.", ShadowToast.getTextOfLatestToast());
            assertTrue(Settings.HIDE_ADS.savedValue());
            assertTrue(((SwitchPreference) page.findPreference(Settings.HIDE_ADS.key)).isChecked());
            assertFalse(undo.isEnabled());
            assertFalse(AbstractPreferenceFragment.settingImportInProgress);
        }
    }

    @Test
    public void aLaterSavedEditExpiresUndoWithoutOverwritingTheEdit() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
            settle();
            Preference undo = page.findPreference(UNDO_ROW);
            assertNotNull(undo);
            assertTrue(undo.isEnabled());
            Settings.STRIP_LINK_TRACKING.save(false);
            settle();
            assertFalse(undo.isEnabled());
            assertEquals("Undo ended because a saved setting changed.", undo.getSummary().toString());
            assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertFalse("Undo overwrote the later edit", Settings.STRIP_LINK_TRACKING.savedValue());
        }
    }

    @Test
    public void savedEditsReturnedToTheImportedValueBeforeCallbacksStillExpireUndo() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
            settle();
            Preference undo = page.findPreference(UNDO_ROW);
            assertTrue(undo.isEnabled());
            assertTrue(Settings.HIDE_ADS.save(true));
            assertTrue(Settings.HIDE_ADS.save(false));
            settle();
            assertFalse(undo.isEnabled());
            assertEquals("Undo ended because a saved setting changed.", undo.getSummary().toString());
            assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
            assertFalse("Undo overwrote the final saved edit", Settings.HIDE_ADS.savedValue());
            assertEquals(false, store().get(Settings.HIDE_ADS.key));
        }
    }

    @Test
    public void twoFrameworkSwitchTapsBeforeUndoCallbacksStillExpireUndo() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
            settle();
            SwitchPreference ads = (SwitchPreference) page.findPreference(Settings.HIDE_ADS.key);
            Preference undo = page.findPreference(UNDO_ROW);
            assertTrue(undo.isEnabled());
            ReflectionHelpers.callInstanceMethod(ads, "performClick",
                    ReflectionHelpers.ClassParameter.from(PreferenceScreen.class, page.getPreferenceScreen()));
            assertTrue(Settings.HIDE_ADS.savedValue());
            ReflectionHelpers.callInstanceMethod(ads, "performClick",
                    ReflectionHelpers.ClassParameter.from(PreferenceScreen.class, page.getPreferenceScreen()));
            assertFalse(Settings.HIDE_ADS.savedValue());
            settle();
            assertFalse(undo.isEnabled());
            assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
            assertFalse("Undo overwrote the final tapped choice", Settings.HIDE_ADS.savedValue());
            assertEquals(false, store().get(Settings.HIDE_ADS.key));
        }
    }

    @Test
    public void savedEditsExpireUndoWithoutAnOpenSettingsPage() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        assertTrue(Settings.HIDE_ADS.save(true));
        assertTrue(Settings.HIDE_ADS.save(false));
        assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertEquals(false, store().get(Settings.HIDE_ADS.key));
    }

    @Test
    public void batchEditsReturnedToTheirImportedValuesStillExpireUndo() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        Map<Setting<?>, Object> changed = new LinkedHashMap<>();
        changed.put(Settings.HIDE_ADS, true);
        changed.put(Settings.STRIP_LINK_TRACKING, false);
        Setting.saveAll(changed);
        changed.put(Settings.HIDE_ADS, false);
        changed.put(Settings.STRIP_LINK_TRACKING, true);
        Setting.saveAll(changed);
        assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertTrue(Settings.STRIP_LINK_TRACKING.savedValue());
    }

    @Test
    public void persistingATransientSwitchStillExpiresUndoWhenItsValuesReturn() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            SettingsBackup.discardUndo();
            Settings.HIDE_ADS.resetToDefault();
            SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
            Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "false");
            assertTrue(Setting.preferences.preferences.getBoolean(Settings.STRIP_LINK_TRACKING.key, true));
            if (batch) Setting.saveAll(Collections.singletonMap(Settings.STRIP_LINK_TRACKING, false));
            else assertTrue(Settings.STRIP_LINK_TRACKING.save(false));
            assertFalse("the requested edit wasn't persisted",
                    Setting.preferences.preferences.getBoolean(Settings.STRIP_LINK_TRACKING.key, true));
            Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "true");
            assertEquals(batch ? "batch" : "single", SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
            assertFalse(Settings.HIDE_ADS.savedValue());
        }
    }

    @Test
    public void restoringALiveValueToItsAlreadyStoredValueKeepsUndo() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            SettingsBackup.discardUndo();
            Settings.HIDE_ADS.resetToDefault();
            SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
            long revision = Settings.STRIP_LINK_TRACKING.savedWriteRevision();
            Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "false");
            if (batch) Setting.saveAll(Collections.singletonMap(Settings.STRIP_LINK_TRACKING, true));
            else assertTrue(Settings.STRIP_LINK_TRACKING.save(true));
            assertTrue(Settings.STRIP_LINK_TRACKING.savedValue());
            assertEquals("a stored no-op became an edit", revision, Settings.STRIP_LINK_TRACKING.savedWriteRevision());
            assertEquals(batch ? "batch" : "single", SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        }
    }

    @Test
    public void failedWritesRestoreStoredRepresentationWithoutPersistingATransientValue() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            for (boolean explicitDefault : new boolean[]{false, true}) {
                for (FailingStore.Fault fault : new FailingStore.Fault[]{FailingStore.Fault.EDIT_THROWS,
                        FailingStore.Fault.STAGE_THROWS, FailingStore.Fault.COMMIT_FALSE,
                        FailingStore.Fault.COMMIT_THROWS, FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING,
                        FailingStore.Fault.LOST}) {
                    String mode = (batch ? "batch " : "single ") + explicitDefault + " " + fault;
                    SettingsBackup.discardUndo();
                    Settings.HIDE_ADS.resetToDefault();
                    if (explicitDefault) {
                        Setting.preferences.preferences.edit().putBoolean(Settings.STRIP_LINK_TRACKING.key, true).commit();
                    }
                    try (FailingStore ignored = FailingStore.install(FailingStore.Fault.NONE, fault,
                            FailingStore.Fault.NONE)) {
                        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
                        Map<String, ?> original = store();
                        long revision = Settings.STRIP_LINK_TRACKING.savedWriteRevision();
                        Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "false");
                        if (batch) {
                            try {
                                Setting.saveAll(Collections.singletonMap(Settings.STRIP_LINK_TRACKING, true));
                                fail(mode + " was reported as saved");
                            } catch (Setting.BatchFailed failed) {
                                assertTrue(mode, failed.restored);
                            }
                        } else {
                            assertFalse(mode + " was reported as saved", Settings.STRIP_LINK_TRACKING.save(true));
                        }
                        assertEquals(mode, original, store());
                        assertFalse(mode + " changed the previous live value", Settings.STRIP_LINK_TRACKING.savedValue());
                        assertEquals(mode, revision, Settings.STRIP_LINK_TRACKING.savedWriteRevision());
                        Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "true");
                        assertEquals(mode, SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
                    }
                }
            }
        }
    }

    @Test
    public void queuedFailedWriteCallbacksPreserveAnExplicitDefaultAndUndo() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            SettingsBackup.discardUndo();
            Settings.HIDE_ADS.resetToDefault();
            Settings.STRIP_LINK_TRACKING.resetToDefault();
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
                settle();
                preserveAnExplicitAiDefault();
                try (FailingStore ignored = FailingStore.install(FailingStore.Fault.NONE,
                        FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING, FailingStore.Fault.NONE)) {
                    SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
                    settle();
                    Map<String, ?> original = store();
                    assertEquals("the explicit-default fixture was normalized", true, original.get(Settings.STRIP_LINK_TRACKING.key));
                    long revision = Settings.STRIP_LINK_TRACKING.savedWriteRevision();
                    Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "false");
                    java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newSingleThreadExecutor();
                    try {
                        java.util.concurrent.Future<Boolean> saved = pool.submit(() -> {
                            if (!batch) return Settings.STRIP_LINK_TRACKING.save(true);
                            try {
                                Setting.saveAll(Collections.singletonMap(Settings.STRIP_LINK_TRACKING, true));
                                return true;
                            } catch (Setting.BatchFailed failed) {
                                assertTrue(failed.restored);
                                return false;
                            }
                        });
                        assertFalse(saved.get(5, TimeUnit.SECONDS));
                        assertFalse("the failure changed the temporary live value", Settings.STRIP_LINK_TRACKING.savedValue());
                        assertEquals(original, store());
                        // Restore the temporary value without normalizing the explicitly stored default.
                        ReflectionHelpers.setField(Settings.STRIP_LINK_TRACKING, "value", true);
                        settle();
                        assertEquals("a queued callback rewrote the recovered store", original, store());
                        assertEquals("a rollback callback became an edit", revision,
                                Settings.STRIP_LINK_TRACKING.savedWriteRevision());
                        assertTrue(page.findPreference(UNDO_ROW).isEnabled());
                        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
                    } finally {
                        pool.shutdownNow();
                    }
                }
            }
        }
    }

    @Test
    public void queuedFailedWriteCallbacksDoNotCountATemporaryLiveMismatchAsASavedEdit() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            Settings.STRIP_LINK_TRACKING.resetToDefault();
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                SettingsL10nTest.show(controller.get());
                settle();
                preserveAnExplicitAiDefault();
                Map<String, ?> original = store();
                long revision = Settings.STRIP_LINK_TRACKING.savedWriteRevision();
                Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "false");
                try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING,
                        FailingStore.Fault.NONE)) {
                    java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newSingleThreadExecutor();
                    try {
                        java.util.concurrent.Future<Boolean> saved = pool.submit(() -> {
                            if (!batch) return Settings.STRIP_LINK_TRACKING.save(true);
                            try {
                                Setting.saveAll(Collections.singletonMap(Settings.STRIP_LINK_TRACKING, true));
                                return true;
                            } catch (Setting.BatchFailed failed) {
                                assertTrue(failed.restored);
                                return false;
                            }
                        });
                        assertFalse(saved.get(5, TimeUnit.SECONDS));
                        settle();
                        assertFalse("a queued callback changed the temporary live value", Settings.STRIP_LINK_TRACKING.savedValue());
                        assertEquals("a queued callback rewrote the recovered store", original, store());
                        assertEquals("a rollback notification became a successful edit", revision,
                                Settings.STRIP_LINK_TRACKING.savedWriteRevision());
                    } finally {
                        pool.shutdownNow();
                    }
                }
            } finally {
                Settings.STRIP_LINK_TRACKING.resetToDefault();
            }
        }
    }

    private static void preserveAnExplicitAiDefault() throws Exception {
        boolean wasImporting = AbstractPreferenceFragment.settingImportInProgress;
        AbstractPreferenceFragment.settingImportInProgress = true;
        try {
            assertTrue(Setting.preferences.preferences.edit().putBoolean(Settings.STRIP_LINK_TRACKING.key, true).commit());
            assertTrue(Settings.STRIP_LINK_TRACKING.save(true));
        } finally {
            AbstractPreferenceFragment.settingImportInProgress = wasImporting;
        }
        settle();
        assertEquals("the explicit-default fixture was normalized", true, store().get(Settings.STRIP_LINK_TRACKING.key));
    }

    @Test
    public void noopsExcludedEditsAndRestoredTransientChoicesKeepUndo() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        assertTrue(Settings.HIDE_ADS.save(false));
        Setting.saveAll(Collections.singletonMap(Settings.STRIP_LINK_TRACKING, true));
        assertTrue(Settings.CHECK_FOR_RELEASES.save(true));
        assertTrue(Settings.CHECK_FOR_RELEASES.save(false));
        BooleanSetting.privateSetValue(Settings.STRIP_LINK_TRACKING, false);
        BooleanSetting.privateSetValue(Settings.STRIP_LINK_TRACKING, true);
        Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "false");
        Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "true");
        assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    @Test
    public void failedSavedEditsKeepUndoAfterTheirRollbackCallbacks() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            for (FailingStore.Fault fault : new FailingStore.Fault[]{FailingStore.Fault.EDIT_THROWS,
                    FailingStore.Fault.STAGE_THROWS, FailingStore.Fault.COMMIT_FALSE,
                    FailingStore.Fault.COMMIT_THROWS, FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING,
                    FailingStore.Fault.LOST}) {
                String mode = (batch ? "batch " : "single ") + fault;
                SettingsBackup.discardUndo();
                Settings.HIDE_ADS.resetToDefault();
                try (FailingStore ignored = FailingStore.install(FailingStore.Fault.NONE, fault,
                        FailingStore.Fault.NONE);
                     ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                    HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
                    SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
                    settle();
                    Map<String, ?> imported = store();
                    if (batch) {
                        Map<Setting<?>, Object> changed = new LinkedHashMap<>();
                        changed.put(Settings.HIDE_ADS, true);
                        changed.put(Settings.STRIP_LINK_TRACKING, false);
                        try {
                            Setting.saveAll(changed);
                            fail(mode + " was reported as saved");
                        } catch (Setting.BatchFailed failed) {
                            assertTrue(mode, failed.restored);
                        }
                    } else {
                        assertFalse(mode + " was reported as saved", Settings.HIDE_ADS.save(true));
                    }
                    settle();
                    assertFalse(mode + " changed the imported choice", Settings.HIDE_ADS.savedValue());
                    assertTrue(mode + " changed another switch", Settings.STRIP_LINK_TRACKING.savedValue());
                    assertEquals(mode, imported, store());
                    assertEquals(mode, SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
                    assertTrue(mode + " expired Undo", page.findPreference(UNDO_ROW).isEnabled());
                    assertEquals(mode, SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
                    assertTrue(Settings.HIDE_ADS.savedValue());
                }
            }
        }
    }

    @Test
    public void undoRefusesAStoreOrLiveSwitchThatDiffersFromTheImportedSnapshot() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        SharedPreferences store = Setting.preferences.preferences;
        try {
            store.edit().putBoolean(Settings.STRIP_LINK_TRACKING.key, false).commit();
            assertTrue("the live value should still be unchanged", Settings.STRIP_LINK_TRACKING.savedValue());
            assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
            assertFalse(Settings.HIDE_ADS.savedValue());
        } finally {
            store.edit().remove(Settings.STRIP_LINK_TRACKING.key).commit();
        }
        Settings.HIDE_ADS.save(true);
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        Setting.privateSetValueFromString(Settings.STRIP_LINK_TRACKING, "false");
        assertFalse("the store should still be unchanged", store.contains(Settings.STRIP_LINK_TRACKING.key));
        assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
        assertFalse("Undo overwrote the later live choice", Settings.STRIP_LINK_TRACKING.savedValue());
    }

    @Test
    public void pauseAndExcludedStateDoNotEnterTheImportOrUndoSnapshot() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        JSONObject file = new JSONObject(fileWith(Settings.HIDE_ADS, false));
        file.getJSONObject("settings").put(BaseSettings.PAUSED.key, false)
                .put(BaseSettings.DEBUG.key, false).put(Settings.CHECK_FOR_RELEASES.key, false)
                .put("account_token", "foreign-token").put("signing_key", "foreign-key")
                .put("release_cache", "foreign-cache").put("log_buffer", "foreign-log");
        SettingsBackup.apply(SettingsBackup.parse(file.toString()));
        BaseSettings.DEBUG.save(true);
        Settings.CHECK_FOR_RELEASES.save(true);
        Setting.preferences.preferences.edit().putString("account_token", "kept-token")
                .putString("signing_key", "kept-key").putString("release_cache", "kept-cache")
                .putString("log_buffer", "kept-log").commit();
        try {
            assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
            assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
            assertTrue(Settings.HIDE_ADS.savedValue());
            assertFalse("Undo resumed a paused hook", Settings.HIDE_ADS.get());
            assertTrue(BaseSettings.PAUSED.savedValue());
            assertTrue(BaseSettings.DEBUG.savedValue());
            assertTrue(Settings.CHECK_FOR_RELEASES.savedValue());
            assertEquals("kept-token", store().get("account_token"));
            assertEquals("kept-key", store().get("signing_key"));
            assertEquals("kept-cache", store().get("release_cache"));
            assertEquals("kept-log", store().get("log_buffer"));
            JSONObject exported = new JSONObject(SettingsBackup.create()).getJSONObject("settings");
            assertEquals(fileKeys(), names(exported));
            assertEquals(true, exported.get(Settings.HIDE_ADS.key));
        } finally {
            Setting.preferences.preferences.edit().remove("account_token").remove("signing_key")
                    .remove("release_cache").remove("log_buffer").commit();
        }
    }

    @Test
    public void changingThePreferenceStoreDropsUndoWithoutRestoringAStoredSnapshot() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        SharedPreferences nextProcess = RuntimeEnvironment.getApplication()
                .getSharedPreferences("settings-backup-next-process", Context.MODE_PRIVATE);
        nextProcess.edit().clear().putBoolean(Settings.HIDE_ADS.key, false).commit();
        withStore(nextProcess, () -> {
            assertEquals(SettingsBackup.UndoState.NONE, SettingsBackup.undoState());
            assertEquals(SettingsBackup.UndoResult.NOTHING, SettingsBackup.undo());
            assertEquals(false, store().get(Settings.HIDE_ADS.key));
            return null;
        });
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertEquals(SettingsBackup.UndoState.NONE, SettingsBackup.undoState());
    }

    @Test
    public void aSecondImportKeepsOnlyItsOwnPriorSnapshotAndANoopDoesNotReplaceIt() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.STRIP_LINK_TRACKING, false)));
        assertEquals(0, SettingsBackup.apply(SettingsBackup.parse(SettingsBackup.create())));
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertFalse("Undo restored more than the last import", Settings.HIDE_ADS.savedValue());
        assertTrue(Settings.STRIP_LINK_TRACKING.savedValue());
        assertEquals(SettingsBackup.UndoResult.NOTHING, SettingsBackup.undo());
    }

    @Test
    public void unavailableFamiliesAndCapabilitiesAreNamedButKeepTheirSavedChoices() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.DOWNLOAD_PINS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FEED_ADS);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false,
                Settings.DOWNLOAD_PINS, true, Settings.EXTERNAL_BROWSER, true));
        String unavailable = "Your choice is saved, but this build doesn't include the patch for it.";
        assertEquals("3 switches will change.\n\nHide ads (On to Off)\n\nDownload pins (Off to On)\n"
                + unavailable + "\n\nOpen links in your browser (Off to On)\n" + unavailable,
                SettingsBackupPreference.previewMessage(snapshot));
        assertEquals(3, SettingsBackup.apply(snapshot));
        assertTrue(Settings.DOWNLOAD_PINS.savedValue());
        assertTrue(Settings.EXTERNAL_BROWSER.savedValue());
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertFalse(Settings.DOWNLOAD_PINS.savedValue());
        assertFalse(Settings.EXTERNAL_BROWSER.savedValue());
    }

    /**
     * Custom font and Custom splash logo have no hook told apart, and the import preview said their
     * patches weren't in builds that carry them. The holiday switch (#75) is there with its own hook.
     */
    @Test
    public void wholePatchesInTheBuildAreNotNamedAsMissing() throws Exception {
        String unavailable = "Your choice is saved, but this build doesn't include the patch for it.";
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.CUSTOM_SPLASH_LOGO, true,
                Settings.HIDE_HOLIDAY_ANIMATION, true, Settings.CUSTOM_FONT, true));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.CUSTOM_SPLASH_LOGO, PatchFamily.CUSTOM_FONT);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HOLIDAY_LAUNCH);
        String complete = SettingsBackupPreference.previewMessage(snapshot);
        assertTrue(complete, complete.contains("Hide holiday animation (Off to On)"));
        assertFalse(complete, complete.contains(unavailable));

        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        String withoutTheCheck = SettingsBackupPreference.previewMessage(snapshot);
        assertTrue(withoutTheCheck, withoutTheCheck.contains("Hide holiday animation (Off to On)\n" + unavailable));
        assertEquals(withoutTheCheck, withoutTheCheck.indexOf(unavailable), withoutTheCheck.lastIndexOf(unavailable));
    }

    @Test
    public void namedReviewUsesEachCatalogForNamesValuesAndUnavailableChoices() throws Exception {
        PatchFamily.inBuildForTests = Collections.emptySet();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false,
                Settings.DOWNLOAD_PINS, true));
        for (String language : new String[]{"de", "es", "in-rID", "pt-rBR", "ru", "tr", "uk", "pl", "ar"}) {
            RuntimeEnvironment.setQualifiers("+" + language);
            String message = SettingsBackupPreference.previewMessage(snapshot);
            String off = L10n.t("Off");
            String on = L10n.t("On");
            assertFalse(language + " has an English name", message.contains("Hide ads ("));
            assertTrue(language, message.contains(L10n.f("%1$s (%2$s to %3$s)", L10n.t("Hide ads"), on, off)));
            assertTrue(language, message.contains(L10n.f("%1$s (%2$s to %3$s)", L10n.t("Download pins"), off, on)));
            assertTrue(language, message.contains(L10n.t("Your choice is saved, but this build doesn't include the "
                + "patch for it.")));
        }
    }

    @Test
    public void aFailedUndoRollsBackAndKeepsItsImportedSnapshotForRetry() throws Exception {
        try (FailingStore faults = FailingStore.install(FailingStore.Fault.NONE,
                FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING, FailingStore.Fault.NONE);
             ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            AbstractPreferenceFragment.settingImportInProgress = true;
            SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
            settle();
            Map<String, ?> imported = store();
            try {
                SettingsBackup.undo();
                fail("Undo accepted a failed commit");
            } catch (SettingsBackup.ApplyFailed failed) {
                assertTrue(failed.rolledBack);
            }
            settle();
            assertEquals(imported, store());
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
            assertTrue("the rollback callback expired Undo", page.findPreference(UNDO_ROW).isEnabled());
            assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
            assertTrue(Settings.HIDE_ADS.savedValue());
            assertEquals("import, failed Undo, rollback, retried Undo", 4, faults.editors.get());
            AbstractPreferenceFragment.settingImportInProgress = false;
        }
    }

    @Test
    public void anUndoWhoseRollbackAlsoFailsExpiresAndReportsTheSurvivingValues() throws Exception {
        try (FailingStore ignored = FailingStore.install(FailingStore.Fault.NONE,
                FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING, FailingStore.Fault.LOST)) {
            SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
            try {
                SettingsBackup.undo();
                fail("Undo accepted a failed rollback");
            } catch (SettingsBackup.ApplyFailed failed) {
                assertFalse(failed.rolledBack);
            }
            assertTrue("the live switch differs from the surviving default", Settings.HIDE_ADS.savedValue());
            assertFalse(store().containsKey(Settings.HIDE_ADS.key));
            assertEquals(SettingsBackup.UndoState.EXPIRED, SettingsBackup.undoState());
            assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
        }
    }

    @Test
    public void aFailedNewImportKeepsThePreviousUndoOnlyIfRollbackRestoresIt() throws Exception {
        for (FailingStore.Fault rollback : new FailingStore.Fault[]{FailingStore.Fault.NONE, FailingStore.Fault.LOST}) {
            SettingsBackup.discardUndo();
            Settings.HIDE_ADS.resetToDefault();
            Settings.STRIP_LINK_TRACKING.resetToDefault();
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.NONE,
                    FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING, rollback)) {
                SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
                try {
                    SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.STRIP_LINK_TRACKING, false)));
                    fail("the second failed import succeeded");
                } catch (SettingsBackup.ApplyFailed failed) {
                    assertEquals(rollback == FailingStore.Fault.NONE, failed.rolledBack);
                }
                if (rollback == FailingStore.Fault.NONE) {
                    assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
                    assertTrue(Settings.HIDE_ADS.savedValue());
                    assertTrue(Settings.STRIP_LINK_TRACKING.savedValue());
                } else {
                    assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
                    assertFalse(Settings.HIDE_ADS.savedValue());
                    assertFalse(Settings.STRIP_LINK_TRACKING.savedValue());
                }
            }
        }
    }

    // ---- Refusals ------------------------------------------------------------------------------

    @Test
    public void aFileThatIsNotOneJsonObjectIsDamaged() throws Exception {
        String good = SettingsBackup.create();
        for (String bad : new String[]{good.substring(0, good.length() / 2), "[]", good + "{}", good + " x",
                "just some text", good.replace("\"schema\"", "schema"), good + '\0', "",
                // Numbers past what BigDecimal can hold: these used to escape every refusal.
                "{\"format\":\"hushpinterest-settings\",\"schema\":1,\"settings\":{\"later\":1e9999999999}}",
                "{\"format\":\"hushpinterest-settings\",\"schema\":1e9999999999,\"settings\":{}}"}) {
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
        String twice = "{\"format\":\"hushpinterest-settings\",\"schema\":1,\"settings\":{\"" + key + "\":false,\""
                + key + "\":true}}";
        assertEquals(SettingsBackup.Reason.DUPLICATE, reasonFor(twice));
        assertEquals(SettingsBackup.Reason.DUPLICATE, reasonFor(
                "{\"format\":\"hushpinterest-settings\",\"format\":\"hushpinterest-settings\",\"schema\":1,\"settings\":{}}"));
        assertEquals("a name repeated inside a name this build doesn't know", SettingsBackup.Reason.DUPLICATE,
                reasonFor("{\"format\":\"hushpinterest-settings\",\"schema\":1,\"settings\":{\"later\":{\"a\":1,\"a\":2}}}"));
        // The same name in two different objects is two names.
        assertEquals(0, SettingsBackup.parse(
                "{\"format\":\"hushpinterest-settings\",\"schema\":1,\"settings\":{\"" + key + "\":false}}").unknown);
    }

    @Test
    public void aValueThatIsNotTrueOrFalseIsRefused() throws Exception {
        for (Object bad : new Object[]{"false", "true", 0, 1, JSONObject.NULL, new JSONObject(), new org.json.JSONArray(),
                1.5}) {
            JSONObject file = new JSONObject(SettingsBackup.create());
            file.getJSONObject("settings").put(Settings.STRIP_LINK_TRACKING.key, bad);
            assertEquals(String.valueOf(bad), SettingsBackup.Reason.VALUE, reasonFor(file.toString()));
        }
    }

    @Test
    public void aFileFromANewerVersionIsRefused() throws Exception {
        JSONObject newer = new JSONObject(SettingsBackup.create()).put("schema", SettingsBackup.SCHEMA + 1);
        assertEquals(SettingsBackup.Reason.SCHEMA, reasonFor(newer.toString()));
        assertEquals(SettingsBackup.Reason.SCHEMA, reasonFor(new JSONObject(SettingsBackup.create()).put("schema", 99).toString()));
        // Anything else where the version goes was never written by HushPinterest.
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
    public void aFileThatIsNotHushPinterestsIsRefused() throws Exception {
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
                .put(Settings.STRIP_LINK_TRACKING.key, false)
                .put(BaseSettings.PAUSED.key, true)
                .put(BaseSettings.DEBUG.key, true)
                .put("hushpinterest_kept_by_a_later_version", "whatever that version keeps here");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file.toString());
        assertEquals(4, snapshot.unknown);
        assertEquals(1, snapshot.changes().size());
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertFalse(Settings.STRIP_LINK_TRACKING.savedValue());
        assertFalse("a file paused HushPinterest", BaseSettings.PAUSED.savedValue());
        assertFalse("a file turned on debug logging", BaseSettings.DEBUG.savedValue());
    }

    /**
     * Builds before the main page lost Quick setups kept whether it was hidden under its own name.
     * A file that names it still imports: the name is counted and left alone, and the switches
     * beside it land.
     */
    @Test
    public void aFileNamingTheRemovedQuickSetupsSwitchStillImports() throws Exception {
        JSONObject file = new JSONObject(fileWith(Settings.STRIP_LINK_TRACKING, false));
        file.getJSONObject("settings").put("hushpinterest_hide_quick_setups", true);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file.toString());
        assertEquals(1, snapshot.unknown);
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertFalse(Settings.STRIP_LINK_TRACKING.savedValue());
        assertFalse("the old name was saved", Setting.preferences.preferences.contains("hushpinterest_hide_quick_setups"));
    }

    @Test
    public void aFileThatNamesSomeSwitchesLeavesTheRestAlone() throws Exception {
        Settings.STRIP_LINK_TRACKING.save(false);
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        assertEquals(1, snapshot.values.size());
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertFalse("a switch the file didn't name was reset", Settings.STRIP_LINK_TRACKING.savedValue());
    }

    // ---- Muted words in a file ----------------------------------------------------------------

    /**
     * Muted words go out as an array of entries and come back as one change beside the switches,
     * undone with them. A file from before the list existed doesn't name it and leaves it alone.
     */
    @Test
    public void theMutedWordsListRoundTripsAndAnOlderFileLeavesItAlone() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FEED_MUTED_WORDS);
        Settings.MUTED_WORDS.save("cake\nwedding dress");
        String written = SettingsBackup.create();
        Settings.MUTED_WORDS.save("pie");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(written);
        assertEquals(0, snapshot.switchChanges());
        assertEquals(1, snapshot.changes().size());
        assertEquals("Your muted words will change.\n\nMuted words (1 word to 2 words)",
                SettingsBackupPreference.previewMessage(snapshot));
        assertEquals(0, SettingsBackup.apply(snapshot));
        assertEquals("cake\nwedding dress", Settings.MUTED_WORDS.savedValue());
        assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertEquals("pie", Settings.MUTED_WORDS.savedValue());

        SettingsBackup.Snapshot old = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false));
        assertEquals(Collections.emptyMap(), old.texts);
        assertEquals(1, SettingsBackup.apply(old));
        assertEquals("a file that doesn't name the list changed it", "pie", Settings.MUTED_WORDS.savedValue());
    }

    @Test
    public void aFilesListIsCleanedTheWayTheDialogCleansWhatsTyped() throws Exception {
        JSONArray typed = new JSONArray().put("  Cake ").put("cake").put("").put("wedding   dress, veil")
                .put(repeat('x', MutedWordsSetting.MAX_LENGTH + 1));
        for (int i = 0; i < MutedWordsSetting.MAX_ENTRIES; i++) typed.put("word" + i);
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.MUTED_WORDS, typed)));
        List<String> saved = MutedWordsSetting.entries(Settings.MUTED_WORDS.savedValue());
        assertEquals(MutedWordsSetting.MAX_ENTRIES, saved.size());
        assertEquals(Arrays.asList("Cake", "wedding dress", "veil", "word0"), saved.subList(0, 4));
        assertEquals("word46", saved.get(MutedWordsSetting.MAX_ENTRIES - 1));
    }

    @Test
    public void aListThatIsNotAnArrayOfWordsIsRefused() throws Exception {
        for (Object wrong : new Object[]{"cake", true, 3, JSONObject.NULL, new JSONObject().put("0", "cake"),
                new JSONArray().put("cake").put(5), new JSONArray().put(new JSONArray().put("cake"))}) {
            assertEquals(String.valueOf(wrong), SettingsBackup.Reason.VALUE,
                    reasonFor(fileWith(Settings.HIDE_ADS, false, Settings.MUTED_WORDS, wrong)));
        }
        assertEquals("", Settings.MUTED_WORDS.savedValue());
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    @Test
    public void aLaterListEditExpiresUndoWithoutOverwritingIt() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.MUTED_WORDS, new JSONArray().put("cake"))));
        assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
        Settings.MUTED_WORDS.save("pie");
        assertEquals(SettingsBackup.UndoState.EXPIRED, SettingsBackup.undoState());
        assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
        assertEquals("pie", Settings.MUTED_WORDS.savedValue());
    }

    @Test
    public void thePreviewNamesTheListBesideTheSwitchesAndSaysWhenItsPatchIsMissing() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FEED_ADS);
        Settings.MUTED_WORDS.save("cake");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false,
                Settings.MUTED_WORDS, new JSONArray()));
        assertEquals("1 switch will change.\n\nHide ads (On to Off)\n\nMuted words (1 word to none)\n"
                + "Your choice is saved, but this build doesn't include the patch for it.",
                SettingsBackupPreference.previewMessage(snapshot));
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertEquals("", Settings.MUTED_WORDS.savedValue());
    }

    @Test
    public void aFileThatOnlyChangesTheListOffersImport() throws Exception {
        String file = fileWith(Settings.MUTED_WORDS, new JSONArray().put("cake"));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), file);
            AlertDialog preview = shownPreview();
            assertTrue(String.valueOf(shadowOf(preview).getMessage()),
                    String.valueOf(shadowOf(preview).getMessage()).startsWith("Your muted words will change."));
            assertEquals("Import", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("cake", Settings.MUTED_WORDS.savedValue());
        }
    }

    @Test
    public void aWaitingListImportSurvivesAsABundleAndAWrongTypeRejectsIt() throws Exception {
        SettingsBackup.Snapshot read = SettingsBackup.parse(fileWith(Settings.MUTED_WORDS, new JSONArray().put("cake")));
        // Through a Parcel, the way a saved page comes back after its process died.
        SettingsBackup.Snapshot back = SettingsBackup.Snapshot.fromBundle(throughParcel(read.toBundle()));
        assertNotNull(back);
        assertEquals(Collections.singletonMap(Settings.MUTED_WORDS, "cake"), back.texts);
        // A page saved before lists were carried holds none, which names none.
        Bundle older = read.toBundle();
        older.remove("lists");
        SettingsBackup.Snapshot withoutLists = SettingsBackup.Snapshot.fromBundle(older);
        assertNotNull(withoutLists);
        assertEquals(Collections.emptyMap(), withoutLists.texts);
        Bundle wrongList = read.toBundle();
        wrongList.getBundle("lists").putStringArray(Settings.MUTED_WORDS.key, new String[]{"cake"});
        assertNull(SettingsBackup.Snapshot.fromBundle(throughParcel(wrongList)));
        Bundle wrongLists = read.toBundle();
        wrongLists.putString("lists", "cake");
        assertNull(SettingsBackup.Snapshot.fromBundle(wrongLists));
    }

    // ---- Save button color in a file ----------------------------------------------------------

    /**
     * The color goes out as its code and comes back on a clean install as one change, undone with
     * the rest. Cleared, it goes out empty, and a file from before the color was carried leaves it
     * alone.
     */
    @Test
    public void theSaveButtonColorRoundTripsAndAnOlderFileLeavesItAlone() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CLOSEUP_SAVE_BUTTON);
        SaveButtonColorSetting color = SaveButtonColorSetting.SAVE_BUTTON_COLOR;
        color.save("#3366ff");
        String written = SettingsBackup.create();
        assertEquals("#3366FF", new JSONObject(written).getJSONObject("settings").get(color.key));
        color.resetToDefault();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(written);
        assertEquals(0, snapshot.switchChanges());
        assertEquals("Your Save button color will change.\n\nSave button color (Pinterest's red to " + L10n.isolate("#3366FF") + ")",
                SettingsBackupPreference.previewMessage(snapshot));
        assertEquals(0, SettingsBackup.apply(snapshot));
        assertEquals("#3366FF", color.savedValue());
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertEquals("", color.savedValue());

        assertEquals("", new JSONObject(SettingsBackup.create()).getJSONObject("settings").get(color.key));
        color.save("#112233");
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        assertEquals("a file that doesn't name the color changed it", "#112233", color.savedValue());
        SettingsBackup.apply(SettingsBackup.parse(fileWith(color, "")));
        assertEquals("an empty color in a file is Pinterest's red", "", color.savedValue());
    }

    @Test
    public void aFilesColorIsCleanedTheWayTheDialogCleansWhatsTyped() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(SaveButtonColorSetting.SAVE_BUTTON_COLOR, " # 3a6 ")));
        assertEquals("#33AA66", SaveButtonColorSetting.SAVE_BUTTON_COLOR.savedValue());
    }

    @Test
    public void aColorTheDialogWouldTurnDownRefusesTheWholeFile() throws Exception {
        for (Object wrong : new Object[]{"#XYZ", "red", "#12345", "#3366FF80", true, 3, JSONObject.NULL,
                new JSONArray().put("#3366FF")}) {
            assertEquals(String.valueOf(wrong), SettingsBackup.Reason.VALUE,
                    reasonFor(fileWith(Settings.HIDE_ADS, false, SaveButtonColorSetting.SAVE_BUTTON_COLOR, wrong)));
        }
        assertEquals("", SaveButtonColorSetting.SAVE_BUTTON_COLOR.savedValue());
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    @Test
    public void thePreviewNamesTheWordsAndTheColorAndSaysWhenTheColorsPatchIsMissing() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FEED_MUTED_WORDS);
        Settings.MUTED_WORDS.save("cake");
        SaveButtonColorSetting.SAVE_BUTTON_COLOR.save("#112233");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.MUTED_WORDS, new JSONArray(),
                SaveButtonColorSetting.SAVE_BUTTON_COLOR, ""));
        assertEquals("Your muted words and Save button color will change.\n\nMuted words (1 word to none)\n\n"
                        + "Save button color (" + L10n.isolate("#112233") + " to Pinterest's red)\n"
                        + "Your choice is saved, but this build doesn't include the patch for it.",
                SettingsBackupPreference.previewMessage(snapshot));
    }

    /** The Notifications dot color (#48) goes out and comes back on its own key, apart from the Save button's. */
    @Test
    public void theNotificationsDotColorRoundTripsOnItsOwn() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.NAV_BADGE);
        SaveButtonColorSetting dot = SaveButtonColorSetting.NAV_BADGE_COLOR;
        dot.save("#36f");
        String written = SettingsBackup.create();
        assertEquals("#3366FF", new JSONObject(written).getJSONObject("settings").get(dot.key));
        assertEquals("", new JSONObject(written).getJSONObject("settings").get(SaveButtonColorSetting.SAVE_BUTTON_COLOR.key));
        dot.resetToDefault();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(written);
        assertEquals("Your Notifications dot color will change.\n\nNotifications dot color (Pinterest's red to " + L10n.isolate("#3366FF") + ")",
                SettingsBackupPreference.previewMessage(snapshot));
        assertEquals(0, SettingsBackup.apply(snapshot));
        assertEquals("#3366FF", dot.savedValue());
        assertEquals("", SaveButtonColorSetting.SAVE_BUTTON_COLOR.savedValue());
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertEquals("", dot.savedValue());
        assertEquals(SettingsBackup.Reason.VALUE, reasonFor(fileWith(Settings.HIDE_ADS, false, dot, "#XYZ")));
    }

    @Test
    public void thePreviewHeadingNamesBothColorsTogether() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FEED_MUTED_WORDS,
                PatchFamily.Capability.CLOSEUP_SAVE_BUTTON, PatchFamily.Capability.NAV_BADGE);
        SettingsBackup.Snapshot colors = SettingsBackup.parse(fileWith(SaveButtonColorSetting.SAVE_BUTTON_COLOR, "#112233",
                SaveButtonColorSetting.NAV_BADGE_COLOR, "#445566"));
        assertTrue(SettingsBackupPreference.previewMessage(colors).startsWith("Your colors will change.\n\n"));
        Settings.MUTED_WORDS.save("cake");
        SettingsBackup.Snapshot all = SettingsBackup.parse(fileWith(Settings.MUTED_WORDS, new JSONArray(),
                SaveButtonColorSetting.NAV_BADGE_COLOR, "#445566"));
        assertTrue(SettingsBackupPreference.previewMessage(all).startsWith("Your muted words and colors will change.\n\n"));
    }

    @Test
    public void aLaterColorEditExpiresUndoAndAWaitingColorSurvivesAsABundle() throws Exception {
        SettingsBackup.Snapshot read = SettingsBackup.parse(fileWith(SaveButtonColorSetting.SAVE_BUTTON_COLOR, "#3366FF"));
        SettingsBackup.Snapshot back = SettingsBackup.Snapshot.fromBundle(throughParcel(read.toBundle()));
        assertNotNull(back);
        assertEquals(Collections.singletonMap(SaveButtonColorSetting.SAVE_BUTTON_COLOR, "#3366FF"), back.texts);
        Bundle wrongColor = read.toBundle();
        wrongColor.getBundle("lists").putString(SaveButtonColorSetting.SAVE_BUTTON_COLOR.key, "#XYZ");
        assertNull(SettingsBackup.Snapshot.fromBundle(wrongColor));

        SettingsBackup.apply(read);
        assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
        SaveButtonColorSetting.SAVE_BUTTON_COLOR.save("#000000");
        assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
        assertEquals("#000000", SaveButtonColorSetting.SAVE_BUTTON_COLOR.savedValue());
    }

    // ---- List choices in a file ---------------------------------------------------------------

    /** A pick other than the default for every choice, each the way its row saves it. */
    private static Map<StringSetting, String> pickedChoices() {
        Map<StringSetting, String> picked = new LinkedHashMap<>();
        picked.put(AiPins.LABEL, AiPins.LABELS[2]);
        picked.put(SeenPins.FOR, SeenPins.DURATIONS[1]);
        picked.put(SeenPins.KEEP, "2500");
        picked.put(LandingTab.TAB, LandingTab.TABS[2]);
        picked.put(PostedDate.SIZE_SHOWS, PostedDate.SHOWS[2]);
        picked.put(PinPageArrows.PREVIOUS_SPOT, PinPageArrows.spot(0.25f, 0.75f));
        picked.put(PinPageArrows.NEXT_SPOT, PinPageArrows.spot(0.9f, 0.1f));
        picked.put(LoadAhead.PINS_AHEAD, "5");
        picked.put(SaveSound.VOLUME, "50");
        picked.put(SaveSound.STREAM, SaveSound.NOTIFICATION);
        picked.put(BoardTabs.POSITION, BoardTabs.POSITIONS[3]);
        picked.put(BoardTabCovers.DIMMING, BoardTabCovers.LIGHT);
        picked.put(PinMenuRows.PICKED, "reason,share,download_pin");
        picked.put(BoardSheet.SIZE, BoardSheet.SIZES[1]);
        picked.put(LongPressMenuSetting.PICKED, LongPressMenuSetting.ROUND);
        return picked;
    }

    /**
     * Every choice goes out under its own name and comes back on a fresh install in the same commit
     * as the switches, then Undo puts each one back. The file read back is the file written.
     */
    @Test
    public void everyChoiceRoundTripsAndUndoPutsItBack() throws Exception {
        Map<StringSetting, String> picked = pickedChoices();
        assertEquals(SettingsBackup.CHOICES, new ArrayList<>(picked.keySet()));
        for (Map.Entry<StringSetting, String> choice : picked.entrySet()) {
            assertFalse(choice.getKey().key, choice.getValue().equals(choice.getKey().defaultValue));
            assertTrue(choice.getKey().save(choice.getValue()));
        }
        Settings.HIDE_ADS.save(false);
        String written = SettingsBackup.create();
        JSONObject carried = new JSONObject(written).getJSONObject("settings");
        for (Map.Entry<StringSetting, String> choice : picked.entrySet()) {
            assertEquals(choice.getKey().key, choice.getValue(), carried.get(choice.getKey().key));
        }

        // A fresh install.
        for (StringSetting choice : SettingsBackup.CHOICES) choice.resetToDefault();
        Settings.HIDE_ADS.resetToDefault();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(written);
        assertEquals("a file of this build's own names nothing it doesn't know", 0, snapshot.unknown);
        Set<Setting<?>> changing = new HashSet<>(SettingsBackup.CHOICES);
        changing.add(Settings.HIDE_ADS);
        assertEquals(changing, snapshot.changes().keySet());
        Counts counts = new Counts();
        assertEquals(Integer.valueOf(1), withStore(counting(Setting.preferences.preferences, counts, () -> false,
                false), () -> SettingsBackup.apply(snapshot)));
        assertEquals("the switch and the choices land in one commit", 1, counts.commits.get());
        assertFalse(Settings.HIDE_ADS.savedValue());
        for (Map.Entry<StringSetting, String> choice : picked.entrySet()) {
            assertEquals(choice.getKey().key, choice.getValue(), choice.getKey().savedValue());
            assertEquals(choice.getKey().key, choice.getValue(), choice.getKey().get());
        }
        assertEquals(written, SettingsBackup.create());

        // Undo belongs to the store it was written to, so the same import again through the real one.
        for (StringSetting choice : SettingsBackup.CHOICES) choice.resetToDefault();
        Settings.HIDE_ADS.resetToDefault();
        SettingsBackup.discardUndo();
        assertEquals(1, SettingsBackup.apply(SettingsBackup.parse(written)));
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertTrue(Settings.HIDE_ADS.savedValue());
        for (StringSetting choice : SettingsBackup.CHOICES) {
            assertEquals(choice.key, choice.defaultValue, choice.savedValue());
        }
    }

    /** A file the build before choices were carried wrote, word for word: it names none of them. */
    private static final String FILE_WITHOUT_CHOICES = "{\n"
            + "  \"format\": \"hushpinterest-settings\",\n"
            + "  \"schema\": 1,\n"
            + "  \"settings\": {\n"
            + "    \"hushpinterest_hide_ads\": false,\n"
            + "    \"hushpinterest_strip_link_tracking\": true,\n"
            + "    \"hushpinterest_muted_words\": [\n"
            + "      \"cake\"\n"
            + "    ],\n"
            + "    \"hushpinterest_save_button_color\": \"#3366FF\",\n"
            + "    \"hushpinterest_nav_badge_color\": \"\"\n"
            + "  }\n"
            + "}";

    @Test
    public void aFileFromBeforeChoicesWereCarriedLeavesThemAsTheyAre() throws Exception {
        Map<StringSetting, String> picked = pickedChoices();
        for (Map.Entry<StringSetting, String> choice : picked.entrySet()) choice.getKey().save(choice.getValue());
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(FILE_WITHOUT_CHOICES);
        assertEquals(0, snapshot.unknown);
        assertEquals(Arrays.asList(Settings.MUTED_WORDS, SaveButtonColorSetting.SAVE_BUTTON_COLOR,
                SaveButtonColorSetting.NAV_BADGE_COLOR), new ArrayList<>(snapshot.texts.keySet()));
        assertEquals("1 switch will change.\n\nHide ads (On to Off)\n\nMuted words (none to 1 word)\n\n"
                        + "Save button color (Pinterest's red to " + L10n.isolate("#3366FF") + ")",
                SettingsBackupPreference.previewMessage(snapshot));
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertEquals("cake", Settings.MUTED_WORDS.savedValue());
        for (Map.Entry<StringSetting, String> choice : picked.entrySet()) {
            assertEquals("a file that doesn't name " + choice.getKey().key + " changed it",
                    choice.getValue(), choice.getKey().savedValue());
        }
    }

    /**
     * A build from before choices were carried reads a newer file the way this one reads a name it
     * doesn't know: counted, said in the preview, and left out while the rest imports.
     */
    @Test
    public void aChoiceFromALaterBuildIsCountedAndLeftOut() throws Exception {
        JSONObject file = new JSONObject(fileWith(Settings.HIDE_ADS, false, LandingTab.TAB, LandingTab.TABS[1]));
        file.getJSONObject("settings").put("hushpinterest_later_choice", "sideways");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(file.toString());
        assertEquals(1, snapshot.unknown);
        assertTrue(SettingsBackupPreference.previewMessage(snapshot).endsWith("\n\n1 item in that file isn't a "
                + "setting this version of HushPinterest knows, so it'll be left out."));
        assertEquals(1, SettingsBackup.apply(snapshot));
        assertEquals(LandingTab.TABS[1], LandingTab.TAB.savedValue());
        assertFalse(store().containsKey("hushpinterest_later_choice"));
    }

    /** What a row's list or number box couldn't save, or anything but a string, refuses the file. */
    @Test
    public void aChoiceItsRowDoesntOfferRefusesTheWholeFile() throws Exception {
        Map<StringSetting, String[]> wrong = new LinkedHashMap<>();
        wrong.put(AiPins.LABEL, new String[]{"sideways", "None", " "});
        wrong.put(SeenPins.FOR, new String[]{"year", "Forever", ""});
        wrong.put(SeenPins.KEEP, new String[]{"99", "100000001", "unlimitedx", "0x10", "-500", "+500", "1,000",
                "5000 ", "", "99999999999"});
        wrong.put(LandingTab.TAB, new String[]{"home", "Search"});
        wrong.put(PostedDate.SIZE_SHOWS, new String[]{"pixels"});
        wrong.put(PinPageArrows.PREVIOUS_SPOT, new String[]{"1.5,0.5", "0.5", ",0.5", "abc,def", "0.5,-0.1",
                "NaN,0.5", "0.5,0.5,0.5"});
        wrong.put(PinPageArrows.NEXT_SPOT, new String[]{"2,0.5"});
        wrong.put(LoadAhead.PINS_AHEAD, new String[]{"", "1", "4", "10", "two"});
        wrong.put(SaveSound.VOLUME, new String[]{"60", "0", "", "100%"});
        wrong.put(SaveSound.STREAM, new String[]{"alarm", ""});
        wrong.put(BoardTabs.POSITION, new String[]{"sideways"});
        wrong.put(BoardTabCovers.DIMMING, new String[]{"dark", "50%"});
        wrong.put(PinMenuRows.PICKED, new String[]{"share,not_a_row", "reason;share"});
        wrong.put(BoardSheet.SIZE, new String[]{"half", ""});
        wrong.put(LongPressMenuSetting.PICKED, new String[]{"List", "true", ""});
        assertEquals(SettingsBackup.CHOICES, new ArrayList<>(wrong.keySet()));
        for (Map.Entry<StringSetting, String[]> choice : wrong.entrySet()) {
            List<Object> values = new ArrayList<>(Arrays.asList(choice.getValue()));
            values.addAll(Arrays.asList(3, JSONObject.NULL, new JSONArray().put(choice.getKey().defaultValue),
                    new JSONObject()));
            // The long-press menu was a switch once, so true and false still read there.
            if (choice.getKey() != LongPressMenuSetting.PICKED) values.add(true);
            for (Object value : values) {
                assertEquals(choice.getKey().key + " = " + value, SettingsBackup.Reason.VALUE,
                        reasonFor(fileWith(Settings.HIDE_ADS, false, choice.getKey(), value)));
            }
        }
        assertTrue(Settings.HIDE_ADS.savedValue());
        for (StringSetting choice : SettingsBackup.CHOICES) assertEquals(choice.defaultValue, choice.savedValue());
    }

    /** What a file holds is saved the way the row would save it. */
    @Test
    public void aFilesChoiceIsSavedTheWayItsRowSavesIt() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(PinMenuRows.PICKED, " share , reason,share,,",
                PinPageArrows.PREVIOUS_SPOT, "0.25,0.5", SeenPins.KEEP, "0100", PinPageArrows.NEXT_SPOT, "")));
        assertEquals("share,reason", PinMenuRows.PICKED.savedValue());
        assertEquals("0.2500,0.5000", PinPageArrows.PREVIOUS_SPOT.savedValue());
        assertEquals("100", SeenPins.KEEP.savedValue());
        assertEquals("", PinPageArrows.NEXT_SPOT.savedValue());
        SettingsBackup.apply(SettingsBackup.parse(fileWith(SeenPins.KEEP, SeenPins.UNLIMITED, PinMenuRows.PICKED, "")));
        assertEquals(SeenPins.UNLIMITED, SeenPins.KEEP.savedValue());
        assertEquals("", PinMenuRows.PICKED.savedValue());
    }

    /** A file from when the long-press menu was a switch: on meant the list, off Pinterest's own pick. */
    @Test
    public void aFilesLongPressListSwitchReadsAsTheMenuItMeant() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        SettingsBackup.Snapshot on = SettingsBackup.parse(fileWith(LongPressMenuSetting.PICKED, true));
        assertEquals(0, on.unknown);
        assertEquals("1 choice will change.\n\nLong-press menu (Pinterest's choice to List of buttons)",
                SettingsBackupPreference.previewMessage(on));
        SettingsBackup.apply(on);
        assertEquals(LongPressMenuSetting.LIST, LongPressMenuSetting.PICKED.savedValue());
        SettingsBackup.apply(SettingsBackup.parse(fileWith(LongPressMenuSetting.PICKED, false)));
        assertEquals(LongPressMenuSetting.OWN, LongPressMenuSetting.PICKED.savedValue());
    }

    /**
     * A value an older build saved that its row no longer offers goes out as what the feature makes
     * of it, so the file still imports, and Undo after an import puts the old value back exactly.
     */
    @Test
    public void aStaleStoredChoiceExportsAsWhatItMeansAndUndoKeepsItExactly() throws Exception {
        AiPins.LABEL.save("retired");
        PinMenuRows.PICKED.save("share,gone_row");
        SeenPins.KEEP.save("5");
        PinPageArrows.PREVIOUS_SPOT.save("left");
        String written = SettingsBackup.create();
        JSONObject carried = new JSONObject(written).getJSONObject("settings");
        assertEquals(AiPins.LABEL.defaultValue, carried.get(AiPins.LABEL.key));
        assertEquals("share", carried.get(PinMenuRows.PICKED.key));
        assertEquals(String.valueOf(SeenPins.limitOf("5")), carried.get(SeenPins.KEEP.key));
        assertEquals("", carried.get(PinPageArrows.PREVIOUS_SPOT.key));
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(written);
        SettingsBackup.apply(snapshot);
        assertEquals("share", PinMenuRows.PICKED.savedValue());
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertEquals("retired", AiPins.LABEL.savedValue());
        assertEquals("share,gone_row", PinMenuRows.PICKED.savedValue());
        assertEquals("5", SeenPins.KEEP.savedValue());
        assertEquals("left", PinPageArrows.PREVIOUS_SPOT.savedValue());
    }

    /** Each changed choice is named by its row's title, with the old and new picks as its list names them. */
    @Test
    public void thePreviewNamesEachChoiceByItsRowWithBothPicks() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        SeenPins.KEEP.save("5000");
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(AiPins.LABEL, AiPins.LABELS[2],
                SeenPins.FOR, SeenPins.DURATIONS[0], SeenPins.KEEP, SeenPins.UNLIMITED,
                LandingTab.TAB, LandingTab.TABS[2], PostedDate.SIZE_SHOWS, PostedDate.SHOWS[1],
                PinPageArrows.NEXT_SPOT, "0.25,0.5", SaveSound.VOLUME, "25", SaveSound.STREAM, SaveSound.NOTIFICATION,
                BoardTabs.POSITION, BoardTabs.POSITIONS[5], PinMenuRows.PICKED, "reason,share",
                BoardSheet.SIZE, BoardSheet.SIZES[0], PinPageArrows.PREVIOUS_SPOT, ""));
        assertEquals("11 choices will change.\n\n"
                        + "AI label (Pinterest's label to No label)\n\n"
                        + "Hide seen pins for (Forever to A day)\n\n"
                        + "Seen pins to remember (5,000 to Unlimited)\n\n"
                        + "Opening tab (Pinterest's choice to Search)\n\n"
                        + "Image size shows (Width and height to File size)\n\n"
                        + "Next pin arrow (At the side to 25% across, 50% down)\n\n"
                        + "Save sound volume (Full to A quarter)\n\n"
                        + "Save sound follows (Media volume to Notification volume)\n\n"
                        + "Board name position (Where Pinterest puts it to Bottom right)\n\n"
                        + "Pick pin menu rows (none to 2 rows)\n\n"
                        + "Board list height (Full screen to Pinterest's own height)",
                SettingsBackupPreference.previewMessage(snapshot));

        // A build without a choice's row says so under it, the way it does for a switch.
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.LANDING_TAB);
        PatchFamily.inBuildForTests = EnumSet.complementOf(EnumSet.of(PatchFamily.CUSTOM_SAVE_SOUND));
        String missing = "\nYour choice is saved, but this build doesn't include the patch for it.";
        assertEquals("2 choices will change.\n\nOpening tab (Pinterest's choice to Search)\n\n"
                        + "Save sound volume (Full to A quarter)" + missing,
                SettingsBackupPreference.previewMessage(SettingsBackup.parse(fileWith(
                        LandingTab.TAB, LandingTab.TABS[2], SaveSound.VOLUME, "25"))));
        PatchFamily.inBuildForTests = EnumSet.complementOf(EnumSet.of(PatchFamily.HIDE_NAVIGATION_BUTTONS));
        assertTrue(SettingsBackupPreference.previewMessage(SettingsBackup.parse(fileWith(
                LandingTab.TAB, LandingTab.TABS[2]))).endsWith(missing));
    }

    @Test
    public void thePreviewHeadingCountsChoicesOnlyWhenNothingElseChanges() throws Exception {
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        assertEquals("1 choice will change.\n\nOpening tab (Pinterest's choice to Search)",
                SettingsBackupPreference.previewMessage(SettingsBackup.parse(fileWith(LandingTab.TAB, LandingTab.TABS[2]))));
        assertTrue(SettingsBackupPreference.previewMessage(SettingsBackup.parse(fileWith(LandingTab.TAB, LandingTab.TABS[2],
                Settings.MUTED_WORDS, new JSONArray().put("cake")))).startsWith("Your settings will change.\n\n"));
        assertEquals("1 switch will change.\n\nHide ads (On to Off)\n\nOpening tab (Pinterest's choice to Search)",
                SettingsBackupPreference.previewMessage(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false,
                        LandingTab.TAB, LandingTab.TABS[2]))));
        // Named but unchanged, a choice isn't in the preview.
        assertEquals("Your settings already match that file, so nothing will change.",
                SettingsBackupPreference.previewMessage(SettingsBackup.parse(fileWith(LandingTab.TAB, ""))));
    }

    @Test
    public void aLaterChoiceEditExpiresUndoWithoutOverwritingIt() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(LandingTab.TAB, LandingTab.TABS[2])));
        assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
        LandingTab.TAB.save(LandingTab.TABS[1]);
        assertEquals(SettingsBackup.UndoState.EXPIRED, SettingsBackup.undoState());
        assertEquals(SettingsBackup.UndoResult.EXPIRED, SettingsBackup.undo());
        assertEquals(LandingTab.TABS[1], LandingTab.TAB.savedValue());
    }

    @Test
    public void aWaitingChoiceImportSurvivesAsABundleAndAValueItsRowDoesntOfferRejectsIt() throws Exception {
        SettingsBackup.Snapshot read = SettingsBackup.parse(fileWith(LandingTab.TAB, LandingTab.TABS[2],
                PinPageArrows.NEXT_SPOT, "0.25,0.5"));
        SettingsBackup.Snapshot back = SettingsBackup.Snapshot.fromBundle(throughParcel(read.toBundle()));
        assertNotNull(back);
        assertEquals(read.texts, back.texts);
        Bundle wrong = read.toBundle();
        wrong.getBundle("lists").putString(LandingTab.TAB.key, "home");
        assertNull(SettingsBackup.Snapshot.fromBundle(throughParcel(wrong)));
    }

    /**
     * Imported on the settings page, a moved arrow shows on Put the arrows back, which holds its
     * summary rather than reading it when drawn, and Undo puts that back too.
     */
    @Test
    public void importingAnArrowSpotUpdatesPutTheArrowsBack() throws Exception {
        String atTheSides = "Both arrows sit at the sides of the pin. Drag one on a pin page to move it.";
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Preference arrows = page.findPreference("action_put_arrows_back");
            assertNotNull(arrows);
            assertEquals(atTheSides, String.valueOf(arrows.getSummary()));
            deliver(activity, tap(activity, page, IMPORT_ROW), fileWith(PinPageArrows.NEXT_SPOT, "0.25,0.5"));
            AlertDialog preview = shownPreview();
            assertEquals("1 choice will change.\n\nNext pin arrow (At the side to 25% across, 50% down)",
                    String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported.", ShadowToast.getTextOfLatestToast());
            assertEquals("0.2500,0.5000", PinPageArrows.NEXT_SPOT.savedValue());
            assertEquals("You moved an arrow. Tap to put both back at the sides of the pin.",
                    String.valueOf(arrows.getSummary()));
            click(page.findPreference(UNDO_ROW));
            settle();
            assertEquals("Import undone. Your earlier settings are back.", ShadowToast.getTextOfLatestToast());
            assertEquals("", PinPageArrows.NEXT_SPOT.savedValue());
            assertEquals(atTheSides, String.valueOf(arrows.getSummary()));
        }
    }

    /**
     * Every StringSetting the extension makes, found from its sources, is carried or stays out with
     * a reason. A new one fails here until someone decides which, so it can't slip into files, or
     * out of them, unseen.
     */
    @Test
    public void everyTextSettingInTheExtensionIsCarriedOrStaysOutWithAReason() throws Exception {
        Set<String> scanned = new TreeSet<>();
        for (StringSetting setting : textSettingsInSources()) scanned.add(setting.key);
        assertTrue("the scan found too few to mean anything: " + scanned, scanned.size() >= 20);
        // Settings a holder makes at run time come through too: a save sound's name is its key and _name.
        assertTrue(scanned.toString(), scanned.contains("hushpinterest_board_save_sound_name"));
        Set<String> carried = keys(SettingsBackup.TEXTS);
        Set<String> both = new TreeSet<>(carried);
        both.retainAll(STAYS_OUT_TEXTS.keySet());
        assertEquals("a setting is carried and stays out at once", Collections.emptySet(), both);
        Set<String> decided = new TreeSet<>(carried);
        decided.addAll(STAYS_OUT_TEXTS.keySet());
        assertEquals("a StringSetting has no decision: add it to SettingsBackup.CHOICES with what its row can save, "
                + "or to STAYS_OUT_TEXTS here with the reason it stays out of a settings file", decided, scanned);
        for (Map.Entry<String, String> reason : STAYS_OUT_TEXTS.entrySet()) {
            assertFalse(reason.getKey() + " has no reason", reason.getValue().trim().isEmpty());
        }
    }

    private static Bundle throughParcel(Bundle bundle) {
        Parcel encoded = Parcel.obtain();
        try {
            encoded.writeBundle(bundle);
            encoded.setDataPosition(0);
            return encoded.readBundle(SettingsBackupTest.class.getClassLoader());
        } finally {
            encoded.recycle();
        }
    }

    @Test
    public void aWaitingImportSurvivesAsABundle() throws Exception {
        JSONObject file = new JSONObject(fileWith(Settings.HIDE_ADS, false, Settings.STRIP_LINK_TRACKING, true));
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
        SettingsBackup.Snapshot filtered = SettingsBackup.Snapshot.fromBundle(state);
        assertNotNull(filtered);
        assertEquals(read.values, filtered.values);
        // A known value of the wrong type rejects the whole preview, rather than applying part.
        switches.putString(Settings.HIDE_ADS.key, "false");
        assertNull(SettingsBackup.Snapshot.fromBundle(state));
        assertNull(SettingsBackup.Snapshot.fromBundle(null));
        assertNull(SettingsBackup.Snapshot.fromBundle(new Bundle()));
        Bundle negative = read.toBundle();
        negative.putInt("unknown", -1);
        assertNull(SettingsBackup.Snapshot.fromBundle(negative));
    }

    @Test
    public void malformedRestoredPreviewsAndFilesDoNotChangeSwitchesOrReplaceUndo() throws Exception {
        SettingsBackup.apply(SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)));
        Map<String, ?> before = store();
        SettingsBackup.Snapshot snapshot = SettingsBackup.parse(fileWith(Settings.STRIP_LINK_TRACKING, false));
        Bundle wrongSwitches = snapshot.toBundle();
        wrongSwitches.putString("switches", "false");
        Bundle wrongCount = snapshot.toBundle();
        wrongCount.putBoolean("unknown", false);
        Bundle badKnownValue = snapshot.toBundle();
        badKnownValue.getBundle("switches").putInt(Settings.STRIP_LINK_TRACKING.key, 0);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            ShadowAlertDialog.reset();
            for (Bundle damaged : new Bundle[]{wrongSwitches, wrongCount, badKnownValue}) {
                page.pendingImport = damaged;
                SettingsBackupPreference.showPreview(page);
                assertNull(page.pendingImport);
                assertNull(ShadowAlertDialog.getLatestAlertDialog());
                assertEquals(before, store());
                assertEquals(SettingsBackup.UndoState.AVAILABLE, SettingsBackup.undoState());
            }
        }
        JSONObject wrongFile = new JSONObject(fileWith(Settings.STRIP_LINK_TRACKING, false));
        wrongFile.getJSONObject("settings").put(Settings.HIDE_ADS.key, "true");
        assertEquals(SettingsBackup.Reason.VALUE, reasonFor(wrongFile.toString()));
        assertEquals(before, store());
        assertEquals(SettingsBackup.UndoResult.UNDONE, SettingsBackup.undo());
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    @Test
    public void anUnmarshalFailureRejectsTheWholeRestoredPreview() throws Exception {
        Bundle bundle = SettingsBackup.parse(fileWith(Settings.HIDE_ADS, false)).toBundle();
        bundle.getBundle("switches").putParcelable(Settings.STRIP_LINK_TRACKING.key, new UnreadableValue());
        Parcel encoded = Parcel.obtain();
        try {
            encoded.writeBundle(bundle);
            encoded.setDataPosition(0);
            Bundle unreadable = encoded.readBundle(UnreadableValue.class.getClassLoader());
            assertNull(SettingsBackup.Snapshot.fromBundle(unreadable));
            assertTrue(Settings.HIDE_ADS.savedValue());
            assertEquals(SettingsBackup.UndoState.NONE, SettingsBackup.undoState());
        } finally {
            encoded.recycle();
        }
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
    @Config(sdk = {29, 30, 33, 36})
    public void exportWritesTheFileThroughTheSystemPicker() throws Exception {
        Settings.HIDE_ADS.save(false);
        ReleaseCheck.versionForTests = "0.7.0";
        ReleaseCheck.pinterestForTests = "14.47.0";
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            ShadowActivity.IntentForResult started = tap(activity, page, EXPORT_ROW);
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, started.intent.getAction());
            assertEquals(SettingsBackupPreference.EXPORT, started.requestCode);
            assertEquals("application/json", started.intent.getType());
            assertTrue(started.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            String name = started.intent.getStringExtra(Intent.EXTRA_TITLE);
            assertTrue("the picker would suggest " + name, name.matches(
                    "hushpinterest-settings-0\\.7\\.0-pinterest-14\\.47\\.0-\\d{8}-\\d{6}\\.json"));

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
    @Config(sdk = {29, 30, 33, 36})
    public void aFileExportedThroughThePickerImportsBackThroughIt() throws Exception {
        Settings.HIDE_ADS.save(false);
        Settings.STRIP_LINK_TRACKING.save(false);
        Map<BooleanSetting, Boolean> exported = new LinkedHashMap<>();
        for (BooleanSetting setting : SettingsBackup.ALLOWLIST) exported.put(setting, setting.savedValue());
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Uri uri = SettingsFileProvider.put(AUTHORITY, "round-trip.json", new byte[0]);
            shadowOf(activity).receiveResult(tap(activity, page, EXPORT_ROW).intent, Activity.RESULT_OK,
                    new Intent().setData(uri));
            settle();

            for (BooleanSetting setting : SettingsBackup.ALLOWLIST) setting.save(!setting.savedValue());
            deliver(activity, tap(activity, page, IMPORT_ROW), new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8));
            AlertDialog preview = shownPreview();
            String review = String.valueOf(shadowOf(preview).getMessage());
            assertTrue(review.startsWith(SettingsBackup.ALLOWLIST.size() + " switches will change.\n\n"));
            for (Map.Entry<BooleanSetting, Boolean> entry : exported.entrySet()) {
                assertTrue(entry.getKey().key, review.contains(SettingsBackupPreference.switchName(entry.getKey())
                        + " (" + (entry.getValue() ? "Off to On" : "On to Off") + ")"));
            }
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            application.checkActivities(true);
            for (String row : new String[]{EXPORT_ROW, IMPORT_ROW}) {
                ShadowToast.reset();
                click(page.findPreference(row));
                ShadowLooper.idleMainLooper();
                assertEquals(row, "This phone has no file picker, so a file can't be chosen.",
                        ShadowToast.getTextOfLatestToast());
                assertTrue(row + " stayed out of reach", page.findPreference(row).isEnabled());
            }
        } finally {
            application.checkActivities(false);
        }
    }

    @Test
    public void importReviewsNamedOldAndNewValuesAndWritesThemOnImport() throws Exception {
        JSONObject file = new JSONObject(fileWith(Settings.HIDE_ADS, false,
                Settings.STRIP_LINK_TRACKING, false));
        file.getJSONObject("settings").put("later_switch", true);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
            assertEquals("2 switches will change.\n\nHide ads (On to Off)\n\nStrip link tracking (On to Off)"
                    + "\n\n1 item in that file isn't a setting this version of "
                    + "HushPinterest knows, so it'll be left out.", String.valueOf(shadowOf(preview).getMessage()));
            assertEquals("the preview wrote something", before, store());
            assertEquals("Import", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            assertEquals("Cancel", String.valueOf(preview.getButton(AlertDialog.BUTTON_NEGATIVE).getText()));

            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Settings imported. 2 switches changed.", ShadowToast.getTextOfLatestToast());
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertFalse(Settings.STRIP_LINK_TRACKING.savedValue());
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tap(activity, page, IMPORT_ROW), SettingsBackup.create());
            AlertDialog preview = shownPreview();
            assertEquals("Your settings already match that file, so nothing will change.",
                    String.valueOf(shadowOf(preview).getMessage()));
            assertEquals("Close", String.valueOf(preview.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            assertFalse(preview.getButton(AlertDialog.BUTTON_NEGATIVE).isShown());
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertNull(page.pendingImport);
        }
    }

    @Test
    public void cancellingThePreviewChangesNothing() throws Exception {
        String file = fileWith(Settings.STRIP_LINK_TRACKING, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
            assertTrue(Settings.STRIP_LINK_TRACKING.savedValue());
            assertNull("a cancelled import said something", ShadowToast.getTextOfLatestToast());
        }
    }

    @Test
    @Config(sdk = {29, 30, 33, 36})
    public void aCancelledPickerChangesNothingAndSaysNothing() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
     * The picker is an activity of its own, and Android may rebuild Pinterest's behind it, the
     * settings dialog and its page with it. The answer still reaches the rebuilt page: Android
     * finds it by the name the framework gave the page that asked, which the rebuilt one keeps.
     */
    @Test
    @Config(sdk = {29, 30, 33, 36})
    public void thePickersAnswerReachesThePageRebuiltBehindIt() throws Exception {
        String file = fileWith(Settings.STRIP_LINK_TRACKING, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment asked = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            ShadowActivity.IntentForResult started = tap(controller.get(), asked, IMPORT_ROW);

            controller.recreate();
            ShadowLooper.idleMainLooper();
            Activity rebuilt = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(dialogOf(rebuilt));
            assertNotSame("the page wasn't rebuilt", asked, page);

            deliver(rebuilt, started, file);
            AlertDialog preview = shownPreview();
            assertEquals("1 switch will change.\n\nStrip link tracking (On to Off)",
                    String.valueOf(shadowOf(preview).getMessage()));
            preview.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(Settings.STRIP_LINK_TRACKING.savedValue());
            assertEquals("Settings imported. 1 switch changed.", ShadowToast.getTextOfLatestToast());
        }
    }

    @Test
    public void anExportAnswerReachesThePageRebuiltBehindIt() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment asked = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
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
        String file = fileWith(Settings.HIDE_ADS, false, Settings.STRIP_LINK_TRACKING, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            deliver(controller.get(), tap(controller.get(), page, IMPORT_ROW), file);
            AlertDialog first = shownPreview();
            String message = String.valueOf(shadowOf(first).getMessage());
            assertEquals("2 switches will change.\n\nHide ads (On to Off)\n\nStrip link tracking (On to Off)", message);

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
            assertFalse(Settings.STRIP_LINK_TRACKING.savedValue());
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
     * While a file is read, both rows are out of reach and the one acting says what it's doing,
     * which is also what a screen reader hears as its state. A second picker can't be opened.
     */
    @Test
    public void theRowsAreOutOfReachWhileAFileIsRead() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
                assertEquals("a row that isn't acting changed its summary", exportSummary, String.valueOf(export.getSummary()));

                click(export);
                assertNull("a tap during a read opened a picker", shadowOf(activity).getNextStartedActivityForResult());
            } finally {
                release.countDown();
            }
            settle();
            assertTrue(export.isEnabled());
            assertTrue(importRow.isEnabled());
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
    @Config(sdk = {29, 30, 33, 36})
    public void aFullWorkerQueueLeavesTheRowsUsable() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
     * stay out of reach until Pinterest restarts. Here the worker queue fills up while the preview
     * is on screen, so Import finds no room.
     */
    @Test
    public void anImportWhoseWorkerCantStartGivesTheRowsBack() throws Exception {
        String file = fileWith(Settings.HIDE_ADS, false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
                assertNull("the failure reached Pinterest", escaped);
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

    // ---- The app holding the file ------------------------------------------------------------

    private static final String EXPORT_TIMEOUT = "The file's app is too slow. Check the file before you use it.";
    private static final String IMPORT_TIMEOUT = "The file's app is too slow. Nothing was changed.";
    private static final String STALLED = "The app with the last settings file hasn't answered. Try later.";
    private static final String MISMATCH =
            "Settings file saved but reads back wrong. Save it as a new file.";
    private static final String UNCHECKED = "Settings exported, but the app holding it blocked the check.";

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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            export(activity, page, uri);
            assertEquals(MISMATCH, ShadowToast.getTextOfLatestToast());
            String kept = new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8);
            assertTrue("the app truncated after all", kept.startsWith(now) && kept.endsWith("{\"old\":true}"));
            assertEquals(SettingsBackup.Reason.DAMAGED, reasonFor(kept));
            assertTrue(page.findPreference(EXPORT_ROW).isEnabled());

            SettingsFileProvider.refusesTruncate = false;
            export(activity, page, uri);
            assertEquals("Settings exported.", ShadowToast.getTextOfLatestToast());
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            ShadowAlertDialog.reset();
            deliver(activity, tap(activity, page, IMPORT_ROW), SettingsBackup.create());
            assertEquals(SettingsBackupPreference.refusal(SettingsBackup.Reason.UNREADABLE), ShadowToast.getTextOfLatestToast());
            assertNull(ShadowAlertDialog.getLatestAlertDialog());
            assertTrue(page.findPreference(IMPORT_ROW).isEnabled());
            assertTrue(page.findPreference(EXPORT_ROW).isEnabled());
        }
    }

    /**
     * An app that never answers: after the wait the rows come back, the cancel reaches the app and
     * the message says only that HushPinterest stopped waiting. While the app still holds a worker
     * nothing new starts, and its late answer shows no preview and says nothing.
     */
    @Test
    @Config(sdk = {29, 30, 33, 36})
    public void aStalledAppGivesTheRowsBackAndItsLateAnswerChangesNothing() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        SettingsFileProvider.stall = release;
        SettingsFileProvider.ignoresCancel = true;
        Uri uri = SettingsFileProvider.put(AUTHORITY, "stalled.json",
                fileWith(Settings.HIDE_ADS, false).getBytes(StandardCharsets.UTF_8));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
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
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            assertTrue("the next test started with the rows busy", page.findPreference(EXPORT_ROW).isEnabled());
            export(activity, page, SettingsFileProvider.put(AUTHORITY, "next.json", new byte[0]));
            assertEquals("Settings exported.", ShadowToast.getTextOfLatestToast());
        }
    }

    // ---- Keep a backup file --------------------------------------------------------------------

    @Test
    public void aFilePickedOnceIsWrittenAgainAfterEachChangeAndImportsLikeAnExport() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            Uri uri = keepBackup(activity, page);
            assertEquals("Backup file saved. It updates when you change a setting.", ShadowToast.getTextOfLatestToast());
            assertTrue(((SwitchPreference) page.findPreference(BACKUP_ROW)).isChecked());
            assertEquals(SettingsBackup.create(), textOf(uri));

            boolean ads = Settings.HIDE_ADS.savedValue();
            Settings.HIDE_ADS.save(!ads);
            settleAfter(BackupFile.SETTLE_MS);
            assertEquals(!ads, SettingsBackup.parse(textOf(uri)).values.get(Settings.HIDE_ADS));
            assertEquals("a later write says nothing", 1, ShadowToast.shownToastCount());

            // The process ended before the next change was written, so the next start catches up.
            Settings.HIDE_ADS.save(ads);
            BackupFile.forgetTheWaitForTests();
            BackupFile.onPinterestStart();
            settleAfter(BackupFile.SETTLE_MS);
            assertEquals(ads, SettingsBackup.parse(textOf(uri)).values.get(Settings.HIDE_ADS));
        }
    }

    @Test
    public void aBackupFileThatCantBeWrittenTurnsItsSwitchOffAndSaysSoOnce() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushPinterestPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            keepBackup(activity, page);
            ShadowToast.reset();

            SettingsFileProvider.writeFailure = new SecurityException("The file is gone");
            Settings.HIDE_ADS.save(!Settings.HIDE_ADS.savedValue());
            settleAfter(BackupFile.SETTLE_MS);
            assertTrue("one failure gets another try", Settings.KEEP_BACKUP.savedValue());
            settleAfter(BackupFile.RETRY_MS);
            assertFalse(Settings.KEEP_BACKUP.savedValue());
            assertFalse(((SwitchPreference) page.findPreference(BACKUP_ROW)).isChecked());
            assertEquals("Couldn't update the backup file, so Keep a backup file is off.", ShadowToast.getTextOfLatestToast());
            assertEquals("the grant is handed back", Collections.emptyList(),
                    activity.getContentResolver().getPersistedUriPermissions());

            Settings.HIDE_ADS.save(!Settings.HIDE_ADS.savedValue());
            settleAfter(BackupFile.SETTLE_MS + BackupFile.RETRY_MS);
            assertEquals("said once", 1, ShadowToast.shownToastCount());
        }
    }

    /** Turns Keep a backup file on through its row, the picker and the file it answers with. */
    private static Uri keepBackup(Activity activity, HushPinterestPreferenceFragment page) throws Exception {
        SwitchPreference row = (SwitchPreference) page.findPreference(BACKUP_ROW);
        assertFalse("it's on only once a file is picked", row.getOnPreferenceChangeListener().onPreferenceChange(row, true));
        ShadowActivity.IntentForResult started = shadowOf(activity).getNextStartedActivityForResult();
        assertNotNull("no picker opened", started);
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, started.intent.getAction());
        assertEquals(BackupFile.PICK, started.requestCode);
        Uri uri = SettingsFileProvider.put(AUTHORITY, "kept.json", new byte[0]);
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, new Intent().setData(uri));
        settle();
        return uri;
    }

    private static String textOf(Uri uri) throws Exception {
        return new String(SettingsFileProvider.get(uri), StandardCharsets.UTF_8);
    }

    private static void settleAfter(long milliseconds) throws Exception {
        ShadowLooper.idleMainLooper(milliseconds, TimeUnit.MILLISECONDS);
        settle();
    }

    // ---- Helpers -------------------------------------------------------------------------------

    /** Taps a row and hands back the picker it opened. */
    private static ShadowActivity.IntentForResult tap(Activity activity, HushPinterestPreferenceFragment page, String row) {
        click(page.findPreference(row));
        ShadowActivity.IntentForResult started = shadowOf(activity).getNextStartedActivityForResult();
        assertNotNull(row + " opened no picker", started);
        return started;
    }

    private static void click(Preference row) {
        assertNotNull("no such row", row);
        row.getOnPreferenceClickListener().onPreferenceClick(row);
    }

    /** Exports through the picker to [uri], and waits for what that sets off. */
    private static void export(Activity activity, HushPinterestPreferenceFragment page, Uri uri) throws Exception {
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

    private static AlertDialog shownPreview() {
        AlertDialog preview = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("no preview", preview);
        assertTrue("the preview isn't showing", preview.isShowing());
        return preview;
    }

    private static SettingsDialog dialogOf(Activity activity) {
        SettingsDialog dialog = (SettingsDialog) activity.getFragmentManager().findFragmentByTag("hushpinterest_settings");
        assertNotNull("the settings didn't come back", dialog);
        return dialog;
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            ShadowLooper.idleMainLooper();
        }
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

    /** A file naming only these switches and lists, as [setting, value] pairs. */
    private static String fileWith(Object... pairs) throws Exception {
        JSONObject switches = new JSONObject();
        for (int index = 0; index < pairs.length; index += 2) {
            switches.put(((Setting<?>) pairs[index]).key, pairs[index + 1]);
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

    /** Every name a file this build writes holds in its settings: the switches and the lists. */
    private static Set<String> fileKeys() {
        Set<String> keys = keys(SettingsBackup.ALLOWLIST);
        keys.addAll(keys(SettingsBackup.TEXTS));
        return keys;
    }

    private static Set<String> names(JSONObject object) {
        Set<String> names = new TreeSet<>();
        for (Iterator<String> iterator = object.keys(); iterator.hasNext(); ) names.add(iterator.next());
        return names;
    }

    /**
     * Every StringSetting the extension makes: the classes whose sources make one, or one of its
     * subclasses, are loaded, and their static fields read, nested classes included. A static holder
     * of the extension's own type, such as a save sound's slot, is read for the settings it holds.
     */
    private static List<StringSetting> textSettingsInSources() throws Exception {
        Map<String, String> sources = new LinkedHashMap<>();
        File root = repositoryRoot();
        for (String tree : new String[]{"extensions/shared/library/src/main/java", "extensions/pinterest/src/main/java"}) {
            Path base = new File(root, tree).toPath();
            assertTrue("no sources at " + base, Files.isDirectory(base));
            List<Path> files;
            try (Stream<Path> walk = Files.walk(base)) {
                files = walk.filter(path -> path.toString().endsWith(".java")).collect(Collectors.toList());
            }
            for (Path file : files) {
                String name = base.relativize(file).toString().replace(File.separatorChar, '.');
                sources.put(name.substring(0, name.length() - ".java".length()),
                        new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            }
        }
        Set<String> kinds = new TreeSet<>(Collections.singleton("StringSetting"));
        Pattern subclass = Pattern.compile("class\\s+(\\w+)\\s+extends\\s+StringSetting\\b");
        for (String text : sources.values()) {
            for (Matcher found = subclass.matcher(text); found.find(); ) kinds.add(found.group(1));
        }
        Pattern made = Pattern.compile("new\\s+(?:" + String.join("|", kinds) + ")\\s*\\(");
        List<StringSetting> settings = new ArrayList<>();
        for (Map.Entry<String, String> source : sources.entrySet()) {
            if (made.matcher(source.getValue()).find()) {
                textSettingsIn(Class.forName(source.getKey(), true, SettingsBackupTest.class.getClassLoader()), settings);
            }
        }
        return settings;
    }

    private static void textSettingsIn(Class<?> owner, List<StringSetting> into) throws Exception {
        Class.forName(owner.getName(), true, owner.getClassLoader());
        for (Field field : owner.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(null);
            if (value instanceof StringSetting) {
                into.add((StringSetting) value);
            } else if (value != null && !(value instanceof Setting)
                    && value.getClass().getName().startsWith("app.hushpinterest.extension.")) {
                for (Field held : value.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(held.getModifiers()) || !StringSetting.class.isAssignableFrom(held.getType())) continue;
                    held.setAccessible(true);
                    Object setting = held.get(value);
                    if (setting != null) into.add((StringSetting) setting);
                }
            }
        }
        for (Class<?> nested : owner.getDeclaredClasses()) textSettingsIn(nested, into);
    }

    /** The checkout's root: the Gradle wrapper sits beside the root build's settings and nowhere else. */
    private static File repositoryRoot() {
        for (File dir = new File("").getAbsoluteFile(); dir != null; dir = dir.getParentFile()) {
            if (new File(dir, "settings.gradle.kts").isFile() && new File(dir, "gradlew").isFile()) return dir;
        }
        throw new AssertionError("no repository root above " + new File("").getAbsolutePath());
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

    /** A valid parcel header whose payload cannot be restored. */
    public static final class UnreadableValue implements Parcelable {
        public static final Parcelable.Creator<UnreadableValue> CREATOR = new Parcelable.Creator<UnreadableValue>() {
            @Override public UnreadableValue createFromParcel(Parcel source) {
                throw new BadParcelableException("unreadable test payload");
            }
            @Override public UnreadableValue[] newArray(int size) { return new UnreadableValue[size]; }
        };

        @Override public int describeContents() { return 0; }
        @Override public void writeToParcel(Parcel destination, int flags) { }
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
