package app.hushmessenger.extension;

import android.app.AlertDialog;
import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Looper;
import android.widget.TextView;
import com.facebook.messenger.neue.MainActivity;
import java.time.Duration;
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

/** #449: the note that says what the second Messenger icon is shows once over the chat list, and never with it hidden. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class SecondIconNoteTest {
    private Application app;
    private PackageManager packages;
    private ComponentName alias;

    @Before public void setUp() throws Exception {
        app = RuntimeEnvironment.getApplication();
        packages = app.getPackageManager();
        var info = packages.getPackageInfo(app.getPackageName(), PackageManager.GET_META_DATA | PackageManager.GET_PROVIDERS);
        info.versionName = "591.1.0.72.94";
        info.setLongVersionCode(348119500L);
        info.applicationInfo.metaData = new Bundle();
        info.applicationInfo.metaData.putBoolean("hush.feature.people", true);
        info.applicationInfo.metaData.putBoolean("hush.feature.menu_row", true);
        Shadows.shadowOf(packages).installPackage(info);
        alias = new ComponentName(app.getPackageName(), SettingsActivity.DRAWER_ALIAS);
        Shadows.shadowOf(packages).addActivityIfNotPresent(alias);
        // An ordinary install: PackageManager knows the settings screen, as it doesn't on Root Mount.
        Shadows.shadowOf(packages).addActivityIfNotPresent(new ComponentName(app.getPackageName(), SettingsActivity.class.getName()));
        Settings.initialize(app);
        Settings.preferences.edit().clear().commit();
        CrashGuard.resetForTests();
    }

    @After public void tearDown() {
        Settings.preferences.edit().clear().commit();
        CrashGuard.resetForTests();
    }

    private static void settle() {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(SecondIconNote.SETTLE_MS));
    }

    private static boolean seen() {
        return Settings.preferences.getBoolean(SecondIconNote.SEEN, false);
    }

    @Test public void showsOnceOverTheChatListWhenItHasTheFocusAndItsButtonOpensTheSwitch() {
        SecondIconNote.watch(app);
        try (var chats = Robolectric.buildActivity(MainActivity.class).setup()) {
            chats.windowFocusChanged(false);
            settle();
            assertNull("A dialog of Messenger's own holds the focus", ShadowDialog.getLatestDialog());
            assertFalse(seen());
            chats.windowFocusChanged(true);
            settle();
            AlertDialog note = (AlertDialog) ShadowDialog.getLatestDialog();
            assertNotNull("The focus came back, so the note shows", note);
            assertTrue(note.isShowing());
            assertTrue(seen());
            TextView message = note.findViewById(android.R.id.message);
            assertTrue(message.getText().toString().contains("Hide app drawer icon"));
            note.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Intent opened = Shadows.shadowOf(chats.get()).getNextStartedActivity();
            assertEquals(SettingsActivity.class.getName(), opened.getComponent().getClassName());
            assertEquals(SecondIconNote.PAGE, opened.getStringExtra(SettingsActivity.OPEN_EXTRA));
            try (var settings = Robolectric.buildActivity(SettingsActivity.class, opened).setup()) {
                assertTrue("The button lands on the switch", settings.get().getWindow().getDecorView().findViewWithTag("hide_drawer_icon").isShown());
            }
        }
        // The next start of Messenger.
        ShadowDialog.reset();
        SecondIconNote.watch(app);
        try (var chats = Robolectric.buildActivity(MainActivity.class).setup()) {
            chats.windowFocusChanged(true);
            settle();
            assertNull("Seen once, it never shows again", ShadowDialog.getLatestDialog());
        }
    }

    @Test public void neverShowsWithTheIconHiddenOrGoneAndWaitsOutPauseAndSafeMode() {
        try (var chats = Robolectric.buildActivity(MainActivity.class).setup()) {
            Settings.preferences.edit().putBoolean("paused", true).commit();
            assertFalse("Paused, the next chat list asks again", SecondIconNote.offer(chats.get()));
            Settings.preferences.edit().putBoolean("paused", false).putBoolean("safe_mode", true).commit();
            CrashGuard.resetForTests();
            CrashGuard.onProcessStart(app);
            assertFalse("Safe mode waits too", SecondIconNote.offer(chats.get()));
            CrashGuard.resetForTests();
            Settings.preferences.edit().remove("safe_mode").commit();
            assertNull(ShadowDialog.getLatestDialog());
            assertFalse(seen());

            packages.setComponentEnabledSetting(alias, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, 0);
            assertTrue("No drawer icon, nothing to explain", SecondIconNote.offer(chats.get()));
            assertFalse("A build that brings the icon back still explains it", seen());
            packages.setComponentEnabledSetting(alias, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, 0);

            Settings.preferences.edit().putBoolean("hide_drawer_icon", true).commit();
            assertTrue(SecondIconNote.offer(chats.get()));
            assertNull("Hidden already, so the switch has been found", ShadowDialog.getLatestDialog());
            assertTrue(seen());
            Settings.preferences.edit().putBoolean("hide_drawer_icon", false).commit();
            assertTrue(SecondIconNote.offer(chats.get()));
            assertNull(ShadowDialog.getLatestDialog());
        }
        // Not a choice: a backup leaves it out, so a new install restored from one explains its own icon once.
        assertNull(ChoiceCodec.value(SecondIconNote.SEEN));
        assertFalse(ChoiceCodec.encode(Settings.preferences, Settings.installed).contains(SecondIconNote.SEEN));
    }
}
