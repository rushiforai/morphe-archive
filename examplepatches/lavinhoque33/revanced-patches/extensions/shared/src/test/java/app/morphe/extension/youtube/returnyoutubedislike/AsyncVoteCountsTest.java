/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-20.
 * Modified by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.returnyoutubedislike;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import com.google.protobuf.ByteString;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.LooperMode;
import org.robolectric.util.ReflectionHelpers;

import java.lang.ref.Reference;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.patches.LithoRelayoutPatch;
import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.returnyoutubedislike.ReturnYouTubeDislike.Vote;
import app.morphe.extension.shared.returnyoutubedislike.requests.RYDVoteData;
import app.morphe.extension.shared.returnyoutubedislike.requests.ReturnYouTubeDislikeApi;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.*;
import app.morphe.extension.youtube.patches.feed.FeedEngagementCountsPatch;
import app.morphe.extension.youtube.patches.feed.FeedEngagementCountsPatch.FeedCountsPosition;
import app.morphe.extension.youtube.patches.feed.FeedElementViewCounts;
import app.morphe.extension.youtube.patches.feed.FeedViewCountPatch;
import app.morphe.extension.youtube.patches.feed.NativeFeedMetadata;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueuePatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.patches.utils.ReturnYouTubeDislikePatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.VideoInformation;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, shadows = AsyncVoteCountsTest.PatchedFeedRatings.class,
        instrumentedPackages = "app.morphe.extension.youtube.returnyoutubedislike.AsyncVoteCountsTest")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
