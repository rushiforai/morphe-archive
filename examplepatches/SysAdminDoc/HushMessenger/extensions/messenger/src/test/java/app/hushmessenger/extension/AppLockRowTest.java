package app.hushmessenger.extension;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

/** #256: the App tab's App lock row opens Messenger's own App lock page, the one its Privacy and safety row opens. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class AppLockRowTest {
    /** Messenger's page, written out here so the test reads the stock name, not the extension's copy of it. */
    private static final String STOCK_PAGE = "com.facebook.messaging.authapplock.setting.AuthAppLockPreferenceActivity";

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
    }

    private static ComponentName stockPage() {
        Application app = RuntimeEnvironment.getApplication();
        ComponentName page = new ComponentName(app.getPackageName(), STOCK_PAGE);
        Shadows.shadowOf(app.getPackageManager()).addActivityIfNotPresent(page);
        return page;
    }

    @Test public void theRowOpensMessengersOwnAppLockPageAndLeavesSettingsOpen() {
        ComponentName page = stockPage();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("tab_app").performClick();
            View row = root.findViewWithTag("app_lock");
            assertNotNull("App lock row on the App tab", row);
            assertTrue(row.isEnabled());
            assertTrue(row.isClickable());
            assertEquals("App lock. Opens Messenger's own App lock page, so you can turn the lock on or off even when"
                + " Privacy and safety doesn't show it.", row.getContentDescription().toString());
            // Just above Log out, with the other rows that leave for a Messenger screen.
            ViewGroup tab = (ViewGroup) row.getParent();
            assertEquals(tab.indexOfChild(root.findViewWithTag("log_out")) - 1, tab.indexOfChild(row));
            row.performClick();
            Intent opened = Shadows.shadowOf(screen.get()).getNextStartedActivity();
            assertEquals(page, opened.getComponent());
            // Messenger's own row sends no action, data or extras, and the page reads none.
            assertNull(opened.getAction());
            assertNull(opened.getData());
            assertNull(opened.getExtras());
            assertFalse("Back from the page lands on settings again", screen.get().isFinishing());
            assertNull(ShadowToast.getTextOfLatestToast());
        }
    }

    @Test public void aBuildWithoutThePageShowsTheRowDimmedWithWhereToLookInstead() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("tab_app").performClick();
            ViewGroup row = root.findViewWithTag("app_lock");
            assertNotNull(row);
            assertFalse(row.isEnabled());
            assertFalse(row.isClickable());
            String where = "Messenger's App lock page wasn't found in this build. Look under Privacy and safety in Messenger's settings.";
            assertEquals(where, ((TextView) row.getChildAt(1)).getText().toString());
            assertEquals("App lock. " + where, row.getContentDescription().toString());
            row.performClick();
            assertNull(Shadows.shadowOf(screen.get()).getNextStartedActivity());
        }
    }

    @Test public void aRefusedLaunchKeepsSettingsOpenAndSaysSo() throws Exception {
        stockPage();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("tab_app").performClick();
            Runnable undo = SupportRowTest.denyLaunches(screen.get());
            try {
                root.findViewWithTag("app_lock").performClick();
            } finally {
                undo.run();
            }
            assertEquals("Messenger's App lock page didn't open", ShadowToast.getTextOfLatestToast());
            assertFalse(screen.get().isFinishing());
        }
    }
}
