// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.links;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MediaLinksTest {
    @Test
    public void unwrapsRedditImages() {
        assertEquals("https://i.redd.it/abc123.jpeg",
                MediaLinks.unwrap("https://www.reddit.com/media?url=https%3A%2F%2Fi.redd.it%2Fabc123.jpeg"));
        assertEquals("https://preview.redd.it/abc.png?width=640&s=0f1e",
                MediaLinks.unwrap("https://reddit.com/media/?url=https%3A%2F%2Fpreview.redd.it%2Fabc.png%3Fwidth%3D640%26s%3D0f1e"));
        assertEquals("https://external-preview.redd.it/x.jpg",
                MediaLinks.unwrap("https://new.reddit.com/media?foo=1&url=https%3A%2F%2Fexternal-preview.redd.it%2Fx.jpg"));
    }

    @Test
    public void leavesOtherHostsWrapped() {
        String[] kept = {
            "https://www.reddit.com/media?url=https%3A%2F%2Fevil.example.com%2Fx.jpg",
            "https://www.reddit.com/media?url=https%3A%2F%2Fi.redd.it.example.com%2Fx.jpg",
            "https://www.reddit.com/media?url=http%3A%2F%2Fi.redd.it%2Fx.jpg",
            "https://www.reddit.com/media?url=javascript%3Aalert(1)",
            "https://www.reddit.com/media?url=%E0%A4%A",
            "https://www.reddit.com/media",
            "https://example.com/media?url=https%3A%2F%2Fi.redd.it%2Fx.jpg",
            "https://www.reddit.com/r/pics/media?url=https%3A%2F%2Fi.redd.it%2Fx.jpg",
            "https://i.redd.it/x.jpg",
            "not a url",
        };
        for (String url : kept) assertEquals(url, MediaLinks.unwrap(url));
        assertEquals(null, MediaLinks.unwrap(null));
    }

    @Test
    public void opensVideoPlayersAsTheirVideo() {
        String video = "https://v.redd.it/38pfkygj7t8i1";
        String[] players = {
            "https://reddit.com/link/19ufld69v60sl/video/38pfkygj7t8i1/player",
            "https://www.reddit.com/link/19ufld69v60sl/video/38pfkygj7t8i1/player/",
            "http://old.reddit.com/link/1ypsg3x/video/38pfkygj7t8i1/player?utm_source=share",
            "https://www.reddit.com/link/1ypsg3x/video/38pfkygj7t8i1/player#t=3",
            "https://WWW.Reddit.com/link/1ypsg3x/video/38pfkygj7t8i1",
        };
        for (String url : players) assertEquals(url, video, MediaLinks.unwrap(url));
    }

    @Test
    public void unwrapsRedditVideos() {
        String video = "https://v.redd.it/38pfkygj7t8i1";
        String[] wrapped = {
            // Old Reddit's "Copy link", unencoded.
            "https://reddit.com/media?url=https://v.redd.it/38pfkygj7t8i1/HLSPlaylist.m3u8",
            "https://www.reddit.com/media?url=https%3A%2F%2Fv.redd.it%2F38pfkygj7t8i1%2FDASHPlaylist.mpd",
            "https://www.reddit.com/media?url=https%3A%2F%2Fv.redd.it%2F38pfkygj7t8i1%2FHLSPlaylist.m3u8%3Fa%3D1%26v%3D1",
            "https://www.reddit.com/media?url=https%3A%2F%2Fv.redd.it%2F38pfkygj7t8i1",
            "https://www.reddit.com/media/?url=https%3A%2F%2FV.REDD.IT%2F38pfkygj7t8i1%2F",
        };
        for (String url : wrapped) assertEquals(url, video, MediaLinks.unwrap(url));
    }

    @Test
    public void leavesOtherVideoLinks() {
        String[] kept = {
            "https://example.com/link/19ufld69v60sl/video/38pfkygj7t8i1/player",
            "https://www.reddit.com/r/pics/link/19ufld69v60sl/video/38pfkygj7t8i1/player",
            "https://www.reddit.com/link/19ufld69v60sl/video/38pfkygj7t8i1/player/extra",
            "https://www.reddit.com/link/19ufld69v60sl/video//player",
            "https://www.reddit.com/link/19ufld69v60sl/image/38pfkygj7t8i1",
            "https://www.reddit.com/link/../video/38pfkygj7t8i1/player",
            "https://www.reddit.com/media?url=http%3A%2F%2Fv.redd.it%2F38pfkygj7t8i1",
            "https://www.reddit.com/media?url=https%3A%2F%2Fv.redd.it%2F38pfkygj7t8i1%2FDASH_720.mp4",
            "https://www.reddit.com/media?url=https%3A%2F%2Fv.redd.it.example.com%2F38pfkygj7t8i1",
            "https://www.reddit.com/media?url=https%3A%2F%2Fv.redd.it%2F",
            "https://v.redd.it/38pfkygj7t8i1",
        };
        for (String url : kept) assertEquals(url, MediaLinks.unwrap(url));
    }
}
