/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.StreamingData;

public class VideoSearchReportTest {
    @Test public void sabrOnlyAndExplicitlyEmptyResponsesDoNotFailPlaylistDownloads() {
        PlayerResponse response = PlayerResponse.newBuilder().setStreamingData(StreamingData.newBuilder()
                .setServerAbrStreamingUrl("https://abr.example/videoplayback")
                .addAdaptiveFormats(Format.newBuilder().setItag(396))).build();
        VideoSearchReport report = new VideoSearchReport();
        report.declined("music", VideoCopyLogic.emptyReason(response, VideoDownloadQuality.MEDIUM));
        report.streamMissing("vr", "no adaptive formats");

        assertTrue(report.definitelyUnavailable());
        assertTrue(report.reason().contains("SABR only"));
        assertTrue(report.reason().contains("vr: no adaptive formats"));
    }

    @Test public void aTimeoutEvenAlongsideDefiniteDeclinesKeepsTheVideoRetryable() {
        VideoSearchReport report = new VideoSearchReport();
        report.streamMissing("vr", "timeout");
        report.streamMissing("music", "no streamingData");

        assertFalse(report.definitelyUnavailable());
    }

    @Test public void aClientOfferingStreamsThatCannotBeSavedIsNotAnAudioOnlyResult() {
        VideoSearchReport report = new VideoSearchReport();
        report.offered("vr");
        report.declined("music", "no adaptive formats with a direct URL");

        assertFalse(report.definitelyUnavailable());
    }
}