public class AsyncVoteCountsTest {
    @Implements(value = FeedEngagementCountsPatch.class, isInAndroidSdk = false)
    public static class PatchedFeedRatings {
        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }
    }

    @Implements(value = FeedViewCountPatch.class, isInAndroidSdk = false)
    public static class PatchedViewCounts {
        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }
    }

    @Implements(value = ReturnYouTubeDislikeApi.class, isInAndroidSdk = false)
    public static class OfflineVotes {
        @Implementation
        protected static RYDVoteData fetchVotes(String videoId) {
            return null;
        }
    }

    private static final int ACCESSIBILITY_TAG = 0x7f020011;
    private static final String WATCH_PATH = "video_action_bar.segmented_like_dislike_button.like_count";
    private static final String VIEW_COUNT_PATH = "video_description.rolling_view_count";
    private static final int STOCK_COLOR = 0xff123456;
    private static final String DURATION_TEXT = "12:34";
    // Feed card fixtures are laid out in pixels, at the 1x density of the tests, on a card that is 360 wide.
    private static final Rect FULL_THUMBNAIL = new Rect(0, 0, 360, 203);
    private static final Rect FULL_DURATION = new Rect(312, 175, 352, 195);
    private static final Rect INSET_THUMBNAIL = new Rect(12, 12, 348, 201);
    private static final Rect INSET_DURATION = new Rect(296, 173, 340, 193);

    private ActivityController<Activity> activity;
    private FrameLayout root;
    private boolean useActivityResources;

    @Before
    @SuppressWarnings("deprecation")
    public void start() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        shadowOf(app.getPackageManager()).installPackage(info);
        var resources = app.getResources();
        var indexed = new Resources(resources.getAssets(), resources.getDisplayMetrics(), resources.getConfiguration()) {
            @Override
            public int getIdentifier(String name, String type, String pkg) {
                return "id".equals(type) && "elements_accessibility_view_tag_id".equals(name)
                        ? ACCESSIBILITY_TAG : super.getIdentifier(name, type, pkg);
            }
        };
        Utils.setContext(new ContextWrapper(app) {
            @Override
            public Resources getResources() {
                return indexed;
            }
        });
        useActivityResources = ResourceUtils.useActivityContextIfAvailable;
        ResourceUtils.useActivityContextIfAvailable = false;
        Settings.RYD_ENABLED.save(true);
        Settings.RYD_ESTIMATED_LIKE.save(true);
        Settings.RYD_COMPACT_LAYOUT.save(true);
        Settings.RYD_DISLIKE_PERCENTAGE.save(false);
        Settings.RYD_MORPHE_DISLIKE_PILL.save(false);
        Settings.DISABLE_LAYOUT_UPDATES.save(false);
        Settings.RYD_FEED_LIKE_COUNT.save(true);
        Settings.RYD_FEED_LIKE_RATIO.save(true);

        activity = Robolectric.buildActivity(Activity.class).setup().visible();
        Utils.setActivity(activity.get());
        root = new FrameLayout(activity.get());
        activity.get().setContentView(root);
        measureWindow();
        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
    }

    @After
    public void stop() throws Exception {
        field(FeedEngagementCountsPatch.class, "configuredPosition").set(null, FeedCountsPosition.ABOVE_DURATION);
        ReturnYouTubeDislikePatch.onRYDStatusChange();
        PlayerType.setFromString("NONE");
        field(VideoInformation.class, "videoId").set(null, "");
        Utils.setActivity(null);
        activity.close();
        // Let the coalesced Litho task clear its pending flag before Robolectric resets the looper.
        publish();
        ResourceUtils.useActivityContextIfAvailable = useActivityResources;
    }

    @Test
    public void slowRequestUpdatesMountedSegmentedAndRollingTextAndAppliesLocalVote() throws Exception {
        Request request = request("A", 41, 7);
        startWatch("A");
        VoteRow row = mountWatchText();
        assertEquals("41", row.rolling.getText().toString());
        assertEquals("41", row.drawable.text.toString());
        assertEquals(STOCK_COLOR, foreground(row.drawable.text));
        assertEquals("41", ReturnYouTubeDislikePatch.rollingNumberTextForMeasure(row.modelText));

        request.data.setUserVote(Vote.DISLIKE);
        publish();
        assertEquals("41", row.rolling.getText().toString());
        assertEquals("41", row.drawable.text.toString());
        assertEquals(0, row.segmented.relayouts);
        Layout stockLayout = row.drawable.layout;
        assertSame(stockLayout, ReturnYouTubeDislikePatch.reuseSegmentedCountLayout(stockLayout, row.drawable.text));
        assertSame(stockLayout, ReturnYouTubeDislikePatch.reuseSegmentedCountLayout(stockLayout, "unrelated text"));

        request.complete();
        publish();
        assertEquals(8, request.data.getFetchedVotes().getDislikeCount());
        assertDislikes(row, 8);
        assertNull(ReturnYouTubeDislikePatch.reuseSegmentedCountLayout(stockLayout, row.drawable.text));
        assertTrue(row.drawable.layout.getLineWidth(0) > stockLayout.getLineWidth(0));
        assertSame(row.drawable.layout,
                ReturnYouTubeDislikePatch.reuseSegmentedCountLayout(row.drawable.layout, row.drawable.text));
        assertEquals(STOCK_COLOR, foreground(row.drawable.text));
        assertEquals(row.rolling.getText().toString(),
                ReturnYouTubeDislikePatch.rollingNumberTextForMeasure(row.modelText));
        assertEquals(1, row.segmented.relayouts);
        assertEquals(1, row.rollingParent.relayouts);

        request.data.setUserVote(Vote.LIKE_REMOVE);
        publish();
        assertDislikes(row, 7);
    }

    @Test
    public void failedFetchKeepsStockTextAndSeparateLikeWhileCachedSuccessBindsImmediately() throws Exception {
        Request failure = request("A", 0, -1);
        addSeparateButtons("Liked by 42 people");
        startWatch("A");
        VoteRow row = mountWatchText();
        TextView like = actionLabel(true);
        TextView dislike = actionLabel(false);
        assertNotNull(like.getParent());
        assertEquals("41", like.getText().toString());
        assertEquals(View.GONE, dislike.getVisibility());

        failure.complete();
        publish();
        assertEquals("41", row.drawable.text.toString());
        assertEquals("41", row.rolling.getText().toString());
        assertEquals(STOCK_COLOR, foreground(row.drawable.text));
        assertEquals("41", like.getText().toString());
        assertEquals(View.GONE, dislike.getVisibility());
        assertEquals(0, row.segmented.relayouts);

        root.removeAllViews();
        addSeparateButtons("Liked by 84 people");
        Request cached = request("B", 83, 17);
        cached.complete();
        startWatch("B");
        assertEquals("83", actionLabel(true).getText().toString());
        assertEquals("17", actionLabel(false).getText().toString());
        assertEquals(View.VISIBLE, actionLabel(false).getVisibility());
        VoteRow cachedRow = mountWatchText();
        assertDislikes(cachedRow, 17);
    }

    @Test
    public void separateDislikeLabelPublishesToMountedAnchorWithoutPreDrawOrRebind() throws Exception {
        Request request = request("A", 41, 7);
        FrameLayout anchors = addSeparateButtons("Liked by 42 people");
        startWatch("A");
        TextView sameLabel = actionLabel(false);
        assertEquals(View.GONE, sameLabel.getVisibility());

        request.complete();
        publish();
        assertSame(sameLabel, actionLabel(false));
        assertEquals("7", sameLabel.getText().toString());
        assertEquals(View.VISIBLE, sameLabel.getVisibility());

        root.removeView(anchors);
        assertNull(field(ReturnYouTubeDislikePatch.class, "regularActionButtonCountPositionListener").get(null));
        assertNull(sameLabel.getParent());
    }

    @Test
    public void separateRowReusedAcrossAtoBtoARequiresNewNativeBinding() throws Exception {
        FrameLayout anchors = addSeparateButtons("Liked by 42 people");
        Request oldA = request("A", 41, 71);
        startWatch("A");
        Request b = request("B", 41, 72);
        startWatch("B");
        Request currentA = request("A", 84, 73);
        startWatch("A");
        oldA.complete();
        b.complete();
        currentA.complete();
        publish();
        assertNull(actionLabel(false));

        anchors.getChildAt(0).setContentDescription("Liked by 85 people");
        ReturnYouTubeDislikePatch.onLazilyConvertedElementLoaded(List.of(), "video_action_bar.watch");
        assertEquals("84", actionLabel(true).getText().toString());
        assertEquals("73", actionLabel(false).getText().toString());
    }

    @Test
    public void retiredWatchGenerationsAndDetachedRollingTextNeverConsumeOldResults() throws Exception {
        Request firstA = request("A", 41, 71);
        startWatch("A");
        VoteRow retired = mountWatchText();
        retired.rollingParent.removeView(retired.rolling);
        retired.drawable.setCallback(null);

        Request b = request("B", 41, 72);
        startWatch("B");
        Request nextA = request("A", 41, 73); // The old in-flight cache entry was replaced.
        startWatch("A");
        VoteRow current = mountWatchText();
        TextView unrelated = new TextView(activity.get());
        current.rollingParent.addView(unrelated);
        String sameText = new String("41");
        assertSame(sameText, ReturnYouTubeDislikePatch.onRollingNumberLoaded(VIEW_COUNT_PATH, sameText));
        ReturnYouTubeDislikePatch.bindRollingNumber(unrelated, sameText);

        b.complete();
        firstA.complete();
        publish();
        assertEquals("41", current.rolling.getText().toString());
        assertEquals("41", current.drawable.text.toString());
        assertEquals("41", retired.rolling.getText().toString());
        assertEquals(0, retired.segmented.relayouts);
        assertEquals(0, listenerCount(firstA.data));
        assertEquals(0, listenerCount(b.data));

        current.rollingParent.removeView(current.rolling);
        nextA.complete();
        publish();
        assertSegmentedDislikes(current, 73);
        assertEquals("41", current.rolling.getText().toString());
        assertEquals("41", unrelated.getText().toString());
        current.rollingParent.addView(current.rolling);
        assertDislikes(current, 73);
    }

    @Test
    // The patch reads subtitle visibility once at startup. Give each mode its own app class loader.
    @Config(shadows = {PatchedViewCounts.class, OfflineVotes.class}, instrumentedPackages = "feed.views.hidden")
    public void watchRecommendationsWithIdenticalTitlesKeepTheirOwnRatingsWithoutSubtitleCounts() throws Exception {
        assertRecycledRecommendation(true);
    }

    @Test
    @Config(shadows = {PatchedViewCounts.class, OfflineVotes.class}, instrumentedPackages = "feed.views.shown")
    public void visibleOldViewCountCannotOverrideTheNextCardsMetadata() throws Exception {
        assertRecycledRecommendation(false);
    }

    private void assertRecycledRecommendation(boolean hideViews) throws Exception {
        Settings.FEED_VIEW_COUNT.save(true);
        Settings.HIDE_FEED_SUBTITLE_VIEWS.save(hideViews);
        String first = "AbCd-_01234";
        String second = "Zyxwv987654";
        var slow = request(first, 11, 0);
        var fast = request(second, 80, 20);
        Card card = card(FULL_THUMBNAIL, FULL_DURATION);
        Card inset = new Card(activity.get());
        mount(card, inset, new Rect(68, 10, 292, 136));
        mount(card, new TextHost(activity.get(), "Same title"), new Rect(8, 206, 192, 232));

        inset.setContentDescription(recommendationLabel(first, false, "", "123K views"));
        var subtitle = new SpannableString("Channel · 123K views · 2d ago");
        var stale = FeedViewCountPatch.onFeedSubtitleCreated(subtitle);
        assertTrue(stale != subtitle);
        mount(card, new TextHost(activity.get(), stale), new Rect(8, 232, 320, 250));
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertEquals(1, listenerCount(slow.data));

        assertEquals(first, FeedVideoCardsPatch.findVideoIdForAction(card));
        fast.complete();
        inset.setContentDescription(recommendationLabel(second, true, "", "843K views"));
        assertNull(FeedVideoCardsPatch.findVideoIdForAction(card));
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        slow.complete();
        publish();
        assertEquals("80", badgeText(card));
        assertEquals("80%", badgeRatioText(card));
        assertEquals(0, listenerCount(slow.data));
        assertTrue(FULL_THUMBNAIL.contains(badge(card).getBounds()));
        assertEquals(second, FeedVideoCardsPatch.findVideoIdForAction(card));
        assertEquals("843\u00a0K", viewBadgeText(card));
        assertTrue(FULL_THUMBNAIL.contains(FeedViewCountPatch.getBadgeBounds(card)));

        // A reused host can draw between the child layout and the posted root update.
        for (boolean classic : new boolean[] { false, true }) {
            assertFalse(renderedBounds(card).isEmpty());
            inset.setContentDescription(recommendationLabel(first, classic, "", "123K views"));
            FeedVideoCardsPatch.requestUpdate(card);
            assertTrue(renderedBounds(card).isEmpty());
            assertEquals(0, listenerCount(fast.data));
            publish();
            assertEquals("123\u00a0K", viewBadgeText(card));
            assertEquals("11", badgeText(card));
            assertFalse(renderedBounds(card).isEmpty());

            inset.setContentDescription(recommendationLabel(second, !classic, "", "843K views"));
            FeedVideoCardsPatch.requestUpdate(card);
            assertTrue(renderedBounds(card).isEmpty());
            assertEquals(0, listenerCount(slow.data));
            publish();
            assertEquals("843\u00a0K", viewBadgeText(card));
            assertEquals("80", badgeText(card));
            assertEquals("80%", badgeRatioText(card));
        }

        card.setContentDescription(recommendationLabel(first, false));
        FeedVideoCardsPatch.requestUpdate(card);
        assertTrue(renderedBounds(card).isEmpty());
        publish();
        assertNull(FeedVideoCardsPatch.findVideoIdForAction(card));
        assertNull(badge(card));
        assertNull(FeedViewCountPatch.getBadgeBounds(card));
        card.setContentDescription(null);
        inset.setContentDescription(null);
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertNull(badge(card));
    }

    @Test
    @Config(shadows = {PatchedViewCounts.class, OfflineVotes.class}, instrumentedPackages = "native.views.visible")
    public void nativeWorkerRebindWithSubtitleViewsShown() throws Exception {
        assertNativeRebind(false);
    }

    @Test
    @Config(shadows = {PatchedViewCounts.class, OfflineVotes.class}, instrumentedPackages = "native.views.hidden")
    public void nativeWorkerRebindWithSubtitleViewsHidden() throws Exception {
        assertNativeRebind(true);
    }

    private void assertNativeRebind(boolean hide) throws Exception {
        Settings.FEED_VIEW_COUNT.save(true);
        Settings.HIDE_FEED_SUBTITLE_VIEWS.save(hide);
        String first = "AbCd-_01234";
        String second = "Zyxwv987654";
        String pending = "Vpg9yizPP_g";
        request(first, 37, 63).complete();
        request(second, 80, 20).complete();
        NativeHost host = new NativeHost(activity.get());
        root.addView(host, new FrameLayout.LayoutParams(360, 250));
        measureWindow();
        NativeFeedCard.attach(host, host);
        for (boolean classic : List.of(false, true)) {
            host.commit(first, classic, "123K views");
            publish();
            assertEquals("37", badgeText(host));
            assertEquals("123\u00a0K", viewBadgeText(host));
            assertFalse(renderedBounds(host).isEmpty());

            host.commit(second, !classic, "843K views");
            assertTrue(renderedBounds(host).isEmpty());
            publish();
            assertEquals("80", badgeText(host));
            assertEquals("80%", badgeRatioText(host));
            assertEquals("843\u00a0K", viewBadgeText(host));
            assertTrue(renderedBounds(host).contains(badge(host).getBounds()));

            Request late = request(pending, 25, 75);
            host.commit(pending, classic, "318K views");
            publish();
            assertEquals(1, listenerCount(late.data));
            host.commit(second, !classic, "843K views");
            late.complete();
            assertTrue(renderedBounds(host).isEmpty());
            publish();
            assertEquals(0, listenerCount(late.data));
            assertEquals("80", badgeText(host));
            assertEquals("80%", badgeRatioText(host));
            assertEquals("843\u00a0K", viewBadgeText(host));

            // Success is queued first, but the worker replaces the model before the callback can run.
            Request retained = request(pending, 25, 75);
            host.commit(pending, classic, "318K views");
            publish();
            assertEquals("318\u00a0K", viewBadgeText(host));
            assertNull(badgeText(host));
            retained.complete();
            host.commit(pending, classic, "319K views");
            assertTrue(renderedBounds(host).isEmpty());
            publish();
            assertEquals("319\u00a0K", viewBadgeText(host));
            assertEquals("25", badgeText(host));
            assertEquals("25%", badgeRatioText(host));
            assertEquals(1, listenerCount(retained.data));
            assertTrue(renderedBounds(host).contains(badge(host).getBounds()));
        }
    }

    @Test
    @Config(shadows = OfflineVotes.class)
    public void clippedRecommendationWaitsUntilTheThumbnailScrollsIntoView() throws Exception {
        String id = "Vpg9yizPP_g";
        Card card = card(FULL_THUMBNAIL, FULL_DURATION);
        card.setContentDescription(recommendationLabel(id, false));
        card.setTranslationY(-210);
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertTrue(card.isShown());
        assertNull(ReturnYouTubeDislike.getFetchForVideoIdOrNull(id));

        card.setTranslationY(0);
        ReflectionHelpers.callInstanceMethod(card.getViewTreeObserver(), "dispatchOnScrollChanged");
        publish();
        assertNotNull(ReturnYouTubeDislike.getFetchForVideoIdOrNull(id));
    }

    @Test
    @Config(shadows = {PatchedViewCounts.class, OfflineVotes.class}, instrumentedPackages = "feed.views.missing")
    public void missingViewCountStopsRetryingWithoutLosingRatingsOrBlockingRebind() throws Exception {
        Settings.FEED_VIEW_COUNT.save(true);
        String first = "F8z0hTAD2xQ";
        String second = "Zyxwv987654";
        request(first, 80, 20).complete();
        request(second, 71, 29).complete();
        Card card = card(FULL_THUMBNAIL, FULL_DURATION);
        mount(card, new TextHost(activity.get(), "Same title"), new Rect(8, 206, 192, 232));
        var subtitle = new SpannableString("Channel · 123K views · 2d ago");
        var stale = FeedViewCountPatch.onFeedSubtitleCreated(subtitle);
        assertTrue(stale != subtitle);
        mount(card, new TextHost(activity.get(), stale), new Rect(8, 232, 320, 250));
        card.setContentDescription(recommendationLabel(first, false, "", "No views"));
        FeedVideoCardsPatch.requestUpdate(card);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        int scans = card.scans;
        assertTrue(scans > 1);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3));
        assertEquals(scans, card.scans);
        assertNull(FeedViewCountPatch.getBadgeBounds(card));
        assertEquals("80%", badgeRatioText(card));
        card.setContentDescription(recommendationLabel(second, true));
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertNotNull(FeedViewCountPatch.getBadgeBounds(card));
        assertEquals("71%", badgeRatioText(card));
    }

    @Test
    @Config(shadows = {PatchedViewCounts.class, OfflineVotes.class}, qualifiers = "w480dp-h800dp",
            instrumentedPackages = "feed.byline.shown")
    public void oldLithoBylineSurvivesRecyclingWithSubtitleViewsShown() throws Exception {
        assertBylineRebind(false);
    }

    @Test
    @Config(shadows = {PatchedViewCounts.class, OfflineVotes.class}, qualifiers = "w480dp-h800dp",
            instrumentedPackages = "feed.byline.hidden")
    public void oldLithoBylineSurvivesRecyclingWithSubtitleViewsHidden() throws Exception {
        assertBylineRebind(true);
    }

    private void assertBylineRebind(boolean hide) throws Exception {
        Settings.FEED_VIEW_COUNT.save(true);
        Settings.HIDE_FEED_SUBTITLE_VIEWS.save(hide);
        String first = "AbCd-_01234";
        String next = "Zyxwv987654";
        request(first, 37, 63).complete();
        request(next, 88, 12).complete();
        Card card = card(FULL_THUMBNAIL, FULL_DURATION);
        String byline = "Channel · 123K views · 2 days ago";
        card.setContentDescription(legacyLabel(first, byline));
        // A second appearance of this same video can omit its count before the first card binds.
        legacyLabel(first, "Channel");
        ContextInterface context = new ContextInterface() {
            @Override public String patch_getIdentifier() { return null; }
            @Override public Integer patch_getHeightConstraint() { return null; }
            @Override public Object patch_getHorizontalCollectionSwipeProtector() { return null; }
            @Override public StringBuilder patch_getPathBuilder() {
                return new StringBuilder("video_lockup_with_attachment.eml-fe|8c9f32865b8d364|CellType|")
                        .append("video_lockup.eml-fe|86c8cb72784a2b69|ContainerType|")
                        .append("video_lockup_metadata.eml-fe|8fbea84891063607|ContainerType|")
                        .append("lockup_metadata.eml-fe|50c579a9d8b40392|ContainerType|TextType|");
            }
        };
        var span = FeedViewCountPatch.onFeedSubtitleCreated(new SpannableString(byline));
        var mounted = FeedViewCountPatch.onLithoTextLoaded(context, span);
        assertEquals(hide ? "Channel · 2 days ago" : byline, mounted.toString());
        mount(card, new TextHost(activity.get(), mounted), new Rect(8, 220, 340, 244));
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertEquals("123\u00a0K", viewBadgeText(card));
        assertEquals("37%", badgeRatioText(card));

        // A different count-less ID must not borrow the still-mounted subtitle or the previous badge.
        card.setContentDescription(legacyLabel(next, "Channel"));
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertNull(FeedViewCountPatch.getBadgeBounds(card));
        assertEquals("88%", badgeRatioText(card));

        // Only the model changes; the first video's subtitle remains mounted.
        card.setContentDescription(legacyLabel(next, "Channel · 682K views · 5 days ago"));
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertEquals("682\u00a0K", viewBadgeText(card));
        assertEquals("88", badgeText(card));
        assertEquals("88%", badgeRatioText(card));

        // Both target families also receive combined attributed rows without an explicit byline or icon.
        String streamed = "mP9bg5Rw3cX";
        request(streamed, 64, 36).complete();
        String row = "Channel · 124K views · Streamed 2 days ago";
        card.setContentDescription(recommendationLabel(streamed, false, "", row));
        FeedVideoCardsPatch.requestUpdate(card);
        publish();
        assertEquals("124\u00a0K", viewBadgeText(card));
        assertEquals("64", badgeText(card));
        assertEquals("64%", badgeRatioText(card));

        field(FeedEngagementCountsPatch.class, "configuredPosition").set(null, FeedCountsPosition.NEXT_TO_VIEW_COUNT);
        card.setTranslationY(root.getHeight() - FULL_THUMBNAIL.bottom);
        Rect visible = new Rect();
        assertTrue(card.getLocalVisibleRect(visible));
        assertEquals(FULL_THUMBNAIL, visible);
        for (String space : List.of("\u202f", "\u00a0")) {
            String grouped = "Channel · 1" + space + "234 views · 2 days ago";
            card.setContentDescription(recommendationLabel(streamed, false, "", grouped));
            FeedVideoCardsPatch.requestUpdate(card);
            publish();
            assertEquals("1 234", viewBadgeText(card));
            assertEquals("64", badgeText(card));
            assertEquals("64%", badgeRatioText(card));
            Rect views = FeedViewCountPatch.getBadgeBounds(card);
            assertNotNull(views);
            Rect drawn = renderedBounds(card);
            assertTrue(visible.contains(drawn));
            assertTrue(drawn.contains(views));
            assertTrue(drawn.right > views.right);
        }
        String other = "Channel · 999K views · Streamed 2 days ago";
        for (boolean icon : new boolean[] { false, true }) {
            var rows = ContentMetadataViewModel.newBuilder();
            var play = ByteString.copyFrom(ProtoNode.encodeString(1, "yt_outline_experimental_play_black_24"));
            var part = MetadataPart.newBuilder().setLeadingIcon(play)
                    .setText(AttributedText.newBuilder().setContent("171K"));
            rows.addMetadataRows(MetadataRow.newBuilder().addMetadataParts(part));
            card.setContentDescription(recommendationLabel(streamed, false, "", rows));
            FeedVideoCardsPatch.requestUpdate(card);
            publish();
            assertEquals("171\u00a0K", viewBadgeText(card));

            rows.clearMetadataRows();
            if (!icon) part.clearLeadingIcon();
            for (String text : icon ? List.of("124K", "999K") : List.of(row, other)) {
                part.setText(AttributedText.newBuilder().setContent(text));
                rows.addMetadataRows(MetadataRow.newBuilder().addMetadataParts(part));
            }
            card.setContentDescription(recommendationLabel(streamed, false, "", rows));
            FeedVideoCardsPatch.requestUpdate(card);
            publish();
            assertNull(FeedViewCountPatch.getBadgeBounds(card));
            assertEquals("64", badgeText(card));
            assertEquals("64%", badgeRatioText(card));
            Rect drawn = renderedBounds(card);
            assertFalse(drawn.isEmpty());
            assertTrue(visible.contains(drawn));
            assertEquals(FULL_DURATION.bottom, drawn.bottom);
            assertTrue(drawn.right < FULL_DURATION.left);
        }

        // The original text-only path still waits for the subtitle before choosing the row position.
        String pending = "EntryNoMeta";
        request(pending, 71, 29).complete();
        Card entering = card(FULL_THUMBNAIL, FULL_DURATION);
        entering.setTranslationY(root.getHeight() - FULL_THUMBNAIL.bottom);
        FeedViewCountPatch.onCardLaidOut(entering, pending, false);
        FeedEngagementCountsPatch.onCardLaidOut(entering, pending);
        publish();
        assertTrue(renderedBounds(entering).isEmpty());
        entering.setTranslationY(0);
        mount(entering, new TextHost(activity.get(), mounted), new Rect(8, 220, 340, 244));
        FeedViewCountPatch.onCardLaidOut(entering, pending, false);
        FeedEngagementCountsPatch.onCardLaidOut(entering, pending);
        publish();
        assertNotNull(FeedViewCountPatch.getBadgeBounds(entering));
        assertTrue(renderedBounds(entering).right > FeedViewCountPatch.getBadgeBounds(entering).right);

        Card live = newCard(360, 250);
        mount(live, new ImageView(activity.get()), FULL_THUMBNAIL);
        mount(live, new TextHost(activity.get(), "LIVE"), FULL_DURATION);
        live.setContentDescription(legacyLabel(first, "Channel · 318K views"));
        FeedVideoCardsPatch.requestUpdate(live);
        publish();
        assertEquals("318\u00a0K", viewBadgeText(live));
        assertEquals("37%", badgeRatioText(live));

        String unknown = "LiveNoCount";
        request(unknown, 57, 43).complete();
        live.setContentDescription(legacyLabel(unknown, "Channel"));
        FeedVideoCardsPatch.requestUpdate(live);
        publish();
        assertNull(FeedViewCountPatch.getBadgeBounds(live));
        assertEquals("57%", badgeRatioText(live));
    }

    private static String viewBadgeText(ViewGroup card) throws Exception {
        Drawable views = AsyncVoteCountsTest.<ViewGroup, Drawable>map(FeedViewCountPatch.class, "badges").get(card);
        return (String) field(views.getClass(), "viewCount").get(views);
    }

    private static String legacyLabel(String id, String byline) throws Exception {
        var watch = InnertubeCommandHolder.newBuilder().setInnertubeCommand(InnertubeCommand.newBuilder()
                .setWatchEndpoint(WatchEndpoint.newBuilder().setVideoId(id)));
        var data = VideoWithContextData.newBuilder().setOnTap(watch.build().toByteString())
                .setVideoData(VideoData.newBuilder().setMetadata(VideoMetadata.newBuilder().setByline(byline)));
        var component = ComponentType.newBuilder().setTemplateConfig(TemplateConfig.newBuilder()
                .setUriTemplateConfig(UriTemplateConfig.newBuilder().setUri("video_lockup.e-fe|200546")))
                .setModel(ElementModel.newBuilder().setVideoWithContextModel(
                        VideoWithContextModel.newBuilder().setData(data)));
        byte[] bytes = Element.newBuilder().setType(ElementType.newBuilder().setComponentType(component))
                .build().toByteArray();
        assertSame(bytes, NativeFeedMetadata.onLithoElementLoaded(bytes));
        return ThumbnailQueuePatch.nativeModel(ThumbnailQueuePatch.markCard(bytes)).label();
    }

    private static String recommendationLabel(String id, boolean classic) throws Exception {
        return recommendationLabel(id, classic, "Same title - play video", "843K views");
    }

    private static String recommendationLabel(String id, boolean classic, String label, String views) throws Exception {
        var count = AttributedText.newBuilder().setContent(views);
        var row = MetadataRow.newBuilder().addMetadataParts(MetadataPart.newBuilder().setText(count));
        var rows = ContentMetadataViewModel.newBuilder().addMetadataRows(row);
        return recommendationLabel(id, classic, label, rows);
    }

    private static String recommendationLabel(String id, boolean classic, String label,
                                              ContentMetadataViewModel.Builder rows) throws Exception {
        return ThumbnailQueuePatch.nativeModel(recommendation(id, classic, label, rows)).label();
    }

    private static byte[] recommendation(String id, boolean classic, String label,
                                         ContentMetadataViewModel.Builder rows) throws Exception {
        var metadata = LockupMetadata.newBuilder().setLockupMetadataViewModel(LockupMetadataViewModel.newBuilder()
                .setMetadata(ContentMetadata.newBuilder().setContentMetadataViewModel(rows)));
        var model = ElementModel.newBuilder();
        if (classic) {
            var watch = InnertubeCommandHolder.newBuilder().setInnertubeCommand(InnertubeCommand.newBuilder()
                    .setWatchEndpoint(WatchEndpoint.newBuilder().setVideoId(id)));
            var image = ByteString.copyFromUtf8("https://i.ytimg.com/vi/" + id + "/a.jpg");
            var source = LockupViewModel.newBuilder().setContentId(id).setContentType(1).build();
            var data = VideoWithContextData.newBuilder()
                    .setAccessibilityText(ThumbnailQueuePatch.markConvertedClassicLabel(source, label))
                    .setOnTap(watch.build().toByteString())
                    .setVideoData(VideoData.newBuilder().setLockupMetadata(metadata)
                            .setThumbnail(VideoThumbnail.newBuilder().setImage(image)));
            model.setVideoWithContextModel(VideoWithContextModel.newBuilder().setData(data));
        } else {
            model.setLockupModel(LockupModel.newBuilder().setViewModel(LockupViewModelHolder.newBuilder()
                    .setLockupViewModel(LockupViewModel.newBuilder().setContentId(id).setContentType(1)
                            .setMetadata(metadata)
                            .setRendererContext(RendererContext.newBuilder().setAccessibilityContext(
                                    AccessibilityContext.newBuilder().setLabel(label))))));
        }
        var element = Element.newBuilder().setType(ElementType.newBuilder().setComponentType(ComponentType.newBuilder()
                .setTemplateConfig(TemplateConfig.newBuilder().setUriTemplateConfig(UriTemplateConfig.newBuilder()
                        .setUri(classic ? "video_lockup.e-fe|214590" : "lockup.eml-fe|214590")))
                .setModel(model))).build();
        byte[] bytes = element.toByteArray();
        FeedElementViewCounts.register(id, ProtoNode.textNodes(ProtoNode.parse(bytes)));
        return ThumbnailQueuePatch.markCard(NativeFeedMetadata.onElementLoaded(bytes));
    }

    @Test
    public void visibleFeedCardsPublishIndependentlyAndReadCacheWithoutAnotherLayout() throws Exception {
        Request slow = request("A", 31, -1);
        Request fast = request("B", 42, 4);
        Card a = addCard("A");
        Card b = addCard("B");
        assertNull(badgeText(a));
        assertNull(badgeText(b));
        assertEquals(1, listenerCount(slow.data));
        assertEquals(1, listenerCount(fast.data));

        fast.complete();
        publish();
        assertNull(slow.data.getFetchedVotes());
        assertNull(badgeText(a));
        assertEquals("42", badgeText(b));
        assertFalse(badge(b).getBounds().isEmpty());

        Card cached = addCard("B");
        assertEquals("42", badgeText(cached));
        assertFalse(badge(cached).getBounds().isEmpty());
        root.removeView(a);
        assertEquals(0, listenerCount(slow.data));
        slow.complete();
        publish();
        assertNull(badgeText(a));
        assertEquals("42", badgeText(b));
    }

    @Test
    public void availableFeedResultPublishesWhileAnotherRealProducerIsBlocked() throws Exception {
        var slowStarted = new CountDownLatch(1);
        var releaseSlow = new CountDownLatch(1);
        var slowFinished = new CountDownLatch(1);
        var fastFinished = new CountDownLatch(1);
        var slow = new ReturnYouTubeDislike("A", () -> {
            slowStarted.countDown();
            await(releaseSlow);
            return null;
        }, task -> Utils.runOnBackgroundThread(() -> {
            try {
                task.run();
            } finally {
                slowFinished.countDown();
            }
        }));
        AsyncVoteCountsTest.<String, ReturnYouTubeDislike>map(ReturnYouTubeDislike.class, "fetchCache").put("A", slow);
        try {
            await(slowStarted);
            Card slowCard = addCard("A");
            Request fast = request("B", 64, 6);
            Card fastCard = addCard("B");
            Utils.runOnBackgroundThread(() -> {
                try {
                    fast.complete();
                } finally {
                    fastFinished.countDown();
                }
            });
            await(fastFinished);
            publish();
            assertEquals(1, slowFinished.getCount());
            assertNull(badgeText(slowCard));
            assertEquals("64", badgeText(fastCard));
        } finally {
            releaseSlow.countDown();
            await(slowFinished);
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            assertTrue("Producer did not make progress", latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AssertionError(ex);
        }
    }

    @Test
    public void recycledFeedCardRejectsOutOfOrderAndSameIdSupersededResults() throws Exception {
        Request oldA = request("A", 31, 6);
        Card card = addCard("A");
        Request b = request("B", 42, 4);
        FeedEngagementCountsPatch.onCardLaidOut(card, "B");
        Request currentA = request("A", 53, 2);
        FeedEngagementCountsPatch.onCardLaidOut(card, "A");
        assertEquals(0, listenerCount(oldA.data));
        assertEquals(0, listenerCount(b.data));

        oldA.complete();
        b.complete();
        publish();
        assertNull(badgeText(card));
        currentA.complete();
        publish();
        assertEquals("53", badgeText(card));

        FeedEngagementCountsPatch.onCardLaidOut(card, null);
        assertEquals(0, listenerCount(currentA.data));
        assertNull(badge(card));
    }

    @Test
    public void defaultPositionStaysStackedAboveTheDurationOnFullWidthAndInsetThumbnails() throws Exception {
        request("B", 42, 4).complete();

        Card full = card(FULL_THUMBNAIL, FULL_DURATION);
        Rect stacked = place(full, "B", FeedCountsPosition.ABOVE_DURATION);
        assertEquals(FULL_DURATION.right, stacked.right);
        assertEquals(FULL_DURATION.top - 4, stacked.bottom);
        assertTrue(stacked.height() > stacked.width());
        assertEquals(stacked, renderedBounds(full));

        Card inset = card(INSET_THUMBNAIL, INSET_DURATION);
        Rect insetStacked = place(inset, "B", FeedCountsPosition.ABOVE_DURATION);
        assertEquals(INSET_DURATION.right, insetStacked.right);
        assertEquals(INSET_DURATION.top - 4, insetStacked.bottom);
    }

    @Test
    public void rowNextToTheViewCountStartsWhereItWouldStartAndStopsBeforeTheDuration() throws Exception {
        request("B", 42, 4).complete();

        // The view count badge is not here in the tests, so the row starts where the badge would start:
        // right of the space between the thumbnail and the duration, plus a little more.
        Card full = card(FULL_THUMBNAIL, FULL_DURATION);
        Rect row = place(full, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT);
        assertEquals(new Rect(10, FULL_DURATION.top, row.right, FULL_DURATION.bottom), row);
        assertTrue(row.right <= FULL_DURATION.left - 4);
        assertTrue(row.width() > row.height());
        assertEquals(row, renderedBounds(full));

        Card inset = card(INSET_THUMBNAIL, INSET_DURATION);
        Rect insetRow = place(inset, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT);
        assertEquals(new Rect(22, INSET_DURATION.top, insetRow.right, INSET_DURATION.bottom), insetRow);
        assertTrue(insetRow.right <= INSET_DURATION.left - 4);
        assertEquals(insetRow, renderedBounds(inset));
    }

    @Test
    public void rowNeverOverlapsTheDurationThatTheHostOfTheThumbnailDraws() throws Exception {
        request("B", 42, 4).complete();
        Card card = newCard(360, 250);
        mount(card, new TextHost(activity.get(), DURATION_TEXT), FULL_THUMBNAIL);
        Rect estimated = FeedViewCountPatch.estimateDurationBadge(card, FULL_THUMBNAIL, DURATION_TEXT);

        Rect row = place(card, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT);

        assertEquals(estimated.top, row.top);
        assertEquals(estimated.bottom, row.bottom);
        assertTrue(row.right <= estimated.left - 4);
        assertEquals(row, renderedBounds(card));

        // The estimate is only for the row, so the stacked placement is not moved.
        Rect stacked = place(card, "B", FeedCountsPosition.ABOVE_DURATION);
        assertEquals(FULL_THUMBNAIL.right - 8, stacked.right);
        assertEquals(FULL_THUMBNAIL.bottom - 32, stacked.bottom);
    }

    @Test
    public void middleRightAndTopLeftClearTheButtonsAtTheTopCorners() throws Exception {
        request("B", 42, 4).complete();
        Card full = card(FULL_THUMBNAIL, FULL_DURATION);
        Rect stacked = place(full, "B", FeedCountsPosition.ABOVE_DURATION);

        // Below the Watch later button, at the same edge, above the duration.
        Rect middle = place(full, "B", FeedCountsPosition.MIDDLE_RIGHT);
        assertEquals(stacked.right, middle.right);
        assertEquals(stacked.height(), middle.height());
        assertTrue(middle.top >= 48);
        assertTrue(middle.top < stacked.top);
        assertTrue(middle.bottom <= stacked.bottom);
        assertEquals(middle, renderedBounds(full));

        // At the corner of the thumbnail, with the same margin as the buttons.
        Rect topLeft = place(full, "B", FeedCountsPosition.TOP_LEFT);
        assertEquals(new Rect(8, 10, 8 + stacked.width(), 10 + stacked.height()), topLeft);
        assertEquals(topLeft, renderedBounds(full));

        Card inset = card(INSET_THUMBNAIL, INSET_DURATION);
        Rect insetTopLeft = place(inset, "B", FeedCountsPosition.TOP_LEFT);
        assertEquals(20, insetTopLeft.left);
        assertEquals(22, insetTopLeft.top);
    }

    @Test
    public void newPositionsFallBackToTheStackedPlacementWhereTheyDoNotFit() throws Exception {
        request("B", 42, 4).complete();

        // The duration is too high above the bottom for the counts to fit between the buttons and the duration.
        Card high = newCard(360, 250);
        mount(high, new ImageView(activity.get()), FULL_THUMBNAIL);
        mount(high, new TextHost(activity.get(), DURATION_TEXT), new Rect(312, 60, 352, 80));
        Rect stacked = place(high, "B", FeedCountsPosition.ABOVE_DURATION);
        assertEquals(352, stacked.right);
        assertEquals(stacked, place(high, "B", FeedCountsPosition.TOP_LEFT));
        assertEquals(stacked, place(high, "B", FeedCountsPosition.MIDDLE_RIGHT));
        assertEquals(stacked, renderedBounds(high));

        // The duration is too far from the left edge for the row to fit before it.
        Card narrow = newCard(360, 250);
        mount(narrow, new ImageView(activity.get()), FULL_THUMBNAIL);
        mount(narrow, new TextHost(activity.get(), DURATION_TEXT), new Rect(130, 175, 250, 195));
        Rect narrowStacked = place(narrow, "B", FeedCountsPosition.ABOVE_DURATION);
        assertEquals(250, narrowStacked.right);
        assertEquals(narrowStacked, place(narrow, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT));
        assertEquals(narrowStacked, renderedBounds(narrow));
    }

    @Test
    public void rightToLeftCardsKeepTheStackedPlacementForEveryPosition() throws Exception {
        request("B", 42, 4).complete();
        ApplicationInfo info = RuntimeEnvironment.getApplication().getApplicationInfo();
        final int flags = info.flags;
        info.flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        try {
            Card card = card(FULL_THUMBNAIL, FULL_DURATION);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            assertEquals(View.LAYOUT_DIRECTION_RTL, card.getLayoutDirection());

            Rect stacked = place(card, "B", FeedCountsPosition.ABOVE_DURATION);
            for (FeedCountsPosition position : FeedCountsPosition.values()) {
                assertEquals(position.name(), stacked, place(card, "B", position));
            }
        } finally {
            info.flags = flags;
        }
    }

    @Test
    public void smallThumbnailsShowOnlyTheLikeCountInTheRow() throws Exception {
        request("B", 42, 4).complete();

        Card small = newCard(120, 100);
        mount(small, new ImageView(activity.get()), new Rect(0, 0, 120, 68));
        mount(small, new TextHost(activity.get(), DURATION_TEXT), new Rect(80, 45, 114, 63));
        place(small, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT);
        assertEquals("42", badgeText(small));
        assertNull(badgeRatioText(small));

        Card wide = card(FULL_THUMBNAIL, FULL_DURATION);
        place(wide, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT);
        assertNotNull(badgeRatioText(wide));
    }

    @Test
    public void recycledCardNeverShowsThePreviousVideoCountsInTheRow() throws Exception {
        Request b = request("B", 42, 4);
        b.complete();
        Request a = request("A", 31, 6);
        Card card = card(FULL_THUMBNAIL, FULL_DURATION);
        Rect rowOfB = place(card, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT);
        assertEquals("42", badgeText(card));
        assertEquals(rowOfB, renderedBounds(card));

        FeedEngagementCountsPatch.onCardLaidOut(card, "A");

        // Video A has no counts yet, so nothing of video B stays on the card.
        assertNull(badgeText(card));
        assertTrue(renderedBounds(card).isEmpty());
        assertEquals(0, listenerCount(b.data));

        a.complete();
        publish();
        publish();
        assertEquals("31", badgeText(card));
        assertEquals(new Rect(badge(card).getBounds()), renderedBounds(card));
    }

    @Test
    public void localVoteRendersTheRowAgainOnceThroughTheRevisionOfTheFetch() throws Exception {
        Request request = request("B", 42, 4);
        request.complete();
        Card card = card(FULL_THUMBNAIL, FULL_DURATION);
        Rect row = place(card, "B", FeedCountsPosition.NEXT_TO_VIEW_COUNT);
        assertEquals("42", badgeText(card));
        assertEquals(1, listenerCount(request.data));

        request.data.setUserVote(Vote.LIKE);
        publish();

        assertEquals("43", badgeText(card));
        assertEquals(1, listenerCount(request.data));
        Rect rendered = new Rect(badge(card).getBounds());
        assertEquals(row.left, rendered.left);
        assertEquals(row.top, rendered.top);
        assertEquals(rendered, renderedBounds(card));
    }

    @Test
    public void pendingAndFailedFetchesDrawNothingInAnyPosition() throws Exception {
        request("F", 0, -1).complete();
        request("P", 31, -1);

        for (FeedCountsPosition position : FeedCountsPosition.values()) {
            for (String id : List.of("F", "P")) {
                Card card = card(FULL_THUMBNAIL, FULL_DURATION);
                place(card, id, position);
                assertNull(position + " " + id, badgeText(card));
                assertTrue(position + " " + id, renderedBounds(card).isEmpty());
            }
        }
    }

    private Request request(String id, long likes, long dislikes) throws Exception {
        RYDVoteData votes = dislikes < 0 ? null : new RYDVoteData(new JSONObject()
                .put("id", id).put("viewCount", 100).put("likes", likes).put("dislikes", dislikes));
        var tasks = new ArrayDeque<Runnable>();
        var request = new ReturnYouTubeDislike(id, () -> votes, tasks::add);
        AsyncVoteCountsTest.<String, ReturnYouTubeDislike>map(ReturnYouTubeDislike.class, "fetchCache").put(id, request);
        assertEquals(1, tasks.size());
        return new Request(request, tasks.remove());
    }

    private void startWatch(String id) throws Exception {
        field(VideoInformation.class, "videoId").set(null, id);
        AsyncVoteCountsTest.<String, Boolean>map(ReturnYouTubeDislikePatch.class, "playerResponseVideoIds")
                .put(id, false);
        ReturnYouTubeDislikePatch.newVideoLoaded(id);
    }

    private FrameLayout addSeparateButtons(String contentDescription) {
        var anchors = new FrameLayout(activity.get());
        var like = new View(activity.get());
        like.setContentDescription(contentDescription);
        like.setTag(ACCESSIBILITY_TAG, "id.video.like");
        anchors.addView(like, new FrameLayout.LayoutParams(160, 64));
        var dislike = new View(activity.get());
        dislike.setTag(ACCESSIBILITY_TAG, "id.video.dislike");
        var position = new FrameLayout.LayoutParams(160, 64);
        position.leftMargin = 180;
        anchors.addView(dislike, position);
        root.addView(anchors, new FrameLayout.LayoutParams(400, 100));
        measureWindow();
        return anchors;
    }

    private VoteRow mountWatchText() {
        var segmented = new LithoFixture(activity.get());
        var rollingParent = new LithoFixture(activity.get());
        root.addView(segmented, new FrameLayout.LayoutParams(400, 80));
        root.addView(rollingParent, new FrameLayout.LayoutParams(400, 80));
        var rolling = new TextView(activity.get());
        rollingParent.addView(new View(activity.get()));
        rollingParent.addView(rolling);
        var original = new SpannableString("41");
        original.setSpan(new ForegroundColorSpan(STOCK_COLOR), 0, original.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        var drawable = new NativeTextFixture(ReturnYouTubeDislikePatch.onLithoTextLoaded(WATCH_PATH, original));
        drawable.setCallback(segmented);
        segmented.drawable = drawable;
        assertTrue(segmented.isAttachedToWindow());
        assertTrue(segmented.isShown());
        drawable.mount();
        assertTrue("The native mount must register the segmented refresh marker",
                !LithoRelayoutPatch.findShownSpans(LithoRelayoutPatch.RelayoutSpan.class).isEmpty());
        String marked = ReturnYouTubeDislikePatch.onRollingNumberLoaded(WATCH_PATH, "41");
        ReturnYouTubeDislikePatch.bindRollingNumber(rolling, marked);
        return new VoteRow(segmented, drawable, rollingParent, rolling, marked);
    }

    private void measureWindow() {
        View decor = activity.get().getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 480, 800);
    }

    private Card addCard(String id) {
        Card card = new Card(activity.get());
        root.addView(card, new FrameLayout.LayoutParams(360, 250));
        measureWindow();
        FeedEngagementCountsPatch.onCardLaidOut(card, id);
        return card;
    }

    private Card newCard(int width, int height) {
        Card card = new Card(activity.get());
        root.addView(card, new FrameLayout.LayoutParams(width, height));
        measureWindow();
        assertEquals("Fixtures are laid out in pixels at 1x density",
                1f, card.getResources().getDisplayMetrics().density, 0f);
        return card;
    }

    /** A card with the image of the thumbnail, and the host of the duration over it. */
    private Card card(Rect thumbnail, Rect duration) {
        Card card = newCard(360, 250);
        mount(card, new ImageView(activity.get()), thumbnail);
        mount(card, new TextHost(activity.get(), DURATION_TEXT), duration);
        return card;
    }

    private static void mount(Card parent, View child, Rect bounds) {
        parent.addView(child, new ViewGroup.LayoutParams(bounds.width(), bounds.height()));
        child.layout(bounds.left, bounds.top, bounds.right, bounds.bottom);
    }

    /** Lays the counts out at the position, as when the card is laid out again. */
    private static Rect place(Card card, String id, FeedCountsPosition position) throws Exception {
        field(FeedEngagementCountsPatch.class, "configuredPosition").set(null, position);
        FeedEngagementCountsPatch.onCardLaidOut(card, id);
        return new Rect(badge(card).getBounds());
    }

    /** The smallest rectangle that has everything that is drawn over the card by its overlay. */
    private static Rect renderedBounds(ViewGroup card) {
        View overlay = ReflectionHelpers.getField(card.getOverlay(), "mOverlayViewGroup");
        Bitmap bitmap = Bitmap.createBitmap(card.getWidth(), card.getHeight(), Bitmap.Config.ARGB_8888);
        try {
            overlay.draw(new Canvas(bitmap));
            Rect bounds = new Rect();
            for (int y = 0; y < bitmap.getHeight(); y++) {
                for (int x = 0; x < bitmap.getWidth(); x++) {
                    if (Color.alpha(bitmap.getPixel(x, y)) != 0) {
                        bounds.union(x, y, x + 1, y + 1);
                    }
                }
            }
            return bounds;
        } finally {
            bitmap.recycle();
        }
    }

    private static void publish() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(150));
    }

    private static void assertDislikes(VoteRow row, long count) {
        assertTrue(row.rolling.getText().toString(), row.rolling.getText().toString().endsWith(Long.toString(count)));
        assertSegmentedDislikes(row, count);
    }

    private static void assertSegmentedDislikes(VoteRow row, long count) {
        String displayed = row.drawable.text.toString();
        assertTrue(displayed, displayed.endsWith(Long.toString(count)));
    }

    private static int foreground(CharSequence text) {
        return ((Spanned) text).getSpans(0, text.length(), ForegroundColorSpan.class)[0].getForegroundColor();
    }

    private static TextView actionLabel(boolean like) throws Exception {
        String name = like ? "regularLikeActionButtonCountLabel" : "regularDislikeActionButtonCountLabel";
        Reference<?> label = (Reference<?>) field(ReturnYouTubeDislikePatch.class, name).get(null);
        return label == null ? null : (TextView) label.get();
    }

    private static Drawable badge(ViewGroup card) throws Exception {
        return AsyncVoteCountsTest.<ViewGroup, Drawable>map(FeedEngagementCountsPatch.class, "badges").get(card);
    }

    private static String badgeText(ViewGroup card) throws Exception {
        Drawable badge = badge(card);
        return (String) field(badge.getClass(), "countText").get(badge);
    }

    private static String badgeRatioText(ViewGroup card) throws Exception {
        Drawable badge = badge(card);
        return (String) field(badge.getClass(), "ratioText").get(badge);
    }

    private static int listenerCount(ReturnYouTubeDislike request) throws Exception {
        return ((Set<?>) field(ReturnYouTubeDislike.class, "listeners").get(request)).size();
    }

    private static Field field(Class<?> owner, String name) throws Exception {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    @SuppressWarnings("unchecked")
    private static <K, V> Map<K, V> map(Class<?> owner, String name) throws Exception {
        return (Map<K, V>) field(owner, name).get(null);
    }

    private record Request(ReturnYouTubeDislike data, Runnable response) {
        void complete() {
            response.run();
        }
    }

    private record VoteRow(LithoFixture segmented, NativeTextFixture drawable,
                           LithoFixture rollingParent, TextView rolling, String modelText) {}

    // The stock APK's two patched layout entry points resolve the component's source text, and its
    // TextContent drawable exposes the resulting mounted text. Keep that contract in the fixture.
    private static final class LithoFixture extends FrameLayout implements LithoRelayoutPatch.LithoViewInterface {
        int relayouts;
        NativeTextFixture drawable;

        LithoFixture(Context context) {
            super(context);
        }

        @Override
        public void patch_forceRelayout() {
            relayouts++;
            if (drawable != null) {
                drawable.mount();
            }
        }

        @Override
        public void patch_forceRemount() {
            throw new AssertionError("Publishing counts must not remount unrelated content");
        }
    }

    private static final class NativeTextFixture extends Drawable implements TextContent {
        final CharSequence source;
        Layout layout;
        CharSequence text;

        NativeTextFixture(CharSequence source) {
            this.source = source;
        }

        void mount() {
            CharSequence resolved = ReturnYouTubeDislikePatch.resolveSegmentedCount(source);
            if (ReturnYouTubeDislikePatch.reuseSegmentedCountLayout(layout, resolved) == null) {
                TextPaint paint = new TextPaint();
                paint.setTextSize(16);
                layout = StaticLayout.Builder.obtain(resolved, 0, resolved.length(), paint, 400).build();
            }
            text = layout.getText();
            LithoRelayoutPatch.onLithoTextMounted(this, text);
        }

        @Override public List<CharSequence> getTextItems() { return List.of(text); }
        @Override public void draw(Canvas canvas) {}
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private record Photo(NativeHost rvxOwner, ColorDrawable rvxDrawable)
            implements NativeFeedCard.Unit, NativeFeedCard.Image {
        @Override public Rect rvxBounds() { return FULL_THUMBNAIL; }
        @Override public void rvxDraw(Canvas canvas) { rvxDrawable.draw(canvas); }
    }

    private static final class NativeHost extends FrameLayout implements NativeFeedCard.Owner, NativeFeedCard.Processor {
        private List<Photo> units = List.of();
        private byte[] mounted;

        NativeHost(Context context) {
            super(context);
        }

        void commit(String id, boolean classic, String views) throws Exception {
            var part = MetadataPart.newBuilder().setText(AttributedText.newBuilder().setContent(views));
            var rows = ContentMetadataViewModel.newBuilder()
                    .addMetadataRows(MetadataRow.newBuilder().addMetadataParts(part));
            byte[] bytes = recommendation(id, classic, "Same title", rows);
            var worker = new FutureTask<>(() -> NativeFeedCard.setElement(this, bytes, 0, false), null);
            new Thread(worker).start();
            worker.get(5, TimeUnit.SECONDS);
            assertSame(bytes, mounted);
            units = List.of(new Photo(this, new ColorDrawable(id.hashCode() | Color.BLACK)));
        }

        @Override public List<?> rvxUnits() { return units; }
        @Override public void rvxSetElement(byte[] bytes, long lease, boolean reset) { mounted = bytes; }
        @Override public void rvxSetElement(byte[] bytes, long lease, boolean reset, int w, int h, boolean flag) {
            throw new AssertionError("Unexpected measured model");
        }
        @Override public void rvxSetElement(long message, long arena, long lease, boolean reset) {
            throw new AssertionError("Unexpected parsed model");
        }
        @Override public void rvxSetElement(long message, long arena, long lease, boolean reset,
                                            int w, int h, boolean flag) {
            throw new AssertionError("Unexpected measured parsed model");
        }
    }

    private static final class Card extends ComponentHost {
        int scans;

        Card(Context context) {
            super(context);
        }

        @Override public TextContent getTextContent() {
            scans++;
            return List::of;
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {}
    }

    private static final class TextHost extends ComponentHost {
        private final List<CharSequence> text;

        TextHost(Context context, CharSequence text) {
            super(context);
            this.text = List.of(text);
        }

        @Override public TextContent getTextContent() { return () -> text; }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {}
    }
}
