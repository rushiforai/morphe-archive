/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5277
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.CARD_ROOT;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.CLASSIC_ROOT;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.UNEXPECTED_READ;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.selectNavigationButton;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.PLAYLIST_CONTENT_TYPE;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.card;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.cardWithCollectionImage;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.classic;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.classicCollection;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.container;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.shortsCell;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.typedCard;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

import app.morphe.extension.shared.patches.components.LazyBufferFilter.Buffer;
import app.morphe.extension.youtube.innertube.ElementTexts.Element;
import app.morphe.extension.youtube.innertube.ElementTexts.ElementModel;
import app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.ClassicCollectionFlag;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * "Duration filter": the videos of the classic layout and of the card layout that are shorter or longer than the
 * limits. The elements below are synthetic, with the field numbers that the filter reads, and are not captured
 * buffers of an account. The search results cannot be told apart from the other screens without the views of the
 * app, so the switch of the search results is covered on a device.
 */
@RunWith(RobolectricTestRunner.class)
// Its own sandbox, so the app version and the settings of this test never reach the other suites.
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.components.VideoDurationFilterTest")
public class VideoDurationFilterTest {
    private VideoDurationFilter filter;

    @Before
    public void setUp() throws Exception {
        FeedFilterHarness.install("21.39.525");
        setSwitches(true, false, false);
        setLimits(10, 0);

        filter = new VideoDurationFilter();
    }

    @After
    public void tearDown() {
        PlayerType.setFromString("NONE");
        Settings.HIDE_VIDEOS_BY_DURATION_HOME.resetToDefault();
        Settings.HIDE_VIDEOS_BY_DURATION_SEARCH.resetToDefault();
        Settings.HIDE_VIDEOS_BY_DURATION_SUBSCRIPTIONS.resetToDefault();
        Settings.HIDE_VIDEOS_BY_DURATION_MINIMUM.resetToDefault();
        Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.resetToDefault();
    }

    private static void assertSeconds(long expected, String text) {
        assertEquals(text, expected, VideoDurationFilter.parseDurationSeconds(text));
    }

    @Test
    public void parsesDurations() {
        assertSeconds(9, "0:09");
        assertSeconds(754, "12:34");
        assertSeconds(2741, "45:41");
        assertSeconds(10429, "2:53:49");
        assertSeconds(3723, "1:2:3");
        assertSeconds(2741, " 45:41 ");
        assertSeconds(2741, "\t45:41\n");
    }

    @Test
    public void parsesDurationsWithPeriods() {
        assertSeconds(2669, "44.29");
        assertSeconds(5469, "1.31.09");
    }

    @Test
    public void parsesNonLatinDigits() {
        assertSeconds(2741, "\u0664\u0665:\u0664\u0661");
    }

    @Test
    public void ignoresTextsThatAreNotDurations() {
        assertSeconds(0, "");
        assertSeconds(0, "LIVE");
        assertSeconds(0, "Scheduled");
        assertSeconds(0, "45");
        assertSeconds(0, "4K");
        assertSeconds(0, "1.2K");
        assertSeconds(0, "249 episodes");
        assertSeconds(0, "45 minutes, 41 seconds");
        assertSeconds(0, ":");
        assertSeconds(0, "1:");
        assertSeconds(0, "1:23:45:67");
        assertSeconds(0, ":45");
        assertSeconds(0, "1..2");
        assertSeconds(0, "1:2:");
        assertSeconds(0, "   ");
    }

    @Test
    public void comparesWithRange() {
        assertTrue(VideoDurationFilter.isOutsideRange(599, 10, 0));
        assertFalse(VideoDurationFilter.isOutsideRange(600, 10, 0));
        assertFalse(VideoDurationFilter.isOutsideRange(600, 0, 10));
        assertTrue(VideoDurationFilter.isOutsideRange(601, 0, 10));
        assertFalse(VideoDurationFilter.isOutsideRange(600, 10, 10));
        assertFalse(VideoDurationFilter.isOutsideRange(0, 10, 0));
        assertFalse(VideoDurationFilter.isOutsideRange(600, 0, 0));
        assertFalse(VideoDurationFilter.isOutsideRange(600, 0, Long.MAX_VALUE));
        assertTrue(VideoDurationFilter.isOutsideRange(600, Long.MAX_VALUE, 0));
    }

