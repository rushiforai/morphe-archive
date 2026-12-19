package app.template.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class StartupRecoveryTest {
    @Test
    public void thirdUnfinishedStartupEntersSafeMode() {
        FakeStore store = new FakeStore();
        StartupRecovery recovery = new StartupRecovery(store);

        assertEquals(1, recovery.beginStartup().attempt());
        assertFalse(recovery.beginStartup().safeMode());
        assertTrue(recovery.beginStartup().safeMode());
    }

    @Test
    public void successfulStartupClearsAttemptsAndSafeMode() {
        FakeStore store = new FakeStore();
        StartupRecovery recovery = new StartupRecovery(store);
        recovery.beginStartup();
        recovery.beginStartup();
        recovery.beginStartup();

        recovery.markStartupReady();

        StartupRecovery.State restarted = recovery.beginStartup();
        assertFalse(restarted.safeMode());
        assertEquals(1, restarted.attempt());
    }

    @Test
    public void resetClearsRecoveryState() {
        FakeStore store = new FakeStore();
        store.data.put("host_value", "untouched");
        StartupRecovery recovery = new StartupRecovery(store);
        recovery.beginStartup();
        recovery.beginStartup();
        recovery.beginStartup();

        recovery.reset();

        assertEquals(Map.of("host_value", "untouched"), store.data);
        assertFalse(recovery.beginStartup().safeMode());
    }

    private static final class FakeStore implements SettingsStore {
        final Map<String, Object> data = new HashMap<>();

        @Override
        public Map<String, Object> snapshot() {
            return new HashMap<>(data);
        }

        @Override
        public void replaceAll(Map<String, Object> values) {
            data.clear();
            data.putAll(values);
        }
    }
}
