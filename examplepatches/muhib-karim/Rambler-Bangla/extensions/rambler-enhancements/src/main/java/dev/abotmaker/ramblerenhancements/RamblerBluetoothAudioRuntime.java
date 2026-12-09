/*
 * Low-latency Bluetooth earbuds audio routing & SCO keep-warm runtime for Rambler Bangla.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Eliminates the 2–4 second Bluetooth earbuds voice-typing delay caused by repeated Android
 * A2DP &rarr; HFP/SCO profile negotiation on every mic tap.
 *
 * <p>Supports three user-selectable modes (stored in {@link RamblerEnhancementsSettings}):</p>
 * <ul>
 *   <li>{@link RamblerEnhancementsSettings#BLUETOOTH_AUDIO_MODE_PHONE_MIC} (default): When
 *       Bluetooth earbuds/headset are connected and no wired/USB headset is plugged in, pins
 *       {@link AudioRecord#setPreferredDevice(AudioDeviceInfo)} to {@code TYPE_BUILTIN_MIC} before
 *       {@code startRecording()} and skips Gboard's {@code AudioFocusHandler} 2-second
 *       {@code setCommunicationDevice(bt)} stall. Result: instant (&lt;50ms) dictation start and
 *       uninterrupted stereo A2DP playback.</li>
 *   <li>{@link RamblerEnhancementsSettings#BLUETOOTH_AUDIO_MODE_EARBUDS_FAST}: Enables Bluetooth
 *       earbuds mic routing, tightens Gboard's SCO handshake timeout from {@code 2000ms} to
 *       {@value #FAST_SCO_TIMEOUT_MS}ms, and keeps the active SCO communication device warm across
 *       back-to-back utterances for a configurable grace window (default 30s; cleared immediately
 *       when the keyboard closes or the timer expires).</li>
 *   <li>{@link RamblerEnhancementsSettings#BLUETOOTH_AUDIO_MODE_STOCK}: Passes through stock
 *       Gboard behavior untouched.</li>
 * </ul>
 */
public final class RamblerBluetoothAudioRuntime {
    private static final String TAG = "RamblerBtAudio";

    /** Tightened SCO communication-device handshake timeout in Fast Earbuds Mic mode. */
    public static final long FAST_SCO_TIMEOUT_MS = 800L;

    /** Android 12+ {@code AudioDeviceInfo.TYPE_BLE_HEADSET} literal (minSdk 26 safe). */
    static final int TYPE_BLE_HEADSET_COMPAT = 26;
    /** Android 12+ {@code AudioDeviceInfo.TYPE_BLE_SPEAKER} literal (minSdk 26 safe). */
    static final int TYPE_BLE_SPEAKER_COMPAT = 27;
    /** Android 9+ {@code AudioDeviceInfo.TYPE_HEARING_AID} literal (minSdk 26 safe). */
    static final int TYPE_HEARING_AID_COMPAT = 23;

    private static final Object CLEAR_LOCK = new Object();
    private static volatile Handler cachedMainHandler;
    private static volatile boolean inputViewVisible = true;
    private static Runnable pendingClearRunnable;
    private static WeakReference<AudioManager> pendingClearAudioManagerRef =
            new WeakReference<AudioManager>(null);

    /** Injectable clear action for deterministic unit tests without API 31 AudioManager hardware. */
    interface ClearDeviceAction {
        void clear(AudioManager audioManager);
    }

    /** Injectable scheduler for deterministic unit tests. */
    interface DelayScheduler {
        void postDelayed(Runnable runnable, long delayMs);

        void removeCallbacks(Runnable runnable);
    }

    private static volatile Context contextOverrideForTesting;
    private static volatile ClearDeviceAction clearActionOverrideForTesting;
    private static volatile DelayScheduler schedulerOverrideForTesting;

    /** Lightweight device descriptor for pure-Java routing policy evaluation &amp; unit tests. */
    public static final class DeviceDescriptor {
        public final int id;
        public final int type;

        public DeviceDescriptor(int id, int type) {
            this.id = id;
            this.type = type;
        }
    }

    private RamblerBluetoothAudioRuntime() {
    }

    static void setContextForTesting(Context context) {
        contextOverrideForTesting = context;
    }

    static void setClearActionForTesting(ClearDeviceAction action) {
        clearActionOverrideForTesting = action;
    }

    static void setSchedulerForTesting(DelayScheduler scheduler) {
        schedulerOverrideForTesting = scheduler;
    }

