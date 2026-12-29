/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.tumblr.rumblr.model.post.blocks.ImageBlock;
import com.tumblr.rumblr.model.post.blocks.TextBlock;
import com.tumblr.rumblr.model.post.blocks.VideoBlock;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.rootmute.HushAccountIdentity;
import app.hushtumblr.extension.tumblr.rootmute.HushDashboardTimeline;
import app.hushtumblr.extension.tumblr.rootmute.HushFeedTimeline;
import app.hushtumblr.extension.tumblr.rootmute.MatureAccountsForTests;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Hide liked posts, Hide your own reblogs and Hide reblogs of your posts act on a dashboard
 * screen's pages only, and Hide followed blogs in For you on its For you tab's. A post you open, your review queue, a Blaze list and the audio player load
 * the dashboard's response too, so parsing it keeps every post. The community and text switches
 * of Hide suggested communities and Hide text posts act on the dashboard as well, leaving a
 * community's own page and the Communities tab whole. The two community post switches also reach
 * Explore, a tag's page and a search's results.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class DashboardPostsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void everyPatchIsIn() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        Settings.HIDE_ADS.save(false);
        HookStatus.clear();
    }

    @After
    public void restore() {
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.HIDE_ADS.resetToDefault();
        Settings.HIDE_OWN_REBLOGS.resetToDefault();
        Settings.HIDE_OWN_POSTS.resetToDefault();
        Settings.HIDE_LIKED_POSTS.resetToDefault();
        Settings.HIDE_REBLOGS_OF_YOURS.resetToDefault();
        Settings.HIDE_FOLLOWED_IN_FOR_YOU.resetToDefault();
        Settings.HIDE_COMMUNITY_POSTS.resetToDefault();
        Settings.HIDE_UNJOINED_COMMUNITY_POSTS.resetToDefault();
        Settings.TEXT_POSTS_ONLY_FOLLOWED.resetToDefault();
        Settings.HIDE_COMMUNITY_TEXT_POSTS.resetToDefault();
        Settings.HIDE_ASKS.resetToDefault();
        MatureAccountsForTests.restore();
        PauseForTests.resume();
        HookStatus.clear();
    }

    /** The dashboard, or its tab held by the dashboard host. */
    private static final HushDashboardTimeline DASHBOARD = () -> true;
    /** The dashboard's tab class under another host, Explore's included, as a screen that isn't a feed. */
    private static final HushDashboardTimeline OTHER_TAB = () -> false;

    // The models a card's wrapper holds, as the bridge patches make them.
    private static final Object TEXT = TimelineItems.postWith(new TextBlock("hello")).getData();
    private static final Object PHOTO = TimelineItems.postWith(new ImageBlock(), new TextBlock("caption")).getData();
    private static final Object YOUR_REBLOG =
            TimelineItems.yourReblogOf(Collections.singletonList(new TextBlock("first")), new TextBlock("mine")).getData();
    private static final Object THEIR_REBLOG =
            TimelineItems.reblogOf(Collections.singletonList(new TextBlock("first")), new TextBlock("theirs")).getData();
    private static final Object YOUR_POST = TimelineItems.yourPostWith(new TextBlock("my own")).getData();
    private static final Object LIKED = TimelineItems.likedPostWith(new TextBlock("liked already")).getData();
    private static final Object FOLLOWED = TimelineItems.followedPostWith(new TextBlock("from a blog you follow")).getData();

    /** A card's wrapper, which noted [facts] of its post as it was built. */
    private static HushPostFacts wrapper(int facts) {
        return () -> new PostNote(facts, null, null, null, null);
    }

    /** The wrapper Tumblr builds a card for [post] around, which keeps the note taken as it was built and not the post. */
    private static HushPostFacts card(Object post) {
        PostNote note = DashboardPosts.note(post);
        return () -> note;
    }

    /** What the dashboard page hook makes of [page] on [screen]. */
    private static List<?> shown(Object screen, List<?> page) {
        return RootPostMutes.dashboardPage(screen, null, page);
    }

    /**
     * Hide asks starts off. Turned on, an answered ask leaves a dashboard page, and so does a reblog
     * of one, whose ask sits in its trail. Other posts stay, and every screen that isn't the
     * dashboard keeps the asks.
     */
    @Test
    public void hideAsksTakesAnswersAndTheirReblogsOffTheDashboardOnly() {
        Object ask = TimelineItems.askWith(new TextBlock("anon asked"), new TextBlock("answer")).getData();
        Object reblogged = TimelineItems.reblogOfAsk(Collections.singletonList(new TextBlock("anon asked")),
                new TextBlock("adding to it")).getData();
        assertEquals(DashboardPosts.TEXT | DashboardPosts.ASK, DashboardPosts.facts(ask));
        assertTrue("the reblog's trail holds the ask", (DashboardPosts.facts(reblogged) & DashboardPosts.ASK) != 0);
        List<Object> page = Arrays.asList(TEXT, ask, PHOTO, reblogged, THEIR_REBLOG);
        assertFalse(Settings.HIDE_ASKS.get());
        assertSame(page, shown(DASHBOARD, page));

        Settings.HIDE_ASKS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, PHOTO, THEIR_REBLOG), shown(DASHBOARD, page));
        assertTrue(String.join(" | ", HookStatus.report()), reportOf(FamilyNames.HIDE_ASKS).contains("ask removed 2"));
        assertSame("a blog, a tag or the inbox", page, shown(OTHER_TAB, page));
        // A card answers by what its wrapper noted.
        assertEquals(Collections.singletonList(TEXT), shown(DASHBOARD, Arrays.asList(card(ask), TEXT)));
    }

    @Test
    public void aPostsFactsSayWhatTheSwitchesAsk() {
        int text = DashboardPosts.TEXT, own = DashboardPosts.OWN;
        assertEquals(DashboardPosts.LIKED | text, DashboardPosts.facts(LIKED));
        assertEquals(DashboardPosts.OWN_REBLOG | own | text | DashboardPosts.ADDED, DashboardPosts.facts(YOUR_REBLOG));
        assertEquals(DashboardPosts.FOLLOWED | text, DashboardPosts.facts(FOLLOWED));
        assertEquals("their reblog", text | DashboardPosts.ADDED, DashboardPosts.facts(THEIR_REBLOG));
        assertEquals("a post you made, not a reblog", own | text, DashboardPosts.facts(YOUR_POST));
        assertEquals("a photo post", 0, DashboardPosts.facts(PHOTO));
        assertEquals("a model without the bridges", 0, DashboardPosts.facts(new Object()));
        assertEquals("no model", 0, DashboardPosts.facts(null));
        // The facts are noted whatever the switches say, so one turned on later applies to the next page.
        assertFalse(Settings.HIDE_LIKED_POSTS.get());
        assertFalse(Settings.HIDE_OWN_REBLOGS.get());
        assertFalse(Settings.HIDE_TEXT_POSTS.get());
        assertEquals(DashboardPosts.LIKED | text, DashboardPosts.facts(LIKED));
    }

    // Posts shared to communities, as the community bridges make them.
    private static final Object JOINED_PHOTO =
            TimelineItems.communityPostWith(true, new ImageBlock(), new TextBlock("caption")).getData();
    private static final Object UNJOINED_PHOTO =
            TimelineItems.communityPostWith(false, new ImageBlock(), new TextBlock("caption")).getData();
    private static final Object JOINED_TEXT = TimelineItems.communityPostWith(true, new TextBlock("members only")).getData();
    private static final Object UNJOINED_TEXT = TimelineItems.communityPostWith(false, new TextBlock("open to all")).getData();
    /** A community post whose community can't say whether you're a member. */
    private static final Object UNREAD_COMMUNITY =
            TimelineItems.communityReblogOf(Collections.singletonList(new ImageBlock())).getData();

    /** The HookStatus line of [family], or "" when it has none. */
    private static String reportOf(String family) {
        String line = "";
        for (String each : HookStatus.report()) {
            if (each.startsWith(family + ":")) line = each;
        }
        return line;
    }

    @Test
    public void aCommunityPostsFactsSayWhetherYouJoinedAndWhetherItsText() {
        int community = DashboardPosts.COMMUNITY, joined = DashboardPosts.JOINED, text = DashboardPosts.TEXT;
        assertEquals(community | joined, DashboardPosts.facts(JOINED_PHOTO));
        assertEquals(community, DashboardPosts.facts(UNJOINED_PHOTO));
        assertEquals(community | joined | text, DashboardPosts.facts(JOINED_TEXT));
        assertEquals(community | text, DashboardPosts.facts(UNJOINED_TEXT));
        assertEquals("a community that can't say isn't one you joined", community, DashboardPosts.facts(UNREAD_COMMUNITY));
    }

    /**
     * Hide community posts starts off. Turned on, every post shared to a community leaves a
     * dashboard page, joined or not, and the posts around it stay. Hide suggested communities
     * itself can stay off.
     */
    @Test
    public void hideCommunityPostsTakesEveryCommunityPostOffTheDashboard() {
        List<Object> page = Arrays.asList(TEXT, JOINED_PHOTO, UNJOINED_PHOTO, PHOTO, JOINED_TEXT, UNREAD_COMMUNITY);
        assertFalse(Settings.HIDE_COMMUNITY_POSTS.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.HIDE_COMMUNITY_POSTS.save(true);
        HookStatus.clear();
        assertFalse(Settings.HIDE_SUGGESTED_COMMUNITIES.get());
        assertEquals(Arrays.asList(TEXT, PHOTO), shown(DASHBOARD, page));
        assertTrue(String.join(" | ", HookStatus.report()),
                reportOf(FamilyNames.HIDE_SUGGESTED_COMMUNITIES).contains("community post removed 4"));
    }

    /**
     * Hide posts from communities you haven't joined starts off. Turned on, a community post
     * leaves a dashboard page unless the community says you're a member. With Hide community posts
     * on as well, every one goes.
     */
    @Test
    public void hideUnjoinedCommunityPostsKeepsTheCommunitiesYouJoined() {
        List<Object> page = Arrays.asList(TEXT, JOINED_PHOTO, UNJOINED_PHOTO, UNREAD_COMMUNITY, JOINED_TEXT, UNJOINED_TEXT);
        assertFalse(Settings.HIDE_UNJOINED_COMMUNITY_POSTS.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.HIDE_UNJOINED_COMMUNITY_POSTS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, JOINED_PHOTO, JOINED_TEXT), shown(DASHBOARD, page));
        assertTrue(String.join(" | ", HookStatus.report()),
                reportOf(FamilyNames.HIDE_SUGGESTED_COMMUNITIES).contains("community post removed 3"));
        Settings.HIDE_COMMUNITY_POSTS.save(true);
        assertEquals(Collections.singletonList(TEXT), shown(DASHBOARD, page));
        // A card answers by what its wrapper noted.
        HushPostFacts joined = wrapper(DashboardPosts.COMMUNITY | DashboardPosts.JOINED), plain = wrapper(0);
        Settings.HIDE_COMMUNITY_POSTS.save(false);
        assertEquals(Arrays.asList(joined, plain),
                shown(DASHBOARD, Arrays.asList(joined, wrapper(DashboardPosts.COMMUNITY), plain)));
    }

    /**
     * Text posts only from blogs you follow starts off. Turned on, a text post leaves a dashboard
     * page unless it comes from a blog you follow, a blog of yours or a community you joined.
     * Posts with pictures or video stay, and Hide text posts itself can stay off.
     */
    @Test
    public void textPostsOnlyFromBlogsYouFollowKeepsTheirsAndYours() {
        List<Object> page = Arrays.asList(TEXT, FOLLOWED, YOUR_POST, YOUR_REBLOG, THEIR_REBLOG, PHOTO, JOINED_TEXT,
                UNJOINED_TEXT, UNJOINED_PHOTO);
        assertFalse(Settings.TEXT_POSTS_ONLY_FOLLOWED.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.TEXT_POSTS_ONLY_FOLLOWED.save(true);
        HookStatus.clear();
        assertFalse(Settings.HIDE_TEXT_POSTS.get());
        assertEquals(Arrays.asList(FOLLOWED, YOUR_POST, YOUR_REBLOG, PHOTO, JOINED_TEXT, UNJOINED_PHOTO),
                shown(DASHBOARD, page));
        assertTrue(String.join(" | ", HookStatus.report()),
                reportOf(FamilyNames.HIDE_TEXT_POSTS).contains("dashboard text post removed 3"));
        // A card answers by what its wrapper noted.
        HushPostFacts followed = wrapper(DashboardPosts.TEXT | DashboardPosts.FOLLOWED), stranger = wrapper(DashboardPosts.TEXT);
        assertEquals(Collections.singletonList(followed), shown(DASHBOARD, Arrays.asList(followed, stranger)));
    }

    /**
     * Hide text posts in communities starts off. Turned on, a text post shared to a community
     * leaves a dashboard page, joined or not, and the community's photo and video posts stay.
     */
    @Test
    public void hideTextPostsInCommunitiesKeepsTheirPhotosAndVideos() {
        Object video = TimelineItems.communityPostWith(false, new TextBlock("watch"), new VideoBlock()).getData();
        List<Object> page = Arrays.asList(TEXT, JOINED_TEXT, UNJOINED_TEXT, JOINED_PHOTO, UNJOINED_PHOTO, video);
        assertFalse(Settings.HIDE_COMMUNITY_TEXT_POSTS.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.HIDE_COMMUNITY_TEXT_POSTS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, JOINED_PHOTO, UNJOINED_PHOTO, video), shown(DASHBOARD, page));
        assertTrue(String.join(" | ", HookStatus.report()),
                reportOf(FamilyNames.HIDE_TEXT_POSTS).contains("dashboard text post removed 2"));
        // With Text posts only from blogs you follow on too, a joined community's text posts still go.
        Settings.TEXT_POSTS_ONLY_FOLLOWED.save(true);
        assertEquals(Arrays.asList(JOINED_PHOTO, UNJOINED_PHOTO, video), shown(DASHBOARD, page));
    }

    /**
     * A community's own page, the Communities tab and every other screen that isn't a feed keep
     * community and text posts. Parsing never takes them out, even from the dashboard's own response.
     */
    @Test
    public void communityAndTextPostsStayEverywhereButTheDashboard() {
        Settings.HIDE_COMMUNITY_POSTS.save(true);
        Settings.HIDE_UNJOINED_COMMUNITY_POSTS.save(true);
        Settings.TEXT_POSTS_ONLY_FOLLOWED.save(true);
        Settings.HIDE_COMMUNITY_TEXT_POSTS.save(true);
        List<Object> page = Arrays.asList(TEXT, JOINED_PHOTO, UNJOINED_TEXT);
        assertSame("a community's page or the Communities tab", page, shown(OTHER_TAB, page));
        assertSame("a permalink or any other screen", page, shown(new Object(), page));
        assertSame("no screen", page, shown(null, page));
        List<Object> parsed = Arrays.asList(TimelineItems.postWith(new TextBlock("hello")),
                TimelineItems.communityPostWith(false, new TextBlock("open to all")),
                TimelineItems.communityPostWith(true, new ImageBlock()));
        assertSame("the dashboard's response", parsed, TimelineItems.onTheDashboard(parsed));
        assertSame("a blog", parsed, TimelineItems.onABlog(parsed));
        assertSame("search", parsed, TimelineItems.inSearchResults(parsed));
        assertSame("an unknown page", parsed, TimelineFilter.filter(parsed));
    }

    /**
     * Hide community posts and Hide posts from communities you haven't joined also clear community
     * posts out of Explore, a tag's page and a search's results. Every other switch here leaves those
     * feeds whole, and the Communities tab and a community's own page keep everything.
     */
    @Test
    public void theCommunityPostSwitchesReachExploreTagsAndSearch() {
        Object explore = new Screen(false, true), communities = new Screen(false, false);
        List<Object> page = Arrays.asList(TEXT, JOINED_PHOTO, UNJOINED_TEXT, LIKED, YOUR_REBLOG, FOLLOWED, UNJOINED_PHOTO);
        assertSame("nothing on", page, shown(explore, page));
        Settings.HIDE_UNJOINED_COMMUNITY_POSTS.save(true);
        assertEquals(Arrays.asList(TEXT, JOINED_PHOTO, LIKED, YOUR_REBLOG, FOLLOWED), shown(explore, page));
        Settings.HIDE_COMMUNITY_POSTS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, LIKED, YOUR_REBLOG, FOLLOWED), shown(explore, page));
        assertTrue(String.join(" | ", HookStatus.report()),
                reportOf(FamilyNames.HIDE_SUGGESTED_COMMUNITIES).contains("community post removed 3"));
        assertSame("the Communities tab or a community's page", page, shown(communities, page));
        assertSame("a permalink or any other screen", page, shown(new Object(), page));

        Settings.HIDE_LIKED_POSTS.save(true);
        Settings.HIDE_OWN_REBLOGS.save(true);
        Settings.HIDE_REBLOGS_OF_YOURS.save(true);
        Settings.HIDE_FOLLOWED_IN_FOR_YOU.save(true);
        Settings.TEXT_POSTS_ONLY_FOLLOWED.save(true);
        Settings.HIDE_COMMUNITY_TEXT_POSTS.save(true);
        assertEquals("the other switches stay on the dashboard",
                Arrays.asList(TEXT, LIKED, YOUR_REBLOG, FOLLOWED), shown(explore, page));
        Settings.HIDE_COMMUNITY_POSTS.save(false);
        Settings.HIDE_UNJOINED_COMMUNITY_POSTS.save(false);
        assertSame("with both community switches off a feed keeps its page", page, shown(explore, page));
        assertSame(page, shown(communities, page));
    }

    /** A screen built from the dashboard's tab class, which answers for itself where it is. */
    private static final class Screen implements HushDashboardTimeline, HushFeedTimeline {
        private final boolean dashboard, feed;

        Screen(boolean dashboard, boolean feed) {
            this.dashboard = dashboard;
            this.feed = feed;
        }

        @Override public boolean hushDashboard() { return dashboard; }

        @Override public boolean hushFeed() { return feed; }
    }

    /** Without their patches in the build, or while paused, the community and text switches take nothing out. */
    @Test
    public void theCommunityAndTextSwitchesNeedTheirPatchesAndStopWhilePaused() {
        Settings.HIDE_COMMUNITY_POSTS.save(true);
        Settings.TEXT_POSTS_ONLY_FOLLOWED.save(true);
        List<Object> page = Arrays.asList(PHOTO, JOINED_PHOTO, TEXT);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(
                PatchFamily.Capability.SUGGESTED_COMMUNITY_CARDS, PatchFamily.Capability.TEXT_POSTS)));
        assertSame("without either patch", page, shown(DASHBOARD, page));
        assertSame("Explore without either patch", page, shown(new Screen(false, true), page));
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.TEXT_POSTS)));
        assertEquals("community posts only", Arrays.asList(PHOTO, TEXT), shown(DASHBOARD, page));
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.SUGGESTED_COMMUNITY_CARDS)));
        assertEquals("text posts only", Arrays.asList(PHOTO, JOINED_PHOTO), shown(DASHBOARD, page));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        assertEquals(Collections.singletonList(PHOTO), shown(DASHBOARD, page));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            assertSame("paused", page, shown(DASHBOARD, page));
            assertSame("Explore, paused", page, shown(new Screen(false, true), page));
        } finally {
            PauseForTests.resume();
        }
    }

    /** A dashboard page the community or text switches empty goes on to the next one. */
    @Test
    public void aPageOfCommunityOrTextPostsGoesOnToTheNextPage() {
        TimelinePagingForTests.reset();
        try {
            Settings.HIDE_UNJOINED_COMMUNITY_POSTS.save(true);
            assertTrue(shown(DASHBOARD, Arrays.asList(UNJOINED_PHOTO, UNJOINED_TEXT)).isEmpty());
            assertTrue(String.join(" | ", HookStatus.report()),
                    reportOf(FamilyNames.HIDE_SUGGESTED_COMMUNITIES).contains(TimelinePagingForTests.EMPTIED + " 1"));
            Settings.HIDE_UNJOINED_COMMUNITY_POSTS.save(false);
            Settings.HIDE_COMMUNITY_TEXT_POSTS.save(true);
            assertTrue(shown(DASHBOARD, Arrays.asList(JOINED_TEXT, UNJOINED_TEXT)).isEmpty());
            assertTrue(String.join(" | ", HookStatus.report()),
                    reportOf(FamilyNames.HIDE_TEXT_POSTS).contains(TimelinePagingForTests.EMPTIED + " 1"));
        } finally {
            TimelinePagingForTests.reset();
        }
    }

    /**
     * Hide your own reblogs starts off. Turned on, a reblog Tumblr says you can edit leaves a
     * dashboard page, and someone else's reblog and a post you made yourself stay.
     */
    @Test
    public void hideYourOwnReblogsTakesYourReblogsOffTheDashboard() {
        List<Object> page = Arrays.asList(TEXT, YOUR_REBLOG, THEIR_REBLOG, YOUR_POST);
        assertFalse(Settings.HIDE_OWN_REBLOGS.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.HIDE_OWN_REBLOGS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, THEIR_REBLOG, YOUR_POST), shown(DASHBOARD, page));
        String report = String.join(" | ", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_OWN_REBLOGS) && report.contains("post removed 1"));
    }

    /**
     * Hide your own posts starts off. Turned on, both your own original posts and your own reblogs
     * leave dashboard pages, while your blog, Drafts, Queue, Explore and single-post views keep them.
     */
    @Test
    public void hideYourOwnPostsTakesOwnOriginalsAndReblogsOffTheDashboardOnly() {
        List<Object> page = Arrays.asList(TEXT, YOUR_REBLOG, THEIR_REBLOG, YOUR_POST);
        assertFalse(Settings.HIDE_OWN_POSTS.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.HIDE_OWN_POSTS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, THEIR_REBLOG), shown(DASHBOARD, page));
        String report = String.join(" | ", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_OWN_REBLOGS) && report.contains("post removed 2"));

        // Blog, Drafts, Queue, single-post views and Explore keep own posts untouched.
        assertSame("blog/drafts/queue/single-post screen", page, shown(new Object(), page));
        assertSame("Explore feed", page, shown(new Screen(false, true), page));

        // Pause and missing capability both stop filtering.
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(page, shown(DASHBOARD, page));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.OWN_REBLOG_POSTS)));
        assertSame(page, shown(DASHBOARD, page));
    }

    /**
     * Hide liked posts starts off. Turned on, a post Tumblr sent already liked leaves a dashboard
     * page, and the posts around it stay.
     */
    @Test
    public void hideLikedPostsTakesLikedPostsOffTheDashboard() {
        List<Object> page = Arrays.asList(TEXT, LIKED, PHOTO);
        assertFalse(Settings.HIDE_LIKED_POSTS.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.HIDE_LIKED_POSTS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, PHOTO), shown(DASHBOARD, page));
        String line = "";
        for (String each : HookStatus.report()) {
            if (each.startsWith(FamilyNames.HIDE_LIKED_POSTS + ":")) line = each;
        }
        assertTrue(String.join(" | ", HookStatus.report()), line.contains("post removed 1"));
    }

    /**
     * Hide followed blogs in For you starts off. Turned on, a post from a blog Tumblr says you
     * follow leaves a page of the For you tab, and the posts around it stay.
     */
    @Test
    public void hideFollowedBlogsTakesTheirPostsOutOfForYou() {
        List<Object> page = Arrays.asList(TEXT, FOLLOWED, PHOTO);
        Object forYou = TimelineItems.forYouTab();
        assertFalse(Settings.HIDE_FOLLOWED_IN_FOR_YOU.get());
        assertSame(page, shown(forYou, page));
        Settings.HIDE_FOLLOWED_IN_FOR_YOU.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, PHOTO), shown(forYou, page));
        String line = "";
        for (String each : HookStatus.report()) {
            if (each.startsWith(FamilyNames.HIDE_FOLLOWED_IN_FOR_YOU + ":")) line = each;
        }
        assertTrue(String.join(" | ", HookStatus.report()), line.contains("post removed 1"));
        // The tab is For you by the id Tumblr logs it under or by the address it loads, whichever holds.
        assertEquals("by its address", Arrays.asList(TEXT, PHOTO),
                shown(new TimelineItems.Tab("renamed", TimelineItems.FOR_YOU_URI, true), page));
        assertEquals("by its id", Arrays.asList(TEXT, PHOTO),
                shown(new TimelineItems.Tab(TimelineItems.FOR_YOU_ID, "/v2/elsewhere", true), page));
        // A card answers by what its wrapper noted.
        HushPostFacts followed = wrapper(DashboardPosts.FOLLOWED), plain = wrapper(0);
        assertEquals(Collections.singletonList(plain), shown(forYou, Arrays.asList(followed, plain)));
    }

    /** Following, Your tags, Explore and every other screen keep the posts of blogs you follow. */
    @Test
    public void followedBlogsStayEverywhereButForYou() {
        Settings.HIDE_FOLLOWED_IN_FOR_YOU.save(true);
        List<Object> page = Arrays.asList(TEXT, FOLLOWED, PHOTO);
        assertSame("Following, a class with no tab arguments", page, shown(DASHBOARD, page));
        assertSame("Your tags", page, shown(new TimelineItems.Tab("hub_of_hubs", "/v2/timeline/hubs", true), page));
        assertSame("a tab with no id or address", page, shown(new TimelineItems.Tab(null, null, true), page));
        assertSame("the same tab class under Explore", page,
                shown(new TimelineItems.Tab(TimelineItems.FOR_YOU_ID, TimelineItems.FOR_YOU_URI, false), page));
        assertSame("a permalink or any other screen", page, shown(new Object(), page));
        assertSame("no screen", page, shown(null, page));
        List<Object> parsed = Arrays.asList(TimelineItems.postWith(new TextBlock("hello")),
                TimelineItems.followedPostWith(new TextBlock("from a blog you follow")));
        assertSame("the dashboard's response", parsed, TimelineItems.onTheDashboard(parsed));
        assertSame("a blog", parsed, TimelineItems.onABlog(parsed));
    }

    /** Without its patch in the build, or while paused, Hide followed blogs in For you takes nothing out. */
    @Test
    public void hideFollowedBlogsNeedsItsPatchAndStopsWhilePaused() {
        Settings.HIDE_FOLLOWED_IN_FOR_YOU.save(true);
        List<Object> page = Arrays.asList(TEXT, FOLLOWED);
        Object forYou = TimelineItems.forYouTab();
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.FOLLOWED_IN_FOR_YOU)));
        assertSame("without its patch", page, shown(forYou, page));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        assertEquals(Collections.singletonList(TEXT), shown(forYou, page));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            assertSame("paused", page, shown(forYou, page));
        } finally {
            PauseForTests.resume();
        }
    }

    /** A For you page that held nothing but followed blogs goes on to the next page. */
    @Test
    public void aForYouPageOfFollowedBlogsGoesOnToTheNextPage() {
        TimelinePagingForTests.reset();
        try {
            Settings.HIDE_FOLLOWED_IN_FOR_YOU.save(true);
            assertTrue(shown(TimelineItems.forYouTab(), Arrays.asList(FOLLOWED, FOLLOWED)).isEmpty());
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains(TimelinePagingForTests.EMPTIED + " 1"));
        } finally {
            TimelinePagingForTests.reset();
        }
    }

    /** A card answers by what its wrapper noted, the way Tumblr's cards reach the hook. */
    @Test
    public void aCardIsJudgedByWhatItsWrapperNoted() {
        Settings.HIDE_LIKED_POSTS.save(true);
        Settings.HIDE_OWN_REBLOGS.save(true);
        HushPostFacts liked = wrapper(DashboardPosts.LIKED), yours = wrapper(DashboardPosts.OWN_REBLOG), plain = wrapper(0);
        assertEquals(Collections.singletonList(plain), shown(DASHBOARD, Arrays.asList(liked, plain, yours)));
        // An item the hook can't read a post from stays.
        Object unknown = new Object();
        List<Object> page = Arrays.asList(unknown, TEXT);
        assertSame(page, shown(DASHBOARD, page));
    }

    /**
     * A post you open, your review queue, a Blaze list, the audio player, Explore and every other
     * screen keep liked posts and your reblogs. Parsing never takes them out, even from the
     * dashboard's own response.
     */
    @Test
    public void likedPostsAndYourReblogsStayEverywhereButTheDashboard() {
        Settings.HIDE_LIKED_POSTS.save(true);
        Settings.HIDE_OWN_REBLOGS.save(true);
        List<Object> page = Arrays.asList(TEXT, LIKED, YOUR_REBLOG);
        assertSame("a permalink or any other screen", page, shown(new Object(), page));
        assertSame("a community's page or the Communities tab", page, shown(OTHER_TAB, page));
        assertSame("Explore, a tag or a search", page, shown(new Screen(false, true), page));
        assertSame("no screen", page, shown(null, page));
        List<Object> parsed = Arrays.asList(TimelineItems.postWith(new TextBlock("hello")),
                TimelineItems.likedPostWith(new TextBlock("liked already")),
                TimelineItems.yourReblogOf(Collections.singletonList(new TextBlock("first")), new TextBlock("mine")));
        assertSame("the dashboard's response", parsed, TimelineItems.onTheDashboard(parsed));
        assertSame("a blog", parsed, TimelineItems.onABlog(parsed));
        assertSame("likes", parsed, TimelineItems.inLikes(parsed));
        assertSame("search", parsed, TimelineItems.inSearchResults(parsed));
        assertSame("an unknown page", parsed, TimelineFilter.filter(parsed));
    }

    /** Without its patch in the build, or while paused, a switch takes nothing out. */
    @Test
    public void eachSwitchNeedsItsPatchAndStopsWhilePaused() {
        Settings.HIDE_LIKED_POSTS.save(true);
        Settings.HIDE_OWN_REBLOGS.save(true);
        List<Object> page = Arrays.asList(TEXT, LIKED, YOUR_REBLOG);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(
                PatchFamily.Capability.LIKED_POSTS, PatchFamily.Capability.OWN_REBLOG_POSTS)));
        assertSame("without either patch", page, shown(DASHBOARD, page));
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.OWN_REBLOG_POSTS)));
        assertEquals("liked posts only", Arrays.asList(TEXT, YOUR_REBLOG), shown(DASHBOARD, page));
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.LIKED_POSTS)));
        assertEquals("your reblogs only", Arrays.asList(TEXT, LIKED), shown(DASHBOARD, page));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        assertEquals(Collections.singletonList(TEXT), shown(DASHBOARD, page));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            assertSame("paused", page, shown(DASHBOARD, page));
        } finally {
            PauseForTests.resume();
        }
    }

    /** Tumblr takes an empty page for the end of the feed, so a page these switches empty goes on. */
    @Test
    public void aDashboardPageTheyEmptyGoesOnToTheNextPage() {
        TimelinePagingForTests.reset();
        try {
            Settings.HIDE_LIKED_POSTS.save(true);
            assertTrue(shown(DASHBOARD, Arrays.asList(LIKED, LIKED)).isEmpty());
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains(TimelinePagingForTests.EMPTIED + " 1"));
        } finally {
            TimelinePagingForTests.reset();
        }
    }

    // A mutual's posts, as seen by an account whose blogs are "Me" and "side-blog".
    /** A mutual's reblog straight from your blog, of a post someone else made first. */
    private static final Object REBLOGGED_FROM_YOU = TimelineItems.reblogFromBlogs("me", "someone", false).getData();
    /** A mutual's reblog, by way of someone else, of a post your side blog made. */
    private static final Object YOUR_POST_REBLOGGED = TimelineItems.reblogFromBlogs("someone", "side-blog", false).getData();
    /** A mutual's reblog of a post that has nothing to do with you. */
    private static final Object THEIRS_REBLOGGED = TimelineItems.reblogFromBlogs("someone", "stranger", false).getData();
    /** Your own reblog of a post from your other blog: Tumblr says you can edit it. */
    private static final Object YOU_REBLOGGED_YOURSELF = TimelineItems.reblogFromBlogs("side-blog", "side-blog", true).getData();

    /** Signs in as an account whose blogs are [blogs], with Tumblr's fresh user/info. */
    private static void signedInAs(String... blogs) {
        MatureAccountsForTests.reset();
        MatureAccountsForTests.commit(TimelineItems.accountWithBlogs(blogs));
    }

    /**
     * Hide reblogs of your posts starts off. Turned on, someone else's reblog of a post from one
     * of your blogs leaves a dashboard page, whether it came straight from you or your blog made
     * the post first. A mutual's own post, their reblog of someone else's post and your own
     * reblogs stay.
     */
    @Test
    public void hideReblogsOfYourPostsTakesOtherPeoplesReblogsOfYoursOffTheDashboard() {
        signedInAs("Me", "side-blog");
        List<Object> page = Arrays.asList(TEXT, REBLOGGED_FROM_YOU, THEIRS_REBLOGGED, YOUR_POST_REBLOGGED,
                YOU_REBLOGGED_YOURSELF, YOUR_POST);
        assertFalse(Settings.HIDE_REBLOGS_OF_YOURS.get());
        assertSame(page, shown(DASHBOARD, page));
        Settings.HIDE_REBLOGS_OF_YOURS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, THEIRS_REBLOGGED, YOU_REBLOGGED_YOURSELF, YOUR_POST), shown(DASHBOARD, page));
        String line = "";
        for (String each : HookStatus.report()) {
            if (each.startsWith(FamilyNames.HIDE_REBLOGS_OF_YOURS + ":")) line = each;
        }
        assertTrue(String.join(" | ", HookStatus.report()), line.contains("post removed 2"));
        // Hide your own reblogs takes your reblog out too, under its own name.
        Settings.HIDE_OWN_REBLOGS.save(true);
        assertEquals(Arrays.asList(TEXT, THEIRS_REBLOGGED, YOUR_POST), shown(DASHBOARD, page));
    }

    /**
     * On a real dashboard each item is a card around a wrapper that no longer has the post, only
     * the note taken from it. The rule has to work from that note.
     */
    @Test
    public void hideReblogsOfYourPostsWorksFromWhatACardNoted() {
        signedInAs("Me", "side-blog");
        Settings.HIDE_REBLOGS_OF_YOURS.save(true);
        HushPostFacts text = card(TEXT), theirs = card(THEIRS_REBLOGGED), yourself = card(YOU_REBLOGGED_YOURSELF),
                yours = card(YOUR_POST), never = () -> null;
        assertEquals(Arrays.asList(text, theirs, yourself, yours, never),
                shown(DASHBOARD, Arrays.asList(text, card(REBLOGGED_FROM_YOU), theirs, card(YOUR_POST_REBLOGGED), yourself, yours, never)));
        // The account's blogs are asked for when the page comes, not when the card was built.
        HushPostFacts early = card(REBLOGGED_FROM_YOU);
        signedInAs("another-blog");
        assertEquals(Collections.singletonList(early), shown(DASHBOARD, Collections.singletonList(early)));
    }

    /**
     * Your blog's page, a post you open and every screen but the dashboard keep reblogs of your
     * posts. So does the dashboard's response as it's parsed.
     */
    @Test
    public void reblogsOfYourPostsStayEverywhereButTheDashboard() {
        signedInAs("me", "side-blog");
        Settings.HIDE_REBLOGS_OF_YOURS.save(true);
        List<Object> page = Arrays.asList(TEXT, REBLOGGED_FROM_YOU, YOUR_POST_REBLOGGED);
        assertSame("your blog, a permalink or any other screen", page, shown(new Object(), page));
        assertSame("a community's page or the Communities tab", page, shown(OTHER_TAB, page));
        assertSame("Explore, a tag or a search", page, shown(new Screen(false, true), page));
        assertSame("no screen", page, shown(null, page));
        List<Object> parsed = Arrays.asList(TimelineItems.postWith(new TextBlock("hello")),
                TimelineItems.reblogFromBlogs("me", "me", false));
        assertSame("the dashboard's response", parsed, TimelineItems.onTheDashboard(parsed));
        assertSame("a blog", parsed, TimelineItems.onABlog(parsed));
    }

    /**
     * Until Tumblr has the signed-in account's blogs from a fresh user/info response, or when it
     * can't read them, every post stays.
     */
    @Test
    public void withoutTheAccountsBlogsEveryPostStays() {
        Settings.HIDE_REBLOGS_OF_YOURS.save(true);
        List<Object> page = Arrays.asList(TEXT, REBLOGGED_FROM_YOU);
        MatureAccountsForTests.reset();
        assertSame("no account yet", page, shown(DASHBOARD, page));
        MatureAccountsForTests.commit((HushAccountIdentity) () -> "no-blogs-bridge");
        assertSame("an account without the blogs bridge", page, shown(DASHBOARD, page));
        signedInAs();
        assertSame("an account with no blogs", page, shown(DASHBOARD, page));
        signedInAs("me");
        assertEquals(Collections.singletonList(TEXT), shown(DASHBOARD, page));
        // A post model without the reblog source bridge stays.
        Object unbridged = new Object();
        List<Object> mixed = Arrays.asList(unbridged, TEXT);
        assertSame(mixed, shown(DASHBOARD, mixed));
    }

    /** Without its patch in the build, or while paused, Hide reblogs of your posts takes nothing out. */
    @Test
    public void hideReblogsOfYourPostsNeedsItsPatchAndStopsWhilePaused() {
        signedInAs("me");
        Settings.HIDE_REBLOGS_OF_YOURS.save(true);
        List<Object> page = Arrays.asList(TEXT, REBLOGGED_FROM_YOU);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.REBLOGS_OF_YOURS)));
        assertSame("without its patch", page, shown(DASHBOARD, page));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        assertEquals(Collections.singletonList(TEXT), shown(DASHBOARD, page));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            assertSame("paused", page, shown(DASHBOARD, page));
        } finally {
            PauseForTests.resume();
        }
    }

    /** A dashboard page left empty by Hide reblogs of your posts goes on to the next one. */
    @Test
    public void aPageOfReblogsOfYourPostsGoesOnToTheNextPage() {
        TimelinePagingForTests.reset();
        try {
            signedInAs("me", "side-blog");
            Settings.HIDE_REBLOGS_OF_YOURS.save(true);
            assertTrue(shown(DASHBOARD, Arrays.asList(REBLOGGED_FROM_YOU, YOUR_POST_REBLOGGED)).isEmpty());
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains(TimelinePagingForTests.EMPTIED + " 1"));
        } finally {
            TimelinePagingForTests.reset();
        }
    }
}
