package org.ungoogled.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime companion for HideAdsPatch:
 * 1. Protobuf-level inspection (isSponsoredRow) for SearchResult unified rows whose oneof case is not AD_CASE (5)
 *    yet still carry unmistakable Google Ads click/impression URLs or sponsored Elements templates.
 * 2. View-tree safety net (track) that cleanly collapses any remaining "Sponsored" / "About this ad" cards in
 *    Google Maps' Search Results and Search Suggestions lists (including Litho / Elements cards), while restoring
 *    recycled ViewHolders immediately whenever they are reused for organic places or when Hide Sponsored is off.
 */
public final class HideAds {
    private static final String TAG = "UA";

    private HideAds() {}

    // ---- Part 1: Fast protobuf-level sponsored row filter -------------------

    private static final byte[][] AD_URL_MARKERS = {
        ascii("googleadservices.com/pagead/aclk"),
        ascii("www.googleadservices.com/"),
        ascii("www.google.com/pagead/aclk"),
        ascii("www.google.com/aclk?"),
        ascii("www.google.com/adview"),
        ascii("adclick.g.doubleclick.net"),
        ascii("googleads.g.doubleclick.net"),
        ascii("pagead2.googlesyndication.com"),
        ascii("/maps/ad/click"),
        ascii("/maps/ad/view"),
    };

    private static final String[] AD_EML_MARKERS = {
        "search_ad", "local_ad", "local_search_ad",
        "promoted_pin", "promoted_place", "promoted_hotel", "promoted_listing",
        "sponsored_result", "sponsored_place", "sponsored_card",
        "sponsored_row", "sponsored_listing", "sponsored_suggestion",
        "maps_ad", "ad_card", "ad_row", "ad_result", "ad_badge", "ads_card", "ads_row",
    };

    private static final byte[] EML_SUFFIX = ascii(".eml");

    private static final Object PROTO_LOCK = new Object();
    private static final IdentityHashMap<Object, Boolean> PROTO_CACHE = new IdentityHashMap<Object, Boolean>();
    private static volatile Class<?> lastToByteArrayClass;
    private static volatile Method lastToByteArrayMethod;

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    /**
     * Returns true if {@code row} (a SearchResult unified row protobuf) contains unmistakable Google Ads
     * click/impression URLs or a sponsored Elements template name. Cached by object identity for fast scrolling.
     */
    public static boolean isSponsoredRow(Object row) {
        if (row == null || !Shapes.HIDE_ADS) return false;
        synchronized (PROTO_LOCK) {
            Boolean cached = PROTO_CACHE.get(row);
            if (cached != null) return cached.booleanValue();
        }
        boolean ad = false;
        try {
            byte[] bytes = toBytes(row);
            if (bytes != null && bytes.length > 0) {
                ad = matchesAdBytes(bytes);
            }
        } catch (Throwable ignored) {}
        synchronized (PROTO_LOCK) {
            if (PROTO_CACHE.size() > 512) PROTO_CACHE.clear();
            PROTO_CACHE.put(row, ad ? Boolean.TRUE : Boolean.FALSE);
        }
        return ad;
    }

    private static byte[] toBytes(Object msg) throws Exception {
        Class<?> cls = msg.getClass();
        Method m = (cls == lastToByteArrayClass) ? lastToByteArrayMethod : null;
        if (m == null) {
            m = cls.getMethod("toByteArray");
            lastToByteArrayClass = cls;
            lastToByteArrayMethod = m;
        }
        Object res = m.invoke(msg);
        return (res instanceof byte[]) ? (byte[]) res : null;
    }

    private static boolean matchesAdBytes(byte[] bytes) {
        for (int i = 0; i < AD_URL_MARKERS.length; i++) {
            if (indexOfBytes(bytes, AD_URL_MARKERS[i], 0) >= 0) return true;
        }
        int pos = 0;
        int seen = 0;
        while (seen < 12) {
            int at = indexOfBytes(bytes, EML_SUFFIX, pos);
            if (at < 0) break;
            seen++;
            int start = at;
            while (start > 0 && isTemplateChar(bytes[start - 1])) start--;
            if (at - start >= 4 && at - start <= 80) {
                String name = new String(bytes, start, at - start, StandardCharsets.US_ASCII).toLowerCase(Locale.ROOT);
                for (int k = 0; k < AD_EML_MARKERS.length; k++) {
                    if (name.contains(AD_EML_MARKERS[k])) return true;
                }
            }
            pos = at + EML_SUFFIX.length;
        }
        return false;
    }

