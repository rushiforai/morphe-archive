package app.zaxor.extension.zalo.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BackupSwitchCoverageTest {
    @Test public void restoresPlainSwitchesButNeverArmsActions() {
        for (String key : new String[] { ZaxorPrefs.AUTO_REPLY_LINK_QUIET, ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_ONLY,
                ZaxorPrefs.HIDE_NATIVE_INBOX_TABS, ZaxorPrefs.VOICE_DSP_ENABLED }) {
            assertTrue(key, SettingsBackup.isBackupableKey(key));
        }
        // These send, delete or lock on their own, so a restored file must not switch them on.
        for (String key : new String[] { ZaxorPrefs.AUTO_REPLY_ENABLED, ZaxorPrefs.SCHEDULED_MESSAGES_ENABLED,
                ZaxorPrefs.CALL_AUTOMATION_ENABLED, ZaxorPrefs.MEDIA_AUTO_PURGE_ENABLED,
                ZaxorPrefs.BIOMETRIC_LOCK_ENABLED }) {
            assertFalse(key, SettingsBackup.isBackupableKey(key));
        }
    }
}
