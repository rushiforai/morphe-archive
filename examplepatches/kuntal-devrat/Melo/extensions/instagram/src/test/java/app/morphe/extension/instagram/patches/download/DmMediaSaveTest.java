package app.morphe.extension.instagram.patches.download;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35}, manifest = Config.NONE)
public class DmMediaSaveTest {
    private boolean previousStatus;
    private boolean plainMedia;
    private Object visualMedia;
    private boolean throwOnRead;

    private final DmMediaSave.Native fakeReads = new DmMediaSave.Native() {
        @Override
        public boolean hasPlainMedia(Object message) {
            if (throwOnRead) throw new IllegalStateException("read failed");
            return plainMedia;
        }

        @Override
        public Object visualMedia(Object message) {
            return visualMedia;
        }
    };

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        previousStatus = SettingsStatus.dmMediaSave;
        SettingsStatus.dmMediaSave = true;
        SharedPref.setBooleanPref(Settings.DM_MEDIA_SAVE.key, false);
        plainMedia = false;
        visualMedia = null;
        throwOnRead = false;
    }

    @After
    public void tearDown() {
        SharedPref.setBooleanPref(Settings.DM_MEDIA_SAVE.key, false);
        SettingsStatus.dmMediaSave = previousStatus;
    }

    @Test
    public void defaultsOffForPlainDmMedia() {
        assertFalse(Settings.DM_MEDIA_SAVE.defaultValue);
        plainMedia = true;
        assertFalse(DmMediaSave.offer(false, new Object(), fakeReads));
    }

    @Test
    public void offersSaveForPlainMediaAndRejectsEphemeralVisualMedia() {
        SharedPref.setBooleanPref(Settings.DM_MEDIA_SAVE.key, true);
        Object message = new Object();

        plainMedia = true;
        visualMedia = null;
        assertTrue(DmMediaSave.offer(false, message, fakeReads));

        visualMedia = new Object();
        assertFalse(DmMediaSave.offer(false, message, fakeReads));
    }

    @Test
    public void preservesStockAllowedTrueAndFailsClosedOnError() {
        assertTrue(DmMediaSave.offer(true, new Object(), fakeReads));

        SharedPref.setBooleanPref(Settings.DM_MEDIA_SAVE.key, true);
        throwOnRead = true;
        assertFalse(DmMediaSave.offer(false, new Object(), fakeReads));
    }
}
