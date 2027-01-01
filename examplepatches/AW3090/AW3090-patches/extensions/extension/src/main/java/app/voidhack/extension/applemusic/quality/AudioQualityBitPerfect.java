package app.voidhack.extension.applemusic.quality;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioMixerAttributes;
import android.media.AudioTrack;
import android.os.Build;
import android.util.Log;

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

    // Last configured preferred mixer state for clean teardown on disable / unplug
    private static volatile AudioAttributes lastConfiguredAttrs;
    private static volatile AudioDeviceInfo lastConfiguredUsbDevice;

    private static final AtomicLong configGeneration = new AtomicLong();
    private static volatile MixerAttempt lastAttempt = MixerAttempt.NONE;

    static MixerAttempt getLastAttemptForDevice(int deviceId) {
        return lastAttempt.forConfiguration(deviceId, configGeneration.get());
    }

    static void onPlaybackConfigurationChanged() {
        configGeneration.incrementAndGet();
    }

    static long currentConfigGeneration() {
        return configGeneration.get();
    }

    static int getLastAttemptOutcomeForDevice(int deviceId) {
        return getLastAttemptForDevice(deviceId).outcome;
    }

    static int getLastAttemptSampleRateHz() {
        MixerAttempt attempt = lastAttempt;
        return attempt.forConfiguration(attempt.deviceId, configGeneration.get()).sampleRateHz;
    }

    static int getLastAttemptBitDepth() {
        MixerAttempt attempt = lastAttempt;
        return attempt.forConfiguration(attempt.deviceId, configGeneration.get()).bitDepth;
    }

    static AudioAttributes getLastConfiguredAudioAttributes() {
        return lastConfiguredAttrs;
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

    static synchronized void setExclusiveUsbEnabled(Context context, boolean enabled) {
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
            clearPreferredMixerSafely();
        }
        requestReconfigure();
    }

    public static void requestReconfigure() {
        RECONFIGURE_REQUESTED.set(true);
    }

    /**
     * Called on ExoPlayer's playback thread at the start of DefaultAudioSink.handleBuffer().
     */
    public static boolean consumeReconfigureRequest() {
        return RECONFIGURE_REQUESTED.compareAndSet(true, false);
    }

    static boolean isBitPerfectTrackActive(AudioTrack track) {
        ActiveTrackSession s = ACTIVE_SESSIONS.get(track);
        return s != null && s.bitPerfect;
    }

    static boolean isPreferredMixerTrackActive(AudioTrack track) {
        ActiveTrackSession s = ACTIVE_SESSIONS.get(track);
        return s != null && !s.bitPerfect;
    }

    static void onAudioTrackReleased(AudioTrack released) {
        if (released != null) {
            ACTIVE_SESSIONS.remove(released);
        }
    }

    static synchronized void onUsbDeviceRemoved(AudioDeviceInfo removed) {
        AudioDeviceInfo prev = lastConfiguredUsbDevice;
        if (removed == null || (prev != null && prev.getId() == removed.getId())
                || lastAttempt.deviceId == removed.getId()) {
            clearPreferredMixerSafely();
            requestReconfigure();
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
            int audioSessionId) {
        // The initialization hook reports this same sink format after the fallback track opens.
        long generation = AudioQualityMonitor.onSinkConfiguration(true, sampleRateHz, exoOutputEncoding, channelMask);
        int sourceBits = AudioQualityMonitor.getCurrentSourceBitDepth(exoOutputEncoding);
        String request = "rate=" + sampleRateHz + " mask=0x" + Integer.toHexString(channelMask)
                + " encoding=" + exoOutputEncoding + " bits=" + sourceBits;
        if (Build.VERSION.SDK_INT < 34) {
            Log.i(TAG, "Preferred mixer needs Android 14: " + request);
            return null;
        }
        Context ctx = appContext;
        if (ctx == null || !isExclusiveUsbEnabled(ctx) || UsbDirectAudioEngine.isEnabled(ctx)) {
            clearPreferredMixerSafely();
            String reason = ctx == null ? "Missing application context"
                    : (exclusiveUsbEnabled ? "USB Direct enabled" : "USB preferred mixer disabled");
            Log.i(TAG, reason + ": " + request);
            return null;
        }
        if (app.voidhack.extension.applemusic.effects.FxSettings.active()) {
            clearPreferredMixerSafely();
            Log.i(TAG, "Effects are on: " + request);
            return null;
        }
        if (audioAttributes == null || audioAttributes.getUsage() != AudioAttributes.USAGE_MEDIA) {
            Log.i(TAG, "Missing media audio attributes: " + request);
            return null;
        }
        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
        if (am == null) {
            clearPreferredMixerSafely();
            PatchLog.w(TAG, "AudioManager unavailable: " + request);
            return null;
        }
        AudioDeviceInfo usbDevice = findActiveUsbOutputDevice(am, audioAttributes);
        if (usbDevice == null) {
            clearPreferredMixerSafely();
            Log.i(TAG, "No routed USB output: " + request);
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

        AudioMixerAttributes matchedPlatformAttr;
        while (true) {
            attempt = new MixerAttempt(deviceId, generation, chosenOpt.bitPerfect, AudioQualityModels.USB_MIXER_ATTEMPT_NONE,
                    sampleRateHz, sourceBits);
            matchedPlatformAttr = findExactPlatformAttribute(rawSupported, chosenOpt);
            if (matchedPlatformAttr == null) {
                return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED,
                        "Selected profile absent from platform attributes: " + request, null);
            }
            if (lastConfiguredUsbDevice != null && (lastConfiguredUsbDevice.getId() != deviceId
                    || !audioAttributes.equals(lastConfiguredAttrs))) {
                clearPreferredMixerSafely();
            }
            Throwable failure = null;
            try {
                if (am.setPreferredMixerAttributes(audioAttributes, usbDevice, matchedPlatformAttr)) break;
            } catch (Throwable e) {
                failure = e;
            }
            PatchLog.w(TAG, "USB mixer profile rejected: " + matchedPlatformAttr, failure);
            chosenOpt = nextMixerAfterRejection(options, chosenOpt, sourceBits, exoOutputEncoding);
            if (chosenOpt == null) {
                return mixerFallback(attempt, AudioQualityModels.USB_MIXER_ATTEMPT_SETTER_REJECTED,
                        "setPreferredMixerAttributes failed: " + request, failure);
            }
        }

        request += " selected=" + matchedPlatformAttr;
        lastConfiguredAttrs = audioAttributes;
        lastConfiguredUsbDevice = usbDevice;

        AudioFormat targetFormat = matchedPlatformAttr.getFormat();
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
                    chosenOpt.bitPerfect
            );
            if (session.conversion != null) {
                CONVERTED_TRACK_ERRORS.put(track, 0);
            }
            ACTIVE_SESSIONS.put(track, session);
            lastAttempt = attempt.withOutcome(AudioQualityModels.USB_MIXER_ATTEMPT_ACTIVE);
            Log.i(TAG, "Opened USB " + (chosenOpt.bitPerfect ? "BIT-PERFECT" : "PREFERRED-MIXER")
                    + " AudioTrack: " + request);
            return track;
        } catch (Throwable t) {
            if (track != null) {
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
        clearPreferredMixerSafely();
        lastAttempt = attempt.withOutcome(outcome);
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

    private static AudioDeviceInfo findActiveUsbOutputDevice(AudioManager am, AudioAttributes attrs) {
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

    private static void clearPreferredMixerSafely() {
        lastAttempt = MixerAttempt.NONE;
        AudioAttributes attrs = lastConfiguredAttrs;
        AudioDeviceInfo dev = lastConfiguredUsbDevice;
        lastConfiguredAttrs = null;
        lastConfiguredUsbDevice = null;
        if (Build.VERSION.SDK_INT < 34 || attrs == null || dev == null || appContext == null) return;
        try {
            AudioManager am = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.clearPreferredMixerAttributes(attrs, dev);
            }
        } catch (Throwable ignored) {
        }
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

    private static final class ActiveTrackSession {
        final int srcEncoding;
        final int dstEncoding;
        final boolean bitPerfect;
        final AudioQualityModels.ConvertedPcmBuffer conversion;

        private boolean loggedFirstWrite;

        ActiveTrackSession(
                int srcEncoding,
                int dstEncoding,
                int channelCount,
                boolean bitPerfect) {
            this.srcEncoding = srcEncoding;
            this.dstEncoding = dstEncoding;
            this.bitPerfect = bitPerfect;
            boolean needsConversion = AudioQualityModels.normalizePcmEncoding(srcEncoding)
                    != AudioQualityModels.normalizePcmEncoding(dstEncoding);
            conversion = needsConversion ? new AudioQualityModels.ConvertedPcmBuffer(srcEncoding, dstEncoding, channelCount) : null;
        }

        private void logFirstWrite(AudioTrack track, ByteBuffer src, int size, int converted, int written) {
            if (loggedFirstWrite) return;
            loggedFirstWrite = true;
            Log.i(TAG, "First PCM write: track=@" + Integer.toHexString(System.identityHashCode(track))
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
