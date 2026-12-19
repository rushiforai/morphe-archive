package app.template.extension.extension;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Re-orders product lists inside a parsed JSON response.
 *
 * <p>For every array stored under one of the given keys, product items are
 * sorted by the current {@link SortState.Mode} (most ratings or highest
 * average, stable, unknown last), products rated below 4★ are dropped when that
 * filter is on, and ad items are dropped. Items the rules do not recognise as
 * products (banners, widgets, headers, ...) keep their original index, products
 * only move between product slots.
 *
 * <p>Every organic product that goes by is also recorded in {@link RankedStore},
 * whatever the toggles say, so the ranked list can order across pages.
 */
final class ListingSorter {

    private ListingSorter() {}

    /**
     * What a site's list items look like. An abstract class rather than an
     * interface with default methods: the extension is merged into apps whose
     * minimum Android version predates default-method support.
     */
    abstract static class Rules {
        /** True for product items; everything else keeps its position. */
        abstract boolean isProduct(JSONObject item);

        /** Rating count of a product item, or -1 when unknown. */
        abstract int ratingCount(JSONObject item);

        /** True for sponsored / ad product items. */
        abstract boolean isAd(JSONObject item);

        /** Average rating 0-5 of a product item, or -1 when unknown. */
        double rating(JSONObject item) {
            return -1;
        }

        /** The product as the ranked list should show it, or null when it can't be described. */
        Product describe(JSONObject item) {
            return null;
        }
    }

    /** Totals collected while rewriting one response. */
    static final class Stats {
        int lists;
        int sorted;
        int adsRemoved;
        int filtered;
        /** False for responses that are not result pages (home feed, suggestions): products there are not remembered. */
        boolean record = true;

        boolean changed() {
            return sorted > 0 || adsRemoved > 0 || filtered > 0;
        }

        @Override
        public String toString() {
            return "lists=" + lists + " sorted=" + sorted + " adsRemoved=" + adsRemoved
                + " filtered=" + filtered;
        }
    }

    private static final class Slot {
        final JSONObject item;
        final int count;
        final double rating;
        final int index;

        Slot(JSONObject item, int count, double rating, int index) {
            this.item = item;
            this.count = count;
            this.rating = rating;
            this.index = index;
        }
    }

