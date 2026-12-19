package app.template.extension.extension;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every product seen in any listing page the app loaded, newest page last, so
 * the ranked list can order across pages — which a per-response rewrite cannot.
 *
 * <p>In memory only, bounded, and de-duplicated by product id. It is cleared
 * explicitly from the panel, and automatically after a long idle gap so one
 * search's results are not mixed into the next.
 */
final class RankedStore {

    private RankedStore() {}

    private static final int MAX_PRODUCTS = 3000;
    /** A listing page after this long a silence starts a fresh collection. */
    static final long IDLE_RESET_MS = 20 * 60 * 1000L;

    private static final Map<String, Product> sProducts = new LinkedHashMap<>();
    private static long sLastAdd;
    private static int sAddedCount;
    /** Identity of the search the collected products belong to, or null before any listing. */
    private static String sListingKey;

    /** Adds (or merges) a product. Ads must never be passed in. */
    static synchronized void add(Product p, long nowMs) {
        if (p == null || p.id == null || p.id.isEmpty()) return;
        if (sLastAdd != 0 && nowMs - sLastAdd > IDLE_RESET_MS) sProducts.clear();
        sLastAdd = nowMs;
        Product old = sProducts.get(p.id);
        if (old != null) {
            // Merge so a later copy filling in one missing field never erases another known field.
            String title = !"Product".equals(p.title) ? p.title : old.title;
            double price = p.price > 0 ? p.price : old.price;
            double rating = p.hasRating() ? p.rating : old.rating;
            int count = p.hasCount() ? p.count : old.count;
            String url = p.url != null ? p.url : old.url;
            String img = p.imageUrl != null ? p.imageUrl : old.imageUrl;
            if (title.equals(old.title) && price == old.price && rating == old.rating
                && count == old.count && java.util.Objects.equals(url, old.url)
                && java.util.Objects.equals(img, old.imageUrl)) {
                return;
            }
            p = new Product(p.id, title, price, rating, count, url, img);
        } else {
            if (sProducts.size() >= MAX_PRODUCTS) {
                // Drop the oldest entry to stay bounded.
                String first = sProducts.keySet().iterator().next();
                sProducts.remove(first);
            }
            sAddedCount++;
        }
        sProducts.put(p.id, p);
    }

    static synchronized int size() {
        return sProducts.size();
    }

    static synchronized int addedCount() {
        return sAddedCount;
    }

    /**
     * A first-page listing for the search {@code key} is arriving. A different search than the
     * one collected so far starts over; the same one (reload, sort change) keeps what is there.
     * Returns true when the collection was cleared.
     */
    static synchronized boolean beginListing(String key) {
        if (key == null || key.isEmpty()) return false;
        boolean fresh = sListingKey != null && !key.equals(sListingKey);
        sListingKey = key;
        if (fresh) {
            sProducts.clear();
            sLastAdd = 0;
        }
        return fresh;
    }

    static synchronized void clear() {
        sProducts.clear();
        sLastAdd = 0;
        sListingKey = null;
    }

    static synchronized List<Product> snapshot() {
        return new ArrayList<>(sProducts.values());
    }

    /** The ranked list for the panel. */
    static List<Product> ranked(SortState.Mode mode, boolean minFour) {
        return Ranker.rank(snapshot(), mode, minFour);
    }
}
