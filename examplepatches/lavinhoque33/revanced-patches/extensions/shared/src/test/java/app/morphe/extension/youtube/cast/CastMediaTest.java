/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.cast;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.ByteRange;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrack;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.CaptionTrackList;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Captions;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.DownloadAudioTrack;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.StreamingData;
import app.morphe.extension.youtube.testing.RecordingHttpServer;

public class CastMediaTest {
    @Test
    public void receiverRangesHandleSuffixClampingAndUnsatisfiableRequests() {
        assertArrayEquals(new long[]{7, 9}, CastStreamServer.parseRange("bytes=-3", 10));
        assertArrayEquals(new long[]{7, 9}, CastStreamServer.parseRange("bytes=7-999999999999999999999", 10));
        assertArrayEquals(new long[]{0, 9}, CastStreamServer.parseRange("bytes=-999999999999999999999", 10));
        assertArrayEquals(new long[0], CastStreamServer.parseRange("bytes=-0", 10));
        assertArrayEquals(new long[0], CastStreamServer.parseRange("bytes=10-", 10));
        assertArrayEquals(new long[0], CastStreamServer.parseRange("bytes=0-", 0));
        assertNull(CastStreamServer.parseRange("bytes=0-2,5-6", 10));
        assertNull(CastStreamServer.parseRange("bytes=--1", 10));
    }

    @Test(timeout = 3_000)
    public void upstreamSeekRejectsWrongOffsetsAndTruncatedReplies() throws IOException {
        RecordingHttpServer server = new RecordingHttpServer(InetAddress.getByName("127.0.0.1"), request -> {
            return switch (request.headers.get("range")) {
                case "bytes=2-3" -> new RecordingHttpServer.Reply(206, "video/mp4", "cd")
                        .header("Content-Range", "bytes 2-3/5");
                case "bytes=1-2" -> new RecordingHttpServer.Reply(206, "video/mp4", "cd")
                        .header("Content-Range", "bytes 2-3/5");
                default -> new RecordingHttpServer.Reply(206, "video/mp4", "b")
                        .header("Content-Range", "bytes 1-3/5");
            };
        });
        try {
            String url = "http://127.0.0.1:" + server.port() + "/video";
            ByteArrayOutputStream played = new ByteArrayOutputStream();
            CastStreamServer.copyUpstream(url, "cast", 2, 2, played, null);
            assertArrayEquals("cd".getBytes(StandardCharsets.UTF_8), played.toByteArray());
            assertThrows(IOException.class, () -> CastStreamServer.copyUpstream(url, "cast", 1, 2, played, null));
            assertThrows(EOFException.class, () -> CastStreamServer.copyUpstream(url, "cast", 1, 3, played, null));
            assertEquals(3, server.requests().size());
        } finally {
            server.stop();
        }
    }

    @Test(timeout = 3_000)
    public void captionSeekUsesWebVttWithoutDiscardingSignedQueryParameters() throws IOException {
        String vtt = "WEBVTT\n\n00:00.000 --> 00:02.000\nHello\n";
        RecordingHttpServer server = new RecordingHttpServer(InetAddress.getByName("127.0.0.1"), request ->
                new RecordingHttpServer.Reply(200, "text/vtt", vtt));
        try {
            String url = "http://127.0.0.1:" + server.port() + "/captions?fmt=srv3&sig=a%2Bb&lang=en";
            CastStreamServer.Source captions = CastStreamServer.captions(url, "cast");
            assertEquals(vtt.length(), captions.length());
            ByteArrayOutputStream played = new ByteArrayOutputStream();
            captions.write(played, vtt.indexOf("Hello"), 5);
            assertArrayEquals("Hello".getBytes(StandardCharsets.UTF_8), played.toByteArray());
            assertEquals(1, server.requests().size());
            assertEquals("/captions?sig=a%2Bb&lang=en&fmt=vtt", server.requests().get(0).target);
        } finally {
            server.stop();
        }
    }

