package app.hushmessenger.extension;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** #197: Message storage's flag that hides Turn off and Delete secure storage, as the switch answers it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class SecureStorageRowsTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
    }

    @Test public void theFlagReadsAsOffOnlyWhileTheSwitchIsOn() {
        assertTrue("Meta's flag stays on while the switch is off", Settings.secureStorageHidden(1));
        assertFalse(Settings.secureStorageHidden(0));
        assertEquals(0, Settings.lastActive("secure_storage_rows"));

        Settings.preferences.edit().putBoolean("secure_storage_rows", true).commit();
        assertFalse("The page shows Turn off and Delete", Settings.secureStorageHidden(1));
        assertFalse(Settings.secureStorageHidden(0));
        assertTrue(Settings.lastActive("secure_storage_rows") > 0);

        Settings.preferences.edit().putBoolean("secure_storage_rows", false).commit();
        assertTrue(Settings.secureStorageHidden(1));
    }
}