    @Test
    public void readsTheDurationOfBothLayouts() {
        assertEquals(2741, durationOf(classic("45:41")));
        // Other badges of the thumbnail, such as "4K", are not the duration.
        assertEquals(2741, durationOf(card(List.of("4K", "45:41"))));
        assertEquals(0, VideoDurationFilter.getDurationSeconds(ElementModel.getDefaultInstance()));
    }

    @Test
    public void hidesTheVideosShorterThanTheMinimumInBothLayouts() throws Exception {
        assertTrue(isFiltered(CLASSIC_ROOT, classic("9:59").toByteArray()));
        assertTrue(isFiltered(CARD_ROOT, card(List.of("9:59")).toByteArray()));
        assertTrue(isFiltered(CLASSIC_ROOT, classic("0:30").toByteArray()));

        assertFalse(isFiltered(CLASSIC_ROOT, classic("10:01").toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, card(List.of("2:03:04")).toByteArray()));
    }

    @Test
    public void hidesTheVideosLongerThanTheMaximumInBothLayouts() throws Exception {
        setLimits(0, 10);

        assertTrue(isFiltered(CLASSIC_ROOT, classic("10:01").toByteArray()));
        assertTrue(isFiltered(CARD_ROOT, card(List.of("1:02:03")).toByteArray()));

        assertFalse(isFiltered(CLASSIC_ROOT, classic("9:59").toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, card(List.of("0:30")).toByteArray()));
    }

    @Test
    public void keepsTheVideosThatLastExactlyTheLimits() throws Exception {
        setLimits(10, 10);

        assertFalse(isFiltered(CLASSIC_ROOT, classic("10:00").toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, card(List.of("10:00")).toByteArray()));
        assertTrue(isFiltered(CLASSIC_ROOT, classic("9:59").toByteArray()));
        assertTrue(isFiltered(CARD_ROOT, card(List.of("10:01")).toByteArray()));
    }

    @Test
    public void readsTheDurationOfEveryLanguageOfTheBadge() throws Exception {
        setLimits(45, 0);

        // Danish and Finnish use a period, and Arabic uses its own digits.
        assertTrue(isFiltered(CLASSIC_ROOT, classic("44.29").toByteArray()));
        assertTrue(isFiltered(CARD_ROOT, card(List.of("\u0664\u0664:\u0662\u0669")).toByteArray()));
        assertFalse(isFiltered(CLASSIC_ROOT, classic("45.41").toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, card(List.of("\u0664\u0665:\u0664\u0661")).toByteArray()));
    }

    @Test
    public void keepsTheVideosWithoutADuration() throws Exception {
        setLimits(1, 1);

        // Live streams, scheduled videos, videos without the badge, playlists and Shorts.
        assertFalse(isFiltered(CLASSIC_ROOT, classic("LIVE").toByteArray()));
        assertFalse(isFiltered(CLASSIC_ROOT, classic("").toByteArray()));
        assertFalse(isFiltered(CLASSIC_ROOT, classic(null).toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, card(List.of()).toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, card(List.of("4K", "249 episodes")).toByteArray()));
        assertFalse(isFiltered("shorts_video_cell.eml|1a2b|CellType|", shortsCell().toByteArray()));
    }

    @Test
    public void ignoresPlaylistsAndMixesThatShowADurationLikeBadge() throws Exception {
        // Both would be hidden by the minimum of 10 minutes if they were videos.
        assertTrue(isFiltered(CARD_ROOT, card(List.of("5:00")).toByteArray()));
        assertTrue(isFiltered(CLASSIC_ROOT, classic("5:00").toByteArray()));

        assertFalse(isFiltered(CARD_ROOT, typedCard(PLAYLIST_CONTENT_TYPE, List.of("5:00")).toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, cardWithCollectionImage(List.of("5:00")).toByteArray()));
        for (ClassicCollectionFlag flag : ClassicCollectionFlag.values()) {
            assertFalse(flag.name(), isFiltered(CLASSIC_ROOT, classicCollection(flag, "5:00").toByteArray()));
        }
    }

    @Test
    public void ignoresCardsThatAreNotTypedAsVideos() throws Exception {
        final int unknown = 0;
        final int shortVideo = 3;

        assertFalse(isFiltered(CARD_ROOT, typedCard(unknown, List.of("5:00")).toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, typedCard(shortVideo, List.of("5:00")).toByteArray()));
    }

