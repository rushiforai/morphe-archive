package app.voidhack.extension.applemusic.quality;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothCodecConfig;
import android.bluetooth.BluetoothCodecStatus;
import android.bluetooth.BluetoothCodecType;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioMixerAttributes;
import android.media.AudioProfile;
import android.media.AudioRouting;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Observes live Apple Music playback state (ExoMediaPlayer, SVAudioRendererV2,
 * DefaultAudioSink, AudioTrack), real-time Android hardware routing
 * (AudioManager, AudioDeviceInfo, AudioMixerAttributes), and Bluetooth A2DP
 * codec configuration broadcasts (when BLUETOOTH_CONNECT is granted).
 */
public final class AudioQualityMonitor {
    static final String PERM_BLUETOOTH_CONNECT = "android.permission.BLUETOOTH_CONNECT";
    private static final String ACTION_A2DP_CODEC_CONFIG_CHANGED =
            "android.bluetooth.a2dp.profile.action.CODEC_CONFIG_CHANGED";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AudioAttributes MUSIC_ATTRIBUTES = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build();

    private static final CopyOnWriteArraySet<Runnable> LIVE_LISTENERS = new CopyOnWriteArraySet<>();
    private static final AtomicBoolean NOTIFY_PENDING = new AtomicBoolean(false);
    private static final Runnable DISPATCH_LISTENERS = () -> {
        NOTIFY_PENDING.set(false);
        for (Runnable r : LIVE_LISTENERS) {
            try {
                r.run();
            } catch (Throwable ignored) {
            }
        }
    };

    // Cached Bluetooth A2DP codec configs received from ACTION_CODEC_CONFIG_CHANGED (keyed by address & name/alias)
    private static final ConcurrentHashMap<String, BluetoothCodecProbe> BT_CODEC_BY_KEY =
            new ConcurrentHashMap<>();
    private static volatile BluetoothCodecProbe lastActiveBtCodec = BluetoothCodecProbe.EMPTY;
    private static volatile String lastActiveBtKey = "";
    private static volatile boolean btReceiverRegistered = false;
    private static volatile Boolean btPermissionDeclaredCache = null;

    private static volatile Context appContext;
    private static final LiveTelemetryState TELEMETRY = new LiveTelemetryState();
    private static volatile WeakReference<AudioTrack> activeTrackRef = new WeakReference<>(null);

    // Cached once-only reflection handles for optional Vocal Separation extension (SingPlayback)
    private static volatile boolean singProbeResolved;
    private static Method singIsReadyMethod;
    private static Method singStreamSupportedMethod;
    private static Method singMixMethod;

    // Playback filtering needs route changes even when the quality sheet is closed.
    private static final Runnable REFRESH_ROUTE = PlaybackQualitySwitch::onOutputRouteChanged;
    private static final AtomicReference<OutputRate> OUTPUT_RATE = new AtomicReference<>();
    private static final CrossFadeRouteCache CROSSFADE_ROUTE = new CrossFadeRouteCache();
    private static volatile boolean globalDeviceCallbackRegistered = false;
    private static AudioManager subscribedAudioManager;
    private static AudioDeviceCallback activeDeviceCallback;
    private static WeakReference<AudioTrack> subscribedTrackRef = new WeakReference<>(null);
    private static AudioRouting.OnRoutingChangedListener activeRoutingListener;

    private AudioQualityMonitor() {}

    static final class ExoFormatEntry {
        final int variant;
        final int bitDepth;
        final int sampleRate;
        final int channelCount;
        final int bitrateBps;
        final String codec;
        final WeakReference<Object> format;

        ExoFormatEntry(int variant, int bitDepth, int sampleRate, int channelCount, int bitrateBps, String codec,
                Object format) {
            this.variant = variant;
            this.bitDepth = bitDepth;
            this.sampleRate = sampleRate;
            this.channelCount = channelCount;
            this.bitrateBps = bitrateBps;
            this.codec = codec != null ? codec : "";
            this.format = new WeakReference<>(format);
        }
    }

    static final class SinkTelemetry {
        int decoderBitDepth = -1;
        int decoderSampleRate = -1;
        int decoderChannelCount = -1;
        Object decoderFormat;
        String decoderMimeType = "";
        String decoderCodec = "";
        boolean decoderSoundCheckEnabled = false;

        int pendingInputEncoding = 0;
        int pendingInputChannelCount = 0;
        int pendingInputSampleRate = 0;

        int activeInputEncoding = 0;
        int activeInputChannelCount = 0;
        int activeInputSampleRate = 0;

        boolean trackConfigValid = false;
        boolean trackIsInputPcm = true;
        int trackConfigInputSampleRate = 0;
        int trackConfigOutputSampleRate = 0;
        int trackConfigOutputEncoding = 0;
        int trackConfigOutputChannelConfig = 0;
    }

    /**
     * Pure-Java per-queue and per-sink telemetry state so overlapping renderers, gapless
     * replaceStream() prefetches, and out-of-order AudioTrack releases never corrupt the
     * active track's source or bit-perfect pipeline snapshot.
     */
    static final class LiveTelemetryState {
        private static final int MAX_CACHED_QUEUES = 24;
        private final Map<Long, ExoFormatEntry> exoByQueueId = new LinkedHashMap<Long, ExoFormatEntry>(32, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, ExoFormatEntry> eldest) {
                return size() > MAX_CACHED_QUEUES;
            }
        };
        private final Map<Object, SinkTelemetry> sinks = new WeakHashMap<>();
        private final SinkTelemetry globalSink = new SinkTelemetry();

        private long currentQueueId = -1L;
        private int currentAudioTraits = 0;
        private ExoFormatEntry fallbackExo;
        private WeakReference<Object> activeTrackSinkRef = new WeakReference<>(null);
        private WeakReference<Object> activeTrackTokenRef = new WeakReference<>(null);
        private WeakReference<Object> latestConfiguredSinkRef = new WeakReference<>(null);

        private SinkTelemetry sinkFor(Object sink) {
            return sink == null ? globalSink : sinks.computeIfAbsent(sink, unused -> new SinkTelemetry());
        }

        synchronized boolean onCurrentQueueItemChanged(long queueId, int audioTraits) {
            boolean changed = this.currentQueueId != queueId || this.currentAudioTraits != audioTraits;
            if (currentQueueId != queueId) fallbackExo = null;
            this.currentQueueId = queueId;
            this.currentAudioTraits = audioTraits;
            return changed;
        }

        synchronized boolean onExoFormatChanged(
                long periodQueueId,
                int trackVariant,
                int bitDepth,
                int sampleRate,
                int channelCount,
                int bitrateBps,
                String mimeType,
                String codecs,
                Object format) {
            // An unresolved prebuffer must never be attributed to the currently playing queue.
            if (periodQueueId <= 0L && (currentQueueId > 0L || fallbackExo != null)) return false;
            String codec = (mimeType != null && !mimeType.isEmpty()) ? mimeType : (codecs != null ? codecs : "");
            ExoFormatEntry entry = new ExoFormatEntry(
                    trackVariant, bitDepth, sampleRate, channelCount, bitrateBps, codec, format);
            if (periodQueueId > 0L) {
                exoByQueueId.put(periodQueueId, entry);
                if (currentQueueId <= 0L) {
                    fallbackExo = entry;
                }
            } else {
                fallbackExo = entry;
            }
            return currentQueueId <= 0L || periodQueueId == currentQueueId;
        }

        synchronized boolean onDecoderConfigured(
                Object sink,
                int bitsPerChannel,
                int sampleRate,
                int channelCount,
                Object format,
                String mimeType,
                String codec,
                boolean soundCheckEnabled) {
            SinkTelemetry s = sinkFor(sink);
            s.decoderBitDepth = bitsPerChannel;
            s.decoderSampleRate = sampleRate;
            s.decoderChannelCount = channelCount;
            s.decoderFormat = format;
            s.decoderMimeType = mimeType != null ? mimeType : "";
            s.decoderCodec = codec != null ? codec : "";
            s.decoderSoundCheckEnabled = soundCheckEnabled;
            Object activeSink = activeTrackSinkRef.get();
            boolean anotherTrackLive = activeTrackTokenRef.get() != null && activeSink != null && activeSink != sink;
            if (!anotherTrackLive && sink != null) {
                latestConfiguredSinkRef = new WeakReference<>(sink);
            }
            return !anotherTrackLive;
        }

