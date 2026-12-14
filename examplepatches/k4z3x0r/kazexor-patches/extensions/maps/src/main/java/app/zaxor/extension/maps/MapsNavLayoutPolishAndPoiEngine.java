/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * 100% clean-room KazeXor Navigation Layout Polish & POI Discovery Engine:
 * - Collapsed Search Sheet on startup (one-shot per Activity session, user remains free to expand)
 * - Elevated right-edge navigation action buttons (configurable dp lift)
 * - Hide Google Assistant / Gemini voice trigger button
 * - 3D Buildings & Show All Map POI Icons preference/flag bridge
 * - Navigation Search Review-Count badge formatter & Local Label search suggestion bar
 */
public final class MapsNavLayoutPolishAndPoiEngine {

    private static final String TAG_LABEL_BAR = "zaxor_maps_label_suggestions";
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> LISTENERS =
            new WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener>();
    private static final WeakHashMap<Activity, Boolean> INITIAL_COLLAPSE_DONE =
            new WeakHashMap<Activity, Boolean>();

    public static final int DEFAULT_ELEVATE_DP = 56;
    public static final int MIN_ELEVATE_DP = 0;
    public static final int MAX_ELEVATE_DP = 140;

    private MapsNavLayoutPolishAndPoiEngine() {}

    public static int clampElevateDp(int dpVal) {
        if (dpVal < MIN_ELEVATE_DP) return MIN_ELEVATE_DP;
        return Math.min(MAX_ELEVATE_DP, dpVal);
    }

    public static boolean shouldHideAssistantButton(String lowerDescOrText) {
        if (lowerDescOrText == null || lowerDescOrText.isEmpty()) return false;
        String s = lowerDescOrText.trim().toLowerCase(Locale.ROOT);
        return s.equals("voice search")
                || s.equals("google assistant")
                || s.equals("assistant")
                || s.equals("tìm kiếm bằng giọng nói")
                || s.equals("trợ lý google")
                || s.contains("driving mode assistant")
                || s.contains("ask google assistant");
    }

    public static String formatReviewCountBadge(double rating, int reviewCount) {
        if (rating <= 0.0 && reviewCount <= 0) return "";
        StringBuilder sb = new StringBuilder();
        if (rating > 0.0) {
            sb.append(String.format(Locale.US, "★ %.1f", Math.min(5.0, rating)));
        }
        if (reviewCount > 0) {
            if (sb.length() > 0) sb.append(' ');
            if (reviewCount >= 1_000_000) {
                sb.append(String.format(Locale.US, "(%.1fM)", reviewCount / 1_000_000.0));
            } else if (reviewCount >= 1_000) {
                sb.append(String.format(Locale.US, "(%.1fK)", reviewCount / 1_000.0));
            } else {
                sb.append('(').append(reviewCount).append(')');
            }
        }
        return sb.toString();
    }

