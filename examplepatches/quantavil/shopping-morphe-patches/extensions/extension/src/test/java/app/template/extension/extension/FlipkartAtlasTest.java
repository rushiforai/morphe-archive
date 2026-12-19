package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

/** Flipkart 9.15 ATLAS search feed: gridData_0 rows, nested ratings, Sponsored labels. */
public class FlipkartAtlasTest {

    @Before
    public void bothTogglesOn() {
        RankedStore.clear();
        ProductPage.clear();
        SortState.forTest(true, true);
    }

    private static final String GRID_VIEW = "ATLAS_PRODUCT_SUMMARY_GRID_ELECTRONICS";

    private static JSONObject card(String id, String reviewText, boolean sponsored) throws Exception {
        JSONObject text = new JSONObject()
            .put("ratingData_0", new JSONObject().put("value",
                new JSONObject().put("rating", 4.1).put("reviewText", reviewText)))
            .put("label_0", new JSONObject().put("value", new JSONObject().put("text", "Brand " + id)));
        if (sponsored) {
            text.put("label_2", new JSONObject().put("value", new JSONObject().put("text", "Sponsored")));
        }
        return new JSONObject().put("value", new JSONObject()
            // template placeholder that must not shadow the real rating
            .put("fk_electronics_grid_image_0", new JSONObject().put("value",
                new JSONObject().put("ratingData_0", new JSONObject())))
            .put("trackerData_0", new JSONObject().put("tracking", new JSONObject()
                .put("viewType", GRID_VIEW).put("productId", id)))
            .put("fk_electronics_grid_text_1", new JSONObject().put("value", text)));
    }

    private static JSONObject gridSlot(JSONObject... cards) throws Exception {
        JSONArray arr = new JSONArray();
        for (JSONObject c : cards) arr.put(c);
        return new JSONObject().put("widget", new JSONObject().put("data", new JSONObject()
            .put("dlsData", new JSONObject().put("gridData_0", new JSONObject().put("value", arr)))));
    }

    private static String productId(JSONObject card) {
        return card.optJSONObject("value").optJSONObject("trackerData_0")
            .optJSONObject("tracking").optString("productId");
    }

    private static String feed(JSONObject... slots) throws Exception {
        JSONArray arr = new JSONArray();
        for (JSONObject s : slots) arr.put(s);
        return new JSONObject().put("RESPONSE", new JSONObject().put("slots", arr)).toString();
    }

    @Test
    public void sortsAcrossRowsRemovesSponsoredAndKeepsRowSize() throws Exception {
        String in = feed(
            gridSlot(card("a", "| 44.9K+", false), card("b", "| 71.9K+", true)),
            gridSlot(card("c", "| 2.2L+", false), card("d", "| 3.9K+", false)),
            gridSlot(card("e", "| 1.2L+", true), card("f", "| 21.3K+", false)));

        JSONArray slots = new JSONObject(SortByRatingsHelper.processFlipkartResponseJson(in))
            .getJSONObject("RESPONSE").getJSONArray("slots");

        // organic, by count: c(220000) a(44900) f(21300) d(3900) -> two rows of two
        assertEquals(2, slots.length());
        JSONArray row1 = slots.optJSONObject(0).optJSONObject("widget").optJSONObject("data")
            .optJSONObject("dlsData").optJSONObject("gridData_0").optJSONArray("value");
        JSONArray row2 = slots.optJSONObject(1).optJSONObject("widget").optJSONObject("data")
            .optJSONObject("dlsData").optJSONObject("gridData_0").optJSONArray("value");
        assertEquals("c", productId(row1.optJSONObject(0)));
        assertEquals("a", productId(row1.optJSONObject(1)));
        assertEquals("f", productId(row2.optJSONObject(0)));
        assertEquals("d", productId(row2.optJSONObject(1)));
    }

    @Test
    public void sortOnlyKeepsSponsoredCardsInPlace() throws Exception {
        SortState.forTest(true, false);
        String in = feed(
            gridSlot(card("a", "| 10", false), card("s", "| 999", true)),
            gridSlot(card("b", "| 500", false), card("c", "| 90", false)));

        JSONArray slots = new JSONObject(SortByRatingsHelper.processFlipkartResponseJson(in))
            .getJSONObject("RESPONSE").getJSONArray("slots");

        JSONArray row1 = slots.optJSONObject(0).optJSONObject("widget").optJSONObject("data")
            .optJSONObject("dlsData").optJSONObject("gridData_0").optJSONArray("value");
        JSONArray row2 = slots.optJSONObject(1).optJSONObject("widget").optJSONObject("data")
            .optJSONObject("dlsData").optJSONObject("gridData_0").optJSONArray("value");
        // organic sorted: b(500) c(90) a(10); sponsored s stays in slot 1
        assertEquals("b", productId(row1.optJSONObject(0)));
        assertEquals("s", productId(row1.optJSONObject(1)));
        assertEquals("c", productId(row2.optJSONObject(0)));
        assertEquals("a", productId(row2.optJSONObject(1)));
    }