        synchronized boolean onSinkConfigureInput(
                Object sink, int inputEncoding, int inputChannelCount, int inputSampleRate) {
            SinkTelemetry s = sinkFor(sink);
            boolean inputChanged = s.pendingInputEncoding != inputEncoding
                    || s.pendingInputChannelCount != inputChannelCount
                    || s.pendingInputSampleRate != inputSampleRate;
            s.pendingInputEncoding = inputEncoding;
            s.pendingInputChannelCount = inputChannelCount;
            s.pendingInputSampleRate = inputSampleRate;
            Object activeSink = activeTrackSinkRef.get();
            boolean anotherTrackLive = activeTrackTokenRef.get() != null && activeSink != null && activeSink != sink;
            if (!s.trackConfigValid) {
                s.activeInputEncoding = inputEncoding;
                s.activeInputChannelCount = inputChannelCount;
                s.activeInputSampleRate = inputSampleRate;
                if (!anotherTrackLive && sink != null) {
                    latestConfiguredSinkRef = new WeakReference<>(sink);
                }
                return !anotherTrackLive && inputChanged;
            }
            return false;
        }

        synchronized void onAudioTrackInitialized(
                Object sink,
                Object audioTrackToken,
                boolean isInputPcm,
                int configInputSampleRate,
                int configOutputSampleRate,
                int configOutputEncoding,
                int configOutputChannelConfig) {
            SinkTelemetry s = sinkFor(sink);
            s.activeInputEncoding = s.pendingInputEncoding;
            s.activeInputChannelCount = s.pendingInputChannelCount;
            s.activeInputSampleRate = s.pendingInputSampleRate;
            s.trackIsInputPcm = isInputPcm;
            s.trackConfigOutputSampleRate = configOutputSampleRate;
            s.trackConfigOutputEncoding = configOutputEncoding;
            s.trackConfigOutputChannelConfig = configOutputChannelConfig;
            s.trackConfigValid = true;
            s.trackConfigInputSampleRate = configInputSampleRate;
            if (configInputSampleRate > 0 && s.activeInputSampleRate <= 0) {
                s.activeInputSampleRate = configInputSampleRate;
            }
            activeTrackSinkRef = new WeakReference<>(sink);
            activeTrackTokenRef = new WeakReference<>(audioTrackToken);
            if (sink != null) {
                latestConfiguredSinkRef = new WeakReference<>(sink);
            }
        }

        synchronized boolean onAudioTrackReleased(Object sink, Object releasedTrackToken) {
            if (releasedTrackToken == null) return false;
            Object currentTrack = activeTrackTokenRef.get();
            boolean currentReleased = currentTrack != null && currentTrack == releasedTrackToken;
            Object currentSink = activeTrackSinkRef.get();
            if (sink != null && currentSink != sink) {
                SinkTelemetry existing = sinks.get(sink);
                if (existing != null) clearSinkTrackConfig(existing);
            }
            if (currentReleased) {
                SinkTelemetry current = sinks.get(currentSink);
                if (current != null) clearSinkTrackConfig(current);
                clearSinkTrackConfig(globalSink);
                activeTrackTokenRef = new WeakReference<>(null);
                activeTrackSinkRef = new WeakReference<>(null);
                return true;
            }
            return false;
        }

        synchronized boolean onSinkReset(Object sink) {
            if (sink == null) return false;
            sinks.remove(sink);
            if (latestConfiguredSinkRef.get() == sink) latestConfiguredSinkRef.clear();
            boolean wasActiveSink = activeTrackSinkRef.get() == sink;
            if (wasActiveSink) {
                activeTrackTokenRef = new WeakReference<>(null);
                activeTrackSinkRef = new WeakReference<>(null);
            }
            return wasActiveSink;
        }

        private static void clearSinkTrackConfig(SinkTelemetry s) {
            s.trackConfigValid = false;
            s.trackIsInputPcm = true;
            s.trackConfigInputSampleRate = 0;
            s.trackConfigOutputSampleRate = 0;
            s.trackConfigOutputEncoding = 0;
            s.trackConfigOutputChannelConfig = 0;
        }

        synchronized int resolveSourceBitDepth(Object targetSink, int fallbackExoEncoding) {
            SinkTelemetry s = targetSink != null ? sinkFor(targetSink) : resolveActiveSinkLocked(null);
            int enc = s.pendingInputEncoding != 0 ? s.pendingInputEncoding : s.activeInputEncoding;
            int fromSink = AudioQualityModels.bitDepthFromEncoding(enc);
            if (fromSink > 0 && enc != AudioQualityModels.ENCODING_PCM_FLOAT) return fromSink;
            if (s.decoderBitDepth > 0) return s.decoderBitDepth;
            if (fromSink > 0) return fromSink;
            int fromFallback = AudioQualityModels.bitDepthFromEncoding(fallbackExoEncoding);
            return fromFallback > 0 ? fromFallback : 24;
        }

        synchronized SinkTelemetry copyActiveSinkSnapshot(Object usbDirectActiveSink) {
            SinkTelemetry active = resolveActiveSinkLocked(usbDirectActiveSink);
            SinkTelemetry copy = new SinkTelemetry();
            copy.decoderBitDepth = active.decoderBitDepth;
            copy.decoderSampleRate = active.decoderSampleRate;
            copy.decoderChannelCount = active.decoderChannelCount;
            copy.decoderMimeType = active.decoderMimeType;
            copy.decoderCodec = active.decoderCodec;
            copy.decoderSoundCheckEnabled = active.decoderSoundCheckEnabled;
            copy.pendingInputEncoding = active.pendingInputEncoding;
            copy.pendingInputChannelCount = active.pendingInputChannelCount;
            copy.pendingInputSampleRate = active.pendingInputSampleRate;
            copy.activeInputEncoding = active.activeInputEncoding != 0
                    ? active.activeInputEncoding : active.pendingInputEncoding;
            copy.activeInputChannelCount = active.activeInputChannelCount > 0
                    ? active.activeInputChannelCount : active.pendingInputChannelCount;
            copy.activeInputSampleRate = active.activeInputSampleRate > 0
                    ? active.activeInputSampleRate : active.pendingInputSampleRate;
            copy.trackConfigValid = active.trackConfigValid && usbDirectActiveSink == null;
            copy.trackIsInputPcm = copy.trackConfigValid ? active.trackIsInputPcm : true;
            copy.trackConfigInputSampleRate = copy.trackConfigValid ? active.trackConfigInputSampleRate : 0;
            copy.trackConfigOutputSampleRate = copy.trackConfigValid ? active.trackConfigOutputSampleRate : 0;
            copy.trackConfigOutputEncoding = copy.trackConfigValid ? active.trackConfigOutputEncoding : 0;
            copy.trackConfigOutputChannelConfig = copy.trackConfigValid ? active.trackConfigOutputChannelConfig : 0;
            return copy;
        }

