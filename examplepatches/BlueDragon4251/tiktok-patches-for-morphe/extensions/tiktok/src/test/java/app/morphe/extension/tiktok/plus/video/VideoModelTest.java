package app.morphe.extension.tiktok.plus.video;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class VideoModelTest {
    private static class Creator {
        private String uid = "2301", uniqueId = "test.example";
        private boolean isPrivateAccount;
        private boolean forcePrivateAccount;
        public boolean isPrivateAccount() { return isPrivateAccount; }
    }

    private static class Status {
        private int privateStatus;
        private boolean deleted;
        private boolean prohibited, selfSee, inReviewing;
        public int getPrivateStatus() { return privateStatus; }
        public boolean isDelete() { return deleted; }
    }

    private static class Episode {
        private long currentEpisode;
    }

    private static class Mix {
        private String mixId = "90876";
        private final Episode statis = new Episode();
    }

    private static class Post {
        private final String aid;
        private final String desc;
        private Status status = new Status();
        private final Creator author = new Creator();
        private Mix mixInfo;
        private final Video video = new Video();
        private boolean ad;
        private Embedded captionStruct;
        Post(String aid, String desc) { this.aid = aid; this.desc = desc; }
        public String getAid() { return aid; }
        public String getDesc() { return desc; }
        public Video getVideo() { return video; }
    }

    private static class Video {
        private final Captions captionModel = new Captions();
        public Captions getCaptionModel() { return captionModel; }
    }

    private static class Captions {
        private List<Track> captionList;
    }

    private static class Embedded {
        private List<Utterance> utterances;
    }

    private static class Utterance {
        private final long startTimeMs;
        private final long endTimeMs;
        private final String text;
        Utterance(long start, long end, String text) {
            startTimeMs = start;
            endTimeMs = end;
            this.text = text;
        }
    }

    private static class Track {
        private String languageCode = "de-DE";
        private String url;
        private List<String> urlList;
    }

    @Test public void captionHostsAreRestrictedAndQueryIsNeverRewritten() {
        String signed = "https://v16.tiktokcdn.com/path%2Ftrack?foo=2&signature=a%2Fb%3D&foo=1";
        URI uri = CaptionTrack.allowed(signed);
        assertNotNull(uri);
        assertEquals(signed, uri.toString());
        for (String bad : Arrays.asList("https://tiktokcdn.com.invalid/test",
                "http://v16.tiktokcdn.com/plain", "https://tiktokcdn.com@evil.example/a",
                "https://invalid@v16.tiktokcdn.com/a", "https://v16.tiktokcdn.com:23/a",
                "https://v16.tiktokcdn.com/abc#test", "https://10.0.0.1/x", "file:///test"))
            assertNull(CaptionTrack.allowed(bad));
        Post post = new Post("13", "A test");
        Track track = new Track();
        track.url = "https://invalid.example/path";
        track.urlList = Arrays.asList("not a url", signed);
        post.video.captionModel.captionList = Arrays.asList(track, new Track());
        List<CaptionTrack> tracks = CaptionTrack.tracks(post);
        assertEquals(1, tracks.size());
        assertEquals("de-DE", tracks.get(0).language);
        assertFalse(tracks.get(0).toString().contains("signature"));
    }

    @Test(expected = IOException.class)
    public void oversizeSubtitleStreamAbortsEvenWithoutContentLength() throws Exception {
        CaptionTrack.readBody(new ByteArrayInputStream(new byte[1_048_577]));
    }

    @Test public void captionModelMayArriveAfterBindingAndOfferMultipleLanguages() {
        Post post = new Post("13", "A test");
        assertTrue(CaptionTrack.tracks(post).isEmpty());
        Track de = new Track(), en = new Track();
        de.url = "https://v1.tiktokcdn-eu.com/d.vtt";
        en.url = "https://v1.tiktokcdn-us.com/e.vtt";
        en.languageCode = "en";
        post.video.captionModel.captionList = Arrays.asList(de, null, en);
        assertEquals(2, CaptionTrack.tracks(post).size());
        assertEquals("en", CaptionTrack.tracks(post).get(1).language);
    }

    @Test public void inlineTimingIsRequiredAndDescriptionIsNeverUsedForSeeking() {
        Post post = new Post("15", "Not a subtitle");
        assertTrue(CaptionTrack.embedded(post).empty());
        post.captionStruct = new Embedded();
        post.captionStruct.utterances = Arrays.asList(null,
                new Utterance(3000, 4000, "Second line"), new Utterance(1, 1500, "First line"),
                new Utterance(20, 10, "Invalid timing"));
        Transcript subtitles = CaptionTrack.embedded(post);
        assertEquals(2, subtitles.find("").size());
        assertEquals(1L, subtitles.find("line").get(0).start);
        assertTrue(subtitles.find("subtitle").isEmpty());
    }

    @Test public void publicSeriesAreSortedDeduplicatedAndScopedByAuthor() {
        SeriesIndex index = new SeriesIndex();
        SeriesIndex.Post selected = index.remember(new Post("1", "Die längste Nacht · Folge 7"));
        Post other = new Post("2", "Die längste Nacht · Folge 5");
        other.author.uid = "45";
        index.remember(other);
        index.remember(new Post("3", "Der andere Film #folge5"));
        index.remember(new Post("4", "Die langste Nacht #teil9 #fyp"));
        index.remember(new Post("4", "Die langste Nacht #teil9 #fyp"));
        index.remember(new Post("5", "Die längste Nacht • PT. 06/10"));
        List<SeriesIndex.Post> parts = index.find(selected);
        assertEquals(2, parts.size());
        assertEquals(6, parts.get(0).number);
        assertEquals(9, parts.get(1).number);
        assertEquals("https://www.tiktok.com/@test.example/video/5", parts.get(0).link());
        index.clear();
        assertTrue(index.find(selected).isEmpty());
    }

    @Test public void storytimeMatchesOnlyWithSameCreatorAndSharedTitle() {
        SeriesIndex index = new SeriesIndex();
        SeriesIndex.Post current = index.remember(new Post("1", "Storytime Part 7"));
        index.remember(new Post("2", "Storytime #part8 #foryou"));
        index.remember(new Post("3", "Part 9 #fyp"));
        index.remember(new Post("4", "Different title #part3"));
        assertEquals(1, index.find(current).size());
        assertNull(index.remember(new Post("5", "Apartment 1 · depart 7")));
        assertNull(index.remember(new Post("6", "Partner 3 · Teilnotiz 7")));
    }

    @Test public void playlistIdsTakePriorityAndSupplyUnlabelledEpisodes() {
        SeriesIndex index = new SeriesIndex();
        Post first = new Post("10", "Unlabelled episode");
        first.mixInfo = new Mix();
        first.mixInfo.statis.currentEpisode = 1;
        SeriesIndex.Post selected = index.remember(first);
        assertEquals(1, selected.number);
        Post second = new Post("11", "A different name, pt 2");
        second.mixInfo = new Mix();
        index.remember(second);
        Post other = new Post("12", "Unlabelled episode – part 3");
        other.mixInfo = new Mix();
        other.mixInfo.mixId = "990";
        index.remember(other);
        assertEquals(1, index.find(selected).size());
        assertEquals("11", index.find(selected).get(0).aid);
    }

    @Test public void unknownAndPrivateVisibilityAreExcludedAndRebindingRemovesOldEntries() {
        SeriesIndex index = new SeriesIndex();
        SeriesIndex.Post first = index.remember(new Post("1", "Café trip part 1"));
        Post next = new Post("2", "Café trip part 2");
        index.remember(next);
        assertEquals(1, index.find(first).size());
        next.status.privateStatus = 2;
        assertNull(index.remember(next));
        assertTrue(index.find(first).isEmpty());
        next.status.privateStatus = 0;
        next.status.deleted = true;
        assertNull(index.remember(next));
        next.status = new Status();
        next.author.isPrivateAccount = true;
        assertNull(index.remember(next));
        next.author.isPrivateAccount = false;
        next.status = null;
        assertNull(index.remember(next));
        assertNull(index.remember(new Post("3?tail", "Café trip part 3")));
        assertNull(index.remember(null));
    }

    @Test public void seriesCacheIsBounded() {
        SeriesIndex index = new SeriesIndex();
        SeriesIndex.Post current = index.remember(new Post("99999", "Mountain trip part 1"));
        for (int i = 2; i < SeriesIndex.CAPACITY + 6; i++)
            index.remember(new Post(String.valueOf(i), "Mountain trip part " + i));
        assertEquals(SeriesIndex.CAPACITY, index.find(current).size());
        assertEquals(6, index.find(current).get(0).number);
    }

    @Test public void rejectsRestrictedPostsAdsAndLinksToTheSameReboundVideo() {
        SeriesIndex index = new SeriesIndex();
        Post item = new Post("15", "Garden tour Part 2");
        item.status.prohibited = true;
        assertNull(index.remember(item));
        item.status = new Status();
        item.status.selfSee = true;
        assertNull(index.remember(item));
        item.status = new Status();
        item.status.inReviewing = true;
        assertNull(index.remember(item));
        item.status = new Status();
        item.author.forcePrivateAccount = true;
        assertNull(index.remember(item));
        item.author.forcePrivateAccount = false;
        item.ad = true;
        assertNull(index.remember(item));
        item.ad = false;
        SeriesIndex.Post selected = index.remember(item);
        assertNotNull(selected);
        index.remember(new Post("15", "Garden tour Part 3"));
        assertTrue(index.find(selected).isEmpty());
    }

    private static class Player {
        float seekPosition = -1;
        public int getDuration() { return 10000; }
        public void seek(float progress) { seekPosition = progress; }
    }

    private static class Panel {
        private final Player playerManager = new Player();
        public Post getCurrentAweme() { return new Post("47", ""); }
        public Player getPlayerManager() { return playerManager; }
    }

    @Test public void seekIsBoundToCurrentPostAndUsesPercentOfVideo() {
        Panel panel = new Panel();
        assertNull(PlaybackBridge.player(panel, "48"));
        assertSame(panel.playerManager, PlaybackBridge.player(panel, "47"));
        assertTrue(PlaybackBridge.seek(panel.playerManager, 3250));
        assertEquals(32.5f, panel.playerManager.seekPosition, .0001f);
        assertFalse(PlaybackBridge.seek(panel.playerManager, -1));
        assertTrue(PlaybackBridge.seek(panel.playerManager, 0));
        assertEquals(0f, panel.playerManager.seekPosition, .0001f);
        assertFalse(PlaybackBridge.seek(panel.playerManager, 10000));
        assertFalse(PlaybackBridge.seek(null, 10));
    }

    @Test public void twentySecondClipSeeksToLeadInThenReplaysAtCueStart() {
        Transcript track = new Transcript();
        track.add(13000, 14700, "Das Game");
        Transcript.Cue cue = track.find("game").get(0);
        Player player = new Player() {
            @Override public int getDuration() { return 20000; }
        };
        assertTrue(PlaybackBridge.seek(player, cue.jumpTo()));
        assertEquals(55f, player.seekPosition, .0001f);

        PlaybackBridge.Replay once = new PlaybackBridge.Replay(cue);
        assertFalse(once.due(11100, 200));
        assertTrue(once.due(14750, 3850));
        assertTrue(PlaybackBridge.seek(player, cue.start));
        assertEquals(65f, player.seekPosition, .0001f);
        assertFalse(once.due(14750, 5600));
    }
}
