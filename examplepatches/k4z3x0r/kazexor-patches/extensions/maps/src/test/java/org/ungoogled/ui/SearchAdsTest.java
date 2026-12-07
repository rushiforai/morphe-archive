package org.ungoogled.ui;

import static org.junit.Assert.*;

import java.util.Arrays;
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

    @Test
    public void filtersCase5AndCase10SponsoredRowsWhileKeepingOrganicRows() {
        FakeRow organic1 = new FakeRow(1, "Coffee Shop");
        FakeRow adRow = new FakeRow(5, "Sponsored Pin Ad");
        FakeRow organic2 = new FakeRow(2, "Restaurant");
        FakeRow sponsoredListing = new FakeRow(10, "Visit Site Sponsored Card");

        List<FakeRow> all = Arrays.asList(organic1, adRow, organic2, sponsoredListing);

        List<?> filtered = SearchAds.filter(all, true);
        assertEquals(2, filtered.size());
        assertSame(organic1, filtered.get(0));
        assertSame(organic2, filtered.get(1));

        List<?> unfiltered = SearchAds.filter(all, false);
        assertEquals(4, unfiltered.size());
    }
}
