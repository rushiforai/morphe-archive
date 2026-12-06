/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.captions;

import app.morphe.extension.pinedrama.blockauthor.Reflect;
import app.morphe.extension.pinedrama.download.VideoDownloads;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.HookStatus;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The original sound of a copy made for the app's language, as one more audio track (#8).
 *
 * <p>In a language other than English many dramas play from a copy with a dub mixed into its
 * sound and subtitles in that language drawn into its picture, and the video lists no dubs, so
 * Force original dub had nothing to turn off. Such a video gets the sound of PineDrama's own
 * download file as an audio track, built the way the server sends a dub, and the player switches
 * to it the way it switches to any dub. The picture and its subtitles stay.
 *
 * <p>In Vietnamese many of those copies also list an AI dub, and clearing the dub's language left
 * the player on the copy's own sound, which has the same dub mixed in, so a copy that lists one
 * gets the track beside it.
 *
 * <p>It takes its own switch beside Force original dub, off by default. The track is the whole
 * video file, streamed beside the picture: on a phone in Vietnamese that stuttered on 0.3.0, and
 * once 0.4.0 gave it to split-track (DASH) copies too, many of those showed the muted icon and
 * never played. So Force original dub alone plays what the server sends, as it did on 0.2.0, and
 * a split-track copy never gets the track.
 */
