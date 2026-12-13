/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5697
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-11.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.CARD_ROOT;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.CLASSIC_ROOT;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.UNEXPECTED_READ;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;


import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.morphe.extension.youtube.innertube.WatchProgress.CompactVideoModel;
import app.morphe.extension.youtube.innertube.WatchProgress.ComponentType;
import app.morphe.extension.youtube.innertube.WatchProgress.ContentImage;
import app.morphe.extension.youtube.innertube.WatchProgress.Element;
import app.morphe.extension.youtube.innertube.WatchProgress.ElementModel;
import app.morphe.extension.youtube.innertube.WatchProgress.ElementType;
import app.morphe.extension.youtube.innertube.WatchProgress.GridVideoData;
import app.morphe.extension.youtube.innertube.WatchProgress.GridVideoModel;
import app.morphe.extension.youtube.innertube.WatchProgress.LockupModel;
import app.morphe.extension.youtube.innertube.WatchProgress.LockupViewModel;
import app.morphe.extension.youtube.innertube.WatchProgress.LockupViewModelHolder;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailBadge;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailBadgeViewModel;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailBottomOverlayViewModel;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailElementOverlay;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailOverlay;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailOverlayBadgeViewModel;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailOverlayProgressBar;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailOverlayProgressBarViewModel;
import app.morphe.extension.youtube.innertube.WatchProgress.ThumbnailViewModel;
import app.morphe.extension.youtube.innertube.WatchProgress.VideoData;
import app.morphe.extension.youtube.innertube.WatchProgress.VideoThumbnail;
import app.morphe.extension.youtube.innertube.WatchProgress.VideoWithContextData;
import app.morphe.extension.youtube.innertube.WatchProgress.VideoWithContextModel;
import app.morphe.extension.youtube.patches.components.WatchedVideoFilter.Screen;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * "Hide watched videos": the progress of the elements of every layout, the threshold, and the filter of the feeds.
 * The elements are synthetic, with the field numbers that the filter reads.
 */
@RunWith(RobolectricTestRunner.class)
// Its own sandbox, so the app version and the settings of this test never reach the other suites.
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.components.WatchedVideoFilterTest")
public class WatchedVideoFilterTest {

    private static final String CHANNEL_ID = "UC1234567890123456789012";
    private static final int LIVE_BADGE_STYLE = 2;
    private static final int OTHER_BADGE_STYLE = 12;


    private static Element element(ElementModel.Builder model) {
        return Element.newBuilder().setType(ElementType.newBuilder()
                .setComponentType(ComponentType.newBuilder().setModel(model))).build();
    }

    private static Element classic(VideoThumbnail.Builder thumbnail) {
        return element(ElementModel.newBuilder().setVideoWithContextModel(VideoWithContextModel.newBuilder()
                .setData(VideoWithContextData.newBuilder().setVideoData(VideoData.newBuilder()
                        .setThumbnail(thumbnail)))));
    }

    private static ThumbnailBottomOverlayViewModel.Builder progressBar(float progress) {
        return ThumbnailBottomOverlayViewModel.newBuilder().setProgressBar(ThumbnailOverlayProgressBar.newBuilder()
                .setThumbnailOverlayProgressBarViewModel(ThumbnailOverlayProgressBarViewModel.newBuilder()
                        .setProgress(progress)));
    }

    private static Element card(ThumbnailOverlay.Builder... overlays) {
        return card(1, overlays);
    }

    private static Element card(int contentType, ThumbnailOverlay.Builder... overlays) {
        ThumbnailViewModel.Builder thumbnail = ThumbnailViewModel.newBuilder();
        for (ThumbnailOverlay.Builder overlay : overlays) {
            thumbnail.addOverlays(overlay);
        }
        return element(ElementModel.newBuilder().setLockupModel(LockupModel.newBuilder()
                .setViewModel(LockupViewModelHolder.newBuilder().setLockupViewModel(LockupViewModel.newBuilder()
                        .setContentType(contentType)
                        .setContentImage(ContentImage.newBuilder().setThumbnailViewModel(thumbnail))))));
    }

    private static ThumbnailBadge.Builder badge(int style) {
        return ThumbnailBadge.newBuilder().setThumbnailBadgeViewModel(
                ThumbnailBadgeViewModel.newBuilder().setBadgeStyle(style));
    }

    private static ThumbnailOverlay.Builder watchedOverlay(float percentage, int badgeStyle) {
        return ThumbnailOverlay.newBuilder().setThumbnailBottomOverlayViewModel(
                progressBar(percentage).addBadges(badge(badgeStyle)));
    }

