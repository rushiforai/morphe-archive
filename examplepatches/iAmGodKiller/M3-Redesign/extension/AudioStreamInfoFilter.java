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

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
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

    private static final String INFO_VIEW_TAG = "morphe_audio_stream_info";
    private static final int MAX_TREE_DEPTH = 20;
    private static final long LAYOUT_RESCAN_DEBOUNCE_MS = 160L;
    private static final long AUTHORITATIVE_FRESH_MS = 4000L;
    private static final int MAX_ENTRY_NAME_CACHE = 256;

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

    // Reflection caches for zero repeated reflection overhead
    private static final Map<Class<?>, ProtoAccessor> protoAccessorCache =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final ProtoAccessor NO_PROTO_ACCESSOR = new ProtoAccessor(null, null);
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
        if (anchorView == null) return;
        try {
            ensureIdsResolved(anchorView.getContext());
            Activity activity = resolveActivity(anchorView.getContext());
            if (activity == null) return;
            activeActivityRef = new WeakReference<>(activity);
            registerActivityLifecycle(activity);
            attachToActivity(activity);
        } catch (Throwable ignored) {}
    }

    /**
     * Called with the active playing FormatStreamModel (e.g. from QoE "afmt" / playback format
     * switch events). Reads the embedded FormatStream protobuf wire fields directly so it stays
     * immune to R8 field/method renaming.
     */
    public static void onActiveFormatStreamModel(@Nullable Object formatStreamModel) {
        if (formatStreamModel == null) return;
        try {
            ParsedStream parsed = extractFromFormatStreamModel(formatStreamModel);
            if (parsed == null || !parsed.isAudio) return;
            commitAuthoritativeStream(
                    parsed.codec,
                    parsed.codecFamily,
                    parsed.bitrateBps,
                    parsed.sampleRateHz,
                    parsed.channels
            );
        } catch (Throwable ignored) {}
    }

    /**
     * Called with ExoPlayer / Media3's active audio Format object right when an audio decoder
     * (MediaCodecAudioRenderer or LibopusAudioRenderer / DecoderAudioRenderer) initializes for
     * the stream actually being played.
     */
    public static void onExoAudioFormat(@Nullable Object exoFormat) {
        if (exoFormat == null) return;
        try {
            String str = exoFormat.toString();
            if (TextUtils.isEmpty(str) || !str.startsWith("Format(")) return;
            ParsedStream parsed = parseExoFormatToString(str);
            if (parsed == null || !parsed.isAudio) return;
            commitAuthoritativeStream(
                    parsed.codec,
                    parsed.codecFamily,
                    parsed.bitrateBps,
                    parsed.sampleRateHz,
                    parsed.channels
            );
        } catch (Throwable ignored) {}
    }

    /**
     * Called right before android.media.MediaCodec.configure(MediaFormat, ...).
     * Captures exact codec/profile, sample rate, channel count, and bitrate (when present)
     * for every hardware/MediaCodec audio stream.
     */
    public static void onMediaCodecConfigure(@Nullable MediaFormat mediaFormat) {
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
        } catch (Throwable ignored) {}
    }

    /**
     * Called right before android.media.AudioTrack.play().
     * Always captures the exact live PCM sample rate and channel count actually playing on
     * hardware (including software libopus streams that bypass MediaCodec).
     */
    public static void onAudioTrackPlay(@Nullable AudioTrack audioTrack) {
        if (audioTrack == null) return;
        try {
            int sampleRate = audioTrack.getSampleRate();
            int channels = audioTrack.getChannelCount();
            if (sampleRate < 8000 || sampleRate > 384000) return;

            boolean changed = false;
            synchronized (STATE_LOCK) {
                if (sampleRate != currentSampleRateHz) {
                    currentSampleRateHz = sampleRate;
                    changed = true;
                }
                if (channels > 0 && channels <= 16 && channels != currentChannels) {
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
        } catch (Throwable ignored) {}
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

            if (bitrateBps >= 8000 && bitrateBps <= 10_000_000) {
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

            if (sampleRateHz >= 8000 && sampleRateHz <= 384000) {
                if (sampleRateHz != currentSampleRateHz) {
                    currentSampleRateHz = sampleRateHz;
                    changed = true;
                }
            } else if (familySwitched) {
                currentSampleRateHz = 0;
                changed = true;
            }

            if (channels >= 1 && channels <= 16) {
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

            if (bitrateBps >= 8000 && bitrateBps <= 10_000_000) {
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

            if (sampleRateHz >= 8000 && sampleRateHz <= 384000) {
                if (sampleRateHz != currentSampleRateHz) {
                    currentSampleRateHz = sampleRateHz;
                    changed = true;
                }
            }

            if (channels >= 1 && channels <= 16 && channels != currentChannels) {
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

    private static String buildDisplayLineLocked() {
        StringBuilder sb = new StringBuilder(40);
        if (!TextUtils.isEmpty(currentCodec)) {
            sb.append(currentCodec);
        }
        if (currentBitrateBps >= 8000) {
            int kbps = Math.round(currentBitrateBps / 1000f);
            if (kbps > 0) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append(kbps).append(" kbps");
            }
        }
        if (currentSampleRateHz >= 8000) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(formatSampleRate(currentSampleRateHz));
        }
        if (currentChannels == 1) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("Mono");
        } else if (currentChannels == 6) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("5.1");
        } else if (currentChannels == 8) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("7.1");
        }
        return sb.toString();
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
        Class<?> cls = model.getClass();
        ProtoAccessor accessor = protoAccessorCache.get(cls);
        if (accessor == null) {
            accessor = discoverProtoAccessor(cls);
            protoAccessorCache.put(cls, accessor);
        }
        if (accessor == NO_PROTO_ACCESSOR || accessor.field == null || accessor.toByteArray == null) {
            return null;
        }
        try {
            Object protoObj = accessor.field.get(model);
            if (protoObj == null) return null;
            Object res = accessor.toByteArray.invoke(protoObj);
            if (res instanceof byte[] bytes) return bytes;
        } catch (Throwable ignored) {}
        return null;
    }

    private static ProtoAccessor discoverProtoAccessor(Class<?> cls) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> fType = f.getType();
                if (fType.isPrimitive() || fType == String.class || fType.isArray()) continue;
                try {
                    Method toByteArray = fType.getMethod("toByteArray");
                    if (toByteArray.getReturnType() == byte[].class) {
                        f.setAccessible(true);
                        return new ProtoAccessor(f, toByteArray);
                    }
                } catch (Throwable ignored) {}
            }
        }
        return NO_PROTO_ACCESSOR;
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
                    if (fieldNumber == 6 && val > 0 && val <= 20_000_000L) {
                        peakBitrate = (int) val;
                    } else if (fieldNumber == 31 && val > 0 && val <= 20_000_000L) {
                        avgBitrate = (int) val;
                    } else if (fieldNumber == 45 || fieldNumber == 46) {
                        if (val >= 8000L && val <= 384000L) {
                            sampleRate = (int) val;
                        } else if (val >= 1L && val <= 16L) {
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
                        if (parsedSr >= 8000 && parsedSr <= 384000) {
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
        int bitrate = (avgBitrate >= 8000) ? avgBitrate : peakBitrate;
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
                if (val >= 8000 && val <= 384000) sampleRate = val;
            } else if (key.contains("average")) {
                if (val >= 8000 && val <= 10_000_000) bitrate = val;
            } else if (bitrate <= 0 && val >= 8000 && val <= 10_000_000) {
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
                if (asInt >= 8000 && asInt <= 10_000_000) {
                    bitrate = asInt;
                } else {
                    codecs = next;
                }
            }
        }
        if (bitrate <= 0 && mimeIdx + 2 < parts.length) {
            int br = safeParseInt(parts[mimeIdx + 2].trim());
            if (br >= 8000 && br <= 10_000_000) {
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
                if (ch >= 1 && ch <= 16) channels = ch;
                if (sr >= 8000 && sr <= 384000) sampleRate = sr;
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
            if (codecs.equals("mp4a.40.42") || aacProfile == 42) {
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

    private static int safeParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return -1;
        }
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
        } catch (Throwable ignored) {}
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
                    } catch (Throwable ignored) {}
                }

                @Override public void onActivityStarted(@NonNull Activity act) {}

                @Override
                public void onActivityResumed(@NonNull Activity act) {
                    try {
                        activeActivityRef = new WeakReference<>(act);
                        attachToActivity(act);
                        postUiRefresh();
                    } catch (Throwable ignored) {}
                }

                @Override public void onActivityPaused(@NonNull Activity act) {}
                @Override public void onActivityStopped(@NonNull Activity act) {}
                @Override public void onActivitySaveInstanceState(@NonNull Activity act, @NonNull Bundle outState) {}
                @Override public void onActivityDestroyed(@NonNull Activity act) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void attachToActivity(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null || window.isFloating()) return;
        View decorView = window.getDecorView();
        if (decorView == null) return;

        ensureIdsResolved(activity);
        if (!hookedDecorViews.add(decorView)) return;

        final WeakReference<View> decorRef = new WeakReference<>(decorView);
        decorView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            View dv = decorRef.get();
            if (dv == null || !dv.isAttachedToWindow()) return;
            schedulePlayerUiSync(dv);
        });

        decorView.post(() -> {
            try {
                syncPlayerStreamInfoUi(decorView);
            } catch (Throwable ignored) {}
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
            } catch (Throwable ignored) {}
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
        } catch (Throwable ignored) {}
    };

    private static void syncPlayerStreamInfoUi(View decorView) {
        if (!decorView.isAttachedToWindow()) return;
        View playerPage = (playerPageId != 0) ? decorView.findViewById(playerPageId) : null;
        if (!(playerPage instanceof ViewGroup playerRoot) || !playerRoot.isShown()) return;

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

        // Sync color with Now Playing subtitle/title so it blends naturally with every theme & album palette
        WeakReference<TextView> colorRef = colorRefByInfoView.get(infoTv);
        TextView refTv = (colorRef != null) ? colorRef.get() : null;
        if (refTv != null && refTv.isAttachedToWindow()) {
            int baseColor = refTv.getCurrentTextColor();
            int alpha = Math.round(Color.alpha(baseColor) * 0.78f);
            int targetColor = Color.argb(
                    Math.max(135, Math.min(220, alpha)),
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

        // Keep overlay fallback aligned if attached to a non-LinearLayout/non-RelativeLayout container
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
            final WeakReference<TextView> infoRef = new WeakReference<>(infoTv);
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
        } catch (Throwable ignored) {}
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

    private static final class ProtoAccessor {
        @Nullable final Field field;
        @Nullable final Method toByteArray;

        ProtoAccessor(@Nullable Field field, @Nullable Method toByteArray) {
            this.field = field;
            this.toByteArray = toByteArray;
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
