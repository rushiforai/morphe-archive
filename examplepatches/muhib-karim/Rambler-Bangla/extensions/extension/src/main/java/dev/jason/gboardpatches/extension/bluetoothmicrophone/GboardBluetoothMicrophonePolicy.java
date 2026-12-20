package dev.jason.gboardpatches.extension.bluetoothmicrophone;

public final class GboardBluetoothMicrophonePolicy {
    public static final String BLUETOOTH_MICROPHONE_FLAG = "enable_use_bluetooth_setting";
    private GboardBluetoothMicrophonePolicy() {}
    public static Object maybeForce(String flagName, Object stockResult, boolean enabled) {
        return enabled && BLUETOOTH_MICROPHONE_FLAG.equals(flagName) && Boolean.FALSE.equals(stockResult) ? Boolean.TRUE : stockResult;
    }
}
