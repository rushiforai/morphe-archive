package org.ungoogled.ui;

import static org.junit.Assert.*;

import app.zaxor.extension.maps.ZaxorMapsPrefs;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class SearchAdsTest {
    public static final class FakeRow {
        public final int c;
        public final String label;

        FakeRow(int oneofCase, String label) {
            this.c = oneofCase;
            this.label = label;
        }
    }

    /** Mirrors Google Maps 26.49 Looi placemark: has boolean field `c` (NOT int) + `cG()` isAd predicate. */
    public static final class FakePlacemark {
        public final boolean c;
        private final boolean sponsored;
        public final String title;

        FakePlacemark(boolean flagC, boolean sponsored, String title) {
            this.c = flagC;
            this.sponsored = sponsored;
            this.title = title;
        }

        public boolean cG() {
            return sponsored;
        }
    }

    @Test
    public void filtersCase5AndCase10SponsoredRowsWhileKeepingOrganicRows() {
        FakeRow organic1 = new FakeRow(1, "Coffee Shop");
        FakeRow adRow = new FakeRow(5, "Sponsored Pin Ad");
        FakeRow organic2 = new FakeRow(2, "Restaurant");
        FakeRow sponsoredListing = new FakeRow(10, "Visit Site Sponsored Card");
        FakeRow organic3 = new FakeRow(8, "Unified Entity");

        List<FakeRow> all = Arrays.asList(organic1, adRow, organic2, sponsoredListing, organic3);

        List<?> filtered = SearchAds.filter(all, true, "cG");
        assertEquals(3, filtered.size());
        assertSame(organic1, filtered.get(0));
        assertSame(organic2, filtered.get(1));
        assertSame(organic3, filtered.get(2));

        List<?> unfiltered = SearchAds.filter(all, false, "cG");
        assertEquals(5, unfiltered.size());
    }

    @Test
    public void filtersSponsoredPlacemarksWithBooleanFieldCWithoutCrashing() {
        FakePlacemark organic = new FakePlacemark(true, false, "Organic Cafe");
        FakePlacemark sponsored = new FakePlacemark(false, true, "Sponsored Hotel");
        FakePlacemark organic2 = new FakePlacemark(false, false, "Organic Park");

        List<FakePlacemark> all = Arrays.asList(organic, sponsored, organic2);

        List<?> filtered = SearchAds.filter(all, true, "cG");
        assertEquals(2, filtered.size());
        assertSame(organic, filtered.get(0));
        assertSame(organic2, filtered.get(1));

        // Interleave unified row filtering and placemark filtering to confirm per-class cache never thrashes.
        List<FakeRow> rows = Arrays.asList(new FakeRow(2, "Organic"), new FakeRow(5, "Ad"), new FakeRow(10, "Sponsored Card"));
        assertEquals(1, SearchAds.filter(rows, true, "cG").size());
        assertEquals(2, SearchAds.filter(all, true, "cG").size());
    }

    @Test
    public void respectsMasterPauseAndHandlesNullOrEmptyLists() {
        boolean prevHide = Shapes.HIDE_ADS;
        boolean prevPause = ZaxorMapsPrefs.MASTER_PAUSED;
        try {
            List<FakeRow> rows = Arrays.asList(new FakeRow(2, "Organic"), new FakeRow(5, "Ad"));
            Shapes.HIDE_ADS = true;
            ZaxorMapsPrefs.MASTER_PAUSED = true;
            assertEquals(2, SearchAds.filter(rows).size());

            ZaxorMapsPrefs.MASTER_PAUSED = false;
            assertEquals(1, SearchAds.filter(rows).size());

            assertNull(SearchAds.filter(null, true, "cG"));
            assertTrue(SearchAds.filter(Collections.emptyList(), true, "cG").isEmpty());
        } finally {
            Shapes.HIDE_ADS = prevHide;
            ZaxorMapsPrefs.MASTER_PAUSED = prevPause;
        }
    }

    @Test
    public void watermarkPendingStackHandlesNullAndEmptyGracefully() {
        app.zaxor.extension.maps.MapsMapUiTweaks.applyPendingWatermarkVisibility();
        for (int i = 0; i < 12; i++) {
            app.zaxor.extension.maps.MapsMapUiTweaks.pushPendingWatermarkView(null);
        }
        for (int i = 0; i < 12; i++) {
            app.zaxor.extension.maps.MapsMapUiTweaks.applyPendingWatermarkVisibility();
        }
    }

    public static final class FakePlacemark2649 {
        private final boolean ad;
        public final String label;

        FakePlacemark2649(boolean ad, String label) {
            this.ad = ad;
            this.label = label;
        }

        public boolean cx() {
            return ad;
        }
    }

    @Test
    public void filtersMaps2649PlacemarksUsingResolvedHasAdMethod() {
        FakePlacemark2649 organic1 = new FakePlacemark2649(false, "Organic Cafe");
        FakePlacemark2649 sponsored = new FakePlacemark2649(true, "Sponsored Hotel");
        FakePlacemark2649 organic2 = new FakePlacemark2649(false, "Organic Bakery");

        List<FakePlacemark2649> all = Arrays.asList(organic1, sponsored, organic2);
        List<?> filtered = SearchAds.filterWithAdMethod(all, true, "cx");
        assertEquals(2, filtered.size());
        assertSame(organic1, filtered.get(0));
        assertSame(organic2, filtered.get(1));

        List<?> unfiltered = SearchAds.filterWithAdMethod(all, false, "cx");
        assertEquals(3, unfiltered.size());
    }
}
