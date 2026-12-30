package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class FeedVideosTest {

    enum Group { NEWS_GROUP, VIDEO_GROUP, INFLUENCER_VIDEO_GROUP, SHORTS_GROUP }

    @Test
    public void onlyShortsAndInfluencersHaveASwitch() {
        assertEquals(FeedVideos.HIDE_SHORTS, FeedVideos.featureFor(Group.SHORTS_GROUP.name()));
        assertEquals(FeedVideos.HIDE_INFLUENCERS, FeedVideos.featureFor(Group.INFLUENCER_VIDEO_GROUP.name()));
        assertNull(FeedVideos.featureFor(Group.NEWS_GROUP.name()));
        assertNull(FeedVideos.featureFor(Group.VIDEO_GROUP.name()));
    }

    @Test
    public void groupsWithoutASwitchAndNullPassThrough() {
        assertSame(Group.NEWS_GROUP, FeedVideos.group(Group.NEWS_GROUP));
        assertNull(FeedVideos.group(null));
    }
}
