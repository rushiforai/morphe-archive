package app.template.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class SettingsBackupTest {
    private static final Setting<Boolean> HIDE_ADS = new Setting<>(
            "hide_ads", Boolean.class, true, false, true);
    private static final Setting<String> CHANNEL = new Setting<>(
            "channel", String.class, "morphe", "stock", true);

    @Test
    public void roundTripExportsOnlyMorpheSettingsAndRestoresThem() {
        FakeStore store = new FakeStore();
        store.data.put("host_secret", "must-not-export");
        RuntimeSettings settings = new RuntimeSettings(store, HIDE_ADS, CHANNEL);
        settings.apply(Map.of(HIDE_ADS.key(), false, CHANNEL.key(), "custom"));

        String backup = settings.exportBackup();

        assertFalse(backup.contains("host_secret"));
        assertFalse(backup.contains("must-not-export"));
        settings.apply(Map.of(HIDE_ADS.key(), true, CHANNEL.key(), "changed"));
        settings.restoreBackup(backup);
        assertFalse(settings.get(HIDE_ADS).saved());
        assertEquals("custom", settings.get(CHANNEL).saved());
        assertTrue(settings.isReady());
    }

    @Test
    public void duplicateKeysAreRejectedBeforeMutation() {
        FakeStore store = new FakeStore();
        store.data.put(CHANNEL.key(), "before");
        RuntimeSettings settings = new RuntimeSettings(store, CHANNEL);
        String backup = "{\"schema\":1,\"values\":{\"channel\":\"a\",\"channel\":\"b\"}}";

        assertThrows(IllegalArgumentException.class, () -> settings.restoreBackup(backup));

        assertEquals("before", store.data.get(CHANNEL.key()));
        assertFalse(settings.isReady());
    }

    @Test
    public void duplicateSchemaIsRejected() {
        RuntimeSettings settings = new RuntimeSettings(new FakeStore(), CHANNEL);
        String backup = "{\"schema\":1,\"schema\":1,\"values\":{}}";

        assertThrows(IllegalArgumentException.class, () -> settings.restoreBackup(backup));
    }

    @Test
    public void wrongTypeIsRejectedBeforeMutation() {
        FakeStore store = new FakeStore();
        store.data.put(CHANNEL.key(), "before");
        RuntimeSettings settings = new RuntimeSettings(store, CHANNEL);
        String backup = "{\"schema\":1,\"values\":{\"channel\":42}}";

        assertThrows(IllegalArgumentException.class, () -> settings.restoreBackup(backup));

        assertEquals("before", store.data.get(CHANNEL.key()));
        assertFalse(settings.isReady());
    }

    @Test
    public void unknownKeyIsRejectedBeforeMutation() {
        FakeStore store = new FakeStore();
        store.data.put(CHANNEL.key(), "before");
        RuntimeSettings settings = new RuntimeSettings(store, CHANNEL);
        String backup = "{\"schema\":1,\"values\":{\"channel\":\"after\",\"other\":true}}";

        assertThrows(IllegalArgumentException.class, () -> settings.restoreBackup(backup));

        assertEquals("before", store.data.get(CHANNEL.key()));
    }

    @Test
    public void trailingContentIsRejected() {
        RuntimeSettings settings = new RuntimeSettings(new FakeStore(), CHANNEL);
        String backup = "{\"schema\":1,\"values\":{}} trailing";

        assertThrows(IllegalArgumentException.class, () -> settings.restoreBackup(backup));
    }

    @Test
    public void unsupportedSchemaIsRejected() {
        RuntimeSettings settings = new RuntimeSettings(new FakeStore(), CHANNEL);
        String backup = "{\"schema\":99,\"values\":{}}";

        assertThrows(IllegalArgumentException.class, () -> settings.restoreBackup(backup));
    }

    @Test
    public void failedRestoreRollsBackPartialChanges() {
        FakeStore store = new FakeStore();
        store.data.put(CHANNEL.key(), "before");
        store.failNextWrite = true;
        RuntimeSettings settings = new RuntimeSettings(store, CHANNEL);
        String backup = "{\"schema\":1,\"values\":{\"channel\":\"after\"}}";

        assertThrows(IllegalStateException.class, () -> settings.restoreBackup(backup));

        assertEquals("before", store.data.get(CHANNEL.key()));
        assertFalse(settings.isReady());
        assertEquals("stock", settings.get(CHANNEL).effective());
    }

    private static final class FakeStore implements SettingsStore {
        final Map<String, Object> data = new HashMap<>();
        boolean failNextWrite;

        @Override
        public Map<String, Object> snapshot() {
            return new HashMap<>(data);
        }

        @Override
        public void replaceAll(Map<String, Object> values) {
            if (failNextWrite) {
                failNextWrite = false;
                data.clear();
                data.putAll(values);
                throw new IllegalStateException("simulated write failure");
            }
            data.clear();
            data.putAll(values);
        }
    }
}
