package app.southstar21.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.junit.After;
import org.junit.Test;

public class StorageMigrationTest {
    private final TestPreferences settings = TestPreferences.create();
    private final TestPreferences state = TestPreferences.create();
    private final TestPreferences account = TestPreferences.create();
    private final TestPreferences garage = TestPreferences.create();

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    /** A settings file as a version before the split left it: settings, bookkeeping and a sign-in. */
    private void fillOldLayout() {
        settings.putRaw("liquid_glass_solid", false);
        settings.putRaw("liquid_glass_blur", 42);
        settings.putRaw("liquid_glass_tint_custom", 0xFF336699);
        settings.putRaw("look_glass_owned", "liquid_glass_tilt_light");
        settings.putRaw("liquid_glass_saved_builds", "Mine\tabc\t1\n");
        settings.putRaw("mascot_enabled", true);
        settings.putRaw("show_whats_new", false);
        settings.putRaw("whats_new_seen_version", "1.7.0-dev.20");
        settings.putRaw("liquid_glass_solid_default", true);
        settings.putRaw("compat_kept_theirs", new HashSet<>(Arrays.asList("blur", "tabs")));
        settings.putRaw("mascot_state_tucked", -1);
        settings.putRaw("mascot_state_bubble_y", 0.4f);
        settings.putRaw("mascot_state_hidden_until", 123456789L);
        settings.putRaw("community_agreed_version", 3);
        settings.putRaw("community_bugs_cache", "[]");
        settings.putRaw("community_token", "secret");
        settings.putRaw("community_token_server", "https://example.org");
        settings.putRaw("community_account", "{\"name\":\"me\"}");
        settings.putRaw("community_install", "abc123");
        garage.putRaw("welcomed", true);
    }

    private static Map<String, Object> settingsOnly() {
        Map<String, Object> expected = new HashMap<>();
        expected.put("liquid_glass_solid", false);
        expected.put("liquid_glass_blur", 42);
        expected.put("liquid_glass_tint_custom", 0xFF336699);
        expected.put("look_glass_owned", "liquid_glass_tilt_light");
        expected.put("liquid_glass_saved_builds", "Mine\tabc\t1\n");
        expected.put("mascot_enabled", true);
        expected.put("show_whats_new", false);
        return expected;
    }

    private void assertSplit() {
        assertEquals(settingsOnly(), settings.getAll());

        assertEquals("1.7.0-dev.20", state.getString("whats_new_seen_version", null));
        assertTrue(state.getBoolean("liquid_glass_solid_default", false));
        assertEquals(new HashSet<>(Arrays.asList("blur", "tabs")), state.getStringSet("compat_kept_theirs", null));
        assertEquals(-1, state.getInt("mascot_state_tucked", 0));
        assertEquals(0.4f, state.getFloat("mascot_state_bubble_y", 0f), 0f);
        assertEquals(123456789L, state.getLong("mascot_state_hidden_until", 0L));
        assertEquals(3, state.getInt("community_agreed_version", 0));
        assertEquals("[]", state.getString("community_bugs_cache", null));
        assertTrue(state.getBoolean(StorageMigration.GARAGE_WELCOMED, false));
        assertEquals(StorageMigration.VERSION, state.getInt(StorageMigration.VERSION_KEY, 0));
        assertFalse(state.contains("community_token"));

        assertEquals("secret", account.getString("community_token", null));
        assertEquals("https://example.org", account.getString("community_token_server", null));
        assertEquals("{\"name\":\"me\"}", account.getString("community_account", null));
        assertEquals("abc123", account.getString("community_install", null));
        assertEquals(4, account.getAll().size());

        assertFalse(garage.contains(StorageMigration.GARAGE_WELCOMED_OLD));
    }

    @Test
    public void splitsBookkeepingAndTheSignInOutOfTheSettings() {
        fillOldLayout();
        assertTrue(StorageMigration.migrate(settings, state, account, garage));
        assertSplit();
    }

    @Test
    public void runningTwiceChangesNothing() {
        fillOldLayout();
        assertTrue(StorageMigration.migrate(settings, state, account, garage));
        assertTrue(StorageMigration.migrate(settings, state, account, garage));
        assertSplit();
    }