    /** Recursively rewrites every array under {@code keys}. */
    static void rewrite(Object node, Set<String> keys, Rules rules, Stats stats, int depth) {
        if (depth > 16 || node == null) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            Iterator<String> it = obj.keys();
            List<String> names = new ArrayList<>();
            while (it.hasNext()) names.add(it.next());
            for (String key : names) {
                Object child = obj.opt(key);
                if (child instanceof JSONArray && keys.contains(key)) {
                    JSONArray rewritten = rewriteList((JSONArray) child, rules, stats);
                    if (rewritten != null) {
                        try {
                            obj.put(key, rewritten);
                        } catch (Exception ignored) {
                            // keep the original list
                        }
                    }
                    // Do not descend into matched product lists.
                    continue;
                }
                rewrite(child, keys, rules, stats, depth + 1);
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                rewrite(arr.opt(i), keys, rules, stats, depth + 1);
            }
        }
    }

    /** Returns the rewritten list, or null when nothing changed. */
    static JSONArray rewriteList(JSONArray arr, Rules rules, Stats stats) {
        final boolean dropAds = SortState.hideAds();
        final SortState.Mode mode = SortState.mode();
        final boolean minFour = SortState.minFour();
        final long now = System.currentTimeMillis();
        List<Slot> products = new ArrayList<>();
        boolean[] isProductSlot = new boolean[arr.length()];
        int ads = 0;
        int filtered = 0;
        int known = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null || !rules.isProduct(item)) continue;
            if (rules.isAd(item)) {
                ads++;
                // Ads are either dropped, or kept fixed in their slot.
                if (dropAds) isProductSlot[i] = true;
                continue;
            }
            isProductSlot[i] = true;
            int count = rules.ratingCount(item);
            double rating = normalizeRating(rules.rating(item));
            // Remember it for the ranked list, whatever the toggles say.
            if (stats.record) RankedStore.add(rules.describe(item), now);
            if (minFour && Ranker.belowMin(rating)) {
                // Dropped like an ad: the slot collapses.
                filtered++;
                continue;
            }
            if (Ranker.known(mode, rating, count)) known++;
            products.add(new Slot(item, count, rating, i));
        }
        if (products.size() + ads + filtered == 0) return null;
        stats.lists++;

        List<Slot> sorted = new ArrayList<>(products);
        if (mode != SortState.Mode.OFF && known >= 2) {
            // Collections.sort is stable: ties keep the server's order.
            Collections.sort(sorted, (a, b) -> Ranker.compare(mode, a.rating, a.count, b.rating, b.count));
        }
        boolean reordered = false;
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i) != products.get(i)) {
                reordered = true;
                break;
            }
        }
        boolean removesAds = dropAds && ads > 0;
        if (!reordered && !removesAds && filtered == 0) return null;

        // Fill product slots in order with the sorted products; slots freed
        // by removed ads or filtered products collapse, other items stay put.
        JSONArray out = new JSONArray();
        int next = 0;
        for (int i = 0; i < arr.length(); i++) {
            if (!isProductSlot[i]) {
                out.put(arr.opt(i));
            } else if (next < sorted.size()) {
                out.put(sorted.get(next++).item);
            }
        }
        if (reordered) stats.sorted += sorted.size();
        if (removesAds) stats.adsRemoved += ads;
        stats.filtered += filtered;
        return out;
    }

    /**
     * A JSON number, or the first number inside a string ("4", "4.3", "₹1,299"), as a
     * double, or -1. Currency signs and other leading text are skipped.
     */
    static double toDouble(Object value) {
        if (value instanceof Number) {
            double d = ((Number) value).doubleValue();
            return d > 0 ? d : -1;
        }
        if (value instanceof String) {
            String t = ((String) value).replace(",", "");
            int start = 0;
            while (start < t.length() && !Character.isDigit(t.charAt(start))) start++;
            if (start >= t.length()) return -1;
            int end = start;
            while (end < t.length() && (Character.isDigit(t.charAt(end)) || t.charAt(end) == '.')) end++;
            try {
                double d = Double.parseDouble(t.substring(start, end));
                return d > 0 ? d : -1;
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    /** Best-effort {@code obj.put(key, value)} for JSON rewriting helpers. */
    static void put(JSONObject obj, String key, Object value) {
        if (obj == null) return;
        try {
            obj.put(key, value);
        } catch (Exception ignored) {
            // keys are constants
        }
    }

    /** Clamps average ratings to (0, 5]; anything else is unknown (-1). */
    static double normalizeRating(double rating) {
        return rating > 0 && rating <= 5 ? rating : -1;
    }

    /** The first non-empty primitive string stored under any of {@code keys}, or "". */
    static String firstString(JSONObject obj, String... keys) {
        if (obj == null) return "";
        for (String key : keys) {
            Object raw = obj.opt(key);
            if (raw == null || raw == JSONObject.NULL
                || raw instanceof JSONObject || raw instanceof JSONArray) continue;
            String v = String.valueOf(raw).trim();
            if (!v.isEmpty() && !"null".equals(v)) return v;
        }
        return "";
    }

    /** The first positive number stored under any of {@code keys} (or under their {@code discounted}/{@code value}), or -1. */
    static double firstNumber(JSONObject obj, String... keys) {
        if (obj == null) return -1;
        for (String key : keys) {
            Object v = obj.opt(key);
            if (v instanceof JSONObject) {
                JSONObject o = (JSONObject) v;
                double d = toDouble(o.opt("discounted"));
                if (d <= 0) d = toDouble(o.opt("value"));
                if (d <= 0) d = toDouble(o.opt("selling"));
                if (d > 0) return d;
            } else {
                double d = toDouble(v);
                if (d > 0) return d;
            }
        }
        return -1;
    }

    private static final String[] IMAGE_KEYS = {
        "dynamicImageUrl", "imageUrl", "image_url", "src", "image", "images", "productImage", "media", "url", "uri"
    };

    /**
     * The thumbnail of a listing item. Sites name the field differently and nest it
     * differently, so this looks for the first string under the usual keys that is an
     * image link (preferring those keys, any depth up to 5) rather than hard-coding one path.
     */
    static String findImage(Object node) {
        return findImage(node, 0);
    }

    private static String findImage(Object node, int depth) {
        if (node == null || depth > 5) return null;
        if (node instanceof String) {
            return looksLikeImage((String) node) ? imageUrl((String) node) : null;
        }
        if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length() && i < 6; i++) {
                String found = findImage(arr.opt(i), depth + 1);
                if (found != null) return found;
            }
            return null;
        }
        if (!(node instanceof JSONObject)) return null;
        JSONObject obj = (JSONObject) node;
        for (String key : IMAGE_KEYS) {
            String found = findImage(obj.opt(key), depth + 1);
            if (found != null) return found;
        }
        // Last resort: any other child (a card template keeps it under an arbitrary key).
        Iterator<String> it = obj.keys();
        List<String> names = new ArrayList<>();
        while (it.hasNext()) names.add(it.next());
        Collections.sort(names);
        for (String key : names) {
            if (key.equals("onPress") || key.equals("action") || key.equals("tracking")) continue;
            Object child = obj.opt(key);
            if (child instanceof JSONObject || child instanceof JSONArray) {
                String found = findImage(child, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean looksLikeImage(String s) {
        if (s == null) return false;
        String t = s.trim().toLowerCase(java.util.Locale.ROOT);
        if (!t.startsWith("http://") && !t.startsWith("https://") && !t.startsWith("//")) return false;
        int cut = t.indexOf('?');
        String path = cut >= 0 ? t.substring(0, cut) : t;
        return path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".png")
            || path.endsWith(".webp") || path.contains("/image/") || path.contains("/images/")
            || path.contains("myntassets.com") || path.contains("flixcart.com");
    }

    private static final java.util.regex.Pattern PH_HEIGHT = java.util.regex.Pattern.compile("\\(\\$(?i:height)\\)|\\{@?(?i:height)\\}");
    private static final java.util.regex.Pattern PH_WIDTH = java.util.regex.Pattern.compile("\\(\\$(?i:width)\\)|\\{@?(?i:width)\\}");
    private static final java.util.regex.Pattern PH_OTHER = java.util.regex.Pattern.compile("\\(\\$\\w+\\)|\\{@?\\w+\\}");

    /**
     * Makes a listing's image link loadable: https, and with the size placeholders the
     * sites leave in ({@code ($width)}, {@code {@width}}, {@code {width}}) filled in
     * with a thumbnail size.
     */
    static String imageUrl(String raw) {
        if (raw == null) return null;
        String u = raw.trim();
        if (u.startsWith("//")) u = "https:" + u;
        if (u.startsWith("http://")) u = "https://" + u.substring(7);
        if (u.indexOf('(') < 0 && u.indexOf('{') < 0) return u; // nothing to fill in
        u = PH_HEIGHT.matcher(u).replaceAll("320");
        u = PH_WIDTH.matcher(u).replaceAll("240");
        u = PH_OTHER.matcher(u).replaceAll("70");
        return u;
    }

    /** Parses "4.7K+", "| 1.1L", "1.2Cr", "12,345 ratings" into a number, or -1. */
    static int parseCountText(String text) {
        if (text == null) return -1;
        String t = text.trim();
        int bar = t.lastIndexOf('|');
        if (bar >= 0) t = t.substring(bar + 1).trim();
        int start = -1;
        for (int i = 0; i < t.length(); i++) {
            if (Character.isDigit(t.charAt(i))) {
                start = i;
                break;
            }
        }
        if (start < 0) return -1;
        int end = start;
        while (end < t.length() && (Character.isDigit(t.charAt(end))
            || t.charAt(end) == ',' || t.charAt(end) == '.')) {
            end++;
        }
        double value;
        try {
            value = Double.parseDouble(t.substring(start, end).replace(",", ""));
        } catch (NumberFormatException e) {
            return -1;
        }
        String rest = t.substring(end).trim().toLowerCase(java.util.Locale.ROOT);
        if (rest.startsWith("cr") && unitEnd(rest, 2)) value *= 10_000_000;
        else if (rest.startsWith("k") && unitEnd(rest, 1)) value *= 1_000;
        else if (rest.startsWith("m") && unitEnd(rest, 1)) value *= 1_000_000;
        else if (rest.startsWith("l") && unitEnd(rest, 1)) value *= 100_000;
        if (value <= 0) return -1;
        return (int) Math.min(Integer.MAX_VALUE, Math.round(value));
    }

    private static boolean unitEnd(String s, int len) {
        return s.length() == len || !Character.isLetter(s.charAt(len));
    }
}
