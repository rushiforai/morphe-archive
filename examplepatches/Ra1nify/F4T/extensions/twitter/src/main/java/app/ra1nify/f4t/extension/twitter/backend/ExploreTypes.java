package app.ra1nify.f4t.extension.twitter.backend;

import app.ra1nify.f4t.extension.twitter.ListModel;
import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.UserModel;

import java.util.ArrayList;
import java.util.List;

/** Host-agnostic DTOs for the server-driven Explore page. */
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
}
