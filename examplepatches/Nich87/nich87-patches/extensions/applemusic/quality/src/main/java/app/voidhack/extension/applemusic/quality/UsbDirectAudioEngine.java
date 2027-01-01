package app.voidhack.extension.applemusic.quality;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.quality.UsbDirectLifecyclePolicy.EosDrain;
import app.voidhack.extension.applemusic.quality.UsbDirectLifecyclePolicy.SinkFormat;
import app.voidhack.extension.applemusic.quality.UsbAudioDescriptorParser.PlaybackFailure;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.ContentObserver;
import android.hardware.usb.UsbConfiguration;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Userspace USB Audio Class (UAC 1.0 / UAC 2.0) exclusive bit-perfect audio engine.
 *
 * Routes music PCM around Android's AudioTrack, AudioFlinger, and vendor USB Audio HAL
 * via Linux usbdevfs isochronous transfers (libvoidhack_usb_audio.so), enabling true
 * bit-perfect playback even on phones whose HAL does not expose Android 14's
 * MIXER_BEHAVIOR_BIT_PERFECT.
 */
public final class UsbDirectAudioEngine {
    private static final String TAG = "VoidhackUsbDirect";
    private static final String PREFS_NAME = "voidhack_audio_quality";
    private static final String KEY_USB_DIRECT_ENABLED = "usb_direct_driver_enabled";
    private static final String ACTION_USB_PERMISSION_SUFFIX = ".VOIDHACK_USB_AUDIO_PERMISSION";
    private static final String ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION";
    private static final String ACTION_STREAM_MUTE_CHANGED = "android.media.STREAM_MUTE_CHANGED_ACTION";
    private static final String EXTRA_VOLUME_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE";

    public static final long POSITION_NOT_HANDLED = Long.MIN_VALUE + 1L;
    public static final String ERR_NONE = "";
    public static final String ERR_NO_NATIVE = "NO_NATIVE";
    public static final String ERR_NO_PERMISSION = "NO_PERMISSION";
    public static final String ERR_UAC3_UNSUPPORTED = "UAC3_UNSUPPORTED";
    public static final String ERR_RATE_UNSUPPORTED = "RATE_UNSUPPORTED";
    public static final String ERR_CHANNEL_UNSUPPORTED = "CHANNEL_UNSUPPORTED";
    public static final String ERR_DESCRIPTOR_FAILED = "DESCRIPTOR_FAILED";
    public static final String ERR_OPEN_FAILED = "OPEN_FAILED";

    public static final String ERR_SETUP_FAILED = "SETUP_FAILED";
    public static final String ERR_STREAM_FAILED = "STREAM_FAILED";
    public static final String ERR_RECOVERY_NEEDED = "RECOVERY_NEEDED";

    private static final int QUEUE_CAPACITY = 128;
    private static final int QUEUE_BACKPRESSURE_THRESHOLD = 16;
    private static final long DETACH_PAUSE_HOLD_MS = 600L;
    private static final long RECENT_WORKER_FAILURE_WINDOW_MS = 2000L;

