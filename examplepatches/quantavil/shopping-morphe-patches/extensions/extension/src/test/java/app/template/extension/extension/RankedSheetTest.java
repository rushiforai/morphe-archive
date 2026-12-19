package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** Colour-variant merging, thumbnails, the sheet's text helpers, theme accents and listing detection. */
public class RankedSheetTest {

    @Before
    public void reset() {
        RankedStore.clear();
        SortState.forTest(SortState.Mode.OFF, false, false);
    }

    private static Product p(String id, String title, double price, double rating, int count) {
        return new Product(id, title, price, rating, count, "https://example.test/" + id, null);
    }

    /* ------------------------------------------------------- colour variants */

    @Test
    public void colourVariantsOfOneStyleCollapseIntoTheBestPlacedRow() {
        // the pattern from the real listing: the same style shown once per colour
        List<Product> ranked = Arrays.asList(
            p("m1", "MONTREZ Men Straight Fit Jeans", 899, 4.2, 46300),
            p("u1", "Urbano Fashion Slim Jeans", 799, 4.1, 30100),
            p("m2", "Montrez  Men Straight-Fit Jeans", 899, 4.2, 46300),
            p("u2", "Urbano Fashion Slim Jeans", 799, 4.1, 30100),
            p("u3", "Urbano Fashion Slim Jeans", 849, 4.1, 30100),
            p("z", "Different Jeans", 999, 3.9, 2000));
        List<Ranker.Row> rows = Ranker.collapse(ranked);
        assertEquals(3, rows.size());
        assertEquals("m1", rows.get(0).product.id);
        assertEquals(1, rows.get(0).variants);
        assertEquals("u1", rows.get(1).product.id);
        assertEquals(2, rows.get(1).variants);
        assertEquals("z", rows.get(2).product.id);
        assertEquals(0, rows.get(2).variants);
    }

    @Test
    public void shadesInTheTitleDoNotSplitAStyleWithALargeSharedCount() {
        // real listing: same style per shade, titles differ only by the shade
        List<Ranker.Row> rows = Ranker.collapse(Arrays.asList(
            p("a", "MARS Edge of Desire Lip Liner Pencil - Choco Butter 14", 249, 4.6, 240600),
            p("b", "MARS Edge Of Desire Lip Liner Pencil - 1.4g - Deep Dawn 02", 249, 4.6, 240600),
            p("c", "SWISS BEAUTY Bold Matt Lip Liner - Dark Chocolate 12", 199, 4.6, 142300),
            p("d", "SWISS BEAUTY Bold Matt Lip Liner - Cherry Brown 6", 199, 4.6, 142300)));
        assertEquals(2, rows.size());
        assertEquals(1, rows.get(0).variants);
        assertEquals(1, rows.get(1).variants);
    }

    @Test
    public void smallCountsNeedTheWholeTitleToMatch() {
        List<Ranker.Row> rows = Ranker.collapse(Arrays.asList(
            p("a", "Roadster Straight Jeans - Blue", 700, 4.1, 237),
            p("b", "Roadster Slim Tee - Red", 400, 4.1, 237)));
        assertEquals(2, rows.size());
    }

    @Test
    public void sameNameButDifferentRatingsAreDifferentProducts() {
        List<Ranker.Row> rows = Ranker.collapse(Arrays.asList(
            p("a", "Slim Jeans", 500, 4.2, 100),
            p("b", "Slim Jeans", 500, 4.2, 250),
            p("c", "Slim Jeans", 500, 3.8, 100)));
        assertEquals(3, rows.size());
    }

    @Test
    public void productsWithNothingToCompareAreNeverMerged() {
        List<Ranker.Row> rows = Ranker.collapse(Arrays.asList(
            p("a", "Plain Tee", 300, -1, -1), p("b", "Plain Tee", 300, -1, -1)));
        assertEquals(2, rows.size());
        assertEquals(0, rows.get(0).variants);
    }

    @Test
    public void collapseKeepsTheRankedOrder() {
        List<Ranker.Row> rows = Ranker.collapse(Arrays.asList(
            p("a", "A", 1, 4.5, 90), p("b", "B", 1, 4.4, 80), p("a2", "A", 1, 4.5, 90), p("c", "C", 1, 4.0, 70)));
        assertEquals("a,b,c", rows.get(0).product.id + "," + rows.get(1).product.id + "," + rows.get(2).product.id);
    }

    /* ------------------------------------------------------------ thumbnails */