public final class OriginalSound {
    /** The language code of that track. No dub the server sends uses it. */
    public static final String CODE = "original";
    /** What a dub file is when it isn't split into pieces. */
    static final String FORMAT = "mp4";
    /** The volume a track reports when the video measured none. */
    static final String DEFAULT_VOLUME = "{\"Loudness\":-16,\"Peak\":1}";
    private static final int REMEMBERED = 64;
    private static final Object NO_TRACK = new Object();
    /** The audio made for each copy, by video id plus the identity of the copy's video. */
    private static final Map<String, Object> MADE = Collections.synchronizedMap(
        new LinkedHashMap<String, Object>() {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                return size() > REMEMBERED;
            }
        });

    private OriginalSound() {}

    /**
     * Aweme.getAudio(): the video's own audio, or with Force original dub and Original voices on
     * dubbed copies on and a copy made for the app's language, that audio with the original sound
     * added as one more track. A copy that lists an AI dub keeps it beside the new track, in a copy
     * of its audio, so the server's own stays as it came.
     */
    public static Object audio(Object aweme, Object stock) {
        if (aweme == null || !Settings.FORCE_ORIGINAL_DUB.get() || !Settings.ORIGINAL_SOUND_TRACK.get()) return stock;
        HookStatus.bound(TrackPreference.FAMILY, "original sound");
        Object video = Reflect.invoke(aweme, "getVideo");
        if (video == null) return stock;
        String key = Reflect.string(aweme, "getAid", "aid") + '#' + System.identityHashCode(video)
            + (stock == null ? "" : "/" + System.identityHashCode(stock));
        Object made = MADE.get(key);
        if (made == null) {
            Object built = withOriginal(aweme, stock, video);
            made = built == null ? NO_TRACK : built;
            MADE.put(key, made);
            String listed = stock == null ? "" : " beside " + languages(stock);
            if (built != null) {
                Logger.printDebug(() -> "Original sound: " + key + " gets the download file as a track" + listed);
            } else {
                Logger.printDebug(() -> "Original sound: " + key + " gets no track" + listed + ", " + shape(aweme, video));
            }
        }
        return made == NO_TRACK ? stock : made;
    }

    /** The audio with the original sound as its last track, or null when there's none to add. */
    private static Object withOriginal(Object aweme, Object stock, Object video) {
        Class<?> type = audioType(aweme);
        Object track = type == null ? null : track(type, video);
        if (track == null) return null;
        List<Object> infos = new ArrayList<>();
        Object listed = stock == null ? null : Reflect.invoke(stock, "getTtsInfos");
        if (listed instanceof List<?>) infos.addAll((List<?>) listed);
        infos.add(track);
        try {
            Object audio = stock == null ? type.getConstructor().newInstance() : copy(stock);
            return set(audio, "TtsInfos", infos) ? audio : null;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            Logger.printDebug(() -> "Original sound: no audio for the track: " + exception);
            return null;
        }
    }

    /** A field by field copy of the server's audio. */
    static Object copy(Object original) throws ReflectiveOperationException {
        Object copy = original.getClass().getConstructor().newInstance();
        for (Class<?> type = original.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                field.set(copy, field.get(original));
            }
        }
        return copy;
    }

    /** The language codes of an audio's tracks, for the debug log. */
    static List<Object> languages(Object audio) {
        List<Object> codes = new ArrayList<>();
        Object infos = Reflect.invoke(audio, "getTtsInfos");
        if (infos instanceof List<?>) {
            for (Object info : (List<?>) infos) codes.add(Reflect.readField(info, "languageCode"));
        }
        return codes;
    }

    /**
     * What a copy holds that decides whether it gets an original track, for the debug log: its
     * kind of rendition, the address it plays, its two download files, its separate audio
     * files and its translated copy.
     */
    static String shape(Object aweme, Object video) {
        if (video == null) return "no video";
        StringBuilder out = new StringBuilder("dash=").append(Reflect.invoke(video, "hasDashBitrate"))
            .append(" played=").append(Reflect.string(played(video), "getUri", "uri"));
        for (String field : new String[]{"downloadNoWatermarkAddr", "downloadAddr"}) {
            Object address = Reflect.readField(video, field);
            out.append(' ').append(field).append('=').append(Reflect.string(address, "getUri", "uri"))
                .append('/').append(VideoDownloads.urls(address).size());
        }
        Object tracks = Reflect.readField(video, "bitRateAudio");
        out.append(" audioFiles=").append(tracks instanceof List<?> ? ((List<?>) tracks).size() : 0);
        Object translated = Reflect.invoke(aweme, "getTranslatedVideo");
        out.append(" translated=").append(translated == null ? "none"
            : Reflect.readField(translated, "languageCode")
                + (Reflect.readField(translated, "video") == null ? " (no video)" : ""));
        return out.toString();
    }

    /** Whether the video's audio is the original sound made here. */
    public static boolean carries(Object aweme) {
        Object audio = Reflect.invoke(aweme, "getAudio");
        Object infos = audio == null ? null : Reflect.invoke(audio, "getTtsInfos");
        if (!(infos instanceof List<?>)) return false;
        for (Object info : (List<?>) infos) {
            if (CODE.equals(Reflect.readField(info, "languageCode"))) return true;
        }
        return false;
    }

    /** The address the video plays from: its first rendition's, or its own. */
    static Object played(Object video) {
        Object gears = Reflect.invoke(video, "getRawBitRate");
        return gears instanceof List<?> && !((List<?>) gears).isEmpty()
            ? Reflect.property(((List<?>) gears).get(0), "getPlayAddr", "playAddr")
            : Reflect.invoke(video, "getPlayAddr");
    }

    /**
     * The download file as a track, or null when the video plays that file or comes as split
     * tracks. The player streams a split-track copy's picture and sound in pieces, and a whole
     * file beside them left many such copies stalled behind the muted icon (#8 on 0.4.0).
     */
    static Object track(Class<?> audioType, Object video) {
        if (Boolean.TRUE.equals(Reflect.invoke(video, "hasDashBitrate"))) return null;
        Object original = VideoDownloads.originalAddress(video, played(video));
        if (original == null) return null;
        String uri = Reflect.string(original, "getUri", "uri");
        List<String> urls = VideoDownloads.urls(original);
        if (uri == null || urls.isEmpty()) return null;
        try {
            Class<?> infoType = Class.forName(sibling(audioType, "TtsInfos"), true, audioType.getClassLoader());
            Field addressField = Reflect.field(infoType, "playAddress");
            if (addressField == null) return null;
            Object address = addressField.getType().getConstructor().newInstance();
            set(address, "uri", uri);
            set(address, "urlList", new ArrayList<>(urls));
            set(address, "fileHash", Reflect.invoke(original, "getFileHash"));
            set(address, "width", Reflect.invoke(original, "getWidth"));
            set(address, "height", Reflect.invoke(original, "getHeight"));
            Object size = Reflect.invoke(original, "getSize");
            if (size instanceof Number) set(address, "dataSize", ((Number) size).longValue());

            Object info = infoType.getConstructor().newInstance();
            set(info, "playAddress", address);
            set(info, "languageCode", CODE);
            set(info, "format", FORMAT);
            set(info, "voiceType", "UNKNOWN");
            set(info, "subInfo", "");
            set(info, "volumeInfo", volume(Reflect.readField(video, "meta")));
            return info;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            Logger.printDebug(() -> "Original sound: no track for " + uri + ": " + exception);
            return null;
        }
    }

    /** The video's measured loudness and peak as a dub track states them. */
    static String volume(Object meta) {
        if (!(meta instanceof String)) return DEFAULT_VOLUME;
        try {
            JSONObject measured = new JSONObject(new JSONObject((String) meta).optString("VolumeInfoJson", "{}"));
            double loudness = measured.optDouble("Loudness", Double.NaN);
            double peak = measured.optDouble("Peak", Double.NaN);
            if (Double.isNaN(loudness) || Double.isNaN(peak)) return DEFAULT_VOLUME;
            return new JSONObject().put("Loudness", loudness).put("Peak", peak).toString();
        } catch (Exception exception) {
            return DEFAULT_VOLUME;
        }
    }

    private static Class<?> audioType(Object aweme) {
        try {
            return aweme.getClass().getMethod("getAudio").getReturnType();
        } catch (NoSuchMethodException | RuntimeException exception) {
            return null;
        }
    }

    /** The class next to {@code type} with the same prefix, named {@code simpleName}. */
    static String sibling(Class<?> type, String simpleName) {
        String name = type.getName();
        int cut = Math.max(name.lastIndexOf('.'), name.lastIndexOf('$'));
        return name.substring(0, cut + 1) + simpleName;
    }

    private static boolean set(Object target, String name, Object value) {
        Field field = Reflect.field(target.getClass(), name);
        if (field == null) return false;
        try {
            field.set(target, value);
            return true;
        } catch (IllegalAccessException | IllegalArgumentException exception) {
            return false;
        }
    }

    /** Forgets every track made, for tests. */
    static void forget() {
        MADE.clear();
    }
}
