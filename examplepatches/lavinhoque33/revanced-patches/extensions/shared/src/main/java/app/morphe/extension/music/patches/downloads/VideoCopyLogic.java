/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-09.
 * Modified by lavinhoque33, 2026-11-09.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;

/**
 * What the video copy of a song is and when it can be taken: the adaptive pair of the song's music video, a video-only
 * stream (up to the chosen {@link VideoDownloadQuality}, 360p by default) and the video's own selected-quality
 * audio, which the app's own player plays and switches between in place. Never the muxed progressive format, which
 * only a framework player could open. Contains no Android code: what the device decodes comes in through
 * {@link VideoDecoders}.
 */
final class VideoCopyLogic {
    /** Room that must stay free on the device after the copy is written. */
    static final long MIN_FREE_BYTES_AFTER = 200L * 1024 * 1024;

    /**
     * The format of what a copy stores, recorded in its commit. Raise it whenever the stored response or the way
     * the files are served changes, so a copy of an earlier format counts as no copy and the next save replaces it.
     * A commit without the field is the first adaptive pair (a minimal response with a muxed format and no player
     * configuration, which the app's framework player took offline); 2 stores the response of
     * {@link OfflineResponseTrim#fromVideoDownload} cut down to the details, the pair and two flags, which the app's
     * player selection did not select a video track from offline; 3 stores that response whole (every field the
     * saving request returned), with only the streaming data, the details' type and the ExoPlayer flags replaced.
     * The video's rung, codec and size are not part of the format: a pair of any supported stream is a copy, so the
     * copies of 360p and of every higher rung read the same.
     */
    static final int COPY_FORMAT = 3;

    private VideoCopyLogic() {}

    /** Whether a commit records the format this build stores; a commit without the field is the oldest format. */
    static boolean currentFormat(int recorded) {
        return recorded == COPY_FORMAT;
    }

    /** One stored stream: the format's itag and mime string verbatim, the file's length, the format's lmt. */
    record Stream(int itag, String mime, long length, long modified) {
        static Stream of(Format format) {
            return new Stream(format.getItag(), format.getMimeType(), format.getContentLength(),
                    format.getLastModified());
        }
    }

    /** A finished video download: both streams, the duration of the copy and the response stored with them. */
    record Download(Stream video, Stream audio, long durationMs, byte[] response) {}

    /** What a response offers for a copy: the two streams to save. */
    record Selection(Format video, Format audio) {
        long bytes() {
            return video.getContentLength() + audio.getContentLength();
        }
    }

    /** The two stored formats of a copy, read from its stored response. */
    record Stored(Format video, Format audio) {}

    /** A video-only stream a copy may hold, with how well this device decodes it. */
    record VideoChoice(VideoFormats.Classified video, VideoDecoders.Support support) {
        Format format() {
            return video.format();
        }

        int rung() {
            return video.rung();
        }

        /** Hardware first, then a stream whose decoder is only assumed (AVC), then one that runs on the CPU. */
        int tier() {
            return switch (support) {
                case HARDWARE -> 2;
                case UNKNOWN -> 1;
                default -> 0;
            };
        }
    }

    /** One pair a response offers, with the response it comes from and the formats it passed over. */
    record Candidate(PlayerResponse response, VideoChoice video, Format audio, String rejected, String source) {
        Selection selection() {
            return new Selection(video.format(), audio);
        }

        long bytes() {
            return selection().bytes();
        }
    }

    /**
     * Whether a stored stream is a video-only stream of a kind a copy may hold: what the commit and the reopening of a
     * copy check. It asks what the stream is, not what this device decodes or which cap chose it, so a copy keeps
     * playing after the cap or the decoder list changes.
     */
    static boolean supportedVideo(int itag, @Nullable String mime) {
        return VideoFormats.supported(itag, mime);
    }

    /** A video-only format that can be downloaded: a plain url, a length, and the ranges the player reads. */
    private static boolean usable(Format format) {
        return !format.getUrl().isBlank() && format.getContentLength() > 0 && format.getLastModified() > 0
                && validRange(format.hasInitRange(), format.getInitRange().getStart(),
                format.getInitRange().getEnd(), format.getContentLength())
                && validRange(format.hasIndexRange(), format.getIndexRange().getStart(),
                format.getIndexRange().getEnd(), format.getContentLength());
    }

