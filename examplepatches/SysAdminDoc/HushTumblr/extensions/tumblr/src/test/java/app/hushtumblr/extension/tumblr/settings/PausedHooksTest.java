/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0).
 */
package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.tumblr.rumblr.communities.PostOverflowMenuItem;
import com.tumblr.rumblr.model.TimelineObject;
import com.tumblr.rumblr.model.TimelineObjectType;
import com.tumblr.rumblr.model.Timelineable;
import com.tumblr.rumblr.model.post.blocks.TextBlock;
import com.tumblr.rumblr.response.RadarHeaderResponse;

import app.hushtumblr.extension.tumblr.flags.FeatureSwitches;
import app.hushtumblr.extension.tumblr.flags.FeatureSwitchesTest;
import app.hushtumblr.extension.tumblr.notifications.PushNotificationsTest;
import app.hushtumblr.extension.tumblr.notifications.ActivityNotifications;
import app.hushtumblr.extension.tumblr.notifications.ActivityNotificationsTest;
import app.hushtumblr.extension.tumblr.notifications.HushActivityNotification;
import app.hushtumblr.extension.tumblr.mature.AllowedMatureContent;
import app.hushtumblr.extension.tumblr.mature.HushAgeVerification;
import app.hushtumblr.extension.tumblr.mature.HushMatureAccount;
import app.hushtumblr.extension.tumblr.mature.HushMaturePermission;
import app.hushtumblr.extension.tumblr.mature.HushMatureResponse;
import app.hushtumblr.extension.tumblr.mature.HushMatureService;
import app.hushtumblr.extension.tumblr.mutual.HushMutualAccount;
import app.hushtumblr.extension.tumblr.mutual.HushMutualFollower;
import app.hushtumblr.extension.tumblr.mutual.HushMutualPage;
import app.hushtumblr.extension.tumblr.mutual.HushMutualResponse;
import app.hushtumblr.extension.tumblr.mutual.HushMutualSource;
import app.hushtumblr.extension.tumblr.mutual.HushPrimaryBlog;
import app.hushtumblr.extension.tumblr.mutual.MutualMarkers;
import app.hushtumblr.extension.tumblr.privacy.AdvertisingId;
import app.hushtumblr.extension.tumblr.privacy.PhotoMetadata;
import app.hushtumblr.extension.tumblr.privacy.ShareLinks;
import app.hushtumblr.extension.tumblr.rootmute.HushAccountIdentity;
import app.hushtumblr.extension.tumblr.rootmute.MatureAccountsForTests;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.timeline.ExploreHeader;
import app.hushtumblr.extension.tumblr.timeline.HushBlockRow;
import app.hushtumblr.extension.tumblr.timeline.HushCommunityPost;
import app.hushtumblr.extension.tumblr.timeline.HushPaidPost;
import app.hushtumblr.extension.tumblr.timeline.HushPost;
import app.hushtumblr.extension.tumblr.timeline.HushRootPost;
import app.hushtumblr.extension.tumblr.timeline.HushTrail;
import app.hushtumblr.extension.tumblr.timeline.LongPosts;
import app.hushtumblr.extension.tumblr.timeline.LongText;
import app.hushtumblr.extension.tumblr.timeline.TimelineFilter;
import app.hushtumblr.extension.tumblr.timeline.TimelineItems;
import app.hushtumblr.extension.tumblr.ui.AltTextCaptions;
import app.hushtumblr.extension.tumblr.ui.BlazeButtons;
import app.hushtumblr.extension.tumblr.ui.BlogHeaderImages;
import app.hushtumblr.extension.tumblr.ui.BlogTags;
import app.hushtumblr.extension.tumblr.ui.BlogViewerForTests;
import app.hushtumblr.extension.tumblr.ui.HushTagBlog;
import app.hushtumblr.extension.tumblr.ui.BottomBarForTests;
import app.hushtumblr.extension.tumblr.ui.BottomBarTabsForTests;
import app.hushtumblr.extension.tumblr.ui.DarkBackgroundForTests;
import app.hushtumblr.extension.tumblr.ui.PhotoPressForTests;
import app.hushtumblr.extension.tumblr.ui.PlainPostText;
import app.hushtumblr.extension.tumblr.ui.PostFooter;
import app.hushtumblr.extension.tumblr.ui.PostFooterForTests;
import app.hushtumblr.extension.tumblr.ui.PostParts;
import app.hushtumblr.extension.tumblr.ui.PostTimestamps;
import app.hushtumblr.extension.tumblr.ui.ReviewPrompts;
import app.hushtumblr.extension.tumblr.ui.OptionalNudges;
import app.hushtumblr.extension.tumblr.ui.AppFontForTests;
import app.hushtumblr.extension.tumblr.ui.PostLines;
import app.hushtumblr.extension.tumblr.ui.StoreButtons;
import app.hushtumblr.extension.tumblr.ui.SideMenu;
import app.hushtumblr.extension.tumblr.ui.MoreImages;
import app.hushtumblr.extension.tumblr.ui.DarkControls;
import app.hushtumblr.extension.tumblr.ui.DashboardTabRow;
import app.hushtumblr.extension.tumblr.ui.DashboardTabs;
import app.hushtumblr.extension.tumblr.ui.QuickTagsForTests;
import app.hushtumblr.extension.tumblr.ui.ReadableText;
import app.hushtumblr.extension.tumblr.ui.ReadableTextTest;
import app.hushtumblr.extension.tumblr.ui.ReaderName;
import app.hushtumblr.extension.tumblr.ui.ReplyKeyboard;
import app.hushtumblr.extension.tumblr.ui.NameBadges;
import app.hushtumblr.extension.tumblr.ui.FooterButtons;
import app.hushtumblr.extension.tumblr.ui.SquareAvatars;
import app.hushtumblr.extension.tumblr.ui.SquareAvatarsTest;
import app.hushtumblr.extension.tumblr.ui.FilteredCoverTags;
import app.hushtumblr.extension.tumblr.ui.SelectableTextForTests;
import app.hushtumblr.extension.tumblr.ui.TagPress;
import app.hushtumblr.extension.tumblr.ui.TextSizeForTests;
import app.hushtumblr.extension.tumblr.ui.VideoFit;
import app.hushtumblr.extension.tumblr.ui.FeedVideoTap;
import app.hushtumblr.extension.tumblr.ui.HushFeedVideo;
import app.hushtumblr.extension.tumblr.ui.VideoLinks;
import app.hushtumblr.extension.tumblr.ui.HushPhotoSize;
import app.hushtumblr.extension.tumblr.ui.SharperImages;
import app.hushtumblr.extension.tumblr.ui.HushImageContainer;
import app.hushtumblr.extension.tumblr.ui.HushImageDescription;
import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.BaseSettings;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;

