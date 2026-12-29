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
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.SwitchPreference;
import android.text.Spanned;
import android.text.style.StyleSpan;

import app.hushpinterest.extension.pinterest.ads.BlockedPeople;
import app.hushpinterest.extension.pinterest.ads.BlockedPeopleForTests;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.pinterest.ui.UiHooksForTests;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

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
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The settings screen as it draws inside Pinterest: a black page whose rows must be readable, and a
 * row for each patch this build carries and none for the rest.
 *
 * <p>On a phone on 2026-09-24 every row title was near-black on black, because the rows took the
 * host's light activity theme, and the two diagnostics rows had no text at all.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class HushPinterestPreferenceFragmentTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Wording that tells the reader a paused Pinterest is an unpatched one, which it isn't. */
    private static final Pattern UNPATCHED = Pattern.compile("(?i)unpatched|n't patched|not patched|as if it weren");

    /** The row each patch adds, by the title it shows. */
    private static final Map<PatchFamily, String> ROW_TITLES = new LinkedHashMap<>();

    @Before
    public void initializeRowTitlesAfterTheContextIsReady() {
        ROW_TITLES.clear();
        ROW_TITLES.put(PatchFamily.HIDE_ADS, "Hide ads");
        ROW_TITLES.put(PatchFamily.HIDE_AI_PINS, "Hide AI-labeled pins");
        ROW_TITLES.put(PatchFamily.HIDE_SHOPPING, "Hide shopping and product pins");
        ROW_TITLES.put(PatchFamily.FILTER_FEED, "Hide video pins");
        ROW_TITLES.put(PatchFamily.KEEP_HOME_FEED, "Keep Home feed");
        ROW_TITLES.put(PatchFamily.DISABLE_ANALYTICS, "Disable analytics");
        ROW_TITLES.put(PatchFamily.STRIP_LINK_TRACKING, "Strip link tracking");
        ROW_TITLES.put(PatchFamily.HIDE_ADVERTISING_ID, "Hide advertising ID");
        ROW_TITLES.put(PatchFamily.HIDE_RECENTS_PREVIEW, "Hide recent apps preview");
        ROW_TITLES.put(PatchFamily.LIKE_COMMENT_HISTORY, "Like and comment history");
        ROW_TITLES.put(PatchFamily.REMOVE_AD_TRACKING_PERMISSIONS, "Remove ad tracking permissions");
        ROW_TITLES.put(PatchFamily.SPOOF_SIGNATURE, "Spoof signature for Google sign-in");
        ROW_TITLES.put(PatchFamily.GMS_CORE_SUPPORT, "GmsCore support");
        ROW_TITLES.put(PatchFamily.CHANGE_PACKAGE_NAME, "Change package name");
        ROW_TITLES.put(PatchFamily.DOWNLOAD_PINS, "Download pins");
        ROW_TITLES.put(PatchFamily.DOWNLOAD_BOARD, "Download board");
        ROW_TITLES.put(PatchFamily.LONG_PRESS_DOWNLOAD, "Long-press download");
        ROW_TITLES.put(PatchFamily.EXTERNAL_BROWSER, "Open links in your browser");
        ROW_TITLES.put(PatchFamily.SYSTEM_SHARE, "System share sheet");
        ROW_TITLES.put(PatchFamily.HIDE_SCREENSHOT_SHARE, "No screenshot share menu");
        ROW_TITLES.put(PatchFamily.HIDE_ASSISTANT, "Hide Assistant");
        ROW_TITLES.put(PatchFamily.HIDE_SEARCH_HISTORY, "Hide search history");
        ROW_TITLES.put(PatchFamily.HIDE_NAVIGATION_BUTTONS, "Hide Create button");
        ROW_TITLES.put(PatchFamily.HIDE_HEADER_BUTTONS, "Hide header buttons");
        ROW_TITLES.put(PatchFamily.AMOLED_BLACK, "Black bottom bar");
        ROW_TITLES.put(PatchFamily.HIDE_CLOSEUP_BUTTONS, "Hide back arrow on pins");
        ROW_TITLES.put(PatchFamily.HIDE_PIN_MENU_ITEMS, "Hide collage menu items");
        ROW_TITLES.put(PatchFamily.HIDE_COMMENTS, "Hide comments");
        ROW_TITLES.put(PatchFamily.HIDE_TOPIC_SUGGESTIONS, "Hide topic suggestions");
        ROW_TITLES.put(PatchFamily.HIDE_INBOX_UPDATES, "Hide Inbox updates");
        ROW_TITLES.put(PatchFamily.QUIET_EMAIL_REMINDER, "Quiet email reminders");
        ROW_TITLES.put(PatchFamily.HIDE_SURVEY_PROMPTS, "Hide survey prompts");
        ROW_TITLES.put(PatchFamily.HIDE_POPUP_BANNERS, "Hide pop-up banners");
        ROW_TITLES.put(PatchFamily.HIDE_RELATED_PINS, "Hide related pins");
        ROW_TITLES.put(PatchFamily.HIDE_CREATOR_NAME, "Hide creator name on pins");
        ROW_TITLES.put(PatchFamily.HIDE_PIN_AUTHOR, "Hide pin author");
        ROW_TITLES.put(PatchFamily.HIDE_PIN_DESCRIPTION, "Hide pin title and description");
        ROW_TITLES.put(PatchFamily.SHOW_IMAGE_SIZE, "Show image size");
        ROW_TITLES.put(PatchFamily.SWIPE_TO_CLOSE_PINS, "Swipe down to close pins");
        ROW_TITLES.put(PatchFamily.FULL_SIZE_PROFILE_PHOTOS, "Full-size profile photos");
        ROW_TITLES.put(PatchFamily.BEST_VIDEO_QUALITY, "Best video quality");
        ROW_TITLES.put(PatchFamily.HIDE_HIGHLIGHT_RING, "Hide blue highlight ring");
        ROW_TITLES.put(PatchFamily.HIDE_VISUAL_SEARCH_THUMBNAILS, "Hide visual search thumbnails");
        ROW_TITLES.put(PatchFamily.FOLD_RELATED_PINS, "Fold related pins");
        ROW_TITLES.put(PatchFamily.LET_SCREEN_SLEEP, "Let the screen sleep");
        ROW_TITLES.put(PatchFamily.CUSTOM_SAVE_SOUND, "Custom save sound");
        ROW_TITLES.put(PatchFamily.CUSTOM_SPLASH_LOGO, "Custom splash logo");
        ROW_TITLES.put(PatchFamily.CUSTOM_FONT, "Custom font");
        ROW_TITLES.put(PatchFamily.BOARD_TABS, "Hide See board on board tabs");
        ROW_TITLES.put(PatchFamily.HIDE_SAVE_TOASTS, "Hide save toasts");
        ROW_TITLES.put(PatchFamily.ORIGINAL_IMAGES, "Original-quality images");
        ROW_TITLES.put(PatchFamily.SHOW_POSTED_DATE, "Show posted date");
        ROW_TITLES.put(PatchFamily.HIDE_SUGGESTED_BOARDS, "Hide suggested boards");
        ROW_TITLES.put(PatchFamily.EXPAND_BOARD_LIST, "Expand board list");
        ROW_TITLES.put(PatchFamily.BOARD_ORDER_WHEN_SAVING, "Board order when saving");
        ROW_TITLES.put(PatchFamily.PIN_VIDEO_PLAYBACK, "Don't autoplay pin videos");
        ROW_TITLES.put(PatchFamily.PINCH_TO_ZOOM_ONLY, "Pinch to zoom only");
        ROW_TITLES.put(PatchFamily.DISABLE_UPDATE_NAG, "Disable update nag");
        ROW_TITLES.put(PatchFamily.FIX_PUSH_NOTIFICATIONS, "Fix push notifications");
    }

    /** The sections every build has, in the order they're drawn. */
    private static final List<String> EVERY_BUILD = Arrays.asList(
            "Links", "Pinterest's own settings", "Updates", "Pause, backup and diagnostics", "About");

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
    public void withEveryPatchInEveryRowIsReadableAndNoneCallsAPausedPinterestUnpatched() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        // A simulated additional patch-time edit exercises the same row as Firebase's real flag.
        PatchFamily.staysWhilePausedForTests = Collections.singletonMap(PatchFamily.HIDE_ADS,
                "the sponsored message cache cleared when you patched");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = rowsOf(controller);
            assertReadable(rows);

            Set<String> switchKeys = new HashSet<>();
            for (PatchFamily family : PatchFamily.values()) {
                if (!offeredHere(family)) continue;
                for (BooleanSetting setting : family.switches) switchKeys.add(setting.key);
            }
            // The settings entry's own switches are Pause's to turn off too.
            for (BooleanSetting setting : PatchFamily.ENTRY_SWITCHES) switchKeys.add(setting.key);
            Set<String> shown = new HashSet<>();
            Preference stays = null;
            for (Preference row : rows) {
                String text = row.getTitle() + " " + row.getSummary();
                assertFalse("\"" + text + "\" says a paused Pinterest is unpatched", UNPATCHED.matcher(text).find());
                if (row instanceof SwitchPreference && switchKeys.contains(row.getKey())) shown.add(row.getKey());
                if (HushPinterestPreferenceFragment.STAYS_WHILE_PAUSED.contentEquals(row.getTitle())) stays = row;
            }
            assertEquals("a switch Pause turns off is missing from the screen", switchKeys, shown);
            assertNotNull("nothing on the screen says what Pause can't reach", stays);
            assertEquals(PatchFamily.staysWhilePausedSummary(EnumSet.allOf(PatchFamily.class)),
                    String.valueOf(stays.getSummary()));

            // Pause covers runtime features and explicitly keeps debugging available.
            int pause = indexOfKey(rows, BaseSettings.PAUSED.key);
            assertTrue("the Pause row is missing", pause >= 0);
            for (String key : switchKeys) {
                // Keep a backup file sits with Export and Import, which come after Pause.
                if (key.equals(Settings.KEEP_BACKUP.key)) continue;
                assertTrue(key + " is drawn below the Pause row", indexOfKey(rows, key) < pause);
            }
            assertTrue("Debug logging is drawn above the Pause row", indexOfKey(rows, BaseSettings.DEBUG.key) > pause);
            assertTrue(String.valueOf(rows.get(pause).getSummary()),
                    String.valueOf(rows.get(pause).getSummary()).contains("every HushPinterest switch except Debug logging the next time Pinterest starts. What you chose when you patched stays"));
        }
    }

    /** Hide recent apps preview's switch is offered only where Android has its call, 13 and newer. */
    private static boolean offeredHere(PatchFamily family) {
        return family != PatchFamily.HIDE_RECENTS_PREVIEW
                || app.hushpinterest.extension.pinterest.privacy.RecentsPreview.supported();
    }

    /** From Android 13 Hide recent apps preview sits under Hide advertising ID and starts off. Before, it isn't there. */
    @Test
    @Config(sdk = {30, 33})
    public void hideRecentAppsPreviewIsOfferedFromAndroid13() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            Preference row = page.findPreference(Settings.HIDE_RECENTS_PREVIEW.key);
            if (android.os.Build.VERSION.SDK_INT < 33) {
                assertNull("offered on Android " + android.os.Build.VERSION.SDK_INT, row);
                return;
            }
            assertNotNull(row);
            assertEquals("Hide recent apps preview", String.valueOf(row.getTitle()));
            assertFalse("starts off", ((SwitchPreference) row).isChecked());
            assertTrue(String.valueOf(row.getSummary()), String.valueOf(row.getSummary()).contains("Screenshots still work."));
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_ADVERTISING_ID.key) + 1, indexOfKey(rows, Settings.HIDE_RECENTS_PREVIEW.key));
        }
    }

    /**
     * Each patch's row is on the screen only when the patch is in the build: alone, with every
     * other patch, and not at all. A section with nothing of its build to show isn't drawn, and the
     * sections every build needs always are.
     */
    @Test
    public void theFeatureRowsAreThePatchesInThisBuild() {
        List<Set<PatchFamily>> builds = new ArrayList<>();
        builds.add(EnumSet.noneOf(PatchFamily.class));
        for (PatchFamily family : PatchFamily.values()) builds.add(EnumSet.of(family));
        builds.add(EnumSet.allOf(PatchFamily.class));
        assertEquals("every patch needs its row here", EnumSet.allOf(PatchFamily.class), ROW_TITLES.keySet());

        List<String> wrong = new ArrayList<>();
        for (Set<PatchFamily> build : builds) {
            PatchFamily.inBuildForTests = build;
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushPinterestPreferenceFragment page = pageOf(controller);
                List<Preference> rows = new ArrayList<>();
                collect(page.getPreferenceScreen(), rows);
                Set<String> titles = new HashSet<>();
                for (Preference row : rows) titles.add(String.valueOf(row.getTitle()));
                for (Map.Entry<PatchFamily, String> row : ROW_TITLES.entrySet()) {
                    boolean offered = build.contains(row.getKey()) && offeredHere(row.getKey());
                    if (offered != titles.contains(row.getValue())) {
                        wrong.add(build + ": " + row.getValue() + (offered ? " is missing" : " is shown"));
                    }
                }
                for (PatchFamily family : PatchFamily.values()) {
                    for (BooleanSetting setting : family.switches) {
                        boolean drawn = page.findPreference(setting.key) != null;
                        if (drawn != (build.contains(family) && offeredHere(family))) wrong.add(build + ": " + setting.key + (drawn ? " is drawn" : " isn't drawn"));
                    }
                }

                List<String> sections = sections(page);
                List<String> expected = new ArrayList<>();
                if (!Collections.disjoint(build, PatchFamily.FEED_PAGE)) expected.add("Feed");
                if (!Collections.disjoint(build, PatchFamily.PRIVACY_PAGE)) expected.add("Privacy");
                if (!Collections.disjoint(build, PatchFamily.ACTIONS_PAGE)) expected.add("Pin actions");
                if (!Collections.disjoint(build, PatchFamily.INTERFACE_PAGE)) expected.add("Interface");
                expected.addAll(EVERY_BUILD);
                // The page holds only the two notification patches' switches and Android's settings row, so it comes with
                // either patch, right after Links.
                if (build.contains(PatchFamily.FIX_PUSH_NOTIFICATIONS) || build.contains(PatchFamily.HIDE_INBOX_UPDATES)) {
                    expected.add(expected.indexOf("Links") + 1, "Notifications");
                }
                if (!expected.equals(sections)) wrong.add(build + ": sections " + sections);
            }
        }
        assertEquals(Collections.emptyList(), wrong);
    }

    /** Each patch's row says what it does, in Pinterest's own words. */
    @Test
    public void eachPatchsRowSaysWhatItDoes() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertEquals("Hide ads", String.valueOf(page.findPreference(Settings.HIDE_ADS.key).getTitle()));
            assertEquals("Removes promoted pins from your home feed, search, related pins and boards, and hides "
                + "panels that only hold ads.",
                    String.valueOf(page.findPreference(Settings.HIDE_ADS.key).getSummary()));
            assertEquals("Hide AI-labeled pins", String.valueOf(page.findPreference(Settings.HIDE_AI_PINS.key).getTitle()));
            assertEquals("Removes pins that Pinterest labels as made or changed with AI from your home feed, search, "
                + "related pins and other people's boards. AI images without the label still show.",
                    String.valueOf(page.findPreference(Settings.HIDE_AI_PINS.key).getSummary()));
            // Hide ads was always in Manager's default selection and ships on. Hide AI-labeled pins
            // joined it later, so it starts off and a default build shows Pinterest's own feed.
            assertTrue(((SwitchPreference) page.findPreference(Settings.HIDE_ADS.key)).isChecked());
            assertFalse(((SwitchPreference) page.findPreference(Settings.HIDE_AI_PINS.key)).isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            for (Preference row : rows) {
                String text = row.getTitle() + " " + row.getSummary();
                assertFalse("\"" + text + "\" names Facebook, Meta, Instagram, Threads or Telegram",
                        text.contains("Facebook") || text.contains("Meta") || text.contains("Instagram") || text.contains("Threads")
                                || text.contains("Telegram"));
            }
        }
    }

    /**
     * #66: a logo picked when patching is part of the launch screen, so it can show with the switch
     * off. The row says so in such a build, and how to get Pinterest's logo back.
     */
    @Test
    public void theSplashLogoRowSaysWhenThePickedLogoIsPartOfTheBuild() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.CUSTOM_SPLASH_LOGO);
        try {
            for (boolean picked : new boolean[]{false, true}) {
                UiHooksForTests.logoPickedWhenPatching(picked);
                try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                    String says = String.valueOf(pageOf(controller).findPreference(Settings.CUSTOM_SPLASH_LOGO.key).getSummary());
                    assertEquals(says, picked, says.contains("it can show with this off too"));
                    assertEquals(says, picked, says.contains("patch again without picking one"));
                    assertEquals(says, !picked, says.contains("instead of Pinterest's"));
                }
            }
        } finally {
            UiHooksForTests.logoPickedWhenPatching(false);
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
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushPinterestPreferenceFragment page = pageOf(controller);
                Map<PatchFamily.Capability, BooleanSetting> own = blackSurfaceRows();
                if (missing == PatchFamily.Capability.PIN_UNDER_STATUS_BAR) {
                    // No switch of its own: the status bar's row stays, and says only what the bar does.
                    String kept = String.valueOf(page.findPreference(Settings.TRANSPARENT_STATUS_BAR.key).getSummary());
                    assertTrue(kept, kept.startsWith("Lets the page show through "));
                    assertFalse(kept, kept.contains("scrolls up under it"));
                    assertFalse(kept, kept.contains("This build"));
                    continue;
                }
                if (missing == PatchFamily.Capability.HOLIDAY_LAUNCH) {
                    // Its own row goes, and the logo's row, whole without it, keeps what it says.
                    assertNull(page.findPreference(Settings.HIDE_HOLIDAY_ANIMATION.key));
                    String kept = String.valueOf(page.findPreference(Settings.CUSTOM_SPLASH_LOGO.key).getSummary());
                    assertTrue(kept, kept.startsWith("Shows the logo picked when patching "));
                    assertFalse(kept, kept.contains("This build"));
                    continue;
                }
                if (missing == PatchFamily.Capability.PAGES_UNDER_STATUS_BAR) {
                    // The same row, which still promises the pins.
                    String kept = String.valueOf(page.findPreference(Settings.TRANSPARENT_STATUS_BAR.key).getSummary());
                    assertTrue(kept, kept.contains("An open pin scrolls up under it."));
                    assertFalse(kept, kept.contains("Home and Search"));
                    assertFalse(kept, kept.contains("This build"));
                    continue;
                }
                if (own.containsKey(missing)) {
                    // A surface with a switch to itself promises nothing for the others, so no row
                    // is rewritten: its own row goes unless another hook still backs it, and each
                    // one that's left keeps what it says.
                    BooleanSetting setting = own.get(missing);
                    boolean backed = own.entrySet().stream().anyMatch(other -> other.getKey() != missing && other.getValue() == setting);
                    if (backed) assertNotNull(missing.label + " took a switch another hook still backs", page.findPreference(setting.key));
                    else assertNull(missing.label + " kept a switch with no hook behind it", page.findPreference(setting.key));
                    for (Map.Entry<PatchFamily.Capability, BooleanSetting> other : own.entrySet()) {
                        if (other.getKey() == missing || other.getValue() == setting) continue;
                        Preference row = page.findPreference(other.getValue().key);
                        assertTrue(other.getKey().label + " was disabled", row.isEnabled());
                        String kept = String.valueOf(row.getSummary());
                        assertTrue(kept, kept.startsWith(other.getValue() == Settings.TRANSPARENT_GESTURE_BAR
                                || other.getValue() == Settings.TRANSPARENT_STATUS_BAR
                                ? "Lets the page show through " : "In dark mode, paints "));
                        assertFalse(kept, kept.contains("This build"));
                    }
                    continue;
                }
                // GmsCore support has no switch, so there's no row to say what it's missing.
                if (missing.family.switches.isEmpty()) continue;
                String summary = String.valueOf(page.findPreference(missing.family.switches.get(0).key).getSummary());
                if (missing.family.expectedCapabilities().size() == 1) {
                    assertEquals("This build doesn't include the parts that handle " + missing.label + ".", summary);
                } else {
                    assertTrue(summary, summary.startsWith("This build handles "));
                    assertTrue(summary, summary.endsWith("It's missing the parts for " + missing.label + "."));
                    for (PatchFamily.Capability covered : missing.family.expectedCapabilities()) {
                        if (covered != missing) assertTrue(summary, summary.contains(covered.label));
                    }
                }
                assertTrue("a build family's configuration switch was disabled", page.findPreference(missing.family.switches.get(0).key).isEnabled());
            }
        }

        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertEquals("This build doesn't include the parts that handle "
                            + L10n.join(Arrays.asList("promoted pins in lists", "ad-only views", "Google ad SDK start", "Meta ad SDK",
                                    "full-screen ads when opening a pin")) + ".",
                    String.valueOf(page.findPreference(Settings.HIDE_ADS.key).getSummary()));
            assertEquals("This build doesn't include the parts that handle "
                            + L10n.join(Arrays.asList("AI-labeled pins in lists", "AI label", "AI label with the pin", "blurred AI pins")) + ".",
                    String.valueOf(page.findPreference(Settings.HIDE_AI_PINS.key).getSummary()));
        }
    }

    /** Plain pin links has its own hook, so its row shows only when that hook went in, right under Strip link tracking. */
    @Test
    public void plainPinLinksShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.PLAIN_PIN_LINKS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.PLAIN_PIN_LINKS.key));
            assertNotNull(page.findPreference(Settings.STRIP_LINK_TRACKING.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.PLAIN_PIN_LINKS.key);
            assertNotNull(row);
            assertEquals("Plain pin links", String.valueOf(row.getTitle()));
            assertFalse("Plain pin links starts off", row.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.STRIP_LINK_TRACKING.key) + 1, indexOfKey(rows, Settings.PLAIN_PIN_LINKS.key));
        }
    }

    /**
     * Hide pins that say they're AI rides Hide AI-labeled pins' list hook, so its row shows only when
     * that hook went in, right under Hide AI-labeled pins. It starts off.
     */
    @Test
    public void aiWordsShowsOnlyWhereTheListHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.FEED_AI_PINS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_AI_SELF_DESCRIBED.key));
            assertNotNull(page.findPreference(Settings.HIDE_AI_PINS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_AI_SELF_DESCRIBED.key);
            assertNotNull(row);
            assertEquals("Hide pins that say they're AI", String.valueOf(row.getTitle()));
            assertTrue(String.valueOf(row.getSummary()), String.valueOf(row.getSummary()).contains("some still show"));
            assertFalse("Hide pins that say they're AI starts off", row.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_AI_PINS.key) + 1, indexOfKey(rows, Settings.HIDE_AI_SELF_DESCRIBED.key));
        }
    }

    /**
     * Blur AI pins has its own hooks, on the pin grid cell, so its row shows only when they went in,
     * right under the two AI switches it acts for. It starts off, which keeps removing.
     */
    @Test
    public void blurAiPinsShowsOnlyWhereTheCellHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.BLUR_AI_PINS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.BLUR_AI_PINS.key));
            assertNotNull(page.findPreference(Settings.HIDE_AI_SELF_DESCRIBED.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.BLUR_AI_PINS.key);
            assertNotNull(row);
            assertEquals("Blur AI pins instead", String.valueOf(row.getTitle()));
            assertTrue(String.valueOf(row.getSummary()), String.valueOf(row.getSummary()).contains("Tap one to see it"));
            assertFalse("Blur AI pins starts off", row.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_AI_SELF_DESCRIBED.key) + 1, indexOfKey(rows, Settings.BLUR_AI_PINS.key));
        }
    }

    /**
     * Blur muted pins and Blur blocked people's pins ride on Filter feed's own cell hooks, so their rows
     * show only when those went in, each right under the filter it acts for. Both start off.
     */
    @Test
    public void blurMutedAndBlockedPinsShowOnlyWhereFilterFeedsCellHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.BLUR_FILTERED_PINS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.BLUR_MUTED_PINS.key));
            assertNull(page.findPreference(Settings.BLUR_BLOCKED_PINS.key));
            assertNotNull(page.findPreference(Settings.HIDE_BLOCKED_PEOPLE.key));
            assertNotNull(page.findPreference(Settings.BLUR_AI_PINS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference muted = (SwitchPreference) page.findPreference(Settings.BLUR_MUTED_PINS.key);
            SwitchPreference blocked = (SwitchPreference) page.findPreference(Settings.BLUR_BLOCKED_PINS.key);
            assertNotNull(muted);
            assertNotNull(blocked);
            assertEquals("Blur muted pins instead", String.valueOf(muted.getTitle()));
            assertEquals("Blur blocked people's pins instead", String.valueOf(blocked.getTitle()));
            assertTrue(String.valueOf(muted.getSummary()), String.valueOf(muted.getSummary()).contains("Tap one to see it"));
            assertTrue(String.valueOf(blocked.getSummary()), String.valueOf(blocked.getSummary()).contains("Tap one to see it"));
            assertFalse("Blur muted pins starts off", muted.isChecked());
            assertFalse("Blur blocked people's pins starts off", blocked.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, "action_muted_words") + 1, indexOfKey(rows, Settings.BLUR_MUTED_PINS.key));
            assertEquals(indexOfKey(rows, Settings.HIDE_BLOCKED_PEOPLE.key) + 1, indexOfKey(rows, Settings.BLUR_BLOCKED_PINS.key));
        }
    }

    /**
     * Hide Creator Hub and board suggestions (#62) has its own hooks, so its row shows only when they
     * went in, right under Hide header buttons. Both start off.
     */
    @Test
    public void creatorHubShowsOnlyWhereItsHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.CREATOR_HUB);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_CREATOR_HUB.key));
            assertNotNull(page.findPreference(Settings.HIDE_HEADER_BUTTONS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_CREATOR_HUB.key);
            assertNotNull(row);
            assertEquals("Hide Creator Hub and board suggestions", String.valueOf(row.getTitle()));
            assertFalse("Hide Creator Hub and board suggestions starts off", row.isChecked());
            SwitchPreference header = (SwitchPreference) page.findPreference(Settings.HIDE_HEADER_BUTTONS.key);
            assertFalse("Hide header buttons starts off", header.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_HEADER_BUTTONS.key) + 1, indexOfKey(rows, Settings.HIDE_CREATOR_HUB.key));
        }
    }

    /**
     * Hide Paid link pins (#6) rides Hide shopping's list hook, so its row shows only when that hook
     * went in, right under Hide shopping. Both start off.
     */
    @Test
    public void paidLinksShowsOnlyWhereTheShoppingListHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.FEED_SHOPPING);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_PAID_LINKS.key));
            assertNotNull(page.findPreference(Settings.HIDE_SHOPPING.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_PAID_LINKS.key);
            assertNotNull(row);
            assertEquals("Hide Paid link pins", String.valueOf(row.getTitle()));
            assertFalse("Hide Paid link pins starts off", row.isChecked());
            assertFalse("Hide shopping starts off", ((SwitchPreference) page.findPreference(Settings.HIDE_SHOPPING.key)).isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_SHOPPING.key) + 1, indexOfKey(rows, Settings.HIDE_PAID_LINKS.key));
        }
    }

    /**
     * Hide suggested replies has its own hook, so its row shows only when that hook went in, right
     * under Hide comments. Both start off.
     */
    @Test
    public void suggestedRepliesShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.SUGGESTED_REPLIES);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_SUGGESTED_REPLIES.key));
            assertNotNull(page.findPreference(Settings.HIDE_COMMENTS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_SUGGESTED_REPLIES.key);
            assertNotNull(row);
            assertEquals("Hide suggested replies", String.valueOf(row.getTitle()));
            assertFalse("Hide suggested replies starts off", row.isChecked());
            SwitchPreference comments = (SwitchPreference) page.findPreference(Settings.HIDE_COMMENTS.key);
            assertFalse("Hide comments starts off", comments.isChecked());
            assertFalse("Hide comments keeps its own summary in a complete build",
                    String.valueOf(comments.getSummary()).contains("This build"));
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_COMMENTS.key) + 1, indexOfKey(rows, Settings.HIDE_SUGGESTED_REPLIES.key));
        }
    }

    /**
     * Hide comment previews has its own hook, so its row shows only when that hook went in, under
     * Hide suggested replies. With Hide comments on it can't bring the previews back, so its summary
     * says why, follows Hide comments as it flips, and the switch keeps its own saved choice.
     */
    @Test
    public void commentPreviewsShowsOnlyWhereItsHookWentInAndSaysWhenHideCommentsCoversIt() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.COMMENT_PREVIEWS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_COMMENT_PREVIEWS.key));
            assertNotNull(page.findPreference(Settings.HIDE_COMMENTS.key));
            assertNotNull(page.findPreference(Settings.HIDE_SUGGESTED_REPLIES.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        String alone = InterfacePage.commentPreviewsSummary(false);
        String covered = InterfacePage.commentPreviewsSummary(true);
        assertNotEquals(alone, covered);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_COMMENT_PREVIEWS.key);
            assertNotNull(row);
            assertEquals("Hide comment previews", String.valueOf(row.getTitle()));
            assertFalse("Hide comment previews starts off", row.isChecked());
            assertEquals(alone, String.valueOf(row.getSummary()));
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_SUGGESTED_REPLIES.key) + 1, indexOfKey(rows, Settings.HIDE_COMMENT_PREVIEWS.key));

            Settings.HIDE_COMMENT_PREVIEWS.save(true);
            SwitchPreference comments = (SwitchPreference) page.findPreference(Settings.HIDE_COMMENTS.key);
            comments.setChecked(true);
            ShadowLooper.idleMainLooper();
            assertTrue("turning Hide comments on goes through", Settings.HIDE_COMMENTS.savedValue());
            assertEquals(covered, String.valueOf(row.getSummary()));
            assertTrue("the preview switch keeps its own choice", Settings.HIDE_COMMENT_PREVIEWS.savedValue());
            comments.setChecked(false);
            ShadowLooper.idleMainLooper();
            assertFalse("turning Hide comments off goes through", Settings.HIDE_COMMENTS.savedValue());
            assertEquals(alone, String.valueOf(row.getSummary()));
            assertTrue("the preview switch keeps its own choice", Settings.HIDE_COMMENT_PREVIEWS.savedValue());

            // An import or its Undo writes the settings and then redraws the switches, without
            // the Hide comments row's own change going through.
            Settings.HIDE_COMMENTS.save(true);
            page.refreshSwitches();
            assertTrue("the import's value shows on the row", comments.isChecked());
            assertEquals("an import that turns Hide comments on updates the summary", covered, String.valueOf(row.getSummary()));
            Settings.HIDE_COMMENTS.save(false);
            page.refreshSwitches();
            assertEquals("an Undo that turns Hide comments off updates the summary", alone, String.valueOf(row.getSummary()));
        } finally {
            Settings.HIDE_COMMENT_PREVIEWS.resetToDefault();
            Settings.HIDE_COMMENTS.resetToDefault();
        }
        Settings.HIDE_COMMENTS.save(true);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference row = (SwitchPreference) pageOf(controller).findPreference(Settings.HIDE_COMMENT_PREVIEWS.key);
            assertEquals("a page opened with Hide comments on says so from the start", covered, String.valueOf(row.getSummary()));
        } finally {
            Settings.HIDE_COMMENTS.resetToDefault();
        }
    }

    /**
     * Hide Search image label has its own hook, so its row shows only when that hook went in, right
     * under Hide lens button. It starts off.
     */
    @Test
    public void searchImageLabelShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.CLOSEUP_SEARCH_LABEL);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_CLOSEUP_SEARCH_LABEL.key));
            assertNotNull(page.findPreference(Settings.HIDE_CLOSEUP_LENS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_CLOSEUP_SEARCH_LABEL.key);
            assertNotNull(row);
            assertEquals("Hide Search image label on pins", String.valueOf(row.getTitle()));
            assertFalse("Hide Search image label starts off", row.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.HIDE_CLOSEUP_LENS.key) + 1, indexOfKey(rows, Settings.HIDE_CLOSEUP_SEARCH_LABEL.key));
        }
    }

    /**
     * The two grid switches (#57), the AI label choice (#48) and Image size shows (#55) each have a
     * hook of their own, so a build missing one keeps the others' rows. The grid switches start off
     * and sit under Hide pin title and description, and each choice sits under the row it belongs to.
     */
    @Test
    public void eachNewRowShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Map<PatchFamily.Capability, String> keyOf = new LinkedHashMap<>();
        keyOf.put(PatchFamily.Capability.GRID_TITLES, Settings.HIDE_GRID_TITLES.key);
        keyOf.put(PatchFamily.Capability.GRID_MENU_BUTTON, Settings.HIDE_GRID_MENU_BUTTON.key);
        keyOf.put(PatchFamily.Capability.AI_LABEL, "action_ai_label");
        keyOf.put(PatchFamily.Capability.AI_LABEL_FIRST, Settings.AI_LABEL_FIRST.key);
        keyOf.put(PatchFamily.Capability.IMAGE_SIZE, "action_image_size_shows");
        for (Map.Entry<PatchFamily.Capability, String> missing : keyOf.entrySet()) {
            Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
            withoutIt.remove(missing.getKey());
            PatchFamily.capabilitiesForTests = withoutIt;
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushPinterestPreferenceFragment page = pageOf(controller);
                for (Map.Entry<PatchFamily.Capability, String> each : keyOf.entrySet()) {
                    if (each == missing) assertNull(each.getValue(), page.findPreference(each.getValue()));
                    else assertNotNull(each.getValue(), page.findPreference(each.getValue()));
                }
            }
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int description = indexOfKey(rows, Settings.HIDE_PIN_DESCRIPTION.key);
            assertEquals(description + 1, indexOfKey(rows, Settings.HIDE_GRID_TITLES.key));
            assertEquals(description + 2, indexOfKey(rows, Settings.HIDE_GRID_MENU_BUTTON.key));
            assertEquals(indexOfKey(rows, Settings.SHOW_IMAGE_SIZE.key) + 1, indexOfKey(rows, "action_image_size_shows"));
            assertEquals(indexOfKey(rows, "action_pinterest_ai_setting") + 1, indexOfKey(rows, "action_ai_label"));
            assertEquals(indexOfKey(rows, "action_ai_label") + 1, indexOfKey(rows, Settings.AI_LABEL_FIRST.key));
            SwitchPreference first = (SwitchPreference) page.findPreference(Settings.AI_LABEL_FIRST.key);
            assertEquals("Show the AI label right away", String.valueOf(first.getTitle()));
            assertTrue(String.valueOf(first.getSummary()), String.valueOf(first.getSummary()).contains("Restart Pinterest"));
            assertFalse("Show the AI label right away starts off", first.isChecked());
            SwitchPreference titles = (SwitchPreference) page.findPreference(Settings.HIDE_GRID_TITLES.key);
            assertEquals("Hide titles under grid pins", String.valueOf(titles.getTitle()));
            assertFalse("Hide titles under grid pins starts off", titles.isChecked());
            SwitchPreference menu = (SwitchPreference) page.findPreference(Settings.HIDE_GRID_MENU_BUTTON.key);
            assertEquals("Hide the menu button under grid pins", String.valueOf(menu.getTitle()));
            assertTrue(String.valueOf(menu.getSummary()), String.valueOf(menu.getSummary()).contains("Long-press"));
            assertFalse("Hide the menu button under grid pins starts off", menu.isChecked());
        }
    }

    /**
     * The row under the picture, Remix, Made with Shuffles, Remixed from and Visit site each have a hand-over of
     * their own, so a build missing one keeps the others' rows. Each row starts off, and they follow
     * the label row in the order the pin shows them.
     */
    @Test
    public void eachPinButtonRowShowsOnlyWhereItsHandOverWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Map<PatchFamily.Capability, List<BooleanSetting>> rowsOf = new LinkedHashMap<>();
        rowsOf.put(PatchFamily.Capability.CLOSEUP_ACTION_BAR, Arrays.asList(Settings.HIDE_CLOSEUP_LIKE,
                Settings.HIDE_CLOSEUP_COMMENTS, Settings.HIDE_CLOSEUP_SHARE, Settings.HIDE_CLOSEUP_MORE));
        rowsOf.put(PatchFamily.Capability.CLOSEUP_REMIX, Collections.singletonList(Settings.HIDE_CLOSEUP_REMIX));
        rowsOf.put(PatchFamily.Capability.CLOSEUP_SHUFFLES, Collections.singletonList(Settings.HIDE_CLOSEUP_SHUFFLES));
        rowsOf.put(PatchFamily.Capability.CLOSEUP_REMIXED_FROM, Collections.singletonList(Settings.HIDE_CLOSEUP_REMIXED_FROM));
        rowsOf.put(PatchFamily.Capability.CLOSEUP_VISIT_SITE, Collections.singletonList(Settings.HIDE_CLOSEUP_VISIT_SITE));
        rowsOf.put(PatchFamily.Capability.CLOSEUP_SAVE_BUTTON, Arrays.asList(Settings.SMALLER_SAVE_BUTTON,
                Settings.SAVE_COLOR_ON_RED_BUTTONS));
        for (Map.Entry<PatchFamily.Capability, List<BooleanSetting>> missing : rowsOf.entrySet()) {
            Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
            withoutIt.remove(missing.getKey());
            PatchFamily.capabilitiesForTests = withoutIt;
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushPinterestPreferenceFragment page = pageOf(controller);
                for (Map.Entry<PatchFamily.Capability, List<BooleanSetting>> group : rowsOf.entrySet()) {
                    for (BooleanSetting setting : group.getValue()) {
                        if (group == missing) assertNull(setting.key, page.findPreference(setting.key));
                        else assertNotNull(setting.key, page.findPreference(setting.key));
                    }
                }
                assertNotNull(page.findPreference(Settings.HIDE_CLOSEUP_LENS.key));
                boolean colorRow = missing.getKey() != PatchFamily.Capability.CLOSEUP_SAVE_BUTTON;
                assertEquals(colorRow, page.findPreference("action_save_button_color") != null);
            }
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int at = indexOfKey(rows, Settings.HIDE_CLOSEUP_SEARCH_LABEL.key);
            String[] titles = {"Hide like button on pins", "Hide comment button on pins", "Hide share button on pins",
                    "Hide more button on pins", "Hide Remix button on pins", "Hide Made with Shuffles",
                    "Hide Remixed from", "Hide Visit site button on pins", "Smaller Save button on pins"};
            BooleanSetting[] settings = {Settings.HIDE_CLOSEUP_LIKE, Settings.HIDE_CLOSEUP_COMMENTS, Settings.HIDE_CLOSEUP_SHARE,
                    Settings.HIDE_CLOSEUP_MORE, Settings.HIDE_CLOSEUP_REMIX, Settings.HIDE_CLOSEUP_SHUFFLES,
                    Settings.HIDE_CLOSEUP_REMIXED_FROM, Settings.HIDE_CLOSEUP_VISIT_SITE, Settings.SMALLER_SAVE_BUTTON};
            for (int i = 0; i < settings.length; i++) {
                SwitchPreference row = (SwitchPreference) page.findPreference(settings[i].key);
                assertNotNull(settings[i].key, row);
                assertEquals(titles[i], String.valueOf(row.getTitle()));
                assertFalse(titles[i] + " starts off", row.isChecked());
                assertEquals(titles[i], at + 1 + i, indexOfKey(rows, settings[i].key));
            }
            assertEquals(at + 1 + settings.length, indexOfKey(rows, "action_save_button_color"));
            assertEquals("Save button color", String.valueOf(page.findPreference("action_save_button_color").getTitle()));
            SwitchPreference red = (SwitchPreference) page.findPreference(Settings.SAVE_COLOR_ON_RED_BUTTONS.key);
            assertEquals("Save color on other red buttons", String.valueOf(red.getTitle()));
            assertFalse("Save color on other red buttons starts off", red.isChecked());
            assertEquals(at + 2 + settings.length, indexOfKey(rows, Settings.SAVE_COLOR_ON_RED_BUTTONS.key));
        }
    }

    /**
     * Hide Notifications dot and its color row follow the second Search tap's row, and Hide tips and
     * tooltips follows Hide offline banner (#48). Each starts off and shows only where its hook went in.
     */
    @Test
    public void theNotificationsDotAndTipsRowsShowOnlyWhereTheirHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int keyboard = indexOfKey(rows, Settings.SEARCH_TAB_KEYBOARD.key);
            SwitchPreference dot = (SwitchPreference) page.findPreference(Settings.HIDE_NAV_BADGE.key);
            assertEquals("Hide Notifications dot", String.valueOf(dot.getTitle()));
            assertFalse("Hide Notifications dot starts off", dot.isChecked());
            assertEquals(keyboard + 1, indexOfKey(rows, Settings.HIDE_NAV_BADGE.key));
            SwitchPreference messages = (SwitchPreference) page.findPreference(Settings.MESSAGES_TAB.key);
            assertEquals("Messages tab", String.valueOf(messages.getTitle()));
            assertFalse("Messages tab starts off", messages.isChecked());
            assertEquals(indexOfKey(rows, Settings.HIDE_NAV_SEARCH.key) + 1, indexOfKey(rows, Settings.MESSAGES_TAB.key));
            // Hide bottom bar names follows Messages tab and starts off (#67).
            SwitchPreference names = (SwitchPreference) page.findPreference(Settings.HIDE_BAR_NAMES.key);
            assertEquals("Hide bottom bar names", String.valueOf(names.getTitle()));
            assertFalse("Hide bottom bar names starts off", names.isChecked());
            assertEquals(indexOfKey(rows, Settings.MESSAGES_TAB.key) + 1, indexOfKey(rows, Settings.HIDE_BAR_NAMES.key));
            assertEquals(keyboard + 2, indexOfKey(rows, "action_nav_badge_color"));
            assertEquals("Notifications dot color", String.valueOf(page.findPreference("action_nav_badge_color").getTitle()));
            SwitchPreference tips = (SwitchPreference) page.findPreference(Settings.HIDE_TIPS.key);
            assertEquals("Hide tips and tooltips", String.valueOf(tips.getTitle()));
            assertFalse("Hide tips and tooltips starts off", tips.isChecked());
            assertEquals(indexOfKey(rows, Settings.HIDE_OFFLINE_BANNER.key) + 1, indexOfKey(rows, Settings.HIDE_TIPS.key));
            SwitchPreference hint = (SwitchPreference) page.findPreference(Settings.HIDE_SAVE_BUTTON_HINT.key);
            assertEquals("Hide Save button hint", String.valueOf(hint.getTitle()));
            assertFalse("Hide Save button hint starts off", hint.isChecked());
            assertEquals(indexOfKey(rows, Settings.HIDE_TIPS.key) + 1, indexOfKey(rows, Settings.HIDE_SAVE_BUTTON_HINT.key));
        }
        // A build whose experience list has no save-for-later hint keeps Hide tips and tooltips and no hint row.
        Set<PatchFamily.Capability> noHint = EnumSet.allOf(PatchFamily.Capability.class);
        noHint.remove(PatchFamily.Capability.SAVE_BUTTON_HINT);
        PatchFamily.capabilitiesForTests = noHint;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_SAVE_BUTTON_HINT.key));
            assertNotNull(page.findPreference(Settings.HIDE_TIPS.key));
        }
        Set<PatchFamily.Capability> without = EnumSet.allOf(PatchFamily.Capability.class);
        without.remove(PatchFamily.Capability.NAV_BADGE);
        without.remove(PatchFamily.Capability.MESSAGES_TAB);
        without.remove(PatchFamily.Capability.BAR_NAMES);
        without.remove(PatchFamily.Capability.TIPS);
        without.remove(PatchFamily.Capability.SAVE_BUTTON_HINT);
        PatchFamily.capabilitiesForTests = without;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.HIDE_NAV_BADGE.key));
            assertNull(page.findPreference(Settings.MESSAGES_TAB.key));
            assertNull(page.findPreference(Settings.HIDE_BAR_NAMES.key));
            assertNull(page.findPreference("action_nav_badge_color"));
            assertNull(page.findPreference(Settings.HIDE_TIPS.key));
            assertNull(page.findPreference(Settings.HIDE_SAVE_BUTTON_HINT.key));
            assertNotNull(page.findPreference(Settings.SEARCH_TAB_KEYBOARD.key));
            assertNotNull(page.findPreference(Settings.HIDE_OFFLINE_BANNER.key));
        }
    }

    /**
     * Always ask for a board follows Board order when saving, starts off, and shows only where its
     * hooks went in. Board order when saving keeps its row either way.
     */
    @Test
    public void alwaysAskForABoardFollowsBoardOrderOnlyWhereItsHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference ask = (SwitchPreference) page.findPreference(Settings.ALWAYS_ASK_FOR_BOARD.key);
            assertEquals("Always ask for a board", String.valueOf(ask.getTitle()));
            assertFalse("Always ask for a board starts off", ask.isChecked());
            assertEquals(indexOfKey(rows, Settings.BOARD_ORDER_WHEN_SAVING.key) + 1, indexOfKey(rows, Settings.ALWAYS_ASK_FOR_BOARD.key));
        }
        Set<PatchFamily.Capability> without = EnumSet.allOf(PatchFamily.Capability.class);
        without.remove(PatchFamily.Capability.ALWAYS_ASK_FOR_BOARD);
        PatchFamily.capabilitiesForTests = without;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.ALWAYS_ASK_FOR_BOARD.key));
            assertNotNull(page.findPreference(Settings.BOARD_ORDER_WHEN_SAVING.key));
        }
        Set<PatchFamily> noBoardOrder = EnumSet.allOf(PatchFamily.class);
        noBoardOrder.remove(PatchFamily.BOARD_ORDER_WHEN_SAVING);
        PatchFamily.inBuildForTests = noBoardOrder;
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.ALWAYS_ASK_FOR_BOARD.key));
        }
    }

    /**
     * Opening tab follows the Notifications dot color row, starts on Pinterest's choice, and shows
     * only where the pending tab hook went in.
     */
    @Test
    public void theOpeningTabRowFollowsTheDotColorOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            Preference row = page.findPreference("action_landing_tab");
            assertNotNull(row);
            assertEquals("Opening tab", String.valueOf(row.getTitle()));
            assertTrue(String.valueOf(row.getSummary()), String.valueOf(row.getSummary()).startsWith("Pinterest's choice. "));
            assertEquals(indexOfKey(rows, "action_nav_badge_color") + 1, indexOfKey(rows, "action_landing_tab"));
        }
        Set<PatchFamily.Capability> without = EnumSet.allOf(PatchFamily.Capability.class);
        without.remove(PatchFamily.Capability.LANDING_TAB);
        PatchFamily.capabilitiesForTests = without;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference("action_landing_tab"));
            assertNull("it rides the same hook", page.findPreference("action_opening_board"));
            assertNotNull(page.findPreference("action_nav_badge_color"));
        }
    }

    /** #67: Opening board sits under Opening tab. Without that hook neither shows (the test above). */
    @Test
    public void openingBoardSitsUnderOpeningTabOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            Preference board = page.findPreference("action_opening_board");
            assertNotNull(board);
            assertEquals("Opening board", String.valueOf(board.getTitle()));
            assertTrue(String.valueOf(board.getSummary()), String.valueOf(board.getSummary()).startsWith("All, as Pinterest opens Home. "));
            assertEquals(indexOfKey(rows, "action_landing_tab") + 1, indexOfKey(rows, "action_opening_board"));
        }
    }

    /** #67: Board cover dimming sits under Choose board tab covers and shows only where that hook went in. */
    @Test
    public void boardCoverDimmingSitsUnderChooseBoardTabCoversOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            Preference dimming = page.findPreference("action_board_cover_dimming");
            assertNotNull(dimming);
            assertEquals("Board cover dimming", String.valueOf(dimming.getTitle()));
            assertTrue(String.valueOf(dimming.getSummary()), String.valueOf(dimming.getSummary()).startsWith("Pinterest's shade. "));
            assertEquals(indexOfKey(rows, Settings.BOARD_TAB_COVERS.key) + 1, indexOfKey(rows, "action_board_cover_dimming"));
        }
        Set<PatchFamily.Capability> without = EnumSet.allOf(PatchFamily.Capability.class);
        without.remove(PatchFamily.Capability.BOARD_TAB_COVERS);
        PatchFamily.capabilitiesForTests = without;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference("action_board_cover_dimming"));
            assertNotNull(page.findPreference("action_opening_board"));
        }
    }

    /**
     * Copy image has its own switch under the download rows, starts off, and shows only where the
     * pin menu row went in.
     */
    @Test
    public void copyImageShowsAfterDownloadHistoryOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.COPY_IMAGE);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.COPY_IMAGE.key));
            assertNotNull(page.findPreference(Settings.DOWNLOAD_PINS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.COPY_IMAGE.key);
            assertNotNull(row);
            assertEquals("Copy image", String.valueOf(row.getTitle()));
            assertFalse("Copy image starts off", row.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, "action_download_history") + 1, indexOfKey(rows, Settings.COPY_IMAGE.key));
        }
    }

    /** Share image has its own switch right after Copy image, starts off, and shows only where its row went in. */
    @Test
    public void shareImageShowsAfterCopyImageOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.SHARE_IMAGE);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.SHARE_IMAGE.key));
            assertNotNull(page.findPreference(Settings.COPY_IMAGE.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.SHARE_IMAGE.key);
            assertNotNull(row);
            assertEquals("Share image", String.valueOf(row.getTitle()));
            assertFalse("Share image starts off", row.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.COPY_IMAGE.key) + 1, indexOfKey(rows, Settings.SHARE_IMAGE.key));
        }
    }

    @Test
    public void saveAndDownloadSwitchesFollowShareImageOnlyWhereTheirHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutThem = EnumSet.allOf(PatchFamily.Capability.class);
        withoutThem.remove(PatchFamily.Capability.SAVE_AND_DOWNLOAD);
        PatchFamily.capabilitiesForTests = withoutThem;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.SAVE_DOWNLOADED_PINS.key));
            assertNull(page.findPreference(Settings.DOWNLOAD_SAVED_PINS.key));
            assertNotNull(page.findPreference(Settings.SHARE_IMAGE.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference save = (SwitchPreference) page.findPreference(Settings.SAVE_DOWNLOADED_PINS.key);
            SwitchPreference download = (SwitchPreference) page.findPreference(Settings.DOWNLOAD_SAVED_PINS.key);
            assertEquals("Save pins you download", String.valueOf(save.getTitle()));
            assertEquals("Download pins you save", String.valueOf(download.getTitle()));
            assertFalse("Save pins you download starts off", save.isChecked());
            assertFalse("Download pins you save starts off", download.isChecked());
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertEquals(indexOfKey(rows, Settings.SHARE_IMAGE.key) + 1, indexOfKey(rows, Settings.SAVE_DOWNLOADED_PINS.key));
            assertEquals(indexOfKey(rows, Settings.SHARE_IMAGE.key) + 2, indexOfKey(rows, Settings.DOWNLOAD_SAVED_PINS.key));
        }
    }

    /** A method, not a field, so Settings loads after the rule has given it a context. */
    private static BooleanSetting[] longPressHides() {
        return new BooleanSetting[] {Settings.LONG_PRESS_HIDE_SAVE, Settings.LONG_PRESS_HIDE_SEND, Settings.LONG_PRESS_HIDE_SEND_APP,
                Settings.LONG_PRESS_HIDE_SEARCH};
    }

    /** The long-press hide switches sit right under Long-press download, start off, and show only where their hook went in. */
    @Test
    public void longPressHideSwitchesShowUnderLongPressDownloadOnlyWhereTheirHookWentIn() {
        String[] titles = {"Hide Save in the long-press menu", "Hide Send in the long-press menu",
                "Hide Send with an app in the long-press menu", "Hide Search image in the long-press menu"};
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.LONG_PRESS_CHOICES);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            for (BooleanSetting hide : longPressHides()) assertNull(page.findPreference(hide.key));
            assertNotNull(page.findPreference(Settings.LONG_PRESS_DOWNLOAD.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            for (int n = 0; n < longPressHides().length; n++) {
                SwitchPreference row = (SwitchPreference) page.findPreference(longPressHides()[n].key);
                assertNotNull(row);
                assertEquals(titles[n], String.valueOf(row.getTitle()));
                assertFalse(titles[n] + " starts off", row.isChecked());
                // After Long-press view, Arrows in View, Long-press copy, Long-press delete and Keep the long-press menu open.
                assertEquals(indexOfKey(rows, Settings.LONG_PRESS_DOWNLOAD.key) + 6 + n, indexOfKey(rows, longPressHides()[n].key));
            }
        }
    }

    /**
     * #69: Hide See more and See less and Long-press menu come right after the four hide switches,
     * start off and at Pinterest's choice, and each shows only where its own experiment answer went in.
     */
    @Test
    public void seeMoreAndTheMenuChoiceShowAfterTheHidesOnlyWhereTheirAnswerWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutThem = EnumSet.allOf(PatchFamily.Capability.class);
        withoutThem.remove(PatchFamily.Capability.LONG_PRESS_SEE_MORE);
        withoutThem.remove(PatchFamily.Capability.LONG_PRESS_LIST);
        PatchFamily.capabilitiesForTests = withoutThem;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.LONG_PRESS_HIDE_SEE_MORE.key));
            assertNull(page.findPreference("action_long_press_menu"));
            assertNotNull("the other hides stay", page.findPreference(Settings.LONG_PRESS_HIDE_SEARCH.key));
        }
        Set<PatchFamily.Capability> listOnly = EnumSet.allOf(PatchFamily.Capability.class);
        listOnly.remove(PatchFamily.Capability.LONG_PRESS_SEE_MORE);
        PatchFamily.capabilitiesForTests = listOnly;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.LONG_PRESS_HIDE_SEE_MORE.key));
            assertNotNull(page.findPreference("action_long_press_menu"));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference seeMore = (SwitchPreference) page.findPreference(Settings.LONG_PRESS_HIDE_SEE_MORE.key);
            Preference menu = page.findPreference("action_long_press_menu");
            assertNotNull(seeMore);
            assertNotNull(menu);
            assertEquals("Hide See more and See less in the long-press menu", String.valueOf(seeMore.getTitle()));
            assertEquals("Long-press menu", String.valueOf(menu.getTitle()));
            assertFalse("Hide See more and See less starts off", seeMore.isChecked());
            assertTrue(String.valueOf(menu.getSummary()), String.valueOf(menu.getSummary()).startsWith("Pinterest's choice. "));
            assertEquals(indexOfKey(rows, Settings.LONG_PRESS_HIDE_SEARCH.key) + 1, indexOfKey(rows, Settings.LONG_PRESS_HIDE_SEE_MORE.key));
            assertEquals(indexOfKey(rows, Settings.LONG_PRESS_HIDE_SEE_MORE.key) + 1, indexOfKey(rows, "action_long_press_menu"));
        }
    }

    /** Long-press view (#37) sits right under Long-press download, starts off, and shows only where its hook went in. */
    @Test
    public void longPressViewShowsUnderLongPressDownloadOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.LONG_PRESS_VIEW);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.LONG_PRESS_VIEW.key));
            assertNull("its arrows go with it", page.findPreference(Settings.VIEWER_ARROWS.key));
            assertNotNull(page.findPreference(Settings.LONG_PRESS_HIDE_SAVE.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.LONG_PRESS_VIEW.key);
            assertNotNull(row);
            assertEquals("Long-press view", String.valueOf(row.getTitle()));
            assertFalse("Long-press view starts off", row.isChecked());
            assertEquals(indexOfKey(rows, Settings.LONG_PRESS_DOWNLOAD.key) + 1, indexOfKey(rows, Settings.LONG_PRESS_VIEW.key));
            SwitchPreference arrows = (SwitchPreference) page.findPreference(Settings.VIEWER_ARROWS.key);
            assertNotNull(arrows);
            assertEquals("Arrows in View", String.valueOf(arrows.getTitle()));
            assertFalse("the viewer's arrows start off (#48)", arrows.isChecked());
            assertEquals(indexOfKey(rows, Settings.LONG_PRESS_VIEW.key) + 1, indexOfKey(rows, Settings.VIEWER_ARROWS.key));
        }
    }

    /** Long-press copy (#72) sits under Arrows in View, starts off, and shows only where its hook went in. */
    @Test
    public void longPressCopyShowsUnderViewOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.LONG_PRESS_COPY);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.LONG_PRESS_COPY.key));
            assertNotNull(page.findPreference(Settings.LONG_PRESS_VIEW.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.LONG_PRESS_COPY.key);
            assertNotNull(row);
            assertEquals("Long-press copy", String.valueOf(row.getTitle()));
            assertFalse("Long-press copy starts off", row.isChecked());
            assertEquals(indexOfKey(rows, Settings.VIEWER_ARROWS.key) + 1, indexOfKey(rows, Settings.LONG_PRESS_COPY.key));
        }
    }

    /** Long-press delete sits under Long-press copy, starts off, and shows only where its hook went in. */
    @Test
    public void longPressDeleteShowsUnderCopyOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.LONG_PRESS_DELETE);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.LONG_PRESS_DELETE.key));
            assertNotNull(page.findPreference(Settings.LONG_PRESS_COPY.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.LONG_PRESS_DELETE.key);
            assertNotNull(row);
            assertEquals("Long-press delete", String.valueOf(row.getTitle()));
            assertFalse("Long-press delete starts off", row.isChecked());
            assertEquals(indexOfKey(rows, Settings.LONG_PRESS_COPY.key) + 1, indexOfKey(rows, Settings.LONG_PRESS_DELETE.key));
        }
    }

    /** Keep the long-press menu open (#48) sits under Long-press delete, starts off, and shows only where its hook went in. */
    @Test
    public void keepTheLongPressMenuOpenShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.LONG_PRESS_STAYS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.LONG_PRESS_STAYS.key));
            assertNotNull(page.findPreference(Settings.LONG_PRESS_VIEW.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.LONG_PRESS_STAYS.key);
            assertNotNull(row);
            assertEquals("Keep the long-press menu open", String.valueOf(row.getTitle()));
            assertFalse("it starts off", row.isChecked());
            assertEquals(indexOfKey(rows, Settings.LONG_PRESS_DELETE.key) + 1, indexOfKey(rows, Settings.LONG_PRESS_STAYS.key));
        }
    }

    /** Arrows on pin pages (#48) sits under Swipe down to close pins, starts off, and shows only where its hook went in. */
    @Test
    public void arrowsOnPinPagesShowOnlyWhereTheirHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.PIN_PAGE_ARROWS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.PIN_PAGE_ARROWS.key));
            assertNull(page.findPreference(Settings.PLAIN_ARROWS.key));
            assertNull(page.findPreference("action_put_arrows_back"));
            assertNotNull("the pull-down keeps its row", page.findPreference(Settings.SWIPE_TO_CLOSE_PINS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.PIN_PAGE_ARROWS.key);
            assertNotNull(row);
            assertEquals("Arrows on pin pages", String.valueOf(row.getTitle()));
            assertFalse("they start off", row.isChecked());
            assertEquals(indexOfKey(rows, Settings.SWIPE_TO_CLOSE_PINS.key) + 1, indexOfKey(rows, Settings.PIN_PAGE_ARROWS.key));
            SwitchPreference plain = (SwitchPreference) page.findPreference(Settings.PLAIN_ARROWS.key);
            assertNotNull(plain);
            assertEquals("Plain arrows", String.valueOf(plain.getTitle()));
            assertFalse("the circle stays by default", plain.isChecked());
            assertEquals(indexOfKey(rows, Settings.PIN_PAGE_ARROWS.key) + 1, indexOfKey(rows, Settings.PLAIN_ARROWS.key));
            assertEquals(indexOfKey(rows, Settings.PLAIN_ARROWS.key) + 1, indexOfKey(rows, "action_put_arrows_back"));
        }
    }

    /**
     * Volume buttons change pins (#48) follows the arrows' rows, starts off, and shows only where its
     * own hook went in, which the arrows don't need.
     */
    @Test
    public void volumeButtonsShowOnlyWhereTheirHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.VOLUME_KEYS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.VOLUME_KEYS_CHANGE_PINS.key));
            assertNotNull("the arrows keep their row", page.findPreference(Settings.PIN_PAGE_ARROWS.key));
        }
        Set<PatchFamily.Capability> withoutArrows = EnumSet.allOf(PatchFamily.Capability.class);
        withoutArrows.remove(PatchFamily.Capability.PIN_PAGE_ARROWS);
        PatchFamily.capabilitiesForTests = withoutArrows;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            assertNotNull("View still takes the buttons", page.findPreference(Settings.VOLUME_KEYS_CHANGE_PINS.key));
            assertEquals(indexOfKey(rows, Settings.SWIPE_TO_CLOSE_PINS.key) + 1, indexOfKey(rows, Settings.VOLUME_KEYS_CHANGE_PINS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.VOLUME_KEYS_CHANGE_PINS.key);
            assertNotNull(row);
            assertEquals("Volume buttons change pins", String.valueOf(row.getTitle()));
            assertFalse("it starts off", row.isChecked());
            assertEquals(indexOfKey(rows, "action_put_arrows_back") + 1, indexOfKey(rows, Settings.VOLUME_KEYS_CHANGE_PINS.key));
        }
    }

    /**
     * Load pins ahead (#67) and its count follow the volume buttons' row, start off, and show only
     * where their own hook went in.
     */
    @Test
    public void loadPinsAheadShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.LOAD_AHEAD);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.LOAD_PINS_AHEAD.key));
            assertNull(page.findPreference("action_pins_ahead"));
            assertNotNull("the volume buttons keep their row", page.findPreference(Settings.VOLUME_KEYS_CHANGE_PINS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.LOAD_PINS_AHEAD.key);
            assertNotNull(row);
            assertEquals("Load pins ahead", String.valueOf(row.getTitle()));
            assertFalse("it starts off", row.isChecked());
            int volume = indexOfKey(rows, Settings.VOLUME_KEYS_CHANGE_PINS.key);
            assertEquals(volume + 1, indexOfKey(rows, Settings.LOAD_PINS_AHEAD.key));
            assertEquals(volume + 2, indexOfKey(rows, "action_pins_ahead"));
        }
    }

    /** No tap sound when saving (#67) follows the save sound's rows, starts off, and shows only where its hooks went in. */
    @Test
    public void noTapSoundWhenSavingShowsOnlyWhereItsHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.SILENT_SAVE_TAPS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.SILENT_SAVE_TAPS.key));
            assertNotNull("the save sound keeps its row", page.findPreference(Settings.CUSTOM_SAVE_SOUND.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.SILENT_SAVE_TAPS.key);
            assertNotNull(row);
            assertEquals("No tap sound when saving", String.valueOf(row.getTitle()));
            assertFalse("it starts off", row.isChecked());
            assertTrue("under the save sound it leaves playing",
                    indexOfKey(rows, Settings.CUSTOM_SAVE_SOUND.key) < indexOfKey(rows, Settings.SILENT_SAVE_TAPS.key));
        }
    }

    /** Hide holiday animation (#75) sits right under Custom splash logo and starts off. */
    @Test
    public void hideHolidayAnimationFollowsTheSplashLogoAndStartsOff() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.HIDE_HOLIDAY_ANIMATION.key);
            assertNotNull(row);
            assertEquals("Hide holiday animation", String.valueOf(row.getTitle()));
            assertFalse("it starts off", row.isChecked());
            assertEquals(indexOfKey(rows, Settings.CUSTOM_SPLASH_LOGO.key) + 1,
                    indexOfKey(rows, Settings.HIDE_HOLIDAY_ANIMATION.key));
        }
    }

    /**
     * Swipe between pins (#67) follows the pins loaded ahead, starts off, and shows only where its
     * own hook went in.
     */
    @Test
    public void swipeBetweenPinsShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.SWIPE_BETWEEN_PINS);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.SWIPE_BETWEEN_PINS.key));
            assertNotNull("the pins loaded ahead keep their row", page.findPreference(Settings.LOAD_PINS_AHEAD.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.SWIPE_BETWEEN_PINS.key);
            assertNotNull(row);
            assertEquals("Swipe between pins", String.valueOf(row.getTitle()));
            assertFalse("it starts off", row.isChecked());
            assertEquals(indexOfKey(rows, "action_pins_ahead") + 1, indexOfKey(rows, Settings.SWIPE_BETWEEN_PINS.key));
        }
    }

    /**
     * Full screen button on pin pages (#48) follows Swipe between pins, starts off, and shows only
     * where Pinterest's pin page can be read.
     */
    @Test
    public void fullScreenButtonShowsOnlyWhereThePinPageCanBeRead() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutIt = EnumSet.allOf(PatchFamily.Capability.class);
        withoutIt.remove(PatchFamily.Capability.PIN_PAGE_FULL_SCREEN);
        PatchFamily.capabilitiesForTests = withoutIt;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.PIN_PAGE_FULL_SCREEN.key));
            assertNotNull("the arrows keep their row", page.findPreference(Settings.PIN_PAGE_ARROWS.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.PIN_PAGE_FULL_SCREEN.key);
            assertNotNull(row);
            assertEquals("Full screen button on pin pages", String.valueOf(row.getTitle()));
            assertFalse("it starts off", row.isChecked());
            assertEquals(indexOfKey(rows, Settings.SWIPE_BETWEEN_PINS.key) + 1,
                    indexOfKey(rows, Settings.PIN_PAGE_FULL_SCREEN.key));
        }
    }

    /** Put the arrows back (#48) clears where either arrow was dragged to, and says so. */
    @Test
    public void putTheArrowsBackForgetsWhereTheyWereDragged() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            Preference back = page.findPreference("action_put_arrows_back");
            assertNotNull(back);
            assertEquals("Put the arrows back", String.valueOf(back.getTitle()));
            assertEquals("Both arrows sit at the sides of the pin. Drag one on a pin page to move it.",
                    String.valueOf(back.getSummary()));
            back.getOnPreferenceClickListener().onPreferenceClick(back);
            assertEquals("The arrows are already at the sides.", ShadowToast.getTextOfLatestToast());

            PinPageArrows.NEXT_SPOT.save("0.5000,0.9000");
            back.setSummary(InterfacePage.putArrowsBackSummary());
            assertEquals("You moved an arrow. Tap to put both back at the sides of the pin.", String.valueOf(back.getSummary()));
            back.getOnPreferenceClickListener().onPreferenceClick(back);
            assertEquals("", PinPageArrows.NEXT_SPOT.get());
            assertEquals("The arrows are back at the sides.", ShadowToast.getTextOfLatestToast());
            assertEquals("Both arrows sit at the sides of the pin. Drag one on a pin page to move it.",
                    String.valueOf(back.getSummary()));
        } finally {
            PinPageArrows.PREVIOUS_SPOT.resetToDefault();
            PinPageArrows.NEXT_SPOT.resetToDefault();
        }
    }

    /**
     * Turning on the last hide switch while Long-press download is off would leave a menu with
     * nothing in it, so a toast says Pinterest's menu stays. Any other time there's no toast.
     */
    @Test
    public void hidingEveryLongPressButtonWithDownloadOffSaysTheMenuStays() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SwitchPreference search = (SwitchPreference) pageOf(controller).findPreference(Settings.LONG_PRESS_HIDE_SEARCH.key);
            Preference.OnPreferenceChangeListener flip = search.getOnPreferenceChangeListener();
            Settings.LONG_PRESS_HIDE_SAVE.save(true);
            Settings.LONG_PRESS_HIDE_SEND.save(true);
            Settings.LONG_PRESS_DOWNLOAD.save(true);
            assertTrue(flip.onPreferenceChange(search, true));
            ShadowLooper.idleMainLooper();
            assertNull("Download is still in the menu", ShadowToast.getTextOfLatestToast());

            Settings.LONG_PRESS_DOWNLOAD.save(false);
            Settings.LONG_PRESS_HIDE_SEND.save(false);
            assertTrue(flip.onPreferenceChange(search, true));
            ShadowLooper.idleMainLooper();
            assertNull("Send is still in the menu", ShadowToast.getTextOfLatestToast());

            Settings.LONG_PRESS_HIDE_SEND.save(true);
            assertTrue(flip.onPreferenceChange(search, false));
            ShadowLooper.idleMainLooper();
            assertNull("turning one off leaves its button", ShadowToast.getTextOfLatestToast());

            Settings.LONG_PRESS_VIEW.save(true);
            assertTrue(flip.onPreferenceChange(search, true));
            ShadowLooper.idleMainLooper();
            assertNull("View is still in the menu", ShadowToast.getTextOfLatestToast());

            Settings.LONG_PRESS_VIEW.save(false);
            Settings.LONG_PRESS_COPY.save(true);
            assertTrue(flip.onPreferenceChange(search, true));
            ShadowLooper.idleMainLooper();
            assertNull("Copy is still in the menu", ShadowToast.getTextOfLatestToast());

            // Most pins aren't yours, so Delete alone doesn't fill the menu.
            Settings.LONG_PRESS_COPY.save(false);
            Settings.LONG_PRESS_DELETE.save(true);
            assertTrue(flip.onPreferenceChange(search, true));
            ShadowLooper.idleMainLooper();
            assertEquals("With nothing left in it, the menu keeps Pinterest's buttons.", ShadowToast.getTextOfLatestToast());
        } finally {
            for (BooleanSetting hide : longPressHides()) hide.resetToDefault();
            Settings.LONG_PRESS_DOWNLOAD.resetToDefault();
            Settings.LONG_PRESS_VIEW.resetToDefault();
            Settings.LONG_PRESS_COPY.resetToDefault();
            Settings.LONG_PRESS_DELETE.resetToDefault();
        }
    }

    /**
     * Black comments, Black pin menu, Black Save to sheet, Black menus and sheets and Black board and
     * profile buttons each have their own hook, so each row shows only where its hook went in, under
     * Black bottom bar.
     */
    @Test
    public void theBlackSheetRowsShowOnlyWhereTheirHooksWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> barOnly = EnumSet.allOf(PatchFamily.Capability.class);
        barOnly.remove(PatchFamily.Capability.BLACK_COMMENTS);
        barOnly.remove(PatchFamily.Capability.BLACK_PIN_MENU);
        barOnly.remove(PatchFamily.Capability.BLACK_SAVE_SHEET);
        barOnly.remove(PatchFamily.Capability.BLACK_SHEETS);
        barOnly.remove(PatchFamily.Capability.BLACK_BOARDS);
        barOnly.remove(PatchFamily.Capability.BLACK_TOASTS);
        barOnly.remove(PatchFamily.Capability.BLACK_BUTTONS);
        barOnly.remove(PatchFamily.Capability.BLACK_SEARCH_GUIDES);
        barOnly.remove(PatchFamily.Capability.BLACK_SETTINGS_CARD);
        barOnly.remove(PatchFamily.Capability.BLACK_SEARCH_BUBBLES);
        barOnly.remove(PatchFamily.Capability.TRANSPARENT_GESTURE_BAR);
        barOnly.remove(PatchFamily.Capability.TRANSPARENT_STATUS_BAR);
        PatchFamily.capabilitiesForTests = barOnly;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.BLACK_COMMENTS.key));
            assertNull(page.findPreference(Settings.BLACK_PIN_MENU.key));
            assertNull(page.findPreference(Settings.BLACK_SAVE_SHEET.key));
            assertNull(page.findPreference(Settings.BLACK_SHEETS.key));
            assertNull(page.findPreference(Settings.BLACK_BOARDS.key));
            assertNull(page.findPreference(Settings.BLACK_TOASTS.key));
            assertNull(page.findPreference(Settings.BLACK_BUTTONS.key));
            assertNull("no see-through navigation check in Pinterest", page.findPreference(Settings.TRANSPARENT_GESTURE_BAR.key));
            assertNull("no window watch for the status bar", page.findPreference(Settings.TRANSPARENT_STATUS_BAR.key));
            assertNotNull(page.findPreference(Settings.BLACK_BOTTOM_BAR.key));
            assertNotNull("the strip rides on the bar's hook", page.findPreference(Settings.BLACK_GESTURE_STRIP.key));
        }
        // Black buttons paints the buttons, the chips over search results, the settings account card
        // and the Refine your search rows, each with its own hook, and any one of them keeps the row.
        for (PatchFamily.Capability alone : EnumSet.of(PatchFamily.Capability.BLACK_SEARCH_GUIDES,
                PatchFamily.Capability.BLACK_SETTINGS_CARD, PatchFamily.Capability.BLACK_SEARCH_BUBBLES)) {
            Set<PatchFamily.Capability> one = EnumSet.copyOf(barOnly);
            one.add(alone);
            PatchFamily.capabilitiesForTests = one;
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                assertNotNull(alone + "'s hook alone keeps Black buttons",
                        pageOf(controller).findPreference(Settings.BLACK_BUTTONS.key));
            }
        }
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int bar = indexOfKey(rows, Settings.BLACK_BOTTOM_BAR.key);
            SwitchPreference strip = (SwitchPreference) page.findPreference(Settings.BLACK_GESTURE_STRIP.key);
            assertEquals("Black gesture strip", String.valueOf(strip.getTitle()));
            assertFalse("Black gesture strip starts off", strip.isChecked());
            assertEquals("right under Black bottom bar", bar + 1, indexOfKey(rows, Settings.BLACK_GESTURE_STRIP.key));
            SwitchPreference comments = (SwitchPreference) page.findPreference(Settings.BLACK_COMMENTS.key);
            SwitchPreference menu = (SwitchPreference) page.findPreference(Settings.BLACK_PIN_MENU.key);
            assertEquals("Black comments", String.valueOf(comments.getTitle()));
            assertEquals("Black pin menu", String.valueOf(menu.getTitle()));
            assertFalse("Black comments starts off", comments.isChecked());
            assertFalse("Black pin menu starts off", menu.isChecked());
            assertEquals(bar + 2, indexOfKey(rows, Settings.BLACK_COMMENTS.key));
            assertEquals(bar + 3, indexOfKey(rows, Settings.BLACK_PIN_MENU.key));
            SwitchPreference save = (SwitchPreference) page.findPreference(Settings.BLACK_SAVE_SHEET.key);
            assertEquals("Black Save to sheet", String.valueOf(save.getTitle()));
            assertFalse("Black Save to sheet starts off", save.isChecked());
            assertEquals(bar + 4, indexOfKey(rows, Settings.BLACK_SAVE_SHEET.key));
            SwitchPreference sheets = (SwitchPreference) page.findPreference(Settings.BLACK_SHEETS.key);
            SwitchPreference boards = (SwitchPreference) page.findPreference(Settings.BLACK_BOARDS.key);
            assertEquals("Black menus and sheets", String.valueOf(sheets.getTitle()));
            assertEquals("Black board and profile buttons", String.valueOf(boards.getTitle()));
            assertFalse("Black menus and sheets starts off", sheets.isChecked());
            assertFalse("Black board and profile buttons starts off", boards.isChecked());
            assertEquals(bar + 5, indexOfKey(rows, Settings.BLACK_SHEETS.key));
            assertEquals(bar + 6, indexOfKey(rows, Settings.BLACK_BOARDS.key));
            SwitchPreference toasts = (SwitchPreference) page.findPreference(Settings.BLACK_TOASTS.key);
            assertEquals("Black toasts", String.valueOf(toasts.getTitle()));
            assertFalse("Black toasts starts off", toasts.isChecked());
            assertEquals(bar + 7, indexOfKey(rows, Settings.BLACK_TOASTS.key));
            SwitchPreference buttons = (SwitchPreference) page.findPreference(Settings.BLACK_BUTTONS.key);
            assertEquals("Black buttons", String.valueOf(buttons.getTitle()));
            assertFalse("Black buttons starts off", buttons.isChecked());
            assertEquals(bar + 8, indexOfKey(rows, Settings.BLACK_BUTTONS.key));
            SwitchPreference gestureBar = (SwitchPreference) page.findPreference(Settings.TRANSPARENT_GESTURE_BAR.key);
            assertEquals("Transparent gesture bar", String.valueOf(gestureBar.getTitle()));
            assertFalse("Transparent gesture bar starts off", gestureBar.isChecked());
            assertEquals(bar + 9, indexOfKey(rows, Settings.TRANSPARENT_GESTURE_BAR.key));
            // #56: the status bar's switch sits right under the gesture bar's and starts off.
            SwitchPreference statusBar = (SwitchPreference) page.findPreference(Settings.TRANSPARENT_STATUS_BAR.key);
            assertEquals("Transparent status bar", String.valueOf(statusBar.getTitle()));
            assertFalse("Transparent status bar starts off", statusBar.isChecked());
            assertEquals(bar + 10, indexOfKey(rows, Settings.TRANSPARENT_STATUS_BAR.key));
        }
    }

    /**
     * #56: Transparent status bar's row says open pins, Home and Search scroll up under the bar only
     * in a build whose pages took the hook. Without them the switch still clears the bar, and the row
     * says only that.
     */
    @Test
    public void theStatusBarRowPromisesPinScrollingOnlyWhereThePinPagesWereFound() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> every = EnumSet.allOf(PatchFamily.Capability.class);
        PatchFamily.capabilitiesForTests = every;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            String summary = String.valueOf(pageOf(controller).findPreference(Settings.TRANSPARENT_STATUS_BAR.key).getSummary());
            assertTrue(summary, summary.contains("Open pins, Home and Search scroll up under it."));
            assertTrue(summary, summary.contains("stay readable"));
        }
        Set<PatchFamily.Capability> barOnly = EnumSet.copyOf(every);
        barOnly.remove(PatchFamily.Capability.PIN_UNDER_STATUS_BAR);
        PatchFamily.capabilitiesForTests = barOnly;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference row = pageOf(controller).findPreference(Settings.TRANSPARENT_STATUS_BAR.key);
            assertNotNull("the bar still clears without the pin pages", row);
            String summary = String.valueOf(row.getSummary());
            assertFalse(summary, summary.contains("up under it"));
            assertTrue(summary, summary.contains("status bar at the top of the screen"));
            assertTrue(summary, summary.contains("stay readable"));
            assertTrue(summary, summary.contains("next time Pinterest starts"));
        }
    }

    /**
     * Black bottom bar has a hook of its own as well. A build where the bar or the glass under it
     * wasn't found has no switch for it, and losing one of the other two surfaces takes nothing
     * from the bar's own row.
     */
    @Test
    public void theBlackBottomBarRowShowsOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Set<PatchFamily.Capability> withoutBar = EnumSet.allOf(PatchFamily.Capability.class);
        withoutBar.remove(PatchFamily.Capability.BOTTOM_BAR);
        PatchFamily.capabilitiesForTests = withoutBar;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull("a switch with no hook behind it", page.findPreference(Settings.BLACK_BOTTOM_BAR.key));
            assertNull("the strip's switch goes with the bar's hook", page.findPreference(Settings.BLACK_GESTURE_STRIP.key));
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int comments = indexOfKey(rows, Settings.BLACK_COMMENTS.key);
            assertTrue("Black comments is still drawn", comments >= 0);
            assertEquals(comments + 1, indexOfKey(rows, Settings.BLACK_PIN_MENU.key));
            assertEquals("In dark mode, paints the comments sheet and its reply bar pure black. Light mode stays as it is. "
                    + "The change shows the next time you open comments.", String.valueOf(rows.get(comments).getSummary()));
        }
        Set<PatchFamily.Capability> withoutComments = EnumSet.allOf(PatchFamily.Capability.class);
        withoutComments.remove(PatchFamily.Capability.BLACK_COMMENTS);
        PatchFamily.capabilitiesForTests = withoutComments;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            SwitchPreference bar = (SwitchPreference) page.findPreference(Settings.BLACK_BOTTOM_BAR.key);
            assertNotNull(bar);
            assertTrue(bar.isEnabled());
            assertEquals("In dark mode, paints the bottom bar pure black to match the page, which also saves a little battery on "
                    + "OLED screens. Light mode stays as it is. The change shows the next time the bar redraws.", String.valueOf(bar.getSummary()));
        }
        // Search's other words for the bar name the two sheets as well, so a build without the bar still finds them.
        Map<String, String> words = SettingsNavigation.localizedSearchAliases();
        assertNotNull(words.get(Settings.BLACK_BOTTOM_BAR.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_GESTURE_STRIP.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_COMMENTS.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_PIN_MENU.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_SAVE_SHEET.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_SHEETS.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_BOARDS.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_TOASTS.key));
        assertEquals(words.get(Settings.BLACK_BOTTOM_BAR.key), words.get(Settings.BLACK_BUTTONS.key));
    }

    /** The black surfaces, each with the switch that's its own. */
    private static Map<PatchFamily.Capability, BooleanSetting> blackSurfaceRows() {
        Map<PatchFamily.Capability, BooleanSetting> rows = new LinkedHashMap<>();
        rows.put(PatchFamily.Capability.BOTTOM_BAR, Settings.BLACK_BOTTOM_BAR);
        rows.put(PatchFamily.Capability.BLACK_COMMENTS, Settings.BLACK_COMMENTS);
        rows.put(PatchFamily.Capability.BLACK_PIN_MENU, Settings.BLACK_PIN_MENU);
        rows.put(PatchFamily.Capability.BLACK_SAVE_SHEET, Settings.BLACK_SAVE_SHEET);
        rows.put(PatchFamily.Capability.BLACK_SHEETS, Settings.BLACK_SHEETS);
        rows.put(PatchFamily.Capability.BLACK_BOARDS, Settings.BLACK_BOARDS);
        rows.put(PatchFamily.Capability.BLACK_TOASTS, Settings.BLACK_TOASTS);
        rows.put(PatchFamily.Capability.BLACK_BUTTONS, Settings.BLACK_BUTTONS);
        rows.put(PatchFamily.Capability.BLACK_SEARCH_GUIDES, Settings.BLACK_BUTTONS);
        rows.put(PatchFamily.Capability.BLACK_SETTINGS_CARD, Settings.BLACK_BUTTONS);
        rows.put(PatchFamily.Capability.BLACK_SEARCH_BUBBLES, Settings.BLACK_BUTTONS);
        rows.put(PatchFamily.Capability.TRANSPARENT_GESTURE_BAR, Settings.TRANSPARENT_GESTURE_BAR);
        rows.put(PatchFamily.Capability.TRANSPARENT_STATUS_BAR, Settings.TRANSPARENT_STATUS_BAR);
        return rows;
    }

    @Test
    public void thePausedCardSaysWhatStaysInForEveryReason() {
        for (HushPinterestPause.Reason why : HushPinterestPause.Reason.values()) {
            String summary = HushPinterestPreferenceFragment.pausedSummary(why, "com.pinterest");
            assertFalse(why + ": " + summary, UNPATCHED.matcher(summary).find());
            assertTrue(why + ": " + summary, summary.contains("what was set when you patched stays in"));
            // Debug logging is kept as saved while paused, so the card can't say every switch is off.
            assertTrue(why + ": " + summary, summary.contains("Every switch but Debug logging"));
        }

        // The marker counts only in the app's own files folder, and the card names that folder,
        // not the one above it a person finds first. The folder is isolated, so a right-to-left
        // sentence keeps the path in the order it was written.
        String pkg = RuntimeEnvironment.getApplication().getPackageName();
        assertTrue(HushPinterestPreferenceFragment.pausedSummary(HushPinterestPause.Reason.MARKER_FILE, pkg)
                .contains("in " + L10n.isolate("Android/data/" + pkg + "/files") + " paused HushPinterest"));

        PauseForTests.pause(HushPinterestPause.Reason.CRASH_LOOP);
        // A crash-loop pause comes from safe mode, which stays on for the next start too. The card
        // reads that to say whether the next start still runs paused.
        BaseSettings.SAFE_MODE.save(true);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Preference card = rowsOf(controller).get(0);
            assertEquals("HushPinterest is paused", String.valueOf(card.getTitle()));
            assertEquals(HushPinterestPreferenceFragment.pausedSummary(HushPinterestPause.Reason.CRASH_LOOP, pkg)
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
        String threads = app.hushpinterest.extension.shared.Utils.getAppVersionName();
        assertTrue("no Pinterest version to look for", threads != null && !threads.isEmpty());

        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            List<Preference> rows = rowsOf(controller);
            Preference card = rows.get(0);
            assertEquals("HushPinterest is on", String.valueOf(card.getTitle()));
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
     * Licenses. Open when the page went, on a rotation, Back or Pinterest closing, they outlived that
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
        CharSequence shown = HushPinterestPreferenceFragment.noticeForScreen(LicenseNotice.TEXT, Color.WHITE);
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
                "HushPinterest NOTICE", "Morphe: Project Name Restriction", "Trademarks", "Material Design icons")));
    }

    /** Download pins' network limits sit between its folder and history rows and start off. */
    @Test
    public void downloadNetworkLimitsFollowTheFolderRowAndStartOff() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int folder = indexOfKey(rows, "action_download_folder");
            assertTrue(folder >= 0);
            assertEquals(folder + 1, indexOfKey(rows, Settings.DOWNLOAD_UNMETERED_ONLY.key));
            assertEquals(folder + 2, indexOfKey(rows, Settings.DOWNLOAD_NO_ROAMING.key));
            assertEquals(folder + 3, indexOfKey(rows, "action_download_history"));
            SwitchPreference unmetered = (SwitchPreference) page.findPreference(Settings.DOWNLOAD_UNMETERED_ONLY.key);
            SwitchPreference roaming = (SwitchPreference) page.findPreference(Settings.DOWNLOAD_NO_ROAMING.key);
            assertFalse(unmetered.isChecked());
            assertFalse(roaming.isChecked());
            // Unmetered isn't the same as Wi-Fi, and the summary says so.
            assertTrue(String.valueOf(unmetered.getSummary()).contains("Metered Wi-Fi"));
            // Board folders is Download board's second switch, right under it, and starts off too.
            assertEquals(indexOfKey(rows, Settings.DOWNLOAD_BOARD.key) + 1, indexOfKey(rows, Settings.BOARD_FOLDERS.key));
            assertFalse(((SwitchPreference) page.findPreference(Settings.BOARD_FOLDERS.key)).isChecked());
            // Shuffle boards, its third, comes right after and starts off as well.
            assertEquals(indexOfKey(rows, Settings.BOARD_FOLDERS.key) + 1, indexOfKey(rows, Settings.SHUFFLE_BOARDS.key));
            assertFalse(((SwitchPreference) page.findPreference(Settings.SHUFFLE_BOARDS.key)).isChecked());
        }
    }

    /**
     * The row to Pinterest's own Gen AI interests sits under the AI switches, comes only with Hide
     * AI-labeled pins, and opens that page in this Pinterest, never a browser.
     */
    @Test
    public void pinterestsOwnAiSettingFollowsTheAiSwitchesAndOpensInPinterest() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            int row = indexOfKey(rows, "action_pinterest_ai_setting");
            assertEquals(indexOfKey(rows, Settings.BLUR_AI_PINS.key) + 1, row);
            Preference link = rows.get(row);
            assertTrue(String.valueOf(link.getSummary()), String.valueOf(link.getSummary()).contains("neither one catches every AI pin"));

            link.getOnPreferenceClickListener().onPreferenceClick(link);
            android.content.Intent opened = Shadows.shadowOf(controller.get()).getNextStartedActivity();
            assertNotNull("the row opened nothing", opened);
            assertEquals(android.content.Intent.ACTION_VIEW, opened.getAction());
            assertEquals("https://www.pinterest.com/homefeed/edit/gen_ai_topics", String.valueOf(opened.getData()));
            assertEquals(controller.get().getPackageName(), opened.getPackage());
        }

        PatchFamily.inBuildForTests = EnumSet.complementOf(EnumSet.of(PatchFamily.HIDE_AI_PINS));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            assertEquals(-1, indexOfKey(rowsOf(controller), "action_pinterest_ai_setting"));
        }
    }

    /**
     * Hide pins from people you've blocked (#65) follows Muted words, starts off and says how many
     * accounts it knows; the Forget row under it forgets them with a toast, the next tap brings them
     * back, and both rows count again. Neither row shows in a build without its hooks.
     */
    @Test
    public void blockedPeopleFollowsMutedWordsCountsWhoItKnowsAndForgetsWithUndo() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        BlockedPeopleForTests.clear();
        try {
            assertFalse(Settings.HIDE_BLOCKED_PEOPLE.get());
            Settings.HIDE_BLOCKED_PEOPLE.save(true);
            BlockedPeople.changed(null, "41", 1);
            BlockedPeople.changed(null, "42", 1);
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                HushPinterestPreferenceFragment page = pageOf(controller);
                List<Preference> rows = new ArrayList<>();
                collect(page.getPreferenceScreen(), rows);
                int toggle = indexOfKey(rows, Settings.HIDE_BLOCKED_PEOPLE.key);
                assertEquals(indexOfKey(rows, Settings.BLUR_MUTED_PINS.key) + 1, toggle);
                assertEquals(toggle + 2, indexOfKey(rows, "action_forget_blocked_people"));
                Preference blocked = rows.get(toggle);
                Preference forget = rows.get(toggle + 2);
                assertEquals("Hide pins from people you've blocked", String.valueOf(blocked.getTitle()));
                assertTrue(String.valueOf(blocked.getSummary()), String.valueOf(blocked.getSummary()).endsWith("\n\nKnows 2 blocked accounts."));
                assertEquals("Tap to forget the accounts it knows, so their pins can show again.", String.valueOf(forget.getSummary()));

                forget.getOnPreferenceClickListener().onPreferenceClick(forget);
                assertEquals("Forgot 2 blocked accounts.", ShadowToast.getTextOfLatestToast());
                assertEquals(0, BlockedPeople.remembered());
                assertEquals("Forgot 2 accounts. Tap again to bring them back.", String.valueOf(forget.getSummary()));
                assertTrue(String.valueOf(blocked.getSummary()), String.valueOf(blocked.getSummary()).endsWith("\n\nKnows no blocked accounts yet."));

                forget.getOnPreferenceClickListener().onPreferenceClick(forget);
                assertEquals("Brought back 2 blocked accounts.", ShadowToast.getTextOfLatestToast());
                assertEquals(2, BlockedPeople.remembered());
                assertEquals("Tap to forget the accounts it knows, so their pins can show again.", String.valueOf(forget.getSummary()));
                assertTrue(String.valueOf(blocked.getSummary()), String.valueOf(blocked.getSummary()).endsWith("\n\nKnows 2 blocked accounts."));
            }

            PatchFamily.capabilitiesForTests = EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.FEED_BLOCKED_PEOPLE));
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                List<Preference> rows = rowsOf(controller);
                assertEquals(-1, indexOfKey(rows, Settings.HIDE_BLOCKED_PEOPLE.key));
                assertEquals(-1, indexOfKey(rows, "action_forget_blocked_people"));
                assertEquals(-1, indexOfKey(rows, Settings.BLUR_BLOCKED_PINS.key));
                assertTrue(indexOfKey(rows, "action_muted_words") >= 0);
                assertEquals(indexOfKey(rows, "action_muted_words") + 1, indexOfKey(rows, Settings.BLUR_MUTED_PINS.key));
            }
        } finally {
            Settings.HIDE_BLOCKED_PEOPLE.resetToDefault();
            BlockedPeopleForTests.clear();
        }
    }

    /**
     * Open boards on All saves follows the blocked people rows in Feed, starts off, and shows only
     * where its hook went in. The rows above it stay either way.
     */
    @Test
    public void boardsOpenOnAllSavesFollowsBlockedPeopleOnlyWhereItsHookWentIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            List<Preference> rows = new ArrayList<>();
            collect(page.getPreferenceScreen(), rows);
            SwitchPreference boards = (SwitchPreference) page.findPreference(Settings.BOARDS_OPEN_ON_SAVES.key);
            assertEquals("Open boards on All saves", String.valueOf(boards.getTitle()));
            assertFalse("Open boards on All saves starts off", boards.isChecked());
            assertEquals(indexOfKey(rows, "action_forget_blocked_people") + 1, indexOfKey(rows, Settings.BOARDS_OPEN_ON_SAVES.key));
        }
        PatchFamily.capabilitiesForTests = EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.BOARDS_OPEN_ON_SAVES));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.BOARDS_OPEN_ON_SAVES.key));
            assertNotNull(page.findPreference(Settings.HIDE_BLOCKED_PEOPLE.key));
        }
        PatchFamily.inBuildForTests = EnumSet.complementOf(EnumSet.of(PatchFamily.FILTER_FEED));
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushPinterestPreferenceFragment page = pageOf(controller);
            assertNull(page.findPreference(Settings.BOARDS_OPEN_ON_SAVES.key));
        }
    }

    private static int indexOfKey(List<Preference> rows, String key) {
        for (int i = 0; i < rows.size(); i++) {
            if (key.equals(rows.get(i).getKey())) return i;
        }
        return -1;
    }

    private static HushPinterestPreferenceFragment pageOf(ActivityController<Activity> controller) {
        HushPinterestPreferenceFragment fragment = new HushPinterestPreferenceFragment();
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
    private static List<String> sections(HushPinterestPreferenceFragment page) {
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
