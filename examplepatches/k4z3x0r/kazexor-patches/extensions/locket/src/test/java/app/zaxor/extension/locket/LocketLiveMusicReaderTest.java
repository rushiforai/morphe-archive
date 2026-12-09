// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketLiveMusicReaderTest.java
// Java / JUnit 4 (JVM) / Pure-JVM unit tests for Live Now Playing (YouTube Music / Universal) & MediaListenerService

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocketLiveMusicReaderTest {

    @Test
    public void matchesEnabledNotificationListenersForBothFullAndShortComponentNames() {
        String full = "com.other.app/com.other.Listener:com.locket.Locket/app.zaxor.extension.locket.LocketMediaListenerService";
        String shortName = "com.locket.Locket/.LocketMediaListenerService";
        String unrelated = "com.other.app/app.zaxor.extension.locket.LocketMediaListenerService";

        assertTrue(LocketMediaListenerService.matchesEnabledListeners(full, "com.locket.Locket"));
        assertTrue(LocketMediaListenerService.matchesEnabledListeners(shortName, "com.locket.Locket"));
        assertFalse(LocketMediaListenerService.matchesEnabledListeners(unrelated, "com.locket.Locket"));
        assertFalse(LocketMediaListenerService.matchesEnabledListeners("", "com.locket.Locket"));
        assertFalse(LocketMediaListenerService.matchesEnabledListeners(null, "com.locket.Locket"));
    }

    @Test
    public void classifiesMusicPlatformsAndPrioritizesPlayingMusicApps() {
        assertEquals(LocketLiveMusicReader.PLATFORM_YOUTUBE_MUSIC,
                LocketLiveMusicReader.classifyPlatform("com.google.android.apps.youtube.music"));
        assertEquals(LocketLiveMusicReader.PLATFORM_YOUTUBE_MUSIC,
                LocketLiveMusicReader.classifyPlatform("app.revanced.android.apps.youtube.music"));
        assertEquals(LocketLiveMusicReader.PLATFORM_SPOTIFY,
                LocketLiveMusicReader.classifyPlatform("com.spotify.music"));
        assertEquals(LocketLiveMusicReader.PLATFORM_APPLE_MUSIC,
                LocketLiveMusicReader.classifyPlatform("com.apple.android.music"));
        assertEquals(LocketLiveMusicReader.PLATFORM_SOUNDCLOUD,
                LocketLiveMusicReader.classifyPlatform("com.soundcloud.android"));
        assertEquals(LocketLiveMusicReader.PLATFORM_UNIVERSAL,
                LocketLiveMusicReader.classifyPlatform("com.zing.mp3"));

        int playingYtMusic = LocketLiveMusicReader.scoreMediaCandidate(
                "com.google.android.apps.youtube.music", true, false, true);
        int pausedSpotify = LocketLiveMusicReader.scoreMediaCandidate(
                "com.spotify.music", false, true, true);
        int playingBrowser = LocketLiveMusicReader.scoreMediaCandidate(
                "com.android.chrome", true, false, false);
        assertTrue(playingYtMusic > pausedSpotify);
        assertTrue(playingYtMusic > playingBrowser);
    }

    @Test
    public void cleansYoutubeTopicAndBuildsAllowlistedHttpsSearchUrls() {
        assertEquals("Giấc Mơ Thần Tiên",
                LocketLiveMusicReader.cleanTrackTitle("  Giấc Mơ Thần Tiên \n "));
        assertEquals("VCC Left Hand",
                LocketLiveMusicReader.cleanArtistName("VCC Left Hand - Topic", ""));
        assertEquals("Sơn Tùng M-TP",
                LocketLiveMusicReader.cleanArtistName("Sơn Tùng M-TP \u00B7 m-tp M-TP", "m-tp M-TP"));

        String ytUrl = LocketLiveMusicReader.buildPlatformSearchUrl(
                LocketLiveMusicReader.PLATFORM_YOUTUBE_MUSIC, "Giấc Mơ Thần Tiên", "VCC Left Hand");
        assertTrue(ytUrl.startsWith("https://music.youtube.com/search?q="));

        String spUrl = LocketLiveMusicReader.buildPlatformSearchUrl(
                LocketLiveMusicReader.PLATFORM_SPOTIFY, "Die For You", "The Weeknd");
        assertTrue(spUrl.startsWith("https://open.spotify.com/search/"));

        String amUrl = LocketLiveMusicReader.buildPlatformSearchUrl(
                LocketLiveMusicReader.PLATFORM_APPLE_MUSIC, "Lover", "Taylor Swift");
        assertTrue(amUrl.startsWith("https://music.apple.com/search?term="));

        String scUrl = LocketLiveMusicReader.buildPlatformSearchUrl(
                LocketLiveMusicReader.PLATFORM_SOUNDCLOUD, "An Thần", "Low G");
        assertTrue(scUrl.startsWith("https://soundcloud.com/search?q="));
    }

    @Test
    public void parsesItunesSearchResponseUpgradingArtAndRejectingUnsafeUrls() {
        String sample = "{"
                + "\"resultCount\": 2,"
                + "\"results\": ["
                + "  {\"trackName\": \"Other Song\", \"artistName\": \"Nobody\", \"artworkUrl100\": \"http://is1-ssl.mzstatic.com/image/thumb/a/100x100bb.jpg\"},"
                + "  {\"trackName\": \"Die For You\", \"artistName\": \"The Weeknd\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/x/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/test.m4a\"}"
                + "]}";
        LocketLiveMusicReader.EnrichedMeta meta =
                LocketLiveMusicReader.parseItunesResponse(sample, "Die For You", "The Weeknd");
        assertNotNull(meta);
        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/x/600x600bb.jpg", meta.coverUrl);
        assertEquals("https://audio-ssl.itunes.apple.com/itunes-assets/test.m4a", meta.previewUrl);

        assertFalse(LocketLiveMusicReader.isSafeHttpsUrl("javascript:alert(1)"));
        assertFalse(LocketLiveMusicReader.isSafeHttpsUrl("http://example.com/a.jpg"));
        assertFalse(LocketLiveMusicReader.isSafeHttpsUrl("content://media/external/art/1"));
        assertFalse(LocketLiveMusicReader.isSafeHttpsUrl("https://127.0.0.1/secret.jpg"));
        assertFalse(LocketLiveMusicReader.isSafeHttpsUrl("https://169.254.169.254/meta"));
        assertFalse(LocketLiveMusicReader.isSafeHttpsUrl("https://user:pass@i.scdn.co/a.jpg"));
        assertFalse(LocketLiveMusicReader.isSafeHttpsUrl("https://i.scdn.co/a\t.jpg"));
        assertTrue(LocketLiveMusicReader.isSafeHttpsUrl("https://lh3.googleusercontent.com/cover.jpg"));

        // Tracking-pixel protection: untrusted HTTPS hosts rejected from MediaSession & iTunes artwork
        assertFalse(LocketLiveMusicReader.isSafeTrustedArtworkUrl("https://attacker.tld/600x600/pixel.png"));
        assertTrue(LocketLiveMusicReader.isSafeTrustedArtworkUrl("https://lh3.googleusercontent.com/cover.jpg"));
        assertTrue(LocketLiveMusicReader.isSafeTrustedArtworkUrl("https://i.scdn.co/image/abc"));
        assertFalse(LocketLiveMusicReader.isSafeAppleCdnUrl("https://attacker.tld/600x600bb.jpg"));
        assertTrue(LocketLiveMusicReader.isSafeAppleCdnUrl("https://is1-ssl.mzstatic.com/image/thumb/x/600x600bb.jpg"));

        // Browser/social privacy exclusion & empty-trackName iTunes guard
        assertTrue(LocketLiveMusicReader.isExcludedNonMusicPackage("com.android.chrome"));
        assertTrue(LocketLiveMusicReader.isExcludedNonMusicPackage("com.zhiliaoapp.musically"));
        assertFalse(LocketLiveMusicReader.isExcludedNonMusicPackage("com.google.android.apps.youtube.music"));
        assertEquals("https://open.spotify.com",
                LocketLiveMusicReader.buildPlatformSearchUrl(LocketLiveMusicReader.PLATFORM_SPOTIFY, "..", ""));
        assertNull(LocketLiveMusicReader.parseItunesResponse(
                "{\"results\":[{\"trackName\":\"\",\"artistName\":\"\",\"artworkUrl100\":\"https://is1-ssl.mzstatic.com/a/100x100bb.jpg\"}]}",
                "Some Song", "Some Artist"));
        assertNull(LocketLiveMusicReader.parseItunesResponse("{\"results\":[]}", "None", "None"));
    }

    @Test
    public void issue19RejectsWrongSongBySameArtistAndMatchesVietnameseYoutubeTracks() {
        // 1. Same artist, DIFFERENT song -> MUST return null (never attach wrong song's previewUrl!)
        String wrongSongSameArtist = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Lạc Trôi\", \"artistName\": \"Sơn Tùng M-TP\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/a/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/wrong.m4a\"}"
                + "]}";
        assertNull(LocketLiveMusicReader.parseItunesResponse(
                wrongSongSameArtist, "Nơi Này Có Anh", "Sơn Tùng M-TP"));

        // 2. Same title, DIFFERENT artist -> MUST return null!
        String wrongArtistSameTitle = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Stay\", \"artistName\": \"Rihanna\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/b/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/rihanna.m4a\"}"
                + "]}";
        assertNull(LocketLiveMusicReader.parseItunesResponse(
                wrongArtistSameTitle, "Stay", "The Kid LAROI & Justin Bieber"));

        // 3. Vietnamese diacritic folding + YouTube MV noise stripping + prefers preview-enabled result
        String vnCandidates = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Chay Ngay Di (Karaoke Version)\", \"artistName\": \"Son Tung M-TP\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/k/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/karaoke.m4a\"},"
                + "  {\"trackName\": \"Chạy Ngay Đi\", \"artistName\": \"Sơn Tùng M-TP\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/n/100x100bb.jpg\"},"
                + "  {\"trackName\": \"Chạy Ngay Đi\", \"artistName\": \"Sơn Tùng M-TP\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/ok/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/chayngaydi.m4a\"}"
                + "]}";
        LocketLiveMusicReader.EnrichedMeta matched = LocketLiveMusicReader.parseItunesResponse(
                vnCandidates, "Chay Ngay Di (Official Music Video) | Son Tung M-TP", "Sơn Tùng M-TP - Topic");
        assertNotNull(matched);
        assertEquals("https://audio-ssl.itunes.apple.com/itunes-assets/chayngaydi.m4a", matched.previewUrl);

        // 4. Rejects studio original when user is playing a Sped Up / Remix track not on iTunes
        String studioOnly = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Chạy Ngay Đi\", \"artistName\": \"Sơn Tùng M-TP\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/ok/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/chayngaydi.m4a\"}"
                + "]}";
        assertNull(LocketLiveMusicReader.parseItunesResponse(
                studioOnly, "Chạy Ngay Đi (Sped Up Remix)", "Sơn Tùng M-TP"));
    }

    @Test
    public void issue19HandlesSimilarTitlesRemixesCoversEnDashAndUnavailablePreviews() {
        // 5. Rejects single-tag Remix / Acoustic / Cover / Live when user plays the official studio track
        String remixOnly = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Die For You (Remix)\", \"artistName\": \"The Weeknd\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/r/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/remix.m4a\"},"
                + "  {\"trackName\": \"Die For You (Acoustic)\", \"artistName\": \"The Weeknd\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/a/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/acoustic.m4a\"},"
                + "  {\"trackName\": \"Die For You (Live)\", \"artistName\": \"The Weeknd\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/l/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/live.m4a\"},"
                + "  {\"trackName\": \"Die For You\", \"artistName\": \"The Weeknd Cover Band\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/c/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/cover.m4a\"}"
                + "]}";
        assertNull(LocketLiveMusicReader.parseItunesResponse(remixOnly, "Die For You", "The Weeknd"));

        // 6. Accepts exact Remix match when user IS listening to the Remix
        LocketLiveMusicReader.EnrichedMeta remixMatch =
                LocketLiveMusicReader.parseItunesResponse(remixOnly, "Die For You (Remix)", "The Weeknd");
        assertNotNull(remixMatch);
        assertEquals("https://audio-ssl.itunes.apple.com/itunes-assets/remix.m4a", remixMatch.previewUrl);

        // 7. Rejects similar-but-different titles by same artist ("Love" vs "Love Story", "Stay" vs "Stay With Me")
        String similarTitles = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Love Story\", \"artistName\": \"Taylor Swift\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/ls/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/lovestory.m4a\"}"
                + "]}";
        assertNull(LocketLiveMusicReader.parseItunesResponse(similarTitles, "Lover", "Taylor Swift"));

        // 8. Word-boundary guard: "Alive" must NOT trigger false "live" modifier mismatch
        String aliveTrack = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Alive\", \"artistName\": \"Sia\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/al/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/alive.m4a\"}"
                + "]}";
        LocketLiveMusicReader.EnrichedMeta aliveMatch =
                LocketLiveMusicReader.parseItunesResponse(aliveTrack, "Alive", "Sia");
        assertNotNull(aliveMatch);
        assertEquals("https://audio-ssl.itunes.apple.com/itunes-assets/alive.m4a", aliveMatch.previewUrl);

        // 9. YouTube Music en-dash "Artist – Title (Official MV)" Vietnamese track matching
        String vnEnDash = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Chúng Ta Của Hiện Tại\", \"artistName\": \"Sơn Tùng M-TP\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/ctcht/100x100bb.jpg\", "
                + "   \"previewUrl\": \"https://audio-ssl.itunes.apple.com/itunes-assets/ctcht.m4a\"}"
                + "]}";
        LocketLiveMusicReader.EnrichedMeta vnEnDashMatch = LocketLiveMusicReader.parseItunesResponse(
                vnEnDash, "Sơn Tùng M-TP \u2013 Chúng Ta Của Hiện Tại (Official MV)", "Sơn Tùng M-TP Official");
        assertNotNull(vnEnDashMatch);
        assertEquals("https://audio-ssl.itunes.apple.com/itunes-assets/ctcht.m4a", vnEnDashMatch.previewUrl);

        // 10. Unavailable preview on verified song preserves accurate artwork with graceful null previewUrl
        String noPreview = "{"
                + "\"results\": ["
                + "  {\"trackName\": \"Chúng Ta Của Hiện Tại\", \"artistName\": \"Sơn Tùng M-TP\", "
                + "   \"artworkUrl100\": \"https://is1-ssl.mzstatic.com/image/thumb/ctcht/100x100bb.jpg\"}"
                + "]}";
        LocketLiveMusicReader.EnrichedMeta metaNoPreview = LocketLiveMusicReader.parseItunesResponse(
                noPreview, "Chúng Ta Của Hiện Tại", "Sơn Tùng M-TP");
        assertNotNull(metaNoPreview);
        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/ctcht/600x600bb.jpg", metaNoPreview.coverUrl);
        assertNull(metaNoPreview.previewUrl);
    }
}
