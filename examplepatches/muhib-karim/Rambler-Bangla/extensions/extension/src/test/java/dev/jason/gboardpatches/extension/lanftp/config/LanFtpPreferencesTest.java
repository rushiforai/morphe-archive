package dev.jason.gboardpatches.extension.lanftp.config;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpPreferencesTest {
    @Test public void firstContextReadAtomicallyMigratesAllLegacyFtpValues() {
        InMemoryPrefs legacy = new InMemoryPrefs(); InMemoryPrefs dedicated = new InMemoryPrefs();
        legacy.edit().putBoolean(LanFtpPreferences.PREF_KEY_ENABLED, true).putInt(LanFtpPreferences.PREF_KEY_CONTROL_PORT, 2222).putInt(LanFtpPreferences.PREF_KEY_PASSIVE_PORT_START, 51000).putInt(LanFtpPreferences.PREF_KEY_PASSIVE_PORT_END, 51009).putString(LanFtpPreferences.PREF_KEY_ROOT_TREE_URI, "content://storage/tree/primary%3ADownload").putBoolean(LanFtpPreferences.PREF_KEY_READ_ONLY, true).putBoolean(LanFtpPreferences.PREF_KEY_ALLOW_ANONYMOUS, false).putString(LanFtpPreferences.PREF_KEY_PASSWORD, "legacy").putString("pref_lan_ftp_credential_generation", "1".repeat(32)).putString("pref_lan_ftp_metadata_auth_key", "2".repeat(64)).putString("unrelated_setting", "preserved").commit();
        SharedPreferences selected = LanFtpPreferences.preferences(namedPreferencesContext(legacy, dedicated)); assertSame(dedicated, selected);
        LanFtpPreferences.Snapshot snapshot = LanFtpPreferences.read(selected); assertTrue(snapshot.enabled); assertEquals(2222, snapshot.controlPort);
        assertEquals(51000, snapshot.passivePortStart); assertEquals(51009, snapshot.passivePortEnd); assertEquals("legacy", snapshot.password);
        assertEquals("preserved", legacy.getString("unrelated_setting", null));
        for (String key : LanFtpPreferences.ftpPreferenceKeys()) {
            assertFalse("legacy key must be removed only after target commit: " + key, legacy.contains(key));
            assertTrue("dedicated preference must contain migrated key: " + key, dedicated.contains(key));
        }
        assertFalse(legacy.contains("pref_lan_ftp_credential_generation")); assertFalse(legacy.contains("pref_lan_ftp_metadata_auth_key"));
        assertFalse(dedicated.contains("pref_lan_ftp_credential_generation")); assertFalse(dedicated.contains("pref_lan_ftp_metadata_auth_key"));
    }
    @Test public void failedDedicatedCommitNeverMakesLegacyCredentialsWritableAgain() {
        InMemoryPrefs legacy = new InMemoryPrefs(); InMemoryPrefs dedicated = new InMemoryPrefs(); dedicated.setFailCommit(true);
        legacy.edit().putString(LanFtpPreferences.PREF_KEY_PASSWORD, "legacy").putInt(LanFtpPreferences.PREF_KEY_CONTROL_PORT, 2323).commit();
        SharedPreferences selected = LanFtpPreferences.preferences(namedPreferencesContext(legacy, dedicated)); assertSame(dedicated, selected);
        assertEquals("legacy", legacy.getString(LanFtpPreferences.PREF_KEY_PASSWORD, null));
        assertEquals(2323, legacy.getInt(LanFtpPreferences.PREF_KEY_CONTROL_PORT, 0));
        assertFalse(dedicated.contains(LanFtpPreferences.PREF_KEY_PASSWORD)); assertFalse(LanFtpPreferences.read(selected).enabled);
    }
    @Test public void defaultsAreDisabledWritableAnonymousAndBounded() {
        InMemoryPrefs preferences = new InMemoryPrefs(); LanFtpPreferences.ensureDefaults(preferences);
        LanFtpPreferences.Snapshot snapshot = LanFtpPreferences.read(preferences); assertFalse(snapshot.enabled); assertEquals(2121, snapshot.controlPort);
        assertEquals("file:///sdcard", snapshot.rootTreeUri);
        assertFalse(snapshot.readOnly); assertTrue(snapshot.allowAnonymous); assertEquals("gboard", snapshot.username);
        assertTrue(snapshot.password.matches("[a-z]{6}"));
        assertEquals(50000, snapshot.passivePortStart); assertEquals(50009, snapshot.passivePortEnd); assertEquals(4, snapshot.maxSessions);
        assertEquals(15 * 60_000L, snapshot.idleTimeoutMs);
    }
    @Test public void invalidValuesFailClosedToSafeDefaults() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        preferences.edit().putBoolean(LanFtpPreferences.PREF_KEY_ENABLED, true).putInt(LanFtpPreferences.PREF_KEY_CONTROL_PORT, 70000).putString(LanFtpPreferences.PREF_KEY_ROOT_TREE_URI, "not-a-content-uri").putBoolean(LanFtpPreferences.PREF_KEY_READ_ONLY, false).putString(LanFtpPreferences.PREF_KEY_PASSWORD, "short").commit();
        LanFtpPreferences.Snapshot snapshot = LanFtpPreferences.read(preferences); assertFalse(snapshot.enabled); assertEquals(2121, snapshot.controlPort);
        assertEquals("file:///sdcard", snapshot.rootTreeUri);
        assertTrue(snapshot.readOnly); assertTrue(snapshot.allowAnonymous); assertEquals("gboard", snapshot.username);
        assertTrue(snapshot.password.matches("[a-z]{6}"));
    }
    @Test public void obsoleteRetainedUploadSecretsArePurgedWithoutDisablingServer() {
        InMemoryPrefs preferences = new InMemoryPrefs(); LanFtpPreferences.ensureDefaults(preferences);
        preferences.edit().putBoolean(LanFtpPreferences.PREF_KEY_ENABLED, true).putString("pref_lan_ftp_credential_generation", "obsolete").putString("pref_lan_ftp_metadata_auth_key", "obsolete").commit();
        LanFtpPreferences.Snapshot snapshot = LanFtpPreferences.read(preferences); assertTrue(snapshot.enabled);
        assertFalse(preferences.contains("pref_lan_ftp_credential_generation")); assertFalse(preferences.contains("pref_lan_ftp_metadata_auth_key"));
    }
    @Test public void anonymousLoginIsOptionalAndPersisted() {
        InMemoryPrefs preferences = new InMemoryPrefs(); LanFtpPreferences.ensureDefaults(preferences);
        assertTrue(LanFtpPreferences.setAllowAnonymous(preferences, true)); assertTrue(LanFtpPreferences.read(preferences).allowAnonymous);
        assertTrue(LanFtpPreferences.setAllowAnonymous(preferences, false)); assertFalse(LanFtpPreferences.read(preferences).allowAnonymous);
    }
    @Test public void existingSafRootIsPreservedWhenDefaultsAreAdded() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        preferences.edit().putString(LanFtpPreferences.PREF_KEY_ROOT_TREE_URI, "content://storage/tree/primary%3ADownload").commit();
        LanFtpPreferences.ensureDefaults(preferences);
        assertEquals("content://storage/tree/primary%3ADownload", LanFtpPreferences.read(preferences).rootTreeUri);
    }
    @Test public void legacyEmptyRootMigratesToSharedStorageDefault() {
        InMemoryPrefs preferences = new InMemoryPrefs(); preferences.edit().putString(LanFtpPreferences.PREF_KEY_ROOT_TREE_URI, "").commit();
        LanFtpPreferences.ensureDefaults(preferences);
        assertEquals(LanFtpPreferences.SHARED_STORAGE_ROOT_URI, LanFtpPreferences.read(preferences).rootTreeUri);
    }
    @Test public void regeneratePasswordStoresANewSixLetterCredential() {
        InMemoryPrefs preferences = new InMemoryPrefs(); LanFtpPreferences.ensureDefaults(preferences);
        String previous = LanFtpPreferences.read(preferences).password; long previousRevision = LanFtpPreferences.read(preferences).passwordRevision;
        String replacement = LanFtpPreferences.regeneratePassword(preferences); assertNotEquals(previous, replacement);
        assertEquals(replacement, LanFtpPreferences.read(preferences).password);
        assertTrue(replacement.matches("[a-z]{6}"));
        assertEquals(previousRevision + 1L, LanFtpPreferences.read(preferences).passwordRevision);
    }
    @Test public void customPasswordMustContainExactlySixLowercaseLetters() {
        InMemoryPrefs preferences = new InMemoryPrefs(); LanFtpPreferences.ensureDefaults(preferences);
        assertTrue(LanFtpPreferences.setPassword(preferences, " custom ")); assertEquals("custom", LanFtpPreferences.read(preferences).password);
        long changedRevision = LanFtpPreferences.read(preferences).passwordRevision; assertTrue(LanFtpPreferences.setPassword(preferences, "custom"));
        assertEquals(changedRevision, LanFtpPreferences.read(preferences).passwordRevision);
        assertFalse(LanFtpPreferences.setPassword(preferences, "short")); assertFalse(LanFtpPreferences.setPassword(preferences, "ABCDEF"));
        assertFalse(LanFtpPreferences.setPassword(preferences, "abc123")); assertEquals("custom", LanFtpPreferences.read(preferences).password);
    }
    @Test public void passiveRangeIsPersistedValidatedAndCannotOverlapControlPort() {
        InMemoryPrefs preferences = new InMemoryPrefs(); LanFtpPreferences.ensureDefaults(preferences);
        assertTrue(LanFtpPreferences.setPassivePortRange(preferences, 60000, 60009));
        assertFalse(LanFtpPreferences.setPassivePortRange(preferences, 60000, 60040)); assertFalse(LanFtpPreferences.setControlPort(preferences, 60005));
        LanFtpPreferences.Snapshot snapshot = LanFtpPreferences.read(preferences); assertEquals(60000, snapshot.passivePortStart);
        assertEquals(60009, snapshot.passivePortEnd); assertEquals("gboard", snapshot.username);
    }
    private static Context namedPreferencesContext(SharedPreferences legacy, SharedPreferences dedicated) {
        return new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) {
                return LanFtpPreferences.PREF_FILE.equals(name) ? dedicated : legacy;
            }
        };
    }
}
