/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class RAllVideoAudioTest {
    private static final String BASE = "https://v.redd.it/abc123/";

    @Test
    public void baseFromAnyVRedditUrl() {
        assertEquals(BASE, RAllVideoAudio.base("https://v.redd.it/abc123/DASH_720.mp4?source=fallback"));
        assertEquals(BASE, RAllVideoAudio.base("https://v.redd.it/abc123/HLSPlaylist.m3u8?a=1&f=sd"));
        assertNull(RAllVideoAudio.base("https://i.imgur.com/x.mp4"));
        assertNull(RAllVideoAudio.base(null));
    }

    @Test
    public void picksBestAudioFromManifest() {
        String mpd = "<?xml version=\"1.0\"?><MPD><Period>"
            + "<AdaptationSet segmentAlignment=\"true\" contentType=\"video\">"
            + "<Representation id=\"VIDEO-1\" mimeType=\"video/mp4\" bandwidth=\"2000000\">"
            + "<BaseURL>DASH_720.mp4</BaseURL></Representation></AdaptationSet>"
            + "<AdaptationSet contentType=\"audio\" lang=\"en\">"
            + "<Representation id=\"AUDIO-1\" mimeType=\"audio/mp4\" bandwidth=\"64000\">"
            + "<AudioChannelConfiguration value=\"2\"/><BaseURL>DASH_AUDIO_64.mp4</BaseURL></Representation>"
            + "<Representation id=\"AUDIO-2\" mimeType=\"audio/mp4\" bandwidth=\"129000\">"
            + "<BaseURL>DASH_AUDIO_128.mp4</BaseURL></Representation>"
            + "</AdaptationSet></Period></MPD>";
        assertEquals(BASE + "DASH_AUDIO_128.mp4", RAllVideoAudio.fromManifest(mpd, BASE));
    }

    @Test
    public void oldManifestWithAudioMimeOnRepresentation() {
        String mpd = "<MPD><Period><AdaptationSet>"
            + "<Representation mimeType=\"video/mp4\" bandwidth=\"900000\"><BaseURL>DASH_480</BaseURL></Representation>"
            + "</AdaptationSet><AdaptationSet>"
            + "<Representation mimeType=\"audio/mp4\" bandwidth=\"128000\"><BaseURL>audio</BaseURL></Representation>"
            + "</AdaptationSet></Period></MPD>";
        assertEquals(BASE + "audio", RAllVideoAudio.fromManifest(mpd, BASE));
    }

    @Test
    public void noAudioInManifest() {
        String mpd = "<MPD><Period><AdaptationSet contentType=\"video\">"
            + "<Representation mimeType=\"video/mp4\" bandwidth=\"1\"><BaseURL>DASH_360.mp4</BaseURL></Representation>"
            + "</AdaptationSet></Period></MPD>";
        assertNull(RAllVideoAudio.fromManifest(mpd, BASE));
        assertNull(RAllVideoAudio.fromManifest(null, BASE));
    }

    @Test
    public void guessesNewestNameFirst() {
        assertEquals(BASE + "DASH_AUDIO_128.mp4", RAllVideoAudio.guesses(BASE).get(0));
        assertEquals(4, RAllVideoAudio.guesses(BASE).size());
        assertEquals(0, RAllVideoAudio.guesses(null).size());
    }
}
