/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0).
 */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.hushthreads.ads.FeedAds;
import app.morphe.extension.hushthreads.ads.FeedTrends;
import app.morphe.extension.hushthreads.ads.ShadowFeedAds;
import app.morphe.extension.hushthreads.comments.CommentFilter;
import app.morphe.extension.hushthreads.comments.CommentSettings;
import app.morphe.extension.hushthreads.comments.SuggestedThreads;
import app.morphe.extension.hushthreads.download.SavesForTests;
import app.morphe.extension.hushthreads.feed.CopyText;
import app.morphe.extension.hushthreads.feed.HoldToRepost;
import app.morphe.extension.hushthreads.feed.ImageQuality;
import app.morphe.extension.hushthreads.feed.InterestPrompts;
import app.morphe.extension.hushthreads.feed.PostButtons;
import app.morphe.extension.hushthreads.feed.PostTime;
import app.morphe.extension.hushthreads.feed.ReturnRefresh;
import app.morphe.extension.hushthreads.feed.SwipeToSearch;
import app.morphe.extension.hushthreads.feed.VideoAutoplay;
import app.morphe.extension.hushthreads.feed.VideoLooping;
import app.morphe.extension.hushthreads.metaai.MetaAi;
import app.morphe.extension.hushthreads.misc.Analytics;
import app.morphe.extension.hushthreads.misc.ExternalBrowser;
import app.morphe.extension.hushthreads.misc.LinkCleaner;
import app.morphe.extension.hushthreads.misc.PhotoMetadata;
import app.morphe.extension.hushthreads.misc.PhotoMetadataForTests;
import app.morphe.extension.hushthreads.misc.ScreenshotDetection;
import app.morphe.extension.hushthreads.misc.SeenReceipts;
import app.morphe.extension.hushthreads.misc.SimRegion;
import app.morphe.extension.hushthreads.misc.TypingStatus;
import app.morphe.extension.hushthreads.notifications.ActivitySuggestions;
import app.morphe.extension.hushthreads.notifications.NotificationPrompts;
import app.morphe.extension.hushthreads.notifications.ShadowActivitySuggestions;
import app.morphe.extension.hushthreads.profile.GhostPostBubbles;
import app.morphe.extension.hushthreads.profile.InstagramButton;
import app.morphe.extension.hushthreads.profile.ProfilePictureForTests;
import app.morphe.extension.hushthreads.profile.ProfileSuggestions;
import app.morphe.extension.hushthreads.search.RecentSearches;
import app.morphe.extension.hushthreads.search.SearchSuggestions;
import app.morphe.extension.hushthreads.share.CreateGroupButton;
import app.morphe.extension.hushthreads.share.ShadowShareSuggestions;
import app.morphe.extension.hushthreads.share.ShareSuggestions;
import app.morphe.extension.hushthreads.tabs.ActivityBadgeForTests;
import app.morphe.extension.hushthreads.tabs.FloatingTabBar;
import app.morphe.extension.hushthreads.theme.CustomFontForTests;
import app.morphe.extension.hushthreads.theme.HeaderLogoForTests;
import app.morphe.extension.hushthreads.theme.PureBlack;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

