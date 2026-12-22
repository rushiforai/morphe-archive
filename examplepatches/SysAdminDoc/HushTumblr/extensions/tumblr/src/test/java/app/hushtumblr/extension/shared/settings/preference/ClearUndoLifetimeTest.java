package app.hushtumblr.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Fragment;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.DiagnosticCategory;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.HushTumblrPreferenceFragment;

/**
 * The clear row's way back lasts while settings are open. It kept up to 250,000 characters of
 * cleared events for the rest of the process, and the next visit to settings still offered them.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class ClearUndoLifetimeTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> controller;

    @Before public void openSettingsAndClear() {
        emptyAndForget();
        controller = Robolectric.buildActivity(Activity.class).setup();
        controller.get().getFragmentManager().beginTransaction()
                .add(android.R.id.content, new HushTumblrPreferenceFragment()).commitNow();
        LogBufferManager.appendEvent(DiagnosticCategory.OTHER, "BeforeClear", "INFO", "cleared event");
        LogBufferManager.clearLogBuffer();
        assertTrue(LogBufferManager.canUndoClear());
    }

    @After public void close() {
        ShadowLooper.idleMainLooper();
        controller.close();
        emptyAndForget();
    }

    @Test public void closingSettingsLetsGoOfWhatTheClearRemoved() {
        Fragment page = controller.get().getFragmentManager().findFragmentById(android.R.id.content);
        controller.get().getFragmentManager().beginTransaction().remove(page).commitNow();
        ShadowLooper.idleMainLooper();

        assertFalse(LogBufferManager.canUndoClear());
        assertEquals(LogBufferManager.UndoResult.NOTHING_TO_RESTORE, LogBufferManager.undoClear());
        assertFalse(LogBufferManager.buildExportText().contains("cleared event"));
    }

    @Test public void turningThePhoneKeepsTheWayBack() {
        controller.recreate();
        ShadowLooper.idleMainLooper();

        assertTrue(LogBufferManager.canUndoClear());
        assertEquals(LogBufferManager.UndoResult.RESTORED, LogBufferManager.undoClear());
        assertTrue(LogBufferManager.buildExportText().contains("cleared event"));
    }

    private static void emptyAndForget() {
        LogBufferManager.clearLogBuffer();
        LogBufferManager.forgetClear();
        HookStatus.clear();
    }
}