    @Test
    public void manifestUsesOneSupportedVideoFamilyAndDoesNotMistakeAv1LevelForHdr()
            throws CastStreams.NoStreamsException {
        PlayerResponse response = response(
                video(137, "avc1.640028", 1080), video(248, "vp9", 1080), video(400, "av01.0.10M.08", 1440),
                video(401, "av01.0.12M.10", 2160), audio(140, "en.4", true));
        CastStreams streams = CastStreams.fromResponse("video-id", "cast", response, false);
        String av1 = streams.dashManifest(2160, CastCodecs.AV1);
        assertTrue(av1.contains("<BaseURL>stream/400</BaseURL>"));
        assertTrue(av1.contains("<BaseURL>stream/140</BaseURL>"));
        assertFalse(av1.contains("<BaseURL>stream/401</BaseURL>"));
        assertFalse(av1.contains("<BaseURL>stream/248</BaseURL>"));
        assertFalse(av1.contains("<BaseURL>stream/137</BaseURL>"));
        assertTrue(streams.dashManifest(1080, CastCodecs.VP9).contains("<BaseURL>stream/137</BaseURL>"));
        assertTrue(streams.progressiveCandidates(720).isEmpty());
    }

    @Test
    public void defaultAndOriginalSelectTheCorrectAudioEvenWithDuplicateItags()
            throws CastStreams.NoStreamsException {
        PlayerResponse response = response(video(137, "avc1.640028", 1080), audio(140, "en.4", false),
                audio(140, "de.3", true));
        CastStreams defaults = CastStreams.fromResponse("video-id", "cast", response, false);
        CastStreams original = CastStreams.fromResponse("video-id", "cast", response, true);
        assertEquals("https://example.test/de.3", defaults.progressiveCandidates(1080).get(0).audio().url);
        assertEquals("https://example.test/en.4", original.progressiveCandidates(1080).get(0).audio().url);
    }

    @Test
    public void rejectedVideoCodecOrQualityCannotProduceAnAudioOnlyManifest() throws CastStreams.NoStreamsException {
        PlayerResponse response = response(video(248, "vp9", 1080), audio(140, "en.4", true));
        CastStreams streams = CastStreams.fromResponse("video-id", "cast", response, false);

        assertFalse(streams.supportsDash(1080, CastCodecs.H264));
        assertFalse(streams.supportsDash(720, CastCodecs.VP9));
        assertThrows(IllegalArgumentException.class, () -> streams.dashManifest(1080, CastCodecs.H264));
        assertTrue(streams.dashManifest(1080, CastCodecs.VP9).contains("<BaseURL>stream/248</BaseURL>"));
    }

    @Test
    public void progressiveFallbackTriesLowerRenditionsWithCompatibleAvcAndAac()
            throws CastStreams.NoStreamsException {
        PlayerResponse response = response(
                video(299, "avc1.64002a", 1080).setFps(60),
                video(148, "avc1.6e0028", 1080).setFps(30),
                video(137, "avc1.640028", 1080).setFps(30),
                video(136, "avc1.4d401f", 720).setWidth(1280).setFps(30),
                video(135, "avc1.42c01e", 480).setWidth(854).setFps(30),
                audio(141, "en.4", true).setAudioChannels(6), audio(140, "en.4", true).setAudioChannels(2));
        CastStreams streams = CastStreams.fromResponse("video-id", "cast", response, false);
        List<CastStreams.Progressive> candidates = streams.progressiveCandidates(1080);

        assertEquals(List.of(137, 136, 135), candidates.stream().map(candidate -> candidate.video().itag).toList());
        assertEquals(List.of(140, 140, 140), candidates.stream().map(candidate -> candidate.audio().itag).toList());
        assertEquals(136, streams.progressiveCandidates(720).get(0).video().itag);
    }

