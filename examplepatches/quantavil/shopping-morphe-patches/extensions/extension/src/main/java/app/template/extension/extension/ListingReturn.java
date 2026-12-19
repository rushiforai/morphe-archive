package app.template.extension.extension;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Myntra: which search the listing on screen belongs to, and how to get back to it.
 *
 * <p>A listing response names its page in the root {@code uri}
 * ({@code /v3/layout/search/<query>[?storeContext=…&sort=…]}). Two uses:
 * <ul>
 *   <li>A first-page listing for a different search starts a fresh {@link RankedStore}, so the
 *       Ranked sheet never mixes two searches.</li>
 *   <li>Opening a product from the Ranked sheet goes through Myntra's deep-link handler, which
 *       resets the app's navigation stack to Home + product. Back would therefore skip the search;
 *       while armed, Back on the product page re-opens that search instead.</li>
 * </ul>
 */
final class ListingReturn {

    private ListingReturn() {}

    private static final String LAYOUT = "/v3/layout/";
    private static final String SEARCH = "search/";

    private static volatile String sLastLink;
    private static volatile String sArmedLink;
    private static volatile WeakReference<Activity> sOrigin;
    private static volatile WeakReference<Activity> sPage;
    /** When the sheet opened the product, and when an activity last resumed after that. */
    private static volatile long sArmedAt;
    private static volatile long sResumedAt;
    /** Opening a link passes through trampoline / home activities; resumes this close belong to it. */
    private static final long SETTLE_MS = 2500;

    /**
     * Identity of a search for "is this the same listing?": the lower-cased query with
     * {@code storeContext} and {@code sort} dropped (they change on reloads and sort changes,
     * not the result set) and separators ({@code -}, {@code %20}) folded to spaces.
     */
    static String key(String uri) {
        if (uri == null) return "";
        String u = uri.trim();
        if (u.startsWith(LAYOUT)) u = u.substring(LAYOUT.length());
        int q = u.indexOf('?');
        String path = (q >= 0 ? u.substring(0, q) : u).toLowerCase(Locale.ROOT)
            .replace("%20", " ").replace('-', ' ');
        StringBuilder sb = new StringBuilder(path);
        if (q >= 0) {
            List<String> kept = new ArrayList<>();
            for (String param : u.substring(q + 1).split("&")) {
                String name = param.contains("=") ? param.substring(0, param.indexOf('=')) : param;
                if (param.isEmpty() || name.equals("storeContext") || name.equals("sort")) continue;
                kept.add(param);
            }
            for (int i = 0; i < kept.size(); i++) sb.append(i == 0 ? '?' : '&').append(kept.get(i));
        }
        return sb.toString();
    }

    /** The link that re-opens a search listing, or null when the page is not a search. */
    static String link(String uri) {
        if (uri == null) return null;
        String u = uri.trim();
        if (!u.startsWith(LAYOUT + SEARCH)) return null;
        u = u.substring((LAYOUT + SEARCH).length());
        int q = u.indexOf('?');
        if (q >= 0) u = u.substring(0, q);
        if (u.isEmpty()) return null;
        if (u.indexOf('%') < 0) {
            try {
                u = URLEncoder.encode(u, "UTF-8").replace("+", "%20");
            } catch (Exception e) {
                return null;
            }
        }
        return "https://www.myntra.com/" + u;
    }

    /** Myntra: a first-page listing response went by. Starts a fresh Ranked list when it is a new search. */
    static void noteListing(String uri) {
        if (uri == null || uri.isEmpty()) return;
        noteSearch(key(uri), link(uri));
    }

    /**
     * The search on screen is {@code key}, re-opened by {@code link} (null when it cannot be). A
     * different search than the last one starts a fresh Ranked list and drops a pending return.
     */
    static void noteSearch(String key, String link) {
        if (key == null || key.isEmpty()) return;
        sLastLink = link;
        if (RankedStore.beginListing(key)) {
            sArmedLink = null;
            SortByRatingsHelper.log("new search: ranked list cleared");
        }
    }

