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
 * Eliminates the 2-4s Bluetooth earbuds voice-typing delay across three modes:
 * {@code phone_mic} (pin built-in mic, skip SCO stall), {@code earbuds_fast} (800ms SCO timeout
 * + keep-warm grace window), and {@code stock} (pass-through).
 */
public final class RamblerBluetoothAudioRuntime {
    private static final String TAG = "RamblerBtAudio";
    public static final long FAST_SCO_TIMEOUT_MS = 800L;

    static final int TYPE_BLE_HEADSET_COMPAT = 26;
    static final int TYPE_BLE_SPEAKER_COMPAT = 27;
    static final int TYPE_HEARING_AID_COMPAT = 23;

    private static final Object CLEAR_LOCK = new Object();
    private static volatile Handler cachedMainHandler;
    private static volatile boolean inputViewVisible = true;
    private static Runnable pendingClearRunnable;
    private static WeakReference<AudioManager> pendingClearAudioManagerRef = new WeakReference<>(null);

    interface ClearDeviceAction { void clear(AudioManager audioManager); }

    interface DelayScheduler {
        void postDelayed(Runnable runnable, long delayMs);
        void removeCallbacks(Runnable runnable);
    }

    private static volatile Context contextOverrideForTesting;
    private static volatile ClearDeviceAction clearActionOverrideForTesting;
    private static volatile DelayScheduler schedulerOverrideForTesting;

    public static final class DeviceDescriptor {
        public final int id;
        public final int type;

        public DeviceDescriptor(int id, int type) {
            this.id = id;
            this.type = type;
        }
    }

    private RamblerBluetoothAudioRuntime() {}

    static void setContextForTesting(Context context) { contextOverrideForTesting = context; }
    static void setClearActionForTesting(ClearDeviceAction action) { clearActionOverrideForTesting = action; }
    static void setSchedulerForTesting(DelayScheduler scheduler) { schedulerOverrideForTesting = scheduler; }

    public static void resetForTesting() {
        cancelPendingClearLockedOnly();
        inputViewVisible = true;
        contextOverrideForTesting = null;
        clearActionOverrideForTesting = null;
        schedulerOverrideForTesting = null;
    }

    public static void onInputViewStarted() { inputViewVisible = true; }

    public static void onInputViewClosed() {
        inputViewVisible = false;
        flushPendingClearIfAny();
    }

    public static boolean isEarbudsFastMode(Context context) {
        Context ctx = resolveContext(context);
        return ctx != null && RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(
                RamblerEnhancementsSettings.readBluetoothAudioMode(ctx));
    }

