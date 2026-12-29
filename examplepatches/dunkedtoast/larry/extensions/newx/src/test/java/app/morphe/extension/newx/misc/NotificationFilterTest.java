package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NotificationFilterTest {
    @Test
    public void dropsRecommendationsTopicsNewsAndAds() {
        for (String kind : new String[]{"recommendations_2", "recommendations_high_priority_2", "topics", "topics_high_priority", "news", "ads"}) {
            assertTrue(kind, NotificationFilter.isUnwantedChannel("1234-" + kind));
        }
    }

    @Test
    public void keepsWhatIsAboutYou() {
        for (String kind : new String[]{"generic", "engagement", "people_v2", "tweet_notifications_silent_v2", "dms_v2", "spaces",
                "av_call", "emergency_alerts", "posts-processing", "dm-uploads", "offline-video-downloads"}) {
            assertFalse(kind, NotificationFilter.isUnwantedChannel("1234-" + kind));
        }
        assertFalse(NotificationFilter.isUnwantedChannel("piko_newx_crash"));
        assertFalse(NotificationFilter.isUnwantedChannel(null));
    }
}