/**
 * What Pause and safe mode promise: every hook a switch runs takes Threads' own path, and every
 * saved value stays as it is.
 *
 * <p>Each probe is one hook with its switch on. It must change what Threads does while HushThreads
 * runs, which is the control, and leave it alone while paused. A family that gains a switch
 * without a probe here fails the first test.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {ShadowFeedAds.class, ShadowFeedAds.Status.class, ShadowActivitySuggestions.class,
        ShadowShareSuggestions.class},
        instrumentedPackages = {"app.morphe.extension.hushthreads.ads",
                "app.morphe.extension.hushthreads.notifications", "app.morphe.extension.hushthreads.share"})
public class PausedHooksTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** One hook with its switch on: true when it changed what Threads would have done. */
    interface Probe {
        boolean changedThreads();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        for (BooleanSetting setting : settingsSwitches()) setting.resetToDefault();
        ReleaseCheckForTests.forget();
    }

    /**
     * The settings entry's own switches, which no family owns, with their probes, held to the same
     * promise as a family's: paused, or before the settings are ready, a start makes no request
     * and a post's long press is Threads' own.
     */
    private static Map<BooleanSetting, List<Probe>> entryProbes() {
        Map<BooleanSetting, List<Probe>> probes = new LinkedHashMap<>();
        // Loads the check's own settings here, with the context, so a probe run without one reads
        // them rather than loading them.
        ReleaseCheck.Stored.CHECKED_AT.savedValue();
        // A Threads start a day after the last try asks GitHub for the newest release.
        probes.put(Settings.CHECK_FOR_RELEASES, Collections.singletonList(ReleaseCheckForTests::aStartAsksGitHub));
        // An opened post's empty long press override is dropped, and text selection Threads turned on is off.
        probes.put(Settings.COPY_TEXT, Arrays.asList(
                () -> CopyText.longPress(new Object(), null) == null, () -> !CopyText.selection(true)));
        return probes;
    }

    private static Map<PatchFamily, List<Probe>> probes() {
        ShadowFeedAds.Status.ads = true;
        ShadowFeedAds.Status.suggestions = true;
        ShadowFeedAds.Status.liveChats = true;
        ShadowFeedAds.Status.reposts = true;
        ShadowFeedAds.Status.aiLabeled = true;
        ShadowFeedAds.Status.words = true;
        ShadowFeedAds.Status.trends = true;
        Map<PatchFamily, List<Probe>> probes = new EnumMap<>(PatchFamily.class);
        // A feed page with a post holding a listed domain comes back without that post.
        probes.put(PatchFamily.FILTER_FEED_POSTS, Collections.singletonList(() -> {
            CommentSettings.FILTER_COMMENT_PATTERNS.save("shopee.vn");
            try {
                List<Object> page = Arrays.asList("a post", "Buy it at shopee.vn/abc", "another post");
                return FeedAds.filter(page).size() != page.size();
            } finally {
                CommentSettings.FILTER_COMMENT_PATTERNS.resetToDefault();
            }
        }));
        // A feed page with a repost in it comes back without the repost.
        probes.put(PatchFamily.HIDE_REPOSTS, Collections.singletonList(() -> {
            List<Object> page = Arrays.asList("a post", new ShadowFeedAds.Repost("an account"), "another post");
            return FeedAds.filter(page).size() != page.size();
        }));
        // A feed page with an AI-labeled post in it comes back without the post.
        probes.put(PatchFamily.HIDE_AI_LABELED_POSTS, Collections.singletonList(() -> {
            List<Object> page = Arrays.asList("a post", new ShadowFeedAds.AiPost("AI info", null), "another post");
            return FeedAds.filter(page).size() != page.size();
        }));
        // A feed page with a sponsored post in it comes back without the post.
        probes.put(PatchFamily.HIDE_ADS, Collections.singletonList(() -> {
            List<Object> page = Arrays.asList("a post", ShadowFeedAds.AD, "another post");
            return FeedAds.filter(page).size() != page.size();
        }));
        // A feed page loses its suggestion card, a profile loses its carousel and its row, Search
        // loses its Follow suggestions carousel, and an opened post loses its suggested threads.
        probes.put(PatchFamily.HIDE_SUGGESTED_USERS, Arrays.asList(
                () -> {
                    List<Object> page = Arrays.asList("a post", ShadowFeedAds.SUGGESTED, "another post");
                    return FeedAds.filter(page).size() != page.size();
                },
                () -> ProfileSuggestions.carousel(Collections.singletonList("an account")) == null,
                () -> !ProfileSuggestions.showRow(),
                () -> !SearchSuggestions.showCarousel(),
                () -> SuggestedThreads.relatedThreads(Collections.singletonList("a related thread")).isEmpty()));
        // A feed page loses its trending topic card, the ticker's fetch hears its server switch is
        // off, and the welcome card isn't asked for.
        probes.put(PatchFamily.HIDE_TRENDS, Arrays.asList(
                () -> {
                    List<Object> page = Arrays.asList("a post", ShadowFeedAds.TRENDING, "another post");
                    return FeedAds.filter(page).size() != page.size();
                },
                () -> !FeedTrends.ticker(1),
                () -> !FeedTrends.welcomeCard()));
        // An account to follow comes out of the list Threads read for Activity.
        probes.put(PatchFamily.HIDE_ACTIVITY_SUGGESTIONS, Collections.singletonList(() -> ActivitySuggestions.entries(
                Collections.singletonList(new ShadowActivitySuggestions.Entry("text_post_app_people_you_may_follow")))
                .isEmpty()));
        // Each of Threads' return checks, straight after its screens were hidden, keeps the feed.
        probes.put(PatchFamily.RETURN_REFRESH, Arrays.asList(
                () -> {
                    ReturnRefresh.uiHidden();
                    return ReturnRefresh.holdHotStart();
                },
                () -> {
                    ReturnRefresh.uiHidden();
                    return !ReturnRefresh.resetToFeed(true);
                },
                () -> {
                    ReturnRefresh.uiHidden();
                    return !ReturnRefresh.warmStart(true);
                },
                () -> {
                    ReturnRefresh.uiHidden();
                    return !ReturnRefresh.cachedPosts(true);
                }));
        // A feed video Threads would play by itself waits for a tap.
        probes.put(PatchFamily.VIDEO_AUTOPLAY, Collections.singletonList(() -> !VideoAutoplay.play(true)));
        // A video Threads would loop stops at its end.
        probes.put(PatchFamily.VIDEO_LOOPING, Collections.singletonList(() -> !VideoLooping.loop(true)));
        // The photo size chooser aims past the screen's width.
        probes.put(PatchFamily.MAX_IMAGE_QUALITY, Collections.singletonList(() -> ImageQuality.targetWidth(1080) != 1080));
        // A home screen Threads would build with Search a swipe away is built with the feed alone.
        probes.put(PatchFamily.SWIPE_TO_SEARCH, Collections.singletonList(() -> !SwipeToSearch.allow(true)));
        // A shared post link loses the tracking tags Threads added to it, and a short one becomes the post's own.
        probes.put(PatchFamily.SANITIZE_SHARING_LINKS, Arrays.asList(
                () -> {
                    String shared = "https://www.threads.com/@zuck/post/C8abc?xmt=AQGz&slof=1";
                    return !shared.equals(LinkCleaner.sanitizeShared(shared));
                },
                () -> {
                    String shared = "https://www.threads.com/share/BAXudaEdTE/";
                    return !shared.equals(LinkCleaner.postLink(shared, "zuck", "C8abc"));
                },
                () -> {
                    // The same in a link that stays inside Meta's apps.
                    String shared = "https://www.threads.com/share/BAXudaEdTE/";
                    return !shared.equals(LinkCleaner.inAppLink(shared, "zuck", "C8abc"));
                },
                () -> {
                    // A share coroutine's post waits in the extension for its link.
                    Object coroutine = new Object();
                    Object post = new Object();
                    LinkCleaner.rememberPost(coroutine, post);
                    return LinkCleaner.rememberedPost(coroutine) == post;
                },
                () -> {
                    // A post opened in an Instagram story, whose ID waited in the extension for its link.
                    String shared = "https://www.threads.com/share/BAXudaEdTE/";
                    Object coroutine = new Object();
                    LinkCleaner.rememberPost(coroutine, "4055147588488597719");
                    return !shared.equals(LinkCleaner.storyLink(shared, coroutine));
                }));
        // A tapped web link goes to the phone's browser instead of Threads' own.
        probes.put(PatchFamily.EXTERNAL_BROWSER, Collections.singletonList(
                () -> ExternalBrowser.open(RuntimeEnvironment.getApplication(), "https://example.org/")));
        // The event log upload address Threads built is swapped for one that answers nothing.
        probes.put(PatchFamily.DISABLE_ANALYTICS, Collections.singletonList(() -> {
            String upload = "https://graph.threads.net/logging_client_events";
            return !upload.equals(Analytics.endpoint(upload));
        }));
        // A new picture in the photo library or a screenshot folder never reaches Threads' watchers.
        probes.put(PatchFamily.SCREENSHOT_DETECTION, Arrays.asList(
                ScreenshotDetection::ignoresChange, ScreenshotDetection::ignoresScreenshotFile));
        // A photo added to a post gets no camera details or GPS position, and a JPEG carrying them
        // is uploaded as a copy without them.
        probes.put(PatchFamily.STRIP_PHOTO_METADATA, Arrays.asList(
                PhotoMetadata::skipsCameraData,
                () -> PhotoMetadata.photoLocation(27.1d) == null,
                PhotoMetadataForTests::uploadsACopy));
        // A German SIM's country, network code and carrier id come back as the chosen region's.
        probes.put(PatchFamily.SPOOF_SIM_REGION, Arrays.asList(
                () -> !"de".equals(SimRegion.countryIso("de")),
                () -> SimRegion.mccNumber(262) != 262,
                () -> SimRegion.carrierId(1) != 1));
        // A post's menu offers Save.
        probes.put(PatchFamily.SAVE_MEDIA, Collections.singletonList(SavesForTests::menuOffersSave));
        // Threads' dark gray background comes back black.
        probes.put(PatchFamily.PURE_BLACK, Collections.singletonList(
                () -> PureBlack.color(0xff101010L << 32) == 0xff00000000000000L));
        // The HushThreads logo is drawn over Threads' own at the top of the feed.
        probes.put(PatchFamily.HEADER_LOGO, Collections.singletonList(HeaderLogoForTests::drawsOver));
        // A kept font takes the place of Threads' own text font.
        probes.put(PatchFamily.CUSTOM_FONT, Collections.singletonList(CustomFontForTests::swaps));
        // A profile header Threads would draw with the Instagram button is drawn without it.
        probes.put(PatchFamily.HIDE_INSTAGRAM_BUTTON, Collections.singletonList(() -> !InstagramButton.show(true)));
        // A share sheet bar Threads would draw with Create group is drawn without it.
        probes.put(PatchFamily.HIDE_CREATE_GROUP_BUTTON, Collections.singletonList(() -> !CreateGroupButton.show(true)));
        // A person Threads suggests is left out of the share sheet's list.
        probes.put(PatchFamily.HIDE_SHARE_SUGGESTIONS, Collections.singletonList(() -> !ShareSuggestions.people(
                Collections.singletonList(new ShadowShareSuggestions.Person())).iterator().hasNext()));
        // A dot Threads would draw on the Activity tab isn't drawn.
        probes.put(PatchFamily.HIDE_ACTIVITY_BADGE, Collections.singletonList(ActivityBadgeForTests::hidesTheActivityDot));
        // A "Turn on notifications" prompt Threads would show, in Activity or as a promotion, is held back.
        probes.put(PatchFamily.HIDE_NOTIFICATION_PROMPTS, Arrays.asList(
                () -> !NotificationPrompts.activity(1), () -> !NotificationPrompts.promotion(1)));
        // The tabs screen Threads would lay out with its bar below gets the bar laid over it, and the
        // bar's edge to edge color goes see-through.
        probes.put(PatchFamily.FLOATING_TAB_BAR, Arrays.asList(
                () -> FloatingTabBar.overlay(0), () -> FloatingTabBar.barColor(0xff10101000000000L) == 0L));
        // An interest prompt Threads would draw under a post isn't drawn.
        probes.put(PatchFamily.HIDE_INTEREST_PROMPTS, Collections.singletonList(() -> !InterestPrompts.show()));
        // A Live Chats card in a feed page comes out.
        probes.put(PatchFamily.HIDE_LIVE_CHATS, Collections.singletonList(() -> {
            List<Object> page = Arrays.asList("a post", LiveChatUnit.LIVE_CHAT_IN_FEED_UNIT, "another post");
            return FeedAds.filter(page).size() != page.size();
        }));
        // Ask Meta AI in search results, a Meta AI search suggestion and the post menu's Ask Meta AI
        // row, each of which Threads would show, are held back.
        probes.put(PatchFamily.HIDE_META_AI, Arrays.asList(
                () -> MetaAi.hides("search results"),
                () -> MetaAi.hidesSuggestion("MetaAiSuggestion-what is threads"),
                () -> !MetaAi.menuRow(1)));
        // A ghost post bubble Threads would show, on a profile or in the feed's row, isn't shown.
        probes.put(PatchFamily.HIDE_GHOST_POST_BUBBLES, Arrays.asList(
                () -> !GhostPostBubbles.showOnProfile(true), () -> !GhostPostBubbles.showTray(true)));
        // A profile picture Threads would enlarge into its circle opens full size in the viewer instead.
        probes.put(PatchFamily.FULL_SIZE_PROFILE_PICTURES, Collections.singletonList(ProfilePictureForTests::opensFullSize));
        // Each button under a post Threads would draw is left out.
        probes.put(PatchFamily.HIDE_POST_BUTTONS, Arrays.asList(
                () -> !PostButtons.showLike(), () -> !PostButtons.showReply(), () -> !PostButtons.showRepost(),
                () -> !PostButtons.showShare(), () -> !PostButtons.showSave()));
        // A hold on the repost button that Threads would quote is taken instead of quoting.
        probes.put(PatchFamily.HOLD_TO_REPOST, Collections.singletonList(
                () -> HoldToRepost.hold(new Object(), null, "1", true, false)));
        // A post header's time is written out in full instead of left to Threads. With the second
        // switch on too, Threads writes its own first and the date and time go in place of an
        // older post's date and beside a recent post's "1h".
        probes.put(PatchFamily.EXACT_POST_TIMES, Arrays.asList(
                () -> PostTime.exact(RuntimeEnvironment.getApplication(), 1_700_000_000d) != null
                        || !"Nov 14, 2023".equals(PostTime.older("Nov 14, 2023")),
                () -> PostTime.exact(RuntimeEnvironment.getApplication(), java.lang.System.currentTimeMillis() / 1000d - 3600) != null
                        || !"1h".equals(PostTime.recent("1h"))));
        // A search result you open stays out of Recent, on the phone and on Meta's side, and the
        // phone's list isn't swapped for the servers'.
        probes.put(PatchFamily.DONT_SAVE_RECENT_SEARCHES, Arrays.asList(
                () -> !RecentSearches.keep(), () -> !RecentSearches.allowSync()));
        // A chat isn't told you started typing.
        probes.put(PatchFamily.HIDE_TYPING, Collections.singletonList(() -> TypingStatus.hold(1)));
        // A chat's seen receipt stays home.
        probes.put(PatchFamily.HIDE_SEEN, Collections.singletonList(() -> SeenReceipts.hold()));
        // A reply carrying a listed domain is taken out of the list Threads would parse.
        probes.put(PatchFamily.FILTER_COMMENTS, Collections.singletonList(() -> {
            CommentSettings.FILTER_COMMENT_PATTERNS.save("shopee.vn");
            try {
                return CommentFilter.removes("Buy it at shopee.vn/abc");
            } finally {
                CommentSettings.FILTER_COMMENT_PATTERNS.resetToDefault();
            }
        }));
        return probes;
    }

    private enum LiveChatUnit { LIVE_CHAT_IN_FEED_UNIT }

    /** Every switch the settings screen can show, read off the class so a new one can't hide. */
    static List<BooleanSetting> settingsSwitches() {
        List<BooleanSetting> switches = new ArrayList<>();
        for (Field field : Settings.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != BooleanSetting.class) continue;
            try {
                switches.add((BooleanSetting) field.get(null));
            } catch (IllegalAccessException unreadable) {
                throw new AssertionError(unreadable);
            }
        }
        return switches;
    }

    private static Set<PatchFamily> switched() {
        Set<PatchFamily> switched = EnumSet.noneOf(PatchFamily.class);
        for (PatchFamily family : PatchFamily.values()) {
            if (!family.switches.isEmpty()) switched.add(family);
        }
        return switched;
    }

    /** Adds a line to [wrong] for every probe that didn't answer [changes]. */
    private static void everyProbe(Map<PatchFamily, List<Probe>> probes, boolean changes, String when,
                                   List<String> wrong) {
        for (Map.Entry<PatchFamily, List<Probe>> entry : probes.entrySet()) {
            for (int i = 0; i < entry.getValue().size(); i++) {
                if (entry.getValue().get(i).changedThreads() != changes) {
                    wrong.add(entry.getKey().patchName + ", probe " + i + ", " + when
                            + (changes ? ": left Threads alone" : ": still changed Threads"));
                }
            }
        }
    }

    /** Adds a line to [wrong] for every entry probe that didn't answer [changes]. */
    private static void everyEntryProbe(Map<BooleanSetting, List<Probe>> probes, boolean changes, String when,
                                        List<String> wrong) {
        for (Map.Entry<BooleanSetting, List<Probe>> entry : probes.entrySet()) {
            for (int i = 0; i < entry.getValue().size(); i++) {
                if (entry.getValue().get(i).changedThreads() != changes) {
                    wrong.add(entry.getKey().key + ", probe " + i + ", " + when
                            + (changes ? ": left Threads alone" : ": still changed Threads"));
                }
            }
        }
    }

    @Test
    public void everyHookASwitchRunsTakesThreadsOwnPathWhilePaused() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<PatchFamily, List<Probe>> probes = probes();
        assertEquals("every family with a switch needs a probe here", switched(), probes.keySet());
        Map<BooleanSetting, List<Probe>> entry = entryProbes();
        assertEquals("every switch of the settings entry needs a probe here",
                new HashSet<>(PatchFamily.ENTRY_SWITCHES), entry.keySet());

        // Every hook is asked every time, so one run names every hook that broke the promise.
        List<String> wrong = new ArrayList<>();
        everyProbe(probes, true, "running", wrong);
        everyEntryProbe(entry, true, "running", wrong);

        for (HushThreadsPause.Reason why : new HushThreadsPause.Reason[]{
                HushThreadsPause.Reason.SWITCH, HushThreadsPause.Reason.CRASH_LOOP,
                HushThreadsPause.Reason.MARKER_FILE}) {
            PauseForTests.pause(why);
            everyProbe(probes, false, "paused by " + why, wrong);
            everyEntryProbe(entry, false, "paused by " + why, wrong);
        }

        PauseForTests.resume();
        everyProbe(probes, true, "running again", wrong);
        everyEntryProbe(entry, true, "running again", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    /** With its switch off, each hook leaves Threads alone too, so a probe can't pass by luck. */
    @Test
    public void everyHookLeavesThreadsAloneWithItsSwitchOff() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(false);
        List<String> wrong = new ArrayList<>();
        everyProbe(probes(), false, "switched off", wrong);
        everyEntryProbe(entryProbes(), false, "switched off", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    /**
     * Threads can call a hook before its application's onCreate hands HushThreads the context,
     * from a thread it starts early, and again while setContext is still deciding whether this
     * start runs paused. Until both are done, every hook takes Threads' own path whatever is
     * saved (see Utils.settingsReady). This JVM's Setting class loaded with a context, so a hook
     * that reads its switch anyway answers on here and is named.
     */
    @Test
    public void untilTheSettingsAreReadyEveryHookTakesThreadsOwnPath() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<PatchFamily, List<Probe>> probes = probes();
        assertEquals("every family with a switch needs a probe here", switched(), probes.keySet());
        Map<BooleanSetting, List<Probe>> entry = entryProbes();

        List<String> wrong = new ArrayList<>();
        SettingsContextRule.withoutContext(() -> {
            everyProbe(probes, false, "before the context is set", wrong);
            everyEntryProbe(entry, false, "before the context is set", wrong);
        });
        // Safe mode on, as after three crashed starts: the context is set and the pause undecided.
        BaseSettings.SAFE_MODE.save(true);
        try {
            SettingsContextRule.beforeThePauseIsDecided(() -> {
                everyProbe(probes, false, "before the pause is decided", wrong);
                everyEntryProbe(entry, false, "before the pause is decided", wrong);
            });
        } finally {
            BaseSettings.SAFE_MODE.resetToDefault();
        }
        everyProbe(probes, true, "once they're ready", wrong);
        everyEntryProbe(entry, true, "once they're ready", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    @Test
    public void pausedEverySwitchAnswersOffAndKeepsWhatWasSaved() {
        List<BooleanSetting> switches = settingsSwitches();
        assertFalse("found no switches to check", switches.isEmpty());
        for (BooleanSetting setting : switches) setting.save(true);

        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        for (BooleanSetting setting : switches) {
            assertFalse(setting.key + " answered on while paused", setting.get());
            assertTrue(setting.key + " lost what was saved", setting.savedValue());
        }

        PauseForTests.resume();
        for (BooleanSetting setting : switches) {
            assertTrue(setting.key + " stayed off after the pause ended", setting.get());
        }
    }

    /**
     * The Pause row and the paused card say Debug logging keeps working, which is how a paused
     * start gets logged for a report.
     */
    @Test
    public void debugLoggingKeepsWorkingWhilePaused() {
        BaseSettings.DEBUG.save(true);
        try {
            for (HushThreadsPause.Reason why : HushThreadsPause.Reason.values()) {
                if (why == HushThreadsPause.Reason.NONE) continue;
                PauseForTests.pause(why);
                assertTrue("Debug logging answered off while paused by " + why, BaseSettings.DEBUG.get());
            }
        } finally {
            BaseSettings.DEBUG.resetToDefault();
        }
    }
}
