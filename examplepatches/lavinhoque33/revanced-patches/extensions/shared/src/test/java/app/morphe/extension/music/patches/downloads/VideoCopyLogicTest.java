/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-09.
 * Modified by lavinhoque33, 2026-11-09.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.ByteRange;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.StreamingData;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.VideoDetails;

public class VideoCopyLogicTest {
    private static final String MP4 = "video/mp4; codecs=\"avc1.42001E, mp4a.40.2\"";
    private static final String AVC = "video/mp4; codecs=\"avc1.4D401E\"";
    private static final String VP9 = "video/webm; codecs=\"vp9\"";
    private static final String AV1 = "video/mp4; codecs=\"av01.0.01M.08\"";
    private static final String OPUS = "audio/webm; codecs=\"opus\"";
    private static final long FREE = 1L << 50;
    private static final VideoDecoders.Support HARDWARE = VideoDecoders.Support.HARDWARE;
    private static final VideoDecoders.Support SOFTWARE = VideoDecoders.Support.SOFTWARE;
    private static final VideoDecoders.Support UNKNOWN = VideoDecoders.Support.UNKNOWN;
    private static final VideoDecoders.Support NONE = VideoDecoders.Support.NONE;
    private static final VideoDecoders ALL_HARDWARE = (codec, width, height, fps) -> HARDWARE;
    /** AVC, VP9 and AV1 itag of each rung, and the rung. */
    private static final int[][] LADDER = {
            {160, 278, 394, 144}, {133, 242, 395, 240}, {134, 243, 396, 360},
            {135, 244, 397, 480}, {136, 247, 398, 720}, {137, 248, 399, 1080}};

    private static Format.Builder muxed() {
        return Format.newBuilder().setItag(18).setMimeType(MP4).setUrl("https://example.invalid/v").setBitrate(444226);
    }

    /** A downloadable adaptive format: a plain url, a length, an lmt and the init and index ranges. */
    private static Format.Builder adaptive(int itag, String mime, long length) {
        return Format.newBuilder().setItag(itag).setMimeType(mime).setUrl("https://example.invalid/" + itag)
                .setContentLength(length).setLastModified(1_766_960_771_651_324L)
                .setInitRange(ByteRange.newBuilder().setStart(0).setEnd(9))
                .setIndexRange(ByteRange.newBuilder().setStart(10).setEnd(19));
    }

    private static PlayerResponse response(Format... adaptive) {
        StreamingData.Builder streaming = StreamingData.newBuilder().addFormats(muxed());
        for (Format format : adaptive) streaming.addAdaptiveFormats(format);
        return PlayerResponse.newBuilder().setStreamingData(streaming).build();
    }

    private static VideoDecoders decoders(VideoDecoders.Support avc, VideoDecoders.Support vp9,
                                          VideoDecoders.Support av1) {
        return (codec, width, height, fps) -> switch (codec) {
            case AVC -> avc;
            case VP9 -> vp9;
            case AV1 -> av1;
        };
    }

    /** Every codec at every rung, the newer codecs smaller, one Opus audio and the extra formats. */
    private static PlayerResponse ladder(Format... extra) {
        Format[] formats = new Format[LADDER.length * 3 + 1 + extra.length];
        for (int row = 0; row < LADDER.length; row++) {
            long size = 1000L * (row + 1);
            formats[row * 3] = adaptive(LADDER[row][0], AVC, size * 10).build();
            formats[row * 3 + 1] = adaptive(LADDER[row][1], VP9, size * 6).build();
            formats[row * 3 + 2] = adaptive(LADDER[row][2], AV1, size * 5).build();
        }
        formats[LADDER.length * 3] = adaptive(251, OPUS, 100).build();
        System.arraycopy(extra, 0, formats, LADDER.length * 3 + 1, extra.length);
        return response(formats);
    }

    private static List<Integer> itags(PlayerResponse response, VideoDownloadQuality cap,
                                       VideoDecoders decoders) {
        return VideoCopyLogic.videos(response, cap, decoders, new HashMap<>()).stream()
                .map(choice -> choice.format().getItag()).toList();
    }

