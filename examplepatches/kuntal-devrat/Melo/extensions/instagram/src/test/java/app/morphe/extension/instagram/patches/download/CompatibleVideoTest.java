package app.morphe.extension.instagram.patches.download;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.media.MediaFormat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

import app.morphe.extension.crimera.legacydownloader.MediaType;
import app.morphe.extension.instagram.entity.DashVideoData;
import app.morphe.extension.instagram.entity.VideoResolution;
import app.morphe.extension.instagram.entity.VideoVariant;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class CompatibleVideoTest {

    @Test
    public void detectsHdrCodecsAccurately() {
        assertFalse(DashVideoData.isHdrCodecs("avc1.4d401f"));
        assertFalse(DashVideoData.isHdrCodecs("av01.0.08M.08.0.110.01.01.01.0"));
        assertTrue(DashVideoData.isHdrCodecs("av01.0.08M.10.0.110.09.16.09.0")); // 10-bit PQ
        assertTrue(DashVideoData.isHdrCodecs("av01.0.08M.08.0.110.09.18.09.0")); // HLG
        assertFalse(DashVideoData.isHdrCodecs("vp09.00.31.08.01.01.01.01.00"));
        assertTrue(DashVideoData.isHdrCodecs("vp09.02.31.10.01.09.16.09.00")); // 10-bit PQ
        assertFalse(DashVideoData.isHdrCodecs("hvc1.1.6.L120.90")); // Main 8-bit
        assertTrue(DashVideoData.isHdrCodecs("hvc1.2.4.L120.90")); // Main 10
        assertTrue(DashVideoData.isHdrCodecs("hev1.2.4.L120.90"));
    }

    @Test
    public void dashParsePreservesUrlWhenHdrPropertyFollowsBaseUrl() throws Exception {
        String manifest = "<MPD><Period><AdaptationSet mimeType=\"video/mp4\" codecs=\"av01.0.08M.08\">"
                + "<Representation width=\"1080\" height=\"1920\" bandwidth=\"3000000\">"
                + "<BaseURL>https://example.com/hdr_video.mp4</BaseURL>"
                + "<SupplementalProperty schemeIdUri=\"urn:mpeg:mpegB:cicp:TransferCharacteristics\" value=\"16\"/>"
                + "</Representation></AdaptationSet></Period></MPD>";
        List<DashVideoData> parsed = DashVideoData.parse(manifest);
        assertEquals(1, parsed.size());
        assertEquals("https://example.com/hdr_video.mp4", parsed.get(0).getUrl());
        assertTrue(parsed.get(0).isHdr());
    }

    @Test
    public void compatibleRankingPrefersSdrH264AacOverAv1Vp9AndHdr() throws Exception {
        VideoVariant av1 = stub("AV1", "audio/mp4a-latm", false, 3_000_000);
        VideoVariant vp9 = stub("VP9", "audio/mp4a-latm", false, 4_000_000);
        VideoVariant hdrH264 = stub("H.264", "audio/mp4a-latm", true, 5_000_000);
        VideoVariant h264Opus = stub("H.264", "audio/opus", false, 4_500_000);
        VideoVariant h264Aac = stub("H.264", "audio/mp4a-latm", false, 2_500_000);

        List<VideoResolution> grouped = VideoResolution.group(
                Arrays.asList(av1, vp9, hdrH264, h264Opus, h264Aac));
        assertEquals(1, grouped.size());

        List<List<VideoVariant>> tiers = grouped.get(0).qualityTiers(false, true);
        assertEquals(h264Aac, tiers.get(0).get(0));
        assertEquals(h264Opus, tiers.get(1).get(0));
        assertEquals(vp9, tiers.get(2).get(0));
        assertEquals(av1, tiers.get(3).get(0));
        assertEquals(hdrH264, tiers.get(4).get(0));
    }

    @Test
    public void rankedCompatibleOrderBeatsCachedAv1() {
        app.morphe.extension.crimera.legacydownloader.DownloadRequest req =
                new app.morphe.extension.crimera.legacydownloader.DownloadRequest("https://example.com/av1.mp4", null, "v.mp4");
        app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source h264 =
                new app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source("https://example.com/h264.mp4", null);
        app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source av1 =
                new app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source("https://example.com/av1.mp4", null);
        // Only AV1 is cached locally; H.264 must still come first because of explicit rank.
        req.localSource = url -> url.contains("av1") ? new java.io.ByteArrayInputStream(new byte[]{1}) : null;
        req.addQualitySource(h264, 0);
        req.addQualitySource(av1, 1);

        List<app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source> ordered = req.sourcesByNetworkCost();
        assertEquals(h264, ordered.get(0));
        assertEquals(av1, ordered.get(1));
    }

    @Test
    public void convertsSourceAppliesOnlyToTaggedSource() {
        app.morphe.extension.crimera.legacydownloader.DownloadRequest req =
                new app.morphe.extension.crimera.legacydownloader.DownloadRequest("https://example.com/av1.mp4", null, "v.mp4");
        app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source av1 =
                new app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source("https://example.com/av1.mp4", null);
        app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source h264 =
                new app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source("https://example.com/h264.mp4", null);
        assertFalse(req.convertsSource(av1));
        req.videoConverter = new app.morphe.extension.crimera.legacydownloader.DownloadRequest.VideoConverter() {
            @Override
            public boolean appliesTo(app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source source) {
                return av1.equals(source);
            }

            @Override
            public java.io.File convert(app.morphe.extension.crimera.legacydownloader.DownloadRequest.Source source,
                                        java.io.File video,
                                        java.util.List<java.io.File> cacheFiles) {
                return video;
            }
        };
        assertTrue(req.convertsSource(av1));
        assertFalse(req.convertsSource(h264));
    }

    @Test
    public void videoConvertHelpersMatchExpectedLimits() {
        assertTrue(VideoConvert.needsConversion("vp09.00.31.08"));
        assertTrue(VideoConvert.needsConversion("av01.0.08M.08"));
        assertFalse(VideoConvert.needsConversion("avc1.4d401f"));

        assertEquals(VideoConvert.MIN_BITRATE, VideoConvert.bitrate(500_000, 720, 1280, 30));
        assertEquals(6_000_000, VideoConvert.bitrate(3_000_000, 1080, 1920, 30));
        assertEquals(VideoConvert.MAX_BITRATE, VideoConvert.bitrate(10_000_000, 1080, 1920, 60));
        assertEquals(4_000L, VideoConvert.achievedKbps(500_000, 0, 1_000_000));

        MediaFormat ok = MediaFormat.createVideoFormat("video/av01", 1080, 1920);
        ok.setLong(MediaFormat.KEY_DURATION, 30_000_000L);
        assertNull(VideoConvert.refusal(ok, false, true));

        MediaFormat tooLong = MediaFormat.createVideoFormat("video/av01", 1080, 1920);
        tooLong.setLong(MediaFormat.KEY_DURATION, VideoConvert.MAX_LENGTH_US + 1_000_000L);
        assertNotNull(VideoConvert.refusal(tooLong, false, true));

        MediaFormat hdrFormat = MediaFormat.createVideoFormat("video/av01", 1080, 1920);
        hdrFormat.setLong(MediaFormat.KEY_DURATION, 10_000_000L);
        hdrFormat.setInteger(MediaFormat.KEY_COLOR_TRANSFER, MediaFormat.COLOR_TRANSFER_ST2084);
        assertNotNull(VideoConvert.refusal(hdrFormat, true, false));
        assertNull(VideoConvert.refusal(hdrFormat, true, true));

        MediaFormat enc = VideoConvert.encoderFormat(1080, 1920, 5_000_000, -1, 30);
        assertEquals(MediaFormat.COLOR_STANDARD_BT709, enc.getInteger(MediaFormat.KEY_COLOR_STANDARD));
        assertEquals(MediaFormat.COLOR_RANGE_LIMITED, enc.getInteger(MediaFormat.KEY_COLOR_RANGE));
        assertEquals(MediaFormat.COLOR_TRANSFER_SDR_VIDEO, enc.getInteger(MediaFormat.KEY_COLOR_TRANSFER));
    }

    private static VideoVariant stub(String codec, String audioCodec, boolean hdr, int bitrate) {
        return new VideoVariant() {
            @Override public String getVideoCodec() { return codec; }
            @Override public String getAudioCodec() { return audioCodec; }
            @Override public String getAudioUrl() { return "https://example.com/a.mp4"; }
            @Override public boolean isHdr() { return hdr; }
            @Override public int getBitrate() { return bitrate; }
            @Override public Integer getWidth() { return 1080; }
            @Override public Integer getHeight() { return 1920; }
            @Override public String getUrl() { return "https://example.com/v_" + codec + "_" + hdr + ".mp4"; }
            @Override public String getLabel() { return "1080p"; }
            @Override public String getVariantTag() { return "1080p"; }
            @Override public int shortSide() { return 1080; }
            @Override public MediaType getMediaType() { return MediaType.VIDEO; }
        };
    }
}
