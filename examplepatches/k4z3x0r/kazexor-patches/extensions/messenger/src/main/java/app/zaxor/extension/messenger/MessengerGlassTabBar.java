/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle;
import app.zaxor.extension.messenger.liquidglass.MessengerLiquidGlassView;

/**
 * Full iOS 27.3 RC Liquid Glass floating dock, sliding active-tab glass drop, elastic dock
 * micro-bounce + haptic tick, and floating top inbox search glass pill for Messenger MainActivity.
 *
 * <p>Uses event-driven layout throttling (never hot-looping every frame), mounts a genuine GPU
 * AGSL {@link MessengerLiquidGlassView} underlay behind the bottom tab bar on API 31+ (with crisp
 * multi-layer specular frosted glass fallback on API 26–30 or non-overlay parents), preserves every
 * original host view property in WeakHashMaps (never clobbering view tags or host OnTouchListeners),
 * hides cleanly when IME opens, and restores 100% stock geometry/drawables when toggled OFF.
 */
public final class MessengerGlassTabBar {
    private static final String TAG_DOCK_GLASS = "zaxor_messenger_dock_glass";
    private static final String TAG_ACTIVE_DROP = "zaxor_messenger_active_drop";
    private static final String TAG_QUICK_PILL = "zaxor_messenger_quick_pill";

    private static final Map<View, SavedBarState> SAVED_STATE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, SavedSearchState> SAVED_SEARCH = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, WeakReference<Activity>> TRACKED_ACTIVITIES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile long lastApplyMs;

    private static final class SavedBarState {
        final Drawable background;
        final boolean clipToOutline;
        final float elevation;
        final float translationY;
        final float scaleX;
        final float scaleY;
        boolean darkApplied;
        String styleApplied;
        MessengerLiquidGlassView underlay;
        View activeDrop;
        ViewTreeObserver.OnPreDrawListener syncListener;
        int lastSelectedIndex = -1;

        SavedBarState(Drawable background, boolean clipToOutline, float elevation,
                      float translationY, float scaleX, float scaleY, boolean darkApplied, String styleApplied) {
            this.background = background;
            this.clipToOutline = clipToOutline;
            this.elevation = elevation;
            this.translationY = translationY;
            this.scaleX = scaleX;
            this.scaleY = scaleY;
            this.darkApplied = darkApplied;
            this.styleApplied = styleApplied;
        }
    }

    private static final class SavedSearchState {
        final Drawable background;
        final float elevation;
        final boolean clipToOutline;
        boolean darkApplied;
        String styleApplied;

        SavedSearchState(Drawable background, float elevation, boolean clipToOutline,
                         boolean darkApplied, String styleApplied) {
            this.background = background;
            this.elevation = elevation;
            this.clipToOutline = clipToOutline;
            this.darkApplied = darkApplied;
            this.styleApplied = styleApplied;
        }
    }

    private MessengerGlassTabBar() { }

    private static boolean isMainInboxActivity(Activity activity) {
        if (activity == null) return false;
        String name = activity.getClass().getName();
        return name.endsWith(".MainActivity")
                || name.endsWith("OrcaMainActivity")
                || name.endsWith("InboxActivity");
    }

    public static void attachToMainActivity(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isMainInboxActivity(activity)) return;
        if (!MessengerSettings.isApplied(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR)) return;
        TRACKED_ACTIVITIES.put(activity, new WeakReference<>(activity));

        final WeakReference<Activity> ref = new WeakReference<>(activity);
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return;