    private static JSONObject widgetWithAdLabel(String labelKey, String listKey) throws Exception {
        JSONObject dls = new JSONObject()
            .put(labelKey, new JSONObject().put("value", new JSONObject().put("text", "AD")));
        if (listKey != null) dls.put(listKey, new JSONObject().put("value", new JSONArray()));
        return new JSONObject().put("widget", new JSONObject().put("data",
            new JSONObject().put("dlsData", dls)));
    }

    @Test
    public void removesAnyNonGridWidgetLabelledAd() throws Exception {
        String in = feed(
            widgetWithAdLabel("label_1", null),
            widgetWithAdLabel("label_2", "horizontalListData_0"),
            gridSlot(card("a", "| 10", true), card("b", "| 20", false)));

        JSONArray slots = new JSONObject(SortByRatingsHelper.processFlipkartResponseJson(in))
            .getJSONObject("RESPONSE").getJSONArray("slots");

        // both AD widgets are gone; the grid row survives with its organic card
        assertEquals(1, slots.length());
        JSONArray row = slots.optJSONObject(0).optJSONObject("widget").optJSONObject("data")
            .optJSONObject("dlsData").optJSONObject("gridData_0").optJSONArray("value");
        assertEquals(1, row.length());
        assertEquals("b", productId(row.optJSONObject(0)));
    }

    @Test
    public void untouchedWhenBothTogglesAreOff() throws Exception {
        SortState.forTest(false, false);
        String in = feed(gridSlot(card("a", "| 10", false), card("b", "| 500", true)));
        assertSame(in, SortByRatingsHelper.processFlipkartResponseJson(in));
    }

    @Test
    public void removesPlaCarouselWidgetAndDoesNotLeakIntoRankedStore() throws Exception {
        JSONObject pla = new JSONObject().put("widget", new JSONObject().put("data", new JSONObject()
            .put("dlsData", new JSONObject()
                .put("horizontalListData_0", new JSONObject().put("value", new JSONArray()
                    .put(card("ad1", "| 99K+", false)).put(card("ad2", "| 88K+", false))))
                .put("serach_pla_ads_navigation_button_0", new JSONObject()))));
        String in = feed(pla, gridSlot(card("a", "| 10", false), card("b", "| 20", false)));

        JSONArray slots = new JSONObject(SortByRatingsHelper.processFlipkartResponseJson(in))
            .getJSONObject("RESPONSE").getJSONArray("slots");

        assertEquals(1, slots.length());
        assertTrue(slots.optJSONObject(0).toString().contains("gridData_0"));
        assertEquals(2, RankedStore.size());
    }

    @Test
    public void untouchedWhenNothingToDo() {
        String json = "{\"RESPONSE\":{\"pageMeta\":{\"x\":1}},\"pad\":\"" + "p".repeat(40) + "\"}";
        assertSame(json, SortByRatingsHelper.processFlipkartResponseJson(json));
    }

    @Test
    public void handlesSingleCardRowsNonObjectSlotsEmiFilterAndNaturalKeyOrder() throws Exception {
        SortState.forTest(SortState.Mode.COUNT, false, false);
        JSONObject richCard = card("p1", "| 500", false);
        JSONObject val = richCard.getJSONObject("value");
        JSONObject text = val.getJSONObject("fk_electronics_grid_text_1").getJSONObject("value");
        text.put("label_2", new JSONObject().put("value", new JSONObject().put("text", "Noise Buds")));
        text.put("label_10", new JSONObject().put("value", new JSONObject().put("text", "₹499/mo")));
        text.put("label_11", new JSONObject().put("value", new JSONObject().put("text", "₹1,299")));
        val.put("aa_extra", new JSONObject().put("value",
            new JSONObject().put("label_0", new JSONObject().put("value", new JSONObject().put("text", "Noise")))));

        JSONArray mixedRow = new JSONArray().put(org.json.JSONObject.NULL).put(richCard);
        JSONObject mixedSlot = new JSONObject().put("widget", new JSONObject().put("data", new JSONObject()
            .put("dlsData", new JSONObject().put("gridData_0", new JSONObject().put("value", mixedRow)))));
        String in = feed(mixedSlot, gridSlot(card("p2", "| 900", false)));

        JSONArray slots = new JSONObject(SortByRatingsHelper.processFlipkartResponseJson(in))
            .getJSONObject("RESPONSE").getJSONArray("slots");
        JSONArray firstRow = slots.getJSONObject(0).getJSONObject("widget").getJSONObject("data")
            .getJSONObject("dlsData").getJSONObject("gridData_0").getJSONArray("value");
        assertEquals(org.json.JSONObject.NULL, firstRow.get(0));
        assertEquals("p2", productId(firstRow.getJSONObject(1)));

        Product described = null;
        for (Product x : RankedStore.snapshot()) if ("p1".equals(x.id)) described = x;
        assertEquals("Brand p1 Noise Buds", described.title);
        assertEquals(1299.0, described.price, 0);
    }

