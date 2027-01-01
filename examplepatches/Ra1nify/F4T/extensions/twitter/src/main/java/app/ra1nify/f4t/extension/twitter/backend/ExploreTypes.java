package app.ra1nify.f4t.extension.twitter.backend;

import app.ra1nify.f4t.extension.twitter.ListModel;
import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.UserModel;

import java.util.ArrayList;
import java.util.List;

/** Explore page data models. */
public final class ExploreTypes {

    private ExploreTypes() {
    }

    public static final class ExploreTab {
        public String id = "";
        public String title = "";
        public String icon = "";
        public String timelineId = "";
        public String section = "";

        public ExploreTab() {
        }

        public ExploreTab(String id, String title, String icon, String timelineId) {
            this.id = id != null ? id : "";
            this.title = title != null ? title : "";
            this.icon = icon != null ? icon : "";
            this.timelineId = timelineId != null ? timelineId : "";
        }
    }

    public static final class ExploreFeed {
        public final List<TweetModel> tweets = new ArrayList<>();
        public final List<UserModel> users = new ArrayList<>();
        public final List<ListModel> lists = new ArrayList<>();
        public final List<BackendTypes.TrendItem> trends = new ArrayList<>();
        public String bottomCursor = "";
        public String topCursor = "";
    }

    /** One league entry from SportsHubBySportQuery (leagues[]). */
    public static final class SportsLeagueItem {
        public String leagueKey = "";
        public String abbreviation = "";
        public String logoUrl = "";
        public String timelineId = "";
        public String liveEventName = "";
        public String featuredEventId = "";
        public long startsAtMs;
        public long endsAtMs;

        /** True while the featured live event is running. */
        public boolean isLive() {
            long now = System.currentTimeMillis();
            return endsAtMs > now && (startsAtMs <= 0L || startsAtMs <= now);
        }
    }
}