    @Before
    public void setUp() throws Exception {
        FeedFilterHarness.install("21.39.525");
        Settings.HIDE_WATCHED_VIDEOS.save(true);
        FeedComponentsFilter.setBrowseId("FEwhat_to_watch");
    }

    @After
    public void tearDown() {
        PlayerType.setFromString("NONE");
        FeedComponentsFilter.clearBrowseId();
        Settings.HIDE_WATCHED_VIDEOS.resetToDefault();
        Settings.UNWATCHED_VIDEOS_HOME.resetToDefault();
        Settings.UNWATCHED_VIDEOS_CHANNELS.resetToDefault();
        Settings.WATCHED_VIDEO_PERCENTAGE.resetToDefault();
    }

    @Test
    public void readsClassicWatchedFraction() throws Exception {
        Element video = classic(VideoThumbnail.newBuilder().setProgress(0.75f));
        assertEquals(0.75f, WatchedVideoFilter.getProgress(Element.parseFrom(video.toByteArray())), 0);
    }

    @Test
    public void ignoresProgressOfPlaylistsAndMixes() {
        assertEquals(0, WatchedVideoFilter.getProgress(classic(VideoThumbnail.newBuilder()
                .setProgress(1).setIsPlaylist(true))), 0);
        assertEquals(0, WatchedVideoFilter.getProgress(classic(VideoThumbnail.newBuilder()
                .setProgress(1).setIsMix(true))), 0);
    }

    private static byte[] gridCard(VideoThumbnail.Builder thumbnail) {
        return VideoWithContextData.newBuilder().setVideoData(VideoData.newBuilder().setThumbnail(thumbnail))
                .build().toByteArray();
    }