    private static boolean validRange(boolean present, long start, long end, long length) {
        return present && start >= 0 && end >= start && end < length;
    }

    /**
     * Whether the device may play a stream of the codec: any AVC unless the decoders say they cannot take it (AVC
     * is the baseline when the capability is unknown), VP9 and AV1 only when a hardware decoder takes them.
     */
    static boolean decodable(VideoFormats.Codec codec, VideoDecoders.Support support) {
        return codec == VideoFormats.Codec.AVC ? support != VideoDecoders.Support.NONE
                : support == VideoDecoders.Support.HARDWARE;
    }

    private static VideoDecoders.Support supportOf(VideoDecoders decoders, VideoFormats.Classified video) {
        try {
            VideoDecoders.Support support = decoders.support(video.codec(), video.width(), video.height(),
                    video.fps());
            return support == null ? VideoDecoders.Support.UNKNOWN : support;
        } catch (RuntimeException ex) {
            return VideoDecoders.Support.UNKNOWN;
        }
    }

    /**
     * The video-only formats of a response a copy may hold within the cap, best first: the highest rung, then the
     * best decoding (hardware before the rest), then the smallest file, then AVC before VP9 before AV1. A format is
     * passed over, with its itag added to {@code rejected} under the reason, when it is not a video-only stream of a
     * supported kind (muxed, HDR, 10 bit), is above the cap, lacks a plain url, length, lmt or the ranges the player
     * reads, or cannot be decoded here.
     */
    static List<VideoChoice> videos(PlayerResponse response, VideoDownloadQuality cap, VideoDecoders decoders,
                                    Map<String, List<Integer>> rejected) {
        List<VideoChoice> choices = new ArrayList<>();
        for (Format format : response.getStreamingData().getAdaptiveFormatsList()) {
            if (!format.getMimeType().startsWith("video/")) continue;

            VideoChoice choice = admit(format, cap, decoders, rejected);
            if (choice != null) choices.add(choice);
        }
        choices.sort((left, right) -> compareVideos(right, left));
        return choices;
    }

    @Nullable
    private static VideoChoice admit(Format format, VideoDownloadQuality cap, VideoDecoders decoders,
                                     Map<String, List<Integer>> rejected) {
        VideoFormats.Classified video = VideoFormats.classify(format);
        if (video == null) return reject(rejected, "unsupported", format);
        if (video.rung() > cap.rung()) return reject(rejected, "above-cap", format);
        if (!usable(format)) return reject(rejected, "incomplete", format);

        VideoDecoders.Support support = supportOf(decoders, video);
        if (!decodable(video.codec(), support)) return reject(rejected, "undecodable", format);

        return new VideoChoice(video, support);
    }

    @Nullable
    private static VideoChoice reject(Map<String, List<Integer>> rejected, String reason, Format format) {
        rejected.computeIfAbsent(reason, key -> new ArrayList<>()).add(format.getItag());
        return null;
    }

    /** Positive when the left video is preferred to the right one: the higher rung, then {@link #compareDecoding}. */
    private static int compareVideos(VideoChoice left, VideoChoice right) {
        int rung = Integer.compare(left.rung(), right.rung());
        return rung != 0 ? rung : compareDecoding(left, right);
    }

    /**
     * Positive when the left video is preferred to the right one of the same rung: the better decoding, then the
     * smaller file (a VP9 or AV1 stream a hardware decoder takes is the smallest there is), then AVC before VP9
     * before AV1, then the lower itag, which is the one without the higher frame rate.
     */
    private static int compareDecoding(VideoChoice left, VideoChoice right) {
        int tier = Integer.compare(left.tier(), right.tier());
        if (tier != 0) return tier;

        int size = Long.compare(right.format().getContentLength(), left.format().getContentLength());
        if (size != 0) return size;

        int codec = Integer.compare(right.video().codec().ordinal(), left.video().codec().ordinal());
        return codec != 0 ? codec : Integer.compare(right.format().getItag(), left.format().getItag());
    }

