package app.morphed.extension.twitch.hls;

import org.junit.Test;

import app.morphed.extension.twitch.Playlists;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MasterPlaylistTest {
    @Test
    public void parsesVariants() {
        MasterPlaylist master = MasterPlaylist.parse(Playlists.master("https://w.example/a.m3u8", "https://w.example/b.m3u8"));

        assertEquals(2, master.variants.size());
        assertEquals("1920x1080", master.variants.get(0).resolution);
        assertEquals("60.000", master.variants.get(0).frameRate);
        assertEquals("avc1.64002A,mp4a.40.2", master.variants.get(0).codecs);
        assertEquals("https://w.example/b.m3u8", master.variants.get(1).url);
    }

    @Test
    public void findsVariantIgnoringQuery() {
        MasterPlaylist master = MasterPlaylist.parse(Playlists.master("https://w.example/a.m3u8?x=1"));
        assertEquals("1920x1080", master.byUrl("https://w.example/a.m3u8?y=2").resolution);
        assertNull(master.byUrl("https://w.example/other.m3u8"));
    }

    @Test
    public void prefersSameResolutionAndFrameRate() {
        MasterPlaylist master = MasterPlaylist.parse("#EXTM3U\n"
                + "#EXT-X-STREAM-INF:RESOLUTION=1280x720,FRAME-RATE=30.000\nhttps://b/720p30.m3u8\n"
                + "#EXT-X-STREAM-INF:RESOLUTION=1280x720,FRAME-RATE=60.000\nhttps://b/720p60.m3u8\n");
        MasterPlaylist.Variant target = MasterPlaylist.parse(
                "#EXT-X-STREAM-INF:RESOLUTION=1280x720,FRAME-RATE=60\nhttps://a/720p60.m3u8\n").variants.get(0);

        assertEquals("https://b/720p60.m3u8", master.closestTo(target).url);
    }

    @Test
    public void fallsBackToClosestPixelCount() {
        MasterPlaylist master = MasterPlaylist.parse("#EXTM3U\n"
                + "#EXT-X-STREAM-INF:RESOLUTION=640x360\nhttps://b/360p.m3u8\n"
                + "#EXT-X-STREAM-INF:RESOLUTION=1280x720\nhttps://b/720p.m3u8\n");
        MasterPlaylist.Variant target = MasterPlaylist.parse(
                "#EXT-X-STREAM-INF:RESOLUTION=1920x1080\nhttps://a/1080p.m3u8\n").variants.get(0);

        assertEquals("https://b/720p.m3u8", master.closestTo(target).url);
    }

    @Test
    public void audioOnlyMatchesAudioOnly() {
        MasterPlaylist master = MasterPlaylist.parse("#EXTM3U\n"
                + "#EXT-X-STREAM-INF:RESOLUTION=640x360\nhttps://b/360p.m3u8\n"
                + "#EXT-X-STREAM-INF:BANDWIDTH=160000,CODECS=\"mp4a.40.2\"\nhttps://b/audio.m3u8\n");
        MasterPlaylist.Variant target = MasterPlaylist.parse(
                "#EXT-X-STREAM-INF:BANDWIDTH=160000\nhttps://a/audio.m3u8\n").variants.get(0);

        assertEquals("https://b/audio.m3u8", master.closestTo(target).url);
    }

    private static String variant(String resolution, String codecs, String url) {
        return "#EXT-X-STREAM-INF:BANDWIDTH=6000000,RESOLUTION=" + resolution + ",CODECS=\"" + codecs
                + "\",FRAME-RATE=60.000\n" + url + "\n";
    }

    @Test
    public void amongEqualQualitiesTheOneInThePlayersCodecIsPicked() {
        MasterPlaylist backup = MasterPlaylist.parse("#EXTM3U\n"
                + variant("1920x1080", "avc1.64002A,mp4a.40.2", "https://x/avc.m3u8")
                + variant("1920x1080", "hvc1.2.4.L123.B0,mp4a.40.2", "https://x/hevc.m3u8")
                + variant("1280x720", "avc1.4D401F,mp4a.40.2", "https://x/avc720.m3u8")
                + variant("1280x720", "hev1.1.6.L93.B0,mp4a.40.2", "https://x/hevc720.m3u8"));
        MasterPlaylist player = MasterPlaylist.parse("#EXTM3U\n"
                + variant("1920x1080", "hvc1.2.4.L123.B0,mp4a.40.2", "https://p/1080.m3u8")
                + variant("1280x720", "avc1.4D401F,mp4a.40.2", "https://p/720.m3u8")
                + variant("1600x900", "hev1.1.6.L93.B0,mp4a.40.2", "https://p/900.m3u8"));
        assertEquals("https://x/hevc.m3u8", backup.closestTo(player.variants.get(0)).url);
        assertEquals("https://x/avc720.m3u8", backup.closestTo(player.variants.get(1)).url);
        // (no 900p: the nearest size, 720p, in the player's codec)
        assertEquals("https://x/hevc720.m3u8", backup.closestTo(player.variants.get(2)).url);
        assertEquals("avc1", MasterPlaylist.videoCodec("mp4a.40.2,avc3.64002A"));
        assertEquals(null, MasterPlaylist.videoCodec("mp4a.40.2"));
    }
}
