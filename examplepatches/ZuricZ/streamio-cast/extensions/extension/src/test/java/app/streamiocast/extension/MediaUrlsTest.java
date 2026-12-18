package app.streamiocast.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MediaUrlsTest {
    private static final String IP = "192.168.1.23";

    @Test
    public void rewritesStremioServerUrls() {
        assertEquals("http://192.168.1.23:11470/abc/0",
                MediaUrls.rewriteLoopback("http://127.0.0.1:11470/abc/0", IP));
        assertEquals("http://192.168.1.23:11470/subtitles.vtt?from=x",
                MediaUrls.rewriteLoopback("http://localhost:11470/subtitles.vtt?from=x", IP));
        assertEquals("http://192.168.1.23/x", MediaUrls.rewriteLoopback("http://LOCALHOST/x", IP));
        assertEquals("http://user@192.168.1.23:11470/x", MediaUrls.rewriteLoopback("http://user@127.0.0.1:11470/x", IP));
    }

    @Test
    public void servesSubtitlesThroughThePhone() {
        assertEquals("http://192.168.1.23:11470/subtitles.vtt?from=https%3A%2F%2Fsubs.example.com%2Fa+b.srt",
                MediaUrls.subtitleUrl("https://subs.example.com/a b.srt", IP, 0));
        assertEquals("http://192.168.1.23:11470/subtitles.vtt?from=x",
                MediaUrls.subtitleUrl("http://127.0.0.1:11470/subtitles.vtt?from=x", IP, 0));
        // Stremio's player gets SRT links from its server; the Chromecast needs the WebVTT route.
        assertEquals("http://192.168.1.23:11470/subtitles.vtt?from=x&offset=-500",
                MediaUrls.subtitleUrl("http://127.0.0.1:11470/subtitles.srt?from=x", IP, -500));
        assertEquals(null, MediaUrls.subtitleUrl("https://subs.example.com/a.srt", null, 0));
    }

    @Test
    public void readsPlayerNames() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        StremioPlayer.parseInto(map, "load=Y;seek=O;;bad;play=");
        assertEquals("Y", map.get("load"));
        assertEquals("O", map.get("seek"));
        assertEquals(2, map.size());
    }

    @Test
    public void keepsOtherUrls() {
        String debrid = "https://download.example.com/dl/127.0.0.1/file.mkv";
        assertEquals(debrid, MediaUrls.rewriteLoopback(debrid, IP));
        assertEquals("http://127.0.0.10/x", MediaUrls.rewriteLoopback("http://127.0.0.10/x", IP));
        assertEquals("http://127.0.0.1/x", MediaUrls.rewriteLoopback("http://127.0.0.1/x", null));
        assertEquals("not a url", MediaUrls.rewriteLoopback("not a url", IP));
    }

    @Test
    public void detectsLoopback() {
        assertTrue(MediaUrls.isLoopback("http://127.0.0.1:11470/abc/0"));
        assertTrue(MediaUrls.isLoopback("http://localhost/abc"));
        assertFalse(MediaUrls.isLoopback("https://example.com/127.0.0.1"));
        assertFalse(MediaUrls.isLoopback(null));
        assertTrue(MediaUrls.isLoopback("http://0.0.0.0:11470/abc/0"));
        assertTrue(MediaUrls.isLoopback("http://[::1]:11470/abc/0"));
        assertFalse(MediaUrls.isLoopback("http://[fe80::1]:11470/abc/0"));
        assertEquals("http://192.168.1.23:11470/abc/0", MediaUrls.rewriteLoopback("http://[::1]:11470/abc/0", IP));
    }

    @Test
    public void titles() {
        assertEquals("Stremio", MediaUrls.titleFromSegment("0"));
        assertEquals("Stremio", MediaUrls.titleFromSegment(null));
        assertEquals("Movie.2024.mkv", MediaUrls.titleFromSegment("Movie.2024.mkv"));
    }

    @Test
    public void guessesContentTypes() {
        assertEquals("application/x-mpegurl", MediaUrls.guessContentType("http://h/x/master.m3u8?token=1"));
        assertEquals("application/x-mpegurl", MediaUrls.guessContentType("http://127.0.0.1:11470/hlsv2/abc/master"));
        assertEquals("application/dash+xml", MediaUrls.guessContentType("https://h/manifest.mpd"));
        assertEquals("video/webm", MediaUrls.guessContentType("https://h/a.webm"));
        assertEquals("video/x-matroska", MediaUrls.guessContentType("https://h/a.MKV#t=1"));
        assertEquals("video/mp4", MediaUrls.guessContentType("https://h/a.mp4"));
        // Torrent streams have no extension.
        assertEquals("video/mp4", MediaUrls.guessContentType("http://127.0.0.1:11470/abc/0"));
    }

    @Test
    public void converterUrlsCarryTheKeyStartAndSource() {
        String source = "http://127.0.0.1:11470/abc/0?x=1&y=2";
        assertEquals("http://192.168.0.5:11471/convert?k=key1&t=1017.500"
                + "&u=http%3A%2F%2F127.0.0.1%3A11470%2Fabc%2F0%3Fx%3D1%26y%3D2",
                MediaUrls.convertUrl(source, "192.168.0.5", "key1", 1_017_500));
        assertEquals("http://127.0.0.1:11471/start?k=key1&t=0.000"
                + "&u=http%3A%2F%2F127.0.0.1%3A11470%2Fabc%2F0%3Fx%3D1%26y%3D2",
                MediaUrls.convertStartUrl(source, "key1", 0));
        assertEquals("http://192.168.0.5:11471/subtitles?k=key1&shift=1014000"
                + "&u=http%3A%2F%2F127.0.0.1%3A11470%2Fsubtitles.vtt%3Ffrom%3Dx",
                MediaUrls.convertSubtitleUrl("http://127.0.0.1:11470/subtitles.vtt?from=x", "192.168.0.5", "key1", 1_014_000));
        assertEquals("http://127.0.0.1:11470/hlsv2/probe?mediaURL=http%3A%2F%2F127.0.0.1%3A11470%2Fabc%2F0",
                MediaUrls.probeUrl("http://127.0.0.1:11470/abc/0"));
    }

    @Test
    public void isPlaylistOnlyForHlsAndDash() {
        org.junit.Assert.assertTrue(MediaUrls.isPlaylist("https://h/master.m3u8"));
        org.junit.Assert.assertTrue(MediaUrls.isPlaylist("https://h/manifest.mpd"));
        org.junit.Assert.assertFalse(MediaUrls.isPlaylist("https://h/a.mkv"));
        org.junit.Assert.assertFalse(MediaUrls.isPlaylist("http://127.0.0.1:11470/abc/0"));
    }
}
