/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import com.tumblr.rumblr.model.BlazedPost;
import com.tumblr.rumblr.model.Display;
import com.tumblr.rumblr.model.GenericButton;
import com.tumblr.rumblr.model.Option;
import com.tumblr.rumblr.model.Options;
import com.tumblr.rumblr.model.RelatedBlogsJsonAdapter;
import com.tumblr.rumblr.model.SponsoredState;
import com.tumblr.rumblr.model.TimelineObject;
import com.tumblr.rumblr.model.link.ActionLink;
import com.tumblr.rumblr.model.link.Link;
import com.tumblr.rumblr.model.link.WebLink;
import com.tumblr.rumblr.model.TimelineObjectType;
import com.tumblr.rumblr.model.Timelineable;
import com.tumblr.rumblr.model.post.DisplayType;
import com.tumblr.rumblr.model.post.blocks.BlockAskLayout;
import com.tumblr.rumblr.model.post.blocks.ImageBlock;
import com.tumblr.rumblr.model.post.blocks.TextBlock;
import com.tumblr.rumblr.model.post.blocks.VideoBlock;
import com.tumblr.rumblr.response.CommunityHubResponseJsonAdapter;
import com.tumblr.rumblr.response.SearchResultsResponseJsonAdapter;
import com.tumblr.rumblr.response.WrappedTimelineResponseJsonAdapter;
import com.tumblr.rumblr.response.timeline.BlogSearchResponseJsonAdapter;
import com.tumblr.rumblr.response.timeline.LikesResponseJsonAdapter;
import com.tumblr.rumblr.response.timeline.PostsResponseJsonAdapter;
import com.tumblr.rumblr.response.timeline.TimelineResponseJsonAdapter;

import android.os.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtumblr.extension.tumblr.rootmute.HushAccountIdentity;
import app.hushtumblr.extension.tumblr.rootmute.HushDashboardTimeline;
import app.hushtumblr.extension.tumblr.rootmute.MatureAccountsForTests;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;

/** Timeline objects built from the stand-ins in {@code com.tumblr.rumblr.model}. */
public final class TimelineItems {
    private TimelineItems() {}

    /** An item of [type] with no Sponsored label. */
    public static TimelineObject of(TimelineObjectType type) {
        return new TimelineObject(new Item(type), false);
    }

    public static TimelineObject post() {
        return of(TimelineObjectType.POST);
    }

    /** A plain post Tumblr is asked to label Sponsored. */
    public static TimelineObject sponsoredPost() {
        return new TimelineObject(new Item(TimelineObjectType.POST), true);
    }

    /**
     * A plain post the server tells Tumblr to show with a display block saying [sponsored] and the
     * display type [type], either left out when null. A paid Blaze post is a post served as
     * sponsored this way.
     */
    public static TimelineObject postServed(SponsoredState sponsored, DisplayType type) {
        return new TimelineObject(new Item(TimelineObjectType.POST), false,
                sponsored == null ? null : new Display(sponsored), type);
    }

    /** The "Follow <blog>" button between a blog's posts, whose tap follows the blog. */
    public static TimelineObject followButton() {
        return new TimelineObject(new GenericButton(new ActionLink()), false);
    }

    /** A button the server sends that opens a page. */
    public static TimelineObject webButton() {
        return new TimelineObject(new GenericButton(new WebLink()), false);
    }

    /** An item whose payload throws when its kind is read. */
    public static TimelineObject unreadable() {
        return new TimelineObject(new Item(null) {
            @Override
            public TimelineObjectType getTimelineObjectType() {
                throw new IllegalStateException("a payload that can't say what it is");
            }
        }, false);
    }

    /**
     * A carousel holding [children]. The filter reads a carousel's items through a stub the patch
     * writes, so this also has the filter read them from here.
     */
    public static TimelineObject carousel(TimelineObjectType type, TimelineObject... children) {
        TimelineFilter.carouselItemsForTests = payload -> ((Carousel) payload).children;
        return new TimelineObject(new Carousel(type, Arrays.asList(children)), false);
    }

    /** PausedHooksTest's probe for Hide ads: true when a page with an ad comes back without it. */
    public static boolean aPageLosesItsAd() {
        return aPageLoses(TimelineObjectType.GEMINI_AD);
    }

