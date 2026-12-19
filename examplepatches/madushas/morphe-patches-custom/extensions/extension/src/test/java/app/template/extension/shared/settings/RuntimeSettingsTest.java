package app.template.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class RuntimeSettingsTest {
    private static final Setting<Boolean> HIDE_ADS = new Setting<>(
            "hide_ads", Boolean.class, true, false, true);
    private static final Setting<String> CHANNEL = new Setting<>(
            "channel", String.class, "morphe", "stock", true);

    @Test
    public void unreadyAndPausedResolveToStockWithoutLosingSavedValue() {
        FakeStore store = new FakeStore();
        store.data.put(HIDE_ADS.key(), false);
        RuntimeSettings settings = new RuntimeSettings(store, HIDE_ADS);

        EffectiveSetting<Boolean> beforeReady = settings.get(HIDE_ADS);
        assertFalse(beforeReady.saved());
        assertFalse(beforeReady.effective());
        assertFalse(beforeReady.ready());

        settings.apply(Map.of());
        settings.setPaused(true);
        EffectiveSetting<Boolean> paused = settings.get(HIDE_ADS);
        assertFalse(paused.saved());
        assertFalse(paused.effective());
        assertTrue(paused.paused());
        assertTrue(paused.ready());
    }

    @Test
    public void applyCommitsValidValuesAndBecomesReady() {
        FakeStore store = new FakeStore();
        RuntimeSettings settings = new RuntimeSettings(store, HIDE_ADS, CHANNEL);

        settings.apply(Map.of(HIDE_ADS.key(), false, CHANNEL.key(), "custom"));

        assertTrue(settings.isReady());
        assertEquals(false, store.data.get(HIDE_ADS.key()));
        assertEquals("custom", store.data.get(CHANNEL.key()));
        assertFalse(settings.get(HIDE_ADS).effective());
        assertEquals("custom", settings.get(CHANNEL).effective());
    }

    @Test
    public void wrongTypeIsRejectedBeforeStoreMutation() {
        FakeStore store = new FakeStore();
        store.data.put(CHANNEL.key(), "before");
        RuntimeSettings settings = new RuntimeSettings(store, CHANNEL);

        assertThrows(IllegalArgumentException.class,
                () -> settings.apply(Map.of(CHANNEL.key(), 42)));

        assertEquals(Map.of(CHANNEL.key(), "before"), store.data);
        assertFalse(settings.isReady());
    }

    @Test
    public void failedWriteRollsBackPartialChangesAndDoesNotBecomeReady() {
        FakeStore store = new FakeStore();
        store.data.put(CHANNEL.key(), "before");
        store.failNextWrite = true;
        RuntimeSettings settings = new RuntimeSettings(store, CHANNEL);

        assertThrows(IllegalStateException.class,
                () -> settings.apply(Map.of(CHANNEL.key(), "after")));

        assertEquals(Map.of(CHANNEL.key(), "before"), store.data);
        assertFalse(settings.isReady());
        assertEquals("stock", settings.get(CHANNEL).effective());
    }

    @Test
    public void uninstalledSettingAlwaysUsesStock() {
        Setting<Boolean> experimental = new Setting<>(
                "experimental", Boolean.class, true, false, false);
        FakeStore store = new FakeStore();
        RuntimeSettings settings = new RuntimeSettings(store, experimental);
        settings.apply(Map.of(experimental.key(), true));

        EffectiveSetting<Boolean> value = settings.get(experimental);

        assertTrue(value.saved());
        assertFalse(value.effective());
        assertFalse(value.installed());
    }

    @Test
    public void resetClearsSavedValuesPauseAndReadyState() {
        FakeStore store = new FakeStore();
        RuntimeSettings settings = new RuntimeSettings(store, HIDE_ADS);
        settings.apply(Map.of(HIDE_ADS.key(), false));
        settings.setPaused(true);

        settings.reset();

        assertTrue(store.data.isEmpty());
        assertFalse(settings.isPaused());
        assertFalse(settings.isReady());
        assertFalse(settings.get(HIDE_ADS).effective());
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
                if (!values.isEmpty()) {
                    Map.Entry<String, Object> first = values.entrySet().iterator().next();
                    data.put(first.getKey(), first.getValue());
                }
                throw new IllegalStateException("simulated partial write");
            }
            data.clear();
            data.putAll(values);
        }
    }
}
