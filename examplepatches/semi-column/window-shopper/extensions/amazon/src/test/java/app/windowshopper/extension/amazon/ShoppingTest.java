package app.windowshopper.extension.amazon;

import org.junit.Test;
import static org.junit.Assert.*;

public final class ShoppingTest {
    @Test
    public void videoPolicyOnlyMatchesIndiaShoppingPages() {
        for (String url : new String[] {
            "https://www.amazon.in/s?k=shoes",
            "https://amazon.in/dp/B000000001",
            "https://m.amazon.in/gp/aw/d/B000000001/ref=test",
            "https://www.amazon.in/gp/product/B000000001?ref=test"
        }) assertTrue(url, Shopping.retailPage(url));
        for (String url : new String[] {
            "https://www.amazon.in/ap/signin", "https://www.amazon.in/gp/buy/spc/handlers/display.html",
            "https://www.amazon.in/amazonpay/home", "https://www.amazon.in/gp/your-account/order-history",
            "https://www.amazon.in/something", "https://www.amazon.in/dp/",
            "https://www.amazon.in.evil.example/dp/B000000001", "https://evil.example/amazon.in/dp/B000000001",
            "https://user:password@amazon.in/dp/B000000001", "http://www.amazon.in/dp/B000000001",
            "https://www.amazon.com/dp/B000000001", "about:blank", "not a URL"
        }) assertFalse(url, Shopping.retailPage(url));
        assertFalse(Shopping.retailPage(null));
    }

    @Test
    public void optionalTabChoicesNeverHideEssentialOrUnknownTabs() {
        for (boolean rufus : new boolean[] {false, true}) {
            for (boolean pay : new boolean[] {false, true}) {
                assertEquals(rufus, Shopping.hideTab("rufus", rufus, pay));
                assertEquals(rufus, Shopping.hideTab("RUFUS_INGRESS", rufus, pay));
                assertEquals(pay, Shopping.hideTab("APAY_WALLET", rufus, pay));
                assertEquals(rufus, Shopping.hideTab(
                    "com.amazon.mShop.chrome.bottomtabs.SavXTabController", rufus, pay));
                assertEquals(pay, Shopping.hideTab(
                    "com.amazon.mShop.chrome.bottomtabs.APayWalletTabController", rufus, pay));
                for (String type : new String[] {"HOME", "ME", "CART", "HAMBURGER", "BUYAGAIN", "future", null}) {
                    assertFalse(Shopping.hideTab(type, rufus, pay));
                }
                for (String controller : new String[] {"HomeTabController", "MeTabController",
                        "CartTabController", "HamburgerTabController", "BuyAgainTabController", "FutureController"}) {
                    assertFalse(Shopping.hideTab("com.amazon.mShop.chrome.bottomtabs." + controller, rufus, pay));
                }
                assertFalse(Shopping.hideTab("other.package.SavXTabController", rufus, pay));
            }
        }
    }

    @Test
    public void adsIncludeHomeButNeverAuthenticationOrCheckout() {
        for (String url : new String[] {"https://www.amazon.in/", "https://amazon.in/gp/aw",
                "https://m.amazon.in/gp/aw/", "https://amazon.in/dp/B000000001",
                "https://www.amazon.in/gp/gw/ajax/mshop.html?ref=test",
                "https://www.amazon.in/gp/gw/ajax/mshop.html/ref=test",
                "https://www.amazon.in/gp/gw/ajax/mshop.html/ref%3Dtest",
                "https://www.amazon.in/tez/browse/search?q=rice"}) {
            assertTrue(url, Shopping.contentPage(url));
        }
        assertFalse(Shopping.retailPage("https://www.amazon.in/"));
        assertFalse(Shopping.retailPage("https://www.amazon.in/gp/gw/ajax/mshop.html"));
        for (String url : new String[] {"https://www.amazon.in/ap/signin",
                "https://www.amazon.in/gp/buy/", "https://www.amazon.in/gp/cart/view.html",
                "https://www.amazon.in/amazonpay/home", "https://evil.example/",
                "https://www.amazon.in/gp/gw/ajax/account.html",
                "https://www.amazon.in/gp/gw/ajax/mshop.html/checkout",
                "https://www.amazon.in/tez/browse", "https://www.amazon.in/tez/browse/search/checkout",
                "https://www.amazon.in/tez/cart", "https://www.amazon.in/tez/checkout",
                "https://www.amazon.in.evil.example/gp/gw/ajax/mshop.html"}) {
            assertFalse(url, Shopping.contentPage(url));
        }

    }

    @Test
    public void cartRecommendationsOnlyMatchTheExactIndiaCartPage() {
        assertTrue(Shopping.cartPage("https://www.amazon.in/gp/cart/view.html?ref=cart"));
        assertTrue(Shopping.cartPage("https://m.amazon.in/gp/cart/view.html"));
        for (String url : new String[] {"https://www.amazon.in/gp/cart/view.html/checkout",
                "https://www.amazon.in/gp/cart/checkout.html", "https://www.amazon.in/gp/buy/",
                "https://www.amazon.in/tez/cart", "https://evil.example/gp/cart/view.html",
                "https://user@amazon.in/gp/cart/view.html", "http://amazon.in/gp/cart/view.html"}) {
            assertFalse(url, Shopping.cartPage(url));
        }
    }
}
