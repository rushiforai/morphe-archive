package dev.jason.gboardpatches.extension.bluetoothmicrophone;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardBluetoothMicrophoneRuntimeTest {
    @Test public void readsExactFlagNameWithPerReceiverClassCaching() throws Throwable {
        assertEquals("enable_use_bluetooth_setting", GboardBluetoothMicrophoneRuntime.readFlagName(new FirstReceiver("enable_use_bluetooth_setting")));
        assertEquals("unrelated", GboardBluetoothMicrophoneRuntime.readFlagName(new SecondReceiver("unrelated")));
        assertNull(GboardBluetoothMicrophoneRuntime.readFlagName(new WrongTypeReceiver(Integer.valueOf(1))));
    }
    @Test public void seamForcesOnlyEnabledExactBooleanFalse() {
        InMemoryPrefs enabledPreferences = new InMemoryPrefs();
        enabledPreferences.values.put(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED, Boolean.TRUE);
        InMemoryPrefs disabledPreferences = new InMemoryPrefs();
        disabledPreferences.values.put(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED, Boolean.FALSE);
        InMemoryPrefs malformedPreferences = new InMemoryPrefs();
        malformedPreferences.values.put(GboardBluetoothMicrophoneSettings.PREF_KEY_ENABLED, Integer.valueOf(1));
        assertEquals(Boolean.TRUE, GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new FirstReceiver("enable_use_bluetooth_setting"), Boolean.FALSE, enabledPreferences));
        assertSame(Boolean.FALSE, GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new FirstReceiver("enable_use_bluetooth_setting"), Boolean.FALSE, disabledPreferences));
        assertSame(Boolean.FALSE, GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new FirstReceiver("enable_use_bluetooth_setting"), Boolean.FALSE, malformedPreferences));
        assertSame(Boolean.FALSE, GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new FirstReceiver("unrelated"), Boolean.FALSE, enabledPreferences));
        assertSame(Boolean.FALSE, GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new WrongTypeReceiver(Integer.valueOf(1)), Boolean.FALSE, enabledPreferences));
        assertNull(GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(null, null, enabledPreferences));
    }
    @Test public void irrelevantResultsDoNotReadPreferencesOnTheFlagGetterHotPath() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        assertSame(Boolean.FALSE, GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new FirstReceiver("unrelated"), Boolean.FALSE, preferences));
        assertSame(Boolean.TRUE, GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new FirstReceiver("enable_use_bluetooth_setting"), Boolean.TRUE, preferences));
        assertEquals("false", GboardBluetoothMicrophoneRuntime.applyOverriddenFlagValue(new FirstReceiver("enable_use_bluetooth_setting"), "false", preferences));
        assertEquals(0, preferences.getGetAllCount());
    }
    private static final class FirstReceiver {
        private final String a;
        private FirstReceiver(String flagName) { a = flagName; }
    }
    private static final class SecondReceiver {
        private final String a;
        private SecondReceiver(String flagName) { a = flagName; }
    }
    private static final class WrongTypeReceiver {
        private final Integer a;
        private WrongTypeReceiver(Integer value) { a = value; }
    }
}