    /**
     * Every pair a response offers within the cap, best first: each admissible video of {@link #videos} with each
     * audio format of the same response that a copy may hold, so a rejected url, a missing room or a lower audio
     * preset falls back to the response's next pair before another client is asked. Empty when either is missing.
     */
    static List<Candidate> candidates(PlayerResponse response, DownloadQuality quality, VideoDownloadQuality cap,
                                      VideoDecoders decoders, String source) {
        List<Format> audios = DownloadFormats.audioFormats(response, true);
        if (audios.isEmpty()) return List.of();

        Map<String, List<Integer>> rejected = new LinkedHashMap<>();
        List<VideoChoice> videos = videos(response, cap, decoders, rejected);
        String passedOver = describe(rejected);
        List<Candidate> candidates = new ArrayList<>();
        for (VideoChoice video : videos) {
            for (Format audio : audios) candidates.add(new Candidate(response, video, audio, passedOver, source));
        }
        return candidates;
    }

    /** Explains an empty candidate list without decoding or ranking the same formats again. */
    static String emptyReason(PlayerResponse response, VideoDownloadQuality cap) {
        var streaming = response.getStreamingData();
        for (Format format : streaming.getAdaptiveFormatsList()) {
            if (!format.getUrl().isBlank()) {
                return "no playable audio and video-only pair up to " + cap.rung() + "p";
            }
        }

        if (!streaming.getServerAbrStreamingUrl().isBlank()) {
            return "SABR only: " + streaming.getAdaptiveFormatsCount() + " adaptive formats, none with a direct URL";
        }
        return "no adaptive formats with a direct URL";
    }

