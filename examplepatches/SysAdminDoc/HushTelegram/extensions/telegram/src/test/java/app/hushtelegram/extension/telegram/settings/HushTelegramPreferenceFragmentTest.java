/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.SwitchPreference;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.FailingStore;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtelegram.extension.shared.settings.preference.ImmediateAction;
import app.hushtelegram.extension.shared.settings.preference.LogBufferManager;
import app.hushtelegram.extension.telegram.misc.AppPasscodeForTests;
import app.hushtelegram.extension.telegram.misc.CallRecorder;
import app.hushtelegram.extension.telegram.misc.CustomFont;
import app.hushtelegram.extension.telegram.misc.HiddenAccounts;
import app.hushtelegram.extension.telegram.misc.HiddenAccountsForTests;
import app.hushtelegram.extension.telegram.misc.DataSaverDownloads;
import app.hushtelegram.extension.telegram.misc.DataSaverDownloadsForTests;
import app.hushtelegram.extension.telegram.misc.DeleteAccountForTests;
import app.hushtelegram.extension.telegram.misc.DuressWipe;
import app.hushtelegram.extension.telegram.misc.GhostChats;
import app.hushtelegram.extension.telegram.misc.HiddenChats;
import app.hushtelegram.extension.telegram.misc.HiddenChatsForTests;
import app.hushtelegram.extension.telegram.misc.LaunchFolder;
import app.hushtelegram.extension.telegram.misc.LaunchFolderForTests;
import app.hushtelegram.extension.telegram.misc.ListBackground;
import app.hushtelegram.extension.telegram.misc.MessageFilters;
import app.hushtelegram.extension.telegram.misc.OutsideTranslate;
import app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests;
import app.hushtelegram.extension.telegram.misc.RecordChats;
import app.hushtelegram.extension.telegram.misc.ChatListBanner;
import app.hushtelegram.extension.telegram.misc.SavedPicture;
import app.hushtelegram.extension.telegram.misc.SpecialContactsForTests;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * The settings screen as it draws inside Telegram: a black page whose rows must be readable, and a
 * row for each patch this build carries and none for the rest.
 *
 * <p>On a phone on 2026-09-24 every row title was near-black on black, because the rows took the
 * host's light activity theme, and the two diagnostics rows had no text at all.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class HushTelegramPreferenceFragmentTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Wording that tells the reader a paused Telegram is an unpatched one, which it isn't. */
    private static final Pattern UNPATCHED = Pattern.compile("(?i)unpatched|n't patched|not patched|as if it weren");

    /** What the Data Saver switch does, before the line with what Android reports. */
    private static final String DATA_SAVER_SUMMARY = "While Android's Data Saver is on and the network is metered, Telegram"
            + " doesn't start photos, videos, files, voice messages, music or stories downloading on its own, and stops the"
            + " ones in its download queue. What you tap still downloads.";

    /** The row each patch adds, by the title it shows. */
    private static final Map<PatchFamily, String> ROW_TITLES = new LinkedHashMap<>();

    @Before
    public void initializeRowTitlesAfterTheContextIsReady() {
        ROW_TITLES.clear();
        ROW_TITLES.put(PatchFamily.HIDE_ADS, "Hide ads");
        ROW_TITLES.put(PatchFamily.HIDE_STORIES, "Hide Stories");
        ROW_TITLES.put(PatchFamily.HIDE_RECOMMENDATIONS, "Hide recommendations");
        ROW_TITLES.put(PatchFamily.HIDE_COMMERCE, "Hide Premium, gifts and Stars");
        ROW_TITLES.put(PatchFamily.HIDE_PROMOTIONAL_BANNERS, "Hide promotional banners");
        ROW_TITLES.put(PatchFamily.HIDE_SPONSORED_PROXY, "Hide sponsored proxy channel");
        ROW_TITLES.put(PatchFamily.HIDE_POPULAR_APPS, "Hide popular apps");
        ROW_TITLES.put(PatchFamily.HIDE_CONTACTS_BLOCK, "Hide contacts on Telegram");
        ROW_TITLES.put(PatchFamily.HIDE_GREETING_STICKERS, "Hide greeting stickers");
        ROW_TITLES.put(PatchFamily.DISABLE_CHAT_SWIPE, "No swipe actions on chats");
        ROW_TITLES.put(PatchFamily.DISABLE_CHANNEL_PULL, "Stop pull to next channel");
        ROW_TITLES.put(PatchFamily.NORMAL_PASTE, "Use normal paste");
        ROW_TITLES.put(PatchFamily.SHOW_LOCAL_IDS, "Show user and chat IDs");
        ROW_TITLES.put(PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS, "Disable double-tap reactions");
        ROW_TITLES.put(PatchFamily.QUIET_CONTACTS_NAG, "Quiet contacts prompts");
        ROW_TITLES.put(PatchFamily.HOLIDAY_LOOK, "New Year look all year");
        ROW_TITLES.put(PatchFamily.USE_SYSTEM_FONT, "Use system font");
        ROW_TITLES.put(PatchFamily.AMOLED_BLACK, "AMOLED black");
        ROW_TITLES.put(PatchFamily.HIDE_TRANSLATE_BAR, "Hide translate bar");
        ROW_TITLES.put(PatchFamily.EXACT_NUMBERS, "Exact numbers");
        ROW_TITLES.put(PatchFamily.REVEAL_SPOILERS, "Reveal spoilers");
        ROW_TITLES.put(PatchFamily.HIDE_KEYBOARD_ON_SCROLL, "Hide keyboard on scroll");
        ROW_TITLES.put(PatchFamily.KEEP_VIDEOS_MUTED, "Keep videos muted on volume keys");
        ROW_TITLES.put(PatchFamily.SWIPE_BACK_ON_PROFILES, "Swipe back on profiles");
        ROW_TITLES.put(PatchFamily.HIDE_PHONE_NUMBER, "Hide phone number");
        ROW_TITLES.put(PatchFamily.MESSAGE_SECONDS, "Message times with seconds");
        ROW_TITLES.put(PatchFamily.ALLOW_CHAT_BLUR, "Allow chat blur on slower phones");
        ROW_TITLES.put(PatchFamily.VOICE_ONE_AT_A_TIME, "Play voice messages one at a time");
        ROW_TITLES.put(PatchFamily.NO_HAPTICS, "Stop vibrations on taps");
        ROW_TITLES.put(PatchFamily.REACTION_EFFECTS_OFF, "Turn off reaction effects");
        ROW_TITLES.put(PatchFamily.HIDE_FOLDER_COUNTERS, "Hide folder tab counters");
        ROW_TITLES.put(PatchFamily.CHAT_TYPE_FOLDERS, "Folders by chat type");
        ROW_TITLES.put(PatchFamily.FORWARD_HIDE_SENDER, "Hide sender names when forwarding");
        ROW_TITLES.put(PatchFamily.VOICE_MUSIC_PLAYER, "Voice messages in the music player");
        ROW_TITLES.put(PatchFamily.SILENCE_NON_CONTACTS, "Silence people outside your contacts");
        ROW_TITLES.put(PatchFamily.DISABLE_ARCHIVE_PULL, "Disable pull to archive");
        ROW_TITLES.put(PatchFamily.REAR_CAMERA_FIRST, "Start the camera on the rear lens");
        ROW_TITLES.put(PatchFamily.HIDE_GALLERY_CAMERA_TILE, "Hide gallery camera tile");
        ROW_TITLES.put(PatchFamily.HIDE_STICKER_TIME, "Hide time on stickers");
        ROW_TITLES.put(PatchFamily.CHANGE_STICKER_SIZE, "Change sticker size");
        ROW_TITLES.put(PatchFamily.IGNORE_MUTED_MENTIONS, "Ignore mentions in muted chats");
        ROW_TITLES.put(PatchFamily.HIDE_BLOCKED_IN_GROUPS, "Hide blocked users in groups");
        ROW_TITLES.put(PatchFamily.HIDE_BY_KEYWORD, "Hide messages by keyword");
        ROW_TITLES.put(PatchFamily.HIDE_FEATURES_AND_INVITE, "Hide Telegram Features and Invite Friends");
        ROW_TITLES.put(PatchFamily.MESSAGE_MENU_REPEAT, "Add Repeat to the message menu");
        ROW_TITLES.put(PatchFamily.KEEP_DELETED_MESSAGES, "Keep deleted messages");
        ROW_TITLES.put(PatchFamily.ASK_BEFORE_STICKER, "Ask before sending a sticker");
        ROW_TITLES.put(PatchFamily.OUTSIDE_TRANSLATE, "Translate with an outside service");
        ROW_TITLES.put(PatchFamily.HIDE_CHANNEL_BUTTONS, "Hide channel bar buttons");
        ROW_TITLES.put(PatchFamily.HIDE_SEND_AS, "Hide Send as button");
        ROW_TITLES.put(PatchFamily.HIDE_CONTACTS_TAB, "Hide Contacts tab");
        ROW_TITLES.put(PatchFamily.FASTER_DOWNLOADS, "Faster downloads");
        ROW_TITLES.put(PatchFamily.SAVE_DOWNLOADS, "Save downloaded files");
        ROW_TITLES.put(PatchFamily.DISABLE_ANALYTICS, "Stop usage reports");
        ROW_TITLES.put(PatchFamily.DISABLE_CALL_DEBUG, "Stop call diagnostics");
        ROW_TITLES.put(PatchFamily.DISABLE_DRAFT_PREVIEWS, "No previews before sending");
        ROW_TITLES.put(PatchFamily.GALLERY_CAMERA_ON_TAP, "Camera only on tap");
        ROW_TITLES.put(PatchFamily.OPEN_EXTERNAL_LINKS, "Open links externally");
        ROW_TITLES.put(PatchFamily.STRIP_LINK_TRACKING, "Remove link tracking tags");
        ROW_TITLES.put(PatchFamily.DISABLE_UPDATE_CHECKS, "Turn off Telegram's update checks");
        ROW_TITLES.put(PatchFamily.REPAIR_FIREBASE_PUSH, "Repair Firebase push registration");
        ROW_TITLES.put(PatchFamily.UNIFIED_PUSH, "UnifiedPush notifications");
        ROW_TITLES.put(PatchFamily.TEST_SERVER_SIGN_IN, "Test server sign-in");
        ROW_TITLES.put(PatchFamily.BOT_TOKEN_SIGN_IN, "Bot token sign-in");
        ROW_TITLES.put(PatchFamily.SUPPRESS_SCREENSHOT_NOTIFICATION, "Suppress screenshot notification");
        ROW_TITLES.put(PatchFamily.BYPASS_CHANNEL_RESTRICTIONS, "Bypass channel restrictions");
        ROW_TITLES.put(PatchFamily.BYPASS_INTEGRITY_CHECK, "Bypass integrity check");
        ROW_TITLES.put(PatchFamily.AUTO_FORWARDING, "Auto-forwarding rules");
        ROW_TITLES.put(PatchFamily.CROP_GUARD, "Never send an uncropped photo");
        ROW_TITLES.put(PatchFamily.CAPTION_ORDER, "Keep captions with their photos");
        ROW_TITLES.put(PatchFamily.PROXY_MENU, "Proxy in the chat list menu");
        ROW_TITLES.put(PatchFamily.FREE_PROXIES, "Free proxies");
        ROW_TITLES.put(PatchFamily.MY_MESSAGES, "My messages");
        ROW_TITLES.put(PatchFamily.TEXT_DIRECTION, "Text direction");
        ROW_TITLES.put(PatchFamily.LYRICS, "Lyrics in the music player");
        ROW_TITLES.put(PatchFamily.CHAT_PREVIEW_BUTTONS, "Buttons in chat previews");
    }

    /** The sections every build has, in the order they're drawn. */
    private static final List<String> EVERY_BUILD = Arrays.asList(
            "Links", "Updates", "Ways in", "Pause", "Settings backup", "Diagnostics", "About");

    /** The outside translate's own preference file, where the service and its key are kept. */
    private static final String TRANSLATE_FILE = "hushtelegram_outside_translate";

    @After
    public void restore() {
        PatchFamily.inBuildForTests = null;
        PatchFamily.staysWhilePausedForTests = null;
        PatchFamily.capabilitiesForTests = null;
        PauseForTests.resume();
        BaseSettings.SAFE_MODE.resetToDefault();
    }

    @Test
    public void everyRowHasATitleAndLightText() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertReadable(rowsOf(controller));
        }
    }

    /**
     * A test JVM has no patched status flags, so the test above sees only the rows every build
     * has. This one draws the screen with every patch in.
     */
    @Test
    public void withEveryPatchInEveryRowIsReadableAndNoneCallsAPausedTelegramUnpatched() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        // Every family in this build has a switch, so none has a staysWhilePaused of its own and
        // the row this test looks for would never be drawn for real. staysWhilePausedForTests
        // substitutes one, so the row and its wiring to the summary stay covered.
        PatchFamily.staysWhilePausedForTests = Collections.singletonMap(PatchFamily.HIDE_ADS,
                "the sponsored message cache cleared when you patched");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = rowsOf(controller);
            assertReadable(rows);

            Set<String> switchKeys = new HashSet<>();
            for (PatchFamily family : PatchFamily.values()) {
                for (BooleanSetting setting : family.switches) switchKeys.add(setting.key);
            }
            // The settings entry's own switches are Pause's to turn off too.
            for (BooleanSetting setting : PatchFamily.ENTRY_SWITCHES) switchKeys.add(setting.key);
            // The picture behind the lists takes Android 13, so its switch isn't drawn below it.
            if (!ListBackground.supported()) switchKeys.remove(Settings.LIST_BACKGROUND.key);
            Set<String> shown = new HashSet<>();
            Preference stays = null;
            for (Preference row : rows) {
                String text = row.getTitle() + " " + row.getSummary();
                assertFalse("\"" + text + "\" says a paused Telegram is unpatched", UNPATCHED.matcher(text).find());
                if (row instanceof SwitchPreference && switchKeys.contains(row.getKey())) shown.add(row.getKey());
                if (HushTelegramPreferenceFragment.STAYS_WHILE_PAUSED.contentEquals(row.getTitle())) stays = row;
            }
            assertEquals("a switch Pause turns off is missing from the screen", switchKeys, shown);
            assertNotNull("nothing on the screen says what Pause can't reach", stays);
            assertEquals("Pause", stays.getParent().getTitle());
            assertEquals(PatchFamily.staysWhilePausedSummary(EnumSet.allOf(PatchFamily.class)),
                    String.valueOf(stays.getSummary()));

            // Pause covers runtime features and explicitly keeps debugging available.
            int pause = indexOfKey(rows, BaseSettings.PAUSED.key);
            assertTrue("the Pause row is missing", pause >= 0);
            for (String key : switchKeys) {
                assertTrue(key + " is drawn below the Pause row", indexOfKey(rows, key) < pause);
            }
            assertTrue("Debug logging is drawn above the Pause row", indexOfKey(rows, BaseSettings.DEBUG.key) > pause);
            assertTrue(String.valueOf(rows.get(pause).getSummary()),
                    String.valueOf(rows.get(pause).getSummary()).contains("every switch except Debug logging acts as if it were off. Your choices stay saved. Edits made when you patched stay in"));
        }
    }

    /**
     * Each patch's row is on the screen only when the patch is in the build: alone, with every
     * other patch, and not at all. A section with nothing of its build to show isn't drawn, and the
     * sections every build needs always are.
     */
    @Test
    public void theFeatureRowsAreThePatchesInThisBuild() throws Exception {
        List<Set<PatchFamily>> builds = new ArrayList<>();
        builds.add(EnumSet.noneOf(PatchFamily.class));
        for (PatchFamily family : PatchFamily.values()) builds.add(EnumSet.of(family));
        builds.add(EnumSet.allOf(PatchFamily.class));
        assertEquals("every patch needs its row here", EnumSet.allOf(PatchFamily.class), ROW_TITLES.keySet());

        List<String> wrong = new ArrayList<>();
        for (Set<PatchFamily> build : builds) {
            PatchFamily.inBuildForTests = build;
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                List<Preference> rows = new ArrayList<>();
                collect(page.getPreferenceScreen(), rows);
                Set<String> titles = new HashSet<>();
                for (Preference row : rows) titles.add(String.valueOf(row.getTitle()));
                for (Map.Entry<PatchFamily, String> row : ROW_TITLES.entrySet()) {
                    if (build.contains(row.getKey()) != titles.contains(row.getValue())) {
                        wrong.add(build + ": " + row.getValue() + (build.contains(row.getKey()) ? " is missing" : " is shown"));
                    }
                }
                for (PatchFamily family : PatchFamily.values()) {
                    for (BooleanSetting setting : family.switches) {
                        boolean drawn = page.findPreference(setting.key) != null;
                        // Ghost mode exceptions are picked from Hide picked chats' list and long press menu,
                        // and Delete for them keeps its copy on Keep deleted messages' list. The picture
                        // behind the lists takes Android 13. The ignore list is filled from a profile's
                        // menu, which only Show user and chat IDs adds to.
                        boolean expected = build.contains(family)
                                && (setting != Settings.IGNORE_LIST || build.contains(PatchFamily.SHOW_LOCAL_IDS))
                                && (setting != Settings.GHOST_CHATS && setting != Settings.FAKE_TYPING
                                        || build.contains(PatchFamily.HIDE_FOLDER_COUNTERS))
                                && (setting != Settings.MESSAGE_MENU_DELETE_FOR_THEM
                                        || build.contains(PatchFamily.KEEP_DELETED_MESSAGES))
                                && (setting != Settings.LIST_BACKGROUND || ListBackground.supported());
                        if (drawn != expected) wrong.add(build + ": " + setting.key + (drawn ? " is drawn" : " isn't drawn"));
                    }
                }

                List<String> sections = sections(page);
                // A page for each Manager category group this build has a switch in, then the pages every build has.
                Set<String> holding = new HashSet<>();
                for (PatchFamily family : build) holding.add(pageOf(family));
                List<String> expected = new ArrayList<>();
                for (String title : ManagerCategories.PAGE_ORDER) if (holding.contains(title)) expected.add(title);
                expected.addAll(EVERY_BUILD);
                if (!expected.equals(sections)) wrong.add(build + ": sections " + sections);
            }
        }
        assertEquals(Collections.emptyList(), wrong);
    }

    /** Each patch's row says what it does, in Telegram's own words. */
    @Test
    public void eachPatchsRowSaysWhatItDoes() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertEquals("Hide ads", String.valueOf(page.findPreference(Settings.HIDE_ADS.key).getTitle()));
            assertEquals("Removes sponsored messages in channels, sponsored accounts in search and ads in videos. "
                    + "They're never loaded, so none count as seen.",
                    String.valueOf(page.findPreference(Settings.HIDE_ADS.key).getSummary()));
            assertEquals("Hide Stories", String.valueOf(page.findPreference(Settings.HIDE_STORIES.key).getTitle()));
            assertEquals("Removes the story bar above your chats, the rings around profile pictures and the Post Story"
                    + " button. Profile stories and archives stay.",
                    String.valueOf(page.findPreference(Settings.HIDE_STORIES.key).getSummary()));
            assertEquals("Only stories from chats you're in",
                    String.valueOf(page.findPreference(Settings.STORIES_JOINED_ONLY.key).getTitle()));
            assertEquals("Channels and groups you haven't joined, like one you only opened from a link, stay out of the "
                    + "story bar above your chats. Their profiles still show their stories.",
                    String.valueOf(page.findPreference(Settings.STORIES_JOINED_ONLY.key).getSummary()));
            // Telegram fills the story bar its own way until someone turns this switch on.
            assertFalse(Settings.STORIES_JOINED_ONLY.key,
                    ((SwitchPreference) page.findPreference(Settings.STORIES_JOINED_ONLY.key)).isChecked());
            assertEquals("Hide promotional banners", String.valueOf(page.findPreference(Settings.HIDE_PROMOTIONAL_BANNERS.key).getTitle()));
            assertEquals("Hides the Premium, birthday and low Stars balance banners above your chat list. Account "
                    + "security notices and other suggestions still show.",
                    String.valueOf(page.findPreference(Settings.HIDE_PROMOTIONAL_BANNERS.key).getSummary()));
            assertEquals("Hide sponsored proxy channel", String.valueOf(page.findPreference(Settings.HIDE_SPONSORED_PROXY.key).getTitle()));
            assertEquals("Hides the sponsored channel a proxy adds to your chat list and folders. Your proxy settings "
                    + "aren't touched.",
                    String.valueOf(page.findPreference(Settings.HIDE_SPONSORED_PROXY.key).getSummary()));
            assertEquals("Stop usage reports", String.valueOf(page.findPreference(Settings.DISABLE_ANALYTICS.key).getTitle()));
            assertEquals("Stops usage reports to Telegram, like how long you read each channel post and what you tap "
                    + "on Premium screens. Messages and calls work as before.",
                    String.valueOf(page.findPreference(Settings.DISABLE_ANALYTICS.key).getSummary()));
            assertEquals("Ghost mode", String.valueOf(page.findPreference(Settings.GHOST_MODE.key).getTitle()));
            assertEquals("Read chats and watch stories without anyone being told. Sending a message in a chat still "
                    + "marks it read, and your other devices keep showing it unread.",
                    String.valueOf(page.findPreference(Settings.GHOST_MODE.key).getSummary()));
            assertEquals("No read receipts", String.valueOf(page.findPreference(Settings.GHOST_READS.key).getTitle()));
            assertEquals("Messages you read stay unread for the people who sent them, in private chats, groups and "
                    + "secret chats, and voice messages you play stay unplayed. Works with Ghost mode on.",
                    String.valueOf(page.findPreference(Settings.GHOST_READS.key).getSummary()));
            assertEquals("View stories anonymously", String.valueOf(page.findPreference(Settings.GHOST_STORIES.key).getTitle()));
            assertEquals("Stories you watch don't add you to their viewer list. Works with Ghost mode on.",
                    String.valueOf(page.findPreference(Settings.GHOST_STORIES.key).getSummary()));
            assertEquals("Hide typing", String.valueOf(page.findPreference(Settings.GHOST_TYPING.key).getTitle()));
            assertEquals("Other people don't see that you're typing, recording or sending a file. Works with Ghost mode on.",
                    String.valueOf(page.findPreference(Settings.GHOST_TYPING.key).getSummary()));
            assertEquals("Hide online status", String.valueOf(page.findPreference(Settings.GHOST_ONLINE.key).getTitle()));
            assertEquals("Telegram isn't told that you're online while you use it. Going offline still goes out. "
                    + "Works with Ghost mode on.", String.valueOf(page.findPreference(Settings.GHOST_ONLINE.key).getSummary()));
            assertFalse(Settings.GHOST_TYPING.key, ((SwitchPreference) page.findPreference(Settings.GHOST_TYPING.key)).isChecked());
            assertFalse(Settings.GHOST_ONLINE.key, ((SwitchPreference) page.findPreference(Settings.GHOST_ONLINE.key)).isChecked());
            assertEquals("Ghost mode button", String.valueOf(page.findPreference(Settings.GHOST_BUTTON.key).getTitle()));
            assertEquals("A ghost at the top of the chat list turns Ghost mode on and off with a tap. It's filled while "
                    + "Ghost mode is on.", String.valueOf(page.findPreference(Settings.GHOST_BUTTON.key).getSummary()));
            // The chat list's top bar stays as Telegram made it until the button is asked for.
            assertFalse(Settings.GHOST_BUTTON.key, ((SwitchPreference) page.findPreference(Settings.GHOST_BUTTON.key)).isChecked());
            assertEquals("Read after you reply", String.valueOf(page.findPreference(Settings.GHOST_READ_AFTER_SEND.key).getTitle()));
            assertEquals("When you send a message in a chat, the read receipt Ghost mode held back there goes out too, so "
                    + "your other devices stop showing it unread. Works with Ghost mode and No read receipts on.",
                    String.valueOf(page.findPreference(Settings.GHOST_READ_AFTER_SEND.key).getSummary()));
            assertEquals("Read receipts button", String.valueOf(page.findPreference(Settings.GHOST_READS_BUTTON.key).getTitle()));
            assertEquals("A double check at the top of the chat list sends the read receipts Ghost mode is holding for "
                    + "the account you're on, from chats read since Telegram last started. Send read receipts in a chat's "
                    + "menu sends just that chat's. Shows with Ghost mode and No read receipts on.", String.valueOf(page.findPreference(Settings.GHOST_READS_BUTTON.key).getSummary()));
            assertEquals("Ghost mode exceptions", String.valueOf(page.findPreference(Settings.GHOST_CHATS.key).getTitle()));
            assertEquals("The chats you pick work the other way around. While Ghost mode is on they act as usual, and "
                    + "while it's off the Ghost mode switches above apply there. Long press chats in the chat list and "
                    + "use the three dots to add them. Online status follows Ghost mode everywhere.",
                    String.valueOf(page.findPreference(Settings.GHOST_CHATS.key).getSummary()));
            assertEquals("Fake typing", String.valueOf(page.findPreference(Settings.FAKE_TYPING.key).getTitle()));
            assertEquals("Adds Fake typing to the three dots menu when you long press chats in the chat list. The chats "
                    + "you pick show you typing for 10 minutes, or until you pick them again, even with Ghost mode on.",
                    String.valueOf(page.findPreference(Settings.FAKE_TYPING.key).getSummary()));
            assertEquals("Instant lock", String.valueOf(page.findPreference(Settings.INSTANT_LOCK.key).getTitle()));
            assertEquals("With a Telegram passcode set, Telegram locks a second or two after you leave it instead of "
                    + "waiting for Auto-lock. Turning this off brings your Auto-lock time back.",
                    String.valueOf(page.findPreference(Settings.INSTANT_LOCK.key).getSummary()));
            assertFalse(Settings.INSTANT_LOCK.key, ((SwitchPreference) page.findPreference(Settings.INSTANT_LOCK.key)).isChecked());
            assertEquals("Don't notify contacts", String.valueOf(page.findPreference(Settings.QUIET_SIGN_UP.key).getTitle()));
            assertEquals("When you sign up a phone number that's new to Telegram, people who have it saved aren't told "
                    + "you joined. Accounts that already exist aren't affected.",
                    String.valueOf(page.findPreference(Settings.QUIET_SIGN_UP.key).getSummary()));
            assertFalse(Settings.QUIET_SIGN_UP.key, ((SwitchPreference) page.findPreference(Settings.QUIET_SIGN_UP.key)).isChecked());
            // Held reads stay held until one of the two ways out is asked for.
            assertFalse(Settings.GHOST_READ_AFTER_SEND.key,
                    ((SwitchPreference) page.findPreference(Settings.GHOST_READ_AFTER_SEND.key)).isChecked());
            assertFalse(Settings.GHOST_READS_BUTTON.key,
                    ((SwitchPreference) page.findPreference(Settings.GHOST_READS_BUTTON.key)).isChecked());
            // Receipts go out as usual until Ghost mode itself is turned on; its two parts start on under it.
            assertFalse(Settings.GHOST_MODE.key, ((SwitchPreference) page.findPreference(Settings.GHOST_MODE.key)).isChecked());
            assertTrue(Settings.GHOST_READS.key, ((SwitchPreference) page.findPreference(Settings.GHOST_READS.key)).isChecked());
            assertTrue(Settings.GHOST_STORIES.key, ((SwitchPreference) page.findPreference(Settings.GHOST_STORIES.key)).isChecked());
            assertEquals("Turn off Telegram's update checks", String.valueOf(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key).getTitle()));
            assertEquals("Telegram stops offering updates from telegram.org. Those can't install over this patched "
                    + "build, so patch each new version in Morphe Manager instead.",
                    String.valueOf(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key).getSummary()));
            assertEquals("Stop pull to next channel", String.valueOf(page.findPreference(Settings.DISABLE_CHANNEL_PULL.key).getTitle()));
            assertEquals("Pulling up at the bottom of a channel only scrolls. Open the next channel from your chat list.",
                    String.valueOf(page.findPreference(Settings.DISABLE_CHANNEL_PULL.key).getSummary()));
            assertEquals("Stop pull to next topic", String.valueOf(page.findPreference(Settings.DISABLE_TOPIC_PULL.key).getTitle()));
            assertEquals("Pulling up at the bottom of a forum topic only scrolls. Open the next topic from the topic "
                    + "list.",
                    String.valueOf(page.findPreference(Settings.DISABLE_TOPIC_PULL.key).getSummary()));
            // Topic pulls keep Telegram's behavior until someone turns their own switch on.
            assertFalse(Settings.DISABLE_TOPIC_PULL.key,
                    ((SwitchPreference) page.findPreference(Settings.DISABLE_TOPIC_PULL.key)).isChecked());
            assertEquals("Show where a profile photo is stored", String.valueOf(page.findPreference(Settings.PROFILE_DATA_CENTER.key).getTitle()));
            assertEquals("A profile's menu also shows which of Telegram's five data centers (its server locations) "
                    + "stores the profile photo. No photo, no number.",
                    String.valueOf(page.findPreference(Settings.PROFILE_DATA_CENTER.key).getSummary()));
            // The data center row stays out of profile menus until its own switch is turned on.
            assertFalse(Settings.PROFILE_DATA_CENTER.key,
                    ((SwitchPreference) page.findPreference(Settings.PROFILE_DATA_CENTER.key)).isChecked());
            assertEquals("Repair Firebase push registration", String.valueOf(page.findPreference(Settings.REPAIR_FIREBASE_PUSH.key).getTitle()));
            assertEquals("Tries to help this patched Telegram sign up for push notifications with Firebase, Google's "
                    + "notification service, using Telegram's original certificate. Notification permission and "
                    + "battery settings still apply. A change here applies after Telegram restarts.",
                    String.valueOf(page.findPreference(Settings.REPAIR_FIREBASE_PUSH.key).getSummary()));
            assertEquals("Keep the Keep-Alive Service running", String.valueOf(page.findPreference(Settings.KEEP_ALIVE_RUNNING.key).getTitle()));
            assertEquals("Android stops Telegram's Keep-Alive Service soon after you leave the app, so messages wait "
                    + "until you open it again. With this on, the service shows a quiet notification and keeps running. "
                    + "It only does something while Keep-Alive Service is on in Telegram's own Settings > Notifications, "
                    + "under Other.",
                    String.valueOf(page.findPreference(Settings.KEEP_ALIVE_RUNNING.key).getSummary()));
            assertEquals("UnifiedPush notifications",String.valueOf(page.findPreference(Settings.UNIFIED_PUSH.key).getTitle()));
            assertEquals("For phones where Firebase notifications don't arrive. Telegram signs up an address from a "
                    + "UnifiedPush app like ntfy, and Telegram's servers call it to wake Telegram when something "
                    + "arrives. The messages still come from Telegram itself. It also turns on Telegram's own Keep-Alive "
                    + "Service and Background Connection, unless you've set either one yourself. Turned off, Telegram "
                    + "goes back to Firebase the next time it starts.",
                    String.valueOf(page.findPreference(Settings.UNIFIED_PUSH.key).getSummary()));
            // Telegram keeps signing up with Firebase until the switch is turned on.
            assertFalse(Settings.UNIFIED_PUSH.key,
                    ((SwitchPreference) page.findPreference(Settings.UNIFIED_PUSH.key)).isChecked());
            // With no UnifiedPush app installed, the row under it says what to install.
            assertEquals("Push app", String.valueOf(page.findPreference(UnifiedPushPicker.KEY).getTitle()));
            assertEquals("Install a UnifiedPush app like ntfy, then come back here.",
                    String.valueOf(page.findPreference(UnifiedPushPicker.KEY).getSummary()));
            assertEquals("Open links externally", String.valueOf(page.findPreference(Settings.OPEN_EXTERNAL_LINKS.key).getTitle()));
            assertEquals("Opens normal web links in your browser. Telegram links, sign-in and payment pages keep "
                    + "working the way they did.",
                    String.valueOf(page.findPreference(Settings.OPEN_EXTERNAL_LINKS.key).getSummary()));
            assertEquals("Remove link tracking tags", String.valueOf(page.findPreference(Settings.STRIP_LINK_TRACKING.key).getTitle()));
            assertEquals("Removes tracking tags like utm_source, gclid and fbclid from links you open or share. A link"
                    + " with any other tag is left unchanged.",
                    String.valueOf(page.findPreference(Settings.STRIP_LINK_TRACKING.key).getSummary()));
            // Browser routing is on as shipped; optional tracking cleaning has its own off default.
            for (BooleanSetting setting : Arrays.asList(Settings.HIDE_ADS, Settings.DISABLE_ANALYTICS,
                    Settings.DISABLE_UPDATE_CHECKS, Settings.HIDE_PROMOTIONAL_BANNERS, Settings.HIDE_SPONSORED_PROXY,
                    Settings.HIDE_POPULAR_APPS, Settings.OPEN_EXTERNAL_LINKS, Settings.DISABLE_CHANNEL_PULL,
                    Settings.REPAIR_FIREBASE_PUSH, Settings.KEEP_ALIVE_RUNNING)) {
                assertTrue(setting.key, ((SwitchPreference) page.findPreference(setting.key)).isChecked());
            }
            assertFalse(Settings.STRIP_LINK_TRACKING.key,
                    ((SwitchPreference) page.findPreference(Settings.STRIP_LINK_TRACKING.key)).isChecked());
            assertEquals("No automatic sign-in on Telegram's sites",
                    String.valueOf(page.findPreference(Settings.SKIP_AUTOLOGIN.key).getTitle()));
            assertEquals("Telegram adds a sign-in token for your account to links to some of its own websites. With this "
                    + "on, those links open without it, and you can sign in there yourself.",
                    String.valueOf(page.findPreference(Settings.SKIP_AUTOLOGIN.key).getSummary()));
            // Telegram's sites keep signing you in until someone turns the switch on.
            assertFalse(Settings.SKIP_AUTOLOGIN.key,
                    ((SwitchPreference) page.findPreference(Settings.SKIP_AUTOLOGIN.key)).isChecked());
            assertEquals("Keep your location from Mini Apps",
                    String.valueOf(page.findPreference(Settings.MINI_APP_LOCATION_OFF.key).getTitle()));
            assertEquals("Mini Apps are told your phone's location isn't available, and web pages opened in Telegram "
                    + "are refused it. A page that already had it keeps it until you close it. Sites can still guess "
                    + "a rough area from your connection. Sending your location in a chat works as before.",
                    String.valueOf(page.findPreference(Settings.MINI_APP_LOCATION_OFF.key).getSummary()));
            // Mini Apps keep getting the location Telegram gives them until someone turns the switch on.
            assertFalse(Settings.MINI_APP_LOCATION_OFF.key,
                    ((SwitchPreference) page.findPreference(Settings.MINI_APP_LOCATION_OFF.key)).isChecked());
            // Open links without asking sits right under it, off until turned on (#154).
            SwitchPreference skipQuestion = (SwitchPreference) page.findPreference(Settings.SKIP_LINK_CONFIRM.key);
            assertEquals("Open links without asking", String.valueOf(skipQuestion.getTitle()));
            assertEquals("A link hidden behind text, or a bot's link button, opens on the first tap without Telegram's Open Link "
                    + "question. An address that could pass for another site still asks first. Open links externally still "
                    + "decides where it opens.", String.valueOf(skipQuestion.getSummary()));
            assertFalse(Settings.SKIP_LINK_CONFIRM.key, skipQuestion.isChecked());
            assertEquals(page.findPreference(Settings.MINI_APP_LOCATION_OFF.key).getOrder() + 1, skipQuestion.getOrder());
            assertEquals("No previews before sending", String.valueOf(page.findPreference(Settings.DISABLE_DRAFT_PREVIEWS.key).getTitle()));
            assertEquals("Telegram doesn't look up link previews for messages you haven't sent yet, including shares, "
                    + "polls, story links and bots. Sent messages still get one.",
                    String.valueOf(page.findPreference(Settings.DISABLE_DRAFT_PREVIEWS.key).getSummary()));
            // Draft previews keep Telegram's behavior until someone turns the switch on.
            assertFalse(Settings.DISABLE_DRAFT_PREVIEWS.key,
                    ((SwitchPreference) page.findPreference(Settings.DISABLE_DRAFT_PREVIEWS.key)).isChecked());
            assertEquals("Keep drafts on this phone", String.valueOf(page.findPreference(Settings.LOCAL_DRAFTS.key).getTitle()));
            assertEquals("A message you start but don't send stays on this phone and stops syncing to your other devices. "
                    + "Clearing a draft still clears it there. This covers every account in this Telegram app.",
                    String.valueOf(page.findPreference(Settings.LOCAL_DRAFTS.key).getSummary()));
            // Drafts keep syncing the way Telegram's do until someone turns the switch on.
            assertFalse(Settings.LOCAL_DRAFTS.key,
                    ((SwitchPreference) page.findPreference(Settings.LOCAL_DRAFTS.key)).isChecked());
            assertEquals("Keep searches on this phone", String.valueOf(page.findPreference(Settings.LOCAL_SEARCH.key).getTitle()));
            assertEquals("What you type in the main search isn't sent to Telegram, except in the Posts tab. The Chats tab "
                    + "finds your chats and contacts on this phone, plus recent searches, but not messages or public "
                    + "accounts. Channels, Apps, the media tabs and chat or date filters don't search for typed text. "
                    + "Search inside a chat still goes to Telegram.",
                    String.valueOf(page.findPreference(Settings.LOCAL_SEARCH.key).getSummary()));
            // Search keeps asking Telegram's server until someone turns the switch on.
            assertFalse(Settings.LOCAL_SEARCH.key,
                    ((SwitchPreference) page.findPreference(Settings.LOCAL_SEARCH.key)).isChecked());
            assertEquals("Fix link previews", String.valueOf(page.findPreference(Settings.LINK_PREVIEW_RULES.key).getTitle()));
            assertEquals("When you send a link to a site in your rules, its preview comes from the other site the rule "
                    + "names, like fixupx.com for x.com. Your message keeps the link you typed.",
                    String.valueOf(page.findPreference(Settings.LINK_PREVIEW_RULES.key).getSummary()));
            // Previews come from the linked site itself until someone turns the switch on.
            assertFalse(Settings.LINK_PREVIEW_RULES.key,
                    ((SwitchPreference) page.findPreference(Settings.LINK_PREVIEW_RULES.key)).isChecked());
            assertEquals("Link preview rules", String.valueOf(page.findPreference(LinkPreviewRulesEditor.KEY).getTitle()));
            assertEquals("Rules: 14. Fix link previews follows these for the links you send.",
                    String.valueOf(page.findPreference(LinkPreviewRulesEditor.KEY).getSummary()));
            assertEquals("Camera only on tap", String.valueOf(page.findPreference(Settings.GALLERY_CAMERA_ON_TAP.key).getTitle()));
            assertEquals("Opening the attachment gallery doesn't start the camera or ask for camera access. Tap the "
                    + "camera tile to start it.",
                    String.valueOf(page.findPreference(Settings.GALLERY_CAMERA_ON_TAP.key).getSummary()));
            // The gallery's camera starts as Telegram's does until someone turns the switch on.
            assertFalse(Settings.GALLERY_CAMERA_ON_TAP.key,
                    ((SwitchPreference) page.findPreference(Settings.GALLERY_CAMERA_ON_TAP.key)).isChecked());
            assertEquals("Hide popular apps", String.valueOf(page.findPreference(Settings.HIDE_POPULAR_APPS.key).getTitle()));
            assertEquals("Hides the Popular apps list on the Apps tab of search, and doesn't ask Telegram for it. Apps"
                    + " you've opened and other results stay.",
                    String.valueOf(page.findPreference(Settings.HIDE_POPULAR_APPS.key).getSummary()));
            assertEquals("Search only my chats", String.valueOf(page.findPreference(Settings.SEARCH_ONLY_MY_CHATS.key).getTitle()));
            assertEquals("Search finds your chats, contacts and messages from chats you're in, and nothing public. The "
                    + "Channels, Apps and Posts tabs go away, and a hashtag's public posts don't load.",
                    String.valueOf(page.findPreference(Settings.SEARCH_ONLY_MY_CHATS.key).getSummary()));
            // Search keeps its public tabs and lookups until someone turns the switch on.
            assertFalse(Settings.SEARCH_ONLY_MY_CHATS.key,
                    ((SwitchPreference) page.findPreference(Settings.SEARCH_ONLY_MY_CHATS.key)).isChecked());
            assertEquals("Find names in styled letters", String.valueOf(page.findPreference(Settings.SEARCH_STYLED_NAMES.key).getTitle()));
            assertEquals("Searching your chats and contacts also finds names written in letters like 𝐁𝐨𝐥𝐝, 𝘐𝘵𝘢𝘭𝘪𝘤 or "
                    + "Ｗｉｄｅ when you type plain ones. Names still show as they're written and numbers aren't changed. "
                    + "A name found this way isn't highlighted.",
                    String.valueOf(page.findPreference(Settings.SEARCH_STYLED_NAMES.key).getSummary()));
            // Search matches names as Telegram does until someone turns the switch on.
            assertFalse(Settings.SEARCH_STYLED_NAMES.key,
                    ((SwitchPreference) page.findPreference(Settings.SEARCH_STYLED_NAMES.key)).isChecked());
            assertEquals("Block new channels and groups", String.valueOf(page.findPreference(Settings.BLOCK_NEW_CHATS.key).getTitle()));
            assertEquals("Stops joining channels and groups, from search, a link or a shared folder, and opening ones "
                    + "you aren't in. Chats you're already in stay. To keep this on, also turn on Lock HushTelegram settings.",
                    String.valueOf(page.findPreference(Settings.BLOCK_NEW_CHATS.key).getSummary()));
            // New channels and groups open and join as Telegram's do until a parent turns the block on.
            assertFalse(Settings.BLOCK_NEW_CHATS.key,
                    ((SwitchPreference) page.findPreference(Settings.BLOCK_NEW_CHATS.key)).isChecked());
            assertEquals("When your chat list is short, Telegram lists your contacts below it. This hides that list "
                    + "and its heading. Chats, folders and search stay.",
                    String.valueOf(page.findPreference(Settings.HIDE_CONTACTS_BLOCK.key).getSummary()));
            assertEquals("Empty private chats stop suggesting a sticker to say hello. Their other text and notices, "
                    + "and the sticker picker, stay.",
                    String.valueOf(page.findPreference(Settings.HIDE_GREETING_STICKERS.key).getSummary()));
            // Contact suggestions and greeting stickers stay as Telegram shows them until someone turns their switch on.
            assertFalse(Settings.HIDE_CONTACTS_BLOCK.key, ((SwitchPreference) page.findPreference(Settings.HIDE_CONTACTS_BLOCK.key)).isChecked());
            assertFalse(Settings.HIDE_GREETING_STICKERS.key, ((SwitchPreference) page.findPreference(Settings.HIDE_GREETING_STICKERS.key)).isChecked());
            assertEquals("No swipe actions on chats", String.valueOf(page.findPreference(Settings.DISABLE_CHAT_SWIPE.key).getTitle()));
            assertEquals("Swiping a chat in your list no longer archives, mutes, pins, deletes or marks it read. Press"
                    + " and hold still offers every action.",
                    String.valueOf(page.findPreference(Settings.DISABLE_CHAT_SWIPE.key).getSummary()));
            // Chat rows swipe as Telegram's do until someone turns the switch on.
            assertFalse(Settings.DISABLE_CHAT_SWIPE.key,
                    ((SwitchPreference) page.findPreference(Settings.DISABLE_CHAT_SWIPE.key)).isChecked());
            assertEquals("Quiet contacts prompts", String.valueOf(page.findPreference(Settings.QUIET_CONTACTS_NAG.key).getTitle()));
            assertEquals("After you say no to contacts access, the Contacts tab stops asking again and its warning "
                    + "badge goes away.",
                    String.valueOf(page.findPreference(Settings.QUIET_CONTACTS_NAG.key).getSummary()));
            // Telegram asks once as before, so the switch ships on.
            assertTrue(Settings.QUIET_CONTACTS_NAG.key,
                    ((SwitchPreference) page.findPreference(Settings.QUIET_CONTACTS_NAG.key)).isChecked());
            assertEquals("New Year look all year", String.valueOf(page.findPreference(Settings.HOLIDAY_LOOK.key).getTitle()));
            assertEquals("Shows Telegram's Santa hat and New Year snow all year, not only around New Year. Snow falls "
                    + "on the chat list's top bar and on chat backgrounds once Wallpaper rotation is on under Power Saving, in Effects in Chats.",
                    String.valueOf(page.findPreference(Settings.HOLIDAY_LOOK.key).getSummary()));
            // Telegram keeps its own holiday dates until someone turns the switch on.
            assertFalse(Settings.HOLIDAY_LOOK.key,
                    ((SwitchPreference) page.findPreference(Settings.HOLIDAY_LOOK.key)).isChecked());
            assertEquals("Your own chat list title", String.valueOf(page.findPreference(Settings.CHAT_LIST_TITLE.key).getTitle()));
            assertEquals("Shows text of your choice in place of Telegram's name at the top of the chat list, in the title's "
                    + "own font and color. It stays on this phone. Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.CHAT_LIST_TITLE.key).getSummary()));
            // Telegram's own title stays until someone turns the switch on.
            assertFalse(Settings.CHAT_LIST_TITLE.key,
                    ((SwitchPreference) page.findPreference(Settings.CHAT_LIST_TITLE.key)).isChecked());
            assertEquals("Use system font", String.valueOf(page.findPreference(Settings.USE_SYSTEM_FONT.key).getTitle()));
            assertEquals("Bold, italic and code text use your phone's font instead of Telegram's built-in one. Restart"
                    + " Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.USE_SYSTEM_FONT.key).getSummary()));
            // Telegram's bundled fonts stay until someone turns the switch on.
            assertFalse(Settings.USE_SYSTEM_FONT.key,
                    ((SwitchPreference) page.findPreference(Settings.USE_SYSTEM_FONT.key)).isChecked());
            assertEquals("Font file", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.FONT_FILE_ROW).getTitle()));
            assertEquals("No font file yet. Tap to pick a .ttf or .otf file for all of Telegram's text.",
                    String.valueOf(page.findPreference(HushTelegramPreferenceFragment.FONT_FILE_ROW).getSummary()));
            assertEquals("AMOLED black", String.valueOf(page.findPreference(Settings.AMOLED_BLACK.key).getTitle()));
            assertEquals("Night and Dark themes use pure black screens. Message bubbles and menus keep their colors. "
                    + "Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.AMOLED_BLACK.key).getSummary()));
            // Telegram's own theme colors stay until someone turns the switch on.
            assertFalse(Settings.AMOLED_BLACK.key,
                    ((SwitchPreference) page.findPreference(Settings.AMOLED_BLACK.key)).isChecked());
            // Finding the list pages' colors takes Android 13, so this Android 11 phone gets neither
            // background row (theBackgroundPictureRowPicksDimsAndRemovesThePicture reads them on 13).
            assertNull(page.findPreference(Settings.LIST_BACKGROUND.key));
            assertNull(page.findPreference(HushTelegramPreferenceFragment.LIST_BACKGROUND_ROW));
            assertEquals("Hide translate bar", String.valueOf(page.findPreference(Settings.HIDE_TRANSLATE_BAR.key).getTitle()));
            assertEquals("Chats in another language stop showing the translate bar at the top. Translate moves to the "
                    + "chat's menu, and a chat you're translating keeps its bar.",
                    String.valueOf(page.findPreference(Settings.HIDE_TRANSLATE_BAR.key).getSummary()));
            // Telegram's translate bar stays until someone turns the switch on.
            assertFalse(Settings.HIDE_TRANSLATE_BAR.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_TRANSLATE_BAR.key)).isChecked());
            assertEquals("Hide pinned message bar", String.valueOf(page.findPreference(Settings.HIDE_PINNED_BAR.key).getTitle()));
            assertEquals("The bar under a chat's top bar that shows pinned messages is gone, along with its counter "
                    + "and list button. Messages stay pinned and nothing is marked as read.",
                    String.valueOf(page.findPreference(Settings.HIDE_PINNED_BAR.key).getSummary()));
            // The pinned message bar stays until someone turns its own switch on.
            assertFalse(Settings.HIDE_PINNED_BAR.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_PINNED_BAR.key)).isChecked());
            assertEquals("Always show translate bar",
                    String.valueOf(page.findPreference(Settings.ALWAYS_SHOW_TRANSLATE_BAR.key).getTitle()));
            assertEquals("Every chat gets the translate bar, even when Telegram doesn't spot another language. It needs "
                    + "Premium or an outside translation service, and Hide translate bar wins.",
                    String.valueOf(page.findPreference(Settings.ALWAYS_SHOW_TRANSLATE_BAR.key).getSummary()));
            // Telegram decides on the bar until someone turns this switch on.
            assertFalse(Settings.ALWAYS_SHOW_TRANSLATE_BAR.key,
                    ((SwitchPreference) page.findPreference(Settings.ALWAYS_SHOW_TRANSLATE_BAR.key)).isChecked());
            assertEquals("Exact numbers",String.valueOf(page.findPreference(Settings.EXACT_NUMBERS.key).getTitle()));
            assertEquals("Member, subscriber, view, reply and reaction counts show in full, like 12,345 instead of "
                    + "12.3K.",
                    String.valueOf(page.findPreference(Settings.EXACT_NUMBERS.key).getSummary()));
            // Counts stay short until the switch is turned on.
            assertFalse(Settings.EXACT_NUMBERS.key,
                    ((SwitchPreference) page.findPreference(Settings.EXACT_NUMBERS.key)).isChecked());
            assertEquals("Reveal spoilers", String.valueOf(page.findPreference(Settings.REVEAL_SPOILERS.key).getTitle()));
            assertEquals("Spoiler text, photos and videos show right away without a tap. View-once media, sensitive "
                    + "content and login codes stay covered.",
                    String.valueOf(page.findPreference(Settings.REVEAL_SPOILERS.key).getSummary()));
            // Spoilers stay covered until the switch is turned on.
            assertFalse(Settings.REVEAL_SPOILERS.key,
                    ((SwitchPreference) page.findPreference(Settings.REVEAL_SPOILERS.key)).isChecked());
            assertEquals("Show all spoilers and quotes", String.valueOf(page.findPreference(Settings.REVEAL_MENU.key).getTitle()));
            assertEquals("A chat's menu at the top gets Show all spoilers and Expand all quotes, for the messages loaded "
                    + "so far.",
                    String.valueOf(page.findPreference(Settings.REVEAL_MENU.key).getSummary()));
            assertEquals("Open quotes on search hits", String.valueOf(page.findPreference(Settings.SEARCH_OPENS_QUOTES.key).getTitle()));
            assertEquals("When a chat search lands on a match inside a collapsed quote, the quote opens so the "
                    + "highlighted match stays in view.",
                    String.valueOf(page.findPreference(Settings.SEARCH_OPENS_QUOTES.key).getSummary()));
            // The chat's menu and its search stay as Telegram has them until each switch is turned on.
            assertFalse(Settings.REVEAL_MENU.key, ((SwitchPreference) page.findPreference(Settings.REVEAL_MENU.key)).isChecked());
            assertFalse(Settings.SEARCH_OPENS_QUOTES.key, ((SwitchPreference) page.findPreference(Settings.SEARCH_OPENS_QUOTES.key)).isChecked());
            assertEquals("Show view-once and timed media unblurred", String.valueOf(page.findPreference(Settings.REVEAL_TIMED_MEDIA.key).getTitle()));
            assertEquals("View-once and self-destructing photos and videos show clearly in the chat, even with Reveal "
                    + "spoilers off. Tapping one still opens it the way Telegram does. Paid and sensitive media stay covered.",
                    String.valueOf(page.findPreference(Settings.REVEAL_TIMED_MEDIA.key).getSummary()));
            // The blur the sender's timer brings stays until this one is turned on (#82).
            assertFalse(Settings.REVEAL_TIMED_MEDIA.key, ((SwitchPreference) page.findPreference(Settings.REVEAL_TIMED_MEDIA.key)).isChecked());
            assertEquals("Hide keyboard on scroll", String.valueOf(page.findPreference(Settings.HIDE_KEYBOARD_ON_SCROLL.key).getTitle()));
            assertEquals("The keyboard closes when you start scrolling a chat. The emoji and sticker panel stays open.",
                    String.valueOf(page.findPreference(Settings.HIDE_KEYBOARD_ON_SCROLL.key).getSummary()));
            // The keyboard stays up on scroll until the switch is turned on.
            assertFalse(Settings.HIDE_KEYBOARD_ON_SCROLL.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_KEYBOARD_ON_SCROLL.key)).isChecked());
            assertEquals("Keep videos muted on volume keys", String.valueOf(page.findPreference(Settings.KEEP_VIDEOS_MUTED.key).getTitle()));
            assertEquals("Volume keys only change the volume. They no longer start the video or round video on screen "
                    + "with sound. Tap a video to hear it.",
                    String.valueOf(page.findPreference(Settings.KEEP_VIDEOS_MUTED.key).getSummary()));
            // The chat gets volume keys until the switch is turned on.
            assertFalse(Settings.KEEP_VIDEOS_MUTED.key,
                    ((SwitchPreference) page.findPreference(Settings.KEEP_VIDEOS_MUTED.key)).isChecked());
            assertEquals("Start videos without sound",
                    String.valueOf(page.findPreference(Settings.VIDEO_STARTS_SILENT.key).getTitle()));
            assertEquals("A video you open plays muted until you press a volume key. Round videos keep their sound.",
                    String.valueOf(page.findPreference(Settings.VIDEO_STARTS_SILENT.key).getSummary()));
            // Opened videos play with sound until the switch is turned on.
            assertFalse(Settings.VIDEO_STARTS_SILENT.key,
                    ((SwitchPreference) page.findPreference(Settings.VIDEO_STARTS_SILENT.key)).isChecked());
            assertEquals("Full screen videos turn either way",
                    String.valueOf(page.findPreference(Settings.VIDEO_EITHER_LANDSCAPE.key).getTitle()));
            assertEquals("After you tap full screen, a video follows your phone to either landscape side, even with "
                    + "auto-rotate off. Turning your phone upright doesn't end full screen. Tap the button to leave it.",
                    String.valueOf(page.findPreference(Settings.VIDEO_EITHER_LANDSCAPE.key).getSummary()));
            // Full screen keeps Telegram's one side until the switch is turned on.
            assertFalse(Settings.VIDEO_EITHER_LANDSCAPE.key,
                    ((SwitchPreference) page.findPreference(Settings.VIDEO_EITHER_LANDSCAPE.key)).isChecked());
            assertEquals("Turn videos only from the full screen button",
                    String.valueOf(page.findPreference(Settings.VIDEO_ONLY_FROM_BUTTON.key).getTitle()));
            assertEquals("An open video stays upright when you turn your phone. It goes landscape only when you tap "
                    + "full screen, and back only when you tap the button again.",
                    String.valueOf(page.findPreference(Settings.VIDEO_ONLY_FROM_BUTTON.key).getSummary()));
            // Videos follow the phone as Telegram has it until the switch is turned on.
            assertFalse(Settings.VIDEO_ONLY_FROM_BUTTON.key,
                    ((SwitchPreference) page.findPreference(Settings.VIDEO_ONLY_FROM_BUTTON.key)).isChecked());
            assertEquals("Audio track and subtitles", String.valueOf(page.findPreference(Settings.VIDEO_TRACKS.key).getTitle()));
            assertEquals("A video's settings menu gets Audio track when the video has more than one, and Subtitles when it "
                    + "has any. The subtitles you pick show over the video.",
                    String.valueOf(page.findPreference(Settings.VIDEO_TRACKS.key).getSummary()));
            // The video menu stays as Telegram has it until the switch is turned on.
            assertFalse(Settings.VIDEO_TRACKS.key, ((SwitchPreference) page.findPreference(Settings.VIDEO_TRACKS.key)).isChecked());
            assertEquals("Play videos in another app", String.valueOf(page.findPreference(Settings.EXTERNAL_PLAYER.key).getTitle()));
            assertEquals("Tapping a video in a chat opens it in a player app like VLC or MX Player. Videos that aren't "
                    + "downloaded stream as they play. Secret, view-once and protected videos stay in Telegram's player.",
                    String.valueOf(page.findPreference(Settings.EXTERNAL_PLAYER.key).getSummary()));
            // Videos open in Telegram's own viewer until the switch is turned on.
            assertFalse(Settings.EXTERNAL_PLAYER.key, ((SwitchPreference) page.findPreference(Settings.EXTERNAL_PLAYER.key)).isChecked());
            assertEquals("Swipe back on profiles", String.valueOf(page.findPreference(Settings.SWIPE_BACK_ON_PROFILES.key).getTitle()));
            assertEquals("Swiping right on a profile's photos or media tabs goes back, like the rest of the profile, "
                    + "instead of showing the previous photo or tab.",
                    String.valueOf(page.findPreference(Settings.SWIPE_BACK_ON_PROFILES.key).getSummary()));
            // The profile keeps its swipes until the switch is turned on.
            assertFalse(Settings.SWIPE_BACK_ON_PROFILES.key,
                    ((SwitchPreference) page.findPreference(Settings.SWIPE_BACK_ON_PROFILES.key)).isChecked());
            assertEquals("Hide phone number", String.valueOf(page.findPreference(Settings.HIDE_PHONE_NUMBER.key).getTitle()));
            assertEquals("Your own phone number shows as dots in Settings and your profile, which helps"
                    + " with screenshots. Others' numbers stay visible.",
                    String.valueOf(page.findPreference(Settings.HIDE_PHONE_NUMBER.key).getSummary()));
            // Your number shows until the switch is turned on.
            assertFalse(Settings.HIDE_PHONE_NUMBER.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_PHONE_NUMBER.key)).isChecked());
            assertEquals("Don't share my number by default",
                    String.valueOf(page.findPreference(Settings.SHARE_NUMBER_UNTICKED.key).getTitle()));
            assertEquals("When you add someone as a contact from their chat, Telegram ticks the box that shares your phone "
                    + "number with them. With this on, the box starts clear and your number goes only if you tick it.",
                    String.valueOf(page.findPreference(Settings.SHARE_NUMBER_UNTICKED.key).getSummary()));
            // The share box starts ticked the way Telegram's does until someone turns the switch on.
            assertFalse(Settings.SHARE_NUMBER_UNTICKED.key,
                    ((SwitchPreference) page.findPreference(Settings.SHARE_NUMBER_UNTICKED.key)).isChecked());
            assertEquals("Message times with seconds", String.valueOf(page.findPreference(Settings.MESSAGE_SECONDS.key).getTitle()));
            assertEquals("Each message's time includes seconds, like 9:41:27 PM, so messages sent close together are "
                    + "easy to tell apart.",
                    String.valueOf(page.findPreference(Settings.MESSAGE_SECONDS.key).getSummary()));
            // Message times keep Telegram's format until the switch is turned on.
            assertFalse(Settings.MESSAGE_SECONDS.key,
                    ((SwitchPreference) page.findPreference(Settings.MESSAGE_SECONDS.key)).isChecked());
            assertEquals("Allow chat blur on slower phones", String.valueOf(page.findPreference(Settings.ALLOW_CHAT_BLUR.key).getTitle()));
            assertEquals("Telegram only blurs chat headers and panels on fast phones. This lets any phone do it, once "
                    + "Blur in chat is on under Power saving.",
                    String.valueOf(page.findPreference(Settings.ALLOW_CHAT_BLUR.key).getSummary()));
            // Telegram rates the phone until the switch is turned on.
            assertFalse(Settings.ALLOW_CHAT_BLUR.key,
                    ((SwitchPreference) page.findPreference(Settings.ALLOW_CHAT_BLUR.key)).isChecked());
            assertEquals("Play voice messages one at a time", String.valueOf(page.findPreference(Settings.VOICE_ONE_AT_A_TIME.key).getTitle()));
            assertEquals("When a voice or video message ends, the next one doesn't start by itself.",
                    String.valueOf(page.findPreference(Settings.VOICE_ONE_AT_A_TIME.key).getSummary()));
            // Telegram plays the next voice message until the switch is turned on.
            assertFalse(Settings.VOICE_ONE_AT_A_TIME.key,
                    ((SwitchPreference) page.findPreference(Settings.VOICE_ONE_AT_A_TIME.key)).isChecked());
            assertEquals("Keep voice messages quiet while locked", String.valueOf(page.findPreference(Settings.LOCKED_VOICE_GUARD.key).getTitle()));
            assertEquals("While your phone is locked, voice and round video messages don't start, resume or skip to the next one, "
                            + "whether from headphones, a car, the notification or the lock screen. One that's already playing "
                            + "finishes. Music and other videos play as usual.",
                    String.valueOf(page.findPreference(Settings.LOCKED_VOICE_GUARD.key).getSummary()));
            // A locked phone plays voice messages as Telegram does until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.LOCKED_VOICE_GUARD.key)).isChecked());
            assertEquals("Stop vibrations on taps", String.valueOf(page.findPreference(Settings.NO_HAPTICS.key).getTitle()));
            assertEquals("Taps, long presses, swipes and wrong entries no longer vibrate the phone. Incoming calls "
                    + "still vibrate, and notifications follow your own settings.",
                    String.valueOf(page.findPreference(Settings.NO_HAPTICS.key).getSummary()));
            // Telegram vibrates until the switch is turned on.
            assertFalse(Settings.NO_HAPTICS.key,
                    ((SwitchPreference) page.findPreference(Settings.NO_HAPTICS.key)).isChecked());
            assertEquals("Turn off reaction effects", String.valueOf(page.findPreference(Settings.REACTION_EFFECTS_OFF.key).getTitle()));
            assertEquals("When someone reacts to a message, the emoji doesn't fly across the screen and burst. The "
                    + "reaction still shows on the message.",
                    String.valueOf(page.findPreference(Settings.REACTION_EFFECTS_OFF.key).getSummary()));
            // Reaction effects play until the switch is turned on.
            assertFalse(Settings.REACTION_EFFECTS_OFF.key,
                    ((SwitchPreference) page.findPreference(Settings.REACTION_EFFECTS_OFF.key)).isChecked());
            assertEquals("Hide folder tab counters", String.valueOf(page.findPreference(Settings.HIDE_FOLDER_COUNTERS.key).getTitle()));
            assertEquals("Folder tabs above the chat list show just their names, without unread counts. Chats stay "
                    + "unread and the app icon badge doesn't change.",
                    String.valueOf(page.findPreference(Settings.HIDE_FOLDER_COUNTERS.key).getSummary()));
            // Folder tabs show their counts until the switch is turned on.
            assertFalse(Settings.HIDE_FOLDER_COUNTERS.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_FOLDER_COUNTERS.key)).isChecked());
            assertEquals("Open a folder at launch", String.valueOf(page.findPreference(Settings.LAUNCH_FOLDER.key).getTitle()));
            assertEquals("The chat list opens on the folder you pick below instead of All Chats. Each account keeps its own "
                    + "pick, and the folder order doesn't change. If that folder is gone, renamed or locked, All Chats opens as usual.",
                    String.valueOf(page.findPreference(Settings.LAUNCH_FOLDER.key).getSummary()));
            // The chat list opens on All Chats until the switch is turned on.
            assertFalse(Settings.LAUNCH_FOLDER.key,
                    ((SwitchPreference) page.findPreference(Settings.LAUNCH_FOLDER.key)).isChecked());
            assertEquals("Folder to open", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.LAUNCH_FOLDER_ROW).getTitle()));
            assertEquals("Hide All Chats", String.valueOf(page.findPreference(Settings.HIDE_ALL_CHATS.key).getTitle()));
            assertEquals("The folder tabs leave out All Chats, so the chat list opens on the folder picked above or your "
                    + "first one. Archived Chats moves to the chat list's menu, and to the side menu when that's on. Tabs "
                    + "can't be dragged into a new order while this is on. Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.HIDE_ALL_CHATS.key).getSummary()));
            // All Chats stays until the switch is turned on.
            assertFalse(Settings.HIDE_ALL_CHATS.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_ALL_CHATS.key)).isChecked());
            assertEquals("Hide picked chats", String.valueOf(page.findPreference(Settings.HIDDEN_CHATS.key).getTitle()));
            assertEquals("The chats you pick below leave All Chats, your folders, archived chats and the forward and share lists. They keep their messages "
                    + "and notifications, search still finds them, and nothing changes on your other devices. Each account "
                    + "keeps its own list. Folder tab counts leave them out, but the app badge still counts their "
                    + "unread messages.",
                    String.valueOf(page.findPreference(Settings.HIDDEN_CHATS.key).getSummary()));
            // Every chat shows until the switch is turned on.
            assertFalse(Settings.HIDDEN_CHATS.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDDEN_CHATS.key)).isChecked());
            assertEquals("Chats to hide", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.HIDDEN_CHATS_ROW).getTitle()));
            assertEquals("Folders by chat type", String.valueOf(page.findPreference(Settings.CHAT_TYPE_FOLDERS.key).getTitle()));
            assertEquals("Turning this on makes Private, Groups, Channels and Bots folders, as tabs above the chat list "
                    + "and on your other devices. Turning it off removes the ones it made, unless you renamed or changed them. "
                    + "Both work on the account you have open.",
                    String.valueOf(page.findPreference(Settings.CHAT_TYPE_FOLDERS.key).getSummary()));
            // No folders are made until the switch is turned on.
            assertFalse(Settings.CHAT_TYPE_FOLDERS.key,
                    ((SwitchPreference) page.findPreference(Settings.CHAT_TYPE_FOLDERS.key)).isChecked());
            assertEquals("Hide sender names when forwarding", String.valueOf(page.findPreference(Settings.FORWARD_HIDE_SENDER.key).getTitle()));
            assertEquals("Each new forward starts with Hide sender's name turned on, so copies arrive without the "
                    + "original author, even when you pick several chats at once. You can still turn it off in the forward "
                    + "preview, or by holding the send button in the Share sheet. Forwards to Saved Messages keep the sender.",
                    String.valueOf(page.findPreference(Settings.FORWARD_HIDE_SENDER.key).getSummary()));
            // Forwards show the sender until the switch is turned on.
            assertFalse(Settings.FORWARD_HIDE_SENDER.key,
                    ((SwitchPreference) page.findPreference(Settings.FORWARD_HIDE_SENDER.key)).isChecked());
            assertEquals("Voice messages in the music player", String.valueOf(page.findPreference(Settings.VOICE_MUSIC_PLAYER.key).getTitle()));
            assertEquals("While a voice message plays, tapping the bar above the chat opens the full music player, "
                    + "where you can drag to skip around, instead of jumping to the message.",
                    String.valueOf(page.findPreference(Settings.VOICE_MUSIC_PLAYER.key).getSummary()));
            // A voice message keeps jumping to the chat until the switch is turned on.
            assertFalse(Settings.VOICE_MUSIC_PLAYER.key,
                    ((SwitchPreference) page.findPreference(Settings.VOICE_MUSIC_PLAYER.key)).isChecked());
            assertEquals("Remember where playback stopped", String.valueOf(page.findPreference(Settings.PLAYBACK_POSITION.key).getTitle()));
            assertEquals("Videos, voice messages and music pick up where you left off, even short ones. Telegram only does that for long ones.",
                    String.valueOf(page.findPreference(Settings.PLAYBACK_POSITION.key).getSummary()));
            assertFalse(Settings.PLAYBACK_POSITION.key, ((SwitchPreference) page.findPreference(Settings.PLAYBACK_POSITION.key)).isChecked());
            assertEquals("Skip between voice messages", String.valueOf(page.findPreference(Settings.VOICE_SKIP.key).getTitle()));
            assertEquals("Next and previous on headphones, in a car, in the notification, on the lock screen and in the full player"
                    + " move between a chat's voice messages, as they do for songs.",
                    String.valueOf(page.findPreference(Settings.VOICE_SKIP.key).getSummary()));
            // Voice messages keep play and pause alone until the switch is turned on.
            assertFalse(Settings.VOICE_SKIP.key, ((SwitchPreference) page.findPreference(Settings.VOICE_SKIP.key)).isChecked());
            assertEquals("Faster downloads", String.valueOf(page.findPreference(Settings.FASTER_DOWNLOADS.key).getTitle()));
            assertEquals("Files download in 512 KB pieces, 8 at a time, instead of 128 KB pieces 4 at a time. If a big "
                    + "piece fails, Telegram goes back to small ones. The next download picks this up.",
                    String.valueOf(page.findPreference(Settings.FASTER_DOWNLOADS.key).getSummary()));
            // Downloads keep Telegram's piece size until the switch is turned on.
            assertFalse(Settings.FASTER_DOWNLOADS.key,
                    ((SwitchPreference) page.findPreference(Settings.FASTER_DOWNLOADS.key)).isChecked());
            assertEquals("Hold automatic downloads on Data Saver",
                    String.valueOf(page.findPreference(Settings.DATA_SAVER_DOWNLOADS.key).getTitle()));
            assertTrue(String.valueOf(page.findPreference(Settings.DATA_SAVER_DOWNLOADS.key).getSummary())
                    .startsWith(DATA_SAVER_SUMMARY + "\n"));
            // Data Saver leaves automatic downloads to Telegram until the switch is turned on.
            assertFalse(Settings.DATA_SAVER_DOWNLOADS.key,
                    ((SwitchPreference) page.findPreference(Settings.DATA_SAVER_DOWNLOADS.key)).isChecked());
            assertEquals("Save downloaded files", String.valueOf(page.findPreference(Settings.SAVE_DOWNLOADS.key).getTitle()));
            assertEquals("Each file or song you download also goes to Download/Telegram on your phone, where file "
                    + "managers and other apps can open it. Files from secret chats and chats that don't allow saving "
                    + "stay in Telegram.",
                    String.valueOf(page.findPreference(Settings.SAVE_DOWNLOADS.key).getSummary()));
            // Downloads stay in Telegram's own folder until the switch is turned on.
            assertFalse(Settings.SAVE_DOWNLOADS.key,
                    ((SwitchPreference) page.findPreference(Settings.SAVE_DOWNLOADS.key)).isChecked());
            assertEquals("Also save from chats that don't allow saving",
                    String.valueOf(page.findPreference(Settings.SAVE_RESTRICTED_DOWNLOADS.key).getTitle()));
            assertEquals("With Save downloaded files on, files from chats whose owner turned off saving get copied too. "
                    + "Only use it where the owner is fine with you keeping a copy, since it goes past their setting. "
                    + "Secret chats need Also save from secret chats too.",
                    String.valueOf(page.findPreference(Settings.SAVE_RESTRICTED_DOWNLOADS.key).getSummary()));
            // The owner's setting holds until this one is turned on as well.
            assertFalse(Settings.SAVE_RESTRICTED_DOWNLOADS.key,
                    ((SwitchPreference) page.findPreference(Settings.SAVE_RESTRICTED_DOWNLOADS.key)).isChecked());
            assertEquals("Also save view-once and timed media",
                    String.valueOf(page.findPreference(Settings.SAVE_TIMED_MEDIA.key).getTitle()));
            assertEquals("With Save downloaded files on, view-once and self-destructing photos, videos, voice and video "
                    + "messages get copied to Download/Telegram when they download. The message menu's Save to Downloads "
                    + "shows up on them too. The sender meant them to disappear, "
                    + "so only use it where they're fine with you keeping a copy. Secret chats need Also save from secret "
                    + "chats too.",
                    String.valueOf(page.findPreference(Settings.SAVE_TIMED_MEDIA.key).getSummary()));
            // The sender's timer holds until this one is turned on as well.
            assertFalse(Settings.SAVE_TIMED_MEDIA.key,
                    ((SwitchPreference) page.findPreference(Settings.SAVE_TIMED_MEDIA.key)).isChecked());
            assertEquals("Also save from secret chats",
                    String.valueOf(page.findPreference(Settings.SAVE_SECRET_CHATS.key).getTitle()));
            assertEquals("Works with Also save from chats that don't allow saving on. Files, photos and videos from "
                    + "secret chats get copied too, and the message menu's Save to Downloads shows up there. Their "
                    + "view-once and timed media also need Also save view-once and timed media. A secret chat is meant "
                    + "to stay on your two phones, so only use it where the other person is fine with that.",
                    String.valueOf(page.findPreference(Settings.SAVE_SECRET_CHATS.key).getSummary()));
            // A secret chat stays on its two phones until this one is turned on as well (#82).
            assertFalse(Settings.SAVE_SECRET_CHATS.key,
                    ((SwitchPreference) page.findPreference(Settings.SAVE_SECRET_CHATS.key)).isChecked());
            assertEquals("Screenshots and screen recording work in those chats, their photos, profiles and stories. "
                    + "Telegram doesn't tell anyone. Secret chats need Also allow screenshots in secret chats. "
                    + "View-once media and the passcode screen stay blocked.",
                    String.valueOf(page.findPreference(Settings.ALLOW_SCREENSHOTS.key).getSummary()));
            assertEquals("Also allow screenshots in secret chats",
                    String.valueOf(page.findPreference(Settings.SECRET_CHAT_SCREENSHOTS.key).getTitle()));
            assertEquals("Works with Allow screenshots in chats that don't allow saving on. Secret chats, their photos "
                    + "and profiles can be captured too. Telegram tells the other person when you take one, unless "
                    + "Suppress screenshot notification is on. Their view-once media stays blocked.",
                    String.valueOf(page.findPreference(Settings.SECRET_CHAT_SCREENSHOTS.key).getSummary()));
            // A secret chat stays blocked until this one is turned on as well (#82).
            assertFalse(Settings.SECRET_CHAT_SCREENSHOTS.key,
                    ((SwitchPreference) page.findPreference(Settings.SECRET_CHAT_SCREENSHOTS.key)).isChecked());
            assertEquals("Also allow screenshots of view-once and timed media",
                    String.valueOf(page.findPreference(Settings.TIMED_MEDIA_SCREENSHOTS.key).getTitle()));
            assertEquals("Works with Allow screenshots in chats that don't allow saving on. The screen that opens view-once "
                    + "and self-destructing photos and videos can be captured too. In a secret chat it also needs Also allow "
                    + "screenshots in secret chats, and Telegram tells the other person unless Suppress screenshot "
                    + "notification is on.",
                    String.valueOf(page.findPreference(Settings.TIMED_MEDIA_SCREENSHOTS.key).getSummary()));
            // The timed viewer stays blocked until this one is turned on as well (#82).
            assertFalse(Settings.TIMED_MEDIA_SCREENSHOTS.key,
                    ((SwitchPreference) page.findPreference(Settings.TIMED_MEDIA_SCREENSHOTS.key)).isChecked());
            assertEquals("Silence people outside your contacts", String.valueOf(page.findPreference(Settings.SILENCE_NON_CONTACTS.key).getTitle()));
            assertEquals("Private messages from people not in your contacts still show a notification, but without "
                    + "sound or vibration. Bots, reminders and login codes keep their sound.",
                    String.valueOf(page.findPreference(Settings.SILENCE_NON_CONTACTS.key).getSummary()));
            // A stranger's message rings until the switch is turned on.
            assertFalse(Settings.SILENCE_NON_CONTACTS.key,
                    ((SwitchPreference) page.findPreference(Settings.SILENCE_NON_CONTACTS.key)).isChecked());
            assertEquals("Disable pull to archive", String.valueOf(page.findPreference(Settings.DISABLE_ARCHIVE_PULL.key).getTitle()));
            assertEquals("Pulling down the chat list no longer opens the archive. Use Archived chats in the list's "
                    + "menu instead. Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.DISABLE_ARCHIVE_PULL.key).getSummary()));
            // A pull brings the hidden archive back until the switch is turned on.
            assertFalse(Settings.DISABLE_ARCHIVE_PULL.key,
                    ((SwitchPreference) page.findPreference(Settings.DISABLE_ARCHIVE_PULL.key)).isChecked());
            assertEquals("Start the camera on the rear lens", String.valueOf(page.findPreference(Settings.REAR_CAMERA_FIRST.key).getTitle()));
            assertEquals("The camera in the attachment menu always opens on the rear lens, not the lens you used last."
                    + " You can still flip it.",
                    String.valueOf(page.findPreference(Settings.REAR_CAMERA_FIRST.key).getSummary()));
            // The camera opens on the last lens until the switch is turned on.
            assertFalse(Settings.REAR_CAMERA_FIRST.key,
                    ((SwitchPreference) page.findPreference(Settings.REAR_CAMERA_FIRST.key)).isChecked());
            assertEquals("Hide gallery camera tile", String.valueOf(page.findPreference(Settings.HIDE_GALLERY_CAMERA_TILE.key).getTitle()));
            assertEquals("The attachment menu's photo grid starts with your photos instead of a live camera tile. A "
                    + "chat picks this up the next time you open it.",
                    String.valueOf(page.findPreference(Settings.HIDE_GALLERY_CAMERA_TILE.key).getSummary()));
            // The gallery shows its camera tile until the switch is turned on.
            assertFalse(Settings.HIDE_GALLERY_CAMERA_TILE.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_GALLERY_CAMERA_TILE.key)).isChecked());
            assertEquals("Hide time on stickers", String.valueOf(page.findPreference(Settings.HIDE_STICKER_TIME.key).getTitle()));
            assertEquals("Stickers and big animated emoji no longer show the time and read checks in their corner. "
                    + "Other messages keep their time.",
                    String.valueOf(page.findPreference(Settings.HIDE_STICKER_TIME.key).getSummary()));
            // A sticker shows its time until the switch is turned on.
            assertFalse(Settings.HIDE_STICKER_TIME.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_STICKER_TIME.key)).isChecked());
            assertEquals("Change sticker size", String.valueOf(page.findPreference(Settings.CHANGE_STICKER_SIZE.key).getTitle()));
            assertEquals("Stickers in chats show at the size you pick below. Animated emoji and dice keep Telegram's "
                    + "size. A chat picks this up the next time you open it.",
                    String.valueOf(page.findPreference(Settings.CHANGE_STICKER_SIZE.key).getSummary()));
            // Stickers keep Telegram's size until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.CHANGE_STICKER_SIZE.key)).isChecked());
            assertEquals("Sticker size", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW).getTitle()));
            assertEquals("75% of Telegram's size",
                    String.valueOf(page.findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW).getSummary()));
            assertEquals("Keep downloaded stickers", String.valueOf(page.findPreference(Settings.KEEP_STICKER_CACHE.key).getTitle()));
            assertEquals("Telegram's automatic cache cleanup leaves sticker files alone, so sticker packs you've used don't "
                    + "download again. Clearing the cache yourself still removes them.",
                    String.valueOf(page.findPreference(Settings.KEEP_STICKER_CACHE.key).getSummary()));
            // The cleanup takes stickers as before until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.KEEP_STICKER_CACHE.key)).isChecked());
            assertEquals("Sticker panel size", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.STICKER_PANEL_ROW).getTitle()));
            // The panel keeps Telegram's sizes until a bigger one is picked.
            assertEquals("Telegram's size. A bigger size shows fewer, bigger stickers in the sticker panel and its search. "
                    + "A chat picks this up the next time you open it.",
                    String.valueOf(page.findPreference(HushTelegramPreferenceFragment.STICKER_PANEL_ROW).getSummary()));
            assertEquals("Recent stickers to keep", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.RECENT_STICKERS_ROW).getTitle()));
            // The Recently Used section keeps Telegram's 20 until a bigger number is picked (#141).
            assertEquals("Telegram's 20. The sticker panel's Recently Used section shows up to this many stickers you've sent. "
                    + "Telegram's servers keep their own limit, and any past it stay on this phone only, where a refresh "
                    + "can drop them.",
                    String.valueOf(page.findPreference(HushTelegramPreferenceFragment.RECENT_STICKERS_ROW).getSummary()));
            assertEquals("Ignore mentions in muted chats", String.valueOf(page.findPreference(Settings.IGNORE_MUTED_MENTIONS.key).getTitle()));
            assertEquals("Mentions and replies in groups or channels you've muted no longer notify you. Chats you "
                    + "haven't muted notify as before.",
                    String.valueOf(page.findPreference(Settings.IGNORE_MUTED_MENTIONS.key).getSummary()));
            // Mentions in a muted chat notify until the switch is turned on.
            assertFalse(Settings.IGNORE_MUTED_MENTIONS.key,
                    ((SwitchPreference) page.findPreference(Settings.IGNORE_MUTED_MENTIONS.key)).isChecked());
            assertEquals("Hide blocked users in groups", String.valueOf(page.findPreference(Settings.HIDE_BLOCKED_IN_GROUPS.key).getTitle()));
            assertEquals("Messages from people you've blocked are left out of groups and supergroups you open, and don't"
                    + " notify you. Nothing is deleted. Private chats and channel posts stay as they are.",
                    String.valueOf(page.findPreference(Settings.HIDE_BLOCKED_IN_GROUPS.key).getSummary()));
            // Blocked people's group messages show until the switch is turned on.
            assertFalse(Settings.HIDE_BLOCKED_IN_GROUPS.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_BLOCKED_IN_GROUPS.key)).isChecked());
            assertEquals("Ignore list for groups", String.valueOf(page.findPreference(Settings.IGNORE_LIST.key).getTitle()));
            assertEquals("A person's profile menu gets Ignore in groups. What they write in groups and supergroups is left "
                    + "out, with their media, joins and quotes in replies, and it doesn't notify you. Nobody is blocked or "
                    + "told, and the list stays on this phone.",
                    String.valueOf(page.findPreference(Settings.IGNORE_LIST.key).getSummary()));
            // Nobody is ignored until the switch is turned on.
            assertFalse(Settings.IGNORE_LIST.key, ((SwitchPreference) page.findPreference(Settings.IGNORE_LIST.key)).isChecked());
            assertEquals("Ignored users", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.IGNORED_USERS_ROW).getTitle()));
            assertEquals("Nobody ignored yet", String.valueOf(page.findPreference(HushTelegramPreferenceFragment.IGNORED_USERS_ROW).getSummary()));
            assertEquals("Messages in groups and channels that match one of your filters are left out when you open "
                    + "the chat. Private chats and your own messages stay as they are. Nothing is deleted, and your "
                    + "filters stay on this phone.",
                    String.valueOf(page.findPreference(Settings.HIDE_BY_KEYWORD.key).getSummary()));
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_BY_KEYWORD.key)).isChecked());
            assertEquals("Filters for groups", String.valueOf(page.findPreference(FilterEditor.GROUPS).getTitle()));
            assertEquals("No filters yet.", String.valueOf(page.findPreference(FilterEditor.GROUPS).getSummary()));
            assertEquals("Filters for channels", String.valueOf(page.findPreference(FilterEditor.CHANNELS).getTitle()));
            assertEquals("No filters yet.", String.valueOf(page.findPreference(FilterEditor.CHANNELS).getSummary()));
            assertEquals("Hide Telegram Features and Invite Friends", String.valueOf(page.findPreference(Settings.HIDE_FEATURES_AND_INVITE.key).getTitle()));
            assertEquals("Removes the Telegram Features row from Settings and Invite Friends from Contacts. With no "
                    + "contacts yet, the invite list goes too.",
                    String.valueOf(page.findPreference(Settings.HIDE_FEATURES_AND_INVITE.key).getSummary()));
            // Telegram Features and Invite Friends show until the switch is turned on.
            assertFalse(Settings.HIDE_FEATURES_AND_INVITE.key,
                    ((SwitchPreference) page.findPreference(Settings.HIDE_FEATURES_AND_INVITE.key)).isChecked());
            assertEquals("Add Repeat to the message menu", String.valueOf(page.findPreference(Settings.MESSAGE_MENU_REPEAT.key).getTitle()));
            assertEquals("Adds Repeat under Forward in a message's menu. It sends the same message "
                    + "again to the chat. Not shown in protected or secret chats.",
                    String.valueOf(page.findPreference(Settings.MESSAGE_MENU_REPEAT.key).getSummary()));
            // The message menu stays as Telegram builds it until the switch is turned on.
            assertFalse(Settings.MESSAGE_MENU_REPEAT.key,
                    ((SwitchPreference) page.findPreference(Settings.MESSAGE_MENU_REPEAT.key)).isChecked());
            assertEquals("Keep deleted messages", String.valueOf(page.findPreference(Settings.KEEP_DELETED_MESSAGES.key).getTitle()));
            assertEquals("Messages others delete stay in your chat on this phone, marked deleted next to the time. "
                    + "Your own deletes and disappearing messages work as usual.",
                    String.valueOf(page.findPreference(Settings.KEEP_DELETED_MESSAGES.key).getSummary()));
            // Telegram removes a message another person deletes until the switch is turned on.
            assertFalse(Settings.KEEP_DELETED_MESSAGES.key,
                    ((SwitchPreference) page.findPreference(Settings.KEEP_DELETED_MESSAGES.key)).isChecked());
            assertEquals("Show deleted in red", String.valueOf(page.findPreference(Settings.RED_DELETED_LABEL.key).getTitle()));
            assertEquals("The deleted label next to a kept message's time turns red, so it stands out in the chat. "
                    + "Works with Keep deleted messages on.",
                    String.valueOf(page.findPreference(Settings.RED_DELETED_LABEL.key).getSummary()));
            // The label keeps the time's color until the switch is turned on.
            assertFalse(Settings.RED_DELETED_LABEL.key,
                    ((SwitchPreference) page.findPreference(Settings.RED_DELETED_LABEL.key)).isChecked());
            assertEquals("Keep my messages too", String.valueOf(page.findPreference(Settings.KEEP_OWN_DELETED.key).getTitle()));
            assertEquals("When someone deletes a whole chat for both of you, your own messages stay here along with theirs. "
                    + "So do messages you delete on another of your devices. Works with Keep deleted messages on.",
                    String.valueOf(page.findPreference(Settings.KEEP_OWN_DELETED.key).getSummary()));
            assertFalse(Settings.KEEP_OWN_DELETED.key,
                    ((SwitchPreference) page.findPreference(Settings.KEEP_OWN_DELETED.key)).isChecked());
            assertEquals("Keep self-destructing secret chat messages",
                    String.valueOf(page.findPreference(Settings.KEEP_SECRET_TIMED.key).getTitle()));
            assertEquals("Messages, photos and videos in secret chats stay on this phone when their self-destruct timer "
                    + "runs out. The other person's copy still disappears on their own timer, and they aren't told. "
                    + "With Keep deleted messages on, a message the other person deletes in a secret chat stays too, marked deleted.",
                    String.valueOf(page.findPreference(Settings.KEEP_SECRET_TIMED.key).getSummary()));
            // A secret chat's timer deletes as usual until the switch is turned on.
            assertFalse(Settings.KEEP_SECRET_TIMED.key,
                    ((SwitchPreference) page.findPreference(Settings.KEEP_SECRET_TIMED.key)).isChecked());
            assertEquals("Keep chats you're removed from",
                    String.valueOf(page.findPreference(Settings.KEEP_REMOVED_CHATS.key).getTitle()));
            assertEquals("When a group or channel removes or bans you, it stays in your chats with what this phone saved, "
                    + "and you can still open and scroll it. Delete it from the chat list to let it go.",
                    String.valueOf(page.findPreference(Settings.KEEP_REMOVED_CHATS.key).getSummary()));
            // A group or channel that removes you leaves the chat list as usual until the switch is turned on.
            assertFalse(Settings.KEEP_REMOVED_CHATS.key,
                    ((SwitchPreference) page.findPreference(Settings.KEEP_REMOVED_CHATS.key)).isChecked());
            assertEquals("Ask before sending a sticker", String.valueOf(page.findPreference(Settings.ASK_BEFORE_STICKER.key).getTitle()));
            assertEquals("Asks Send or Cancel before a sticker you tap goes into a chat. Cancel drops it. Scheduled "
                    + "stickers go out without asking.",
                    String.valueOf(page.findPreference(Settings.ASK_BEFORE_STICKER.key).getSummary()));
            // Stickers, GIFs, recordings and calls go out without a question until the switch is turned on.
            assertFalse(Settings.ASK_BEFORE_STICKER.key,
                    ((SwitchPreference) page.findPreference(Settings.ASK_BEFORE_STICKER.key)).isChecked());
            assertEquals("Translate with an outside service", String.valueOf(page.findPreference(Settings.OUTSIDE_TRANSLATE.key).getTitle()));
            assertEquals("Adds Translate here to a message's menu and Translate this chat to a chat's menu, using "
                            + "the translation service you choose. The text you ask to translate is sent to that service, "
                            + "one message at a time. Nothing leaves your phone until "
                            + "you turn a chat or message on. A chat or message you turn on stays on only in the "
                            + "account you turned it on in.",
                    String.valueOf(page.findPreference(Settings.OUTSIDE_TRANSLATE.key).getSummary()));
            // Messages stay as sent until a chat or message is turned on.
            assertFalse(Settings.OUTSIDE_TRANSLATE.key,
                    ((SwitchPreference) page.findPreference(Settings.OUTSIDE_TRANSLATE.key)).isChecked());
            assertEquals("Search, Direct messages and Info leave the bar at the bottom of a channel. Mute and Join stay, "
                            + "and tapping the channel's name at the top still opens its info. A channel picks this up the "
                            + "next time you open it.",
                    String.valueOf(page.findPreference(Settings.HIDE_CHANNEL_BUTTONS.key).getSummary()));
            assertEquals("Hide channel Mute button", String.valueOf(page.findPreference(Settings.HIDE_CHANNEL_MUTE.key).getTitle()));
            assertEquals("The bar at the bottom of a channel you've joined goes away, along with its Mute button and the "
                            + "Search and Info buttons beside it. Channels you haven't joined still show Join. To mute a "
                            + "channel, open its info. A channel picks this up the next time you open it.",
                    String.valueOf(page.findPreference(Settings.HIDE_CHANNEL_MUTE.key).getSummary()));
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_CHANNEL_MUTE.key)).isChecked());
            assertEquals("Hide channel share button", String.valueOf(page.findPreference(Settings.HIDE_CHANNEL_SHARE.key).getTitle()));
            assertEquals("The round share button beside channel posts goes away, in the channel and wherever a post is "
                            + "forwarded. A post's own menu still forwards it. Bots and Saved Messages keep theirs. A chat "
                            + "picks this up the next time you open it.",
                    String.valueOf(page.findPreference(Settings.HIDE_CHANNEL_SHARE.key).getSummary()));
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_CHANNEL_SHARE.key)).isChecked());
            assertEquals("Hide emoji statuses", String.valueOf(page.findPreference(Settings.HIDE_EMOJI_STATUS.key).getTitle()));
            assertEquals("The emoji a Premium account puts next to its name goes away in chats, the chat list and "
                            + "profiles, and the Premium star shows instead. Your own status hides too but stays set for "
                            + "everyone else. A chat picks this up the next time you open it.",
                    String.valueOf(page.findPreference(Settings.HIDE_EMOJI_STATUS.key).getSummary()));
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_EMOJI_STATUS.key)).isChecked());
            assertEquals("Keep emoji statuses moving", String.valueOf(page.findPreference(Settings.MOVING_EMOJI_STATUS.key).getTitle()));
            assertEquals("Emoji statuses next to names keep playing instead of stopping after two plays. It uses a little "
                            + "more battery. Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.MOVING_EMOJI_STATUS.key).getSummary()));
            assertFalse(((SwitchPreference) page.findPreference(Settings.MOVING_EMOJI_STATUS.key)).isChecked());
            assertEquals("right after Hide emoji statuses", page.findPreference(Settings.HIDE_EMOJI_STATUS.key).getOrder() + 1,
                    page.findPreference(Settings.MOVING_EMOJI_STATUS.key).getOrder());
            assertEquals("Hide trending packs", String.valueOf(page.findPreference(Settings.HIDE_KEYBOARD_FEATURED.key).getTitle()));
            assertEquals("The sticker keyboard's Trending tab and row and the emoji keyboard's trending packs go away, "
                            + "so both list only packs you've added. Search and the Stickers and Emoji screen still show "
                            + "them. A chat picks this up the next time you open it.",
                    String.valueOf(page.findPreference(Settings.HIDE_KEYBOARD_FEATURED.key).getSummary()));
            // The keyboards keep Telegram's trending packs until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_KEYBOARD_FEATURED.key)).isChecked());
            assertEquals("Your picture next to the message box goes away in groups and channels where you could post as "
                            + "a channel, while you're posting as yourself. Once you pick a channel it shows again, so you "
                            + "can always see who you're posting as. To pick one, turn this off first. A chat picks this up "
                            + "the next time you open it.",
                    String.valueOf(page.findPreference(Settings.HIDE_SEND_AS.key).getSummary()));
            // A channel's bar and the message box stay stock until their switches are turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_CHANNEL_BUTTONS.key)).isChecked());
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_SEND_AS.key)).isChecked());
            assertEquals("Hide Contacts tab", String.valueOf(page.findPreference(Settings.HIDE_CONTACTS_TAB.key).getTitle()));
            assertEquals("The Contacts tab leaves the bar at the bottom of the main screen, and swiping doesn't open its "
                            + "page either. The Calls or Settings tab stays as Telegram has it, and the chat list's new "
                            + "message button still opens your contacts. Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.HIDE_CONTACTS_TAB.key).getSummary()));
            // The main screen keeps its Contacts tab until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_CONTACTS_TAB.key)).isChecked());
            assertEquals("Compact bottom bar", String.valueOf(page.findPreference(Settings.COMPACT_TAB_BAR.key).getTitle()));
            assertEquals("The bar at the bottom of the main screen gets shorter and only as wide as its tabs need. The tabs "
                            + "keep their full height, so they're just as easy to tap. Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.COMPACT_TAB_BAR.key).getSummary()));
            // The bar keeps Telegram's size until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.COMPACT_TAB_BAR.key)).isChecked());
            assertEquals("Outline the bottom bar", String.valueOf(page.findPreference(Settings.BAR_OUTLINE.key).getTitle()));
            assertEquals("Draws a thin Telegram blue line around the bar at the bottom of the main screen, so it stands "
                            + "out on a black background. Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.BAR_OUTLINE.key).getSummary()));
            // The bar has no outline until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.BAR_OUTLINE.key)).isChecked());
            assertEquals("Side menu", String.valueOf(page.findPreference(Settings.SIDE_MENU.key).getTitle()));
            assertEquals("Swipe right on your first chat folder and a menu slides in, like the one older Telegram had. It has "
                            + "your profile, new message, contacts, calls, saved messages and settings, plus a way to switch "
                            + "accounts. Back or a tap beside it closes it.",
                    String.valueOf(page.findPreference(Settings.SIDE_MENU.key).getSummary()));
            // A swipe on the chat list stays Telegram's until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.SIDE_MENU.key)).isChecked());
            assertEquals("Hide new message button", String.valueOf(page.findPreference(Settings.HIDE_NEW_MESSAGE.key).getTitle()));
            assertEquals("Removes the round pencil button from the chat list. Start a chat from the menu or search. "
                            + "Restart Telegram to see the change.",
                    String.valueOf(page.findPreference(Settings.HIDE_NEW_MESSAGE.key).getSummary()));
            // The pencil button stays until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_NEW_MESSAGE.key)).isChecked());
            assertEquals("Hide Downloads button", String.valueOf(page.findPreference(Settings.HIDE_DOWNLOADS_BUTTON.key).getTitle()));
            assertEquals("The Downloads button stays out of the bar at the top of the chat list, even while a file "
                            + "downloads. Your downloads are still in the Downloads tab when you search.",
                    String.valueOf(page.findPreference(Settings.HIDE_DOWNLOADS_BUTTON.key).getSummary()));
            // The Downloads button shows while a file downloads until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_DOWNLOADS_BUTTON.key)).isChecked());
            assertEquals("Always show Downloads button",
                    String.valueOf(page.findPreference(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.key).getTitle()));
            assertEquals("The Downloads button stays in the bar at the top of the chat list even when nothing is "
                            + "downloading, so your downloads are one tap away. Hide Downloads button wins.",
                    String.valueOf(page.findPreference(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.key).getSummary()));
            // It sits right under Hide Downloads button, and the button only shows for downloads until it's on.
            assertEquals(page.findPreference(Settings.HIDE_DOWNLOADS_BUTTON.key).getOrder() + 1,
                    page.findPreference(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.key).getOrder());
            assertFalse(((SwitchPreference) page.findPreference(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.key)).isChecked());
            assertEquals("Keep the search field showing",
                    String.valueOf(page.findPreference(Settings.KEEP_SEARCH_FIELD.key).getTitle()));
            assertEquals("The search field at the top of the chat list stays in place while you scroll, and so do the"
                    + " folder tabs under it. The story bar still folds away as you scroll.",
                    String.valueOf(page.findPreference(Settings.KEEP_SEARCH_FIELD.key).getSummary()));
            assertEquals(page.findPreference(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.key).getOrder() + 1,
                    page.findPreference(Settings.KEEP_SEARCH_FIELD.key).getOrder());
            assertFalse(((SwitchPreference) page.findPreference(Settings.KEEP_SEARCH_FIELD.key)).isChecked());
            assertEquals("Test server sign-in", String.valueOf(page.findPreference(Settings.TEST_SERVER_SIGN_IN.key).getTitle()));
            assertEquals("Signing in or adding an account shows Telegram's Test Backend box on the phone number screen. "
                            + "Tick it to sign that account in on Telegram's test servers, kept apart from your other accounts.",
                    String.valueOf(page.findPreference(Settings.TEST_SERVER_SIGN_IN.key).getSummary()));
            // The sign-in screen offers Test Backend only to test accounts until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.TEST_SERVER_SIGN_IN.key)).isChecked());
            assertEquals("Bot token sign-in", String.valueOf(page.findPreference(Settings.BOT_TOKEN_SIGN_IN.key).getTitle()));
            assertEquals("Signing in or adding an account shows a Sign in with a bot token button on the phone number screen. "
                            + "Paste the token from @BotFather to use that account as your bot. A chat shows up once someone "
                            + "messages the bot, without older history, and a bot has no contacts, stickers or folders. A bot "
                            + "with a webhook set, or one another program is reading, may not get its messages here. Turning "
                            + "this off only hides the button.",
                    String.valueOf(page.findPreference(Settings.BOT_TOKEN_SIGN_IN.key).getSummary()));
            // The phone number screen has no bot token button until the switch is turned on.
            assertFalse(((SwitchPreference) page.findPreference(Settings.BOT_TOKEN_SIGN_IN.key)).isChecked());
            assertEquals("Ask before sending a GIF", String.valueOf(page.findPreference(Settings.ASK_BEFORE_GIF.key).getTitle()));
            assertEquals("Asks Send or Cancel before a GIF you tap goes into a chat. Cancel drops it. Scheduled GIFs "
                    + "go out without asking.",
                    String.valueOf(page.findPreference(Settings.ASK_BEFORE_GIF.key).getSummary()));
            assertFalse(Settings.ASK_BEFORE_GIF.key,
                    ((SwitchPreference) page.findPreference(Settings.ASK_BEFORE_GIF.key)).isChecked());
            assertEquals("Ask before sending a voice message", String.valueOf(page.findPreference(Settings.ASK_BEFORE_VOICE_VIDEO.key).getTitle()));
            assertEquals("Asks Send or Cancel before a voice message you recorded goes out. The recording"
                    + " pauses first, and Cancel leaves it paused, ready to play, delete or send.",
                    String.valueOf(page.findPreference(Settings.ASK_BEFORE_VOICE_VIDEO.key).getSummary()));
            assertFalse(Settings.ASK_BEFORE_VOICE_VIDEO.key,
                    ((SwitchPreference) page.findPreference(Settings.ASK_BEFORE_VOICE_VIDEO.key)).isChecked());
            assertEquals("Ask before sending a round video message", String.valueOf(page.findPreference(Settings.ASK_BEFORE_ROUND_VIDEO.key).getTitle()));
            assertEquals("Asks Send or Cancel before a round video message you recorded goes out. The recording"
                    + " pauses first, and Cancel leaves it paused, ready to play, delete or send.",
                    String.valueOf(page.findPreference(Settings.ASK_BEFORE_ROUND_VIDEO.key).getSummary()));
            assertFalse(Settings.ASK_BEFORE_ROUND_VIDEO.key,
                    ((SwitchPreference) page.findPreference(Settings.ASK_BEFORE_ROUND_VIDEO.key)).isChecked());
            assertEquals("Hide the record button", String.valueOf(page.findPreference(Settings.HIDE_RECORD_BUTTON.key).getTitle()));
            assertEquals("The microphone and camera button in a chat's message box goes away, so no voice or round video "
                    + "message starts by accident. Typing still brings up Send, and attachments work as before.",
                    String.valueOf(page.findPreference(Settings.HIDE_RECORD_BUTTON.key).getSummary()));
            assertEquals("Record voice messages only", String.valueOf(page.findPreference(Settings.RECORD_VOICE_ONLY.key).getTitle()));
            assertEquals("The record button in a chat's message box stays a microphone. A tap no longer switches it to round "
                    + "video. Applies to chats you open after turning it on.",
                    String.valueOf(page.findPreference(Settings.RECORD_VOICE_ONLY.key).getSummary()));
            assertEquals("Record round video messages only", String.valueOf(page.findPreference(Settings.RECORD_ROUND_ONLY.key).getTitle()));
            assertEquals("The record button in a chat's message box opens on round video, and holding it never records a "
                    + "voice message. Applies to chats you open after turning it on.",
                    String.valueOf(page.findPreference(Settings.RECORD_ROUND_ONLY.key).getSummary()));
            // All three sit right under the round video question, and the button stays as Telegram has it until one is on.
            assertEquals(page.findPreference(Settings.ASK_BEFORE_ROUND_VIDEO.key).getOrder() + 1,
                    page.findPreference(Settings.HIDE_RECORD_BUTTON.key).getOrder());
            assertEquals(page.findPreference(Settings.ASK_BEFORE_ROUND_VIDEO.key).getOrder() + 2,
                    page.findPreference(Settings.RECORD_VOICE_ONLY.key).getOrder());
            assertEquals(page.findPreference(Settings.ASK_BEFORE_ROUND_VIDEO.key).getOrder() + 3,
                    page.findPreference(Settings.RECORD_ROUND_ONLY.key).getOrder());
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_RECORD_BUTTON.key)).isChecked());
            assertFalse(((SwitchPreference) page.findPreference(Settings.RECORD_VOICE_ONLY.key)).isChecked());
            assertFalse(((SwitchPreference) page.findPreference(Settings.RECORD_ROUND_ONLY.key)).isChecked());
            assertEquals("Ask before sending a message", String.valueOf(page.findPreference(Settings.ASK_BEFORE_MESSAGE.key).getTitle()));
            assertEquals("Asks Send or Cancel before the send button or the keyboard's send key sends what you typed. "
                    + "Cancel leaves the text as it was. Scheduled and silent messages, edits and forwards go out without asking.",
                    String.valueOf(page.findPreference(Settings.ASK_BEFORE_MESSAGE.key).getSummary()));
            assertFalse(Settings.ASK_BEFORE_MESSAGE.key,
                    ((SwitchPreference) page.findPreference(Settings.ASK_BEFORE_MESSAGE.key)).isChecked());
            assertEquals("Ask before joining a voice chat", String.valueOf(page.findPreference(Settings.ASK_BEFORE_JOIN.key).getTitle()));
            assertEquals("Asks Join or Cancel before you join a group's voice chat or a channel's live stream. Starting a "
                    + "new one doesn't ask.",
                    String.valueOf(page.findPreference(Settings.ASK_BEFORE_JOIN.key).getSummary()));
            assertFalse(Settings.ASK_BEFORE_JOIN.key,
                    ((SwitchPreference) page.findPreference(Settings.ASK_BEFORE_JOIN.key)).isChecked());
            assertEquals("Ask before starting a call", String.valueOf(page.findPreference(Settings.ASK_BEFORE_CALL.key).getTitle()));
            assertEquals("Asks Call or Cancel before the call button in a chat or on a profile starts a call.",
                    String.valueOf(page.findPreference(Settings.ASK_BEFORE_CALL.key).getSummary()));
            assertFalse(Settings.ASK_BEFORE_CALL.key,
                    ((SwitchPreference) page.findPreference(Settings.ASK_BEFORE_CALL.key)).isChecked());
            assertEquals("Add Copy photo to the message menu", String.valueOf(page.findPreference(Settings.MESSAGE_MENU_COPY_PHOTO.key).getTitle()));
            assertEquals("Adds Copy photo to a downloaded photo's menu, so you can paste the picture "
                    + "into another app. Not shown in protected or secret chats.",
                    String.valueOf(page.findPreference(Settings.MESSAGE_MENU_COPY_PHOTO.key).getSummary()));
            // Each of the menu's items stays out until its own switch is turned on.
            assertFalse(Settings.MESSAGE_MENU_COPY_PHOTO.key,
                    ((SwitchPreference) page.findPreference(Settings.MESSAGE_MENU_COPY_PHOTO.key)).isChecked());
            assertEquals("Add Message details to the message menu", String.valueOf(page.findPreference(Settings.MESSAGE_MENU_DETAILS.key).getTitle()));
            assertEquals("Adds Message details to a message's menu. It shows IDs, send and edit times, "
                    + "where it was forwarded from, and file info.",
                    String.valueOf(page.findPreference(Settings.MESSAGE_MENU_DETAILS.key).getSummary()));
            // Each of the menu's items stays out until its own switch is turned on.
            assertFalse(Settings.MESSAGE_MENU_DETAILS.key,
                    ((SwitchPreference) page.findPreference(Settings.MESSAGE_MENU_DETAILS.key)).isChecked());
            assertEquals("Add Quick forward to the message menu", String.valueOf(page.findPreference(Settings.MESSAGE_MENU_QUICK_FORWARD.key).getTitle()));
            assertEquals("Adds Quick forward to a message's menu. One tap sends it to Saved Messages or"
                    + " a recent chat. Not in protected or secret chats.",
                    String.valueOf(page.findPreference(Settings.MESSAGE_MENU_QUICK_FORWARD.key).getSummary()));
            assertFalse(Settings.MESSAGE_MENU_QUICK_FORWARD.key,
                    ((SwitchPreference) page.findPreference(Settings.MESSAGE_MENU_QUICK_FORWARD.key)).isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            for (Preference row : rows) {
                String text = row.getTitle() + " " + row.getSummary();
                assertFalse("\"" + text + "\" names Facebook, Meta, Instagram or Threads",
                        text.contains("Facebook") || text.contains("Meta") || text.contains("Instagram") || text.contains("Threads"));
            }
        }
    }

    /**
     * Keep deleted messages brings its way out: a row right under the switch that acts on the tap,
     * with no chevron and no question, and says what happened in a notice.
     */
    @Test
    public void clearKeptMessagesComesWithKeepDeletedAndActsAtOnce() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.inBuildForTests.remove(PatchFamily.KEEP_DELETED_MESSAGES);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(HushTelegramPreferenceFragment.CLEAR_KEPT));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.KEEP_DELETED_MESSAGES);
        // A build whose label can't go red has no switch for it, and Clear sits right under Keep deleted messages.
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            assertEquals(-1, indexOfKey(rows, Settings.RED_DELETED_LABEL.key));
            assertEquals(HushTelegramPreferenceFragment.CLEAR_KEPT, rows.get(indexOfKey(rows, Settings.KEEP_DELETED_MESSAGES.key) + 1).getKey());
        }
        PatchFamily.capabilitiesForTests = null;
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int keep = indexOfKey(rows, Settings.KEEP_DELETED_MESSAGES.key);
            assertEquals("the red switch sits under its family's", Settings.RED_DELETED_LABEL.key, rows.get(keep + 1).getKey());
            Preference clear = rows.get(keep + 2);
            assertEquals(HushTelegramPreferenceFragment.CLEAR_KEPT, clear.getKey());
            assertEquals("Clear kept messages", String.valueOf(clear.getTitle()));
            assertEquals("Deletes the messages this phone kept after others deleted them, in every account, the way "
                    + "Telegram would have.", String.valueOf(clear.getSummary()));
            assertEquals("Conversations", String.valueOf(clear.getParent().getTitle()));
            assertTrue("a tap acts, so no chevron", ((ImmediateAction) clear).actsOnTap());
            assertFalse("it stores nothing", clear.isPersistent());

            // A test JVM has no Telegram, so no account can be read: nothing is cleared, the notice
            // says so, and the failure is in the report rather than in a crash.
            assertTrue(clear.getOnPreferenceClickListener().onPreferenceClick(clear));
            assertEquals("There are no kept messages to clear.", ShadowToast.getTextOfLatestToast());
            assertTrue(HookStatus.missing(FamilyNames.KEEP_DELETED_MESSAGES).toString().contains("accounts"));
        } finally {
            HookStatus.clear();
        }
    }

    /**
     * Remove kept messages after (#91) sits right under Clear kept messages and saves one of its
     * days. The test JVM has no account to hand anything over from, so no notice follows.
     */
    @Test
    public void removeKeptMessagesAfterSitsUnderClearAndSavesOneOfItsDays() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.KEEP_DELETED_MESSAGES);
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            Preference days = rows.get(indexOfKey(rows, HushTelegramPreferenceFragment.CLEAR_KEPT) + 1);
            assertEquals(HushTelegramPreferenceFragment.KEPT_DAYS_ROW, days.getKey());
            assertEquals("Remove kept messages after", String.valueOf(days.getTitle()));
            assertEquals("Kept messages stay until you clear them.", String.valueOf(days.getSummary()));
            assertFalse(days.isPersistent());

            AlertDialog list = dialogOf(days);
            assertEquals("Remove kept messages after", String.valueOf(shadowOf(list).getTitle()));
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < list.getListView().getCount(); i++) {
                labels.add(String.valueOf(list.getListView().getAdapter().getItem(i)));
            }
            assertEquals(Arrays.asList("Never", "1 day", "7 days", "30 days", "90 days"), labels);
            assertEquals(0, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(2);
            settle();
            assertFalse(list.isShowing());
            assertEquals(7, (int) Settings.KEEP_DELETED_DAYS.get());
            assertEquals("Kept messages are removed 7 days after they were deleted.", String.valueOf(days.getSummary()));
            assertEquals(2, dialogOf(days).getListView().getCheckedItemPosition());
            assertNull("nothing could be handed over, so nothing is announced", ShadowToast.getLatestToast());
            assertEquals("Kept messages are removed 1 day after they were deleted.", HushTelegramPreferenceFragment.keptDaysLabel(1));
            assertEquals("a number the list doesn't offer reads as Never", "Never", HushTelegramPreferenceFragment.keptDaysShort(45));
        } finally {
            Settings.KEEP_DELETED_DAYS.resetToDefault();
            HookStatus.clear();
        }
    }

    /**
     * Hide messages by keyword brings a row for each list under its switch. A tap opens the list;
     * Save keeps the dialog and what was typed when a line can't be used, and saves the list
     * trimmed when every line can.
     */
    @Test
    public void theFilterListsComeWithHideByKeywordAndSaveOnlyWhatWorks() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.inBuildForTests.remove(PatchFamily.HIDE_BY_KEYWORD);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(FilterEditor.GROUPS));
            assertNull(pageOf(controller).findPreference(FilterEditor.CHANNELS));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BY_KEYWORD);
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int toggle = indexOfKey(rows, Settings.HIDE_BY_KEYWORD.key);
            assertEquals(FilterEditor.GROUPS, rows.get(toggle + 1).getKey());
            assertEquals(FilterEditor.CHANNELS, rows.get(toggle + 2).getKey());
            Preference groups = rows.get(toggle + 1);
            assertEquals("Conversations", String.valueOf(groups.getParent().getTitle()));
            assertFalse("it stores nothing itself", groups.isPersistent());

            assertTrue(groups.getOnPreferenceClickListener().onPreferenceClick(groups));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(editor.isShowing());
            assertEquals("Filters for groups", String.valueOf(shadowOf(editor).getTitle()));
            EditText field = editor.findViewById(android.R.id.edit);
            assertEquals("", field.getText().toString());

            field.setText("spam\n\n/(a+)+/");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("a line that can't be used keeps the dialog", editor.isShowing());
            assertEquals("Line 3 may be slow on long messages. Try a simpler pattern.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());

            field.setText("/(unclosed/");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals("Line 1 isn't a valid regex. Fix it or take off the slashes.", ShadowToast.getTextOfLatestToast());

            StringBuilder wide = new StringBuilder();
            String line = new String(new char[MessageFilters.MAX_FILTER_CHARS]).replace('\0', '字');
            for (int i = 0; i < MessageFilters.MAX_FILTERS; i++) wide.append(line).append('\n');
            field.setText(wide);
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("a list too big for a settings file keeps the dialog", editor.isShowing());
            assertEquals("This list is too long for a settings file. Remove a few lines.",
                    ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());

            field.setText("spam");
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_FALSE)) {
                editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                settle();
            }
            assertTrue("a save that fails keeps the dialog", editor.isShowing());
            assertEquals("Couldn't save the filters. Try again in a moment.", ShadowToast.getTextOfLatestToast());
            assertEquals("No filters yet.", String.valueOf(groups.getSummary()));

            field.setText("  spam \n\n/\\bgiveaway\\b/\n");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals("Filters saved.", ShadowToast.getTextOfLatestToast());
            assertEquals("spam\n/\\bgiveaway\\b/", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
            assertEquals("2 filters.", String.valueOf(groups.getSummary()));
            assertEquals("the other list is its own", "", Settings.MESSAGE_FILTERS_CHANNELS.savedValue());
        } finally {
            Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
            Settings.MESSAGE_FILTERS_CHANNELS.resetToDefault();
        }
    }

    /**
     * Translate with an outside service brings a Translation service row under its switch. A tap
     * opens the address, model and key; Save keeps the dialog when one can't be used, and Use
     * Google forgets the key. The key is kept in the outside translate's own file, never in the
     * settings the backup reads.
     */
    @Test
    public void theTranslationServiceRowSavesAnAiServiceAndUseGoogleForgetsTheKey() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.inBuildForTests.remove(PatchFamily.OUTSIDE_TRANSLATE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(TranslateServiceEditor.KEY));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.OUTSIDE_TRANSLATE);
        android.content.SharedPreferences file = app.hushtelegram.extension.shared.Utils.getContext()
                .getSharedPreferences("hushtelegram_outside_translate", 0);
        file.edit().clear().commit();
        app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.reset();
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int toggle = indexOfKey(rows, Settings.OUTSIDE_TRANSLATE.key);
            Preference row = rows.get(toggle + 1);
            assertEquals(TranslateServiceEditor.KEY, row.getKey());
            assertEquals("Translation service", String.valueOf(row.getTitle()));
            assertEquals("Google's web translate. Tap to use an AI service with your own key.", String.valueOf(row.getSummary()));
            assertFalse("it stores nothing itself", row.isPersistent());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(editor.isShowing());
            assertEquals("Translation service", String.valueOf(shadowOf(editor).getTitle()));
            EditText address = editor.findViewById(android.R.id.text1);
            EditText model = editor.findViewById(android.R.id.text2);
            EditText key = editor.findViewById(android.R.id.edit);
            assertEquals("https://api.openai.com/v1", address.getText().toString());
            assertEquals("gpt-4o-mini", model.getText().toString());
            assertEquals("", key.getText().toString());
            assertTrue("the key field is masked",
                    (key.getInputType() & android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD) != 0);
            assertTrue(key.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod);
            assertEquals("the key reads in the same face as the other fields", address.getTypeface(), key.getTypeface());
            assertNotEquals(android.graphics.Typeface.MONOSPACE, key.getTypeface());
            assertEquals("no autofill service is offered the key", android.view.View.IMPORTANT_FOR_AUTOFILL_NO,
                    key.getImportantForAutofill());

            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("no key keeps the dialog", editor.isShowing());
            assertEquals("Type your API key, or tap Use Google.", ShadowToast.getTextOfLatestToast());

            address.setText("http://api.example.com/v1");
            key.setText("sk-test-123");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("a key never goes out over plain http", editor.isShowing());
            assertEquals("The address has to start with https://.", ShadowToast.getTextOfLatestToast());
            assertFalse(file.contains("ai_key"));

            address.setText(" https://openrouter.ai/api/v1 ");
            model.setText("deepseek/deepseek-chat");
            EditText style = editor.findViewById(android.R.id.summary);
            assertEquals("", style.getText().toString());
            assertTrue("instructions can run over several lines",
                    (style.getInputType() & android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0);
            style.setText(new String(new char[1001]).replace('\0', 'x'));
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("instructions past the limit keep the dialog", editor.isShowing());
            assertEquals("This field is too long. Use 1000 characters or fewer.", ShadowToast.getTextOfLatestToast());
            assertNotNull("the refusal points at the instructions field", style.getTag());
            style.setText("Keep it casual.\nLeave names as they are.");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals("Translation service saved.", ShadowToast.getTextOfLatestToast());
            assertEquals("Your AI service at openrouter.ai, model deepseek/deepseek-chat.", String.valueOf(row.getSummary()));
            assertEquals("sk-test-123", file.getString("ai_key", null));
            assertEquals("https://openrouter.ai/api/v1", file.getString("ai_address", null));
            assertEquals("Keep it casual.\nLeave names as they are.", file.getString("ai_style", null));
            // Nothing of the service is in the settings a backup or the report reads.
            for (String saved : app.hushtelegram.extension.shared.Utils.getContext()
                    .getSharedPreferences(app.hushtelegram.extension.shared.settings.Setting.PREFERENCES_NAME, 0).getAll().keySet()) {
                assertFalse(saved, saved.contains("ai_") || saved.contains("translate_service"));
            }

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertEquals("the saved key comes back masked", "sk-test-123",
                    ((EditText) editor.findViewById(android.R.id.edit)).getText().toString());
            assertEquals("Keep it casual.\nLeave names as they are.",
                    ((EditText) editor.findViewById(android.R.id.summary)).getText().toString());
            editor.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals("Back to Google's web translate.", ShadowToast.getTextOfLatestToast());
            assertEquals("Google's web translate. Tap to use an AI service with your own key.", String.valueOf(row.getSummary()));
            assertFalse("Use Google forgets the key", file.contains("ai_key"));
        } finally {
            file.edit().clear().commit();
            app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.reset();
        }
    }

    /** The Data Saver row ends with what Android reports when the page opens, each fact on its own. */
    @Test
    public void theDataSaverRowSaysWhatAndroidReportsNow() {
        Context app = RuntimeEnvironment.getApplication();
        DataSaverDownloadsForTests.android(ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED, ConnectivityManager.TYPE_MOBILE);
        assertEquals(DATA_SAVER_SUMMARY + "\nAndroid's Data Saver is on. This network is metered.",
                HushTelegramPreferenceFragment.dataSaverSummary(DataSaverDownloads.status(app)));
        DataSaverDownloadsForTests.android(ConnectivityManager.RESTRICT_BACKGROUND_STATUS_WHITELISTED, ConnectivityManager.TYPE_WIFI);
        assertEquals(DATA_SAVER_SUMMARY + "\nAndroid's Data Saver is on, but Telegram may use data freely. This network isn't metered.",
                HushTelegramPreferenceFragment.dataSaverSummary(DataSaverDownloads.status(app)));
        DataSaverDownloadsForTests.android(ConnectivityManager.RESTRICT_BACKGROUND_STATUS_DISABLED, ConnectivityManager.TYPE_WIFI);
        assertEquals(DATA_SAVER_SUMMARY + "\nAndroid's Data Saver is off. This network isn't metered.",
                HushTelegramPreferenceFragment.dataSaverSummary(DataSaverDownloads.status(app)));
        assertEquals(DATA_SAVER_SUMMARY + "\nAndroid doesn't say whether Data Saver is on. Android doesn't say whether this"
                        + " network is metered.",
                HushTelegramPreferenceFragment.dataSaverSummary(DataSaverDownloads.status(null)));
    }

    /**
     * Flipping the Data Saver switch runs Telegram's download check once the switch is saved, so its
     * queue follows the switch now instead of at the next network change.
     */
    @Test
    public void flippingTheDataSaverSwitchRunsTelegramsCheckOnceItsSaved() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.FASTER_DOWNLOADS);
        Object downloads = new Object();
        List<String> checks = new ArrayList<>();
        DataSaverDownloadsForTests.checkWith(
                checked -> checks.add((checked == downloads) + " " + Settings.DATA_SAVER_DOWNLOADS.get()), downloads);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference row = (SwitchPreference) pageOf(controller).findPreference(Settings.DATA_SAVER_DOWNLOADS.key);
            assertTrue(row.getOnPreferenceChangeListener().onPreferenceChange(row, Boolean.TRUE));
            row.setChecked(true);
            assertEquals("the check waits for the save", Collections.emptyList(), checks);
            ShadowLooper.idleMainLooper();
            assertEquals(Collections.singletonList("true true"), checks);

            assertTrue(row.getOnPreferenceChangeListener().onPreferenceChange(row, Boolean.FALSE));
            row.setChecked(false);
            ShadowLooper.idleMainLooper();
            assertEquals(Arrays.asList("true true", "true false"), checks);
        } finally {
            Settings.DATA_SAVER_DOWNLOADS.resetToDefault();
            DataSaverDownloadsForTests.reset();
        }
    }

    /**
     * Change sticker size brings a row for the size under its switch. A tap lists the four sizes
     * with the saved one checked, and a pick saves it at once and closes the list.
     */
    @Test
    public void theStickerSizeRowListsTheSizesAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.inBuildForTests.remove(PatchFamily.CHANGE_STICKER_SIZE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.CHANGE_STICKER_SIZE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int toggle = indexOfKey(rows, Settings.CHANGE_STICKER_SIZE.key);
            Preference size = rows.get(toggle + 1);
            assertEquals(HushTelegramPreferenceFragment.STICKER_SIZE_ROW, size.getKey());
            assertEquals("Look and feel", String.valueOf(size.getParent().getTitle()));
            assertFalse("it stores nothing itself", size.isPersistent());

            assertTrue(size.getOnPreferenceClickListener().onPreferenceClick(size));
            ShadowLooper.idleMainLooper();
            AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(list.isShowing());
            assertEquals("Sticker size", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            assertEquals(4, choices.getCount());
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
            assertEquals(Arrays.asList("50%", "75%", "125%", "150%"), labels);
            assertEquals("the saved size is checked", 1, choices.getCheckedItemPosition());

            shadowOf(list).clickOnItem(3);
            settle();
            assertFalse(list.isShowing());
            assertEquals(150, (int) Settings.STICKER_SIZE.savedValue());
            assertEquals("150% of Telegram's size", String.valueOf(size.getSummary()));
            assertFalse("picking a size leaves the switch alone", Settings.CHANGE_STICKER_SIZE.savedValue());
        } finally {
            Settings.STICKER_SIZE.resetToDefault();
        }
    }

    /**
     * Change sticker size brings a Sticker panel size row after Keep downloaded stickers when the
     * panel's hooks went in (#110). A tap lists Telegram's size, Large and Larger with the saved one
     * checked, and a pick saves it at once and closes the list. A build whose panel couldn't take the
     * hooks has no row.
     */
    @Test
    public void theStickerPanelSizeRowListsTheSizesAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.CHANGE_STICKER_SIZE);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.KEEP_STICKER_CACHE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(HushTelegramPreferenceFragment.STICKER_PANEL_ROW));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int cache = indexOfKey(rows, Settings.KEEP_STICKER_CACHE.key);
            Preference panel = rows.get(cache + 1);
            assertEquals(HushTelegramPreferenceFragment.STICKER_PANEL_ROW, panel.getKey());
            assertEquals("Look and feel", String.valueOf(panel.getParent().getTitle()));
            assertFalse("it stores nothing itself", panel.isPersistent());

            assertTrue(panel.getOnPreferenceClickListener().onPreferenceClick(panel));
            ShadowLooper.idleMainLooper();
            AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(list.isShowing());
            assertEquals("Sticker panel size", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
            assertEquals(Arrays.asList("Telegram's size", "Large", "Larger"), labels);
            assertEquals("the saved size is checked", 0, choices.getCheckedItemPosition());

            shadowOf(list).clickOnItem(2);
            settle();
            assertFalse(list.isShowing());
            assertEquals(120, (int) Settings.STICKER_PANEL_SIZE.savedValue());
            assertEquals("Larger. A bigger size shows fewer, bigger stickers in the sticker panel and its search. "
                    + "A chat picks this up the next time you open it.", String.valueOf(panel.getSummary()));
            assertFalse("picking a size leaves the switch alone", Settings.CHANGE_STICKER_SIZE.savedValue());
            assertEquals(Integer.valueOf(75), Settings.STICKER_SIZE.savedValue());
        } finally {
            Settings.STICKER_PANEL_SIZE.resetToDefault();
        }
    }

    /**
     * Change sticker size brings a Recent stickers to keep row right after Sticker panel size when
     * the recent stickers' hooks went in (#141). A tap lists Telegram's 20, 50, 100 and 200 with the
     * saved one checked, and a pick saves it at once and closes the list. A build whose recent
     * stickers couldn't take the hooks has no row.
     */
    @Test
    public void theRecentStickersRowListsTheCountsAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.CHANGE_STICKER_SIZE);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.KEEP_STICKER_CACHE,
                PatchFamily.Capability.STICKER_PANEL_SIZE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(HushTelegramPreferenceFragment.RECENT_STICKERS_ROW));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int panel = indexOfKey(rows, HushTelegramPreferenceFragment.STICKER_PANEL_ROW);
            Preference recent = rows.get(panel + 1);
            assertEquals(HushTelegramPreferenceFragment.RECENT_STICKERS_ROW, recent.getKey());
            assertEquals("Look and feel", String.valueOf(recent.getParent().getTitle()));
            assertFalse("it stores nothing itself", recent.isPersistent());

            assertTrue(recent.getOnPreferenceClickListener().onPreferenceClick(recent));
            ShadowLooper.idleMainLooper();
            AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(list.isShowing());
            assertEquals("Recent stickers to keep", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
            assertEquals(Arrays.asList("Telegram's 20", "50", "100", "200"), labels);
            assertEquals("the saved count is checked", 0, choices.getCheckedItemPosition());

            shadowOf(list).clickOnItem(2);
            settle();
            assertFalse(list.isShowing());
            assertEquals(100, (int) Settings.RECENT_STICKERS.savedValue());
            assertEquals("100. The sticker panel's Recently Used section shows up to this many stickers you've sent. "
                    + "Telegram's servers keep their own limit, and any past it stay on this phone only, where a refresh "
                    + "can drop them.", String.valueOf(recent.getSummary()));
            assertFalse("picking a count leaves the switch alone", Settings.CHANGE_STICKER_SIZE.savedValue());
            assertEquals("the panel size stays Telegram's", Integer.valueOf(72), Settings.STICKER_PANEL_SIZE.savedValue());
        } finally {
            Settings.RECENT_STICKERS.resetToDefault();
        }
    }

    /**
     * Save downloaded files brings the gallery folder row under its two switches when its target
     * went in (#30). A tap lists the three choices with the saved one checked, and a pick saves it
     * at once and closes the list.
     */
    @Test
    public void theGalleryFolderRowListsTheFoldersAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_DOWNLOADS);
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.SAVE_DOWNLOADS.key));
            assertNull("a build without the target has no row", page.findPreference(HushTelegramPreferenceFragment.GALLERY_FOLDER_ROW));
        }
        PatchFamily.capabilitiesForTests = null;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            Preference folder = rows.get(indexOfKey(rows, Settings.SAVE_SECRET_CHATS.key) + 1);
            assertEquals(HushTelegramPreferenceFragment.GALLERY_FOLDER_ROW, folder.getKey());
            assertEquals("Playback", String.valueOf(folder.getParent().getTitle()));
            assertFalse("it stores nothing itself", folder.isPersistent());
            assertEquals("Gallery folder", String.valueOf(folder.getTitle()));
            assertEquals("Photos and videos you save to the gallery go to Pictures/Telegram and Movies/Telegram (Telegram's own)."
                    + " Camera photos and automatic saving keep Telegram's folders.", String.valueOf(folder.getSummary()));

            assertTrue(folder.getOnPreferenceClickListener().onPreferenceClick(folder));
            ShadowLooper.idleMainLooper();
            AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(list.isShowing());
            assertEquals("Gallery folder", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
            assertEquals(Arrays.asList("Pictures/Telegram and Movies/Telegram (Telegram's own)", "DCIM/Telegram",
                    "DCIM/Telegram/Photos and DCIM/Telegram/Videos"), labels);
            assertEquals("Telegram's folders are checked", 0, choices.getCheckedItemPosition());

            shadowOf(list).clickOnItem(1);
            settle();
            assertFalse(list.isShowing());
            assertEquals(app.hushtelegram.extension.telegram.misc.GalleryFolder.DCIM, Settings.GALLERY_FOLDER.savedValue());
            assertTrue(String.valueOf(folder.getSummary()).startsWith("Photos and videos you save to the gallery go to DCIM/Telegram."));
            assertFalse("picking a folder leaves the switch alone", Settings.SAVE_DOWNLOADS.savedValue());
            assertTrue("and owes no restart", AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.GALLERY_FOLDER.resetToDefault();
        }
    }

    /**
     * Save downloaded files brings What to copy right under its switch (#57). Every kind starts
     * ticked; unticking some and saving keeps the rest, the summary names what is still copied,
     * and Save with nothing ticked says so and keeps the list open.
     */
    @Test
    public void theWhatToCopyRowTicksTheKindsAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_DOWNLOADS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            Preference kinds = rows.get(indexOfKey(rows, Settings.SAVE_DOWNLOADS.key) + 1);
            assertEquals(HushTelegramPreferenceFragment.SAVE_KINDS_ROW, kinds.getKey());
            assertFalse("it stores nothing itself", kinds.isPersistent());
            assertEquals("What to copy", String.valueOf(kinds.getTitle()));
            assertEquals("Every kind of file.", String.valueOf(kinds.getSummary()));

            AlertDialog list = dialogOf(kinds);
            assertTrue(list.isShowing());
            assertEquals("What to copy", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) {
                labels.add(String.valueOf(choices.getAdapter().getItem(i)));
                assertTrue("every kind starts ticked", choices.isItemChecked(i));
            }
            assertEquals(Arrays.asList("Documents", "Music", "Photos", "Videos", "Voice messages"), labels);

            shadowOf(list).clickOnItem(1);
            shadowOf(list).clickOnItem(3);
            shadowOf(list).clickOnItem(4);
            assertEquals("a tick alone saves nothing", "", Settings.SAVE_KINDS_LEFT_OUT.savedValue());
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(list.isShowing());
            assertEquals("MUSIC,VIDEOS,VOICE", Settings.SAVE_KINDS_LEFT_OUT.savedValue());
            assertEquals("Only Documents and Photos. The rest stay in Telegram.", String.valueOf(kinds.getSummary()));
            assertFalse("ticking kinds leaves the switch alone", Settings.SAVE_DOWNLOADS.savedValue());
            assertTrue("and owes no restart", AbstractPreferenceFragment.restartPending.isEmpty());

            list = dialogOf(kinds);
            assertTrue("the saved kinds come back ticked", list.getListView().isItemChecked(0) && list.getListView().isItemChecked(2));
            assertFalse(list.getListView().isItemChecked(1));
            shadowOf(list).clickOnItem(0);
            shadowOf(list).clickOnItem(2);
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("Tick at least one kind of file.", ShadowToast.getTextOfLatestToast());
            assertTrue("nothing ticked keeps the list open", list.isShowing());
            assertEquals("and saves nothing", "MUSIC,VIDEOS,VOICE", Settings.SAVE_KINDS_LEFT_OUT.savedValue());
        } finally {
            Settings.SAVE_KINDS_LEFT_OUT.resetToDefault();
        }
    }

    /** Send photo in the link preview menu has its own switch, off at first, on builds that can do it (#101). */
    @Test
    public void theLinkPreviewPhotoRowIsOffAndOnlyOnBuildsThatCanSendIt() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.MESSAGE_MENU_REPEAT);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.LINK_PREVIEW_PHOTO);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.LINK_PREVIEW_PHOTO.key);
            assertNotNull(row);
            assertEquals("Add Send photo to the link preview menu", String.valueOf(row.getTitle()));
            assertEquals("When the link preview above the message box has a picture, its menu gets Send photo. The picture "
                    + "goes to the chat with what you typed as its caption, and the preview is removed. Text too long for "
                    + "a caption stays in the box.", String.valueOf(row.getSummary()));
            assertFalse(row.isChecked());
        }
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(Settings.LINK_PREVIEW_PHOTO.key));
        }
    }

    /** View JSON in the message and profile menus has its own switch, off at first, on builds that wrote its stubs (#144). */
    @Test
    public void theViewJsonRowIsOffAndOnlyOnBuildsThatCanReadTheObjects() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.MESSAGE_MENU_REPEAT);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.VIEW_JSON);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.VIEW_JSON.key);
            assertNotNull(row);
            assertEquals("Add View JSON to message and profile menus", String.valueOf(row.getTitle()));
            assertEquals("A message's menu gets View JSON, and so does the menu on a person's, bot's, group's or channel's profile when "
                    + "Show user and chat IDs is in. It shows the Telegram data this phone holds for it, IDs, flags, entities, "
                    + "media and rights included, with a search box, Copy and Share as a .json file.", String.valueOf(row.getSummary()));
            assertFalse(row.isChecked());
        }
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(Settings.VIEW_JSON.key));
        }
    }

    /** View Thread on every reply in a group without a linked channel has its own switch, off at first, on builds that hooked the menu (#161). */
    @Test
    public void theViewThreadRowIsOffAndOnlyOnBuildsWhoseMenuTookTheHook() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.MESSAGE_MENU_REPEAT);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.VIEW_THREAD);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference row = (SwitchPreference) pageOf(controller).findPreference(Settings.MESSAGE_MENU_VIEW_THREAD.key);
            assertNotNull(row);
            assertEquals("Add View Thread to replies in every group", String.valueOf(row.getTitle()));
            assertEquals("In a group with no linked channel, Telegram only opens a reply thread from its first message. This puts "
                    + "Telegram's own View Thread in the menu of every reply as well, opening that same thread.", String.valueOf(row.getSummary()));
            assertFalse(row.isChecked());
        }
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(Settings.MESSAGE_MENU_VIEW_THREAD.key));
        }
    }

    /** The floating Search and Media buttons in a chat each have a switch, both off at first, on builds whose chat screen took the hook (#161). */
    @Test
    public void theChatButtonRowsAreOffAndOnlyOnBuildsWhoseChatTookTheHook() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.MESSAGE_MENU_REPEAT);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHAT_BUTTONS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference search = (SwitchPreference) pageOf(controller).findPreference(Settings.CHAT_SEARCH_BUTTON.key);
            SwitchPreference media = (SwitchPreference) pageOf(controller).findPreference(Settings.CHAT_MEDIA_BUTTON.key);
            assertNotNull(search);
            assertNotNull(media);
            assertEquals("Floating Search button in chats", String.valueOf(search.getTitle()));
            assertEquals("A small round button on the right, just above the message field, that opens Telegram's search in the open chat. "
                    + "It sits above Telegram's own round buttons and steps aside while you type, select messages or search.", String.valueOf(search.getSummary()));
            assertEquals("Floating Media button in chats", String.valueOf(media.getTitle()));
            assertEquals("A small round button above the message field that opens Telegram's shared media screen for the open chat. "
                    + "It sits with the Search button and steps aside while you type, select messages or search.", String.valueOf(media.getSummary()));
            assertFalse(search.isChecked());
            assertFalse(media.isChecked());
        }
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull(pageOf(controller).findPreference(Settings.CHAT_SEARCH_BUTTON.key));
            assertNull(pageOf(controller).findPreference(Settings.CHAT_MEDIA_BUTTON.key));
        }
    }

    /**
     * Free proxies has a switch that turns the proxy off while a VPN is on, and one for Check all
     * now on builds whose proxy screen took the hook, both off at first (#163).
     */
    @Test
    public void theVpnAndCheckAllRowsAreOffAndCheckAllOnlyOnBuildsWhoseProxyScreenTookTheHook() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.FREE_PROXIES);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROXY_CHECK_ALL);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference vpn = (SwitchPreference) pageOf(controller).findPreference(Settings.VPN_PROXY_OFF.key);
            SwitchPreference check = (SwitchPreference) pageOf(controller).findPreference(Settings.PROXY_CHECK_ALL.key);
            assertNotNull(vpn);
            assertNotNull(check);
            assertEquals("Turn off the proxy while a VPN is on", String.valueOf(vpn.getTitle()));
            assertEquals("Check all now on the proxy screen", String.valueOf(check.getTitle()));
            assertFalse(vpn.isChecked());
            assertFalse(check.isChecked());
        }
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNotNull("the VPN switch needs only the patch itself", pageOf(controller).findPreference(Settings.VPN_PROXY_OFF.key));
            assertNull(pageOf(controller).findPreference(Settings.PROXY_CHECK_ALL.key));
        }
    }

    /**
     * The ClearURLs list and redirect skipping change how every cleaned link is cleaned, so they show
     * wherever link cleaning is in the build. Sent links have their own row, only on builds that hooked
     * the send (#142). All three start off.
     */
    @Test
    public void theClearUrlsRowsAreOffAndSentLinksNeedTheSendHook() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.STRIP_LINK_TRACKING);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.SENT_LINK_TRACKING);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            SwitchPreference sent = (SwitchPreference) page.findPreference(Settings.CLEAN_SENT_LINKS.key);
            assertEquals("Clean links in messages you send", String.valueOf(sent.getTitle()));
            assertEquals("Links in a message you send lose their tracking tags before it goes out, links hidden behind "
                    + "words too. Bold, italics and other formatting stay where they were.", String.valueOf(sent.getSummary()));
            SwitchPreference list = (SwitchPreference) page.findPreference(Settings.CLEARURLS_RULES.key);
            assertEquals("Use the ClearURLs list", String.valueOf(list.getTitle()));
            assertEquals("Wherever links are cleaned, the ClearURLs rule list picks which tags go. It knows the tracking "
                    + "tags of about 200 sites and leaves the rest of a link alone. The list is built into this app and "
                    + "never downloaded.", String.valueOf(list.getSummary()));
            SwitchPreference redirects = (SwitchPreference) page.findPreference(Settings.UNWRAP_REDIRECTS.key);
            assertEquals("Skip redirect links", String.valueOf(redirects.getTitle()));
            assertEquals("Wherever links are cleaned, a link that only bounces you through a tracker, like Google's or "
                    + "YouTube's, becomes the address it leads to.", String.valueOf(redirects.getSummary()));
            for (SwitchPreference row : Arrays.asList(sent, list, redirects)) assertFalse(row.getKey(), row.isChecked());
        }
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.CLEAN_SENT_LINKS.key));
            assertNotNull(page.findPreference(Settings.CLEARURLS_RULES.key));
            assertNotNull(page.findPreference(Settings.UNWRAP_REDIRECTS.key));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.OPEN_EXTERNAL_LINKS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.OPEN_EXTERNAL_LINKS.key));
            assertNull(page.findPreference(Settings.CLEARURLS_RULES.key));
            assertNull(page.findPreference(Settings.UNWRAP_REDIRECTS.key));
        }
    }

    /**
     * The Folder icons row sits with the folder tab rows, says what is picked, lists None and the
     * three packs with the saved one checked, and a pick saves at once and closes the list (#53).
     */
    @Test
    public void theFolderIconsRowListsThePacksAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference icons = page.findPreference(HushTelegramPreferenceFragment.FOLDER_ICON_ROW);
            assertNotNull(icons);
            assertFalse("it stores nothing itself", icons.isPersistent());
            assertEquals("Folder icons", String.valueOf(icons.getTitle()));
            assertTrue(String.valueOf(icons.getSummary()).startsWith("None. Icons show beside folder names"));

            assertTrue(icons.getOnPreferenceClickListener().onPreferenceClick(icons));
            ShadowLooper.idleMainLooper();
            AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(list.isShowing());
            assertEquals("Folder icons", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
            assertEquals(Arrays.asList("None", "Regular", "Bold", "Filled"), labels);
            assertEquals("None is checked", 0, choices.getCheckedItemPosition());

            shadowOf(list).clickOnItem(2);
            settle();
            assertFalse(list.isShowing());
            assertEquals(app.hushtelegram.extension.telegram.misc.FolderIcons.BOLD, Settings.FOLDER_ICON_PACK.savedValue());
            assertTrue(String.valueOf(icons.getSummary()).startsWith("Bold. Icons show beside folder names"));
            assertTrue("and owes no restart", AbstractPreferenceFragment.restartPending.isEmpty());
        } finally {
            Settings.FOLDER_ICON_PACK.resetToDefault();
        }
    }

    /**
     * Save downloaded files brings the storage folder switch under the gallery folder row when its
     * target went in (#7). Its summary says whether Android gives Telegram All files access, and
     * turning it on without that opens Android's page for it.
     */
    @Test
    public void theStorageFolderSwitchSaysWhetherAllFilesAccessIsOnAndOpensIt() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_DOWNLOADS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.GALLERY_FOLDER);
        app.hushtelegram.extension.telegram.misc.StorageFolderTest.allFilesAccess(false);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull("a build without the target has no row", pageOf(controller).findPreference(Settings.STORAGE_FOLDER.key));
        }
        PatchFamily.capabilitiesForTests = null;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            SwitchPreference storage = (SwitchPreference) rows.get(indexOfKey(rows, HushTelegramPreferenceFragment.GALLERY_FOLDER_ROW) + 1);
            assertEquals(Settings.STORAGE_FOLDER.key, storage.getKey());
            assertEquals("Playback", String.valueOf(storage.getParent().getTitle()));
            assertEquals("Keep Telegram's files in internal storage", String.valueOf(storage.getTitle()));
            assertFalse(storage.isChecked());
            assertEquals("New photos, videos and files Telegram downloads go to the folder below in Internal storage, where file"
                    + " managers and other apps can open them, instead of Android/data. Files downloaded before stay where they are,"
                    + " and Telegram still opens them from there. Needs All files access and a restart.\nAll files access is off, so Telegram's files stay in Android/data."
                    + " Turning this on opens the setting.", String.valueOf(storage.getSummary()));

            Preference name = rows.get(rows.indexOf(storage) + 1);
            assertEquals(StorageFolderEditor.KEY, name.getKey());
            assertEquals("Folder in internal storage", String.valueOf(name.getTitle()));
            assertEquals("Internal storage/Telegram", String.valueOf(name.getSummary()).replaceAll("[^\\p{ASCII}]", ""));

            assertTrue(storage.getOnPreferenceChangeListener().onPreferenceChange(storage, true));
            android.content.Intent opened = shadowOf(controller.get()).getNextStartedActivity();
            assertEquals(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, opened.getAction());
            assertEquals("package:" + controller.get().getPackageName(), String.valueOf(opened.getData()));
            assertTrue("turning it off opens nothing", storage.getOnPreferenceChangeListener().onPreferenceChange(storage, false));
            assertNull(shadowOf(controller.get()).getNextStartedActivity());

            app.hushtelegram.extension.telegram.misc.StorageFolderTest.allFilesAccess(true);
            try {
                assertTrue(HushTelegramPreferenceFragment.storageFolderSummary(true).endsWith("\nAll files access is on."));
                assertTrue(storage.getOnPreferenceChangeListener().onPreferenceChange(storage, true));
                assertNull("with access there's nothing to open", shadowOf(controller.get()).getNextStartedActivity());
            } finally {
                app.hushtelegram.extension.telegram.misc.StorageFolderTest.allFilesAccess(false);
            }
        } finally {
            Settings.STORAGE_FOLDER.resetToDefault();
        }
    }

    /**
     * A Plus build brings the switch for Plus's own storage folder rows (#125) after the storage
     * folder rows; Telegram builds, which have no such rows, never show it.
     */
    @Test
    public void thePlusStorageRowsSwitchShowsOnlyInAPlusBuildAndStartsOff() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_DOWNLOADS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.STORAGE_FOLDER);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull("a Telegram build has no row", pageOf(controller).findPreference(Settings.PLUS_STORAGE_ROWS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PLUS_STORAGE_ROWS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference plus = (SwitchPreference) pageOf(controller).findPreference(Settings.PLUS_STORAGE_ROWS.key);
            assertNotNull(plus);
            assertEquals("Playback", String.valueOf(plus.getParent().getTitle()));
            assertEquals("Plus's own storage folder settings", String.valueOf(plus.getTitle()));
            assertFalse(plus.isChecked());
            assertTrue(String.valueOf(plus.getSummary()).startsWith("Plus Settings > Shared Media shows Use external main folder,"));
            assertNull("Plus moves its own folder, so the storage folder switch stays out",
                    pageOf(controller).findPreference(Settings.STORAGE_FOLDER.key));
        } finally {
            Settings.PLUS_STORAGE_ROWS.resetToDefault();
        }
    }

    /**
     * Save downloaded files brings the File icons and thumbnails switch last on its page when either
     * of its places went in (#79), and it starts off.
     */
    @Test
    public void theFileIconsSwitchShowsWhenEitherPlaceWentInAndStartsOff() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_DOWNLOADS);
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.SAVE_DOWNLOADS.key));
            assertNull("a build without either place has no row", page.findPreference(Settings.FILE_ICONS.key));
        }
        for (PatchFamily.Capability place : EnumSet.of(PatchFamily.Capability.FILE_ICONS_CHAT, PatchFamily.Capability.FILE_ICONS_SHARED)) {
            PatchFamily.capabilitiesForTests = EnumSet.of(place);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                SwitchPreference icons = (SwitchPreference) pageOf(controller).findPreference(Settings.FILE_ICONS.key);
                assertNotNull(place.name(), icons);
                assertEquals("Playback", String.valueOf(icons.getParent().getTitle()));
                assertEquals("File icons and thumbnails", String.valueOf(icons.getTitle()));
                assertEquals("APK and EXE files get their own icon in chats and in Shared media. Once downloaded, a PDF"
                        + " shows its first page and a video a frame from it. Files with a thumbnail from Telegram keep it.",
                        String.valueOf(icons.getSummary()));
                assertFalse("Telegram's icons stay until someone turns it on", icons.isChecked());
            }
        }
        PatchFamily.capabilitiesForTests = null;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            assertEquals("it comes after the folder rows", indexOfKey(rows, StorageFolderEditor.KEY) + 1,
                    indexOfKey(rows, Settings.FILE_ICONS.key));
        }
    }

    /**
     * Save downloaded files brings Recognize files you already have right after File icons and
     * thumbnails when its hook went in (#79), and it starts off.
     */
    @Test
    public void theKnownFilesSwitchShowsWhenItsHookWentInAndStartsOff() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SAVE_DOWNLOADS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FILE_ICONS_CHAT);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.FILE_ICONS.key));
            assertNull("a build without the hook has no row", page.findPreference(Settings.KNOWN_FILES.key));
        }
        PatchFamily.capabilitiesForTests = null;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference known = (SwitchPreference) pageOf(controller).findPreference(Settings.KNOWN_FILES.key);
            assertNotNull(known);
            assertEquals("Playback", String.valueOf(known.getParent().getTitle()));
            assertEquals("Recognize files you already have", String.valueOf(known.getTitle()));
            assertEquals("A file Telegram already downloaded, in another account for example, shows as downloaded here too"
                    + " when its folders hold one with the same name and size. With Keep Telegram's files in internal storage"
                    + " on, files from before a reinstall count too.", String.valueOf(known.getSummary()));
            assertFalse("Telegram's download buttons stay until someone turns it on", known.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            assertEquals("it comes after the file icons row", indexOfKey(rows, Settings.FILE_ICONS.key) + 1,
                    indexOfKey(rows, Settings.KNOWN_FILES.key));
        }
    }

    /**
     * Translate with an outside service brings a Translate into row under the service (#35). A tap
     * lists Telegram's language and then every language Google's web translate knows, the search
     * finds one by any of its names, and a pick saves it at once and closes the list.
     */
    @Test
    public void theTranslateIntoRowListsEveryLanguageAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.OUTSIDE_TRANSLATE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            Preference row = rows.get(indexOfKey(rows, TranslateServiceEditor.KEY) + 1);
            assertEquals(TranslateTargetPicker.KEY, row.getKey());
            assertEquals("Translate into", String.valueOf(row.getTitle()));
            assertFalse("it stores nothing itself", row.isPersistent());
            assertEquals("Language for outside translations: Telegram's language. Tap to pick another.",
                    String.valueOf(row.getSummary()));

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(list.isShowing());
            assertEquals("Translate into", String.valueOf(shadowOf(list).getTitle()));
            assertEquals("the keyboard makes room rather than covering Cancel",
                    android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
                    list.getWindow().getAttributes().softInputMode & android.view.WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST);
            View decor = list.getWindow().getDecorView();
            EditText search = decor.findViewWithTag(TranslateTargetPicker.SEARCH);
            ListView choices = decor.findViewWithTag(TranslateTargetPicker.LIST);
            assertEquals(app.hushtelegram.extension.telegram.misc.TranslateTarget.LANGUAGES.size() + 1, choices.getCount());
            assertEquals("Telegram's language", String.valueOf(choices.getAdapter().getItem(0)));
            assertEquals("Telegram's language is checked", 0, choices.getCheckedItemPosition());

            // By its name in the app's language, its own name or its code. Persian comes with
            // Afghanistan's, which Google lists as Dari.
            for (String typed : new String[]{"persian", "فارسی"}) {
                search.setText(typed);
                assertEquals(typed, 2, choices.getCount());
                assertTrue(typed, String.valueOf(choices.getAdapter().getItem(persianIn(choices))).endsWith("(Persian)"));
                assertEquals("nothing shown is the saved one", ListView.INVALID_POSITION, choices.getCheckedItemPosition());
            }
            search.setText("Deutsch");
            assertEquals(1, choices.getCount());
            search.setText("zh-TW");
            assertEquals(1, choices.getCount());
            // The phone calls Twi Akan, so the row carries Google's name as well.
            search.setText("Twi");
            assertEquals(1, choices.getCount());
            String twi = String.valueOf(choices.getAdapter().getItem(0));
            assertTrue(twi, twi.contains("Akan") && twi.endsWith("(Twi)"));
            search.setText("");
            assertEquals(app.hushtelegram.extension.telegram.misc.TranslateTarget.LANGUAGES.size() + 1, choices.getCount());
            assertEquals(0, choices.getCheckedItemPosition());

            search.setText("persian");
            choices.performItemClick(null, persianIn(choices), 0);
            assertFalse("a second tap can't land while the pick saves", choices.isEnabled());
            settle();
            assertFalse(list.isShowing());
            assertEquals("fa", Settings.TRANSLATE_TARGET.savedValue());
            assertTrue(String.valueOf(row.getSummary()), String.valueOf(row.getSummary()).contains("(Persian)"));
            assertTrue("and owes no restart", AbstractPreferenceFragment.restartPending.isEmpty());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            ListView again = ShadowAlertDialog.getLatestDialog().getWindow().getDecorView().findViewWithTag(TranslateTargetPicker.LIST);
            int saved = again.getCheckedItemPosition();
            assertTrue("Persian is checked", String.valueOf(again.getAdapter().getItem(saved)).endsWith("(Persian)"));
            assertEquals("and opens in view", saved, again.getSelectedItemPosition());
            ShadowAlertDialog.getLatestDialog().dismiss();
        } finally {
            Settings.TRANSLATE_TARGET.resetToDefault();
        }
    }

    /** Where Persian itself is among the rows shown. */
    private static int persianIn(ListView choices) {
        for (int i = 0; i < choices.getCount(); i++) {
            if (String.valueOf(choices.getAdapter().getItem(i)).endsWith("(Persian)")) return i;
        }
        throw new AssertionError("no Persian row");
    }

    /** A build whose unread counts can't skip the hidden chats says the folder tabs still count them. */
    @Test
    public void hidePickedChatsSaysWhenTheFolderTabsStillCountThem() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDDEN_CHATS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertEquals("The chats you pick below leave All Chats, your folders, archived chats and the forward and share lists. They keep their messages "
                    + "and notifications, search still finds them, and nothing changes on your other devices. Each account "
                    + "keeps its own list. Folder tab counts and the app badge still count their unread messages.",
                    String.valueOf(pageOf(controller).findPreference(Settings.HIDDEN_CHATS.key).getSummary()));
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /** Open restricted channels says what this build backs: restricted chats, a banned channel's web page, or both (#71). */
    @Test
    public void openRestrictedChannelsSaysWhatThisBuildBacks() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.BYPASS_CHANNEL_RESTRICTIONS);
        String restricted = "Channels, groups and messages Telegram says are unavailable for copyright or local law open "
                + "anyway, as long as Telegram still sends them.";
        String banned = "A channel that banned you offers Open on the web, which shows its public posts in your browser.";
        try {
            PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("no row without either", pageOf(controller).findPreference(Settings.OPEN_RESTRICTED_CHATS.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.OPEN_RESTRICTED_CHATS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertEquals(restricted, String.valueOf(pageOf(controller).findPreference(Settings.OPEN_RESTRICTED_CHATS.key).getSummary()));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.BANNED_CHANNEL_WEB);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertEquals(banned, String.valueOf(pageOf(controller).findPreference(Settings.OPEN_RESTRICTED_CHATS.key).getSummary()));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.OPEN_RESTRICTED_CHATS, PatchFamily.Capability.BANNED_CHANNEL_WEB);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                Preference row = pageOf(controller).findPreference(Settings.OPEN_RESTRICTED_CHATS.key);
                assertEquals("Open restricted channels", String.valueOf(row.getTitle()));
                assertEquals(restricted + " " + banned, String.valueOf(row.getSummary()));
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * With the passcode switch on, the chats row, Hide picked chats and the passcode switch each ask for
     * Telegram's passcode before they give way, and a wrong one changes nothing.
     */
    @Test
    public void thePasscodeGuardsTheHiddenChatsPage() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDDEN_CHATS, PatchFamily.Capability.HIDDEN_PASSCODE);
        AppPasscodeForTests.use("2468");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            SwitchPreference passcode = (SwitchPreference) page.findPreference(Settings.HIDDEN_CHATS_PASSCODE.key);
            assertEquals("Passcode for hidden chats", String.valueOf(passcode.getTitle()));
            assertFalse("off until turned on", passcode.isChecked());
            assertTrue(String.valueOf(passcode.getSummary()).contains("guards this settings page"));

            assertTrue("turning it on needs a passcode to exist", passcode.getOnPreferenceChangeListener().onPreferenceChange(passcode, true));
            Settings.HIDDEN_CHATS_PASSCODE.save(true);
            Settings.HIDDEN_CHATS.save(true);
            Preference row = page.findPreference(HushTelegramPreferenceFragment.HIDDEN_CHATS_ROW);
            Preference hide = page.findPreference(Settings.HIDDEN_CHATS.key);

            assertFalse("showing the chats again asks first", hide.getOnPreferenceChangeListener().onPreferenceChange(hide, false));
            AlertDialog prompt = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(prompt.isShowing());
            assertEquals("Passcode needed", String.valueOf(shadowOf(prompt).getTitle()));
            ((android.widget.EditText) prompt.findViewById(android.R.id.edit)).setText("1111");
            prompt.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            assertTrue("a wrong passcode keeps the prompt", prompt.isShowing());
            assertTrue("and the switch on", Settings.HIDDEN_CHATS.get());
            ((android.widget.EditText) prompt.findViewById(android.R.id.edit)).setText("2468");
            prompt.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            assertFalse("the right one closes it", prompt.isShowing());
            assertFalse("and turns the switch off", ((SwitchPreference) hide).isChecked());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            AlertDialog second = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertEquals("the list sits behind the passcode too", "Passcode needed", String.valueOf(shadowOf(second).getTitle()));
            assertEquals("Locked with your Telegram passcode.", String.valueOf(row.getSummary()));
        } finally {
            AppPasscodeForTests.restore();
            Settings.HIDDEN_CHATS_PASSCODE.resetToDefault();
            Settings.HIDDEN_CHATS.resetToDefault();
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /** Without a Telegram passcode the switch refuses to turn on, and says why. */
    @Test
    public void thePasscodeSwitchNeedsAPasscodeToExist() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDDEN_CHATS, PatchFamily.Capability.HIDDEN_PASSCODE);
        AppPasscodeForTests.use(null);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference passcode = pageOf(controller).findPreference(Settings.HIDDEN_CHATS_PASSCODE.key);
            assertFalse(passcode.getOnPreferenceChangeListener().onPreferenceChange(passcode, true));
        } finally {
            AppPasscodeForTests.restore();
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * Hide accounts lists the signed-in accounts to tick, says what it does and doesn't do, refuses
     * to hide every account, and asks for the passcode once the lock is on.
     */
    @Test
    public void hideAccountsPicksAccountsAndKeepsOneShowing() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDDEN_ACCOUNTS, PatchFamily.Capability.HIDDEN_PASSCODE);
        HiddenAccountsForTests.signedIn(0, "Work", "Home");
        AppPasscodeForTests.use("2468");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference hide = page.findPreference(Settings.HIDE_ACCOUNTS.key);
            assertEquals("Hide accounts", String.valueOf(hide.getTitle()));
            String summary = String.valueOf(hide.getSummary());
            assertTrue(summary, summary.contains("stays signed in"));
            assertTrue(summary, summary.contains("notifications follow Telegram's own settings"));
            Preference row = page.findPreference(HushTelegramPreferenceFragment.HIDDEN_ACCOUNTS_ROW);
            assertEquals("No accounts hidden yet.", String.valueOf(row.getSummary()));

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertEquals("Accounts to hide", String.valueOf(shadowOf(list).getTitle()));
            assertEquals(2, list.getListView().getCount());
            shadowOf(list).clickOnItem(0);
            shadowOf(list).clickOnItem(1);
            ShadowToast.reset();
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("every account can't go", list.isShowing());
            assertEquals("Keep at least one account showing.", ShadowToast.getTextOfLatestToast());
            assertTrue(HiddenAccounts.hidden().isEmpty());

            shadowOf(list).clickOnItem(1);
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(list.isShowing());
            assertEquals(java.util.Collections.singleton(1000L), HiddenAccounts.hidden());
            assertEquals("Work", String.valueOf(row.getSummary()));

            Settings.HIDDEN_ACCOUNTS_LOCK.save(true);
            Settings.HIDE_ACCOUNTS.save(true);
            assertFalse("showing the accounts again asks first", hide.getOnPreferenceChangeListener().onPreferenceChange(hide, false));
            assertEquals("Passcode needed", String.valueOf(shadowOf((AlertDialog) ShadowAlertDialog.getLatestDialog()).getTitle()));
            ShadowAlertDialog.reset();
            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            assertEquals("the list sits behind the passcode too", "Passcode needed",
                    String.valueOf(shadowOf((AlertDialog) ShadowAlertDialog.getLatestDialog()).getTitle()));
        } finally {
            AppPasscodeForTests.restore();
            HiddenAccountsForTests.restore();
            Settings.HIDDEN_ACCOUNTS_LOCK.resetToDefault();
            Settings.HIDE_ACCOUNTS.resetToDefault();
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * The ignore list sits under Hide blocked users in groups when the build also has the profile
     * menu's hook: a switch, and an Ignored users row that lists the people on it. A tap on one takes
     * them off at once and says so (#127).
     */
    @Test
    public void ignoredUsersListsEveryoneAndATapTakesThemOff() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BLOCKED_IN_GROUPS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                assertNotNull(page.findPreference(Settings.HIDE_BLOCKED_IN_GROUPS.key));
                assertNull("no profile menu, no switch", page.findPreference(Settings.IGNORE_LIST.key));
                assertNull("and no list", page.findPreference(HushTelegramPreferenceFragment.IGNORED_USERS_ROW));
            }

            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.IGNORE_LIST.key);
                assertEquals("Ignore list for groups", String.valueOf(toggle.getTitle()));
                assertFalse("off until turned on", toggle.isChecked());
                Preference row = page.findPreference(HushTelegramPreferenceFragment.IGNORED_USERS_ROW);
                assertEquals("Ignored users", String.valueOf(row.getTitle()));
                assertEquals("Nobody ignored yet", String.valueOf(row.getSummary()));

                ShadowAlertDialog.reset();
                ShadowToast.reset();
                assertNull("nobody to list", dialogOf(row));
                assertEquals("Nobody ignored yet", ShadowToast.getTextOfLatestToast());

                // Ignored from a profile while the page waited behind it: back on the page, the row counts them.
                Settings.IGNORED_USERS.save("42,43");
                controller.pause().resume();
                assertEquals("2 people ignored", String.valueOf(row.getSummary()));
                AlertDialog list = dialogOf(row);
                assertEquals("Tap someone to stop ignoring them", String.valueOf(shadowOf(list).getTitle()));
                assertEquals("Close", String.valueOf(list.getButton(AlertDialog.BUTTON_NEGATIVE).getText()));
                ListView choices = list.getListView();
                assertEquals(2, choices.getCount());
                assertEquals("User ID 43", String.valueOf(choices.getAdapter().getItem(0)));
                assertEquals("User ID 42", String.valueOf(choices.getAdapter().getItem(1)));

                shadowOf(list).clickOnItem(0);
                ShadowLooper.idleMainLooper();
                assertEquals("No longer ignored", ShadowToast.getTextOfLatestToast());
                assertEquals("42", Settings.IGNORED_USERS.get());
                assertEquals("1 person ignored", String.valueOf(row.getSummary()));
            }
        } finally {
            Settings.IGNORED_USERS.resetToDefault();
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * Hide stickers and forwards you pick sits under Hide for me when the build also has View JSON's
     * stub: a switch, off at first, and a Hidden stickers and sources row that lists what was picked.
     * A tap on one shows it again at once and says so (#128).
     */
    @Test
    public void hiddenStickersAndSourcesListEveryPickAndATapShowsItAgain() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.MESSAGE_MENU_REPEAT);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDE_FOR_ME);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                assertNotNull(page.findPreference(Settings.MESSAGE_MENU_HIDE.key));
                assertNull("no View JSON stub, no switch", page.findPreference(Settings.HIDE_PICKED.key));
                assertNull("and no list", page.findPreference(HushTelegramPreferenceFragment.PICKED_FILTERS_ROW));
            }

            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.VIEW_JSON);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.HIDE_PICKED.key);
                assertEquals("Hide stickers and forwards you pick", String.valueOf(toggle.getTitle()));
                assertEquals("A message's menu in groups and channels gets Hide this sticker, GIF or media, Hide this sticker "
                        + "pack and Hide forwards from this source. What you pick is left out of every group and channel on "
                        + "this phone, from the next time a chat opens. Your own messages stay, and nothing is sent to Telegram.",
                        String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                Preference row = page.findPreference(HushTelegramPreferenceFragment.PICKED_FILTERS_ROW);
                assertEquals("Hidden stickers and sources", String.valueOf(row.getTitle()));
                assertEquals("Nothing hidden yet", String.valueOf(row.getSummary()));
                assertSame(toggle.getParent(), row.getParent());
                assertEquals(toggle.getOrder() + 1, row.getOrder());

                ShadowAlertDialog.reset();
                ShadowToast.reset();
                assertNull("nothing to list", dialogOf(row));
                assertEquals("Nothing hidden yet", ShadowToast.getTextOfLatestToast());

                // Picked in a chat while the page waited behind it: back on the page, the row counts them.
                Settings.PICKED_FILTERS.save("s\t55\t\nf\t-77\tNews");
                controller.pause().resume();
                assertEquals("2 entries", String.valueOf(row.getSummary()));
                AlertDialog list = dialogOf(row);
                assertEquals("Tap one to show it again", String.valueOf(shadowOf(list).getTitle()));
                assertEquals("Close", String.valueOf(list.getButton(AlertDialog.BUTTON_NEGATIVE).getText()));
                ListView choices = list.getListView();
                assertEquals(2, choices.getCount());
                assertEquals("Forwards from News", String.valueOf(choices.getAdapter().getItem(0)));
                assertEquals("Sticker 55", String.valueOf(choices.getAdapter().getItem(1)));

                shadowOf(list).clickOnItem(0);
                ShadowLooper.idleMainLooper();
                assertEquals("Shown again", ShadowToast.getTextOfLatestToast());
                assertEquals("s\t55\t", Settings.PICKED_FILTERS.get());
                assertEquals("1 entry", String.valueOf(row.getSummary()));
            }
        } finally {
            Settings.PICKED_FILTERS.resetToDefault();
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * Special contacts sits under Show user and chat IDs when the build has its hooks: a switch, and
     * a Tracked people row that lists the account's people. A person's history clears or stops
     * tracking at once and says so.
     */
    @Test
    public void trackedPeopleListsEveryoneAndOpensTheirHistory() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SHOW_LOCAL_IDS);
        SpecialContactsForTests.fresh();
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                assertNotNull(page.findPreference(Settings.PROFILE_DATA_CENTER.key));
                assertNull("a build without the hooks has no switch", page.findPreference(Settings.SPECIAL_CONTACTS.key));
                assertNull("and no list", page.findPreference(HushTelegramPreferenceFragment.SPECIAL_CONTACTS_ROW));
            }

            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.SPECIAL_CONTACTS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.SPECIAL_CONTACTS.key);
                assertEquals("Special contacts", String.valueOf(toggle.getTitle()));
                assertFalse("off until turned on", toggle.isChecked());
                String summary = String.valueOf(toggle.getSummary());
                assertTrue(summary, summary.contains("Track this user") && summary.contains("stays on this phone"));
                Preference row = page.findPreference(HushTelegramPreferenceFragment.SPECIAL_CONTACTS_ROW);
                assertEquals("Tracked people", String.valueOf(row.getTitle()));
                assertEquals("Nobody yet. Track someone from their profile's menu.", String.valueOf(row.getSummary()));

                ShadowAlertDialog.reset();
                ShadowToast.reset();
                assertNull("nobody to list", dialogOf(row));
                assertEquals("Nobody tracked yet", ShadowToast.getTextOfLatestToast());

                // Tracked from a profile while the page waited behind it: back on the page, the row counts them.
                SpecialContactsForTests.track(42, "Ann Lee", "@ann");
                SpecialContactsForTests.track(43, null, null);
                controller.pause().resume();
                assertEquals("2 people tracked", String.valueOf(row.getSummary()));
                AlertDialog list = dialogOf(row);
                assertEquals("Tracked people", String.valueOf(shadowOf(list).getTitle()));
                assertEquals("Close", String.valueOf(list.getButton(AlertDialog.BUTTON_NEGATIVE).getText()));
                ListView choices = list.getListView();
                assertEquals(2, choices.getCount());
                assertEquals("Ann Lee\n@ann · User ID 42", String.valueOf(choices.getAdapter().getItem(0)));
                assertEquals("User ID 43", String.valueOf(choices.getAdapter().getItem(1)));

                shadowOf(list).clickOnItem(0);
                ShadowLooper.idleMainLooper();
                AlertDialog history = ShadowAlertDialog.getLatestAlertDialog();
                assertEquals("Ann Lee", String.valueOf(shadowOf(history).getTitle()));
                String lines = String.valueOf(shadowOf(history).getMessage());
                assertTrue(lines, lines.endsWith("  Started tracking"));
                assertEquals("Close", String.valueOf(history.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
                assertEquals("Clear history", String.valueOf(history.getButton(AlertDialog.BUTTON_NEUTRAL).getText()));
                assertEquals("Stop tracking", String.valueOf(history.getButton(AlertDialog.BUTTON_NEGATIVE).getText()));
                history.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
                ShadowLooper.idleMainLooper();
                assertEquals("History cleared", ShadowToast.getTextOfLatestToast());
                assertEquals(0, SpecialContactsForTests.events(42));
                assertTrue("still tracked", SpecialContactsForTests.tracked(42));

                shadowOf(dialogOf(row)).clickOnItem(0);
                ShadowLooper.idleMainLooper();
                history = ShadowAlertDialog.getLatestAlertDialog();
                assertEquals("No history yet", String.valueOf(shadowOf(history).getMessage()));
                history.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
                ShadowLooper.idleMainLooper();
                assertEquals("Stopped tracking", ShadowToast.getTextOfLatestToast());
                assertFalse(SpecialContactsForTests.tracked(42));
                assertEquals("1 person tracked", String.valueOf(row.getSummary()));
                assertEquals(1, dialogOf(row).getListView().getCount());
            }
        } finally {
            SpecialContactsForTests.restore();
            Settings.SPECIAL_CONTACTS.resetToDefault();
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /** The registration month gets its own switch, off until turned on, only in a build where its hook went in. */
    @Test
    public void registrationMonthHasItsOwnSwitchWhenItsHookIsIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SHOW_LOCAL_IDS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("a build without the hook has no switch", pageOf(controller).findPreference(Settings.REGISTRATION_DATE.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.REGISTRATION_DATE);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                SwitchPreference toggle = (SwitchPreference) pageOf(controller).findPreference(Settings.REGISTRATION_DATE.key);
                assertEquals("Show when an account was made", String.valueOf(toggle.getTitle()));
                assertEquals("A person's profile menu also shows about which month they joined Telegram, worked out from their "
                        + "user ID. It's an estimate, and nothing is asked of Telegram. Bots, groups and channels get none.",
                        String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /** Member join dates get their own switch, off until turned on, only in a build where their hooks went in. */
    @Test
    public void memberJoinDatesHaveTheirOwnSwitchWhenTheirHooksAreIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SHOW_LOCAL_IDS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("a build without the hooks has no switch", pageOf(controller).findPreference(Settings.MEMBER_JOIN_DATES.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.MEMBER_JOIN_DATES);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                SwitchPreference toggle = (SwitchPreference) pageOf(controller).findPreference(Settings.MEMBER_JOIN_DATES.key);
                assertEquals("Show when members joined", String.valueOf(toggle.getTitle()));
                assertEquals("A group's member lists, on its profile and its Members page, also show when each person joined, "
                        + "next to their last seen. The date comes with the list, so nothing more is asked of Telegram. "
                        + "Admins and the owner keep their role.", String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /** Forward dates get their own switch, off until turned on, only in a build where their hooks went in (#79). */
    @Test
    public void forwardDatesHaveTheirOwnSwitchWhenTheirHooksAreIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SHOW_LOCAL_IDS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.MEMBER_JOIN_DATES);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("a build without the hooks has no switch", pageOf(controller).findPreference(Settings.FORWARD_DATES.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.MEMBER_JOIN_DATES,
                    PatchFamily.Capability.FORWARD_DATES);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.FORWARD_DATES.key);
                assertEquals("Show when forwards were first sent", String.valueOf(toggle.getTitle()));
                assertEquals("A forwarded message's header also shows the date and time it was first sent, after Forwarded from. "
                        + "The date comes with the message, so nothing more is asked of Telegram.", String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                // It sits right under the member join dates switch.
                SwitchPreference joined = (SwitchPreference) page.findPreference(Settings.MEMBER_JOIN_DATES.key);
                assertSame(joined.getParent(), toggle.getParent());
                assertEquals(joined.getOrder() + 1, toggle.getOrder());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /** Rename on this phone gets its own switch, off until turned on, only in a build where its hooks went in (#104). */
    @Test
    public void renameOnThisPhoneHasItsOwnSwitchWhenItsHooksAreIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SHOW_LOCAL_IDS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.SPECIAL_CONTACTS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("a build without the hooks has no switch", pageOf(controller).findPreference(Settings.LOCAL_NAMES.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.SPECIAL_CONTACTS,
                    PatchFamily.Capability.LOCAL_NAMES);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.LOCAL_NAMES.key);
                assertEquals("Rename on this phone", String.valueOf(toggle.getTitle()));
                assertEquals("A profile's menu and the chat list's long press menu get Rename on this phone. The name you give a "
                        + "person, bot, group or channel shows in place of theirs everywhere in Telegram on this phone. "
                        + "Telegram and the other person never see it.", String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                // It sits right under Special contacts' list.
                Preference tracked = page.findPreference(HushTelegramPreferenceFragment.SPECIAL_CONTACTS_ROW);
                assertSame(tracked.getParent(), toggle.getParent());
                assertEquals(tracked.getOrder() + 1, toggle.getOrder());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /** The administrators list gets its own switch, off until turned on, right under Rename on this phone, only in a build where its stubs went in (#143). */
    @Test
    public void theAdministratorsListHasItsOwnSwitchWhenItsStubsAreIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SHOW_LOCAL_IDS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.LOCAL_NAMES);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("a build without the stubs has no switch", pageOf(controller).findPreference(Settings.ADMIN_LIST.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.LOCAL_NAMES,
                    PatchFamily.Capability.ADMIN_LIST);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.ADMIN_LIST.key);
                assertEquals("Show a group's or channel's administrators", String.valueOf(toggle.getTitle()));
                assertEquals("A group's or channel's profile menu gets Administrators, with the count, even when you aren't an "
                        + "admin there. It lists each admin with their title, and tapping one shows the admin rights "
                        + "Telegram reports for them. Telegram is asked for the list when you open it. Some chats only "
                        + "share it with their admins.", String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                // It sits right under Copy profile names, which every build with the ID rows has.
                Preference copy = page.findPreference(Settings.COPY_PROFILE_NAME.key);
                assertSame(copy.getParent(), toggle.getParent());
                assertEquals(copy.getOrder() + 1, toggle.getOrder());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * Copy profile names gets its own switch, off until turned on, last on the IDs section. Its menu
     * row rides on the ID rows, so every build has it; the summary names the long press only in a
     * build where that hook went in (#145).
     */
    @Test
    public void copyProfileNamesHasItsOwnSwitchThatNamesTheLongPressOnlyWhereItWentIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.SHOW_LOCAL_IDS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.LOCAL_NAMES);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.COPY_PROFILE_NAME.key);
                assertEquals("Copy profile names", String.valueOf(toggle.getTitle()));
                assertEquals("A profile's menu gets Copy name, which copies the name of a person, bot, group or channel.",
                        String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                // It sits right under Rename on this phone.
                Preference rename = page.findPreference(Settings.LOCAL_NAMES.key);
                assertSame(rename.getParent(), toggle.getParent());
                assertEquals(rename.getOrder() + 1, toggle.getOrder());
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.PROFILE_NAME_PRESS);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                SwitchPreference toggle = (SwitchPreference) pageOf(controller).findPreference(Settings.COPY_PROFILE_NAME.key);
                assertEquals("Long press the name at the top of a person's, bot's, group's or channel's profile to copy it. "
                        + "The profile's menu gets Copy name too.", String.valueOf(toggle.getSummary()));
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
            Settings.COPY_PROFILE_NAME.resetToDefault();
        }
    }

    /** Hide selected messages gets its own switch under Select all, off until turned on, only where the bar's Hide for me went in (#129). */
    @Test
    public void hideSelectedMessagesHasItsOwnSwitchOnlyWhereTheBarsHideWentIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.MESSAGE_MENU_REPEAT);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.SELECT_ALL);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("a build without the bar's Hide for me has no switch", pageOf(controller).findPreference(Settings.SELECTION_HIDE.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.SELECT_ALL,
                    PatchFamily.Capability.SELECTION_HIDE);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.SELECTION_HIDE.key);
                assertEquals("Hide selected messages", String.valueOf(toggle.getTitle()));
                assertEquals("Adds a Hide for me button to the bar that shows while you pick messages. Everything you picked leaves the chat"
                        + " on this phone at once, with nothing sent to Telegram. Works while Add Hide for me to the message menu is on.",
                        String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                Preference all = page.findPreference(Settings.SELECT_ALL.key);
                assertSame(all.getParent(), toggle.getParent());
                assertEquals(all.getOrder() + 1, toggle.getOrder());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * Change avatar size gets its own switch, off until turned on, and its Avatar size row right
     * under it, only in a build where the avatar hook went in. A pick saves at once (#89).
     */
    @Test
    public void changeAvatarSizeHasItsSwitchAndSizeRowWhenItsHookIsIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDDEN_CHATS, PatchFamily.Capability.SORT_BY_DATE);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                assertNull("a build without the hook has no switch", page.findPreference(Settings.CHAT_LIST_AVATAR.key));
                assertNull("and no size row", page.findPreference(HushTelegramPreferenceFragment.AVATAR_SIZE_ROW));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDDEN_CHATS, PatchFamily.Capability.SORT_BY_DATE,
                    PatchFamily.Capability.CHAT_LIST_AVATAR);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                List<Preference> rows = new ArrayList<>();
                collect(page.getPreferenceScreen(), rows);
                int at = indexOfKey(rows, Settings.CHAT_LIST_AVATAR.key);
                SwitchPreference toggle = (SwitchPreference) rows.get(at);
                assertEquals("Change avatar size", String.valueOf(toggle.getTitle()));
                assertEquals("Chat pictures in the chat list show at the size you pick below. Each row keeps its height, "
                        + "and the picture stays centered where Telegram puts it.", String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                assertSame("it comes after the date order's switches", page.findPreference(Settings.SORT_OLDEST_FIRST.key), rows.get(at - 1));
                Preference size = rows.get(at + 1);
                assertEquals(HushTelegramPreferenceFragment.AVATAR_SIZE_ROW, size.getKey());
                assertEquals("Avatar size", String.valueOf(size.getTitle()));
                assertEquals("80% of Telegram's size", String.valueOf(size.getSummary()));
                assertSame(toggle.getParent(), size.getParent());
                assertFalse("it stores nothing itself", size.isPersistent());

                assertTrue(size.getOnPreferenceClickListener().onPreferenceClick(size));
                ShadowLooper.idleMainLooper();
                AlertDialog list = (AlertDialog) ShadowAlertDialog.getLatestDialog();
                assertEquals("Avatar size", String.valueOf(shadowOf(list).getTitle()));
                ListView choices = list.getListView();
                List<String> labels = new ArrayList<>();
                for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
                assertEquals(Arrays.asList("70%", "80%", "90%", "110%", "120%"), labels);
                assertEquals("the saved size is checked", 1, choices.getCheckedItemPosition());
                shadowOf(list).clickOnItem(4);
                settle();
                assertFalse(list.isShowing());
                assertEquals(120, (int) Settings.CHAT_LIST_AVATAR_SIZE.savedValue());
                assertEquals("120% of Telegram's size", String.valueOf(size.getSummary()));
                assertFalse("picking a size leaves the switch alone", Settings.CHAT_LIST_AVATAR.savedValue());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
            Settings.CHAT_LIST_AVATAR_SIZE.resetToDefault();
        }
    }

    /**
     * Open Saved Messages on its media sits on the Chat list page after the avatar size, off until
     * turned on, only in a build where its hook went in (#103).
     */
    @Test
    public void savedMessagesOnItsMediaHasItsSwitchWhenItsHookIsIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHAT_LIST_AVATAR);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNull("a build without the hook has no switch", pageOf(controller).findPreference(Settings.SAVED_MEDIA_FIRST.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHAT_LIST_AVATAR,
                    PatchFamily.Capability.SAVED_MEDIA_FIRST);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                List<Preference> rows = new ArrayList<>();
                collect(page.getPreferenceScreen(), rows);
                int at = indexOfKey(rows, Settings.SAVED_MEDIA_FIRST.key);
                SwitchPreference toggle = (SwitchPreference) rows.get(at);
                assertEquals("Open Saved Messages on its media", String.valueOf(toggle.getTitle()));
                assertEquals("Tapping Saved Messages in the chat list opens its shared media page, with your saved chats, "
                        + "media, files, links, music and voice messages. To open the chat itself, tap the menu on the "
                        + "Chats tab and pick View as Messages.", String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                assertEquals("it comes after Avatar size", HushTelegramPreferenceFragment.AVATAR_SIZE_ROW, rows.get(at - 1).getKey());
                assertEquals(HushTelegramPreferenceFragment.FOLDER_ICON_ROW, rows.get(at + 1).getKey());
                assertSame(page.findPreference(Settings.CHAT_LIST_AVATAR.key).getParent(), toggle.getParent());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
        }
    }

    /**
     * Do Not Disturb in the chat list menu sits under Proxy in the chat list menu, off until turned
     * on, only in a build where its hooks went in, and each change of it starts with Do Not Disturb
     * off (#79).
     */
    @Test
    public void doNotDisturbHasItsOwnSwitchUnderProxyWhenItsHooksAreIn() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.PROXY_MENU);
        try {
            PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                assertNotNull(page.findPreference(Settings.PROXY_MENU.key));
                assertNull("a build without the hooks has no switch", page.findPreference(Settings.DND_MENU.key));
            }
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.DO_NOT_DISTURB);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                SwitchPreference toggle = (SwitchPreference) page.findPreference(Settings.DND_MENU.key);
                assertEquals("Do Not Disturb in the chat list menu", String.valueOf(toggle.getTitle()));
                assertEquals("Adds Do Not Disturb to the menu at the top of the chat list. While it's on, no message "
                        + "notification shows or makes a sound, and messages still arrive. Calls ring as usual.",
                        String.valueOf(toggle.getSummary()));
                assertFalse("off until turned on", toggle.isChecked());
                assertSame(page.findPreference(Settings.PROXY_MENU.key).getParent(), toggle.getParent());
                app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.on(true);
                assertTrue(toggle.getOnPreferenceChangeListener().onPreferenceChange(toggle, true));
                assertFalse("a change of the switch starts with it off",
                        app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.isOn());
            }
        } finally {
            PatchFamily.capabilitiesForTests = null;
            app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.forget();
        }
    }

    /**
     * Hide folder tab counters brings the folder at launch switch and, under it, a row that lists
     * All Chats and the account's folders and saves the pick for the account shown.
     */
    @Test
    public void theFolderToOpenRowListsTheFoldersAndSavesThePick() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNull("a build without the target has no switch", page.findPreference(Settings.LAUNCH_FOLDER.key));
            assertNull("or row", page.findPreference(HushTelegramPreferenceFragment.LAUNCH_FOLDER_ROW));
            assertNull("or Hide All Chats", page.findPreference(Settings.HIDE_ALL_CHATS.key));
        }
        PatchFamily.capabilitiesForTests = null;
        LaunchFolderForTests.signedIn(1000, "Work", "Friends");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int toggle = indexOfKey(rows, Settings.LAUNCH_FOLDER.key);
            Preference folder = rows.get(toggle + 1);
            assertEquals(HushTelegramPreferenceFragment.LAUNCH_FOLDER_ROW, folder.getKey());
            assertSame(rows.get(toggle).getParent(), folder.getParent());
            // Hide All Chats right under the row, since it opens on that pick.
            assertEquals(Settings.HIDE_ALL_CHATS.key, rows.get(toggle + 2).getKey());
            assertFalse("it stores nothing itself", folder.isPersistent());
            assertEquals("All Chats", String.valueOf(folder.getSummary()));

            AlertDialog list = dialogOf(folder);
            assertTrue(list.isShowing());
            assertEquals("Folder to open", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
            assertEquals(Arrays.asList("All Chats", "Work", "Friends"), labels);
            assertEquals("nothing picked yet", 0, choices.getCheckedItemPosition());

            shadowOf(list).clickOnItem(2);
            settle();
            assertFalse(list.isShowing());
            // Saved with its name, so a folder made later in its place isn't taken for it.
            assertEquals(2, LaunchFolder.picked(1000).id);
            assertEquals("Friends", LaunchFolder.picked(1000).name);
            assertEquals("Friends", String.valueOf(folder.getSummary()));
            assertFalse("picking a folder leaves the switch alone", Settings.LAUNCH_FOLDER.savedValue());

            list = dialogOf(folder);
            assertEquals("the pick is checked", 2, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(0);
            settle();
            assertNull(LaunchFolder.picked(1000));
            assertEquals("All Chats", String.valueOf(folder.getSummary()));

            // Signed out, no folders yet, or folders that can't be read: a note instead of a list.
            for (Object[] state : new Object[][]{{0L, "Sign in to Telegram first."}, {1000L, "You don't have any folders yet."},
                    {-1L, "Couldn't read your folders."}}) {
                if ((Long) state[0] < 0) LaunchFolderForTests.unreadable();
                else LaunchFolderForTests.signedIn((Long) state[0]);
                ShadowToast.reset();
                ShadowAlertDialog.reset();
                assertTrue(folder.getOnPreferenceClickListener().onPreferenceClick(folder));
                ShadowLooper.idleMainLooper();
                assertNull(ShadowAlertDialog.getLatestAlertDialog());
                assertEquals(state[1], ShadowToast.getTextOfLatestToast());
            }
            // The page still builds, and the row names All Chats.
            assertEquals("All Chats", HushTelegramPreferenceFragment.launchFolderSummary());
        } finally {
            LaunchFolderForTests.restore();
        }
    }

    /** With Hide All Chats on and All Chats still in the tabs, its summary names why the chat list kept it (#38). */
    @Test
    public void hideAllChatsNamesWhyTheChatListKeptAllChats() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS, PatchFamily.HIDE_CONTACTS_TAB);
        String base = HushTelegramPreferenceFragment.hideAllChatsSummary();
        String sideMenu = base + " All Chats is still showing because it holds your only way to Archived Chats. Turn on "
                + "the side menu to give the archive another way in.";
        Settings.HIDE_ALL_CHATS.save(true);
        try {
            assertNull("a list that leaves it out", LaunchFolderForTests.built(true, "Work"));
            assertEquals(base, HushTelegramPreferenceFragment.hideAllChatsSummary());

            assertEquals(LaunchFolder.Kept.NO_FOLDER, LaunchFolderForTests.built(true));
            assertEquals(base + " All Chats is still showing because this account has no folder of its own to open, or "
                    + "each one is locked.", HushTelegramPreferenceFragment.hideAllChatsSummary());

            assertEquals(LaunchFolder.Kept.NO_ARCHIVE, LaunchFolderForTests.built(false, "Work"));
            assertEquals(sideMenu, HushTelegramPreferenceFragment.hideAllChatsSummary());
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertEquals("the page's row", sideMenu,
                        String.valueOf(pageOf(controller).findPreference(Settings.HIDE_ALL_CHATS.key).getSummary()));
            }
            // A build without the side menu has the menu entry as its other way in.
            PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDE_ALL_CHATS);
            assertEquals(base + " All Chats is still showing because it holds your only way to Archived Chats. Patch "
                    + "again with Disable pull to archive to give the archive another way in.",
                    HushTelegramPreferenceFragment.hideAllChatsSummary());
            PatchFamily.capabilitiesForTests = null;

            // Tabs the stubs can't read.
            LaunchFolderForTests.signedIn(1000, "Work");
            LaunchFolder.firstTabs(new Object());
            assertEquals(LaunchFolder.Kept.NO_STRIP, LaunchFolder.kept());
            assertEquals(base + " All Chats is still showing because the folder tabs couldn't be read. The diagnostic "
                    + "report has the details.", HushTelegramPreferenceFragment.hideAllChatsSummary());

            // Turned off, the summary only says what the switch does.
            Settings.HIDE_ALL_CHATS.save(false);
            assertEquals(base, HushTelegramPreferenceFragment.hideAllChatsSummary());
        } finally {
            LaunchFolderForTests.restore();
            Settings.HIDE_ALL_CHATS.resetToDefault();
        }
    }

    /**
     * Hide folder tab counters also brings the hidden chats switch and, under it, a row that lists
     * the account's chats, archived ones included, and saves the ticked ones for that account.
     */
    @Test
    public void theChatsToHideRowListsTheChatsAndSavesTheTicks() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNull("a build without the hook has no switch", page.findPreference(Settings.HIDDEN_CHATS.key));
            assertNull("or row", page.findPreference(HushTelegramPreferenceFragment.HIDDEN_CHATS_ROW));
        }
        PatchFamily.capabilitiesForTests = null;
        HiddenChatsForTests.Fake telegram = HiddenChatsForTests.use(new HiddenChatsForTests.Fake().chats(0, 0, 11, 12).chats(0, 1, 13));
        telegram.users.put(0, 1000L);
        telegram.names.put(11L, "Alice");
        telegram.names.put(12L, "Book club");
        telegram.names.put(13L, "Old news");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int toggle = indexOfKey(rows, Settings.HIDDEN_CHATS.key);
            Preference chats = rows.get(toggle + 1);
            assertEquals(HushTelegramPreferenceFragment.HIDDEN_CHATS_ROW, chats.getKey());
            assertSame(rows.get(toggle).getParent(), chats.getParent());
            assertFalse("it stores nothing itself", chats.isPersistent());
            assertEquals("No chats hidden yet.", String.valueOf(chats.getSummary()));

            AlertDialog list = dialogOf(chats);
            assertTrue(list.isShowing());
            assertEquals("Chats to hide", String.valueOf(shadowOf(list).getTitle()));
            ListView choices = list.getListView();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choices.getCount(); i++) labels.add(String.valueOf(choices.getAdapter().getItem(i)));
            assertEquals("the chat list, then the archive", Arrays.asList("Alice", "Book club", "Old news"), labels);
            shadowOf(list).clickOnItem(1);
            shadowOf(list).clickOnItem(2);
            assertTrue("a tick alone doesn't close the list", list.isShowing());
            assertEquals("or save", Collections.emptySet(), HiddenChats.hidden(1000));
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(list.isShowing());
            assertEquals(new LinkedHashSet<>(Arrays.asList(12L, 13L)), HiddenChats.hidden(1000));
            assertEquals("the chat list sorts again at once", Collections.singletonList(0), telegram.resorted);
            assertEquals("Book club, Old news", String.valueOf(chats.getSummary()));
            assertFalse("ticking chats leaves the switch alone", Settings.HIDDEN_CHATS.savedValue());

            // A hidden chat Telegram no longer lists still shows, so it can be unticked.
            telegram.chats(0, 1);
            list = dialogOf(chats);
            assertEquals(3, list.getListView().getCount());
            assertTrue("the saved ones are ticked", list.getListView().isItemChecked(1) && list.getListView().isItemChecked(2));
            assertFalse(list.getListView().isItemChecked(0));
            shadowOf(list).clickOnItem(1);
            shadowOf(list).clickOnItem(2);
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals(Collections.emptySet(), HiddenChats.hidden(1000));
            assertEquals("No chats hidden yet.", String.valueOf(chats.getSummary()));

            // Flipping the switch sorts each signed-in account's chat list again too.
            telegram.resorted.clear();
            telegram.users.put(2, 3000L);
            assertTrue(rows.get(toggle).getOnPreferenceChangeListener().onPreferenceChange(rows.get(toggle), Boolean.TRUE));
            ShadowLooper.idleMainLooper();
            assertEquals(Arrays.asList(0, 2), telegram.resorted);
            telegram.users.remove(2);

            // Signed out, no chats yet, or chats that can't be read: a note instead of a list.
            for (Object[] state : new Object[][]{{0L, "Sign in to Telegram first."}, {1000L, "You don't have any chats yet."},
                    {-1L, "Couldn't read your chats."}}) {
                HiddenChatsForTests.Fake other = HiddenChatsForTests.use(new HiddenChatsForTests.Fake());
                if ((Long) state[0] < 0) other.broken = true;
                else other.users.put(0, (Long) state[0]);
                ShadowToast.reset();
                ShadowAlertDialog.reset();
                assertTrue(chats.getOnPreferenceClickListener().onPreferenceClick(chats));
                ShadowLooper.idleMainLooper();
                assertNull(ShadowAlertDialog.getLatestAlertDialog());
                assertEquals(state[1], ShadowToast.getTextOfLatestToast());
            }
            assertEquals("No chats hidden yet.", HushTelegramPreferenceFragment.hiddenChatsSummary(null));
        } finally {
            HiddenChatsForTests.restore();
        }
    }

    /**
     * Ghost mode exceptions sits under Ghost mode with a row that lists the account's chats to tick.
     * Saving keeps the exceptions another account picked, and chats hidden behind the passcode stay
     * out of the list.
     */
    @Test
    public void theExceptionChatsRowListsTheChatsAndSavesTheTicks() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNull("the list comes from Hide picked chats' hooks", page.findPreference(Settings.GHOST_CHATS.key));
            assertNull(page.findPreference(HushTelegramPreferenceFragment.GHOST_CHATS_ROW));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS, PatchFamily.HIDE_FOLDER_COUNTERS);
        HiddenChatsForTests.Fake telegram = HiddenChatsForTests.use(new HiddenChatsForTests.Fake().chats(0, 0, 11, 12).chats(0, 1, 13));
        telegram.users.put(0, 1000L);
        telegram.names.put(11L, "Alice");
        telegram.names.put(12L, "Book club");
        telegram.names.put(13L, "Old news");
        // An exception picked on another account.
        assertTrue(GhostChats.save(new LinkedHashSet<>(Collections.singletonList(99L))));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int toggle = indexOfKey(rows, Settings.GHOST_CHATS.key);
            assertEquals("Ghost mode exceptions", String.valueOf(rows.get(toggle).getTitle()));
            assertFalse("off until asked for", ((SwitchPreference) rows.get(toggle)).isChecked());
            Preference chats = rows.get(toggle + 1);
            assertEquals(HushTelegramPreferenceFragment.GHOST_CHATS_ROW, chats.getKey());
            assertEquals("Exception chats", String.valueOf(chats.getTitle()));
            assertFalse(chats.isPersistent());
            assertEquals("No chats picked yet.", String.valueOf(chats.getSummary()));

            AlertDialog list = dialogOf(chats);
            assertEquals("Exception chats", String.valueOf(shadowOf(list).getTitle()));
            assertEquals(3, list.getListView().getCount());
            shadowOf(list).clickOnItem(0);
            shadowOf(list).clickOnItem(2);
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(list.isShowing());
            assertEquals(new LinkedHashSet<>(Arrays.asList(99L, 11L, 13L)), GhostChats.chats());
            assertEquals("Alice, Old news", String.valueOf(chats.getSummary()));

            // Unticking takes a chat out and leaves the rest.
            list = dialogOf(chats);
            assertTrue(list.getListView().isItemChecked(0) && list.getListView().isItemChecked(2));
            shadowOf(list).clickOnItem(0);
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals(new LinkedHashSet<>(Arrays.asList(99L, 13L)), GhostChats.chats());

            // Hidden chats behind the passcode stay out of this list and its summary.
            AppPasscodeForTests.use("2468");
            Settings.HIDDEN_CHATS_PASSCODE.save(true);
            assertTrue(HiddenChats.hide(1000, new LinkedHashSet<>(Collections.singletonList(13L))));
            assertEquals("No chats picked yet.", HushTelegramPreferenceFragment.ghostChatsSummary(
                    HiddenChats.shown(), GhostChats.chats(), true));
            list = dialogOf(chats);
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < list.getListView().getCount(); i++) {
                labels.add(String.valueOf(list.getListView().getAdapter().getItem(i)));
            }
            assertEquals(Arrays.asList("Alice", "Book club"), labels);
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("its exception stays", new LinkedHashSet<>(Arrays.asList(99L, 13L)), GhostChats.chats());
        } finally {
            AppPasscodeForTests.restore();
            Settings.HIDDEN_CHATS_PASSCODE.resetToDefault();
            HiddenChatsForTests.restore();
            GhostChats.save(Collections.emptySet());
        }
    }

    /**
     * Recordings folder (#72): with none picked a tap goes straight to Android's folder picker. The
     * picked folder is kept with a lasting permission and named on its row and on Record calls, and
     * going back to the usual folder lets that permission go.
     */
    @Test
    public void theRecordingsFolderRowPicksAFolderAndGoesBack() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_CALL_DEBUG);
        Uri tree = DocumentsContract.buildTreeDocumentUri("com.android.externalstorage.documents", "primary:Recordings/Calls");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            ContentResolver resolver = controller.get().getContentResolver();
            Preference folder = page.findPreference(HushTelegramPreferenceFragment.RECORD_FOLDER_ROW);
            Preference record = page.findPreference(Settings.RECORD_CALLS.key);
            assertEquals("Recordings folder", String.valueOf(folder.getTitle()));
            assertFalse(folder.isPersistent());
            assertEquals(CallRecorder.usualFolder(), String.valueOf(folder.getSummary()).replaceAll("[^\\p{ASCII}]", ""));

            assertTrue(folder.getOnPreferenceClickListener().onPreferenceClick(folder));
            ShadowActivity.IntentForResult picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_OPEN_DOCUMENT_TREE, picker.intent.getAction());
            assertTrue((picker.intent.getFlags() & Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) != 0);

            // Cancelled: nothing changes.
            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_CANCELED, null);
            settle();
            assertEquals("", Settings.RECORD_CALLS_FOLDER.get());

            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_OK, new Intent().setData(tree));
            settle();
            assertEquals(tree.toString(), Settings.RECORD_CALLS_FOLDER.get());
            assertEquals("Recordings/Calls", String.valueOf(folder.getSummary()).replaceAll("[^\\p{ASCII}]", ""));
            assertEquals("Saves both sides of each call to Recordings/Calls on this phone. The other person isn't told.",
                    String.valueOf(record.getSummary()).replaceAll("[^\\p{ASCII}]", ""));
            assertEquals(1, resolver.getPersistedUriPermissions().size());
            assertEquals(tree, resolver.getPersistedUriPermissions().get(0).getUri());

            AlertDialog ask = dialogOf(folder);
            assertEquals("Recordings folder", String.valueOf(shadowOf(ask).getTitle()));
            ask.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            ShadowLooper.idleMainLooper();
            settle();
            assertEquals("", Settings.RECORD_CALLS_FOLDER.get());
            assertEquals(CallRecorder.usualFolder(), String.valueOf(folder.getSummary()).replaceAll("[^\\p{ASCII}]", ""));
            assertTrue(resolver.getPersistedUriPermissions().isEmpty());
        } finally {
            Settings.RECORD_CALLS_FOLDER.resetToDefault();
        }
    }

    /**
     * Background picture (#88): with none saved a tap opens the gallery, and the picked picture is
     * copied in and turns its switch on. Then a tap offers the dims, and Remove background takes the
     * picture away and turns the switch off at once.
     */
    @Test
    @Config(sdk = 33)
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void theBackgroundPictureRowPicksDimsAndRemovesThePicture() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.AMOLED_BLACK);
        Context appContext = RuntimeEnvironment.getApplication();
        Uri gallery = Uri.parse("content://media.test/picture/88");
        android.graphics.Bitmap made = android.graphics.Bitmap.createBitmap(40, 30, android.graphics.Bitmap.Config.ARGB_8888);
        java.io.ByteArrayOutputStream png = new java.io.ByteArrayOutputStream();
        made.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, png);
        shadowOf(appContext.getContentResolver()).registerInputStream(gallery, new java.io.ByteArrayInputStream(png.toByteArray()));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference row = page.findPreference(HushTelegramPreferenceFragment.LIST_BACKGROUND_ROW);
            SwitchPreference lists = (SwitchPreference) page.findPreference(Settings.LIST_BACKGROUND.key);
            assertEquals("Picture behind the lists", String.valueOf(lists.getTitle()));
            assertEquals("Shows a picture from your gallery behind the chat list, Settings, profiles and the other lists. "
                    + "Chats keep their wallpaper, and menus and dialogs stay solid. Works with Telegram's built-in themes.",
                    String.valueOf(lists.getSummary()));
            // Telegram's own pages stay until someone turns it on and picks a picture.
            assertFalse(lists.isChecked());
            assertEquals("Background picture", String.valueOf(row.getTitle()));
            assertEquals("No picture yet. Tap to pick one.", String.valueOf(row.getSummary()));
            assertFalse("it stores nothing itself", row.isPersistent());

            // With the settings locked a tap opens nothing.
            SettingsLockForTests.handClocks(new long[]{1_800_000_000_000L});
            try {
                assertTrue(SettingsLock.lock());
                assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
                assertNull("the gallery opened while locked", shadowOf(controller.get()).getNextStartedActivityForResult());
            } finally {
                SettingsLockForTests.forget();
            }

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowActivity.IntentForResult picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            assertEquals(android.provider.MediaStore.ACTION_PICK_IMAGES, picker.intent.getAction());
            assertEquals("image/*", picker.intent.getType());

            // Cancelled: nothing saved and the switch stays off.
            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_CANCELED, null);
            settle();
            assertFalse(SavedPicture.present(appContext, SavedPicture.LIST_BACKGROUND));
            assertFalse(Settings.LIST_BACKGROUND.get());

            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_OK, new Intent().setData(gallery));
            settle();
            settle();
            assertTrue(SavedPicture.present(appContext, SavedPicture.LIST_BACKGROUND));
            assertTrue(Settings.LIST_BACKGROUND.get());
            assertTrue(lists.isChecked());
            assertEquals("Background picture saved.", ShadowToast.getTextOfLatestToast());
            assertEquals("Dimmed by 40%. Tap to change it.", String.valueOf(row.getSummary()));

            AlertDialog dims = dialogOf(row);
            assertEquals("Dim the picture", String.valueOf(shadowOf(dims).getTitle()));
            assertEquals("the saved dim is checked", 1, dims.getListView().getCheckedItemPosition());
            shadowOf(dims).clickOnItem(2);
            settle();
            settle();
            assertFalse(dims.isShowing());
            assertEquals(60, (int) Settings.LIST_BACKGROUND_DIM.savedValue());
            assertEquals("Dimmed by 60%. Tap to change it.", String.valueOf(row.getSummary()));

            dims = dialogOf(row);
            dims.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            settle();
            assertFalse(SavedPicture.present(appContext, SavedPicture.LIST_BACKGROUND));
            assertFalse(Settings.LIST_BACKGROUND.get());
            assertFalse(lists.isChecked());
            assertEquals("Background removed.", ShadowToast.getTextOfLatestToast());
            assertEquals("No picture yet. Tap to pick one.", String.valueOf(row.getSummary()));
        } finally {
            SavedPicture.remove(appContext, SavedPicture.LIST_BACKGROUND);
            Settings.LIST_BACKGROUND.resetToDefault();
            Settings.LIST_BACKGROUND_DIM.resetToDefault();
        }
    }

    /**
     * Font file (#79): with none saved a tap opens the file picker, a file that isn't a font is
     * turned away, and a font is copied in and turns Use system font on, both waiting for a
     * restart. Then a tap offers another font or none, and Remove font takes it away.
     */
    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void theFontFileRowPicksAFontTurnsTheFontOnAndRemovesIt() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.USE_SYSTEM_FONT);
        Context appContext = RuntimeEnvironment.getApplication();
        java.io.ByteArrayOutputStream arvo = new java.io.ByteArrayOutputStream();
        try (java.io.InputStream in = getClass().getClassLoader().getResourceAsStream("fonts/Arvo-Regular.ttf")) {
            assertNotNull("Arvo is on the test classpath", in);
            byte[] buffer = new byte[8192];
            for (int read; (read = in.read(buffer)) != -1; ) arvo.write(buffer, 0, read);
        }
        Uri notes = Uri.parse("content://fonts.test/document/notes.txt");
        Uri font = Uri.parse("content://fonts.test/document/Arvo-Regular.ttf");
        shadowOf(appContext.getContentResolver()).registerInputStream(notes,
                new java.io.ByteArrayInputStream("not a font".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        shadowOf(appContext.getContentResolver()).registerInputStream(font, new java.io.ByteArrayInputStream(arvo.toByteArray()));
        String none = "No font file yet. Tap to pick a .ttf or .otf file for all of Telegram's text.";
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference row = page.findPreference(HushTelegramPreferenceFragment.FONT_FILE_ROW);
            SwitchPreference systemFont = (SwitchPreference) page.findPreference(Settings.USE_SYSTEM_FONT.key);
            assertEquals("Font file", String.valueOf(row.getTitle()));
            assertEquals(none, String.valueOf(row.getSummary()));
            assertFalse("it stores nothing itself", row.isPersistent());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowActivity.IntentForResult picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, picker.intent.getAction());
            assertEquals("phones don't agree on a type for fonts", "*/*", picker.intent.getType());
            assertTrue(picker.intent.hasCategory(Intent.CATEGORY_OPENABLE));
            assertEquals(HushTelegramPreferenceFragment.FONT_FILE_REQUEST, picker.requestCode);

            // Not a font: turned away, and nothing else changes.
            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_OK, new Intent().setData(notes));
            settle();
            settle();
            assertEquals("That file isn't a font.", ShadowToast.getTextOfLatestToast());
            assertFalse(CustomFont.present(appContext));
            assertEquals("", Settings.CUSTOM_FONT.savedValue());
            assertFalse(Settings.USE_SYSTEM_FONT.savedValue());
            assertEquals(none, String.valueOf(row.getSummary()));

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_OK, new Intent().setData(font));
            settle();
            settle();
            assertTrue(CustomFont.present(appContext));
            assertEquals("Arvo-Regular.ttf", Settings.CUSTOM_FONT.savedValue());
            assertTrue("the font is drawn only while Use system font is on", Settings.USE_SYSTEM_FONT.savedValue());
            assertTrue(systemFont.isChecked());
            assertTrue(app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .contains(Settings.CUSTOM_FONT.key));
            assertTrue(app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .contains(Settings.USE_SYSTEM_FONT.key));
            assertEquals(app.hushtelegram.extension.shared.L10n.isolate("Arvo-Regular.ttf") + ", used for all of "
                    + "Telegram's text while Use system font is on. Tap to change it.", String.valueOf(row.getSummary()));

            AlertDialog change = dialogOf(row);
            assertEquals("Arvo-Regular.ttf", String.valueOf(shadowOf(change).getTitle()).replaceAll("[^\\p{ASCII}]", ""));
            assertEquals("Choose another font", String.valueOf(change.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            assertEquals("Remove font", String.valueOf(change.getButton(AlertDialog.BUTTON_NEUTRAL).getText()));
            change.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, picker.intent.getAction());
            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_CANCELED, null);
            settle();
            assertEquals("cancelled, the font stays", "Arvo-Regular.ttf", Settings.CUSTOM_FONT.savedValue());

            change = dialogOf(row);
            change.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            settle();
            assertFalse(CustomFont.present(appContext));
            assertEquals("", Settings.CUSTOM_FONT.savedValue());
            // Telegram started without a font, so taking it away again owes nothing.
            assertFalse(app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .contains(Settings.CUSTOM_FONT.key));
            assertEquals("Font removed.", ShadowToast.getTextOfLatestToast());
            assertEquals(none, String.valueOf(row.getSummary()));
            assertTrue("the switch stays as it was", Settings.USE_SYSTEM_FONT.savedValue());
        } finally {
            CustomFont.remove(appContext);
            Settings.CUSTOM_FONT.resetToDefault();
            Settings.USE_SYSTEM_FONT.resetToDefault();
        }
    }

    /**
     * Delete account (#71) is on the Privacy page of a build with it. A tap names the account in use
     * and sends nothing until Delete account is tapped, which then waits dimmed for Telegram's answer.
     */
    @Test
    public void deleteAccountAsksByNameAndSendsOnlyOnDelete() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.READ_METRICS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull("a build without it has no row",
                    pageOf(controller).findPreference(HushTelegramPreferenceFragment.DELETE_ACCOUNT_ROW));
        }
        PatchFamily.capabilitiesForTests = null;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference row = page.findPreference(HushTelegramPreferenceFragment.DELETE_ACCOUNT_ROW);
            assertEquals("Delete account", String.valueOf(row.getTitle()));
            assertFalse(row.isPersistent());
            assertEquals("Deletes the account you're using now, with its messages and contacts. If it has a cloud "
                    + "password, Telegram waits a week first.", String.valueOf(row.getSummary()));

            DeleteAccountForTests.signedIn(0, null);
            AlertDialog before = ShadowAlertDialog.getLatestAlertDialog();
            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            assertEquals("Sign in to Telegram first.", ShadowToast.getTextOfLatestToast());
            assertSame("no dialog without an account", before, ShadowAlertDialog.getLatestAlertDialog());

            DeleteAccountForTests.signedIn(1, "Test account");
            AlertDialog ask = dialogOf(row);
            assertEquals("Delete this account?", String.valueOf(shadowOf(ask).getTitle()));
            assertEquals("Telegram deletes Test account with all its messages and contacts. This can't be undone.",
                    String.valueOf(shadowOf(ask).getMessage()).replaceAll("[^\\p{ASCII}]", ""));
            ask.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertFalse(ask.isShowing());
            assertTrue("Cancel sends nothing", DeleteAccountForTests.sent().isEmpty());

            ask = dialogOf(row);
            Button delete = ask.getButton(AlertDialog.BUTTON_POSITIVE);
            delete.performClick();
            ShadowLooper.idleMainLooper();
            assertEquals(Collections.singletonList("1: deleteAccount reason=\"\""), DeleteAccountForTests.sent());
            assertTrue(ask.isShowing());
            assertFalse("Delete waits for Telegram", delete.isEnabled());
            assertEquals("Waiting for Telegram.", String.valueOf(shadowOf(ask).getMessage()));

            DeleteAccountForTests.refused("FLOOD_WAIT_30");
            ShadowLooper.idleMainLooper();
            assertTrue("a refusal keeps the dialog", ask.isShowing());
            assertTrue(delete.isEnabled());
            assertEquals("Wait 30 seconds, then try again.", ShadowToast.getTextOfLatestToast());

            delete.performClick();
            DeleteAccountForTests.deleted();
            ShadowLooper.idleMainLooper();
            assertFalse(ask.isShowing());
            assertEquals("Account deleted.", ShadowToast.getTextOfLatestToast());
            assertEquals(Collections.singletonList(1), DeleteAccountForTests.signedOut());
        } finally {
            DeleteAccountForTests.restore();
        }
    }

    /**
     * Duress passcode (#79) is on the Privacy page of a build with it and starts off. Without a
     * Telegram passcode both rows only say so. With one, the switch asks for a code before it goes
     * on, and the dialog takes the code twice, on the number pad for a PIN, refusing Telegram's own
     * passcode and a mismatch. Only a salted hash is saved.
     */
    @Test
    public void duressPasscodeAsksTwiceAndRefusesTelegramsOwnPasscode() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.READ_METRICS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNull("a build without it has no switch", page.findPreference(Settings.DURESS_WIPE.key));
            assertNull(page.findPreference(HushTelegramPreferenceFragment.DURESS_PASSCODE_ROW));
        }
        PatchFamily.capabilitiesForTests = null;
        AppPasscodeForTests.use(null);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            SwitchPreference duress = (SwitchPreference) page.findPreference(Settings.DURESS_WIPE.key);
            assertEquals("Duress passcode", String.valueOf(duress.getTitle()));
            assertEquals("Typing the duress passcode on Telegram's lock screen logs out or deletes accounts, as picked "
                    + "below, and clears what HushTelegram kept, like deleted messages, edit history and call recordings. "
                    + "It needs a Telegram passcode and starts off.", String.valueOf(duress.getSummary()));
            assertFalse("starts off", duress.isChecked());
            Preference row = page.findPreference(HushTelegramPreferenceFragment.DURESS_PASSCODE_ROW);
            assertEquals("Set duress passcode", String.valueOf(row.getTitle()));
            assertFalse(row.isPersistent());
            assertEquals("Set a Telegram passcode first.", String.valueOf(row.getSummary()));

            ShadowToast.reset();
            assertFalse(duress.getOnPreferenceChangeListener().onPreferenceChange(duress, true));
            assertEquals("Set a Telegram passcode first.", ShadowToast.getTextOfLatestToast());
            AlertDialog before = ShadowAlertDialog.getLatestAlertDialog();
            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            assertSame("no dialog without Telegram's passcode", before, ShadowAlertDialog.getLatestAlertDialog());
        } finally {
            AppPasscodeForTests.restore();
        }

        AppPasscodeForTests.use("2468");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            SwitchPreference duress = (SwitchPreference) page.findPreference(Settings.DURESS_WIPE.key);
            Preference row = page.findPreference(HushTelegramPreferenceFragment.DURESS_PASSCODE_ROW);
            assertEquals("No duress passcode yet. Tap to pick one.", String.valueOf(row.getSummary()));

            assertFalse("with no code yet the switch asks for one", duress.getOnPreferenceChangeListener().onPreferenceChange(duress, true));
            ShadowLooper.idleMainLooper();
            AlertDialog ask = ShadowAlertDialog.getLatestAlertDialog();
            assertTrue(ask.isShowing());
            assertEquals("Set duress passcode", String.valueOf(shadowOf(ask).getTitle()));
            android.widget.EditText code = ask.findViewById(android.R.id.edit);
            android.widget.EditText again = ask.findViewById(android.R.id.text2);
            assertEquals("a PIN gets the number pad", android.text.InputType.TYPE_CLASS_NUMBER
                    | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD, code.getInputType());
            code.setText("135799");
            assertEquals("a PIN's length", "1357", code.getText().toString());

            code.setText("2468");
            again.setText("2468");
            ask.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("Telegram's own passcode is refused", ask.isShowing());
            assertEquals("That's your Telegram passcode. Pick a different one.", ShadowToast.getTextOfLatestToast());

            code.setText("1357");
            again.setText("1358");
            ask.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("a mismatch keeps the dialog", ask.isShowing());
            assertEquals("The two passcodes don't match.", ShadowToast.getTextOfLatestToast());
            assertFalse(DuressWipe.isSet());
            assertFalse(duress.isChecked());

            again.setText("1357");
            ask.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertFalse(ask.isShowing());
            assertEquals("Duress passcode saved.", ShadowToast.getTextOfLatestToast());
            assertTrue(DuressWipe.isSet());
            assertTrue("a saved code turns the switch on", duress.isChecked());
            assertEquals("A duress passcode is set. Tap to change it.", String.valueOf(row.getSummary()));
            assertFalse("the code itself isn't kept", controller.get().getSharedPreferences("hushtelegram_duress",
                    android.content.Context.MODE_PRIVATE).getAll().toString().contains("1357"));
            assertTrue("with a code saved the switch just turns on",
                    duress.getOnPreferenceChangeListener().onPreferenceChange(duress, true));
        } finally {
            AppPasscodeForTests.restore();
            Settings.DURESS_WIPE.resetToDefault();
        }
    }

    /**
     * What the duress passcode does (#79) sits under Set duress passcode and starts on logging out
     * every account. Picking a deletion saves it and warns that the code looks wrong once and
     * deletes the second time, and turning the switch on with a deletion picked warns again.
     */
    @Test
    public void theDuressActionRowPicksLogOutOrDeleteAndWarnsAboutDeleting() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS);
        AppPasscodeForTests.use("2468");
        String note = "Typed once, the duress passcode looks wrong. Typed again, it deletes for good. "
                + "If an account has a cloud password, Telegram waits a week first.";
        String warning = "Typed twice, the duress passcode deletes for good.";
        assertFitsATwoLineToast("en", warning);
        for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr", "zh-hans"}) {
            String row = app.hushtelegram.extension.shared.L10nTablesForTests.of(language).get(warning);
            assertNotNull(language, row);
            assertFitsATwoLineToast(language, row);
        }
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            Preference row = rows.get(indexOfKey(rows, HushTelegramPreferenceFragment.DURESS_PASSCODE_ROW) + 1);
            assertEquals(HushTelegramPreferenceFragment.DURESS_ACTION_ROW, row.getKey());
            assertEquals("What the duress passcode does", String.valueOf(row.getTitle()));
            assertFalse(row.isPersistent());
            assertEquals("Log out every account", String.valueOf(row.getSummary()));

            AlertDialog list = dialogOf(row);
            assertEquals("What the duress passcode does", String.valueOf(shadowOf(list).getTitle()));
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < list.getListView().getCount(); i++) {
                labels.add(String.valueOf(list.getListView().getAdapter().getItem(i)));
            }
            assertEquals(Arrays.asList("Log out every account", "Log out the open account", "Delete every account",
                    "Delete the open account"), labels);
            assertEquals(0, list.getListView().getCheckedItemPosition());

            ShadowToast.reset();
            shadowOf(list).clickOnItem(1);
            settle();
            assertFalse(list.isShowing());
            assertEquals(DuressWipe.LOG_OUT_OPEN, Settings.DURESS_ACTION.get());
            assertEquals("Log out the open account", String.valueOf(row.getSummary()));
            assertNull("a log-out gets no warning", ShadowToast.getTextOfLatestToast());

            list = dialogOf(row);
            assertEquals(1, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(3);
            settle();
            assertEquals(DuressWipe.DELETE_OPEN, Settings.DURESS_ACTION.get());
            assertEquals("the warning stays in sight under a deletion", "Delete the open account\n" + note,
                    String.valueOf(row.getSummary()));
            assertEquals(warning, ShadowToast.getTextOfLatestToast());

            // The Set duress passcode dialog says what the code does with the choice made.
            AlertDialog ask = dialogOf(page.findPreference(HushTelegramPreferenceFragment.DURESS_PASSCODE_ROW));
            assertEquals("Set duress passcode", String.valueOf(shadowOf(ask).getTitle()));
            assertTrue(showsText(ask.getWindow().getDecorView(), "Typing this twice on Telegram's lock screen deletes "
                    + "the open account for good. Pick one that's different from your Telegram passcode."));
            assertFalse(showsText(ask.getWindow().getDecorView(), "Typing this on Telegram's lock screen logs out every "
                    + "account on this phone. Pick one that's different from your Telegram passcode."));
            ask.dismiss();
            String[] messages = {
                "Typing this on Telegram's lock screen logs out every account on this phone. "
                        + "Pick one that's different from your Telegram passcode.",
                "Typing this on Telegram's lock screen logs out the open account. "
                        + "Pick one that's different from your Telegram passcode.",
                "Typing this twice on Telegram's lock screen deletes every account on this phone for good. "
                        + "Pick one that's different from your Telegram passcode.",
                "Typing this twice on Telegram's lock screen deletes the open account for good. "
                        + "Pick one that's different from your Telegram passcode."};
            for (int i = 0; i < messages.length; i++) {
                assertEquals(messages[i], PasscodePrompt.duressMessage(DuressWipe.ACTIONS.get(i)));
                for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr", "zh-hans"}) {
                    assertNotNull(language + ": " + messages[i],
                            app.hushtelegram.extension.shared.L10nTablesForTests.of(language).get(messages[i]));
                }
            }

            // The switch going on with a deletion picked warns again.
            assertTrue(DuressWipe.save("1357"));
            ShadowToast.reset();
            SwitchPreference duress = (SwitchPreference) page.findPreference(Settings.DURESS_WIPE.key);
            assertTrue(duress.getOnPreferenceChangeListener().onPreferenceChange(duress, true));
            assertEquals(warning, ShadowToast.getTextOfLatestToast());
        } finally {
            AppPasscodeForTests.restore();
            Settings.DURESS_WIPE.resetToDefault();
            Settings.DURESS_ACTION.resetToDefault();
        }
    }

    /** Whether a TextView under [view] shows exactly [text]. */
    private static boolean showsText(android.view.View view, String text) {
        if (view instanceof TextView && text.equals(String.valueOf(((TextView) view).getText()))) return true;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) if (showsText(group.getChildAt(i), text)) return true;
        }
        return false;
    }

    /** A toast line holds about 34 characters on a small phone; 28 leaves room for wider letters. */
    private static void assertFitsATwoLineToast(String language, String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > 28) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        assertTrue(language + ": " + text, lines.size() <= 2);
        for (String each : lines) assertTrue(language + ": " + each, each.length() <= 28);
    }

    /**
     * Keep videos muted on volume keys has a row for how far a double tap skips a video (#160). It
     * starts on Telegram's 10 seconds, lists the four lengths, and a build without the hooks has no row.
     */
    @Test
    public void theDoubleTapSkipRowPicksHowFarAVideoSkips() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.KEEP_VIDEOS_MUTED);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            Preference seek = rows.get(indexOfKey(rows, Settings.VIDEO_ONLY_FROM_BUTTON.key) + 1);
            assertEquals(HushTelegramPreferenceFragment.VIDEO_SEEK_ROW, seek.getKey());
            assertEquals("Double tap skips", String.valueOf(seek.getTitle()));
            assertFalse(seek.isPersistent());
            assertEquals("Double-tapping the left or right side of a playing video skips back or ahead 10 seconds, like Telegram.",
                    String.valueOf(seek.getSummary()));

            AlertDialog list = dialogOf(seek);
            assertEquals("Double tap skips", String.valueOf(shadowOf(list).getTitle()));
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < list.getListView().getCount(); i++) {
                labels.add(String.valueOf(list.getListView().getAdapter().getItem(i)));
            }
            assertEquals(Arrays.asList("3 seconds", "5 seconds", "10 seconds, like Telegram", "30 seconds"), labels);
            assertEquals(2, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(1);
            settle();
            assertFalse(list.isShowing());
            assertEquals(5, (int) Settings.VIDEO_SEEK_SECONDS.get());
            assertEquals("Double-tapping the left or right side of a playing video skips back or ahead 5 seconds.",
                    String.valueOf(seek.getSummary()));
            assertEquals(1, dialogOf(seek).getListView().getCheckedItemPosition());
        } finally {
            Settings.VIDEO_SEEK_SECONDS.resetToDefault();
        }

        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.KEEP_VIDEOS_MUTED.key));
            assertNull(page.findPreference(HushTelegramPreferenceFragment.VIDEO_SEEK_ROW));
        }
    }

    /**
     * Record calls has three rows under it (#72): which calls it saves, the chats picked for it
     * when that's chosen, and how long recordings stay. Picking chats needs Hide picked chats'
     * hooks, so a build without them offers three choices and no chats row.
     */
    @Test
    public void theRecordCallsRowsPickWhichCallsAndHowLongRecordingsStay() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_CALL_DEBUG);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int toggle = indexOfKey(rows, Settings.RECORD_CALLS.key);
            Preference which = rows.get(toggle + 1);
            assertEquals(HushTelegramPreferenceFragment.RECORD_WHICH_ROW, which.getKey());
            assertEquals("Calls to record", String.valueOf(which.getTitle()));
            assertFalse(which.isPersistent());
            assertEquals("Every call", String.valueOf(which.getSummary()));
            assertNull(page.findPreference(HushTelegramPreferenceFragment.RECORD_CHATS_ROW));
            Preference keep = rows.get(toggle + 2);
            assertEquals(HushTelegramPreferenceFragment.RECORD_KEEP_ROW, keep.getKey());
            assertEquals("Keep recordings", String.valueOf(keep.getTitle()));
            assertEquals("Recordings stay until you delete them.", String.valueOf(keep.getSummary()));
            // The folder, the format and the notification cover the record button's recordings too, so they come after that switch.
            Preference folder = rows.get(indexOfKey(rows, Settings.RECORD_CALL_BUTTON.key) + 1);
            assertEquals(HushTelegramPreferenceFragment.RECORD_FOLDER_ROW, folder.getKey());
            Preference opus = rows.get(indexOfKey(rows, Settings.RECORD_CALL_BUTTON.key) + 2);
            assertEquals(Settings.RECORD_CALLS_OPUS.key, opus.getKey());
            assertEquals("Save recordings as Opus", String.valueOf(opus.getTitle()));
            Preference notify = rows.get(indexOfKey(rows, Settings.RECORD_CALL_BUTTON.key) + 3);
            assertEquals(Settings.RECORD_CALLS_NOTIFY.key, notify.getKey());
            assertEquals("Notify when a call is saved", String.valueOf(notify.getTitle()));

            AlertDialog list = dialogOf(which);
            assertEquals("Calls to record", String.valueOf(shadowOf(list).getTitle()));
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < list.getListView().getCount(); i++) {
                labels.add(String.valueOf(list.getListView().getAdapter().getItem(i)));
            }
            assertEquals(Arrays.asList("Every call", "Private calls only", "Voice chats and live streams only"), labels);
            assertEquals(0, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(1);
            settle();
            assertFalse(list.isShowing());
            assertEquals(RecordChats.PRIVATE, Settings.RECORD_CALLS_WHICH.get());
            assertEquals("Private calls only", String.valueOf(which.getSummary()));

            list = dialogOf(keep);
            assertEquals(4, list.getListView().getCount());
            assertEquals(0, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(2);
            settle();
            assertFalse(list.isShowing());
            assertEquals(30, (int) Settings.RECORD_CALLS_KEEP_DAYS.get());
            assertEquals("Recordings older than 30 days are deleted when the next one is saved.",
                    String.valueOf(keep.getSummary()));
            assertEquals(2, dialogOf(keep).getListView().getCheckedItemPosition());
        } finally {
            Settings.RECORD_CALLS_WHICH.resetToDefault();
            Settings.RECORD_CALLS_KEEP_DAYS.resetToDefault();
        }

        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_CALL_DEBUG, PatchFamily.HIDE_FOLDER_COUNTERS);
        HiddenChatsForTests.Fake telegram = HiddenChatsForTests.use(new HiddenChatsForTests.Fake().chats(0, 0, 11, 12));
        telegram.users.put(0, 1000L);
        telegram.names.put(11L, "Alice");
        telegram.names.put(12L, "Book club");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference which = page.findPreference(HushTelegramPreferenceFragment.RECORD_WHICH_ROW);
            AlertDialog list = dialogOf(which);
            assertEquals(4, list.getListView().getCount());
            shadowOf(list).clickOnItem(3);
            settle();
            assertEquals(RecordChats.CHOSEN, Settings.RECORD_CALLS_WHICH.get());
            assertEquals("Only calls in the chats you pick below", String.valueOf(which.getSummary()));

            Preference chats = page.findPreference(HushTelegramPreferenceFragment.RECORD_CHATS_ROW);
            assertEquals("Chats to record", String.valueOf(chats.getTitle()));
            assertEquals("No chats picked yet.", String.valueOf(chats.getSummary()));
            list = dialogOf(chats);
            assertEquals("Chats to record", String.valueOf(shadowOf(list).getTitle()));
            shadowOf(list).clickOnItem(1);
            list.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(list.isShowing());
            assertEquals(Collections.singleton(12L), RecordChats.chats());
            assertEquals("Book club", String.valueOf(chats.getSummary()));
            assertTrue("Ghost mode's exceptions are their own", GhostChats.chats().isEmpty());
        } finally {
            Settings.RECORD_CALLS_WHICH.resetToDefault();
            HiddenChatsForTests.restore();
            RecordChats.save(Collections.emptySet());
        }
    }

    /**
     * The proxy's channel goes in or stays out while Telegram sorts the chats, so flipping Hide
     * sponsored proxy channel sorts every signed-in account's chats again instead of waiting for
     * the next update to arrive.
     */
    @Test
    public void hideSponsoredProxySortsEveryAccountsChatsAgainAtOnce() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_SPONSORED_PROXY);
        HiddenChatsForTests.Fake telegram = HiddenChatsForTests.use(new HiddenChatsForTests.Fake());
        telegram.users.put(0, 1000L);
        telegram.users.put(2, 3000L);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference proxy = pageOf(controller).findPreference(Settings.HIDE_SPONSORED_PROXY.key);
            for (Boolean value : new Boolean[]{Boolean.TRUE, Boolean.FALSE}) {
                telegram.resorted.clear();
                assertTrue(proxy.getOnPreferenceChangeListener().onPreferenceChange(proxy, value));
                assertTrue("not before the switch is saved", telegram.resorted.isEmpty());
                ShadowLooper.idleMainLooper();
                assertEquals(value + " sorts each signed-in account's chats again", Arrays.asList(0, 2), telegram.resorted);
            }
        } finally {
            HiddenChatsForTests.restore();
        }
    }

    /**
     * Folder tabs ask for their counts only when the counts change, so flipping Hide folder tab
     * counters has every signed-in account's tabs counted again instead of waiting for a restart.
     */
    @Test
    public void hideFolderCountersCountsTheTabsAgainAtOnce() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_FOLDER_COUNTERS);
        HiddenChatsForTests.Fake telegram = HiddenChatsForTests.use(new HiddenChatsForTests.Fake());
        telegram.users.put(0, 1000L);
        telegram.users.put(2, 3000L);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference counters = pageOf(controller).findPreference(Settings.HIDE_FOLDER_COUNTERS.key);
            for (Boolean value : new Boolean[]{Boolean.TRUE, Boolean.FALSE}) {
                telegram.recounted.clear();
                assertTrue(counters.getOnPreferenceChangeListener().onPreferenceChange(counters, value));
                assertTrue("not before the switch is saved", telegram.recounted.isEmpty());
                ShadowLooper.idleMainLooper();
                assertEquals(value + " counts each signed-in account again", Arrays.asList(0, 2), telegram.recounted);
            }
        } finally {
            HiddenChatsForTests.restore();
        }
    }

    /**
     * Holiday look brings a row for the text beside the chat list's title, under its switch. A tap
     * opens an editor that saves the text cleaned and refuses text that's too long, and a restart
     * is owed only while the saved text isn't the one running.
     */
    @Test
    public void theTitleEmojiRowSavesCleanTextAndSaysWhenARestartIsOwed() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HOLIDAY_LOOK);
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull("a build without the title target has no row", pageOf(controller).findPreference(TitleEmojiEditor.KEY));
        }
        PatchFamily.capabilitiesForTests = null;
        String tree = new String(Character.toChars(0x1F384));
        String invitation = "Add an emoji or a few letters after Telegram's name at the top of the chat list. It stays on "
                + "this phone, and your Premium emoji status is left alone.";
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            Preference row = rows.get(indexOfKey(rows, Settings.HOLIDAY_LOOK.key) + 1);
            assertEquals(TitleEmojiEditor.KEY, row.getKey());
            assertEquals("Emoji next to the chat list title", String.valueOf(row.getTitle()));
            assertEquals(invitation, String.valueOf(row.getSummary()));
            assertFalse("it stores nothing itself", row.isPersistent());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(editor.isShowing());
            assertEquals("Emoji next to the chat list title", String.valueOf(shadowOf(editor).getTitle()));
            EditText field = editor.findViewById(android.R.id.edit);
            assertEquals("", field.getText().toString());
            StringBuilder tooLong = new StringBuilder();
            for (int i = 0; i <= app.hushtelegram.extension.telegram.misc.TitleEmoji.MAX_CODE_POINTS; i++) tooLong.append(tree);
            field.setText(tooLong);
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("too long keeps the dialog", editor.isShowing());
            assertEquals("That's too long. Try an emoji or two, or a short word.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.TITLE_EMOJI.savedValue());

            field.setText("  " + tree + "\n");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            // The write is on the worker, and the dialog closes once its answer is back.
            settle();
            assertFalse(editor.isShowing());
            assertEquals("saved cleaned", tree, Settings.TITLE_EMOJI.savedValue());
            assertTrue("the chat list shows it after a restart",
                    app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                            .contains(Settings.TITLE_EMOJI.key));
            assertEquals(app.hushtelegram.extension.shared.L10n.isolate(tree) + " shows after Telegram's name at the top "
                    + "of the chat list, on this phone only. Tap to change it.", String.valueOf(row.getSummary()));

            // Cleared again, it's what Telegram runs with, so nothing waits for a restart.
            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            field = editor.findViewById(android.R.id.edit);
            assertEquals(tree, field.getText().toString());
            field.setText("");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals("", Settings.TITLE_EMOJI.savedValue());
            assertEquals("Saved.", ShadowToast.getTextOfLatestToast());
            assertFalse(app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .contains(Settings.TITLE_EMOJI.key));
            assertEquals(invitation, String.valueOf(row.getSummary()));
        } finally {
            Settings.TITLE_EMOJI.resetToDefault();
            app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .remove(Settings.TITLE_EMOJI.key);
        }
    }

    /**
     * The device in Active sessions (#79): a row under Don't notify contacts says what the other
     * sessions see, and its editor saves a device name and a system version together, cleaned to
     * one line, owing a restart. Emptied again, Telegram's own go out and nothing waits.
     */
    @Test
    public void theSessionDeviceRowSavesBothAndOwesARestart() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        String model = app.hushtelegram.extension.telegram.misc.SessionDevice.stockModel();
        String stock = "Your other sessions see " + model + ", SDK 30.";
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            Preference row = rows.get(indexOfKey(rows, Settings.QUIET_SIGN_UP.key) + 1);
            assertEquals(SessionDeviceEditor.KEY, row.getKey());
            assertEquals("Device in Active sessions", String.valueOf(row.getTitle()));
            assertEquals(stock, String.valueOf(row.getSummary()).replaceAll("[^\\p{ASCII}]", ""));
            assertFalse("it stores nothing itself", row.isPersistent());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(editor.isShowing());
            assertEquals("Device in Active sessions", String.valueOf(shadowOf(editor).getTitle()));
            EditText name = editor.findViewById(SessionDeviceEditor.NAME_FIELD);
            EditText system = editor.findViewById(SessionDeviceEditor.SYSTEM_FIELD);
            assertEquals("", name.getText().toString());
            assertEquals("an empty box sends what the hint says", model, String.valueOf(name.getHint()));
            assertEquals("SDK 30", String.valueOf(system.getHint()));

            name.setText("  Office\n\tPC ");
            system.setText("Windows 11");
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_FALSE)) {
                editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                settle();
            }
            assertTrue("a save that fails keeps the dialog", editor.isShowing());
            assertEquals("Couldn't save the device. Try again in a moment.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.SESSION_DEVICE_NAME.savedValue());
            assertEquals("", Settings.SESSION_SYSTEM_VERSION.savedValue());

            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            // The write is on the worker, and the dialog closes once its answer is back.
            settle();
            assertFalse(editor.isShowing());
            assertEquals("saved cleaned", "Office PC", Settings.SESSION_DEVICE_NAME.savedValue());
            assertEquals("Windows 11", Settings.SESSION_SYSTEM_VERSION.savedValue());
            assertTrue("each account sends it after a restart",
                    app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                            .contains(Settings.SESSION_DEVICE_NAME.key));
            assertEquals("Your other sessions see Office PC, Windows 11.",
                    String.valueOf(row.getSummary()).replaceAll("[^\\p{ASCII}]", ""));

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            name = editor.findViewById(SessionDeviceEditor.NAME_FIELD);
            system = editor.findViewById(SessionDeviceEditor.SYSTEM_FIELD);
            assertEquals("Office PC", name.getText().toString());
            name.setText("");
            system.setText(" ");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals("", Settings.SESSION_DEVICE_NAME.savedValue());
            assertEquals("", Settings.SESSION_SYSTEM_VERSION.savedValue());
            assertEquals("Saved.", ShadowToast.getTextOfLatestToast());
            assertFalse(app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .contains(Settings.SESSION_DEVICE_NAME.key));
            assertEquals(stock, String.valueOf(row.getSummary()).replaceAll("[^\\p{ASCII}]", ""));
        } finally {
            Settings.SESSION_DEVICE_NAME.resetToDefault();
            Settings.SESSION_SYSTEM_VERSION.resetToDefault();
            app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .remove(Settings.SESSION_DEVICE_NAME.key);
            app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .remove(Settings.SESSION_SYSTEM_VERSION.key);
        }
    }

    /**
     * Link preview rules (#79): the row under Fix link previews opens the rules, one per line. Save
     * keeps the lines that are rules, written the editor's way, and says how many it left out.
     * Default rules puts the starting rules back in the box without saving them, and rules too long
     * to keep or a write that fails keep the dialog and what was typed.
     */
    @Test
    public void theLinkPreviewRulesEditorKeepsTheRulesAndSaysWhatItLeftOut() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        String defaults = app.hushtelegram.extension.telegram.misc.LinkPreviewRules.DEFAULT_RULES;
        String kept = "x.com -> fixupx.com\n*.example.org -> *.mirror.example";
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference row = pageOf(controller).findPreference(LinkPreviewRulesEditor.KEY);
            assertFalse("it stores nothing itself", row.isPersistent());
            AlertDialog editor = dialogOf(row);
            assertTrue(editor.isShowing());
            assertEquals("Link preview rules", String.valueOf(shadowOf(editor).getTitle()));
            EditText field = editor.findViewById(android.R.id.edit);
            assertEquals(defaults, field.getText().toString());
            assertEquals("One rule per line, like x.com/*/status -> fixupx.com", String.valueOf(field.getHint()));

            field.setText("X.COM  ->  FixupX.com\nnot a rule\n\n*.Example.org -> *.mirror.example\nx.com -> x.com");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals(kept, Settings.LINK_PREVIEW_RULE_LIST.savedValue());
            assertEquals("Lines left out: 2. They aren't rules.", ShadowToast.getTextOfLatestToast());
            assertEquals("Rules: 2. Fix link previews follows these for the links you send.", String.valueOf(row.getSummary()));

            // Default rules only fills the box: Cancel keeps what was saved.
            editor = dialogOf(row);
            field = editor.findViewById(android.R.id.edit);
            assertEquals(kept, field.getText().toString());
            editor.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            assertTrue("Default rules keeps the dialog", editor.isShowing());
            assertEquals(defaults, field.getText().toString());
            editor.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertEquals(kept, Settings.LINK_PREVIEW_RULE_LIST.savedValue());

            // Emptied, there are no rules and the row says how to add one.
            editor = dialogOf(row);
            field = editor.findViewById(android.R.id.edit);
            field.setText("");
            ShadowToast.reset();
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertNull("nothing to say when every line was a rule", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.LINK_PREVIEW_RULE_LIST.savedValue());
            assertEquals("No rules yet. Add one per line, like x.com/*/status -> fixupx.com.", String.valueOf(row.getSummary()));

            // Rules too long to keep stay in the box, and nothing is saved.
            StringBuilder many = new StringBuilder();
            for (int i = 0; many.length() <= app.hushtelegram.extension.telegram.misc.LinkPreviewRules.MAX_TEXT + 50; i++) {
                many.append("site").append(i).append(".com -> fixupx.com\n");
            }
            editor = dialogOf(row);
            field = editor.findViewById(android.R.id.edit);
            field.setText(many);
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertTrue(editor.isShowing());
            assertEquals(many.toString(), field.getText().toString());
            assertEquals("Too many rules to keep. Take some out.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.LINK_PREVIEW_RULE_LIST.savedValue());

            field.setText("x.com -> fixupx.com");
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_FALSE)) {
                editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                settle();
            }
            assertTrue("a save that fails keeps the dialog", editor.isShowing());
            assertEquals("Couldn't save the rules. Try again in a moment.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.LINK_PREVIEW_RULE_LIST.savedValue());
            editor.dismiss();
        } finally {
            Settings.LINK_PREVIEW_RULE_LIST.resetToDefault();
        }
    }

    /**
     * The own title's switch and its text row sit under the emoji's row (#86). The editor saves a
     * cleaned title, refuses one that's too long, and a restart is owed only while the saved text
     * isn't the one running.
     */
    @Test
    public void theChatListTitleRowsSaveACleanTitleAndSayWhenARestartIsOwed() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HOLIDAY_LOOK);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.TITLE_EMOJI);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNull("a build without the title target has no switch", page.findPreference(Settings.CHAT_LIST_TITLE.key));
            assertNull("or text row", page.findPreference(TitleEmojiEditor.TITLE_KEY));
        }
        PatchFamily.capabilitiesForTests = null;
        String invitation = "Type what shows in place of Telegram's name while Your own chat list title is on. Empty keeps "
                + "Telegram's name.";
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = new ArrayList<>();
            collect(pageOf(controller).getPreferenceScreen(), rows);
            int emoji = indexOfKey(rows, TitleEmojiEditor.KEY);
            assertEquals(Settings.CHAT_LIST_TITLE.key, rows.get(emoji + 1).getKey());
            Preference row = rows.get(emoji + 2);
            assertEquals(TitleEmojiEditor.TITLE_KEY, row.getKey());
            assertEquals("Text for the chat list title", String.valueOf(row.getTitle()));
            assertEquals(invitation, String.valueOf(row.getSummary()));
            assertFalse("it stores nothing itself", row.isPersistent());

            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertTrue(editor.isShowing());
            assertEquals("Text for the chat list title", String.valueOf(shadowOf(editor).getTitle()));
            EditText field = editor.findViewById(android.R.id.edit);
            assertEquals("", field.getText().toString());
            assertEquals("A short name", String.valueOf(field.getHint()));
            StringBuilder tooLong = new StringBuilder();
            for (int i = 0; i <= app.hushtelegram.extension.telegram.misc.TitleEmoji.MAX_TITLE_CODE_POINTS; i++) tooLong.append('a');
            field.setText(tooLong);
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("too long keeps the dialog", editor.isShowing());
            assertEquals("That's too long. Try a shorter name.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.CHAT_LIST_TITLE_TEXT.savedValue());

            field.setText("  My   chats\n");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals("saved cleaned", "My chats", Settings.CHAT_LIST_TITLE_TEXT.savedValue());
            assertEquals("the emoji is a separate text", "", Settings.TITLE_EMOJI.savedValue());
            assertTrue("the chat list shows it after a restart",
                    app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                            .contains(Settings.CHAT_LIST_TITLE_TEXT.key));
            assertEquals(app.hushtelegram.extension.shared.L10n.isolate("My chats") + " shows in place of Telegram's name "
                    + "while Your own chat list title is on. Tap to change it.", String.valueOf(row.getSummary()));

            // Cleared again, it's what Telegram runs with, so nothing waits for a restart.
            assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
            ShadowLooper.idleMainLooper();
            editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            field = editor.findViewById(android.R.id.edit);
            assertEquals("My chats", field.getText().toString());
            field.setText("");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertFalse(editor.isShowing());
            assertEquals("", Settings.CHAT_LIST_TITLE_TEXT.savedValue());
            assertEquals("Saved.", ShadowToast.getTextOfLatestToast());
            assertFalse(app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .contains(Settings.CHAT_LIST_TITLE_TEXT.key));
            assertEquals(invitation, String.valueOf(row.getSummary()));
        } finally {
            Settings.CHAT_LIST_TITLE_TEXT.resetToDefault();
            app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending
                    .remove(Settings.CHAT_LIST_TITLE_TEXT.key);
        }
    }

    /**
     * Chat list banner (#86): the row sits under the own title's text row and offers none, five
     * gradients and a picture. A gradient saves at once; a picture not picked yet opens the gallery
     * and is saved from there; None takes the picture away too.
     */
    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void theChatListBannerRowPicksAGradientAPictureOrNone() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HOLIDAY_LOOK);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHAT_LIST_TITLE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNull("a build without the bar's hooks has no row",
                    pageOf(controller).findPreference(HushTelegramPreferenceFragment.CHAT_LIST_BANNER_ROW));
        }
        PatchFamily.capabilitiesForTests = null;
        Context appContext = RuntimeEnvironment.getApplication();
        Uri gallery = Uri.parse("content://media.test/picture/86");
        android.graphics.Bitmap made = android.graphics.Bitmap.createBitmap(60, 20, android.graphics.Bitmap.Config.ARGB_8888);
        java.io.ByteArrayOutputStream png = new java.io.ByteArrayOutputStream();
        made.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, png);
        shadowOf(appContext.getContentResolver()).registerInputStream(gallery, new java.io.ByteArrayInputStream(png.toByteArray()));
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            Preference row = rows.get(indexOfKey(rows, TitleEmojiEditor.TITLE_KEY) + 1);
            assertEquals(HushTelegramPreferenceFragment.CHAT_LIST_BANNER_ROW, row.getKey());
            assertEquals("Chat list banner", String.valueOf(row.getTitle()));
            assertEquals("None. Tap to pick colors or a picture.", String.valueOf(row.getSummary()));
            assertFalse("it stores nothing itself", row.isPersistent());

            AlertDialog choice = dialogOf(row);
            assertEquals("Chat list banner", String.valueOf(shadowOf(choice).getTitle()));
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < choice.getListView().getCount(); i++) labels.add(String.valueOf(choice.getListView().getItemAtPosition(i)));
            assertEquals(java.util.Arrays.asList("None", "Dusk", "Ocean", "Forest", "Ember", "Slate", "Picture from your gallery"), labels);
            assertEquals("none is checked", 0, choice.getListView().getCheckedItemPosition());
            Button swap = choice.getButton(AlertDialog.BUTTON_POSITIVE);
            assertTrue("no picture yet, so nothing to swap", swap == null || swap.getVisibility() != View.VISIBLE);
            shadowOf(choice).clickOnItem(2);
            settle();
            settle();
            assertFalse(choice.isShowing());
            assertEquals("ocean", Settings.CHAT_LIST_BANNER.savedValue());
            assertEquals("Ocean", String.valueOf(row.getSummary()));

            choice = dialogOf(row);
            assertEquals("the saved one is checked", 2, choice.getListView().getCheckedItemPosition());
            shadowOf(choice).clickOnItem(6);
            settle();
            ShadowActivity.IntentForResult picker = shadowOf(controller.get()).getNextStartedActivityForResult();
            assertEquals(HushTelegramPreferenceFragment.CHAT_LIST_BANNER_REQUEST, picker.requestCode);
            assertEquals(Intent.ACTION_GET_CONTENT, picker.intent.getAction());
            assertEquals("the gradient stays until a picture lands", "ocean", Settings.CHAT_LIST_BANNER.savedValue());
            shadowOf(controller.get()).receiveResult(picker.intent, Activity.RESULT_OK, new Intent().setData(gallery));
            settle();
            settle();
            assertTrue(SavedPicture.present(appContext, SavedPicture.CHAT_LIST_BANNER));
            assertFalse("the lists' picture is a separate file", SavedPicture.present(appContext, SavedPicture.LIST_BACKGROUND));
            assertEquals(ChatListBanner.PICTURE, Settings.CHAT_LIST_BANNER.savedValue());
            assertEquals("Banner picture saved.", ShadowToast.getTextOfLatestToast());
            assertEquals("Your picture", String.valueOf(row.getSummary()));

            choice = dialogOf(row);
            assertEquals(6, choice.getListView().getCheckedItemPosition());
            assertEquals("Choose another picture", String.valueOf(choice.getButton(AlertDialog.BUTTON_POSITIVE).getText()));
            shadowOf(choice).clickOnItem(0);
            settle();
            assertFalse(choice.isShowing());
            assertFalse(SavedPicture.present(appContext, SavedPicture.CHAT_LIST_BANNER));
            assertEquals(ChatListBanner.NONE, Settings.CHAT_LIST_BANNER.savedValue());
            assertEquals("Banner removed.", ShadowToast.getTextOfLatestToast());
            assertEquals("None. Tap to pick colors or a picture.", String.valueOf(row.getSummary()));
        } finally {
            SavedPicture.remove(appContext, SavedPicture.CHAT_LIST_BANNER);
            Settings.CHAT_LIST_BANNER.resetToDefault();
        }
    }

    /**
     * The banner's opacity and picture zoom (#116) sit right under the Chat list banner row, only in
     * a build where the bar's hooks went in, and each saves a percent from its list at once.
     */
    @Test
    public void theBannerOpacityAndZoomRowsSaveAPercentFromTheirLists() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HOLIDAY_LOOK);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHAT_LIST_TITLE);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNull("a build without the bar's hooks has no opacity row", page.findPreference(HushTelegramPreferenceFragment.BANNER_OPACITY_ROW));
            assertNull("nor a zoom row", page.findPreference(HushTelegramPreferenceFragment.BANNER_ZOOM_ROW));
        }
        PatchFamily.capabilitiesForTests = null;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int at = indexOfKey(rows, HushTelegramPreferenceFragment.CHAT_LIST_BANNER_ROW);
            Preference opacity = rows.get(at + 1);
            Preference zoom = rows.get(at + 2);
            assertEquals(HushTelegramPreferenceFragment.BANNER_OPACITY_ROW, opacity.getKey());
            assertEquals("Banner opacity", String.valueOf(opacity.getTitle()));
            assertEquals("100%. Lower lets Telegram's bar show through.", String.valueOf(opacity.getSummary()));
            assertFalse("it stores nothing itself", opacity.isPersistent());
            assertEquals(HushTelegramPreferenceFragment.BANNER_ZOOM_ROW, zoom.getKey());
            assertEquals("Banner picture zoom", String.valueOf(zoom.getTitle()));
            assertEquals("100%. Higher shows the middle of your picture larger.", String.valueOf(zoom.getSummary()));
            assertFalse("it stores nothing itself", zoom.isPersistent());

            AlertDialog list = dialogOf(opacity);
            assertEquals("Banner opacity", String.valueOf(shadowOf(list).getTitle()));
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < list.getListView().getCount(); i++) labels.add(String.valueOf(list.getListView().getItemAtPosition(i)));
            assertEquals(Arrays.asList("100%", "80%", "60%", "40%", "20%"), labels);
            assertEquals("the saved opacity is checked", 0, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(2);
            settle();
            assertFalse(list.isShowing());
            assertEquals(60, (int) Settings.CHAT_LIST_BANNER_OPACITY.savedValue());
            assertEquals("60%. Lower lets Telegram's bar show through.", String.valueOf(opacity.getSummary()));
            list = dialogOf(opacity);
            assertEquals("the new one is checked", 2, list.getListView().getCheckedItemPosition());
            list.dismiss();

            list = dialogOf(zoom);
            assertEquals("Banner picture zoom", String.valueOf(shadowOf(list).getTitle()));
            labels.clear();
            for (int i = 0; i < list.getListView().getCount(); i++) labels.add(String.valueOf(list.getListView().getItemAtPosition(i)));
            assertEquals(Arrays.asList("100%", "125%", "150%", "175%", "200%"), labels);
            assertEquals("the saved zoom is checked", 0, list.getListView().getCheckedItemPosition());
            shadowOf(list).clickOnItem(4);
            settle();
            assertFalse(list.isShowing());
            assertEquals(200, (int) Settings.CHAT_LIST_BANNER_ZOOM.savedValue());
            assertEquals("200%. Higher shows the middle of your picture larger.", String.valueOf(zoom.getSummary()));
            assertEquals("picking a zoom leaves the opacity alone", 60, (int) Settings.CHAT_LIST_BANNER_OPACITY.savedValue());
        } finally {
            PatchFamily.capabilitiesForTests = null;
            Settings.CHAT_LIST_BANNER_OPACITY.resetToDefault();
            Settings.CHAT_LIST_BANNER_ZOOM.resetToDefault();
        }
    }

    @Test
    public void aListThatIsTooLongOrHasALongLineIsSaid() {
        StringBuilder many = new StringBuilder();
        for (int i = 0; i <= app.hushtelegram.extension.telegram.misc.MessageFilters.MAX_FILTERS; i++) many.append("word").append(i).append('\n');
        assertEquals("A list holds up to 100 filters.", FilterEditor.refusal(many.toString()));
        assertEquals("Line 2 is longer than 200 characters.",
                FilterEditor.refusal("ok\n" + new String(new char[201]).replace('\0', 'x')));
        assertNull(FilterEditor.refusal(""));
        assertNull(FilterEditor.refusal("\n  \n"));
    }

    /**
     * Save names the line whose count only makes work, and the line a list's expressions run out of
     * room at, and saves neither list. Each of the second list's lines is fine alone.
     */
    @Test
    public void saveNamesTheLineACountMakesSlowAndTheLineAListRunsOutAt() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BY_KEYWORD);
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference groups = pageOf(controller).findPreference(FilterEditor.GROUPS);
            assertTrue(groups.getOnPreferenceClickListener().onPreferenceClick(groups));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            EditText field = editor.findViewById(android.R.id.edit);

            field.setText("spam\n\n/\\d{4}-\\d{2}/\n/(?:(?=x)){16777215}(?!x)/");
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("a count that only makes work keeps the dialog", editor.isShowing());
            assertEquals("Line 4 may be slow on long messages. Try a simpler pattern.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());

            StringBuilder heavy = new StringBuilder("spam\n");
            for (int i = 0; i < 7; i++) {
                String line = "/x.*a?b?c?d?" + i + "/";
                assertNull(line, MessageFilters.problem(line));
                heavy.append(line).append('\n');
            }
            field.setText(heavy);
            editor.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("a list past what its expressions may add up to keeps the dialog", editor.isShowing());
            assertEquals("Line 8 may be slow on long messages. Try a simpler pattern.", ShadowToast.getTextOfLatestToast());
            assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        } finally {
            Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
            Settings.MESSAGE_FILTERS_CHANNELS.resetToDefault();
        }
    }

    /**
     * Try runs a typed message against the lines as they stand, saved or not, and names the first
     * one that would hide it, or says why the list can't be tried in Save's words. None of it is
     * saved or toasted: the answer goes once either text changes, and the message is gone when the
     * editor opens again.
     */
    @Test
    public void theFilterEditorTriesAMessageWithoutKeepingIt() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BY_KEYWORD);
        ShadowToast.reset();
        Settings.MESSAGE_FILTERS_GROUPS.save("saved line");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference groups = pageOf(controller).findPreference(FilterEditor.GROUPS);
            assertTrue(groups.getOnPreferenceClickListener().onPreferenceClick(groups));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            EditText field = editor.findViewById(android.R.id.edit);
            EditText sample = editor.findViewById(android.R.id.input);
            TextView answer = editor.getWindow().getDecorView().findViewWithTag(EditorForm.ANSWER);
            Button tryIt = editor.getButton(AlertDialog.BUTTON_NEUTRAL);
            assertEquals("Try", tryIt.getText().toString());
            assertEquals(View.GONE, answer.getVisibility());
            assertFalse("the message stays out of the screen's saved state", sample.isSaveEnabled());
            assertTrue("and out of the keyboard's learning", (sample.getImeOptions() & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0);
            assertEquals("and out of autofill", View.IMPORTANT_FOR_AUTOFILL_NO, sample.getImportantForAutofill());

            field.setText("airdrop\n\n/free\\s+crypto/\ncrypto");
            tryIt.performClick();
            settle();
            assertEquals(View.VISIBLE, answer.getVisibility());
            assertEquals("Type a message to try the filters on.", answer.getText().toString());

            sample.setText("Get FREE   crypto now");
            assertEquals("a changed text takes the answer away", View.GONE, answer.getVisibility());
            tryIt.performClick();
            settle();
            assertEquals("the first line that matches, numbered as shown",
                    "Line 3 would hide this message: ⁨/free\\s+crypto/⁩", answer.getText().toString());

            sample.setText("nothing to see");
            tryIt.performClick();
            settle();
            assertEquals("No filter here would hide this message.", answer.getText().toString());

            sample.setText("crypto");
            tryIt.performClick();
            sample.setText("crypto, changed before the answer came");
            settle();
            assertEquals("an answer for a message that has changed since isn't shown", View.GONE, answer.getVisibility());

            field.setText("spam\n/(a+)+/");
            sample.setText("aaaa");
            tryIt.performClick();
            settle();
            assertEquals("Line 2 may be slow on long messages. Try a simpler pattern.", answer.getText().toString());

            field.setText("\n\n");
            tryIt.performClick();
            settle();
            assertEquals("There are no filters to try yet.", answer.getText().toString());

            assertTrue("Try leaves the editor open", editor.isShowing());
            assertEquals("nothing tried is saved", "saved line", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
            assertEquals("nor toasted", 0, ShadowToast.shownToastCount());

            editor.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue(groups.getOnPreferenceClickListener().onPreferenceClick(groups));
            ShadowLooper.idleMainLooper();
            AlertDialog again = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            assertNotSame(editor, again);
            assertEquals("", ((EditText) again.findViewById(android.R.id.input)).getText().toString());
            assertEquals("saved line", ((EditText) again.findViewById(android.R.id.edit)).getText().toString());
        } finally {
            Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
            Settings.MESSAGE_FILTERS_CHANNELS.resetToDefault();
        }
    }

    /**
     * Try waits for its answer before it takes another tap, so taps can't stack checks on the
     * shared workers, and with no worker free it says so rather than checking on the main thread.
     */
    @Test
    public void theFilterEditorTriesOneMessageAtATimeAndNeverOnTheMainThread() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BY_KEYWORD);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference groups = pageOf(controller).findPreference(FilterEditor.GROUPS);
            assertTrue(groups.getOnPreferenceClickListener().onPreferenceClick(groups));
            ShadowLooper.idleMainLooper();
            AlertDialog editor = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            ((EditText) editor.findViewById(android.R.id.edit)).setText("crypto");
            ((EditText) editor.findViewById(android.R.id.input)).setText("crypto");
            TextView answer = editor.getWindow().getDecorView().findViewWithTag(EditorForm.ANSWER);
            Button tryIt = editor.getButton(AlertDialog.BUTTON_NEUTRAL);

            // A click that reaches the button while it waits, as a program or some accessibility paths can, starts nothing.
            tryIt.setEnabled(false);
            tryIt.performClick();
            settle();
            assertEquals("", answer.getText().toString());
            tryIt.setEnabled(true);

            tryIt.performClick();
            assertFalse("Try waits for the answer", tryIt.isEnabled());
            settle();
            assertTrue(tryIt.isEnabled());
            assertEquals("Line 1 would hide this message: ⁨crypto⁩", answer.getText().toString());

            try (app.hushtelegram.extension.shared.WorkerPoolForTests full = app.hushtelegram.extension.shared.WorkerPoolForTests.fill()) {
                tryIt.performClick();
                assertTrue("a refused check gives Try back", tryIt.isEnabled());
                assertEquals("and isn't checked on the main thread instead",
                        "Couldn't try it now. Try again in a moment.", answer.getText().toString());
            }
            settle();

            // A check that breaks gives Try back and still answers.
            answer.setText("");
            FilterEditor.check = (typed, message) -> { throw new IllegalStateException("broken check"); };
            tryIt.performClick();
            settle();
            assertTrue(tryIt.isEnabled());
            assertEquals("Couldn't try it now. Try again in a moment.", answer.getText().toString());
        } finally {
            FilterEditor.check = FilterEditor::verdict;
            Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
        }
    }

    /** Its row says nothing leaves the phone until a chat or message is turned on, so off forgets them. */
    @Test
    public void switchingOutsideTranslateOffForgetsTheChatsTurnedOn() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.OUTSIDE_TRANSLATE);
        Settings.OUTSIDE_TRANSLATE.save(true);
        app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertTrue(OutsideTranslateForTests.toggleChat(7, 42));
            SwitchPreference row = (SwitchPreference) pageOf(controller).findPreference(Settings.OUTSIDE_TRANSLATE.key);
            assertTrue(row.getOnPreferenceChangeListener().onPreferenceChange(row, Boolean.TRUE));
            assertTrue("switching on forgot the chat", OutsideTranslateForTests.chatOn(7, 42));
            assertTrue(row.getOnPreferenceChangeListener().onPreferenceChange(row, Boolean.FALSE));
            app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.reset();
            assertFalse(OutsideTranslateForTests.chatOn(7, 42));
        } finally {
            Settings.OUTSIDE_TRANSLATE.resetToDefault();
            app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.reset();
        }
    }

    @Test
    public void localNotificationFactsStayReadableWhenTheRepairIsOffOrPaused() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.REPAIR_FIREBASE_PUSH);
        Settings.REPAIR_FIREBASE_PUSH.save(false);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            PauseForTests.pause(reason);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                Preference status = pageOf(controller).findPreference("local_notification_status");
                assertNotNull("local facts must remain visible with repair off and Pause " + reason, status);
                assertEquals("Notification status on this phone", status.getTitle());
                assertTrue("local status opens details and Android settings", status.isSelectable());
                assertFalse("local facts must not become a saved preference", status.isPersistent());
                assertTrue(String.valueOf(status.getSummary()), String.valueOf(status.getSummary()).contains("Notification permission:"));
                assertTrue(String.valueOf(status.getSummary()), String.valueOf(status.getSummary()).contains("Signed-in accounts: Unknown"));
                assertTrue(String.valueOf(status.getSummary()), String.valueOf(status.getSummary()).contains("Tap for details and Android settings."));
                status.getOnPreferenceClickListener().onPreferenceClick(status);
                AlertDialog details = ShadowAlertDialog.getLatestAlertDialog();
                assertTrue(String.valueOf(shadowOf(details).getMessage()).contains("Accounts Telegram confirmed for notifications: Unknown"));
                details.dismiss();
            }
            PauseForTests.resume();
        }
        Settings.REPAIR_FIREBASE_PUSH.resetToDefault();
    }

    @Test
    public void omittedRepairHasNoLocalNotificationRowOrUnrelatedNotificationControls() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertEquals(null, page.findPreference("local_notification_status"));
            assertEquals(null, page.findPreference(Settings.REPAIR_FIREBASE_PUSH.key));
            assertEquals(null, page.findPreference(Settings.KEEP_ALIVE_RUNNING.key));
            assertFalse(sections(page).contains("Notifications"));
        }
    }

    @Test
    public void theTypedMessageAndJoinQuestionsShowOnlyWhenTheirHooksWerePatchedIn() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.ASK_BEFORE_STICKER);
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.ASK_BEFORE_STICKER.key));
            assertNotNull(page.findPreference(Settings.ASK_BEFORE_ROUND_VIDEO.key));
            assertEquals(null, page.findPreference(Settings.ASK_BEFORE_MESSAGE.key));
            assertEquals(null, page.findPreference(Settings.ASK_BEFORE_JOIN.key));
            assertEquals(null, page.findPreference(Settings.HIDE_RECORD_BUTTON.key));
            assertEquals(null, page.findPreference(Settings.RECORD_VOICE_ONLY.key));
            assertEquals(null, page.findPreference(Settings.RECORD_ROUND_ONLY.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.ASK_TEXT, PatchFamily.Capability.ASK_JOIN,
                PatchFamily.Capability.HIDE_RECORD, PatchFamily.Capability.VOICE_ONLY, PatchFamily.Capability.ROUND_ONLY);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.ASK_BEFORE_MESSAGE.key));
            assertNotNull(page.findPreference(Settings.ASK_BEFORE_JOIN.key));
            assertNotNull(page.findPreference(Settings.HIDE_RECORD_BUTTON.key));
            assertNotNull(page.findPreference(Settings.RECORD_VOICE_ONLY.key));
            assertNotNull(page.findPreference(Settings.RECORD_ROUND_ONLY.key));
        }
    }

    @Test
    public void theKeepAliveSwitchShowsOnlyWhenItsStartWasPatchedIn() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.REPAIR_FIREBASE_PUSH);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.FIREBASE_CERTIFICATE_HEADER,
                PatchFamily.Capability.FIREBASE_LOCAL_STATUS);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertNotNull(page.findPreference(Settings.REPAIR_FIREBASE_PUSH.key));
            assertEquals(null, page.findPreference(Settings.KEEP_ALIVE_RUNNING.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.KEEP_ALIVE_RUNNING);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertNotNull(pageOf(controller).findPreference(Settings.KEEP_ALIVE_RUNNING.key));
        }
    }

    /** Partial target matches used to show the complete-build promise beside the family switch. */
    @Test
    public void partialBuildRowsNameTheirSurvivingAndMissingCoverage() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        for (PatchFamily.Capability missing : PatchFamily.Capability.values()) {
            Set<PatchFamily.Capability> installed = EnumSet.allOf(PatchFamily.Capability.class);
            installed.remove(missing);
            PatchFamily.capabilitiesForTests = installed;
            List<PatchFamily.Capability> switchTargets = new ArrayList<>();
            for (PatchFamily.Capability target : missing.family.expectedCapabilities()) {
                if (!target.rowOnly) switchTargets.add(target);
            }
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment page = pageOf(controller);
                String summary = String.valueOf(page.findPreference(missing.family.switches.get(0).key).getSummary());
                if (missing.rowOnly) {
                    // Only that target's own row is gone; the switch still does what its description says.
                    assertFalse(missing + ": " + summary, summary.startsWith("This patched app"));
                } else if (switchTargets.size() == 1) {
                    assertEquals("This patched app doesn't change " + missing.label + ".", summary);
                } else {
                    assertTrue(summary, summary.startsWith("This patched app changes "));
                    assertTrue(summary, summary.endsWith(" but not " + missing.label + "."));
                    for (PatchFamily.Capability covered : switchTargets) {
                        if (covered != missing) assertTrue(summary, summary.contains(covered.label));
                    }
                }
                assertTrue("a build family's configuration switch was disabled", page.findPreference(missing.family.switches.get(0).key).isEnabled());
            }
        }

        // A complete build: every usage report hooked, so the row keeps its plain summary.
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertEquals("Stops usage reports to Telegram, like how long you read each channel post and what you tap "
                    + "on Premium screens. Messages and calls work as before.",
                    String.valueOf(page.findPreference(Settings.DISABLE_ANALYTICS.key).getSummary()));
        }

        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertEquals("This patched app doesn't change "
                            + L10n.join(Arrays.asList("channel ads", "video ads", "search ads")) + ".",
                    String.valueOf(page.findPreference(Settings.HIDE_ADS.key).getSummary()));
            assertEquals("This patched app doesn't change " + L10n.join(Arrays.asList(
                            "channel read metrics", "Premium promo views",
                            "Premium promo taps", "Premium promo accepts", "Premium promo failures", "dual camera reports")) + ".",
                    String.valueOf(page.findPreference(Settings.DISABLE_ANALYTICS.key).getSummary()));
        }
    }

    @Test
    public void thePausedCardSaysWhatStaysInForEveryReason() {
        for (HushTelegramPause.Reason why : HushTelegramPause.Reason.values()) {
            String summary = HushTelegramPreferenceFragment.pausedSummary(why, "org.telegram.messenger.web");
            assertFalse(why + ": " + summary, UNPATCHED.matcher(summary).find());
            assertTrue(why + ": " + summary, summary.contains("Edits made when you patched stay in"));
            // Debug logging is kept as saved while paused, so the card can't say every switch is off.
            assertTrue(why + ": " + summary, summary.contains("Every switch except Debug logging"));
        }

        // The marker counts only in the app's own files folder, and the card names that folder,
        // not the one above it a person finds first. The folder is isolated, so a right-to-left
        // sentence keeps the path in the order it was written.
        String pkg = RuntimeEnvironment.getApplication().getPackageName();
        assertTrue(HushTelegramPreferenceFragment.pausedSummary(HushTelegramPause.Reason.MARKER_FILE, pkg)
                .contains("in " + L10n.isolate("Android/data/" + pkg + "/files") + " paused HushTelegram"));

        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        // A crash-loop pause comes from safe mode, which stays on for the next start too. The card
        // reads that to say whether the next start still runs paused.
        BaseSettings.SAFE_MODE.save(true);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference card = rowsOf(controller).get(0);
            assertEquals("HushTelegram is paused", String.valueOf(card.getTitle()));
            assertEquals(HushTelegramPreferenceFragment.pausedSummary(HushTelegramPause.Reason.CRASH_LOOP, pkg)
                    + " Tap to turn it back on.", String.valueOf(card.getSummary()));
        }
    }

    /**
     * A version is a value set into a sentence, so the row that shows one isolates it: in a
     * right-to-left sentence "449.0.0.54.82" then keeps the order it was written in. The status
     * card leaves the versions to the About page and says only whether the controls are active.
     */
    @Test
    public void theVersionRowsIsolateTheVersions() {
        android.content.Context context = RuntimeEnvironment.getApplication();
        Shadows.shadowOf(context.getPackageManager())
                .getInternalMutablePackageInfo(context.getPackageName()).versionName = "449.0.0.54.82";
        String threads = app.hushtelegram.extension.shared.Utils.getAppVersionName();
        assertTrue("no Telegram version to look for", threads != null && !threads.isEmpty());

        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = rowsOf(controller);
            Preference card = rows.get(0);
            assertEquals("HushTelegram is on", String.valueOf(card.getTitle()));
            assertEquals("Your switches are working.", String.valueOf(card.getSummary()));
            Preference version = null;
            for (Preference row : rows) {
                if ("Version".contentEquals(row.getTitle())) version = row;
            }
            assertNotNull("no Version row", version);
            assertTrue(String.valueOf(version.getSummary()), String.valueOf(version.getSummary()).contains(L10n.isolate(threads)));
        }
    }

    /**
     * The page's own dialogs are drawn over its activity's window: the list of sections and
     * Licenses. Open when the page went, on a rotation, Back or Telegram closing, they outlived that
     * window, which Android reports as a leaked window.
     */
    @Test
    public void thePagesDialogsCloseWhenItsViewGoes() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = rowsOf(controller);
            List<AlertDialog> open = new ArrayList<>();
            Preference jump = rows.get(indexOfKey(rows, "action_jump_to_section"));
            jump.getOnPreferenceClickListener().onPreferenceClick(jump);
            open.add(ShadowAlertDialog.getLatestAlertDialog());
            Preference licenses = null;
            for (Preference row : rows) if ("Licenses".contentEquals(row.getTitle())) licenses = row;
            assertNotNull("no Licenses row", licenses);
            licenses.getOnPreferenceClickListener().onPreferenceClick(licenses);
            open.add(ShadowAlertDialog.getLatestAlertDialog());

            List<String> titles = new ArrayList<>();
            for (AlertDialog dialog : open) {
                assertTrue(dialog.isShowing());
                titles.add(String.valueOf(Shadows.shadowOf(dialog).getTitle()));
            }
            assertEquals(Arrays.asList("Jump to a section", "Licenses"), titles);

            controller.recreate();
            ShadowLooper.idleMainLooper();

            for (AlertDialog dialog : open) {
                assertFalse(Shadows.shadowOf(dialog).getTitle() + " outlived the page", dialog.isShowing());
            }
        }
    }

    /**
     * NOTICE's underlined headings read as rows of = and - on a phone. On screen each heading is
     * bold and the rules are gone, and every word of the notice is still there.
     */
    @Test
    public void theLicensesDialogShowsHeadingsInsteadOfRules() {
        CharSequence shown = HushTelegramPreferenceFragment.noticeForScreen(LicenseNotice.TEXT, Color.WHITE);
        String text = shown.toString();
        assertFalse("a rule line is still on screen", Pattern.compile("(?m)^[=-]{3,}$").matcher(text).find());
        assertFalse("removing the rules left a gap wider than NOTICE's own", text.contains("\n\n\n\n"));
        assertEquals("words went missing", LicenseNotice.TEXT.replaceAll("(?m)^[=-]{3,}$", "").replaceAll("\\s+", " ").trim(),
                text.replaceAll("\\s+", " ").trim());

        Spanned spans = (Spanned) shown;
        List<String> bold = new ArrayList<>();
        for (StyleSpan span : spans.getSpans(0, spans.length(), StyleSpan.class)) {
            if (span.getStyle() == Typeface.BOLD) bold.add(text.substring(spans.getSpanStart(span), spans.getSpanEnd(span)));
        }
        assertTrue(bold.toString(), bold.containsAll(Arrays.asList(
                "HushTelegram NOTICE", "Morphe: Project Name Restriction", "Trademarks", "Material Design icons")));
    }

    /**
     * A switch the file doesn't name stays the person's to change while an import writes. Tapped on
     * a second page with the import's commit still out, it's saved, running and shown on both pages
     * and on one built afterwards, whether the import lands or is put back. The switch the file
     * names waits out of reach meanwhile, for a tap and for Quick setups, and is back when it ends.
     *
     * <p>Every switch used to be shown from its Setting while an import ran, so the tap reached the
     * store and the row went back: the screen and the running value said off, and the next start
     * loaded on.
     */
    @Test
    public void aSwitchTappedWhileAnImportWritesIsSavedRunningAndShownOnEveryPage() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.NORMAL_PASTE);
        String file = new JSONObject().put("format", SettingsBackup.FORMAT).put("schema", SettingsBackup.SCHEMA)
                .put("settings", new JSONObject().put(Settings.HIDE_ADS.key, false)).toString();
        for (boolean lands : new boolean[]{true, false}) {
            String name = lands ? "an import that lands: " : "an import that's put back: ";
            ShadowToast.reset();
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushTelegramPreferenceFragment first = pageOf(controller);
                HushTelegramPreferenceFragment second = pageOf(controller);
                try (FailingStore store = lands ? FailingStore.holding()
                        : FailingStore.holding(FailingStore.Fault.COMMIT_THROWS)) {
                    first.pendingImport = SettingsBackup.parse(file).toBundle();
                    SettingsBackupPreference.showPreview(first);
                    ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                    ShadowLooper.idleMainLooper();
                    assertTrue(name + "the import never reached its commit", store.awaitHeld());

                    for (HushTelegramPreferenceFragment page : Arrays.asList(first, second)) {
                        assertFalse(name + "a switch the import writes is in reach",
                                page.findPreference(Settings.HIDE_ADS.key).isEnabled());
                        assertEquals("Importing settings",
                                String.valueOf(page.findPreference("action_import_settings").getSummary()));
                    }
                    tap(second, Settings.HIDE_ADS.key);
                    assertEquals(name + "Quick setups reached a switch the import writes", 0,
                            second.applyQuickSetup(Collections.singletonMap(Settings.HIDE_ADS, false)));
                    assertFalse(name + "a tap reached a switch the import writes",
                            Setting.preferences.preferences.contains(Settings.HIDE_ADS.key));

                    tap(second, Settings.NORMAL_PASTE.key);
                    assertAgreed(name + "while it writes, ", Settings.NORMAL_PASTE, true, first, second);

                    store.letGo();
                    for (int round = 0; round < 3; round++) {
                        Utils.awaitBackgroundTasksForTests();
                        ShadowLooper.idleMainLooper();
                    }
                }
                assertEquals(name, lands ? "Settings imported. 1 switch changed."
                        : "Couldn't import the settings. Nothing was changed.", ShadowToast.getTextOfLatestToast());
                assertFalse(name + "the import still holds its switches",
                        AbstractPreferenceFragment.settingImportInProgress);
                assertAgreed(name, Settings.NORMAL_PASTE, true, first, second);
                assertAgreed(name, Settings.HIDE_ADS, !lands, first, second);

                controller.recreate();
                ShadowLooper.idleMainLooper();
                HushTelegramPreferenceFragment rebuilt = pageOf(controller);
                assertAgreed(name + "on a page built afterwards, ", Settings.NORMAL_PASTE, true, rebuilt);
                assertAgreed(name + "on a page built afterwards, ", Settings.HIDE_ADS, !lands, rebuilt);
            } finally {
                Settings.HIDE_ADS.resetToDefault();
                Settings.NORMAL_PASTE.resetToDefault();
            }
        }
    }

    /**
     * Save hands a filter list's write to the worker and waits for its answer. The tap comes
     * straight back and the page behind still takes a tap. The dialog stays up with its actions out
     * of reach until the answer is in, so a second Save starts nothing. A write that fails keeps the
     * dialog and what was typed, one that lands closes it, and a page that went in the meantime is
     * told nothing.
     *
     * <p>The write used to be made inside the tap, so the screen stood still for as long as the
     * disk took.
     */
    @Test
    public void aFilterSaveWaitsForItsWriteWithoutHoldingTheScreen() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BY_KEYWORD);
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference groups = page.findPreference(FilterEditor.GROUPS);
            AlertDialog editor = dialogOf(groups);
            EditText field = editor.findViewById(android.R.id.edit);
            Button save = editor.getButton(AlertDialog.BUTTON_POSITIVE);

            field.setText("spam");
            try (FailingStore store = FailingStore.holding(FailingStore.Fault.COMMIT_THROWS)) {
                save.performClick();
                assertWaiting("a save that fails: ", store, editor);
                assertEquals("No filters yet.", String.valueOf(groups.getSummary()));
                assertEquals("the chat read the list before its write landed", "", Settings.MESSAGE_FILTERS_GROUPS.get());
                assertNull("something was said before the write was back", ShadowToast.getLatestToast());
                tap(page, Settings.HIDE_BY_KEYWORD.key);
                assertTrue("the page behind took no tap while the write was out",
                        ((SwitchPreference) page.findPreference(Settings.HIDE_BY_KEYWORD.key)).isChecked());
                assertTrue(Settings.HIDE_BY_KEYWORD.savedValue());

                field.setText("spam\nlater");
                save.performClick();
                store.letGo();
                settle();
            }
            assertTrue("a save that fails keeps the dialog", editor.isShowing());
            assertTrue("its actions are still out of reach", save.isEnabled());
            assertEquals("Couldn't save the filters. Try again in a moment.", ShadowToast.getTextOfLatestToast());
            assertEquals("what was typed is kept", "spam\nlater", field.getText().toString());
            assertEquals("the second Save wrote", "", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
            assertEquals("No filters yet.", String.valueOf(groups.getSummary()));

            field.setText("spam");
            try (FailingStore store = FailingStore.holding()) {
                save.performClick();
                assertWaiting("a save that lands: ", store, editor);
                assertFalse("the list was in the store before its commit was let through",
                        Setting.preferences.preferences.contains(Settings.MESSAGE_FILTERS_GROUPS.key));
                assertEquals("the chat read the list before its write landed", "", Settings.MESSAGE_FILTERS_GROUPS.get());
                field.setText("later");
                save.performClick();
                store.letGo();
                settle();
            }
            assertFalse("a save that landed left the dialog up", editor.isShowing());
            assertEquals("Filters saved.", ShadowToast.getTextOfLatestToast());
            assertEquals("the second Save wrote over the first", "spam", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
            assertEquals("1 filter.", String.valueOf(groups.getSummary()));

            AlertDialog left = dialogOf(groups);
            assertNotSame(editor, left);
            ((EditText) left.findViewById(android.R.id.edit)).setText("spam\nmore");
            ShadowToast.reset();
            try (FailingStore store = FailingStore.holding()) {
                left.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                assertTrue("the write never reached the store", store.awaitHeld());
                controller.get().getFragmentManager().beginTransaction().remove(page).commitNow();
                assertFalse("the dialog outlived its page", left.isShowing());
                store.letGo();
                settle();
            }
            assertEquals("the write a page left behind is lost", "spam\nmore", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
            assertEquals("a page that's gone had its row changed", "1 filter.", String.valueOf(groups.getSummary()));
            assertNull("a page that's gone was told how its save went", ShadowToast.getLatestToast());
            assertEquals("2 filters.", String.valueOf(pageOf(controller).findPreference(FilterEditor.GROUPS).getSummary()));
        } finally {
            Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
            Settings.HIDE_BY_KEYWORD.resetToDefault();
        }
    }

    /**
     * A Save made while a settings import is writing is held back with a note. Nothing is written
     * and the dialog keeps what was typed, so the import can't land over the save or under it, and
     * a Save once the import is done goes through.
     */
    @Test
    public void aFilterSaveWaitsForASettingsImportToFinish() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BY_KEYWORD);
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference groups = pageOf(controller).findPreference(FilterEditor.GROUPS);
            AlertDialog editor = dialogOf(groups);
            EditText field = editor.findViewById(android.R.id.edit);
            Button save = editor.getButton(AlertDialog.BUTTON_POSITIVE);

            field.setText("spam");
            AbstractPreferenceFragment.settingImportInProgress = true;
            save.performClick();
            settle();
            assertEquals("Wait for the settings import to finish, then save again.", ShadowToast.getTextOfLatestToast());
            assertTrue("a save held back closed the dialog", editor.isShowing());
            assertTrue("a save held back left the actions out of reach", save.isEnabled());
            assertEquals("what was typed is kept", "spam", field.getText().toString());
            assertEquals("a save held back wrote", "", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
            assertEquals("No filters yet.", String.valueOf(groups.getSummary()));

            AbstractPreferenceFragment.settingImportInProgress = false;
            save.performClick();
            settle();
            assertFalse("a save after the import left the dialog up", editor.isShowing());
            assertEquals("Filters saved.", ShadowToast.getTextOfLatestToast());
            assertEquals("spam", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        } finally {
            AbstractPreferenceFragment.settingImportInProgress = false;
            Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
            Settings.HIDE_BY_KEYWORD.resetToDefault();
        }
    }

    /** A size picked while a settings import is writing is held back like a Save, with the saved size checked again. */
    @Test
    public void aStickerSizePickHeldForAnImportChecksTheSavedSizeAgain() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.CHANGE_STICKER_SIZE);
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference size = pageOf(controller).findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW);
            AlertDialog picker = dialogOf(size);
            AbstractPreferenceFragment.settingImportInProgress = true;
            shadowOf(picker).clickOnItem(3);
            settle();
            assertEquals("Wait for the settings import to finish, then save again.", ShadowToast.getTextOfLatestToast());
            assertTrue("a pick held back closed the list", picker.isShowing());
            assertEquals("the saved size is checked again", 1, picker.getListView().getCheckedItemPosition());
            assertEquals("a pick held back wrote", 75, (int) Settings.STICKER_SIZE.savedValue());
            assertEquals("75% of Telegram's size", String.valueOf(size.getSummary()));

            // The import writes a size of its own while the list is open.
            Settings.STICKER_SIZE.save(125);
            shadowOf(picker).clickOnItem(0);
            settle();
            assertEquals("what the import saved is checked, not what the list opened with",
                    2, picker.getListView().getCheckedItemPosition());
            Settings.STICKER_SIZE.save(100);
            shadowOf(picker).clickOnItem(0);
            settle();
            assertEquals("a saved size that's none of the choices checks the default, as stickers read it",
                    1, picker.getListView().getCheckedItemPosition());
            assertEquals(100, (int) Settings.STICKER_SIZE.savedValue());
        } finally {
            AbstractPreferenceFragment.settingImportInProgress = false;
            Settings.STICKER_SIZE.resetToDefault();
        }
    }

    /**
     * The translation service's Save and Use Google write on the worker the same way, and the
     * service a message reads as it draws stays the saved one, read without a wait, until the write
     * has landed.
     *
     * <p>Both used to commit inside the tap while holding the lock every message takes to read the
     * service, so a slow disk stopped the chat behind the dialog as well.
     */
    @Test
    public void theTranslationServiceWaitsForItsWriteAndNoMessageWaitsWithIt() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.OUTSIDE_TRANSLATE);
        Context application = RuntimeEnvironment.getApplication();
        SharedPreferences file = application.getSharedPreferences(TRANSLATE_FILE, 0);
        file.edit().clear().commit();
        OutsideTranslateForTests.reset();
        ShadowToast.reset();
        String google = "Google's web translate. Tap to use an AI service with your own key.";
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference row = page.findPreference(TranslateServiceEditor.KEY);
            AlertDialog editor = dialogOf(row);
            EditText key = editor.findViewById(android.R.id.edit);
            ((EditText) editor.findViewById(android.R.id.text1)).setText("https://openrouter.ai/api/v1");
            ((EditText) editor.findViewById(android.R.id.text2)).setText("deepseek/deepseek-chat");
            Button save = editor.getButton(AlertDialog.BUTTON_POSITIVE);

            key.setText("sk-test-123");
            try (FailingStore store = FailingStore.holding(FailingStore.Fault.LOST)) {
                Utils.setContext(store.over(application, TRANSLATE_FILE));
                save.performClick();
                assertWaiting("a save that fails: ", store, editor);
                long asked = System.nanoTime();
                assertFalse("the service changed before its write landed", OutsideTranslate.service().enabled());
                assertTrue("a message drawing waited for the service's write",
                        System.nanoTime() - asked < TimeUnit.SECONDS.toNanos(2));

                key.setText("sk-typed-since");
                save.performClick();
                // The keyboard's Done is the same Save.
                key.onEditorAction(EditorInfo.IME_ACTION_DONE);
                store.letGo();
                settle();
            } finally {
                Utils.setContext(application);
            }
            assertTrue("a save that fails keeps the dialog", editor.isShowing());
            assertTrue("its actions are still out of reach", save.isEnabled());
            assertEquals("Couldn't save the translation service. Try again in a moment.", ShadowToast.getTextOfLatestToast());
            assertEquals("what was typed is kept", "sk-typed-since", key.getText().toString());
            assertFalse("the second Save wrote", file.contains("ai_key"));
            assertEquals(google, String.valueOf(row.getSummary()));

            key.setText("sk-test-123");
            try (FailingStore store = FailingStore.holding()) {
                Utils.setContext(store.over(application, TRANSLATE_FILE));
                save.performClick();
                assertWaiting("a save that lands: ", store, editor);
                assertFalse("the key was in the file before its commit was let through", file.contains("ai_key"));
                assertEquals(google, String.valueOf(row.getSummary()));
                store.letGo();
                settle();
            } finally {
                Utils.setContext(application);
            }
            assertFalse("a save that landed left the dialog up", editor.isShowing());
            assertEquals("Translation service saved.", ShadowToast.getTextOfLatestToast());
            assertEquals("Your AI service at openrouter.ai, model deepseek/deepseek-chat.", String.valueOf(row.getSummary()));
            assertEquals("sk-test-123", file.getString("ai_key", null));

            editor = dialogOf(row);
            try (FailingStore store = FailingStore.holding()) {
                Utils.setContext(store.over(application, TRANSLATE_FILE));
                editor.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
                assertWaiting("Use Google: ", store, editor);
                assertTrue("the key was gone before its commit was let through", file.contains("ai_key"));
                assertTrue("the service changed before its write landed", OutsideTranslate.service().enabled());
                store.letGo();
                settle();
            } finally {
                Utils.setContext(application);
            }
            assertFalse("Use Google left the dialog up", editor.isShowing());
            assertEquals("Back to Google's web translate.", ShadowToast.getTextOfLatestToast());
            assertEquals(google, String.valueOf(row.getSummary()));
            assertFalse("Use Google forgets the key", file.contains("ai_key"));

            AlertDialog left = dialogOf(row);
            ((EditText) left.findViewById(android.R.id.edit)).setText("sk-test-456");
            ShadowToast.reset();
            try (FailingStore store = FailingStore.holding()) {
                Utils.setContext(store.over(application, TRANSLATE_FILE));
                left.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                assertTrue("the write never reached the store", store.awaitHeld());
                controller.get().getFragmentManager().beginTransaction().remove(page).commitNow();
                assertFalse("the dialog outlived its page", left.isShowing());
                store.letGo();
                settle();
            } finally {
                Utils.setContext(application);
            }
            assertEquals("the write a page left behind is lost", "sk-test-456", file.getString("ai_key", null));
            assertEquals("a page that's gone had its row changed", google, String.valueOf(row.getSummary()));
            assertNull("a page that's gone was told how its save went", ShadowToast.getLatestToast());
        } finally {
            Utils.setContext(application);
            file.edit().clear().commit();
            OutsideTranslateForTests.reset();
        }
    }

    /**
     * A sticker size picked from the list is written on the worker too. The list stays up, out of
     * reach, with the pick checked until the answer is in, and a second pick meanwhile starts
     * nothing. A write that fails checks the saved size again. Picks made on two pages land in the
     * order they were tapped.
     */
    @Test
    public void aStickerSizePickWaitsForItsWriteAndPicksLandInTheOrderTapped() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.CHANGE_STICKER_SIZE);
        ShadowToast.reset();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference size = page.findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW);
            AlertDialog picker = dialogOf(size);

            try (FailingStore store = FailingStore.holding(FailingStore.Fault.COMMIT_THROWS)) {
                shadowOf(picker).clickOnItem(3);
                assertWaiting("a pick that fails: ", store, picker);
                assertEquals("the pick shows while it's written", 3, picker.getListView().getCheckedItemPosition());
                assertEquals("75% of Telegram's size", String.valueOf(size.getSummary()));
                assertEquals("stickers took the pick before its write landed", 75, (int) Settings.STICKER_SIZE.savedValue());
                shadowOf(picker).clickOnItem(0);
                store.letGo();
                settle();
            }
            assertTrue("a pick that fails keeps the list", picker.isShowing());
            assertTrue("the list is still out of reach", picker.getListView().isEnabled());
            assertEquals("the saved size is checked again", 1, picker.getListView().getCheckedItemPosition());
            assertEquals("Couldn't save the size. Try again in a moment.", ShadowToast.getTextOfLatestToast());
            assertEquals("the second pick was written", 75, (int) Settings.STICKER_SIZE.savedValue());
            assertEquals("75% of Telegram's size", String.valueOf(size.getSummary()));

            Preference otherSize = pageOf(controller).findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW);
            AlertDialog otherPicker = dialogOf(otherSize);
            assertNotSame(picker, otherPicker);
            try (FailingStore store = FailingStore.holding()) {
                shadowOf(picker).clickOnItem(3);
                assertWaiting("the first of two picks: ", store, picker);
                assertFalse("the size was in the store before its commit was let through",
                        Setting.preferences.preferences.contains(Settings.STICKER_SIZE.key));
                assertEquals("stickers took the pick before its write landed", 75, (int) Settings.STICKER_SIZE.savedValue());
                shadowOf(otherPicker).clickOnItem(0);
                ShadowLooper.idleMainLooper();
                assertTrue("the second pick didn't wait its turn", otherPicker.isShowing());
                store.letGo();
                settle();
            }
            assertFalse("a pick that landed left the list up", picker.isShowing());
            assertFalse("a pick that landed left the list up", otherPicker.isShowing());
            assertEquals("the picks landed out of order", 50, (int) Settings.STICKER_SIZE.savedValue());
            assertEquals("50% of Telegram's size", String.valueOf(otherSize.getSummary()));

            AlertDialog left = dialogOf(size);
            ShadowToast.reset();
            try (FailingStore store = FailingStore.holding()) {
                shadowOf(left).clickOnItem(2);
                assertTrue("the write never reached the store", store.awaitHeld());
                controller.get().getFragmentManager().beginTransaction().remove(page).commitNow();
                assertFalse("the list outlived its page", left.isShowing());
                store.letGo();
                settle();
            }
            assertEquals("the write a page left behind is lost", 125, (int) Settings.STICKER_SIZE.savedValue());
            assertEquals("a page that's gone had its row changed", "50% of Telegram's size", String.valueOf(size.getSummary()));
            assertNull("a page that's gone was told how its save went", ShadowToast.getLatestToast());
        } finally {
            Settings.STICKER_SIZE.resetToDefault();
        }
    }

    /**
     * The worker takes 32 saves behind the one it's on. One more isn't started, and the dialog says
     * so the way it does for a write that failed: it stays, in reach, with what was typed.
     */
    @Test
    public void aSaveTheWorkerHasNoRoomForLeavesItsDialogInReach() throws Exception {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_BY_KEYWORD);
        ShadowToast.reset();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger unfinished = new AtomicInteger();
        Runnable filler = () -> {
            started.countDown();
            try {
                release.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                unfinished.decrementAndGet();
            }
        };
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference groups = pageOf(controller).findPreference(FilterEditor.GROUPS);
            AlertDialog editor = dialogOf(groups);
            EditText field = editor.findViewById(android.R.id.edit);
            Button save = editor.getButton(AlertDialog.BUTTON_POSITIVE);
            field.setText("spam");

            // The worker has to be on the first one before the rest can fill everything behind it.
            unfinished.incrementAndGet();
            assertTrue(Utils.runInOrderOnBackgroundThread(filler));
            assertTrue("the worker never started", started.await(5, TimeUnit.SECONDS));
            while (true) {
                unfinished.incrementAndGet();
                if (!Utils.runInOrderOnBackgroundThread(filler)) break;
                assertTrue("the worker never ran out of room", unfinished.get() < 100);
            }
            unfinished.decrementAndGet();

            save.performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("a save that never started closed the dialog", editor.isShowing());
            assertTrue("a save that never started left its actions out of reach", save.isEnabled());
            assertEquals("Couldn't save the filters. Try again in a moment.", ShadowToast.getTextOfLatestToast());
            assertEquals("spam", field.getText().toString());
            assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.savedValue());

            release.countDown();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            while (unfinished.get() > 0 && System.nanoTime() < deadline) Thread.sleep(5);
            assertEquals("the worker never caught up", 0, unfinished.get());
            save.performClick();
            settle();
            assertFalse("with room again, Save didn't go through", editor.isShowing());
            assertEquals("spam", Settings.MESSAGE_FILTERS_GROUPS.savedValue());
        } finally {
            release.countDown();
            Settings.MESSAGE_FILTERS_GROUPS.resetToDefault();
        }
    }

    /**
     * Clear diagnostic data hands its work to the same worker and waits out of reach for it. A page
     * that goes meanwhile leaves a row nothing draws, and that row isn't changed; the page drawn
     * next offers the Undo.
     */
    @Test
    public void theClearRowOfAPageThatWentIsLeftAsItWas() throws Exception {
        // Whatever an earlier test cleared is dropped, so the row starts on Clear.
        LogBufferManager.clearLogBuffer();
        LogBufferManager.clearLogBuffer();
        LogBufferManager.appendToLogBuffer("something to clear");
        CountDownLatch release = new CountDownLatch(1);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            Preference clear = page.findPreference("action_clear_diagnostic_data");
            assertEquals("Clear diagnostic data", String.valueOf(clear.getTitle()));

            // The worker is kept on something else, so the row's work waits behind it.
            assertTrue(Utils.runInOrderOnBackgroundThread(() -> {
                try {
                    release.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }));
            assertTrue(clear.getOnPreferenceClickListener().onPreferenceClick(clear));
            assertFalse("a row with its work out takes a tap", clear.isEnabled());
            assertFalse("the work was done inside the tap", LogBufferManager.canUndoClear());

            controller.get().getFragmentManager().beginTransaction().remove(page).commitNow();
            release.countDown();
            settle();
            assertTrue("the Clear a page left behind is lost", LogBufferManager.canUndoClear());
            assertEquals("a row whose page went was redrawn", "Clear diagnostic data", String.valueOf(clear.getTitle()));
            assertEquals("Undo", String.valueOf(
                    pageOf(controller).findPreference("action_clear_diagnostic_data").getTitle()));
        } finally {
            release.countDown();
            settle();
            LogBufferManager.clearLogBuffer();
            LogBufferManager.clearLogBuffer();
        }
    }

    /**
     * A save is out and held at [store]: its write is on a worker, the main thread is free, and
     * [dialog] waits with its actions out of reach.
     */
    private static void assertWaiting(String when, FailingStore store, AlertDialog dialog) throws Exception {
        assertTrue(when + "the write never reached the store", store.awaitHeld());
        assertNotSame(when + "the write is on the main thread", Looper.getMainLooper().getThread(), store.heldOn());
        ShadowLooper.idleMainLooper();
        assertTrue(when + "the dialog didn't wait for the write", dialog.isShowing());
        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEUTRAL, AlertDialog.BUTTON_NEGATIVE}) {
            Button button = dialog.getButton(which);
            if (button != null) assertFalse(when + "button " + which + " is in reach", button.isEnabled());
        }
        if (dialog.getListView() != null) assertFalse(when + "the list is in reach", dialog.getListView().isEnabled());
    }

    /** Lets a save finish: its write on the worker, then its answer on the main thread. */
    private static void settle() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
    }

    /** Taps [row] and answers the dialog it opens. */
    private static AlertDialog dialogOf(Preference row) {
        assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
        ShadowLooper.idleMainLooper();
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    /** Taps the row for [key] the way a finger does, through the page's list. A row out of reach ignores it. */
    private static void tap(HushTelegramPreferenceFragment page, String key) {
        Preference row = page.findPreference(key);
        ListView list = page.getView().findViewById(android.R.id.list);
        int position = -1;
        for (int i = 0; i < list.getCount(); i++) if (list.getItemAtPosition(i) == row) position = i;
        assertTrue("no row in the list for " + key, position >= 0);
        list.performItemClick(null, position, list.getAdapter().getItemId(position));
    }

    /** [setting] is [expected] in the store, in the process and on each of [pages], with its row in reach. */
    private static void assertAgreed(String when, BooleanSetting setting, boolean expected,
                                     HushTelegramPreferenceFragment... pages) {
        Object stored = Setting.preferences.preferences.getAll().get(setting.key);
        assertEquals(when + setting.key + " in the store", expected, stored == null ? setting.defaultValue : stored);
        assertEquals(when + setting.key + " in the process", expected, setting.savedValue());
        for (HushTelegramPreferenceFragment page : pages) {
            SwitchPreference row = (SwitchPreference) page.findPreference(setting.key);
            assertEquals(when + setting.key + " on a page", expected, row.isChecked());
            assertTrue(when + setting.key + "'s row is out of reach", row.isEnabled());
        }
    }

    private static int indexOfKey(List<Preference> rows, String key) {
        for (int i = 0; i < rows.size(); i++) {
            if (key.equals(rows.get(i).getKey())) return i;
        }
        return -1;
    }

    private static String pageOf(PatchFamily family) {
        try {
            return ManagerCategories.pageOf(family);
        } catch (Exception unreadable) {
            throw new AssertionError(unreadable);
        }
    }

    private static HushTelegramPreferenceFragment pageOf(ActivityController<Activity> controller) {
        HushTelegramPreferenceFragment fragment = new HushTelegramPreferenceFragment();
        controller.get().getFragmentManager().beginTransaction()
                .add(android.R.id.content, fragment)
                .commitNow();
        return fragment;
    }

    private static List<Preference> rowsOf(ActivityController<Activity> controller) {
        List<Preference> rows = new ArrayList<>();
        collect(pageOf(controller).getPreferenceScreen(), rows);
        assertFalse("the screen has no rows", rows.isEmpty());
        return rows;
    }

    /** The titles of the page's sections, in the order they're drawn. */
    private static List<String> sections(HushTelegramPreferenceFragment page) {
        List<String> titles = new ArrayList<>();
        PreferenceGroup screen = page.getPreferenceScreen();
        for (int i = 0; i < screen.getPreferenceCount(); i++) {
            if (screen.getPreference(i) instanceof PreferenceCategory) {
                titles.add(String.valueOf(screen.getPreference(i).getTitle()));
            }
        }
        return titles;
    }

    private static void assertReadable(List<Preference> rows) {
        for (Preference row : rows) {
            CharSequence title = row.getTitle();
            assertTrue("a row has no title: " + row.getClass().getSimpleName() + " " + row.getKey(),
                    title != null && title.toString().trim().length() > 0);

            TypedArray styled = row.getContext().obtainStyledAttributes(
                    new int[]{android.R.attr.textColorPrimary});
            try {
                ColorStateList primary = styled.getColorStateList(0);
                assertTrue("no primary text color for " + title, primary != null);
                assertTrue("\"" + title + "\" is drawn dark on the black page",
                        Color.luminance(primary.getDefaultColor()) > 0.5f);
            } finally {
                styled.recycle();
            }
        }
    }

    private static void collect(PreferenceGroup group, List<Preference> rows) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (preference instanceof PreferenceGroup) {
                collect((PreferenceGroup) preference, rows);
            } else {
                rows.add(preference);
            }
        }
    }
}
