/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.ComponentCallbacks2;

import org.robolectric.RuntimeEnvironment;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.rootmute.HushAccountIdentity;
import app.hushtumblr.extension.tumblr.rootmute.MatureAccountsForTests;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;
import okhttp3.OkHttpClient;

/** #28: a post opened full screen from a blog swiped on into related posts from all over Tumblr. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class BlogViewerTest {
    private static final String RELATED = "/v2/tumblr_tv/channel/related/staff/400";
    private static final String MARKED = BlogViewerForTests.PAGE_PATH + "&hush_blog_viewer=400";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() throws JSONException {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        Settings.FULL_SCREEN_STAYS_ON_BLOG.resetToDefault();
        PauseForTests.resume();
        HookStatus.clear();
        BlogPages.forget();
        BlogPages.remember(BlogViewerForTests.PAGE_PATH, BlogViewerForTests.PAGE);
    }

    @After public void restore() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.resetToDefault();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.clear();
        BlogViewerPages.resetMemoryCallbacksForTests();
        BlogPages.forget();
        BlogViewer.moreContent(null, null, null);
    }

    private static String open(String screen, String postId) {
        BlogViewer.opening(screen);
        return BlogViewer.moreContent("staff", postId, RELATED);
    }

    @Test public void theSwitchStartsOffAndTumblrsRelatedPostsStand() {
        assertFalse(Settings.FULL_SCREEN_STAYS_ON_BLOG.defaultValue);
        assertEquals(RELATED, open("BlogPagesTabPosts", "400"));
    }

    @Test public void withTheSwitchOnABlogsPostGoesOnIntoItsOwnPage() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        for (String screen : BlogPages.BLOG_SCREENS) assertEquals(screen, MARKED, open(screen, "400"));
    }

    @Test public void aPostOpenedAnywhereElseKeepsTumblrsRelatedPosts() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        for (String screen : new String[] {"Dashboard", "Explore", "SearchResultsTab", "TagSearch", "BlogPagesTabLikes", "", null})
            assertEquals(String.valueOf(screen), RELATED, open(screen, "400"));
    }

    @Test public void aPostOnNoPageSeenKeepsTumblrsRelatedPosts() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        assertEquals(RELATED, open("BlogPagesTabPosts", "999"));
    }

    @Test public void aPageNotedForAnotherBlogKeepsTumblrsRelatedPosts() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        BlogViewer.opening("BlogPagesTabPosts");
        assertEquals(RELATED, BlogViewer.moreContent("someoneelse", "400", RELATED));
        for (String blog : new String[] {"staff", "Staff", "staff.tumblr.com"}) {
            BlogViewer.opening("BlogPagesTabPosts");
            assertEquals(blog, MARKED, BlogViewer.moreContent(blog, "400", RELATED));
        }
        assertTrue(BlogPages.pageOf("/v2/blog/t:abc123/posts?npf=true", "staff"));
        assertFalse(BlogPages.pageOf("/v2/blog/staffer.tumblr.com/posts", "staff"));
        assertFalse(BlogPages.pageOf("/v2/blog/staff.tumblr.com/posts", null));
        assertFalse(BlogPages.pageOf("/related/staff/posts", "staff"));
    }

    @Test public void aLogoutOrAnotherAccountForgetsTheNotedPages() throws JSONException {
        MatureAccountsForTests.reset();
        try {
            MatureAccountsForTests.commit(new Account("account-a"));
            BlogPages.remember(BlogViewerForTests.PAGE_PATH, BlogViewerForTests.PAGE);
            MatureAccountsForTests.commit(new Account("account-a"));
            assertEquals("the same account coming in again", MARKED, BlogPages.pageHolding("400"));
            MatureAccountsForTests.commit(new Account("account-b"));
            assertNull("another account", BlogPages.pageHolding("400"));
            BlogPages.remember(BlogViewerForTests.PAGE_PATH, BlogViewerForTests.PAGE);
            RootPostMutes.logout();
            assertNull("a logout", BlogPages.pageHolding("400"));
        } finally {
            MatureAccountsForTests.restore();
        }
    }

    @Test public void onlyAPlainReplyWithinTheLimitIsReadForRewriting() {
        assertTrue(ReplyText.readable(null, -1));
        assertTrue(ReplyText.readable("", 10));
        assertTrue(ReplyText.readable(" Identity ", 10));
        assertTrue(ReplyText.readable(null, ReplyText.MOST_BYTES));
        assertFalse(ReplyText.readable(null, ReplyText.MOST_BYTES + 1));
        for (String encoding : new String[] {"gzip", "br", "deflate", "gzip, identity"})
            assertFalse(encoding, ReplyText.readable(encoding, 10));
    }

    private static final class Account implements HushAccountIdentity {
        private final String id;
        Account(String id) { this.id = id; }
        @Override public String hushAccountId() { return id; }
    }

    @Test public void theScreenIsTakenOnlyOnce() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        assertEquals(MARKED, open("BlogPagesTabPosts", "400"));
        assertEquals("a later opening that didn't say where from", RELATED, BlogViewer.moreContent("staff", "400", RELATED));
    }

    @Test public void withoutTheHooksInTheBuildTumblrsRelatedPostsStand() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.BLOG_VIEWER)));
        assertEquals(RELATED, open("BlogPagesTabPosts", "400"));
    }

    @Test public void aScreenNamedWithoutTheHooksInTheBuildIsntKept() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.BLOG_VIEWER)));
        BlogViewer.opening("BlogPagesTabPosts");
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        assertEquals(RELATED, BlogViewer.moreContent("staff", "400", RELATED));
    }

    @Test public void thePagesGoIntoAClientOnlyInABuildWithTheHooks() {
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.BLOG_VIEWER)));
        BlogViewerPages.install(new OkHttpClient.Builder());
        String report = String.join("\n", HookStatus.report());
        assertFalse("the client's interceptors are never touched: " + report, report.contains("UnsupportedOperationException"));

        // The compile-only OkHttp throws on interceptors(), so reaching it shows up as a caught failure.
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        BlogViewerPages.install(new OkHttpClient.Builder());
        report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("UnsupportedOperationException"));
    }

    @Test public void aPauseLeavesTumblrsRelatedPostsAndKeepsTheSwitch() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        for (HushTumblrPause.Reason reason : HushTumblrPause.Reason.values()) {
            if (reason == HushTumblrPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), RELATED, open("BlogPagesTabPosts", "400"));
            assertTrue(reason.name(), Settings.FULL_SCREEN_STAYS_ON_BLOG.savedValue());
            PauseForTests.resume();
        }
        assertEquals(MARKED, open("BlogPagesTabPosts", "400"));
    }

    @Test public void beforeTheSettingsAreReadyTumblrsRelatedPostsStand() {
        Settings.FULL_SCREEN_STAYS_ON_BLOG.save(true);
        SettingsContextRule.withoutContext(() -> assertEquals(RELATED, open("BlogPagesTabPosts", "400")));
    }

    @Test public void theViewersFirstPageHoldsThePostsAfterTheOneOpenedInTheBlogsOrder() throws JSONException {
        JSONObject timeline = timeline(BlogPages.asViewerPage(BlogViewerForTests.PAGE, "400"));
        assertEquals("the reblog and the older post, not the pinned post above", List.of("300", "200"), ids(timeline));
        JSONObject next = timeline.getJSONObject("_links").getJSONObject("next");
        assertEquals("/v2/blog/staff.tumblr.com/posts?npf=true&page_number=abc&hush_blog_viewer=next", next.getString("href"));
        assertEquals("next", next.getJSONObject("query_params").getString("hush_blog_viewer"));
        assertEquals("GET", next.getString("method"));
    }

    @Test public void thePinnedPostGoesOnIntoTheWholePage() throws JSONException {
        assertEquals(List.of("400", "300", "200"), ids(timeline(BlogPages.asViewerPage(BlogViewerForTests.PAGE, "100"))));
    }

    @Test public void theBlogsLaterPagesKeepEveryPost() throws JSONException {
        assertEquals(List.of("100", "400", "300", "200"), ids(timeline(BlogPages.asViewerPage(BlogViewerForTests.PAGE, "next"))));
    }

    @Test public void aPostThatMovedOffItsPageGoesOnIntoThePostsOlderThanIt() throws JSONException {
        assertEquals(List.of("100", "300", "200"), ids(timeline(BlogPages.asViewerPage(BlogViewerForTests.PAGE, "350"))));
        assertEquals(List.of(), ids(timeline(BlogPages.asViewerPage(BlogViewerForTests.PAGE, "50"))));
        assertEquals(List.of("100", "400", "300", "200"), ids(timeline(BlogPages.asViewerPage(BlogViewerForTests.PAGE, "1000"))));
    }

    @Test public void theBlogsLastPageHasNoNextLink() throws JSONException {
        String last = "{\"response\":{\"posts\":[{\"object_type\":\"post\",\"id_string\":\"5\"}],\"_links\":{}}}";
        JSONObject timeline = timeline(BlogPages.asViewerPage(last, "next"));
        assertEquals(List.of("5"), ids(timeline));
        assertFalse(timeline.has("_links"));
    }

    @Test public void anythingOnThePageThatIsntAPostIsLeftOut() throws JSONException {
        String mixed = "{\"response\":{\"posts\":[{\"object_type\":\"blog_card\",\"id_string\":\"9\"},{\"display_type\":1},"
                + "{\"object_type\":\"post\",\"id\":7}]}}";
        assertEquals(List.of("7"), ids(timeline(BlogPages.asViewerPage(mixed, "next"))));
    }

    @Test public void onlyTumblrsBlogPagesAreNoted() {
        assertTrue(BlogPages.blogPage("GET", "api-http2.tumblr.com", "/v2/blog/staff.tumblr.com/posts"));
        assertTrue(BlogPages.blogPage("GET", "api.tumblr.com", "/v2/blog/t:abc/posts"));
        assertFalse(BlogPages.blogPage("POST", "api.tumblr.com", "/v2/blog/staff.tumblr.com/posts"));
        assertFalse(BlogPages.blogPage("GET", "api.tumblr.com", "/v2/blog/staff.tumblr.com/posts/400"));
        assertFalse(BlogPages.blogPage("GET", "api.tumblr.com", "/v2/blog/staff.tumblr.com/likes"));
        assertFalse(BlogPages.blogPage("GET", "api.tumblr.com", "/v2/blog//posts"));
        assertFalse(BlogPages.blogPage("GET", "evil.example", "/v2/blog/staff.tumblr.com/posts"));
        assertFalse(BlogPages.blogPage("GET", "nottumblr.com", "/v2/blog/staff.tumblr.com/posts"));
    }

    @Test public void theMarkerComesOffBeforeTheRequestGoesOut() {
        assertEquals("400", BlogPages.marker("npf=true&hush_blog_viewer=400"));
        assertEquals("next", BlogPages.marker("hush_blog_viewer=next&page_number=abc"));
        assertNull(BlogPages.marker("npf=true"));
        assertNull(BlogPages.marker(null));
        assertEquals("npf=true", BlogPages.unmarked("npf=true&hush_blog_viewer=400"));
        assertEquals("page_number=abc", BlogPages.unmarked("hush_blog_viewer=next&page_number=abc"));
        assertNull(BlogPages.unmarked("hush_blog_viewer=400"));
        assertEquals("/v2/blog/staff/posts?hush_blog_viewer=1", BlogPages.mark("/v2/blog/staff/posts", "1"));
    }

    @Test public void theNotesKeepOnlyTheNewestPosts() throws JSONException {
        StringBuilder posts = new StringBuilder();
        for (int k = 1; k <= BlogPages.REMEMBERED + 1; k++) {
            if (posts.length() > 0) posts.append(',');
            posts.append("{\"object_type\":\"post\",\"id_string\":\"").append(1000 + k).append("\"}");
        }
        BlogPages.remember("/v2/blog/big/posts", "{\"response\":{\"posts\":[" + posts + "]}}");
        assertNull("the page noted before it is forgotten", BlogPages.pageHolding("400"));
        assertNull("and so is the first post past the limit", BlogPages.pageHolding("1001"));
        assertEquals("/v2/blog/big/posts?hush_blog_viewer=1002", BlogPages.pageHolding("1002"));
    }

    @Test public void anUnreadablePageIsAnEmptyAnswer() throws JSONException {
        JSONObject timeline = timeline(BlogPages.emptyViewerPage());
        assertEquals(0, timeline.getJSONArray("elements").length());
    }

    @Test public void trimMemoryEvictsOldestPagesOnLightTrimAndClearsOnCriticalOrBackground() throws JSONException {
        BlogPages.forget();
        StringBuilder posts = new StringBuilder();
        for (int k = 1; k <= 120; k++) {
            if (posts.length() > 0) posts.append(',');
            posts.append("{\"object_type\":\"post\",\"id_string\":\"").append(2000 + k).append("\"}");
        }
        BlogPages.remember("/v2/blog/trim/posts", "{\"response\":{\"posts\":[" + posts + "]}}");
        assertEquals(120, BlogPages.rememberedCount());

        // Access post 2001 so it becomes most recently used and survives a light trim.
        assertEquals("/v2/blog/trim/posts?hush_blog_viewer=2001", BlogPages.pageHolding("2001"));

        Application app = RuntimeEnvironment.getApplication();
        BlogViewerPages.registerMemoryCallbacks(app);
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN);
        assertEquals(BlogPages.TRIMMED_REMEMBERED, BlogPages.rememberedCount());
        assertEquals("recently accessed post stays after light trim",
                "/v2/blog/trim/posts?hush_blog_viewer=2001", BlogPages.pageHolding("2001"));
        assertNull("oldest unaccessed post is evicted", BlogPages.pageHolding("2002"));

        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL);
        assertEquals(0, BlogPages.rememberedCount());
        assertNull(BlogPages.pageHolding("2001"));

        BlogPages.remember("/v2/blog/trim/posts", "{\"response\":{\"posts\":[{\"object_type\":\"post\",\"id_string\":\"3001\"}]}}");
        assertEquals(1, BlogPages.rememberedCount());
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND);
        assertEquals(0, BlogPages.rememberedCount());

        BlogPages.remember("/v2/blog/trim/posts", "{\"response\":{\"posts\":[{\"object_type\":\"post\",\"id_string\":\"3002\"}]}}");
        assertEquals(1, BlogPages.rememberedCount());
        app.onLowMemory();
        assertEquals(0, BlogPages.rememberedCount());
    }

    private static JSONObject timeline(String answer) throws JSONException {
        return new JSONObject(answer).getJSONObject("response").getJSONObject("timeline");
    }

    private static List<String> ids(JSONObject timeline) throws JSONException {
        JSONArray elements = timeline.getJSONArray("elements");
        List<String> out = new ArrayList<>();
        for (int k = 0; k < elements.length(); k++) {
            JSONObject post = elements.getJSONObject(k);
            out.add(post.has("id_string") ? post.getString("id_string") : String.valueOf(post.get("id")));
        }
        return out;
    }
}
