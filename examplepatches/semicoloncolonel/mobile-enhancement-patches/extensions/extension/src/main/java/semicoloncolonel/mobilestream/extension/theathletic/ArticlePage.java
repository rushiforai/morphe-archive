package semicoloncolonel.mobilestream.extension.theathletic;

/**
 * Turns off the ads in The Athletic's article pages.
 *
 * The app downloads an article as a web page and passes it to a WebView. The
 * page has its own switch for ads. With the switch off, the page does not load
 * its ad scripts. The empty "Advertisement" slots are hidden as well.
 */
@SuppressWarnings("unused")
public final class ArticlePage {
    private static final String ADS_ON = "\"isPageAdsEnabled\":true";
    private static final String ADS_OFF = "\"isPageAdsEnabled\":false";
    private static final String HEAD_END = "</head>";
    private static final String HIDE_SLOTS =
            "<style>.ad-container,.ad-wrapper{display:none!important}</style>";

    private ArticlePage() {
    }

    /** The article page without its ads. */
    public static String withoutAds(String page) {
        if (page == null) return null;
        String result = page.replace(ADS_ON, ADS_OFF);
        int head = result.indexOf(HEAD_END);
        return head < 0 ? result : result.substring(0, head) + HIDE_SLOTS + result.substring(head);
    }
}