    @Test
    public void aGridCardIsWatchedFromTheSetPercentageOnly() {
        assertTrue(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder().setProgress(0.9f)), 90));
        assertTrue(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder().setProgress(1)), 90));
        assertFalse(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder().setProgress(0.89f)), 90));
        assertFalse(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder().setProgress(0.1f)), 90));
        assertFalse(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder()), 90));
        assertTrue(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder().setProgress(0.1f)), 10));
    }

    @Test
    public void liveStreamsAndPlaylistsOfTheGridAreNeverWatched() {
        assertFalse(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder()
                .setProgress(1).setBadgeStyle(LIVE_BADGE_STYLE)), 90));
        assertFalse(WatchedVideoFilter.isWatchedGridCard(gridCard(VideoThumbnail.newBuilder()
                .setProgress(1).setIsPlaylist(true)), 90));
        assertFalse(WatchedVideoFilter.isWatchedGridCard(new byte[]{0x0A, 0x7F, 0x01}, 90));
    }

    @Test
    public void readsWatchedFractionOfChannelRows() {
        VideoThumbnail.Builder thumbnail = VideoThumbnail.newBuilder().setProgress(0.25f);
        Element compactVideo = element(ElementModel.newBuilder().setCompactVideoModel(CompactVideoModel.newBuilder()
                .setData(VideoWithContextData.newBuilder().setVideoData(VideoData.newBuilder()
                        .setThumbnail(thumbnail)))));
        Element gridVideo = element(ElementModel.newBuilder().setGridVideoModel(GridVideoModel.newBuilder()
                .setData(GridVideoData.newBuilder().setThumbnail(thumbnail))));
        assertEquals(0.25f, WatchedVideoFilter.getProgress(compactVideo), 0);
        assertEquals(0.25f, WatchedVideoFilter.getProgress(gridVideo), 0);
    }

    @Test
    public void readsCardWatchedPercentage() {
        Element video = card(ThumbnailOverlay.newBuilder().setThumbnailBottomOverlayViewModel(progressBar(95)));
        assertEquals(0.95f, WatchedVideoFilter.getProgress(video), 0.0001f);
        assertFalse(WatchedVideoFilter.isWatched(WatchedVideoFilter.getProgress(card(ThumbnailOverlay.newBuilder()
                .setThumbnailBottomOverlayViewModel(progressBar(1)))), 90));
    }

    @Test
    public void readsWatchedFractionOfConvertedClassicCard() {
        Element progressElement = element(ElementModel.newBuilder().setLockupModel(LockupModel.newBuilder()
                .setViewModel(LockupViewModelHolder.newBuilder().setThumbnailBottomOverlayViewModel(progressBar(0.5f)))));
        Element video = card(ThumbnailOverlay.newBuilder().setThumbnailElementOverlay(
                ThumbnailElementOverlay.newBuilder().setElement(progressElement)));
        assertEquals(0.5f, WatchedVideoFilter.getProgress(video), 0);
    }

    @Test
    public void hasNoProgressWithoutVideo() {
        assertEquals(0, WatchedVideoFilter.getProgress(Element.getDefaultInstance()), 0);
        assertEquals(0, WatchedVideoFilter.getProgress(classic(VideoThumbnail.newBuilder())), 0);
        assertEquals(0, WatchedVideoFilter.getProgress(card(ThumbnailOverlay.newBuilder())), 0);
    }

    @Test
    public void hidesFromPercentage() {
        assertFalse(WatchedVideoFilter.isWatched(0, 1));
        assertFalse(WatchedVideoFilter.isWatched(0.899f, 90));
        assertTrue(WatchedVideoFilter.isWatched(0.9f, 90));
        assertTrue(WatchedVideoFilter.isWatched(1, 100));
        assertFalse(WatchedVideoFilter.isWatched(0.99f, 100));
    }

    @Test
    public void keepsLiveStreamsShortsAndOtherElements() {
        assertEquals(0, WatchedVideoFilter.getProgress(classic(VideoThumbnail.newBuilder()
                .setProgress(1).setBadgeStyle(LIVE_BADGE_STYLE))), 0);
        assertEquals(0, WatchedVideoFilter.getProgress(card(watchedOverlay(100, LIVE_BADGE_STYLE))), 0);
        assertEquals(0, WatchedVideoFilter.getProgress(card(ThumbnailOverlay.newBuilder()
                .setThumbnailOverlayBadgeViewModel(ThumbnailOverlayBadgeViewModel.newBuilder()
                        .addThumbnailBadges(badge(LIVE_BADGE_STYLE))), watchedOverlay(100, OTHER_BADGE_STYLE))), 0);
        // A playlist or a Short of the cards.
        assertEquals(0, WatchedVideoFilter.getProgress(card(2, watchedOverlay(100, OTHER_BADGE_STYLE))), 0);
        assertEquals(0, WatchedVideoFilter.getProgress(card(3, watchedOverlay(100, OTHER_BADGE_STYLE))), 0);
        // A video that is not live keeps its progress.
        assertEquals(1, WatchedVideoFilter.getProgress(card(watchedOverlay(100, OTHER_BADGE_STYLE))), 0);
        assertEquals(1, WatchedVideoFilter.getProgress(classic(VideoThumbnail.newBuilder()
                .setProgress(1).setBadgeStyle(OTHER_BADGE_STYLE))), 0);
        // An element of a Short has none of the models.
        assertEquals(0, WatchedVideoFilter.getProgress(element(ElementModel.newBuilder())), 0);
    }

    @Test
    public void hidesWatchedVideosOfBothFeedLayouts() throws Exception {
        byte[] watchedClassic = classic(VideoThumbnail.newBuilder().setProgress(0.95f)).toByteArray();
        byte[] watchedCard = card(watchedOverlay(95, OTHER_BADGE_STYLE)).toByteArray();
        byte[] partialClassic = classic(VideoThumbnail.newBuilder().setProgress(0.5f)).toByteArray();
        byte[] partialCard = card(watchedOverlay(50, OTHER_BADGE_STYLE)).toByteArray();

        assertTrue(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CLASSIC_ROOT, watchedClassic));
        assertTrue(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CARD_ROOT, watchedCard));
        assertFalse(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CLASSIC_ROOT, partialClassic));
        assertFalse(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CARD_ROOT, partialCard));

        Settings.WATCHED_VIDEO_PERCENTAGE.save(40);
        assertTrue(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CLASSIC_ROOT, partialClassic));
        assertTrue(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CARD_ROOT, partialCard));
    }

    @Test
    public void readsNothingWhileOffOrOnAScreenThatIsOff() throws Exception {
        WatchedVideoFilter filter = new WatchedVideoFilter();
        byte[] watched = classic(VideoThumbnail.newBuilder().setProgress(1)).toByteArray();

        Settings.UNWATCHED_VIDEOS_HOME.save(false);
        assertFalse(FeedFilterHarness.isFiltered(filter, CLASSIC_ROOT, UNEXPECTED_READ));
        assertFalse(WatchedVideoFilter.isHiddenWatchedVideo(watched));

        Settings.UNWATCHED_VIDEOS_HOME.resetToDefault();
        Settings.HIDE_WATCHED_VIDEOS.save(false);
        assertFalse(FeedFilterHarness.isFiltered(filter, CLASSIC_ROOT, UNEXPECTED_READ));
        assertFalse(FeedFilterHarness.isFiltered(filter, CARD_ROOT, UNEXPECTED_READ));
        assertFalse(WatchedVideoFilter.isHiddenWatchedVideo(watched));
    }

    @Test
    public void readsNothingBelowThePlayer() throws Exception {
        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");

        assertFalse(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CLASSIC_ROOT, UNEXPECTED_READ));
        assertNull(WatchedVideoFilter.getCurrentScreen());
    }

    @Test
    public void readsOnlyTheRootOfTheVideo() throws Exception {
        assertFalse(FeedFilterHarness.isFiltered(new WatchedVideoFilter(),
                CARD_ROOT + "ContainerType|lockup_metadata.e|3c4d|", UNEXPECTED_READ));
    }

    @Test
    public void tellsTheCardLayoutTheVideosThatAreHidden() {
        assertTrue(WatchedVideoFilter.isHiddenWatchedVideo(
                classic(VideoThumbnail.newBuilder().setProgress(0.9f)).toByteArray()));
        assertTrue(WatchedVideoFilter.isHiddenWatchedVideo(card(watchedOverlay(100, OTHER_BADGE_STYLE)).toByteArray()));
        assertFalse(WatchedVideoFilter.isHiddenWatchedVideo(
                classic(VideoThumbnail.newBuilder().setProgress(0.89f)).toByteArray()));
        assertFalse(WatchedVideoFilter.isHiddenWatchedVideo(new byte[0]));
    }

    @Test
    public void emptiesWatchedVideosOnlyOnChannelPages() {
        byte[] watched = element(ElementModel.newBuilder().setCompactVideoModel(CompactVideoModel.newBuilder()
                .setData(VideoWithContextData.newBuilder().setVideoData(VideoData.newBuilder()
                        .setThumbnail(VideoThumbnail.newBuilder().setProgress(1)))))).toByteArray();
        byte[] unwatched = classic(VideoThumbnail.newBuilder()).toByteArray();

        // The feeds are filtered by their path.
        assertArrayEquals(watched, WatchedVideoFilter.filterElement(watched));

        FeedComponentsFilter.setBrowseId(CHANNEL_ID);
        assertEquals(0, WatchedVideoFilter.filterElement(watched).length);
        assertArrayEquals(unwatched, WatchedVideoFilter.filterElement(unwatched));

        Settings.UNWATCHED_VIDEOS_CHANNELS.save(false);
        assertArrayEquals(watched, WatchedVideoFilter.filterElement(watched));
    }

    @Test
    public void skipsMessagesThatAreNotElementsOnChannelPages() {
        FeedComponentsFilter.setBrowseId(CHANNEL_ID);

        byte[][] others = {
                new byte[0],
                new byte[]{0},
                new byte[]{0, 1, 2, 3},
                new byte[]{0x12, 0x03, 1, 2, 3},
                // Starts like an element, but is cut.
                new byte[]{0x0A, 0x7F, 1},
        };
        for (byte[] other : others) {
            assertSame(other, WatchedVideoFilter.filterElement(other));
        }
    }

    @Test
    public void showsBuffersThatAreNotElements() throws ReflectiveOperationException {
        byte[][] others = {new byte[0], new byte[]{0, 0, 0, 0}, new byte[]{0x12, 0x03, 1, 2, 3}};
        for (byte[] other : others) {
            assertFalse(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CLASSIC_ROOT, other));
            assertFalse(FeedFilterHarness.isFiltered(new WatchedVideoFilter(), CARD_ROOT, other));
        }
    }

    @Test
    public void resolvesScreens() {
        assertEquals(Screen.HOME, WatchedVideoFilter.resolveScreen("FEwhat_to_watch", false, false));
        assertEquals(Screen.SUBSCRIPTIONS, WatchedVideoFilter.resolveScreen("FEsubscriptions", false, false));
        assertEquals(Screen.SUBSCRIPTIONS, WatchedVideoFilter.resolveScreen("FEwhat_to_watch", false, true));
        assertEquals(Screen.SEARCH, WatchedVideoFilter.resolveScreen("", true, false));
        assertEquals(Screen.CHANNEL, WatchedVideoFilter.resolveScreen("UC1234567890123456789012", false, false));
        // A page opened from the search results.
        assertEquals(Screen.CHANNEL, WatchedVideoFilter.resolveScreen("UC1234567890123456789012", true, false));
        assertNull(WatchedVideoFilter.resolveScreen("FEhistory", true, false));

        for (String browseId : new String[]{"FEhistory", "FElibrary", "VLPL123", "UCshort", ""}) {
            assertNull(WatchedVideoFilter.resolveScreen(browseId, false, false));
        }
    }
}
