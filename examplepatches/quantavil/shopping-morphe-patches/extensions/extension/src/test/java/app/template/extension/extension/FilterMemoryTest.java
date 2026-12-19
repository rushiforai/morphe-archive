package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class FilterMemoryTest {

    @Before
    public void reset() {
        FilterMemory.forTest();
    }

    @Test
    public void stripsHexFromEveryColorValueAndExtractsSwatches() {
        String f = "Color%3ABlack_36454f%2CBlue_0074D9%2CBrown_8b4513";
        FilterMemory.setActive("myntra", "search/tshirt", f, "https://www.myntra.com/tshirt");

        List<FilterMemory.FilterItem> items = FilterMemory.activeItems();
        assertEquals(1, items.size());
        FilterMemory.FilterItem color = items.get(0);
        assertEquals("Color", color.category);
        assertEquals("Color: Black, Blue, Brown", color.label);
        assertEquals(3, color.values.size());

        assertEquals("Black", color.values.get(0).label);
        assertEquals(Integer.valueOf(0xFF36454F), color.values.get(0).swatchColor);
        assertEquals("Blue", color.values.get(1).label);
        assertEquals(Integer.valueOf(0xFF0074D9), color.values.get(1).swatchColor);
        assertEquals("Brown", color.values.get(2).label);
        assertEquals(Integer.valueOf(0xFF8B4513), color.values.get(2).swatchColor);
    }

    @Test
    public void prettifiesRangesAndFacets() {
        String f = "size_facet%3AM%2FL%3A%3Adiscount_range%3A30.0%20TO%20100.0"
            + "%3A%3Aprice_range%3A0.0%20TO%20999.0%3A%3Arating_range%3A4.0%20TO%205.0";
        FilterMemory.setActive("myntra", "search/tshirt", f);

        List<FilterMemory.FilterItem> items = FilterMemory.activeItems();
        assertEquals(4, items.size());
        assertEquals("Size: M/L", items.get(0).label);
        assertEquals("Discount: 30%+ off", items.get(1).label);
        assertEquals("Price: ₹0 – ₹999", items.get(2).label);
        assertEquals("Rating: 4★ & above", items.get(3).label);
    }

    @Test
    public void removingSingleValueKeepsSiblingsAndBaseUrl() {
        String f = "size_facet%3AM%2FL%3A%3AColor%3ABlack_36454f%2CBlue_0074D9%2CBrown_8b4513";
        FilterMemory.put("myntra", "search/tshirt", f);
        FilterMemory.setActive("myntra", "search/tshirt", f, "https://www.myntra.com/tshirt");

        // Remove middle color ("Blue")
        FilterMemory.removeActiveValue(1, 1);

        assertEquals(2, FilterMemory.activeCount());
        assertEquals(3, FilterMemory.activeSelectionCount());
        assertEquals("Color: Black, Brown", FilterMemory.activeItems().get(1).label);
        assertEquals("https://www.myntra.com/tshirt", FilterMemory.activeBaseUrl());

        // Remove remaining 2 colors one by one -> drops Color facet completely
        FilterMemory.removeActiveValue(1, 1);
        assertEquals("Color: Black", FilterMemory.activeItems().get(1).label);
        FilterMemory.removeActiveValue(1, 0);
        assertEquals(1, FilterMemory.activeCount());
        assertEquals("Size: M/L", FilterMemory.activeItems().get(0).label);

        // Remove last facet -> empties filters but keeps baseUrl for reload
        FilterMemory.removeActiveItem(0);
        assertEquals(0, FilterMemory.activeCount());
        assertNull(FilterMemory.activeRaw());
        assertEquals("https://www.myntra.com/tshirt", FilterMemory.activeBaseUrl());
    }

    @Test
    public void myntraSearchKeyAndQueryReplacementStayNormalized() {
        assertEquals("search/men tshirts", MyntraSortMenu.searchKey("/v3/layout/search/men-tshirts?sort=new"));
        assertEquals("search/men tshirts", MyntraSortMenu.searchKey("/v3/layout/search/men%20tshirts/"));
        assertEquals("search/men tshirts", MyntraSortMenu.navSearchKey("https://www.myntra.com/men-tshirts?src=bc"));
        assertEquals("search/men tshirts", MyntraSortMenu.navSearchKey("/search/men+tshirts"));

        assertEquals("/v3/layout/search/tshirt?sort=pop&f=Color%3ABlue_0074D9",
            MyntraSortMenu.setQueryParam("/v3/layout/search/tshirt?f=&sort=pop", "f", "Color%3ABlue_0074D9"));
        assertEquals("https://www.myntra.com/tshirt",
            MyntraSortMenu.setQueryParam("https://www.myntra.com/tshirt?f=Color%3ABlack", "f", null));
    }

    @Test
    public void parsesAndModifiesFlipkartFacetParams() {
        String uri = "/search?q=kurta&sid=search.flipkart.com"
            + "&p[]=facets.ideal_for%255B%255D%3DWomen"
            + "&p%5B%5D=facets.fabric%255B%255D%3DPure%2BCotton"
            + "&p[]=facets.fabric%255B%255D%3DCotton%2BBlend";

        assertEquals("kurta", FlipkartSortMenu.searchKey(uri));
        String extracted = FlipkartSortMenu.extractFilterParams(uri);
        assertEquals(
            "p[]=facets.ideal_for%255B%255D%3DWomen"
                + "&p[]=facets.fabric%255B%255D%3DPure%2BCotton"
                + "&p[]=facets.fabric%255B%255D%3DCotton%2BBlend",
            extracted);

        String baseUrl = "https://www.flipkart.com" + FlipkartSortMenu.stripFilterParams(uri);
        assertEquals("https://www.flipkart.com/search?q=kurta&sid=search.flipkart.com", baseUrl);

        FilterMemory.put("flipkart", "kurta", extracted);
        FilterMemory.setActive("flipkart", "kurta", extracted, baseUrl);
        assertEquals(2, FilterMemory.activeCount());
        assertEquals(3, FilterMemory.activeSelectionCount());
        assertEquals("Gender", FilterMemory.activeItems().get(0).category);
        assertEquals("Gender: Women", FilterMemory.activeItems().get(0).label);
        assertEquals("Fabric", FilterMemory.activeItems().get(1).category);
        assertEquals("Fabric: Pure Cotton, Cotton Blend", FilterMemory.activeItems().get(1).label);

        FilterMemory.removeActiveValue(1, 0);
        assertEquals(2, FilterMemory.activeCount());
        assertEquals("Fabric: Cotton Blend", FilterMemory.activeItems().get(1).label);
        assertEquals(
            "https://www.flipkart.com/search?q=kurta&sid=search.flipkart.com"
                + "&p[]=facets.ideal_for%255B%255D%3DWomen"
                + "&p[]=facets.fabric%255B%255D%3DCotton%2BBlend",
            FilterMemory.buildReloadUrl(baseUrl, "flipkart", FilterMemory.activeRaw()));

        FilterMemory.removeActiveItem(0);
        assertEquals(1, FilterMemory.activeCount());
        FilterMemory.removeActiveItem(0);
        assertEquals(0, FilterMemory.activeCount());
        assertNull(FilterMemory.activeRaw());
        assertEquals(baseUrl, FilterMemory.buildReloadUrl(baseUrl, "flipkart", FilterMemory.activeRaw()));
    }

    @Test
    public void parsesAndModifiesMeeshoPayloads() {
        // Real captured payloads: labels.1=306 (Category Kurta Sets),
        // labels.9=443 (Gender Women).
        String p306 = "eyJmaWVsZCI6ImxhYmVscy4xIiwib3AiOiJpbiIsInZhbHVlIjoiMzA2In0=";
        String p443 = "eyJmaWVsZCI6ImxhYmVscy45Iiwib3AiOiJpbiIsInZhbHVlIjoiNDQzIn0=";
        String raw = p306 + "," + p443;
        String baseUrl = "https://www.meesho.com/search?q=kurta";

        java.util.Map<String, String> labels = new java.util.LinkedHashMap<>();
        labels.put("1", "Category");
        labels.put("9", "Gender");
        java.util.Map<String, String> values = new java.util.LinkedHashMap<>();
        values.put("306", "Kurta Sets");
        values.put("443", "Women");
        FilterMemory.noteMeeshoLabels(labels, values);

        FilterMemory.put("meesho", "kurta", raw);
        FilterMemory.setActive("meesho", "kurta", raw, baseUrl);
        assertEquals(2, FilterMemory.activeCount());
        assertEquals(2, FilterMemory.activeSelectionCount());
        assertEquals("Category: Kurta Sets", FilterMemory.activeItems().get(0).label);
        assertEquals("Gender: Women", FilterMemory.activeItems().get(1).label);

        // Reload for Meesho is the plain search URL: re-searching re-injects
        // whatever raw selection remains.
        assertEquals(baseUrl, FilterMemory.buildReloadUrl(baseUrl, "meesho", raw));

        FilterMemory.removeActiveItem(1);
        assertEquals(1, FilterMemory.activeCount());
        assertEquals(p306, FilterMemory.activeRaw());
        assertEquals("https://www.meesho.com/search?q=kurta", FilterMemory.activeBaseUrl());

        FilterMemory.removeActiveItem(0);
        assertEquals(0, FilterMemory.activeCount());
        assertNull(FilterMemory.activeRaw());
        assertEquals(baseUrl, FilterMemory.activeBaseUrl());
    }
}
