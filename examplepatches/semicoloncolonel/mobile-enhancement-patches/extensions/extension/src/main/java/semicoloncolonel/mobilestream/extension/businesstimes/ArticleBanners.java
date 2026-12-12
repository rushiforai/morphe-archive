package semicoloncolonel.mobilestream.extension.businesstimes;

/**
 * The Business Times draws its screens in Flutter, but the promotional banners in an
 * article are web pages under graphics.businesstimes.com.sg/bt_files/mobile_banner/, shown
 * in a Flutter WebView. The app either loads a banner page directly or loads a block of
 * article HTML that frames one. The Taboola "Recommendations" grid at the end of an article
 * is another block of HTML that loads Taboola's script. The Skip ads patch sends all of
 * them through here before the WebView gets them.
 */
@SuppressWarnings("unused")
public final class ArticleBanners {
    private static final String BANNERS = "graphics.businesstimes.com.sg/bt_files/mobile_banner/";
    private static final String TABOOLA = "cdn.taboola.com/libtrc/";
    private static final String BLANK = "about:blank";
    // The app sizes the WebView from the heights the page posts to its ContentHeight
    // channel, so the empty page reports a height of zero.
    private static final String EMPTY_PAGE = "<html><head></head><body style=\"margin:0\">"
            + "<script>if (window.ContentHeight) ContentHeight.postMessage('0');</script>"
            + "</body></html>";

    private ArticleBanners() {
    }

    /** Returns a blank page in place of a promotional banner page. */
    public static String filterUrl(String url) {
        if (url != null && url.contains(BANNERS)) return BLANK;
        return url;
    }

    /** Returns an empty page in place of a promotional banner or the Taboola grid. */
    public static String filterHtml(String html) {
        if (html != null && (html.contains(BANNERS) || html.contains(TABOOLA))) return EMPTY_PAGE;
        return html;
    }
}
