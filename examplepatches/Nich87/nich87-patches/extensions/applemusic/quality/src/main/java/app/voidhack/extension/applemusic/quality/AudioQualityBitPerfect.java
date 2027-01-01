package app.voidhack.extension.applemusic.quality;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioMixerAttributes;
import android.media.AudioTrack;
import android.os.Build;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.quality.AudioQualityModels.MixerAttempt;
import app.voidhack.extension.applemusic.quality.AudioQualityModels.UsbMixerOption;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiPredicate;

/**
 * Implements Android 14+ official USB Exclusive Bit-Perfect audio output
 * (AudioManager.setPreferredMixerAttributes with MIXER_BEHAVIOR_BIT_PERFECT,
 * or MIXER_BEHAVIOR_DEFAULT high-res USB mixer when bit-perfect is unavailable),
 * including bit-exact integer PCM delivery (16-bit, 24-bit packed, 32-bit)
 * and safe seamless fallback to Apple Music's standard AudioTrack.
 */
public final class AudioQualityBitPerfect {
    private static final String TAG = "VoidhackBitPerfect";
    private static final String PREFS_NAME = "voidhack_audio_quality";
    private static final String KEY_USB_EXCLUSIVE = "usb_exclusive_bit_perfect";
    private static final int LOGGED_RELEASED_WRITE = 1;
    private static final int LOGGED_EMPTY_CONVERSION = 2;

    private static volatile Context appContext;
    private static volatile boolean prefLoaded;
    private static volatile boolean exclusiveUsbEnabled;

    private static final AtomicBoolean RECONFIGURE_REQUESTED = new AtomicBoolean(false);
    private static final Map<AudioTrack, ActiveTrackSession> ACTIVE_SESSIONS =
            Collections.synchronizedMap(new WeakHashMap<>());
    // A trailing write after release still needs the conversion guard until the track is collected.
    private static final Map<AudioTrack, Integer> CONVERTED_TRACK_ERRORS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final PreferredMixer<MixerProfile> MIXER =
            new PreferredMixer<>(AudioQualityBitPerfect::applyMixer);

    private static final AtomicLong configGeneration = new AtomicLong();
    private static volatile MixerAttempt lastAttempt = MixerAttempt.NONE;

    static MixerAttempt getLastAttemptForDevice(int deviceId) {
        return lastAttempt.forConfiguration(deviceId, configGeneration.get());
    }

    static void onPlaybackConfigurationChanged() {
        configGeneration.incrementAndGet();
    }

    static int getLastAttemptOutcomeForDevice(int deviceId) {
        return getLastAttemptForDevice(deviceId).outcome;
    }

    static AudioAttributes getLastConfiguredAudioAttributes() {
        MixerProfile profile = MIXER.current;
        return profile == null ? null : profile.attrs;
    }

    private AudioQualityBitPerfect() {}

    static void initialize(Context context) {
        if (context == null) return;
        appContext = context.getApplicationContext();
        loadPreferenceIfNeeded(appContext);
    }

    static boolean isExclusiveUsbEnabled(Context context) {
        if (context != null && appContext == null) {
            appContext = context.getApplicationContext();
        }
        loadPreferenceIfNeeded(appContext);
        return exclusiveUsbEnabled;
    }

    static boolean isSettingEnabledFast() {
        loadPreferenceIfNeeded(appContext);
        return exclusiveUsbEnabled;
    }

    static boolean hasActiveSessionFast() {
        return liveProfile() != null;
    }

    private static MixerProfile liveProfile() {
        MixerProfile latest = null;
        synchronized (ACTIVE_SESSIONS) {
            if (ACTIVE_SESSIONS.isEmpty()) return null;
            for (Map.Entry<AudioTrack, ActiveTrackSession> entry : ACTIVE_SESSIONS.entrySet()) {
                ActiveTrackSession session = entry.getValue();
                if (session.routeEligible && isTrackInitialized(entry.getKey())
                        && (latest == null || session.profile.generation > latest.generation)) {
                    latest = session.profile;
                }
            }
        }
        return latest;
    }

