package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fixtures are real hrefs captured on device (Amazon India 32.20.2.300,
 * {@code ZA222LFHLJ}): filter taps pushState the {@code rh} value, Clear drops
 * it, and a minimal {@code k}+{@code rh} URL loads with Amazon's own badges.
 */
public class AmazonFiltersTest {

    private static final String FRESH =
        "https://www.amazon.in/s?ref=nb_sb_noss_2&k=kurta&rh=i%3Aaps%2Ck%3Akurta"
            + "&crid=U0DNA0QBQXHQ&sprefix=kurta%2Caps%2C470";
    private static final String FRESH_NORMALIZED =
        "https://www.amazon.in/s?k=kurta&crid=U0DNA0QBQXHQ&sprefix=kurta%2Caps%2C470&ref=nb_sb_noss_2";
    private static final String WOMEN =
        "https://www.amazon.in/s?k=kurta&rh=p_n_g-101015233022111%3A207199034031&dc"
            + "&crid=3PVBJZ4AHCAYX&qid=1796813460&rnid=207199033031"
            + "&sprefix=kurta%2Caps%2C423&ref=scx_alster_rib_mobile_fp_3"
            + "&ds=v1%3AWvX%2B44BqMMzwqweVtPBtgcuoQQ7c6e6RSgiEi851MEc";
    private static final String FOUR_STAR_AND_BLACK =
        "https://www.amazon.in/s?k=kurta&rh=p_72%3A1318476031%2Cp_n_size_two_browse-vebin%3A1975317031"
            + "&dc&crid=3PVBJZ4AHCAYX&qid=1796813495&rnid=1974754031"
            + "&sprefix=kurta%2Caps%2C423&ref=scx_alster_rib_mobile_fp_s_7"
            + "&ds=v1%3AUZVXnvK3yRuzfmWA8xW767s%2BbfhudcAYcl6SOaIeLr0";
    private static final String BLACK_AND_WHITE =
        "https://www.amazon.in/s?k=kurta&rh=p_n_size_two_browse-vebin%3A1975317031%257C1975332031"
            + "&dc&crid=LZNTK5EAA2PG&qid=1796813822&rnid=1974754031"
            + "&sprefix=kurta%2Caps%2C437&ref=scx_alster_rib_mobile_fp_s_8"
            + "&ds=v1%3A7lYY5hJlWpKPXDbD%2B9ws2DWzXzYKWYPy54LA9V8ZUlY";
    private static final String CLEARED =
        "https://www.amazon.in/s?k=kurta&dplnk=Y&dplnkId=f1f4b23f-1135-44a8-8e6a-7c99c9cf4620"
            + "&qid=1796813647&ref=sr_ex_all_filters&ds=v1%3Axl8vPdRM9TAtitGPhwvG%2Fps8eHvYevpg2MXtn534Zqc";
    private static final String BASE = "https://www.amazon.in/s?k=kurta";

    @Before
    public void reset() {
        FilterMemory.forTest();
    }

    @Test
    public void freshSearchSentinelRhCountsAsNoFilters() {
        AmazonFilters.Parsed p = AmazonFilters.parse(FRESH);
        assertEquals("kurta", p.key);
        assertNull(p.raw);
        assertEquals(BASE, p.baseUrl);

        assertNull(AmazonFilters.parse(FRESH_NORMALIZED).raw);
        assertNull(AmazonFilters.parse(CLEARED).raw);
    }

    @Test
    public void parsesSingleCombinedAndMultiValueRh() {
        assertEquals("p_n_g-101015233022111:207199034031", AmazonFilters.parse(WOMEN).raw);
        assertEquals("p_72:1318476031,p_n_size_two_browse-vebin:1975317031",
            AmazonFilters.parse(FOUR_STAR_AND_BLACK).raw);
        // The multi-value pipe arrives double-encoded (%257C) in the href.
        assertEquals("p_n_size_two_browse-vebin:1975317031|1975332031",
            AmazonFilters.parse(BLACK_AND_WHITE).raw);
    }

    @Test
    public void nonSearchPagesDoNotParse() {
        assertNull(AmazonFilters.parse("https://www.amazon.in/dp/B0CXYZ1234?th=1"));
        assertNull(AmazonFilters.parse("https://www.amazon.in/"));
        assertNull(AmazonFilters.parse("https://www.amazon.in/s?k="));
        assertNull(AmazonFilters.parse("https://example.com/s?k=kurta"));
        assertNull(AmazonFilters.parse("not a url"));
    }

    @Test
    public void buildUrlIsTheMinimalVerifiedShape() {
        String raw = "p_72:1318476031,p_n_size_two_browse-vebin:1975317031|1975332031";
        assertEquals(BASE + "&rh=p_72%3A1318476031%2Cp_n_size_two_browse-vebin%3A1975317031%7C1975332031",
            AmazonFilters.buildUrl(BASE, raw));
        assertEquals(BASE, AmazonFilters.buildUrl(BASE, null));
        assertEquals(BASE, AmazonFilters.buildUrl(BASE + "&rh=p_72%3A1318476031", null));
        // And the built URL parses back to the same canonical raw.
        assertEquals(raw, AmazonFilters.parse(AmazonFilters.buildUrl(BASE, raw)).raw);
    }

