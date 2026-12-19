package app.template.extension.extension;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cross-session shortlist of saved products, persisted in {@link SharedPreferences}
 * so items saved from listings or PDPs stay available across searches and launches.
 */
final class SavedStore {

    private SavedStore() {}

    private static final String PREFS = "morphe_saved";
    private static final String KEY_ITEMS = "items";
    private static final int MAX_SAVED = 200;

    private static final Pattern AMZ_ASIN = Pattern.compile("/(?:dp|gp/product)/([A-Z0-9]{10})(?:[/?#]|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern FLIP_PID = Pattern.compile("[?&]pid=([A-Za-z0-9]+)");
    private static final Pattern MYNTRA_ID = Pattern.compile("myntra\\.com/(?:[^?#]+/)?(\\d{5,})(?:[/?#]|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern MEESHO_ID = Pattern.compile("meesho\\.com/(?:[^/]+/)?p/([a-z0-9]+)(?:[/?#]|$)", Pattern.CASE_INSENSITIVE);

    private static Map<String, Product> sItems;

    private static synchronized void ensureLoaded(Context context) {
        if (sItems != null) return;
        sItems = new LinkedHashMap<>();
        if (context == null) return;
        try {
            SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_ITEMS, null);
            if (raw == null || raw.isEmpty()) return;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                Product p = productFromJson(arr.optJSONObject(i));
                if (p != null && p.id != null && !p.id.isEmpty()) {
                    sItems.put(p.id, p);
                }
            }
        } catch (Throwable ignored) {
            // corrupt or unavailable prefs: start empty
        }
    }

    private static synchronized void persist(Context context) {
        if (context == null || sItems == null) return;
        try {
            JSONArray arr = toJsonArray(new ArrayList<>(sItems.values()));
            context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ITEMS, arr.toString())
                .apply();
        } catch (Throwable ignored) {
            // best-effort
        }
    }

    /** Adds or removes {@code p}. Returns {@code true} if saved, {@code false} if removed. */
    static synchronized boolean toggle(Context context, Product p) {
        if (p == null || p.id == null || p.id.isEmpty()) return false;
        ensureLoaded(context);
        if (sItems.containsKey(p.id)) {
            sItems.remove(p.id);
            persist(context);
            return false;
        }
        putBounded(p);
        persist(context);
        return true;
    }

    static synchronized void add(Context context, Product p) {
        if (p == null || p.id == null || p.id.isEmpty()) return;
        ensureLoaded(context);
        putBounded(p);
        persist(context);
    }

    static synchronized void remove(Context context, String id) {
        if (id == null || id.isEmpty()) return;
        ensureLoaded(context);
        if (sItems.remove(id) != null) persist(context);
    }

    static synchronized boolean contains(Context context, String id) {
        if (id == null || id.isEmpty()) return false;
        ensureLoaded(context);
        return sItems.containsKey(id);
    }

    static synchronized int size(Context context) {
        ensureLoaded(context);
        return sItems.size();
    }

    /** Saved products, newest saved first. */
    static synchronized List<Product> list(Context context) {
        ensureLoaded(context);
        List<Product> out = new ArrayList<>(sItems.values());
        Collections.reverse(out);
        return out;
    }

    static synchronized void clear(Context context) {
        ensureLoaded(context);
        sItems.clear();
        persist(context);
    }

    private static void putBounded(Product p) {
        if (!sItems.containsKey(p.id) && sItems.size() >= MAX_SAVED) {
            String oldest = sItems.keySet().iterator().next();
            sItems.remove(oldest);
        }
        sItems.put(p.id, p);
    }

    static synchronized void forTest() {
        sItems = new LinkedHashMap<>();
    }

    static JSONObject productToJson(Product p) {
        JSONObject o = new JSONObject();
        if (p == null) return o;
        try {
            o.put("id", p.id);
            o.put("title", p.title);
            o.put("price", p.price);
            o.put("rating", p.rating);
            o.put("count", p.count);
            if (p.url != null) o.put("url", p.url);
            if (p.imageUrl != null) o.put("imageUrl", p.imageUrl);
        } catch (Throwable ignored) {}
        return o;
    }

    static Product productFromJson(JSONObject o) {
        if (o == null) return null;
        String id = o.optString("id", "").trim();
        if (id.isEmpty()) return null;
        String title = o.optString("title", "Product");
        double price = o.optDouble("price", -1);
        double rating = o.optDouble("rating", -1);
        int count = o.optInt("count", -1);
        String url = o.optString("url", "");
        String imageUrl = o.optString("imageUrl", "");
        return new Product(id, title, price, rating, count,
            url.isEmpty() ? null : url, imageUrl.isEmpty() ? null : imageUrl);
    }

    static JSONArray toJsonArray(List<Product> products) {
        JSONArray arr = new JSONArray();
        if (products == null) return arr;
        for (Product p : products) {
            if (p != null) arr.put(productToJson(p));
        }
        return arr;
    }

    /**
     * Resolves a PDP URL to the richest known {@link Product} from the current search session
     * or saved shortlist, falling back to a stub built from the canonical URL.
     */
    static Product resolveForUrl(Context context, String url) {
        if (url == null || url.trim().isEmpty()) return null;
        String clean = cleanUrl(url);
        String extractedId = extractId(clean);

        Product match = findMatch(RankedStore.snapshot(), clean, extractedId);
        if (match != null) return match;

        match = findMatch(list(context), clean, extractedId);
        if (match != null) return match;

        String id = extractedId != null ? extractedId : clean;
        return new Product(id, titleFromUrl(clean), -1, -1, -1, clean, null);
    }

    private static Product findMatch(List<Product> items, String clean, String extractedId) {
        if (items == null) return null;
        for (Product p : items) {
            if (p == null) continue;
            if (extractedId != null && (extractedId.equalsIgnoreCase(p.id)
                || (p.url != null && extractedId.equalsIgnoreCase(extractId(p.url))))) {
                return p;
            }
            if (p.url != null && clean.equalsIgnoreCase(cleanUrl(p.url))) {
                return p;
            }
        }
        return null;
    }

    /** Strips fragment and noisy tracking parameters while preserving canonical product identity. */
    static String cleanUrl(String url) {
        if (url == null) return null;
        String u = PriceHistory.shareText(url);
        if (u == null) return null;
        Matcher amz = AMZ_ASIN.matcher(u);
        if (u.toLowerCase(Locale.ROOT).contains("amazon.") && amz.find()) {
            int schemeEnd = u.indexOf("://");
            int pathStart = schemeEnd >= 0 ? u.indexOf('/', schemeEnd + 3) : -1;
            String base = pathStart > 0 ? u.substring(0, pathStart) : "https://www.amazon.in";
            return base + "/dp/" + amz.group(1).toUpperCase(Locale.ROOT);
        }
        Matcher flip = FLIP_PID.matcher(u);
        if (u.toLowerCase(Locale.ROOT).contains("flipkart.") && flip.find()) {
            int q = u.indexOf('?');
            String path = q >= 0 ? u.substring(0, q) : u;
            return path + "?pid=" + flip.group(1);
        }
        int q = u.indexOf('?');
        return q >= 0 ? u.substring(0, q) : u;
    }

    static String extractId(String url) {
        if (url == null) return null;
        Matcher m = AMZ_ASIN.matcher(url);
        if (m.find()) return m.group(1).toUpperCase(Locale.ROOT);
        m = FLIP_PID.matcher(url);
        if (m.find()) return m.group(1);
        m = MYNTRA_ID.matcher(url);
        if (m.find()) return m.group(1);
        m = MEESHO_ID.matcher(url);
        if (m.find()) return m.group(1);
        return null;
    }

    private static String titleFromUrl(String url) {
        try {
            int scheme = url.indexOf("://");
            String rest = scheme >= 0 ? url.substring(scheme + 3) : url;
            int slash = rest.indexOf('/');
            if (slash < 0) return "Product";
            String[] segs = rest.substring(slash + 1).split("/");
            for (String s : segs) {
                if (s.isEmpty() || "p".equals(s) || "dp".equals(s) || s.startsWith("itm") || s.matches("\\d+")) continue;
                int q = s.indexOf('?');
                String slug = (q >= 0 ? s.substring(0, q) : s).replace('-', ' ').trim();
                if (slug.length() >= 4) {
                    return Character.toUpperCase(slug.charAt(0)) + slug.substring(1);
                }
            }
        } catch (Throwable ignored) {}
        return "Product";
    }
}
