package app.nogoogle.gboard.voice;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.os.SystemClock;
import android.util.Log;

import app.nogoogle.gboard.NoGoogleSettings;

import java.io.IOException;
import java.util.function.Function;

/**
 * Records from the phone's microphone or a Bluetooth headset's: MicrophoneButton changes it, and it's remembered. A headset
 * needs a moment to turn its microphone on: until then the phone's goes on recording, so no words are lost.
 */
final class Microphone {
    static final String PHONE = "phone";
    static final String BLUETOOTH = "bluetooth";

    private static final String TAG = "NoGoogleVoice";
    private static final int CONNECT_MS = 5000;
    private static final int CHECK_CONNECTING_MS = 200;
    private static final int CHECK_HEADSET_MS = 1000;

    private final AudioManager manager;
    private final Function<Boolean, AudioRecord> recorders;
    private final Runnable changed;

    private AudioRecord recorder;
    private boolean requested;    // the headset's microphone, which has to be given back
    private long connectingSince;
    private long nextCheck;

    private volatile String wanted = NoGoogleSettings.str(NoGoogleSettings.VOICE_MIC); // PHONE, BLUETOOTH, or "" for Android's choice
    private volatile boolean switching; // the user chose another one
    private volatile boolean headset;
    private volatile boolean bluetooth;
    private volatile boolean connecting;
    private volatile boolean failed;

    /**
     * @param recorders makes a recorder, for a headset or not
     * @param changed   called on the recording thread when one of the states below changes
     */
    Microphone(Context c, Function<Boolean, AudioRecord> recorders, Runnable changed) {
        manager = c.getSystemService(AudioManager.class);
        this.recorders = recorders;
        this.changed = changed;
    }

    /** A Bluetooth headset with a microphone is connected, so there is something to choose. */
    boolean hasHeadset() {
        return headset;
    }

    /** The headset's microphone is the one in use, or is being turned on. */
    boolean isBluetooth() {
        return bluetooth || connecting;
    }

    boolean isConnecting() {
        return connecting;
    }

    /** The headset's microphone didn't turn on. True once. */
    boolean takeFailed() {
        boolean was = failed;
        failed = false;
        return was;
    }

    /** Changes to the other microphone, now and from now on. */
    void toggle() {
        wanted = isBluetooth() ? PHONE : BLUETOOTH;
        NoGoogleSettings.put(NoGoogleSettings.VOICE_MIC, wanted);
        switching = true;
    }

    void start() throws IOException {
        headset = headset() != null;
        choose();
        changed.run();
    }

    /** Like AudioRecord.read, from whichever microphone is in use. */
    int read(short[] chunk) throws IOException {
        long now = SystemClock.elapsedRealtime();
        if (switching) {
            switching = false;
            choose();
            changed.run();
        } else if (now >= nextCheck) {
            check(now);
        }
        int n = recorder.read(chunk, 0, chunk.length);
        if (n >= 0 || !bluetooth) return n;
        phone(); // the headset was turned off or went out of reach
        changed.run();
        return recorder.read(chunk, 0, chunk.length);
    }

    void close() {
        release(recorder);
        recorder = null;
        giveBack();
    }

    private void choose() throws IOException {
        AudioDeviceInfo device = headset();
        if (device == null || wanted.isEmpty()) {
            giveBack();
            use(null, false);
        } else if (wanted.equals(PHONE)) {
            phone();
        } else {
            if (recorder == null) phone();
            if (bluetooth || connecting) return;
            requested = manager.setCommunicationDevice(device);
            connecting = requested;
            failed = !requested;
            connectingSince = SystemClock.elapsedRealtime();
        }
    }

    private void phone() throws IOException {
        giveBack();
        use(input(AudioDeviceInfo.TYPE_BUILTIN_MIC), false);
    }

    private void check(long now) throws IOException {
        nextCheck = now + (connecting ? CHECK_CONNECTING_MS : CHECK_HEADSET_MS);
        AudioDeviceInfo device = headset();
        boolean before = headset, bluetoothBefore = bluetooth, connectingBefore = connecting;
        headset = device != null;
        if (device == null) {
            if (requested) phone();
        } else if (connecting) {
            AudioDeviceInfo current = manager.getCommunicationDevice();
            AudioDeviceInfo input = input(device.getType());
            if (input != null && current != null && current.getType() == device.getType()) {
                use(input, true);
                connecting = false;
            } else if (now - connectingSince > CONNECT_MS) {
                failed = true;
                phone();
            }
        }
        AudioDeviceInfo routed = recorder.getRoutedDevice(); // null until Android has chosen one
        if (routed != null && !connecting) bluetooth = isHeadset(routed);
        if (before != headset || bluetoothBefore != bluetooth || connectingBefore != connecting) changed.run();
    }

    /** The connected headset, or null. Not during a call, which has the microphones to itself. */
    private AudioDeviceInfo headset() {
        if (manager.getMode() != AudioManager.MODE_NORMAL) return null;
        for (AudioDeviceInfo device : manager.getAvailableCommunicationDevices()) if (isHeadset(device)) return device;
        return null;
    }

    private static boolean isHeadset(AudioDeviceInfo device) {
        return device != null && (device.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                || device.getType() == AudioDeviceInfo.TYPE_BLE_HEADSET);
    }

    private AudioDeviceInfo input(int type) {
        for (AudioDeviceInfo device : manager.getDevices(AudioManager.GET_DEVICES_INPUTS)) if (device.getType() == type) return device;
        return null;
    }

    /** Goes on recording with a device, or with the one that Android chooses when it's null. */
    private void use(AudioDeviceInfo device, boolean headset) throws IOException {
        AudioRecord next = recorders.apply(headset);
        try {
            if (device != null) next.setPreferredDevice(device);
            next.startRecording();
        } catch (IllegalStateException e) {
            next.release();
            throw new IOException(e.getMessage());
        }
        AudioRecord last = recorder;
        recorder = next;
        release(last);
        bluetooth = headset;
    }

    private void giveBack() {
        connecting = false;
        if (!requested) return;
        requested = false;
        manager.clearCommunicationDevice();
    }

    private static void release(AudioRecord recorder) {
        if (recorder == null) return;
        try {
            recorder.stop();
        } catch (IllegalStateException e) {
            Log.w(TAG, "microphone was not recording", e);
        }
        recorder.release();
    }
}
