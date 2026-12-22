/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.tumblr.rumblr.model.Banner;
import com.tumblr.rumblr.model.BlazedPost;
import com.tumblr.rumblr.model.SponsoredState;
import com.tumblr.rumblr.model.TimelineObject;
import com.tumblr.rumblr.model.TimelineObjectType;
import com.tumblr.rumblr.model.Timelineable;
import com.tumblr.rumblr.model.link.ActionLink;
import com.tumblr.rumblr.model.link.Link;
import com.tumblr.rumblr.model.post.DisplayType;
import com.tumblr.rumblr.model.post.blocks.TextBlock;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/** What Hide ads and the suggestion card switches take out of a page of posts, and what they leave. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class TimelineFilterTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void everyPatchIsIn() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        // Another test class's filter runs may have emptied a page in this sandbox already.
        TimelinePaging.resetForTests();
    }

    @After
    public void restore() {
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.HIDE_ADS.resetToDefault();
        Settings.KEEP_BLAZE_POSTS.resetToDefault();
        Settings.HIDE_REBLOGS.resetToDefault();
        Settings.HIDE_TEXT_POSTS.resetToDefault();
        Settings.HIDE_POSTS_WITH_WORDS.resetToDefault();
        TextSettings.HIDDEN_WORDS.resetToDefault();
        Settings.HIDE_SUGGESTED_BLOGS.resetToDefault();
        Settings.HIDE_SUGGESTED_COMMUNITIES.resetToDefault();
        Settings.HIDE_SUGGESTED_TAGS.resetToDefault();
        Settings.HIDE_FOLLOWED_TAGS_ROW.resetToDefault();
        Settings.HIDE_WATCH_IT_ROWS.resetToDefault();
        Settings.HIDE_MORE_POSTS_LIKE_THIS.resetToDefault();
        Settings.HIDE_FEATURED_POSTS.resetToDefault();
        TimelineFilter.carouselItemsForTests = null;
        TimelinePaging.resetForTests();
        PauseForTests.resume();
        HookStatus.clear();
    }

    /** Tumblr's load types, by the names its own enum gives them. */
    private enum Load { AUTO_REFRESH, USER_REFRESH, RESUME, PAGINATION }

    /** One way a page reaches the filter: the response Tumblr parsed it for. */
    private interface Feed {
        List<?> load(List<?> page);
    }

    @Test
    public void everyAdKindIsTakenOutAndThePostsAroundItStayInOrder() {
        for (String type : TimelineFilter.AD_TYPES) {
            List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.valueOf(type)),
                    TimelineItems.post());
            List<?> shown = TimelineFilter.filter(page);
            assertEquals(type, 2, shown.size());
            assertSame(page.get(0), shown.get(0));
            assertSame(page.get(2), shown.get(1));
        }
    }

    /**
     * A tag's page and search results carry a one-line promotion between posts, "Made with
     * WordPress" with an Install button (#16). Hide ads takes it out of both, and with Hide ads off or
     * paused it stays.
     */
    @Test
    public void theOneLinePromotionGoesFromTagPagesAndSearch() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.SINGLE_LINE_CTA),
                TimelineItems.post());
        List<Object> posts = Arrays.asList(page.get(0), page.get(2));
        assertEquals(posts, TimelineItems.onATagPage(page));
        assertEquals(posts, TimelineItems.inSearchResults(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("ad removed 2"));

        Settings.HIDE_ADS.save(false);
        assertSame(page, TimelineItems.onATagPage(page));
        assertSame(page, TimelineItems.inSearchResults(page));
        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(page, TimelineItems.onATagPage(page));
    }

    @Test
    public void aPostTumblrLabelsSponsoredIsTakenOut() {
        List<Object> page = Arrays.asList(TimelineItems.sponsoredPost(), TimelineItems.post());
        List<?> shown = TimelineFilter.filter(page);
        assertEquals(1, shown.size());
        assertSame(page.get(1), shown.get(0));
    }

    /**
     * A takeover banner that names its sponsor goes, and so does a sponsored day banner. A banner
     * with no sponsor or a blank one, as Answer Time's comes, stays. With Hide ads off or paused
     * every banner stays.
     */
    @Test
    public void sponsoredBannersAreTakenOutAndOtherBannersStay() {
        TimelineObject sponsored = new TimelineObject(new Banner("Acme Pictures"), false);
        TimelineObject unsponsored = new TimelineObject(new Banner(null), false);
        TimelineObject blank = new TimelineObject(new Banner(" "), false);
        List<Object> page = Arrays.asList(TimelineItems.post(), sponsored, unsponsored, blank,
                TimelineItems.of(TimelineObjectType.RICH_BANNER), TimelineItems.post());
        assertEquals(Arrays.asList(page.get(0), unsponsored, blank, page.get(5)), TimelineFilter.filter(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("ad removed 2"));

        Settings.HIDE_ADS.save(false);
        assertSame(page, TimelineFilter.filter(page));
        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(page, TimelineFilter.filter(page));
    }

    /** A banner whose sponsor can't be read is kept, and the failure is reported. */
    @Test
    public void aBannerWhoseSponsorCantBeReadIsKept() {
        TimelineObject broken = new TimelineObject(new Banner("Acme Pictures") {
            @Override public String getSponsoredBy() { throw new IllegalStateException("unreadable"); }
        }, false);
        List<Object> page = Arrays.asList(broken, TimelineItems.post());
        assertSame(page, TimelineFilter.filter(page));
        assertTrue(String.join("\n", HookStatus.report("")).contains("timeline item"));
    }

    /**
     * A paid Blaze post is a plain post the server tells Tumblr to show as sponsored, by its display
     * type, its display block or both, and Tumblr draws the server's "Sponsored with Blaze" line on
     * it. Each way goes and the posts around it stay in order, and with the switch off it stays.
     */
    @Test
    public void aPostServedAsAPaidPlacementIsTakenOut() {
        List<TimelineObject> paid = Arrays.asList(
                TimelineItems.postServed(null, DisplayType.SPONSORED),
                TimelineItems.postServed(SponsoredState.UNKNOWN, DisplayType.SPONSORED),
                TimelineItems.postServed(SponsoredState.NOT_SPONSORED, DisplayType.SPONSORED),
                TimelineItems.postServed(SponsoredState.SPONSORED, null),
                TimelineItems.postServed(SponsoredState.SPONSORED, DisplayType.NORMAL));
        for (TimelineObject item : paid) {
            List<Object> page = Arrays.asList(TimelineItems.post(), item, TimelineItems.post());
            assertEquals(Arrays.asList(page.get(0), page.get(2)), TimelineFilter.filter(page));
        }
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("ad removed 5"));

        Settings.HIDE_ADS.save(false);
        List<Object> page = Arrays.asList(TimelineItems.post(), paid.get(0), TimelineItems.post());
        assertSame(page, TimelineFilter.filter(page));
    }

    /**
     * A post served any other way stays: one from a blog you follow, a recommendation, Tumblr's own
     * promotion, and one whose display block says it isn't sponsored. Whether the post is blazed
     * doesn't come into it, so the same post on its own blog or from a blog you follow stays too.
     */
    @Test
    public void aPostServedAnyOtherWayStays() {
        List<Object> page = Arrays.asList(
                TimelineItems.postServed(null, null),
                TimelineItems.postServed(null, DisplayType.NORMAL),
                TimelineItems.postServed(SponsoredState.NOT_SPONSORED, null),
                TimelineItems.postServed(SponsoredState.UNKNOWN, DisplayType.NORMAL),
                TimelineItems.postServed(SponsoredState.NOT_SPONSORED, DisplayType.RECOMMENDATION),
                TimelineItems.postServed(null, DisplayType.IN_HOUSE),
                TimelineItems.postServed(SponsoredState.UNKNOWN, DisplayType.TRACK_SILENTLY));
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void paidHeaderIconsRemovePostsWithoutAnyTimelineSponsoredFlag() {
        TimelineObject blaze = TimelineItems.postWithHeader("blaze", false, false);
        TimelineObject sponsored = TimelineItems.postWithHeader("money-alt", false, false);
        TimelineObject organic = TimelineItems.organicBlazedPost();
        List<Object> page = Arrays.asList(organic, blaze, TimelineItems.post(), sponsored);
        assertEquals(Arrays.asList(organic, page.get(2)), TimelineFilter.filter(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("ad removed 2"));
        Settings.HIDE_ADS.save(false);
        assertSame(page, TimelineFilter.filter(page));
        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void followedEditableAndUnknownHeaderContextsStay() {
        List<Object> page = Arrays.asList(
                TimelineItems.postWithHeader("blaze", true, false),
                TimelineItems.postWithHeader("blaze", false, true),
                TimelineItems.postWithHeader("money-alt", true, false),
                TimelineItems.postWithHeader("money-alt", false, true),
                TimelineItems.postWithHeader(null, false, false),
                TimelineItems.postWithHeader("star", false, false),
                TimelineItems.postWithHeader("BLAZE", false, false),
                TimelineItems.postWithHeader("new-paid-icon", false, false),
                TimelineItems.blazed(TimelineItems.postWithHeader("blaze", false, false)));
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void paidIconsWithDefaultedOwnershipMetadataStay() {
        List<Object> page = Arrays.asList(
                TimelineItems.postWithHeader("blaze", false, false, false),
                TimelineItems.postWithHeader("money-alt", false, false, false),
                TimelineItems.postWithHeader("blaze", true, false, false),
                TimelineItems.postWithHeader("money-alt", false, true, false));
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void anUnreadableHeaderIsKeptAndReported() {
        TimelineObject broken = new TimelineObject(new TimelineItems.Post(null, null, null, null, null) {
            @Override public String hushHeaderIcon() { throw new IllegalStateException("unreadable"); }
        }, false);
        List<Object> page = Arrays.asList(broken, TimelineItems.postWithHeader("blaze", false, false));
        assertEquals(Arrays.asList(broken), TimelineFilter.filter(page));
        assertTrue(String.join("\n", HookStatus.report("")).contains("timeline item"));
    }

    /**
     * Keep Blaze posts leaves in a post whose header carries the server's Blaze icon, whether it came
     * with that header alone or served as sponsored too. Every other ad still goes: each network ad
     * kind (one carrying a Blaze header as well), a post labeled Sponsored or served as a paid
     * placement without the icon, the "money-alt" Sponsored header, a Blaze campaign object served
     * or labeled as sponsored even around a Blaze post, and an organic blazed post served as sponsored.
     */
    @Test
    public void keepBlazePostsKeepsOnlyPostsWithTheBlazeIcon() {
        Settings.KEEP_BLAZE_POSTS.save(true);
        TimelineObject header = TimelineItems.postWithHeader("blaze", false, false);
        TimelineObject served = TimelineItems.servedWithHeader("blaze", DisplayType.SPONSORED);
        List<Object> page = new ArrayList<>(Arrays.asList(header, TimelineItems.sponsoredPost(),
                TimelineItems.postServed(SponsoredState.SPONSORED, DisplayType.SPONSORED),
                TimelineItems.postWithHeader("money-alt", false, false),
                TimelineItems.servedWithHeader("money-alt", DisplayType.SPONSORED),
                TimelineItems.servedWithHeader("BLAZE", DisplayType.SPONSORED),
                TimelineItems.servedWithHeader(null, DisplayType.SPONSORED), served,
                new TimelineObject(new BlazedPost(served.getData()), false, null, DisplayType.SPONSORED),
                new TimelineObject(new BlazedPost(header.getData()), true),
                new TimelineObject(TimelineItems.organicBlazedPost().getData(), false, null, DisplayType.SPONSORED)));
        for (String type : TimelineFilter.AD_TYPES) {
            page.add(TimelineItems.of(TimelineObjectType.valueOf(type)));
            page.add(new TimelineObject(new BlazeIconAd(TimelineObjectType.valueOf(type)), false));
        }
        assertEquals(Arrays.asList(header, served), TimelineFilter.filter(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("Blaze post kept 2") && report.contains("ad removed " + (page.size() - 2)));
    }

    /**
     * With Keep Blaze posts on, what Hide ads already left stays: your own and followed blogs' posts
     * with a Blaze header, an organic blazed post and your Blaze campaign list. With Hide ads off or
     * paused it changes nothing, and turned off again Blaze posts go with the other ads.
     */
    @Test
    public void keepBlazePostsChangesNothingElse() {
        Settings.KEEP_BLAZE_POSTS.save(true);
        List<Object> organic = Arrays.asList(TimelineItems.postWithHeader("blaze", true, false),
                TimelineItems.postWithHeader("blaze", false, true), TimelineItems.organicBlazedPost(),
                TimelineItems.blazed(TimelineItems.postWithHeader("blaze", false, false)));
        assertSame(organic, TimelineFilter.filter(organic));
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.GEMINI_AD),
                TimelineItems.servedWithHeader("blaze", DisplayType.SPONSORED));
        Settings.HIDE_ADS.save(false);
        assertSame(page, TimelineFilter.filter(page));
        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(page, TimelineFilter.filter(page));
        PauseForTests.resume();
        assertEquals(Arrays.asList(page.get(0), page.get(2)), TimelineFilter.filter(page));
        Settings.KEEP_BLAZE_POSTS.save(false);
        assertEquals(Collections.singletonList(page.get(0)), TimelineFilter.filter(page));
    }

    /** A post Keep Blaze posts leaves in still meets the post switches: its kind and its words. */
    @Test
    public void aKeptBlazePostStillMeetsThePostSwitches() {
        Settings.KEEP_BLAZE_POSTS.save(true);
        List<Object> page = Arrays.asList(TimelineItems.servedWithHeader("blaze", DisplayType.SPONSORED,
                new TextBlock("Big Spoilers ahead")), TimelineItems.post());
        assertSame(page, TimelineFilter.filter(page));
        Settings.HIDE_TEXT_POSTS.save(true);
        assertEquals(Collections.singletonList(page.get(1)), TimelineFilter.filter(page));
        Settings.HIDE_TEXT_POSTS.save(false);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save(TimelineItems.PROBE_WORD);
        assertEquals(Collections.singletonList(page.get(1)), TimelineFilter.filter(page));
        // Each removal is counted under the switch that took it, and the post counts as kept only
        // on the pass that left it in.
        List<String> report = HookStatus.report("");
        assertTrue(report.toString(), report.contains(
                "Hide ads: invoked 3, 0 found, 0 missing. Counted: Blaze post kept 1"));
        assertTrue(report.toString(), report.contains(
                "Hide text posts: invoked 3, 0 found, 0 missing. Counted: post removed 1"));
        assertTrue(report.toString(), report.contains(
                "Hide posts with these words: invoked 3, 0 found, 0 missing. Counted: post removed 1"));
    }

    /** A network ad's card whose payload carries a Blaze header anyway. */
    private static final class BlazeIconAd implements Timelineable, HushPaidPost {
        private final TimelineObjectType type;
        BlazeIconAd(TimelineObjectType type) { this.type = type; }
        @Override public String getId() { return "ad"; }
        @Override public TimelineObjectType getTimelineObjectType() { return type; }
        @Override public String hushHeaderIcon() { return "blaze"; }
        @Override public boolean hushFollowed() { return false; }
        @Override public boolean hushCanEdit() { return false; }
        @Override public boolean hushPaidContextKnown() { return true; }
    }

    /**
     * Tumblr sends a post its staff feature with the server's "sparkle" header icon and the
     * marketing dismissal among its dismiss menu's choices. With Hide Featured posts on it goes,
     * counted as a post, and the posts around it stay in order. Off, as it starts, and paused, it
     * stays, and so it does in a build without the patch.
     */
    @Test
    public void aFeaturedPostGoesWhileTheSwitchIsOn() {
        TimelineObject featured = TimelineItems.featuredPost("sparkle", "/v2/user/dismiss/post",
                TimelineItems.MARKETING_DISMISSAL);
        List<Object> page = Arrays.asList(TimelineItems.post(), featured, TimelineItems.post());
        assertSame("off, as it starts", page, TimelineItems.onTheDashboard(page));

        Settings.HIDE_FEATURED_POSTS.save(true);
        assertEquals(Arrays.asList(page.get(0), page.get(2)), TimelineItems.onTheDashboard(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("Hide Featured posts") && report.contains("post removed 1"));

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("paused", page, TimelineItems.onTheDashboard(page));
        PauseForTests.resume();

        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.FEATURED_POSTS)));
        assertSame("a build without the patch", page, TimelineItems.onTheDashboard(page));
    }

    /**
     * Neither half alone makes a post featured: the sparkle icon with another dismissal or none, the
     * marketing dismissal under another icon or none, or Blaze and Sponsored icons with Hide ads
     * off. The marketing dismissal still counts with a query on its address, and a choice with no
     * link before it is skipped.
     */
    @Test
    public void onlyTheSparkleIconWithTheMarketingDismissalIsFeatured() {
        Settings.HIDE_FEATURED_POSTS.save(true);
        Settings.HIDE_ADS.save(false);
        List<Object> page = Arrays.asList(
                TimelineItems.featuredPost("sparkle", "/v2/user/dismiss/post"),
                TimelineItems.featuredPost("sparkle"),
                TimelineItems.postWithHeader("sparkle", false, false),
                TimelineItems.featuredPost("star", TimelineItems.MARKETING_DISMISSAL),
                TimelineItems.featuredPost(null, TimelineItems.MARKETING_DISMISSAL),
                TimelineItems.featuredPost("SPARKLE", TimelineItems.MARKETING_DISMISSAL),
                TimelineItems.featuredPost("blaze", TimelineItems.MARKETING_DISMISSAL),
                TimelineItems.featuredPost("money-alt", TimelineItems.MARKETING_DISMISSAL),
                TimelineItems.featuredPost("sparkle", "/v2/user/dismiss/marketing_post_extra"),
                TimelineItems.post());
        assertSame(page, TimelineItems.onTheDashboard(page));

        TimelineObject query = TimelineItems.featuredPost("sparkle", TimelineItems.MARKETING_DISMISSAL + "?tumblelog=featured");
        TimelineObject afterABlank = TimelineItems.featuredPost("sparkle", null, TimelineItems.MARKETING_DISMISSAL);
        List<Object> featured = Arrays.asList(query, TimelineItems.post(), afterABlank);
        assertEquals(Collections.singletonList(featured.get(1)), TimelineItems.onTheDashboard(featured));
        assertFalse(String.join("\n", HookStatus.report("")).contains("timeline item"));
    }

    /**
     * With every switch that reads an item on, each item's payload is still read once a page, the
     * heading check after the switches included. A dismiss menu's getters and a banner's missing
     * sponsor getter are looked up once per class, and the missing one still keeps the banner.
     */
    @Test
    public void eachItemIsReadOnceAPageHoweverManySwitchesAreOn() {
        Settings.KEEP_BLAZE_POSTS.save(true);
        Settings.HIDE_FEATURED_POSTS.save(true);
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Settings.HIDE_WATCH_IT_ROWS.save(true);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save(TimelineItems.PROBE_WORD);
        List<TimelineObject> page = Arrays.asList(TimelineItems.post(),
                TimelineItems.servedWithHeader("blaze", DisplayType.SPONSORED, new TextBlock("kept")),
                TimelineItems.featuredPost("sparkle", "/v2/user/dismiss/post"),
                TimelineItems.of(TimelineObjectType.BANNER),
                TimelineItems.of(TimelineObjectType.TITLE), TimelineItems.post());
        assertSame(page, TimelineItems.onTheDashboard(page));
        for (TimelineObject item : page) assertEquals(1, item.dataReadsForTests());

        int getters = TimelineFilter.gettersForTests();
        List<TimelineObject> again = Arrays.asList(TimelineItems.featuredPost("sparkle", "/v2/user/dismiss/post"),
                TimelineItems.of(TimelineObjectType.BANNER), TimelineItems.post());
        assertSame(again, TimelineItems.onTheDashboard(again));
        assertEquals(getters, TimelineFilter.gettersForTests());
        assertTrue(String.join("\n", HookStatus.report("")).contains("timeline item"));
    }

    /** A heading before a featured post stays, as it does before any post a post switch takes out. */
    @Test
    public void aHeadingBeforeAFeaturedPostStays() {
        Settings.HIDE_FEATURED_POSTS.save(true);
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.featuredPost("sparkle", TimelineItems.MARKETING_DISMISSAL), TimelineItems.post());
        assertEquals(Arrays.asList(page.get(0), page.get(2)), TimelineItems.onTheDashboard(page));
        assertFalse(String.join("\n", HookStatus.report("")).contains("heading removed"));
    }

    /** A page of nothing but featured posts comes back empty, and the feed goes on to its next page. */
    @Test
    public void aPageOfOnlyFeaturedPostsGoesOnToTheNextPage() {
        Settings.HIDE_FEATURED_POSTS.save(true);
        List<Object> page = Collections.singletonList(
                TimelineItems.featuredPost("sparkle", TimelineItems.MARKETING_DISMISSAL));
        Object fragment = new Object();
        assertEquals(Collections.emptyList(), TimelineItems.onTheDashboard(page));
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(fragment, Load.PAGINATION, new Object(), true));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelinePaging.EMPTIED + " 1"));
    }

    /** A dismiss menu that can't be read keeps the post and records the failure under the switch. */
    @Test
    public void anUnreadableDismissMenuIsKeptAndReported() {
        Settings.HIDE_FEATURED_POSTS.save(true);
        TimelineObject broken = TimelineItems.featuredPostLinking("sparkle", new UnreadableLink(),
                new ActionLink(TimelineItems.MARKETING_DISMISSAL));
        List<Object> page = Arrays.asList(broken, TimelineItems.post());
        assertSame(page, TimelineItems.onTheDashboard(page));
        // The menu is read by reflection, so the link's own throw arrives wrapped.
        assertEquals(Collections.singletonList("a working 'timeline item' hook (it threw java.lang.reflect.InvocationTargetException)"),
                HookStatus.missing(FamilyNames.HIDE_FEATURED_POSTS));
    }

    /** A link whose address throws when it's read. Public, so the filter's reflection reaches it. */
    public static final class UnreadableLink implements Link {
        @Override
        public String getLink() {
            throw new IllegalStateException("unreadable");
        }
    }

    /**
     * Your own Blaze dashboard lists your campaigns as BLAZED_POST items, built through the same
     * page, so Hide ads leaves the whole list as Tumblr built it.
     */
    @Test
    public void yourOwnBlazeCampaignListStays() {
        List<Object> page = Arrays.asList(TimelineItems.blazed(TimelineItems.post()),
                TimelineItems.blazed(TimelineItems.postWith()), TimelineItems.of(TimelineObjectType.BLAZED_POST));
        assertSame(page, TimelineFilter.filter(page));
    }

    /**
     * A blog's posts keep their own copy of the list they hand the base constructor. That copy is
     * the filtered one, and the base constructor's call, right after, hands the same list back
     * without reading the page again. A page that isn't that list is filtered as usual.
     */
    @Test
    public void aBlogsOwnCopyOfItsPostsIsFilteredOnce() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.GEMINI_AD),
                TimelineItems.post());
        List<?> kept = TimelineFilter.filterKept(page);
        assertEquals(Arrays.asList(page.get(0), page.get(2)), kept);
        assertSame(kept, TimelineFilter.filter(kept));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("Hide ads: invoked 1,") && report.contains("ad removed 1"));

        List<Object> next = new ArrayList<>(page);
        assertEquals(Arrays.asList(page.get(0), page.get(2)), TimelineFilter.filter(next));
        report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("Hide ads: invoked 2,") && report.contains("ad removed 2"));
    }

    /**
     * Between a blog's own posts, the "Like this? Follow to see more" heading over its "Follow
     * <blog>" button, a carousel of suggested blogs and the one-item form of the prompt go with Hide
     * suggested blogs, and stay with it off. A button that opens a page stays either way.
     */
    @Test
    public void aBlogsFollowPromptAndSuggestionsGoWithSuggestedBlogs() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.followButton(), TimelineItems.post(), TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                        TimelineItems.of(TimelineObjectType.TINY_BLOG_CAROUSEL_CARD)), TimelineItems.post(),
                TimelineItems.webButton(), TimelineItems.post(), TimelineItems.of(TimelineObjectType.BLOG_FOLLOW_CTA),
                TimelineItems.of(TimelineObjectType.BLOG_SUBSCRIPTION_CTA), TimelineItems.post());
        assertSame(page, TimelineItems.onABlog(page));
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        assertEquals(Arrays.asList(page.get(0), page.get(3), page.get(5), page.get(6), page.get(7), page.get(10)),
                TimelineItems.onABlog(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("heading removed 1") && report.contains("card removed 4"));
    }

    /** A page with nothing to take out comes back as the very list Tumblr built. */
    @Test
    public void postsAndOtherItemsStay() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.UNKNOWN), "not a timeline object", null);
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void nullAndEmptyPagesComeBackAsTheyWere() {
        assertNull(TimelineFilter.filter(null));
        List<Object> empty = new ArrayList<>();
        assertSame(empty, TimelineFilter.filter(empty));
    }

    @Test
    public void theSwitchOffPauseOrABuildWithoutThePatchKeepsEverything() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.GEMINI_AD));
        assertEquals("the control: the switch is on to start", 1, TimelineFilter.filter(page).size());

        Settings.HIDE_ADS.save(false);
        assertSame(page, TimelineFilter.filter(page));
        Settings.HIDE_ADS.save(true);

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(page, TimelineFilter.filter(page));
        PauseForTests.resume();

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void beforeTheSettingsAreReadyNothingIsTakenOut() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.GEMINI_AD));
        SettingsContextRule.withoutContext(() -> assertSame(page, TimelineFilter.filter(page)));
    }

    /** An item whose kind can't be read stays, and the failure is in the report. */
    @Test
    public void anItemThatCantBeReadIsKept() {
        List<Object> page = Arrays.asList(TimelineItems.unreadable(), TimelineItems.of(TimelineObjectType.NIMBUS_AD));
        List<?> shown = TimelineFilter.filter(page);
        assertEquals(1, shown.size());
        assertSame(page.get(0), shown.get(0));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("timeline item"));
    }

    @Test
    public void eachSuggestionCardGoesOnlyWithItsOwnSwitch() {
        checkCards(Settings.HIDE_SUGGESTED_BLOGS, TimelineFilter.BLOG_TYPES);
        checkCards(Settings.HIDE_SUGGESTED_COMMUNITIES, TimelineFilter.COMMUNITY_TYPES);
        checkCards(Settings.HIDE_WATCH_IT_ROWS, TimelineFilter.WATCH_IT_TYPES);
        checkCards(Settings.HIDE_MORE_POSTS_LIKE_THIS, TimelineFilter.MORE_POSTS_TYPES);
    }

    /**
     * The page Tumblr loads under a post you open, in the shape a captured answer has: the "More
     * posts like this" heading, then rows of post tiles. With the switch on the whole page goes,
     * heading and all, and every other card switch leaves it alone.
     */
    @Test
    public void morePostsLikeThisGoesWithItsHeading() {
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.CHICLET_ROW), TimelineItems.of(TimelineObjectType.CHICLET_ROW),
                TimelineItems.of(TimelineObjectType.CHICLET_ROW));
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        Settings.HIDE_SUGGESTED_TAGS.save(true);
        Settings.HIDE_WATCH_IT_ROWS.save(true);
        assertSame("the other card switches", page, TimelineFilter.filter(page));
        Settings.HIDE_SUGGESTED_BLOGS.resetToDefault();
        Settings.HIDE_SUGGESTED_COMMUNITIES.resetToDefault();
        Settings.HIDE_SUGGESTED_TAGS.resetToDefault();
        Settings.HIDE_WATCH_IT_ROWS.resetToDefault();

        Settings.HIDE_MORE_POSTS_LIKE_THIS.save(true);
        assertEquals(Collections.emptyList(), TimelineFilter.filter(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("heading removed 1"));
        assertTrue(report, report.contains("card removed 3"));
        List<Object> withPost = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.CHICLET_ROW));
        assertEquals("the post it's under stays", Collections.singletonList(withPost.get(0)),
                TimelineFilter.filter(withPost));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("paused", page, TimelineFilter.filter(page));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.TIMELINE_ADS));
        assertSame("without the patch", page, TimelineFilter.filter(page));
    }

    /** With every card switch off, as they start, a page of cards and headings comes back as it was. */
    @Test
    public void theCardSwitchesStartOffAndKeepEverything() {
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.BLOG_CARD), TimelineItems.of(TimelineObjectType.COMMUNITY_ROW),
                TimelineItems.of(TimelineObjectType.VIDEO_HUBS_ROW), TimelineItems.of(TimelineObjectType.CHICLET_ROW),
                TimelineItems.post(),
                TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                        TimelineItems.of(TimelineObjectType.TAG_CAROUSEL_CARD)),
                TimelineItems.of(TimelineObjectType.SIGNPOST), TimelineItems.of(TimelineObjectType.TITLE));
        assertSame(page, TimelineFilter.filter(page));
    }

    /**
     * Every tab of a search loads its pages as a search response, and on the Blogs and Communities
     * tabs a blog or community card is what was searched for. With both switches on, their cards and
     * rows come back as the very list Tumblr built, while the same pages in a dashboard lose every
     * card.
     */
    @Test
    public void aSearchKeepsTheBlogsAndCommunitiesItFound() {
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        List<Object> blogs = Arrays.asList(TimelineItems.of(TimelineObjectType.BLOG_CARD),
                TimelineItems.of(TimelineObjectType.BLOG_ROW), TimelineItems.of(TimelineObjectType.COMPACT_BLOG_CARD));
        List<Object> communities = Arrays.asList(TimelineItems.of(TimelineObjectType.COMMUNITY_CARD),
                TimelineItems.of(TimelineObjectType.COMMUNITY_ROW));

        for (List<Object> page : Arrays.asList(blogs, communities)) {
            assertSame(page, TimelineItems.inSearchResults(page));
        }
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelineFilter.KEPT_RESULT + " 3"));
        assertTrue(report, report.contains(TimelineFilter.KEPT_RESULT + " 1"));
        assertFalse(report, report.contains("card removed"));
        assertFalse(report, report.contains("heading removed"));

        assertEquals("the control: a dashboard loses them", Collections.emptyList(),
                TimelineItems.onTheDashboard(blogs));
        assertEquals("a row is a line of a list and stays", Arrays.asList(communities.get(1)),
                TimelineItems.onTheDashboard(communities));
    }

    /**
     * A search's Posts tab is the one whose pages hold posts, and there a carousel of a tag's top
     * blogs or related communities sits between the posts found, under its heading. Those go with
     * their switches as in a dashboard, the heading that ends the page with them, and all stay with
     * the switches off.
     */
    @Test
    public void aSearchsPostsTabLosesTheCardsBetweenItsPosts() {
        List<Object> posts = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                        TimelineItems.of(TimelineObjectType.TINY_BLOG_CAROUSEL_CARD)),
                TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.carousel(TimelineObjectType.CAROUSEL, TimelineItems.of(TimelineObjectType.COMMUNITY_CARD)),
                TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE));
        assertSame(posts, TimelineItems.inSearchResults(posts));

        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        assertEquals(Arrays.asList(posts.get(0), posts.get(3), posts.get(4), posts.get(5), posts.get(6)),
                TimelineItems.inSearchResults(posts));
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        assertEquals(Arrays.asList(posts.get(0), posts.get(3), posts.get(6)), TimelineItems.inSearchResults(posts));
        String report = String.join("\n", HookStatus.report(""));
        assertFalse(report, report.contains(TimelineFilter.KEPT_RESULT));
    }

    /**
     * A carousel of tags Tumblr suggests ("Check out these tags", "Explore more #tag") goes with its
     * heading, and the one that ends a page takes its heading too. A carousel of the tags you follow
     * stays, and so does a page of lone tag cards, which is a carousel loading more of itself. The
     * other card switches leave tags alone, and this one leaves their cards.
     */
    @Test
    public void aCarouselOfSuggestedTagsGoesWithItsHeading() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                        TimelineItems.of(TimelineObjectType.TAG_CAROUSEL_CARD)),
                TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                        TimelineItems.of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD)),
                TimelineItems.of(TimelineObjectType.BLOG_CARD), TimelineItems.of(TimelineObjectType.TITLE));
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        Settings.HIDE_WATCH_IT_ROWS.save(true);
        assertEquals("the other switches", Arrays.asList(page.get(0), page.get(1), page.get(2), page.get(3),
                page.get(4), page.get(5)), TimelineItems.onTheDashboard(page));
        Settings.HIDE_SUGGESTED_BLOGS.resetToDefault();
        Settings.HIDE_SUGGESTED_COMMUNITIES.resetToDefault();
        Settings.HIDE_WATCH_IT_ROWS.resetToDefault();

        Settings.HIDE_SUGGESTED_TAGS.save(true);
        assertEquals(Arrays.asList(page.get(0), page.get(3), page.get(4), page.get(5), page.get(6)),
                TimelineItems.onTheDashboard(page));
        List<Object> more = Arrays.asList(TimelineItems.of(TimelineObjectType.TAG_CAROUSEL_CARD),
                TimelineItems.of(TimelineObjectType.TAG_CAROUSEL_CARD));
        assertSame("a carousel's own page", more, TimelineItems.onTheDashboard(more));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("paused", page, TimelineItems.onTheDashboard(page));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.TIMELINE_ADS));
        assertSame("without the patch", page, TimelineItems.onTheDashboard(page));
    }

    /**
     * The row of tags Tumblr puts between the posts of the Following tab under a label it sends with
     * it ("Have a look around") goes, with a heading in front of it, and only with Hide suggested
     * tags. The row of the tags and searches you follow stays, and so does a row on a page of search
     * results with no posts.
     */
    @Test
    public void aRowOfSuggestedTagsGoesWithItsHeading() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.TAG_RIBBON), TimelineItems.post(),
                TimelineItems.of(TimelineObjectType.TAG_RIBBON), TimelineItems.post(),
                TimelineItems.of(TimelineObjectType.FOLLOWED_SEARCH_TAG_RIBBON));
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        Settings.HIDE_WATCH_IT_ROWS.save(true);
        Settings.HIDE_MORE_POSTS_LIKE_THIS.save(true);
        assertSame("the other switches", page, TimelineItems.onTheDashboard(page));
        Settings.HIDE_SUGGESTED_BLOGS.resetToDefault();
        Settings.HIDE_SUGGESTED_COMMUNITIES.resetToDefault();
        Settings.HIDE_WATCH_IT_ROWS.resetToDefault();
        Settings.HIDE_MORE_POSTS_LIKE_THIS.resetToDefault();

        Settings.HIDE_SUGGESTED_TAGS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(page.get(0), page.get(3), page.get(5), page.get(6)),
                TimelineItems.onTheDashboard(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("heading removed 1"));
        assertTrue(report, report.contains("card removed 2"));

        List<Object> found = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.TAG_RIBBON));
        assertSame("a page of search results with no posts", found, TimelineItems.inSearchResults(found));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("paused", page, TimelineItems.onTheDashboard(page));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.TIMELINE_ADS));
        assertSame("without the patch", page, TimelineItems.onTheDashboard(page));
    }

    /**
     * The row at the top of a dashboard page in the shape the captured answers have (#31): a
     * heading the server words ("Have you seen these lately?", "Have a look around"), then a
     * carousel of three followed tag cards (Changes on Tumblr, Staff Picks, Trending), then posts.
     */
    private static List<Object> aDashboardPageWithTheFollowedTagsRow() {
        return Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE), followedTagsRow(), TimelineItems.post(),
                TimelineItems.post(), TimelineItems.post(), TimelineItems.post(), TimelineItems.post());
    }

    private static TimelineObject followedTagsRow() {
        return TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                TimelineItems.of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD),
                TimelineItems.of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD),
                TimelineItems.of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD));
    }

    /**
     * #31: with Hide the followed tags row on, the row and its heading leave a dashboard page and
     * every post stays. Off, as it starts, with every other card switch on, paused, or without its
     * patch, the page comes back as Tumblr built it.
     */
    @Test
    public void theFollowedTagsRowGoesWithItsHeading() {
        List<Object> page = aDashboardPageWithTheFollowedTagsRow();
        assertFalse(Settings.HIDE_FOLLOWED_TAGS_ROW.defaultValue);
        assertSame("off", page, TimelineItems.onTheDashboard(page));
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        Settings.HIDE_SUGGESTED_TAGS.save(true);
        Settings.HIDE_WATCH_IT_ROWS.save(true);
        Settings.HIDE_MORE_POSTS_LIKE_THIS.save(true);
        assertSame("the other card switches", page, TimelineItems.onTheDashboard(page));
        Settings.HIDE_SUGGESTED_BLOGS.resetToDefault();
        Settings.HIDE_SUGGESTED_COMMUNITIES.resetToDefault();
        Settings.HIDE_SUGGESTED_TAGS.resetToDefault();
        Settings.HIDE_WATCH_IT_ROWS.resetToDefault();
        Settings.HIDE_MORE_POSTS_LIKE_THIS.resetToDefault();

        Settings.HIDE_FOLLOWED_TAGS_ROW.save(true);
        HookStatus.clear();
        assertEquals(page.subList(2, 7), TimelineItems.onTheDashboard(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("heading removed 1"));
        assertTrue(report, report.contains("card removed 1"));
        assertEquals("a blog's posts are a feed too", page.subList(2, 7), TimelineItems.onABlog(page));

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame("paused", page, TimelineItems.onTheDashboard(page));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.TIMELINE_ADS));
        assertSame("without the patch", page, TimelineItems.onTheDashboard(page));
    }

    /** A row with no heading, or one between posts further down a page, goes as well. */
    @Test
    public void aFollowedTagsRowInTheMiddleOfAPageGoesToo() {
        Settings.HIDE_FOLLOWED_TAGS_ROW.save(true);
        List<Object> page = Arrays.asList(TimelineItems.post(), followedTagsRow(), TimelineItems.post(),
                TimelineItems.of(TimelineObjectType.TITLE), followedTagsRow(), TimelineItems.post());
        assertEquals(Arrays.asList(page.get(0), page.get(2), page.get(5)), TimelineItems.onTheDashboard(page));
        List<Object> alone = Collections.singletonList(followedTagsRow());
        assertEquals("a page of nothing but the row", Collections.emptyList(), TimelineItems.onTheDashboard(alone));
    }

    /**
     * The row goes only from a page known to be a feed. A search, its Posts tab included, and a
     * page built under no response the filter knows keep it, and the report says why.
     */
    @Test
    public void theFollowedTagsRowStaysOffAFeed() {
        Settings.HIDE_FOLLOWED_TAGS_ROW.save(true);
        List<Object> page = aDashboardPageWithTheFollowedTagsRow();
        HookStatus.clear();
        assertSame("a search's Posts tab", page, TimelineItems.inSearchResults(page));
        List<Object> results = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE), followedTagsRow());
        assertSame("a search tab with no posts", results, TimelineItems.inSearchResults(results));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelineFilter.KEPT_RESULT + " 2"));

        HookStatus.clear();
        assertSame("an unknown page", page, TimelineFilter.filter(page));
        report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelineFilter.KEPT_UNKNOWN + " 1"));
        assertFalse(report, report.contains("removed"));
    }

    /**
     * Hide the followed tags row takes nothing else: the row of the tags and searches you follow,
     * the rows and carousels of suggested tags, a page of lone followed tag cards (a carousel
     * loading more of itself), a carousel that starts with something else, and a heading that ends
     * the page all stay.
     */
    @Test
    public void theFollowedTagsRowSwitchLeavesEveryOtherRow() {
        Settings.HIDE_FOLLOWED_TAGS_ROW.save(true);
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.FOLLOWED_SEARCH_TAG_RIBBON),
                TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.TAG_RIBBON), TimelineItems.post(),
                TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                        TimelineItems.of(TimelineObjectType.TAG_CAROUSEL_CARD),
                        TimelineItems.of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD)),
                TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE));
        assertSame(page, TimelineItems.onTheDashboard(page));
        List<Object> more = Arrays.asList(TimelineItems.of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD),
                TimelineItems.of(TimelineObjectType.FOLLOWED_TAG_CAROUSEL_CARD));
        assertSame("a carousel's own page", more, TimelineItems.onTheDashboard(more));
        List<Object> yourTags = Arrays.asList(TimelineItems.of(TimelineObjectType.FOLLOWED_SEARCH_TAG_RIBBON),
                TimelineItems.post(), TimelineItems.post());
        assertSame("the Your tags tab's row of your tags", yourTags, TimelineItems.onTheDashboard(yourTags));
    }

    /**
     * A search's Posts tab shows "Related tags" between its posts, and those go. Its Tags tab lists
     * the tags it found under their headings, a page with no posts, and keeps every item.
     */
    @Test
    public void aSearchKeepsTheTagsItFoundAndLosesTheOnesBetweenItsPosts() {
        Settings.HIDE_SUGGESTED_TAGS.save(true);
        List<Object> posts = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                        TimelineItems.of(TimelineObjectType.TAG_CAROUSEL_CARD)),
                TimelineItems.post());
        assertEquals(Arrays.asList(posts.get(0), posts.get(3)), TimelineItems.inSearchResults(posts));

        List<Object> tags = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.COMMUNITY_HUB_HEADER_CARD),
                TimelineItems.of(TimelineObjectType.TITLE), TimelineItems.of(TimelineObjectType.TAG_CARDS_COLLECTION));
        assertSame(tags, TimelineItems.inSearchResults(tags));
    }

    /**
     * Between a tag's posts Tumblr asks you to share the tag, and that prompt goes. The same kind of
     * item is the message of an empty Your tags tab, a page with no posts, and it stays there, so the
     * page isn't emptied either.
     */
    @Test
    public void thePromptToShareATagGoesOnlyFromBetweenPosts() {
        Settings.HIDE_SUGGESTED_TAGS.save(true);
        List<Object> tagPage = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.SIGNPOST),
                TimelineItems.post());
        assertEquals(Arrays.asList(tagPage.get(0), tagPage.get(2)), TimelineItems.onTheDashboard(tagPage));

        HookStatus.clear();
        List<Object> yourTags = Collections.singletonList(TimelineItems.of(TimelineObjectType.SIGNPOST));
        assertSame(yourTags, TimelineItems.onTheDashboard(yourTags));
        String report = String.join("\n", HookStatus.report(""));
        assertFalse(report, report.contains(TimelinePaging.EMPTIED));
    }

    /**
     * Communities' Browse page lists a category's communities as rows, and loads them through the
     * dashboard's own response. A row is a line of that list and never a suggestion, so a page of
     * them comes back as the very list Tumblr built, heading and all, and no page is emptied. A
     * card between posts still goes.
     */
    @Test
    public void aListOfCommunitiesKeepsItsRows() {
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        List<Object> category = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.COMMUNITY_ROW), TimelineItems.of(TimelineObjectType.COMMUNITY_ROW));
        HookStatus.clear();
        assertSame(category, TimelineItems.onTheDashboard(category));
        String report = String.join("\n", HookStatus.report(""));
        assertFalse(report, report.contains("card removed"));
        assertFalse(report, report.contains("heading removed"));
        assertFalse(report, report.contains(TimelinePaging.EMPTIED));

        List<Object> feed = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.COMMUNITY_CARD),
                TimelineItems.of(TimelineObjectType.COMMUNITY_ROW));
        assertEquals(Arrays.asList(feed.get(0), feed.get(2)), TimelineItems.onTheDashboard(feed));
    }

    /** The rest of the filter doesn't ask where a page came from: an ad in search results still goes. */
    @Test
    public void aSearchStillLosesItsAds() {
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.BLOG_CARD),
                TimelineItems.of(TimelineObjectType.GEMINI_AD), TimelineItems.of(TimelineObjectType.BLOG_CARD));
        assertEquals(Arrays.asList(page.get(0), page.get(2)), TimelineItems.inSearchResults(page));
    }

    /**
     * The cards go from each response that's a feed: the dashboard's, a blog's posts and likes. A
     * page built under no response the filter knows keeps them, and the report says so.
     */
    @Test
    public void theCardsGoOnlyFromAPageKnownToBeAFeed() {
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.BLOG_CARD));
        List<Object> left = Arrays.asList(page.get(0));
        assertEquals(left, TimelineItems.onTheDashboard(page));
        assertEquals(left, TimelineItems.onABlog(page));
        assertEquals(left, TimelineItems.inLikes(page));
        assertEquals("the blogs beside a dashboard's card", left, TimelineItems.besideABlogCard(page, false));
        List<Object> related = Arrays.asList(TimelineItems.of(TimelineObjectType.BLOG_CARD),
                TimelineItems.of(TimelineObjectType.BLOG_CARD));
        assertSame("the blogs beside a search result", related, TimelineItems.besideABlogCard(related, true));

        HookStatus.clear();
        assertSame(page, TimelineFilter.filter(page));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelineFilter.KEPT_UNKNOWN + " 1"));
    }

    /**
     * How the filter reads the call stack: a search adapter anywhere on it means results, a feed's
     * adapter without one means a feed, and a class that only looks like one means neither.
     */
    @Test
    public void thePageIsKnownByTheAdapterParsingIt() {
        String search = PageSource.SEARCH_RESULTS;
        assertEquals(7, PageSource.FEEDS.size());
        for (String feed : PageSource.FEEDS) {
            assertEquals(feed, PageSource.FEED, PageSource.of(frames("okhttp3.Call", feed, "app.Hook")));
            assertEquals(feed, PageSource.RESULTS, PageSource.of(frames(search, feed)));
            assertEquals(feed, PageSource.RESULTS, PageSource.of(frames(feed, search)));
        }
        assertEquals(PageSource.RESULTS, PageSource.of(frames(search)));
        assertEquals(PageSource.UNKNOWN, PageSource.of(frames()));
        assertEquals(PageSource.UNKNOWN, PageSource.of(frames("com.tumblr.rumblr.model.TimelineJsonAdapter",
                "com.tumblr.rumblr.response.PostNotesResponseJsonAdapter",
                "com.tumblr.rumblr.response.SearchResultsResponse", search + "$Companion",
                "com.tumblr.rumblr.response.WrappedTimelineResponse")));
    }

    private static StackTraceElement[] frames(String... owners) {
        StackTraceElement[] frames = new StackTraceElement[owners.length];
        for (int i = 0; i < owners.length; i++) frames[i] = new StackTraceElement(owners[i], "fromJson", null, -1);
        return frames;
    }

    @Test
    public void aCarouselGoesByItsFirstItem() {
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Object blogs = TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                TimelineItems.of(TimelineObjectType.TINY_BLOG_CAROUSEL_CARD),
                TimelineItems.of(TimelineObjectType.TINY_BLOG_CAROUSEL_CARD));
        Object avatars = TimelineItems.carousel(TimelineObjectType.AVATAR_CAROUSEL,
                TimelineItems.of(TimelineObjectType.BLOG_CARD));
        Object posts = TimelineItems.carousel(TimelineObjectType.CAROUSEL, TimelineItems.post(),
                TimelineItems.of(TimelineObjectType.BLOG_CARD));
        Object empty = TimelineItems.carousel(TimelineObjectType.CAROUSEL);
        List<Object> page = Arrays.asList(blogs, TimelineItems.post(), avatars, posts, empty);
        List<?> shown = TimelineItems.onTheDashboard(page);
        assertEquals(Arrays.asList(page.get(1), posts, empty), shown);
    }

    /** Without the patch's bridge the stub answers nothing, so every carousel stays. */
    @Test
    public void aCarouselWhoseItemsCantBeReadStays() {
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        Object blogs = TimelineItems.carousel(TimelineObjectType.CAROUSEL,
                TimelineItems.of(TimelineObjectType.BLOG_CARD));
        TimelineFilter.carouselItemsForTests = null;
        List<Object> page = Arrays.asList(blogs, TimelineItems.post());
        assertSame(page, TimelineItems.onTheDashboard(page));
    }

    /**
     * A heading goes with the card after it, one before a post stays, and one ending the page goes
     * while a card switch is on, since its card may start the next page.
     */
    @Test
    public void aHeadingGoesWithTheCardItIntroduces() {
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.TITLE), TimelineItems.of(TimelineObjectType.COMMUNITY_CARD),
                TimelineItems.post(), TimelineItems.of(TimelineObjectType.TITLE), TimelineItems.post(),
                TimelineItems.of(TimelineObjectType.TITLE));
        List<?> shown = TimelineItems.onTheDashboard(page);
        assertEquals(Arrays.asList(page.get(3), page.get(4), page.get(5)), shown);
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains("heading removed 3"));
        assertTrue(report, report.contains("card removed 1"));
    }

    /** With only Hide ads on, a heading before an ad goes with it and one ending the page stays. */
    @Test
    public void withOnlyHideAdsAHeadingEndingThePageStays() {
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.GEMINI_AD), TimelineItems.post(),
                TimelineItems.of(TimelineObjectType.TITLE));
        List<?> shown = TimelineFilter.filter(page);
        assertEquals(Arrays.asList(page.get(2), page.get(3)), shown);
    }

    /** A community's own header card heads that community's page, so it isn't a suggestion. */
    @Test
    public void aCommunitysOwnHeaderCardStays() {
        Settings.HIDE_SUGGESTED_COMMUNITIES.save(true);
        List<Object> page = Arrays.asList(TimelineItems.of(TimelineObjectType.COMMUNITY_HUB_HEADER_CARD),
                TimelineItems.post());
        assertSame(page, TimelineItems.onTheDashboard(page));
    }

    /**
     * A page whose items all go comes back empty, and Tumblr takes an empty page for the end of the
     * feed. On the dashboard, a blog, likes and search alike, the fragment is told to load the next
     * page while the page came with a next link, for its first page and for a later one, and to do
     * as Tumblr does when it came with none or kept a post.
     */
    @Test
    public void aPageWhoseItemsAllGoSendsTheFeedOnToItsNextPage() {
        List<Object> ads = Arrays.asList(TimelineItems.of(TimelineObjectType.GEMINI_AD), TimelineItems.sponsoredPost());
        Object next = new Object();
        List<Feed> feeds = Arrays.asList(TimelineItems::onTheDashboard, TimelineItems::onABlog,
                TimelineItems::inLikes, TimelineItems::inSearchResults);
        for (int i = 0; i < feeds.size(); i++) {
            String feed = "feed " + i;
            Object fragment = new Object();

            assertEquals(feed, Collections.emptyList(), feeds.get(i).load(ads));
            assertEquals(feed + ", its first page", TimelinePaging.NEXT,
                    TimelinePaging.onPage(fragment, Load.AUTO_REFRESH, next, true));
            assertEquals(feed, Collections.emptyList(), feeds.get(i).load(ads));
            assertEquals(feed + ", a later page", TimelinePaging.NEXT,
                    TimelinePaging.onPage(fragment, Load.PAGINATION, next, true));

            assertEquals(feed + ", a page that kept a post", TimelinePaging.STOCK,
                    TimelinePaging.onPage(fragment, Load.PAGINATION, next, false));
            assertEquals(feed + ", a later page with no next link", TimelinePaging.STOCK,
                    TimelinePaging.onPage(fragment, Load.PAGINATION, null, true));
            assertEquals(feed + ", a first page with no next link", TimelinePaging.STOCK,
                    TimelinePaging.onPage(fragment, Load.USER_REFRESH, null, true));
        }
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelinePaging.EMPTIED + " 8"));
        assertTrue(report, report.contains(TimelinePaging.SKIPPED + " 8"));
        assertFalse(report, report.contains(TimelinePaging.STOPPED));
    }

    /** The card switches empty a page the same way: a dashboard page of suggested blogs under a heading. */
    @Test
    public void aPageOfNothingButSuggestionsGoesOnToo() {
        Settings.HIDE_SUGGESTED_BLOGS.save(true);
        List<Object> cards = Arrays.asList(TimelineItems.of(TimelineObjectType.TITLE),
                TimelineItems.of(TimelineObjectType.BLOG_CARD), TimelineItems.of(TimelineObjectType.BLOG_CARD));
        Object fragment = new Object();
        assertEquals(Collections.emptyList(), TimelineItems.onTheDashboard(cards));
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(fragment, Load.PAGINATION, new Object(), true));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelinePaging.EMPTIED + " 1"));
    }

    /**
     * Five empty pages in a row end it. A run that began with a first page or a refresh has shown
     * nothing, so the fifth gets Tumblr's empty view. One that began further down a list ends the
     * way Tumblr ends a list. Each fragment counts its own pages, and a refresh starts over.
     */
    @Test
    public void fiveEmptyPagesInARowEndIt() {
        List<Object> ads = Arrays.asList(TimelineItems.of(TimelineObjectType.GEMINI_AD));
        assertEquals(Collections.emptyList(), TimelineFilter.filter(ads));
        Object next = new Object();

        Object blank = new Object();
        Object scrolled = new Object();
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(blank, Load.RESUME, next, true));
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(scrolled, Load.PAGINATION, next, true));
        for (int page = 2; page < TimelinePaging.LIMIT; page++) {
            assertEquals("page " + page, TimelinePaging.NEXT, TimelinePaging.onPage(blank, Load.PAGINATION, next, true));
            assertEquals("page " + page, TimelinePaging.NEXT,
                    TimelinePaging.onPage(scrolled, Load.PAGINATION, next, true));
        }
        assertEquals(TimelinePaging.EMPTY, TimelinePaging.onPage(blank, Load.PAGINATION, next, true));
        assertEquals(TimelinePaging.STOCK, TimelinePaging.onPage(scrolled, Load.PAGINATION, next, true));
        String report = String.join("\n", HookStatus.report(""));
        assertTrue(report, report.contains(TimelinePaging.STOPPED + " 2"));

        // A refresh in the middle of a run starts counting again.
        Object refreshed = new Object();
        for (int page = 1; page < TimelinePaging.LIMIT; page++) {
            assertEquals(TimelinePaging.NEXT,
                    TimelinePaging.onPage(refreshed, page == 1 ? Load.AUTO_REFRESH : Load.PAGINATION, next, true));
        }
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(refreshed, Load.USER_REFRESH, next, true));
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(refreshed, Load.PAGINATION, next, true));

        // And so does a page that kept something.
        assertEquals(TimelinePaging.STOCK, TimelinePaging.onPage(refreshed, Load.PAGINATION, next, false));
        for (int page = 1; page < TimelinePaging.LIMIT; page++) {
            assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(refreshed, Load.PAGINATION, next, true));
        }
        assertEquals("it began down the list this time", TimelinePaging.STOCK,
                TimelinePaging.onPage(refreshed, Load.PAGINATION, next, true));
    }

    /**
     * A blank run that reaches a page with no next link has still shown nothing, so it ends in the
     * empty view though the page arrived as a next page.
     */
    @Test
    public void aBlankRunThatReachesTheLastPageShowsTheEmptyView() {
        assertEquals(Collections.emptyList(),
                TimelineFilter.filter(Arrays.asList(TimelineItems.of(TimelineObjectType.GEMINI_AD))));
        Object fragment = new Object();
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(fragment, Load.AUTO_REFRESH, new Object(), true));
        assertEquals(TimelinePaging.EMPTY, TimelinePaging.onPage(fragment, Load.PAGINATION, null, true));
    }

    /**
     * Until a switch has emptied a page, every page is Tumblr's to handle, the empty ones too. Nothing
     * is counted, so the report stays as it was.
     */
    @Test
    public void whileNoPageHasBeenEmptiedEveryPageIsTumblrsOwn() {
        List<Object> page = Arrays.asList(TimelineItems.post(), TimelineItems.of(TimelineObjectType.GEMINI_AD));
        assertEquals("a page that kept a post isn't an emptied one", 1, TimelineFilter.filter(page).size());
        HookStatus.clear();
        Object fragment = new Object();
        Object next = new Object();
        for (Load type : Load.values()) {
            assertEquals(type.name(), TimelinePaging.STOCK, TimelinePaging.onPage(fragment, type, next, true));
            assertEquals(type.name(), TimelinePaging.STOCK, TimelinePaging.onPage(fragment, type, next, false));
        }
        assertEquals(Collections.emptyList(), HookStatus.report(""));
    }

    /** Paused, or before the settings are ready, an empty page is Tumblr's own again and the run is dropped. */
    @Test
    public void pausedOrBeforeTheSettingsAreReadyAnEmptyPageIsTumblrsOwn() {
        assertEquals(Collections.emptyList(),
                TimelineFilter.filter(Arrays.asList(TimelineItems.of(TimelineObjectType.GEMINI_AD))));
        Object fragment = new Object();
        Object next = new Object();
        assertEquals("the control", TimelinePaging.NEXT, TimelinePaging.onPage(fragment, Load.AUTO_REFRESH, next, true));

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertEquals(TimelinePaging.STOCK, TimelinePaging.onPage(fragment, Load.PAGINATION, next, true));
        PauseForTests.resume();
        assertEquals("the run began again, down the list", TimelinePaging.NEXT,
                TimelinePaging.onPage(fragment, Load.PAGINATION, next, true));
        assertEquals("so with no next link it ends as Tumblr ends a list", TimelinePaging.STOCK,
                TimelinePaging.onPage(fragment, Load.PAGINATION, null, true));

        SettingsContextRule.withoutContext(() -> assertEquals(TimelinePaging.STOCK,
                TimelinePaging.onPage(fragment, Load.AUTO_REFRESH, next, true)));
    }

    /** What isn't a fragment and a load type is left to Tumblr, and nothing is thrown. */
    @Test
    public void anythingTheHookCantReadIsLeftToTumblr() {
        assertEquals(Collections.emptyList(),
                TimelineFilter.filter(Arrays.asList(TimelineItems.of(TimelineObjectType.GEMINI_AD))));
        Object next = new Object();
        assertEquals(TimelinePaging.STOCK, TimelinePaging.onPage(null, Load.PAGINATION, next, true));
        assertEquals(TimelinePaging.STOCK, TimelinePaging.onPage(new Object(), null, next, true));
        assertEquals(TimelinePaging.STOCK, TimelinePaging.onPage(new Object(), "PAGINATION", next, true));
    }

    @Test
    public void blogCommentsTabKeepsCommentedPostsAndStillRemovesAds() {
        Settings.HIDE_ADS.save(true);
        Settings.HIDE_REBLOGS.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        Settings.HIDE_FEATURED_POSTS.save(true);

        TimelineObject commentedReblog = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new TextBlock("commented text")),
                Collections.singletonList((HushTrail) () -> Collections.singletonList(new TextBlock("orig"))),
                null, null, "100") {
            @Override public Object hushReplyPreview() { return new Object(); }
        }, false);
        TimelineObject ad = TimelineItems.of(TimelineObjectType.GEMINI_AD);

        List<?> shown = TimelineItems.onBlogComments(Arrays.asList(commentedReblog, ad));
        assertEquals(Collections.singletonList(commentedReblog), shown);
    }

    @Test
    public void blogTagSearchHandlesMixedAdsAllAdsAndNullElementsWithHideAdsOn() {
        Settings.HIDE_ADS.save(true);
        TimelineObject firstPost = TimelineItems.post();
        TimelineObject secondPost = TimelineItems.post();
        TimelineObject geminiAd = TimelineItems.of(TimelineObjectType.GEMINI_AD);
        TimelineObject singleLineCta = TimelineItems.of(TimelineObjectType.SINGLE_LINE_CTA);
        TimelineObject sponsored = TimelineItems.sponsoredPost();
        TimelineObject nullPayload = new TimelineObject(null, false);

        // Mixed blog-tag search response including null elements and null-payload wrappers.
        List<Object> mixed = Arrays.asList(firstPost, geminiAd, null, singleLineCta, secondPost, sponsored, nullPayload);
        List<?> kept = TimelineItems.inBlogSearch(mixed);
        assertEquals(Arrays.asList(firstPost, null, secondPost, nullPayload), kept);
        assertFalse("no filter errors on mixed blog-tag search",
                String.join("\n", HookStatus.report("")).contains("error"));

        // Global tag page and search results with null elements stay crash-free too.
        assertEquals(Arrays.asList(firstPost, null, secondPost),
                TimelineItems.onATagPage(Arrays.asList(firstPost, geminiAd, null, singleLineCta, secondPost)));
        assertEquals(Arrays.asList(firstPost, null, secondPost),
                TimelineItems.inSearchResults(Arrays.asList(firstPost, geminiAd, null, singleLineCta, secondPost)));

        // All-ads blog-tag search page empties cleanly and triggers pagination instead of throwing.
        TimelinePaging.resetForTests();
        List<?> allAds = TimelineItems.inBlogSearch(Arrays.asList(geminiAd, singleLineCta, sponsored));
        assertEquals(Collections.emptyList(), allAds);
        assertEquals(TimelinePaging.NEXT, TimelinePaging.onPage(new Object(), Load.PAGINATION, new Object(), true));

        // Null and empty lists pass through untouched.
        assertNull(TimelineItems.inBlogSearch(null));
        assertEquals(Collections.emptyList(), TimelineItems.inBlogSearch(Collections.emptyList()));
        assertEquals(Collections.singletonList(null), TimelineItems.inBlogSearch(Collections.singletonList(null)));
    }

    /**
     * In a dashboard page each of [kinds] goes with [setting] on, and stays with it off, paused, or
     * without its patch's capability.
     */
    private static void checkCards(BooleanSetting setting, Set<String> kinds) {
        for (String kind : kinds) {
            // A button is a card only when it follows a blog.
            Object card = TimelineFilter.BUTTON.equals(kind) ? TimelineItems.followButton()
                    : TimelineItems.of(TimelineObjectType.valueOf(kind));
            List<Object> page = Arrays.asList(TimelineItems.post(), card, TimelineItems.post());
            assertSame(kind + " with the switch off", page, TimelineItems.onTheDashboard(page));
            setting.save(true);
            List<?> shown = TimelineItems.onTheDashboard(page);
            assertEquals(kind, Arrays.asList(page.get(0), page.get(2)), shown);
            PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
            assertSame(kind + " paused", page, TimelineItems.onTheDashboard(page));
            PauseForTests.resume();
            PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.TIMELINE_ADS));
            assertSame(kind + " without the patch", page, TimelineItems.onTheDashboard(page));
            PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
            setting.resetToDefault();
        }
    }
}