    public static void configureAudioRecordBeforeStart(AudioRecord record) {
        if (record == null) return;
        try {
            Context ctx = resolveContext(null);
            if (ctx == null || !RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC.equals(
                    RamblerEnhancementsSettings.readBluetoothAudioMode(ctx))) {
                return;
            }
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            AudioDeviceInfo[] inputs = am.getDevices(AudioManager.GET_DEVICES_INPUTS);
            AudioDeviceInfo[] outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            int preferredId = decidePreferredBuiltInMicId(toDescriptors(inputs), toDescriptors(outputs));
            if (preferredId < 0 || inputs == null) return;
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

    public static boolean overrideUseBluetoothMic(Context context, boolean stockResult) {
        try {
            Context ctx = resolveContext(context);
            if (ctx == null) return stockResult;
            String mode = RamblerEnhancementsSettings.readBluetoothAudioMode(ctx);
            if (RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC.equals(mode)) return false;
            if (RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode)) return true;
            return stockResult;
        } catch (Throwable err) {
            logWarningSafely("overrideUseBluetoothMic failed", err);
            return stockResult;
        }
    }

    public static void onAudioFocusRequested() {
        try {
            inputViewVisible = true;
            cancelPendingClearLockedOnly();
        } catch (Throwable err) {
            logWarningSafely("onAudioFocusRequested failed", err);
        }
    }

    public static long resolveScoTimeoutMs(long stockTimeoutMs) {
        try {
            if (isEarbudsFastMode(null)) {
                return stockTimeoutMs > 0L
                        ? Math.min(stockTimeoutMs, FAST_SCO_TIMEOUT_MS)
                        : FAST_SCO_TIMEOUT_MS;
            }
        } catch (Throwable err) {
            logWarningSafely("resolveScoTimeoutMs failed", err);
        }
        return stockTimeoutMs;
    }

    public static void handleClearCommunicationDevice(AudioManager audioManager) {
        if (audioManager == null) return;
        try {
            Context ctx = resolveContext(null);
            if (inputViewVisible && isEarbudsFastMode(ctx)) {
                scheduleDeferredClear(
                        audioManager, RamblerEnhancementsSettings.readBluetoothScoKeepWarmSec(ctx) * 1000L);
                return;
            }
            cancelPendingClearLockedOnly();
            clearCommunicationDeviceNow(audioManager);
        } catch (Throwable err) {
            logWarningSafely("handleClearCommunicationDevice failed", err);
            clearCommunicationDeviceNow(audioManager);
        }
    }

    public static void flushPendingClearIfAny() {
        final AudioManager am;
        synchronized (CLEAR_LOCK) {
            Runnable existing = pendingClearRunnable;
            pendingClearRunnable = null;
            if (existing != null) removeCallbackSafely(existing);
            am = pendingClearAudioManagerRef.get();
            pendingClearAudioManagerRef = new WeakReference<>(null);
        }
        if (am != null) clearCommunicationDeviceNow(am);
    }

    public static int decidePreferredBuiltInMicId(
            List<DeviceDescriptor> inputDevices, List<DeviceDescriptor> outputDevices) {
        if (inputDevices == null || inputDevices.isEmpty()) return -1;
        boolean hasBluetooth = false;
        int builtInMicId = -1;
        for (DeviceDescriptor dev : inputDevices) {
            if (dev == null) continue;
            if (isWiredOrUsbInputDevice(dev.type)) return -1;
            if (isBluetoothAudioDevice(dev.type)) hasBluetooth = true;
            if (dev.type == AudioDeviceInfo.TYPE_BUILTIN_MIC && builtInMicId < 0) builtInMicId = dev.id;
        }
        if (!hasBluetooth && outputDevices != null) {
            for (DeviceDescriptor dev : outputDevices) {
                if (dev != null && isBluetoothAudioDevice(dev.type)) {
                    hasBluetooth = true;
                    break;
                }
            }
        }
        return (hasBluetooth && builtInMicId >= 0) ? builtInMicId : -1;
    }

    public static boolean isBluetoothAudioDevice(int deviceType) {
        return switch (deviceType) {
            case AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                    TYPE_BLE_HEADSET_COMPAT, TYPE_BLE_SPEAKER_COMPAT, TYPE_HEARING_AID_COMPAT -> true;
            default -> false;
        };
    }

    public static boolean isWiredOrUsbInputDevice(int deviceType) {
        return switch (deviceType) {
            case AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_USB_HEADSET,
                    AudioDeviceInfo.TYPE_USB_DEVICE -> true;
            default -> false;
        };
    }

    public static boolean isWiredOrUsbOutputDevice(int deviceType) {
        return isWiredOrUsbInputDevice(deviceType) || deviceType == AudioDeviceInfo.TYPE_WIRED_HEADPHONES;
    }

    static boolean hasPendingClearForTesting() {
        synchronized (CLEAR_LOCK) { return pendingClearRunnable != null; }
    }

    private static List<DeviceDescriptor> toDescriptors(AudioDeviceInfo[] devices) {
        List<DeviceDescriptor> list = new ArrayList<>();
        if (devices != null) {
            for (AudioDeviceInfo dev : devices) {
                if (dev != null) list.add(new DeviceDescriptor(dev.getId(), dev.getType()));
            }
        }
        return list;
    }

    private static void scheduleDeferredClear(AudioManager audioManager, long delayMs) {
        long clampedDelay = Math.max(1000L, delayMs);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                final AudioManager target;
                synchronized (CLEAR_LOCK) {
                    if (pendingClearRunnable != this) return;
                    pendingClearRunnable = null;
                    target = pendingClearAudioManagerRef.get();
                    pendingClearAudioManagerRef = new WeakReference<>(null);
                }
                if (target != null) clearCommunicationDeviceNow(target);
            }
        };
        synchronized (CLEAR_LOCK) {
            if (pendingClearRunnable != null) removeCallbackSafely(pendingClearRunnable);
            pendingClearRunnable = task;
            pendingClearAudioManagerRef = new WeakReference<>(audioManager);
            postDelayedSafely(task, clampedDelay);
        }
    }

    private static void cancelPendingClearLockedOnly() {
        synchronized (CLEAR_LOCK) {
            if (pendingClearRunnable != null) {
                removeCallbackSafely(pendingClearRunnable);
                pendingClearRunnable = null;
            }
            pendingClearAudioManagerRef = new WeakReference<>(null);
        }
    }

    private static void clearCommunicationDeviceNow(AudioManager audioManager) {
        if (audioManager == null) return;
        ClearDeviceAction override = clearActionOverrideForTesting;
        if (override != null) {
            override.clear(audioManager);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try { audioManager.clearCommunicationDevice(); }
            catch (Throwable err) { logWarningSafely("clearCommunicationDevice failed", err); }
        }
    }

    private static void postDelayedSafely(Runnable task, long delayMs) {
        DelayScheduler override = schedulerOverrideForTesting;
        if (override != null) {
            override.postDelayed(task, delayMs);
            return;
        }
        Handler h = resolveMainHandler();
        if (h != null) h.postDelayed(task, delayMs);
    }

    private static void removeCallbackSafely(Runnable task) {
        DelayScheduler override = schedulerOverrideForTesting;
        if (override != null) {
            override.removeCallbacks(task);
            return;
        }
        Handler h = resolveMainHandler();
        if (h != null) h.removeCallbacks(task);
    }

    private static Handler resolveMainHandler() {
        Handler existing = cachedMainHandler;
        if (existing != null) return existing;
        try {
            Looper main = Looper.getMainLooper();
            return main == null ? null : (cachedMainHandler = new Handler(main));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Context resolveContext(Context explicit) {
        Context override = contextOverrideForTesting;
        if (override != null) return override;
        if (explicit != null) {
            Context app = explicit.getApplicationContext();
            return app != null ? app : explicit;
        }
        return RamblerFlagRuntime.resolveContext();
    }

    private static void logWarningSafely(String message, Throwable err) {
        try { Log.w(TAG, message, err); } catch (Throwable ignored) {}
    }
}