        decor.post(() -> applyOrRestore(ref.get()));
        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnGlobalLayoutListener(() -> {
                long now = System.currentTimeMillis();
                if (now - lastApplyMs < 350L) return;
                lastApplyMs = now;
                applyOrRestore(ref.get());
            });
        }
    }

    /** Re-applies current iOS 27.3 RC Liquid Glass style across all active MainActivity instances live. */
    public static void refreshAll() {
        List<Activity> list = new ArrayList<>();
        synchronized (TRACKED_ACTIVITIES) {
            for (WeakReference<Activity> ref : TRACKED_ACTIVITIES.values()) {
                Activity a = ref != null ? ref.get() : null;
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    list.add(a);
                }
            }
        }
        Activity cur = MessengerRuntime.getCurrentActivity();
        if (isMainInboxActivity(cur) && !list.contains(cur)) {
            list.add(cur);
        }
        for (int i = 0; i < list.size(); i++) {
            final Activity act = list.get(i);
            View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
            if (decor != null) {
                decor.post(() -> applyOrRestore(act));
            }
        }
        MessengerChatGlass.refreshAll();
    }

    public static void applyOrRestore(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isMainInboxActivity(activity)) return;
        if (!MessengerSettings.isApplied(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR)) return;
        try {
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof ViewGroup)) return;
            boolean enabled = MessengerSettings.isActive(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR);
            boolean imeLikelyOpen = isImeVisible(activity, root);

            if (!enabled) {
                restoreDetachedOrHiddenBars(null);
                restoreAllSearchBars(null);
                return;
            }

            boolean dark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            String styleId = MessengerSettings.getLiquidGlassStyle();
            MessengerGlassStyle.applyTransparentStatusBar(root, dark);

            // 1. Floating iOS 27.3 RC Top Inbox Search Glass Pill
            if (MessengerSettings.isGlassSearchBarEnabled() && !imeLikelyOpen) {
                View searchPill = findTopSearchPill((ViewGroup) root, root.getHeight(), root.getWidth(), 0);
                if (searchPill != null) {
                    applySearchPillGlass(searchPill, dark, styleId);
                    restoreAllSearchBars(searchPill);
                } else {
                    restoreAllSearchBars(null);
                }
            } else {
                restoreAllSearchBars(null);
            }

            // 2. Floating iOS 27.3 RC Liquid Glass Bottom Dock
            View tabBar = imeLikelyOpen ? null : findBottomTabBar((ViewGroup) root, root.getHeight());
            if (tabBar == null) {
                restoreDetachedOrHiddenBars(null);
                return;
            }
            restoreDetachedOrHiddenBars(tabBar);
            applyDockGlass(activity, (ViewGroup) root, tabBar, dark, styleId);
        } catch (Throwable t) {
            MessengerLogger.w("LiquidGlassTabBar safe fallback: " + t.getMessage());
        }
    }

    private static void applyDockGlass(Activity activity, ViewGroup contentRoot, View tabBar,
                                       boolean dark, String styleId) {
        SavedBarState state = SAVED_STATE.get(tabBar);
        if (state != null && state.darkApplied == dark && styleId.equals(state.styleApplied)) {
            if (state.underlay != null) {
                state.underlay.invalidate();
            }
            return;
        }
        if (state == null) {
            state = new SavedBarState(
                    tabBar.getBackground(),
                    tabBar.getClipToOutline(),
                    tabBar.getElevation(),
                    tabBar.getTranslationY(),
                    tabBar.getScaleX(),
                    tabBar.getScaleY(),
                    dark,
                    styleId
            );
            SAVED_STATE.put(tabBar, state);
        } else {
            state.darkApplied = dark;
            state.styleApplied = styleId;
        }

        float density = activity.getResources().getDisplayMetrics().density;
        float cornerRadiusPx = 32f * density;
        ViewParent parent = tabBar.getParent();
        View backdropSource = findBackdropSibling(contentRoot, tabBar);
        boolean canUseLiveGpu = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && parent instanceof FrameLayout
                && backdropSource != null
                && backdropSource != tabBar
                && !isAncestorOf(tabBar, backdropSource);

        // Balanced floating iOS 27.3 RC capsule geometry (no horizontal icon squishing).
        tabBar.setClipToOutline(true);
        tabBar.setScaleX(0.94f);
        tabBar.setScaleY(0.96f);
        tabBar.setTranslationY(-14f * density);

        if (canUseLiveGpu) {
            FrameLayout host = (FrameLayout) parent;
            MessengerLiquidGlassView glass = state.underlay;
            if (glass == null || glass.getParent() != host) {
                detachUnderlay(tabBar, state);
                glass = new MessengerLiquidGlassView(activity);
                glass.setTag(TAG_DOCK_GLASS);
                glass.setClickable(false);
                glass.setFocusable(false);
                glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                glass.setCornerRadius(cornerRadiusPx);
                glass.setBackdropSource(backdropSource);
                glass.setSampleNearestSourceEdge(true);
                glass.setDynamicBackground(true);

                // Sliding active-tab glass drop capsule inside the GPU dock underlay.
                View drop = new View(activity);
                drop.setTag(TAG_ACTIVE_DROP);
                drop.setClickable(false);
                drop.setFocusable(false);
                drop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                drop.setVisibility(View.INVISIBLE);
                glass.addView(drop, new FrameLayout.LayoutParams(0, 0, Gravity.TOP | Gravity.START));
                state.activeDrop = drop;

                int idx = Math.max(0, host.indexOfChild(tabBar));
                host.addView(glass, idx, new FrameLayout.LayoutParams(
                        Math.max(1, Math.round(tabBar.getWidth() * 0.94f)),
                        Math.max(1, tabBar.getHeight()),
                        Gravity.TOP | Gravity.START));
                state.underlay = glass;
                installDockSyncListener(host, tabBar, state, density);
            }
            MessengerGlassStyle.applyStyle(glass, activity, styleId, dark, true);
            glass.setCornerRadius(cornerRadiusPx);
            GradientDrawable dockRim = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    dark ? new int[] { 0x30FFFFFF, 0x06FFFFFF, 0x00000000, 0x18FFFFFF }
                         : new int[] { 0x56FFFFFF, 0x0CFFFFFF, 0x00000000, 0x24FFFFFF });
            dockRim.setCornerRadius(cornerRadiusPx);
            dockRim.setStroke(Math.max(2, Math.round(density * 1.1f)),
                    MessengerGlassStyle.resolveHairline(MessengerGlassStyle.specFor(styleId), dark));
            glass.setForeground(dockRim);
            styleActiveDrop(state.activeDrop, activity, dark, styleId);
            tabBar.setBackgroundColor(Color.TRANSPARENT);
            tabBar.setElevation(glass.getElevation() + density);
        } else {
            detachUnderlay(tabBar, state);
            tabBar.setBackground(MessengerGlassStyle.createSpecularFallbackDrawable(
                    activity, styleId, dark, cornerRadiusPx));
            tabBar.setElevation((dark ? 8f : 10f) * density);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                tabBar.setOutlineAmbientShadowColor(dark ? 0x55000000 : 0x2A18283C);
                tabBar.setOutlineSpotShadowColor(dark ? 0x88000000 : 0x4818283C);
            }
        }
    }

    private static void styleActiveDrop(View drop, Context ctx, boolean dark, String styleId) {
        if (drop == null || ctx == null) return;
        float density = ctx.getResources().getDisplayMetrics().density;
        boolean soft = MessengerGlassStyle.STYLE_SOFT_BLUR.equals(styleId);
        int accent = MessengerWave13Helpers.getCustomAccentColorInt() & 0x00FFFFFF;
        GradientDrawable body = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark
                        ? (soft ? new int[] { 0x48C6E5FF, 0x26345A78 } : new int[] { 0x3CFFFFFF, (0x24000000 | accent) })
                        : (soft ? new int[] { 0xD4FFFFFF, 0x9CE8F2FF } : new int[] { 0xCCFFFFFF, (0x28000000 | accent) }));
        body.setCornerRadius(28f * density);
        body.setStroke(Math.max(1, Math.round(density * 1.0f)), dark ? 0x76FFFFFF : 0x82FFFFFF);

        GradientDrawable domeGloss = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[] { 0x46FFFFFF, 0x08FFFFFF, 0x00000000 }
                     : new int[] { 0x64FFFFFF, 0x10FFFFFF, 0x00000000 });
        domeGloss.setCornerRadius(28f * density);

        drop.setBackground(new LayerDrawable(new Drawable[] { body, domeGloss }));
    }

    private static void installDockSyncListener(
            final FrameLayout host,
            final View tabBar,
            final SavedBarState state,
            final float density
    ) {
        final int[] hostLoc = new int[2];
        final int[] barLoc = new int[2];
        final int[] childLoc = new int[2];
        final int dropPadX = Math.round(5f * density);
        final int dropPadY = Math.round(5f * density);

        final ViewTreeObserver.OnPreDrawListener sync = () -> {
            MessengerLiquidGlassView glass = state.underlay;
            if (glass == null || glass.getParent() != host || !tabBar.isAttachedToWindow()) return true;
            if (!tabBar.isShown() || tabBar.getWidth() <= 0 || tabBar.getHeight() <= 0) {
                if (glass.getVisibility() != View.GONE) glass.setVisibility(View.GONE);
                return true;
            }
            if (glass.getVisibility() != View.VISIBLE) glass.setVisibility(View.VISIBLE);

            host.getLocationInWindow(hostLoc);
            tabBar.getLocationInWindow(barLoc);
            int visualW = Math.max(1, Math.round(tabBar.getWidth() * tabBar.getScaleX()));
            int visualH = Math.max(1, Math.round(tabBar.getHeight() * tabBar.getScaleY()));

            ViewGroup.LayoutParams lp = glass.getLayoutParams();
            if (lp != null && (lp.width != visualW || lp.height != visualH)) {
                lp.width = visualW;
                lp.height = visualH;
                glass.setLayoutParams(lp);
            }
            float tx = (barLoc[0] - hostLoc[0]) - glass.getLeft();
            float ty = (barLoc[1] - hostLoc[1]) - glass.getTop();
            if (Math.abs(glass.getTranslationX() - tx) >= 0.5f) glass.setTranslationX(tx);
            if (Math.abs(glass.getTranslationY() - ty) >= 0.5f) glass.setTranslationY(ty);

            // Track selected tab slot inside tabBar & glide the iOS 27.3 RC active glass drop smoothly.
            if (state.activeDrop != null && tabBar instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) tabBar;
                int selIdx = findSelectedTabIndex(vg);
                if (selIdx >= 0 && selIdx < vg.getChildCount()) {
                    View selectedTab = vg.getChildAt(selIdx);
                    if (selectedTab != null && selectedTab.getWidth() > 0 && selectedTab.getHeight() > 0) {
                        selectedTab.getLocationInWindow(childLoc);
                        int dropW = Math.max(Math.round(36f * density),
                                Math.round(selectedTab.getWidth() * tabBar.getScaleX()) - dropPadX * 2);
                        int dropH = Math.max(Math.round(30f * density), visualH - dropPadY * 2);
                        float targetX = (childLoc[0] - barLoc[0]) + dropPadX;
                        float targetY = dropPadY;

                        ViewGroup.LayoutParams dlp = state.activeDrop.getLayoutParams();
                        if (dlp != null && (dlp.width != dropW || dlp.height != dropH)) {
                            dlp.width = dropW;
                            dlp.height = dropH;
                            state.activeDrop.setLayoutParams(dlp);
                        }
                        if (state.activeDrop.getVisibility() != View.VISIBLE) {
                            state.activeDrop.setTranslationX(targetX);
                            state.activeDrop.setTranslationY(targetY);
                            state.activeDrop.setVisibility(View.VISIBLE);
                            state.lastSelectedIndex = selIdx;
                        } else if (selIdx != state.lastSelectedIndex) {
                            state.lastSelectedIndex = selIdx;
                            boolean animOn = Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled();
                            if (animOn) {
                                state.activeDrop.animate().cancel();
                                state.activeDrop.animate()
                                        .translationX(targetX)
                                        .translationY(targetY)
                                        .setDuration(240L)
                                        .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
                                        .start();
                                if (MessengerSettings.isGlassDockStretchEnabled()) {
                                    pulseDockStretch(glass);
                                    MessengerWave17ApexHelpers.tapticTick(tabBar.getContext());
                                    try {
                                        tabBar.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                                    } catch (Throwable ignored) { }
                                }
                            } else {
                                state.activeDrop.setTranslationX(targetX);
                                state.activeDrop.setTranslationY(targetY);
                            }
                        }
                    }
                }
            }
            return true;
        };

        state.syncListener = sync;
        ViewTreeObserver vto = tabBar.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(sync);
        }
    }

    private static void pulseDockStretch(final View glass) {
        if (glass == null) return;
        glass.animate().cancel();
        glass.animate()
                .scaleX(1.035f)
                .scaleY(1.09f)
                .setDuration(105L)
                .withEndAction(() -> glass.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(240L)
                        .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
                        .start())
                .start();
    }

    private static int findSelectedTabIndex(ViewGroup tabBar) {
        for (int i = 0; i < tabBar.getChildCount(); i++) {
            View child = tabBar.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child.isSelected() || child.isActivated()) return i;
            if (child instanceof ViewGroup && hasSelectedDescendant((ViewGroup) child, 0)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean hasSelectedDescendant(ViewGroup vg, int depth) {
        if (depth > 3) return false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c == null) continue;
            if (c.isSelected() || c.isActivated()) return true;
            if (c instanceof ViewGroup && hasSelectedDescendant((ViewGroup) c, depth + 1)) return true;
        }
        return false;
    }

    private static void applySearchPillGlass(View searchPill, boolean dark, String styleId) {
        SavedSearchState prev = SAVED_SEARCH.get(searchPill);
        if (prev != null && prev.darkApplied == dark && styleId.equals(prev.styleApplied)) return;
        if (prev == null) {
            SAVED_SEARCH.put(searchPill, new SavedSearchState(
                    searchPill.getBackground(),
                    searchPill.getElevation(),
                    searchPill.getClipToOutline(),
                    dark,
                    styleId));
        } else {
            prev.darkApplied = dark;
            prev.styleApplied = styleId;
        }
        float density = searchPill.getResources().getDisplayMetrics().density;
        float radiusPx = Math.max(20f * density, searchPill.getHeight() / 2f);
        searchPill.setBackground(MessengerGlassStyle.createSpecularFallbackDrawable(
                searchPill.getContext(), styleId, dark, radiusPx));
        searchPill.setClipToOutline(true);
        searchPill.setElevation((dark ? 2f : 4f) * density);
    }

    private static void restoreAllSearchBars(View keepSearch) {
        synchronized (SAVED_SEARCH) {
            Iterator<Map.Entry<View, SavedSearchState>> it = SAVED_SEARCH.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, SavedSearchState> e = it.next();
                View v = e.getKey();
                SavedSearchState prev = e.getValue();
                if (v == null || v == keepSearch) continue;
                it.remove();
                if (prev != null) {
                    v.setBackground(prev.background);
                    v.setElevation(prev.elevation);
                    v.setClipToOutline(prev.clipToOutline);
                }
            }
        }
    }

    private static void detachUnderlay(View tabBar, SavedBarState state) {
        if (state == null) return;
        if (state.syncListener != null && tabBar != null) {
            ViewTreeObserver vto = tabBar.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(state.syncListener);
            }
            state.syncListener = null;
        }
        if (state.underlay != null) {
            ViewParent p = state.underlay.getParent();
            if (p instanceof ViewGroup) {
                ((ViewGroup) p).removeView(state.underlay);
            }
            state.underlay = null;
            state.activeDrop = null;
            state.lastSelectedIndex = -1;
        }
    }

    private static void restoreDetachedOrHiddenBars(View keepBar) {
        synchronized (SAVED_STATE) {
            Iterator<Map.Entry<View, SavedBarState>> it = SAVED_STATE.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, SavedBarState> entry = it.next();
                View bar = entry.getKey();
                SavedBarState prev = entry.getValue();
                if (bar == null || bar == keepBar) continue;
                it.remove();
                if (prev != null) {
                    detachUnderlay(bar, prev);
                    bar.setBackground(prev.background);
                    bar.setClipToOutline(prev.clipToOutline);
                    bar.setElevation(prev.elevation);
                    bar.setTranslationY(prev.translationY);
                    bar.setScaleX(prev.scaleX);
                    bar.setScaleY(prev.scaleY);
                }
            }
        }
    }

    private static View findBackdropSibling(ViewGroup contentRoot, View tabBar) {
        // Prefer the largest visible sibling sharing the tabBar's parent container (e.g. inbox pager).
        ViewParent parent = tabBar.getParent();
        if (parent instanceof ViewGroup) {
            ViewGroup pg = (ViewGroup) parent;
            View best = null;
            long bestArea = 0L;
            for (int i = 0; i < pg.getChildCount(); i++) {
                View sib = pg.getChildAt(i);
                if (sib == null || sib == tabBar || sib instanceof MessengerLiquidGlassView) continue;
                if (sib.getVisibility() != View.VISIBLE) continue;
                long area = (long) Math.max(0, sib.getWidth()) * Math.max(0, sib.getHeight());
                if (area > bestArea && sib.getHeight() > tabBar.getHeight() * 2) {
                    bestArea = area;
                    best = sib;
                }
            }
            if (best != null) return best;
        }
        // Fallback: find the largest visible RecyclerView inside contentRoot that does not hold tabBar.
        return findFirstNonAncestorRecycler(contentRoot, tabBar, 0);
    }

    private static View findFirstNonAncestorRecycler(ViewGroup vg, View tabBar, int depth) {
        if (vg == null || depth > 7) return null;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c == null || c == tabBar || c instanceof MessengerLiquidGlassView) continue;
            if (c.getVisibility() != View.VISIBLE) continue;
            if (c.getClass().getName().contains("RecyclerView")
                    && c.getHeight() > tabBar.getHeight() * 2
                    && !isAncestorOf(c, tabBar)) {
                return c;
            }
            if (c instanceof ViewGroup) {
                View nested = findFirstNonAncestorRecycler((ViewGroup) c, tabBar, depth + 1);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static View findTopSearchPill(ViewGroup parent, int rootH, int rootW, int depth) {
        if (parent == null || rootH <= 0 || rootW <= 0 || depth > 8) return null;
        float density = parent.getResources().getDisplayMetrics().density;
        int minH = Math.round(32f * density);
        int maxH = Math.round(58f * density);
        int minW = Math.round(rootW * 0.52f);
        int maxTopY = Math.round(rootH * 0.28f);
        int[] loc = new int[2];

        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof MessengerLiquidGlassView || TAG_QUICK_PILL.equals(child.getTag())) continue;
            int h = child.getHeight();
            int w = child.getWidth();
            if (h >= minH && h <= maxH && w >= minW && w <= rootW) {
                child.getLocationInWindow(loc);
                if (loc[1] >= 0 && loc[1] <= maxTopY && looksLikeSearchPill(child)) {
                    return child;
                }
            }
            if (child instanceof ViewGroup && !child.getClass().getName().contains("RecyclerView")) {
                View nested = findTopSearchPill((ViewGroup) child, rootH, rootW, depth + 1);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static boolean looksLikeSearchPill(View view) {
        if (view instanceof EditText) return true;
        CharSequence cd = view.getContentDescription();
        if (cd != null) {
            String lower = cd.toString().toLowerCase(java.util.Locale.ROOT);
            if (lower.contains("search") || lower.contains("tìm")) return true;
        }
        if (view instanceof TextView) {
            CharSequence hint = ((TextView) view).getHint();
            CharSequence text = ((TextView) view).getText();
            String joined = ((hint != null ? hint.toString() : "") + " " + (text != null ? text.toString() : ""))
                    .toLowerCase(java.util.Locale.ROOT);
            if (joined.contains("search") || joined.contains("tìm kiếm") || joined.contains("tìm")) {
                return true;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c instanceof EditText) return true;
                if (c instanceof TextView) {
                    CharSequence t = ((TextView) c).getText();
                    CharSequence h = ((TextView) c).getHint();
                    String s = ((t != null ? t.toString() : "") + " " + (h != null ? h.toString() : ""))
                            .toLowerCase(java.util.Locale.ROOT);
                    if (s.contains("search") || s.contains("tìm kiếm")) return true;
                }
            }
        }
        return false;
    }

    private static boolean isAncestorOf(View ancestor, View descendant) {
        if (ancestor == null || descendant == null) return false;
        ViewParent p = descendant.getParent();
        while (p instanceof View) {
            if (p == ancestor) return true;
            p = p.getParent();
        }
        return false;
    }

    private static boolean isImeVisible(Activity activity, View root) {
        if (Build.VERSION.SDK_INT >= 30) {
            return Api30Ime.isVisible(root);
        }
        if (activity.isInMultiWindowMode()) {
            return false;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        int windowHeight = decor != null && decor.getHeight() > 0
                ? decor.getHeight()
                : activity.getResources().getDisplayMetrics().heightPixels;
        return windowHeight > 0 && root.getHeight() > 0 && root.getHeight() < (int) (windowHeight * 0.72f);
    }

    private static final class Api30Ime {
        static boolean isVisible(View root) {
            try {
                WindowInsets insets = root.getRootWindowInsets();
                return insets != null && insets.isVisible(WindowInsets.Type.ime());
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    private static View findBottomTabBar(ViewGroup parent, int rootHeight) {
        if (rootHeight <= 0) return null;
        int minH = (int) (40 * parent.getResources().getDisplayMetrics().density);
        int maxH = (int) (96 * parent.getResources().getDisplayMetrics().density);
        int count = parent.getChildCount();
        for (int i = count - 1; i >= 0; i--) {
            View child = parent.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof MessengerLiquidGlassView) continue;
            if (child instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) child;
                int h = vg.getHeight();
                int w = vg.getWidth();
                int[] loc = new int[2];
                vg.getLocationInWindow(loc);
                boolean nearBottom = (loc[1] + h) >= (rootHeight - maxH) && loc[1] > (rootHeight / 2);
                if (nearBottom && h >= minH && h <= maxH && w >= (parent.getWidth() * 3 / 4)
                        && vg.getChildCount() >= 2 && vg.getChildCount() <= 6) {
                    return vg;
                }
                View nested = findBottomTabBar(vg, rootHeight);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    static void clearTestState() {
        SAVED_STATE.clear();
        SAVED_SEARCH.clear();
        TRACKED_ACTIVITIES.clear();
    }
}
