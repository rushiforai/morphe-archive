package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Which product links Price History is offered for, and what is sent to it. */
public class PriceHistoryTest {

    @Test
    public void everyOneOfTheFourStoresIsSupported() {
        assertTrue(PriceHistory.supports("https://www.amazon.in/dp/B0CHX1W1XY"));
        assertTrue(PriceHistory.supports("https://www.flipkart.com/product/p/item?pid=MOBGTAGPTB3VS24W"));
        assertTrue(PriceHistory.supports("https://www.myntra.com/2296012"));
        assertTrue(PriceHistory.supports("https://www.meesho.com/s/p/2a9f3b"));
    }

    @Test
    public void storePagesAreTheSitesOwnWhereItHasOne() {
        assertEquals("https://pricehistoryapp.com/amazon-price-history", PriceHistory.storePage("https://www.amazon.in/dp/B0"));
        assertEquals("https://pricehistoryapp.com/flipkart-price-history", PriceHistory.storePage("https://www.flipkart.com/p/p/itm1"));
        assertEquals("https://pricehistoryapp.com/myntra-price-history", PriceHistory.storePage("https://www.myntra.com/1"));
        // no page of its own for Meesho: the home page, with the paste box
        assertEquals("https://pricehistoryapp.com/", PriceHistory.storePage("https://www.meesho.com/s/p/x"));
    }

    @Test
    public void otherHostsAndLookAlikesAreRefused() {
        assertNull(PriceHistory.storePage(null));
        assertNull(PriceHistory.storePage(""));
        assertNull(PriceHistory.storePage("/dp/B0CHX1W1XY"));
        assertNull(PriceHistory.storePage("javascript:alert(1)"));
        assertNull(PriceHistory.storePage("https://evil.test/?u=https://www.amazon.in/dp/B0"));
        assertNull(PriceHistory.storePage("https://notamazon.in/dp/B0"));
        assertNull(PriceHistory.storePage("https://www.amazon.com/dp/B0"));
        assertFalse(PriceHistory.supports("https://amazon.in.evil.test/dp/B0"));
        assertFalse(PriceHistory.supports("https://evil.com@www.amazon.in/dp/B0"));
    }

    @Test
    public void hostMatchingIgnoresCaseAndPorts() {
        assertTrue(PriceHistory.supports("HTTPS://WWW.AMAZON.IN/dp/B0"));
        assertTrue(PriceHistory.supports("https://www.myntra.com:443/1"));
        assertTrue(PriceHistory.supports("https://myntra.com"));
    }

    @Test
    public void theSharedTextIsTheBareLink() {
        assertEquals("https://www.myntra.com/1", PriceHistory.shareText("  https://www.myntra.com/1#reviews "));
        assertEquals("https://www.flipkart.com/p/p/itm1?pid=A", PriceHistory.shareText("https://www.flipkart.com/p/p/itm1?pid=A"));
        assertNull(PriceHistory.shareText(null));
    }

    @Test
    public void everyAppsListingLinkIsOfferedAHistory() {
        // the links the three native listings put on a Product, and Amazon's /dp/ ones made absolute
        assertTrue(PriceHistory.supports("https://www.flipkart.com/product/p/item?pid=MOBX"));
        assertTrue(PriceHistory.supports("https://www.meesho.com/s/p/4abc1"));
        assertTrue(PriceHistory.supports("https://www.myntra.com/jeans/roadster/x/2296012/buy"));
    }
}
