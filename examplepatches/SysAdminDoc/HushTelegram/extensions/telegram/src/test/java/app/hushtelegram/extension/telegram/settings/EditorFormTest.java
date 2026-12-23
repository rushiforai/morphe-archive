/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.preference.Preference;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.telegram.misc.LinkPreviewRules;

/** What was typed in a settings editor outlasts a stray tap beside it and one Back too many. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 30, 33, 36})
public class EditorFormTest {
    private static final String ASKED = "Go back again to drop your changes.";

    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    @After public void forgetToasts() {
        ShadowToast.reset();
    }

    @Test public void aTapBesideAnEditorLeavesItOpen() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = LinkPreviewRulesEditor.open(activity.get(), new Preference(activity.get()));
            tapBeside(dialog);
            assertTrue("nothing typed yet", dialog.isShowing());
            field(dialog).setText("example.com -> example.org");
            tapBeside(dialog);
            assertTrue("with a rule typed", dialog.isShowing());
            assertNull("and it says nothing", ShadowToast.getTextOfLatestToast());
            dialog.dismiss();
        }
    }

    @Test public void backAsksOnceBeforeDroppingWhatWasTyped() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = LinkPreviewRulesEditor.open(activity.get(), new Preference(activity.get()));
            field(dialog).setText("example.com -> example.org");
            back(dialog);
            assertTrue(dialog.isShowing());
            assertEquals(ASKED, ShadowToast.getTextOfLatestToast());
            assertEquals("example.com -> example.org", field(dialog).getText().toString());

            // Typing on is a change of mind, so the next Back asks again.
            ShadowToast.reset();
            field(dialog).append("\nx.com -> fixupx.com");
            back(dialog);
            assertTrue(dialog.isShowing());
            assertEquals(ASKED, ShadowToast.getTextOfLatestToast());

            back(dialog);
            assertFalse(dialog.isShowing());
            assertEquals("nothing was saved", LinkPreviewRules.DEFAULT_RULES, LinkPreviewRules.saved().text());
        }
    }

    @Test public void backClosesAnUnchangedEditorAndCancelClosesAnyAtOnce() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog same = LinkPreviewRulesEditor.open(activity.get(), new Preference(activity.get()));
            String opened = field(same).getText().toString();
            field(same).setText("example.com -> example.org");
            field(same).setText(opened);
            back(same);
            assertFalse("typed and put back", same.isShowing());

            AlertDialog changed = LinkPreviewRulesEditor.open(activity.get(), new Preference(activity.get()));
            field(changed).setText("example.com -> example.org");
            changed.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertFalse(changed.isShowing());
            assertNull(ShadowToast.getTextOfLatestToast());
        }
    }

    @Test public void aReplacementListOutlastsATapBesideItAndOneBack() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = TextReplacementsEditor.open(activity.get(), new Preference(activity.get()));
            field(dialog).setText("omw -> On my way");
            tapBeside(dialog);
            assertTrue(dialog.isShowing());
            back(dialog);
            assertTrue(dialog.isShowing());
            assertEquals(ASKED, ShadowToast.getTextOfLatestToast());
            back(dialog);
            assertFalse(dialog.isShowing());
            assertEquals("nothing was saved", "", Settings.TEXT_REPLACEMENT_LIST.savedValue());
        }
    }

    @Test public void aMessageTriedAgainstTheFiltersIsNothingToKeep() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = FilterEditor.open(activity.get(), new Preference(activity.get()), Settings.MESSAGE_FILTERS_GROUPS, "Filters");
            ((EditText) dialog.findViewById(android.R.id.input)).setText("a message to try");
            back(dialog);
            assertFalse(dialog.isShowing());

            AlertDialog typed = FilterEditor.open(activity.get(), new Preference(activity.get()), Settings.MESSAGE_FILTERS_GROUPS, "Filters");
            field(typed).setText("crypto");
            back(typed);
            assertTrue(typed.isShowing());
            typed.dismiss();
        }
    }

    @Test public void everyFieldOfAServiceCounts() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup()) {
            for (int id : new int[]{android.R.id.text1, android.R.id.text2, android.R.id.summary, android.R.id.edit}) {
                AlertDialog dialog = TranslateServiceEditor.open(activity.get(), new Preference(activity.get()));
                ((EditText) dialog.findViewById(id)).setText("typed");
                back(dialog);
                assertTrue("field " + id, dialog.isShowing());
                back(dialog);
                assertFalse("field " + id, dialog.isShowing());
            }
        }
    }

    @Test public void aLanguageNobodyHasLeavesALineInTheListsPlace() {
        try (ActivityController<Activity> activity = Robolectric.buildActivity(Activity.class).setup()) {
            AlertDialog dialog = TranslateTargetPicker.openInChat(activity.get(), () -> { });
            View decor = dialog.getWindow().getDecorView();
            EditText search = decor.findViewWithTag(TranslateTargetPicker.SEARCH);
            ListView list = decor.findViewWithTag(TranslateTargetPicker.LIST);
            View none = decor.findViewWithTag(TranslateTargetPicker.NONE);
            assertEquals(View.GONE, none.getVisibility());
            search.setText("qqqqq");
            assertEquals(View.VISIBLE, none.getVisibility());
            assertEquals(View.GONE, list.getVisibility());
            search.setText("persian");
            assertEquals(View.GONE, none.getVisibility());
            assertEquals(View.VISIBLE, list.getVisibility());
            dialog.dismiss();
        }
    }

    private static EditText field(AlertDialog dialog) {
        return dialog.findViewById(android.R.id.edit);
    }

    private static void back(AlertDialog dialog) {
        dialog.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
        KeyEvent up = new KeyEvent(0, 0, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK, 0, 0, 0, 0, KeyEvent.FLAG_TRACKING);
        dialog.dispatchKeyEvent(up);
        ShadowLooper.idleMainLooper();
    }

    /** What the window hands a dialog for a finger down and up outside it. */
    private static void tapBeside(AlertDialog dialog) {
        for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
            MotionEvent event = MotionEvent.obtain(0, 0, action, -500, -500, 0);
            dialog.onTouchEvent(event);
            event.recycle();
        }
        ShadowLooper.idleMainLooper();
    }
}
