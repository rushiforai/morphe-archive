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

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/** Eliminates the 2-4s Bluetooth earbuds voice-typing delay across phone_mic, earbuds_fast, and stock modes. */
public final class RamblerBluetoothAudioRuntime {
    private static final String TAG = "RamblerBtAudio";
    public static final long FAST_SCO_TIMEOUT_MS = 800L;
    static final int TYPE_BLE_HEADSET_COMPAT = 26, TYPE_BLE_SPEAKER_COMPAT = 27, TYPE_HEARING_AID_COMPAT = 23;

    private static final Object CLEAR_LOCK = new Object();
    private static volatile Handler cachedMainHandler;
    private static volatile boolean inputViewVisible = true;
    private static Runnable pendingClearRunnable;
    private static WeakReference<AudioManager> pendingClearAudioManagerRef = new WeakReference<>(null);

    interface ClearDeviceAction { void clear(AudioManager audioManager); }
    interface DelayScheduler { void postDelayed(Runnable runnable, long delayMs); void removeCallbacks(Runnable runnable); }

    private static volatile Context contextOverrideForTesting;
    private static volatile ClearDeviceAction clearActionOverrideForTesting;
    private static volatile DelayScheduler schedulerOverrideForTesting;

    public static final class DeviceDescriptor {
        public final int id, type;
        public DeviceDescriptor(int id, int type) { this.id = id; this.type = type; }
    }

    private RamblerBluetoothAudioRuntime() {}
    static void setContextForTesting(Context c) { contextOverrideForTesting = c; }
    static void setClearActionForTesting(ClearDeviceAction a) { clearActionOverrideForTesting = a; }
    static void setSchedulerForTesting(DelayScheduler s) { schedulerOverrideForTesting = s; }

    public static void resetForTesting() {
        flushOrCancelPendingClear(false);
        inputViewVisible = true; contextOverrideForTesting = null; clearActionOverrideForTesting = null; schedulerOverrideForTesting = null;
    }

    public static void onInputViewStarted() { inputViewVisible = true; }
    public static void onInputViewClosed() { inputViewVisible = false; flushPendingClearIfAny(); }
    public static boolean isEarbudsFastMode(Context context) {
        Context ctx = resolveContext(context);
        return ctx != null && RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(RamblerEnhancementsSettings.readBluetoothAudioMode(ctx));
    }