    @Test
    public void aRunCutShortIsFinishedByTheNextWithoutLosingAnything() {
        fillOldLayout();
        // Copies made but the settings file couldn't be written: nothing may be dropped yet.
        settings.failCommits = true;
        assertFalse(StorageMigration.migrate(settings, state, account, garage));
        assertEquals("secret", settings.getString("community_token", null));
        assertEquals("secret", account.getString("community_token", null));
        assertFalse(state.contains(StorageMigration.VERSION_KEY));

        settings.failCommits = false;
        assertTrue(StorageMigration.migrate(settings, state, account, garage));
        assertSplit();
    }

    @Test
    public void aCopyThatFailsKeepsTheOldValues() {
        fillOldLayout();
        state.failCommits = true;
        assertFalse(StorageMigration.migrate(settings, state, account, garage));
        // The bookkeeping stays where it was until it is safely in the state file.
        assertEquals("1.7.0-dev.20", settings.getString("whats_new_seen_version", null));
        assertEquals(-1, settings.getInt("mascot_state_tucked", 0));
        assertTrue(garage.getBoolean(StorageMigration.GARAGE_WELCOMED_OLD, false));

        state.failCommits = false;
        assertTrue(StorageMigration.migrate(settings, state, account, garage));
        assertSplit();
    }

    @Test
    public void aValueAlreadyMovedIsNotOverwritten() {
        fillOldLayout();
        // Moved by a run cut short, then changed in the new file before the old copy went.
        state.putRaw("mascot_state_tucked", 1);
        assertTrue(StorageMigration.migrate(settings, state, account, garage));
        assertEquals(1, state.getInt("mascot_state_tucked", 0));
        assertFalse(settings.contains("mascot_state_tucked"));
    }

    @Test
    public void freshInstallOnlyGetsTheVersion() {
        assertTrue(StorageMigration.migrate(settings, state, account, null));
        assertTrue(settings.getAll().isEmpty());
        assertTrue(account.getAll().isEmpty());
        assertEquals(1, state.getAll().size());
        assertEquals(StorageMigration.VERSION, state.getInt(StorageMigration.VERSION_KEY, 0));
    }

    @Test
    public void bookkeepingHelpersUseTheStateFile() {
        TestPreferences main = TestPreferences.install();
        assertTrue(Settings.decideOnce("liquid_glass_solid_default", () -> true));
        Settings.storeSet("compat_kept_theirs", new HashSet<>(Arrays.asList("blur")));
        assertTrue(main.getAll().isEmpty());
        assertTrue(TestPreferences.state().getBoolean("liquid_glass_solid_default", false));
        assertEquals(new HashSet<>(Arrays.asList("blur")), Settings.storedSet("compat_kept_theirs"));
        assertNull(TestPreferences.account().getString("community_token", null));
    }

    @Test
    public void whoIsNewIsDecidedOnce() {
        TestPreferences.install();
        android.content.pm.PackageInfo info = new android.content.pm.PackageInfo();
        info.firstInstallTime = 1_000_000;
        info.lastUpdateTime = 1_000_000;
        // No application to ask yet: nothing is stored, so it's asked again later.
        assertNull(Settings.decideOnce("test_new", Settings::freshInstall));
        assertFalse(TestPreferences.state().contains("test_new"));
        assertTrue(Settings.decideOnce("test_new", () -> Settings.neverUpdated(info)));
        info.lastUpdateTime = 9_000_000;
        assertTrue(Settings.decideOnce("test_new", () -> Settings.neverUpdated(info)));
        assertFalse(Settings.decideOnce("test_had_it", () -> Settings.neverUpdated(info)));
    }

    @Test
    public void resetLeavesBookkeepingAndTheSignInAlone() {
        TestPreferences main = TestPreferences.install();
        BooleanSetting setting = new BooleanSetting("test_switch", "Test", null, false, false);
        setting.set(true);
        TestPreferences.state().putRaw("mascot_state_tucked", 1);
        TestPreferences.account().putRaw("community_token", "secret");
        setting.reset();
        assertFalse(main.contains("test_switch"));
        assertEquals(1, TestPreferences.state().getInt("mascot_state_tucked", 0));
        assertEquals("secret", TestPreferences.account().getString("community_token", null));
    }
}
