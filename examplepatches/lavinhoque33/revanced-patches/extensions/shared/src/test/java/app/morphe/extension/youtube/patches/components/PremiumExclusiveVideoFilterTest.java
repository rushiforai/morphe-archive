/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.CARD_ROOT;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.CLASSIC_ROOT;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.UNEXPECTED_READ;
import static app.morphe.extension.youtube.patches.components.FeedFilterHarness.selectNavigationButton;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.PLAYLIST_CONTENT_TYPE;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.PREMIUM_BADGE_STYLE;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.card;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.classic;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.classicCollection;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.container;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.shortsCell;
import static app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.typedCard;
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
import app.morphe.extension.youtube.patches.components.FeedVideoElementFixtures.ClassicCollectionFlag;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * "Hide Premium-exclusive videos": the videos whose badge below the title has the typed Premium style, in the
 * classic layout and in the card layout. The elements below are synthetic, with the field numbers that the filter
 * reads, and are not captured buffers of an account.
 */
@RunWith(RobolectricTestRunner.class)
// Its own sandbox, so the app version and the settings of this test never reach the other suites.
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.patches.components.PremiumExclusiveVideoFilterTest")
public class PremiumExclusiveVideoFilterTest {
    /** Styles of other badges, such as the badge of the videos for members or "New". */
    private static final int[] OTHER_BADGE_STYLES = {0, 1, 2, 10, 12, 13};

    private PremiumExclusiveVideoFilter filter;

    @Before
    public void setUp() throws Exception {
        FeedFilterHarness.install("21.39.525");
        Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.save(true);

        filter = new PremiumExclusiveVideoFilter();
    }

    @After
    public void tearDown() {
        PlayerType.setFromString("NONE");
        Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.resetToDefault();
    }

    @Test
    public void hidesTheVideosWithThePremiumBadgeInBothLayouts() throws Exception {
        assertTrue(isFiltered(CLASSIC_ROOT, classic("45:41", PREMIUM_BADGE_STYLE).toByteArray()));
        assertTrue(isFiltered(CARD_ROOT, card(List.of("45:41"), PREMIUM_BADGE_STYLE).toByteArray()));
        assertTrue(isFiltered("lockup.e|1a2b|CellType|", card(List.of(), PREMIUM_BADGE_STYLE).toByteArray()));
        assertTrue(isFiltered("video_with_context.eml|1a2b|CellType|",
                classic(null, PREMIUM_BADGE_STYLE).toByteArray()));
    }

    @Test
    public void hidesTheVideoWhoseBadgesAreMixed() throws Exception {
        assertTrue(isFiltered(CLASSIC_ROOT, classic("45:41", 10, PREMIUM_BADGE_STYLE, 2).toByteArray()));
        assertTrue(isFiltered(CARD_ROOT, card(List.of("45:41"), 2, PREMIUM_BADGE_STYLE).toByteArray()));
    }

    @Test
    public void keepsTheVideosWithAnotherBadgeOrNone() throws Exception {
        for (int style : OTHER_BADGE_STYLES) {
            assertFalse("style " + style, isFiltered(CLASSIC_ROOT, classic("45:41", style).toByteArray()));
            assertFalse("style " + style, isFiltered(CARD_ROOT, card(List.of("45:41"), style).toByteArray()));
        }

        assertFalse(isFiltered(CLASSIC_ROOT, classic("45:41").toByteArray()));
        assertFalse(isFiltered(CARD_ROOT, card(List.of("45:41")).toByteArray()));
    }

    @Test
    public void keepsShortsAndElementsOfOtherModels() throws Exception {
        assertFalse(isFiltered("shorts_video_cell.eml|1a2b|CellType|", shortsCell().toByteArray()));
        assertFalse(isFiltered("video_with_context.eml|1a2b|CellType|", container(shortsCell()).toByteArray()));
    }