    public static void configureAudioRecordBeforeStart(AudioRecord record) {
        if (record == null) return;
        try {
            Context ctx = resolveContext(null);
            if (ctx == null || !RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC.equals(RamblerEnhancementsSettings.readBluetoothAudioMode(ctx))) return;
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            AudioDeviceInfo[] inputs = am.getDevices(AudioManager.GET_DEVICES_INPUTS);
            int preferredId = decidePreferredBuiltInMicId(toDescriptors(inputs), toDescriptors(am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)));
            if (preferredId >= 0 && inputs != null) {
                for (AudioDeviceInfo dev : inputs) if (dev != null && dev.getId() == preferredId) { record.setPreferredDevice(dev); return; }
            }
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "configureAudioRecordBeforeStart failed", err); }
    }

    public static boolean overrideUseBluetoothMic(Context context, boolean stockResult) {
        try {
            Context ctx = resolveContext(context);
            if (ctx == null) return stockResult;
            String mode = RamblerEnhancementsSettings.readBluetoothAudioMode(ctx);
            if (RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC.equals(mode)) return false;
            return RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST.equals(mode) || stockResult;
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "overrideUseBluetoothMic failed", err); return stockResult; }
    }

    public static void onAudioFocusRequested() {
        try { inputViewVisible = true; flushOrCancelPendingClear(false); }
        catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "onAudioFocusRequested failed", err); }
    }

    public static long resolveScoTimeoutMs(long stockTimeoutMs) {
        try { if (isEarbudsFastMode(null)) return stockTimeoutMs > 0L ? Math.min(stockTimeoutMs, FAST_SCO_TIMEOUT_MS) : FAST_SCO_TIMEOUT_MS; }
        catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "resolveScoTimeoutMs failed", err); }
        return stockTimeoutMs;
    }

    public static void handleClearCommunicationDevice(AudioManager audioManager) {
        if (audioManager == null) return;
        try {
            Context ctx = resolveContext(null);
            if (inputViewVisible && isEarbudsFastMode(ctx)) {
                scheduleDeferredClear(audioManager, RamblerEnhancementsSettings.readBluetoothScoKeepWarmSec(ctx) * 1000L);
                return;
            }
            flushOrCancelPendingClear(false); clearCommunicationDeviceNow(audioManager);
        } catch (Throwable err) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "handleClearCommunicationDevice failed", err);
            clearCommunicationDeviceNow(audioManager);
        }
    }

    public static void flushPendingClearIfAny() { flushOrCancelPendingClear(true); }

    private static void flushOrCancelPendingClear(boolean clearNow) {
        final AudioManager am;
        synchronized (CLEAR_LOCK) {
            Runnable existing = pendingClearRunnable; pendingClearRunnable = null;
            if (existing != null) updateSchedule(existing, -1L);
            am = clearNow ? pendingClearAudioManagerRef.get() : null;
            pendingClearAudioManagerRef = new WeakReference<>(null);
        }
        if (am != null) clearCommunicationDeviceNow(am);
    }

    public static int decidePreferredBuiltInMicId(List<DeviceDescriptor> inputs, List<DeviceDescriptor> outputs) {
        if (inputs == null || inputs.isEmpty()) return -1;
        boolean hasBt = false; int builtInId = -1;
        for (DeviceDescriptor d : inputs) {
            if (d == null) continue;
            if (isWiredOrUsbInputDevice(d.type)) return -1;
            if (isBluetoothAudioDevice(d.type)) hasBt = true;
            if (d.type == AudioDeviceInfo.TYPE_BUILTIN_MIC && builtInId < 0) builtInId = d.id;
        }
        if (!hasBt && outputs != null) {
            for (DeviceDescriptor d : outputs) if (d != null && isBluetoothAudioDevice(d.type)) { hasBt = true; break; }
        }
        return (hasBt && builtInId >= 0) ? builtInId : -1;
    }

    public static boolean isBluetoothAudioDevice(int t) {
        return t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                || t == TYPE_BLE_HEADSET_COMPAT || t == TYPE_BLE_SPEAKER_COMPAT || t == TYPE_HEARING_AID_COMPAT;
    }
    public static boolean isWiredOrUsbInputDevice(int t) {
        return t == AudioDeviceInfo.TYPE_WIRED_HEADSET || t == AudioDeviceInfo.TYPE_USB_HEADSET || t == AudioDeviceInfo.TYPE_USB_DEVICE;
    }
    public static boolean isWiredOrUsbOutputDevice(int t) { return isWiredOrUsbInputDevice(t) || t == AudioDeviceInfo.TYPE_WIRED_HEADPHONES; }
    static boolean hasPendingClearForTesting() { synchronized (CLEAR_LOCK) { return pendingClearRunnable != null; } }

    private static List<DeviceDescriptor> toDescriptors(AudioDeviceInfo[] devices) {
        List<DeviceDescriptor> list = new ArrayList<>();
        if (devices != null) for (AudioDeviceInfo dev : devices) if (dev != null) list.add(new DeviceDescriptor(dev.getId(), dev.getType()));
        return list;
    }

    private static void scheduleDeferredClear(AudioManager audioManager, long delayMs) {
        Runnable task = new Runnable() {
            @Override public void run() {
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
            if (pendingClearRunnable != null) updateSchedule(pendingClearRunnable, -1L);
            pendingClearRunnable = task;
            pendingClearAudioManagerRef = new WeakReference<>(audioManager);
            updateSchedule(task, Math.max(1000L, delayMs));
        }
    }

    private static void clearCommunicationDeviceNow(AudioManager am) {
        if (am == null) return;
        ClearDeviceAction override = clearActionOverrideForTesting;
        if (override != null) { override.clear(am); return; }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try { am.clearCommunicationDevice(); }
            catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "clearCommunicationDevice failed", err); }
        }
    }

    private static void updateSchedule(Runnable task, long delayMs) {
        DelayScheduler override = schedulerOverrideForTesting;
        if (override != null) { if (delayMs >= 0L) override.postDelayed(task, delayMs); else override.removeCallbacks(task); return; }
        Handler h = cachedMainHandler;
        if (h == null) {
            try { Looper main = Looper.getMainLooper(); if (main != null) h = cachedMainHandler = new Handler(main); }
            catch (Throwable ignored) {}
        }
        if (h != null) { if (delayMs >= 0L) h.postDelayed(task, delayMs); else h.removeCallbacks(task); }
    }

    private static Context resolveContext(Context explicit) {
        Context override = contextOverrideForTesting;
        if (override != null) return override;
        if (explicit != null) { Context app = explicit.getApplicationContext(); return app != null ? app : explicit; }
        return RamblerFlagRuntime.resolveContext();
    }
}