    public static List<String> matchLabelSuggestions(String query, List<String> savedLabels, int maxItems) {
        List<String> out = new ArrayList<String>();
        if (savedLabels == null || savedLabels.isEmpty() || maxItems <= 0) return out;
        String q = query != null ? MapsLocalPlacesVault.normalizeVietnamese(query).trim() : "";
        for (String label : savedLabels) {
            if (label == null || label.trim().isEmpty()) continue;
            String norm = MapsLocalPlacesVault.normalizeVietnamese(label);
            if (q.isEmpty() || norm.contains(q)) {
                out.add(label.trim());
                if (out.size() >= maxItems) break;
            }
        }
        return out;
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()) {
            removeLabelBar(activity);
            return;
        }
        boolean layoutEnabled = ZaxorMapsPrefs.navLayoutPolishPatched()
                && (ZaxorMapsPrefs.COLLAPSE_SEARCH_START
                        || ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS
                        || ZaxorMapsPrefs.HIDE_ASSISTANT_BUTTON);
        boolean poiEnabled = ZaxorMapsPrefs.mapPoiDiscoveryPatched()
                && (ZaxorMapsPrefs.FORCE_3D_BUILDINGS
                        || ZaxorMapsPrefs.SHOW_ALL_NAV_ICONS
                        || ZaxorMapsPrefs.NAV_SEARCH_REVIEW_COUNTS
                        || ZaxorMapsPrefs.LABEL_SEARCH_SUGGESTIONS);
        if (!layoutEnabled && !poiEnabled) {
            removeLabelBar(activity);
            return;
        }
        syncPoiPhenotypeHints(activity);
        installLayoutObserver(activity);
        runLayoutPass(activity);
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeLayoutObserver(activity);
    }

    private static void syncPoiPhenotypeHints(Context ctx) {
        if (!ZaxorMapsPrefs.mapPoiDiscoveryPatched()) return;
        try {
            if (ZaxorMapsPrefs.FORCE_3D_BUILDINGS) {
                ZaxorMapsPrefs.recordHit("poi.3d_buildings_on");
            }
            if (ZaxorMapsPrefs.SHOW_ALL_NAV_ICONS) {
                ZaxorMapsPrefs.recordHit("poi.all_nav_icons_on");
            }
        } catch (Throwable ignored) {}
    }

    private static void installLayoutObserver(final Activity activity) {
        try {
            if (LISTENERS.containsKey(activity)) return;
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;
            ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
                private long lastRunMs = 0L;

                @Override
                public void onGlobalLayout() {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastRunMs < 400L) return;
                    lastRunMs = now;
                    runLayoutPass(activity);
                }
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
            LISTENERS.put(activity, listener);
        } catch (Throwable ignored) {}
    }

    private static void removeLayoutObserver(Activity activity) {
        try {
            ViewTreeObserver.OnGlobalLayoutListener listener = LISTENERS.remove(activity);
            if (listener == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (decor != null && decor.getViewTreeObserver().isAlive()) {
                decor.getViewTreeObserver().removeOnGlobalLayoutListener(listener);
            }
        } catch (Throwable ignored) {}
    }

    public static int runLayoutPass(Activity activity) {
        if (activity == null || ZaxorMapsPrefs.isMasterPaused()) return 0;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return 0;

        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int screenW = dm.widthPixels;
        int screenH = dm.heightPixels;
        int changes = 0;

        if (ZaxorMapsPrefs.navLayoutPolishPatched()) {
            changes += scanLayoutTree(activity, decor, screenW, screenH, 0);
        }
        if (ZaxorMapsPrefs.mapPoiDiscoveryPatched() && ZaxorMapsPrefs.LABEL_SEARCH_SUGGESTIONS) {
            syncLabelSuggestionsStrip(activity);
        } else {
            removeLabelBar(activity);
        }
        return changes;
    }

    private static int scanLayoutTree(Activity activity, View view, int screenW, int screenH, int depth) {
        if (view == null || depth > 16 || view.getVisibility() == View.GONE) return 0;
        Object tag = view.getTag();
        if (tag instanceof String && ((String) tag).startsWith("zaxor_")) return 0;

        int changes = 0;
        CharSequence desc = view.getContentDescription();
        String descLow = desc != null ? desc.toString().toLowerCase(Locale.ROOT) : "";

        // 1. Hide Assistant / Voice Search button
        if (ZaxorMapsPrefs.HIDE_ASSISTANT_BUTTON && shouldHideAssistantButton(descLow)) {
            if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
                ZaxorMapsPrefs.recordHit("layout.assistant_hidden");
                changes++;
            }
            return changes;
        }

        // 2. Elevate right-edge navigation controls (compass/mute/search/report FABs on right 22% of screen)
        if (ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS && view.isClickable() && view.getWidth() > 0 && view.getHeight() > 0) {
            int[] loc = new int[2];
            view.getLocationOnScreen(loc);
            boolean onRightEdge = loc[0] >= (int) (screenW * 0.76f);
            boolean inNavBand = loc[1] >= (int) (screenH * 0.35f) && loc[1] <= (int) (screenH * 0.78f);
            boolean fabSized = view.getWidth() <= dp(activity, 76) && view.getHeight() <= dp(activity, 76);
            if (onRightEdge && inNavBand && fabSized && Math.abs(view.getTranslationY()) < 2f) {
                float liftPx = -dp(activity, clampElevateDp(ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS_DP));
                view.setTranslationY(liftPx);
                ZaxorMapsPrefs.recordHit("layout.nav_buttons_elevated");
                changes++;
            }
        }

        // 3. One-shot collapse initial Explore/Search bottom sheet on cold launch
        if (ZaxorMapsPrefs.COLLAPSE_SEARCH_START && !Boolean.TRUE.equals(INITIAL_COLLAPSE_DONE.get(activity))) {
            String clsName = view.getClass().getName().toLowerCase(Locale.ROOT);
            if ((clsName.contains("bottomsheet") || descLow.contains("explore") || descLow.contains("khám phá"))
                    && view.getHeight() > (int) (screenH * 0.30f)
                    && view.getTop() > (int) (screenH * 0.25f)) {
                INITIAL_COLLAPSE_DONE.put(activity, Boolean.TRUE);
                view.setTranslationY(view.getHeight() * 0.65f);
                ZaxorMapsPrefs.recordHit("layout.search_collapsed");
                changes++;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                changes += scanLayoutTree(activity, vg.getChildAt(i), screenW, screenH, depth + 1);
            }
        }
        return changes;
    }

    private static void syncLabelSuggestionsStrip(final Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            List<MapsLocalPlacesVault.SavedPlace> places = MapsLocalPlacesVault.loadPlaces(activity);
            if (places.isEmpty()) {
                removeLabelBar(activity);
                return;
            }
            List<String> labels = new ArrayList<String>();
            for (MapsLocalPlacesVault.SavedPlace p : places) {
                if (p != null && p.name != null && !p.name.trim().isEmpty()) {
                    labels.add(p.name.trim());
                }
            }
            List<String> top = matchLabelSuggestions("", labels, 4);
            if (top.isEmpty()) {
                removeLabelBar(activity);
                return;
            }
            View existing = root.findViewWithTag(TAG_LABEL_BAR);
            if (existing != null) return;

            LinearLayout bar = new LinearLayout(activity);
            bar.setTag(TAG_LABEL_BAR);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 8), dp(activity, 4));
            for (final String label : top) {
                TextView chip = new TextView(activity);
                chip.setText("🏷 " + label);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                chip.setTextColor(Color.WHITE);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                chip.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xD8111827);
                bg.setCornerRadius(dp(activity, 14));
                bg.setStroke(dp(activity, 1), 0x8014B8A6);
                chip.setBackground(bg);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.rightMargin = dp(activity, 6);
                chip.setLayoutParams(clp);
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ZaxorMapsPrefs.recordHit("poi.label_chip_tap");
                        MapsLocalPlacesVault.showVaultDialog(activity, MapsLiveHud.resolveBestKnownLocation(activity));
                    }
                });
                bar.addView(chip);
            }
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.topMargin = dp(activity, 114);
            lp.leftMargin = dp(activity, 10);
            root.addView(bar, lp);
        } catch (Throwable ignored) {}
    }

    private static void removeLabelBar(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(TAG_LABEL_BAR);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
