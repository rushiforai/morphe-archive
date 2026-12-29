package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class SongCacheTest {
    @Rule public TemporaryFolder storage = new TemporaryFolder();

    private SongCache cache(String country, RecommendationEngine.Catalog catalog) {
        return new SongCache(storage.getRoot(), new AppleMusicSearch(country, catalog));
    }

    private static RecommendationEngine.Catalog catalog(int id) {
        return url -> {
            if (url.contains("/rss/")) {
                return new JSONObject("{feed:{entry:[{id:{attributes:{'im:id':'" + id + "'}}}]}}");
            }
            return new JSONObject("{results:[{wrapperType:'track',kind:'song',isStreamable:true,"
                    + "trackId:" + id + ",trackName:'群青',artistName:'YOASOBI',primaryGenreName:'J-Pop',"
                    + "collectionName:'THE BOOK - EP',artworkUrl100:'https://is1.mzstatic.com/100x100.jpg'}]}");
        };
    }

    @Test public void reopenedCacheUsesNormalizedAlbumAndGenreWithoutNetwork() throws Exception {
        cache("JP", catalog(1)).find("ＹＯＡＳＯＢＩ", "The　 Book - EP");
        cache("jp", catalog(2)).chart("J-Pop");

        SongCache offline = cache("jp", url -> { throw new AssertionError(url); });
        Song song = offline.find("yoasobi", "THE BOOK").get(0);

        assertEquals("https://music.apple.com/jp/song/1", song.url);
        assertEquals("群青", song.title);
        assertEquals("YOASOBI", song.artist);
        assertEquals("THE BOOK - EP", song.album);
        assertEquals("J-Pop", song.genre);
        assertEquals("https://is1.mzstatic.com/300x300.jpg", song.artwork);
        assertEquals("2", offline.chart("Jポップ").get(0).id);
    }

    @Test public void storefrontArtistAlbumAndGenreRemainSeparate() throws Exception {
        cache("jp", catalog(1)).find("YOASOBI", null);
        cache("jp", catalog(2)).chart("J-Pop");

        SongCache jp = cache("jp", catalog(3));
        SongCache us = cache("us", catalog(4));

        assertEquals("3", jp.find("YOASOBI", "THE BOOK").get(0).id);
        assertTrue(jp.find("Other Artist", "").isEmpty());
        assertEquals("3", jp.chart("Pop").get(0).id);
        assertEquals("4", us.find("YOASOBI", "").get(0).id);
        assertEquals("4", us.chart("J-Pop").get(0).id);
    }

    @Test public void chartsExpireAfterOneDayAndArtistsAfterSeven() throws Exception {
        SongCache first = cache("jp", catalog(1));
        first.find("YOASOBI", "");
        first.chart("J-Pop");
        SongCache next = cache("jp", catalog(2));

        ageEntries(25);
        assertEquals("2", next.chart("J-Pop").get(0).id);
        assertEquals("1", next.find("YOASOBI", "").get(0).id);
        ageEntries(169);
        assertEquals("2", next.find("YOASOBI", "").get(0).id);
    }

    private void ageEntries(int hours) {
        long timestamp = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(hours);
        for (File file : storage.getRoot().listFiles()[0].listFiles()) {
            assertTrue(file.setLastModified(timestamp));
        }
    }

    @Test public void cacheEvictsTheOldestMatchAtCapacity() throws Exception {
        cache("jp", catalog(1)).find("YOASOBI", "");
        ageEntries(1);
        JSONObject results = catalog(2).get("search");
        SongCache cache = cache("jp", url -> results);

        for (int i = 0; i < 96; i++) {
            String album = "Album " + i;
            results.getJSONArray("results").getJSONObject(0).put("collectionName", album);
            cache.find("YOASOBI", album);
        }

        SongCache next = cache("jp", catalog(3));
        assertEquals("2", next.find("YOASOBI", "Album 95").get(0).id);
        assertEquals("3", next.find("YOASOBI", "").get(0).id);
    }

    @Test public void corruptEntryIsReplacedWithFreshMatch() throws Exception {
        cache("jp", catalog(1)).find("YOASOBI", "");
        File entry = storage.getRoot().listFiles()[0].listFiles()[0];
        byte[] bytes = Files.readAllBytes(entry.toPath());
        bytes[bytes.length - 1] ^= 1;
        Files.write(entry.toPath(), bytes);

        cache("jp", catalog(2)).find("YOASOBI", "");

        assertEquals("2", cache("jp", catalog(3)).find("YOASOBI", "").get(0).id);
    }

    @Test public void emptyResultsAndFailuresAllowRetry() throws Exception {
        SongCache empty = cache("jp", url -> new JSONObject("{results:[]}"));
        SongCache failed = cache("jp", url -> { throw new IOException(); });
        assertTrue(empty.find("YOASOBI", "").isEmpty());
        assertThrows(IOException.class, () -> failed.find("YOASOBI", ""));

        assertEquals("1", cache("jp", catalog(1)).find("YOASOBI", "").get(0).id);
    }

    @Test public void unavailableCacheDirectoryStillReturnsMatches() throws Exception {
        SongCache cache = new SongCache(storage.newFile(), new AppleMusicSearch("jp", catalog(1)));

        assertEquals("1", cache.find("YOASOBI", "").get(0).id);
    }
}
