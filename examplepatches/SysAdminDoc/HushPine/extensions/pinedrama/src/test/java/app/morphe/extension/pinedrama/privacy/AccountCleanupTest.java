package app.morphe.extension.pinedrama.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Looper;
import android.preference.Preference;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;
import java.util.function.IntConsumer;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.SignedInUser;
import app.morphe.extension.pinedrama.privacy.AccountCleanupSources.Kind;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.End;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsPagesTest.PageActivity;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.pinedrama.settings.preference.PineDramaPreferenceFragment;
import app.morphe.extension.pinedrama.settings.preference.SettingsActionBanner;
import app.morphe.extension.pinedrama.settings.preference.SettingsMenuPreference;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivityManager;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.util.ReflectionHelpers;

/**
 * Remove all reposts, Clear Favorites and Remove all notifications (Hushfeed #332, #622) from the
 * tap to the count: a countdown with Cancel and no dialog, then the removal with its count and
 * Stop, then the count it reached, with PineDrama 48.3.4's services stood in by fakes named the
 * way its dex names them.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "w360dp-h800dp-night-mdpi")
@SuppressWarnings("deprecation")
public class AccountCleanupTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<PageActivity> controller;
    private Activity activity;
    private FrameLayout content;
    private ShadowLooper looper;
    private final List<Long> pauses = Collections.synchronizedList(new ArrayList<>());
    private IntConsumer duringPause = pause -> { };
    private final TimeZone zone = TimeZone.getDefault();
    private boolean ghostMode;

    /** When June 5, 6, 7 and 8 of 2025 began in New York, the zone the date range tests run in. */
    private static final long JUN_5 = 1_749_096_000L;
    private static final long JUN_6 = 1_749_182_400L;
    private static final long JUN_7 = 1_749_268_800L;
    private static final long JUN_8 = 1_749_355_200L;
    private static final String GOES_BY = "Reposts and notifications go by when they were made. Favorites go by "
            + "the video's post date, since PineDrama doesn't say when you saved one.";
    /**
     * The first page of your reposts, asked for the way the profile's Reposts tab asks for it on
     * your own profile, the only list that says when you reposted each video (Hushfeed #598).
     */
    private static final String REPOSTS_FIRST_PAGE = "getRepostVideoListMerged {user_id=7001, offset=0, count=20, "
            + "scene=0, carrier_type=[0,1], upvote_scene=" + FakePineDrama.OWN_REPOSTS_TAB
            + ", is_non_personalized=false, experiment_map={\"repost_tab_data_merge\":\"true\"}}";
    private static final String FAVORITES_FIRST_PAGE = "LJIIIZ {cursor=0, count=20}";

    @Before public void setUp() {
        ghostMode = SettingsStatus.ghostModeEnabled;
        controller = Robolectric.buildActivity(PageActivity.class).setup().visible();
        activity = controller.get();
        Utils.setContext(activity);
        content = new FrameLayout(activity);
        content.setTag(SettingsActionBanner.CONTENT_ROOT_TAG);
        activity.setContentView(content);
        looper = Shadows.shadowOf(Looper.getMainLooper());
        SignedInUser.idForTests = "7001";
        AccountCleanup.pacerForTests = new CleanupRunner.Pacer() {
            @Override public void pause(long ms) {
                pauses.add(ms);
                duringPause.accept(pauses.size());
            }

            @Override public void wake() {
            }
        };
        AccountCleanup.executorForTests = Runnable::run;
    }

    @After public void tearDown() {
        AccountCleanup.resetForTests();
        SignedInUser.idForTests = null;
        SettingsStatus.accountCleanupEnabled = false;
        SettingsStatus.ghostModeEnabled = ghostMode;
        Settings.ACCOUNT_CLEANUP_RANGE.resetToDefault();
        TimeZone.setDefault(zone);
        ReflectionHelpers.callStaticMethod(SettingsActionBanner.class, "dismissForTests");
        activity.finish();
    }

    private static void inNewYork() {
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
    }

    /** The running removal's box (Hushfeed #650), when it's on screen. */
    private static AlertDialog box() {
        android.app.Dialog latest = ShadowDialog.getLatestDialog();
        if (!(latest instanceof AlertDialog) || !latest.isShowing() || latest.getWindow() == null) return null;
        return latest.getWindow().getDecorView().findViewWithTag(CleanupBox.COUNT_TAG) != null
                ? (AlertDialog) latest : null;
    }

    private static TextView inBox(AlertDialog box, String tag) {
        return box.getWindow().getDecorView().findViewWithTag(tag);
    }

    /** The removal box's count or last word while the box shows, otherwise the settings banner's text. */
    private String shownText() {
        AlertDialog box = box();
        if (box != null) return inBox(box, CleanupBox.COUNT_TAG).getText().toString();
        View label = content.findViewWithTag("hushpine_settings_action_message");
        return label instanceof TextView ? ((TextView) label).getText().toString() : null;
    }

    /** The removal box's Cancel while it can be pressed, or the settings banner's button. */
    private TextView shownAction() {
        AlertDialog box = box();
        if (box != null) {
            Button cancel = box.getButton(DialogInterface.BUTTON_NEGATIVE);
            return cancel.getVisibility() == View.VISIBLE ? cancel : null;
        }
        return content.findViewWithTag("hushpine_settings_action_button");
    }

    /** The removal box's log, newest line first. */
    private static List<String> boxLog() {
        AlertDialog box = box();
        assertNotNull("no removal box on screen", box);
        TextView lines = inBox(box, CleanupBox.LOG_TAG);
        String text = lines.getText().toString();
        return text.isEmpty() ? List.of() : List.of(text.split("\n"));
    }

    private void countDown() {
        looper.idleFor(Duration.ofSeconds(AccountCleanup.COUNTDOWN_SECONDS));
        looper.idle();
    }

    private static String deleteRepost(String id) {
        return "deleteUpvote {item_id=" + id + ", carrier_type=0, repost_id=null, experiment_map=null}";
    }

    private static String removeFavorite(String id) {
        return "LJIIJ {aweme_id=" + id + ", action=0}";
    }

    @Test public void aTapCountsDownThenRemovesEveryRepostAndSaysHowMany() {
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(3);
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.REPOSTS);
        assertEquals("Removing all reposts in 5", shownText());
        assertEquals("Cancel", shownAction().getText().toString());
        assertTrue(AccountCleanup.running());
        looper.idleFor(Duration.ofSeconds(1));
        assertEquals("Removing all reposts in 4", shownText());
        assertEquals("nothing goes out during the countdown", List.of(), account.requests);

        looper.idleFor(Duration.ofSeconds(AccountCleanup.COUNTDOWN_SECONDS - 1));
        looper.idle();
        assertEquals("Done. 3 removed.", shownText());
        assertNull("the result has nothing to press", shownAction());
        assertFalse(AccountCleanup.running());
        assertEquals(List.of(), account.reposts);
        assertEquals(List.of(
                REPOSTS_FIRST_PAGE,
                deleteRepost("r0"),
                deleteRepost("r1"),
                deleteRepost("r2"),
                REPOSTS_FIRST_PAGE), account.requests);
        assertEquals("every request but the first waited", account.requests.size() - 1, pauses.size());
        // Hushfeed's pace, unchanged: 1.5 s plus up to 1.5 s more before each request.
        for (long pause : pauses) assertTrue(pause + " ms", pause >= 1_500 && pause < 3_000);
    }

    @Test public void favoritesStopAtPineDramasFirstRefusal() {
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(4);
        account.refuse = "f1";
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.FAVORITES);
        assertEquals("Clearing Favorites in 5", shownText());
        countDown();

        assertEquals("PineDrama refused. 1 removed.", shownText());
        assertEquals(List.of(FAVORITES_FIRST_PAGE, removeFavorite("f0"), removeFavorite("f1")), account.requests);
        assertEquals(List.of("f1", "f2", "f3"), account.favorites);
        assertEquals("a refused run doesn't go on to the unavailable ones", 0,
                account.requests.stream().filter(request -> request.startsWith("LIZ ")).count());
    }

    @Test public void clearFavoritesEndsByClearingTheUnavailableOnes() {
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(3).withUnavailableFavorites(2);
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.FAVORITES);
        countDown();

        assertEquals("Done. 3 removed.", shownText());
        assertEquals(List.of(), account.favorites);
        assertEquals("the saved videos deleted since are gone too", List.of(), account.unavailable);
        assertEquals(List.of(
                FAVORITES_FIRST_PAGE,
                removeFavorite("f0"),
                removeFavorite("f1"),
                removeFavorite("f2"),
                FAVORITES_FIRST_PAGE,
                "LIZ {cursor=0}"), account.requests);
        assertEquals("the last request waited like the rest", account.requests.size() - 1, pauses.size());
    }

    @Test public void aRefusedClearOfTheUnavailableOnesSaysSo() {
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(2).withUnavailableFavorites(1);
        account.refuseUnavailable = true;
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.FAVORITES);
        countDown();

        assertEquals("PineDrama refused. 2 removed.", shownText());
        assertEquals(List.of("u0"), account.unavailable);
    }

    @Test public void theRunShowsItsCountAndStopEndsIt() {
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(10);
        AccountCleanup.servicesForTests = account;
        List<String> seen = new ArrayList<>();
        // The third wait is before the third removal: read the box there and press its Cancel.
        duringPause = pause -> {
            if (pause != 3) return;
            seen.add(shownText());
            seen.add(shownAction().getText().toString());
            assertTrue(shownAction().performClick());
        };
        ShadowToast.reset();

        AccountCleanup.start(activity, Kind.FAVORITES);
        countDown();

        assertEquals(List.of("Favorites removed: 0", "Cancel"), seen);
        assertEquals("Cancel says so at once, with no dialog", "Cancelled", ShadowToast.getTextOfLatestToast());
        assertEquals("Stopped. 2 removed.", shownText());
        assertNull("the box stays with the result, with nothing left to cancel", shownAction());
        assertEquals(8, account.favorites.size());
        assertFalse(AccountCleanup.running());
    }

    @Test public void theRunsBoxKeepsALogNewestFirst() {
        inNewYork();
        FakePineDrama.Account account = new FakePineDrama.Account().withNotices(3, JUN_8 + 3_600);
        account.noticeDeleteAnswers.put("n1", "{\"status_code\":2001,\"status_msg\":\"can't delete\"}");
        AccountCleanup.servicesForTests = account;
        List<Runnable> later = new ArrayList<>();
        AccountCleanup.executorForTests = later::add;
        List<String> seen = new ArrayList<>();
        duringPause = pause -> {
            // Wait 3 comes before n2: by then one is gone and two were looked at.
            if (pause == 3) {
                looper.idle();
                seen.add(shownText());
                seen.add(inBox(box(), CleanupBox.DETAIL_TAG).getText().toString());
            }
        };

        AccountCleanup.start(activity, Kind.NOTIFICATIONS);
        countDown();
        assertEquals("Notifications removed: 0", shownText());
        later.get(0).run();
        looper.idle();

        assertEquals(List.of("Notifications removed: 1", "Checked: 2"), seen);
        assertEquals("Done. 2 removed, 1 skipped.", shownText());
        assertEquals("the log reads newest first, each with its date", List.of(
                "Removed: n2 (Jun 8, 2025)",
                "Skipped n1 (Jun 8, 2025): PineDrama refused it (code 2001)",
                "Removed: n0 (Jun 8, 2025)"), boxLog());
        assertEquals("the one PineDrama refused is still there", List.of("n1"), account.notices);
    }

    @Test public void theBoxDropsItsCloseHintOnceTheRunEndsAndHasNoEmptyLog() {
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(1);
        AccountCleanup.servicesForTests = account;
        List<Runnable> later = new ArrayList<>();
        AccountCleanup.executorForTests = later::add;
        List<Integer> whileRunning = new ArrayList<>();
        duringPause = pause -> {
            if (pause == 1) {
                looper.idle();
                AlertDialog box = box();
                assertNotNull("no removal box on screen", box);
                whileRunning.add(inBox(box, CleanupBox.HINT_TAG).getVisibility());
                whileRunning.add(((View) inBox(box, CleanupBox.LOG_TAG).getParent()).getVisibility());
            }
        };

        AccountCleanup.start(activity, Kind.REPOSTS);
        countDown();
        later.get(0).run();
        looper.idle();

        assertEquals("before the first repost: the hint, and no log area yet",
                List.of(View.VISIBLE, View.GONE), whileRunning);
        assertEquals("Done. 1 removed.", shownText());
        assertEquals(View.GONE, inBox(box(), CleanupBox.HINT_TAG).getVisibility());
        assertEquals(View.VISIBLE, ((View) inBox(box(), CleanupBox.LOG_TAG).getParent()).getVisibility());
    }

    @Test public void aTapOutsideTheBoxLeavesItAndCloseKeepsTheRunGoing() {
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(3);
        AccountCleanup.servicesForTests = account;
        List<Runnable> later = new ArrayList<>();
        AccountCleanup.executorForTests = later::add;

        AccountCleanup.start(activity, Kind.REPOSTS);
        countDown();
        AlertDialog shown = box();
        assertNotNull("the run shows its box", shown);
        assertFalse("a tap beside the box doesn't close it", Shadows.shadowOf(shown).isCancelableOnTouchOutside());
        assertEquals("Reposts removed: 0", shownText());

        assertTrue(shown.getButton(DialogInterface.BUTTON_POSITIVE).performClick());
        looper.idle();
        assertNull(box());
        assertTrue("closing the box doesn't stop the run", AccountCleanup.running());

        later.get(0).run();
        looper.idle();
        assertEquals(List.of(), account.reposts);
        assertEquals("with its box closed, the end is a notice", "Done. 3 removed.", shownText());
        assertNull(box());
    }

    @Test public void theCountUpdatesInPlaceWhileTheRunGoes() {
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(3);
        AccountCleanup.servicesForTests = account;
        List<Runnable> later = new ArrayList<>();
        AccountCleanup.executorForTests = later::add;

        AccountCleanup.start(activity, Kind.REPOSTS);
        countDown();
        assertEquals("Reposts removed: 0", shownText());
        assertNull("the countdown's banner gave way to the box",
                content.findViewWithTag("hushpine_settings_action_banner"));
        AlertDialog shown = box();
        TextView count = inBox(shown, CleanupBox.COUNT_TAG);

        // Run the removal by hand and let only its count updates through.
        duringPause = pause -> {
            if (pause == 3) {
                looper.idle();
                assertEquals("Reposts removed: 2", shownText());
                assertEquals("the count changed in place rather than a new box opening", shown, box());
                assertEquals(count, inBox(shown, CleanupBox.COUNT_TAG));
                assertEquals("Checked: 2", inBox(shown, CleanupBox.DETAIL_TAG).getText().toString());
            }
        };
        later.get(0).run();
        looper.idle();
        assertEquals("Done. 3 removed.", shownText());
    }

    @Test public void cancelDuringTheCountdownSendsNothing() {
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(3);
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.FAVORITES);
        looper.idleFor(Duration.ofSeconds(2));
        assertEquals("Clearing Favorites in 3", shownText());
        assertTrue(shownAction().performClick());
        assertEquals("Cancelled", shownText());
        assertFalse(AccountCleanup.running());

        looper.idleFor(Duration.ofSeconds(10));
        assertEquals(List.of(), account.requests);
        assertEquals(3, account.favorites.size());

        AccountCleanup.start(activity, Kind.FAVORITES);
        assertEquals("a cancelled countdown leaves the way clear", "Clearing Favorites in 5", shownText());
    }

    @Test public void aCountdownOutOfSightNeverStarts() {
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(3);
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.REPOSTS);
        // A tap on the banner's body takes it down.
        assertTrue(content.findViewWithTag("hushpine_settings_action_banner").performClick());
        countDown();
        assertEquals(List.of(), account.requests);
        assertFalse(AccountCleanup.running());

        AccountCleanup.start(activity, Kind.REPOSTS);
        SettingsActionBanner.showNotice(activity, "Something else");
        countDown();
        assertEquals("a banner that replaced the countdown stopped it", List.of(), account.requests);
        assertFalse(AccountCleanup.running());

        AccountCleanup.start(activity, Kind.REPOSTS);
        looper.idleFor(Duration.ofSeconds(1));
        activity.finish();
        countDown();
        assertEquals("closing settings stopped it", List.of(), account.requests);
        assertFalse(AccountCleanup.running());
        assertEquals(3, account.reposts.size());
    }

    @Test public void onlyOneRemovalRunsAtATime() {
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(3).withFavorites(3);
        AccountCleanup.servicesForTests = account;
        List<Runnable> later = new ArrayList<>();
        AccountCleanup.executorForTests = later::add;

        AccountCleanup.start(activity, Kind.REPOSTS);
        AccountCleanup.start(activity, Kind.FAVORITES);
        assertEquals("a second tap during the countdown changes nothing",
                "Removing all reposts in 5", shownText());
        countDown();
        assertEquals(1, later.size());

        // A tap on another removal while one runs brings back the running one's box.
        assertTrue(box().getButton(DialogInterface.BUTTON_POSITIVE).performClick());
        looper.idle();
        assertNull(box());
        AccountCleanup.start(activity, Kind.FAVORITES);
        assertEquals("Reposts removed: 0", shownText());
        assertEquals("Cancel", shownAction().getText().toString());
        assertTrue(shownAction().performClick());
        later.get(0).run();
        looper.idle();
        assertEquals("Stopped. 0 removed.", shownText());
        assertEquals("nothing went out after Cancel", List.of(), account.requests);
        assertEquals(1, later.size());
    }

    @Test public void signedOutNothingStarts() {
        SignedInUser.idForTests = "";
        AccountCleanup.servicesForTests = new FakePineDrama.Account().withReposts(3);
        AccountCleanup.start(activity, Kind.REPOSTS);
        assertEquals("Sign in to PineDrama first", shownText());
        assertFalse(AccountCleanup.running());
    }

    @Test public void switchingAccountsMidRunStopsIt() {
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(5);
        AccountCleanup.servicesForTests = account;
        duringPause = pause -> {
            if (pause == 2) SignedInUser.idForTests = "9999";
        };
        AccountCleanup.start(activity, Kind.FAVORITES);
        countDown();
        assertEquals("Stopped. 1 removed.", shownText());
        assertEquals(4, account.favorites.size());
    }

    @Test public void signingOutBeforeTheFirstRemovalSaysToSignIn() {
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(5);
        AccountCleanup.servicesForTests = account;
        duringPause = pause -> SignedInUser.idForTests = "";
        AccountCleanup.start(activity, Kind.REPOSTS);
        countDown();
        assertEquals("Sign in to PineDrama first", shownText());
        assertEquals(5, account.reposts.size());
    }

    @Test public void anUnpatchedBuildSaysSoForEachKind() {
        for (Kind kind : Kind.values()) {
            AccountCleanup.start(activity, kind);
            countDown();
            assertEquals(kind.name(), "Not available on this PineDrama version", shownText());
            assertFalse(AccountCleanup.running());
        }
    }

    @Test public void everyEndHasItsOwnWords() {
        assertEquals("Nothing to remove", AccountCleanup.endText(activity, End.DONE, 0));
        assertEquals("Done. 12 removed.", AccountCleanup.endText(activity, End.DONE, 12));
        assertEquals("Stopped. 3 removed.", AccountCleanup.endText(activity, End.STOPPED, 3));
        assertEquals("PineDrama refused. 3 removed.", AccountCleanup.endText(activity, End.REFUSED, 3));
        assertEquals("Network error. 0 removed.", AccountCleanup.endText(activity, End.NETWORK, 0));
        assertEquals("Not available on this PineDrama version", AccountCleanup.endText(activity, End.UNSUPPORTED, 4));
        assertEquals("Favorites removed: 7", AccountCleanup.progressText(activity, Kind.FAVORITES, 7));
        assertEquals("Reposts removed: 1", AccountCleanup.progressText(activity, Kind.REPOSTS, 1));
        assertEquals("Notifications removed: 9", AccountCleanup.progressText(activity, Kind.NOTIFICATIONS, 9));
        assertEquals("Clearing Favorites in 2", AccountCleanup.countdownText(activity, Kind.FAVORITES, 2));
        assertEquals("Removing all notifications in 3",
                AccountCleanup.countdownText(activity, Kind.NOTIFICATIONS, 3));
        assertEquals("Done. 12 removed, 2 skipped.", AccountCleanup.endText(activity, End.DONE, 12, 2));
        assertEquals("Done. 0 removed, 1 skipped.", AccountCleanup.endText(activity, End.DONE, 0, 1));
        assertEquals("Stopped. 3 removed, 1 skipped.", AccountCleanup.endText(activity, End.STOPPED, 3, 1));
        assertEquals("PineDrama refused. 3 removed, 4 skipped.", AccountCleanup.endText(activity, End.REFUSED, 3, 4));
        assertEquals("Network error. 0 removed, 5 skipped.", AccountCleanup.endText(activity, End.NETWORK, 0, 5));
        assertEquals("none skipped reads as before", "Done. 12 removed.", AccountCleanup.endText(activity, End.DONE, 12, 0));
        // Hushfeed #598: what a date range left for want of a time, on a line of its own.
        assertEquals("Done. 2 removed.\nSkipped 3 with no date", AccountCleanup.endText(activity, End.DONE, 2, 0, 3));
        assertEquals("Stopped. 1 removed, 1 skipped.\nSkipped one with no date",
                AccountCleanup.endText(activity, End.STOPPED, 1, 1, 1));
        assertEquals("none with no date reads as before", "Done. 2 removed.",
                AccountCleanup.endText(activity, End.DONE, 2, 0, 0));
    }

    @Test public void thePrivacyPageHasTheCleanupRowsOnlyWithThePatch() {
        SettingsStatus.ghostModeEnabled = true;
        assertEquals(List.of(), cleanupRows(privacyPage()));

        SettingsStatus.accountCleanupEnabled = true;
        SettingsMenuPreference privacy = privacyPage();
        List<Preference> rows = cleanupRows(privacy);
        assertEquals(3, rows.size());
        assertEquals("Remove all reposts", rows.get(0).getTitle().toString());
        assertEquals("Removes every repost from your account one after another.", rows.get(0).getSummary().toString());
        assertEquals("Clear Favorites", rows.get(1).getTitle().toString());
        assertEquals("Removes every video from Favorites one after another. A date range goes by the "
                + "video's post date.", rows.get(1).getSummary().toString());
        assertEquals("Remove all notifications", rows.get(2).getTitle().toString());
        assertEquals("Deletes every notification on your Activity page one after another.",
                rows.get(2).getSummary().toString());
        // The date range sits first under the heading, above the removals it applies to.
        int heading = indexOf(privacy, rows.get(0)) - 2;
        assertEquals("Clean up your account", privacy.getPreference(heading).getTitle().toString());
        assertEquals("Date range", privacy.getPreference(heading + 1).getTitle().toString());
        assertEquals("Everything\n" + GOES_BY, privacy.getPreference(heading + 1).getSummary().toString());

        // A tap starts the countdown, not a dialog.
        AccountCleanup.servicesForTests = new FakePineDrama.Account();
        Preference favorites = rows.get(1);
        assertTrue(favorites.getOnPreferenceClickListener().onPreferenceClick(favorites));
        assertEquals("Clearing Favorites in 5", shownText());
        assertNotNull(shownAction());
    }

    @Test public void removeAllNotificationsDeletesEveryNotificationOnTheActivityPage() {
        // Hushfeed #622: the Activity page's "All activity" list, read a page at a time and
        // deleted one by one with PineDrama's own delete, its id in the query.
        FakePineDrama.Account account = new FakePineDrama.Account().withNotices(23, JUN_8);
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.NOTIFICATIONS);
        assertEquals("Removing all notifications in 5", shownText());
        countDown();

        assertEquals("Done. 23 removed.", shownText());
        assertEquals(List.of(), account.notices);
        assertEquals("doGet /aweme/v1/notice/multi/ {group_list=[{\"count\":20,\"group\":602,\"is_mark_read\":0,"
                + "\"max_time\":0,\"min_time\":0}], scenario=0}", account.requests.get(0));
        assertEquals("doPost /aweme/v1/notice/del/ {} query {notice_id=n0}", account.requests.get(1));
        assertEquals(23, account.requests.stream().filter(request -> request.startsWith("doPost ")).count());
        assertEquals("every request but the first waited", account.requests.size() - 1, pauses.size());
    }

    @Test public void aNotificationPineDramaWontDeleteIsSkippedAndTheRestGo() {
        FakePineDrama.Account account = new FakePineDrama.Account().withNotices(23, JUN_8);
        account.noticeDeleteAnswers.put("n1", "{\"status_code\":2001,\"status_msg\":\"can't delete\"}");
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.NOTIFICATIONS);
        countDown();

        assertEquals("Done. 22 removed, 1 skipped.", shownText());
        assertEquals(List.of("n1"), account.notices);
    }

    @Test public void signingOutMidRunStopsTheNotificationsInsteadOfSkippingThem() {
        // Code 8 is PineDrama saying nobody is signed in, which is about the account, not the one
        // notification, so it ends the run rather than going past it.
        FakePineDrama.Account account = new FakePineDrama.Account().withNotices(5, JUN_8);
        account.noticeDeleteAnswers.put("n1", "{\"status_code\":8,\"status_msg\":\"login expired\"}");
        AccountCleanup.servicesForTests = account;

        AccountCleanup.start(activity, Kind.NOTIFICATIONS);
        countDown();

        assertEquals("PineDrama refused. 1 removed.", shownText());
        assertEquals(List.of("n1", "n2", "n3", "n4"), account.notices);
    }

    @Test public void aDateRangeDeletesOnlyTheNotificationsInIt() {
        // Older pages are asked for by the oldest time so far, past the ones a range leaves.
        inNewYork();
        FakePineDrama.Account account = new FakePineDrama.Account().withNotices(40, JUN_6 + 24 * 60);
        AccountCleanup.servicesForTests = account;
        Settings.ACCOUNT_CLEANUP_RANGE.save("older 2025-06-06");

        AccountCleanup.start(activity, Kind.NOTIFICATIONS);
        assertEquals("Removing notifications in 5\nOnly ones older than Jun 6, 2025", shownText());
        countDown();

        assertEquals("Done. 15 removed.", shownText());
        // n0 to n24 were made on Jun 6, from 12:24am down to midnight, so they stay. The whole
        // first page was theirs, so the second was asked for from n19's time.
        assertEquals(java.util.stream.IntStream.rangeClosed(0, 24).mapToObj(index -> "n" + index).toList(),
                account.notices);
        assertTrue(account.requests.stream().anyMatch(request -> request.startsWith("doGet ")
                && request.contains("\"max_time\":" + (JUN_6 + 5 * 60))));
    }

    @Test public void aDateRangeTakesTheRepostsYouMadeInItByWhenYouReposted() {
        // Hushfeed #598: only the reposts made from June 5 to June 7, both days included.
        inNewYork();
        FakePineDrama.Account account = new FakePineDrama.Account().withReposts(5);
        account.made.put("r0", JUN_5 - 1);
        account.made.put("r1", JUN_5);
        account.made.put("r3", JUN_8 - 1);
        account.made.put("r4", JUN_8);
        // r2 lists only another account's repost. Every video was posted inside the range, and
        // another account reposted each there too; neither is when you reposted it.
        for (String id : account.reposts) account.posted.put(id, JUN_6);
        AccountCleanup.servicesForTests = account;
        Settings.ACCOUNT_CLEANUP_RANGE.save("between 2025-06-05 2025-06-07");

        AccountCleanup.start(activity, Kind.REPOSTS);
        assertEquals("Removing reposts in 5\nOnly ones from Jun 5, 2025 to Jun 7, 2025", shownText());
        countDown();

        assertEquals("Done. 2 removed.\nSkipped one with no date", shownText());
        assertEquals(List.of("r0", "r2", "r4"), account.reposts);
        assertEquals(List.of(
                REPOSTS_FIRST_PAGE,
                deleteRepost("r1"),
                deleteRepost("r3"),
                REPOSTS_FIRST_PAGE), account.requests);
    }

    @Test public void favoritesGoByTheVideosPostDateAndTheEndOutOfSightIsAToastALine() {
        inNewYork();
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(5);
        account.posted.put("f0", JUN_5 - 1);
        // June 5 itself isn't older than June 5.
        account.posted.put("f1", JUN_5);
        account.posted.put("f3", 1_600_000_000L);
        account.posted.put("f4", JUN_8);
        // f2's video lists no post time.
        AccountCleanup.servicesForTests = account;
        List<Runnable> later = new ArrayList<>();
        AccountCleanup.executorForTests = later::add;
        Settings.ACCOUNT_CLEANUP_RANGE.save("older 2025-06-05");

        AccountCleanup.start(activity, Kind.FAVORITES);
        assertEquals("Removing Favorites in 5\nOnly videos posted before Jun 5, 2025", shownText());
        countDown();
        // Settings closed while it ran, its box with it, so the end can't be a banner: one toast
        // per line, since a toast cuts off what doesn't fit two lines.
        assertTrue(box().getButton(DialogInterface.BUTTON_POSITIVE).performClick());
        looper.idle();
        content.setTag(null);
        ShadowToast.reset();
        later.get(0).run();
        looper.idle();

        assertEquals(List.of("f1", "f2", "f4"), account.favorites);
        assertEquals(2, ShadowToast.shownToastCount());
        assertTrue(ShadowToast.showedToast("Done. 2 removed."));
        assertTrue(ShadowToast.showedToast("Skipped one with no date"));
        assertFalse("a range never sends the request that clears the unavailable ones",
                account.requests.stream().anyMatch(request -> request.startsWith("LIZ ")));
    }

    @Test public void aDateRangeLeavesTheUnavailableFavoritesAlone() {
        // Those have no post date to go by, so the request that clears them all isn't sent.
        inNewYork();
        FakePineDrama.Account account = new FakePineDrama.Account().withFavorites(3).withUnavailableFavorites(2);
        account.posted.put("f0", JUN_6 - 1);
        account.posted.put("f1", JUN_6);
        account.posted.put("f2", JUN_8);
        AccountCleanup.servicesForTests = account;
        Settings.ACCOUNT_CLEANUP_RANGE.save("newer 2025-06-05");

        AccountCleanup.start(activity, Kind.FAVORITES);
        assertEquals("Removing Favorites in 5\nOnly videos posted after Jun 5, 2025", shownText());
        countDown();

        assertEquals("Done. 2 removed.", shownText());
        assertEquals(List.of("f0"), account.favorites);
        assertEquals(List.of("u0", "u1"), account.unavailable);
        assertEquals(List.of(
                FAVORITES_FIRST_PAGE,
                removeFavorite("f1"),
                removeFavorite("f2"),
                FAVORITES_FIRST_PAGE), account.requests);
    }

    private static String idMadeAt(long seconds, int serial) {
        return Long.toUnsignedString((seconds << 32) | serial);
    }

    @Test public void anIdsTimeIsReadOnlyWhenItsBelievable() {
        assertEquals(JUN_5, AccountCleanupSources.idSeconds(idMadeAt(JUN_5, 42)));
        assertEquals(0L, AccountCleanupSources.idSeconds("c1"));
        assertEquals(0L, AccountCleanupSources.idSeconds(""));
        assertEquals(0L, AccountCleanupSources.idSeconds(null));
        assertEquals("a small number holds no time", 0L, AccountCleanupSources.idSeconds("12345"));
        assertEquals("a time to come is no time", 0L,
                AccountCleanupSources.idSeconds(idMadeAt(System.currentTimeMillis() / 1000L + 3 * 86_400L, 1)));
        assertEquals("too long for a number", 0L, AccountCleanupSources.idSeconds("99999999999999999999"));
    }

    @Test public void theBoxsLabelsAndLogLines() {
        assertEquals("\"two lines\"", CleanupBox.quoted("two\nlines"));
        String longer = new String(new char[70]).replace('\0', 'x');
        assertEquals("\"" + longer.substring(0, CleanupBox.LABEL_CHARACTERS) + "...\"", CleanupBox.quoted(longer));

        assertEquals("Removed: 7001", AccountCleanup.logLine(activity,
                CleanupRunner.Outcome.REMOVED, "7001", null, 0L, 0));
        assertEquals("Skipped \"hi\": PineDrama refused it", AccountCleanup.logLine(activity,
                CleanupRunner.Outcome.SKIPPED, "c1", "hi", 0L, 0));
        assertNull("one a range left for its date gets no line", AccountCleanup.logLine(activity,
                CleanupRunner.Outcome.OUTSIDE_RANGE, "c1", "hi", JUN_5, 0));
    }

    private static ActivityManager.RunningAppProcessInfo pineDramaAt(int importance) {
        ActivityManager.RunningAppProcessInfo process = new ActivityManager.RunningAppProcessInfo();
        process.pid = android.os.Process.myPid();
        process.uid = android.os.Process.myUid();
        process.processName = "com.ss.android.ttmd.video";
        process.importance = importance;
        return process;
    }

    @Test public void theRunWaitsWhilePineDramaIsInTheBackground() {
        // The network layer drops what it's asked to send once the app has been in the background
        // a minute, which ended a run with a network error after the phone went to the home
        // screen (Hushfeed #650).
        FakePineDrama.Account account = new FakePineDrama.Account().withNotices(3, JUN_8);
        AccountCleanup.servicesForTests = account;
        ShadowActivityManager manager = Shadows.shadowOf(activity.getSystemService(ActivityManager.class));
        boolean[] away = {false};
        account.dropping = () -> away[0];
        List<Integer> sentAway = new ArrayList<>();
        duringPause = pause -> {
            // Home before the second delete, back to PineDrama a few waits later.
            if (pause == 2) {
                away[0] = true;
                manager.setProcesses(List.of(pineDramaAt(ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED)));
            } else if (pause == 6) {
                sentAway.add(account.requests.size());
                away[0] = false;
                manager.setProcesses(List.of(pineDramaAt(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND)));
            }
        };
        try {
            AccountCleanup.start(activity, Kind.NOTIFICATIONS);
            countDown();

            assertEquals("Done. 3 removed.", shownText());
            assertEquals(List.of(), account.notices);
            assertEquals("nothing went out while PineDrama was away: the list read and one delete",
                    List.of(2), sentAway);
            assertEquals("waits 3 to 5 looked again a second apart", List.of(
                    CleanupRunner.AWAY_CHECK_MS, CleanupRunner.AWAY_CHECK_MS, CleanupRunner.AWAY_CHECK_MS),
                    pauses.subList(2, 5));
            assertTrue(boxLog().toString(), boxLog().contains("Paused while PineDrama wasn't on screen"));
        } finally {
            manager.setProcesses(List.of(pineDramaAt(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND)));
        }
    }

    @Test public void theDateRangeRowSetsTheRangeOnThePhonesCalendar() {
        inNewYork();
        SettingsStatus.accountCleanupEnabled = true;
        Preference range = row(privacyPage(), Settings.ACCOUNT_CLEANUP_RANGE.key);
        assertEquals("Everything\n" + GOES_BY, range.getSummary().toString());

        assertTrue(range.getOnPreferenceClickListener().onPreferenceClick(range));
        looper.idle();
        AlertDialog choices = (AlertDialog) ShadowDialog.getLatestDialog();
        ListView list = choices.getListView();
        assertEquals(4, list.getAdapter().getCount());
        assertEquals(List.of("Everything", "Older than a date", "Newer than a date", "Between two dates"),
                List.of(list.getAdapter().getItem(0).toString(), list.getAdapter().getItem(1).toString(),
                        list.getAdapter().getItem(2).toString(), list.getAdapter().getItem(3).toString()));
        assertEquals("the one set now is ticked", 0, list.getCheckedItemPosition());

        list.performItemClick(list.getAdapter().getView(3, null, list), 3, 3);
        looper.idle();
        assertFalse(choices.isShowing());
        DatePickerDialog first = (DatePickerDialog) ShadowDialog.getLatestDialog();
        first.updateDate(2025, 5, 7);
        assertTrue(first.getButton(DialogInterface.BUTTON_POSITIVE).performClick());
        looper.idle();
        assertEquals("nothing is saved before the last day", "", Settings.ACCOUNT_CLEANUP_RANGE.get());

        DatePickerDialog last = (DatePickerDialog) ShadowDialog.getLatestDialog();
        assertTrue(last != first);
        assertEquals("the last day can't be before the first", JUN_7 * 1000, last.getDatePicker().getMinDate());
        last.updateDate(2025, 5, 9);
        assertTrue(last.getButton(DialogInterface.BUTTON_POSITIVE).performClick());
        looper.idle();
        assertEquals("between 2025-06-07 2025-06-09", Settings.ACCOUNT_CLEANUP_RANGE.get());
        assertEquals("From Jun 7, 2025 to Jun 9, 2025\n" + GOES_BY, range.getSummary().toString());

        // Everything takes the range off.
        assertTrue(range.getOnPreferenceClickListener().onPreferenceClick(range));
        looper.idle();
        list = ((AlertDialog) ShadowDialog.getLatestDialog()).getListView();
        assertEquals(3, list.getCheckedItemPosition());
        list.performItemClick(list.getAdapter().getView(0, null, list), 0, 0);
        looper.idle();
        assertEquals("", Settings.ACCOUNT_CLEANUP_RANGE.get());
        assertEquals("Everything\n" + GOES_BY, range.getSummary().toString());
    }

    private static Preference row(SettingsMenuPreference group, String key) {
        for (int index = 0; index < group.getPreferenceCount(); index++) {
            Preference row = group.getPreference(index);
            if (key.equals(row.getKey())) return row;
        }
        throw new AssertionError("no row " + key);
    }

    private SettingsMenuPreference privacyPage() {
        FrameLayout container = new FrameLayout(activity);
        container.setId(View.generateViewId());
        content.removeAllViews();
        content.addView(container);
        PineDramaPreferenceFragment fragment = new PineDramaPreferenceFragment();
        Bundle arguments = new Bundle();
        arguments.putString("morphe_settings_section", "PRIVACY");
        fragment.setArguments(arguments);
        activity.getFragmentManager().beginTransaction().replace(container.getId(), fragment).commit();
        activity.getFragmentManager().executePendingTransactions();
        looper.idle();
        SettingsMenuPreference group = (SettingsMenuPreference) fragment.findPreference("section_privacy");
        assertNotNull("the main list has no Privacy category", group);
        return group;
    }

    private static List<Preference> cleanupRows(SettingsMenuPreference group) {
        List<Preference> rows = new ArrayList<>();
        for (int index = 0; index < group.getPreferenceCount(); index++) {
            Preference row = group.getPreference(index);
            String key = row.getKey();
            if (key != null && (key.equals("action_remove_reposts") || key.equals("action_clear_favorites")
                    || key.equals("action_remove_notifications"))) {
                rows.add(row);
            }
        }
        return rows;
    }

    private static int indexOf(SettingsMenuPreference group, Preference row) {
        for (int index = 0; index < group.getPreferenceCount(); index++) {
            if (group.getPreference(index) == row) return index;
        }
        return -1;
    }
}
