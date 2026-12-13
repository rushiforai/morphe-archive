/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.netflix;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NetflixSubtitleTranscriptTest {

    public static final class FakeNativeCue {
        public CharSequence text;

        public FakeNativeCue(CharSequence text) {
            this.text = text;
        }
    }

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
        NetflixSubtitleCleaner.resetForTest();
        NetflixSubtitleTranscript.clearSession();
        NetflixPlayerToolbox.resetForTest();
    }

    @Test
    public void captureSettingDefaultsFalseAndRoundTripsViaExportKeys() {
        assertFalse(NetflixSettings.isCaptureSubtitleTranscript());
        NetflixSettings.setCaptureSubtitleTranscript(true);
        assertTrue(NetflixSettings.isCaptureSubtitleTranscript());
        assertTrue(NetflixSettings.isExportableKey(NetflixSettings.KEY_CAPTURE_SUBTITLE_TRANSCRIPT));
    }

    @Test
    public void filterNativeCuesCapturesWithoutMutatingWhenStripSdhIsOff() {
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
        NetflixSettings.setStripSdhSubtitles(false);
        NetflixSettings.setCaptureSubtitleTranscript(true);

        NetflixPlayerToolbox.onPlaybackPositionMs(12_000L);
        FakeNativeCue cue = new FakeNativeCue("[dramatic music] Hello world!");
        List<Object> input = new ArrayList<>();
        input.add(cue);

        List<?> out = NetflixSubtitleCleaner.filterNativeCues(null, input);
        assertEquals(1, out.size());
        assertEquals("[dramatic music] Hello world!", cue.text.toString());
        assertEquals(1, NetflixSubtitleTranscript.getCapturedCount());

        NetflixPlayerToolbox.onPlaybackPositionMs(14_500L);
        NetflixSubtitleCleaner.filterNativeCues(null, Collections.emptyList());

        List<NetflixSubtitleTranscript.CapturedCue> snap = NetflixSubtitleTranscript.getSnapshot();
        assertEquals(1, snap.size());
        assertEquals(12_000L, snap.get(0).startMs);
        assertEquals(14_500L, snap.get(0).endMs);
        assertEquals("[dramatic music] Hello world!", snap.get(0).text);
    }

    @Test
    public void filterNativeCuesCapturesCleanedDialogueWhenStripSdhIsOn() {
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
        NetflixSettings.setStripSdhSubtitles(true);
        NetflixSettings.setCaptureSubtitleTranscript(true);

        NetflixPlayerToolbox.onPlaybackPositionMs(5_000L);
        List<Object> input = new ArrayList<>();
        input.add(new FakeNativeCue("[thunder]"));
        input.add(new FakeNativeCue("ALEX: Stay right there!"));

        List<?> out = NetflixSubtitleCleaner.filterNativeCues(null, input);
        assertEquals(1, out.size());
        List<NetflixSubtitleTranscript.CapturedCue> snap = NetflixSubtitleTranscript.getSnapshot();
        assertEquals(1, snap.size());
        assertEquals("Stay right there!", snap.get(0).text);
    }

    @Test
    public void deduplicatesRedrawsAndResolvesOverlapsChronologically() {
        NetflixSubtitleTranscript.recordNativeCue(10_000L, "Second line");
        NetflixSubtitleTranscript.recordNativeCue(10_400L, "Second line"); // duplicate redraw
        NetflixSubtitleTranscript.recordNativeCue(4_000L, "First line");   // seeked backward
        NetflixSubtitleTranscript.recordNativeCue(5_200L, "Overlap line"); // overlaps First line's default 3s end

        List<NetflixSubtitleTranscript.CapturedCue> snap = NetflixSubtitleTranscript.getSnapshot();
        assertEquals(3, snap.size());
        assertEquals("First line", snap.get(0).text);
        assertEquals(4_000L, snap.get(0).startMs);
        assertEquals(5_200L, snap.get(0).endMs);
        assertEquals("Overlap line", snap.get(1).text);
        assertEquals("Second line", snap.get(2).text);
    }

    @Test
    public void exportsValidSrtVttTxtAndAnkiCsvAndRoundTripsThroughExternalParser() {
        NetflixSubtitleTranscript.recordNativeCue(1_500L, "Line one\nwith wrap");
        NetflixSubtitleTranscript.onNativeCuesCleared(3_800L);
        NetflixSubtitleTranscript.recordNativeCue(65_250L, "He said \"hello\", quietly.");
        NetflixSubtitleTranscript.onNativeCuesCleared(68_000L);

        List<NetflixSubtitleTranscript.CapturedCue> snap = NetflixSubtitleTranscript.getSnapshot();

        String srt = NetflixSubtitleTranscript.exportSrt(snap);
        assertTrue(srt.contains("1\n00:00:01,500 --> 00:00:03,800\nLine one\nwith wrap\n"));
        assertTrue(srt.contains("2\n00:01:05,250 --> 00:01:08,000\nHe said \"hello\", quietly.\n"));
        List<NetflixExternalSubtitles.Cue> parsedSrt = NetflixExternalSubtitles.parse(srt);
        assertEquals(2, parsedSrt.size());
        assertEquals(1_500L, parsedSrt.get(0).startMs);
        assertEquals(3_800L, parsedSrt.get(0).endMs);

        String vtt = NetflixSubtitleTranscript.exportVtt(snap);
        assertTrue(vtt.startsWith("WEBVTT\n\n"));
        assertTrue(vtt.contains("00:00:01.500 --> 00:00:03.800\n"));
        List<NetflixExternalSubtitles.Cue> parsedVtt = NetflixExternalSubtitles.parse(vtt);
        assertEquals(2, parsedVtt.size());

        String txt = NetflixSubtitleTranscript.exportPlainText(snap);
        assertTrue(txt.contains("[00:01] Line one with wrap\n"));
        assertTrue(txt.contains("[01:05] He said \"hello\", quietly.\n"));

        String csv = NetflixSubtitleTranscript.exportAnkiCsv(snap, "Stranger Things");
        assertTrue(csv.startsWith("Front,Back,Show,Timestamp\n"));
        assertTrue(csv.contains("\"He said \"\"hello\"\", quietly.\",\"\",\"Stranger Things\",\"01:05\"\n"));
    }
}