    @Test(timeout = 3_000)
    public void captionsRetryAfterHttpFailureAndInvalidWebVtt() throws IOException {
        String vtt = "WEBVTT\n\n00:00.000 --> 00:02.000\nAvailable\n";
        AtomicInteger requests = new AtomicInteger();
        RecordingHttpServer server = new RecordingHttpServer(InetAddress.getByName("127.0.0.1"), request ->
                switch (requests.getAndIncrement()) {
                    case 0 -> new RecordingHttpServer.Reply(503, "text/plain", "Unavailable");
                    case 1 -> new RecordingHttpServer.Reply(200, "text/html", "<html>Try again</html>");
                    default -> new RecordingHttpServer.Reply(200, "text/vtt", vtt);
                });
        try {
            CastStreamServer.Source captions =
                    CastStreamServer.captions("http://127.0.0.1:" + server.port() + "/captions", "cast");
            assertThrows(IOException.class, captions::length);
            assertThrows(IOException.class, captions::length);
            assertEquals(vtt.length(), captions.length());
            ByteArrayOutputStream played = new ByteArrayOutputStream();
            captions.write(played, vtt.indexOf("Available"), 9);
            assertArrayEquals("Available".getBytes(StandardCharsets.UTF_8), played.toByteArray());
            assertEquals(3, requests.get());
        } finally {
            server.stop();
        }
    }

    @Test
    public void exactCaptionTrackWinsOverLanguageFallback() throws CastStreams.NoStreamsException {
        PlayerResponse response = response(video(137, "avc1.640028", 1080), audio(140, "en.4", true))
                .toBuilder().setCaptions(Captions.newBuilder().setPlayerCaptionsTracklistRenderer(
                        CaptionTrackList.newBuilder()
                                .addCaptionTracks(caption("a.en", "en"))
                                .addCaptionTracks(caption(".en", "en")))).build();
        CastStreams streams = CastStreams.fromResponse("video-id", "cast", response, false);
        assertEquals(1, streams.captionsIndex(".en"));
        assertEquals(0, streams.captionsIndex("manual.en"));
        assertEquals(-1, streams.captionsIndex(".fr"));
    }

    @Test
    public void videoWithoutAUsableIndexDoesNotStartAnAudioOnlyCast() {
        Format.Builder video = video(137, "avc1.640028", 1080)
                .setIndexRange(ByteRange.newBuilder().setStart(100).setEnd(1_000));
        PlayerResponse response = response(video, audio(140, "en.4", true));
        assertThrows(CastStreams.NoStreamsException.class,
                () -> CastStreams.fromResponse("video-id", "cast", response, false));
    }

    private static CaptionTrack.Builder caption(String id, String language) {
        return CaptionTrack.newBuilder().setBaseUrl("https://example.test/" + id)
                .setVssId(id).setLanguageCode(language);
    }

    private static PlayerResponse response(Format.Builder... formats) {
        StreamingData.Builder streamingData = StreamingData.newBuilder();
        for (Format.Builder format : formats) streamingData.addAdaptiveFormats(format);
        return PlayerResponse.newBuilder().setStreamingData(streamingData).build();
    }

    private static Format.Builder video(int itag, String codec, int height) {
        return format(itag, "video/mp4; codecs=\"" + codec + "\"", Integer.toString(itag))
                .setQualityLabel(height + "p").setWidth(1920).setHeight(height);
    }

    private static Format.Builder audio(int itag, String language, boolean isDefault) {
        return format(itag, "audio/mp4; codecs=\"mp4a.40.2\"", language).setAudioTrack(
                DownloadAudioTrack.newBuilder().setId(language).setAudioIsDefault(isDefault));
    }

    private static Format.Builder format(int itag, String mimeType, String resource) {
        return Format.newBuilder().setItag(itag).setMimeType(mimeType).setBitrate(48_000)
                .setUrl("https://example.test/" + resource).setContentLength(1_000)
                .setInitRange(ByteRange.newBuilder().setStart(0).setEnd(99))
                .setIndexRange(ByteRange.newBuilder().setStart(100).setEnd(199));
    }
}
