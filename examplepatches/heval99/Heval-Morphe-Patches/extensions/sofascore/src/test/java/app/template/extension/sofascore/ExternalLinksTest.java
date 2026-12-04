package app.template.extension.sofascore;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The address rule of "Open links in browser". */
public class ExternalLinksTest {

    @Test
    public void onlyHttpAndHttpsAddressesAreWebUrls() {
        assertTrue(ExternalLinks.isWebUrl("https://www.sofascore.com/football"));
        assertTrue(ExternalLinks.isWebUrl("HTTP://example.com"));
        assertTrue(ExternalLinks.isWebUrl("  https://example.com  "));
        assertFalse(ExternalLinks.isWebUrl("intent://scan/#Intent;end"));
        assertFalse(ExternalLinks.isWebUrl("sofascore://event/1"));
        assertFalse(ExternalLinks.isWebUrl("javascript:alert(1)"));
        assertFalse(ExternalLinks.isWebUrl(""));
        assertFalse(ExternalLinks.isWebUrl(null));
    }

    @Test
    public void chooserNoHandlerAndOwnPackageAreNotBrowsers() {
        assertTrue(ExternalLinks.isExcludedBrowser(null, "com.sofascore.results"));
        assertTrue(ExternalLinks.isExcludedBrowser("android", "com.sofascore.results"));
        assertTrue(ExternalLinks.isExcludedBrowser("com.sofascore.results", "com.sofascore.results"));
        assertFalse(ExternalLinks.isExcludedBrowser("org.mozilla.firefox", "com.sofascore.results"));
    }
}