    private static List<VideoCopyLogic.Candidate> candidates(PlayerResponse response) {
        return VideoCopyLogic.candidates(response, DownloadQuality.HIGHEST, VideoDownloadQuality.MEDIUM,
                ALL_HARDWARE, "TEST");
    }

    /** The pair the search takes first out of one response. */
    private static VideoCopyLogic.Candidate pick(PlayerResponse response, DownloadQuality quality,
                                                 VideoDownloadQuality cap, VideoDecoders decoders) {
        List<VideoCopyLogic.Candidate> candidates = VideoCopyLogic.candidates(response, quality, cap, decoders,
                "TEST");
        return VideoCopyLogic.search(List.of(candidates).iterator(), quality, cap, () -> FREE, new HashSet<>(),
                () -> false).next();
    }

    @Test public void exactItagsAreInsufficientWhenASavedDescriptorDoesNotMatchTheFiles() {
        String id = "aaaaaaaaaaa";
        Format video = adaptive(134, AVC, 120).clearUrl().build();
        Format audio = adaptive(251, OPUS, 100).clearUrl().build();
        long modified = video.getLastModified();
        var copy = new VideoCopyFiles.Entry(
                new VideoCopyFiles.Part(new File(id + ".video"), 134, AVC, 120, modified, "video-digest", 1),
                new VideoCopyFiles.Part(new File(id + ".audio"), 251, OPUS, 100, modified, "audio-digest", 1),
                new File(id + ".resp"), id, id, null, 210_000);
        var details = VideoDetails.newBuilder().setVideoId(id);
        assertNotNull(VideoCopyLogic.stored(response(video, audio).toBuilder().setVideoDetails(details).build(),
                copy));

        Format badAudio = audio.toBuilder().setContentLength(99).build();
        assertNull(VideoCopyLogic.stored(response(video, badAudio).toBuilder().setVideoDetails(details).build(),
                copy));
    }

    @Test public void theSupportedVideoStreamsAreVideoOnlyAvcVp9AndAv1OfEveryRung() {
        assertTrue(VideoCopyLogic.supportedVideo(134, AVC));
        assertTrue(VideoCopyLogic.supportedVideo(243, VP9));
        assertTrue(VideoCopyLogic.supportedVideo(396, AV1));
        assertTrue(VideoCopyLogic.supportedVideo(137, AVC));
        assertTrue(VideoCopyLogic.supportedVideo(137, "video/mp4; codecs=\"avc1.640028\""));
        assertTrue(VideoCopyLogic.supportedVideo(248, "video/webm; codecs=\"vp09.00.40.08\""));
        assertTrue(VideoCopyLogic.supportedVideo(399, "video/mp4; codecs=\"av01.0.12M.08\""));
        assertFalse(VideoCopyLogic.supportedVideo(134, VP9));
        assertFalse(VideoCopyLogic.supportedVideo(243, AVC));
        assertFalse(VideoCopyLogic.supportedVideo(137, VP9));
        assertFalse(VideoCopyLogic.supportedVideo(18, MP4));
        assertFalse(VideoCopyLogic.supportedVideo(134, null));
        assertFalse(VideoCopyLogic.supportedVideo(0, AVC));
    }

    @Test public void tenBitAndHdrStreamsAreNotAKindOfCopy() {
        assertFalse(VideoCopyLogic.supportedVideo(337, "video/webm; codecs=\"vp09.02.51.10.01.09.16.09.00\""));
        assertFalse(VideoCopyLogic.supportedVideo(701, "video/mp4; codecs=\"av01.0.12M.10.0.110.09.16.09.0\""));
        assertFalse(VideoCopyLogic.supportedVideo(136, "video/mp4; codecs=\"avc1.6e0028\""));

        Format hdr = adaptive(136, AVC, 100).setQualityLabel("720p60 HDR").build();
        Map<String, List<Integer>> rejected = new HashMap<>();
        assertTrue(VideoCopyLogic.videos(response(hdr), VideoDownloadQuality.FULL_HD, ALL_HARDWARE, rejected)
                .isEmpty());
        assertEquals(List.of(136), rejected.get("unsupported"));
    }