    @Test
    public void imageUrlIsKeptAndEmptyBecomesNull() {
        assertEquals("https://x.test/a.jpg", new Product("i", "t", 1, 4, 1, null, "https://x.test/a.jpg").imageUrl);
        assertNull(new Product("i", "t", 1, 4, 1, null, "").imageUrl);
        assertNull(new Product("i", "t", 1, 4, 1, null, null).imageUrl);
    }

    @Test
    public void placeholdersInImageLinksAreFilled() {
        assertEquals("https://assets.myntassets.com/h_320,q_70,w_240/v1/assets/images/1/a.jpg",
            ListingSorter.imageUrl("http://assets.myntassets.com/h_($height),q_($qualityPercentage),w_($width)/v1/assets/images/1/a.jpg"));
        assertEquals("https://rukminim2.flixcart.com/image/240/320/x/a.jpeg?q=70",
            ListingSorter.imageUrl("//rukminim2.flixcart.com/image/{@width}/{@height}/x/a.jpeg?q={@quality}"));
    }

    @Test
    public void findsTheFirstImageLinkWhereverTheSiteNestsIt() throws Exception {
        JSONObject nested = new JSONObject().put("productImage", new JSONObject()
            .put("ratingInfo", new JSONObject().put("rating", 4))
            .put("images", new JSONArray().put(new JSONObject().put("src", "https://cdn.test/p/1.webp"))));
        assertEquals("https://cdn.test/p/1.webp", ListingSorter.findImage(nested));

        JSONObject card = new JSONObject()
            .put("trackerData_0", new JSONObject().put("tracking", new JSONObject().put("productId", "X")))
            .put("image_1", new JSONObject().put("value", new JSONObject().put("dynamicImageValue",
                new JSONObject().put("url", "https://rukminim2.flixcart.com/image/{@width}/{@height}/k/a.jpeg"))));
        assertEquals("https://rukminim2.flixcart.com/image/240/320/k/a.jpeg", ListingSorter.findImage(card));
        assertNull(ListingSorter.findImage(new JSONObject().put("title", "no image here")));
    }

    @Test
    public void myntraTileCarriesItsImageIntoTheRankedStore() throws Exception {
        JSONObject image = new JSONObject()
            .put("ratingInfo", new JSONObject().put("rating", 4.3).put("count", "12.3k"))
            .put("src", "https://assets.myntassets.com/h_($height),w_($width)/v1/assets/images/9/p.jpg");
        JSONObject data = new JSONObject().put("styleId", 9).put("productImage", image);
        JSONObject tile = new JSONObject().put("id", "T9")
            .put("itemData", new JSONObject().put("widgetType", "PRODUCT_TILE_V2").put("data", data));
        JSONObject filter = new JSONObject().put("filterOptions", new JSONArray());
        String json = new JSONObject().put("components", new JSONArray().put(tile).put(tile))
            .put("x", filter).put("pad", "p".repeat(80)).toString();
        MyntraListing.process(json);
        List<Product> all = RankedStore.snapshot();
        assertEquals(1, all.size());
        assertEquals("https://assets.myntassets.com/h_320,w_240/v1/assets/images/9/p.jpg", all.get(0).imageUrl);
    }

    @Test
    public void sampleSizeNeverShrinksBelowTheTarget() {
        assertEquals(1, ImageLoader.sampleSize(100, 120, 128, 160));
        assertEquals(2, ImageLoader.sampleSize(400, 480, 128, 160));
        assertEquals(4, ImageLoader.sampleSize(1000, 1300, 128, 160));
        assertEquals(8, ImageLoader.sampleSize(1200, 1600, 128, 160));
        assertEquals(1, ImageLoader.sampleSize(0, 0, 128, 160));
    }

    /* ------------------------------------------------------------ sheet text */

    @Test
    public void countAndVariantTexts() {
        assertEquals("46.3k ratings", RankedPanel.countText(p("a", "t", 1, 4, 46300)));
        assertEquals("812 ratings", RankedPanel.countText(p("a", "t", 1, 4, 812)));
        assertEquals("1 rating", RankedPanel.countText(p("a", "t", 1, 4, 1)));
        assertEquals("2M ratings", RankedPanel.countText(p("a", "t", 1, 4, 2_000_000)));
        assertEquals("", RankedPanel.countText(p("a", "t", 1, 4, -1)));
        assertEquals("+1", RankedPanel.variantText(1));
        assertEquals("+3", RankedPanel.variantText(3));
        assertEquals("", RankedPanel.variantText(0));
        assertEquals("₹1,299", RankedPanel.priceText(p("a", "t", 1299, 4, 1)));
        assertEquals("", RankedPanel.priceText(p("a", "t", -1, 4, 1)));
    }

