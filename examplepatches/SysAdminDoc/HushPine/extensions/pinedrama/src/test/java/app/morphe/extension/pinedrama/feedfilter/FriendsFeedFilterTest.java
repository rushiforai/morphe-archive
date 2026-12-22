package app.morphe.extension.pinedrama.feedfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.pinedrama.settings.Settings;

import com.ss.android.ugc.aweme.feed.model.Aweme;
import com.ss.android.ugc.aweme.feed.model.AwemeRawAd;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** What survives the Reposts list, which arrives as its own response rather than a feed list. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class FriendsFeedFilterTest {
    /** A video the ads filter can read. Nothing else is enabled while these tests run. */
    public static class Video extends Aweme {
        private final boolean advert;
        Video(boolean advert) { this.advert = advert; }
        @Override public String getAid() { return advert ? "ad" : "video"; }
        @Override public boolean isAd() { return advert; }
        @Override public boolean isSoftAd() { return false; }
        @Override public AwemeRawAd getAwemeRawAd() { return null; }
        @Override public boolean isWithPromotionalMusic() { return false; }
    }

    /** Stands in for RepostFeed: the video, or a room when the card is a LIVE one. */
    public static final class Entry {
        public Aweme aweme;
        public Object roomStruct;
        Entry(Aweme aweme) { this.aweme = aweme; }
        static Entry live() {
            Entry entry = new Entry(null);
            entry.roomStruct = new Object();
            return entry;
        }
    }

    /** Stands in for RepostFeedResponse, whose list field kept its name. */
    public static final class RepostResponse {
        public List<Entry> repostFeedData;
        RepostResponse(Entry... entries) { repostFeedData = new ArrayList<>(List.of(entries)); }
    }

    private final Map<BooleanSetting, Boolean> saved = new LinkedHashMap<>();

    @Before public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        BooleanSetting[] others = {
                Settings.HIDE_STORY, Settings.HIDE_IMAGE, Settings.HIDE_SHOP,
                Settings.HIDE_BLOCKED_SOUNDS, Settings.HIDE_PAID_PARTNERSHIP,
                Settings.HIDE_AI_GENERATED, Settings.HIDE_VERIFIED, Settings.HIDE_SERIES,
                Settings.HIDE_PLAYLIST_VIDEOS, Settings.HIDE_INSERTED_CARDS,
                Settings.HIDE_SEEN_VIDEOS, Settings.HIDE_PROMOTIONAL_MUSIC,
                Settings.HIDE_LIVE_REPLAYS,
        };
        for (BooleanSetting setting : others) {
            saved.put(setting, setting.get());
            setting.save(false);
        }
        saved.put(Settings.REMOVE_ADS, Settings.REMOVE_ADS.get());
        saved.put(Settings.HIDE_LIVE, Settings.HIDE_LIVE.get());
    }

    @After public void tearDown() {
        for (var entry : saved.entrySet()) entry.getKey().save(entry.getValue());
    }

    @Test public void anAdvertAndALiveCardAreBothDroppedFromTheRepostsList() {
        Settings.REMOVE_ADS.save(true);
        Settings.HIDE_LIVE.save(true);

        Entry ordinary = new Entry(new Video(false));
        RepostResponse response = new RepostResponse(ordinary, new Entry(new Video(true)), Entry.live());

        FeedItemsFilter.filterRepostFeed(response);

        assertEquals(1, response.repostFeedData.size());
        assertSame(ordinary, response.repostFeedData.get(0));
    }

    /** A room as a selling LIVE sends it. */
    public static final class SellingRoom {
        public boolean hasCommerceGoods = true;
    }

    /** A LIVE card that is selling goes with Hide Shop, others stay. */
    @Test public void aSellingLiveCardGoesWithTheShopSwitchAlone() {
        Settings.REMOVE_ADS.save(false);
        Settings.HIDE_LIVE.save(false);
        Settings.HIDE_SHOP.save(true);
        Entry selling = Entry.live();
        selling.roomStruct = new SellingRoom();
        Entry ordinary = Entry.live();

        RepostResponse response = new RepostResponse(selling, ordinary);
        FeedItemsFilter.filterRepostFeed(response);

        assertEquals(1, response.repostFeedData.size());
        assertSame(ordinary, response.repostFeedData.get(0));
    }

    @Test public void aLiveCardStaysWhenThatSwitchIsOff() {
        Settings.REMOVE_ADS.save(true);
        Settings.HIDE_LIVE.save(false);

        RepostResponse response = new RepostResponse(new Entry(new Video(false)), Entry.live());
        FeedItemsFilter.filterRepostFeed(response);
        assertEquals(2, response.repostFeedData.size());
    }

    @Test public void nothingIsTouchedWhenEveryFilterIsOff() {
        Settings.REMOVE_ADS.save(false);
        Settings.HIDE_LIVE.save(false);

        RepostResponse response = new RepostResponse(new Entry(new Video(true)));
        List<Entry> before = response.repostFeedData;

        FeedItemsFilter.filterRepostFeed(response);
        assertSame("the list is left exactly as it arrived", before, response.repostFeedData);
    }

    @Test public void aResponseWithNothingToReadIsSurvivable() {
        Settings.REMOVE_ADS.save(true);
        Settings.HIDE_LIVE.save(false);

        RepostResponse empty = new RepostResponse();
        List<Entry> before = empty.repostFeedData;
        FeedItemsFilter.filterRepostFeed(empty);
        assertSame(before, empty.repostFeedData);

        FeedItemsFilter.filterRepostFeed(null);
        FeedItemsFilter.filterRepostFeed(new Object());

        RepostResponse odd = new RepostResponse(new Entry(null));
        FeedItemsFilter.filterRepostFeed(odd);
        assertEquals(1, odd.repostFeedData.size());
    }

    @Test public void everyEntryCanBeDroppedWhenTheyAllMatch() {
        Settings.REMOVE_ADS.save(true);
        Settings.HIDE_LIVE.save(false);

        RepostResponse response = new RepostResponse(new Entry(new Video(true)), new Entry(new Video(true)));
        FeedItemsFilter.filterRepostFeed(response);
        assertTrue("a page of adverts leaves nothing, and the next page loads",
                response.repostFeedData.isEmpty());
    }
}
