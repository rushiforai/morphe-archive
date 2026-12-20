package dev.jason.gboardpatches.extension.bluetoothmicrophone;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import android.content.SharedPreferences;
import org.junit.*;
import java.util.Collections;
import static org.junit.Assert.*;
public final class GboardBluetoothMicrophoneSettingsTest {
    @Test public void ownsExpectedPreferenceKeyAndDefaultsOffAndFailsClosedForMalformedValues() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict();
        assertEquals("pref_use_bluetooth_microphone_override_enabled", GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED);
        assertFalse(GboardBluetoothMicrophoneSettings.DEFAULT_ENABLED); assertFalse(GboardBluetoothMicrophoneSettings.readEnabled(preferences));
        assertFalse(GboardBluetoothMicrophoneSettings.readEnabled((SharedPreferences) null));
        preferences.values.put(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED, Integer.valueOf(1));
        assertFalse(GboardBluetoothMicrophoneSettings.readEnabled(preferences));
    }
    @Test public void ensureDefaultPersistsDisabledForFreshInstalls() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); GboardBluetoothMicrophoneSettings.ensureDefault(preferences);
        assertEquals(Boolean.FALSE, preferences.values.get(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED));
    }
    @Test public void firstPopulationNeverOverwritesExistingFalseTrueOrMalformedPreference() {
        for (Object value : new Object[]{
            Boolean.FALSE, Boolean.TRUE, "true", "false", Integer.valueOf(1)
        }) {
            InMemoryPrefs preferences = new InMemoryPrefs().strict(); preferences.values.put(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED, value);
            GboardBluetoothMicrophoneSettings.ensureDefault(preferences);
            assertSame(value, preferences.values.get(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED));
        }
    }
    @Test public void acceptsBooleanAndLegacyStringTrue() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); preferences.values.put(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED, Boolean.TRUE);
        assertTrue(GboardBluetoothMicrophoneSettings.readEnabled(preferences));
        preferences.values.put(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED, "true");
        assertTrue(GboardBluetoothMicrophoneSettings.readEnabled(preferences));
    }
    @Test public void writeUsesOnlyOwnedPreferenceKey() {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); assertTrue(GboardBluetoothMicrophoneSettings.writeEnabled(preferences, true));
        assertEquals(Collections.singleton(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED), preferences.values.keySet());
        assertEquals(Boolean.TRUE, preferences.values.get(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED));
    }
}
