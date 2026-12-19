package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

public class ListingReturnTest {

    @Before
    public void fresh() {
        RankedStore.clear();
        ListingReturn.reset();
        SortState.forTest(false, false);
    }

    @Test
    public void keyIgnoresReloadAndSortParametersButNotTheQuery() {
        String shirts = ListingReturn.key("/v3/layout/search/shirts");
        assertEquals(shirts, ListingReturn.key("/v3/layout/search/shirts?storeContext=myntra"));
        assertEquals(shirts, ListingReturn.key("/v3/layout/search/shirts?sort=morphe_most_rated&storeContext=myntra"));
        assertFalse(shirts.equals(ListingReturn.key("/v3/layout/search/shirtspants")));
        assertEquals(ListingReturn.key("/v3/layout/search/mens jeans"),
            ListingReturn.key("/v3/layout/search/mens-jeans"));
        assertEquals(ListingReturn.key("/v3/layout/search/mens jeans"),
            ListingReturn.key("/v3/layout/search/mens%20jeans"));
        // Other params (filters) describe a different result set.
        assertFalse(shirts.equals(ListingReturn.key("/v3/layout/search/shirts?f=Brand%3ARoadster")));
    }

    @Test
    public void linkReopensASearchOnly() {
        assertEquals("https://www.myntra.com/shirts", ListingReturn.link("/v3/layout/search/shirts"));
        assertEquals("https://www.myntra.com/mens%20jeans",
            ListingReturn.link("/v3/layout/search/mens jeans?storeContext=myntra"));
        assertEquals("https://www.myntra.com/mens%20jeans", ListingReturn.link("/v3/layout/search/mens%20jeans"));
        assertNull(ListingReturn.link("/v3/layout/search/"));
        assertNull(ListingReturn.link("/v3/layout/pdp/123"));
        assertNull(ListingReturn.link(null));
    }

    @Test
    public void aNewSearchStartsAFreshRankedListButAReloadKeepsIt() {
        ListingReturn.noteListing("/v3/layout/search/shirts");
        RankedStore.add(product("1"), 1);
        RankedStore.add(product("2"), 1);
        // Same search again (reload after Back, or a sort change): kept.
        ListingReturn.noteListing("/v3/layout/search/shirts?storeContext=myntra");
        assertEquals(2, RankedStore.size());
        // A different search: the old products are gone.
        ListingReturn.noteListing("/v3/layout/search/pants");
        assertEquals(0, RankedStore.size());
        RankedStore.add(product("3"), 1);
        assertEquals(1, RankedStore.size());
    }

    @Test
    public void firstListingEverDoesNotClearProductsAlreadyCollected() {
        RankedStore.add(product("1"), 1);
        ListingReturn.noteListing("/v3/layout/search/shirts");
        assertEquals(1, RankedStore.size());
    }

    @Test
    public void processClearsOnlyWhenAnotherSearchArrives() throws Exception {
        MyntraListing.process(listing("/v3/layout/search/shirts", true, 11, 12));
        assertEquals(2, RankedStore.size());
        // The same search again (reload, sort change): it adds, never clears.
        MyntraListing.process(listing("/v3/layout/search/shirts?storeContext=myntra", true, 13));
        assertEquals(3, RankedStore.size());
        MyntraListing.process(listing("/v3/layout/search/pants", true, 21));
        assertEquals(1, RankedStore.size());
    }

    @Test
    public void armingFollowsTheLatestListingAndLeavingForAnotherSearchDisarms() {
        assertNull(armed());
        ListingReturn.noteListing("/v3/layout/search/shirts");
        ListingReturn.armFromRanked();
        assertEquals("https://www.myntra.com/shirts", armed());
        ListingReturn.noteListing("/v3/layout/search/shirts?storeContext=myntra");
        assertEquals("https://www.myntra.com/shirts", armed());
        ListingReturn.noteListing("/v3/layout/search/pants");
        assertNull(armed());
        assertFalse(ListingReturn.armed());
    }

    @Test
    public void flipkartQueryReadsOnlySearchPages() {
        assertEquals("earbuds", ListingReturn.flipkartQuery("/search?q=earbuds&page=2"));
        assertEquals("mens jeans", ListingReturn.flipkartQuery(
            "https://www.flipkart.com/search?otracker=x&q=mens%20jeans&sort=popularity"));
        assertEquals("mens jeans", ListingReturn.flipkartQuery("/search?q=mens+jeans"));
        assertNull(ListingReturn.flipkartQuery("/search?page=2"));
        assertNull(ListingReturn.flipkartQuery("/earbuds/p/itm123?pid=ABC&q=x"));
        assertNull(ListingReturn.flipkartQuery(null));
    }

    @Test
    public void flipkartNewSearchClearsButPagingAndSortKeep() {
        ListingReturn.noteFlipkartPage("/search?q=earbuds");
        RankedStore.add(product("1"), 1);
        ListingReturn.noteFlipkartPage("/search?q=earbuds&page=2");
        ListingReturn.noteFlipkartPage("/search?q=Earbuds&sort=price_asc");
        assertEquals(1, RankedStore.size());
        // A product page in between is not a search.
        ListingReturn.noteFlipkartPage("/x/p/itm1?pid=ABC");
        assertEquals(1, RankedStore.size());
        ListingReturn.noteFlipkartPage("/search?q=laptops");
        assertEquals(0, RankedStore.size());
    }

    @Test
    public void flipkartRanksOpenedFromTheSheetReturnToThatSearch() {
        ListingReturn.noteFlipkartPage("/search?q=mens%20jeans&page=1");
        ListingReturn.armFromRanked();
        assertEquals("https://www.flipkart.com/search?q=mens%20jeans", armed());
        ListingReturn.noteFlipkartPage("/search?q=laptops");
        assertNull(armed());
    }

    @Test
    public void meeshoSearchTermIdentifiesTheSearchAndFeedsWithoutOneAreIgnored() {
        ListingReturn.noteMeeshoSearch("shirt");
        RankedStore.add(product("1"), 1);
        ListingReturn.noteMeeshoSearch("Shirt ");
        ListingReturn.noteMeeshoSearch("");
        ListingReturn.noteMeeshoSearch(null);
        assertEquals(1, RankedStore.size());
        ListingReturn.noteMeeshoSearch("pant");
        assertEquals(0, RankedStore.size());
    }

    @Test
    public void meeshoOpenedFromTheSheetReturnsToItsSearch() {
        ListingReturn.noteMeeshoSearch("Mens Jeans");
        ListingReturn.armFromRanked();
        assertEquals("https://www.meesho.com/search?q=mens%20jeans", armed());
    }

    private static String armed() {
        return ListingReturn.armedLinkForTest();
    }

    private static Product product(String id) {
        return new Product(id, "P" + id, 100, 4.5, 100, "https://www.myntra.com/" + id, null);
    }

    private static String listing(String uri, boolean first, int... ids) throws Exception {
        JSONArray components = new JSONArray();
        for (int id : ids) {
            JSONObject data = new JSONObject().put("productId", id)
                .put("ratingInfo", new JSONObject().put("rating", 4.5).put("count", "1.2k"));
            components.put(new JSONObject().put("id", String.valueOf(id))
                .put("itemData", new JSONObject().put("widgetType", "PRODUCT_TILE").put("data", data)));
        }
        JSONObject root = new JSONObject().put("uri", uri).put("components", components)
            .put("paginationContext", new JSONObject().put("pageSize", 20));
        if (first) root.put("filterOptions", new JSONArray());
        // Padding keeps it over the 64-char floor MyntraListing.process applies.
        root.put("pad", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        return root.toString();
    }
}
