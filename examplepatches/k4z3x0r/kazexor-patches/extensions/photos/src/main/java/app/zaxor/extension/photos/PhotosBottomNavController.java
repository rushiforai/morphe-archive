/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosBottomNavController.java
// Java / Android API 26+ / Clean-room Debounced Bottom Navigation Tab Customizer (Zero R8 Hardcoding)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Clean-room KazeXor Bottom Navigation Bar tab customizer for Google Photos {@code HomeActivity}.
 *
 * <p>Allows hiding unwanted bottom tabs ({@code ask}, {@code create}, {@code updates},
 * {@code collections}, {@code search}) while strictly protecting the primary {@code Photos} tab
 * and guaranteeing at least 2 visible tabs so navigation can never strand the user.
 * Uses debounced layout inspection (250ms throttle) scoped strictly to the bottom-anchored
 * navigation strip — zero per-frame traversal and zero R8 class hardcoding.
 */
@SuppressWarnings("unused")
public final class PhotosBottomNavController {

    public static final String TAB_ASK = "ask";
    public static final String TAB_CREATE = "create";
    public static final String TAB_UPDATES = "updates";
    public static final String TAB_COLLECTIONS = "collections";
    public static final String TAB_SEARCH = "search";

    private static final long DEBOUNCE_MS = 250L;
    private static final Handler UI = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, NavObserver> OBSERVERS = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> OWNED_HIDDEN_TABS = new WeakHashMap<>();

    private PhotosBottomNavController() {
    }

    public static void applyToHomeActivity(Activity activity, boolean isHome) {
        if (activity == null || !isHome || activity.isFinishing() || activity.isDestroyed()) return;
        boolean enabled = PhotosSettings.isFeatureActive(PhotosPatchFeature.CUSTOMIZE_BOTTOM_NAV);
        if (!enabled) {
            restoreAllTabsAndDetach(activity);
            return;
        }
        synchronized (OBSERVERS) {
            if (!OBSERVERS.containsKey(activity)) {
                NavObserver obs = new NavObserver(activity);
                obs.attach();
                OBSERVERS.put(activity, obs);
            }
        }
        applyOnce(activity, true);
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        NavObserver obs;
        synchronized (OBSERVERS) {
            obs = OBSERVERS.remove(activity);
        }
        if (obs != null) obs.detach();
    }

    private static void restoreAllTabsAndDetach(Activity activity) {
        onActivityDestroyed(activity);
        applyOnce(activity, false);
    }

    /**
     * Pure semantic tab classifier matching resource entry names, resolved public.xml IDs, or
     * localized labels/contentDescriptions. Always returns {@code null} for the protected Photos tab.
     */
    public static String classifyTabKey(String resEntryName, String visibleText, int viewId, Map<Integer, String> idMap) {
        String res = resEntryName != null ? resEntryName.toLowerCase(Locale.ROOT) : "";
        String txt = visibleText != null ? PhotosI18n.normalizeSearch(visibleText) : "";

        // Never classify the primary Photos tab or Days/Weeks/Months grid zoom pills (#174) as hideable
        if (PhotosWindowController.isProtectedGridZoomPillCandidate(resEntryName, visibleText, null)) {
            return null;
        }
        if (res.contains("tab_photos") || res.endsWith("_photos")
                || "photos".equals(txt) || "anh".equals(txt)) {
            return null;
        }
        // Check explicit Ask/AI text first because Photos 8.4+ reuses search_destination/search_fab for Ask
        if (res.contains("ask") || res.contains("ellmann") || res.contains("gemini")
                || "ask".equals(txt) || "ask photos".equals(txt) || "hoi".equals(txt) || "hoi photos".equals(txt)) {
            return TAB_ASK;
        }
        if (idMap != null && viewId != View.NO_ID && idMap.containsKey(viewId)) {
            return idMap.get(viewId);
        }
        if (res.contains("create") || res.contains("creation") || res.contains("aura")
                || "create".equals(txt) || "tao".equals(txt)) {
            return TAB_CREATE;
        }
        if (res.contains("update") || res.contains("sharing") || res.contains("activity")
                || "updates".equals(txt) || "cap nhat".equals(txt) || "chia se".equals(txt)) {
            return TAB_UPDATES;
        }
        if (res.contains("collection") || res.contains("library")
                || "collections".equals(txt) || "bo suu tap".equals(txt) || "thu vien".equals(txt)) {
            return TAB_COLLECTIONS;
        }
        if (res.contains("search")
                || "search".equals(txt) || "tim kiem".equals(txt)) {
            return TAB_SEARCH;
        }
        return null;
    }

