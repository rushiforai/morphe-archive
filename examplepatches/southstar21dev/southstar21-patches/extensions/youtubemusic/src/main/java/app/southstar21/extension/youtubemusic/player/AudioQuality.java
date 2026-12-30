package app.southstar21.extension.youtubemusic.player;

import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;

/**
 * The audio of the song that's on: its codec, bitrate and sample rate, as YouTube Music's player
 * picked it. The player tells its own Stats for nerds of each audio and video format it turns to;
 * the patch hands the audio's on here. A format is a message from YouTube's server, read here by
 * its field numbers, which are the server's and stay the same across versions.
 */
@SuppressWarnings("unused")
public final class AudioQuality {
    // The format's fields.
    private static final int MIME_TYPE = 5, BITRATE = 6, AVERAGE_BITRATE = 31, SAMPLE_RATE = 45;
    /** The songs whose format is kept: the one that's on, and those loaded ahead. */
    private static final int KEPT = 12;

    private static final Map<String, String> songs = new LinkedHashMap<String, String>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > KEPT;
        }
    };
    /** Told when a song's format came in or changed. */
    private static volatile Runnable listener;

    private AudioQuality() {
    }

    public static void onChange(Runnable changed) {
        listener = changed;
    }

    /** Called by the patch with each audio format the player turns to; null when there's none. */
    public static void playing(Object format) {
        if (format == null) return;
        try {
            String song = song(format);
            byte[] message = song == null ? null : message(format);
            String words = message == null ? null : words(message);
            if (words == null) return;
            synchronized (songs) {
                if (words.equals(songs.get(song))) return;
                songs.remove(song);
                songs.put(song, words);
            }
            Runnable changed = listener;
            if (changed != null) changed.run();
        } catch (Throwable t) {
            Log.w(YouTubeMusicHooks.TAG, "Audio quality", t);
        }
    }

    /** Replaced by the patch: the video id of the song a format belongs to. */
    public static String song(Object format) {
        return null;
    }

    /** Replaced by the patch: a format's message, as the server sent it. */
    public static byte[] message(Object format) {
        return null;
    }

    /** The audio of the song that's on, e.g. "Opus, 141 kbps, 48 kHz"; null when it isn't known. */
    public static String now() {
        String song = PlayingSong.id();
        if (song == null) return null;
        synchronized (songs) {
            return songs.get(song);
        }
    }

    /** What a format's message says of its audio, in words; null when it's missing its codec or its bitrate. */
    static String words(byte[] message) {
        String mime = null;
        long bitrate = 0, average = 0, rate = 0;
        int[] at = {0};
        while (at[0] < message.length) {
            long tag = varint(message, at);
            int field = (int) (tag >>> 3), wire = (int) (tag & 7);
            if (wire == 0) {
                long value = varint(message, at);
                if (field == BITRATE) bitrate = value;
                else if (field == AVERAGE_BITRATE) average = value;
                else if (field == SAMPLE_RATE) rate = value;
            } else if (wire == 2) {
                int length = (int) varint(message, at);
                if (length < 0 || length > message.length - at[0]) return null;
                if (field == MIME_TYPE) mime = new String(message, at[0], length, StandardCharsets.UTF_8);
                at[0] += length;
            } else if (wire == 1) {
                at[0] += 8;
            } else if (wire == 5) {
                at[0] += 4;
            } else {
                return null;
            }
        }
        String codec = codec(mime);
        // What it averages, as people know a bitrate; the other one is its peak.
        long bits = average > 0 ? average : bitrate;
        if (codec == null || bits < 1000) return null;
        String words = codec + ", " + Math.round(bits / 1000f) + " kbps";
        return rate > 0 ? words + ", " + kilohertz(rate) + " kHz" : words;
    }

    private static long varint(byte[] message, int[] at) {
        long value = 0;
        for (int shift = 0; shift < 64; shift += 7) {
            if (at[0] >= message.length) throw new IllegalArgumentException("Cut short");
            byte b = message[at[0]++];
            value |= (long) (b & 0x7F) << shift;
            if (b >= 0) return value;
        }
        throw new IllegalArgumentException("Not a number");
    }

    /** "44.1", "48". */
    private static String kilohertz(long rate) {
        String text = String.format(Locale.ROOT, "%.1f", rate / 1000f);
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }

    /** The codec's name, from e.g. {@code audio/webm; codecs="opus"}; as it is when it's an unknown one. */
    static String codec(String mime) {
        if (mime == null || !mime.startsWith("audio/")) return null;
        int start = mime.indexOf("codecs=\"");
        int end = start < 0 ? -1 : mime.indexOf('"', start + 8);
        if (end <= start + 8) return null;
        String codec = mime.substring(start + 8, end).trim();
        String name = codec.toLowerCase(Locale.ROOT);
        if (name.equals("opus")) return "Opus";
        if (name.equals("mp4a.40.2")) return "AAC";
        if (name.equals("mp4a.40.5") || name.equals("mp4a.40.29")) return "HE-AAC";
        if (name.equals("mp4a.40.42")) return "xHE-AAC";
        if (name.equals("flac")) return "FLAC";
        if (name.equals("vorbis")) return "Vorbis";
        if (name.equals("ac-3")) return "Dolby Digital";
        if (name.equals("ec-3")) return "Dolby Digital Plus";
        if (name.startsWith("iamf")) return "IAMF";
        return codec.isEmpty() ? null : codec;
    }
}
