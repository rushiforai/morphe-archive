/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.hushthreads.comments.CommentSettings;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * What Hide ads does to a feed page with its switch on. The patch writes the two lookups in when
 * you patch, and {@link ShadowFeedAds} stands in for them: an item is its own post, and
 * {@link ShadowFeedAds#AD} is the one post Threads calls an ad.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {ShadowFeedAds.class, ShadowFeedAds.Status.class},
        instrumentedPackages = "app.morphe.extension.hushthreads.ads")
public class FeedAdsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void clearCounts() {
        ShadowFeedAds.Status.ads = true;
        ShadowFeedAds.Status.suggestions = false;
        ShadowFeedAds.Status.liveChats = false;
        ShadowFeedAds.Status.reposts = false;
        ShadowFeedAds.Status.aiLabeled = false;
        ShadowFeedAds.Status.words = false;
        ShadowFeedAds.Status.trends = false;
        HookStatus.clear();
    }

    @After
    public void restore() {
        Settings.HIDE_ADS.resetToDefault();
        Settings.HIDE_SUGGESTED_USERS.resetToDefault();
        Settings.HIDE_LIVE_CHATS.resetToDefault();
        Settings.HIDE_REPOSTS.resetToDefault();
        RepostSettings.ACCOUNTS.resetToDefault();
        Settings.HIDE_AI_LABELED_POSTS.resetToDefault();
        Settings.FILTER_FEED_POSTS.resetToDefault();
        Settings.FILTER_COMMENTS.resetToDefault();
        Settings.HIDE_COMMENT_LINKS.resetToDefault();
        CommentSettings.FILTER_COMMENT_PATTERNS.resetToDefault();
        Settings.HIDE_TRENDS.resetToDefault();
        ShadowFeedAds.Status.reposts = false;
        ShadowFeedAds.Status.aiLabeled = false;
        ShadowFeedAds.Status.words = false;
        ShadowFeedAds.Status.trends = false;
        HookStatus.clear();
    }

    /** Filter feed posts alone selected, with its switch on and [patterns] saved for Filter comments. */
    private static void wordsOnly(String patterns) {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.words = true;
        Settings.FILTER_FEED_POSTS.save(true);
        CommentSettings.FILTER_COMMENT_PATTERNS.save(patterns);
    }

    /**
     * Posts holding a saved pattern come out whatever the letter case, and the rest keep their
     * order. Filter comments' own switches don't come into it: off, the list still works here, and
     * a web link alone isn't a match even with Hide comments with links on.
     */
    @Test
    public void postsMatchingTheSavedPatternsComeOut() {
        wordsOnly("Shopee.vn\nbuy followers");
        Settings.HIDE_COMMENT_LINKS.save(true);
        assertFalse(Settings.FILTER_COMMENTS.get());
        List<Object> page = Arrays.asList("Great post", "Cheap shoes at SHOPEE.vn/abc", "read more on https://example.com/x",
                "BUY FOLLOWERS now", "Agreed");
        assertEquals(Arrays.asList("Great post", "read more on https://example.com/x", "Agreed"), FeedAds.filter(page));
        assertEquals(Collections.singletonList("Filter feed posts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 5, matching posts taken out 2"), HookStatus.report());

        // A change to the list counts from the next page on.
        CommentSettings.FILTER_COMMENT_PATTERNS.save("agreed");
        assertEquals(Arrays.asList("Great post", "Cheap shoes at SHOPEE.vn/abc", "read more on https://example.com/x",
                "BUY FOLLOWERS now"), FeedAds.filter(page));
        assertTrue(FeedAds.forYouItem("Agreed, again"));
        assertFalse(FeedAds.forYouItem("Great post"));
    }

    /**
     * A repost says nothing itself, so it matches by the post it carries, the one the feed draws. A
     * quote's quoted post doesn't count, and a repost of a post that says something else stays.
     */
    @Test
    public void aRepostOfAMatchingPostComesOut() {
        wordsOnly("spoiler");
        Object matching = new ShadowFeedAds.Repost("alice", "SPOILER for the finale");
        Object other = new ShadowFeedAds.Repost("bob", "a photo of my cat");
        List<Object> page = Arrays.asList("post", matching, ShadowFeedAds.QUOTE, other);
        assertEquals(Arrays.asList("post", ShadowFeedAds.QUOTE, other), FeedAds.filter(page));
        assertEquals(Collections.singletonList("Filter feed posts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 4, matching posts taken out 1"), HookStatus.report());
        assertTrue(FeedAds.forYouItem(matching));
        assertFalse(FeedAds.forYouItem(other));
    }

    /**
     * A post another rule takes out is that rule's alone: an ad or a repost holding a saved pattern
     * is counted under Hide ads or Hide reposts, never under Filter feed posts too.
     */
    @Test
    public void aPostAnotherRuleTakesOutIsCountedOnce() {
        wordsOnly("sponsored\nrepost");
        ShadowFeedAds.Status.ads = true;
        ShadowFeedAds.Status.reposts = true;
        Settings.HIDE_REPOSTS.save(true);
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, new ShadowFeedAds.Repost("alice"), "my repost of it", "post");
        assertEquals(Collections.singletonList("post"), FeedAds.filter(page));
        List<String> report = HookStatus.report();
        assertEquals(report.toString(), 3, report.size());
        assertTrue(report.toString(), report.contains("Hide ads: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 4, ad posts taken out 1"));
        assertTrue(report.toString(), report.contains("Hide reposts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 4, reposts taken out 1"));
        assertTrue(report.toString(), report.contains("Filter feed posts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 4, matching posts taken out 1"));
    }

    /**
     * Off (as it starts), with nothing saved, unselected, paused or without settings, every post
     * stays, and nothing is counted.
     */
    @Test
    public void postsStayWhenFilterFeedPostsIsOffEmptyUnselectedPausedOrWithoutSettings() throws Exception {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.words = true;
        assertFalse(Settings.FILTER_FEED_POSTS.get());
        CommentSettings.FILTER_COMMENT_PATTERNS.save("spam");
        List<Object> page = Arrays.asList("spam post", "post");
        assertSame(page, FeedAds.filter(page));
        assertFalse(FeedAds.forYouItem(page.get(0)));
        Settings.FILTER_FEED_POSTS.save(true);
        CommentSettings.FILTER_COMMENT_PATTERNS.save(" ,\n");
        assertSame(page, FeedAds.filter(page));
        CommentSettings.FILTER_COMMENT_PATTERNS.save("spam");
        SettingsContextRule.withoutContext(() -> assertSame(page, FeedAds.filter(page)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertSame(page, FeedAds.filter(page));
        } finally {
            pause.invoke(null, false);
        }
        String report = HookStatus.report().toString();
        assertTrue(report, !report.contains("Counted:"));
        HookStatus.clear();
        ShadowFeedAds.Status.words = false;
        assertSame(page, FeedAds.filter(page));
        assertEquals(Collections.emptyList(), HookStatus.report());
    }

    /** A post whose text can't be read keeps the page whole and files the failure under Filter feed posts. */
    @Test
    public void aTextReadThatThrowsKeepsTheWholePage() {
        wordsOnly("spam");
        List<Object> page = Arrays.asList("spam post", ShadowFeedAds.BROKEN_TEXT, "post");
        assertSame(page, FeedAds.filter(page));
        List<String> report = HookStatus.report();
        assertEquals(report.toString(), 1, report.size());
        assertTrue(report.get(0), report.get(0).startsWith("Filter feed posts: invoked 1, 0 found, 1 missing"));
        assertTrue(report.get(0), report.get(0).contains("'feed page' hook (it threw java.lang.IllegalStateException)"));
        assertTrue(report.get(0), !report.get(0).contains("Counted:"));
    }

    /** Hide reposts alone selected, with its switch on. */
    private static void repostsOnly() {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.reposts = true;
        Settings.HIDE_REPOSTS.save(true);
    }

    /** With no accounts listed every repost comes out, and quotes, posts and their order stay. */
    @Test
    public void everyRepostComesOutWhileNoAccountIsListed() {
        repostsOnly();
        List<Object> page = Arrays.asList("post", new ShadowFeedAds.Repost("alice"), ShadowFeedAds.QUOTE,
                new ShadowFeedAds.Repost(null), "reply", new ShadowFeedAds.Repost("bob"));
        assertEquals(Arrays.asList("post", ShadowFeedAds.QUOTE, "reply"), FeedAds.filter(page));
        assertEquals(Collections.singletonList("Hide reposts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 6, reposts taken out 3"), HookStatus.report());
    }

    /**
     * With accounts listed only their reposts come out, matched whatever the letter case or an @ in
     * front. A repost whose author can't be read stays, since it can't be told apart.
     */
    @Test
    public void onlyTheListedAccountsRepostsComeOut() {
        repostsOnly();
        RepostSettings.ACCOUNTS.save(" @Alice\nCAROL, ,");
        Object alice = new ShadowFeedAds.Repost("alice");
        Object bob = new ShadowFeedAds.Repost("bob");
        Object carol = new ShadowFeedAds.Repost("Carol");
        Object unknown = new ShadowFeedAds.Repost(null);
        List<Object> page = Arrays.asList(alice, "post", bob, carol, ShadowFeedAds.QUOTE, unknown);
        assertEquals(Arrays.asList("post", bob, ShadowFeedAds.QUOTE, unknown), FeedAds.filter(page));
        assertEquals(Collections.singletonList("Hide reposts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 6, reposts taken out 2"), HookStatus.report());

        // A change to the list counts from the next page on.
        RepostSettings.ACCOUNTS.save("bob");
        assertEquals(Arrays.asList(alice, "post", carol, ShadowFeedAds.QUOTE, unknown), FeedAds.filter(page));
        RepostSettings.ACCOUNTS.save("");
        assertEquals(Arrays.asList("post", ShadowFeedAds.QUOTE), FeedAds.filter(page));
    }

    @Test
    public void theAccountListReadsOneUsernameAnEntryWithoutItsAt() {
        assertEquals(new java.util.LinkedHashSet<>(Arrays.asList("alice", "bob", "carol")),
                RepostSettings.parse("@Alice\r\n bob ,, @ \n@carol,bob"));
        assertTrue(RepostSettings.parse("").isEmpty());
        assertTrue(RepostSettings.parse(" , @ ,\n").isEmpty());
    }

    /** An @ from a Chinese or Japanese keyboard is wider, and a pasted name can bring marks nobody sees. */
    @Test
    public void theAccountListReadsTheAtAndCommasOtherKeyboardsType() {
        String typed = (char) 0xFF20 + "Alice" + (char) 0x3001 + (char) 0x200E + "@" + (char) 0x200E + "bob"
                + (char) 0xFF0C + "carol" + (char) 0x200F;
        assertEquals(new java.util.LinkedHashSet<>(Arrays.asList("alice", "bob", "carol")), RepostSettings.parse(typed));
        assertTrue(RepostSettings.parse(String.valueOf((char) 0xFF20)).isEmpty());
    }

    /** For You's other writes, whole and one item, take reposts out the same way. */
    @Test
    public void forYouWritesTakeRepostsOutToo() {
        repostsOnly();
        assertTrue(FeedAds.forYouItem(new ShadowFeedAds.Repost("alice")));
        assertFalse(FeedAds.forYouItem(ShadowFeedAds.QUOTE));
        assertEquals(Collections.singletonList("post"),
                FeedAds.forYouWrite(Arrays.asList(new ShadowFeedAds.Repost("bob"), "post")));
        assertEquals(Collections.singletonList("Hide reposts: invoked 3, 0 found, 0 missing. Counted: "
                + "For You item writes checked 2, feed items checked 4, reposts taken out 2, "
                + "For You cache writes checked 1"), HookStatus.report());
    }

    /** Hide reposts and Hide ads each count what they took out, and an ad that isn't a repost stays a Hide ads count. */
    @Test
    public void repostsAndAdsComeOutUnderTheirOwnCounts() {
        repostsOnly();
        ShadowFeedAds.Status.ads = true;
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, new ShadowFeedAds.Repost("alice"), "post");
        assertEquals(Collections.singletonList("post"), FeedAds.filter(page));
        List<String> report = HookStatus.report();
        assertEquals(report.toString(), 2, report.size());
        assertTrue(report.toString(), report.contains("Hide ads: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 3, ad posts taken out 1"));
        assertTrue(report.toString(), report.contains("Hide reposts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 3, reposts taken out 1"));
    }

    /** Off (as it starts), unselected, paused or without settings, every repost stays and nothing is counted. */
    @Test
    public void repostsStayWhenHideRepostsIsOffUnselectedPausedOrWithoutSettings() throws Exception {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.reposts = true;
        assertFalse(Settings.HIDE_REPOSTS.get());
        List<Object> page = Arrays.asList(new ShadowFeedAds.Repost("alice"), "post");
        assertSame(page, FeedAds.filter(page));
        assertFalse(FeedAds.forYouItem(page.get(0)));
        Settings.HIDE_REPOSTS.save(true);
        SettingsContextRule.withoutContext(() -> assertSame(page, FeedAds.filter(page)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertSame(page, FeedAds.filter(page));
        } finally {
            pause.invoke(null, false);
        }
        String report = HookStatus.report().toString();
        assertTrue(report, !report.contains("Counted:"));
        HookStatus.clear();
        ShadowFeedAds.Status.reposts = false;
        assertSame(page, FeedAds.filter(page));
        assertEquals(Collections.emptyList(), HookStatus.report());
    }

    /** A post the repost read throws on keeps the page whole and files the failure under Hide reposts. */
    @Test
    public void aRepostReadThatThrowsKeepsTheWholePage() {
        repostsOnly();
        List<Object> page = Arrays.asList(new ShadowFeedAds.Repost("alice"), ShadowFeedAds.BROKEN_REPOST, "post");
        assertSame(page, FeedAds.filter(page));
        assertFalse(FeedAds.forYouItem(ShadowFeedAds.BROKEN_REPOST));
        List<String> report = HookStatus.report();
        assertEquals(report.toString(), 1, report.size());
        assertTrue(report.get(0), report.get(0).startsWith("Hide reposts: invoked 2, 0 found, 2 missing"));
        assertTrue(report.get(0), report.get(0).contains("'feed page' hook (it threw java.lang.IllegalStateException)"));
        assertTrue(report.get(0), !report.get(0).contains("Counted:"));
    }

    /** Hide AI-labeled posts alone selected, with its switch on. */
    private static void aiLabeledOnly() {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.aiLabeled = true;
        Settings.HIDE_AI_LABELED_POSTS.save(true);
    }

    /**
     * A post with a label that shows comes out whatever way it was found, and one without a label
     * comes out only for the ways that mean AI made it. An edited one, a classifier's guess, a label
     * taken off, a name this build doesn't know and an empty label all stay, in their order.
     */
    @Test
    public void postsMarkedAsMadeWithAiComeOut() {
        aiLabeledOnly();
        List<Object> marked = Arrays.asList(new ShadowFeedAds.AiPost("AI info", null),
                new ShadowFeedAds.AiPost("AI info", "AI_EDITED"),
                new ShadowFeedAds.AiPost(null, "SELF_DISCLOSURE_FLOW"),
                new ShadowFeedAds.AiPost(null, "MANUAL_OVERRIDE_LABEL_ON"),
                new ShadowFeedAds.AiPost("", "AI_CREATED"),
                new ShadowFeedAds.AiPost(null, "C2PA_METADATA"),
                new ShadowFeedAds.AiPost(null, "IPTC_METADATA"),
                new ShadowFeedAds.AiPost(null, "META_INVISIBLE_WATERMARK"));
        List<Object> kept = Arrays.asList("post", new ShadowFeedAds.AiPost(null, "AI_EDITED"),
                new ShadowFeedAds.AiPost(null, "CLASSIFIER_SCORE_HIGH"),
                new ShadowFeedAds.AiPost(null, "MANUAL_OVERRIDE_LABEL_OFF"),
                new ShadowFeedAds.AiPost(" ", "NONE"), new ShadowFeedAds.AiPost(null, null),
                new ShadowFeedAds.AiPost(null, "SOMETHING_NEW"), ShadowFeedAds.QUOTE);
        List<Object> page = new java.util.ArrayList<>();
        for (int i = 0; i < kept.size(); i++) {
            page.add(marked.get(i));
            page.add(kept.get(i));
        }
        assertEquals(kept, FeedAds.filter(page));
        assertEquals(Collections.singletonList("Hide AI-labeled posts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 16, AI-labeled posts taken out 8"), HookStatus.report());
    }

    /** A repost shows the post it reposts, so an AI-labeled one goes with its repost, and a repost of anything else stays. */
    @Test
    public void aRepostOfAnAiLabeledPostComesOutToo() {
        aiLabeledOnly();
        Object ordinary = new ShadowFeedAds.Repost("alice");
        Object labeled = new ShadowFeedAds.Repost("bob", new ShadowFeedAds.AiPost("AI info", null));
        Object detected = new ShadowFeedAds.Repost(null, new ShadowFeedAds.AiPost(null, "AI_CREATED"));
        assertEquals(Arrays.asList(ordinary, "post"), FeedAds.filter(Arrays.asList(ordinary, labeled, "post", detected)));
        assertTrue(FeedAds.forYouItem(labeled));
        assertFalse(FeedAds.forYouItem(ordinary));
        assertEquals(Collections.singletonList("post"), FeedAds.forYouWrite(Arrays.asList(detected, "post")));
    }

    /** A repost of an AI-labeled post goes under Hide reposts alone when both are on, and one it leaves goes under this one. */
    @Test
    public void anAiLabeledPostHideRepostsTakesOutIsCountedOnce() {
        aiLabeledOnly();
        ShadowFeedAds.Status.reposts = true;
        Settings.HIDE_REPOSTS.save(true);
        RepostSettings.ACCOUNTS.save("alice");
        ShadowFeedAds.AiPost labeled = new ShadowFeedAds.AiPost("AI info", null);
        List<Object> page = Arrays.asList(new ShadowFeedAds.Repost("alice", labeled), "post", new ShadowFeedAds.Repost("bob", labeled));
        assertEquals(Collections.singletonList("post"), FeedAds.filter(page));
        List<String> report = HookStatus.report();
        assertEquals(report.toString(), 2, report.size());
        assertTrue(report.toString(), report.contains("Hide reposts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 3, reposts taken out 1"));
        assertTrue(report.toString(), report.contains("Hide AI-labeled posts: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 3, AI-labeled posts taken out 1"));
    }

    /** Off (as it starts), unselected, paused or without settings, every AI-labeled post stays and nothing is counted. */
    @Test
    public void aiLabeledPostsStayWhenTheSwitchIsOffUnselectedPausedOrWithoutSettings() throws Exception {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.aiLabeled = true;
        assertFalse(Settings.HIDE_AI_LABELED_POSTS.get());
        List<Object> page = Arrays.asList(new ShadowFeedAds.AiPost("AI info", "AI_CREATED"), "post");
        assertSame(page, FeedAds.filter(page));
        assertFalse(FeedAds.forYouItem(page.get(0)));
        Settings.HIDE_AI_LABELED_POSTS.save(true);
        SettingsContextRule.withoutContext(() -> assertSame(page, FeedAds.filter(page)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertSame(page, FeedAds.filter(page));
        } finally {
            pause.invoke(null, false);
        }
        String report = HookStatus.report().toString();
        assertTrue(report, !report.contains("Counted:"));
        HookStatus.clear();
        ShadowFeedAds.Status.aiLabeled = false;
        assertSame(page, FeedAds.filter(page));
        assertEquals(Collections.emptyList(), HookStatus.report());
    }

    /** A post the label read throws on keeps the page whole and files the failure under Hide AI-labeled posts. */
    @Test
    public void aLabelReadThatThrowsKeepsTheWholePage() {
        aiLabeledOnly();
        List<Object> page = Arrays.asList(new ShadowFeedAds.AiPost("AI info", null), ShadowFeedAds.BROKEN_LABEL, "post");
        assertSame(page, FeedAds.filter(page));
        List<String> report = HookStatus.report();
        assertEquals(report.toString(), 1, report.size());
        assertTrue(report.get(0), report.get(0).startsWith("Hide AI-labeled posts: invoked 1, 0 found, 1 missing"));
        assertTrue(report.get(0), report.get(0).contains("'feed page' hook (it threw java.lang.IllegalStateException)"));
        assertTrue(report.get(0), !report.get(0).contains("Counted:"));
    }

    @Test
    public void adsComeOutAndTheRestKeepTheirOrder() {
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, "first", "second", ShadowFeedAds.AD, "third", ShadowFeedAds.AD);
        assertEquals(Arrays.asList("first", "second", "third"), FeedAds.filter(page));
    }

    /** Units Threads types as ads come out by their type. Suggestion units and ordinary posts stay. */
    @Test
    public void adUnitTypesComeOutAndSuggestionsAndPostsStay() {
        List<Object> page = Arrays.asList(UnitType.THREAD, UnitType.AD, "ordinary post", UnitType.AD4AD,
                UnitType.SUGGESTED_USERS, UnitType.INTENT_AWARE_AD_PIVOT, UnitType.STORIES_NETEGO,
                UnitType.STAND_ALONE_MULTI_AD_PIVOT, UnitType.CLIPS_NETEGO, UnitType.ADS_FEEDBACK_INTERFACE,
                UnitType.SUGGESTED_BUSINESSES, UnitType.ADS_FEEDBACK_INTERFACE_INTERESTS_PICKER, UnitType.MEDIA,
                UnitType.ADS_FEEDBACK_INTERFACE_REPETITION, UnitType.BLOKS_NETEGO);
        assertEquals(Arrays.asList(UnitType.THREAD, "ordinary post", UnitType.SUGGESTED_USERS, UnitType.STORIES_NETEGO,
                UnitType.CLIPS_NETEGO, UnitType.SUGGESTED_BUSINESSES, UnitType.MEDIA, UnitType.BLOKS_NETEGO),
                FeedAds.filter(page));
        assertEquals(Collections.singletonList("Hide ads: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 15, ad posts taken out 7"), HookStatus.report());
        // A name is matched whole, and only an enum constant has one.
        assertTrue(FeedAds.isAdUnitType(UnitType.AD));
        assertFalse(FeedAds.isAdUnitType(UnitType.ADS));
        assertFalse(FeedAds.isAdUnitType("AD"));
        assertFalse(FeedAds.isAdUnitType(null));
    }

    /** A page of ad units stays whole with the switch off. */
    @Test
    public void adUnitTypesStayWithTheSwitchOff() {
        Settings.HIDE_ADS.save(false);
        List<Object> page = Arrays.asList(UnitType.AD, UnitType.THREAD, UnitType.AD4AD);
        assertSame(page, FeedAds.filter(page));
    }

    /** Stands in for Threads' feed unit type enum, with constant names Threads ships, plus one near miss. */
    private enum UnitType {
        THREAD, MEDIA, AD, ADS, AD4AD, INTENT_AWARE_AD_PIVOT, STAND_ALONE_MULTI_AD_PIVOT, ADS_FEEDBACK_INTERFACE,
        ADS_FEEDBACK_INTERFACE_INTERESTS_PICKER, ADS_FEEDBACK_INTERFACE_REPETITION, SUGGESTED_USERS,
        SUGGESTED_BUSINESSES, STORIES_NETEGO, CLIPS_NETEGO, BLOKS_NETEGO, LIVE_CHAT_IN_FEED_UNIT,
        TRENDING_TOPICS, TRENDING_TOPICS_INSPIRATION, TRENDING
    }

    /** Hide trends on: the trending topic cards come out by their unit types, and every other item stays in its order. */
    @Test
    public void trendCardsComeOutAndEverythingElseKeepsItsOrder() {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.trends = true;
        Settings.HIDE_TRENDS.save(true);
        List<Object> page = Arrays.asList(UnitType.THREAD, "first", UnitType.TRENDING_TOPICS, "second",
                UnitType.TRENDING_TOPICS_INSPIRATION, UnitType.TRENDING, "TRENDING_TOPICS", UnitType.LIVE_CHAT_IN_FEED_UNIT,
                ShadowFeedAds.AD, "third");
        assertEquals(Arrays.asList(UnitType.THREAD, "first", "second", UnitType.TRENDING, "TRENDING_TOPICS",
                UnitType.LIVE_CHAT_IN_FEED_UNIT, ShadowFeedAds.AD, "third"), FeedAds.filter(page));
        assertEquals(Collections.singletonList("Hide trends and promo cards: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 10, trending topic cards taken out 2"), HookStatus.report());
        // A name is matched whole, and only an enum constant has one.
        assertTrue(FeedAds.isTrendUnitType(UnitType.TRENDING_TOPICS_INSPIRATION));
        assertFalse(FeedAds.isTrendUnitType(UnitType.TRENDING));
        assertFalse(FeedAds.isTrendUnitType("TRENDING_TOPICS"));
        assertFalse(FeedAds.isTrendUnitType(null));
    }

    /** The switch starts off, so a build patched with the defaults keeps the cards until it's turned on. */
    @Test
    public void trendCardsStayWhileTheSwitchIsOffOrPaused() throws Exception {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.trends = true;
        assertFalse("the switch starts off", Settings.HIDE_TRENDS.defaultValue);
        List<Object> page = Arrays.asList("first", UnitType.TRENDING_TOPICS, "second");
        assertSame(page, FeedAds.filter(page));
        assertFalse(FeedAds.forYouItem(UnitType.TRENDING_TOPICS));
        Settings.HIDE_TRENDS.save(true);
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertSame(page, FeedAds.filter(page));
            assertSame(page, FeedAds.forYouWrite(page));
            assertFalse(FeedAds.forYouItem(UnitType.TRENDING_TOPICS));
        } finally {
            pause.invoke(null, false);
        }
        String report = HookStatus.report().toString();
        assertTrue(report, report.contains("Hide trends and promo cards: invoked"));
        assertTrue(report, !report.contains("Counted:"));
    }

    /** Hide trends' rule isn't asked in a build without it, even with its saved switch on. */
    @Test
    public void trendCardsStayInABuildWithoutTheSwitch() {
        ShadowFeedAds.Status.ads = false;
        Settings.HIDE_TRENDS.save(true);
        List<Object> page = Arrays.asList(UnitType.TRENDING_TOPICS, "first");
        assertSame(page, FeedAds.filter(page));
        assertEquals(Collections.emptyList(), HookStatus.report());
    }

    /** With Hide live chats and Hide trends both on, each takes out its own cards, in For You's writes too, and counts only those. */
    @Test
    public void liveChatsAndTrendCardsComeOutTogetherAndCountApart() {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.liveChats = true;
        ShadowFeedAds.Status.trends = true;
        Settings.HIDE_LIVE_CHATS.save(true);
        Settings.HIDE_TRENDS.save(true);
        assertEquals(Arrays.asList("first", "second"), FeedAds.forYouWrite(Arrays.asList(UnitType.TRENDING_TOPICS, "first",
                UnitType.LIVE_CHAT_IN_FEED_UNIT, "second")));
        assertTrue(FeedAds.forYouItem(UnitType.TRENDING_TOPICS_INSPIRATION));
        assertEquals(Arrays.asList(
                "Hide live chats: invoked 2, 0 found, 0 missing. Counted: For You cache writes checked 1, feed items checked 5, "
                        + "live chat cards taken out 1, For You item writes checked 1",
                "Hide trends and promo cards: invoked 2, 0 found, 0 missing. Counted: For You cache writes checked 1, "
                        + "feed items checked 5, trending topic cards taken out 2, For You item writes checked 1"),
                HookStatus.report());
    }

    /** Live Chats cards come out when enabled (independently of Hide ads) and stay when off. */
    @Test
    public void liveChatCardsComeOutWhenEnabledAndStayWhenOff() {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.liveChats = true;
        List<Object> page = Arrays.asList(UnitType.THREAD, UnitType.LIVE_CHAT_IN_FEED_UNIT, "ordinary post", UnitType.AD);
        // Starts off by default.
        assertSame(page, FeedAds.filter(page));
        Settings.HIDE_LIVE_CHATS.save(true);
        assertEquals(Arrays.asList(UnitType.THREAD, "ordinary post", UnitType.AD), FeedAds.filter(page));
        assertEquals(Collections.singletonList("ordinary post"),
                FeedAds.forYouWrite(Arrays.asList(UnitType.LIVE_CHAT_IN_FEED_UNIT, "ordinary post")));
        assertTrue(FeedAds.forYouItem(UnitType.LIVE_CHAT_IN_FEED_UNIT));
        assertFalse(FeedAds.forYouItem(UnitType.THREAD));
        assertTrue(FeedAds.isLiveChatUnitType(UnitType.LIVE_CHAT_IN_FEED_UNIT));
        assertFalse(FeedAds.isLiveChatUnitType("LIVE_CHAT_IN_FEED_UNIT"));
        assertFalse(FeedAds.isLiveChatUnitType(null));
        Settings.HIDE_LIVE_CHATS.save(false);
        assertSame(page, FeedAds.filter(page));
    }

    @Test
    public void aPageWithoutAdsComesBackAsTheSameList() {
        List<Object> page = Arrays.asList("first", "second");
        assertSame(page, FeedAds.filter(page));
    }

    @Test
    public void pagesWithoutMatchesStillCountBothSuccessfulChecks() {
        ShadowFeedAds.Status.suggestions = true;
        List<Object> first = Arrays.asList("followed", "repost");
        List<Object> second = Collections.singletonList("ordinary");
        assertSame(first, FeedAds.filter(first));
        assertSame(second, FeedAds.filter(second));
        assertEquals(Arrays.asList(
                "Hide ads: invoked 2, 0 found, 0 missing. Counted: feed pages checked 2, feed items checked 3",
                "Hide suggested users: invoked 2, 0 found, 0 missing. Counted: feed pages checked 2, feed items checked 3"),
                HookStatus.report());
    }

    /** For You's other writes into the cache get the same rules, counted as writes rather than pages. */
    @Test
    public void forYouWritesGetTheSameRulesAndCountApartFromPages() {
        ShadowFeedAds.Status.suggestions = true;
        List<Object> write = Arrays.asList(ShadowFeedAds.SUGGESTED, "followed", ShadowFeedAds.AD);
        assertEquals(Collections.singletonList("followed"), FeedAds.forYouWrite(write));
        List<Object> plain = Collections.singletonList("ordinary");
        assertSame(plain, FeedAds.forYouWrite(plain));
        // A resumed write passes no list, and that isn't a check.
        assertNull(FeedAds.forYouWrite(null));
        assertEquals(Arrays.asList(
                "Hide ads: invoked 3, 0 found, 0 missing. Counted: For You cache writes checked 2,"
                        + " feed items checked 4, ad posts taken out 1",
                "Hide suggested users: invoked 3, 0 found, 0 missing. Counted: For You cache writes checked 2,"
                        + " feed items checked 4, suggestion cards taken out 1"),
                HookStatus.report());
    }

    /** With the switch off, paused, without settings or with the check broken, a For You write stays whole and uncounted. */
    @Test
    public void forYouWritesStayWholeWhenHideAdsCannotAnswer() throws Exception {
        List<Object> write = Arrays.asList("first", ShadowFeedAds.AD);
        Settings.HIDE_ADS.save(false);
        assertSame(write, FeedAds.forYouWrite(write));
        Settings.HIDE_ADS.save(true);
        SettingsContextRule.withoutContext(() -> assertSame(write, FeedAds.forYouWrite(write)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertSame(write, FeedAds.forYouWrite(write));
        } finally {
            pause.invoke(null, false);
        }
        List<Object> broken = Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.BROKEN, "first");
        assertSame(broken, FeedAds.forYouWrite(broken));
        String report = HookStatus.report().toString();
        assertTrue(report, !report.contains("Counted:"));
        assertTrue(report, report.contains("'For You cache write' hook (it threw java.lang.IllegalStateException)"));
        assertTrue(report, !report.contains("'feed page' hook"));
    }

    /** For You's writes of one item get the same rules, and an item they take out isn't written. */
    @Test
    public void forYouItemWritesGetTheSameRulesAndCountApart() {
        ShadowFeedAds.Status.suggestions = true;
        assertTrue(FeedAds.forYouItem(ShadowFeedAds.SUGGESTED));
        assertTrue(FeedAds.forYouItem(ShadowFeedAds.AD));
        assertFalse(FeedAds.forYouItem("followed"));
        // A resumed write passes no item, and that isn't a check.
        assertFalse(FeedAds.forYouItem(null));
        assertEquals(Arrays.asList(
                "Hide ads: invoked 4, 0 found, 0 missing. Counted: For You item writes checked 3,"
                        + " feed items checked 3, ad posts taken out 1",
                "Hide suggested users: invoked 4, 0 found, 0 missing. Counted: For You item writes checked 3,"
                        + " feed items checked 3, suggestion cards taken out 1"),
                HookStatus.report());
    }

    /** With the switch off, paused, without settings or with the check broken, a one-item write goes ahead uncounted. */
    @Test
    public void forYouItemWritesGoAheadWhenHideAdsCannotAnswer() throws Exception {
        Settings.HIDE_ADS.save(false);
        assertFalse(FeedAds.forYouItem(ShadowFeedAds.AD));
        Settings.HIDE_ADS.save(true);
        SettingsContextRule.withoutContext(() -> assertFalse(FeedAds.forYouItem(ShadowFeedAds.AD)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertFalse(FeedAds.forYouItem(ShadowFeedAds.AD));
        } finally {
            pause.invoke(null, false);
        }
        assertFalse(FeedAds.forYouItem(ShadowFeedAds.BROKEN));
        String report = HookStatus.report().toString();
        assertTrue(report, !report.contains("Counted:"));
        assertTrue(report, report.contains("'For You item write' hook (it threw java.lang.IllegalStateException)"));
        assertTrue(report, !report.contains("'feed page' hook"));
    }

    /** An ad Threads inserts into a page it holds stays out. Anything else goes in. */
    @Test
    public void insertedAdsStayOutAndOtherInsertsGoIn() {
        assertTrue(FeedAds.insertedAd(ShadowFeedAds.AD));
        assertTrue(FeedAds.insertedAd(UnitType.AD4AD));
        assertFalse(FeedAds.insertedAd("ordinary post"));
        assertFalse(FeedAds.insertedAd(UnitType.SUGGESTED_USERS));
        assertFalse(FeedAds.insertedAd(null));
        assertEquals(Collections.singletonList("Hide ads: invoked 5, 0 found, 0 missing. "
                + "Counted: inserted items checked 4, inserted ads taken out 2"), HookStatus.report());
    }

    /** With the switch off, paused, without settings or with the check broken, every insert goes in uncounted. */
    @Test
    public void insertsGoInWhenHideAdsCannotAnswer() throws Exception {
        Settings.HIDE_ADS.save(false);
        assertFalse(FeedAds.insertedAd(ShadowFeedAds.AD));
        Settings.HIDE_ADS.save(true);
        SettingsContextRule.withoutContext(() -> assertFalse(FeedAds.insertedAd(ShadowFeedAds.AD)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertFalse(FeedAds.insertedAd(ShadowFeedAds.AD));
        } finally {
            pause.invoke(null, false);
        }
        assertFalse(FeedAds.insertedAd(ShadowFeedAds.BROKEN));
        String report = HookStatus.report().toString();
        assertTrue(report, !report.contains("Counted:"));
        assertTrue(report, report.contains("'inserted item' hook (it threw java.lang.IllegalStateException)"));
        ShadowFeedAds.Status.ads = false;
        HookStatus.clear();
        assertFalse(FeedAds.insertedAd(ShadowFeedAds.AD));
        assertEquals(Collections.emptyList(), HookStatus.report());
    }

    @Test
    public void emptyDisabledOmittedAndFailedChecksDoNotCountPages() {
        ShadowFeedAds.Status.suggestions = true;
        Settings.HIDE_ADS.save(false);
        FeedAds.filter(null);
        FeedAds.filter(Collections.emptyList());
        FeedAds.filter(Collections.singletonList("post"));
        Settings.HIDE_ADS.save(true);
        Settings.HIDE_SUGGESTED_USERS.save(false);
        FeedAds.filter(Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.BROKEN));
        ShadowFeedAds.Status.ads = false;
        FeedAds.filter(Collections.singletonList("post"));
        List<String> report = HookStatus.report();
        assertTrue(report.toString(), !report.get(0).contains("Counted:"));
        assertTrue(report.toString(), report.get(1).endsWith("feed pages checked 1, feed items checked 1"));
    }

    /** A resumed merge is called again with no page and reads the copy it saved the first time. */
    @Test
    public void noPageAndAnEmptyPageComeBackAsTheyAre() {
        assertNull(FeedAds.filter(null));
        List<Object> empty = Collections.emptyList();
        assertSame(empty, FeedAds.filter(empty));
        assertTrue(HookStatus.report().toString(), !HookStatus.report().toString().contains("Counted:"));
    }

    @Test
    public void anItemWithoutAPostStays() {
        List<Object> page = Arrays.asList(null, "first", ShadowFeedAds.AD);
        assertEquals(Arrays.asList(null, "first"), FeedAds.filter(page));
    }

    @Test
    public void aPageOfOnlyAdsComesBackEmpty() {
        assertEquals(Collections.emptyList(), FeedAds.filter(Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.AD)));
    }

    @Test
    public void theSwitchOffLeavesThePageAlone() {
        Settings.HIDE_ADS.save(false);
        List<Object> page = Arrays.asList("first", ShadowFeedAds.AD);
        assertSame(page, FeedAds.filter(page));
    }

    /** One item that breaks Threads' own check keeps the page whole, rather than dropping posts blind. */
    @Test
    public void anItemThatBreaksTheCheckKeepsTheWholePage() {
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.BROKEN, "first");
        assertSame(page, FeedAds.filter(page));
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString()
                .contains("'feed page' hook (it threw java.lang.IllegalStateException)"));
    }

    @Test
    public void outcomesCountPostsRatherThanPages() {
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, "first", ShadowFeedAds.AD, ShadowFeedAds.AD);
        assertEquals(Collections.singletonList("first"), FeedAds.filter(page));
        assertEquals(Collections.singletonList("Hide ads: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 4, ad posts taken out 3"), HookStatus.report());
    }

    @Test
    public void unchangedDisabledAndFailOpenPagesDoNotAddRemovalOutcomes() {
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, "first");
        FeedAds.filter(Collections.singletonList("first"));
        Settings.HIDE_ADS.save(false);
        assertSame(page, FeedAds.filter(page));
        Settings.HIDE_ADS.save(true);
        List<Object> broken = Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.BROKEN, "first");
        assertSame(broken, FeedAds.filter(broken));
        SettingsContextRule.withoutContext(() -> assertSame(page, FeedAds.filter(page)));
        assertTrue(HookStatus.report().toString(),
                !HookStatus.report().toString().contains("ad posts taken out"));
    }

    @Test
    public void aPausedPageDoesNotAddRemovalOutcomes() throws Exception {
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            List<Object> page = Arrays.asList(ShadowFeedAds.AD, "first");
            assertSame(page, FeedAds.filter(page));
            assertEquals(Collections.singletonList("Hide ads: invoked 1, 0 found, 0 missing"), HookStatus.report());
        } finally {
            pause.invoke(null, false);
        }
    }

    @Test
    public void mixedPagesUseBothRulesAndCountEachActualRemoval() {
        ShadowFeedAds.Status.suggestions = true;
        List<Object> page = Arrays.asList("followed", ShadowFeedAds.AD, ShadowFeedAds.SUGGESTED,
                "repost", ShadowFeedAds.KICKSTART, "recommended", ShadowFeedAds.AD);
        assertEquals(Arrays.asList("followed", "repost", "recommended"), FeedAds.filter(page));
        assertEquals(Arrays.asList("Hide ads: invoked 1, 0 found, 0 missing. "
                        + "Counted: feed pages checked 1, feed items checked 7, ad posts taken out 2",
                "Hide suggested users: invoked 1, 0 found, 0 missing. "
                        + "Counted: feed pages checked 1, feed items checked 7, suggestion cards taken out 2"),
                HookStatus.report());
    }

    @Test
    public void suggestionOnlySelectionLeavesAdsAndDoesNotInvokeTheirRule() {
        ShadowFeedAds.Status.ads = false;
        ShadowFeedAds.Status.suggestions = true;
        assertEquals(Arrays.asList(ShadowFeedAds.AD, "post"),
                FeedAds.filter(Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.SUGGESTED, "post")));
        assertEquals(Collections.singletonList("Hide suggested users: invoked 1, 0 found, 0 missing. "
                + "Counted: feed pages checked 1, feed items checked 3, suggestion cards taken out 1"), HookStatus.report());
    }

    @Test
    public void theTwoSwitchesActIndependently() {
        ShadowFeedAds.Status.suggestions = true;
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.SUGGESTED, "post");
        Settings.HIDE_SUGGESTED_USERS.save(false);
        assertEquals(Arrays.asList(ShadowFeedAds.SUGGESTED, "post"), FeedAds.filter(page));
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_SUGGESTED_USERS.save(true);
        assertEquals(Arrays.asList(ShadowFeedAds.AD, "post"), FeedAds.filter(page));
        Settings.HIDE_SUGGESTED_USERS.save(false);
        assertSame(page, FeedAds.filter(page));
    }

    @Test
    public void aBrokenSecondRuleRollsBackTheWholePageAndBothCounts() {
        ShadowFeedAds.Status.suggestions = true;
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.SUGGESTED,
                ShadowFeedAds.BROKEN_SUGGESTED, "post");
        assertSame(page, FeedAds.filter(page));
        assertTrue(HookStatus.report().toString(), !HookStatus.report().toString().contains("Counted:"));
    }

    @Test
    public void aPageThatBreaksWhileWalkedIsFiledUnderTheSelectedRulesOnly() {
        List<Object> page = unreadablePage();
        assertSame(page, FeedAds.filter(page));
        assertEquals(1, HookStatus.report().size());
        String line = HookStatus.report().get(0);
        assertTrue(line, line.startsWith("Hide ads: invoked 1, 0 found, 1 missing"));

        HookStatus.clear();
        ShadowFeedAds.Status.suggestions = true;
        assertSame(page, FeedAds.filter(page));
        List<String> report = HookStatus.report();
        assertEquals(report.toString(), 2, report.size());
        assertTrue(report.toString(), report.get(0).startsWith("Hide ads: invoked 1, 0 found, 1 missing"));
        assertTrue(report.toString(), report.get(1).startsWith("Hide suggested users: invoked 1, 0 found, 1 missing"));
    }

    /** The ads an opened post fetches for its replies all come out, and are counted apart from the feed's. */
    @Test
    public void anOpenedPostsAdsAllComeOut() {
        List<Object> ads = Arrays.asList("first ad", "second ad");
        List<?> left = FeedAds.permalinkAds(ads);
        assertTrue(left.toString(), left.isEmpty());
        assertEquals(Collections.singletonList("Hide ads: invoked 1, 0 found, 0 missing. "
                + "Counted: opened post ads taken out 2"), HookStatus.report());
    }

    @Test
    public void anOpenedPostsAdsStayWithTheSwitchOffUnselectedOrPaused() throws Exception {
        List<Object> ads = Collections.singletonList("ad");
        Settings.HIDE_ADS.save(false);
        assertSame(ads, FeedAds.permalinkAds(ads));
        Settings.HIDE_ADS.save(true);
        SettingsContextRule.withoutContext(() -> assertSame(ads, FeedAds.permalinkAds(ads)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertSame(ads, FeedAds.permalinkAds(ads));
        } finally {
            pause.invoke(null, false);
        }
        assertTrue(HookStatus.report().toString(), !HookStatus.report().toString().contains("Counted:"));
        HookStatus.clear();
        ShadowFeedAds.Status.ads = false;
        assertSame(ads, FeedAds.permalinkAds(ads));
        assertEquals(Collections.emptyList(), HookStatus.report());
    }

    @Test
    public void noOpenedPostAdsComeBackAsTheyAre() {
        assertNull(FeedAds.permalinkAds(null));
        List<Object> none = Collections.emptyList();
        assertSame(none, FeedAds.permalinkAds(none));
        assertTrue(HookStatus.report().toString(), !HookStatus.report().toString().contains("Counted:"));
    }

    /** A list that breaks when asked keeps what Threads sent, and files the failure under Hide ads. */
    @Test
    public void anOpenedPostAdListThatBreaksStaysAsItWas() {
        List<Object> ads = new java.util.AbstractList<Object>() {
            @Override public Object get(int index) { throw new java.util.ConcurrentModificationException(); }
            @Override public int size() { throw new java.util.ConcurrentModificationException(); }
        };
        assertSame(ads, FeedAds.permalinkAds(ads));
        String line = HookStatus.report().get(0);
        assertTrue(line, line.startsWith("Hide ads: invoked 1, 0 found, 1 missing"));
    }

    /** A page whose items can't be read, the way a list changed under Threads' feet would behave. */
    private static List<Object> unreadablePage() {
        return new java.util.AbstractList<Object>() {
            @Override public Object get(int index) { throw new java.util.ConcurrentModificationException(); }
            @Override public int size() { return 2; }
        };
    }

    @Test
    public void paginatedRemovalCountsAccumulateWithoutReorderingPosts() {
        ShadowFeedAds.Status.suggestions = true;
        assertEquals(Arrays.asList("a", "b"),
                FeedAds.filter(Arrays.asList("a", ShadowFeedAds.SUGGESTED, "b")));
        assertEquals(Arrays.asList("c", "d"),
                FeedAds.filter(Arrays.asList(ShadowFeedAds.KICKSTART, "c", ShadowFeedAds.AD, "d")));
        assertEquals(Arrays.asList("Hide ads: invoked 2, 0 found, 0 missing. "
                        + "Counted: feed pages checked 2, feed items checked 7, ad posts taken out 1",
                "Hide suggested users: invoked 2, 0 found, 0 missing. "
                        + "Counted: feed pages checked 2, feed items checked 7, suggestion cards taken out 2"),
                HookStatus.report());
    }

    @Test
    public void bothRulesPreserveTheOriginalListWithoutContextOrWhilePaused() throws Exception {
        ShadowFeedAds.Status.suggestions = true;
        List<Object> page = Arrays.asList(ShadowFeedAds.AD, ShadowFeedAds.SUGGESTED, "post");
        SettingsContextRule.withoutContext(() -> assertSame(page, FeedAds.filter(page)));
        java.lang.reflect.Method pause = Setting.class.getDeclaredMethod("setPausedForProcess", boolean.class);
        pause.setAccessible(true);
        try {
            pause.invoke(null, true);
            assertSame(page, FeedAds.filter(page));
            assertTrue(HookStatus.report().toString(), !HookStatus.report().toString().contains("Counted:"));
        } finally {
            pause.invoke(null, false);
        }
    }
}
