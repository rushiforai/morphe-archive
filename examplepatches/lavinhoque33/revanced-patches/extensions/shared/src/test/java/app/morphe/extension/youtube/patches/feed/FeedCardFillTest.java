/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-10.
 * Written by lavinhoque33, 2026-11-04.
 */

package app.morphe.extension.youtube.patches.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FeedCardFillTest {
    private static final int ITEM_WIDTH = 1080;
    private static final int HORIZONTAL_PADDING = 30;
    private static final int VERTICAL_PADDING = 15;

    @Test
    public void videoZoneUsesTheThumbnailViewWhenItIsUsable() {
        assertEquals(589, FeedCardFill.getVideoZoneBottom(589, ITEM_WIDTH, HORIZONTAL_PADDING, VERTICAL_PADDING));
        // The thumbnail of a card that is not 16:9 keeps its own bottom.
        assertEquals(700, FeedCardFill.getVideoZoneBottom(700, ITEM_WIDTH, HORIZONTAL_PADDING, VERTICAL_PADDING));
    }

    @Test
    public void videoZoneIsTheSixteenByNineBoxWithoutAThumbnailView() {
        // 1020 px wide card: 573.75 px of video below the 15 px of padding, rounded up to cover the last row.
        assertEquals(589, FeedCardFill.getVideoZoneBottom(-1, ITEM_WIDTH, HORIZONTAL_PADDING, VERTICAL_PADDING));
        assertEquals(589, FeedCardFill.getVideoZoneBottom(0, ITEM_WIDTH, HORIZONTAL_PADDING, VERTICAL_PADDING));
        // A view that is as high as the padding has no content.
        assertEquals(589, FeedCardFill.getVideoZoneBottom(VERTICAL_PADDING, ITEM_WIDTH, HORIZONTAL_PADDING,
                VERTICAL_PADDING));
    }

    @Test
    public void videoZoneRoundsUpAndNeverCoversTheLastRowOfTheVideo() {
        // 16:9 of 1000 is 562.5.
        assertEquals(10 + 563, FeedCardFill.getVideoZoneBottom(-1, 1000 + 2 * 20, 20, 10));
        // Exact division is not rounded up.
        assertEquals(10 + 576, FeedCardFill.getVideoZoneBottom(-1, 1024 + 2 * 20, 20, 10));
    }

    @Test
    public void videoZoneOfAnItemNarrowerThanItsPaddingIsOnlyThePadding() {
        assertEquals(VERTICAL_PADDING, FeedCardFill.getVideoZoneBottom(-1, 40, HORIZONTAL_PADDING, VERTICAL_PADDING));
    }

    @Test
    public void fillStartsAtTheVideoZoneBottom() {
        assertEquals(589, FeedCardFill.getFillTop(15, 779, 589));
    }

    @Test
    public void fillKeepsItsOwnTopWhenThereIsNoVideoZoneAboveIt() {
        assertEquals(15, FeedCardFill.getFillTop(15, 779, 0));
        assertEquals(15, FeedCardFill.getFillTop(15, 779, 15));
    }

    @Test
    public void fillIsEmptyWhenTheVideoZoneReachesItsBottom() {
        assertEquals(779, FeedCardFill.getFillTop(15, 779, 779));
        assertEquals(779, FeedCardFill.getFillTop(15, 779, 2000));
    }

    @Test
    public void cardWithoutTheLabelIsACardOnlyWhenMarked() {
        assertTrue(FeedCardFill.isMarkedCardItem(true, false));
        assertFalse(FeedCardFill.isMarkedCardItem(false, false));
    }

    @Test
    public void rowOfShortsIsNeverACardEvenWithAStaleMark() {
        assertFalse(FeedCardFill.isMarkedCardItem(true, true));
        assertFalse(FeedCardFill.isMarkedCardItem(false, true));
    }

    @Test
    public void rowFilterOfARowOfTheCardIsKept() {
        assertFalse(FeedCardFill.isRowFilterStale(true, false, true, true, 1020, 96));
    }

    @Test
    public void rowFilterIsRemovedWhenTheViewIsGone() {
        assertTrue(FeedCardFill.isRowFilterStale(false, false, false, false, 0, 96));
    }

    @Test
    public void rowFilterIsRemovedWhenTheViewShowsAnotherDrawable() {
        assertTrue(FeedCardFill.isRowFilterStale(true, false, false, true, 1020, 96));
    }

    @Test
    public void rowFilterIsRemovedWhenTheViewIsNotInACardOfTheList() {
        assertTrue(FeedCardFill.isRowFilterStale(true, false, true, false, 1020, 96));
    }

    @Test
    public void rowFilterIsRemovedFromAViewThatBecameAnIcon() {
        // The mounted views of the row are reused as the 40 px icons of the buttons.
        assertTrue(FeedCardFill.isRowFilterStale(true, false, true, true, 40, 96));
        assertFalse(FeedCardFill.isRowFilterStale(true, false, true, true, 96, 96));
    }

    @Test
    public void rowFilterOfACardOfAnotherPageOfTheFeedIsKept() {
        // The empty list of another chip of the feed is updated after the list that tinted the row, and the
        // row is not one of its cards (#157: the band behind the metadata lost its tint every frame).
        assertFalse(FeedCardFill.isRowFilterStale(true, true, true, false, 1356, 96));
        // The list of the row decides once the row shows another drawable.
        assertFalse(FeedCardFill.isRowFilterStale(true, true, false, false, 1356, 96));
        // A row whose view is gone is removed by any list.
        assertTrue(FeedCardFill.isRowFilterStale(false, true, false, false, 0, 96));
    }

    @Test
    public void backdropRecoloredByTheThemeGivesItsColorToTheImages() {
        // The AMOLED dark theme draws the #212121 card black, while the blurred image fades into #212121.
        assertEquals(0xFF000000, FeedCardFill.getBackdropTint(0xFF212121, 0xFF000000));
        // A custom light theme color on the white card of the light theme.
        assertEquals(0xFFF2EFE6, FeedCardFill.getBackdropTint(0xFFFFFFFF, 0xFFF2EFE6));
    }

    @Test
    public void backdropWithTheColorOfTheAppKeepsTheImages() {
        // The stock dark theme and the white light theme keep the colors of the app.
        assertEquals(FeedCardFill.NO_TINT, FeedCardFill.getBackdropTint(0xFF212121, 0xFF212121));
        assertEquals(FeedCardFill.NO_TINT, FeedCardFill.getBackdropTint(0xFFFFFFFF, 0xFFFFFFFF));
    }

    @Test
    public void seeThroughBackdropIsLeftToItsOwnPatch() {
        // A page with ambient colors draws the card see-through, and hides the blurred image itself.
        assertEquals(FeedCardFill.NO_TINT, FeedCardFill.getBackdropTint(0xFF212121, 0x99212121));
        // A translucent color of the app, such as the list of the chapters.
        assertEquals(FeedCardFill.NO_TINT, FeedCardFill.getBackdropTint(0xFA212121, 0xFF000000));
    }

    @Test
    public void blurredImageBehindTheMetadataIsFound() {
        // Music video in the search results at 1080 px: 877 px item, 1016 px card, thumbnail bottom 587,
        // blurred image 1016x137 at 724, anchored to the row of the channel below a title of two lines.
        assertTrue(FeedCardFill.isMetadataBlur(1016, 137, 724, 1016, 877, 587));
        // Mix at 1440 px: 1257 px item, 1356 px card, thumbnail bottom 816, blurred image 1356x263 at 952.
        assertTrue(FeedCardFill.isMetadataBlur(1356, 263, 952, 1356, 1257, 816));
        // With a larger font the item and the metadata are higher, and the image still starts below.
        assertTrue(FeedCardFill.isMetadataBlur(1356, 300, 1040, 1356, 1340, 816));
        // Right below the thumbnail, where the image fades into the card at its bottom.
        assertTrue(FeedCardFill.isMetadataBlur(1016, 120, 587, 1016, 877, 587));
    }

    @Test
    public void thumbnailAvatarAndProgressBarAreNotTheBlurredImage() {
        // The thumbnail is higher, and it starts above its own bottom.
        assertFalse(FeedCardFill.isMetadataBlur(1016, 571, 16, 1016, 877, 587));
        // The avatar of the channel is narrow.
        assertFalse(FeedCardFill.isMetadataBlur(95, 95, 724, 1016, 877, 587));
        // The bar of the progress is as wide as the card, but thin.
        assertFalse(FeedCardFill.isMetadataBlur(1016, 6, 587, 1016, 877, 587));
        // The stack of a collection above the thumbnail.
        assertFalse(FeedCardFill.isMetadataBlur(1356, 28, 21, 1356, 1257, 816));
        // A card without a thumbnail has no blurred image of it.
        assertFalse(FeedCardFill.isMetadataBlur(1016, 137, 724, 1016, 877, -1));
    }

    @Test
    public void backdropOfTheBlurredImageIsTheBackgroundBehindItsTop() {
        // The background of the card from the thumbnail to the bottom of the card.
        assertTrue(FeedCardFill.isBackdropOf(1016, 587, 861, 1016, 724));
        // A background that starts with the image.
        assertTrue(FeedCardFill.isBackdropOf(1016, 724, 861, 1016, 724));
    }

    @Test
    public void otherBackgroundsAreNotTheBackdropOfTheBlurredImage() {
        // The background of a button of the card.
        assertFalse(FeedCardFill.isBackdropOf(117, 700, 784, 1016, 724));
        // A band that ends above the image, such as the background of the title.
        assertFalse(FeedCardFill.isBackdropOf(1016, 587, 724, 1016, 724));
        // A background below the top of the image.
        assertFalse(FeedCardFill.isBackdropOf(1016, 730, 861, 1016, 724));
    }
}
