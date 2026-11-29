package tv.twitch.android.models.feed;

/** The places Home's feed pages show, named as in Twitch. */
public abstract class FeedLocation {
    public static final class Live extends FeedLocation {
    }

    public static final class LiveCategory extends FeedLocation {
    }

    public static final class LiveCollection extends FeedLocation {
    }

    public static final class Clips extends FeedLocation {
    }

    public static final class ClipsCategory extends FeedLocation {
    }

    public static final class Esports extends FeedLocation {
    }
}
