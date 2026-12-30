package app.southstar21.extension.youtubemusic.player;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;

/** What the sound comes out of: Bluetooth, a wired headset, or anything else (the speaker, a cast...). */
final class AudioOutput {
    static final int OTHER = 0, BLUETOOTH = 1, WIRED = 2;

    private AudioOutput() {
    }

    /** The kind of an {@link AudioDeviceInfo}'s type. */
    static int kindOf(int type) {
        switch (type) {
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
            case AudioDeviceInfo.TYPE_BLE_HEADSET:
            case AudioDeviceInfo.TYPE_BLE_SPEAKER:
            case AudioDeviceInfo.TYPE_HEARING_AID:
                return BLUETOOTH;
            case AudioDeviceInfo.TYPE_WIRED_HEADSET:
            case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:
            case AudioDeviceInfo.TYPE_USB_HEADSET:
                return WIRED;
            default:
                return OTHER;
        }
    }

    /** The kind music would play on now: Android picks Bluetooth, then a wired headset, over the speaker. */
    static int current(Context context) {
        AudioManager audio = context == null ? null : context.getSystemService(AudioManager.class);
        if (audio == null) return OTHER;
        int kind = OTHER;
        for (AudioDeviceInfo device : audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            int found = kindOf(device.getType());
            if (found == BLUETOOTH) return BLUETOOTH;
            if (found == WIRED) kind = WIRED;
        }
        return kind;
    }
}