    private static boolean isTrackInitialized(AudioTrack track) {
        if (track == null) return false;
        try {
            return track.getState() == AudioTrack.STATE_INITIALIZED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void setExclusiveUsbEnabled(Context context, boolean enabled) {
        boolean cleared = false;
        synchronized (AudioQualityBitPerfect.class) {
            if (context != null) {
                appContext = context.getApplicationContext();
            }
            exclusiveUsbEnabled = enabled;
            prefLoaded = true;
            if (appContext != null) {
                try {
                    SharedPreferences sp = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    sp.edit().putBoolean(KEY_USB_EXCLUSIVE, enabled).apply();
                } catch (Throwable ignored) {
                }
            }
            if (!enabled) {
                cleared = clearPreferredMixerSafely();
            }
            requestReconfigure();
        }
        AudioQualityMonitor.onBitPerfectStateChanged(cleared);
    }

    static void requestReconfigure() {
        RECONFIGURE_REQUESTED.set(true);
    }

    /**
     * Called on ExoPlayer's playback thread at the start of DefaultAudioSink.handleBuffer().
     */
    public static boolean consumeReconfigureRequest() {
        return RECONFIGURE_REQUESTED.compareAndSet(true, false);
    }

    static boolean isBitPerfectTrackActive(AudioTrack track, int deviceId) {
        ActiveTrackSession s = ACTIVE_SESSIONS.get(track);
        return s != null && s.activeOn(deviceId) && s.bitPerfect;
    }

    static boolean isPreferredMixerTrackActive(AudioTrack track, int deviceId) {
        ActiveTrackSession s = ACTIVE_SESSIONS.get(track);
        return s != null && s.activeOn(deviceId) && !s.bitPerfect;
    }

    static void onAudioTrackReleased(AudioTrack released) {
        if (released == null) return;
        boolean changed;
        synchronized (AudioQualityBitPerfect.class) {
            if (ACTIVE_SESSIONS.remove(released) == null) return;
            changed = MIXER.onRelease(liveProfile());
        }
        if (changed) AudioQualityMonitor.onBitPerfectStateChanged(true);
    }

    /**
     * Called when DefaultAudioSink opens a non-PCM bitstream track (e.g. Dolby Atmos) so any
     * previously configured PCM preferredMixerAttributes do not remain dangling when no live
     * PCM bit-perfect session exists.
     */
    public static void onNonPcmTrackOpening() {
        boolean cleared;
        synchronized (AudioQualityBitPerfect.class) {
            lastAttempt = MixerAttempt.NONE;
            cleared = MIXER.onFallback(liveProfile());
        }
        if (cleared) {
            AudioQualityMonitor.onBitPerfectStateChanged(true);
        }
    }

    static void onTrackRoutingChanged(AudioTrack track, AudioDeviceInfo routedDevice) {
        if (Build.VERSION.SDK_INT < 34 || routedDevice == null) return;
        Context ctx = appContext;
        if (ctx == null || UsbDirectAudioEngine.isEnabled(ctx)) return;
        boolean usb = AudioQualityModels.isUsbDeviceType(routedDevice.getType());
        int id = routedDevice.getId();
        synchronized (AudioQualityBitPerfect.class) {
            ActiveTrackSession session = ACTIVE_SESSIONS.get(track);
            if (session == null || !session.onRouteChanged(usb, id)) {
                if (usb && (session == null || !session.routeEligible) && isExclusiveUsbEnabled(ctx)
                        && getLastAttemptOutcomeForDevice(id) == AudioQualityModels.USB_MIXER_ATTEMPT_NONE) {
                    requestReconfigure();
                }
                return;
            }
            if (MIXER.current == session.profile) {
                lastAttempt = MixerAttempt.NONE;
                MIXER.onFallback(liveProfile());
            }
            requestReconfigure();
        }
        AudioQualityMonitor.onBitPerfectStateChanged(true);
    }

    private static void invalidateSessions(AudioDeviceInfo removed) {
        synchronized (ACTIVE_SESSIONS) {
            for (ActiveTrackSession session : ACTIVE_SESSIONS.values()) {
                if (removed == null || session.profile.deviceId == removed.getId()) {
                    session.routeEligible = false;
                }
            }
        }
    }

    static void onUsbDeviceRemoved(AudioDeviceInfo removed) {
        boolean changed = false;
        synchronized (AudioQualityBitPerfect.class) {
            invalidateSessions(removed);
            MixerProfile prev = MIXER.current;
            if (removed == null || (prev != null && prev.deviceId == removed.getId())
                    || lastAttempt.deviceId == removed.getId()) {
                lastAttempt = MixerAttempt.NONE;
                MIXER.onFallback(liveProfile());
                requestReconfigure();
                changed = true;
            }
        }
        if (changed) {
            AudioQualityMonitor.onBitPerfectStateChanged(true);
        }
    }

    static void onUsbDeviceAdded(AudioDeviceInfo added) {
        if (added != null && AudioQualityModels.isUsbDeviceType(added.getType())
                && isExclusiveUsbEnabled(appContext)) {
            requestReconfigure();
        }
    }

    static List<AudioQualityModels.UsbMixerOption> querySupportedUsbMixers(AudioManager am, AudioDeviceInfo device) {
        if (Build.VERSION.SDK_INT < 34 || am == null || device == null
                || !AudioQualityModels.isUsbDeviceType(device.getType())) {
            return Collections.emptyList();
        }
        try {
            return toMixerOptions(am.getSupportedMixerAttributes(device));
        } catch (Throwable t) {
            PatchLog.w(TAG, "Failed to query supported USB mixer attributes", t);
            return Collections.emptyList();
        }
    }

    private static List<AudioQualityModels.UsbMixerOption> toMixerOptions(List<AudioMixerAttributes> attributes) {
        if (attributes == null || attributes.isEmpty()) return Collections.emptyList();
        List<AudioQualityModels.UsbMixerOption> options = new ArrayList<>(attributes.size());
        for (AudioMixerAttributes attr : attributes) {
            if (attr == null || attr.getFormat() == null) continue;
            AudioFormat f = attr.getFormat();
            options.add(new AudioQualityModels.UsbMixerOption(
                    attr.getMixerBehavior() == AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT,
                    f.getEncoding(), f.getSampleRate(), f.getChannelMask()));
        }
        return options;
    }

    /**
     * Hooked into DefaultAudioSink$Configuration.createAudioTrackV21().
     * Attempts to configure Android 14+ MIXER_BEHAVIOR_BIT_PERFECT (or high-res USB preferred mixer)
     * on the active USB DAC and open an exact-matching PCM AudioTrack.
     * Returns null on any unsupported condition or error so Apple Music falls back cleanly.
     */
    public static synchronized AudioTrack tryCreateBitPerfectAudioTrack(
            AudioAttributes audioAttributes,
            int sampleRateHz,
            int channelMask,
            int exoOutputEncoding,
            int exoBufferSizeBytes,
            int audioSessionId,
            int sourceBits) {
        long generation = configGeneration.incrementAndGet();
        String request = "rate=" + sampleRateHz + " mask=0x" + Integer.toHexString(channelMask)
                + " encoding=" + exoOutputEncoding + " bits=" + sourceBits;
        if (Build.VERSION.SDK_INT < 34) {
            PatchLog.i(TAG, "Preferred mixer needs Android 14: " + request);
            return null;
        }
        Context ctx = appContext;
        if (ctx == null || !isExclusiveUsbEnabled(ctx) || UsbDirectAudioEngine.isEnabled(ctx)) {
            clearPreferredMixerSafely();
            String reason = ctx == null ? "Missing application context"
                    : (exclusiveUsbEnabled ? "USB Direct enabled" : "USB preferred mixer disabled");
            PatchLog.i(TAG, reason + ": " + request);
            return null;
        }
        if (audioAttributes == null || audioAttributes.getUsage() != AudioAttributes.USAGE_MEDIA) {
            MIXER.onFallback(liveProfile());
            PatchLog.i(TAG, "Missing media audio attributes: " + request);
            return null;
        }
        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) {
            MIXER.onFallback(liveProfile());
            PatchLog.w(TAG, "AudioManager unavailable: " + request);
            return null;
        }
        AudioDeviceInfo usbDevice = findActiveUsbOutputDevice(am, audioAttributes);
        if (usbDevice == null) {
            MIXER.onFallback(liveProfile());
            PatchLog.i(TAG, "No routed USB output: " + request);
            return null;
        }

        int deviceId = usbDevice.getId();
        MixerAttempt attempt = new MixerAttempt(deviceId, generation, false, AudioQualityModels.USB_MIXER_ATTEMPT_NONE,
                sampleRateHz, sourceBits);
        request += " device=" + deviceId;
        List<AudioMixerAttributes> rawSupported;
        try {
            rawSupported = am.getSupportedMixerAttributes(usbDevice);
        } catch (Throwable e) {
            return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED,
                    "getSupportedMixerAttributes threw: " + request, e);
        }
        request += " rawSupported=" + rawSupported;
        List<UsbMixerOption> options = toMixerOptions(rawSupported);
        UsbMixerOption chosenOpt = AudioQualityModels.selectBestUsbMixerOption(
                options, sampleRateHz, channelMask, sourceBits, exoOutputEncoding, true);
        if (chosenOpt == null || channelMask == 0 || AudioQualityModels.bytesPerSample(exoOutputEncoding) <= 0) {
            return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED,
                    "No matching USB mixer profile: " + request, null);
        }