        synchronized AudioQualityModels.SourceInput resolveSourceInput(
                int uiVariant,
                int uiBitDepth,
                int uiSampleRate,
                String uiCodec,
                int uiCapabilities,
                PlaybackBadge liveBadge,
                Object usbDirectActiveSink,
                String trackTitle,
                String trackSubtitle) {
            ExoFormatEntry exo = activeExoLocked();
            SinkTelemetry s = resolveActiveSinkLocked(usbDirectActiveSink);
            // Both callbacks receive the renderer's Format instance. Identity also separates
            // successive quality choices for a single queue item, regardless of callback order.
            Object format = exo == null ? null : exo.format.get();
            if (format != null && s.decoderFormat != format) {
                for (SinkTelemetry candidate : sinks.values()) {
                    if (candidate.decoderFormat == format) {
                        s = candidate;
                        break;
                    }
                }
            }
            boolean sameFormat = format != null && s.decoderFormat == format;
            if (liveBadge != null && ((currentQueueId > 0L && liveBadge.queueId != currentQueueId)
                    || (exo != null && !liveBadge.compatibleWith(exo.variant, exo.codec)))) {
                liveBadge = null;
            }

            int variant = uiVariant;
            if (variant < 0 && liveBadge != null && liveBadge.variant >= 0) {
                variant = liveBadge.variant;
            }
            if (variant < 0 && exo != null && exo.variant >= 0) {
                variant = exo.variant;
            }

            boolean matchesExo = exo != null && (variant < 0 || exo.variant == variant
                    || (isLosslessVariant(variant) && isLosslessVariant(exo.variant)));

            String srcCodec = nonEmpty(uiCodec);
            if (srcCodec.isEmpty() && liveBadge != null) srcCodec = nonEmpty(liveBadge.codec);
            if (srcCodec.isEmpty() && matchesExo) srcCodec = nonEmpty(exo.codec);
            if (srcCodec.isEmpty() && sameFormat) srcCodec = nonEmpty(s.decoderMimeType);
            if (srcCodec.isEmpty() && sameFormat) srcCodec = nonEmpty(s.decoderCodec);

            String normCodec = AudioQualityModels.normalizeCodecLabel(srcCodec);
            String normDecoder = AudioQualityModels.normalizeCodecLabel(
                    !s.decoderMimeType.isEmpty() ? s.decoderMimeType : s.decoderCodec);
            if (sameFormat && uiVariant < 0 && liveBadge == null && "ALAC".equals(normDecoder)
                    && !isLosslessVariant(variant)
                    && ("AAC".equals(normCodec) || normCodec.isEmpty())) {
                srcCodec = !s.decoderMimeType.isEmpty() ? s.decoderMimeType : s.decoderCodec;
                normCodec = "ALAC";
                variant = s.decoderSampleRate > 48000
                        ? AudioQualityModels.VARIANT_HI_RES_LOSSLESS
                        : AudioQualityModels.VARIANT_LOSSLESS;
            }
            boolean decoderMatches = sameFormat && !normDecoder.isEmpty()
                    && (normCodec.isEmpty() || normDecoder.equals(normCodec));

            int srcSampleRate = uiSampleRate;
            if (srcSampleRate <= 0 && liveBadge != null && liveBadge.rate > 0) {
                srcSampleRate = liveBadge.rate;
            }
            if (srcSampleRate <= 0 && matchesExo && exo.sampleRate > 0) {
                srcSampleRate = exo.sampleRate;
            }
            if (srcSampleRate <= 0 && decoderMatches && s.decoderSampleRate > 0) {
                srcSampleRate = s.decoderSampleRate;
            }

            boolean isAlac = isLosslessVariant(variant) || "ALAC".equals(normCodec);
            if (isAlac && srcSampleRate > 48000 && variant == AudioQualityModels.VARIANT_LOSSLESS) {
                // HLS ALAC Format often omits sampleRate (-1), causing getTrackVariant() to report LOSSLESS (2).
                variant = AudioQualityModels.VARIANT_HI_RES_LOSSLESS;
            } else if (isAlac && variant < 0 && srcSampleRate > 0) {
                variant = srcSampleRate > 48000
                        ? AudioQualityModels.VARIANT_HI_RES_LOSSLESS
                        : AudioQualityModels.VARIANT_LOSSLESS;
            }

            int srcBitDepth = isAlac ? uiBitDepth : -1;
            if (srcBitDepth <= 0 && isAlac && liveBadge != null && liveBadge.depth > 0) {
                srcBitDepth = liveBadge.depth;
            }
            if (srcBitDepth <= 0 && isAlac && matchesExo && exo.bitDepth > 0) {
                srcBitDepth = exo.bitDepth;
            }
            if (srcBitDepth <= 0 && isAlac && decoderMatches && s.decoderBitDepth > 0) {
                srcBitDepth = s.decoderBitDepth;
            }

            int srcChannels = -1;
            if (matchesExo && exo.channelCount > 0) srcChannels = exo.channelCount;
            else if (decoderMatches && s.decoderChannelCount > 0) srcChannels = s.decoderChannelCount;

            int srcBitrate = (matchesExo && exo.bitrateBps > 0) ? exo.bitrateBps : -1;
            int caps = uiCapabilities != 0 ? uiCapabilities : currentAudioTraits;

            return new AudioQualityModels.SourceInput(
                    variant,
                    srcBitDepth,
                    srcSampleRate,
                    srcChannels,
                    srcBitrate,
                    srcCodec,
                    caps,
                    trackTitle,
                    trackSubtitle
            );
        }

        private ExoFormatEntry activeExoLocked() {
            if (currentQueueId > 0L) {
                return exoByQueueId.get(currentQueueId);
            }
            return fallbackExo;
        }

        private SinkTelemetry resolveActiveSinkLocked(Object usbDirectActiveSink) {
            if (usbDirectActiveSink != null) {
                SinkTelemetry direct = sinks.get(usbDirectActiveSink);
                if (direct != null) return direct;
            }
            if (activeTrackTokenRef.get() != null) {
                Object trackSink = activeTrackSinkRef.get();
                if (trackSink != null) {
                    SinkTelemetry active = sinks.get(trackSink);
                    if (active != null) return active;
                }
            }
            Object latest = latestConfiguredSinkRef.get();
            if (latest != null) {
                SinkTelemetry recent = sinks.get(latest);
                if (recent != null) return recent;
            }
            return globalSink;
        }

        private static boolean isLosslessVariant(int variant) {
            return variant == AudioQualityModels.VARIANT_LOSSLESS
                    || variant == AudioQualityModels.VARIANT_HI_RES_LOSSLESS;
        }

