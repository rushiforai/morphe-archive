package io.github.nekoouo.extension.netflix.dualsubs;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class SubtitleDownloaderTest {

    @Test
    public void fallsBackAcrossNetworkErrorEmptyPayloadAndZeroCueProfile() {
        final SubtitleDownloader dl = new SubtitleDownloader();
        final int gen = dl.nextGeneration();
        final List<String> tried = new ArrayList<String>();
        final String[] successProfile = {null};
        final SubtitleTimeline[] successTimeline = {null};
        final String[] error = {null};

        List<TrackSelector.DownloadCandidate> candidates = Arrays.asList(
                new TrackSelector.DownloadCandidate(TrackSelector.PROFILE_WEBVTT, "https://cdn1.example.com/fail.vtt"),
                new TrackSelector.DownloadCandidate(TrackSelector.PROFILE_WEBVTT, "https://cdn2.example.com/empty.vtt"),
                new TrackSelector.DownloadCandidate(TrackSelector.PROFILE_IMSC, "https://cdn1.example.com/zero.ttml"),
                new TrackSelector.DownloadCandidate(TrackSelector.PROFILE_DFXP, "https://cdn1.example.com/good.dfxp")
        );

        dl.downloadCandidatesSync(gen, candidates, new SubtitleDownloader.Fetcher() {
            @Override
            public String fetch(String url, int g) throws IOException {
                tried.add(url);
                if (url.contains("fail.vtt")) {
                    throw new IOException("HTTP 503");
                }
                if (url.contains("empty.vtt")) {
                    return "";
                }
                if (url.contains("zero.ttml")) {
                    return "<tt><body><div></div></body></tt>";
                }
                return "WEBVTT\n\n00:00:01.000 --> 00:00:03.000\nFallback works\n";
            }
        }, new SubtitleDownloader.Callback() {
            @Override
            public void onSuccess(int cbGen, String profile, SubtitleTimeline timeline) {
                successProfile[0] = profile;
                successTimeline[0] = timeline;
            }

            @Override
            public void onError(int cbGen, String reason) {
                error[0] = reason;
            }
        });

        assertEquals(4, tried.size());
        assertNull(error[0]);
        assertEquals(TrackSelector.PROFILE_DFXP, successProfile[0]);
        assertNotNull(successTimeline[0]);
        assertEquals("Fallback works", successTimeline[0].getTextAt(1500L));
    }

    @Test
    public void reportsErrorOnlyWhenAllCandidatesFail() {
        SubtitleDownloader dl = new SubtitleDownloader();
        int gen = dl.nextGeneration();
        final String[] error = {null};
        final boolean[] succeeded = {false};

        List<TrackSelector.DownloadCandidate> candidates = Arrays.asList(
                new TrackSelector.DownloadCandidate(TrackSelector.PROFILE_WEBVTT, "https://cdn1.example.com/a.vtt"),
                new TrackSelector.DownloadCandidate(TrackSelector.PROFILE_DFXP, "https://cdn2.example.com/b.dfxp")
        );

        dl.downloadCandidatesSync(gen, candidates, new SubtitleDownloader.Fetcher() {
            @Override
            public String fetch(String url, int g) throws IOException {
                throw new IOException("timeout " + url);
            }
        }, new SubtitleDownloader.Callback() {
            @Override
            public void onSuccess(int cbGen, String profile, SubtitleTimeline timeline) {
                succeeded[0] = true;
            }

            @Override
            public void onError(int cbGen, String reason) {
                error[0] = reason;
            }
        });

        assertEquals(false, succeeded[0]);
        assertEquals("timeout https://cdn2.example.com/b.dfxp", error[0]);
    }
}