    @Test
    public void subtitleSaysWhatIsShown() {
        assertEquals("205 products", RankedPanel.subtitle(205, 205, 205));
        assertEquals("195 of 205 products · 12 colours merged", RankedPanel.subtitle(205, 195, 183));
        assertEquals("1 product", RankedPanel.subtitle(1, 1, 1));
        assertFalse(RankedPanel.subtitle(10, 10, 9).contains("colours merged"));
        assertTrue(RankedPanel.subtitle(10, 10, 9).endsWith("1 colour merged"));
    }

    /* ----------------------------------------------------------- theme / pages */

    @Test
    public void accentFollowsTheHostApp() {
        assertEquals(0xFFE5325D, OverlayTheme.accentFor("com.myntra.android"));
        assertEquals(0xFFE5325D, OverlayTheme.accentFor("com.myntra.android.morphe"));
        assertEquals(0xFF2874F0, OverlayTheme.accentFor("com.flipkart.android.morphe"));
        assertEquals(0xFF9F2089, OverlayTheme.accentFor("com.meesho.supply"));
        assertEquals(0xFF067D62, OverlayTheme.accentFor("in.amazon.mShop.android.shopping"));
        assertEquals(0xFF067D62, OverlayTheme.accentFor(null));
        assertTrue(OverlayTheme.forTest(true, "com.myntra.android").dark);
        assertFalse(OverlayTheme.forTest(false, "com.myntra.android").dark);
    }

    @Test
    public void nonListingResponsesAreNotRemembered() throws Exception {
        JSONObject data = new JSONObject().put("styleId", 5).put("productImage", new JSONObject()
            .put("ratingInfo", new JSONObject().put("rating", 4.4).put("count", "9.1k")));
        JSONObject tile = new JSONObject().put("id", "T5")
            .put("itemData", new JSONObject().put("widgetType", "PRODUCT_TILE_V2").put("data", data));
        String json = new JSONObject().put("components", new JSONArray().put(tile))
            .put("pad", "p".repeat(80)).toString();
        MyntraListing.process(json); // no filterOptions: a home feed or suggestion screen
        assertEquals(0, RankedStore.size());
    }

    @Test
    public void onlyResultPagesCountAsListings() {
        assertTrue(MyntraListing.isListingPage("{\"halfcardData\":{\"filterOptions\":[]}}"));
        assertFalse(MyntraListing.isListingPage("{\"components\":[{\"widgetType\":\"PRODUCT_TILE\"}]}"));
        assertFalse(MyntraListing.isListingPage(null));
    }

    @Test
    public void themeFollowsTheAppBackgroundNotTheSystem() {
        assertFalse(OverlayTheme.isDark(0xFFFFFFFF));
        assertFalse(OverlayTheme.isDark(0xFFF5F5F5));
        assertTrue(OverlayTheme.isDark(0xFF000000));
        assertTrue(OverlayTheme.isDark(0xFF121212));
    }

    @Test
    public void flipkartCardImageIsFoundAndSizePlaceholdersFilled() throws Exception {
        org.json.JSONObject card = new org.json.JSONObject(
            "{\"label_4\":{\"value\":{\"text\":\"\u20B9895\"}},"
            + "\"video_0\":{\"value\":{\"dynamicImageUrl\":\"https://rukminim1.flixcart.com/image/{@width}/{@height}/xif0q/jean/a-original.jpeg?q={@quality}\",\"aspectRatio\":\"3:4\"}}}");
        assertEquals("https://rukminim1.flixcart.com/image/240/320/xif0q/jean/a-original.jpeg?q=70",
            ListingSorter.findImage(card));
    }

    @Test
    public void flipkartCardPrefersTheProductPhotoOverBadges() throws Exception {
        org.json.JSONObject card = new org.json.JSONObject(
            "{\"badge_1\":{\"value\":{\"dynamicImageUrl\":\"https://rukminim1.flixcart.com/image/{@width}/{@height}/assured-badge.png\"}},"
            + "\"video_0\":{\"value\":{\"dynamicImageUrl\":\"https://rukminim1.flixcart.com/image/{@width}/{@height}/photo.jpeg\"}}}");
        assertEquals("https://rukminim1.flixcart.com/image/240/320/photo.jpeg", SortByRatingsHelper.cardImage(card));
    }
}
