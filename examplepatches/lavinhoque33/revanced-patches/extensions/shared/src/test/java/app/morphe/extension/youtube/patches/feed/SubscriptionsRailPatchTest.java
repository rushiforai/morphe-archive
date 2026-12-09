/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08
 */

package app.morphe.extension.youtube.patches.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class SubscriptionsRailPatchTest {
    private static final String SUBSCRIPTIONS = "FEsubscriptions";
    private static final String HOME = "FEwhat_to_watch";

    // The stock pane is 240dp, and the test device has the density 1, so a dp is a pixel.
    private static final int STOCK_WIDTH = 240;
    private static final int COMPACT_WIDTH = 144;

    private View pane;

    @Before
    public void initializeExtensionContext() {
        Context app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.45.90";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);

        pane = new FrameLayout(app);
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(true);
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR.save(false);
    }

    @After
    public void clearExtensionState() {
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(false);
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR.save(false);
    }

    private Object createRail(String page) {
        Object rail = new Object();
        SubscriptionsRailPatch.onRailOwner(rail, page);
        return rail;
    }

    private int widthOf(Object rail) {
        return SubscriptionsRailPatch.getRailWidth(STOCK_WIDTH, pane, rail);
    }

    @Test
    public void subscriptionsRailWithoutNamesIsCompact() {
        assertEquals(COMPACT_WIDTH, widthOf(createRail(SUBSCRIPTIONS)));
    }

    @Test
    public void railOfAnotherPageOrWithoutAPageKeepsTheStockWidth() {
        assertEquals(STOCK_WIDTH, widthOf(createRail(HOME)));
        assertEquals(STOCK_WIDTH, widthOf(createRail(null)));
        assertEquals(STOCK_WIDTH, widthOf(new Object()));
    }

    @Test
    public void railWithNamesOrWithoutTheWholeBarKeepsTheStockWidth() {
        Object rail = createRail(SUBSCRIPTIONS);

        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(false);
        assertEquals(STOCK_WIDTH, widthOf(rail));

        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(true);
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR.save(true);
        assertEquals(STOCK_WIDTH, widthOf(rail));
    }

    @Test
    public void railsBoundOnANarrowScreenHaveTheirOwnPagesWhenTheWidthIsFirstRead() {
        // Both are bound while the screen is narrow, so no width is read for either one.
        Object subscriptions = createRail(SUBSCRIPTIONS);
        Object home = createRail(HOME);
        Object other = new Object();

        // The screen gets wide: the first width of each rail is read now, in another order.
        assertEquals(STOCK_WIDTH, widthOf(home));
        assertEquals(STOCK_WIDTH, widthOf(other));
        assertEquals(COMPACT_WIDTH, widthOf(subscriptions));
    }

    @Test
    public void railShownAgainForAnotherPageTakesTheLastPage() {
        Object rail = createRail(SUBSCRIPTIONS);
        assertEquals(COMPACT_WIDTH, widthOf(rail));

        // The fragment keeps its rail and shows another page with it, and then the first page again.
        SubscriptionsRailPatch.onRailOwner(rail, HOME);
        assertEquals(STOCK_WIDTH, widthOf(rail));

        SubscriptionsRailPatch.onRailOwner(rail, SUBSCRIPTIONS);
        assertEquals(COMPACT_WIDTH, widthOf(rail));
    }

    @Test
    public void firstFeedSizeUsesTheCompactWidthOnlyForTheSubscriptionsPageWithoutNames() {
        assertEquals(COMPACT_WIDTH, SubscriptionsRailPatch.getSeedRailWidth(STOCK_WIDTH, SUBSCRIPTIONS));
        assertEquals(STOCK_WIDTH, SubscriptionsRailPatch.getSeedRailWidth(STOCK_WIDTH, HOME));
        assertEquals(STOCK_WIDTH, SubscriptionsRailPatch.getSeedRailWidth(STOCK_WIDTH, null));

        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(false);
        assertEquals(STOCK_WIDTH, SubscriptionsRailPatch.getSeedRailWidth(STOCK_WIDTH, SUBSCRIPTIONS));

        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(true);
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR.save(true);
        assertEquals(STOCK_WIDTH, SubscriptionsRailPatch.getSeedRailWidth(STOCK_WIDTH, SUBSCRIPTIONS));
    }

    @Test
    public void railOfTheSubscriptionsPageIsCompactWhenTheNamesAreHiddenAfterItWasBound() {
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(false);
        Object rail = createRail(SUBSCRIPTIONS);
        assertEquals(STOCK_WIDTH, widthOf(rail));

        createRail(HOME);
        Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.save(true);

        assertEquals(COMPACT_WIDTH, widthOf(rail));
    }

    @Test
    public void compactWidthIsNeverWiderThanTheStockWidth() {
        assertEquals(100, SubscriptionsRailPatch.compactWidth(100, 1f, 1f));
        assertEquals(COMPACT_WIDTH, SubscriptionsRailPatch.compactWidth(STOCK_WIDTH, 1f, 1f));
        assertEquals(STOCK_WIDTH, SubscriptionsRailPatch.compactWidth(STOCK_WIDTH, 1f, 4f));
    }

    @Test
    public void compactWidthFollowsDensityAndTheFontSizeUpFromTheDefault() {
        // 2048x1733 at 420dpi: 144dp are 378px, and the stock 240dp are 630px.
        assertEquals(378, SubscriptionsRailPatch.compactWidth(630, 2.625f, 1f));
        assertEquals(567, SubscriptionsRailPatch.compactWidth(630, 2.625f, 1.5f));
        assertEquals(378, SubscriptionsRailPatch.compactWidth(630, 2.625f, 0.85f));
    }

    private static final String BAR = "subscriptions_channel_bar.eml-fe|1cd2708c12472137|";
    private static final String LIST = "subscriptions_channel_bar_vertical.eml-fe|f20fbdf31d66724c|";

    private static boolean isListPath(String path) {
        return SubscriptionsRailPatch.isVerticalListPath(new StringBuilder(path));
    }

    @Test
    public void onlyTheFirstCollectionOfTheVerticalListIsTheListPath() {
        assertTrue(isListPath(BAR + LIST + "CellType|CollectionType|"));
        assertTrue(isListPath("subscriptions_channel_bar.eml|1c|subscriptions_channel_bar_vertical.eml|f2|"
                + "CellType|CollectionType|"));

        // The rows and their containers are in the list, but they are not its collection.
        assertFalse(isListPath(BAR + LIST + "CellType|CollectionType|CellType|"));
        assertFalse(isListPath(BAR + LIST + "CellType|CollectionType|CellType|"
                + "subscriptions_channel_bar_channel.eml-fe|8aa3f0ddd4f5e764|ContainerType|"));
        assertFalse(isListPath(BAR + LIST + "CellType|"));
        assertFalse(isListPath(BAR + LIST));
    }

    @Test
    public void collectionOutsideTheVerticalListOfTheBarIsNotTheListPath() {
        assertFalse(isListPath(""));
        assertFalse(isListPath("CellType|CollectionType|"));
        assertFalse(isListPath(LIST + "CellType|CollectionType|"));
        assertFalse(isListPath(BAR + "CellType|CollectionType|"));
        assertFalse(isListPath("shelf.eml-fe|1c|" + BAR + LIST + "CellType|CollectionType|"));
        assertFalse(isListPath(BAR + "subscriptions_channel_bar_horizontal.eml-fe|f2|CellType|CollectionType|"));
        assertFalse(isListPath(BAR + "subscriptions_sort_filter_menu.eml-fe|f2|CellType|CollectionType|"));
    }

    @Test
    public void elementsOfTheListPathNeedAHexId() {
        assertFalse(isListPath("subscriptions_channel_bar.eml-fe||" + LIST + "CellType|CollectionType|"));
        assertFalse(isListPath("subscriptions_channel_bar.eml-fe|xyz|" + LIST + "CellType|CollectionType|"));
        assertFalse(isListPath(BAR + "subscriptions_channel_bar_vertical.eml-fe|f2"));
        assertFalse(isListPath(BAR + "subscriptions_channel_bar_vertical.eml-fe|"));
        assertFalse(isListPath(BAR + "subscriptions_channel_bar_vertical.eml-fe"));
    }

    @Test
    public void onlyAStyleWithAFullWidthAndNoOtherWidthIsChanged() {
        // The list of the app has a mask of 0x109002 and the width 100%.
        assertTrue(SubscriptionsRailPatch.isFullWidthOnly(0x109002, 100f));
        assertTrue(SubscriptionsRailPatch.isFullWidthOnly(0x2, 100f));

        assertFalse(SubscriptionsRailPatch.isFullWidthOnly(0x109002, 50f));
        assertFalse(SubscriptionsRailPatch.isFullWidthOnly(0x109000, 100f));
        assertFalse(SubscriptionsRailPatch.isFullWidthOnly(0x109001, 100f));
        // A style that already has a minimum or a maximum width has been changed or is not the list.
        assertFalse(SubscriptionsRailPatch.isFullWidthOnly(0x109002 | 0x4, 100f));
        assertFalse(SubscriptionsRailPatch.isFullWidthOnly(0x109002 | 0x10, 100f));
        assertFalse(SubscriptionsRailPatch.isFullWidthOnly(0x109002 | 0x20, 100f));
    }

    @Test
    public void listMaxWidthIsTheNarrowPaneAndNothingWhenThePaneIsNotNarrower() {
        // 2048x1733 at 420dpi: the narrow pane is 378px, and the stock one is 630px.
        assertEquals(378, SubscriptionsRailPatch.listMaxWidth(630, 2.625f, 1f));
        assertEquals(567, SubscriptionsRailPatch.listMaxWidth(630, 2.625f, 1.5f));

        // The font is so large that the pane is the stock pane: the list keeps its width.
        assertEquals(0, SubscriptionsRailPatch.listMaxWidth(630, 2.625f, 1.7f));
        assertEquals(0, SubscriptionsRailPatch.listMaxWidth(100, 1f, 1f));
    }
}