        private static String nonEmpty(String value) {
            return value != null && !value.isEmpty() ? value : "";
        }
    }

    // =========================================================================
    // Bytecode Hook Entry Points (called directly from patched Apple Music)
    // =========================================================================

    public static void initialize(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app;
        LastPlaybackQuality.initialize(app);
        try {
            if (AudioQualityFeatures.usbDacOutput()) {
                AudioQualityBitPerfect.initialize(app);
                UsbDirectAudioEngine.initialize(app);
                ensureGlobalUsbDeviceObserverRegistered(app);
            }
            ensureBluetoothCodecReceiverRegistered(app);
        } catch (Throwable ignored) {
        }
    }

    static void notifyUsbDirectStateChanged() {
        outputRouteChanged();
        notifyListeners();
    }

    static void onBitPerfectStateChanged(boolean routeAffected) {
        if (routeAffected) {
            outputRouteChanged();
        } else {
            invalidateCrossFadeRoute();
        }
        notifyListeners();
    }

    static void onCurrentQueueItemChanged(long queueId, int audioTraits) {
        if (TELEMETRY.onCurrentQueueItemChanged(queueId, audioTraits)) {
            notifyListeners();
        }
    }

    static void onLiveBadgeUpdated() {
        notifyListeners();
    }

    /**
     * Fast, allocation-free check called on ExoPlayer's playback thread (PlayerAudioFadeControl)
     * to suppress dual-renderer crossfade ONLY while USB Direct or Android 14+ USB Bit-Perfect
     * is actively engaged for USB DAC output.
     */
    public static boolean shouldSuppressCrossFade() {
        if (!AudioQualityFeatures.usbDacOutput()) return false;
        boolean directEnabled = UsbDirectAudioEngine.isSettingEnabledFast();
        boolean exclusiveEnabled = Build.VERSION.SDK_INT >= 34 && AudioQualityBitPerfect.isSettingEnabledFast();
        if (!directEnabled && !exclusiveEnabled) return false;
        CrossFadeRouteState route = probeCrossFadeRouteCached(directEnabled, exclusiveEnabled);
        return UsbDirectLifecyclePolicy.shouldSuppressCrossFade(
                true,
                route.castActive,
                directEnabled,
                UsbDirectNative.isAvailable(),
                UsbDirectAudioEngine.isStreamOrClaimActiveFast(),
                false,
                route.usbDirectReady,
                route.usbDirectReady,
                false,
                Build.VERSION.SDK_INT,
                exclusiveEnabled,
                AudioQualityBitPerfect.hasActiveSessionFast(),
                route.routedToUsb,
                route.usbHalSupportsMixer
        );
    }

    public static void onExoFormatChanged(
            long periodQueueId,
            int trackVariant,
            int bitDepth,
            int sampleRate,
            int channelCount,
            int bitrateBps,
            String mimeType,
            String codecs,
            Object format) {
        if (TELEMETRY.onExoFormatChanged(
                periodQueueId, trackVariant, bitDepth, sampleRate, channelCount, bitrateBps, mimeType, codecs, format)) {
            notifyListeners();
        }
    }

    public static void onDecoderConfigured(
            Object sink,
            int bitsPerChannel,
            int sampleRate,
            int channelCount,
            Object format,
            String mimeType,
            String codec,
            boolean soundCheckEnabled) {
        if (TELEMETRY.onDecoderConfigured(
                sink, bitsPerChannel, sampleRate, channelCount, format, mimeType, codec, soundCheckEnabled)) {
            notifyListeners();
        }
    }

    public static synchronized void onSinkConfigureInput(
            Object sink, int inputEncoding, int inputChannelCount, int inputSampleRate) {
        boolean bump = TELEMETRY.onSinkConfigureInput(sink, inputEncoding, inputChannelCount, inputSampleRate);
        if (bump && AudioQualityFeatures.usbDacOutput()) {
            AudioQualityBitPerfect.onPlaybackConfigurationChanged();
        }
    }

    public static synchronized void onAudioTrackInitialized(
            Object sink,
            AudioTrack audioTrack,
            boolean isInputPcm,
            int configInputSampleRate,
            int configOutputSampleRate,
            int configOutputEncoding,
            int configOutputChannelConfig) {
        TELEMETRY.onAudioTrackInitialized(
                sink, audioTrack, isInputPcm, configInputSampleRate,
                configOutputSampleRate, configOutputEncoding, configOutputChannelConfig);
        activeTrackRef = new WeakReference<>(audioTrack);
        outputRouteChanged();
        rebindTrackRoutingListener(audioTrack);
        notifyListeners();
    }

    public static synchronized void onAudioTrackReleased(Object sink, AudioTrack released) {
        if (released == null) return;
        boolean currentReleased = TELEMETRY.onAudioTrackReleased(sink, released);
        if (AudioQualityFeatures.usbDacOutput()) {
            AudioQualityBitPerfect.onAudioTrackReleased(released);
            if (currentReleased) AudioQualityBitPerfect.onPlaybackConfigurationChanged();
        }
        if (currentReleased) {
            activeTrackRef = new WeakReference<>(null);
            invalidateOutputRate();
            invalidateCrossFadeRoute();
            rebindTrackRoutingListener(null);
            notifyListeners();
        }
    }

    public static synchronized void onSinkReset(Object sink) {
        if (TELEMETRY.onSinkReset(sink)) {
            // reset() runs before flush(), so the ensuing release no longer owns the active track.
            if (AudioQualityFeatures.usbDacOutput()) AudioQualityBitPerfect.onPlaybackConfigurationChanged();
            activeTrackRef = new WeakReference<>(null);
            invalidateOutputRate();
            invalidateCrossFadeRoute();
            rebindTrackRoutingListener(null);
            notifyListeners();
        }
    }

    public static int getSourceBitDepth(Object sink, int fallbackExoEncoding) {
        return TELEMETRY.resolveSourceBitDepth(sink, fallbackExoEncoding);
    }

    // =========================================================================
    // Global USB Hot-Plug Observer & Bluetooth Codec Broadcast Observer
    // =========================================================================

    private static synchronized void ensureGlobalUsbDeviceObserverRegistered(Context appContext) {
        if (globalDeviceCallbackRegistered || appContext == null) return;
        try {
            AudioManager am = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            am.registerAudioDeviceCallback(new AudioDeviceCallback() {
                @Override
                public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                    outputRouteChanged();
                    if (addedDevices != null) {
                        for (AudioDeviceInfo dev : addedDevices) {
                            if (dev != null && dev.isSink() && AudioQualityModels.isUsbDeviceType(dev.getType())) {
                                AudioQualityBitPerfect.onUsbDeviceAdded(dev);
                            }
                        }
                    }
                    notifyListeners();
                }

                @Override
                public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
                    outputRouteChanged();
                    if (removedDevices != null) {
                        for (AudioDeviceInfo dev : removedDevices) {
                            if (dev != null && dev.isSink() && AudioQualityModels.isUsbDeviceType(dev.getType())) {
                                AudioQualityBitPerfect.onUsbDeviceRemoved(dev);
                                UsbDirectAudioEngine.onAudioDevicesRemoved();
                            }
                        }
                    }
                    notifyListeners();
                }
            }, MAIN);
            globalDeviceCallbackRegistered = true;
        } catch (Throwable ignored) {
        }
    }

    static boolean hasBluetoothConnectPermission(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < 31) return true;
        try {
            return context.checkSelfPermission(PERM_BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean canRequestBluetoothCodecPermission(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 33) return false;
        if (hasBluetoothConnectPermission(context)) return false;
        return isBluetoothConnectDeclared(context);
    }

    private static boolean isBluetoothConnectDeclared(Context context) {
        Boolean cached = btPermissionDeclaredCache;
        if (cached != null) return cached;
        try {
            PackageInfo pi = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), PackageManager.GET_PERMISSIONS);
            if (pi != null && pi.requestedPermissions != null) {
                for (String p : pi.requestedPermissions) {
                    if (PERM_BLUETOOTH_CONNECT.equals(p)) {
                        btPermissionDeclaredCache = true;
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        btPermissionDeclaredCache = false;
        return false;
    }

    static synchronized void ensureBluetoothCodecReceiverRegistered(Context context) {
        if (btReceiverRegistered || context == null || Build.VERSION.SDK_INT < 33) return;
        if (!hasBluetoothConnectPermission(context)) return;

        Context app = context.getApplicationContext();
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(ACTION_A2DP_CODEC_CONFIG_CHANGED);
            filter.addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    handleBluetoothBroadcast(intent);
                }
            };
            app.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            btReceiverRegistered = true;
        } catch (Throwable ignored) {
        }
    }

    private static void handleBluetoothBroadcast(Intent intent) {
        if (intent == null || Build.VERSION.SDK_INT < 33) return;
        String action = intent.getAction();
        try {
            if (ACTION_A2DP_CODEC_CONFIG_CHANGED.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(
                        BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
                BluetoothCodecStatus status = intent.getParcelableExtra(
                        BluetoothCodecStatus.EXTRA_CODEC_STATUS, BluetoothCodecStatus.class);
                if (status == null) return;
                BluetoothCodecConfig config = status.getCodecConfig();
                if (config == null) return;

                String extendedName = "";
                if (Build.VERSION.SDK_INT >= 35) {
                    try {
                        BluetoothCodecType ext = config.getExtendedCodecType();
                        if (ext != null && ext.getCodecName() != null) {
                            extendedName = ext.getCodecName();
                        }
                    } catch (Throwable ignored) {
                    }
                }
                String baseName = AudioQualityModels.resolveBluetoothCodecName(
                        config.getCodecType(), extendedName, config.toString());
                int sampleRateHz = AudioQualityModels.decodeBluetoothSampleRateHz(config.getSampleRate());
                int bitsPerSample = AudioQualityModels.decodeBluetoothBitsPerSample(config.getBitsPerSample());
                String displayCodec = AudioQualityModels.formatBluetoothCodecLabel(
                        baseName, sampleRateHz, config.getCodecSpecific1());

                if (displayCodec.isEmpty() && sampleRateHz <= 0 && bitsPerSample <= 0) {
                    return;
                }

                BluetoothCodecProbe probe = new BluetoothCodecProbe(displayCodec, bitsPerSample, sampleRateHz);
                String primaryKey = "";
                for (String key : extractDeviceKeys(device)) {
                    BT_CODEC_BY_KEY.put(key, probe);
                    if (primaryKey.isEmpty()) primaryKey = key;
                }
                lastActiveBtKey = primaryKey;
                lastActiveBtCodec = probe;
                outputRouteChanged();
                notifyListeners();
            } else if (BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED.equals(action)) {
                int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1);
                if (state == BluetoothProfile.STATE_DISCONNECTED) {
                    BluetoothDevice device = intent.getParcelableExtra(
                            BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
                    List<String> keys = extractDeviceKeys(device);
                    if (!keys.isEmpty()) {
                        for (String key : keys) {
                            BT_CODEC_BY_KEY.remove(key);
                            if (key.equals(lastActiveBtKey)) {
                                lastActiveBtKey = "";
                                lastActiveBtCodec = BluetoothCodecProbe.EMPTY;
                            }
                        }
                    } else {
                        lastActiveBtKey = "";
                        lastActiveBtCodec = BluetoothCodecProbe.EMPTY;
                    }
                    outputRouteChanged();
                    notifyListeners();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<String> extractDeviceKeys(BluetoothDevice device) {
        List<String> keys = new ArrayList<>(3);
        if (device == null) return keys;
        try {
            String addr = device.getAddress();
            if (addr != null && !addr.trim().isEmpty()) {
                keys.add("addr:" + addr.trim().toUpperCase(Locale.ROOT));
            }
        } catch (Throwable ignored) {
        }
        try {
            String alias = device.getAlias();
            if (alias != null && !alias.trim().isEmpty()) {
                keys.add("name:" + alias.trim().toLowerCase(Locale.ROOT));
            }
        } catch (Throwable ignored) {
        }
        try {
            String name = device.getName();
            if (name != null && !name.trim().isEmpty()) {
                String k = "name:" + name.trim().toLowerCase(Locale.ROOT);
                if (!keys.contains(k)) keys.add(k);
            }
        } catch (Throwable ignored) {
        }
        return keys;
    }

    // =========================================================================
    // Hardware subscriptions shared by the sheet and optional playback filter
    // =========================================================================

    static synchronized void setOutputRateMonitoring(Context app, boolean enabled) {
        if ((OUTPUT_RATE.get() != null) == enabled) return;
        OUTPUT_RATE.set(enabled ? new OutputRate(-1, -1, 0) : null);
        if (!LIVE_LISTENERS.isEmpty()) return;
        if (enabled) startHardwareSubscriptions(app);
        else stopHardwareSubscriptions();
    }

    static synchronized void addLiveListener(Context context, Runnable listener) {
        if (listener == null) return;
        boolean wasEmpty = LIVE_LISTENERS.isEmpty();
        LIVE_LISTENERS.add(listener);
        if (wasEmpty && OUTPUT_RATE.get() == null && context != null) {
            startHardwareSubscriptions(context.getApplicationContext());
        }
    }

    static synchronized void removeLiveListener(Runnable listener) {
        if (listener == null) return;
        LIVE_LISTENERS.remove(listener);
        if (LIVE_LISTENERS.isEmpty() && OUTPUT_RATE.get() == null) {
            stopHardwareSubscriptions();
        }
    }

    private static void startHardwareSubscriptions(Context appContext) {
        if (AudioQualityFeatures.usbDacOutput()) {
            AudioQualityBitPerfect.initialize(appContext);
            UsbDirectAudioEngine.initialize(appContext);
            ensureGlobalUsbDeviceObserverRegistered(appContext);
        }
        ensureBluetoothCodecReceiverRegistered(appContext);
        try {
            AudioManager am = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && !globalDeviceCallbackRegistered) {
                activeDeviceCallback = new AudioDeviceCallback() {
                    @Override
                    public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                        outputRouteChanged();
                        notifyListeners();
                    }

                    @Override
                    public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
                        outputRouteChanged();
                        notifyListeners();
                    }
                };
                subscribedAudioManager = am;
                am.registerAudioDeviceCallback(activeDeviceCallback, MAIN);
            }
        } catch (Throwable ignored) {
        }
        rebindTrackRoutingListener(activeTrackRef.get());
    }

    private static synchronized void rebindTrackRoutingListener(AudioTrack track) {
        if (LIVE_LISTENERS.isEmpty() && OUTPUT_RATE.get() == null && !AudioQualityFeatures.usbDacOutput()) return;
        try {
            AudioTrack prev = subscribedTrackRef.get();
            if (prev != null && activeRoutingListener != null) {
                try {
                    prev.removeOnRoutingChangedListener(activeRoutingListener);
                } catch (Throwable ignored) {
                }
            }
            subscribedTrackRef = new WeakReference<>(null);
            activeRoutingListener = null;
            if (track != null && isTrackAlive(track)) {
                AudioRouting.OnRoutingChangedListener l = routing -> {
                    outputRouteChanged();
                    if (AudioQualityFeatures.usbDacOutput()) {
                        AudioDeviceInfo routed = null;
                        try {
                            routed = routing != null ? routing.getRoutedDevice() : track.getRoutedDevice();
                        } catch (Throwable ignored) {
                        }
                        AudioQualityBitPerfect.onTrackRoutingChanged(track, routed);
                    }
                    notifyListeners();
                };
                track.addOnRoutingChangedListener(l, MAIN);
                subscribedTrackRef = new WeakReference<>(track);
                activeRoutingListener = l;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void stopHardwareSubscriptions() {
        try {
            if (subscribedAudioManager != null && activeDeviceCallback != null) {
                subscribedAudioManager.unregisterAudioDeviceCallback(activeDeviceCallback);
            }
        } catch (Throwable ignored) {
        }
        subscribedAudioManager = null;
        activeDeviceCallback = null;

        if (!AudioQualityFeatures.usbDacOutput()) {
            try {
                AudioTrack prev = subscribedTrackRef.get();
                if (prev != null && activeRoutingListener != null) {
                    prev.removeOnRoutingChangedListener(activeRoutingListener);
                }
            } catch (Throwable ignored) {
            }
            subscribedTrackRef = new WeakReference<>(null);
            activeRoutingListener = null;
        }
    }

    private static void notifyListeners() {
        if (LIVE_LISTENERS.isEmpty()) return;
        if (NOTIFY_PENDING.compareAndSet(false, true)) {
            MAIN.post(DISPATCH_LISTENERS);
        }
    }

    // =========================================================================
    // Snapshot Builder
    // =========================================================================

    static AudioQualityModels.ResolvedSignalPath captureSnapshot(
            Context context,
            int uiVariant,
            int uiBitDepth,
            int uiSampleRate,
            String uiCodec,
            int uiCapabilities,
            String trackTitle,
            String trackSubtitle) {
        Context app = context.getApplicationContext();
        appContext = app;
        boolean usbDacEnabled = AudioQualityFeatures.usbDacOutput();
        if (usbDacEnabled) {
            AudioQualityBitPerfect.initialize(app);
            UsbDirectAudioEngine.initialize(app);
        }
        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);

        Object directActiveSink = usbDacEnabled ? UsbDirectAudioEngine.getActiveSink() : null;
        PlaybackBadge liveBadge = AudioQualityController.liveBadgeForCurrentQueue();
        AudioQualityModels.SourceInput sourceInput = TELEMETRY.resolveSourceInput(
                uiVariant,
                uiBitDepth,
                uiSampleRate,
                uiCodec,
                uiCapabilities,
                liveBadge,
                directActiveSink,
                trackTitle,
                trackSubtitle
        );
        SinkTelemetry sinkSnap = TELEMETRY.copyActiveSinkSnapshot(directActiveSink);

        // 2. Live AudioTrack & routed AudioDeviceInfo
        AudioTrack liveTrack = activeTrackRef.get();
        if (liveTrack != null && !isTrackAlive(liveTrack)) {
            liveTrack = null;
        }
        AudioDeviceInfo routedDevice = resolveActiveOutputDevice(am, liveTrack);

        int trackSampleRate = 0;
        int trackEncoding = 0;
        int trackChannels = 0;
        boolean trackPlaying = false;
        AudioFormat liveAudioFormat = null;
        if (liveTrack != null) {
            try {
                trackSampleRate = liveTrack.getSampleRate();
                trackEncoding = liveTrack.getAudioFormat();
                trackChannels = liveTrack.getChannelCount();
                trackPlaying = liveTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING;
                liveAudioFormat = liveTrack.getFormat();
            } catch (Throwable ignored) {
            }
        }
        boolean liveFormatKnown = liveTrack != null && trackSampleRate > 0 && trackEncoding > 0;
        if (trackSampleRate <= 0 && sinkSnap.trackConfigValid && sinkSnap.trackConfigOutputSampleRate > 0) {
            trackSampleRate = sinkSnap.trackConfigOutputSampleRate;
        }
        if (trackEncoding <= 0 && sinkSnap.trackConfigValid && sinkSnap.trackConfigOutputEncoding > 0) {
            trackEncoding = sinkSnap.trackConfigOutputEncoding;
        }
        if (!trackPlaying && am != null) {
            try {
                trackPlaying = am.isMusicActive();
            } catch (Throwable ignored) {
            }
        }

        int nativeHalRate = 0;
        try {
            nativeHalRate = AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC);
        } catch (Throwable ignored) {
        }
        int systemMixerRate = parseIntProperty(am, AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE);

        boolean directSupported = false;
        if (Build.VERSION.SDK_INT >= 33 && liveAudioFormat != null) {
            try {
                int support = AudioManager.getDirectPlaybackSupport(liveAudioFormat, MUSIC_ATTRIBUTES);
                directSupported = support != AudioManager.DIRECT_PLAYBACK_NOT_SUPPORTED;
            } catch (Throwable ignored) {
            }
        } else if (Build.VERSION.SDK_INT >= 29 && liveAudioFormat != null) {
            try {
                directSupported = AudioTrack.isDirectPlaybackSupported(liveAudioFormat, MUSIC_ATTRIBUTES);
            } catch (Throwable ignored) {
            }
        }

        // Android 14+ Supported & Active USB Mixer Attributes
        List<AudioQualityModels.UsbMixerOption> supportedUsbMixers = usbDacEnabled
                ? AudioQualityBitPerfect.querySupportedUsbMixers(am, routedDevice)
                : Collections.emptyList();

        boolean prefBitPerfect = false;
        int prefSampleRate = 0;
        int prefEncoding = 0;
        if (liveFormatKnown && Build.VERSION.SDK_INT >= 34 && am != null && routedDevice != null
                && AudioQualityModels.isUsbDeviceType(routedDevice.getType())) {
            try {
                AudioAttributes attrs = preferredMixerLookupAttributes(liveTrack, usbDacEnabled);
                AudioMixerAttributes mixerAttrs = am.getPreferredMixerAttributes(attrs, routedDevice);
                if (mixerAttrs != null) {
                    prefBitPerfect = mixerAttrs.getMixerBehavior() == AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT;
                    AudioFormat mf = mixerAttrs.getFormat();
                    if (mf != null) {
                        prefSampleRate = mf.getSampleRate();
                        prefEncoding = mf.getEncoding();
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        AudioQualityModels.MixerAttempt attempt = usbDacEnabled && routedDevice != null
                ? AudioQualityBitPerfect.getLastAttemptForDevice(routedDevice.getId())
                : AudioQualityModels.MixerAttempt.NONE;
        int routedId = routedDevice != null ? routedDevice.getId() : -1;
        boolean bpTrackActive = usbDacEnabled && AudioQualityBitPerfect.isBitPerfectTrackActive(liveTrack, routedId);
        boolean prefTrackActive = usbDacEnabled && AudioQualityBitPerfect.isPreferredMixerTrackActive(liveTrack, routedId);
        boolean usbExclusiveSetting = usbDacEnabled && AudioQualityBitPerfect.isExclusiveUsbEnabled(app);

        AudioQualityModels.UsbDirectState usbDirectState = AudioQualityModels.UsbDirectState.NONE;
        if (usbDacEnabled) {
            UsbDirectAudioEngine.StatusSnapshot directSnap = UsbDirectAudioEngine.captureStatus(app);
            usbDirectState = new AudioQualityModels.UsbDirectState(
                    directSnap.nativeLoaded,
                    directSnap.deviceAttached,
                    directSnap.permissionGranted,
                    directSnap.settingEnabled,
                    directSnap.streamActive,
                    directSnap.deviceName,
                    directSnap.uacVersion,
                    directSnap.sampleRateHz,
                    directSnap.bitDepth,
                    directSnap.subslotBytes,
                    directSnap.measuredRateHz,
                    directSnap.maxBitDepth,
                    directSnap.maxSampleRateHz,
                    directSnap.errorReason,
                    directSnap.errorRateHz,
                    directSnap.hwVolumeSupported,
                    directSnap.hwVolumeMuted,
                    directSnap.hwVolumeDb256,
                    directSnap.hwVolumeMinDb256,
                    directSnap.hwVolumeMaxDb256,
                    directSnap.hwVolumePercent
            );
        }

        boolean soundCheck = readBoolPref("isVolumeNormalizationEnabled", sinkSnap.decoderSoundCheckEnabled);
        boolean eqEnabled = readBoolPref("isEQEnabled", false);
        boolean vocalSeparationActive = isVocalSeparationModifyingPcm();
        int effectiveInputRate = (liveTrack != null && sinkSnap.trackConfigInputSampleRate > 0)
                ? sinkSnap.trackConfigInputSampleRate
                : sinkSnap.activeInputSampleRate;

        AudioQualityModels.PipelineInput pipelineInput = new AudioQualityModels.PipelineInput(
                resolvePlaybackDeviceName(app),
                liveTrack != null,
                sinkSnap.trackIsInputPcm,
                effectiveInputRate,
                sinkSnap.activeInputEncoding,
                trackSampleRate,
                trackEncoding,
                trackChannels,
                nativeHalRate,
                systemMixerRate,
                prefBitPerfect,
                prefSampleRate,
                prefEncoding,
                directSupported,
                soundCheck,
                eqEnabled,
                trackPlaying,
                usbExclusiveSetting,
                bpTrackActive,
                prefTrackActive,
                supportedUsbMixers,
                usbDirectState,
                usbDacEnabled,
                attempt.outcome,
                attempt.sampleRateHz,
                attempt.bitDepth,
                attempt.bitPerfect,
                sinkSnap.trackConfigOutputEncoding,
                sinkSnap.trackConfigOutputChannelConfig,
                vocalSeparationActive
        );

        // 3. Hardware output device capabilities
        int deviceType = routedDevice != null ? routedDevice.getType() : AudioQualityModels.DEV_BUILTIN_SPEAKER;
        String productName = "";
        String deviceAddress = "";
        int[] supportedRates = new int[0];
        int[] supportedEncodings = new int[0];
        if (routedDevice != null) {
            CharSequence pn = routedDevice.getProductName();
            if (pn != null) productName = pn.toString().trim();
            try {
                String addr = routedDevice.getAddress();
                if (addr != null) deviceAddress = addr.trim();
            } catch (Throwable ignored) {
            }
            supportedRates = collectSupportedSampleRates(routedDevice);
            supportedEncodings = collectSupportedEncodings(routedDevice);
        }

        BluetoothCodecProbe btProbe = (deviceType == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
                ? probeBluetoothCodecSafely(app, deviceAddress, productName)
                : BluetoothCodecProbe.EMPTY;

        CastRouteInfo castInfo = probeRemoteCastRoute(app);
        if (castInfo.active && !castInfo.name.isEmpty()) {
            productName = castInfo.name;
        }

        AudioQualityModels.HardwareOutputInput hardwareInput = new AudioQualityModels.HardwareOutputInput(
                deviceType,
                productName,
                supportedRates,
                supportedEncodings,
                btProbe.codecName,
                btProbe.bitsPerSample,
                btProbe.sampleRateHz,
                castInfo.active,
                castInfo.name
        );

        return AudioQualityModels.resolve(sourceInput, pipelineInput, hardwareInput);
    }

    private static boolean isTrackAlive(AudioTrack track) {
        try {
            return track.getState() == AudioTrack.STATE_INITIALIZED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static AudioAttributes preferredMixerLookupAttributes(AudioTrack track, boolean usbDacEnabled) {
        if (Build.VERSION.SDK_INT >= 29 && track != null) {
            try {
                AudioAttributes attrs = track.getAudioAttributes();
                if (attrs != null && attrs.getUsage() == AudioAttributes.USAGE_MEDIA) return attrs;
            } catch (RuntimeException ignored) {
                // The playback thread may have just released this track.
            }
        }
        AudioAttributes configured = usbDacEnabled ? AudioQualityBitPerfect.getLastConfiguredAudioAttributes() : null;
        return configured != null ? configured : MUSIC_ATTRIBUTES;
    }

    private static final class OutputRate {
        final int deviceId, type, maxHz;
        final long measuredAt;

        OutputRate(int deviceId, int type, int maxHz) {
            this.deviceId = deviceId;
            this.type = type;
            this.maxHz = maxHz;
            this.measuredAt = SystemClock.elapsedRealtime();
        }
    }

    static final class CrossFadeRouteState {
        final boolean castActive;
        final boolean usbDirectReady;
        final boolean routedToUsb;
        final boolean usbHalSupportsMixer;
        final long measuredAt;

        CrossFadeRouteState(
                boolean castActive,
                boolean usbDirectReady,
                boolean routedToUsb,
                boolean usbHalSupportsMixer,
                long measuredAt) {
            this.castActive = castActive;
            this.usbDirectReady = usbDirectReady;
            this.routedToUsb = routedToUsb;
            this.usbHalSupportsMixer = usbHalSupportsMixer;
            this.measuredAt = measuredAt;
        }
    }

    static final class CrossFadeRouteCache {
        private final AtomicReference<CrossFadeRouteState> route = new AtomicReference<>();

        void invalidate() {
            // Each marker is a distinct generation, including two invalidations before the first probe.
            route.set(new CrossFadeRouteState(false, false, false, false, -1L));
        }

        CrossFadeRouteState get() {
            return route.get();
        }

        CrossFadeRouteState publish(CrossFadeRouteState expected, CrossFadeRouteState fresh) {
            return route.compareAndSet(expected, fresh) ? fresh : route.get();
        }
    }

    static void invalidateCrossFadeRoute() {
        CROSSFADE_ROUTE.invalidate();
    }

    private static CrossFadeRouteState probeCrossFadeRouteCached(boolean directEnabled, boolean exclusiveEnabled) {
        CrossFadeRouteState cached = CROSSFADE_ROUTE.get();
        long now = SystemClock.elapsedRealtime();
        if (cached != null && cached.measuredAt >= 0L && now - cached.measuredAt < 1000L) {
            return cached;
        }
        Context ctx = appContext;
        if (ctx == null) {
            return new CrossFadeRouteState(false, false, false, false, now);
        }
        boolean castActive = probeRemoteCastRoute(ctx).active;
        boolean usbDirectReady = directEnabled && UsbDirectAudioEngine.isReadyForCrossFadeSuppression(ctx);
        boolean routedToUsb = false;
        boolean usbHalSupportsMixer = false;
        if (exclusiveEnabled) {
            AudioTrack liveTrack = activeTrackRef.get();
            if (liveTrack != null && !isTrackAlive(liveTrack)) liveTrack = null;
            AudioManager am = null;
            try {
                am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            } catch (Throwable ignored) {
            }
            AudioDeviceInfo usbDev = null;
            if (liveTrack != null) {
                try {
                    AudioDeviceInfo routed = liveTrack.getRoutedDevice();
                    if (routed != null) {
                        if (AudioQualityModels.isUsbDeviceType(routed.getType())) {
                            usbDev = routed;
                        }
                    } else if (am != null) {
                        usbDev = AudioQualityBitPerfect.findActiveUsbOutputDevice(am, MUSIC_ATTRIBUTES);
                    }
                } catch (Throwable ignored) {
                }
            } else if (am != null) {
                usbDev = AudioQualityBitPerfect.findActiveUsbOutputDevice(am, MUSIC_ATTRIBUTES);
            }
            if (usbDev != null) {
                routedToUsb = true;
                usbHalSupportsMixer = AudioQualityBitPerfect.hasActiveSessionFast()
                        || !AudioQualityBitPerfect.querySupportedUsbMixers(am, usbDev).isEmpty();
            }
        }
        CrossFadeRouteState fresh = new CrossFadeRouteState(
                castActive, usbDirectReady, routedToUsb, usbHalSupportsMixer, now);
        return CROSSFADE_ROUTE.publish(cached, fresh);
    }

    private static void outputRouteChanged() {
        invalidateOutputRate();
        invalidateCrossFadeRoute();
        if (OUTPUT_RATE.get() == null) return;
        // Device, routing and USB callbacks often describe the same switch.
        MAIN.removeCallbacks(REFRESH_ROUTE);
        MAIN.postDelayed(REFRESH_ROUTE, 250);
    }

    private static void invalidateOutputRate() {
        // A fresh marker prevents an in-flight probe from repopulating a stale route.
        OUTPUT_RATE.updateAndGet(previous -> previous == null ? null : new OutputRate(-1, -1, 0));
    }

    /** Maximum sample rate for the current output, or zero if unknown. */
    static int outputMaxRateHz(Context context) {
        OutputRate cached = OUTPUT_RATE.get();
        if (cached == null) return 0;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            // Prefer the live track's route over the list of all connected devices.
            AudioTrack liveTrack = activeTrackRef.get();
            if (liveTrack != null && !isTrackAlive(liveTrack)) liveTrack = null;
            AudioDeviceInfo device = resolveActiveOutputDevice(am, liveTrack);
            int deviceId = device == null ? -2 : device.getId();
            int type = device == null ? -2 : device.getType();
            if (cached.deviceId == deviceId && cached.type == type
                    && SystemClock.elapsedRealtime() - cached.measuredAt < 2000 && OUTPUT_RATE.get() == cached) {
                return cached.maxHz;
            }
            int max = 0;
            if (device != null) {
                for (int rate : collectSupportedSampleRates(device)) max = Math.max(max, rate);
            }
            if (AudioQualityFeatures.usbDacOutput() && UsbDirectAudioEngine.isEnabled(context)) {
                UsbDirectAudioEngine.StatusSnapshot direct = UsbDirectAudioEngine.captureStatus(context);
                if (direct.streamActive && direct.maxSampleRateHz > 0) max = direct.maxSampleRateHz;
            }
            if (max == 0 && device != null && type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) {
                BluetoothCodecProbe codec = probeBluetoothCodecSafely(context, device.getAddress(),
                        String.valueOf(device.getProductName()));
                if (codec.sampleRateHz > 0) max = codec.sampleRateHz;
            }
            if (OUTPUT_RATE.compareAndSet(cached, new OutputRate(deviceId, type, max))) return max;
            // A route change or a concurrent probe superseded this measurement.
            OutputRate latest = OUTPUT_RATE.get();
            return latest != null && latest.deviceId == deviceId && latest.type == type ? latest.maxHz : 0;
        } catch (Throwable ignored) {
            invalidateOutputRate();
            return 0;
        }
    }

    private static AudioDeviceInfo resolveActiveOutputDevice(AudioManager am, AudioTrack liveTrack) {
        if (liveTrack != null) {
            try {
                AudioDeviceInfo routed = liveTrack.getRoutedDevice();
                if (routed != null) return routed;
            } catch (Throwable ignored) {
            }
        }
        if (am == null) return null;

        if (Build.VERSION.SDK_INT >= 33) {
            try {
                List<AudioDeviceInfo> routedList = am.getAudioDevicesForAttributes(MUSIC_ATTRIBUTES);
                if (routedList != null && !routedList.isEmpty()) {
                    AudioDeviceInfo best = null;
                    int bestPrio = -1;
                    for (AudioDeviceInfo dev : routedList) {
                        if (dev == null || !dev.isSink()) continue;
                        int p = AudioQualityModels.outputDevicePriority(dev.getType());
                        if (p > bestPrio) {
                            bestPrio = p;
                            best = dev;
                        }
                    }
                    if (best != null) return best;
                }
            } catch (Throwable ignored) {
            }
        }

        try {
            AudioDeviceInfo[] outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            AudioDeviceInfo best = null;
            int bestPrio = -1;
            for (AudioDeviceInfo dev : outputs) {
                if (dev == null || !dev.isSink()) continue;
                int p = AudioQualityModels.outputDevicePriority(dev.getType());
                if (p > bestPrio) {
                    bestPrio = p;
                    best = dev;
                }
            }
            return best;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int[] collectSupportedSampleRates(AudioDeviceInfo device) {
        List<Integer> list = new ArrayList<>();
        try {
            int[] direct = device.getSampleRates();
            if (direct != null) {
                for (int r : direct) {
                    if (r > 0) list.add(r);
                }
            }
        } catch (Throwable ignored) {
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                List<AudioProfile> profiles = device.getAudioProfiles();
                if (profiles != null) {
                    for (AudioProfile p : profiles) {
                        if (p == null) continue;
                        int[] pr = p.getSampleRates();
                        if (pr != null) {
                            for (int r : pr) {
                                if (r > 0) list.add(r);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        int[] raw = new int[list.size()];
        for (int i = 0; i < list.size(); i++) raw[i] = list.get(i);
        return AudioQualityModels.sanitizeSampleRates(raw);
    }

    private static int[] collectSupportedEncodings(AudioDeviceInfo device) {
        List<Integer> list = new ArrayList<>();
        try {
            int[] direct = device.getEncodings();
            if (direct != null) {
                for (int e : direct) {
                    if (e > 0) list.add(e);
                }
            }
        } catch (Throwable ignored) {
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                List<AudioProfile> profiles = device.getAudioProfiles();
                if (profiles != null) {
                    for (AudioProfile p : profiles) {
                        if (p == null) continue;
                        int fmt = p.getFormat();
                        if (fmt > 0 && !list.contains(fmt)) {
                            list.add(fmt);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        int[] raw = new int[list.size()];
        for (int i = 0; i < list.size(); i++) raw[i] = list.get(i);
        return raw;
    }

    private static int parseIntProperty(AudioManager am, String key) {
        if (am == null || key == null) return 0;
        try {
            String val = am.getProperty(key);
            if (val != null && !val.isEmpty()) {
                return Integer.parseInt(val.trim());
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static String resolvePlaybackDeviceName(Context appContext) {
        String friendly = null;
        try {
            friendly = Settings.Global.getString(appContext.getContentResolver(), "device_name");
        } catch (Throwable ignored) {
        }
        return AudioQualityModels.formatPlaybackDeviceName(friendly, Build.MANUFACTURER, Build.MODEL);
    }

    private static boolean readBoolPref(String methodName, boolean fallback) {
        try {
            Class<?> cls = Class.forName("com.apple.android.music.playback.preferences.MediaPlaybackPreferences");
            Method getInstance = cls.getMethod("getInstance");
            Object instance = getInstance.invoke(null);
            if (instance == null) return fallback;
            Method m = cls.getMethod(methodName);
            Object res = m.invoke(instance);
            return res instanceof Boolean ? (Boolean) res : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean isVocalSeparationModifyingPcm() {
        try {
            if (!singProbeResolved) {
                synchronized (AudioQualityMonitor.class) {
                    if (!singProbeResolved) {
                        try {
                            Class<?> sing = Class.forName("app.voidhack.extension.applemusic.sing.SingPlayback");
                            singIsReadyMethod = sing.getMethod("isReady");
                            singStreamSupportedMethod = sing.getMethod("streamSupported");
                            singMixMethod = sing.getMethod("mix");
                        } catch (Throwable ignored) {
                            singIsReadyMethod = null;
                            singStreamSupportedMethod = null;
                            singMixMethod = null;
                        }
                        singProbeResolved = true;
                    }
                }
            }
            Method ready = singIsReadyMethod;
            Method supported = singStreamSupportedMethod;
            Method mix = singMixMethod;
            if (ready == null || supported == null || mix == null) return false;
            if (!Boolean.TRUE.equals(ready.invoke(null))) return false;
            if (!Boolean.TRUE.equals(supported.invoke(null))) return false;
            Object mixVal = mix.invoke(null);
            return (mixVal instanceof Integer) && ((Integer) mixVal) != 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class CastRouteInfo {
        static final CastRouteInfo NONE = new CastRouteInfo(false, "");
        final boolean active;
        final String name;

        CastRouteInfo(boolean active, String name) {
            this.active = active;
            this.name = name;
        }
    }

    @SuppressWarnings("deprecation")
    private static CastRouteInfo probeRemoteCastRoute(Context context) {
        try {
            android.media.MediaRouter router = (android.media.MediaRouter)
                    context.getSystemService(Context.MEDIA_ROUTER_SERVICE);
            if (router == null) return CastRouteInfo.NONE;
            android.media.MediaRouter.RouteInfo route =
                    router.getSelectedRoute(android.media.MediaRouter.ROUTE_TYPE_LIVE_AUDIO);
            if (route != null && route.getPlaybackType() == android.media.MediaRouter.RouteInfo.PLAYBACK_TYPE_REMOTE) {
                CharSequence name = route.getName(context);
                return new CastRouteInfo(true, name != null ? name.toString().trim() : "");
            }
        } catch (Throwable ignored) {
        }
        return CastRouteInfo.NONE;
    }

    private static final class BluetoothCodecProbe {
        static final BluetoothCodecProbe EMPTY = new BluetoothCodecProbe("", 0, 0);
        final String codecName;
        final int bitsPerSample;
        final int sampleRateHz;

        BluetoothCodecProbe(String codecName, int bitsPerSample, int sampleRateHz) {
            this.codecName = codecName;
            this.bitsPerSample = bitsPerSample;
            this.sampleRateHz = sampleRateHz;
        }
    }

    private static BluetoothCodecProbe probeBluetoothCodecSafely(
            Context context, String deviceAddress, String productName) {
        ensureBluetoothCodecReceiverRegistered(context);
        if (!hasBluetoothConnectPermission(context)) {
            return BluetoothCodecProbe.EMPTY;
        }
        if (deviceAddress != null && !deviceAddress.isEmpty()) {
            BluetoothCodecProbe byAddr = BT_CODEC_BY_KEY.get("addr:" + deviceAddress.toUpperCase(Locale.ROOT));
            if (byAddr != null) return byAddr;
        }
        if (productName != null && !productName.isEmpty()) {
            BluetoothCodecProbe byName = BT_CODEC_BY_KEY.get("name:" + productName.toLowerCase(Locale.ROOT));
            if (byName != null) return byName;
        }
        BluetoothCodecProbe recent = lastActiveBtCodec;
        if (recent != null && (!recent.codecName.isEmpty() || recent.sampleRateHz > 0)) {
            if ((deviceAddress == null || deviceAddress.isEmpty())
                    && (productName == null || productName.isEmpty())) {
                return recent;
            }
            if (lastActiveBtKey.isEmpty()) {
                return recent;
            }
        }
        return BluetoothCodecProbe.EMPTY;
    }
}
