/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.ads;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

import app.roveridev.extension.shopee.network.ResponseFilter;
import app.roveridev.extension.shopee.network.ShopeeInterceptor;
import app.roveridev.extension.shopee.settings.PatchSettings;

/**
 * Removes paid placements from Shopee's product lists and banners: search results, the Home feed
 * (Daily Discover), Home banners and recommendations.
 *
 * <p>Shopee marks a paid placement with an ads id ({@code adsid}, {@code ads_id}, {@code adsId}),
 * or an ads info block carrying one. Organic items have none, or zero. Every array of objects in a
 * matching response is checked, so the filter does not depend on each endpoint's exact layout.
 */
@SuppressWarnings("unused")
public final class SponsoredItems implements ResponseFilter {

    private static final String TAG = "SponsoredItems";

    private static final String[] PATHS = {
            "/search/",
            "/recommend",
            "/homepage/",
            "/native/homepage",
            "daily_discover",
            "/pdp/",
    };

    private static final String[] ID_KEYS = {"adsid", "ads_id", "adsId", "adid", "ad_id", "adId"};

    private static final String[] INFO_KEYS = {"ads_info", "adsInfo", "ad_info", "adInfo", "ads", "advertisement"};

    private static final String[] FLAG_KEYS = {"is_ad", "isAd", "is_ads", "isAds", "is_sponsored", "isSponsored"};

    /**
     * Banner sources Shopee's own Home tracking reports as ads ({@code is_ads}): the banner's
     * {@code banner_metadata.source} is 2 or 4.
     */
    private static final int[] AD_BANNER_SOURCES = {2, 4};

    /** How deep inside a list element to look for an ads marker, e.g. element.item_basic.adsid. */
    private static final int MARKER_DEPTH = 3;

    private SponsoredItems() {
    }

    /** Called by the patch when the app starts. */
    public static void register(Context context) {
        if (PatchSettings.register(context, PatchSettings.SPONSORED_ITEMS)) {
            ShopeeInterceptor.register(new SponsoredItems());
        }
    }

    @Override
    public boolean matches(String path) {
        for (String fragment : PATHS) {
            if (path.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    /** Markers that removed items in the response being filtered, with counts, for the log. */
    private static final ThreadLocal<Map<String, Integer>> markers = new ThreadLocal<>();

    @Override
    public boolean apply(String path, JSONObject json) {
        Map<String, Integer> found = new TreeMap<>();
        markers.set(found);
        int removed;
        try {
            removed = filterObject(json);
        } finally {
            markers.remove();
        }
        if (removed > 0) {
            Log.i(TAG, "Removed " + removed + " sponsored items from " + path + " by " + found);
        }
        return removed > 0;
    }

    private static boolean found(String marker) {
        Map<String, Integer> found = markers.get();
        if (found != null) {
            Integer count = found.get(marker);
            found.put(marker, count == null ? 1 : count + 1);
        }
        return true;
    }

    private static int filterObject(JSONObject object) {
        int removed = 0;
        Iterator<String> keys = object.keys();
        while (keys.hasNext()) {
            Object value = object.opt(keys.next());
            if (value instanceof JSONArray) {
                removed += filterArray((JSONArray) value);
            } else if (value instanceof JSONObject) {
                removed += filterObject((JSONObject) value);
            }
        }
        return removed;
    }

    private static int filterArray(JSONArray array) {
        int removed = 0;
        for (int index = array.length() - 1; index >= 0; index--) {
            Object element = array.opt(index);
            if (element instanceof JSONObject) {
                JSONObject object = (JSONObject) element;
                if (isSponsored(object, MARKER_DEPTH)) {
                    array.remove(index);
                    removed++;
                } else {
                    removed += filterObject(object);
                }
            } else if (element instanceof JSONArray) {
                removed += filterArray((JSONArray) element);
            }
        }
        return removed;
    }

    private static boolean isSponsored(JSONObject object, int depth) {
        return marker(object, "", depth) != null && found(lastMarker.get());
    }

    private static final ThreadLocal<String> lastMarker = new ThreadLocal<>();

    /** The path of the ads marker in [object], e.g. item_basic.adsid, or null for an organic item. */
    private static String marker(JSONObject object, String prefix, int depth) {
        if (prefix.isEmpty()) {
            JSONObject banner = object.optJSONObject("banner_metadata");
            if (banner != null) {
                int source = banner.optInt("source", 0);
                for (int adSource : AD_BANNER_SOURCES) {
                    if (source == adSource) {
                        return mark("banner_metadata.source=" + source);
                    }
                }
            }
        }
        for (String key : ID_KEYS) {
            if (object.optLong(key, 0) > 0) {
                return mark(prefix + key);
            }
        }
        for (String key : FLAG_KEYS) {
            if (object.optBoolean(key, false)) {
                return mark(prefix + key);
            }
        }
        for (String key : INFO_KEYS) {
            JSONObject info = object.optJSONObject(key);
            if (info != null) {
                String marker = marker(info, prefix + key + ".", 0);
                if (marker != null) {
                    return marker;
                }
            }
        }
        if (depth > 0) {
            Iterator<String> keys = object.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject child = object.optJSONObject(key);
                if (child != null) {
                    String marker = marker(child, prefix + key + ".", depth - 1);
                    if (marker != null) {
                        return marker;
                    }
                }
            }
        }
        return null;
    }

    private static String mark(String marker) {
        lastMarker.set(marker);
        return marker;
    }
}