    @Test public void everyCapPicksTheHighestRungAtOrBelowItInTheSmallestStreamTheDeviceDecodes() {
        VideoDownloadQuality[] caps = VideoDownloadQuality.values();
        for (int index = 0; index < caps.length; index++) {
            int row = index == 0 ? 0 : index + 1;
            PlayerResponse response = ladder();
            assertEquals("AV1", LADDER[row][2], itags(response, caps[index], ALL_HARDWARE).get(0).intValue());
            assertEquals("VP9", LADDER[row][1],
                    itags(response, caps[index], decoders(HARDWARE, HARDWARE, NONE)).get(0).intValue());
            assertEquals("AVC", LADDER[row][0],
                    itags(response, caps[index], decoders(HARDWARE, NONE, NONE)).get(0).intValue());
            assertEquals("unknown", LADDER[row][0],
                    itags(response, caps[index], decoders(UNKNOWN, UNKNOWN, UNKNOWN)).get(0).intValue());
        }
    }

    @Test public void aMissingRungFallsBackToTheNextLowerOneAndNeverOvershoots() {
        Format audio = adaptive(251, OPUS, 100).build();
        PlayerResponse sparse = response(adaptive(160, AVC, 100).build(), adaptive(134, AVC, 200).build(),
                adaptive(137, AVC, 400).build(), audio);

        assertEquals(160, itags(sparse, VideoDownloadQuality.LOW, ALL_HARDWARE).get(0).intValue());
        assertEquals(134, itags(sparse, VideoDownloadQuality.MEDIUM, ALL_HARDWARE).get(0).intValue());
        assertEquals(134, itags(sparse, VideoDownloadQuality.MEDIUM_HIGH, ALL_HARDWARE).get(0).intValue());
        assertEquals(134, itags(sparse, VideoDownloadQuality.HIGH, ALL_HARDWARE).get(0).intValue());
        assertEquals(137, itags(sparse, VideoDownloadQuality.FULL_HD, ALL_HARDWARE).get(0).intValue());

        PlayerResponse tall = response(adaptive(136, AVC, 30).build(), adaptive(137, AVC, 40).build(), audio);
        Map<String, List<Integer>> rejected = new HashMap<>();
        assertTrue(VideoCopyLogic.videos(tall, VideoDownloadQuality.MEDIUM, ALL_HARDWARE, rejected).isEmpty());
        assertEquals(List.of(136, 137), rejected.get("above-cap"));
        assertTrue(VideoCopyLogic.candidates(tall, DownloadQuality.HIGHEST, VideoDownloadQuality.MEDIUM,
                ALL_HARDWARE, "TEST").isEmpty());
    }

    @Test public void aPortraitPictureCountsByItsWidthAndTheDecoderIsAskedAboutItsRealSize() {
        Format full = adaptive(137, AVC, 40).setWidth(1080).setHeight(1920).build();
        Format high = adaptive(136, AVC, 30).setWidth(720).setHeight(1280).build();
        PlayerResponse portrait = response(full, high, adaptive(251, OPUS, 100).build());
        List<String> asked = new java.util.ArrayList<>();
        VideoDecoders recording = (codec, width, height, fps) -> {
            asked.add(width + "x" + height + "@" + fps);
            return HARDWARE;
        };

        assertEquals(List.of(137, 136), itags(portrait, VideoDownloadQuality.FULL_HD, recording));
        assertEquals(List.of("1080x1920@30", "720x1280@30"), asked);
        assertEquals(List.of(136), itags(portrait, VideoDownloadQuality.HIGH, recording));

        // The same pictures with a label: a label's number is the short edge as well.
        Format labeled = adaptive(137, AVC, 40).setWidth(1080).setHeight(1920).setQualityLabel("1080p").build();
        assertEquals(List.of(), itags(response(labeled), VideoDownloadQuality.HIGH, recording));
        assertEquals(List.of(137), itags(response(labeled), VideoDownloadQuality.FULL_HD, recording));
    }

