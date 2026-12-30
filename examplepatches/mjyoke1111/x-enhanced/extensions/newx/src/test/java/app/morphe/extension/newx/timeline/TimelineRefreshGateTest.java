package app.morphe.extension.newx.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class TimelineRefreshGateTest {
    private enum FakeTimeline {
        FOR_YOU,
        FOLLOWING,
        RANKED_FOLLOWING,
        LIST_POSTS,
        TOPIC,
        COMMUNITY_DETAIL_POSTS,
        DEVICE_FOLLOW,
        NOTIFICATIONS,
        BOOKMARKS,
        SEARCH,
        EXPLORE,
        CONVERSATION,
        USER_PROFILE_POSTS_ONLY,
    }

    @Before
    @After
    public void drainTokens() {
        TimelineRefreshGate.consumePostDeepLink();
        TimelineRefreshGate.consumeForYouFilterRefresh();
    }

    @Test
    public void suppressionModeAllowlistsOnlySupportedTimelines() {
        assertEquals(TimelineRefreshGate.SUPPRESSION_FOR_YOU,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.FOR_YOU));
        assertEquals(TimelineRefreshGate.SUPPRESSION_ALWAYS,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.FOLLOWING));
        assertEquals(TimelineRefreshGate.SUPPRESSION_ALWAYS,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.RANKED_FOLLOWING));
        assertEquals(TimelineRefreshGate.SUPPRESSION_ALWAYS,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.LIST_POSTS));
        assertEquals(TimelineRefreshGate.SUPPRESSION_ALWAYS,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.TOPIC));
        assertEquals(TimelineRefreshGate.SUPPRESSION_ALWAYS,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.COMMUNITY_DETAIL_POSTS));
        assertEquals(TimelineRefreshGate.SUPPRESSION_DEVICE_FOLLOW,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.DEVICE_FOLLOW));

        // Notifications, Bookmarks, Search, Explore, Profiles, and Post Detail are NOT suppressed.
        assertEquals(TimelineRefreshGate.SUPPRESSION_NONE,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.NOTIFICATIONS));
        assertEquals(TimelineRefreshGate.SUPPRESSION_NONE,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.BOOKMARKS));
        assertEquals(TimelineRefreshGate.SUPPRESSION_NONE,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.SEARCH));
        assertEquals(TimelineRefreshGate.SUPPRESSION_NONE,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.EXPLORE));
        assertEquals(TimelineRefreshGate.SUPPRESSION_NONE,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.CONVERSATION));
        assertEquals(TimelineRefreshGate.SUPPRESSION_NONE,
                TimelineRefreshGate.timelineSuppressionMode(FakeTimeline.USER_PROFILE_POSTS_ONLY));
        assertEquals(TimelineRefreshGate.SUPPRESSION_NONE,
                TimelineRefreshGate.timelineSuppressionMode(null));
    }

    @Test
    public void bellNotificationsIdentityMatchesOnlyAllTab() {
        assertTrue(TimelineRefreshGate.isBellNotificationsIdentity("DEVICE_FOLLOW101_All"));
        assertFalse(TimelineRefreshGate.isBellNotificationsIdentity("DEVICE_FOLLOW101_Verified"));
        assertFalse(TimelineRefreshGate.isBellNotificationsIdentity("OTHER_All"));
        assertFalse(TimelineRefreshGate.isBellNotificationsIdentity(null));
    }

    @Test
    public void forYouFilterRefreshTokenIsScopedToForYouTimeline() {
        TimelineRefreshGate.markForYouFilterRefresh();

        // Non-For-You timelines must NOT consume the pending For You refresh token.
        assertFalse(TimelineRefreshGate.isForYouFilterRefreshPending(FakeTimeline.FOLLOWING));
        assertFalse(TimelineRefreshGate.consumeForYouFilterRefresh(FakeTimeline.FOLLOWING));
        assertFalse(TimelineRefreshGate.consumeForYouFilterRefresh(FakeTimeline.NOTIFICATIONS));

        // For You sees and consumes the token exactly once.
        assertTrue(TimelineRefreshGate.isForYouFilterRefreshPending(FakeTimeline.FOR_YOU));
        assertTrue(TimelineRefreshGate.consumeForYouFilterRefresh(FakeTimeline.FOR_YOU));
        assertFalse(TimelineRefreshGate.consumeForYouFilterRefresh(FakeTimeline.FOR_YOU));
    }

    @Test
    public void postDeepLinkDetectsHttpsAndCustomSchemeStatusUris() {
        assertTrue(TimelineRefreshGate.isPostDeepLinkUriParts("https", "x.com", "/jack/status/12345"));
        assertTrue(TimelineRefreshGate.isPostDeepLinkUriParts("https", "twitter.com", "/jack/statuses/12345"));
        assertTrue(TimelineRefreshGate.isPostDeepLinkUriParts("twitter", "status", ""));
        assertTrue(TimelineRefreshGate.isPostDeepLinkUriParts("TWITTER", "STATUS", null));
        assertTrue(TimelineRefreshGate.isPostDeepLinkUriParts("x", "status", ""));
        assertFalse(TimelineRefreshGate.isPostDeepLinkUriParts("twitter", "timeline", ""));
        assertFalse(TimelineRefreshGate.isPostDeepLinkUriParts("https", "x.com", "/home"));
    }
}
