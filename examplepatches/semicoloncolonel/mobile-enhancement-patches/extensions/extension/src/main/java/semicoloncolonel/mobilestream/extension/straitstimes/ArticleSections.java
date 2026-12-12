package semicoloncolonel.mobilestream.extension.straitstimes;

/**
 * The Straits Times draws its screens in Flutter, but the Taboola section and the
 * subscribe banner in an article are web pages in Flutter WebViews. The patches send each
 * page the app loads through here before the WebView gets it.
 */
@SuppressWarnings("unused")
public final class ArticleSections {
    private static final String TABOOLA = "_taboola";
    private static final String EMPTY_PAGE = "<html><head></head><body></body></html>";
    private static final String BANNERS = "https://www.straitstimes.com/mobile-banners/";
    private static final String BLANK = "about:blank";

    private ArticleSections() {
    }

    /** Returns an empty page in place of the page that loads the Taboola widget. */
    public static String filterHtml(String html) {
        if (html != null && html.contains(TABOOLA)) return EMPTY_PAGE;
        return html;
    }

    /** Returns a blank page in place of a promotional banner page. */
    public static String filterUrl(String url) {
        if (url != null && url.startsWith(BANNERS)) return BLANK;
        return url;
    }
}