    @Test
    public void itemLabelsGroupsAndRemoval() {
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put("p_n_size_two_browse-vebin:1975317031", "Black");
        labels.put("p_n_size_two_browse-vebin:1975332031", "White");
        FilterMemory.noteAmazonLabels(labels);

        String raw = "p_72:1318476031,p_n_size_two_browse-vebin:1975317031|1975332031";
        FilterMemory.put("amazon", "kurta", raw);
        FilterMemory.setActive("amazon", "kurta", raw, BASE);

        List<FilterMemory.FilterItem> items = FilterMemory.activeItems();
        assertEquals(2, items.size());
        assertEquals(3, FilterMemory.activeSelectionCount());
        assertEquals("Customer Reviews", items.get(0).category);
        assertEquals("Customer Reviews: 4★ & Up", items.get(0).label);
        assertEquals("Colour", items.get(1).category);
        assertEquals("Colour: Black, White", items.get(1).label);

        FilterMemory.removeActiveValue(1, 0);
        assertEquals("p_72:1318476031,p_n_size_two_browse-vebin:1975332031", FilterMemory.activeRaw());
        assertEquals(BASE + "&rh=p_72%3A1318476031%2Cp_n_size_two_browse-vebin%3A1975332031",
            FilterMemory.buildReloadUrl(BASE, "amazon", FilterMemory.activeRaw()));

        FilterMemory.removeActiveItem(0);
        assertEquals("p_n_size_two_browse-vebin:1975332031", FilterMemory.activeRaw());

        FilterMemory.removeActiveItem(0);
        assertEquals(0, FilterMemory.activeCount());
        assertNull(FilterMemory.activeRaw());
        assertEquals(BASE, FilterMemory.activeBaseUrl());
        assertEquals(BASE, FilterMemory.buildReloadUrl(BASE, "amazon", null));
    }

    @Test
    public void priceFacetValuesArePaiseRanges() {
        FilterMemory.setActive("amazon", "kurta", "p_36:40000-60000", BASE);
        assertEquals("Price: ₹400 – ₹600", FilterMemory.activeItems().get(0).label);
        FilterMemory.setActive("amazon", "kurta", "p_36:-40000", BASE);
        assertEquals("Price: Under ₹400", FilterMemory.activeItems().get(0).label);
        FilterMemory.setActive("amazon", "kurta", "p_36:100000-", BASE);
        assertEquals("Price: Over ₹1,000", FilterMemory.activeItems().get(0).label);
    }

    @Test
    public void pageStateCapturesClearsAndFallsBack() {
        // Applying a filter in-page remembers it under the normalized query.
        assertNull(AmazonFilters.handlePageState(WOMEN, "{}", false));
        assertEquals("p_n_g-101015233022111:207199034031", FilterMemory.get("amazon", "kurta"));
        assertEquals(1, FilterMemory.activeCount());
        assertEquals(BASE, FilterMemory.activeBaseUrl());

        // A fresh unfiltered search for the same query redirects to the remembered URL.
        assertEquals(BASE + "&rh=p_n_g-101015233022111%3A207199034031",
            AmazonFilters.savedUrlFor(FRESH_NORMALIZED));
        assertEquals(BASE + "&rh=p_n_g-101015233022111%3A207199034031",
            AmazonFilters.handlePageState(FRESH_NORMALIZED, "{}", true));
        // ...but a filtered page never redirects, and another query is untouched.
        assertNull(AmazonFilters.savedUrlFor(WOMEN));
        assertNull(AmazonFilters.savedUrlFor("https://www.amazon.in/s?k=shirts"));

        // Clearing in the sheet (non-initial href without rh) forgets the filters.
        assertNull(AmazonFilters.handlePageState(CLEARED, "{}", false));
        assertNull(FilterMemory.get("amazon", "kurta"));
        assertEquals(0, FilterMemory.activeCount());

        // Leaving search clears only the display state; the memory survives.
        AmazonFilters.handlePageState(WOMEN, "{}", false);
        assertNull(AmazonFilters.handlePageState("https://www.amazon.in/dp/B0CXYZ1234", "{}", false));
        assertEquals(0, FilterMemory.activeCount());
        assertTrue(FilterMemory.get("amazon", "kurta") != null);
    }

    @Test
    public void learnedLabelsAreRememberedAndStarsStayHardcoded() {
        AmazonFilters.handlePageState(WOMEN,
            "{\"p_n_g-101015233022111:207199034031\":\"Women\",\"p_72:1318476031\":\"& Up\"}", false);
        assertEquals("Gender: Women", FilterMemory.activeItems().get(0).label);

        FilterMemory.setActive("amazon", "kurta", "p_72:1318476031", BASE);
        assertEquals("Customer Reviews: 4★ & Up", FilterMemory.activeItems().get(0).label);
    }

    @Test
    public void searchKeyNormalizationMatchesAcrossForms() {
        assertEquals("kurta set",
            AmazonFilters.parse("https://www.amazon.in/s?k=Kurta+Set").key);
        assertEquals("kurta set",
            AmazonFilters.parse("https://www.amazon.in/s?k=kurta%20%20set").key);
        assertEquals("https://www.amazon.in/s?k=Kurta%20Set",
            AmazonFilters.parse("https://www.amazon.in/s?k=Kurta+Set").baseUrl);
    }
}
