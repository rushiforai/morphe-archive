package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

public class ProductPageTest {

    @Before
    public void clearProduct() {
        ProductPage.clear();
    }

    // Shape captured from Myntra 4.2611.16 opening a product from a search listing.
    private static final String PDP = "{\"uuid\":\"x\",\"pagenameWithContext\":\"pdp-myntra\",\"request\":{\"body\":"
        + "{\"pageContext\":{},\"pageUri\":\"/v3/layout/30824180?isMnowCalloutDisplayedInSrc=false\"},"
        + "\"headers\":{},\"uri\":\"/v3/layout/30824180?isMnowCalloutDisplayedInSrc=false\"}}";

    @Test
    public void myntraProductRequestGivesALinkPriceHistoryResolves() {
        assertEquals("https://www.myntra.com/30824180", ProductPage.myntraLink(PDP));
        assertEquals("https://www.myntra.com/30824180",
            ProductPage.myntraLink("{\"pagenameWithContext\":\"pdp-myntra\",\"uri\":\"/v3/layout/30824180}"));
        assertEquals("https://www.myntra.com/30824180",
            ProductPage.myntraLink("{\"pagenameWithContext\":\"pdp-myntra\",\"uri\":\"/v3/layout/30824180,extra"));
        assertEquals("https://www.myntra.com/30824180",
            ProductPage.myntraLink("{\"pagenameWithContext\":\"pdp-myntra\",\"uri\":\"/v3/layout/30824180 "));
        assertEquals("https://www.myntra.com/30824180",
            ProductPage.myntraLink("{\"pagenameWithContext\":\"pdp-myntra\",\"uri\":\"/v3/layout/30824180"));
        assertEquals("https://www.myntra.com/30824180",
            ProductPage.myntraLink("{\"pagenameWithContext\":\"pdp-myntra\",\"uri\":\"/v3/layout/30824180\"}"));
    }

    @Test
    public void otherMyntraPagesAndLazyPartsAreNotProducts() {
        assertNull(ProductPage.myntraLink("{\"pagenameWithContext\":\"search\",\"uri\":\"/v3/layout/123?x=1\"}"));
        assertNull(ProductPage.myntraLink("{\"pagenameWithContext\":\"pdp-myntra\",\"uri\":\"/v3/layout/lazy/3/30824180?x=1\"}"));
        assertNull(ProductPage.myntraLink(null));
    }

    @Test
    public void aLayoutRequestForAnotherPageEndsProductModeButLazyPdpDoesNot() {
        ProductPage.onMyntraRequest(PDP);
        assertEquals("https://www.myntra.com/30824180", ProductPage.current());
        ProductPage.onMyntraRequest("{\"pagenameWithContext\":\"pdp-myntra\",\"uri\":\"/v3/layout/lazy/3/30824180?x=1\"}");
        assertEquals("https://www.myntra.com/30824180", ProductPage.current());
        ProductPage.onMyntraRequest("{\"pagenameWithContext\":\"search\",\"uri\":\"/v3/layout/9?x=1\"}");
        assertNull(ProductPage.current());
    }

    // Flipkart 9.16: the page uri of a tapped product.
    private static final String FK = "/red-chief-skinny-men-black-jeans/p/itm0fe0f2f32e1c1?pid=JEAHEH9UCMS2FQ4F"
        + "&lid=LSTJEAHEH9UCMS2FQ4FPW8PYJ&hl_lid=&marketplace=FLIPKART&fm=eyJ3dHAiOiJhdGxhcyJ9&ctx=eyJkZWxpdmVyZWRCeSI6IiJ9";

    @Test
    public void flipkartProductUriGivesItsCanonicalLinkAndSearchClearsIt() {
        assertEquals("https://www.flipkart.com/red-chief-skinny-men-black-jeans/p/itm0fe0f2f32e1c1?pid=JEAHEH9UCMS2FQ4F",
            ProductPage.flipkartLink(FK));
        assertEquals("https://www.flipkart.com/slug/p/itm123?pid=abc123",
            ProductPage.flipkartLink("https://www.flipkart.com/slug/p/itm123?pid=abc123&lid=1"));
        assertEquals("https://www.flipkart.com/product/p/item?pid=abc123",
            ProductPage.flipkartLink("https://www.flipkart.com/product/p/item?pid=abc123"));
        ProductPage.onFlipkartUri(FK);
        assertEquals("https://www.flipkart.com/red-chief-skinny-men-black-jeans/p/itm0fe0f2f32e1c1?pid=JEAHEH9UCMS2FQ4F",
            ProductPage.current());
        ProductPage.onFlipkartUri("/search?q=mens+jeans");
        assertNull(ProductPage.current());
    }

    @Test
    public void flipkartListingAndOtherUrisAreNotProducts() {
        assertNull(ProductPage.flipkartLink("/search?q=mens+jeans&sort=popularity"));
        assertNull(ProductPage.flipkartLink("/mens-jeans-store?otracker=x"));
        assertNull(ProductPage.flipkartLink(null));
    }

    // Meesho 30.2: the widget feed requested for a product page.
    private static final String MEESHO = "{\"cursor\":\"2026-12-03 21:33:24\",\"widget_groups\":[{\"id\":39656,"
        + "\"data\":{\"catalog_id\":602699675,\"metadata\":{\"product_id\":1133298574,\"previous_screen\":\"widget\"},"
        + "\"product_id\":1133298574}}]}";

    // Meesho 30.2: single-product detail response captured on handbag PDP (meesho-2.json).
    private static final String MEESHO_SINGLE = "{\"products\":[{\"product\":{\"id\":789885314,"
        + "\"name\":\"handbag for women\",\"catalog_id\":365487087,\"catalog_reviews_summary\":{\"rating_count\":16857}},"
        + "\"catalog\":{\"id\":365487087}}],\"feed_name\":\"recently_viewed\"}";

    @Test
    public void meeshoProductFeedsGiveTheBaseThirtySixShareLink() {
        assertEquals("https://www.meesho.com/s/p/" + Long.toString(1133298574L, 36), ProductPage.meeshoLink(MEESHO));
        assertEquals("https://www.meesho.com/s/p/d29zeq", ProductPage.meeshoLink(MEESHO_SINGLE));
    }

    @Test
    public void meeshoListingsAreNotProducts() {
        assertNull(ProductPage.meeshoLink("{\"catalogs\":[{\"id\":1,\"hero_pid\":5,\"name\":\"x\"}]}"));
        assertNull(ProductPage.meeshoLink("{\"products\":[{\"product\":{\"id\":1}},{\"product\":{\"id\":2}}]}"));
        assertNull(ProductPage.meeshoLink(null));
    }
}
