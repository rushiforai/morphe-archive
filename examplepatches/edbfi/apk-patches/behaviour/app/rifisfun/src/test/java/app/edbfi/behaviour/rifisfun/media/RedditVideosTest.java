// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

public class RedditVideosTest {
    // Trimmed from v.redd.it's playlists of 6acynbtucoj11 (no sound) and 38pfkygj7t8i1 (with sound).
    private static final String SILENT = "<MPD><Period><AdaptationSet segmentAlignment=\"true\">"
            + "<Representation codecs=\"avc1.4d401f\" height=\"480\" id=\"VIDEO-1\" mimeType=\"video/mp4\">"
            + "<BaseURL>DASH_2_4_M</BaseURL></Representation></AdaptationSet></Period></MPD>";
    private static final String WITH_SOUND = "<MPD><Period><AdaptationSet contentType=\"video\" id=\"0\">"
            + "<Representation codecs=\"avc1.4d401e\" id=\"0\" mimeType=\"video/mp4\"/></AdaptationSet>"
            + "<AdaptationSet contentType=\"audio\" id=\"1\">"
            + "<Representation codecs=\"mp4a.40.2\" id=\"2\" mimeType=\"audio/mp4\"/></AdaptationSet></Period></MPD>";

    @Test
    public void namesThePlaylists() throws Exception {
        String[] links = {
            "https://v.redd.it/38pfkygj7t8i1",
            "http://v.redd.it/38pfkygj7t8i1/",
            "https://v.redd.it/38pfkygj7t8i1/DASHPlaylist.mpd?a=1",
            "https://www.reddit.com/video/38pfkygj7t8i1",
            // What rif's lookup makes of a v.redd.it link and of the one above.
            "https://www.reddit.com/video/38pfkygj7t8i1/.json?limit=1",
            "https://api.reddit.com/video/38pfkygj7t8i1/.json?limit=1",
            "https://reddit.com/link/19ufld69v60sl/video/38pfkygj7t8i1/player",
            "https://old.reddit.com/link/1ypsg3x/video/38pfkygj7t8i1",
        };
        for (String link : links) {
            JSONObject metadata = new JSONObject(RedditVideos.metadata(link, false));
            assertEquals(link, "https://v.redd.it/38pfkygj7t8i1/DASHPlaylist.mpd", metadata.getString("dash_url"));
            assertEquals(link, "https://v.redd.it/38pfkygj7t8i1/HLSPlaylist.m3u8", metadata.getString("hls_url"));
            assertFalse(link, metadata.getBoolean("is_gif"));
            assertEquals(link, "https://v.redd.it/38pfkygj7t8i1/DASHPlaylist.mpd", RedditVideos.playlist(link));
        }
        assertTrue(new JSONObject(RedditVideos.metadata(links[0], true)).getBoolean("is_gif"));
    }

    @Test
    public void rejectsOtherLinks() {
        String[] others = {
            null,
            "",
            "not a url",
            "https://v.redd.it/",
            "ftp://v.redd.it/38pfkygj7t8i1",
            "https://v.redd.it/38pf%22kygj",
            "https://v.redd.it.example.com/38pfkygj7t8i1",
            "https://cdn.example.com/video/123/clip.mp4",
            "https://cdn.example.com/link/1/video/123/clip.mp4",
            "https://www.reddit.com/r/videos/comments/abc/video/",
            "https://www.reddit.com/link/19ufld69v60sl/image/38pfkygj7t8i1",
        };
        for (String other : others) {
            assertNull(other, RedditVideos.metadata(other, false));
            assertNull(other, RedditVideos.playlist(other));
        }
    }

    @Test
    public void findsTheAudioTrack() {
        assertTrue(RedditVideos.hasAudio(WITH_SOUND));
        assertTrue(RedditVideos.hasAudio(WITH_SOUND.replace("contentType=\"audio\"", "")));
        assertFalse(RedditVideos.hasAudio(SILENT));
        assertFalse(RedditVideos.hasAudio("<MPD><BaseURL>audio</BaseURL><Representation id=\"audio\"/></MPD>"));
        assertFalse(RedditVideos.hasAudio("<MPD><!-- mimeType=\"audio/mp4\" --><Representation mimeType=\"video/mp4\"/></MPD>"));
    }

    @Test
    public void tellsPlaylistsFromOtherAnswers() {
        assertTrue(RedditVideos.isPlaylist(SILENT));
        assertTrue(RedditVideos.isPlaylist(WITH_SOUND));
        assertFalse(RedditVideos.isPlaylist(WITH_SOUND.substring(0, WITH_SOUND.indexOf("<AdaptationSet contentType=\"audio\""))));
        assertTrue(RedditVideos.isPlaylist("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + SILENT + "\n"));
        assertFalse(RedditVideos.isPlaylist("<html><body>Sign in to this network</body></html>"));
        assertFalse(RedditVideos.isPlaylist("<html><!-- <MPD></MPD> --></html>"));
        assertFalse(RedditVideos.isPlaylist(""));
        assertFalse(RedditVideos.isPlaylist(null));
    }
}