    // ---- Flipkart 9.16 "protein powder" search capture: ratingData_1, horizontalListData_0 rows ----

    private static JSONObject card916(String id, double rating, String reviewText, boolean sponsored)
        throws Exception {
        JSONObject v = new JSONObject()
            .put("trackerData_0", new JSONObject().put("tracking", new JSONObject()
                .put("viewType", "ATLAS_PRODUCT_SUMMARY_GRID_BEAUTY_V2").put("productId", id)))
            .put("ratingData_1", new JSONObject().put("value",
                new JSONObject().put("rating", rating).put("reviewText", reviewText)))
            .put("label_3", new JSONObject().put("value", new JSONObject().put("text", "Brand " + id)));
        if (sponsored) {
            v.put("tagData_0", new JSONObject().put("value", new JSONObject().put("text", "Sponsored")));
        }
        return new JSONObject().put("value", v);
    }

    private static JSONObject row916(JSONObject... cards) throws Exception {
        JSONArray arr = new JSONArray();
        for (JSONObject c : cards) arr.put(c);
        return new JSONObject().put("widget", new JSONObject().put("data", new JSONObject()
            .put("dlsData", new JSONObject().put("horizontalListData_0",
                new JSONObject().put("value", arr)))));
    }

    private static String feed916() throws Exception {
        JSONObject plaAd = new JSONObject().put("widget", new JSONObject().put("data", new JSONObject()
            .put("dlsData", new JSONObject()
                .put("serach_pla_ads_navigation_button_0", new JSONObject())
                .put("label_1", new JSONObject().put("value", new JSONObject().put("text", "AD")))
                .put("horizontalListData_0", new JSONObject().put("value", new JSONArray()
                    .put(card916("plaA", 4.3, "| 9.0K", false)))))));
        return feed(
            plaAd,
            row916(card916("wellcore", 4.4, "| 1.4L+", true), card916("happy", 3.8, "| 81", true)),
            row916(card916("bigmuscles", 4.1, "| 1.2L+", false), card916("nakpro", 4.3, "| 35.9K+", false)),
            row916(card916("lowrated", 3.4, "| 5.0L+", false), card916("pro", 4.0, "| 1.7L+", false)));
    }

    private static String idAt(JSONArray slots, int slot, int card) throws Exception {
        return productId(slots.getJSONObject(slot).getJSONObject("widget").getJSONObject("data")
            .getJSONObject("dlsData").getJSONObject("horizontalListData_0")
            .getJSONArray("value").getJSONObject(card));
    }

    @Test
    public void flipkart916CardsWithRatingData1AreSortedFilteredAndAdsDropped() throws Exception {
        SortState.forTest(SortState.Mode.COUNT, true, true);

        JSONArray slots = new JSONObject(SortByRatingsHelper.processFlipkartResponseJson(feed916()))
            .getJSONObject("RESPONSE").getJSONArray("slots");

        // PLA carousel and the all-sponsored row are gone; "lowrated" (3.4*) is filtered out;
        // the rest are sorted by count: pro(1.7L) bigmuscles(1.2L) nakpro(35.9K).
        assertEquals(2, slots.length());
        assertEquals("pro", idAt(slots, 0, 0));
        assertEquals("bigmuscles", idAt(slots, 0, 1));
        assertEquals("nakpro", idAt(slots, 1, 0));
    }

    @Test
    public void flipkart916FeedFeedsTheRankedList() throws Exception {
        SortState.forTest(SortState.Mode.OFF, false, false);

        SortByRatingsHelper.processFlipkartResponseJson(feed916());

        boolean sawBigmuscles = false;
        for (Product x : RankedStore.snapshot()) if ("bigmuscles".equals(x.id)) sawBigmuscles = true;
        assertTrue(sawBigmuscles);
    }

    private static JSONObject text(String t) throws Exception {
        return new JSONObject().put("value", new JSONObject().put("text", t));
    }

    @Test
    public void flipkart916RankedTitleDoesNotRepeatTheBrand() throws Exception {
        SortState.forTest(SortState.Mode.OFF, false, false);
        String full = "BIGMUSCLES NUTRITION Premium Gold Whey Protein 1 kg, Kesar Kulfi";
        JSONObject card = card916("pid1", 4.1, "| 1.2L+", false);
        JSONObject v = card.getJSONObject("value");
        v.remove("label_3");
        v.put("label_0", text("BIGMUSCLES NUTRITION")).put("label_2", text(full))
            .put("label_3", text("43%")).put("label_4", text("\u20B92,699"))
            .put("label_5", text("\u20B91,550"))
            .put("hyperValueTag_0", new JSONObject().put("value",
                new JSONObject().put("label_0", text("\u20B91,550"))));

        SortByRatingsHelper.processFlipkartResponseJson(feed(row916(card, card916("x", 4.0, "| 9", false))));

        Product described = null;
        for (Product x : RankedStore.snapshot()) if ("pid1".equals(x.id)) described = x;
        assertEquals(full, described.title);
        assertEquals(1550.0, described.price, 0);
    }
}
