package app.hushmessenger.extension;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import static org.junit.Assert.*;

/** Other apps reach settings through the app drawer alias or SettingsEntry, and neither carries Messenger's own extras. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class SettingsEntryTest {
    private Application app;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
        // The app drawer entry as the patched manifest declares it: an alias of the settings screen.
        ActivityInfo info = new ActivityInfo();
        info.packageName = app.getPackageName();
        info.name = SettingsActivity.DRAWER_ALIAS;
        info.targetActivity = SettingsActivity.class.getName();
        info.applicationInfo = app.getApplicationInfo();
        info.exported = true;
        Shadows.shadowOf(app.getPackageManager()).addOrUpdateActivity(info);
    }

    @After public void closeDialogs() {
        android.app.Dialog dialog = ShadowDialog.getLatestDialog();
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
    }

    /** What another app can send: the drawer alias by name, with whatever extras it likes. */
    private Intent throughTheAlias() {
        return Intent.makeMainActivity(new ComponentName(app.getPackageName(), SettingsActivity.DRAWER_ALIAS));
    }

    private SharedPreferences sectionStore() {
        return app.getSharedPreferences(SettingsActivity.SECTIONS_STORE, 0);
    }

    private static View page(SettingsActivity screen) {
        return ((ViewGroup) screen.findViewById(android.R.id.content)).getChildAt(0);
    }

    @Test public void anOutsideLaunchCannotPickAScheduledMessageTarget() {
        Intent outside = throughTheAlias()
            .putExtra(ScheduledMessages.OPEN_EXTRA, "ONE_TO_ONE:200:100").putExtra(ScheduledMessages.NAME_EXTRA, "Ana");
        // The same extras from Messenger's own code open the sheet (ScheduledMessagesTest covers the sheet itself).
        assertTrue(SettingsEntry.fromInside(HostScreens.sheetIntentFor(app)));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, outside).setup()) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            SettingsActivity settings = screen.get();
            assertFalse(settings.onlyForTheSchedule());
            assertNull(settings.getIntent().getStringExtra(ScheduledMessages.OPEN_EXTRA));
            assertNull(settings.getIntent().getStringExtra(ScheduledMessages.NAME_EXTRA));
            assertNull(settings.scheduledMessages.openSheet());
            assertNull(ShadowDialog.getLatestDialog());
            assertEquals("Settings show as usual", View.VISIBLE, page(settings).getVisibility());
            // Still the drawer launch, so hiding the icon waits for this screen.
            assertTrue(DrawerIconWait.throughIcon(settings));
        }
    }

    @Test public void anOutsideLaunchCannotOpenTheMessageLog() {
        Intent outside = throughTheAlias().putExtra(MessageLogSheet.OPEN_EXTRA, true).putExtra(MessageLogSheet.THREAD_EXTRA, "t_ana");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, outside).setup()) {
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            SettingsActivity settings = screen.get();
            assertFalse(settings.onlyForTheLog());
            assertNull(settings.getIntent().getStringExtra(MessageLogSheet.THREAD_EXTRA));
            assertNull(ShadowDialog.getLatestDialog());
            assertEquals(View.VISIBLE, page(settings).getVisibility());
        }
    }

    @Test public void onlyARealSectionOpensOrReachesTheStore() {
        String huge = "a".repeat(100_000);
        for (String asked : new String[] {"no_such_section", huge, "Inbox", "inbox,privacy"}) {
            for (Intent launch : new Intent[] {throughTheAlias(), HostScreens.intentFor(app, HostScreens.SETTINGS)}) {
                OpenSections.only();
                try (var screen = Robolectric.buildActivity(SettingsActivity.class, launch.putExtra(SettingsActivity.OPEN_EXTRA, asked)).setup()) {
                    assertEquals(asked.length() > 40 ? "huge" : asked, "", sectionStore().getString(SettingsActivity.OPEN_SECTIONS, ""));
                    assertFalse(screen.get().getWindow().getDecorView().findViewWithTag("people").isShown());
                }
            }
        }
        for (Intent launch : new Intent[] {throughTheAlias(), HostScreens.intentFor(app, HostScreens.SETTINGS)}) {
            OpenSections.only();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class, launch.putExtra(SettingsActivity.OPEN_EXTRA, "inbox")).setup()) {
                assertTrue(screen.get().getWindow().getDecorView().findViewWithTag("people").isShown());
                assertEquals("inbox", sectionStore().getString(SettingsActivity.OPEN_SECTIONS, ""));
            }
        }
    }

    /** Older versions stored any section a launch named. What can't be one leaves the store on the next open. */
    @Test public void aStoreHoldingSomethingThatIsNoSectionIsCleanedUp() {
        OpenSections.only("inbox", "x".repeat(5_000), "Bad-Id", "privacy");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertEquals("inbox,privacy", sectionStore().getString(SettingsActivity.OPEN_SECTIONS, ""));
            assertTrue(screen.get().getWindow().getDecorView().findViewWithTag("people").isShown());
        }
    }

    @Test public void theEntryPassesOnOnlyThePageAndASection() {
        Intent outside = new Intent().setClassName(app, SettingsEntry.class.getName())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .putExtra(SettingsReopen.EXTRA, "app").putExtra(SettingsActivity.OPEN_EXTRA, "about")
            .putExtra(ScheduledMessages.OPEN_EXTRA, "ONE_TO_ONE:200:100").putExtra(ScheduledMessages.NAME_EXTRA, "Ana")
            .putExtra(MessageLogSheet.OPEN_EXTRA, true).putExtra(MessageLogSheet.THREAD_EXTRA, "t_ana");
        try (var entry = Robolectric.buildActivity(SettingsEntry.class, outside).setup()) {
            assertTrue(entry.get().isFinishing());
            Intent settings = Shadows.shadowOf(entry.get()).getNextStartedActivity();
            assertEquals(SettingsActivity.class.getName(), settings.getComponent().getClassName());
            assertEquals(java.util.Set.of(SettingsReopen.EXTRA, SettingsActivity.OPEN_EXTRA), settings.getExtras().keySet());
            assertEquals("app", settings.getStringExtra(SettingsReopen.EXTRA));
            assertEquals("about", settings.getStringExtra(SettingsActivity.OPEN_EXTRA));
            int fresh = Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK;
            assertEquals(fresh, settings.getFlags() & fresh);
            // And settings opened from it show the asked page and section, with no sheet over them.
            try (var screen = Robolectric.buildActivity(SettingsActivity.class, settings).setup()) {
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                SettingsActivity page = screen.get();
                assertFalse(page.onlyForTheLog());
                assertFalse(page.onlyForTheSchedule());
                assertNull(ShadowDialog.getLatestDialog());
                assertTrue(page.getWindow().getDecorView().findViewWithTag("app_page").isShown());
                assertEquals("about", sectionStore().getString(SettingsActivity.OPEN_SECTIONS, ""));
            }
        }
    }

    @Test public void theEntryDropsAPageOrSectionThatCanNeverBeOne() {
        Intent outside = new Intent().setClassName(app, SettingsEntry.class.getName())
            .putExtra(SettingsReopen.EXTRA, "anything").putExtra(SettingsActivity.OPEN_EXTRA, "y".repeat(SettingsEntry.MAX_SECTION + 1));
        try (var entry = Robolectric.buildActivity(SettingsEntry.class, outside).setup()) {
            Intent settings = Shadows.shadowOf(entry.get()).getNextStartedActivity();
            assertEquals("controls", settings.getStringExtra(SettingsReopen.EXTRA));
            assertFalse(settings.hasExtra(SettingsActivity.OPEN_EXTRA));
            // Without a clearing start it joins whatever settings task there is, as a launcher tap would.
            assertEquals(0, settings.getFlags() & Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }
    }
}