    private static String describe(Map<String, List<Integer>> rejected) {
        if (rejected.isEmpty()) return "none";

        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, List<Integer>> entry : rejected.entrySet()) {
            if (text.length() > 0) text.append(", ");
            text.append(entry.getKey()).append(entry.getValue());
        }
        return text.toString();
    }

    /** The audio preset first, so that a better audio never costs the picture: video rung, audio, then decoding. */
    static int comparePairs(Candidate left, Candidate right, DownloadQuality quality) {
        int rung = Integer.compare(left.video().rung(), right.video().rung());
        if (rung != 0) return rung;

        int audio = DownloadFormats.compare(left.audio(), right.audio(), quality);
        return audio != 0 ? audio : compareDecoding(left.video(), right.video());
    }

    /**
     * No later client can offer a better pair for this preset and cap: the video is at the cap's own rung, is not one
     * that only runs on the CPU, and its audio is the preset's top choice. Which of several smaller codecs a later
     * client would add at that rung is not asked for.
     */
    static boolean bestAttainable(Candidate candidate, DownloadQuality quality, VideoDownloadQuality cap) {
        return candidate.video().rung() == cap.rung() && candidate.video().tier() > 0
                && DownloadFormats.isTopChoice(candidate.audio(), quality);
    }

    /** The pair fits with the reserve in {@code freeBytes} and neither of its urls was refused already. */
    static boolean admissible(Candidate candidate, long freeBytes, Set<String> refusedUrls) {
        return hasRoomFor(freeBytes, candidate.bytes()) && !refusedUrls.contains(candidate.video().format().getUrl())
                && !refusedUrls.contains(candidate.audio().getUrl());
    }

    /**
     * The lazy search over the clients of one video: the best pair that fits, asking the next client only while a
     * better pair is attainable, and the next best pair (this response's first) when a pair is refused or does not
     * fit. {@code freeBytes} is read for every pick, so a pair that stopped fitting is passed over.
     */
    static DownloadCandidates<Candidate> search(Iterator<List<Candidate>> sources, DownloadQuality quality,
                                                VideoDownloadQuality cap, LongSupplier freeBytes,
                                                Set<String> refusedUrls, BooleanSupplier stopped) {
        return new DownloadCandidates<>(sources, (left, right) -> comparePairs(left, right, quality),
                candidate -> bestAttainable(candidate, quality, cap),
                candidate -> admissible(candidate, freeBytes.getAsLong(), refusedUrls), stopped);
    }

    /**
     * The line that records a choice: the cap, the picked video with its coded size, codec, decoding and size, and
     * the formats that were passed over, by reason.
     */
    static String describeChoice(Candidate candidate, VideoDownloadQuality cap) {
        VideoFormats.Classified video = candidate.video().video();
        return "video choice cap=" + cap.rung() + " picked itag=" + video.format().getItag() + " " + video.width()
                + "x" + video.height() + " codec=" + video.codec().name().toLowerCase(Locale.ROOT) + " hw="
                + (candidate.video().support() == VideoDecoders.Support.HARDWARE) + " fps=" + video.fps()
                + " bytes=" + video.format().getContentLength() + " (rejected: " + candidate.rejected() + ")";
    }

    /** The stored formats of a copy: its two adaptive formats by itag. */
    @Nullable
    static Stored stored(PlayerResponse response, int videoItag, int audioItag) {
        Format storedVideo = null;
        Format storedAudio = null;
        for (Format format : response.getStreamingData().getAdaptiveFormatsList()) {
            if (format.getItag() == videoItag) storedVideo = format;
            else if (format.getItag() == audioItag) storedAudio = format;
        }
        if (storedVideo == null || storedAudio == null) return null;

        return new Stored(storedVideo, storedAudio);
    }

    /** Validate the saved descriptors against the exact media commit, not just the itags. */
    @Nullable
    static Stored stored(PlayerResponse response, VideoCopyFiles.Entry copy) {
        if (!copy.videoId().equals(response.getVideoDetails().getVideoId())) return null;

        Stored formats = stored(response, copy.video().itag(), copy.audio().itag());
        return formats != null && matches(formats.video(), copy.video()) && matches(formats.audio(), copy.audio())
                ? formats : null;
    }

    private static boolean matches(Format format, VideoCopyFiles.Part stream) {
        return format.getMimeType().equals(stream.mime()) && format.getContentLength() == stream.length()
                && format.getLastModified() == stream.modified()
                && validRange(format.hasInitRange(), format.getInitRange().getStart(),
                        format.getInitRange().getEnd(), stream.length())
                && validRange(format.hasIndexRange(), format.getIndexRange().getStart(),
                        format.getIndexRange().getEnd(), stream.length());
    }

    /**
     * The online url a stored format may fall back to when its file goes missing: the online response's format with
     * the same itag, only when it is the same stream (same length and modification time), else null.
     */
    @Nullable
    static String fallbackUrl(Format stored, @Nullable Format online) {
        if (online == null || online.getItag() != stored.getItag()
                || !online.getMimeType().equals(stored.getMimeType())
                || online.getContentLength() != stored.getContentLength()
                || online.getLastModified() != stored.getLastModified()) return null;

        return StreamSwapLogic.onlineUrl(online.getUrl());
    }

    /** The online format of the same itag in a response, or null. */
    @Nullable
    static Format adaptiveOf(PlayerResponse response, int itag) {
        for (Format format : response.getStreamingData().getAdaptiveFormatsList()) {
            if (format.getItag() == itag) return format;
        }
        return null;
    }

    /** How much the online response's length may differ from the stored copy's: the same cut, not another one. */
    static final long SAME_CUT_TOLERANCE_SECONDS = 3;

    /** The online response describes the same cut: its length is unknown, or within the tolerance. */
    static boolean sameLength(long onlineLengthSeconds, long copyDurationMs) {
        if (onlineLengthSeconds <= 0 || copyDurationMs <= 0) return true;

        return Math.abs(onlineLengthSeconds - copyDurationMs / 1000) <= SAME_CUT_TOLERANCE_SECONDS;
    }

    /**
     * The string of the text a finished stream-only playlist download shows. Nothing was downloaded, audio or video,
     * only when no track and no video was saved now; the text names the videos only when the list has some.
     */
    static String completionKey(int audioDownloaded, int videosSaved, int videos) {
        boolean nothingNew = audioDownloaded == 0 && videosSaved == 0;
        String prefix = nothingNew
                ? "morphe_music_playlist_stream_already_saved" : "morphe_music_playlist_stream_complete";
        return videos > 0 ? prefix + "_videos" : prefix;
    }

    static boolean hasRoomFor(long freeBytes, long length) {
        return freeBytes - length >= MIN_FREE_BYTES_AFTER;
    }

    /**
     * The format a played copy is announced with: the stored one, with the local url of its file and its real length,
     * and the duration of the copy when the stored format has none. Every other field, the mime and codecs string
     * above all, stays as the server wrote it.
     */
    static Format local(Format stored, String url, long length, long durationMs) {
        Format.Builder local = stored.toBuilder().setUrl(url).clearSignatureCipher().setContentLength(length);
        if (local.getApproxDurationMs() <= 0 && durationMs > 0) local.setApproxDurationMs(durationMs);
        return local.build();
    }
}