    @Test
    public void readsTheVideoOfAContainerOfTheOlderLayouts() throws Exception {
        assertTrue(isFiltered("video_with_context.eml|1a2b|CellType|", container(classic("5:00")).toByteArray()));
        assertFalse(isFiltered("video_with_context.eml|1a2b|CellType|", container(shortsCell()).toByteArray()));
    }

    @Test
    public void readsTheRootOfEveryTemplateOfTheVideos() throws Exception {
        for (String root : new String[]{
                "home_video_with_context.eml|1a2b|CellType|",
                "search_video_with_context.eml|1a2b|CellType|",
                "video_with_context.eml|1a2b|CellType|",
                "related_video_with_context.eml|1a2b|CellType|",
                "video_lockup_with_attachment.e|1a2b|CellType|",
                "lockup.e|1a2b|CellType|",
        }) {
            assertTrue(root, isFiltered(root, classic("5:00").toByteArray()));
        }
    }

    @Test
    public void readsNothingWithoutLimits() throws Exception {
        setLimits(0, 0);

        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));
        assertFalse(isFiltered(CARD_ROOT, UNEXPECTED_READ));
    }

    @Test
    public void readsOnlyTheRootOfTheVideo() throws Exception {
        // A video inside a shelf or inside another video is hidden through its own root, or not at all.
        assertFalse(isFiltered("horizontal_shelf.eml|1a2b|CellType|" + CARD_ROOT, UNEXPECTED_READ));
        assertFalse(isFiltered("horizontal_shelf.eml|1a2b|CellType|" + CLASSIC_ROOT, UNEXPECTED_READ));
        assertFalse(isFiltered(CLASSIC_ROOT + "ContainerType|thumbnail.eml|3c4d|", UNEXPECTED_READ));
    }

    @Test
    public void followsTheSwitchOfTheScreenThatIsShown() throws Exception {
        byte[] shortVideo = classic("5:00").toByteArray();

        selectNavigationButton(NavigationButton.HOME);
        assertTrue(isFiltered(CLASSIC_ROOT, shortVideo));
        selectNavigationButton(NavigationButton.SUBSCRIPTIONS);
        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));
        selectNavigationButton(NavigationButton.LIBRARY);
        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));

        setSwitches(false, false, true);
        selectNavigationButton(NavigationButton.HOME);
        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));
        selectNavigationButton(NavigationButton.SUBSCRIPTIONS);
        assertTrue(isFiltered(CARD_ROOT, card(List.of("5:00")).toByteArray()));
        selectNavigationButton(NavigationButton.LIBRARY);
        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));

        setSwitches(false, false, false);
        selectNavigationButton(NavigationButton.HOME);
        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));
    }

    @Test
    public void treatsTheVideosUnderThePlayingVideoLikeTheHomeFeed() throws Exception {
        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
        selectNavigationButton(NavigationButton.SUBSCRIPTIONS);
        byte[] shortVideo = classic("5:00").toByteArray();

        setSwitches(true, false, false);
        assertTrue(isFiltered(CLASSIC_ROOT, shortVideo));

        setSwitches(false, false, true);
        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));
    }

    private static long durationOf(Element element) {
        return VideoDurationFilter.getDurationSeconds(element.getType().getComponentType().getModel());
    }

    private static void setSwitches(boolean home, boolean search, boolean subscriptions) {
        Settings.HIDE_VIDEOS_BY_DURATION_HOME.save(home);
        Settings.HIDE_VIDEOS_BY_DURATION_SEARCH.save(search);
        Settings.HIDE_VIDEOS_BY_DURATION_SUBSCRIPTIONS.save(subscriptions);
    }

    private static void setLimits(long minimumMinutes, long maximumMinutes) {
        Settings.HIDE_VIDEOS_BY_DURATION_MINIMUM.save(minimumMinutes);
        Settings.HIDE_VIDEOS_BY_DURATION_MAXIMUM.save(maximumMinutes);
    }

    private boolean isFiltered(String path, byte[] element) throws Exception {
        return FeedFilterHarness.isFiltered(filter, path, element);
    }

    private boolean isFiltered(String path, Buffer buffer) throws Exception {
        return FeedFilterHarness.isFiltered(filter, path, buffer);
    }
}