    @Test public void aFormatWithoutAnyLabelOrSizeUsesTheRungOfItsKnownItag() {
        Format unlabeled = adaptive(135, AVC, 30).build();
        Format unknown = adaptive(9999, AVC, 30).build();

        assertEquals(List.of(135), itags(response(unlabeled), VideoDownloadQuality.MEDIUM_HIGH, ALL_HARDWARE));
        assertEquals(List.of(), itags(response(unlabeled), VideoDownloadQuality.MEDIUM, ALL_HARDWARE));
        assertEquals(List.of(), itags(response(unknown), VideoDownloadQuality.FULL_HD, ALL_HARDWARE));
    }

    @Test public void aCodecThatTheDeviceDecodesOnlyInSoftwareIsNeverAKindOfCopyExceptAvc() {
        Format avc = adaptive(134, AVC, 8000).build();
        Format vp9 = adaptive(243, VP9, 6000).build();
        Format av1 = adaptive(396, AV1, 5000).build();
        PlayerResponse response = response(avc, vp9, av1, adaptive(251, OPUS, 100).build());
        Map<String, List<Integer>> rejected = new HashMap<>();

        assertEquals(List.of(134), VideoCopyLogic.videos(response, VideoDownloadQuality.MEDIUM,
                decoders(SOFTWARE, SOFTWARE, SOFTWARE), rejected).stream()
                .map(choice -> choice.format().getItag()).toList());
        assertEquals(List.of(243, 396), rejected.get("undecodable"));
    }

    @Test public void unknownDecodersKeepAvcAndNothingElse() {
        PlayerResponse response = response(adaptive(134, AVC, 8000).build(), adaptive(243, VP9, 6000).build(),
                adaptive(396, AV1, 5000).build(), adaptive(251, OPUS, 100).build());

        assertEquals(List.of(134), itags(response, VideoDownloadQuality.MEDIUM, decoders(UNKNOWN, UNKNOWN, UNKNOWN)));
        VideoDecoders broken = (codec, width, height, fps) -> {
            throw new IllegalStateException("the codec list could not be read");
        };
        assertEquals(List.of(134), itags(response, VideoDownloadQuality.MEDIUM, broken));
        VideoDecoders nothing = (codec, width, height, fps) -> null;
        assertEquals(List.of(134), itags(response, VideoDownloadQuality.MEDIUM, nothing));
    }

    @Test public void aCodecWithoutAnyDecoderIsRefusedAndHardwareOutranksSoftwareAtTheSameRung() {
        PlayerResponse response = response(adaptive(134, AVC, 1000).build(), adaptive(243, VP9, 9000).build(),
                adaptive(251, OPUS, 100).build());

        assertEquals(List.of(243), itags(response, VideoDownloadQuality.MEDIUM, decoders(NONE, HARDWARE, NONE)));
        assertEquals(List.of(), itags(response, VideoDownloadQuality.MEDIUM, decoders(NONE, NONE, NONE)));
        assertTrue(VideoCopyLogic.candidates(response, DownloadQuality.HIGHEST, VideoDownloadQuality.MEDIUM,
                decoders(NONE, SOFTWARE, SOFTWARE), "TEST").isEmpty());
        // A bigger hardware stream beats a smaller one that runs on the CPU, a smaller hardware one beats both.
        assertEquals(List.of(243, 134), itags(response, VideoDownloadQuality.MEDIUM,
                decoders(SOFTWARE, HARDWARE, NONE)));
        assertEquals(List.of(134, 243), itags(response, VideoDownloadQuality.MEDIUM,
                decoders(HARDWARE, HARDWARE, NONE)));
    }

    @Test public void aSixtyFramesStreamIsAdmittedOnlyWhenTheDeviceDecodesThatRate() {
        Format sixty = adaptive(299, AVC, 5000).setQualityLabel("1080p60").build();
        Format thirty = adaptive(137, AVC, 4000).build();
        PlayerResponse response = response(sixty, thirty, adaptive(251, OPUS, 100).build());
        VideoDecoders slow = (codec, width, height, fps) -> fps > 30 ? NONE : HARDWARE;
        Map<String, List<Integer>> rejected = new HashMap<>();

        assertEquals(List.of(137), VideoCopyLogic.videos(response, VideoDownloadQuality.FULL_HD, slow, rejected)
                .stream().map(choice -> choice.format().getItag()).toList());
        assertEquals(List.of(299), rejected.get("undecodable"));
        assertEquals(List.of(137, 299), itags(response, VideoDownloadQuality.FULL_HD, ALL_HARDWARE));

        Format sixtyHigh = adaptive(302, VP9, 3000).build();
        List<VideoCopyLogic.VideoChoice> choices = VideoCopyLogic.videos(response(sixtyHigh),
                VideoDownloadQuality.HIGH, ALL_HARDWARE, new HashMap<>());
        assertEquals(60, choices.get(0).video().fps());
    }

