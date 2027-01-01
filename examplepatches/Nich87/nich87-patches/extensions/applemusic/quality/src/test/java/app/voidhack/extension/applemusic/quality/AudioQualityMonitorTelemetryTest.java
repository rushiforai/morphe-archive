package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class AudioQualityMonitorTelemetryTest {

    @Test
    public void gaplessPrefetchDoesNotOverwritePlayingTrackSourceFormatUntilQueueAdvances() {
        AudioQualityMonitor.LiveTelemetryState state = new AudioQualityMonitor.LiveTelemetryState();
        Object sink = new Object();
        Object formatA = new Object(), formatB = new Object();

        assertTrue(state.onCurrentQueueItemChanged(100L, AudioQualityModels.CAP_LOSSLESS));
        assertTrue(state.onExoFormatChanged(
                100L, AudioQualityModels.VARIANT_LOSSLESS, 16, 44_100, 2, 920_000, "audio/alac", "alac", formatA));
        assertTrue(state.onDecoderConfigured(sink, 16, 44_100, 2, formatA, "audio/alac", "alac", false));

        // ExoPlayer prefetches upcoming queue item 200L (24-bit / 96 kHz Hi-Res) before item 100L finishes
        assertEquals(-1L, PlaybackBadge.eventQueue(0L));
        assertEquals(-1L, PlaybackBadge.eventQueue(null));
        assertFalse(state.onExoFormatChanged(
                0L, AudioQualityModels.VARIANT_HI_RES_LOSSLESS, 24, 96_000, 2, 3_200_000, "audio/alac", "alac", formatB));
        assertFalse(state.onExoFormatChanged(
                PlaybackBadge.eventQueue(200L), AudioQualityModels.VARIANT_HI_RES_LOSSLESS,
                24, 96_000, 2, 3_200_000, "audio/alac", "alac", formatB));

        AudioQualityModels.SourceInput whilePlayingA = state.resolveSourceInput(
                AudioQualityModels.VARIANT_UNKNOWN, -1, -1, "", 0, null, null, "Track A", "Artist A");
        assertEquals(AudioQualityModels.VARIANT_LOSSLESS, whilePlayingA.audioVariant);
        assertEquals(16, whilePlayingA.bitDepth);
        assertEquals(44_100, whilePlayingA.sampleRateHz);
        assertEquals(920_000, whilePlayingA.bitrateBps);

        // Queue advances to 200L -> live sheet source immediately reflects Track B's cached format & traits
        assertTrue(state.onCurrentQueueItemChanged(
                200L, AudioQualityModels.CAP_LOSSLESS | AudioQualityModels.CAP_HI_RES_LOSSLESS));
        AudioQualityModels.SourceInput afterAdvanceToB = state.resolveSourceInput(
                AudioQualityModels.VARIANT_UNKNOWN, -1, -1, "", 0, null, null, "Track B", "Artist B");
        assertEquals(AudioQualityModels.VARIANT_HI_RES_LOSSLESS, afterAdvanceToB.audioVariant);
        assertEquals(24, afterAdvanceToB.bitDepth);
        assertEquals(96_000, afterAdvanceToB.sampleRateHz);
        assertEquals(3_200_000, afterAdvanceToB.bitrateBps);
        assertEquals(
                AudioQualityModels.CAP_LOSSLESS | AudioQualityModels.CAP_HI_RES_LOSSLESS,
                afterAdvanceToB.audioCapabilities);
    }

    @Test
    public void outOfOrderOutgoingSinkEosAndTrackReleaseNeverClobberActiveNewerTrack() {
        AudioQualityMonitor.LiveTelemetryState state = new AudioQualityMonitor.LiveTelemetryState();
        Object sinkA = new Object();
        Object trackA = new Object();
        Object sinkB = new Object();
        Object trackB = new Object();

        // Track A starts on sinkA (16-bit / 44.1 kHz)
        state.onCurrentQueueItemChanged(10L, AudioQualityModels.CAP_LOSSLESS);
        state.onDecoderConfigured(sinkA, 16, 44_100, 2, new Object(), "audio/alac", "alac", true);
        state.onSinkConfigureInput(sinkA, AudioQualityModels.ENCODING_PCM_16BIT, 2, 44_100);
        state.onAudioTrackInitialized(
                sinkA, trackA, true, 44_100, 44_100, AudioQualityModels.ENCODING_PCM_16BIT, 0xC);

        // Track B starts on sinkB (24-bit / 96 kHz, Sound Check off) BEFORE sinkA/trackA is released
        state.onCurrentQueueItemChanged(20L, AudioQualityModels.CAP_HI_RES_LOSSLESS);
        state.onDecoderConfigured(sinkB, 24, 96_000, 2, new Object(), "audio/alac", "alac", false);
        state.onSinkConfigureInput(sinkB, AudioQualityModels.EXO_ENCODING_PCM_24BIT, 2, 96_000);
        state.onAudioTrackInitialized(
                sinkB, trackB, true, 96_000, 96_000, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, 0xC);

        // Outgoing sinkA hits SVAudioRendererV2:357 EOS initializeAudioSink, then flushes/resets trackA
        assertFalse(state.onDecoderConfigured(sinkA, 16, 44_100, 2, new Object(), "audio/alac", "alac", true));
        assertFalse(state.onSinkConfigureInput(sinkA, AudioQualityModels.ENCODING_PCM_16BIT, 2, 44_100));
        assertFalse(state.onAudioTrackReleased(sinkA, trackA));
        assertFalse(state.onSinkReset(sinkA));

        // Active snapshot must still reflect sinkB's 24-bit / 96 kHz bit-perfect configuration
        AudioQualityMonitor.SinkTelemetry activeSnap = state.copyActiveSinkSnapshot(null);
        assertTrue(activeSnap.trackConfigValid);
        assertEquals(96_000, activeSnap.trackConfigOutputSampleRate);
        assertEquals(AudioQualityModels.ENCODING_PCM_24BIT_PACKED, activeSnap.trackConfigOutputEncoding);
        assertEquals(96_000, activeSnap.activeInputSampleRate);
        assertFalse(activeSnap.decoderSoundCheckEnabled);
        assertEquals(24, state.resolveSourceBitDepth(null, 0));

        // Releasing active trackB clears active track state
        assertTrue(state.onAudioTrackReleased(sinkB, trackB));
        assertFalse(state.copyActiveSinkSnapshot(null).trackConfigValid);
    }

    @Test
    public void resetInvalidatesOnlyTheActiveTrackAndFlushDoesNotRecreateItsSink() {
        var state = new AudioQualityMonitor.LiveTelemetryState();
        Object sink = new Object(), track = new Object(), other = new Object();
        state.onAudioTrackInitialized(sink, track, true, 44_100, 44_100, AudioQualityModels.ENCODING_PCM_16BIT, 12);
        state.onSinkConfigureInput(other, AudioQualityModels.ENCODING_PCM_16BIT, 2, 48_000);
        assertFalse(state.onSinkReset(other));
        assertTrue(state.copyActiveSinkSnapshot(null).trackConfigValid);

        assertTrue(state.onSinkReset(sink));
        assertFalse(state.copyActiveSinkSnapshot(null).trackConfigValid);
        assertFalse(state.onAudioTrackReleased(sink, track));

        // A lookup for a removed sink must fall through to the newly configured sink.
        state.onSinkConfigureInput(other, AudioQualityModels.ENCODING_PCM_16BIT, 2, 48_000);
        assertEquals(48_000, state.copyActiveSinkSnapshot(sink).activeInputSampleRate);
    }

    @Test
    public void bufferingBadgeCannotSupplyOrReplaceASessionFormat() {
        var empty = new PlaybackBadge(42L, "track", -1, -1, -1, null, false);
        var aac = new PlaybackBadge(42L, "track", 1, -1, 44_100, "audio/mp4a-latm", false);
        assertFalse(empty.resolve(null, null, null, true).hasFormat());
        assertFalse(empty.resolve(aac, null, null, true).hasFormat());
        assertFalse(new PlaybackBadge(42L, "track", -1, 16, -1, "", false).hasFormat());
        assertTrue(empty.resolve(null, aac, null, true).hasFormat());
        assertTrue(new PlaybackBadge(42L, "track", 0, -1, -1, null, false).hasFormat());
        assertTrue(new PlaybackBadge(42L, "track", -1, -1, 44_100, null, false).hasFormat());
        assertTrue(new PlaybackBadge(42L, "track", -1, -1, -1, "audio/alac", false).hasFormat());
    }

    @Test
    public void hlsAlacHiResUpgradeDownloadedAlacFallbackAndLossyAacZeroBitDepth() {
        AudioQualityMonitor.LiveTelemetryState state = new AudioQualityMonitor.LiveTelemetryState();
        Object sink = new Object();

        // 1. HLS ALAC Format omits sampleRate (-1) -> getTrackVariant reports LOSSLESS (2), decoder has 96 kHz
        state.onCurrentQueueItemChanged(1L, AudioQualityModels.CAP_HI_RES_LOSSLESS);
        Object hls = new Object();
        state.onExoFormatChanged(1L, AudioQualityModels.VARIANT_LOSSLESS, -1, -1, 2, -1, "audio/alac", "alac", hls);
        state.onDecoderConfigured(sink, 24, 96_000, 2, hls, "audio/alac", "alac", false);
        AudioQualityModels.SourceInput hlsHiRes = state.resolveSourceInput(
                AudioQualityModels.VARIANT_UNKNOWN, -1, -1, "", 0, null, null, "", "");
        assertEquals(AudioQualityModels.VARIANT_HI_RES_LOSSLESS, hlsHiRes.audioVariant);
        assertEquals(24, hlsHiRes.bitDepth);
        assertEquals(96_000, hlsHiRes.sampleRateHz);

        // 2. Downloaded lossless track where container Format initially reported mp4a while decoder outputs ALAC
        state.onCurrentQueueItemChanged(2L, AudioQualityModels.CAP_LOSSLESS);
        Object download = new Object();
        state.onExoFormatChanged(
                2L, AudioQualityModels.VARIANT_HIGH_EFFICIENCY, -1, 48_000, 2, -1, "audio/mp4a-latm", "mp4a.40.2", download);
        state.onDecoderConfigured(sink, 24, 48_000, 2, download, "audio/alac", "alac", false);
        AudioQualityModels.SourceInput downloadedAlac = state.resolveSourceInput(
                AudioQualityModels.VARIANT_UNKNOWN, -1, -1, "", 0, null, null, "", "");
        assertEquals(AudioQualityModels.VARIANT_LOSSLESS, downloadedAlac.audioVariant);
        assertEquals(24, downloadedAlac.bitDepth);
        assertEquals(48_000, downloadedAlac.sampleRateHz);

        // 3. Genuine AAC stream keeps bitDepth == -1 even when decoder outputs 16-bit PCM to sink
        state.onCurrentQueueItemChanged(3L, 0);
        Object aac = new Object();
        state.onExoFormatChanged(
                3L, AudioQualityModels.VARIANT_HIGH_QUALITY, -1, 44_100, 2, 256_000, "audio/mp4a-latm", "mp4a.40.2", aac);
        state.onDecoderConfigured(sink, 16, 44_100, 2, aac, "audio/mp4a-latm", "mp4a.40.2", false);
        AudioQualityModels.SourceInput lossyAac = state.resolveSourceInput(
                AudioQualityModels.VARIANT_UNKNOWN, -1, -1, "", 0, null, null, "", "");
        assertEquals(AudioQualityModels.VARIANT_HIGH_QUALITY, lossyAac.audioVariant);
        assertEquals(-1, lossyAac.bitDepth);
        assertEquals(44_100, lossyAac.sampleRateHz);
        assertEquals(-1, state.resolveSourceInput(AudioQualityModels.VARIANT_HIGH_QUALITY, 16, 44_100,
                "audio/mp4a-latm", 0, null, null, "", "").bitDepth);
    }

    @Test
    public void releasedAudioTrackConfigDoesNotPoisonSubsequentUsbDirectSnapshot() {
        AudioQualityMonitor.LiveTelemetryState state = new AudioQualityMonitor.LiveTelemetryState();
        Object sink = new Object();
        Object oldTrack = new Object();

        // Standard AudioTrack played at 44.1 kHz, then user enables USB Direct and plays 96 kHz without AudioTrack
        state.onSinkConfigureInput(sink, AudioQualityModels.ENCODING_PCM_16BIT, 2, 44_100);
        state.onAudioTrackInitialized(
                sink, oldTrack, true, 44_100, 44_100, AudioQualityModels.ENCODING_PCM_16BIT, 0xC);
        assertTrue(state.onAudioTrackReleased(sink, oldTrack));

        state.onSinkConfigureInput(sink, AudioQualityModels.EXO_ENCODING_PCM_24BIT, 2, 96_000);
        AudioQualityMonitor.SinkTelemetry usbDirectSnap = state.copyActiveSinkSnapshot(sink);
        assertFalse(usbDirectSnap.trackConfigValid);
        assertEquals(0, usbDirectSnap.trackConfigInputSampleRate);
        assertEquals(96_000, usbDirectSnap.activeInputSampleRate);
        assertEquals(24, state.resolveSourceBitDepth(sink, 0));
    }

    @Test
    public void configuringSinkPicksItsOwn16BitProfileWhile24BitTrackIsStillLive() {
        var state = new AudioQualityMonitor.LiveTelemetryState();
        Object a = new Object(), b = new Object(), track = new Object();
        state.onSinkConfigureInput(a, AudioQualityModels.EXO_ENCODING_PCM_24BIT, 2, 96_000);
        state.onAudioTrackInitialized(a, track, true, 96_000, 96_000, AudioQualityModels.ENCODING_PCM_FLOAT, 12);
        state.onSinkConfigureInput(b, AudioQualityModels.ENCODING_PCM_16BIT, 2, 44_100);
        assertEquals(24, state.resolveSourceBitDepth(a, 0));
        int bits = state.resolveSourceBitDepth(b, AudioQualityModels.ENCODING_PCM_FLOAT);
        assertEquals(16, bits);
        var profile = new AudioQualityModels.UsbMixerOption(true, AudioQualityModels.ENCODING_PCM_16BIT, 44_100, 12);
        assertNotNull(AudioQualityModels.selectBestUsbMixerOption(Collections.singletonList(profile),
                44_100, 12, bits, AudioQualityModels.ENCODING_PCM_16BIT, true));
    }

    @Test
    public void resetOfOutgoingAlacCannotContaminateIncomingAacBeforeTrackInitialization() {
        var state = new AudioQualityMonitor.LiveTelemetryState();
        Object a = new Object(), b = new Object(), track = new Object();
        Object alac = new Object(), aac = new Object();
        state.onCurrentQueueItemChanged(1L, AudioQualityModels.CAP_HI_RES_LOSSLESS);
        state.onExoFormatChanged(1L, 3, 24, 96_000, 2, 3_000_000, "audio/alac", "alac", alac);
        state.onDecoderConfigured(a, 24, 96_000, 2, alac, "audio/alac", "alac", true);
        state.onAudioTrackInitialized(a, track, true, 96_000, 96_000, AudioQualityModels.ENCODING_PCM_FLOAT, 12);
        state.onExoFormatChanged(2L, 1, -1, 44_100, 2, 256_000, "audio/mp4a-latm", "mp4a", aac);
        state.onDecoderConfigured(b, 16, 44_100, 2, aac, "audio/mp4a-latm", "mp4a", false);
        state.onSinkConfigureInput(b, AudioQualityModels.ENCODING_PCM_16BIT, 2, 44_100);
        assertTrue(state.onSinkReset(a));
        state.onCurrentQueueItemChanged(2L, 0);
        assertFalse(state.copyActiveSinkSnapshot(null).decoderSoundCheckEnabled);
        assertAac(state.resolveSourceInput(-1, -1, -1, "", 0, null, null, "", ""));
    }

    @Test
    public void newAacFormatRejectsOldAlacDecoderAndBadgeForTheSameQueue() {
        var state = new AudioQualityMonitor.LiveTelemetryState();
        Object sink = new Object(), old = new Object();
        state.onCurrentQueueItemChanged(42L, AudioQualityModels.CAP_HI_RES_LOSSLESS);
        state.onExoFormatChanged(42L, 3, 24, 96_000, 2, 3_000_000, "audio/alac", "alac", old);
        state.onDecoderConfigured(sink, 24, 96_000, 2, old, "audio/alac", "alac", false);
        PlaybackBadge badge = new PlaybackBadge(42L, "track", 3, 24, 96_000, "audio/alac", false);
        state.onExoFormatChanged(42L, 1, 16, 44_100, 2, 256_000, "audio/mp4a-latm", "mp4a", new Object());
        assertAac(state.resolveSourceInput(-1, -1, -1, "", 0, badge, null, "", ""));
    }

    private static void assertAac(AudioQualityModels.SourceInput input) {
        assertEquals(AudioQualityModels.VARIANT_HIGH_QUALITY, input.audioVariant);
        assertEquals("AAC", AudioQualityModels.normalizeCodecLabel(input.codec));
        assertEquals(-1, input.bitDepth);
        assertEquals(44_100, input.sampleRateHz);
        assertEquals(256_000, input.bitrateBps);
    }

    @Test
    public void invalidationWinsOverOldRouteQueriesEvenWhenCacheWasEmpty() {
        var cache = new AudioQualityMonitor.CrossFadeRouteCache();
        var stale = new AudioQualityMonitor.CrossFadeRouteState(false, true, true, true, 100L);
        var initial = cache.get();
        cache.invalidate();
        var invalid = cache.get();
        assertSame(invalid, cache.publish(initial, stale));
        cache.invalidate();
        var fresh = new AudioQualityMonitor.CrossFadeRouteState(false, false, false, false, 110L);
        assertSame(fresh, cache.publish(cache.get(), fresh));
        assertSame(fresh, cache.publish(invalid, stale));
        assertSame(fresh, cache.get());
    }
}