    private static final Object LOCK = new Object();
    private static final Object CTRL_LOCK = new Object();
    private static final Object NATIVE_HANDLE_LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService CTRL_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "VoidhackUsbControl");
        t.setDaemon(true);
        return t;
    });
    private static final UsbDirectLifecyclePolicy.SinkOwnership OWNERSHIP =
            new UsbDirectLifecyclePolicy.SinkOwnership();

    private static volatile Context appContext;
    private static volatile boolean prefLoaded;
    private static volatile boolean usbDirectEnabled;
    private static volatile boolean usbReceiverRegistered;
    private static volatile boolean volumeObserverRegistered;

    // Hardware UAC Feature Unit volume state (zero PCM modification!)
    private static volatile boolean hwVolumeSupported;
    private static volatile boolean hwVolumeUsePerChannel;
    private static volatile int hwVolumeMinDb256;
    private static volatile int hwVolumeMaxDb256;
    private static volatile int hwVolumeResDb256 = 256;
    private static volatile int hwVolumeCurrentDb256;
    private static volatile boolean hwVolumeMuted;
    private static volatile float hwVolumePercent = 50f;
    private static volatile int lastSyncedStreamVol = -1;
    private static volatile boolean lastSyncedStreamMuted;
    private static final UsbVolumeQueue VOLUME_WRITES = new UsbVolumeQueue();
    private static final AtomicBoolean RECONCILE_SCHEDULED = new AtomicBoolean();
    private static final UsbAudioDescriptorParser.UnsupportedPlayback UNSUPPORTED_PLAYBACK =
            new UsbAudioDescriptorParser.UnsupportedPlayback();

    // Active USB hardware connection & stream state (guarded by LOCK for mutation)
    private static volatile WeakReference<BroadcastReceiver> activeNoisyReceiverRef = new WeakReference<>(null);
    private static long attempt;
    private static UsbConfiguration openConfig;
    private static volatile UsbDevice openDevice;
    private static volatile UsbDeviceConnection openConnection;
    private static InterfaceClaims openClaims;
    private static final UsbDirectLifecyclePolicy.RecoveryState RECOVERY = new UsbDirectLifecyclePolicy.RecoveryState();
    // Recovery interface numbers are meaningful only in the configuration whose drivers we detached.
    private static final Map<Integer, Integer> recoveryConfigs = new HashMap<>();
    private static final AtomicLong toggleGeneration = new AtomicLong();

    private static final class InterfaceClaims {
        final UsbDirectLifecyclePolicy.DriverBindings bindings = new UsbDirectLifecyclePolicy.DriverBindings();
        final Set<Integer> attempted = new LinkedHashSet<>();
        final Map<Integer, UsbAudioDescriptorParser.Uac2RateTable> ratesByClock = new HashMap<>();
        Set<Integer> functionInterfaces = Collections.emptySet();
        UsbInterface control;
        UsbInterface streaming;
        boolean releaseFailed;

        void snapshotDrivers(UsbConfiguration config, int fd) {
            for (int id : audioInterfaceIds(config)) {
                bindings.remember(id, UsbDirectNative.nativeHasKernelDriver(fd, id));
            }
        }

        boolean claim(UsbDeviceConnection conn, UsbInterface iface) {
            // Android can detach the kernel driver even when the forced claim returns false.
            attempted.add(iface.getId());
            try {
                return conn.claimInterface(iface, true);
            } catch (RuntimeException e) {
                PatchLog.e(TAG, "failure attempt=" + attempt + " op=claimInterface id=" + iface.getId(), e);
                throw e;
            }
        }
    }
    private static volatile UsbAudioDescriptorParser.ParsedUsbAudioDevice parsedDevice;
    private static volatile UsbAudioDescriptorParser.FeatureUnitInfo activeFeatureUnit;
    private static UsbAudioDescriptorParser.AltSettingInfo activeAlt;
    // JNI readers hold NATIVE_HANDLE_LOCK. Teardown unpublishes the handle before stopping the worker.
    private static long nativeHandle;
    private static volatile StreamingWorker worker;

    // Live telemetry & playback clock state
    private static volatile boolean claimingOrActive;
    private static volatile boolean reconnectingKernelDriver;
    private static volatile long pausingAfterDetachUntilMs;
    private static volatile long lastUnexpectedWorkerFailureAtMs;
    private static volatile boolean lastUnexpectedWorkerFailureWasPlaying;
    private static volatile boolean streamActive;
    private static volatile boolean sinkPlaying;
    private static volatile int activeSampleRateHz;
    private static volatile int activeChannelCount;
    private static volatile int activeBitDepth;
    private static volatile int activeSourceBitDepth;
    private static volatile int activeSubslotBytes;
    private static volatile int activeUacVersion;
    private static volatile int activeMaxBitDepth;
    private static volatile int activeMaxSampleRateHz;
    private static volatile String activeDeviceName = "";
    private static volatile String lastErrorReason = ERR_NONE;
    private static volatile int lastErrorRateHz;

    private static volatile boolean startMediaTimeNeedsInit = true;
    private static volatile long startMediaTimeUs;
    private static volatile long lastReportedFrames;
    private static final AtomicInteger EXPECTED_FLUSH_SEQ = new AtomicInteger(0);
    private static final AtomicInteger COMPLETED_FLUSH_SEQ = new AtomicInteger(0);

    private static final UsbDirectLifecyclePolicy.RetryState RETRY = new UsbDirectLifecyclePolicy.RetryState();

    private static final class PreparationFailure extends Exception {
        final PlaybackFailure reason;

        PreparationFailure(PlaybackFailure reason) {
            super(reason.name());
            this.reason = reason;
        }
    }

    private UsbDirectAudioEngine() {}

    public static final class StatusSnapshot {
        public final boolean nativeLoaded;
        public final boolean deviceAttached;
        public final boolean permissionGranted;
        public final boolean settingEnabled;
        public final boolean streamActive;
        public final String deviceName;
        public final int uacVersion;
        public final int sampleRateHz;
        public final int bitDepth;
        public final int subslotBytes;
        public final int measuredRateHz;
        public final int maxBitDepth;
        public final int maxSampleRateHz;
        public final String errorReason;
        public final int errorRateHz;
        public final boolean hwVolumeSupported;
        public final boolean hwVolumeMuted;
        public final int hwVolumeDb256;
        public final int hwVolumeMinDb256;
        public final int hwVolumeMaxDb256;
        public final float hwVolumePercent;

        StatusSnapshot(
                boolean nativeLoaded,
                boolean deviceAttached,
                boolean permissionGranted,
                boolean settingEnabled,
                boolean streamActive,
                String deviceName,
                int uacVersion,
                int sampleRateHz,
                int bitDepth,
                int subslotBytes,
                int measuredRateHz,
                int maxBitDepth,
                int maxSampleRateHz,
                String errorReason,
                int errorRateHz,
                boolean hwVolumeSupported,
                boolean hwVolumeMuted,
                int hwVolumeDb256,
                int hwVolumeMinDb256,
                int hwVolumeMaxDb256,
                float hwVolumePercent) {
            this.nativeLoaded = nativeLoaded;
            this.deviceAttached = deviceAttached;
            this.permissionGranted = permissionGranted;
            this.settingEnabled = settingEnabled;
            this.streamActive = streamActive;
            this.deviceName = deviceName;
            this.uacVersion = uacVersion;
            this.sampleRateHz = sampleRateHz;
            this.bitDepth = bitDepth;
            this.subslotBytes = subslotBytes;
            this.measuredRateHz = measuredRateHz;
            this.maxBitDepth = maxBitDepth;
            this.maxSampleRateHz = maxSampleRateHz;
            this.errorReason = errorReason;
            this.errorRateHz = errorRateHz;
            this.hwVolumeSupported = hwVolumeSupported;
            this.hwVolumeMuted = hwVolumeMuted;
            this.hwVolumeDb256 = hwVolumeDb256;
            this.hwVolumeMinDb256 = hwVolumeMinDb256;
            this.hwVolumeMaxDb256 = hwVolumeMaxDb256;
            this.hwVolumePercent = hwVolumePercent;
        }
    }

    // =========================================================================
    // Initialization, Preferences & Permissions
    // =========================================================================

    static void initialize(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app;
        loadPreferenceIfNeeded(app);
        ensureUsbBroadcastReceiverRegistered(app);
        ensureVolumeObserverRegistered(app);
    }

    static boolean isEnabled(Context context) {
        if (context != null && appContext == null) {
            appContext = context.getApplicationContext();
        }
        loadPreferenceIfNeeded(appContext);
        return usbDirectEnabled;
    }

    static boolean isSettingEnabledFast() {
        loadPreferenceIfNeeded(appContext);
        return usbDirectEnabled;
    }

    static boolean isStreamOrClaimActiveFast() {
        if (!streamActive && !claimingOrActive && !reconnectingKernelDriver) return false;
        UsbDevice device = openDevice;
        return RETRY.allowsCrossFadeSuppression(device != null ? device.getDeviceId() : -1);
    }

    static Object getActiveSink() {
        return OWNERSHIP.currentOwner();
    }

    static boolean isReadyForCrossFadeSuppression(Context context) {
        if (!isSettingEnabledFast() || !UsbDirectNative.isAvailable()) return false;
        if (isStreamOrClaimActiveFast()) return true;
        UsbHardwareProbe probe = probeUsbAudioHardware(context, null);
        if (!probe.querySucceeded || probe.device == null || !probe.hasPermission) return false;
        int deviceId = probe.device.getDeviceId();
        return RETRY.allowsCrossFadeSuppression(deviceId)
                && UNSUPPORTED_PLAYBACK.configurationFor(deviceId) == 0 && !RECOVERY.needsRecovery(deviceId);
    }

    static void setEnabled(Context context, boolean enabled) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
        long gen;
        synchronized (toggleGeneration) {
            if (usbDirectEnabled != enabled) RETRY.clear();
            usbDirectEnabled = enabled;
            prefLoaded = true;
            persistEnabled(appContext, enabled);
            gen = toggleGeneration.incrementAndGet();
            lastErrorReason = ERR_NONE;
            lastErrorRateHz = 0;
            lastUnexpectedWorkerFailureAtMs = 0L;
            lastUnexpectedWorkerFailureWasPlaying = false;
            if (enabled) pausingAfterDetachUntilMs = 0L;
        }
        CTRL_EXECUTOR.execute(() -> {
            synchronized (LOCK) {
                if (gen != toggleGeneration.get()) return;
                if (UsbDirectLifecyclePolicy.shouldRunDisable(gen, toggleGeneration.get(), usbDirectEnabled)) {
                    reconnectingKernelDriver = true;
                    try {
                        if (openConnection != null) {
                            boolean attached = !Boolean.FALSE.equals(devicePresent(appContext, openDevice.getDeviceId()));
                            if (!UsbDirectLifecyclePolicy.shouldRunDisable(gen, toggleGeneration.get(), usbDirectEnabled)) return;
                            releaseAllLocked(attached);
                        }
                        if (gen == toggleGeneration.get()) recoverDisruptedDevicesLocked();
                    } finally {
                        reconnectingKernelDriver = false;
                    }
                }
            }
            if (gen != toggleGeneration.get()) return;
            if (enabled && AudioQualityBitPerfect.isExclusiveUsbEnabled(appContext)) {
                AudioQualityBitPerfect.setExclusiveUsbEnabled(appContext, false);
            }
            AudioQualityBitPerfect.requestReconfigure();
            AudioQualityMonitor.notifyUsbDirectStateChanged();
        });
    }

    private static void recoverDisruptedDevicesLocked() {
        Set<Integer> pending = RECOVERY.deviceIds();
        if (pending.isEmpty()) return;
        try {
            UsbManager um = (UsbManager) appContext.getSystemService(Context.USB_SERVICE);
            if (um == null) return;
            for (UsbDevice dev : um.getDeviceList().values()) {
                int id = dev.getDeviceId();
                if (pending.remove(id) && reconnectOnFreshConnection(dev, recoveryConfigs.getOrDefault(id, 0),
                        RECOVERY.interfacesFor(id))) {
                    clearRecovery(id);
                }
            }
            for (int absent : pending) clearRecovery(absent);
        } catch (Throwable e) {
            PatchLog.w(TAG, "Could not enumerate USB devices for recovery", e);
        }
    }

    private static void clearRecovery(int deviceId) {
        recoveryConfigs.remove(deviceId);
        RECOVERY.recoveredOrDetached(deviceId);
    }

    private static boolean reconnectOnFreshConnection(UsbDevice dev, int expectedConfig, Set<Integer> ids) {
        try {
            UsbManager um = (UsbManager) appContext.getSystemService(Context.USB_SERVICE);
            if (um == null || !um.hasPermission(dev)) return false;
            UsbDeviceConnection fresh = um.openDevice(dev);
            if (fresh == null) return false;
            try {
                UsbAudioDescriptorParser.ActiveConfiguration active = queryActiveConfiguration(dev, fresh);
                if (active.transferResult != 1) return false;
                int value = active.value;
                if (findConfig(dev, value) == null) return false;
                if (value != expectedConfig) {
                    // A configuration switch by the OS discarded the old interface bindings.
                    PatchLog.i(TAG, "recovery attempt=" + attempt + " oldCfg=" + expectedConfig + " activeCfg=" + value);
                    return true;
                }
                return reconnectDrivers(fresh, ids);
            } finally {
                fresh.close();
            }
        } catch (Throwable t) {
            PatchLog.w(TAG, "Could not reconnect USB kernel driver on a fresh connection", t);
            return false;
        }
    }

    static UsbDevice findConnectedUsbAudioDevice(Context context) {
        return probeUsbAudioHardware(context, null).device;
    }

    static void onAudioDevicesRemoved() {
        Context ctx = appContext;
        if (ctx == null) return;
        CTRL_EXECUTOR.execute(() -> {
            boolean changed = false;
            synchronized (LOCK) {
                for (int id : RECOVERY.deviceIds()) {
                    if (Boolean.FALSE.equals(devicePresent(ctx, id))) {
                        clearRecovery(id);
                        changed = true;
                    }
                }
            }
            if (reconcileSettingWithHardware(ctx) || changed) {
                AudioQualityMonitor.notifyUsbDirectStateChanged();
            }
        });
    }

    private static final class UsbHardwareProbe {
        final boolean querySucceeded;
        final UsbDevice device;
        final boolean hasPermission;

        UsbHardwareProbe(boolean querySucceeded, UsbDevice device, boolean hasPermission) {
            this.querySucceeded = querySucceeded;
            this.device = device;
            this.hasPermission = hasPermission;
        }
    }

    private static UsbHardwareProbe probeUsbAudioHardware(Context context, UsbDevice excludedDevice) {
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        if (ctx == null) return new UsbHardwareProbe(false, null, false);
        try {
            UsbManager um = (UsbManager) ctx.getSystemService(Context.USB_SERVICE);
            if (um == null) return new UsbHardwareProbe(false, null, false);
            Map<String, UsbDevice> map = um.getDeviceList();
            if (map == null || map.isEmpty()) {
                return new UsbHardwareProbe(true, null, false);
            }
            int excludedId = excludedDevice != null ? excludedDevice.getDeviceId() : Integer.MIN_VALUE;
            UsbDevice firstAudio = null;
            for (UsbDevice dev : map.values()) {
                if (dev == null) continue;
                if (excludedDevice != null && dev.getDeviceId() == excludedId) continue;
                if (isUsbAudioPlaybackDevice(dev)) {
                    if (um.hasPermission(dev)) {
                        return new UsbHardwareProbe(true, dev, true);
                    }
                    if (firstAudio == null) {
                        firstAudio = dev;
                    }
                }
            }
            return new UsbHardwareProbe(true, firstAudio, false);
        } catch (Throwable ignored) {
            return new UsbHardwareProbe(false, null, false);
        }
    }

    private static Boolean devicePresent(Context ctx, int deviceId) {
        try {
            UsbManager um = (UsbManager) ctx.getSystemService(Context.USB_SERVICE);
            if (um == null) return null;
            for (UsbDevice device : um.getDeviceList().values()) {
                if (device.getDeviceId() == deviceId) return true;
            }
            return false;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void persistEnabled(Context ctx, boolean enabled) {
        if (ctx == null) return;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            sp.edit().putBoolean(KEY_USB_DIRECT_ENABLED, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void disableUsbDirectSettingLocked() {
        synchronized (toggleGeneration) {
            usbDirectEnabled = false;
            prefLoaded = true;
            RETRY.clear();
            lastErrorReason = ERR_NONE;
            lastErrorRateHz = 0;
            persistEnabled(appContext, false);
            toggleGeneration.incrementAndGet();
        }
    }

    private static void scheduleHardwareReconciliation(Context ctx) {
        if (!RECONCILE_SCHEDULED.compareAndSet(false, true)) return;
        CTRL_EXECUTOR.execute(() -> {
            try {
                if (reconcileSettingWithHardware(ctx)) AudioQualityMonitor.notifyUsbDirectStateChanged();
            } finally {
                RECONCILE_SCHEDULED.set(false);
            }
        });
    }

    private static boolean reconcileSettingWithHardware(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        if (ctx == null) return false;
        synchronized (LOCK) {
            UsbHardwareProbe probe = probeUsbAudioHardware(ctx, null);
            boolean changed = probe.querySucceeded && UNSUPPORTED_PLAYBACK.selectDevice(
                    probe.device == null ? null : probe.device.getDeviceId());
            if (UsbDirectLifecyclePolicy.shouldDisableOnStateCheck(
                    usbDirectEnabled,
                    probe.querySucceeded,
                    probe.device != null,
                    probe.hasPermission,
                    streamActive,
                    claimingOrActive,
                    reconnectingKernelDriver)) {
                PatchLog.i(TAG, "USB DAC disconnected or permission missing; turning off USB Direct setting");
                disableUsbDirectSettingLocked();
                return true;
            }
            return changed;
        }
    }

    static boolean hasUsbPermission(Context context, UsbDevice device) {
        if (device == null) return false;
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        if (ctx == null) return false;
        try {
            UsbManager um = (UsbManager) ctx.getSystemService(Context.USB_SERVICE);
            return um != null && um.hasPermission(device);
        } catch (Throwable ignored) {
            return false;
        }
    }

    interface PermissionCallback {
        void onResult(boolean granted);
    }

    static void requestUsbPermission(Context context, UsbDevice device, PermissionCallback callback) {
        if (context == null || device == null) {
            if (callback != null) callback.onResult(false);
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app;
        UsbManager um = (UsbManager) app.getSystemService(Context.USB_SERVICE);
        if (um == null) {
            if (callback != null) callback.onResult(false);
            return;
        }
        if (um.hasPermission(device)) {
            if (callback != null) callback.onResult(true);
            return;
        }

        final String action = app.getPackageName() + ACTION_USB_PERMISSION_SUFFIX;
        final AtomicBoolean completed = new AtomicBoolean(false);
        final BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                if (intent == null || !action.equals(intent.getAction())) return;
                if (!completed.compareAndSet(false, true)) return;
                try {
                    app.unregisterReceiver(this);
                } catch (Throwable ignored) {
                }
                boolean granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                        || um.hasPermission(device);
                PatchLog.i(TAG, "USB permission result: granted=" + granted + " device=" + safeDeviceName(device));
                if (callback != null) {
                    MAIN.post(() -> callback.onResult(granted));
                }
                AudioQualityMonitor.notifyUsbDirectStateChanged();
            }
        };

        try {
            IntentFilter filter = new IntentFilter(action);
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                app.registerReceiver(receiver, filter);
            }

            Intent permIntent = new Intent(action);
            permIntent.setPackage(app.getPackageName());
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) {
                flags |= PendingIntent.FLAG_MUTABLE;
            }
            PendingIntent pi = PendingIntent.getBroadcast(app, 0x5649, permIntent, flags);
            um.requestPermission(device, pi);

            // Safety cleanup if user dismisses system dialog without result after 60s
            MAIN.postDelayed(() -> {
                if (completed.compareAndSet(false, true)) {
                    try {
                        app.unregisterReceiver(receiver);
                    } catch (Throwable ignored) {
                    }
                    boolean granted = um.hasPermission(device);
                    if (callback != null) callback.onResult(granted);
                }
            }, 60_000L);
        } catch (Throwable t) {
            PatchLog.w(TAG, "requestUsbPermission failed", t);
            if (completed.compareAndSet(false, true)) {
                try {
                    app.unregisterReceiver(receiver);
                } catch (Throwable ignored) {
                }
            }
            if (callback != null) callback.onResult(false);
        }
    }

    static StatusSnapshot captureStatus(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        loadPreferenceIfNeeded(ctx);
        boolean nativeOk = UsbDirectNative.isAvailable();
        UsbHardwareProbe probe = probeUsbAudioHardware(ctx, null);
        if (probe.querySucceeded && ((usbDirectEnabled && !probe.hasPermission)
                || UNSUPPORTED_PLAYBACK.hasDifferentDevice(probe.device == null ? null : probe.device.getDeviceId()))) {
            scheduleHardwareReconciliation(ctx);
        }
        UsbDevice attached = probe.device;
        boolean hasDevice = attached != null;
        boolean hasPerm = hasDevice && probe.hasPermission;
        StreamingWorker current = worker;
        boolean active = streamActive && current != null && current.running && !current.failed;
        int measuredHz = active ? current.measuredRateHz : 0;
        int deviceId = hasDevice ? attached.getDeviceId() : 0;
        String error = lastErrorReason;
        if (hasDevice && UNSUPPORTED_PLAYBACK.configurationFor(deviceId) != 0) error = ERR_UAC3_UNSUPPORTED;
        else if (hasDevice && RECOVERY.needsRecovery(deviceId)) error = ERR_RECOVERY_NEEDED;
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = parsedDevice;

        String devName = active && !activeDeviceName.isEmpty()
                ? activeDeviceName
                : (attached != null ? safeDeviceName(attached) : "");

        return new StatusSnapshot(
                nativeOk,
                hasDevice,
                hasPerm,
                usbDirectEnabled,
                active,
                devName,
                active ? activeUacVersion : (parsed != null ? parsed.uacVersion : 0),
                active ? activeSampleRateHz : 0,
                active ? activeBitDepth : 0,
                active ? activeSubslotBytes : 0,
                measuredHz,
                activeMaxBitDepth,
                activeMaxSampleRateHz,
                error,
                lastErrorRateHz,
                active && hwVolumeSupported,
                active && hwVolumeMuted,
                active ? hwVolumeCurrentDb256 : 0,
                active ? hwVolumeMinDb256 : 0,
                active ? hwVolumeMaxDb256 : 0,
                active ? hwVolumePercent : 0f
        );
    }

    /**
     * Adjusts the USB DAC's hardware UAC Feature Unit volume (0..100%) without
     * modifying PCM audio samples. Keeps Android STREAM_MUSIC in sync cleanly.
     */
    static void setHardwareVolumePercent(Context context, float percent) {
        long generation = VOLUME_WRITES.generation();
        if (!streamActive || !hwVolumeSupported) return;
        float clamped = Math.max(0f, Math.min(100f, percent));
        boolean mute = clamped <= 0.01f;
        int targetDb256 = UsbAudioDescriptorParser.percentToVolumeDb256(
                clamped, hwVolumeMinDb256, hwVolumeMaxDb256, hwVolumeResDb256);

        hwVolumePercent = clamped;
        hwVolumeMuted = mute;
        hwVolumeCurrentDb256 = targetDb256;

        // Sync Android STREAM_MUSIC quietly so physical volume keys pick up from this level
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        if (ctx != null) {
            try {
                AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) {
                    int minV = Build.VERSION.SDK_INT >= 28 ? am.getStreamMinVolume(AudioManager.STREAM_MUSIC) : 0;
                    int maxV = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    if (maxV > minV) {
                        int step = mute ? minV : Math.max(minV + 1, minV + Math.round((clamped / 100f) * (maxV - minV)));
                        step = Math.max(minV, Math.min(maxV, step));
                        lastSyncedStreamVol = step;
                        lastSyncedStreamMuted = mute;
                        am.setStreamVolume(AudioManager.STREAM_MUSIC, step, 0);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        scheduleHardwareVolumeTransfer(generation, targetDb256, mute);
    }

    // =========================================================================
    // Bytecode Hook Entry Points (DefaultAudioSink & NoisyAudioReceiver)
    // =========================================================================

    public static void onNoisyReceiverRegistered(BroadcastReceiver receiver) {
        if (receiver != null) {
            activeNoisyReceiverRef = new WeakReference<>(receiver);
        }
    }

    public static void onNoisyReceiverUnregistered(BroadcastReceiver receiver) {
        BroadcastReceiver current = activeNoisyReceiverRef.get();
        if (current == null || current == receiver) {
            activeNoisyReceiverRef = new WeakReference<>(null);
        }
    }

    /**
     * Hooked into NoisyAudioReceiver.onReceive().
     * Suppresses the spurious ACTION_AUDIO_BECOMING_NOISY triggered when
     * claimInterface(force=true) detaches Linux snd-usb-audio while the physical
     * USB DAC is still attached. Real physical unplugs are NOT suppressed.
     */
    public static boolean shouldSuppressBecomingNoisy() {
        if (!claimingOrActive && !streamActive && !reconnectingKernelDriver) return false;
        return findConnectedUsbAudioDevice(appContext) != null;
    }

    public static boolean isActiveForSink(Object sink) {
        return (isOwnedBy(sink) || (OWNERSHIP.isSuperseded(sink) && streamActive))
                && (streamActive || reconnectingKernelDriver);
    }

    public static void onSinkConfigure(Object sink, int inputEncoding, int channelCount, int sampleRate) {
        if (sink == null) return;
        synchronized (LOCK) {
            SinkFormat format = new SinkFormat(inputEncoding, channelCount, sampleRate);
            SinkFormat previous = OWNERSHIP.onConfigure(sink, format);
            if (!OWNERSHIP.isSuperseded(sink)) {
                RETRY.onConfigured(previous, format);
                AudioQualityMonitor.invalidateCrossFadeRoute();
            }
        }
    }

    /**
     * Hooked into DefaultAudioSink.handleBuffer(ByteBuffer, long).
     * Returns:
     *   1  -> buffer consumed by USB Direct (DefaultAudioSink should return true)
     *   0  -> backpressure (DefaultAudioSink should return false)
     *  -1  -> not handled (fall back to DefaultAudioSink's standard AudioTrack path)
     */
    public static int tryHandleBuffer(Object sink, ByteBuffer buffer, long presentationTimeUs) {
        if (sink == null || buffer == null) return -1;
        if (reconnectingKernelDriver || isPausingAfterDetach()) {
            return 0; // Hold playback briefly while kernel snd-usb-audio re-binds or unplug pause completes
        }
        Context ctx = appContext;
        if (ctx == null || !isEnabled(ctx)) {
            return fallbackToAudioTrack(sink, null);
        }
        if (!UsbDirectNative.isAvailable()) {
            lastErrorReason = ERR_NO_NATIVE;
            return fallbackToAudioTrack(sink, null);
        }

        UsbDirectLifecyclePolicy.HandoffAction handoff = OWNERSHIP.evaluateBuffer(sink);
        if (handoff == UsbDirectLifecyclePolicy.HandoffAction.REJECT_SUPERSEDED) {
            if (streamActive || claimingOrActive) {
                // Drain outgoing superseded sink silently so it never steals USB Direct or opens speaker AudioTrack.
                buffer.position(buffer.limit());
                return 1;
            }
            return -1;
        }

        SinkFormat fmt = OWNERSHIP.getFormat(sink);
        if (fmt == null || !fmt.supportedPcm()) {
            return fallbackToAudioTrack(sink, fmt);
        }

        // If the worker died unexpectedly (e.g. DAC unplugged mid-stream), clean up and pause/fall back.
        StreamingWorker currentWorker = worker;
        if (isOwnedBy(sink) && streamActive && (currentWorker == null || currentWorker.hasFailed())) {
            return handleWorkerFailure(sink, currentWorker) ? 0 : fallbackToAudioTrack(sink, null);
        }

        // Ensure native USB stream is open and configured for this format.
        if (!isOwnedBy(sink) || !streamActive || !isFormatCompatibleWithActiveStream(fmt)) {
            if (!prepareStreamForSink(sink, fmt)) {
                if (OWNERSHIP.isSuperseded(sink) && (streamActive || claimingOrActive)) {
                    buffer.position(buffer.limit());
                    return 1;
                }
                return reconnectingKernelDriver || isPausingAfterDetach() ? 0 : fallbackToAudioTrack(sink, null);
            }
        }

        StreamingWorker w = worker;
        if (w == null || !streamActive) return fallbackToAudioTrack(sink, null);

        if (!buffer.hasRemaining()) {
            return 1;
        }

        // Backpressure: pace ExoPlayer's render thread to the USB DAC crystal clock.
        if (w.audioQueueSize() >= QUEUE_BACKPRESSURE_THRESHOLD) {
            return 0;
        }

        byte[] copy = new byte[buffer.remaining()];
        int position = buffer.position();
        buffer.get(copy);
        if (!w.enqueuePcm(copy, fmt.encoding)) {
            buffer.position(position);
            return 0;
        }
        OWNERSHIP.onPcmAccepted(sink);
        if (startMediaTimeNeedsInit) {
            startMediaTimeUs = Math.max(0L, presentationTimeUs);
            lastReportedFrames = 0L;
            startMediaTimeNeedsInit = false;
        }
        boolean isPlayingNow = isSinkPlaying(sink);
        w.setPaused(!isPlayingNow);
        return 1;
    }

    private static int fallbackToAudioTrack(Object sink, SinkFormat unsupported) {
        if (!claimingOrActive && openConnection == null) return -1;
        synchronized (LOCK) {
            if (OWNERSHIP.isSuperseded(sink)) return -1;
            if (!UsbDirectLifecyclePolicy.shouldReleaseForFallback(openConnection != null || claimingOrActive,
                    streamActive, isOwnedBy(sink))) return -1;
            if (unsupported != null && AudioQualityModels.bitDepthFromEncoding(unsupported.encoding) > 0) {
                lastErrorReason = ERR_SETUP_FAILED;
                lastErrorRateHz = unsupported.sampleRate;
            } else {
                lastErrorReason = ERR_NONE;
                lastErrorRateHz = 0;
            }
            releaseAllLocked(true);
        }
        AudioQualityMonitor.notifyUsbDirectStateChanged();
        return -1;
    }

    public static long getCurrentPositionUs(Object sink, boolean sourceEnded) {
        synchronized (NATIVE_HANDLE_LOCK) {
            long h = nativeHandle;
            int rate = activeSampleRateHz;
            long clockBaseFrames = OWNERSHIP.clockBaseFrames();
            if (!isOwnedBy(sink) || h == 0L || rate <= 0 || startMediaTimeNeedsInit || clockBaseFrames < 0L
                    || COMPLETED_FLUSH_SEQ.get() != EXPECTED_FLUSH_SEQ.get()) {
                return Long.MIN_VALUE; // AudioSink.CURRENT_POSITION_NOT_SET
            }
            long written = UsbDirectNative.nativeGetFramesWritten(h);
            int inFlight = UsbDirectNative.nativeGetUrbsInFlight(h);
            int framesPerUrb = UsbDirectNative.nativeGetFramesPerUrb(h);
            long played = Math.max(0L, written - ((long) inFlight * framesPerUrb) - clockBaseFrames);
            lastReportedFrames = Math.max(lastReportedFrames, played);
            return startMediaTimeUs + (lastReportedFrames * 1_000_000L) / rate;
        }
    }

    public static int tryHasPendingData(Object sink) {
        if (OWNERSHIP.isSuperseded(sink) && streamActive) return 0;
        synchronized (NATIVE_HANDLE_LOCK) {
            if (!isOwnedBy(sink) || nativeHandle == 0L) return -1;
            EosDrain drain = OWNERSHIP.currentDrain(sink);
            if (drain != null) return drain.drained() ? 0 : 1;
            StreamingWorker w = worker;
            if (w != null && w.hasPendingAudio()) return 1;
            return UsbDirectNative.nativeGetUrbsInFlight(nativeHandle) > 0 ? 1 : 0;
        }
    }

    public static int tryIsEnded(Object sink) {
        if (OWNERSHIP.isSuperseded(sink) && streamActive) return 1;
        if (!isOwnedBy(sink) || !streamActive) return -1;
        EosDrain drain = OWNERSHIP.currentDrain(sink);
        return drain != null && drain.drained() ? 1 : 0;
    }

    public static boolean tryPlayToEndOfStream(Object sink) {
        if (OWNERSHIP.isSuperseded(sink) && streamActive) return true;
        if (!isOwnedBy(sink) || !streamActive) return false;
        EosDrain drain = OWNERSHIP.requestDrain(sink);
        if (drain != null) {
            StreamingWorker w = worker;
            if (w != null) {
                w.enqueueEosDrain(drain);
            } else {
                drain.complete(0L);
            }
        }
        return true;
    }

    public static void onSinkPlay(Object sink) {
        if (sink == null) return;
        pausingAfterDetachUntilMs = 0L;
        if (OWNERSHIP.onPlay(sink)) {
            sinkPlaying = true;
        }
        if (isOwnedBy(sink)) {
            StreamingWorker w = worker;
            if (w != null) w.setPaused(false);
        }
    }

    public static void onSinkPause(Object sink) {
        if (sink == null) return;
        if (OWNERSHIP.onPause(sink)) {
            pausingAfterDetachUntilMs = 0L;
            sinkPlaying = false;
        }
        if (isOwnedBy(sink)) {
            StreamingWorker w = worker;
            if (w != null) w.setPaused(true);
        }
    }

    public static void onSinkFlush(Object sink) {
        if (!isOwnedBy(sink)) return;
        startMediaTimeNeedsInit = true;
        OWNERSHIP.resetTimeline();
        lastReportedFrames = 0L;
        int seq = EXPECTED_FLUSH_SEQ.incrementAndGet();
        StreamingWorker w = worker;
        if (w != null) {
            w.enqueueFlush(seq);
        } else {
            COMPLETED_FLUSH_SEQ.set(seq);
        }
    }

    public static void onSinkReset(Object sink) {
        if (sink == null) return;
        boolean changed = false;
        synchronized (LOCK) {
            boolean wasOwner = OWNERSHIP.onReset(sink);
            if (wasOwner || OWNERSHIP.currentOwner() == null) {
                pausingAfterDetachUntilMs = 0L;
                sinkPlaying = false;
            }
            if (wasOwner) {
                if (usbDirectEnabled) {
                    // Retain the connection between tracks, but retire the reset sink's stream.
                    stopAndDestroyStreamLocked();
                } else {
                    releaseAllLocked(true);
                }
                changed = true;
            }
        }
        if (changed) {
            AudioQualityMonitor.notifyUsbDirectStateChanged();
        }
    }

    private static boolean isSinkPlaying(Object sink) {
        return OWNERSHIP.isPlaying(sink, sinkPlaying);
    }

    private static boolean isPausingAfterDetach() {
        long until = pausingAfterDetachUntilMs;
        return until > 0L && SystemClock.elapsedRealtime() < until;
    }

    private static void pausePlaybackAfterPhysicalDetach() {
        BroadcastReceiver receiver = activeNoisyReceiverRef.get();
        Context ctx = appContext;
        if (receiver == null || ctx == null) {
            pausingAfterDetachUntilMs = 0L;
            return;
        }
        try {
            receiver.onReceive(ctx, new Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
        } catch (Throwable t) {
            pausingAfterDetachUntilMs = 0L;
            PatchLog.w(TAG, "Failed to pause playback after USB DAC detach", t);
        }
    }

    private static boolean handleWorkerFailure(Object sink, StreamingWorker failedWorker) {
        int writeErr = failedWorker != null ? failedWorker.lastWriteError() : 0;
        boolean wasPlaying = isSinkPlaying(sink);
        boolean shouldPause = false;
        synchronized (LOCK) {
            if (worker != failedWorker || !isOwnedBy(sink) || !streamActive) {
                return isPausingAfterDetach();
            }
            Context ctx = appContext;
            UsbDevice open = openDevice;
            Boolean present = open != null ? devicePresent(ctx, open.getDeviceId()) : null;
            boolean physicalDetach = present == null
                    ? UsbDirectLifecyclePolicy.isDisconnectWriteError(writeErr) : !present;
            if (physicalDetach) {
                shouldPause = UsbDirectLifecyclePolicy.shouldPauseOnPhysicalDetach(true, false, wasPlaying);
                if (shouldPause && activeNoisyReceiverRef.get() != null) {
                    pausingAfterDetachUntilMs = SystemClock.elapsedRealtime() + DETACH_PAUSE_HOLD_MS;
                }
                PatchLog.w(TAG, "USB DAC disconnected mid-stream (err=" + writeErr + "); turning off USB Direct");
                releaseAllLocked(false);
                if (open != null && Boolean.FALSE.equals(present)) clearRecovery(open.getDeviceId());
                disableUsbDirectSettingLocked();
                lastUnexpectedWorkerFailureAtMs = 0L;
                lastUnexpectedWorkerFailureWasPlaying = false;
            } else {
                PatchLog.w(TAG, "USB Direct streaming worker stopped/failed (err=" + writeErr + "); falling back to standard AudioTrack");
                lastUnexpectedWorkerFailureAtMs = SystemClock.elapsedRealtime();
                lastUnexpectedWorkerFailureWasPlaying = wasPlaying;
                SinkFormat fmt = OWNERSHIP.getFormat(sink);
                if (open != null && fmt != null) {
                    RETRY.recordFailure(open.getDeviceId(), fmt);
                }
                lastErrorRateHz = activeSampleRateHz;
                releaseAllLocked(true);
                lastErrorReason = ERR_STREAM_FAILED;
            }
        }
        if (shouldPause) {
            pausePlaybackAfterPhysicalDetach();
        }
        AudioQualityMonitor.notifyUsbDirectStateChanged();
        return shouldPause && isPausingAfterDetach();
    }

    // =========================================================================
    // USB Device Setup, UAC 1.0 / UAC 2.0 Control Transfers & Lifecycle
    // =========================================================================

    private static boolean prepareStreamForSink(Object sink, SinkFormat fmt) {
        synchronized (LOCK) {
            Context ctx = appContext;
            if (ctx == null || !usbDirectEnabled || reconnectingKernelDriver) return false;
            if (OWNERSHIP.evaluateBuffer(sink) == UsbDirectLifecyclePolicy.HandoffAction.REJECT_SUPERSEDED) {
                return false;
            }
            if (RETRY.shouldSuppressRetry(fmt)) return false;
            UsbHardwareProbe probe = probeUsbAudioHardware(ctx, null);
            UsbDevice device = probe.device;
            if (device == null || !probe.hasPermission) {
                if (!probe.querySucceeded && openDevice == null) return false;
                if (openDevice != null) {
                    boolean attached = !Boolean.FALSE.equals(devicePresent(ctx, openDevice.getDeviceId()));
                    if (!probe.querySucceeded) {
                        RETRY.recordFailure(openDevice.getDeviceId(), fmt);
                        lastErrorReason = ERR_OPEN_FAILED;
                        lastErrorRateHz = fmt.sampleRate;
                    }
                    releaseAllLocked(attached);
                }
                if (probe.querySucceeded) {
                    disableUsbDirectSettingLocked();
                }
                AudioQualityMonitor.notifyUsbDirectStateChanged();
                return false;
            }

            UNSUPPORTED_PLAYBACK.selectDevice(device.getDeviceId());
            String stageError = ERR_OPEN_FAILED;
            try {
                int sourceBits = AudioQualityModels.bitDepthFromEncoding(fmt.encoding);
                if (sourceBits <= 0) sourceBits = AudioQualityMonitor.getSourceBitDepth(sink, fmt.encoding);
                boolean reusedCompatibleStream = false;
                synchronized (NATIVE_HANDLE_LOCK) {
                    StreamingWorker w = worker;
                    if (w != null && w.running && !w.failed
                            && nativeHandle != 0L && UsbDirectNative.nativeIsRunning(nativeHandle)
                            && openDevice != null && openDevice.getDeviceId() == device.getDeviceId()
                            && isFormatCompatibleWithActiveStream(fmt)) {
                        UsbDirectLifecyclePolicy.AcquireResult acquired = OWNERSHIP.acquireOwner(sink);
                        if (acquired == UsbDirectLifecyclePolicy.AcquireResult.REJECTED) {
                            return false;
                        }
                        if (acquired != UsbDirectLifecyclePolicy.AcquireResult.ALREADY_OWNER) {
                            activeSourceBitDepth = sourceBits;
                            startMediaTimeNeedsInit = true;
                            lastReportedFrames = 0L;
                            if (acquired != UsbDirectLifecyclePolicy.AcquireResult.ACQUIRED_AFTER_EOS) {
                                w.enqueueFlush(EXPECTED_FLUSH_SEQ.incrementAndGet());
                            }
                            boolean playingNow = isSinkPlaying(sink);
                            sinkPlaying = playingNow;
                            w.setPaused(!playingNow);
                        }
                        reusedCompatibleStream = true;
                    }
                }
                if (reusedCompatibleStream) {
                    AudioQualityMonitor.notifyUsbDirectStateChanged();
                    return true;
                }

                attempt++;
                stopAndDestroyStreamLocked();
                if (openConnection == null || openDevice.getDeviceId() != device.getDeviceId()) {
                    if (openDevice != null && !closeConnectionLocked(
                            !Boolean.FALSE.equals(devicePresent(ctx, openDevice.getDeviceId())))) {
                        throw new PreparationFailure(PlaybackFailure.OPEN_FAILED);
                    }
                    openDeviceLocked(ctx, device, fmt, sourceBits);
                }

                stageError = ERR_SETUP_FAILED;
                UsbAudioDescriptorParser.AltSettingInfo chosenAlt = configurePlaybackCandidateLocked(fmt, sourceBits);
                stageError = ERR_STREAM_FAILED;
                startStreamLocked(sink, fmt, device, chosenAlt, fmt.sampleRate, sourceBits);
                RETRY.clear();
                lastErrorReason = ERR_NONE;
                lastErrorRateHz = 0;
                AudioQualityMonitor.notifyUsbDirectStateChanged();
                return true;
            } catch (PreparationFailure failure) {
                stageError = failure.getMessage();
            } catch (Throwable t) {
                PatchLog.e(TAG, "failure attempt=" + attempt + " stage=" + stageError, t);
            }
            releaseAllLocked(true);
            // UAC3 is a property of this device/configuration and survives setting changes.
            lastErrorReason = ERR_UAC3_UNSUPPORTED.equals(stageError) ? ERR_NONE : stageError;
            lastErrorRateHz = fmt.sampleRate;
            RETRY.recordFailure(device.getDeviceId(), fmt);
            PatchLog.w(TAG, "USB Direct falling back: " + stageError + " at " + fmt.sampleRate + " Hz");
            AudioQualityMonitor.notifyUsbDirectStateChanged();
            return false;
        }
    }

    private static void startStreamLocked(Object sink, SinkFormat fmt, UsbDevice device,
                                          UsbAudioDescriptorParser.AltSettingInfo chosenAlt, int confirmedRate, int sourceBits)
            throws PreparationFailure {
        int fd = openConnection.getFileDescriptor();
        long h = UsbDirectNative.nativeCreate(
                fd,
                chosenAlt.interfaceNumber,
                chosenAlt.endpointOut,
                chosenAlt.endpointFeedback,
                chosenAlt.feedbackMaxPacketSize,
                confirmedRate,
                fmt.channelCount,
                chosenAlt.subslotBytes,
                chosenAlt.bitResolution,
                chosenAlt.maxPacketSize,
                chosenAlt.isHighSpeedTransport(),
                chosenAlt.bInterval
        );
        if (h == 0L) throw operationFailure("nativeCreate", PlaybackFailure.STREAM_FAILED);
        synchronized (NATIVE_HANDLE_LOCK) {
            nativeHandle = h;
            if (!UsbDirectNative.nativeStart(h)) throw operationFailure("nativeStart", PlaybackFailure.STREAM_FAILED);
        }

        activeAlt = chosenAlt;
        OWNERSHIP.acquireOwner(sink);
        activeSampleRateHz = confirmedRate;
        activeChannelCount = fmt.channelCount;
        activeBitDepth = chosenAlt.bitResolution;
        activeSourceBitDepth = sourceBits;
        activeSubslotBytes = chosenAlt.subslotBytes;
        activeUacVersion = chosenAlt.uacVersion;
        activeDeviceName = safeDeviceName(device);

        startMediaTimeNeedsInit = true;
        OWNERSHIP.resetTimeline();
        lastReportedFrames = 0L;
        int seq = EXPECTED_FLUSH_SEQ.incrementAndGet();
        COMPLETED_FLUSH_SEQ.set(seq);

        probeAndInitHardwareVolumeLocked(appContext, fmt.channelCount, chosenAlt);
        StreamingWorker w = new StreamingWorker(h);
        boolean playingNow = isSinkPlaying(sink);
        sinkPlaying = playingNow;
        w.setPaused(!playingNow);
        w.start();
        synchronized (NATIVE_HANDLE_LOCK) {
            worker = w;
            streamActive = true;
        }

        PatchLog.i(TAG, "USB Direct ACTIVE: " + activeDeviceName
                + " UAC" + activeUacVersion + ".0 "
                + activeBitDepth + "-bit (subslot=" + activeSubslotBytes + "B) / "
                + activeSampleRateHz + " Hz alt=" + chosenAlt.altSetting
                + " epOut=0x" + Integer.toHexString(chosenAlt.endpointOut)
                + " epFb=0x" + Integer.toHexString(chosenAlt.endpointFeedback));
    }

    private static PreparationFailure operationFailure(String operation, PlaybackFailure error) {
        PatchLog.w(TAG, "failure attempt=" + attempt + " op=" + operation + " error=" + error);
        return new PreparationFailure(error);
    }

    private static UsbAudioDescriptorParser.ActiveConfiguration queryActiveConfiguration(
            UsbDevice device, UsbDeviceConnection conn) {
        int soleValue = device.getConfigurationCount() == 1 ? device.getConfiguration(0).getId() : 0;
        return new UsbAudioDescriptorParser.ActiveConfiguration(conn::controlTransfer, soleValue);
    }

    private static UsbConfiguration findConfig(UsbDevice device, int value) {
        if (value == 0) return null;
        for (int i = 0; i < device.getConfigurationCount(); i++) {
            UsbConfiguration config = device.getConfiguration(i);
            if (config.getId() == value) return config;
        }
        return null;
    }

    private static void openDeviceLocked(Context ctx, UsbDevice device, SinkFormat fmt, int sourceBits)
            throws PreparationFailure {
        UsbManager um = (UsbManager) ctx.getSystemService(Context.USB_SERVICE);
        activeMaxBitDepth = 0;
        activeMaxSampleRateHz = 0;
        UsbDeviceConnection conn = um == null ? null : um.openDevice(device);
        if (conn == null) throw operationFailure("openDevice", PlaybackFailure.OPEN_FAILED);
        boolean published = false;
        try {
            UsbAudioDescriptorParser.ActiveConfiguration active = queryActiveConfiguration(device, conn);
            int activeValue = active.value;
            UsbConfiguration config = findConfig(device, activeValue);
            byte[] raw = conn.getRawDescriptors();
            PatchLog.i(TAG, String.format(Locale.US, "open attempt=%d vid=%04X pid=%04X activeCfg=%d getConfigRet=%d"
                    + " rawBytes=%d configs=%d rate=%d ch=%d bits=%d", attempt, device.getVendorId(),
                    device.getProductId(), activeValue, active.transferResult, raw == null ? 0 : raw.length,
                    device.getConfigurationCount(), fmt.sampleRate, fmt.channelCount, sourceBits));
            if (config == null) throw operationFailure("GET_CONFIGURATION", PlaybackFailure.DESCRIPTOR_FAILED);
            if (recoveryConfigs.getOrDefault(device.getDeviceId(), activeValue) != activeValue) {
                clearRecovery(device.getDeviceId());
            }

            UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.completeInventory(
                    raw, device.getConfigurationCount(), activeValue, conn::controlTransfer);
            int activeCopies = 0;
            for (UsbAudioDescriptorParser.ParsedConfiguration entry : inventory.configurations) {
                if (entry.configValue == activeValue) activeCopies++;
                int uac = entry.device.uacVersion == 0 && entry.hasUac3 ? 3 : entry.device.uacVersion;
                PatchLog.i(TAG, String.format(Locale.US, "config attempt=%d idx=%d val=%d active=%b complete=%b"
                        + " uac=%d hasUac3=%b badd=0x%02X alts=%d", attempt, entry.configIndex, entry.configValue,
                        entry.configValue == activeValue, entry.complete, uac, entry.hasUac3,
                        entry.uac3BaddSubClass, entry.device.playbackAltSettings.size()));
                for (String summary : entry.functionSummaries) {
                    PatchLog.i(TAG, "descriptor attempt=" + attempt + " cfg=" + entry.configValue + " " + summary);
                }
            }
            UsbAudioDescriptorParser.ParsedConfiguration entry = inventory.forValue(activeValue);
            if (entry == null || !entry.complete) {
                throw operationFailure("GET_DESCRIPTOR(active) matches=" + activeCopies, PlaybackFailure.DESCRIPTOR_FAILED);
            }
            if (activeCopies > 1) {
                PatchLog.i(TAG, "equivalent USB audio configurations attempt=" + attempt + " count=" + activeCopies
                        + " selectedIdx=" + entry.configIndex);
            }
            UNSUPPORTED_PLAYBACK.parsed(device.getDeviceId(), entry);
            if (!entry.device.isValidPlaybackDevice()) {
                throw operationFailure("playbackDescriptors", entry.hasUac3 ? PlaybackFailure.UAC3_UNSUPPORTED : PlaybackFailure.DESCRIPTOR_FAILED);
            }
            InterfaceClaims claims = new InterfaceClaims();
            claims.snapshotDrivers(config, conn.getFileDescriptor());
            activeMaxBitDepth = entry.device.getMaxBitDepth();
            synchronized (CTRL_LOCK) {
                openDevice = device;
                openConfig = config;
                openClaims = claims;
                parsedDevice = entry.device;
                openConnection = conn;
                published = true;
            }
        } finally {
            if (!published) conn.close();
        }
    }

    private static UsbAudioDescriptorParser.AltSettingInfo configurePlaybackCandidateLocked(SinkFormat fmt,
            int sourceBits) throws PreparationFailure {
        List<UsbAudioDescriptorParser.AltSettingInfo> ranked = UsbAudioDescriptorParser.rankCandidateAltSettings(
                parsedDevice, sourceBits, fmt.sampleRate, fmt.channelCount);
        PlaybackFailure lastError = PlaybackFailure.CHANNEL_UNSUPPORTED;
        for (UsbAudioDescriptorParser.AltSettingInfo alt : parsedDevice.playbackAltSettings) {
            if (ranked.contains(alt)) continue;
            boolean channelMatch = alt.channelCount == fmt.channelCount;
            if (channelMatch) lastError = PlaybackFailure.RATE_UNSUPPORTED;
            PatchLog.i(TAG, "candidate attempt=" + attempt + " as=" + alt.interfaceNumber + " alt=" + alt.altSetting
                    + " rejected=" + (channelMatch ? "descriptorRate" : "channelCount"));
        }
        for (UsbAudioDescriptorParser.AltSettingInfo alt : ranked) {
            int ac = parsedDevice.controlInterfaceFor(alt);
            Set<Integer> function = parsedDevice.interfacesFor(alt);
            if (!openClaims.functionInterfaces.equals(function)) {
                rollbackCandidateLocked();
                synchronized (CTRL_LOCK) {
                    VOLUME_WRITES.advance();
                }
                openClaims.functionInterfaces = function;
            }
            String candidate = "candidate attempt=" + attempt + " cfg=" + openConfig.getId()
                    + " ac=" + ac + " as=" + alt.interfaceNumber + " alt=" + alt.altSetting;
            try {
                UsbInterface target = findUsbInterface(openConfig, alt.interfaceNumber, alt.altSetting);
                if (!isAudioInterface(target, 2)) throw operationFailure("findAS", PlaybackFailure.OPEN_FAILED);
                Uac2Clock.Topology topology = parsedDevice.topologyFor(alt);
                if (alt.uacVersion == 2 && (topology == null
                        || (topology.descriptor.clock == null && !topology.needsSelectorRead()))) {
                    throw operationFailure(topology == null ? "MISSING terminal=" + alt.terminalLink
                            : topology.descriptor.reason, PlaybackFailure.SETUP_FAILED);
                }
                if (topology != null && topology.needsSelectorRead()) releaseStreamingForSwitchLocked();
                ensureControlInterfaceClaimedLocked(ac);
                Uac2Clock clock = null;
                if (topology != null) {
                    Uac2Clock.Resolution resolved = topology.resolveClock(setupTransfer("selector.GET_CUR"));
                    if (resolved.clock == null) throw operationFailure(resolved.reason, PlaybackFailure.SETUP_FAILED);
                    clock = resolved.clock;
                    UsbAudioDescriptorParser.Uac2RateTable rates = openClaims.ratesByClock.get(clock.index);
                    if (rates == null) {
                        rates = clock.queryRateTable(setupTransfer("clock.RANGE"));
                        if (rates.complete) openClaims.ratesByClock.put(clock.index, rates);
                    }
                    activeMaxSampleRateHz = rates.maxRateHz();
                    PatchLog.i(TAG, candidate + " clock=" + clock.sourceId + " rangeComplete=" + rates.complete
                            + " supportsRate=" + rates.supportsRate(fmt.sampleRate));
                    if (rates.rulesOut(fmt.sampleRate)) throw operationFailure("clock.RANGE", PlaybackFailure.RATE_UNSUPPORTED);
                } else {
                    activeMaxSampleRateHz = alt.maxDescriptorRateHz();
                }
                ensureStreamingInterfaceClaimedLocked(target);
                configureSampleRateAndAltLocked(alt, target, clock, fmt.sampleRate);
                PatchLog.i(TAG, candidate + " accepted rate=" + fmt.sampleRate);
                return alt;
            } catch (PreparationFailure failure) {
                lastError = lastError.combine(failure.reason);
                PatchLog.w(TAG, candidate + " rejected=" + failure.reason);
                if (openClaims.releaseFailed) throw failure;
                rollbackCandidateLocked();
            }
        }
        throw new PreparationFailure(lastError);
    }

    private static void rollbackCandidateLocked() throws PreparationFailure {
        if (openClaims.attempted.isEmpty()) return;
        releaseStreamingForSwitchLocked();
        if (!releaseInterface(openConnection, openClaims.control)) {
            openClaims.releaseFailed = true;
            throw operationFailure("rollback.releaseAC", PlaybackFailure.OPEN_FAILED);
        }
        openClaims.control = null;

        // Claiming AC can unbind sibling AS interfaces, including the microphone.
        Set<Integer> ids = openClaims.bindings.recoveryInterfaces(openClaims.attempted);
        ids.retainAll(openClaims.functionInterfaces);
        if (!reconnectInConfiguration(openConnection, openConfig.getId(), ids)) {
            // Abort selection. Connection teardown retries and records any unresolved bindings.
            throw operationFailure("rollback.reconnect", PlaybackFailure.OPEN_FAILED);
        }
        openClaims.attempted.clear();
        claimingOrActive = false;
    }

    private static void ensureControlInterfaceClaimedLocked(int ac) throws PreparationFailure {
        if (openClaims.control != null || ac < 0) return;
        UsbInterface next = findUsbInterface(openConfig, ac, 0);
        if (!isAudioInterface(next, 1)) throw operationFailure("findAC id=" + ac, PlaybackFailure.OPEN_FAILED);
        claimingOrActive = true;
        if (!openClaims.claim(openConnection, next)) throw operationFailure("claimAC id=" + ac, PlaybackFailure.OPEN_FAILED);
        openClaims.control = next;
    }

    private static void releaseStreamingForSwitchLocked() throws PreparationFailure {
        UsbInterface current = openClaims.streaming;
        if (current == null) return;
        UsbInterface zero = findUsbInterface(openConfig, current.getId(), 0);
        if (zero != null && !openConnection.setInterface(zero)) {
            openClaims.releaseFailed = true;
            throw operationFailure("switch.setInterface(zero) as=" + current.getId(), PlaybackFailure.SETUP_FAILED);
        }
        if (!releaseInterface(openConnection, current)) {
            openClaims.releaseFailed = true;
            throw operationFailure("releaseAS id=" + current.getId(), PlaybackFailure.OPEN_FAILED);
        }
        openClaims.streaming = null;
    }

    private static void ensureStreamingInterfaceClaimedLocked(UsbInterface target) throws PreparationFailure {
        if (openClaims.streaming != null && openClaims.streaming.getId() == target.getId()) return;
        releaseStreamingForSwitchLocked();
        claimingOrActive = true;
        if (!openClaims.claim(openConnection, target)) {
            throw operationFailure("claimAS id=" + target.getId(), PlaybackFailure.OPEN_FAILED);
        }
        openClaims.streaming = target;
    }

    private static Uac2Clock.ControlTransfer setupTransfer(String operation) {
        return (type, request, value, index, data, length, timeout) -> {
            try {
                int ret = openConnection.controlTransfer(type, request, value, index, data, length, timeout);
                if (ret < 0) PatchLog.w(TAG, "failure attempt=" + attempt + " op=" + operation
                        + " index=" + index + " value=" + value + " ret=" + ret);
                return ret;
            } catch (RuntimeException e) {
                PatchLog.e(TAG, "failure attempt=" + attempt + " op=" + operation + " index=" + index
                        + " value=" + value, e);
                throw e;
            }
        };
    }

    private static void setStreamingAlt(UsbInterface iface, String operation) throws PreparationFailure {
        try {
            if (!openConnection.setInterface(iface)) throw operationFailure(operation, PlaybackFailure.SETUP_FAILED);
        } catch (RuntimeException e) {
            PatchLog.e(TAG, "failure attempt=" + attempt + " op=" + operation + " as=" + iface.getId()
                    + " alt=" + iface.getAlternateSetting(), e);
            throw e;
        }
    }

    private static void configureSampleRateAndAltLocked(UsbAudioDescriptorParser.AltSettingInfo alt,
            UsbInterface target, Uac2Clock clock, int rate) throws PreparationFailure {
        UsbInterface zero = findUsbInterface(openConfig, alt.interfaceNumber, 0);
        String uac = "UAC" + alt.uacVersion;
        if (zero != null) setStreamingAlt(zero, uac + ".setInterface(zero.beforeRate)");
        if (clock != null) {
            if (!clock.setRateIfWritable(setupTransfer("clock.setRateIfWritable"), rate)) {
                throw operationFailure("clock.setRateIfWritable source=" + clock.sourceId, PlaybackFailure.SETUP_FAILED);
            }
            if (zero != null) setStreamingAlt(zero, "UAC2.setInterface(zero.afterRate)");
        }
        setStreamingAlt(target, uac + ".setInterface(target)");
        if (clock != null) {
            sleepQuietly(50);
            if (!clock.confirmsRate(setupTransfer("clock.confirmsRate"), rate)) {
                throw operationFailure("clock.confirmsRate source=" + clock.sourceId, PlaybackFailure.SETUP_FAILED);
            }
            return;
        }

        boolean fixedRate = alt.discreteSampleRates.length == 1 && alt.discreteSampleRates[0] == rate;
        if (alt.epSupportsFreqControl || !fixedRate) {
            byte[] data = new byte[]{(byte) rate, (byte) (rate >>> 8), (byte) (rate >>> 16)};
            int ret = setupTransfer("UAC1.SET_CUR").transfer(0x22, 0x01, 0x0100, alt.endpointOut, data, 3, 1000);
            if (ret != 3) {
                if (!fixedRate) throw operationFailure("UAC1.SET_CUR ret=" + ret, PlaybackFailure.SETUP_FAILED);
                PatchLog.w(TAG, "attempt=" + attempt + " op=UAC1.SET_CUR ret=" + ret + " fixedRate=" + rate);
            } else {
                ret = setupTransfer("UAC1.GET_CUR").transfer(0xA2, 0x81, 0x0100, alt.endpointOut, data, 3, 1000);
                int actual = (data[0] & 0xff) | ((data[1] & 0xff) << 8) | ((data[2] & 0xff) << 16);
                if (ret == 3 && actual > 0 && actual != rate) {
                    throw operationFailure("UAC1.GET_CUR actual=" + actual, PlaybackFailure.SETUP_FAILED);
                }
                if (ret != 3 || actual == 0) {
                    PatchLog.w(TAG, "attempt=" + attempt + " op=UAC1.GET_CUR ret=" + ret + " rateUnconfirmed=" + rate);
                }
            }
        }
        sleepQuietly(50);
    }

    private static void probeAndInitHardwareVolumeLocked(Context ctx, int channels,
            UsbAudioDescriptorParser.AltSettingInfo chosenAlt) {
        hwVolumeSupported = false;
        hwVolumeUsePerChannel = false;
        hwVolumeMinDb256 = 0;
        hwVolumeMaxDb256 = 0;
        hwVolumeResDb256 = 256;
        hwVolumeCurrentDb256 = 0;
        hwVolumeMuted = false;

        UsbDeviceConnection conn = openConnection;
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = parsedDevice;
        UsbAudioDescriptorParser.FeatureUnitInfo unit = parsed == null ? null : parsed.featureUnitFor(chosenAlt);
        activeFeatureUnit = unit;
        if (conn == null || unit == null) return;

        int acIface = parsed.controlInterfaceFor(chosenAlt);
        int wIndex = (unit.unitId << 8) | acIface;

        // First probe which channel mode answers volume range queries (Master ch=0 vs Per-Channel ch=1,2).
        boolean[] tryPerChannelOrder = unit.masterVolume
                ? new boolean[]{false, true}
                : (unit.perChannelVolume ? new boolean[]{true, false} : new boolean[]{false, true});

        UsbAudioDescriptorParser.VolumeRange foundRange = null;
        boolean usePerCh = false;
        for (boolean perCh : tryPerChannelOrder) {
            int probeCh = perCh ? 1 : 0;
            UsbAudioDescriptorParser.VolumeRange r = queryVolumeRange(conn, chosenAlt.uacVersion, wIndex, probeCh);
            if (r != null && r.isAdjustable()) {
                foundRange = r;
                usePerCh = perCh;
                break;
            }
        }

        if (foundRange != null) {
            // Read current phone STREAM_MUSIC level so USB Direct matches user's volume safely
            float initialPercent = readStreamMusicPercent(ctx);
            boolean initialMute = initialPercent <= 0.01f;
            int targetDb256 = UsbAudioDescriptorParser.percentToVolumeDb256(
                    initialPercent, foundRange.minDb256, foundRange.maxDb256, foundRange.resDb256);

            boolean writeOk = writeHardwareVolumeRaw(
                    conn, unit, wIndex, usePerCh, Math.max(2, channels), targetDb256, initialMute);
            if (writeOk) {
                int readBack = readVolumeCur(conn, chosenAlt.uacVersion, wIndex, usePerCh ? 1 : 0);
                int effectiveDb = (readBack != Integer.MIN_VALUE) ? readBack : targetDb256;
                hwVolumeSupported = true;
                hwVolumeUsePerChannel = usePerCh;
                hwVolumeMinDb256 = foundRange.minDb256;
                hwVolumeMaxDb256 = foundRange.maxDb256;
                hwVolumeResDb256 = foundRange.resDb256;
                hwVolumeCurrentDb256 = effectiveDb;
                hwVolumeMuted = initialMute;
                hwVolumePercent = initialMute ? 0f : initialPercent;
                PatchLog.i(TAG, "UAC hardware volume READY: fu=" + unit.unitId
                        + " mode=" + (usePerCh ? "L+R" : "master")
                        + " range=[" + UsbAudioDescriptorParser.formatVolumeDb(foundRange.minDb256)
                        + " .. " + UsbAudioDescriptorParser.formatVolumeDb(foundRange.maxDb256)
                        + "] step=" + UsbAudioDescriptorParser.formatVolumeDb(foundRange.resDb256)
                        + " initial=" + UsbAudioDescriptorParser.formatVolumeDb(effectiveDb)
                        + " (" + Math.round(initialPercent) + "%)");
                return;
            }
        }

        // Fallback if DAC lacks adjustable hardware volume: still unmute Feature Unit if muted at boot
        if (unit.supportsMute()) {
            byte[] unmute = new byte[]{0x00};
            for (int ch = 0; ch <= Math.min(Math.max(1, channels), 2); ch++) {
                conn.controlTransfer(0x21, 0x01, (0x01 << 8) | ch, wIndex, unmute, 1, 300);
            }
        }
    }

    private static UsbAudioDescriptorParser.VolumeRange queryVolumeRange(
            UsbDeviceConnection conn, int uacVersion, int wIndex, int channel) {
        int wValue = (0x02 << 8) | (channel & 0xFF);
        if (uacVersion == 2) {
            // Try 64-byte buffer first, then exact 8-byte buffer for strict UAC2 firmwares
            byte[] buf64 = new byte[64];
            int ret = conn.controlTransfer(0xA1, 0x02, wValue, wIndex, buf64, buf64.length, 400);
            if (ret >= 8) {
                UsbAudioDescriptorParser.VolumeRange r = UsbAudioDescriptorParser.parseUac2VolumeRange(buf64, ret);
                if (r != null) return r;
            }
            byte[] buf8 = new byte[8];
            ret = conn.controlTransfer(0xA1, 0x02, wValue, wIndex, buf8, buf8.length, 400);
            if (ret >= 8) {
                return UsbAudioDescriptorParser.parseUac2VolumeRange(buf8, ret);
            }
            return null;
        } else {
            byte[] minB = new byte[2];
            byte[] maxB = new byte[2];
            byte[] resB = new byte[2];
            int rMin = conn.controlTransfer(0xA1, 0x82, wValue, wIndex, minB, 2, 400); // GET_MIN
            int rMax = conn.controlTransfer(0xA1, 0x83, wValue, wIndex, maxB, 2, 400); // GET_MAX
            if (rMin < 2 || rMax < 2) return null;
            int minVal = (short) ((minB[0] & 0xFF) | ((minB[1] & 0xFF) << 8));
            int maxVal = (short) ((maxB[0] & 0xFF) | ((maxB[1] & 0xFF) << 8));
            int rRes = conn.controlTransfer(0xA1, 0x84, wValue, wIndex, resB, 2, 400); // GET_RES
            int resVal = (rRes >= 2) ? ((resB[0] & 0xFF) | ((resB[1] & 0xFF) << 8)) : 256;
            if (maxVal <= minVal) return null;
            return new UsbAudioDescriptorParser.VolumeRange(minVal, maxVal, Math.max(1, resVal));
        }
    }

    private static int readVolumeCur(UsbDeviceConnection conn, int uacVersion, int wIndex, int channel) {
        byte[] buf = new byte[2];
        int req = (uacVersion == 2) ? 0x01 : 0x81;
        int ret = conn.controlTransfer(0xA1, req, (0x02 << 8) | (channel & 0xFF), wIndex, buf, 2, 300);
        if (ret < 2) return Integer.MIN_VALUE;
        return (short) ((buf[0] & 0xFF) | ((buf[1] & 0xFF) << 8));
    }

    private static boolean writeHardwareVolumeRaw(
            UsbDeviceConnection conn,
            UsbAudioDescriptorParser.FeatureUnitInfo unit,
            int wIndex,
            boolean usePerChannel,
            int channels,
            int db256,
            boolean mute) {
        if (conn == null || unit == null) return false;
        byte[] volBytes = new byte[]{
                (byte) (db256 & 0xFF),
                (byte) ((db256 >>> 8) & 0xFF)
        };
        boolean ok = false;
        if (usePerChannel) {
            int chCount = Math.max(1, Math.min(channels, 2));
            for (int ch = 1; ch <= chCount; ch++) {
                int ret = conn.controlTransfer(0x21, 0x01, (0x02 << 8) | ch, wIndex, volBytes, 2, 300);
                if (ret >= 2) ok = true;
            }
        } else {
            int ret = conn.controlTransfer(0x21, 0x01, 0x0200, wIndex, volBytes, 2, 300);
            ok = ret >= 2;
        }

        if (unit.supportsMute()) {
            byte[] muteByte = new byte[]{(byte) (mute ? 0x01 : 0x00)};
            if (unit.masterMute) {
                conn.controlTransfer(0x21, 0x01, 0x0100, wIndex, muteByte, 1, 250);
            }
            if (unit.perChannelMute) {
                int chCount = Math.max(1, Math.min(channels, 2));
                for (int ch = 1; ch <= chCount; ch++) {
                    conn.controlTransfer(0x21, 0x01, (0x01 << 8) | ch, wIndex, muteByte, 1, 250);
                }
            }
        }
        return ok;
    }

    private static void scheduleHardwareVolumeTransfer(long generation, int db256, boolean mute) {
        if (!VOLUME_WRITES.offer(generation, db256, mute)) return;
        CTRL_EXECUTOR.execute(() -> {
            synchronized (CTRL_LOCK) {
                UsbVolumeQueue.Write write = VOLUME_WRITES.take();
                UsbDeviceConnection conn = openConnection;
                UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = parsedDevice;
                UsbAudioDescriptorParser.FeatureUnitInfo unit = activeFeatureUnit;
                if (write == null || conn == null || parsed == null || !streamActive || !hwVolumeSupported
                        || unit == null) return;
                int wIndex = (unit.unitId << 8) | parsed.controlInterfaceFor(activeAlt);
                writeHardwareVolumeRaw(conn, unit, wIndex, hwVolumeUsePerChannel,
                        Math.max(2, activeChannelCount), write.db256, write.mute);
            }
        });
    }

    private static float readStreamMusicPercent(Context ctx) {
        if (ctx == null) return 50f;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return 50f;
            int minV = Build.VERSION.SDK_INT >= 28 ? am.getStreamMinVolume(AudioManager.STREAM_MUSIC) : 0;
            int maxV = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int curV = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            boolean muted = am.isStreamMute(AudioManager.STREAM_MUSIC);
            lastSyncedStreamVol = curV;
            lastSyncedStreamMuted = muted;
            if (muted || maxV <= minV || curV <= minV) return 0f;
            return Math.max(0f, Math.min(100f, 100f * (curV - minV) / (float) (maxV - minV)));
        } catch (Throwable ignored) {
            return 50f;
        }
    }

    private static synchronized void ensureVolumeObserverRegistered(Context app) {
        if (volumeObserverRegistered || app == null) return;
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(ACTION_VOLUME_CHANGED);
            filter.addAction(ACTION_STREAM_MUTE_CHANGED);
            BroadcastReceiver volReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    if (intent == null || !streamActive || !hwVolumeSupported) return;
                    int stream = intent.getIntExtra(EXTRA_VOLUME_STREAM_TYPE, AudioManager.STREAM_MUSIC);
                    if (stream == AudioManager.STREAM_MUSIC) {
                        syncFromAndroidStreamVolume(app);
                    }
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(volReceiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                app.registerReceiver(volReceiver, filter);
            }

            // Backup ContentObserver in case OEM throttles VOLUME_CHANGED_ACTION while screen is off
            ContentObserver obs = new ContentObserver(MAIN) {
                @Override
                public void onChange(boolean selfChange) {
                    if (streamActive && hwVolumeSupported) {
                        syncFromAndroidStreamVolume(app);
                    }
                }
            };
            app.getContentResolver().registerContentObserver(Settings.System.CONTENT_URI, true, obs);
            volumeObserverRegistered = true;
        } catch (Throwable ignored) {
        }
    }

    private static void syncFromAndroidStreamVolume(Context ctx) {
        long generation = VOLUME_WRITES.generation();
        if (ctx == null || !streamActive || !hwVolumeSupported) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int minV = Build.VERSION.SDK_INT >= 28 ? am.getStreamMinVolume(AudioManager.STREAM_MUSIC) : 0;
            int maxV = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int curV = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            boolean muted = am.isStreamMute(AudioManager.STREAM_MUSIC);
            if (curV == lastSyncedStreamVol && muted == lastSyncedStreamMuted) {
                return;
            }
            lastSyncedStreamVol = curV;
            lastSyncedStreamMuted = muted;

            float pct = (muted || maxV <= minV || curV <= minV)
                    ? 0f
                    : Math.max(0f, Math.min(100f, 100f * (curV - minV) / (float) (maxV - minV)));
            boolean mute = pct <= 0.01f;
            int targetDb = UsbAudioDescriptorParser.percentToVolumeDb256(
                    pct, hwVolumeMinDb256, hwVolumeMaxDb256, hwVolumeResDb256);

            hwVolumePercent = pct;
            hwVolumeMuted = mute;
            hwVolumeCurrentDb256 = targetDb;
            scheduleHardwareVolumeTransfer(generation, targetDb, mute);
            AudioQualityMonitor.notifyUsbDirectStateChanged();
        } catch (Throwable ignored) {
        }
    }

    private static void releaseAllLocked(boolean reconnectKernelDriver) {
        try {
            stopAndDestroyStreamLocked();
        } catch (Throwable t) {
            PatchLog.e(TAG, "Could not stop USB stream", t);
        } finally {
            OWNERSHIP.clearOwner();
            activeSampleRateHz = 0;
            activeChannelCount = 0;
            activeBitDepth = 0;
            activeSourceBitDepth = 0;
            activeSubslotBytes = 0;
            activeUacVersion = 0;
            activeAlt = null;
        }
        closeConnectionLocked(reconnectKernelDriver);
    }

    private static void stopAndDestroyStreamLocked() {
        long h;
        StreamingWorker w;
        synchronized (NATIVE_HANDLE_LOCK) {
            streamActive = false;
            h = nativeHandle;
            nativeHandle = 0L;
            w = worker;
            worker = null;
        }
        if (w != null) w.requestStop();
        if (h != 0L) {
            UsbDirectNative.nativeStop(h);
        }
        if (w != null) w.awaitTermination();
        synchronized (CTRL_LOCK) {
            VOLUME_WRITES.advance();
            lastSyncedStreamVol = -1;
            activeFeatureUnit = null;
            hwVolumeSupported = false;
        }
        if (h != 0L) {
            if (!UsbDirectNative.nativeDrain(h)) {
                // usbfs release synchronously cancels outstanding URBs before their storage is freed.
                closeConnectionLocked(true);
            }
            UsbDirectNative.nativeDestroy(h);
        }
        startMediaTimeNeedsInit = true;
        OWNERSHIP.resetTimeline();
        lastReportedFrames = 0L;
    }

    private static boolean closeConnectionLocked(boolean reconnectKernelDriver) {
        UsbDeviceConnection conn;
        UsbDevice dev;
        UsbConfiguration config;
        InterfaceClaims claims;
        synchronized (CTRL_LOCK) {
            hwVolumeSupported = false;
            hwVolumeMuted = false;
            conn = openConnection;
            dev = openDevice;
            config = openConfig;
            openConfig = null;
            claims = openClaims;
            openConnection = null;
            openDevice = null;
            openClaims = null;
            parsedDevice = null;
            activeFeatureUnit = null;
        }
        return conn == null || releaseConnectionLocked(conn, dev, config, claims, reconnectKernelDriver);
    }

    private static boolean releaseConnectionLocked(UsbDeviceConnection conn, UsbDevice dev,
                                                    UsbConfiguration config, InterfaceClaims claims,
                                                    boolean reconnectKernelDriver) {
        boolean verify = reconnectKernelDriver && !claims.attempted.isEmpty();
        int deviceId = dev.getDeviceId();
        Set<Integer> ids = claims.bindings.recoveryInterfaces(claims.attempted);
        ids.addAll(RECOVERY.interfacesFor(deviceId));
        boolean previouslyReconnecting = reconnectingKernelDriver;
        if (verify) reconnectingKernelDriver = true;
        try {
            boolean recovered;
            try {
                if (verify && claims.streaming != null) {
                    try {
                        UsbInterface zero = findUsbInterface(config, claims.streaming.getId(), 0);
                        if (zero != null && !conn.setInterface(zero)) {
                            PatchLog.w(TAG, "attempt=" + attempt + " op=release.setInterface(zero) as=" + zero.getId());
                        }
                    } catch (Throwable t) {
                        PatchLog.w(TAG, "Could not reset USB streaming interface", t);
                    }
                }
                boolean releasedStreaming = releaseInterface(conn, claims.streaming);
                boolean releasedControl = releaseInterface(conn, claims.control);
                if (!verify) return true;
                recovered = releasedStreaming && releasedControl && !claims.releaseFailed
                        && reconnectInConfiguration(conn, config.getId(), ids);
            } finally {
                conn.close();
            }
            if (!recovered) {
                boolean verified = reconnectOnFreshConnection(dev, config.getId(), ids);
                recovered = ids.isEmpty() || verified;
            }
            if (recovered || Boolean.FALSE.equals(devicePresent(appContext, deviceId))) {
                clearRecovery(deviceId);
            } else {
                recoveryConfigs.put(deviceId, config.getId());
                RECOVERY.recordFailure(deviceId, ids);
            }
            if (recovered && !ids.isEmpty()) sleepQuietly(200);
            return recovered;
        } finally {
            reconnectingKernelDriver = previouslyReconnecting;
            claimingOrActive = false;
        }
    }

    private static boolean releaseInterface(UsbDeviceConnection conn, UsbInterface iface) {
        if (iface == null) return true;
        try {
            boolean released = conn.releaseInterface(iface);
            if (!released) PatchLog.w(TAG, "failure attempt=" + attempt + " op=releaseInterface id=" + iface.getId());
            return released;
        } catch (Throwable t) {
            PatchLog.w(TAG, "Could not release interface " + iface.getId(), t);
            return false;
        }
    }

    private static boolean reconnectInConfiguration(UsbDeviceConnection conn, int expected, Set<Integer> ids) {
        try {
            UsbAudioDescriptorParser.ActiveConfiguration active =
                    new UsbAudioDescriptorParser.ActiveConfiguration(conn::controlTransfer, 0);
            if (active.confirms(expected)) return reconnectDrivers(conn, ids);
            PatchLog.w(TAG, "recovery attempt=" + attempt + " expectedCfg=" + expected
                    + " activeCfg=" + active.value + " ret=" + active.transferResult);
        } catch (RuntimeException e) {
            PatchLog.w(TAG, "Could not verify configuration before kernel driver recovery", e);
        }
        return false;
    }

    private static boolean reconnectDrivers(UsbDeviceConnection conn, Set<Integer> ids) {
        if (ids.isEmpty()) return true;
        try {
            int[] ordered = new int[ids.size()];
            int i = 0;
            for (int id : ids) ordered[i++] = id;
            boolean connected = UsbDirectNative.nativeReconnectKernelDrivers(conn.getFileDescriptor(), ordered);
            if (!connected) PatchLog.w(TAG, "failure attempt=" + attempt + " op=reconnectKernelDrivers interfaces=" + ids);
            return connected;
        } catch (Throwable t) {
            PatchLog.e(TAG, "USB kernel driver recovery failed", t);
            return false;
        }
    }

    // =========================================================================
    // Hot-Plug Broadcast Observer & Helpers
    // =========================================================================

    private static synchronized void ensureUsbBroadcastReceiverRegistered(Context app) {
        if (usbReceiverRegistered || app == null) return;
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
            filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    if (intent == null) return;
                    String action = intent.getAction();
                    if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                        UsbDevice detached = Build.VERSION.SDK_INT >= 33
                                ? intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice.class)
                                : intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                        CTRL_EXECUTOR.execute(() -> {
                            if (detached != null && !isUsbAudioPlaybackDevice(detached)) return;
                            boolean shouldPause = false;
                            synchronized (LOCK) {
                                if (detached != null) {
                                    int id = detached.getDeviceId();
                                    UNSUPPORTED_PLAYBACK.detached(id);
                                    clearRecovery(id);
                                    if (RETRY.failedOnDevice(id)) {
                                        RETRY.clear();
                                        lastErrorReason = ERR_NONE;
                                        lastErrorRateHz = 0;
                                    }
                                }
                                boolean matchedOpen = openDevice != null && (detached == null
                                        ? Boolean.FALSE.equals(devicePresent(app, openDevice.getDeviceId()))
                                        : openDevice.getDeviceId() == detached.getDeviceId());
                                boolean wasStreamingOrClaimed = matchedOpen && (streamActive || claimingOrActive);
                                boolean wasPlaying = isSinkPlaying(OWNERSHIP.currentOwner());
                                long now = SystemClock.elapsedRealtime();
                                boolean recentFailure = lastUnexpectedWorkerFailureAtMs > 0L
                                        && (now - lastUnexpectedWorkerFailureAtMs) < RECENT_WORKER_FAILURE_WINDOW_MS;
                                shouldPause = UsbDirectLifecyclePolicy.shouldPauseOnPhysicalDetach(
                                        wasStreamingOrClaimed,
                                        recentFailure,
                                        wasPlaying || (recentFailure && lastUnexpectedWorkerFailureWasPlaying)
                                );
                                UsbHardwareProbe remaining = probeUsbAudioHardware(app, detached);
                                boolean shouldDisable = remaining.querySucceeded
                                        && UsbDirectLifecyclePolicy.shouldDisableOnDetach(
                                                usbDirectEnabled,
                                                remaining.device != null,
                                                remaining.hasPermission
                                        );
                                if (shouldPause && activeNoisyReceiverRef.get() != null) {
                                    pausingAfterDetachUntilMs = SystemClock.elapsedRealtime() + DETACH_PAUSE_HOLD_MS;
                                }
                                if (matchedOpen) {
                                    PatchLog.i(TAG, "USB DAC detached; releasing USB Direct stream");
                                    releaseAllLocked(false);
                                }
                                if (shouldDisable) {
                                    PatchLog.i(TAG, "USB DAC detached; turning off USB Direct setting");
                                    disableUsbDirectSettingLocked();
                                }
                                if (matchedOpen || shouldDisable) {
                                    lastUnexpectedWorkerFailureAtMs = 0L;
                                    lastUnexpectedWorkerFailureWasPlaying = false;
                                    if (!shouldPause) {
                                        AudioQualityBitPerfect.requestReconfigure();
                                    }
                                }
                            }
                            if (shouldPause) {
                                pausePlaybackAfterPhysicalDetach();
                            }
                            AudioQualityMonitor.notifyUsbDirectStateChanged();
                        });
                    } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                        UsbDevice attached = Build.VERSION.SDK_INT >= 33
                                ? intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice.class)
                                : intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                        CTRL_EXECUTOR.execute(() -> {
                            if (!isUsbAudioPlaybackDevice(attached)) return;
                            synchronized (LOCK) {
                                RETRY.clear();
                                lastErrorReason = ERR_NONE;
                                lastErrorRateHz = 0;
                            }
                            reconcileSettingWithHardware(app);
                            if (usbDirectEnabled) {
                                AudioQualityBitPerfect.requestReconfigure();
                            }
                            AudioQualityMonitor.notifyUsbDirectStateChanged();
                        });
                    }
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                app.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                app.registerReceiver(receiver, filter);
            }
            usbReceiverRegistered = true;
        } catch (Throwable ignored) {
        }
    }

    private static boolean isOwnedBy(Object sink) {
        return OWNERSHIP.isOwner(sink);
    }

    private static boolean isFormatCompatibleWithActiveStream(SinkFormat fmt) {
        if (fmt == null || activeAlt == null) return false;
        if (fmt.sampleRate != activeSampleRateHz || fmt.channelCount != activeChannelCount) {
            return false;
        }
        int srcBits = AudioQualityModels.bitDepthFromEncoding(fmt.encoding);
        return UsbDirectLifecyclePolicy.canReuseBitDepth(activeBitDepth, activeSourceBitDepth, srcBits);
    }

    private static boolean isUsbAudioPlaybackDevice(UsbDevice device) {
        if (device == null) return false;
        for (int index = 0; index < device.getConfigurationCount(); index++) {
            if (hasPlaybackEndpoint(device.getConfiguration(index))) return true;
        }
        return false;
    }

    private static boolean hasPlaybackEndpoint(UsbConfiguration config) {
        int count = config.getInterfaceCount();
        for (int i = 0; i < count; i++) {
            UsbInterface iface = config.getInterface(i);
            if (iface.getInterfaceClass() == UsbConstants.USB_CLASS_AUDIO
                    && iface.getInterfaceSubclass() == 2) {
                int epCount = iface.getEndpointCount();
                for (int e = 0; e < epCount; e++) {
                    UsbEndpoint ep = iface.getEndpoint(e);
                    if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_ISOC
                            && ep.getDirection() == UsbConstants.USB_DIR_OUT
                            && ((ep.getAttributes() >>> 4) & 3) != 1) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static UsbInterface findUsbInterface(UsbConfiguration config, int ifaceId, int altSetting) {
        int count = config.getInterfaceCount();
        for (int i = 0; i < count; i++) {
            UsbInterface iface = config.getInterface(i);
            if (iface.getId() == ifaceId && iface.getAlternateSetting() == altSetting) {
                return iface;
            }
        }
        return null;
    }

    private static boolean isAudioInterface(UsbInterface iface, int subclass) {
        return iface != null && iface.getInterfaceClass() == UsbConstants.USB_CLASS_AUDIO
                && iface.getInterfaceSubclass() == subclass;
    }

    private static LinkedHashSet<Integer> audioInterfaceIds(UsbConfiguration config) {
        LinkedHashSet<Integer> ids = new LinkedHashSet<>();
        for (int i = 0; i < config.getInterfaceCount(); i++) {
            UsbInterface iface = config.getInterface(i);
            if (isAudioInterface(iface, 1)) ids.add(iface.getId());
        }
        for (int i = 0; i < config.getInterfaceCount(); i++) {
            UsbInterface iface = config.getInterface(i);
            if (iface.getInterfaceClass() == UsbConstants.USB_CLASS_AUDIO) ids.add(iface.getId());
        }
        return ids;
    }

    private static String safeDeviceName(UsbDevice device) {
        if (device == null) return "";
        try {
            String prod = device.getProductName();
            if (prod != null && !prod.trim().isEmpty()) return prod.trim();
            String mfg = device.getManufacturerName();
            if (mfg != null && !mfg.trim().isEmpty()) return mfg.trim();
        } catch (Throwable ignored) {
        }
        return "USB Audio DAC";
    }

    private static void loadPreferenceIfNeeded(Context ctx) {
        if (prefLoaded || ctx == null) return;
        boolean loaded;
        synchronized (toggleGeneration) {
            if (prefLoaded) return;
            try {
                SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                loaded = sp.getBoolean(KEY_USB_DIRECT_ENABLED, false);
            } catch (Throwable ignored) {
                loaded = false;
            }
            usbDirectEnabled = loaded;
            prefLoaded = true;
        }
        if (loaded) {
            scheduleHardwareReconciliation(ctx);
        }
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    // =========================================================================
    // Single-Owner High-Priority USB Streaming Worker Thread
    // =========================================================================

    private static final class QueueItem {
        static final int KIND_PCM = 0;
        static final int KIND_FLUSH = 1;
        static final int KIND_EOS_DRAIN = 2;
        static final int KIND_STOP = 3;

        final int kind;
        final byte[] data;
        final int encoding;
        final int seq;
        final EosDrain drain;

        QueueItem(int kind, byte[] data, int encoding, int seq) {
            this(kind, data, encoding, seq, null);
        }

        QueueItem(int kind, byte[] data, int encoding, int seq, EosDrain drain) {
            this.kind = kind;
            this.data = data;
            this.encoding = encoding;
            this.seq = seq;
            this.drain = drain;
        }
    }

    private static final class StreamingWorker {
        private final long handle;
        private final ArrayBlockingQueue<QueueItem> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
        private final AtomicInteger pendingPcmCount = new AtomicInteger(0);
        private final Object pauseLock = new Object();
        private volatile boolean running = true;
        private volatile boolean paused = false;
        private volatile boolean failed = false;
        private volatile int lastWriteError = 0;
        private volatile int measuredRateHz;
        private Thread thread;

        StreamingWorker(long handle) {
            this.handle = handle;
            measuredRateHz = UsbDirectNative.nativeGetMeasuredRateHz(handle);
        }

        void start() {
            thread = new Thread(this::runLoop, "VoidhackUsbStream");
            thread.setPriority(Thread.MAX_PRIORITY);
            thread.start();
        }

        boolean enqueuePcm(byte[] bytes, int encoding) {
            synchronized (pauseLock) {
                if (!running || failed) return false;
                pendingPcmCount.incrementAndGet();
                if (queue.offer(new QueueItem(QueueItem.KIND_PCM, bytes, encoding, 0))) return true;
                pendingPcmCount.decrementAndGet();
                return false;
            }
        }

        void enqueueFlush(int seq) {
            synchronized (pauseLock) {
                if (!running) return;
                queue.clear();
                pendingPcmCount.set(0);
                queue.offer(new QueueItem(QueueItem.KIND_FLUSH, null, 0, seq));
                pauseLock.notifyAll();
            }
        }

        void enqueueEosDrain(EosDrain drain) {
            synchronized (pauseLock) {
                if (!running) return;
                queue.offer(new QueueItem(QueueItem.KIND_EOS_DRAIN, null, 0, 0, drain));
                pauseLock.notifyAll();
            }
        }

        void setPaused(boolean pause) {
            synchronized (pauseLock) {
                this.paused = pause;
                pauseLock.notifyAll();
            }
        }

        int audioQueueSize() {
            return Math.max(0, pendingPcmCount.get());
        }

        boolean hasPendingAudio() {
            return pendingPcmCount.get() > 0;
        }

        boolean hasFailed() {
            return failed;
        }

        int lastWriteError() {
            return lastWriteError;
        }

        void requestStop() {
            synchronized (pauseLock) {
                running = false;
                queue.clear();
                pendingPcmCount.set(0);
                queue.offer(new QueueItem(QueueItem.KIND_STOP, null, 0, 0));
                pauseLock.notifyAll();
            }
        }

        void awaitTermination() {
            // Only the connection owner joins the worker; even an interrupted caller must wait.
            boolean interrupted = false;
            try {
                while (true) {
                    try {
                        thread.join();
                        return;
                    } catch (InterruptedException ignored) {
                        interrupted = true;
                    }
                }
            } finally {
                if (interrupted) Thread.currentThread().interrupt();
            }
        }

        private void runLoop() {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO);
            } catch (Throwable ignored) {
            }

            UsbDirectPlaybackActivity playbackActivity = new UsbDirectPlaybackActivity();
            try {
                stream(playbackActivity);
            } catch (Throwable t) {
                failed = true;
                PatchLog.e(TAG, "USB streaming worker stopped unexpectedly", t);
            } finally {
                running = false;
                playbackActivity.release();
                if (failed) CTRL_EXECUTOR.execute(() -> handleWorkerFailure(OWNERSHIP.currentOwner(), this));
            }
        }

        private QueueItem awaitFlushWhilePaused() {
            synchronized (pauseLock) {
                while (running && paused) {
                    QueueItem head = queue.peek();
                    if (head != null && head.kind == QueueItem.KIND_FLUSH) {
                        return queue.poll();
                    }
                    try {
                        pauseLock.wait();
                    } catch (InterruptedException ignored) {
                    }
                }
            }
            return null;
        }

        private boolean drainForPlayback() {
            int result = UsbDirectNative.nativeDrainUrbs(handle);
            if (result >= 0) return true;
            if (running) {
                lastWriteError = result;
                failed = true;
                running = false;
            }
            return false;
        }

        private void stream(UsbDirectPlaybackActivity playbackActivity) {
            boolean drainedWhilePaused = false;
            while (running) {
                if (paused) {
                    if (!drainedWhilePaused) {
                        if (!drainForPlayback()) return;
                        playbackActivity.setPlaying(false);
                        drainedWhilePaused = true;
                    }
                    QueueItem flush = awaitFlushWhilePaused();
                    if (flush != null) {
                        UsbDirectNative.nativeFlush(handle);
                        COMPLETED_FLUSH_SEQ.set(flush.seq);
                    }
                    continue;
                }
                drainedWhilePaused = false;

                QueueItem item;
                try {
                    item = queue.poll(60L, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    continue;
                }
                if (!running) return;
                if (item == null) continue;

                switch (item.kind) {
                    case QueueItem.KIND_STOP:
                        running = false;
                        return;
                    case QueueItem.KIND_FLUSH:
                        if (!drainForPlayback()) return;
                        UsbDirectNative.nativeFlush(handle);
                        COMPLETED_FLUSH_SEQ.set(item.seq);
                        break;
                    case QueueItem.KIND_EOS_DRAIN:
                        if (!drainForPlayback()) return;
                        // Serialize the next owner's clock origin with the last queued PCM write.
                        item.drain.complete(UsbDirectNative.nativeGetFramesWritten(handle));
                        playbackActivity.setPlaying(false);
                        break;
                    case QueueItem.KIND_PCM:
                        pendingPcmCount.decrementAndGet();
                        playbackActivity.setPlaying(true);
                        int written = UsbDirectNative.nativeWritePcm(
                                handle, item.data, 0, item.data.length, item.encoding);
                        if (written < 0) {
                            if (!running) return;
                            PatchLog.e(TAG, "nativeWritePcm failed with err=" + written);
                            lastWriteError = written;
                            failed = true;
                            running = false;
                            return;
                        }
                        measuredRateHz = UsbDirectNative.nativeGetMeasuredRateHz(handle);
                        break;
                    default:
                        break;
                }
            }
        }
    }
}
