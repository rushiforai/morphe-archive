package app.twoeno.extension.spotify;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MuteAudioAdsPatchTest {
    @Test
    void doesNotTreatRealTracksAsAds() {
        assertFalse(MuteAudioAdsPatch.isAd(
                "spotify:track:3nJnY162uHp0OnK8TQ2fdM", "Blinding Lights", "The Weeknd", 253000));
        assertFalse(MuteAudioAdsPatch.isAd(
                "spotify:track:6habFhsOp2NvshS2dBAK98", "Adagio in G minor", "Albinoni", 300000));
        assertFalse(MuteAudioAdsPatch.isAd(
                "spotify:album:0jX9tADPydBm1z9CA16UGP", "Random Access Memories", "Daft Punk", 372000));
    }

    @Test
    void detectsAdsByIdMarkers() {
        assertTrue(MuteAudioAdsPatch.isAd("spotify:ad:6a0b1c2d", "Ad", "Some Brand", 30000));
        assertTrue(MuteAudioAdsPatch.isAd("SPOTIFY:AD:xyz", null, null, 0));
        assertTrue(MuteAudioAdsPatch.isAd("spotifyad:abc123", "Ad", "Some Brand", 30000));
    }

    @Test
    void detectsAdTitles() {
        assertTrue(MuteAudioAdsPatch.isAd(
                "spotify:track:000000000000000000000000", "Werbung", "Various Artists", 30000));
        assertTrue(MuteAudioAdsPatch.isAd(
                "spotify:track:000000000000000000000000", "  Advertisement  ", "Various Artists", 30000));
    }

    @Test
    void doesNotMatchAdTitlesPartially() {
        assertFalse(MuteAudioAdsPatch.isAd(
                "spotify:track:000000000000000000000000", "Advertorials", "Some Artist", 200000));
        assertFalse(MuteAudioAdsPatch.isAd(
                "spotify:track:000000000000000000000000", "Publicité en France", "Some Artist", 200000));
    }

    @Test
    void detectsShortItemsWithoutTitleBySpotify() {
        assertTrue(MuteAudioAdsPatch.isAd(
                "spotify:episode:000000000000000000000000", "", "Spotify", 30000));
        assertTrue(MuteAudioAdsPatch.isAd(
                "spotify:episode:000000000000000000000000", "Spotify", "spotify", 10000));
    }

    @Test
    void respectsTheShortItemDurationBounds() {
        assertFalse(MuteAudioAdsPatch.isAd("spotify:episode:000000000000000000000000", "", "Spotify", 999));
        assertTrue(MuteAudioAdsPatch.isAd("spotify:episode:000000000000000000000000", "", "Spotify", 45000));
        assertFalse(MuteAudioAdsPatch.isAd("spotify:episode:000000000000000000000000", "", "Spotify", 45001));
    }

    @Test
    void doesNotMuteRealTracksBySpotifyAsArtist() {
        assertFalse(MuteAudioAdsPatch.isAd(
                "spotify:track:000000000000000000000000", "Songs for Spotify", "Spotify", 240000));
    }

    @Test
    void handlesNullMetadata() {
        assertFalse(MuteAudioAdsPatch.isAd(null, null, null, 0));
    }
}