    private static Map<Integer, String> parseResolvedIdMap() {
        String raw = PhotosSettings.getBuildDefault("photos_bottom_nav_tab_ids");
        if (raw == null || raw.isEmpty()) return null;
        Map<Integer, String> map = new HashMap<>();
        for (String pair : raw.split(",")) {
            int eq = pair.indexOf('=');
            if (eq <= 0 || eq >= pair.length() - 1) continue;
            String key = pair.substring(0, eq).trim().toLowerCase(Locale.ROOT);
            try {
                int id = Integer.parseInt(pair.substring(eq + 1).trim());
                if (id != 0) map.put(id, key);
            } catch (NumberFormatException ignored) {
            }
        }
        return map.isEmpty() ? null : map;
    }

    private static void applyOnce(Activity activity, boolean hideEnabled) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;

        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int screenH = dm.heightPixels;
        int maxBarHeight = Math.round(120f * dm.density);
        Resources res = activity.getResources();
        ViewGroup bar = findBottomNavStrip((ViewGroup) decor, res, screenH, maxBarHeight, 0);
        if (bar == null) return;

        int childCount = bar.getChildCount();
        if (childCount < 3 || childCount > 10) return;

        Set<String> hiddenTabs = hideEnabled ? PhotosSettings.getHiddenNavTabs() : new HashSet<String>();
        Map<Integer, String> idMap = parseResolvedIdMap();

        // Collect tabs from the main strip plus optional sibling FloatingTabBar search_fab (Photos 8.4+)
        List<View> candidates = new ArrayList<>(childCount + 1);
        for (int i = 0; i < childCount; i++) {
            View tab = bar.getChildAt(i);
            if (tab != null) candidates.add(tab);
        }
        View searchFab = findSiblingSearchFab(bar, res);
        if (searchFab != null && !candidates.contains(searchFab)) {
            candidates.add(searchFab);
        }

        List<View> toHide = new ArrayList<>();
        List<View> toRestore = new ArrayList<>();
        int stockVisibleKept = 0;
        for (View tab : candidates) {
            boolean wasOwnedHidden;
            synchronized (OWNED_HIDDEN_TABS) {
                wasOwnedHidden = OWNED_HIDDEN_TABS.containsKey(tab);
            }
            // Never touch tabs that Google Photos itself hid (e.g. tab_spatial when unsupported)
            if (tab.getVisibility() != View.VISIBLE && !wasOwnedHidden) {
                continue;
            }
            String entryName = safeResourceEntryName(res, tab.getId());
            String label = extractTabLabel(tab);
            String key = classifyTabKey(entryName, label, tab.getId(), idMap);
            if (key != null && hiddenTabs.contains(key)) {
                toHide.add(tab);
            } else {
                stockVisibleKept++;
                if (wasOwnedHidden) {
                    toRestore.add(tab);
                }
            }
        }

        // Invariant: always keep at least 2 visible tabs so navigation stays usable
        while (stockVisibleKept < 2 && !toHide.isEmpty()) {
            View saved = toHide.remove(toHide.size() - 1);
            stockVisibleKept++;
            synchronized (OWNED_HIDDEN_TABS) {
                if (OWNED_HIDDEN_TABS.containsKey(saved)) {
                    toRestore.add(saved);
                }
            }
        }