    /** PausedHooksTest's probe for Hide suggested blogs. */
    public static boolean aPageLosesItsBlogCard() {
        return aPageLoses(TimelineObjectType.BLOG_CARD);
    }

    /** PausedHooksTest's probe for Hide suggested communities. */
    public static boolean aPageLosesItsCommunityCard() {
        return aPageLoses(TimelineObjectType.COMMUNITY_CARD);
    }

    /** PausedHooksTest's probe for Hide suggested tags. */
    public static boolean aPageLosesItsTagCarousel() {
        return aPageLoses(carousel(TimelineObjectType.CAROUSEL, of(TimelineObjectType.TAG_CAROUSEL_CARD)));
    }

    /** PausedHooksTest's probe for Hide the followed tags row. */
    public static boolean aPageLosesItsFollowedTagsRow() {
        return aPageLoses(carousel(TimelineObjectType.CAROUSEL, of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD)));
    }

    /** PausedHooksTest's probe for Hide Watch it rows. */
    public static boolean aPageLosesItsWatchItRow() {
        return aPageLoses(TimelineObjectType.VIDEO_HUBS_ROW);
    }

    public static boolean aPageLosesItsMorePostsRow() {
        return aPageLoses(TimelineObjectType.CHICLET_ROW);
    }

    /** True when a page with an item of [type] between two posts comes back without it. */
    private static boolean aPageLoses(TimelineObjectType type) {
        return aPageLoses(of(type));
    }

    /** True when a dashboard page with [item] between two posts comes back without it. */
    private static boolean aPageLoses(TimelineObject item) {
        List<Object> page = Arrays.asList(post(), item, post());
        return onTheDashboard(page).size() == 2;
    }

    /**
     * What the filter makes of [page] while Tumblr parses a page of the dashboard, or of any other
     * feed that loads the same response. The filter tells feeds from search results by the adapter
     * on the call stack, so the call goes through a class with that adapter's name.
     */
    public static List<?> onTheDashboard(List<?> page) {
        return WrappedTimelineResponseJsonAdapter.fromJson(() -> TimelineFilter.filter(page));
    }

    /** What the filter makes of [page] while Tumblr parses a page of a tag's posts. */
    public static List<?> onATagPage(List<?> page) {
        return CommunityHubResponseJsonAdapter.fromJson(() -> TimelineFilter.filter(page));
    }

    /** What the filter makes of [page] while Tumblr parses a page of a blog's posts. */
    public static List<?> onABlog(List<?> page) {
        return PostsResponseJsonAdapter.fromJson(() -> TimelineFilter.filter(page));
    }

    /** What the filter makes of [page] while Tumblr parses a page of a blog's Comments tab. */
    public static List<?> onBlogComments(List<?> page) {
        return TimelineResponseJsonAdapter.fromJson(() -> TimelineFilter.filter(page));
    }

    /**
     * What the filter makes of [page] while Tumblr parses a blog tag/text search page
     * ({@code BlogSearchResponse}), whose subclass constructor runs {@link TimelineFilter#filterKept}
     * before handing the filtered list to {@code TimelineResponse.<init>}'s {@link TimelineFilter#filter}.
     */
    public static List<?> inBlogSearch(List<?> page) {
        return BlogSearchResponseJsonAdapter.fromJson(() -> TimelineFilter.filter(TimelineFilter.filterKept(page)));
    }

    /** What the filter makes of [page] while Tumblr parses a page of likes. */
    public static List<?> inLikes(List<?> page) {
        return LikesResponseJsonAdapter.fromJson(() -> TimelineFilter.filter(page));
    }

    /** What the filter makes of [page] while Tumblr parses a page of any tab of a search. */
    public static List<?> inSearchResults(List<?> page) {
        return SearchResultsResponseJsonAdapter.fromJson(() -> TimelineFilter.filter(page));
    }

    /**
     * What the filter makes of [page] as the blogs offered beside a blog card, when that card is
     * itself in a page of search results or, with [inSearch] false, in a dashboard page.
     */
    public static List<?> besideABlogCard(List<?> page, boolean inSearch) {
        return inSearch
                ? SearchResultsResponseJsonAdapter.fromJson(
                        () -> RelatedBlogsJsonAdapter.fromJson(() -> TimelineFilter.filter(page)))
                : WrappedTimelineResponseJsonAdapter.fromJson(
                        () -> RelatedBlogsJsonAdapter.fromJson(() -> TimelineFilter.filter(page)));
    }

    /** A post Tumblr's model would carry, with [blocks] as its own content and no trail. */
    public static TimelineObject postWith(Object... blocks) {
        return new TimelineObject(new Post(Arrays.asList(blocks), null, null, null, null), false);
    }

    /** An answered ask made of [blocks], laid out as an ask, as the ask layout bridge makes it. */
    public static TimelineObject askWith(Object... blocks) {
        return new TimelineObject(new AskPost(Arrays.asList(blocks), null, ASK_LAYOUT), false);
    }

    /** A reblog of an answered ask made of [original], adding [added] of its own: the ask is in its trail. */
    public static TimelineObject reblogOfAsk(List<?> original, Object... added) {
        List<HushTrail> trail = Collections.singletonList(new AskTrail(original));
        return new TimelineObject(new AskPost(Arrays.asList(added), trail, null), false);
    }

    /** PausedHooksTest's probe for Hide asks. */
    public static boolean aDashboardLosesAnAsk() {
        return aDashboardScreenLoses(askWith(new TextBlock("anon asked"), new TextBlock("and the answer")));
    }

    private static final List<?> ASK_LAYOUT = Collections.singletonList(new BlockAskLayout());

    /** A post that also answers its layout, as the ask layout bridge makes Tumblr's. */
    static class AskPost extends Post implements HushLayout {
        private final List<?> layout;

        AskPost(List<?> content, List<?> trail, List<?> layout) {
            super(content, trail, null, null, trail == null ? null : "100");
            this.layout = layout;
        }

        @Override public List<?> hushLayout() { return layout; }
    }

    /** A trail entry made of [content] that holds an answered ask. */
    private static final class AskTrail implements HushTrail, HushLayout {
        private final List<?> content;

        AskTrail(List<?> content) {
            this.content = content;
        }

        @Override public List<?> hushContent() { return content; }
        @Override public List<?> hushLayout() { return ASK_LAYOUT; }
    }

    /** A reblog of a post made of [original], adding [added] of its own. */
    public static TimelineObject reblogOf(List<?> original, Object... added) {
        List<HushTrail> trail = Collections.singletonList(() -> original);
        return new TimelineObject(new Post(Arrays.asList(added), trail, null, null, "100"), false);
    }

    /** A reblog of a post made of [original] that was shared to a community, adding [added] of its own. */
    public static TimelineObject communityReblogOf(List<?> original, Object... added) {
        List<HushTrail> trail = Collections.singletonList(() -> original);
        return new TimelineObject(new Post(Arrays.asList(added), trail, null, null, "100") {
            @Override public Object hushCommunity() { return new Object(); }
        }, false);
    }

    /**
     * A post made of [blocks] shared to a community, one the signed-in account is a member of when
     * [joined], as the community bridges make it.
     */
    public static TimelineObject communityPostWith(boolean joined, Object... blocks) {
        HushCommunityInfo community = () -> joined;
        return new TimelineObject(new Post(Arrays.asList(blocks), null, null, null, null) {
            @Override public Object hushCommunity() { return community; }
        }, false);
    }

    /** A reblog as {@link #reblogOf} makes, whose id is [id]. */
    public static TimelineObject reblogWithId(String id, List<?> original, Object... added) {
        List<HushTrail> trail = Collections.singletonList(() -> original);
        return new TimelineObject(new Post(Arrays.asList(added), trail, null, null, "100") {
            @Override public String getId() { return id; }
        }, false);
    }

    /** A reblog as {@link #reblogOf} makes, on a blog of yours: Tumblr says you can edit it. */
    public static TimelineObject yourReblogOf(List<?> original, Object... added) {
        List<HushTrail> trail = Collections.singletonList(() -> original);
        return new TimelineObject(new Post(Arrays.asList(added), trail, null, null, "100") {
            @Override public boolean hushCanEdit() { return true; }
        }, false);
    }

    /** A post of your own made of [blocks], not a reblog. */
    public static TimelineObject yourPostWith(Object... blocks) {
        return new TimelineObject(new Post(Arrays.asList(blocks), null, null, null, null) {
            @Override public boolean hushCanEdit() { return true; }
        }, false);
    }

    /** A post made of [blocks] that Tumblr sent already liked by the signed-in account. */
    public static TimelineObject likedPostWith(Object... blocks) {
        return new TimelineObject(new Post(Arrays.asList(blocks), null, null, null, null) {
            @Override public boolean hushLiked() { return true; }
        }, false);
    }

    /** A post made of [blocks] from a blog Tumblr says the signed-in account follows. */
    public static TimelineObject followedPostWith(Object... blocks) {
        return new TimelineObject(new Post(Arrays.asList(blocks), null, null, null, null) {
            @Override public boolean hushFollowed() { return true; }
        }, false);
    }

    /** The address Tumblr 47.3.0.110's tab list gives For you, and the id it logs the tab under. */
    public static final String FOR_YOU_ID = "stuff_for_you";
    public static final String FOR_YOU_URI = "/v2/tabs/for_you?notes_info=false&reblog_info=true";

    /**
     * A dashboard tab the way Tumblr builds one from its tab list: a fragment whose arguments hold
     * the tab's logging id and the address its pages load from, either left out when null.
     * [dashboard] is what the dashboard marker answers, false for the same class under Explore.
     */
    public static final class Tab implements HushDashboardTimeline {
        private final Bundle arguments = new Bundle();
        private final boolean dashboard;

        public Tab(String id, String uri, boolean dashboard) {
            if (id != null) arguments.putString("tab_logging_id", id);
            if (uri != null) arguments.putString("tab_timeline_uri", uri);
            this.dashboard = dashboard;
        }

        public Bundle getArguments() { return arguments; }
        @Override public boolean hushDashboard() { return dashboard; }
    }

    /** The dashboard's For you tab. */
    public static Tab forYouTab() {
        return new Tab(FOR_YOU_ID, FOR_YOU_URI, true);
    }

    /**
     * A reblog as {@link #reblogOf} makes, reblogged straight from the blog [from] of a post first
     * made by the blog [root], either left out when null. [editable] makes it a reblog of yours.
     */
    public static TimelineObject reblogFromBlogs(String from, String root, boolean editable) {
        List<HushTrail> trail = Collections.singletonList(() -> Collections.singletonList(new TextBlock("first")));
        return new TimelineObject(new Post(Collections.singletonList(new TextBlock("added")), trail, null, null, "100") {
            @Override public String hushRebloggedFromName() { return from; }
            @Override public String hushRebloggedRootName() { return root; }
            @Override public boolean hushCanEdit() { return editable; }
        }, false);
    }

    /**
     * A signed-in account as Tumblr's UserInfo is once the reblog source bridges are in: an
     * identity and the blogs it owns, named [blogs].
     */
    public static Object accountWithBlogs(String... blogs) {
        List<HushAccountBlog> owned = new ArrayList<>();
        for (String blog : blogs) owned.add(() -> blog);
        return new AccountWithBlogs(owned);
    }

    private static final class AccountWithBlogs implements HushAccountIdentity, HushAccountBlogs {
        private final List<?> blogs;

        AccountWithBlogs(List<?> blogs) {
            this.blogs = blogs;
        }

        @Override public String hushAccountId() { return "reblog-source-account"; }
        @Override public List<?> hushAccountBlogs() { return blogs; }
    }

    /** PausedHooksTest's probe for Hide reblogs of your posts, signed in as a blog called "me". */
    public static boolean aPageLosesAReblogOfYourPost() {
        MatureAccountsForTests.reset();
        try {
            MatureAccountsForTests.commit(accountWithBlogs("me"));
            return aDashboardScreenLoses(reblogFromBlogs("me", "me", false));
        } finally {
            MatureAccountsForTests.restore();
        }
    }

    /**
     * The post [id], a reblog of the post [root] by way of [parent], both null for an original, with
     * [added] as the reblogger's own content.
     */
    public static TimelineObject postGoingBackTo(String id, String root, String parent, Object... added) {
        return new TimelineObject(new Post(Arrays.asList(added), null, null, null, parent) {
            @Override public String hushPostId() { return id; }
            @Override public String hushReblogRootId() { return root; }
            @Override public String hushReblogParentId() { return parent; }
        }, false);
    }

    /** PausedHooksTest's probe for Hide repeated reblogs. */
    public static boolean aDashboardLosesARepeatedReblog() {
        HushDashboardTimeline dashboard = () -> true;
        return RootPostMutes.dashboardPage(dashboard, null, Arrays.asList(postGoingBackTo("2", "1", "1").getData(),
                post().getData(), postGoingBackTo("3", "1", "1").getData())).size() == 2;
    }

    /** PausedHooksTest's probe for Hide repeats with comments, with Hide repeated reblogs on. */
    public static boolean aDashboardLosesARepeatWithAComment() {
        boolean before = app.hushtumblr.extension.tumblr.settings.Settings.HIDE_REPEATED_REBLOGS.savedValue();
        app.hushtumblr.extension.tumblr.settings.Settings.HIDE_REPEATED_REBLOGS.save(true);
        try {
            HushDashboardTimeline dashboard = () -> true;
            return RootPostMutes.dashboardPage(dashboard, null, Arrays.asList(postGoingBackTo("2", "1", "1").getData(),
                    post().getData(), postGoingBackTo("3", "1", "1", new TextBlock("me too")).getData())).size() == 2;
        } finally {
            app.hushtumblr.extension.tumblr.settings.Settings.HIDE_REPEATED_REBLOGS.save(before);
        }
    }

    /** The wrapper of the card for the post [id], which keeps one note for as long as the card lives. */
    static HushPostFacts cardOf(String id) {
        PostNote note = DashboardPosts.note(postGoingBackTo(id, null, null).getData());
        return () -> note;
    }

    /** PausedHooksTest's probe for Dim seen posts, signed in with one post seen before. */
    public static boolean aDashboardRowIsDimmed() {
        return withASeenPost(() -> {
            HushDashboardTimeline dashboard = () -> true;
            HushPostFacts seen = cardOf("1001");
            RootPostMutes.dashboardPage(dashboard, null, Arrays.asList(seen, cardOf("1002")));
            android.view.View row = new android.view.View(org.robolectric.RuntimeEnvironment.getApplication());
            SeenPosts.row(row, seen);
            return row.getTransitionAlpha() < 1f;
        });
    }

    /** PausedHooksTest's probe for Hide seen posts instead, with Dim seen posts on. */
    public static boolean aDashboardLosesASeenPost() {
        boolean dims = app.hushtumblr.extension.tumblr.settings.Settings.DIM_SEEN_POSTS.savedValue();
        app.hushtumblr.extension.tumblr.settings.Settings.DIM_SEEN_POSTS.save(true);
        try {
            return withASeenPost(() -> {
                HushDashboardTimeline dashboard = () -> true;
                return RootPostMutes.dashboardPage(dashboard, null, Arrays.asList(cardOf("1001"), cardOf("1002"))).size() == 1;
            });
        } finally {
            app.hushtumblr.extension.tumblr.settings.Settings.DIM_SEEN_POSTS.save(dims);
        }
    }

    private static boolean withASeenPost(java.util.function.BooleanSupplier probe) {
        MatureAccountsForTests.reset();
        SeenPosts.restartForTests(true);
        try {
            MatureAccountsForTests.commit(accountWithBlogs("me"));
            SeenPosts.rememberForTests("1001");
            return probe.getAsBoolean();
        } finally {
            SeenPosts.restartForTests(true);
            MatureAccountsForTests.restore();
        }
    }

    /** PausedHooksTest's probe for Mark posts you already reblogged, signed in with one post reblogged before. */
    public static boolean aRebloggedPostLightsUp() {
        return withARebloggedPost(() -> RebloggedPosts.marked(0, cardOf("1001"), "1001") != 0);
    }

    /** PausedHooksTest's probe for Hide posts you already reblogged, with Mark posts you already reblogged on. */
    public static boolean aDashboardLosesARebloggedPost() {
        boolean marks = app.hushtumblr.extension.tumblr.settings.Settings.MARK_REBLOGGED_POSTS.savedValue();
        app.hushtumblr.extension.tumblr.settings.Settings.MARK_REBLOGGED_POSTS.save(true);
        try {
            return withARebloggedPost(() -> {
                HushDashboardTimeline dashboard = () -> true;
                return RootPostMutes.dashboardPage(dashboard, null, Arrays.asList(cardOf("1001"), cardOf("1002"))).size() == 1;
            });
        } finally {
            app.hushtumblr.extension.tumblr.settings.Settings.MARK_REBLOGGED_POSTS.save(marks);
        }
    }

    /** PausedHooksTest's probe for Open the exact reblog: a tap on the name a post was reblogged from opens the reblog. */
    public static boolean aReblogNameOpensTheReblog() {
        Object holder = new Object();
        PostNote reblog = new PostNote(0, "12", "10", "from", null, "11");
        OpenExactReblog.header((HushPostFacts) () -> reblog, holder);
        try {
            return OpenExactReblog.open(holder, "from") != 0;
        } finally {
            OpenExactReblog.restartForTests();
            org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).clearNextStartedActivities();
        }
    }

    /** Tumblr's load types by the names its enum gives them. */
    public enum Load { AUTO_REFRESH, PAGINATION, USER_REFRESH }

    /** The dashboard's Following tab: a dashboard fragment whose arguments name no server tab. */
    public static Tab followingTab() {
        return new Tab(null, null, true);
    }

    /** PausedHooksTest's probe for Restore the dashboard position: a new Following list goes looking for the post kept. */
    public static boolean aFollowingListSeeksItsPlace() {
        DashboardPlace.restartForTests(true);
        try {
            DashboardPlace.keepForTests("1001");
            RootPostMutes.dashboardPage(followingTab(), Load.AUTO_REFRESH, Arrays.asList(cardOf("1002"), cardOf("1001")));
            return DashboardPlace.seeking();
        } finally {
            DashboardPlace.restartForTests(true);
        }
    }

    private static boolean withARebloggedPost(java.util.function.BooleanSupplier probe) {
        MatureAccountsForTests.reset();
        RebloggedPosts.restartForTests(true);
        try {
            MatureAccountsForTests.commit(accountWithBlogs("me"));
            RebloggedPosts.rememberForTests("1001");
            return probe.getAsBoolean();
        } finally {
            RebloggedPosts.restartForTests(true);
            MatureAccountsForTests.restore();
        }
    }

    /** A post made of [blocks], whose id is [id]. */
    public static TimelineObject postWithId(String id, Object... blocks) {
        return new TimelineObject(new Post(Arrays.asList(blocks), null, null, null, null) {
            @Override public String getId() { return id; }
        }, false);
    }

    /** A post with nothing but [tags] and a [summary]. */
    public static TimelineObject postTagged(String summary, String... tags) {
        return new TimelineObject(new Post(Collections.emptyList(), null, Arrays.asList(tags), summary, null), false);
    }

    /**
     * A post Tumblr would cover with "This post contains filtered content", its filtered note
     * naming [tags] and [content] words, with [blocks] as its own content.
     */
    public static TimelineObject filteredPost(List<?> tags, List<?> content, Object... blocks) {
        HushFiltered note = new HushFiltered() {
            @Override public List<?> hushFilteredTags() { return tags; }
            @Override public List<?> hushFilteredContent() { return content; }
        };
        return new TimelineObject(new Post(Arrays.asList(blocks), null, null, null, null) {
            @Override public Object hushFiltered() { return note; }
        }, false);
    }

    /** A plain post whose server header context names [icon], without any timeline Sponsored flag. */
    public static TimelineObject postWithHeader(String icon, boolean followed, boolean editable) {
        return postWithHeader(icon, followed, editable, true);
    }

    public static TimelineObject postWithHeader(String icon, boolean followed, boolean editable, boolean known) {
        return new TimelineObject(new Post(Collections.emptyList(), null, null, null, null) {
            @Override public String hushHeaderIcon() { return icon; }
            @Override public boolean hushFollowed() { return followed; }
            @Override public boolean hushCanEdit() { return editable; }
            @Override public boolean hushPaidContextKnown() { return known; }
        }, false);
    }

    /**
     * A post with [content] from a blog you don't follow, whose server header names [icon] and that
     * the server tells Tumblr to show as [type], left out when null. A paid Blaze post carries the
     * "blaze" icon, and can come served as sponsored too.
     */
    public static TimelineObject servedWithHeader(String icon, DisplayType type, Object... content) {
        return new TimelineObject(new Post(Arrays.asList(content), null, null, null, null) {
            @Override public String hushHeaderIcon() { return icon; }
        }, false, null, type);
    }

    /** The dismissal Tumblr's web client sends for a featured post, as XKit Rewritten #2458 shows it. */
    public static final String MARKETING_DISMISSAL = "/v2/user/dismiss/marketing_post";

    /**
     * A post whose header names [icon] and whose dismiss menu offers one choice per href. Tumblr
     * sends the posts its staff feature with the "sparkle" icon and {@link #MARKETING_DISMISSAL}.
     */
    public static TimelineObject featuredPost(String icon, String... hrefs) {
        Link[] links = new Link[hrefs.length];
        for (int i = 0; i < hrefs.length; i++) links[i] = hrefs[i] == null ? null : new ActionLink(hrefs[i]);
        return featuredPostLinking(icon, links);
    }

    /** A post whose header names [icon] and whose dismiss menu offers one choice per link. */
    public static TimelineObject featuredPostLinking(String icon, Link... links) {
        List<Option> options = new ArrayList<>();
        for (Link link : links) options.add(new Option(link));
        return new TimelineObject(new Post(Collections.emptyList(), null, null, null, null) {
            @Override public String hushHeaderIcon() { return icon; }
        }, new Options("Featured", options));
    }

    /** PausedHooksTest's probe for Hide Featured posts. */
    public static boolean aPageLosesItsFeaturedPost() {
        return aPageLoses(featuredPost("sparkle", MARKETING_DISMISSAL));
    }

    /** A blazed post displayed organically, with no paid header context. */
    public static TimelineObject organicBlazedPost() {
        return new TimelineObject(new Post(Collections.emptyList(), null, null, null, null) {
            public boolean isBlazed() { return true; }
        }, false);
    }

    /** A campaign in your own Blaze dashboard's list, carrying [post]'s payload. */
    public static TimelineObject blazed(TimelineObject post) {
        return new TimelineObject(new BlazedPost(post.getData()), false);
    }

    /** PausedHooksTest's probe for Hide reblogs. */
    public static boolean aPageLosesItsReblog() {
        return aPageLoses(reblogOf(Collections.singletonList(new TextBlock("first")), new TextBlock("second")));
    }

    /** PausedHooksTest's probe for Hide your own reblogs. */
    public static boolean aPageLosesYourReblog() {
        return aDashboardScreenLoses(yourReblogOf(Collections.singletonList(new TextBlock("first")), new TextBlock("mine")));
    }

    /** PausedHooksTest's probe for Hide your own posts. */
    public static boolean aPageLosesYourOwnOriginalPost() {
        return aDashboardScreenLoses(yourPostWith(new TextBlock("my original post")));
    }

    /** PausedHooksTest's probe for Hide liked posts. */
    public static boolean aPageLosesItsLikedPost() {
        return aDashboardScreenLoses(likedPostWith(new TextBlock("liked already")));
    }

    /** PausedHooksTest's probe for Hide followed blogs in For you. */
    public static boolean aForYouPageLosesAFollowedBlogsPost() {
        TimelineObject item = followedPostWith(new TextBlock("from a blog you follow"));
        return RootPostMutes.dashboardPage(forYouTab(), null, Arrays.asList(post().getData(), item.getData(), post().getData())).size() == 2;
    }

    /** PausedHooksTest's probe for Hide community posts. */
    public static boolean aDashboardLosesItsCommunityPost() {
        return aDashboardScreenLoses(communityPostWith(true, new ImageBlock(), new TextBlock("in a community")));
    }

    /** PausedHooksTest's probe for Hide posts from communities you haven't joined. */
    public static boolean aDashboardLosesAnUnjoinedCommunityPost() {
        return aDashboardScreenLoses(communityPostWith(false, new ImageBlock(), new TextBlock("in a community")));
    }

    /** PausedHooksTest's probe for Text posts only from blogs you follow. */
    public static boolean aDashboardLosesAnUnfollowedTextPost() {
        return aDashboardScreenLoses(postWith(new TextBlock("from a blog you don't follow")));
    }

    /** PausedHooksTest's probe for Hide text posts in communities. */
    public static boolean aDashboardLosesACommunityTextPost() {
        return aDashboardScreenLoses(communityPostWith(true, new TextBlock("in a community")));
    }

    /**
     * True when the dashboard page hook takes [item]'s post from between two others on a
     * dashboard screen. These switches leave parsing alone, since a post you open loads the same
     * response as the dashboard.
     */
    private static boolean aDashboardScreenLoses(TimelineObject item) {
        HushDashboardTimeline dashboard = () -> true;
        return RootPostMutes.dashboardPage(dashboard, null, Arrays.asList(post().getData(), item.getData(), post().getData())).size() == 2;
    }

    /** PausedHooksTest's probe for Hide video posts. */
    public static boolean aPageLosesItsVideoPost() {
        return aPageLoses(postWith(new TextBlock("look"), new VideoBlock()));
    }

    /** PausedHooksTest's probe for Hide photo posts. */
    public static boolean aPageLosesItsPhotoPost() {
        return aPageLoses(postWith(new ImageBlock(), new TextBlock("a photo")));
    }

    /** PausedHooksTest's probe for Hide text posts. */
    public static boolean aPageLosesItsTextPost() {
        return aPageLoses(postWith(new TextBlock("just words")));
    }

    /** The word PausedHooksTest saves for Hide posts with these words to look for. */
    public static final String PROBE_WORD = "spoilers";

    /** PausedHooksTest's probe for Hide posts with these words, once [PROBE_WORD] is saved. */
    public static boolean aPageLosesItsPostWithAHiddenWord() {
        return aPageLoses(postWith(new TextBlock("Big Spoilers ahead")));
    }

    /** PausedHooksTest's probe for Hide filtered posts. */
    public static boolean aPageLosesItsFilteredPost() {
        return aPageLoses(filteredPost(Collections.singletonList("spoilers"), null, new TextBlock("covered")));
    }

    /** A post Tumblr's model would carry, as the post bridge patches make it. */
    static class Post extends Item implements HushPost, HushPostState, HushPaidPost, HushFilteredPost, HushLikedPost,
            HushReblogSource, HushCommunityPost, HushPostIds {
        private final List<?> content;
        private final List<?> trail;
        private final List<?> tags;
        private final String summary;
        private final String rebloggedFrom;

        Post(List<?> content, List<?> trail, List<?> tags, String summary, String rebloggedFrom) {
            super(TimelineObjectType.POST);
            this.content = content;
            this.trail = trail;
            this.tags = tags;
            this.summary = summary;
            this.rebloggedFrom = rebloggedFrom;
        }

        @Override public List<?> hushContent() { return content; }
        @Override public List<?> hushTrail() { return trail; }
        @Override public List<?> hushTags() { return tags; }
        @Override public String hushSummary() { return summary; }
        @Override public String hushRebloggedFrom() { return rebloggedFrom; }
        @Override public String hushBlogName() { return null; }
        @Override public Object hushState() { return null; }
        @Override public Object hushReplyPreview() { return null; }
        @Override public String hushHeaderIcon() { return null; }
        @Override public boolean hushFollowed() { return false; }
        @Override public boolean hushCanEdit() { return false; }
        @Override public boolean hushPaidContextKnown() { return true; }
        @Override public Object hushFiltered() { return null; }
        @Override public boolean hushLiked() { return false; }
        @Override public Object hushCommunity() { return null; }
        @Override public String hushRebloggedFromName() { return null; }
        @Override public String hushRebloggedRootName() { return null; }
        @Override public String hushPostId() { return null; }
        @Override public String hushReblogRootId() { return null; }
        @Override public String hushReblogParentId() { return null; }
    }

    private static final class Carousel extends Item {
        final List<TimelineObject> children;

        Carousel(TimelineObjectType type, List<TimelineObject> children) {
            super(type);
            this.children = children;
        }
    }

    static class Item implements Timelineable {
        private final TimelineObjectType type;

        Item(TimelineObjectType type) {
            this.type = type;
        }

        @Override
        public String getId() {
            return "1";
        }

        @Override
        public TimelineObjectType getTimelineObjectType() {
            return type;
        }
    }
}
