/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-22.
 */
package app.morphe.extension.shared.patches.components;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.ads.AdsPatch;
import app.morphe.extension.youtube.patches.components.AdsFilter;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ShoppingFilterTest {
    private boolean merchandise;
    private boolean banner;
    private boolean links;
    private boolean popups;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        merchandise = Settings.HIDE_MERCHANDISE_SHELF.get();
        banner = Settings.HIDE_VIEW_PRODUCTS.get();
        links = Settings.HIDE_SHOPPING_LINKS.get();
        popups = Settings.HIDE_PLAYER_POPUP_ADS.get();
    }

    @After
    public void restore() {
        Settings.HIDE_MERCHANDISE_SHELF.save(merchandise);
        Settings.HIDE_VIEW_PRODUCTS.save(banner);
        Settings.HIDE_SHOPPING_LINKS.save(links);
        Settings.HIDE_PLAYER_POPUP_ADS.save(popups);
    }

    @Test
    public void popupAdFilteringAllowsTheProductListButStillBlocksPromotions() {
        Settings.HIDE_PLAYER_POPUP_ADS.save(true);
        assertFalse(AdsPatch.hidePlayerPopupAds("PAproduct_list"));
        assertTrue(AdsPatch.hidePlayerPopupAds("jumpahead"));
        assertFalse(AdsPatch.hidePlayerPopupAds("engagement-panel-comments-section"));

        Settings.HIDE_PLAYER_POPUP_ADS.save(false);
        assertFalse(AdsPatch.hidePlayerPopupAds("jumpahead"));
    }

    @Test
    public void hidingTheOverlayAndMerchandiseKeepsRegularProductRows() {
        Settings.HIDE_MERCHANDISE_SHELF.save(true);
        Settings.HIDE_VIEW_PRODUCTS.save(true);
        Settings.HIDE_SHOPPING_LINKS.save(false);
        Filter filter = new AdsFilter();

        assertTrue(hidden(filter, "products_in_video_with_preview.eml-js-fe"));
        assertTrue(hidden(filter, "shopping_overlay.eml"));
        assertTrue(hidden(filter, "product_carousel.eml-fe"));
        assertFalse(hidden(filter, "styled_product_carousel.eml-fe"));
        assertFalse(hidden(filter, "styled_product_carousel_item.e-wb"));
        assertFalse(hidden(filter, "product_item.eml-fe"));
        assertFalse(hidden(filter, "shopping_description_shelf.eml-fe"));

        Settings.HIDE_SHOPPING_LINKS.save(true);
        Settings.HIDE_VIEW_PRODUCTS.save(false);
        assertTrue(hidden(filter, "shopping_description_shelf.eml-fe"));
        assertFalse(hidden(filter, "products_in_video_with_preview.eml-js-fe"));
        assertFalse(hidden(filter, "product_item.eml-fe"));
    }

    private static boolean hidden(Filter filter, String identifier) {
        for (StringFilterGroup group : filter.identifierCallbacks) {
            var match = group.check(identifier);
            if (match.isFiltered() && filter.isFiltered(identifier + "|", identifier, "", new byte[0], group,
                    Filter.FilterContentType.IDENTIFIER, match.getMatchedIndex())) return true;
        }
        return false;
    }
}
