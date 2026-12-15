/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle;
import app.zaxor.extension.messenger.liquidglass.MessengerLiquidGlassView;

/**
 * iOS 27.3 RC Liquid Glass controller for Messenger's in-chat Top Header ({@code TitleBar}) and
 * Floating Bottom Composer ({@code Composer}) hooked via {@code TranslucentChatBarsPatch}.
 *
 * <p>On Android 12+ (API 31+) inside overlay parents, mounts a live GPU {@link MessengerLiquidGlassView}
 * underlay behind the chat header and composer that refracts and blurs real scrolling messages
 * underneath (with {@code setSampleNearestSourceEdge(true)} to eliminate edge seams). On API 26–30
 * or non-overlay containers, renders a crisp multi-layer specular frosted glass drawable. Cleanly
 * restores 100% of original backgrounds and detaches underlays whenever disabled.
 */
public final class MessengerChatGlass {
    private static final String TAG_CHAT_GLASS_PREFIX = "zaxor_msg_chat_glass_";

    private static final Map<View, ChatBarHandle> HANDLES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, WeakReference<ViewGroup>> ACTIVE_ROOTS = Collections.synchronizedMap(new WeakHashMap<>());

    private static final class ChatBarHandle {
        final View bar;
        final boolean isComposer;
        final Drawable originalBg;
        final float originalElevation;
        final boolean originalClipToOutline;
        MessengerLiquidGlassView underlay;
        ViewTreeObserver.OnPreDrawListener preDrawListener;
        boolean darkApplied;
        String styleApplied;

        ChatBarHandle(View bar, boolean isComposer, Drawable originalBg, float originalElevation,
                      boolean originalClipToOutline, boolean darkApplied, String styleApplied) {
            this.bar = bar;
            this.isComposer = isComposer;
            this.originalBg = originalBg;
            this.originalElevation = originalElevation;
            this.originalClipToOutline = originalClipToOutline;
            this.darkApplied = darkApplied;
            this.styleApplied = styleApplied;
        }
    }

    private MessengerChatGlass() { }

