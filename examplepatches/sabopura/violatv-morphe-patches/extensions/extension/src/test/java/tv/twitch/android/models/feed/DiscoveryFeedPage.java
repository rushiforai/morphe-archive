package tv.twitch.android.models.feed;

/** Home's pages, named as in Twitch. */
public abstract class DiscoveryFeedPage {
    public static final class FollowingPage extends DiscoveryFeedPage {
    }

    public static final class FeedLocationPage extends DiscoveryFeedPage {
        private final FeedLocation location;

        public FeedLocationPage(FeedLocation location) {
            this.location = location;
        }

        public FeedLocation getFeedLocation() {
            return location;
        }
    }
}
