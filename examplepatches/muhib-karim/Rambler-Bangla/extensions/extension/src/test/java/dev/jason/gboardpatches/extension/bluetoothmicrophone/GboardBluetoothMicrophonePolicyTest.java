package dev.jason.gboardpatches.extension.bluetoothmicrophone;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardBluetoothMicrophonePolicyTest {
    @Test public void forcesOnlyExactFalseBooleanWhenEnabled() {
        assertEquals("enable_use_bluetooth_setting", GboardBluetoothMicrophonePolicy.BLUETOOTH_MICROPHONE_FLAG);
        assertEquals(Boolean.TRUE, GboardBluetoothMicrophonePolicy.maybeForce("enable_use_bluetooth_setting", Boolean.FALSE, true));
        assertSame(Boolean.FALSE, GboardBluetoothMicrophonePolicy.maybeForce("enable_use_bluetooth_setting", Boolean.FALSE, false));
        assertSame(Boolean.TRUE, GboardBluetoothMicrophonePolicy.maybeForce("enable_use_bluetooth_setting", Boolean.TRUE, true));
        assertEquals("false", GboardBluetoothMicrophonePolicy.maybeForce("enable_use_bluetooth_setting", "false", true));
        assertSame(Boolean.FALSE, GboardBluetoothMicrophonePolicy.maybeForce("unrelated", Boolean.FALSE, true));
        assertNull(GboardBluetoothMicrophonePolicy.maybeForce("enable_use_bluetooth_setting", null, true));
    }
}