    /** Entry point invoked from {@link MessengerAppearanceWave3Helpers#onChatViewCreatedForTranslucentBars}. */
    public static void applyOrRestore(View root) {
        if (!(root instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) root;
        ACTIVE_ROOTS.put(vg, new WeakReference<>(vg));
        boolean enabled = MessengerSettings.isActive(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS);
        try {
            if (!enabled) {
                restoreInside(vg);
                return;
            }
            Context ctx = vg.getContext();
            boolean dark = isDarkMode(ctx);
            String styleId = MessengerSettings.getLiquidGlassStyle();
            View backdropList = findMessageListBackdrop(vg, 0);

            List<View> headers = new ArrayList<>(2);
            List<View> composers = new ArrayList<>(2);
            findChatBars(vg, headers, composers, 0);

            for (int i = 0; i < headers.size(); i++) {
                dressBar(headers.get(i), false, backdropList, dark, styleId);
            }
            for (int i = 0; i < composers.size(); i++) {
                dressBar(composers.get(i), true, backdropList, dark, styleId);
            }
            MessengerGlassStyle.applyTransparentStatusBar(vg, dark);
        } catch (Throwable t) {
            MessengerLogger.w("MessengerChatGlass safe fallback: " + t.getMessage());
        }
    }

    /** Re-applies the current iOS 27.3 RC Liquid Glass style to every open chat screen live. */
    public static void refreshAll() {
        List<ViewGroup> roots = new ArrayList<>();
        synchronized (ACTIVE_ROOTS) {
            for (WeakReference<ViewGroup> ref : ACTIVE_ROOTS.values()) {
                ViewGroup vg = ref != null ? ref.get() : null;
                if (vg != null && vg.isAttachedToWindow()) {
                    roots.add(vg);
                }
            }
        }
        for (int i = 0; i < roots.size(); i++) {
            final ViewGroup vg = roots.get(i);
            vg.post(() -> applyOrRestore(vg));
        }
    }

    private static void dressBar(View bar, boolean isComposer, View backdropSource, boolean dark, String styleId) {
        if (bar == null) return;
        Context ctx = bar.getContext();
        float density = ctx.getResources().getDisplayMetrics().density;
        float cornerRadiusPx = isComposer ? (28f * density) : (20f * density);

        ChatBarHandle handle = HANDLES.get(bar);
        if (handle != null && handle.darkApplied == dark && styleId.equals(handle.styleApplied)) {
            if (handle.underlay != null) {
                handle.underlay.setVisibility(bar.getVisibility());
                handle.underlay.invalidate();
            }
            return;
        }
        if (handle == null) {
            handle = new ChatBarHandle(
                    bar,
                    isComposer,
                    bar.getBackground(),
                    bar.getElevation(),
                    bar.getClipToOutline(),
                    dark,
                    styleId
            );
            HANDLES.put(bar, handle);
        } else {
            handle.darkApplied = dark;
            handle.styleApplied = styleId;
        }

        ViewParent parent = bar.getParent();
        boolean canMountLiveGpu = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && parent instanceof FrameLayout
                && backdropSource != null
                && backdropSource != bar
                && !isAncestorOf(bar, backdropSource);

        if (canMountLiveGpu) {
            FrameLayout host = (FrameLayout) parent;
            MessengerLiquidGlassView glass = handle.underlay;
            if (glass == null || glass.getParent() != host) {
                removeUnderlay(handle);
                glass = new MessengerLiquidGlassView(ctx);
                glass.setTag(TAG_CHAT_GLASS_PREFIX + (isComposer ? "composer" : "header"));
                glass.setClickable(false);
                glass.setFocusable(false);
                glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                glass.setBackdropSource(backdropSource);
                glass.setSampleNearestSourceEdge(true);
                glass.setDynamicBackground(true);
                glass.setCornerRadius(cornerRadiusPx);
                int idx = Math.max(0, host.indexOfChild(bar));
                host.addView(glass, idx, new FrameLayout.LayoutParams(
                        Math.max(1, bar.getWidth()), Math.max(1, bar.getHeight()), Gravity.TOP | Gravity.START));
                handle.underlay = glass;
                attachBoundsSync(handle, host, bar, glass, isComposer, density);
            }
            MessengerGlassStyle.applyStyle(glass, ctx, styleId, dark, isComposer);
            glass.setCornerRadius(cornerRadiusPx);
            GradientDrawable rim = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    dark ? new int[] { 0x34FFFFFF, 0x06FFFFFF, 0x16FFFFFF }
                         : new int[] { 0x56FFFFFF, 0x0AFFFFFF, 0x22FFFFFF });
            rim.setCornerRadius(cornerRadiusPx);
            rim.setStroke(Math.max(2, Math.round(density * 1.05f)),
                    MessengerGlassStyle.resolveHairline(MessengerGlassStyle.specFor(styleId), dark));
            glass.setForeground(rim);
            bar.setBackgroundColor(Color.TRANSPARENT);
            bar.setClipToOutline(isComposer);
        } else {
            removeUnderlay(handle);
            bar.setBackground(MessengerGlassStyle.createSpecularFallbackDrawable(
                    ctx, styleId, dark, cornerRadiusPx));
            bar.setClipToOutline(true);
            bar.setElevation((isComposer ? 8f : 4f) * density);
        }
    }

