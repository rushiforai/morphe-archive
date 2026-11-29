/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;

/**
 * Which adaptive formats of a response are a video-only stream a copy can hold, and at which rung of the quality
 * ladder (144p to 1080p). Read off the format itself (its mime string, its label, its size), with a table of the
 * well-known itags only for what a response leaves out. Contains no Android code.
 */
final class VideoFormats {
    /** The codec families a copy may hold, with the mime type the platform's decoder list names them by. */
    enum Codec {
        AVC("video/avc"), VP9("video/x-vnd.on2.vp9"), AV1("video/av01");

        final String decoderMime;

        Codec(String decoderMime) {
            this.decoderMime = decoderMime;
        }
    }

    /**
     * A video-only format and what ranks it: its codec, its rung (the label's number: the height of a landscape
     * picture, the width of a portrait one), the coded size and frame rate a decoder is asked about.
     */
    record Classified(Format format, Codec codec, int rung, int width, int height, int fps) {}

    /** The rungs of the ladder, lowest first. */
    private static final int[] RUNGS = {144, 240, 360, 480, 720, 1080};
    private static final int DEFAULT_FPS = 30;
    private static final Pattern LABEL = Pattern.compile("^(\\d{3,4})p(\\d{2,3})?");
    private static final Pattern CODECS = Pattern.compile("codecs=\"([^\"]*)\"");

    /** A well-known itag: its codec, its rung and its frame rate. */
    private record Known(Codec codec, int rung, int fps) {}

    private static final Map<Integer, Known> KNOWN = knownItags();

    private VideoFormats() {}

    private static Map<Integer, Known> knownItags() {
        Map<Integer, Known> known = new HashMap<>();
        int[][] ladder = {
                {160, 278, 394, 144}, {133, 242, 395, 240}, {134, 243, 396, 360},
                {135, 244, 397, 480}, {136, 247, 398, 720}, {137, 248, 399, 1080}};
        for (int[] row : ladder) {
            known.put(row[0], new Known(Codec.AVC, row[3], DEFAULT_FPS));
            known.put(row[1], new Known(Codec.VP9, row[3], DEFAULT_FPS));
            known.put(row[2], new Known(Codec.AV1, row[3], DEFAULT_FPS));
        }
        // The 60 fps variants of 720p and 1080p, which carry no label of their own in a trimmed response.
        known.put(298, new Known(Codec.AVC, 720, 60));
        known.put(299, new Known(Codec.AVC, 1080, 60));
        known.put(302, new Known(Codec.VP9, 720, 60));
        known.put(303, new Known(Codec.VP9, 1080, 60));
        return known;
    }

    /**
     * The codec of a video-only stream of a supported kind, from its mime string: avc1 and av01 in MP4, vp9 in WebM,
     * one codec and no audio codec, 8 bit and standard dynamic range (the 10 bit and HDR profiles cannot be told
     * apart from the picture here, so they are not a supported kind). Null for anything else, a muxed format above
     * all.
     */
    @Nullable
    static Codec codecOf(@Nullable String mime) {
        if (mime == null) return null;

        String lower = mime.toLowerCase(Locale.ROOT);
        Matcher codecs = CODECS.matcher(lower);
        if (!codecs.find()) return null;

        String codec = codecs.group(1).trim();
        if (codec.isEmpty() || codec.contains(",")) return null;

        if (lower.startsWith("video/mp4")) {
            if (isAvc(codec)) return Codec.AVC;
            if (isAv1(codec)) return Codec.AV1;
        } else if (lower.startsWith("video/webm") && isVp9(codec)) {
            return Codec.VP9;
        }
        return null;
    }

    /** Baseline, Main, Extended and High are 8 bit 4:2:0; the 10 bit and 4:2:2 and 4:4:4 profiles are not. */
    private static boolean isAvc(String codec) {
        if (!codec.startsWith("avc1")) return false;
        if (codec.length() < 7 || codec.charAt(4) != '.') return codec.length() == 4;

        return switch (codec.substring(5, 7)) {
            case "42", "4d", "58", "64" -> true;
            default -> false;
        };
    }

    /** Profile 0 at 8 bit, which "vp9" alone and "vp09.00" name; profile 2 is the 10 bit HDR one. */
    private static boolean isVp9(String codec) {
        if (codec.equals("vp9")) return true;
        if (!codec.startsWith("vp09.")) return false;

        String[] fields = codec.split("\\.");
        return fields.length >= 2 && fields[1].equals("00") && (fields.length < 4 || fields[3].equals("08"));
    }

    /** Main profile at 8 bit; the 10 bit streams are the HDR ones. */
    private static boolean isAv1(String codec) {
        if (codec.equals("av01")) return true;
        if (!codec.startsWith("av01.")) return false;

        String[] fields = codec.split("\\.");
        return fields.length >= 2 && fields[1].equals("0") && (fields.length < 4 || fields[3].equals("08"));
    }

    /**
     * Whether a stored stream is a video-only stream of a supported kind: what a copy may hold, whatever rung or
     * decoder it was chosen for. An itag the table knows must have its codec.
     */
    static boolean supported(int itag, @Nullable String mime) {
        Codec codec = codecOf(mime);
        if (itag <= 0 || codec == null) return false;

        Known known = KNOWN.get(itag);
        return known == null || known.codec() == codec;
    }

    /** The format as a candidate for a copy, or null when it is not a video-only stream of a supported kind. */
    @Nullable
    static Classified classify(Format format) {
        if (!supported(format.getItag(), format.getMimeType())
                || format.getQualityLabel().toUpperCase(Locale.ROOT).contains("HDR")) return null;

        Codec codec = codecOf(format.getMimeType());
        Known known = KNOWN.get(format.getItag());
        Matcher label = LABEL.matcher(format.getQualityLabel());
        boolean labeled = label.find();
        int rung = rungOf(format, labeled ? Integer.parseInt(label.group(1)) : 0, known);
        if (rung <= 0) return null;

        int fps = format.getFps() > 0 ? format.getFps() : fpsOf(label, labeled, known);
        boolean sized = format.getWidth() > 0 && format.getHeight() > 0;
        int height = sized ? format.getHeight() : rung;
        int width = sized ? format.getWidth() : even(rung * 16 / 9);
        return new Classified(format, codec, rung, width, height, fps);
    }

    /**
     * The rung of a format: the label's number, else the short edge of the coded size (a portrait picture counts by
     * its width), else the well-known itag. A number between two rungs counts as the rung below it, so a rung is
     * never overstated; a number above the ladder stays as it is, above every cap.
     */
    private static int rungOf(Format format, int labelNumber, @Nullable Known known) {
        if (labelNumber > 0) return snap(labelNumber);
        if (format.getWidth() > 0 && format.getHeight() > 0) {
            return snap(Math.min(format.getWidth(), format.getHeight()));
        }

        return known == null ? 0 : known.rung();
    }

    /** The highest rung that is not above the number; a number above the ladder is returned as it is. */
    private static int snap(int number) {
        if (number > RUNGS[RUNGS.length - 1]) return number;

        for (int index = RUNGS.length - 1; index >= 0; index--) {
            if (number >= RUNGS[index]) return RUNGS[index];
        }
        return 0;
    }

    private static int fpsOf(Matcher label, boolean labeled, @Nullable Known known) {
        if (labeled && label.group(2) != null) return Integer.parseInt(label.group(2));

        return known == null ? DEFAULT_FPS : known.fps();
    }

    private static int even(int value) {
        return value + (value & 1);
    }
}