    /** Flipkart's search results page: {@code /search?q=<query>[&page=…&sort=…]}; null for anything else. */
    static String flipkartQuery(String pageUri) {
        if (pageUri == null) return null;
        String u = pageUri.trim();
        if (u.startsWith("https://") || u.startsWith("http://")) {
            int slash = u.indexOf('/', u.indexOf("//") + 2);
            u = slash >= 0 ? u.substring(slash) : "/";
        }
        if (!u.toLowerCase(Locale.ROOT).startsWith("/search")) return null;
        int q = u.indexOf('?');
        if (q < 0) return null;
        String query = u.substring(q + 1);
        int hash = query.indexOf('#');
        if (hash >= 0) query = query.substring(0, hash);
        for (String param : query.split("&")) {
            if (!param.startsWith("q=")) continue;
            try {
                String v = java.net.URLDecoder.decode(param.substring(2), "UTF-8").trim();
                return v.isEmpty() ? null : v;
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    /** Flipkart: the app is fetching a page. A search page for another query starts a fresh Ranked list. */
    static void noteFlipkartPage(String pageUri) {
        String q = flipkartQuery(pageUri);
        if (q == null) return;
        String link;
        try {
            link = "https://www.flipkart.com/search?q=" + URLEncoder.encode(q, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            link = null;
        }
        noteSearch("flipkart:" + q.toLowerCase(Locale.ROOT), link);
    }

    /**
     * Meesho: a search listing names its query in {@code corrected_search_term} ("shirts" comes
     * back as "shirt"); every page of one search carries the same term, while the session and
     * search ids change within a search. Feeds without a term (home, collections) are ignored.
     */
    static void noteMeeshoSearch(String term) {
        if (term == null) return;
        String t = term.trim().toLowerCase(Locale.ROOT);
        if (t.isEmpty()) return;
        String link;
        try {
            link = "https://www.meesho.com/search?q=" + URLEncoder.encode(t, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            link = null;
        }
        noteSearch("meesho:" + t, link);
    }

    /** The Ranked sheet is opening a product: remember the search to come back to. */
    static void armFromRanked() {
        armFromRanked(null);
    }

    /**
     * Same, from {@code origin}. The next activity to resume is the product page: apps whose
     * product pages are not detected from their traffic (Meesho) are recognised by it.
     */
    static void armFromRanked(Activity origin) {
        sArmedLink = sLastLink;
        sOrigin = origin != null ? new WeakReference<>(origin) : null;
        sPage = null;
        sArmedAt = sArmedLink != null ? SystemClock.elapsedRealtime() : 0;
        sResumedAt = 0;
    }

    /**
     * An activity resumed. Right after arming the app passes through a few activities (a
     * trampoline, home) on its way to the product page: the last one of that burst is the page.
     */
    static void onResumed(Activity activity) {
        long armedAt = sArmedAt;
        if (armedAt == 0 || sArmedLink == null || activity == null) return;
        long now = SystemClock.elapsedRealtime();
        if (now - Math.max(armedAt, sResumedAt) > SETTLE_MS) return;
        sResumedAt = now;
        sPage = new WeakReference<>(activity);
    }

    static void disarm() {
        sArmedLink = null;
    }

    /** True while Back on the product page should return to the search. */
    static boolean armed() {
        return armed(null);
    }

    /** True while Back pressed in {@code activity} should return to the search. */
    static boolean armed(Activity activity) {
        if (sArmedLink == null) return false;
        if (ProductPage.current() != null) return true;
        WeakReference<Activity> page = sPage;
        return activity != null && page != null && page.get() == activity;
    }

    /** Re-opens a URL inside the host app package; false when unavailable or launch fails. */
    static boolean launchPackageUrl(Activity activity, String url) {
        if (activity == null || url == null || url.isEmpty()) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
            return true;
        } catch (Throwable t) {
            SortByRatingsHelper.log("listing launch failed: " + t);
            return false;
        }
    }

    /** Re-opens the search in the app itself. False when it could not be launched. */
    static boolean returnToListing(Activity activity) {
        String link = sArmedLink;
        sArmedLink = null;
        if (!launchPackageUrl(activity, link)) return false;
        WeakReference<Activity> origin = sOrigin;
        // A product page that is an activity of its own would be left under the search.
        if (origin != null && origin.get() != null && origin.get() != activity) activity.finish();
        return true;
    }

    /** Unit tests. */
    static void reset() {
        sLastLink = null;
        sArmedLink = null;
        sOrigin = null;
        sPage = null;
        sArmedAt = 0;
        sResumedAt = 0;
    }

    /** Unit tests. */
    static String armedLinkForTest() {
        return sArmedLink;
    }
}