/**
 * What Pause and safe mode promise: every hook a switch runs takes Tumblr's own path, and every
 * saved value stays as it is.
 *
 * <p>Each probe is one hook with its switch on. It must change what Tumblr does while HushTumblr
 * runs, which is the control, and leave it alone while paused. A family that gains a switch
 * without a probe here fails the first test. Dependent options have a separate contract that
 * enables their parent and checks both their selected outcome and Tumblr's original paused path.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PausedHooksTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** One hook with its switch on: true when it changed what Tumblr would have done. */
    interface Probe {
        boolean changedTumblr();
    }

    /** A new run: no family has held a feature flag off yet (FeatureSwitches). */
    @Before
    public void aNewRun() {
        resetHook(FeatureSwitches.class);
    }

    @After
    public void restore() {
        resetHook(FeatureSwitches.class);
        PauseForTests.resume();
        for (BooleanSetting setting : settingsSwitches()) setting.resetToDefault();
        TextSettings.HIDDEN_WORDS.resetToDefault();
        TextSettings.ALLOWED_WORDS.resetToDefault();
        TextSettings.TAB_ORDER.resetToDefault();
        BottomBarTabsForTests.forget();
        BottomBarForTests.forget();
        PatchFamily.capabilitiesForTests = null;
        PatchFamily.inBuildForTests = null;
        ReleaseCheckForTests.forget();
        Utils.setActivity(null);
        resetHook(MutualMarkers.class);
        resetHook(AllowedMatureContent.class);
        MatureAccountsForTests.restore();
        testField(RootPostMutes.class, "fileForTests", null);
        HookStatus.clear();
    }

    /**
     * The settings entry's own switches, which no family owns, one probe each, held to the same
     * promise as a family's: paused, or before the settings are ready, a start makes no request.
     */
    private static Map<BooleanSetting, Probe> entryProbes() {
        Map<BooleanSetting, Probe> probes = new LinkedHashMap<>();
        // Loads the check's own settings here, with the context, so a probe run without one reads
        // them rather than loading them.
        ReleaseCheck.Stored.CHECKED_AT.savedValue();
        // A Tumblr start a day after the last try asks GitHub for the newest release.
        probes.put(Settings.CHECK_FOR_RELEASES, ReleaseCheckForTests::aStartAsksGitHub);
        // A start leaves the HushTumblr shortcut off the launcher icon's menu.
        probes.put(Settings.HIDE_LAUNCHER_SHORTCUT, PausedHooksTest::shortcutLeftOut);
        // A person Tumblr adds to that menu doesn't get there.
        probes.put(Settings.HIDE_PEOPLE_SHORTCUTS, PausedHooksTest::personLeftOut);
        return probes;
    }

    /** Whether a start's look at the launcher menu left the HushTumblr shortcut off it. */
    private static boolean shortcutLeftOut() {
        Context app = org.robolectric.RuntimeEnvironment.getApplication();
        android.content.pm.ShortcutManager manager = app.getSystemService(android.content.pm.ShortcutManager.class);
        manager.removeAllDynamicShortcuts();
        SettingsEntry.publishShortcutNow(app);
        return !onTheMenu(manager, SettingsEntry.SHORTCUT_ID);
    }

    /** Whether one of Tumblr's people, added the way Tumblr adds them, was kept off the launcher menu. */
    private static boolean personLeftOut() {
        Context app = org.robolectric.RuntimeEnvironment.getApplication();
        android.content.pm.ShortcutManager manager = app.getSystemService(android.content.pm.ShortcutManager.class);
        manager.removeAllDynamicShortcuts();
        android.content.pm.ShortcutInfo person = new android.content.pm.ShortcutInfo.Builder(app, "pause-probe-person")
                .setShortLabel("friend")
                .setIntent(new android.content.Intent(android.content.Intent.ACTION_VIEW))
                .setCategories(Collections.singleton(SettingsEntry.PERSON_CATEGORY))
                .build();
        SettingsEntry.addDynamicShortcuts(manager, Collections.singletonList(person));
        return !onTheMenu(manager, "pause-probe-person");
    }

    private static boolean onTheMenu(android.content.pm.ShortcutManager manager, String id) {
        for (android.content.pm.ShortcutInfo shortcut : manager.getDynamicShortcuts()) {
            if (id.equals(shortcut.getId())) return true;
        }
        return false;
    }

    private static Map<BooleanSetting, List<Probe>> probes() {
        // Every hook is in this build, so each hook reads its family's switch.
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        Map<BooleanSetting, List<Probe>> probes = new LinkedHashMap<>();
        // A page with an ad comes back without it, Explore's sponsored header goes undrawn, and
        // Tumblr's own ad requests and its full-screen ad are turned off.
        probes.put(Settings.HIDE_ADS, Arrays.asList(
                TimelineItems::aPageLosesItsAd,
                () -> ExploreHeader.hideSponsored(new RadarHeaderResponse(new RadarHeaderResponse.RadarHeader("sponsored", null, null))),
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("MAKE_ADX_REQUESTS"), true),
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("MAKE_NIMBUS_INTERSTITIAL_CLIENT_AD_REQUESTS"), true)));
        // Both getters of Google's advertising ID info answer as if the ID were deleted.
        probes.put(Settings.HIDE_ADVERTISING_ID, Arrays.asList(
                () -> !"real".equals(AdvertisingId.id("real")),
                () -> AdvertisingId.limitTracking(false)));
        // A shared or copied link leaves out Tumblr's share tag.
        probes.put(Settings.SANITIZE_SHARING_LINKS, Collections.singletonList(ShareLinks::dropShareTag));
        // A post's JPEG goes up with its location and serial numbers blanked.
        probes.put(Settings.STRIP_PHOTO_LOCATION, Collections.singletonList(PhotoMetadata::on));
        // Tumblr's own tracking flags answer off.
        probes.put(Settings.DISABLE_ANALYTICS, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("LIVERAMP_ATS"), true)));
        // The dashboard's Ad-Free Browsing banner flag answers off.
        probes.put(Settings.HIDE_AD_FREE_BANNER, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("AD_FREE_CTA_BANNER"), true)));
        // The Tumblr TV tab's flag answers off.
        probes.put(Settings.HIDE_TUMBLR_TV, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("TUMBLR_TV_MOBILE_NAV"), true)));
        // The Communities tab's button goes when the bar is built, and the post editor's Communities
        // tips flag answers off. The tab's own flag is left to Tumblr (FeatureSwitches).
        probes.put(Settings.HIDE_COMMUNITIES_TAB, Arrays.asList(
                BottomBarTabsForTests::hidesTheCommunitiesTab,
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("COMMUNITIES_TOOLTIPS"), true),
                () -> !SideMenu.communities(new ArrayList<>(), "Communities")));
        // The Blaze button in your blog's header answers off, and so do the Blaze buttons on posts:
        // the flame under your own post, Blaze in a post's menu and the share sheet, and a community
        // post menu's Promote row.
        probes.put(Settings.HIDE_BLAZE_PROMPTS, Arrays.asList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("BLAZE_DASHBOARD_ENTRYPOINT_IN_USER_BLOG_HEADER"), true),
                () -> !BlazeButtons.ownPostButton(1),
                () -> !BlazeButtons.postMenuItem(1),
                () -> !BlazeButtons.shareTarget(1),
                () -> BlazeButtons.communityMenu(Arrays.asList(
                        new PostOverflowMenuItem.PromotePost(), new PostOverflowMenuItem.CopyLink())).size() == 1));
        // Tumblr's rating prompt is skipped.
        probes.put(Settings.SKIP_REVIEW_PROMPTS, Collections.singletonList(ReviewPrompts::skip));
        probes.put(Settings.HIDE_BLOG_NOTIFICATION_REMINDERS,
                Collections.singletonList(OptionalNudges::hideBlogNotificationReminder));
        probes.put(Settings.HIDE_GIFT_MESSAGE_POPUPS, Collections.singletonList(
                () -> OptionalNudges.hideGiftMessage("key_has_seen_ad_free_browsing_gift_popup")));
        probes.put(Settings.LINE_BETWEEN_POSTS, Collections.singletonList(() -> PostLines.paintsGaps(0) == 1));
        probes.put(Settings.PAUSE_ANIMATED_AVATARS, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("ANIMATED_AVATARS"), true)));
        // Tumblr's badge helper hears that a name has no badges.
        probes.put(Settings.HIDE_NAME_BADGES, Collections.singletonList(NameBadges::hidden));
        // A circle avatar comes back square.
        probes.put(Settings.SQUARE_AVATARS, Collections.singletonList(
                () -> SquareAvatars.shape(SquareAvatarsTest.Shape.CIRCLE) == SquareAvatarsTest.Shape.SQUARE));
        probes.put(Settings.APP_FONT, Collections.singletonList(AppFontForTests::swapsAFont));
        // Tumblr's screenshot watcher answers off.
        probes.put(Settings.TURN_OFF_SCREENSHOT_SHARING, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("SCREENSHOT_INTERCEPTION"), true)));
        // Tumblr's in-app update check answers off.
        probes.put(Settings.DISABLE_UPDATE_PROMPTS, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("IN_APP_UPDATE"), true)));
        // The flag behind Tumblr's new header and its side menu answers off.
        probes.put(Settings.HIDE_SIDE_MENU, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("SIDE_NAVIGATION_DRAWER"), true)));
        // A page with a suggested blog card comes back without it.
        probes.put(Settings.HIDE_SUGGESTED_BLOGS, Collections.singletonList(TimelineItems::aPageLosesItsBlogCard));
        // A page with a suggested community card comes back without it.
        probes.put(Settings.HIDE_SUGGESTED_COMMUNITIES, Collections.singletonList(TimelineItems::aPageLosesItsCommunityCard));
        // A dashboard page with a community post comes back without it, joined or not.
        probes.put(Settings.HIDE_COMMUNITY_POSTS, Collections.singletonList(TimelineItems::aDashboardLosesItsCommunityPost));
        // A dashboard page with a post from a community you haven't joined comes back without it.
        probes.put(Settings.HIDE_UNJOINED_COMMUNITY_POSTS,
                Collections.singletonList(TimelineItems::aDashboardLosesAnUnjoinedCommunityPost));
        // A page with a carousel of suggested tags comes back without it.
        probes.put(Settings.HIDE_SUGGESTED_TAGS, Collections.singletonList(TimelineItems::aPageLosesItsTagCarousel));
        // A dashboard page with the row of followed tag cards comes back without it.
        probes.put(Settings.HIDE_FOLLOWED_TAGS_ROW, Collections.singletonList(TimelineItems::aPageLosesItsFollowedTagsRow));
        // A page with a Watch it row comes back without it.
        probes.put(Settings.HIDE_WATCH_IT_ROWS, Collections.singletonList(TimelineItems::aPageLosesItsWatchItRow));
        // A page of More posts like this tiles comes back without them.
        probes.put(Settings.HIDE_MORE_POSTS_LIKE_THIS, Collections.singletonList(TimelineItems::aPageLosesItsMorePostsRow));
        // A page with a post Tumblr's staff feature comes back without it.
        probes.put(Settings.HIDE_FEATURED_POSTS, Collections.singletonList(TimelineItems::aPageLosesItsFeaturedPost));
        // A post's tags are left out.
        probes.put(Settings.HIDE_HASHTAGS, Collections.singletonList(PostParts::hideTags));
        // A post header's Follow button is hidden.
        probes.put(Settings.HIDE_FOLLOW_BUTTON, Collections.singletonList(PostParts::hideFollowButton));
        // A community post header's Join test hears you already joined, so its Join button is hidden.
        probes.put(Settings.HIDE_JOIN_BUTTONS, Collections.singletonList(() -> PostParts.communityJoined(0) != 0));
        // A tag under a post opens its blog's search.
        probes.put(Settings.TAG_BLOG_SEARCH, Collections.singletonList(
                () -> BlogTags.blogScreen(0, (HushTagBlog) () -> "staff")));
        // The Premium diamond is hidden.
        probes.put(Settings.HIDE_TUMBLRMART, Arrays.asList(() -> StoreButtons.hideDiamond(null, null),
                () -> !SideMenu.tumblrMart(new ArrayList<>(), "TumblrMart"),
                () -> !SideMenu.premium(new ArrayList<>(), "Go Premium")));
        // The like, reblog and comment counts under a post are blank, a community reaction keeps its
        // emoji without its count, and a comment in a post's notes loses its own counts, the ones
        // its buttons tell TalkBack included.
        Context context = Utils.getContext();
        probes.put(Settings.HIDE_NOTE_COUNTS, Arrays.asList(() -> PostFooter.noteCount(5) == 0,
                () -> "😀".equals(PostFooter.communityReactionsText("😀 5", 5)),
                () -> PostFooter.commentCount(5) == 0,
                () -> !"5 likes".contentEquals(PostFooter.commentLikesDescription("5 likes")),
                () -> replyDescriptionCleared(context)));
        // The comment button's count under a post shows the post's notes instead (with Hide note
        // counts off, since Hide note counts wins when both are on).
        probes.put(Settings.ONE_NOTES_COUNT,
                Collections.singletonList(() -> withoutSwitch(Settings.HIDE_NOTE_COUNTS,
                        () -> !"5".equals(PostFooterForTests.commentTextWithNotes(467, "5")))));
        // The footer under a post leaves out a button. Each answer is kept until Tumblr restarts, so
        // each probe asks as a fresh start would.
        probes.put(Settings.HIDE_LIKE_BUTTON,
                Collections.singletonList(() -> PostFooterForTests.askedAfresh(PostFooter::hideLikeButton)));
        probes.put(Settings.HIDE_REBLOG_BUTTON,
                Collections.singletonList(() -> PostFooterForTests.askedAfresh(PostFooter::hideReblogButton)));
        probes.put(Settings.HIDE_COMMENT_BUTTON,
                Collections.singletonList(() -> PostFooterForTests.askedAfresh(PostFooter::hideCommentButton)));
        probes.put(Settings.HIDE_SHARE_BUTTON,
                Collections.singletonList(() -> PostFooterForTests.askedAfresh(PostFooter::hideShareButton)));
        probes.put(Settings.HIDE_SAVE_BUTTON,
                Collections.singletonList(() -> PostFooterForTests.askedAfresh(PostFooter::hideSaveButton)));
        // The footer row is packed against its right edge, and reply, reblog and like lose their share.
        Object start = new Object(), end = new Object(), weighted = new Object(), plain = new Object();
        probes.put(Settings.FOOTER_BUTTONS_RIGHT, Arrays.asList(() -> FooterButtons.arrangement(start, end) == end,
                () -> FooterButtons.width(weighted, plain) == plain));
        // The bottom bar gets no unread badge to pop in on that switch's tab.
        probes.put(Settings.HIDE_DASHBOARD_COUNT, Collections.singletonList(BottomBarForTests::hidesTheDashboardCount));
        probes.put(Settings.HIDE_COMMUNITIES_COUNT, Collections.singletonList(BottomBarForTests::hidesTheCommunitiesCount));
        probes.put(Settings.HIDE_NOTIFICATIONS_COUNT,
                Collections.singletonList(BottomBarForTests::hidesTheNotificationsCount));
        // A page with a reblog comes back without it.
        probes.put(Settings.HIDE_REBLOGS, Collections.singletonList(TimelineItems::aPageLosesItsReblog));
        // A dashboard page with a reblog of your own comes back without it.
        probes.put(Settings.HIDE_OWN_REBLOGS, Collections.singletonList(TimelineItems::aPageLosesYourReblog));
        // A dashboard page with an original post of your own comes back without it.
        probes.put(Settings.HIDE_OWN_POSTS, Collections.singletonList(TimelineItems::aPageLosesYourOwnOriginalPost));
        // A dashboard page with a mutual's reblog of your post comes back without it.
        probes.put(Settings.HIDE_REBLOGS_OF_YOURS, Collections.singletonList(TimelineItems::aPageLosesAReblogOfYourPost));
        probes.put(Settings.HIDE_REPEATED_REBLOGS, Collections.singletonList(TimelineItems::aDashboardLosesARepeatedReblog));
        probes.put(Settings.HIDE_REPEATS_WITH_COMMENTS, Collections.singletonList(TimelineItems::aDashboardLosesARepeatWithAComment));
        probes.put(Settings.DIM_SEEN_POSTS, Collections.singletonList(TimelineItems::aDashboardRowIsDimmed));
        probes.put(Settings.HIDE_SEEN_POSTS, Collections.singletonList(TimelineItems::aDashboardLosesASeenPost));
        probes.put(Settings.MARK_REBLOGGED_POSTS, Collections.singletonList(TimelineItems::aRebloggedPostLightsUp));
        probes.put(Settings.HIDE_REBLOGGED_POSTS, Collections.singletonList(TimelineItems::aDashboardLosesARebloggedPost));
        // A dashboard page with a post you'd already liked comes back without it.
        probes.put(Settings.HIDE_LIKED_POSTS, Collections.singletonList(TimelineItems::aPageLosesItsLikedPost));
        // A For you page with a post from a blog you follow comes back without it.
        probes.put(Settings.HIDE_FOLLOWED_IN_FOR_YOU,
                Collections.singletonList(TimelineItems::aForYouPageLosesAFollowedBlogsPost));
        // A page with a video post comes back without it.
        probes.put(Settings.HIDE_VIDEO_POSTS, Collections.singletonList(TimelineItems::aPageLosesItsVideoPost));
        // A page with a photo post comes back without it.
        probes.put(Settings.HIDE_PHOTO_POSTS, Collections.singletonList(TimelineItems::aPageLosesItsPhotoPost));
        // A page with a text post comes back without it.
        probes.put(Settings.HIDE_TEXT_POSTS, Collections.singletonList(TimelineItems::aPageLosesItsTextPost));
        // A dashboard page with a text post from a blog you don't follow comes back without it.
        probes.put(Settings.TEXT_POSTS_ONLY_FOLLOWED, Collections.singletonList(TimelineItems::aDashboardLosesAnUnfollowedTextPost));
        // A dashboard page with a text post in a community comes back without it.
        probes.put(Settings.HIDE_COMMUNITY_TEXT_POSTS, Collections.singletonList(TimelineItems::aDashboardLosesACommunityTextPost));
        probes.put(Settings.HIDE_ASKS, Collections.singletonList(TimelineItems::aDashboardLosesAnAsk));
        // A page with a post holding the saved word comes back without it. The word is saved here,
        // with the context and unpaused; paused, the list answers empty like a switch answers off.
        TextSettings.HIDDEN_WORDS.save(TimelineItems.PROBE_WORD);
        probes.put(Settings.HIDE_POSTS_WITH_WORDS, Collections.singletonList(() -> withSwitch(
                Settings.WORDS_CURRENT_TEXT, TimelineItems::aPageLosesItsPostWithAHiddenWord)));
        // A tag's chip takes a long press.
        probes.put(Settings.TAG_PRESS_TO_HIDE, Collections.singletonList(() -> withSwitch(Settings.HIDE_POSTS_WITH_WORDS,
                () -> withSwitch(Settings.WORDS_TAGS, () -> {
                    android.widget.TextView chip = new android.widget.TextView(context);
                    chip.setText("#cats");
                    TagPress.bind(chip, "cats");
                    return chip.isLongClickable();
                }))));
        // A page with a post Tumblr covers for a filtered tag comes back without it.
        probes.put(Settings.HIDE_FILTERED_POSTS, Collections.singletonList(TimelineItems::aPageLosesItsFilteredPost));
        // The cover over a filtered post gets a list of the post's tags, while Hide filtered posts
        // leaves those posts in the feed.
        probes.put(Settings.SHOW_FILTERED_POST_TAGS, Collections.singletonList(() -> withoutSwitch(Settings.HIDE_FILTERED_POSTS,
                () -> FilteredCoverTags.line(Collections.singletonList("art"), "art, cats") != null)));
        // A theme on the Dark palette gets the patch's background style, and the design system's
        // page gray comes back as the style's color.
        probes.put(Settings.DARK_BACKGROUND, Arrays.asList(
                DarkBackgroundForTests::paintsATheme, DarkBackgroundForTests::paintsTheDesignColors));
        probes.put(Settings.DARK_BACKGROUND_WALLPAPER, Collections.singletonList(DarkBackgroundForTests::choosesTheWallpaper));
        // A blog whose owner shows a header picture is laid out without it.
        probes.put(Settings.HIDE_BLOG_HEADER_IMAGES, Collections.singletonList(() -> !BlogHeaderImages.shown(1)));
        // The Explore tab's button goes when the bar is built.
        probes.put(Settings.HIDE_EXPLORE_TAB, Arrays.asList(BottomBarTabsForTests::hidesTheExploreTab,
                () -> !SideMenu.explore(new ArrayList<>(), "Explore")));
        // The Notifications tab's button goes when the bar is built, and the side menu's Activity row with it.
        probes.put(Settings.HIDE_NOTIFICATIONS_TAB, Arrays.asList(BottomBarTabsForTests::hidesTheNotificationsTab,
                () -> !SideMenu.activity(new ArrayList<>(), "Activity")));
        // The tab list puts the saved first tab first. The order is saved here like the words above;
        // paused, it answers empty and Tumblr's order stays.
        TextSettings.TAB_ORDER.save(BottomBarTabsForTests.PROBE_ORDER);
        probes.put(Settings.REORDER_TABS, Collections.singletonList(BottomBarTabsForTests::reordersTheTabs));
        probes.put(Settings.START_TAB, Collections.singletonList(BottomBarTabsForTests::startsOnTheChosenTab));
        // Firebase's sign-up for push notifications names Tumblr's own certificate.
        probes.put(Settings.FIX_PUSH_NOTIFICATIONS, Collections.singletonList(PushNotificationsTest::fixesACertificate));
        BooleanSetting[] notifications = {Settings.HIDE_NOTIFICATION_LIKES, Settings.HIDE_NOTIFICATION_REBLOGS,
                Settings.HIDE_NOTIFICATION_REPLIES, Settings.HIDE_NOTIFICATION_FOLLOWS,
                Settings.HIDE_NOTIFICATION_MENTIONS, Settings.HIDE_NOTIFICATION_ASKS, Settings.HIDE_NOTIFICATION_BOOPS};
        String[] types = {"Like", "Reblog", "Reply", "Follower", "NoteMention", "Ask", "Boop"};
        for (int i = 0; i < notifications.length; i++) {
            String type = types[i];
            probes.put(notifications[i], Collections.singletonList(() -> ActivityNotifications.filter(
                    Collections.singletonList((HushActivityNotification) () -> type)).isEmpty()));
        }
        probes.put(Settings.ACTIVITY_FROM_MUTUALS, Arrays.asList(ActivityNotificationsTest::hidesAStranger,
                ActivityNotificationsTest::asksForSingleItems, () -> !ActivityNotifications.label("All Activity").equals("All Activity")));
        probes.put(Settings.HIDE_MUTED_ACTIVITY, Collections.singletonList(ActivityNotificationsTest::hidesAMutedPost));
        probes.put(Settings.SHOW_POST_TIMESTAMPS, Collections.singletonList(() -> PostTimestamps.show(false)));
        probes.put(Settings.SHOW_IMAGE_DESCRIPTIONS, Arrays.asList(() -> caption(context, false), () -> caption(context, true)));
        // A long press on a video's controls opens the link menu instead of reaching Tumblr's listener.
        probes.put(Settings.SHARE_VIDEO_LINKS, Collections.singletonList(() -> videoLinkMenu(context)));
        probes.put(Settings.SAVE_ALL_PHOTOS, Collections.singletonList(PhotoPressForTests::theMenuOffersThemAll));
        probes.put(Settings.SAVE_NAMES_BY_POST, Collections.singletonList(PhotoPressForTests::namesPhotosAfterThePost));
        probes.put(Settings.QUICK_TAGS, Collections.singletonList(QuickTagsForTests::theSetsAreOffered));
        // Answering a named blog's ask, its name joins the row.
        probes.put(Settings.QUICK_TAGS_ASKER, Collections.singletonList(() -> withSwitch(Settings.QUICK_TAGS, QuickTagsForTests::theAskerIsOffered)));
        // A tall video opened full screen is fitted whole instead of filling the screen's height.
        probes.put(Settings.FIT_FULL_SCREEN_VIDEOS, Collections.singletonList(() -> !VideoFit.fillsHeight(true)));
        // A post opened full screen from a blog's posts goes on into that blog's page.
        probes.put(Settings.FULL_SCREEN_STAYS_ON_BLOG, Collections.singletonList(BlogViewerForTests::keptOnTheBlog));
        // A Tumblr screen starts with its text at the picked size.
        probes.put(Settings.TEXT_SIZE, Collections.singletonList(TextSizeForTests::aStartScales));
        // The post editor's image limit is the website's 30.
        probes.put(Settings.MORE_IMAGES_PER_POST, Collections.singletonList(() -> MoreImages.imageBlocks(10) != 10));
        // An author's Keep reading cut and Tumblr's height cut both come off.
        probes.put(Settings.UNFOLD_LONG_TEXT, Arrays.asList(() -> !LongText.authorCut(true), () -> LongText.opened(false)));
        // A long press on a word in a post's paragraph selects it.
        probes.put(Settings.SELECT_POST_TEXT, Collections.singletonList(SelectableTextForTests::aLongPressSelects));
        // A post's notes are told not to focus their reply box.
        probes.put(Settings.NO_REPLY_KEYBOARD, Collections.singletonList(() -> !ReplyKeyboard.focus(1)));
        // Tumblr's flag that opens every post's replies on its default sort answers off.
        probes.put(Settings.REMEMBER_COMMENT_SORT, Collections.singletonList(
                () -> !FeatureSwitches.isEnabled(FeatureSwitchesTest.flag("NON_STICKY_COMMENT_SORT"), true)));
        // A tap on the name a post was reblogged from opens that reblog, not the blog.
        probes.put(Settings.OPEN_EXACT_REBLOG, Collections.singletonList(TimelineItems::aReblogNameOpensTheReblog));
        // A new Following list goes looking for the post that was at its top.
        probes.put(Settings.RESTORE_DASHBOARD_PLACE, Collections.singletonList(TimelineItems::aFollowingListSeeksItsPlace));
        // For you is left out of the dashboard's row of tabs.
        probes.put(Settings.HIDE_FOR_YOU_TAB, Collections.singletonList(() -> DashboardTabs.hidden(new Object() {
            @Override public String toString() {
                return "Tab(id=stuff_for_you, title=For you, description=null, isHidden=false, isMoveable=false, "
                        + "isHideable=false, timelineUri=/v2/tabs/for_you, searchTimelineUri=null, loggingId=stuff_for_you, "
                        + "isNew=false, lab=null, isSponsored=false, isPinnable=false)";
            }
        }, 0)));
        // The dashboard's row of tabs is hidden as its view is made, and the method that shows the
        // button that edits the tabs returns before it does.
        probes.put(Settings.HIDE_DASHBOARD_TAB_ROW, Arrays.asList(DashboardTabRow::skipEditButton, () -> {
            View tabs = new View(org.robolectric.RuntimeEnvironment.getApplication());
            DashboardTabRow.hideRow(tabs);
            return tabs.getVisibility() == View.GONE;
        }));
        // A related tag grows to fit its text, a blog's search box gets a shade behind what's typed,
        // a count under a post gets an auto size that keeps it on one line, and a row of tabs whose
        // names don't fit gets taller.
        probes.put(Settings.FIX_HARD_TO_READ_TEXT, Arrays.asList(
                () -> ReadableText.relatedTagHeight(new android.widget.TextView(context), 47) != 47,
                () -> ReadableText.blogSearchBox(new android.graphics.drawable.GradientDrawable(), 0xFFFFFFFF, 0x33FFFFFF)
                        != 0x33FFFFFF,
                PausedHooksTest::countFitted,
                () -> ReadableTextTest.tabRowGrows(context)));
        // A paragraph in a font its author picked is drawn in Tumblr's own.
        probes.put(Settings.PLAIN_POST_TEXT, Collections.singletonList(PausedHooksTest::postTextIsPlain));
        // A Y/N in a paragraph shows as the name set.
        probes.put(Settings.FILL_READER_NAME, Collections.singletonList(PausedHooksTest::readerNameFilled));
        // Explore's search bar turns dark and loses its label, and a blog's Follow button turns dark.
        probes.put(Settings.DARK_SEARCH_BAR, Collections.singletonList(() -> searchBar(context, false)));
        probes.put(Settings.HIDE_SEARCH_BAR_LABEL, Collections.singletonList(() -> searchBar(context, true)));
        probes.put(Settings.DARK_BLOG_FOLLOW_BUTTON, Collections.singletonList(() -> followButton(context)));
        // A tap on a stopped feed video starts it where it sits.
        probes.put(Settings.TAP_TO_PLAY_FEED_VIDEOS, Collections.singletonList(() -> FeedVideoTap.onTap(new HushFeedVideo() {
            @Override public int hushPlayInPlace() { return 1; }
            @Override public void hushPausePlayback() { }
        }) != 0));
        // Tumblr's 640 pick of an image becomes its listed 1280 copy, and a feed GIF swaps to its still poster.
        probes.put(Settings.SHARPER_IMAGES, Collections.singletonList(PausedHooksTest::sharperPick));
        probes.put(Settings.PAUSE_FEED_GIFS, Collections.singletonList(PausedHooksTest::pauseFeedGifPick));
        // A long post keeps its first rows above Tumblr's Read more row, and a long trail entry gets a cut.
        probes.put(Settings.COLLAPSE_LONG_POSTS, Arrays.asList(() -> LongPosts.post(new Object(), true, longRows()) != null,
                PausedHooksTest::trailCut));
        probes.put(Settings.MUTE_ROOT_POSTS, Collections.singletonList(() -> mutedRoot(context)));
        probes.put(Settings.REVEAL_ALLOWED_MATURE_CONTENT, Collections.singletonList(PausedHooksTest::matureCover));
        probes.put(Settings.SHOW_MUTUAL_MARKERS, Collections.singletonList(() -> mutualMarker(context)));
        return probes;
    }

    private static List<BooleanSetting> dependentSwitches() {
        return Arrays.asList(Settings.KEEP_BLAZE_POSTS, Settings.KEEP_TAGGED_REBLOGS, Settings.KEEP_REBLOGS_WITH_CONTENT,
                Settings.KEEP_COMMUNITY_REBLOGS, Settings.WORDS_CURRENT_TEXT,
                Settings.WORDS_REBLOG_TRAIL, Settings.WORDS_TAGS, Settings.WORDS_SUMMARY);
    }

    private static Set<BooleanSetting> probedSwitches(Map<BooleanSetting, List<Probe>> probes) {
        Set<BooleanSetting> covered = new HashSet<>(probes.keySet());
        covered.addAll(dependentSwitches());
        // An option of Collapse long posts, which changes nothing alone. Its parent, both outcomes and
        // the pause are held in LongPostsTest (withDontCountPhotosAPostIsCutForItsTextAlone).
        covered.add(Settings.LONG_POSTS_SKIP_PHOTOS);
        return covered;
    }

    private static boolean withSwitch(BooleanSetting dependency, Probe probe) {
        boolean saved = dependency.savedValue();
        dependency.save(true);
        try { return probe.changedTumblr(); }
        finally { dependency.save(saved); }
    }

    private static boolean withoutSwitch(BooleanSetting overrider, Probe probe) {
        boolean saved = overrider.savedValue();
        if (saved) overrider.save(false);
        try { return probe.changedTumblr(); }
        finally { if (saved) overrider.save(true); }
    }

    private static boolean caption(Context context, boolean gallery) {
        LinearLayout parent = new LinearLayout(context);
        parent.setOrientation(LinearLayout.VERTICAL);
        FrameLayout frame = new FrameLayout(context);
        parent.addView(frame);
        HushImageContainer holder = () -> frame;
        HushImageDescription description = () -> "A red balloon over a lake";
        if (gallery) AltTextCaptions.gallery(holder, description); else AltTextCaptions.photo(holder, description);
        return parent.getChildCount() == 2;
    }

    private static boolean replyDescriptionCleared(Context context) {
        View replies = new View(context);
        replies.setContentDescription("5 replies");
        PostFooter.commentRepliesDescription(replies);
        return replies.getContentDescription() == null;
    }

    private static boolean videoLinkMenu(Context context) {
        FrameLayout container = new FrameLayout(context);
        View controls = new View(context);
        container.addView(controls);
        VideoLinks.bind(container, "https://va.media.tumblr.com/tumblr_probe.mp4");
        return VideoLinks.press(pressed -> false).onLongClick(controls);
    }

    /** A fresh count each time, so what the ring keeps from one probe never answers another. */
    private static boolean countFitted() {
        String count = new String(new char[] {'1', '2', ',', '3', '4', '5'});
        ReadableText.engagementCount(count);
        Object sizes = new Object() {
            @SuppressWarnings("unused")
            public Object a(long min, long max, long step) {
                return max;
            }
        };
        return ReadableText.countAutoSize(count, sizes, (1L << 32) | Float.floatToRawIntBits(14f)) != null;
    }

    private enum PostFont { FAIRWATER, FAVORIT }

    private static boolean postTextIsPlain() {
        return PlainPostText.font(PostFont.FAIRWATER, PostFont.FAIRWATER) == PostFont.FAVORIT;
    }

    private static boolean readerNameFilled() {
        TextSettings.READER_NAME.save("Sam");
        try {
            android.text.Spannable.Factory made = ReaderName.factory(android.text.Spannable.Factory.getInstance(),
                    new TextBlock("Y/N waved."));
            return made != null && made.newSpannable("Y/N waved.").toString().startsWith("Sam");
        } finally {
            TextSettings.READER_NAME.resetToDefault();
        }
    }

    private static boolean sharperPick() {
        HushPhotoSize picked = photoSize(640, 960);
        return SharperImages.pick(Arrays.asList(photoSize(1280, 1920), picked), picked, 640) != picked;
    }

    private static boolean pauseFeedGifPick() {
        HushPhotoSize picked = new HushPhotoSize() {
            @Override public String getUrl() { return "https://64.media.tumblr.com/abc/s400x300/anim.gif"; }
            @Override public int getWidth() { return 400; }
            @Override public int getHeight() { return 300; }
        };
        return SharperImages.pick(Arrays.asList(photoSize(400, 300), picked), picked, 400) != picked;
    }

    /** Twenty paragraphs of about five lines each, a post of a couple of screens. */
    private static List<Object> longRows() {
        List<Object> rows = new ArrayList<>();
        String paragraph = String.join("", Collections.nCopies(40, "words "));
        for (int i = 0; i < 20; i++) rows.add((HushBlockRow) () -> Collections.singletonList(new TextBlock(paragraph)));
        return rows;
    }

    /**
     * A trail entry its author didn't cut, of twenty different paragraphs, so each block is found in
     * its own row the way Tumblr looks for the cut.
     */
    private static boolean trailCut() {
        List<Object> rows = new ArrayList<>();
        List<Object> blocks = new ArrayList<>();
        String paragraph = String.join("", Collections.nCopies(40, "words "));
        for (int i = 0; i < 20; i++) {
            TextBlock block = new TextBlock(paragraph + i);
            blocks.add(block);
            rows.add((HushBlockRow) () -> Collections.singletonList(block));
        }
        return LongPosts.trail(null, null, rows, blocks) != null;
    }

    private static HushPhotoSize photoSize(int width, int height) {
        return new HushPhotoSize() {
            @Override public String getUrl() { return "https://64.media.tumblr.com/probe/s" + width + "x" + height + "/probe.jpg"; }
            @Override public int getWidth() { return width; }
            @Override public int getHeight() { return height; }
        };
    }

    private static boolean mutedRoot(Context context) {
        File document = null;
        try {
            MatureAccountsForTests.reset();
            document = File.createTempFile("paused-mutes-", ".json", context.getCacheDir());
            StringBuilder key = new StringBuilder();
            for (byte value : MessageDigest.getInstance("SHA-256").digest("pause-probe-account".getBytes(StandardCharsets.UTF_8)))
                key.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
            Files.write(document.toPath(), ("{\"version\":1,\"accounts\":[{\"account\":\"" + key
                    + "\",\"roots\":[\"123\"]}]}").getBytes(StandardCharsets.UTF_8));
            testField(RootPostMutes.class, "fileForTests", document);
            testField(RootPostMutes.class, "workerForTests", (Consumer<Runnable>) Runnable::run);
            MatureAccountsForTests.commit(new ProbeAccount(null));
            return RootPostMutes.shouldHide((HushRootPost) () -> "123");
        } catch (Exception unavailable) { throw new AssertionError(unavailable); }
        finally {
            MatureAccountsForTests.restore();
            testField(RootPostMutes.class, "fileForTests", null);
            if (document != null) assertTrue(document.delete());
        }
    }

    private static boolean matureCover() {
        resetHook(AllowedMatureContent.class);
        MatureAccountsForTests.reset();
        try {
            testField(AllowedMatureContent.class, "workerForTests", (Consumer<Runnable>) Runnable::run);
            HushAgeVerification gate = () -> false;
            AllowedMatureContent.ageGateParsed(gate, 0);
            MatureAccountsForTests.commit(new ProbeAccount(gate));
            int[] requests = {0};
            AllowedMatureContent.service((HushMatureService) token -> {
                requests[0]++;
                HushMaturePermission permission = new HushMaturePermission() {
                    @Override public Boolean hushShowMatureContent() { return true; }
                    @Override public Boolean hushCanEditMatureContent() { return true; }
                };
                AllowedMatureContent.permissionParsed(permission, 0);
                AllowedMatureContent.received(token, new HushMatureResponse() {
                    @Override public Object hushResponse() { return permission; }
                    @Override public int hushStatus() { return 200; }
                });
            });
            AllowedMatureContent.cover(true);
            boolean changed = !AllowedMatureContent.cover(true);
            if (requests[0] != 0) { assertEquals(1, requests[0]); assertTrue(changed); }
            return changed || requests[0] != 0;
        } finally { resetHook(AllowedMatureContent.class); MatureAccountsForTests.restore(); }
    }

    private static boolean mutualMarker(Context context) {
        resetHook(MutualMarkers.class);
        MatureAccountsForTests.reset();
        try {
            MatureAccountsForTests.commit(new ProbeAccount(null));
            testField(MutualMarkers.class, "workerForTests", (Consumer<Runnable>) Runnable::run);
            ProbeBlog friend = new ProbeBlog("friend", false);
            HushMutualFollower follower = new HushMutualFollower() {
                @Override public boolean hushMutualFollowing() { return true; }
                @Override public Object hushMutualFollowerBlog() { return friend; }
            };
            HushMutualPage page = new HushMutualPage() {
                @Override public List<?> hushMutualUsers() { return Collections.singletonList(follower); }
                @Override public Object hushMutualPagination() { return null; }
                @Override public Object hushMutualLinks() { return null; }
            };
            int[] requests = {0};
            HushMutualSource source = new HushMutualSource() {
                @Override public Object first(String host) { assertEquals("primary.tumblr.com", host); requests[0]++; return this; }
                @Override public Object next(String link) { throw new AssertionError("one page has no next link"); }
                @Override public Object execute(Object call, long timeout) {
                    return new HushMutualResponse() {
                        @Override public Object hushMutualResponse() { return page; }
                        @Override public int hushMutualStatus() { return 200; }
                    };
                }
                @Override public void cancel(Object call) {}
            };
            testCall(MutualMarkers.class, "sourceForTests", new Class<?>[]{HushMutualSource.class}, source);
            TextView name = new TextView(context);
            name.setText("friend");
            MutualMarkers.bind(name, friend, "friend");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            boolean changed = !"friend".contentEquals(name.getText());
            if (requests[0] != 0) { assertEquals(1, requests[0]); assertTrue(changed); }
            return changed || requests[0] != 0;
        } finally { resetHook(MutualMarkers.class); MatureAccountsForTests.restore(); }
    }

    private static final class ProbeBlog implements HushPrimaryBlog {
        final String name;
        final boolean primary;
        ProbeBlog(String name, boolean primary) { this.name = name; this.primary = primary; }
        @Override public String hushMutualName() { return name; }
        @Override public String hushMutualUuid() { return name + "-uuid"; }
        @Override public boolean hushMutualPrimary() { return primary; }
    }

    private static final class ProbeAccount implements HushAccountIdentity, HushMatureAccount, HushMutualAccount {
        final Object gate;
        ProbeAccount(Object gate) { this.gate = gate; }
        @Override public String hushAccountId() { return "pause-probe-account"; }
        @Override public int hushAge() { return 25; }
        @Override public boolean hushCanModifySafeMode() { return true; }
        @Override public Object hushAgeVerification() { return gate; }
        @Override public List<?> hushMutualBlogs() { return Collections.singletonList(new ProbeBlog("primary", true)); }
    }

    // Reuse each hook's existing package-private seams without expanding the runtime API.
    private static void testField(Class<?> owner, String name, Object value) {
        try { Field field = owner.getDeclaredField(name); field.setAccessible(true); field.set(null, value); }
        catch (ReflectiveOperationException unavailable) { throw new AssertionError(unavailable); }
    }
    private static void testCall(Class<?> owner, String name, Class<?>[] parameters, Object... arguments) {
        try { Method method = owner.getDeclaredMethod(name, parameters); method.setAccessible(true); method.invoke(null, arguments); }
        catch (ReflectiveOperationException unavailable) { throw new AssertionError(unavailable); }
    }
    private static void resetHook(Class<?> owner) { testCall(owner, "resetForTests", new Class<?>[0]); }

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

    private static Set<BooleanSetting> familySwitches() {
        Set<BooleanSetting> switched = new HashSet<>();
        for (PatchFamily family : PatchFamily.values()) {
            switched.addAll(family.switches);
        }
        return switched;
    }

    /** Explore's search bar as its layout builds it, handed to the hook: whether the pill was tinted, or its label taken off. */
    private static boolean searchBar(Context context, boolean label) {
        android.widget.LinearLayout bar = new android.widget.LinearLayout(context);
        android.widget.TextView text = new android.widget.TextView(context);
        bar.addView(new android.widget.ImageView(context));
        bar.addView(text);
        DarkControls.exploreSearchBar(bar);
        return label ? text.getVisibility() == android.view.View.GONE : bar.getBackgroundTintList() != null;
    }

    /** A blog's Follow item with its button, handed to the hook: whether the button was tinted. */
    private static boolean followButton(Context context) {
        android.widget.Button button = new android.widget.Button(context);
        android.view.MenuItem item = new org.robolectric.fakes.RoboMenuItem(context);
        item.setActionView(button);
        DarkControls.blogFollowButton(item);
        return button.getBackgroundTintList() != null;
    }

    /** Adds a line to [wrong] for every probe that didn't answer [changes]. */
    private static void everyProbe(Map<BooleanSetting, List<Probe>> probes, boolean changes, String when,
                                   List<String> wrong) {
        for (Map.Entry<BooleanSetting, List<Probe>> entry : probes.entrySet()) {
            for (int i = 0; i < entry.getValue().size(); i++) {
                if (entry.getValue().get(i).changedTumblr() != changes) {
                    wrong.add(entry.getKey().key + ", probe " + i + ", " + when
                            + (changes ? ": left Tumblr alone" : ": still changed Tumblr"));
                }
            }
        }
    }

    /** Adds a line to [wrong] for every entry probe that didn't answer [changes]. */
    private static void everyEntryProbe(Map<BooleanSetting, Probe> probes, boolean changes, String when,
                                        List<String> wrong) {
        for (Map.Entry<BooleanSetting, Probe> entry : probes.entrySet()) {
            if (entry.getValue().changedTumblr() != changes) {
                wrong.add(entry.getKey().key + ", " + when + (changes ? ": left Tumblr alone" : ": still changed Tumblr"));
            }
        }
    }

    @Test
    @Config(sdk = {30, 37})
    public void everyHookASwitchRunsTakesTumblrsOwnPathWhilePaused() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<BooleanSetting, List<Probe>> probes = probes();
        assertEquals("every family's switch needs a probe here", familySwitches(), probedSwitches(probes));
        Map<BooleanSetting, Probe> entry = entryProbes();
        assertEquals("every switch of the settings entry needs a probe here",
                new HashSet<>(PatchFamily.ENTRY_SWITCHES), entry.keySet());

        // Every hook is asked every time, so one run names every hook that broke the promise.
        List<String> wrong = new ArrayList<>();
        everyProbe(probes, true, "running", wrong);
        everyEntryProbe(entry, true, "running", wrong);

        for (HushTumblrPause.Reason why : new HushTumblrPause.Reason[]{
                HushTumblrPause.Reason.SWITCH, HushTumblrPause.Reason.CRASH_LOOP,
                HushTumblrPause.Reason.MARKER_FILE}) {
            PauseForTests.pause(why);
            resetHook(FeatureSwitches.class);
            everyProbe(probes, false, "paused by " + why, wrong);
            everyEntryProbe(entry, false, "paused by " + why, wrong);
        }

        PauseForTests.resume();
        everyProbe(probes, true, "running again", wrong);
        everyEntryProbe(entry, true, "running again", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    /** With its switch off, each hook leaves Tumblr alone too, so a probe can't pass by luck. */
    @Test
    public void everyHookLeavesTumblrAloneWithItsSwitchOff() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(false);
        List<String> wrong = new ArrayList<>();
        everyProbe(probes(), false, "switched off", wrong);
        everyEntryProbe(entryProbes(), false, "switched off", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    @Test
    public void eachHookReadsItsOwnSwitchWhenEveryOtherSwitchIsOff() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(false);
        Map<BooleanSetting, List<Probe>> probes = probes();
        assertEquals("every family's switch needs a probe here", familySwitches(), probedSwitches(probes));
        List<String> wrong = new ArrayList<>();
        for (Map.Entry<BooleanSetting, List<Probe>> entry : probes.entrySet()) {
            entry.getKey().save(true);
            everyProbe(Collections.singletonMap(entry.getKey(), entry.getValue()), true, "its switch alone is on", wrong);
            entry.getKey().save(false);
        }
        assertEquals(Collections.emptyList(), wrong);
    }

    /** Options need their parent enabled; a retention option deliberately restores the native row. */
    @Test
    public void dependentOptionsNeedTheirParentAndRespectPauseAndStartup() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(false);
        PatchFamily.capabilitiesForTests = EnumSet.allOf(PatchFamily.Capability.class);
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        TextSettings.HIDDEN_WORDS.save(TimelineItems.PROBE_WORD);
        TextSettings.ALLOWED_WORDS.save("");
        for (BooleanSetting option : dependentSwitches()) {
            boolean retention = option == Settings.KEEP_TAGGED_REBLOGS || option == Settings.KEEP_REBLOGS_WITH_CONTENT
                    || option == Settings.KEEP_COMMUNITY_REBLOGS || option == Settings.KEEP_BLAZE_POSTS;
            BooleanSetting parent = option == Settings.KEEP_BLAZE_POSTS ? Settings.HIDE_ADS
                    : retention ? Settings.HIDE_REBLOGS : Settings.HIDE_POSTS_WITH_WORDS;
            List<?> page = Collections.singletonList(new TimelineObject(new OptionPost(option), false));
            parent.save(true);
            assertEquals(option.key + " off", retention ? Collections.emptyList() : page, TimelineFilter.filter(page));
            option.save(true);
            assertEquals(option.key + " on", retention ? page : Collections.emptyList(), TimelineFilter.filter(page));
            parent.save(false);
            assertSame(option.key + " cannot enable its parent", page, TimelineFilter.filter(page));
            parent.save(true);
            for (HushTumblrPause.Reason reason : HushTumblrPause.Reason.values()) {
                if (reason == HushTumblrPause.Reason.NONE) continue;
                PauseForTests.pause(reason);
                assertSame(option.key + " paused by " + reason, page, TimelineFilter.filter(page));
                assertTrue(option.key + " saved value", option.savedValue());
                PauseForTests.resume();
            }
            SettingsContextRule.withoutContext(() -> assertSame(page, TimelineFilter.filter(page)));
            SettingsContextRule.beforeThePauseIsDecided(() -> assertSame(page, TimelineFilter.filter(page)));
            assertEquals(option.key + " resumed", retention ? page : Collections.emptyList(), TimelineFilter.filter(page));
            option.save(false);
            parent.save(false);
        }
    }

    private static final class OptionPost implements Timelineable, HushPost, HushPaidPost, HushCommunityPost {
        final BooleanSetting option;
        OptionPost(BooleanSetting option) { this.option = option; }
        /** Keep Blaze posts' post is one paid for with Blaze, from a blog you don't follow. */
        @Override public String hushHeaderIcon() { return option == Settings.KEEP_BLAZE_POSTS ? "blaze" : null; }
        @Override public boolean hushFollowed() { return false; }
        @Override public boolean hushCanEdit() { return false; }
        @Override public boolean hushPaidContextKnown() { return true; }
        @Override public Object hushCommunity() { return option == Settings.KEEP_COMMUNITY_REBLOGS ? this : null; }
        @Override public String getId() { return "pause-option"; }
        @Override public TimelineObjectType getTimelineObjectType() { return TimelineObjectType.POST; }
        @Override public List<?> hushContent() {
            return option == Settings.WORDS_CURRENT_TEXT ? Collections.singletonList(new TextBlock(TimelineItems.PROBE_WORD))
                    : option == Settings.KEEP_REBLOGS_WITH_CONTENT ? Collections.singletonList(new TextBlock("added"))
                    : Collections.emptyList();
        }
        @Override public List<?> hushTrail() {
            return option == Settings.WORDS_REBLOG_TRAIL ? Collections.singletonList((HushTrail) () ->
                    Collections.singletonList(new TextBlock(TimelineItems.PROBE_WORD))) : Collections.emptyList();
        }
        @Override public List<?> hushTags() {
            return option == Settings.WORDS_TAGS ? Collections.singletonList(TimelineItems.PROBE_WORD)
                    : option == Settings.KEEP_TAGGED_REBLOGS ? Collections.singletonList("personal") : Collections.emptyList();
        }
        @Override public String hushSummary() { return option == Settings.WORDS_SUMMARY ? TimelineItems.PROBE_WORD : null; }
        @Override public String hushRebloggedFrom() {
            return option == Settings.KEEP_TAGGED_REBLOGS || option == Settings.KEEP_REBLOGS_WITH_CONTENT
                    || option == Settings.KEEP_COMMUNITY_REBLOGS ? "100" : null;
        }
        @Override public String hushBlogName() { return null; }
    }

    /**
     * Tumblr can call a hook before its application's onCreate hands HushTumblr the context,
     * from a thread it starts early, and again while setContext is still deciding whether this
     * start runs paused. Until both are done, every hook takes Tumblr's own path whatever is
     * saved (see Utils.settingsReady). This JVM's Setting class loaded with a context, so a hook
     * that reads its switch anyway answers on here and is named.
     */
    @Test
    public void untilTheSettingsAreReadyEveryHookTakesTumblrsOwnPath() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<BooleanSetting, List<Probe>> probes = probes();
        assertEquals("every family's switch needs a probe here", familySwitches(), probedSwitches(probes));
        Map<BooleanSetting, Probe> entry = entryProbes();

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
    @Config(sdk = {30, 37})
    public void pausedEverySwitchAnswersOffAndKeepsWhatWasSaved() {
        List<BooleanSetting> switches = settingsSwitches();
        assertFalse("found no switches to check", switches.isEmpty());
        for (BooleanSetting setting : switches) setting.save(true);

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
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
            for (HushTumblrPause.Reason why : HushTumblrPause.Reason.values()) {
                if (why == HushTumblrPause.Reason.NONE) continue;
                PauseForTests.pause(why);
                assertTrue("Debug logging answered off while paused by " + why, BaseSettings.DEBUG.get());
            }
        } finally {
            BaseSettings.DEBUG.resetToDefault();
        }
    }
}