        MixerProfile profile;
        while (true) {
            attempt = new MixerAttempt(deviceId, generation, chosenOpt.bitPerfect, AudioQualityModels.USB_MIXER_ATTEMPT_NONE,
                    sampleRateHz, sourceBits);
            AudioMixerAttributes matched = findExactPlatformAttribute(rawSupported, chosenOpt);
            if (matched == null) {
                return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED,
                        "Selected profile absent from platform attributes: " + request, null);
            }
            profile = new MixerProfile(deviceId, generation, am, audioAttributes, usbDevice, matched);
            if (MIXER.select(profile)) break;
            PatchLog.w(TAG, "USB mixer profile rejected: " + matched);
            chosenOpt = nextMixerAfterRejection(options, chosenOpt, sourceBits, exoOutputEncoding);
            if (chosenOpt == null) {
                return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_SETTER_REJECTED,
                        "setPreferredMixerAttributes failed: " + request, null);
            }
        }

        request += " selected=" + profile.mixer;
        AudioFormat targetFormat = profile.mixer.getFormat();
        int channelCount = Integer.bitCount(targetFormat.getChannelMask());
        if (channelCount <= 0) channelCount = 2;
        int srcSampleBytes = AudioQualityModels.bytesPerSample(exoOutputEncoding);
        int dstSampleBytes = AudioQualityModels.bytesPerSample(targetFormat.getEncoding());
        int srcFrameSize = srcSampleBytes * channelCount;
        int dstFrameSize = dstSampleBytes * channelCount;

        int minBuf;
        try {
            minBuf = AudioTrack.getMinBufferSize(targetFormat.getSampleRate(),
                    targetFormat.getChannelMask(), targetFormat.getEncoding());
        } catch (Throwable e) {
            return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_TRACK_FAILED,
                    "getMinBufferSize threw: " + request, e);
        }
        if (minBuf <= 0) {
            return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_TRACK_FAILED,
                    "getMinBufferSize returned " + minBuf + ": " + request, null);
        }
        long scaledBuf = ((long) Math.max(exoBufferSizeBytes, srcFrameSize) * dstFrameSize) / srcFrameSize;
        int targetBuf = (int) Math.max((long) minBuf * 2L, scaledBuf);
        targetBuf = ((targetBuf + dstFrameSize - 1) / dstFrameSize) * dstFrameSize;

        AudioTrack track = null;
        try {
            AudioTrack.Builder builder = new AudioTrack.Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(targetFormat)
                    .setBufferSizeInBytes(targetBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM);
            if (audioSessionId > 0) {
                builder.setSessionId(audioSessionId);
            }
            track = builder.build();
            if (track.getState() != AudioTrack.STATE_INITIALIZED) {
                track.release();
                return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_TRACK_FAILED,
                        "AudioTrack not initialized: " + request, null);
            }
            ActiveTrackSession session = new ActiveTrackSession(
                    exoOutputEncoding,
                    targetFormat.getEncoding(),
                    channelCount,
                    chosenOpt.bitPerfect,
                    profile
            );
            if (session.conversion != null) {
                CONVERTED_TRACK_ERRORS.put(track, 0);
            }
            ACTIVE_SESSIONS.put(track, session);
            MIXER.onOpened();
            lastAttempt = attempt.withOutcome(AudioQualityModels.USB_MIXER_ATTEMPT_ACTIVE);
            PatchLog.i(TAG, "Opened USB " + (chosenOpt.bitPerfect ? "BIT-PERFECT" : "PREFERRED-MIXER")
                    + " AudioTrack: " + request);
            AudioQualityMonitor.onBitPerfectStateChanged(false);
            return track;
        } catch (Throwable t) {
            if (track != null) {
                ACTIVE_SESSIONS.remove(track);
                try {
                    track.release();
                } catch (Throwable ignored) {
                }
            }
            return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_TRACK_FAILED,
                    "AudioTrack creation failed: " + request, t);
        }
    }

    static UsbMixerOption nextMixerAfterRejection(List<UsbMixerOption> remaining, UsbMixerOption rejected,
            int sourceBits, int sourceEncoding) {
        // Some HALs advertise duplicate profiles. Try each matching behavior and encoding only once.
        remaining.removeIf(option -> option.bitPerfect == rejected.bitPerfect && option.encoding == rejected.encoding
                && option.sampleRateHz == rejected.sampleRateHz && option.channelMask == rejected.channelMask);
        return AudioQualityModels.selectBestUsbMixerOption(remaining, rejected.sampleRateHz, rejected.channelMask,
                sourceBits, sourceEncoding, true);
    }

    private static AudioTrack mixerFallback(MixerAttempt attempt, int outcome, String message, Throwable cause) {
        PatchLog.w(TAG, message, cause);
        MIXER.onFallback(liveProfile());
        lastAttempt = attempt.withOutcome(outcome);
        AudioQualityMonitor.onBitPerfectStateChanged(false);
        return null;
    }

    /**
     * Hooked into DefaultAudioSink.writeNonBlockingV21().
     * Passes through untouched for normal tracks or same-encoding tracks; performs lossless
     * bit-exact integer PCM conversion with partial-write safety when active USB Bit-Perfect
     * track uses a different PCM container width (e.g., Float -> 24-bit packed / 32-bit int).
     */
    public static int writeNonBlocking(AudioTrack track, ByteBuffer buffer, int size) {
        if (track == null || buffer == null) return AudioTrack.ERROR_BAD_VALUE;
        ActiveTrackSession session = ACTIVE_SESSIONS.get(track);
        if (session == null) {
            if (CONVERTED_TRACK_ERRORS.containsKey(track)) {
                if (firstWriteError(track, LOGGED_RELEASED_WRITE)) {
                    PatchLog.e(TAG, "Blocked raw PCM write to converted track without active session: track=@"
                            + Integer.toHexString(System.identityHashCode(track)) + " trackEnc=" + track.getAudioFormat());
                }
                return AudioTrack.ERROR_INVALID_OPERATION;
            }
            return track.write(buffer, size, AudioTrack.WRITE_NON_BLOCKING);
        }
        synchronized (session) {
            if (session.conversion != null) return session.writeConverted(track, buffer, size);
            int written = track.write(buffer, size, AudioTrack.WRITE_NON_BLOCKING);
            session.logFirstWrite(track, buffer, size, 0, written);
            return written;
        }
    }

    private static boolean firstWriteError(AudioTrack track, int reason) {
        synchronized (CONVERTED_TRACK_ERRORS) {
            int logged = CONVERTED_TRACK_ERRORS.get(track);
            if ((logged & reason) != 0) return false;
            CONVERTED_TRACK_ERRORS.put(track, logged | reason);
            return true;
        }
    }

    static AudioDeviceInfo findActiveUsbOutputDevice(AudioManager am, AudioAttributes attrs) {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                List<AudioDeviceInfo> routed = am.getAudioDevicesForAttributes(attrs);
                if (routed != null) {
                    for (AudioDeviceInfo dev : routed) {
                        if (dev != null && dev.isSink() && AudioQualityModels.isUsbDeviceType(dev.getType())) {
                            return dev;
                        }
                    }
                    // If Android explicitly routes media to a non-USB device (e.g. Bluetooth), do not hijack USB.
                    if (!routed.isEmpty()) {
                        return null;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            AudioDeviceInfo[] outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            for (AudioDeviceInfo dev : outputs) {
                if (dev != null && dev.isSink() && AudioQualityModels.isUsbDeviceType(dev.getType())) {
                    return dev;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static AudioMixerAttributes findExactPlatformAttribute(
            List<AudioMixerAttributes> list,
            AudioQualityModels.UsbMixerOption opt) {
        int desiredBehavior = opt.bitPerfect
                ? AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT
                : AudioMixerAttributes.MIXER_BEHAVIOR_DEFAULT;
        for (AudioMixerAttributes attr : list) {
            if (attr == null || attr.getFormat() == null) continue;
            AudioFormat f = attr.getFormat();
            if (attr.getMixerBehavior() == desiredBehavior
                    && f.getEncoding() == opt.encoding
                    && f.getSampleRate() == opt.sampleRateHz
                    && f.getChannelMask() == opt.channelMask) {
                return attr;
            }
        }
        return null;
    }

    private static boolean clearPreferredMixerSafely() {
        invalidateSessions(null);
        lastAttempt = MixerAttempt.NONE;
        return MIXER.onFallback(null);
    }

    static final class MixerProfile {
        final int deviceId;
        final long generation;
        final AudioManager manager;
        final AudioAttributes attrs;
        final AudioDeviceInfo device;
        final AudioMixerAttributes mixer;

        MixerProfile(int deviceId, long generation, AudioManager manager, AudioAttributes attrs,
                AudioDeviceInfo device, AudioMixerAttributes mixer) {
            this.deviceId = deviceId;
            this.generation = generation;
            this.manager = manager;
            this.attrs = attrs;
            this.device = device;
            this.mixer = mixer;
        }
    }

    // All mutations run under AudioQualityBitPerfect.class. A profile is provisional until
    // AudioTrack initialization succeeds. A fallback keeps the last live PCM profile only.
    static final class PreferredMixer<T> {
        private final BiPredicate<T, T> apply;
        private volatile T current;
        private boolean clearPending;

        PreferredMixer(BiPredicate<T, T> apply) {
            this.apply = apply;
        }

        boolean select(T profile) {
            if (!apply.test(current, profile)) return false;
            current = profile;
            return true;
        }

        void onOpened() {
            clearPending = false;
        }

        boolean onFallback(T live) {
            clearPending = live != null;
            return reconcile(live);
        }

        boolean onRelease(T live) {
            return (clearPending || live != null) && reconcile(live);
        }

        private boolean reconcile(T live) {
            if (current == live) return false;
            if (live != null && select(live)) return true;
            clearPending = false;
            return select(null);
        }
    }

    private static boolean applyMixer(MixerProfile previous, MixerProfile target) {
        if (Build.VERSION.SDK_INT < 34) return false;
        try {
            if (target != null && !target.manager.setPreferredMixerAttributes(
                    target.attrs, target.device, target.mixer)) return false;
        } catch (Throwable error) {
            PatchLog.w(TAG, "Could not apply USB mixer attributes", error);
            return false;
        }
        if (previous != null && (target == null || previous.deviceId != target.deviceId
                || !previous.attrs.equals(target.attrs))) {
            try {
                previous.manager.clearPreferredMixerAttributes(previous.attrs, previous.device);
            } catch (Throwable error) {
                PatchLog.w(TAG, "Could not clear USB mixer attributes", error);
            }
        }
        return true;
    }

    private static void loadPreferenceIfNeeded(Context ctx) {
        if (prefLoaded || ctx == null) return;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            exclusiveUsbEnabled = sp.getBoolean(KEY_USB_EXCLUSIVE, false);
        } catch (Throwable ignored) {
            exclusiveUsbEnabled = false;
        }
        prefLoaded = true;
    }

    static final class ActiveTrackSession {
        final int srcEncoding;
        final int dstEncoding;
        final boolean bitPerfect;
        final MixerProfile profile;
        volatile boolean routeEligible = true;
        final AudioQualityModels.ConvertedPcmBuffer conversion;

        private boolean loggedFirstWrite;

        ActiveTrackSession(
                int srcEncoding,
                int dstEncoding,
                int channelCount,
                boolean bitPerfect,
                MixerProfile profile) {
            this.srcEncoding = srcEncoding;
            this.dstEncoding = dstEncoding;
            this.bitPerfect = bitPerfect;
            this.profile = profile;
            boolean needsConversion = AudioQualityModels.normalizePcmEncoding(srcEncoding)
                    != AudioQualityModels.normalizePcmEncoding(dstEncoding);
            conversion = needsConversion ? new AudioQualityModels.ConvertedPcmBuffer(srcEncoding, dstEncoding, channelCount) : null;
        }

        boolean activeOn(int deviceId) {
            return routeEligible && profile.deviceId == deviceId;
        }

        boolean onRouteChanged(boolean usb, int deviceId) {
            if (!routeEligible || (usb && activeOn(deviceId))) return false;
            // AudioTrack keeps its original PCM container until the sink can flush safely.
            routeEligible = false;
            return true;
        }

        private void logFirstWrite(AudioTrack track, ByteBuffer src, int size, int converted, int written) {
            if (loggedFirstWrite) return;
            loggedFirstWrite = true;
            PatchLog.i(TAG, "First PCM write: track=@" + Integer.toHexString(System.identityHashCode(track))
                    + " bitPerfect=" + bitPerfect + " srcEnc=" + srcEncoding + " dstEnc=" + dstEncoding
                    + " needsConv=" + (conversion != null) + " trackEnc=" + track.getAudioFormat()
                    + " trackRate=" + track.getSampleRate() + " trackCh=" + track.getChannelCount()
                    + " srcOrder=" + src.order() + " srcDirect=" + src.isDirect()
                    + " inBytes=" + size + " convBytes=" + converted + " written=" + written);
        }

        int writeConverted(AudioTrack track, ByteBuffer src, int sizeBytes) {
            ByteBuffer output = conversion.prepare(src, sizeBytes);
            if (output == null) {
                logFirstWrite(track, src, sizeBytes, 0, 0);
                return 0;
            }
            int bytesToWrite = output.remaining();
            if (bytesToWrite == 0) {
                if (firstWriteError(track, LOGGED_EMPTY_CONVERSION)) {
                    PatchLog.e(TAG, "PCM conversion produced no bytes: srcEnc=" + srcEncoding + " dstEnc=" + dstEncoding);
                }
                logFirstWrite(track, src, sizeBytes, 0, AudioTrack.ERROR_INVALID_OPERATION);
                return AudioTrack.ERROR_INVALID_OPERATION;
            }
            int written = track.write(output, bytesToWrite, AudioTrack.WRITE_NON_BLOCKING);
            logFirstWrite(track, src, sizeBytes, bytesToWrite, written);
            return conversion.finishWrite(src, written);
        }
    }
}