    @Test public void equalSizesPreferAvcThenVp9ThenAv1AndTheLowerItag() {
        PlayerResponse response = response(adaptive(396, AV1, 100).build(), adaptive(243, VP9, 100).build(),
                adaptive(298, AVC, 100).setWidth(1280).setHeight(720).build(),
                adaptive(136, AVC, 100).setWidth(1280).setHeight(720).build(),
                adaptive(134, AVC, 100).build(), adaptive(251, OPUS, 100).build());

        assertEquals(List.of(134, 243, 396), itags(response, VideoDownloadQuality.MEDIUM, ALL_HARDWARE));
        assertEquals(List.of(136, 298), itags(response, VideoDownloadQuality.HIGH, ALL_HARDWARE).subList(0, 2));
    }

    @Test public void aCopyNeedsBothStreamsWithPlainUrlsLengthsAndRanges() {
        Format audio = adaptive(251, OPUS, 100).build();
        Format avc = adaptive(134, AVC, 100).build();

        assertTrue(candidates(response(avc)).isEmpty());
        assertTrue(candidates(response(audio)).isEmpty());
        assertTrue(candidates(response(adaptive(134, AVC, 100).clearUrl().build(), audio)).isEmpty());
        assertTrue(candidates(response(adaptive(134, AVC, 100).setUrl("").setSignatureCipher("s=1&url=x").build(),
                audio)).isEmpty());
        assertTrue(candidates(response(adaptive(134, AVC, 0).build(), audio)).isEmpty());
        assertTrue(candidates(response(adaptive(134, AVC, 100).setLastModified(0).build(), audio)).isEmpty());
        assertTrue(candidates(response(adaptive(134, AVC, 100).clearInitRange().build(), audio)).isEmpty());
        assertTrue(candidates(response(adaptive(134, AVC, 100).setIndexRange(
                ByteRange.newBuilder().setStart(50).setEnd(100)).build(), audio)).isEmpty());
        assertTrue(candidates(response(avc, adaptive(251, OPUS, 100).clearUrl().build())).isEmpty());
        assertFalse(candidates(response(avc, adaptive(140, "audio/mp4; codecs=\"mp4a.40.2\"", 100)
                .build())).isEmpty());
        assertFalse(candidates(response(avc, audio)).isEmpty());

        Map<String, List<Integer>> rejected = new HashMap<>();
        VideoCopyLogic.videos(response(adaptive(134, AVC, 0).build(), audio), VideoDownloadQuality.MEDIUM,
                ALL_HARDWARE, rejected);
        assertEquals(List.of(134), rejected.get("incomplete"));
    }

    @Test public void theMuxedFormatOfAResponseIsNeitherSelectedNorTakenFromTheAdaptiveFormats() {
        Format audio = adaptive(251, OPUS, 100).build();
        Format avc = adaptive(134, AVC, 100).build();

        List<VideoCopyLogic.Candidate> withMuxed = candidates(response(avc, audio));

        assertEquals(1, withMuxed.size());
        assertEquals(avc, withMuxed.get(0).selection().video());
        assertEquals(audio, withMuxed.get(0).selection().audio());
        assertEquals(withMuxed.get(0).selection(), candidates(PlayerResponse.newBuilder().setStreamingData(
                StreamingData.newBuilder().addAdaptiveFormats(avc).addAdaptiveFormats(audio)).build()).get(0)
                .selection());
        // A muxed stream listed among the adaptive formats is no video-only stream either.
        assertTrue(candidates(response(adaptive(18, MP4, 100).build(), audio)).isEmpty());
    }