    private static void attachBoundsSync(
            final ChatBarHandle handle,
            final FrameLayout host,
            final View bar,
            final MessengerLiquidGlassView glass,
            final boolean isComposer,
            final float density
    ) {
        final int[] hostLoc = new int[2];
        final int[] barLoc = new int[2];
        final int sideInset = isComposer ? Math.round(8f * density) : Math.round(6f * density);
        final int vertInset = isComposer ? Math.round(3f * density) : 0;

        final ViewTreeObserver.OnPreDrawListener listener = () -> {
            if (glass.getParent() != host || !bar.isAttachedToWindow()) return true;
            if (!bar.isShown() || bar.getWidth() <= 0 || bar.getHeight() <= 0) {
                if (glass.getVisibility() != View.GONE) glass.setVisibility(View.GONE);
                return true;
            }
            if (glass.getVisibility() != View.VISIBLE) glass.setVisibility(View.VISIBLE);

            host.getLocationInWindow(hostLoc);
            bar.getLocationInWindow(barLoc);
            int targetW = Math.max(1, bar.getWidth() - sideInset * 2);
            int targetH = Math.max(1, bar.getHeight() - vertInset * 2);
            ViewGroup.LayoutParams lp = glass.getLayoutParams();
            if (lp != null && (lp.width != targetW || lp.height != targetH)) {
                lp.width = targetW;
                lp.height = targetH;
                glass.setLayoutParams(lp);
            }
            float tx = (barLoc[0] - hostLoc[0]) + sideInset - glass.getLeft();
            float ty = (barLoc[1] - hostLoc[1]) + vertInset - glass.getTop();
            if (Math.abs(glass.getTranslationX() - tx) >= 0.5f) glass.setTranslationX(tx);
            if (Math.abs(glass.getTranslationY() - ty) >= 0.5f) glass.setTranslationY(ty);
            return true;
        };
        handle.preDrawListener = listener;
        ViewTreeObserver vto = bar.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(listener);
        }
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }

            @Override public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                removeUnderlay(handle);
            }
        });
    }

    private static void restoreInside(ViewGroup root) {
        synchronized (HANDLES) {
            java.util.Iterator<Map.Entry<View, ChatBarHandle>> it = HANDLES.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, ChatBarHandle> e = it.next();
                View bar = e.getKey();
                ChatBarHandle h = e.getValue();
                if (bar == null || h == null) {
                    it.remove();
                    continue;
                }
                if (root == null || isAncestorOf(root, bar)) {
                    removeUnderlay(h);
                    bar.setBackground(h.originalBg);
                    bar.setElevation(h.originalElevation);
                    bar.setClipToOutline(h.originalClipToOutline);
                    it.remove();
                }
            }
        }
    }

    private static void removeUnderlay(ChatBarHandle handle) {
        if (handle == null) return;
        if (handle.preDrawListener != null && handle.bar != null) {
            ViewTreeObserver vto = handle.bar.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(handle.preDrawListener);
            }
            handle.preDrawListener = null;
        }
        if (handle.underlay != null) {
            ViewParent p = handle.underlay.getParent();
            if (p instanceof ViewGroup) {
                ((ViewGroup) p).removeView(handle.underlay);
            }
            handle.underlay = null;
        }
    }

    private static void findChatBars(ViewGroup vg, List<View> headers, List<View> composers, int depth) {
        if (vg == null || depth > 5) return;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child == null) continue;
            if (child instanceof MessengerLiquidGlassView) continue;
            String cn = child.getClass().getName();
            if (cn.contains("TitleBar")) {
                headers.add(child);
                continue;
            }
            if (cn.contains("Composer") && !cn.contains("ActionButton")) {
                composers.add(child);
                continue;
            }
            if (child instanceof ViewGroup && !cn.contains("RecyclerView")) {
                findChatBars((ViewGroup) child, headers, composers, depth + 1);
            }
        }
    }

    private static View findMessageListBackdrop(ViewGroup vg, int depth) {
        if (vg == null || depth > 5) return null;
        View best = null;
        long bestArea = 0L;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child == null || child instanceof MessengerLiquidGlassView) continue;
            String cn = child.getClass().getName();
            if (cn.contains("RecyclerView") && child.getVisibility() == View.VISIBLE) {
                return child;
            }
            if (!cn.contains("TitleBar") && !cn.contains("Composer") && child.getVisibility() == View.VISIBLE) {
                long area = (long) Math.max(0, child.getWidth()) * Math.max(0, child.getHeight());
                if (area > bestArea) {
                    bestArea = area;
                    best = child;
                }
            }
            if (child instanceof ViewGroup) {
                View nested = findMessageListBackdrop((ViewGroup) child, depth + 1);
                if (nested != null && nested.getClass().getName().contains("RecyclerView")) {
                    return nested;
                }
            }
        }
        return best;
    }

    private static boolean isAncestorOf(View possibleAncestor, View target) {
        if (possibleAncestor == null || target == null) return false;
        ViewParent p = target.getParent();
        while (p instanceof View) {
            if (p == possibleAncestor) return true;
            p = p.getParent();
        }
        return false;
    }

    private static boolean isDarkMode(Context ctx) {
        if (ctx == null || ctx.getResources() == null) return false;
        return (ctx.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static void clearTestState() {
        HANDLES.clear();
        ACTIVE_ROOTS.clear();
    }
}