    private static boolean isTemplateChar(byte b) {
        return (b >= 'a' && b <= 'z') || (b >= 'A' && b <= 'Z')
            || (b >= '0' && b <= '9') || b == '_' || b == '-';
    }

    private static int indexOfBytes(byte[] hay, byte[] needle, int from) {
        int nLen = needle.length;
        int limit = hay.length - nLen;
        if (nLen == 0 || from > limit) return -1;
        byte first = needle[0];
        for (int i = from; i <= limit; i++) {
            if (hay[i] != first) continue;
            int j = 1;
            while (j < nLen && hay[i + j] == needle[j]) j++;
            if (j == nLen) return i;
        }
        return -1;
    }

    // ---- Part 2: View-tree safety net for Search Results & Suggestions ------

    private static final String[] RESOURCE_ABOUT_NAMES = {
        "ABOUT_THIS_AD_CONTENT_DESCRIPTION",
        "AD_BADGE_ABOUT_THIS_AD",
        "WHY_THIS_AD",
    };

    private static final String[] RESOURCE_BADGE_NAMES = {
        "SPONSORED",
        "SPONSORED_LABEL",
        "SPONSORED_BADGE",
        "SPONSORED_RESULT_BADGE",
        "ADS_BADGE_TEXT",
        "AD_BADGE_TEXT",
        "PROMOTED_LABEL",
    };

    private static final String[] ABOUT_AD_PHRASES = {
        "about this ad",
        "why this ad",
        "why you're seeing this ad",
        "über diese anzeige",
        "infos zu dieser anzeige",
        "informationen zu dieser anzeige",
        "warum sehe ich diese werbung",
        "warum wird mir diese werbung angezeigt",
        "à propos de cette annonce",
        "pourquoi cette annonce",
        "acerca de este anuncio",
        "información sobre este anuncio",
        "informazioni su questo annuncio",
        "over deze advertentie",
        "informacje o tej reklamie",
        "sobre este anúncio",
        "bu reklam hakkında",
    };

    private static final String[] EXACT_SPONSORED_BADGES = {
        "sponsored",
        "gesponsert",
        "anzeige",
        "werbung",
        "sponsorisé",
        "sponsorise",
        "patrocinado",
        "sponsorizzato",
        "gesponsord",
        "sponsorowane",
        "reklama",
        "sponsorlu",
        "реклама",
        "スポンサー",
        "스폰서",
        "赞助商",
        "贊助商",
    };