    @Test public void theSearchPicksTheAudioPresetAndTheSmallestHardwareVideoOfTheCapsRung() {
        PlayerResponse response = ladder(adaptive(140, "audio/mp4; codecs=\"mp4a.40.2\"", 80).build());

        VideoCopyLogic.Candidate normal = pick(response, DownloadQuality.NORMAL, VideoDownloadQuality.MEDIUM,
                ALL_HARDWARE);
        assertEquals(396, normal.video().format().getItag());
        assertEquals(140, normal.audio().getItag());
        assertEquals(251, pick(response, DownloadQuality.HIGH, VideoDownloadQuality.MEDIUM, ALL_HARDWARE)
                .audio().getItag());
        assertEquals(134, pick(response, DownloadQuality.HIGH, VideoDownloadQuality.MEDIUM,
                decoders(HARDWARE, NONE, NONE)).video().format().getItag());
    }

    @Test public void theChoiceIsLoggedWithItsCapCodecSizeAndTheFormatsItPassedOver() {
        Format avc = adaptive(137, AVC, 5000).build();
        Format vp9 = adaptive(248, VP9, 3000).build();
        Format hdr = adaptive(136, AVC, 100).setQualityLabel("720p HDR").build();
        Format tall = adaptive(137, AVC, 100).setQualityLabel("2160p").setItag(701).build();
        PlayerResponse response = response(avc, vp9, hdr, tall, adaptive(251, OPUS, 100).build());

        VideoCopyLogic.Candidate pick = pick(response, DownloadQuality.HIGH, VideoDownloadQuality.FULL_HD,
                ALL_HARDWARE);

        assertEquals("video choice cap=1080 picked itag=248 1920x1080 codec=vp9 hw=true fps=30 bytes=3000"
                + " (rejected: unsupported[136], above-cap[701])", VideoCopyLogic.describeChoice(pick,
                VideoDownloadQuality.FULL_HD));
        assertEquals("TEST", pick.source());
        assertTrue(VideoCopyLogic.describeChoice(pick(response(avc, adaptive(251, OPUS, 100).build()),
                DownloadQuality.HIGH, VideoDownloadQuality.FULL_HD, decoders(UNKNOWN, NONE, NONE)),
                VideoDownloadQuality.FULL_HD).contains("hw=false"));
    }

    @Test public void aStoredCopyYieldsItsTwoFormatsByItag() {
        Format audio = adaptive(251, OPUS, 100).clearUrl().build();
        Format avc = adaptive(134, AVC, 200).clearUrl().build();
        PlayerResponse stored = response(avc, adaptive(140, "audio/mp4", 5).build(), audio);

        VideoCopyLogic.Stored formats = VideoCopyLogic.stored(stored, 134, 251);

        assertEquals(avc, formats.video());
        assertEquals(audio, formats.audio());
        assertNull(VideoCopyLogic.stored(stored, 243, 251));
    }

    @Test public void theOnlineUrlIsAFallbackOnlyForTheSameStream() {
        Format stored = adaptive(134, AVC, 100).clearUrl().build();

        assertEquals("https://example.invalid/134",
                VideoCopyLogic.fallbackUrl(stored, adaptive(134, AVC, 100).build()));
        assertNull(VideoCopyLogic.fallbackUrl(stored, adaptive(134, AVC, 101).build()));
        assertNull(VideoCopyLogic.fallbackUrl(stored, adaptive(134, AVC, 100).setLastModified(5).build()));
        assertNull(VideoCopyLogic.fallbackUrl(stored, adaptive(243, VP9, 100).build()));
        assertNull(VideoCopyLogic.fallbackUrl(stored, adaptive(134, AVC, 100).clearUrl().build()));
        assertNull(VideoCopyLogic.fallbackUrl(stored, null));
    }