    public static void resetForTesting() {
        cancelPendingClearLockedOnly();
        inputViewVisible = true;
        contextOverrideForTesting = null;
        clearActionOverrideForTesting = null;
        schedulerOverrideForTesting = null;
    }

    /** Marks the IME input view active so keep-warm SCO caching is allowed between utterances. */
    public static void onInputViewStarted() {
        inputViewVisible = true;
    }

    /** Marks the IME input view closed and immediately releases any kept-warm SCO link. */
    public static void onInputViewClosed() {
        inputViewVisible = false;
        flushPendingClearIfAny();
    }

    /** Returns {@code true} when Fast Earbuds Mic (Keep SCO Warm) mode is selected. */
    public static boolean isEarbudsFastMode(Context context) {
        Context ctx = resolveContext(context);
        if (ctx == null) {
            return false;
        }
        return RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(
                RamblerEnhancementsSettings.readBluetoothAudioMode(ctx));
    }

    /**
     * Hook invoked immediately before {@code AudioRecord.startRecording()} in Gboard's
     * {@code MicrophoneInputStream.<init>} and Rambler's {@code RamblerDirectAsrEngine}.
     *
     * <p>In {@code phone_mic} mode, pins {@code AudioRecord} to {@code TYPE_BUILTIN_MIC} whenever
     * Bluetooth earbuds/headset are connected and no wired/USB headset mic is plugged in.</p>
     */
    public static void configureAudioRecordBeforeStart(AudioRecord record) {
        if (record == null) {
            return;
        }
        try {
            Context ctx = resolveContext(null);
            if (ctx == null) {
                return;
            }
            String mode = RamblerEnhancementsSettings.readBluetoothAudioMode(ctx);
            if (!RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC.equals(mode)) {
                return;
            }
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) {
                return;
            }
            AudioDeviceInfo[] inputs = am.getDevices(AudioManager.GET_DEVICES_INPUTS);
            AudioDeviceInfo[] outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            int preferredId = decidePreferredBuiltInMicId(
                    toDescriptors(inputs), toDescriptors(outputs));
            if (preferredId < 0 || inputs == null) {
                return;
            }
            for (AudioDeviceInfo dev : inputs) {
                if (dev != null && dev.getId() == preferredId) {
                    record.setPreferredDevice(dev);
                    return;
                }
            }
        } catch (Throwable err) {
            logWarningSafely("configureAudioRecordBeforeStart failed", err);
        }
    }

    /**
     * Hook wrapping Gboard's {@code VoiceInputUtils.isBluetoothMicEnabled(Context)} ({@code Ltgq.b}).
     *
     * <ul>
     *   <li>{@code phone_mic}: returns {@code false} so {@code AudioFocusHandler} never triggers
     *       a 2-second {@code setCommunicationDevice(bt)} stall.</li>
     *   <li>{@code earbuds_fast}: returns {@code true} so Bluetooth earbuds mic works seamlessly
     *       without requiring a separate hidden Gboard toggle.</li>
     *   <li>{@code stock}: returns {@code stockResult} unchanged.</li>
     * </ul>
     */
    public static boolean overrideUseBluetoothMic(Context context, boolean stockResult) {
        try {
            Context ctx = resolveContext(context);
            if (ctx == null) {
                return stockResult;
            }
            String mode = RamblerEnhancementsSettings.readBluetoothAudioMode(ctx);
            if (RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC.equals(mode)) {
                return false;
            }
            if (RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode)) {
                return true;
            }
            return stockResult;
        } catch (Throwable err) {
            logWarningSafely("overrideUseBluetoothMic failed", err);
            return stockResult;
        }
    }

    /**
     * Hook invoked at entry of Gboard's {@code AudioFocusHandler.requestFocus(Runnable)}.
     * Cancels any pending keep-warm {@code clearCommunicationDevice()} timer so back-to-back
     * dictations reuse the active Bluetooth SCO channel with 0ms setup delay.
     */
    public static void onAudioFocusRequested() {
        try {
            inputViewVisible = true;
            cancelPendingClearLockedOnly();
        } catch (Throwable err) {
            logWarningSafely("onAudioFocusRequested failed", err);
        }
    }

    /**
     * Hook invoked right before {@code AudioFocusHandler} schedules its {@code 2000ms}
     * communication-device timeout runnable. Tightens the wait to {@value #FAST_SCO_TIMEOUT_MS}ms
     * in {@code earbuds_fast} mode so flaky TWS earbuds don't freeze dictation for 2 seconds.
     */
    public static long resolveScoTimeoutMs(long stockTimeoutMs) {
        try {
            Context ctx = resolveContext(null);
            if (ctx != null
                    && RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(
                            RamblerEnhancementsSettings.readBluetoothAudioMode(ctx))) {
                return stockTimeoutMs > 0L
                        ? Math.min(stockTimeoutMs, FAST_SCO_TIMEOUT_MS)
                        : FAST_SCO_TIMEOUT_MS;
            }
        } catch (Throwable err) {
            logWarningSafely("resolveScoTimeoutMs failed", err);
        }
        return stockTimeoutMs;
    }

    /**
     * Hook replacing Gboard's immediate {@code AudioManager.clearCommunicationDevice()} call in
     * {@code AudioFocusHandler.releaseFocus()}.
     *
     * <p>In {@code earbuds_fast} mode, defers clearing the Bluetooth SCO communication device for
     * the configured keep-warm grace window (default 30s) so back-to-back utterances start in 0ms.
     * In {@code phone_mic} or {@code stock} mode, clears immediately.</p>
     */
    public static void handleClearCommunicationDevice(AudioManager audioManager) {
        if (audioManager == null) {
            return;
        }
        try {
            Context ctx = resolveContext(null);
            if (inputViewVisible
                    && ctx != null
                    && RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(
                            RamblerEnhancementsSettings.readBluetoothAudioMode(ctx))) {
                long delayMs =
                        RamblerEnhancementsSettings.readBluetoothScoKeepWarmSec(ctx) * 1000L;
                scheduleDeferredClear(audioManager, delayMs);
                return;
            }
            cancelPendingClearLockedOnly();
            clearCommunicationDeviceNow(audioManager);
        } catch (Throwable err) {
            logWarningSafely("handleClearCommunicationDevice failed", err);
            clearCommunicationDeviceNow(audioManager);
        }
    }

    /**
     * Immediately releases any keep-warm Bluetooth SCO communication device (invoked when the
     * keyboard closes or when the user switches away from {@code earbuds_fast} mode) so stereo
     * A2DP media playback resumes right away.
     */
    public static void flushPendingClearIfAny() {
        final AudioManager am;
        synchronized (CLEAR_LOCK) {
            Runnable existing = pendingClearRunnable;
            pendingClearRunnable = null;
            if (existing != null) {
                removeCallbackSafely(existing);
            }
            am = pendingClearAudioManagerRef.get();
            pendingClearAudioManagerRef = new WeakReference<AudioManager>(null);
        }
        if (am != null) {
            clearCommunicationDeviceNow(am);
        }
    }

    /**
     * Pure-Java audio routing policy for {@code phone_mic} mode:
     * <ul>
     *   <li>Returns {@code -1} (no override) if a wired or USB headset/mic is connected.</li>
     *   <li>Returns {@code -1} (no override) if no Bluetooth audio device is connected.</li>
     *   <li>Returns the first {@code TYPE_BUILTIN_MIC} device ID when Bluetooth audio is connected
     *       and no wired/USB headset is present.</li>
     * </ul>
     */
    public static int decidePreferredBuiltInMicId(
            List<DeviceDescriptor> inputDevices,
            List<DeviceDescriptor> outputDevices) {
        if (inputDevices == null || inputDevices.isEmpty()) {
            return -1;
        }
        boolean hasBluetooth = false;
        int builtInMicId = -1;
        for (DeviceDescriptor dev : inputDevices) {
            if (dev == null) {
                continue;
            }
            if (isWiredOrUsbInputDevice(dev.type)) {
                return -1;
            }
            if (isBluetoothAudioDevice(dev.type)) {
                hasBluetooth = true;
            }
            if (dev.type == AudioDeviceInfo.TYPE_BUILTIN_MIC && builtInMicId < 0) {
                builtInMicId = dev.id;
            }
        }
        if (!hasBluetooth && outputDevices != null) {
            for (DeviceDescriptor dev : outputDevices) {
                if (dev == null) {
                    continue;
                }
                if (isBluetoothAudioDevice(dev.type)) {
                    hasBluetooth = true;
                    break;
                }
            }
        }
        return (hasBluetooth && builtInMicId >= 0) ? builtInMicId : -1;
    }

    public static boolean isBluetoothAudioDevice(int deviceType) {
        return deviceType == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                || deviceType == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                || deviceType == TYPE_BLE_HEADSET_COMPAT
                || deviceType == TYPE_BLE_SPEAKER_COMPAT
                || deviceType == TYPE_HEARING_AID_COMPAT;
    }

    public static boolean isWiredOrUsbInputDevice(int deviceType) {
        return deviceType == AudioDeviceInfo.TYPE_WIRED_HEADSET
                || deviceType == AudioDeviceInfo.TYPE_USB_HEADSET
                || deviceType == AudioDeviceInfo.TYPE_USB_DEVICE;
    }

    public static boolean isWiredOrUsbOutputDevice(int deviceType) {
        return deviceType == AudioDeviceInfo.TYPE_WIRED_HEADSET
                || deviceType == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                || deviceType == AudioDeviceInfo.TYPE_USB_HEADSET
                || deviceType == AudioDeviceInfo.TYPE_USB_DEVICE;
    }

    static boolean hasPendingClearForTesting() {
        synchronized (CLEAR_LOCK) {
            return pendingClearRunnable != null;
        }
    }

    private static List<DeviceDescriptor> toDescriptors(AudioDeviceInfo[] devices) {
        List<DeviceDescriptor> list = new ArrayList<DeviceDescriptor>();
        if (devices == null) {
            return list;
        }
        for (AudioDeviceInfo dev : devices) {
            if (dev != null) {
                list.add(new DeviceDescriptor(dev.getId(), dev.getType()));
            }
        }
        return list;
    }

    private static void scheduleDeferredClear(final AudioManager audioManager, long delayMs) {
        long clampedDelay = Math.max(1000L, delayMs);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                final AudioManager target;
                synchronized (CLEAR_LOCK) {
                    if (pendingClearRunnable != this) {
                        return;
                    }
                    pendingClearRunnable = null;
                    target = pendingClearAudioManagerRef.get();
                    pendingClearAudioManagerRef = new WeakReference<AudioManager>(null);
                }
                if (target != null) {
                    clearCommunicationDeviceNow(target);
                }
            }
        };
        synchronized (CLEAR_LOCK) {
            if (pendingClearRunnable != null) {
                removeCallbackSafely(pendingClearRunnable);
            }
            pendingClearRunnable = task;
            pendingClearAudioManagerRef = new WeakReference<AudioManager>(audioManager);
            postDelayedSafely(task, clampedDelay);
        }
    }

    private static void cancelPendingClearLockedOnly() {
        synchronized (CLEAR_LOCK) {
            if (pendingClearRunnable != null) {
                removeCallbackSafely(pendingClearRunnable);
                pendingClearRunnable = null;
            }
            pendingClearAudioManagerRef = new WeakReference<AudioManager>(null);
        }
    }

    private static void clearCommunicationDeviceNow(AudioManager audioManager) {
        if (audioManager == null) {
            return;
        }
        ClearDeviceAction override = clearActionOverrideForTesting;
        if (override != null) {
            override.clear(audioManager);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                audioManager.clearCommunicationDevice();
            } catch (Throwable err) {
                logWarningSafely("clearCommunicationDevice failed", err);
            }
        }
    }

    private static void postDelayedSafely(Runnable task, long delayMs) {
        DelayScheduler override = schedulerOverrideForTesting;
        if (override != null) {
            override.postDelayed(task, delayMs);
            return;
        }
        Handler h = resolveMainHandler();
        if (h != null) {
            h.postDelayed(task, delayMs);
        }
    }

    private static void removeCallbackSafely(Runnable task) {
        DelayScheduler override = schedulerOverrideForTesting;
        if (override != null) {
            override.removeCallbacks(task);
            return;
        }
        Handler h = resolveMainHandler();
        if (h != null) {
            h.removeCallbacks(task);
        }
    }

    private static Handler resolveMainHandler() {
        Handler existing = cachedMainHandler;
        if (existing != null) {
            return existing;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main == null) {
                return null;
            }
            Handler created = new Handler(main);
            cachedMainHandler = created;
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Context resolveContext(Context explicit) {
        Context override = contextOverrideForTesting;
        if (override != null) {
            return override;
        }
        if (explicit != null) {
            Context app = explicit.getApplicationContext();
            return app != null ? app : explicit;
        }
        return RamblerFlagRuntime.resolveContext();
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never propagate audio-helper errors into Gboard.
        }
    }
}
