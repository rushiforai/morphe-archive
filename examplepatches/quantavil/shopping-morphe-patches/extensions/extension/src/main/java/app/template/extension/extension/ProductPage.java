package app.template.extension.extension;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The product page the user is on, for the native apps: while one is open the floating button
 * turns into a trend line that opens that product's price history.
 *
 * <p>A page is noted when the app asks its server for it, and dropped when the Back key is
 * pressed, the user returns to an earlier screen, or another listing page is opened.
 */
final class ProductPage {

    private ProductPage() {}

    private static volatile String sUrl;
    private static volatile int sEpoch;

    /** The link of the product page being viewed, or null. */
    static String current() {
        return sUrl;
    }

    /** Monotonically increasing counter bumped whenever a product page is noted. */
    static int epoch() {
        return sEpoch;
    }

    static void note(String url) {
        if (url == null) return;
        int epoch;
        synchronized (ProductPage.class) {
            sUrl = url;
            epoch = ++sEpoch;
        }
        SortOverlay.install();
        SortOverlay.onProductNoted(epoch);
    }

    static void clear() {
        sUrl = null;
    }

    private static final Pattern MYNTRA_PAGE = Pattern.compile("\"pagenameWithContext\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern MYNTRA_STYLE = Pattern.compile("/v3/layout/(\\d+)(?:[?\"&,}\\s]|$)");

    /**
     * Myntra's layout request for a product page carries {@code "pagenameWithContext":"pdp-myntra"}
     * and the style id in {@code /v3/layout/<id>}; {@code myntra.com/<id>} is a link Price History
     * resolves. Returns that link, or null when the request is for something else.
     */
    static String myntraLink(String request) {
        if (request == null) return null;
        Matcher page = MYNTRA_PAGE.matcher(request);
        if (!page.find() || !page.group(1).startsWith("pdp")) return null;
        Matcher style = MYNTRA_STYLE.matcher(request);
        return style.find() ? "https://www.myntra.com/" + style.group(1) : null;
    }

    /**
     * A layout request for a non-PDP page ends product mode. Lazy PDP component requests
     * ({@code pagenameWithContext: pdp...} with {@code /v3/layout/lazy/...}) keep it active.
     */
    static void onMyntraRequest(String request) {
        if (request == null) return;
        String link = myntraLink(request);
        if (link != null) {
            note(link);
            return;
        }
        Matcher page = MYNTRA_PAGE.matcher(request);
        if (page.find() && !page.group(1).startsWith("pdp")) {
            clear();
        }
    }

    private static final Pattern FLIPKART_PDP = Pattern.compile(
        "(?:^|https?://(?:www\\.)?flipkart\\.com)(/[^/?#]+/p/(?:itm[A-Za-z0-9]+|item))\\?(?:.*&)?pid=([A-Za-z0-9]+)",
        Pattern.CASE_INSENSITIVE);

    /**
     * Flipkart opens a product as the page uri {@code /<slug>/p/itm<id>?pid=<PID>&...}. Returns
     * the canonical product link, or null for any other page.
     */
    static String flipkartLink(String pageUri) {
        if (pageUri == null) return null;
        Matcher m = FLIPKART_PDP.matcher(pageUri);
        return m.find() ? "https://www.flipkart.com" + m.group(1) + "?pid=" + m.group(2) : null;
    }

    static void onFlipkartUri(String pageUri) {
        if (pageUri == null) return;
        String link = flipkartLink(pageUri);
        if (link != null) {
            note(link);
        } else if (isFlipkartNonProductUri(pageUri)) {
            clear();
        }
    }

    private static boolean isFlipkartNonProductUri(String uri) {
        String u = uri.toLowerCase(java.util.Locale.ROOT);
        if (u.startsWith("https://") || u.startsWith("http://")) {
            int slash = u.indexOf('/', u.indexOf("//") + 2);
            u = slash >= 0 ? u.substring(slash) : "/";
        }
        return u.startsWith("/search");
    }

    private static final Pattern MEESHO_WIDGET_PDP = Pattern.compile(
        "\"metadata\"\\s*:\\s*\\{[^}]*?\"product_id\"\\s*:\\s*(\\d+)");

    /**
     * Extracts the Meesho share link ({@code meesho.com/s/p/<id in base 36>}) from either:
     * <ul>
     *   <li>a widget-group PDP feed ({@code "metadata":{"product_id":N,"previous_screen":...}}), or</li>
     *   <li>a single-product detail payload ({@code "products":[{"product":{"id":N,...},"catalog":{...}}]}).</li>
     * </ul>
     */
    static String meeshoLink(String response) {
        if (response == null) return null;
        long id = 0;
        if (response.indexOf("\"previous_screen\"") >= 0) {
            Matcher m = MEESHO_WIDGET_PDP.matcher(response);
            if (m.find()) {
                try {
                    id = Long.parseLong(m.group(1));
                } catch (NumberFormatException ignored) {}
            }
        }
        if (id <= 0 && response.indexOf("\"products\"") >= 0 && response.indexOf("\"product\"") >= 0) {
            try {
                JSONObject root = new JSONObject(response);
                JSONArray products = root.optJSONArray("products");
                if (products != null && products.length() == 1) {
                    JSONObject first = products.optJSONObject(0);
                    JSONObject prod = first != null ? first.optJSONObject("product") : null;
                    if (prod != null) id = prod.optLong("id", 0);
                }
            } catch (Throwable ignored) {}
        }
        return id > 0 ? "https://www.meesho.com/s/p/" + Long.toString(id, 36) : null;
    }

    /** Returns true if {@code response} was handled as a Meesho product page. */
    static boolean onMeeshoResponse(String response) {
        String link = meeshoLink(response);
        if (link != null) {
            note(link);
            return true;
        }
        return false;
    }
}