    @Test public void everyAudioQualityKeepsTheSame360pVideoAndItsOwnCodecAndRanges() {
        Format video = adaptive(134, AVC, 2000).build();
        PlayerResponse response = response(video, adaptive(141, "audio/mp4; codecs=\"mp4a.40.2\"", 1000).build(),
                adaptive(251, OPUS, 900).build(),
                adaptive(140, "audio/mp4; codecs=\"mp4a.40.2\"", 800).build(),
                adaptive(139, "audio/mp4; codecs=\"mp4a.40.5\"", 300).build());
        int[] expected = {141, 251, 140, 139};
        for (DownloadQuality quality : DownloadQuality.values()) {
            VideoCopyLogic.Selection selected = pick(response, quality, VideoDownloadQuality.MEDIUM,
                    ALL_HARDWARE).selection();
            assertEquals(video, selected.video());
            assertEquals(expected[quality.ordinal()], selected.audio().getItag());
            Format local = VideoCopyLogic.local(selected.audio(), "local", selected.audio().getContentLength(), 1000);
            assertEquals(selected.audio().getMimeType(), local.getMimeType());
            assertEquals(selected.audio().getIndexRange(), local.getIndexRange());
        }
    }

    @Test public void fallbackNeverServesAnotherCodecUnderTheStoredDescriptor() {
        Format saved = adaptive(140, "audio/mp4; codecs=\"mp4a.40.2\"", 100).build();
        assertNull(VideoCopyLogic.fallbackUrl(saved, saved.toBuilder().setMimeType(OPUS).build()));
    }

    @Test public void theCopyIsAnnouncedWithTheLocalTokenTheRealLengthAndTheCopysDuration() {
        Format local = VideoCopyLogic.local(adaptive(134, AVC, 1).clearUrl().build(), "http://127.0.0.1:1/rvx",
                8_390_921, 213_000);

        assertEquals("http://127.0.0.1:1/rvx", local.getUrl());
        assertEquals(8_390_921, local.getContentLength());
        assertEquals(213_000, local.getApproxDurationMs());
        assertEquals(134, local.getItag());
        assertEquals(AVC, local.getMimeType());
        assertEquals(9, local.getInitRange().getEnd());
        assertEquals(19, local.getIndexRange().getEnd());
    }

    @Test public void aDurationTheFormatAlreadyHasIsKept() {
        Format local = VideoCopyLogic.local(muxed().setApproxDurationMs(213_400).build(), "t", 10, 99_000);

        assertEquals(213_400, local.getApproxDurationMs());
    }

    @Test public void theOnlineLengthMustMatchTheCopyOrBeUnknown() {
        assertTrue(VideoCopyLogic.sameLength(213, 213_000));
        assertTrue(VideoCopyLogic.sameLength(216, 213_000));
        assertFalse(VideoCopyLogic.sameLength(217, 213_000));
        assertTrue(VideoCopyLogic.sameLength(0, 213_000));
        assertTrue(VideoCopyLogic.sameLength(213, 0));
    }

    @Test public void theCopyNeedsItsLengthPlusTheReserveFree() {
        long reserve = VideoCopyLogic.MIN_FREE_BYTES_AFTER;

        assertTrue(VideoCopyLogic.hasRoomFor(reserve + 11_824_676, 11_824_676));
        assertFalse(VideoCopyLogic.hasRoomFor(reserve + 11_824_675, 11_824_676));
    }

    @Test public void theFinishedTextNamesTheVideosOnlyWhenTheListHasSome() {
        assertEquals("morphe_music_playlist_stream_complete", VideoCopyLogic.completionKey(5, 0, 0));
        assertEquals("morphe_music_playlist_stream_complete_videos", VideoCopyLogic.completionKey(5, 2, 3));
        assertEquals("morphe_music_playlist_stream_complete_videos", VideoCopyLogic.completionKey(0, 2, 3));
        assertEquals("morphe_music_playlist_stream_complete_videos", VideoCopyLogic.completionKey(5, 0, 3));
    }

    @Test public void aListIsAlreadySavedOnlyWhenNeitherAudioNorVideoWasSavedNow() {
        assertEquals("morphe_music_playlist_stream_already_saved", VideoCopyLogic.completionKey(0, 0, 0));
        assertEquals("morphe_music_playlist_stream_already_saved_videos", VideoCopyLogic.completionKey(0, 0, 3));
    }

    @Test public void onlyTheFormatThisBuildStoresIsCurrent() {
        assertTrue(VideoCopyLogic.currentFormat(VideoCopyLogic.COPY_FORMAT));
        assertFalse(VideoCopyLogic.currentFormat(0));
        assertFalse(VideoCopyLogic.currentFormat(VideoCopyLogic.COPY_FORMAT - 1));
    }
}
