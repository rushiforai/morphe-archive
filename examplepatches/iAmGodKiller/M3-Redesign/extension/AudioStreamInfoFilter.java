package app.morphe.extension.music.patches.miniplayer;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioTrack;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime hook for YouTube Music's "Audio stream info" patch.
 *
 * Captures the actual playing audio stream's codec, bitrate, and sample rate directly from
 * YouTube Music's active playback pipeline (active FormatStreamModel / QoE afmt events,
 * ExoPlayer/Media3 active audio Format, MediaCodec.configure MediaFormat, and AudioTrack.play)
 * rather than user quality settings, and renders a subtle single-line summary below the song
 * title / artist row in the fullscreen Now Playing screen.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class AudioStreamInfoFilter {

    /**
     * Patch interface attached to YouTube Music's FormatStreamModel to read wrapped protobuf
     * bytes directly without runtime reflection.
     */
    public interface FormatStreamBridge {
        @Nullable
        byte[] patch_audioStreamInfoGetProtoBytes();
    }

    // Exportable Morphe Settings (placed in Morphe -> Player -> Audio stream info)
    public static final BooleanSetting ENABLED =
            new BooleanSetting("morphe_music_audio_stream_info_enabled", false, false);
    public static final BooleanSetting SHOW_CODEC =
            new BooleanSetting("morphe_music_audio_info_show_codec", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting SHOW_BITRATE =
            new BooleanSetting("morphe_music_audio_info_show_bitrate", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting SHOW_SAMPLE_RATE =
            new BooleanSetting("morphe_music_audio_info_show_sample_rate", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting SHOW_CHANNELS =
            new BooleanSetting("morphe_music_audio_info_show_channels", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting SHOW_STEREO_LABEL =
            new BooleanSetting("morphe_music_audio_info_show_stereo", false, false,
                    Setting.parentsAll(ENABLED, SHOW_CHANNELS));
    public static final BooleanSetting UPPERCASE_TEXT =
            new BooleanSetting("morphe_music_audio_info_uppercase", false, false, Setting.parent(ENABLED));
    public static final StringSetting SEPARATOR_STYLE =
            new StringSetting("morphe_music_audio_info_separator", "DOT", false, Setting.parent(ENABLED));
    public static final IntegerSetting TEXT_SIZE_SP =
            new IntegerSetting("morphe_music_audio_info_text_size_sp", 12, false, Setting.parent(ENABLED));
    public static final IntegerSetting TEXT_OPACITY_PCT =
            new IntegerSetting("morphe_music_audio_info_opacity_pct", 78, false, Setting.parent(ENABLED));
    public static final IntegerSetting TOP_MARGIN_DP =
            new IntegerSetting("morphe_music_audio_info_top_margin_dp", 3, false, Setting.parent(ENABLED));

    private static final String INFO_VIEW_TAG = "morphe_audio_stream_info";
    private static final int MAX_TREE_DEPTH = 20;
    private static final long LAYOUT_RESCAN_DEBOUNCE_MS = 160L;
    private static final long AUTHORITATIVE_FRESH_MS = 4000L;
    private static final int MAX_ENTRY_NAME_CACHE = 256;

    private static final int MIN_VALID_BITRATE_BPS = 8_000;
    private static final int MAX_VALID_BITRATE_BPS = 10_000_000;
    private static final long MAX_PROTO_BITRATE_BPS = 20_000_000L;
    private static final int MIN_VALID_SAMPLE_RATE_HZ = 8_000;
    private static final int MAX_VALID_SAMPLE_RATE_HZ = 384_000;
    private static final int MAX_VALID_CHANNELS = 16;
    private static final int AAC_PROFILE_XHE = 42;
    private static final float SUBTITLE_ALPHA_SCALE = 0.78f;
    private static final int MIN_SUBTITLE_ALPHA = 135;
    private static final int MAX_SUBTITLE_ALPHA = 220;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object STATE_LOCK = new Object();

    // Live state of the actually playing audio stream
    private static String currentCodec = "";
    private static String currentCodecFamily = "";
    private static int currentBitrateBps = 0;
    private static int currentSampleRateHz = 0;
    private static int currentChannels = 0;
    private static long lastAuthoritativeUpdateMs = 0L;
    private static String lastFormattedLine = "";

    private static volatile boolean idsResolved = false;
    private static int playerPageId = 0;
    private static int miniPlayerId = 0;
    private static int pivotBarId = 0;

    private static volatile boolean lifecycleRegistered = false;
    private static WeakReference<Activity> activeActivityRef = new WeakReference<>(null);

    private static final Set<View> hookedDecorViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<View, Runnable> pendingAttachByDecor = new WeakHashMap<>();
    private static final Map<View, WeakReference<TextView>> infoViewByPlayerPage = new WeakHashMap<>();
    private static final Map<View, WeakReference<TextView>> overlayAnchorByInfoView = new WeakHashMap<>();
    private static final Map<View, WeakReference<TextView>> colorRefByInfoView = new WeakHashMap<>();

    private static final Map<Integer, String> entryNameCache = new HashMap<>(64);
    private static final Map<Class<?>, Map<String, Boolean>> classHierarchyCache = new WeakHashMap<>();

    private static final Pattern CODECS_PARAM_PATTERN =
            Pattern.compile("codecs\\s*=\\s*\"?([^\"\\s;]+)\"?", Pattern.CASE_INSENSITIVE);
    private static final Pattern KEY_VAL_INT_PATTERN =
            Pattern.compile("(?:average[_]?bitrate|bitrate|audio[_]?sample[_]?rate|sample[_]?rate)\\s*[=:]\\s*\"?(\\d+)\"?", Pattern.CASE_INSENSITIVE);
    private static final Pattern TIME_TEXT_PATTERN =
            Pattern.compile("^\\d{1,2}:\\d{2}(:\\d{2})?$");

    private static final int[] tmpLoc = new int[2];
    private static final int[] tmpLoc2 = new int[2];

    private AudioStreamInfoFilter() {}

    // =========================================================================
    // Public Patch Entry Points
    // =========================================================================

    /**
     * Called when YouTube Music builds its player/miniplayer UI.
     */
    public static void onAttach(@Nullable View anchorView) {
        if (!ENABLED.get()) return;
        if (anchorView == null) return;
        try {
            ensureIdsResolved(anchorView.getContext());
            Activity activity = resolveActivity(anchorView.getContext());
            if (activity == null) return;
            activeActivityRef = new WeakReference<>(activity);
            registerActivityLifecycle(activity);
            attachToActivity(activity);
            Logger.printDebug(() -> "AudioStreamInfo attached activity=" + activity.getClass().getSimpleName());
        } catch (Exception ex) {
            Logger.printException(() -> "onAttach failure", ex);
        }
    }

    /**
     * Called with the active playing FormatStreamModel (e.g. from QoE "afmt" / playback format
     * switch events).
     */
    public static void onActiveFormatStreamModel(@Nullable Object formatStreamModel) {
        if (!ENABLED.get()) return;
        if (formatStreamModel == null) return;
        try {
            ParsedStream parsed = extractFromFormatStreamModel(formatStreamModel);
            if (parsed == null || !parsed.isAudio) return;
            Logger.printDebug(() -> "AudioStreamInfo FormatStreamModel codec=" + parsed.codec
                    + " bitrate=" + parsed.bitrateBps + " sr=" + parsed.sampleRateHz + " ch=" + parsed.channels);
            commitAuthoritativeStream(
                    parsed.codec,
                    parsed.codecFamily,
                    parsed.bitrateBps,
                    parsed.sampleRateHz,
                    parsed.channels
            );
        } catch (Exception ex) {
            Logger.printException(() -> "onActiveFormatStreamModel failure", ex);
        }
    }

    /**
     * Called with ExoPlayer / Media3's active audio Format object right when an audio decoder
     * initializes for the stream actually being played.
     */
    public static void onExoAudioFormat(@Nullable Object exoFormat) {
        if (!ENABLED.get()) return;
        if (exoFormat == null) return;
        try {
            String str = exoFormat.toString();
            if (TextUtils.isEmpty(str) || !str.startsWith("Format(")) return;
            ParsedStream parsed = parseExoFormatToString(str);
            if (parsed == null || !parsed.isAudio) return;
            Logger.printDebug(() -> "AudioStreamInfo ExoFormat codec=" + parsed.codec
                    + " bitrate=" + parsed.bitrateBps + " sr=" + parsed.sampleRateHz + " ch=" + parsed.channels);
            commitAuthoritativeStream(
                    parsed.codec,
                    parsed.codecFamily,
                    parsed.bitrateBps,
                    parsed.sampleRateHz,
                    parsed.channels
            );
        } catch (Exception ex) {
            Logger.printException(() -> "onExoAudioFormat failure", ex);
        }
    }

    /**
     * Called right before android.media.MediaCodec.configure(MediaFormat, ...).
     */
    public static void onMediaCodecConfigure(@Nullable MediaFormat mediaFormat) {
        if (!ENABLED.get()) return;
        if (mediaFormat == null) return;
        try {
            String mime = mediaFormat.containsKey(MediaFormat.KEY_MIME)
                    ? mediaFormat.getString(MediaFormat.KEY_MIME)
                    : null;
            if (TextUtils.isEmpty(mime)) return;
            String mimeLower = mime.toLowerCase(Locale.US);
            if (!mimeLower.startsWith("audio/") || mimeLower.equals("audio/raw")) return;

            int aacProfile = mediaFormat.containsKey(MediaFormat.KEY_AAC_PROFILE)
                    ? mediaFormat.getInteger(MediaFormat.KEY_AAC_PROFILE)
                    : -1;
            int sampleRate = mediaFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)
                    ? mediaFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    : 0;
            int channels = mediaFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                    ? mediaFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    : 0;
            int bitrate = mediaFormat.containsKey(MediaFormat.KEY_BIT_RATE)
                    ? mediaFormat.getInteger(MediaFormat.KEY_BIT_RATE)
                    : 0;

            String codec = resolveCodecName(mimeLower, null, aacProfile);
            String family = resolveCodecFamily(mimeLower, null);
            commitMediaCodecStream(codec, family, bitrate, sampleRate, channels);
        } catch (Exception ex) {
            Logger.printException(() -> "onMediaCodecConfigure failure", ex);
        }
    }

    /**
     * Called right before android.media.AudioTrack.play().
     */
    public static void onAudioTrackPlay(@Nullable AudioTrack audioTrack) {
        if (!ENABLED.get()) return;
        if (audioTrack == null) return;
        try {
            int sampleRate = audioTrack.getSampleRate();
            int channels = audioTrack.getChannelCount();
            if (sampleRate < MIN_VALID_SAMPLE_RATE_HZ || sampleRate > MAX_VALID_SAMPLE_RATE_HZ) return;

            boolean changed = false;
            synchronized (STATE_LOCK) {
                if (sampleRate != currentSampleRateHz) {
                    currentSampleRateHz = sampleRate;
                    changed = true;
                }
                if (channels > 0 && channels <= MAX_VALID_CHANNELS && channels != currentChannels) {
                    currentChannels = channels;
                    changed = true;
                }
                if (changed) {
                    lastFormattedLine = buildDisplayLineLocked();
                }
            }
            if (changed) {
                postUiRefresh();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onAudioTrackPlay failure", ex);
        }
    }

    public static void refreshFromSettings() {
        synchronized (STATE_LOCK) {
            lastFormattedLine = buildDisplayLineLocked();
        }
        postUiRefresh();
    }

    public static void resetSettings() {
        ENABLED.save(ENABLED.defaultValue);
        SHOW_CODEC.save(SHOW_CODEC.defaultValue);
        SHOW_BITRATE.save(SHOW_BITRATE.defaultValue);
        SHOW_SAMPLE_RATE.save(SHOW_SAMPLE_RATE.defaultValue);
        SHOW_CHANNELS.save(SHOW_CHANNELS.defaultValue);
        SHOW_STEREO_LABEL.save(SHOW_STEREO_LABEL.defaultValue);
        UPPERCASE_TEXT.save(UPPERCASE_TEXT.defaultValue);
        SEPARATOR_STYLE.save(SEPARATOR_STYLE.defaultValue);
        TEXT_SIZE_SP.save(TEXT_SIZE_SP.defaultValue);
        TEXT_OPACITY_PCT.save(TEXT_OPACITY_PCT.defaultValue);
        TOP_MARGIN_DP.save(TOP_MARGIN_DP.defaultValue);
        refreshFromSettings();
    }

    // =========================================================================
    // Live Stream State Merging & Formatting
    // =========================================================================

    private static void commitAuthoritativeStream(
            String codec, String codecFamily, int bitrateBps, int sampleRateHz, int channels
    ) {
        long now = SystemClock.uptimeMillis();
        boolean changed = false;
        synchronized (STATE_LOCK) {
            boolean familySwitched = !TextUtils.isEmpty(codecFamily)
                    && !TextUtils.isEmpty(currentCodecFamily)
                    && !codecFamily.equals(currentCodecFamily);

            if (!TextUtils.isEmpty(codec)) {
                // Keep a more specific profile (e.g. "AAC-LC" over generic "AAC") when same family
                if (familySwitched || TextUtils.isEmpty(currentCodec)
                        || !isLessSpecificSameFamily(codec, currentCodec, codecFamily, currentCodecFamily)) {
                    if (!codec.equals(currentCodec)) {
                        currentCodec = codec;
                        changed = true;
                    }
                }
                currentCodecFamily = codecFamily;
            }

            if (bitrateBps >= MIN_VALID_BITRATE_BPS && bitrateBps <= MAX_VALID_BITRATE_BPS) {
                if (bitrateBps != currentBitrateBps) {
                    currentBitrateBps = bitrateBps;
                    changed = true;
                }
            } else if (familySwitched) {
                // Never carry an old stream's bitrate onto a different codec
                if (currentBitrateBps != 0) {
                    currentBitrateBps = 0;
                    changed = true;
                }
            }

            if (sampleRateHz >= MIN_VALID_SAMPLE_RATE_HZ && sampleRateHz <= MAX_VALID_SAMPLE_RATE_HZ) {
                if (sampleRateHz != currentSampleRateHz) {
                    currentSampleRateHz = sampleRateHz;
                    changed = true;
                }
            } else if (familySwitched) {
                currentSampleRateHz = 0;
                changed = true;
            }

            if (channels >= 1 && channels <= MAX_VALID_CHANNELS) {
                if (channels != currentChannels) {
                    currentChannels = channels;
                    changed = true;
                }
            }

            lastAuthoritativeUpdateMs = now;
            String formatted = buildDisplayLineLocked();
            if (!formatted.equals(lastFormattedLine)) {
                lastFormattedLine = formatted;
                changed = true;
            }
        }
        if (changed) {
            postUiRefresh();
        }
    }

    private static void commitMediaCodecStream(
            String codec, String codecFamily, int bitrateBps, int sampleRateHz, int channels
    ) {
        long now = SystemClock.uptimeMillis();
        boolean changed = false;
        synchronized (STATE_LOCK) {
            boolean freshAuthoritative = (now - lastAuthoritativeUpdateMs) <= AUTHORITATIVE_FRESH_MS;
            boolean familySwitched = !TextUtils.isEmpty(codecFamily)
                    && !TextUtils.isEmpty(currentCodecFamily)
                    && !codecFamily.equals(currentCodecFamily);

            if (!TextUtils.isEmpty(codec)) {
                if (!freshAuthoritative || familySwitched || TextUtils.isEmpty(currentCodec)
                        || isMoreSpecificProfile(codec, currentCodec)) {
                    if (!codec.equals(currentCodec)) {
                        currentCodec = codec;
                        changed = true;
                    }
                    currentCodecFamily = codecFamily;
                }
            }

            if (bitrateBps >= MIN_VALID_BITRATE_BPS && bitrateBps <= MAX_VALID_BITRATE_BPS) {
                if (!freshAuthoritative || currentBitrateBps <= 0 || familySwitched) {
                    if (bitrateBps != currentBitrateBps) {
                        currentBitrateBps = bitrateBps;
                        changed = true;
                    }
                }
            } else if (familySwitched && !freshAuthoritative) {
                if (currentBitrateBps != 0) {
                    currentBitrateBps = 0;
                    changed = true;
                }
            }

            if (sampleRateHz >= MIN_VALID_SAMPLE_RATE_HZ && sampleRateHz <= MAX_VALID_SAMPLE_RATE_HZ) {
                if (sampleRateHz != currentSampleRateHz) {
                    currentSampleRateHz = sampleRateHz;
                    changed = true;
                }
            }

            if (channels >= 1 && channels <= MAX_VALID_CHANNELS && channels != currentChannels) {
                currentChannels = channels;
                changed = true;
            }

            String formatted = buildDisplayLineLocked();
            if (!formatted.equals(lastFormattedLine)) {
                lastFormattedLine = formatted;
                changed = true;
            }
        }
        if (changed) {
            postUiRefresh();
        }
    }

    private static boolean isLessSpecificSameFamily(
            String nextCodec, String existingCodec, String nextFamily, String existingFamily
    ) {
        return nextFamily.equals(existingFamily)
                && "AAC".equals(nextCodec)
                && existingCodec.contains("AAC")
                && !existingCodec.equals("AAC");
    }

    private static boolean isMoreSpecificProfile(String candidate, String existing) {
        return "AAC".equals(existing) && candidate.contains("AAC") && !candidate.equals("AAC");
    }

    private static String resolveSeparator() {
        String style = SEPARATOR_STYLE.get();
        if ("PIPE".equals(style)) return " | ";
        if ("BULLET".equals(style)) return " \u2022 ";
        if ("SLASH".equals(style)) return " / ";
        if ("SPACE".equals(style)) return "  ";
        return " \u00B7 ";
    }

    private static String buildDisplayLineLocked() {
        String sep = resolveSeparator();
        StringBuilder sb = new StringBuilder(48);
        if (SHOW_CODEC.get() && !TextUtils.isEmpty(currentCodec)) {
            sb.append(currentCodec);
        }
        if (SHOW_BITRATE.get() && currentBitrateBps >= MIN_VALID_BITRATE_BPS) {
            int kbps = Math.round(currentBitrateBps / 1000f);
            if (kbps > 0) {
                if (sb.length() > 0) sb.append(sep);
                sb.append(kbps).append(" kbps");
            }
        }
        if (SHOW_SAMPLE_RATE.get() && currentSampleRateHz >= MIN_VALID_SAMPLE_RATE_HZ) {
            if (sb.length() > 0) sb.append(sep);
            sb.append(formatSampleRate(currentSampleRateHz));
        }
        if (SHOW_CHANNELS.get()) {
            if (currentChannels == 1) {
                if (sb.length() > 0) sb.append(sep);
                sb.append("Mono");
            } else if (currentChannels == 2 && SHOW_STEREO_LABEL.get()) {
                if (sb.length() > 0) sb.append(sep);
                sb.append("Stereo");
            } else if (currentChannels == 6) {
                if (sb.length() > 0) sb.append(sep);
                sb.append("5.1");
            } else if (currentChannels == 8) {
                if (sb.length() > 0) sb.append(sep);
                sb.append("7.1");
            }
        }
        String result = sb.toString();
        return UPPERCASE_TEXT.get() ? result.toUpperCase(Locale.US) : result;
    }

    private static String formatSampleRate(int hz) {
        if (hz % 1000 == 0) {
            return (hz / 1000) + " kHz";
        }
        if (hz % 100 == 0) {
            return String.format(Locale.US, "%.1f kHz", hz / 1000.0);
        }
        return String.format(Locale.US, "%.2f kHz", hz / 1000.0);
    }

    private static String getFormattedLine() {
        synchronized (STATE_LOCK) {
            return lastFormattedLine;
        }
    }

    // =========================================================================
    // Stream Parsers (FormatStreamModel Protobuf + ExoPlayer Format.toString)
    // =========================================================================

    @Nullable
    private static ParsedStream extractFromFormatStreamModel(Object model) {
        byte[] protoBytes = readWrappedProtoBytes(model);
        if (protoBytes != null && protoBytes.length > 0) {
            ParsedStream fromProto = parseFormatStreamProto(protoBytes);
            if (fromProto != null) return fromProto;
        }
        String str = model.toString();
        if (!TextUtils.isEmpty(str)) {
            return parseFormatStreamToString(str);
        }
        return null;
    }

    @Nullable
    private static byte[] readWrappedProtoBytes(Object model) {
        if (model instanceof FormatStreamBridge bridge) {
            return bridge.patch_audioStreamInfoGetProtoBytes();
        }
        return null;
    }

    /**
     * Parses YouTube Innertube FormatStream protobuf wire format directly by fixed tag numbers:
     * - tag 1  (varint): itag
     * - tag 5  (string): mime_type (e.g. audio/webm; codecs="opus")
     * - tag 6  (varint): bitrate (peak bps)
     * - tag 31 (varint): average_bitrate (bps)
     * - tag 45/46 (string or varint): audio_sample_rate / audio_channels (disambiguated by wire type & range)
     */
    @Nullable
    private static ParsedStream parseFormatStreamProto(byte[] data) {
        int pos = 0;
        int len = data.length;
        String mimeType = null;
        int peakBitrate = 0;
        int avgBitrate = 0;
        int sampleRate = 0;
        int channels = 0;

        while (pos < len) {
            long tagVal = readVarint(data, pos, len);
            if (tagVal < 0) break;
            pos = nextVarintPos(data, pos, len);
            if (pos < 0 || pos > len) break;

            int fieldNumber = (int) (tagVal >>> 3);
            int wireType = (int) (tagVal & 0x7);

            switch (wireType) {
                case 0 -> { // Varint
                    long val = readVarint(data, pos, len);
                    pos = nextVarintPos(data, pos, len);
                    if (pos < 0 || pos > len) return null;
                    if (fieldNumber == 6 && val > 0 && val <= MAX_PROTO_BITRATE_BPS) {
                        peakBitrate = (int) val;
                    } else if (fieldNumber == 31 && val > 0 && val <= MAX_PROTO_BITRATE_BPS) {
                        avgBitrate = (int) val;
                    } else if (fieldNumber == 45 || fieldNumber == 46) {
                        if (val >= MIN_VALID_SAMPLE_RATE_HZ && val <= MAX_VALID_SAMPLE_RATE_HZ) {
                            sampleRate = (int) val;
                        } else if (val >= 1L && val <= MAX_VALID_CHANNELS) {
                            channels = (int) val;
                        }
                    }
                }
                case 1 -> { // 64-bit
                    pos += 8;
                }
                case 2 -> { // Length-delimited
                    long size = readVarint(data, pos, len);
                    pos = nextVarintPos(data, pos, len);
                    if (pos < 0 || size < 0 || pos + size > len) return null;
                    int strLen = (int) size;
                    if (fieldNumber == 5 && strLen > 0 && strLen < 256) {
                        mimeType = new String(data, pos, strLen, StandardCharsets.UTF_8);
                    } else if ((fieldNumber == 45 || fieldNumber == 46) && strLen >= 4 && strLen <= 8) {
                        int parsedSr = parsePositiveIntAscii(data, pos, strLen);
                        if (parsedSr >= MIN_VALID_SAMPLE_RATE_HZ && parsedSr <= MAX_VALID_SAMPLE_RATE_HZ) {
                            sampleRate = parsedSr;
                        }
                    }
                    pos += strLen;
                }
                case 5 -> { // 32-bit
                    pos += 4;
                }
                default -> {
                    return null;
                }
            }
        }

        if (TextUtils.isEmpty(mimeType)) return null;
        String mimeLower = mimeType.toLowerCase(Locale.US);
        if (!mimeLower.startsWith("audio/")) return null;

        String codecsParam = extractCodecsParam(mimeType);
        String codec = resolveCodecName(mimeLower, codecsParam, -1);
        String family = resolveCodecFamily(mimeLower, codecsParam);
        int bitrate = (avgBitrate >= MIN_VALID_BITRATE_BPS) ? avgBitrate : peakBitrate;
        return new ParsedStream(true, codec, family, bitrate, sampleRate, channels);
    }

    @Nullable
    private static ParsedStream parseFormatStreamToString(String str) {
        String lower = str.toLowerCase(Locale.US);
        int audioIdx = lower.indexOf("audio/");
        if (audioIdx < 0) return null;

        int endIdx = audioIdx;
        while (endIdx < str.length()) {
            char ch = str.charAt(endIdx);
            if (ch == ',' || ch == '}' || ch == ']' || ch == '\n') break;
            endIdx++;
        }
        String mimeSlice = str.substring(audioIdx, endIdx).trim();
        String codecsParam = extractCodecsParam(mimeSlice);
        String codec = resolveCodecName(mimeSlice.toLowerCase(Locale.US), codecsParam, -1);
        String family = resolveCodecFamily(mimeSlice.toLowerCase(Locale.US), codecsParam);

        int bitrate = 0;
        int sampleRate = 0;
        Matcher m = KEY_VAL_INT_PATTERN.matcher(str);
        while (m.find()) {
            String key = m.group(0).toLowerCase(Locale.US);
            int val = safeParseInt(m.group(1));
            if (key.contains("sample")) {
                if (val >= MIN_VALID_SAMPLE_RATE_HZ && val <= MAX_VALID_SAMPLE_RATE_HZ) sampleRate = val;
            } else if (key.contains("average")) {
                if (val >= MIN_VALID_BITRATE_BPS && val <= MAX_VALID_BITRATE_BPS) bitrate = val;
            } else if (bitrate <= 0 && val >= MIN_VALID_BITRATE_BPS && val <= MAX_VALID_BITRATE_BPS) {
                bitrate = val;
            }
        }
        return new ParsedStream(true, codec, family, bitrate, sampleRate, 0);
    }

    /**
     * Parses ExoPlayer / Media3 Format.toString():
     * Format(id, label, containerMimeType, sampleMimeType, codecs, bitrate, language, [...], [channels, sampleRate])
     */
    @Nullable
    private static ParsedStream parseExoFormatToString(String str) {
        int closeIdx = str.lastIndexOf(')');
        if (closeIdx <= 7) return null;
        String inner = str.substring(7, closeIdx);

        int firstBracket = inner.indexOf('[');
        String head = (firstBracket > 0) ? inner.substring(0, firstBracket) : inner;
        String[] parts = head.split(",");

        int mimeIdx = -1;
        String sampleMime = null;
        for (int i = 0; i < parts.length; i++) {
            String tok = parts[i].trim().toLowerCase(Locale.US);
            if (tok.startsWith("audio/")) {
                mimeIdx = i;
                sampleMime = tok;
            }
        }
        if (mimeIdx < 0 || TextUtils.isEmpty(sampleMime) || sampleMime.equals("audio/raw")) {
            return null;
        }

        String codecs = null;
        int bitrate = 0;
        if (mimeIdx + 1 < parts.length) {
            String next = parts[mimeIdx + 1].trim();
            if (!next.isEmpty() && !"null".equalsIgnoreCase(next)) {
                int asInt = safeParseInt(next);
                if (asInt >= MIN_VALID_BITRATE_BPS && asInt <= MAX_VALID_BITRATE_BPS) {
                    bitrate = asInt;
                } else {
                    codecs = next;
                }
            }
        }
        if (bitrate <= 0 && mimeIdx + 2 < parts.length) {
            int br = safeParseInt(parts[mimeIdx + 2].trim());
            if (br >= MIN_VALID_BITRATE_BPS && br <= MAX_VALID_BITRATE_BPS) {
                bitrate = br;
            }
        }

        int channels = 0;
        int sampleRate = 0;
        int lastOpen = inner.lastIndexOf('[');
        int lastClose = inner.lastIndexOf(']');
        if (lastOpen >= 0 && lastClose > lastOpen) {
            String[] audioBracket = inner.substring(lastOpen + 1, lastClose).split(",");
            if (audioBracket.length >= 2) {
                int ch = safeParseInt(audioBracket[0].trim());
                int sr = safeParseInt(audioBracket[1].trim());
                if (ch >= 1 && ch <= MAX_VALID_CHANNELS) channels = ch;
                if (sr >= MIN_VALID_SAMPLE_RATE_HZ && sr <= MAX_VALID_SAMPLE_RATE_HZ) sampleRate = sr;
            }
        }

        String codec = resolveCodecName(sampleMime, codecs, -1);
        String family = resolveCodecFamily(sampleMime, codecs);
        return new ParsedStream(true, codec, family, bitrate, sampleRate, channels);
    }

    @Nullable
    private static String extractCodecsParam(String mimeType) {
        Matcher m = CODECS_PARAM_PATTERN.matcher(mimeType);
        return m.find() ? m.group(1) : null;
    }

    private static String resolveCodecName(String mimeLower, @Nullable String codecsRaw, int aacProfile) {
        String codecs = (codecsRaw != null) ? codecsRaw.trim().toLowerCase(Locale.US) : "";

        if (codecs.contains("opus") || mimeLower.contains("opus")) {
            return "Opus";
        }
        if (codecs.contains("ec-3") || codecs.contains("eac3") || mimeLower.contains("eac3")) {
            return "E-AC-3";
        }
        if (codecs.contains("ac-3") || codecs.contains("ac3") || mimeLower.contains("ac3")) {
            return "AC-3";
        }
        if (codecs.contains("flac") || mimeLower.contains("flac")) {
            return "FLAC";
        }
        if (codecs.contains("iamf") || mimeLower.contains("iamf")) {
            return "IAMF";
        }
        if (codecs.contains("vorbis") || mimeLower.contains("vorbis")) {
            return "Vorbis";
        }
        if (codecs.contains("mp4a") || mimeLower.contains("mp4a") || mimeLower.contains("aac")) {
            if (codecs.equals("mp4a.40.2") || aacProfile == MediaCodecInfo.CodecProfileLevel.AACObjectLC) {
                return "AAC-LC";
            }
            if (codecs.equals("mp4a.40.5") || aacProfile == MediaCodecInfo.CodecProfileLevel.AACObjectHE) {
                return "HE-AAC";
            }
            if (codecs.equals("mp4a.40.29") || aacProfile == MediaCodecInfo.CodecProfileLevel.AACObjectHE_PS) {
                return "HE-AACv2";
            }
            if (codecs.equals("mp4a.40.42") || aacProfile == AAC_PROFILE_XHE) {
                return "xHE-AAC";
            }
            return "AAC";
        }
        if (mimeLower.contains("mpeg") || codecs.contains("mp3")) {
            return "MP3";
        }
        if (mimeLower.contains("webm")) {
            return "Opus";
        }
        if (mimeLower.contains("mp4")) {
            return "AAC";
        }
        if (!codecs.isEmpty()) {
            return codecs.toUpperCase(Locale.US);
        }
        int slash = mimeLower.indexOf('/');
        String sub = (slash >= 0 && slash + 1 < mimeLower.length())
                ? mimeLower.substring(slash + 1) : mimeLower;
        int semi = sub.indexOf(';');
        if (semi > 0) sub = sub.substring(0, semi);
        return sub.trim().toUpperCase(Locale.US);
    }

    private static String resolveCodecFamily(String mimeLower, @Nullable String codecsRaw) {
        String codecs = (codecsRaw != null) ? codecsRaw.trim().toLowerCase(Locale.US) : "";
        if (codecs.contains("opus") || mimeLower.contains("opus") || mimeLower.contains("webm")) return "opus";
        if (codecs.contains("ec-3") || codecs.contains("eac3") || mimeLower.contains("eac3")) return "eac3";
        if (codecs.contains("ac-3") || codecs.contains("ac3") || mimeLower.contains("ac3")) return "ac3";
        if (codecs.contains("flac") || mimeLower.contains("flac")) return "flac";
        if (codecs.contains("iamf") || mimeLower.contains("iamf")) return "iamf";
        if (codecs.contains("vorbis") || mimeLower.contains("vorbis")) return "vorbis";
        if (codecs.contains("mp4a") || mimeLower.contains("mp4a") || mimeLower.contains("aac") || mimeLower.contains("mp4")) {
            return "aac";
        }
        if (mimeLower.contains("mpeg") || codecs.contains("mp3")) return "mp3";
        return mimeLower;
    }

    private static long readVarint(byte[] data, int pos, int len) {
        long result = 0L;
        int shift = 0;
        while (pos < len && shift < 64) {
            int b = data[pos++] & 0xFF;
            result |= ((long) (b & 0x7F)) << shift;
            if ((b & 0x80) == 0) return result;
            shift += 7;
        }
        return -1L;
    }

    private static int nextVarintPos(byte[] data, int pos, int len) {
        int count = 0;
        while (pos < len && count < 10) {
            int b = data[pos++] & 0xFF;
            if ((b & 0x80) == 0) return pos;
            count++;
        }
        return -1;
    }

    private static int parsePositiveIntAscii(byte[] data, int offset, int length) {
        int val = 0;
        for (int i = 0; i < length; i++) {
            int c = data[offset + i] & 0xFF;
            if (c < '0' || c > '9') return -1;
            val = val * 10 + (c - '0');
        }
        return val;
    }

    private static int safeParseInt(@Nullable String s) {
        if (s == null || s.isEmpty()) return -1;
        int start = 0;
        boolean negative = false;
        if (s.charAt(0) == '-') {
            negative = true;
            start = 1;
            if (s.length() == 1) return -1;
        }
        long val = 0L;
        for (int i = start; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < '0' || ch > '9') return -1;
            val = val * 10L + (ch - '0');
            if (val > Integer.MAX_VALUE) return -1;
        }
        return negative ? (int) -val : (int) val;
    }

    // =========================================================================
    // Player UI Injection & Live Sync
    // =========================================================================

    private static void ensureIdsResolved(@Nullable Context context) {
        if (idsResolved || context == null) return;
        try {
            Resources res = context.getResources();
            String pkg = context.getPackageName();
            if (res != null && pkg != null) {
                playerPageId = res.getIdentifier("player_page", "id", pkg);
                miniPlayerId = res.getIdentifier("mini_player", "id", pkg);
                pivotBarId = res.getIdentifier("pivot_bar", "id", pkg);
                idsResolved = true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ensureIdsResolved failure", ex);
        }
    }

    private static void registerActivityLifecycle(Activity activity) {
        if (lifecycleRegistered) return;
        try {
            Application app = activity.getApplication();
            if (app == null) return;
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(@NonNull Activity act, @Nullable Bundle savedInstanceState) {
                    try {
                        attachToActivity(act);
                    } catch (Exception ex) {
                        Logger.printException(() -> "onActivityCreated failure", ex);
                    }
                }

                @Override public void onActivityStarted(@NonNull Activity act) {}

                @Override
                public void onActivityResumed(@NonNull Activity act) {
                    try {
                        activeActivityRef = new WeakReference<>(act);
                        attachToActivity(act);
                        postUiRefresh();
                    } catch (Exception ex) {
                        Logger.printException(() -> "onActivityResumed failure", ex);
                    }
                }

                @Override public void onActivityPaused(@NonNull Activity act) {}
                @Override public void onActivityStopped(@NonNull Activity act) {}
                @Override public void onActivitySaveInstanceState(@NonNull Activity act, @NonNull Bundle outState) {}
                @Override public void onActivityDestroyed(@NonNull Activity act) {}
            });
        } catch (Exception ex) {
            Logger.printException(() -> "registerActivityLifecycle failure", ex);
        }
    }

    private static void attachToActivity(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null || window.isFloating()) return;
        View decorView = window.getDecorView();
        if (decorView == null) return;

        ensureIdsResolved(activity);
        if (!hookedDecorViews.add(decorView)) return;

        WeakReference<View> decorRef = new WeakReference<>(decorView);
        decorView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            View dv = decorRef.get();
            if (dv == null || !dv.isAttachedToWindow()) return;
            schedulePlayerUiSync(dv);
        });

        decorView.post(() -> {
            try {
                syncPlayerStreamInfoUi(decorView);
            } catch (Exception ex) {
                Logger.printException(() -> "attachToActivity sync failure", ex);
            }
        });
    }

    private static void schedulePlayerUiSync(View decorView) {
        Runnable prev = pendingAttachByDecor.get(decorView);
        if (prev != null) {
            decorView.removeCallbacks(prev);
        }
        Runnable task = () -> {
            pendingAttachByDecor.remove(decorView);
            try {
                syncPlayerStreamInfoUi(decorView);
            } catch (Exception ex) {
                Logger.printException(() -> "schedulePlayerUiSync failure", ex);
            }
        };
        pendingAttachByDecor.put(decorView, task);
        decorView.postDelayed(task, LAYOUT_RESCAN_DEBOUNCE_MS);
    }

    private static void postUiRefresh() {
        MAIN_HANDLER.removeCallbacks(UI_REFRESH_RUNNABLE);
        MAIN_HANDLER.post(UI_REFRESH_RUNNABLE);
    }

    private static final Runnable UI_REFRESH_RUNNABLE = () -> {
        try {
            Activity act = activeActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            Window w = act.getWindow();
            View decorView = (w != null) ? w.getDecorView() : null;
            if (decorView == null || !decorView.isAttachedToWindow()) return;
            syncPlayerStreamInfoUi(decorView);
        } catch (Exception ex) {
            Logger.printException(() -> "UI refresh failure", ex);
        }
    };

    private static void syncPlayerStreamInfoUi(View decorView) {
        if (!decorView.isAttachedToWindow()) return;
        View playerPage = (playerPageId != 0) ? decorView.findViewById(playerPageId) : null;
        if (!(playerPage instanceof ViewGroup playerRoot)) return;

        if (!ENABLED.get()) {
            TextView existing = getAttachedInfoView(playerRoot);
            if (existing != null && existing.getVisibility() != View.GONE) {
                existing.setVisibility(View.GONE);
            }
            return;
        }
        if (!playerRoot.isShown()) return;

        View miniPlayer = (miniPlayerId != 0) ? playerRoot.findViewById(miniPlayerId) : null;
        View pivotBar = (pivotBarId != 0) ? decorView.findViewById(pivotBarId) : null;

        TextView infoTv = getAttachedInfoView(playerRoot);
        if (infoTv == null) {
            TitleAnchor anchor = findNowPlayingTitleAnchor(playerRoot, miniPlayer, pivotBar);
            if (anchor != null) {
                infoTv = createAndAttachInfoView(playerRoot, anchor);
            }
        }
        if (infoTv == null) return;

        // Apply live text size & top margin from user settings
        float targetSp = Math.max(9, Math.min(18, TEXT_SIZE_SP.get()));
        float targetPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, targetSp, infoTv.getResources().getDisplayMetrics()
        );
        if (Math.abs(infoTv.getTextSize() - targetPx) > 0.5f) {
            infoTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, targetSp);
        }
        int targetMarginPx = Math.round(dpToPx(Math.max(0, Math.min(12, TOP_MARGIN_DP.get()))));
        if (infoTv.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp
                && mlp.topMargin != targetMarginPx
                && !overlayAnchorByInfoView.containsKey(infoTv)) {
            mlp.topMargin = targetMarginPx;
            infoTv.setLayoutParams(mlp);
        }

        // Sync color and opacity with Now Playing subtitle/title
        float opacityScale = Math.max(35, Math.min(100, TEXT_OPACITY_PCT.get())) / 100f;
        WeakReference<TextView> colorRef = colorRefByInfoView.get(infoTv);
        TextView refTv = (colorRef != null) ? colorRef.get() : null;
        if (refTv != null && refTv.isAttachedToWindow()) {
            int baseColor = refTv.getCurrentTextColor();
            int alpha = Math.round(Color.alpha(baseColor) * opacityScale);
            int targetColor = Color.argb(
                    Math.max(75, Math.min(255, alpha)),
                    Color.red(baseColor),
                    Color.green(baseColor),
                    Color.blue(baseColor)
            );
            if (infoTv.getCurrentTextColor() != targetColor) {
                infoTv.setTextColor(targetColor);
            }
        }

        String line = getFormattedLine();
        if (TextUtils.isEmpty(line)) {
            if (infoTv.getVisibility() != View.GONE) {
                infoTv.setVisibility(View.GONE);
            }
        } else {
            if (!line.contentEquals(infoTv.getText())) {
                infoTv.setText(line);
            }
            if (infoTv.getVisibility() != View.VISIBLE) {
                infoTv.setVisibility(View.VISIBLE);
            }
        }

        WeakReference<TextView> overlayAnchorRef = overlayAnchorByInfoView.get(infoTv);
        TextView overlayAnchor = (overlayAnchorRef != null) ? overlayAnchorRef.get() : null;
        if (overlayAnchor != null && overlayAnchor.isAttachedToWindow()) {
            syncOverlayPosition(infoTv, overlayAnchor);
        }
    }

    @Nullable
    private static TextView getAttachedInfoView(ViewGroup playerRoot) {
        WeakReference<TextView> ref = infoViewByPlayerPage.get(playerRoot);
        TextView cached = (ref != null) ? ref.get() : null;
        if (cached != null && cached.isAttachedToWindow()) {
            return cached;
        }
        View existing = playerRoot.findViewWithTag(INFO_VIEW_TAG);
        if (existing instanceof TextView tv && tv.isAttachedToWindow()) {
            infoViewByPlayerPage.put(playerRoot, new WeakReference<>(tv));
            return tv;
        }
        return null;
    }

    @Nullable
    private static TitleAnchor findNowPlayingTitleAnchor(
            ViewGroup playerRoot, @Nullable View miniPlayer, @Nullable View pivotBar
    ) {
        int playerH = playerRoot.getHeight();
        if (playerH <= Math.round(dpToPx(240f))) return null;

        playerRoot.getLocationOnScreen(tmpLoc);
        int playerTop = tmpLoc[1];

        BestTitleCandidate best = new BestTitleCandidate();
        scanForTitleCandidate(playerRoot, miniPlayer, pivotBar, playerTop, playerH, 0, best);
        if (best.titleTv == null) return null;

        TextView subtitleTv = findSiblingSubtitle(best.titleTv);
        return new TitleAnchor(best.titleTv, subtitleTv);
    }

    private static void scanForTitleCandidate(
            View view,
            @Nullable View miniPlayer,
            @Nullable View pivotBar,
            int playerTop,
            int playerH,
            int depth,
            BestTitleCandidate best
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() != View.VISIBLE) return;
        if (view == miniPlayer || view == pivotBar) return;
        if (INFO_VIEW_TAG.equals(view.getTag())) return;

        Class<?> cls = view.getClass();
        String clsName = cls.getName();
        if (clsName.startsWith("app.morphe.extension.music.patches.miniplayer.")) return;
        // Skip queue / lyrics / comments lists so we never pick a queue track title
        if (isSubclassOf(cls, "RecyclerView")) return;

        if (view instanceof TextView tv) {
            if (!tv.isShown() || tv.getWidth() <= 0 || tv.getHeight() <= 0) return;
            CharSequence cs = tv.getText();
            if (TextUtils.isEmpty(cs)) return;
            String text = cs.toString().trim();
            if (text.isEmpty() || TIME_TEXT_PATTERN.matcher(text).matches()) return;

            String resName = getEntryNameLower(tv);
            if (resName.contains("mini_player") || resName.contains("queue")
                    || resName.contains("lyrics") || resName.contains("tab")
                    || resName.contains("toolbar") || resName.contains("time")
                    || resName.contains("duration") || resName.contains("button")) {
                return;
            }

            tv.getLocationOnScreen(tmpLoc2);
            int relY = tmpLoc2[1] - playerTop;
            // Fullscreen Now Playing song title sits below album art and above bottom tabs
            if (relY < Math.round(playerH * 0.25f) || relY > Math.round(playerH * 0.84f)) {
                return;
            }

            float textSp = pxToSp(tv.getTextSize());
            int score = 0;
            if (resName.equals("song_title") || resName.equals("player_title")
                    || resName.equals("player_control_title") || resName.equals("player_song_title")) {
                score += 100;
            } else if (resName.equals("title")) {
                score += 75;
            } else if (resName.contains("title") && !resName.contains("subtitle")) {
                score += 40;
            }

            if (textSp >= 19f) {
                score += 35;
            } else if (textSp >= 16.5f) {
                score += 20;
            } else {
                // Too small to be the Now Playing song title
                return;
            }

            Typeface tf = tv.getTypeface();
            if (tf != null && tf.isBold()) {
                score += 15;
            }
            if (tv.getParent() instanceof LinearLayout ll && ll.getOrientation() == LinearLayout.VERTICAL) {
                score += 12;
            }
            if (findSiblingSubtitle(tv) != null) {
                score += 25;
            }

            if (score > best.score) {
                best.score = score;
                best.titleTv = tv;
            }
            return;
        }

        if (view instanceof ViewGroup vg) {
            String vgName = getEntryNameLower(vg);
            if (vgName.contains("mini_player") || vgName.contains("lyrics")
                    || vgName.contains("queue") || vgName.contains("comments")) {
                return;
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanForTitleCandidate(
                        vg.getChildAt(i), miniPlayer, pivotBar, playerTop, playerH, depth + 1, best
                );
            }
        }
    }

    @Nullable
    private static TextView findSiblingSubtitle(TextView titleTv) {
        ViewParent p = titleTv.getParent();
        if (!(p instanceof ViewGroup parent)) return null;

        int titleIdx = parent.indexOfChild(titleTv);
        TextView fallback = null;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View sib = parent.getChildAt(i);
            if (sib == titleTv || !(sib instanceof TextView tv) || sib.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (INFO_VIEW_TAG.equals(sib.getTag())) continue;
            String name = getEntryNameLower(tv);
            if (name.equals("byline") || name.equals("subtitle") || name.equals("song_subtitle")
                    || name.equals("player_subtitle") || name.equals("artist")
                    || name.contains("byline") || name.contains("subtitle")) {
                return tv;
            }
            if (i == titleIdx + 1 && tv.getTextSize() <= titleTv.getTextSize()) {
                fallback = tv;
            }
        }
        return fallback;
    }

    @Nullable
    private static TextView createAndAttachInfoView(ViewGroup playerRoot, TitleAnchor anchor) {
        TextView anchorTv = (anchor.subtitleTv != null) ? anchor.subtitleTv : anchor.titleTv;
        ViewParent parentObj = anchorTv.getParent();
        if (!(parentObj instanceof ViewGroup parent)) return null;

        TextView infoTv = new TextView(anchorTv.getContext());
        infoTv.setTag(INFO_VIEW_TAG);
        infoTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        infoTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        infoTv.setLetterSpacing(0.02f);
        infoTv.setSingleLine(true);
        infoTv.setMaxLines(1);
        infoTv.setEllipsize(TextUtils.TruncateAt.END);
        infoTv.setIncludeFontPadding(false);
        infoTv.setClickable(false);
        infoTv.setFocusable(false);
        infoTv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        infoTv.setVisibility(View.GONE);

        int topMarginPx = Math.round(dpToPx(2.5f));

        if (parent instanceof LinearLayout ll && ll.getOrientation() == LinearLayout.VERTICAL) {
            attachInVerticalLinearLayout(ll, anchorTv, infoTv, topMarginPx);
        } else if (parent instanceof LinearLayout
                && parent.getParent() instanceof LinearLayout grandLl
                && grandLl.getOrientation() == LinearLayout.VERTICAL) {
            // Anchor sits inside a horizontal row (e.g. title/artist + icon) inside a vertical metadata stack
            attachInVerticalLinearLayout(grandLl, parent, infoTv, topMarginPx);
        } else if (parent instanceof RelativeLayout && anchorTv.getId() != View.NO_ID) {
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.addRule(RelativeLayout.BELOW, anchorTv.getId());
            lp.addRule(RelativeLayout.ALIGN_START, anchorTv.getId());
            lp.topMargin = topMarginPx;
            parent.addView(infoTv, lp);
        } else {
            // Non-flowing container (e.g. ConstraintLayout / FrameLayout): attach cleanly and track anchor bottom
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
            ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            parent.addView(infoTv, lp);
            overlayAnchorByInfoView.put(infoTv, new WeakReference<>(anchorTv));
            WeakReference<TextView> infoRef = new WeakReference<>(infoTv);
            anchorTv.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) -> {
                TextView tv = infoRef.get();
                if (tv != null && tv.isAttachedToWindow()) {
                    syncOverlayPosition(tv, anchorTv);
                }
            });
            syncOverlayPosition(infoTv, anchorTv);
        }

        infoViewByPlayerPage.put(playerRoot, new WeakReference<>(infoTv));
        colorRefByInfoView.put(infoTv, new WeakReference<>(anchorTv));
        return infoTv;
    }

    private static void attachInVerticalLinearLayout(
            LinearLayout parent, View anchorChild, TextView infoTv, int topMarginPx
    ) {
        int insertIdx = parent.indexOfChild(anchorChild) + 1;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (anchorChild.getLayoutParams() instanceof LinearLayout.LayoutParams alp) {
            lp.gravity = alp.gravity;
            lp.leftMargin = alp.leftMargin;
            lp.rightMargin = alp.rightMargin;
            lp.setMarginStart(alp.getMarginStart());
            lp.setMarginEnd(alp.getMarginEnd());
        } else {
            lp.gravity = Gravity.START;
        }
        lp.topMargin = topMarginPx;
        infoTv.setPaddingRelative(
                anchorChild.getPaddingStart(), 0, anchorChild.getPaddingEnd(), 0
        );
        parent.addView(infoTv, Math.min(insertIdx, parent.getChildCount()), lp);
    }

    private static void syncOverlayPosition(TextView infoTv, TextView anchorTv) {
        if (anchorTv.getWidth() <= 0 || anchorTv.getHeight() <= 0) return;
        float targetX = anchorTv.getX() + anchorTv.getPaddingLeft();
        float targetY = anchorTv.getY() + anchorTv.getHeight() + dpToPx(2f);
        if (Math.abs(infoTv.getX() - targetX) > 0.5f) {
            infoTv.setX(targetX);
        }
        if (Math.abs(infoTv.getY() - targetY) > 0.5f) {
            infoTv.setY(targetY);
        }
    }

    // =========================================================================
    // Utilities
    // =========================================================================

    private static boolean isSubclassOf(Class<?> cls, String needle) {
        Map<String, Boolean> map = classHierarchyCache.get(cls);
        if (map != null) {
            Boolean cached = map.get(needle);
            if (cached != null) return cached;
        }
        boolean found = false;
        for (Class<?> t = cls; t != null && t != Object.class; t = t.getSuperclass()) {
            if (t.getName().contains(needle)) {
                found = true;
                break;
            }
        }
        if (map == null) {
            map = new HashMap<>(4);
            classHierarchyCache.put(cls, map);
        }
        map.put(needle, found);
        return found;
    }

    private static String getEntryNameLower(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return "";
        String cached = entryNameCache.get(id);
        if (cached != null) return cached;
        String resolved = "";
        try {
            resolved = view.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
        } catch (Resources.NotFoundException ex) {
            Logger.printDebug(() -> "No resource entry name for view id: " + id);
        } catch (Exception ex) {
            Logger.printException(() -> "getEntryNameLower failure", ex);
        }
        if (entryNameCache.size() < MAX_ENTRY_NAME_CACHE) {
            entryNameCache.put(id, resolved);
        }
        return resolved;
    }

    @Nullable
    private static Activity resolveActivity(Context context) {
        while (context instanceof ContextWrapper cw) {
            if (cw instanceof Activity act) return act;
            context = cw.getBaseContext();
        }
        return null;
    }

    private static float dpToPx(float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, Resources.getSystem().getDisplayMetrics()
        );
    }

    private static float pxToSp(float px) {
        float scaledDensity = Resources.getSystem().getDisplayMetrics().scaledDensity;
        return (scaledDensity > 0f) ? (px / scaledDensity) : (px / 2.5f);
    }

    private static final class ParsedStream {
        final boolean isAudio;
        final String codec;
        final String codecFamily;
        final int bitrateBps;
        final int sampleRateHz;
        final int channels;

        ParsedStream(boolean isAudio, String codec, String codecFamily, int bitrateBps, int sampleRateHz, int channels) {
            this.isAudio = isAudio;
            this.codec = codec;
            this.codecFamily = codecFamily;
            this.bitrateBps = bitrateBps;
            this.sampleRateHz = sampleRateHz;
            this.channels = channels;
        }
    }

    private static final class TitleAnchor {
        final TextView titleTv;
        @Nullable final TextView subtitleTv;

        TitleAnchor(TextView titleTv, @Nullable TextView subtitleTv) {
            this.titleTv = titleTv;
            this.subtitleTv = subtitleTv;
        }
    }

    private static final class BestTitleCandidate {
        int score = Integer.MIN_VALUE;
        @Nullable TextView titleTv = null;
    }
}