        int changed = 0;
        for (View v : toRestore) {
            Integer origVis;
            synchronized (OWNED_HIDDEN_TABS) {
                origVis = OWNED_HIDDEN_TABS.remove(v);
            }
            int restoreVis = origVis != null ? origVis : View.VISIBLE;
            if (v.getVisibility() != restoreVis) {
                v.setVisibility(restoreVis);
                changed++;
            }
        }
        for (View v : toHide) {
            if (v.getVisibility() != View.GONE) {
                synchronized (OWNED_HIDDEN_TABS) {
                    if (!OWNED_HIDDEN_TABS.containsKey(v)) {
                        OWNED_HIDDEN_TABS.put(v, v.getVisibility());
                    }
                }
                v.setVisibility(View.GONE);
                changed++;
            }
        }
        if (changed > 0 && hideEnabled) {
            PhotosHooks.recordHit("bottom_nav_customized");
        }
    }

    private static View findSiblingSearchFab(ViewGroup bar, Resources res) {
        if (bar == null || res == null) return null;
        android.view.ViewParent cur = bar.getParent();
        for (int hop = 0; hop < 3 && cur instanceof ViewGroup; hop++) {
            ViewGroup parent = (ViewGroup) cur;
            String pCls = parent.getClass().getName();
            String pId = safeResourceEntryName(res, parent.getId());
            if (pCls.contains("FloatingTabBarLayout") || "tab_layout".equals(pId)) {
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (child == null || child == bar) continue;
                    String cid = safeResourceEntryName(res, child.getId());
                    if ("search_fab".equals(cid) || "search_destination".equals(cid)) {
                        return child;
                    }
                }
                break;
            }
            cur = parent.getParent();
        }
        return null;
    }

    private static ViewGroup findBottomNavStrip(ViewGroup root, Resources res, int screenH, int maxBarHeight, int depth) {
        ViewGroup explicit = findExplicitBottomNavStrip(root, res, 0);
        if (explicit != null) return explicit;
        return findHeuristicBottomNavStrip(root, res, screenH, maxBarHeight, depth);
    }

    private static boolean isGridZoomPillSubtree(ViewGroup vg, Resources res) {
        if (vg == null) return false;
        String idName = safeResourceEntryName(res, vg.getId());
        CharSequence cd = vg.getContentDescription();
        if (PhotosWindowController.isProtectedGridZoomPillCandidate(
                idName, cd != null ? cd.toString() : null, vg.getClass().getName())) {
            return true;
        }
        int count = vg.getChildCount();
        int zoomLabels = 0;
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c == null) continue;
            String cid = safeResourceEntryName(res, c.getId());
            String lbl = extractTabLabel(c);
            if (PhotosWindowController.isProtectedGridZoomPillCandidate(cid, lbl, c.getClass().getName())) {
                zoomLabels++;
            }
        }
        return zoomLabels > 0;
    }

    private static ViewGroup findExplicitBottomNavStrip(ViewGroup root, Resources res, int depth) {
        if (root == null || depth > 12) return null;
        if (isGridZoomPillSubtree(root, res)) return null;
        String clsName = root.getClass().getName();
        String idName = safeResourceEntryName(res, root.getId());
        int count = root.getChildCount();
        if (count >= 3 && count <= 10) {
            if ("floating_tab_bar_buttons_layout".equals(idName)
                    || "tab_bar".equals(idName)
                    || clsName.contains("TabBarButtonsLayout")
                    || clsName.contains("NavigationBarMenuView")
                    || clsName.contains("BottomNavigationMenuView")) {
                return root;
            }
        }
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child instanceof ViewGroup) {
                ViewGroup hit = findExplicitBottomNavStrip((ViewGroup) child, res, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static ViewGroup findHeuristicBottomNavStrip(ViewGroup root, Resources res, int screenH, int maxBarHeight, int depth) {
        if (root == null || depth > 12) return null;
        if (isGridZoomPillSubtree(root, res)) return null;
        int count = root.getChildCount();
        if (root.getVisibility() == View.VISIBLE && root.getHeight() > 0 && root.getHeight() <= maxBarHeight
                && count >= 3 && count <= 8) {
            int[] loc = new int[2];
            root.getLocationOnScreen(loc);
            if (loc[1] >= (int) (screenH * 0.78f)) {
                int clickableChildren = 0;
                int recognizedNavTabs = 0;
                for (int i = 0; i < count; i++) {
                    View c = root.getChildAt(i);
                    if (c != null && (c.isClickable() || c.getContentDescription() != null)) {
                        clickableChildren++;
                        String cid = safeResourceEntryName(res, c.getId());
                        String lbl = extractTabLabel(c);
                        if ("photos".equalsIgnoreCase(lbl) || "ảnh".equalsIgnoreCase(lbl)
                                || cid.contains("tab_")
                                || classifyTabKey(cid, lbl, c.getId(), null) != null) {
                            recognizedNavTabs++;
                        }
                    }
                }
                if (clickableChildren >= 3 && recognizedNavTabs >= 1) {
                    return root;
                }
            }
        }
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child instanceof ViewGroup) {
                ViewGroup hit = findHeuristicBottomNavStrip((ViewGroup) child, res, screenH, maxBarHeight, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static String safeResourceEntryName(Resources res, int id) {
        if (res == null || id == View.NO_ID || id == 0) return "";
        try {
            return res.getResourceEntryName(id);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String extractTabLabel(View tab) {
        if (tab == null) return "";
        CharSequence cd = tab.getContentDescription();
        if (cd != null && cd.length() > 0) return cd.toString();
        if (tab instanceof TextView) {
            CharSequence t = ((TextView) tab).getText();
            if (t != null && t.length() > 0) return t.toString();
        }
        if (tab instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) tab;
            for (int i = 0; i < vg.getChildCount(); i++) {
                String found = extractTabLabel(vg.getChildAt(i));
                if (!found.isEmpty()) return found;
            }
        }
        return "";
    }

    private static final class NavObserver implements ViewTreeObserver.OnGlobalLayoutListener {
        private final WeakReference<Activity> actRef;
        private long lastApplyMs;
        private Runnable pendingApply;

        NavObserver(Activity activity) {
            this.actRef = new WeakReference<>(activity);
        }

        void attach() {
            Activity a = actRef.get();
            if (a == null || a.getWindow() == null) return;
            View decor = a.getWindow().getDecorView();
            if (decor != null && decor.getViewTreeObserver().isAlive()) {
                decor.getViewTreeObserver().addOnGlobalLayoutListener(this);
            }
        }

        void detach() {
            if (pendingApply != null) {
                UI.removeCallbacks(pendingApply);
                pendingApply = null;
            }
            Activity a = actRef.get();
            if (a == null || a.getWindow() == null) return;
            View decor = a.getWindow().getDecorView();
            if (decor != null && decor.getViewTreeObserver().isAlive()) {
                decor.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        }

        @Override
        public void onGlobalLayout() {
            long now = SystemClock.elapsedRealtime();
            if (now - lastApplyMs < DEBOUNCE_MS) {
                if (pendingApply == null) {
                    pendingApply = () -> {
                        pendingApply = null;
                        Activity a = actRef.get();
                        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                            lastApplyMs = SystemClock.elapsedRealtime();
                            applyOnce(a, PhotosSettings.isFeatureActive(PhotosPatchFeature.CUSTOMIZE_BOTTOM_NAV));
                        }
                    };
                    UI.postDelayed(pendingApply, DEBOUNCE_MS);
                }
                return;
            }
            lastApplyMs = now;
            Activity a = actRef.get();
            if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                applyOnce(a, PhotosSettings.isFeatureActive(PhotosPatchFeature.CUSTOMIZE_BOTTOM_NAV));
            }
        }
    }
}