    private static final String[] PREFIX_SPONSORED_BADGES = {
        "sponsored ·", "sponsored •", "sponsored -", "sponsored:",
        "gesponsert ·", "gesponsert •", "gesponsert -", "gesponsert:",
        "anzeige ·", "anzeige •", "anzeige -", "anzeige:",
        "werbung ·", "werbung •", "werbung -",
        "sponsorisé ·", "sponsorisé •",
        "patrocinado ·", "patrocinado •",
        "sponsorizzato ·", "sponsorizzato •",
        "gesponsord ·", "gesponsord •",
        "sponsorowane ·", "sponsorowane •",
        "ad ·", "ad •",
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean tracked;
    private static volatile boolean stringsLoaded;
    private static final List<String> EXTRA_ABOUT_PHRASES = new ArrayList<String>();
    private static final List<String> EXTRA_EXACT_BADGES = new ArrayList<String>();

    private static WeakReference<Activity> activeActivity = new WeakReference<Activity>(null);
    private static WeakReference<View> hookedDecor = new WeakReference<View>(null);
    private static LayoutWatcher layoutWatcher;
    private static boolean scanPosted;

    /**
     * Original geometry of collapsed item views:
     * [height, minHeight, padLeft, padTop, padRight, padBottom, topMargin, bottomMargin, hasMargins]
     */
    private static final Map<View, int[]> COLLAPSED = Collections.synchronizedMap(new WeakHashMap<View, int[]>());

    private static final ScanRunnable SCAN_RUNNABLE = new ScanRunnable();

    public static void track(Context base) {
        if (base == null || tracked) return;
        Context app = base.getApplicationContext();
        if (!(app instanceof Application)) return;
        synchronized (HideAds.class) {
            if (tracked) return;
            tracked = true;
            ((Application) app).registerActivityLifecycleCallbacks(new LifecycleHook());
        }
    }

    public static void onToggleChanged() {
        MAIN.post(new ToggleRefreshRunnable());
    }

    private static void loadMapsAdStrings(Context c) {
        if (stringsLoaded || c == null) return;
        stringsLoaded = true;
        try {
            Resources r = c.getResources();
            String pkg = c.getPackageName();
            for (int i = 0; i < RESOURCE_ABOUT_NAMES.length; i++) {
                int id = r.getIdentifier(RESOURCE_ABOUT_NAMES[i], "string", pkg);
                if (id != 0) {
                    String s = normalize(r.getString(id));
                    if (s.length() >= 4) EXTRA_ABOUT_PHRASES.add(s);
                }
            }
            for (int i = 0; i < RESOURCE_BADGE_NAMES.length; i++) {
                int id = r.getIdentifier(RESOURCE_BADGE_NAMES[i], "string", pkg);
                if (id != 0) {
                    String s = normalize(r.getString(id));
                    if (s.length() >= 3 && s.length() <= 24) EXTRA_EXACT_BADGES.add(s);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void attachToActivity(Activity a) {
        if (a == null) return;
        String cls = a.getClass().getName();
        if (cls.startsWith("org.ungoogled.")) return;
        loadMapsAdStrings(a);
        activeActivity = new WeakReference<Activity>(a);
        Window w = a.getWindow();
        View decor = (w != null) ? w.getDecorView() : null;
        if (decor == null) return;
        View prev = hookedDecor.get();
        if (prev == decor && layoutWatcher != null) {
            scheduleScan(40L);
            return;
        }
        detachFromDecor();
        layoutWatcher = new LayoutWatcher();
        hookedDecor = new WeakReference<View>(decor);
        try {
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(layoutWatcher);
                vto.addOnScrollChangedListener(layoutWatcher);
            }
        } catch (Throwable ignored) {}
        scheduleScan(60L);
    }

    private static void detachFromDecor() {
        View prev = hookedDecor.get();
        LayoutWatcher lw = layoutWatcher;
        hookedDecor = new WeakReference<View>(null);
        layoutWatcher = null;
        if (prev != null && lw != null) {
            try {
                ViewTreeObserver vto = prev.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(lw);
                    vto.removeOnScrollChangedListener(lw);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void scheduleScan(long delayMs) {
        if (scanPosted) return;
        scanPosted = true;
        MAIN.postDelayed(SCAN_RUNNABLE, delayMs);
    }

    private static void runScan() {
        scanPosted = false;
        if (!Shapes.HIDE_ADS) {
            restoreAllCollapsed();
            return;
        }
        Activity a = activeActivity.get();
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        Window w = a.getWindow();
        View decor = (w != null) ? w.getDecorView() : null;
        if (decor == null) return;
        int screenH = decor.getHeight();
        if (screenH <= 0) screenH = a.getResources().getDisplayMetrics().heightPixels;
        int maxCardH = (int) (screenH * 0.55f);
        try {
            scanContainers(decor, 0, maxCardH);
        } catch (Throwable ignored) {}
    }

    private static void restoreAllCollapsed() {
        List<View> views;
        synchronized (COLLAPSED) {
            if (COLLAPSED.isEmpty()) return;
            views = new ArrayList<View>(COLLAPSED.keySet());
        }
        for (int i = 0; i < views.size(); i++) {
            restoreItem(views.get(i));
        }
    }

    private static void scanContainers(View v, int depth, int maxCardH) {
        if (v == null || depth > 22) return;
        if (v.getVisibility() != View.VISIBLE) return;
        if (!(v instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) v;
        int count = vg.getChildCount();
        if (count == 0) return;

        String name = vg.getClass().getName();
        boolean isList = name.contains("RecyclerView") || name.endsWith(".ListView");
        boolean isVerticalCardList = !isList && (vg instanceof LinearLayout)
            && ((LinearLayout) vg).getOrientation() == LinearLayout.VERTICAL
            && count >= 2 && count <= 30;

        if (isList) {
            for (int i = 0; i < count; i++) {
                View item = vg.getChildAt(i);
                if (item != null) checkListItem(item, maxCardH);
            }
            // Also recurse into visible children in case of nested horizontal/vertical RecyclerViews.
            for (int i = 0; i < count; i++) {
                View child = vg.getChildAt(i);
                if (child != null && child.getVisibility() == View.VISIBLE && !COLLAPSED.containsKey(child)) {
                    scanContainers(child, depth + 1, maxCardH);
                }
            }
            return;
        }

        if (isVerticalCardList) {
            int maxRowH = (maxCardH * 2) / 3;
            for (int i = 0; i < count; i++) {
                View item = vg.getChildAt(i);
                if (item != null && (item instanceof ViewGroup)) {
                    // Only collapse individual rows/cards inside a vertical LinearLayout, never full sheets.
                    int h = item.getHeight();
                    if (h <= maxRowH && !containsListDescendant(item, 0)) {
                        checkListItem(item, maxRowH);
                    }
                }
            }
        }

        for (int i = 0; i < count; i++) {
            View child = vg.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE && !COLLAPSED.containsKey(child)) {
                scanContainers(child, depth + 1, maxCardH);
            }
        }
    }

    private static boolean containsListDescendant(View v, int depth) {
        if (!(v instanceof ViewGroup) || depth > 5) return false;
        ViewGroup vg = (ViewGroup) v;
        int n = vg.getChildCount();
        for (int i = 0; i < n; i++) {
            View c = vg.getChildAt(i);
            if (c == null) continue;
            String cn = c.getClass().getName();
            if (cn.contains("RecyclerView") || cn.endsWith(".ListView")) return true;
            if (containsListDescendant(c, depth + 1)) return true;
        }
        return false;
    }

    private static void checkListItem(View item, int maxCardH) {
        boolean wasCollapsed = COLLAPSED.containsKey(item);
        if (!wasCollapsed && item.getVisibility() != View.VISIBLE) return;
        int h = item.getHeight();
        if (!wasCollapsed && h > maxCardH) return;

        int[] budget = new int[] { 180 };
        boolean sponsored = hasSponsoredSignal(item, item, 0, budget);
        if (sponsored) {
            collapseItem(item);
        } else if (wasCollapsed) {
            restoreItem(item);
        }
    }

    private static void collapseItem(View item) {
        if (item == null) return;
        ViewGroup.LayoutParams lp = item.getLayoutParams();
        if (!COLLAPSED.containsKey(item)) {
            int origH = (lp != null) ? lp.height : ViewGroup.LayoutParams.WRAP_CONTENT;
            int hasMargins = (lp instanceof ViewGroup.MarginLayoutParams) ? 1 : 0;
            int topM = (hasMargins == 1) ? ((ViewGroup.MarginLayoutParams) lp).topMargin : 0;
            int botM = (hasMargins == 1) ? ((ViewGroup.MarginLayoutParams) lp).bottomMargin : 0;
            COLLAPSED.put(item, new int[] {
                origH,
                item.getMinimumHeight(),
                item.getPaddingLeft(),
                item.getPaddingTop(),
                item.getPaddingRight(),
                item.getPaddingBottom(),
                topM,
                botM,
                hasMargins,
            });
            Log.i(TAG, "hide ads: collapsed sponsored card " + item.getClass().getSimpleName());
        }
        boolean changed = false;
        if (item.getVisibility() != View.GONE) {
            item.setVisibility(View.GONE);
            changed = true;
        }
        if (item.getMinimumHeight() != 0) {
            item.setMinimumHeight(0);
            changed = true;
        }
        if (item.getPaddingTop() != 0 || item.getPaddingBottom() != 0) {
            item.setPadding(0, 0, 0, 0);
            changed = true;
        }
        if (lp != null) {
            if (lp.height != 0) {
                lp.height = 0;
                changed = true;
            }
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                if (mlp.topMargin != 0 || mlp.bottomMargin != 0) {
                    mlp.topMargin = 0;
                    mlp.bottomMargin = 0;
                    changed = true;
                }
            }
            if (changed) item.setLayoutParams(lp);
        }
    }

    private static void restoreItem(View item) {
        if (item == null) return;
        int[] saved = COLLAPSED.remove(item);
        if (saved == null) return;
        item.setMinimumHeight(saved[1]);
        item.setPadding(saved[2], saved[3], saved[4], saved[5]);
        ViewGroup.LayoutParams lp = item.getLayoutParams();
        if (lp != null) {
            lp.height = saved[0];
            if (saved[8] == 1 && lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                mlp.topMargin = saved[6];
                mlp.bottomMargin = saved[7];
            }
            item.setLayoutParams(lp);
        }
        item.setVisibility(View.VISIBLE);
    }

    private static boolean hasSponsoredSignal(View root, View v, int depth, int[] budget) {
        if (v == null || depth > 14 || budget[0] <= 0) return false;
        budget[0]--;
        // Skip descendants hidden by Maps itself (critical for recycled ViewHolders reused for organic places!).
        if (v != root && (v.getVisibility() != View.VISIBLE || v.getAlpha() <= 0.01f)) return false;

        CharSequence cd = v.getContentDescription();
        if (cd != null && matchesAdDescription(cd)) return true;

        if (v instanceof TextView) {
            CharSequence txt = ((TextView) v).getText();
            if (txt != null && matchesAdBadge(txt)) return true;
        }

        // Litho ComponentHost / LithoView support (Maps uses Litho for Elements search result cards).
        if (matchesLithoHost(v)) return true;

        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int n = vg.getChildCount();
            for (int i = 0; i < n; i++) {
                if (hasSponsoredSignal(root, vg.getChildAt(i), depth + 1, budget)) return true;
            }
        }
        return false;
    }

    private static boolean matchesLithoHost(View v) {
        String cn = v.getClass().getName();
        if (!cn.contains("ComponentHost") && !cn.contains("Litho")) return false;
        try {
            Method mCd = v.getClass().getMethod("getContentDescriptions");
            Object list = mCd.invoke(v);
            if (list instanceof List) {
                List<?> items = (List<?>) list;
                for (int i = 0; i < items.size(); i++) {
                    Object o = items.get(i);
                    if (o instanceof CharSequence && matchesAdDescription((CharSequence) o)) return true;
                }
            }
        } catch (Throwable ignored) {}
        try {
            Method mTc = v.getClass().getMethod("getTextContent");
            Object tc = mTc.invoke(v);
            if (tc != null) {
                Method mItems = tc.getClass().getMethod("getTextItems");
                Object list = mItems.invoke(tc);
                if (list instanceof List) {
                    List<?> items = (List<?>) list;
                    for (int i = 0; i < items.size(); i++) {
                        Object o = items.get(i);
                        if (o instanceof CharSequence && matchesAdBadge((CharSequence) o)) return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean matchesAdDescription(CharSequence cs) {
        if (cs == null || cs.length() == 0) return false;
        String s = normalize(cs);
        if (s.isEmpty()) return false;
        for (int i = 0; i < EXTRA_ABOUT_PHRASES.size(); i++) {
            if (s.contains(EXTRA_ABOUT_PHRASES.get(i))) return true;
        }
        for (int i = 0; i < ABOUT_AD_PHRASES.length; i++) {
            if (s.contains(ABOUT_AD_PHRASES[i])) return true;
        }
        return matchesExactOrPrefixedBadge(s);
    }

    private static boolean matchesAdBadge(CharSequence cs) {
        if (cs == null || cs.length() == 0 || cs.length() > 64) return false;
        String s = normalize(cs);
        if (s.isEmpty()) return false;
        return matchesExactOrPrefixedBadge(s);
    }

    private static boolean matchesExactOrPrefixedBadge(String s) {
        // Strip leading/trailing separators like "· Sponsored ·" or "Sponsored,"
        String clean = stripDecorators(s);
        if (clean.isEmpty()) return false;
        for (int i = 0; i < EXTRA_EXACT_BADGES.size(); i++) {
            String b = EXTRA_EXACT_BADGES.get(i);
            if (clean.equals(b) || clean.startsWith(b + " ·") || clean.startsWith(b + " •")) return true;
        }
        for (int i = 0; i < EXACT_SPONSORED_BADGES.length; i++) {
            if (clean.equals(EXACT_SPONSORED_BADGES[i])) return true;
        }
        for (int i = 0; i < PREFIX_SPONSORED_BADGES.length; i++) {
            if (clean.startsWith(PREFIX_SPONSORED_BADGES[i])) return true;
        }
        return false;
    }

    private static String normalize(CharSequence cs) {
        return cs.toString().replace('\u00A0', ' ').trim().toLowerCase(Locale.ROOT);
    }

    private static String stripDecorators(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && isDecorator(s.charAt(start))) start++;
        while (end > start && isDecorator(s.charAt(end - 1))) end--;
        return (start == 0 && end == s.length()) ? s : s.substring(start, end);
    }

    private static boolean isDecorator(char c) {
        return c == ' ' || c == '·' || c == '•' || c == ',' || c == '.' || c == '|' || c == '-';
    }

    private static final class LifecycleHook implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityResumed(Activity a) { attachToActivity(a); }
        @Override public void onActivityPaused(Activity a) {
            if (activeActivity.get() == a) detachFromDecor();
        }
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
        @Override public void onActivityDestroyed(Activity a) {
            if (activeActivity.get() == a) {
                detachFromDecor();
                activeActivity = new WeakReference<Activity>(null);
            }
        }
    }

    private static final class LayoutWatcher implements ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnScrollChangedListener {
        @Override public void onGlobalLayout() {
            if (Shapes.HIDE_ADS) scheduleScan(60L);
        }
        @Override public void onScrollChanged() {
            if (Shapes.HIDE_ADS) scheduleScan(80L);
        }
    }

    private static final class ScanRunnable implements Runnable {
        @Override public void run() { runScan(); }
    }

    private static final class ToggleRefreshRunnable implements Runnable {
        @Override public void run() {
            synchronized (PROTO_LOCK) { PROTO_CACHE.clear(); }
            if (Shapes.HIDE_ADS) scheduleScan(40L);
            else restoreAllCollapsed();
        }
    }
}