    @Test
    public void keepsPlaylistsAndMixesWhateverTheirBadges() throws Exception {
        assertFalse(isFiltered(CARD_ROOT,
                typedCard(PLAYLIST_CONTENT_TYPE, List.of("12"), PREMIUM_BADGE_STYLE).toByteArray()));
        for (ClassicCollectionFlag flag : ClassicCollectionFlag.values()) {
            byte[] collection = FeedVideoElementFixtures.withClassicMetadataBadge(
                    classicCollection(flag, "5:00").toByteArray(), PREMIUM_BADGE_STYLE);
            assertFalse(flag.name(), isFiltered(CLASSIC_ROOT, collection));
        }
    }

    @Test
    public void keepsFilteringAfterAFeedOfPremiumVideos() throws Exception {
        byte[] premium = card(List.of("45:41"), PREMIUM_BADGE_STYLE).toByteArray();
        for (int index = 0; index < 160; ++index) {
            assertTrue("Premium card " + index, isFiltered(CARD_ROOT, premium));
        }
    }

    @Test
    public void readsTheVideoOfAContainerOfTheOlderLayouts() throws Exception {
        assertTrue(isFiltered("video_with_context.eml|1a2b|CellType|",
                container(classic("45:41", PREMIUM_BADGE_STYLE)).toByteArray()));
    }

    @Test
    public void readsNothingWhileTheSettingIsOff() throws Exception {
        Settings.HIDE_PREMIUM_EXCLUSIVE_VIDEOS.save(false);

        assertFalse(isFiltered(CLASSIC_ROOT, UNEXPECTED_READ));
        assertFalse(isFiltered(CARD_ROOT, UNEXPECTED_READ));
        assertFalse(PremiumExclusiveVideoFilter.isHiddenPremiumVideo(
                classic("45:41", PREMIUM_BADGE_STYLE).toByteArray()));
    }

    @Test
    public void hidesTheVideosOnEveryScreen() throws Exception {
        byte[] premium = classic("45:41", PREMIUM_BADGE_STYLE).toByteArray();

        for (NavigationButton button : new NavigationButton[]{
                NavigationButton.HOME, NavigationButton.SUBSCRIPTIONS, NavigationButton.LIBRARY}) {
            selectNavigationButton(button);
            assertTrue(button.name(), isFiltered(CLASSIC_ROOT, premium));
        }

        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
        assertTrue(isFiltered(CLASSIC_ROOT, premium));
    }

    @Test
    public void readsOnlyTheRootOfTheVideo() throws Exception {
        assertFalse(isFiltered("horizontal_shelf.eml|1a2b|CellType|" + CARD_ROOT, UNEXPECTED_READ));
        assertFalse(isFiltered("horizontal_shelf.eml|1a2b|CellType|" + CLASSIC_ROOT, UNEXPECTED_READ));
        assertFalse(isFiltered(CARD_ROOT + "ContainerType|lockup_metadata.e|3c4d|", UNEXPECTED_READ));
    }

    @Test
    public void tellsTheCardLayoutTheVideosThatAreHidden() {
        assertTrue(PremiumExclusiveVideoFilter.isHiddenPremiumVideo(
                classic("45:41", PREMIUM_BADGE_STYLE).toByteArray()));
        assertTrue(PremiumExclusiveVideoFilter.isHiddenPremiumVideo(
                card(List.of("45:41"), PREMIUM_BADGE_STYLE).toByteArray()));
        assertFalse(PremiumExclusiveVideoFilter.isHiddenPremiumVideo(classic("45:41", 12).toByteArray()));
        assertFalse(PremiumExclusiveVideoFilter.isHiddenPremiumVideo(shortsCell().toByteArray()));
    }

    private boolean isFiltered(String path, byte[] element) throws Exception {
        return FeedFilterHarness.isFiltered(filter, path, element);
    }

    private boolean isFiltered(String path, Buffer buffer) throws Exception {
        return FeedFilterHarness.isFiltered(filter, path, buffer);
    }
}
