/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.preference.DialogPreference;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.RadioButton;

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
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowDownloadManager;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.util.ReflectionHelpers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import app.hushpinterest.extension.pinterest.actions.DownloadLedger;
import app.hushpinterest.extension.pinterest.actions.DownloadLedgerTest;
import app.hushpinterest.extension.pinterest.privacy.ActivityHistory;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * #48: a pin opened from a list in the settings goes back to that list. The real settings screen is
 * driven here, with a plain list standing in for the screens Pinterest keeps open in a tab.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi", shadows = DownloadLedgerTest.NativeDownloads.class)
@SuppressWarnings("deprecation")
public class HistoryReturnTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String LIKES = "action_like_comment_history";
    private static final String DOWNLOADS = "action_download_history";
    private static final String HOME = "home feed";
    private static final int COMMENTS_FILTER = 2;

    /** What Pinterest has open in the tab, the screen on top last. A pin's screen is "pin:" and its id. */
    private final List<Object> open = new ArrayList<>(Arrays.asList(HOME));
    private Application app;
    private ActivityController<Activity> controller;
    private Activity activity;

    @Before public void prepare() {
        app = RuntimeEnvironment.getApplication();
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PauseForTests.resume();
        ActivityHistory.clear(app);
        Settings.LIKE_COMMENT_HISTORY.save(true);
        HistoryReturn.hostForTests = new HistoryReturn.Host() {
            @Override public List<?> screens(Object manager) { return (List<?>) manager; }
            @Override public String pinOf(Object screen) {
                String name = String.valueOf(screen);
                return name.startsWith("pin:") ? name.substring(4) : null;
            }
        };
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        Utils.setActivity(activity);
    }

    @After public void restore() throws Exception {
        settle();
        controller.close();
        HistoryReturn.hostForTests = null;
        HistoryReturn.forget();
        SettingsEntry.onClosedByUser();
        Utils.setActivity(null);
        PatchFamily.inBuildForTests = null;
        PatchFamily.capabilitiesForTests = null;
        ActivityHistory.clear(app);
        Settings.LIKE_COMMENT_HISTORY.resetToDefault();
        Settings.DOWNLOAD_PINS.resetToDefault();
        String downloads = ReflectionHelpers.getStaticField(DownloadLedger.class, "STORE");
        app.getSharedPreferences(downloads, Context.MODE_PRIVATE).edit().clear().commit();
        app.getSharedPreferences(SettingsNavigation.VIEW_STORE, Context.MODE_PRIVATE).edit().clear().commit();
        PauseForTests.resume();
        HookStatus.snapshotAndClear();
    }

    @Test public void backFromThePinPutsTheListBackOnItsPageFilterAndRow() throws Exception {
        for (int i = 0; i < 40; i++) ActivityHistory.commentPosted(String.valueOf(1000 + i), "Comment " + i);
        ActivityHistory.likeSent(null, "5000", 1);
        AlertDialog list = openList("Privacy", LIKES);
        filter(list, COMMENTS_FILTER);
        rows(list).setSelectionFromTop(20, -7);
        settle();
        assertEquals("the list never scrolled, so this proves nothing", 20, rows(list).getFirstVisiblePosition());
        // Newest first, so row 22 is the comment on pin 1017.
        tap(list, 22);
        assertNull("the settings stayed over the pin", settings());

        open.add("pin:1017");
        back();
        AlertDialog again = shownList(LIKES);
        assertEquals("Privacy", page().navigation.route());
        assertEquals(COMMENTS_FILTER, checked(again));
        assertEquals(40, rows(again).getCount());
        assertEquals(20, rows(again).getFirstVisiblePosition());
        assertEquals(-7, rows(again).getChildAt(0).getTop() - rows(again).getListPaddingTop());

        // Closed by hand after that, the page under the list is a page like any other.
        again.dismiss();
        settle();
        assertTrue(page().navigation.back());
        assertEquals("", page().navigation.route());
    }

    @Test public void theListComesBackOnceAndOnlyForItsPin() throws Exception {
        openPinFromList();
        back();
        shownList(LIKES).dismiss();
        settings().closeForPinterest();
        settle();
        assertNull(settings());

        open.add("pin:123");
        back();
        assertNull("a second visit to the pin opened the list again", settings());
    }

    @Test public void theCommentsOverThePinAndPinsOpenedFromItGoFirst() throws Exception {
        openPinFromList();
        // Pinterest's comments name the pin too, and so may a second screen of the same pin.
        open.add("pin:123");
        back();
        assertNull("closing the comments left the pin", settings());
        open.add("pin:777");
        back();
        assertNull("closing another pin left the first one", settings());
        open.add("search");
        back();
        assertNull(settings());
        back();
        shownList(LIKES);
    }

    @Test public void goingSomewhereElseForgetsTheList() throws Exception {
        openPinFromList();
        // Another tab's screens, or the same tab cleared by a tap on its button.
        List<Object> elsewhere = new ArrayList<>(Arrays.asList("search", "pin:777"));
        HistoryReturn.closing(elsewhere);
        settle();
        assertNull(settings());
        back();
        assertNull("the list came back long after the person left it", settings());
    }

    @Test public void aPinLeftOpenForHalfAnHourGoesBackToPinterest() throws Exception {
        openPinFromList();
        ShadowSystemClock.advanceBy(Duration.ofMillis(HistoryReturn.KEPT_MS + 1));
        back();
        assertNull(settings());

        open.clear();
        open.add(HOME);
        openPinFromList();
        ShadowSystemClock.advanceBy(Duration.ofMillis(HistoryReturn.KEPT_MS - 60_000));
        back();
        shownList(LIKES);
    }

    @Test public void openingTheSettingsAnotherWayForgetsTheList() throws Exception {
        openPinFromList();
        assertTrue(SettingsEntry.open(activity));
        settle();
        assertEquals("", page().navigation.route());
        assertNull("the settings opened on the list", dialogOf(LIKES));
        settings().closeForPinterest();
        settle();
        back();
        assertNull(settings());
    }

    @Test public void aBuildWithoutTheBackHookOpensPinsAsBefore() throws Exception {
        EnumSet<PatchFamily.Capability> covered = EnumSet.allOf(PatchFamily.Capability.class);
        covered.remove(PatchFamily.Capability.HISTORY_RETURN);
        PatchFamily.capabilitiesForTests = covered;
        openPinFromList();
        back();
        assertNull(settings());
    }

    @Test public void aTabPinterestCannotListKeepsBackAsItWas() throws Exception {
        openPinFromList();
        HistoryReturn.closing(null);
        HistoryReturn.closing(new ArrayList<>());
        settle();
        assertNull(settings());
        // Nothing was popped, so the pin's own Back still counts.
        back();
        shownList(LIKES);
    }

    @Test public void aScreenThatThrowsNeverStopsBack() throws Exception {
        openPinFromList();
        HistoryReturn.Host working = HistoryReturn.hostForTests;
        HistoryReturn.hostForTests = new HistoryReturn.Host() {
            @Override public List<?> screens(Object manager) { throw new IllegalStateException("injected"); }
            @Override public String pinOf(Object screen) { return null; }
        };
        back();
        assertNull(settings());
        HistoryReturn.hostForTests = working;
        open.add("pin:123");
        back();
        assertNull("a failed hook tried again", settings());
    }

    @Test public void backFromADownloadedPinPutsTheDownloadListBack() throws Exception {
        Settings.DOWNLOAD_PINS.save(true);
        for (int i = 0; i < 30; i++) downloaded(String.valueOf(2000 + i));
        AlertDialog list = openList("Pin actions", DOWNLOADS);
        assertEquals(30, rows(list).getCount());
        rows(list).setSelectionFromTop(12, -5);
        settle();
        assertEquals("the list never scrolled, so this proves nothing", 12, rows(list).getFirstVisiblePosition());
        tap(list, 13);
        AlertDialog choice = ShadowAlertDialog.getLatestAlertDialog();
        assertEquals("a tap on a row threw the list back to its top", 12, rows(list).getFirstVisiblePosition());
        ListView choices = choice.getListView();
        int openPin = -1;
        for (int i = 0; i < choices.getCount(); i++) {
            if (String.valueOf(choices.getItemAtPosition(i)).contains("Open pin")) openPin = i;
        }
        assertTrue("no Open pin", openPin >= 0);
        String pin = null;
        for (int i = 0; i < 30 && pin == null; i++) {
            if (String.valueOf(rows(list).getItemAtPosition(13)).contains(String.valueOf(2000 + i))) pin = String.valueOf(2000 + i);
        }
        assertNotNull("the row doesn't name its pin", pin);
        tap(choices, openPin);
        assertNull("the settings stayed over the pin", settings());

        open.add("pin:" + pin);
        back();
        AlertDialog again = shownList(DOWNLOADS);
        assertEquals("Pin actions", page().navigation.route());
        assertEquals(30, rows(again).getCount());
        assertEquals(12, rows(again).getFirstVisiblePosition());
    }

    /** Opens pin 123 from the likes and comments, the way Pinterest shows it over the home feed. */
    private void openPinFromList() throws Exception {
        ActivityHistory.clear(app);
        ActivityHistory.commentPosted("123", "Love the tiles");
        tap(openList("Privacy", LIKES), 0);
        assertNull("the settings stayed over the pin", settings());
        open.add("pin:123");
    }

    /** Back in Pinterest: the hook runs, then the top screen goes. */
    private void back() throws Exception {
        HistoryReturn.closing(open);
        open.remove(open.size() - 1);
        settle();
    }

    private AlertDialog openList(String section, String row) throws Exception {
        assertTrue(SettingsEntry.open(activity));
        settle();
        page().navigation.navigate(section);
        settle();
        ListView list = page().getView().findViewById(android.R.id.list);
        for (int i = 0; i < list.getCount(); i++) {
            if (list.getItemAtPosition(i) == page().findPreference(row)) tap(list, i);
        }
        return shownList(row);
    }

    /** The settings screen over Pinterest, or null when none is up. */
    private SettingsDialog settings() {
        return (SettingsDialog) activity.getFragmentManager().findFragmentByTag(SettingsEntry.DIALOG_TAG);
    }

    private HushPinterestPreferenceFragment page() {
        assertNotNull("the settings aren't open", settings());
        return SettingsL10nTest.pageOf(settings());
    }

    private AlertDialog dialogOf(String row) {
        return (AlertDialog) ((DialogPreference) page().findPreference(row)).getDialog();
    }

    private AlertDialog shownList(String row) {
        AlertDialog list = dialogOf(row);
        assertNotNull("the list isn't open", list);
        assertTrue("the list isn't open", list.isShowing());
        return list;
    }

    private static ListView rows(AlertDialog list) { return list.findViewById(android.R.id.list); }

    private void tap(AlertDialog list, int position) throws Exception { tap(rows(list), position); }

    private void tap(ListView list, int position) throws Exception {
        View row = list.getAdapter().getView(position, null, list);
        assertTrue(list.performItemClick(row, position, list.getAdapter().getItemId(position)));
        settle();
    }

    private void filter(AlertDialog list, int index) throws Exception {
        for (RadioButton option : options(list)) if (Integer.valueOf(index).equals(option.getTag())) option.performClick();
        settle();
        assertEquals(index, checked(list));
    }

    private static int checked(AlertDialog list) {
        for (RadioButton option : options(list)) if (option.isChecked()) return (Integer) option.getTag();
        return -1;
    }

    private static List<RadioButton> options(AlertDialog list) {
        List<RadioButton> found = new ArrayList<>();
        collect(list.getWindow().getDecorView(), found);
        return found;
    }

    private static void collect(View view, List<RadioButton> found) {
        if (view instanceof RadioButton) found.add((RadioButton) view);
        if (!(view instanceof ViewGroup)) return;
        for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) collect(((ViewGroup) view).getChildAt(i), found);
    }

    private void downloaded(String pin) {
        DownloadManager manager = (DownloadManager) app.getSystemService(Context.DOWNLOAD_SERVICE);
        long id = manager.enqueue(new DownloadManager.Request(Uri.parse("https://i.pinimg.com/originals/pin.jpg"))
                .setMimeType("image/jpeg"));
        ShadowDownloadManager jobs = Shadow.extract(manager);
        ShadowDownloadManager.ShadowRequest request = Shadow.extract(jobs.getRequest(id));
        request.setStatus(DownloadManager.STATUS_SUCCESSFUL);
        assertTrue(DownloadLedger.record(app, id, pin));
    }

    /** Lists are read off the main thread, and the screen that shows one can start another read. */
    private static void settle() throws Exception {
        for (int i = 0; i < 2; i++) {
            Utils.awaitBackgroundTasksForTests();
            ShadowLooper.idleMainLooper();
        }
    }
}
