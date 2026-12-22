package app.hushtumblr.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.preference.SwitchPreference;
import android.text.Spanned;
import android.text.style.BulletSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.tumblr.settings.HushTumblrPreferenceFragment;

/**
 * A switch whose setting asks for confirmation. The row writes its change to the preferences
 * file before the question is asked, so Cancel has to take it back out of the file too, and OK has
 * to record it as the setting's own saved edit.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class ConfirmationDialogTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> controller;
    private BooleanSetting setting;
    private SwitchPreference row;

    @Before public void open() {
        setting = new BooleanSetting("confirmed_switch_" + System.nanoTime(), false, false, "confirmed_switch_message");
        controller = Robolectric.buildActivity(Activity.class).setup();
        HushTumblrPreferenceFragment page = new HushTumblrPreferenceFragment();
        controller.get().getFragmentManager().beginTransaction().add(android.R.id.content, page).commitNow();
        row = new SwitchPreference(controller.get());
        row.setKey(setting.key);
        page.getPreferenceScreen().addPreference(row);
        ShadowDialog.reset();
    }

    @After public void close() {
        ShadowLooper.idleMainLooper();
        controller.close();
        Setting.preferences.preferences.edit().remove(setting.key).commit();
    }

    @Test public void cancelTakesTheChangeBackOutOfTheFile() {
        long revision = setting.savedWriteRevision();
        row.setChecked(true);
        ShadowLooper.idleMainLooper();
        click(android.R.string.cancel);

        assertFalse(row.isChecked());
        assertFalse(setting.savedValue());
        assertFalse("Cancel left the change in the file for the next start",
                Setting.preferences.preferences.contains(setting.key));
        assertFalse(setting.persistedValue());
        assertEquals(revision, setting.savedWriteRevision());
    }

    @Test public void okRecordsTheChangeAsTheSettingsSavedEdit() {
        long revision = setting.savedWriteRevision();
        row.setChecked(true);
        ShadowLooper.idleMainLooper();
        click(android.R.string.ok);

        assertTrue(row.isChecked());
        assertTrue(setting.savedValue());
        assertTrue(setting.persistedValue());
        assertEquals(revision + 1, setting.savedWriteRevision());
        assertTrue(setting.isSavedPreferenceUnchanged());
    }

    @Test public void bulletPointsFormatIntoSpansWithoutAlteringPlainText() {
        assertEquals("plain message", AbstractPreferenceFragment.formatIntoBulletPoints("plain message"));
        CharSequence formatted = AbstractPreferenceFragment.formatIntoBulletPoints("• First\n• Second");
        assertTrue(formatted instanceof Spanned);
        assertEquals("First\nSecond", formatted.toString());
        BulletSpan[] spans = ((Spanned) formatted).getSpans(0, formatted.length(), BulletSpan.class);
        assertEquals(2, spans.length);
    }

    private void click(int textId) {
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("the change asked no question", dialog);
        Button button = find(dialog.getWindow().getDecorView(), controller.get().getString(textId));
        assertNotNull("no button reads " + controller.get().getString(textId), button);
        button.performClick();
        ShadowLooper.idleMainLooper();
    }

    private static Button find(View view, String text) {
        if (view instanceof Button && text.contentEquals(((Button) view).getText())) return (Button) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = find(group.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
