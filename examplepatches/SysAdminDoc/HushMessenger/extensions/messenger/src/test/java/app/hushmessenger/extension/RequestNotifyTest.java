package app.hushmessenger.extension;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class RequestNotifyTest {
    /** Named like Messenger's thread folder enum on 591 (LX/1Cr): PENDING is Message requests, OTHER the filtered ones. */
    enum Folder { NONE, INBOX, PENDING, OTHER, ARCHIVED, SPAM, MARKETPLACE, RESTRICTED }

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        RequestNotify.resetForTests();
    }

    @After public void forgetErrors() {
        Settings.hookErrors.clear();
        RequestNotify.resetForTests();
    }

    @Test public void requestsComeThroughAsInboxOnlyWhileOnAndSpamStaysQuiet() {
        assertSame("Off keeps Message requests out", Folder.PENDING, Settings.notificationFolder(Folder.PENDING));
        assertSame(Folder.OTHER, Settings.notificationFolder(Folder.OTHER));
        assertEquals(0, Settings.lastActive("request_notify"));
        Settings.preferences.edit().putBoolean("request_notify", true).commit();
        assertSame(Folder.INBOX, Settings.notificationFolder(Folder.PENDING));
        assertSame(Folder.INBOX, Settings.notificationFolder(Folder.OTHER));
        assertTrue(Settings.lastActive("request_notify") > 0);
        for (Folder folder : new Folder[] {Folder.SPAM, Folder.ARCHIVED, Folder.MARKETPLACE, Folder.NONE, Folder.INBOX}) {
            assertSame(folder.name(), folder, Settings.notificationFolder(folder));
        }
        assertSame("A restricted chat still follows its own switch", Folder.RESTRICTED, Settings.notificationFolder(Folder.RESTRICTED));
        Object name = "PENDING";
        assertSame("Only an enum constant is a folder", name, Settings.notificationFolder(name));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void pauseKeepsTheFolderAndTheSwitchStartsOffUnderNotifications() {
        Settings.preferences.edit().putBoolean("request_notify", true).putBoolean("paused", true).commit();
        assertSame(Folder.PENDING, Settings.notificationFolder(Folder.PENDING));
        assertEquals(0, Settings.lastActive("request_notify"));
        String[] spec = null;
        for (String[] control : SettingsActivity.CONTROLS) if (control[0].equals("request_notify")) spec = control;
        assertNotNull(spec);
        assertEquals("Notify for message requests", spec[1]);
        assertEquals("notifications", spec[3]);
        assertTrue("Not checked on a phone yet", SettingsActivity.EXPERIMENTAL.contains("request_notify"));
        assertTrue(Settings.installed.contains("request_notify"));
        Settings.preferences.edit().clear().commit();
        assertFalse(Settings.preferences.getBoolean("request_notify", false));
    }
}
