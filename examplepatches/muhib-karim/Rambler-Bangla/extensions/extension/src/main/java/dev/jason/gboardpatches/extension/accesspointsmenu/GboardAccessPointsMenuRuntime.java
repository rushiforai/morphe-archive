package dev.jason.gboardpatches.extension.accesspointsmenu;

import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.util.*;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

public final class GboardAccessPointsMenuRuntime {
    public static final int LEGACY_BODY = 0x7f0b070c, MODERN_BODY = 0x7f0b070d;
    public static final int LEGACY_LAYOUT = 0x7f0e062e, MODERN_KEYBOARD_LAYOUT = 0x7f0e01aa;
    private static final Map<View, Snapshot> PENDING = new WeakHashMap<>();
    private static final Map<View, Boolean> LEGACY_POPUPS = new WeakHashMap<>();
    private GboardAccessPointsMenuRuntime() { }

    public static int selectBody(int stock) { return selectBody(stock, preferences()); }
    static int selectBody(int stock, SharedPreferences p) { return selectChoice(stock, LEGACY_BODY, MODERN_BODY, readModernOrNull(p)); }
    public static int selectKeyboardLayout(int stock) { return selectKeyboardLayout(stock, preferences()); }
    static int selectKeyboardLayout(int stock, SharedPreferences p) { return selectChoice(stock, LEGACY_LAYOUT, MODERN_KEYBOARD_LAYOUT, readModernOrNull(p)); }
    private static int selectChoice(int stock, int legacy, int modern, Boolean useModern) {
        return useModern == null || (stock != legacy && stock != modern) ? stock : (useModern ? modern : legacy);
    }

    static Boolean readModernOrNull(SharedPreferences prefs) {
        if (prefs == null) return null;
        try {
            String key = GboardAccessPointsMenuSettings.PREF_KEY_ENABLED;
            if (!prefs.contains(key)) return GboardAccessPointsMenuSettings.DEFAULT_ENABLED;
            try { return prefs.getBoolean(key, GboardAccessPointsMenuSettings.DEFAULT_ENABLED); }
            catch (ClassCastException wrongType) {
                String raw = prefs.getString(key, null);
                return "true".equalsIgnoreCase(raw) ? Boolean.TRUE : ("false".equalsIgnoreCase(raw) ? Boolean.FALSE : null);
            }
        } catch (Throwable ignored) { return null; }
    }

    private static SharedPreferences preferences() { try { return GboardFlagRuntimeContext.preferencesOrNull(); } catch (Throwable ignored) { return null; } }
    public static boolean wantsLegacy() { return Boolean.FALSE.equals(readModernOrNull(preferences())); }
    public static void prepareDrag(View popup, ImageView replacement) { prepareDrag(popup, replacement, readModernOrNull(preferences())); }

    static void prepareDrag(View popup, ImageView replacement, Boolean modern) {
        if (!Boolean.FALSE.equals(modern) || popup == null || replacement == null) return;
        View c = popup.findViewById(0x7f0b007f);
        if (!(c instanceof FrameLayout frame) || !(frame.findViewById(0x7f0b03c2) instanceof ImageView)) return;
        try {
            int width, height, padding; TypedArray d = popup.getContext().obtainStyledAttributes(new int[] {0x7f040018, 0x7f040015, 0x7f040014});
            try {
                if (!d.hasValue(0) || !d.hasValue(1) || !d.hasValue(2)) return;
                width = d.getDimensionPixelSize(0, 0); height = d.getDimensionPixelSize(1, 0); padding = d.getDimensionPixelSize(2, -1);
            } finally { d.recycle(); }
            applyLegacyPresentation(popup, replacement, frame, width, height, padding, popup.getContext().getDrawable(0x7f080233));
        } catch (Throwable ignored) {}
    }

    static void applyLegacyPresentation(View popup, ImageView rep, FrameLayout frame, int w, int h, int pad, Drawable bg) {
        if (w <= 0 || h <= 0 || pad < 0) return;
        Snapshot snap = null;
        try {
            rep.setId(0x7f0b03c2); rep.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            rep.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO); rep.setBackground(bg);
            snap = new Snapshot(frame); frame.removeAllViews();
            frame.setLayoutParams(new FrameLayout.LayoutParams(w, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.LEFT | Gravity.TOP));
            frame.setBackgroundColor(Color.TRANSPARENT); frame.setPadding(pad, 0, pad, 0);
            frame.addView(rep, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h, Gravity.CENTER));
            frame.setVisibility(View.GONE);
            synchronized (PENDING) { PENDING.put(popup, snap); }
        } catch (Throwable ignored) { if (snap != null) snap.restore(); }
    }

    public static void completeDrag(View popup) { synchronized (PENDING) { if (PENDING.remove(popup) != null) LEGACY_POPUPS.put(popup, Boolean.TRUE); } }
    public static void rollbackDrag(View popup) { synchronized (PENDING) { Snapshot s = PENDING.remove(popup); LEGACY_POPUPS.remove(popup); if (s != null) s.restore(); } }
    public static boolean dragMode(View popup, boolean stock) { synchronized (PENDING) { return !LEGACY_POPUPS.containsKey(popup) && stock; } }
    public static float dragScale(View popup, float stock) { synchronized (PENDING) { return LEGACY_POPUPS.containsKey(popup) ? 1.3f : stock; } }

    private static final class Snapshot {
        final FrameLayout frame; final List<View> children = new ArrayList<>(); final List<ViewGroup.LayoutParams> layouts = new ArrayList<>();
        final Drawable bg; final ViewGroup.LayoutParams lp; final int l, t, r, b, vis;
        Snapshot(FrameLayout frame) {
            this.frame = frame;
            for (int i = 0; i < frame.getChildCount(); i++) { View c = frame.getChildAt(i); children.add(c); layouts.add(c.getLayoutParams()); }
            bg = frame.getBackground(); lp = frame.getLayoutParams();
            l = frame.getPaddingLeft(); t = frame.getPaddingTop(); r = frame.getPaddingRight(); b = frame.getPaddingBottom(); vis = frame.getVisibility();
        }
        void restore() {
            frame.removeAllViews(); for (int i = 0; i < children.size(); i++) frame.addView(children.get(i), layouts.get(i));
            frame.setBackground(bg); frame.setLayoutParams(lp); frame.setPadding(l, t, r, b); frame.setVisibility(vis);
        }
    }

    public static Object applyOverriddenFlagValue(String flagName, Object stockResult) {
        try {
            if (!GboardAccessPointsMenuPolicy.MENU_REDESIGN_FLAG.equals(flagName) || !(stockResult instanceof Boolean)) return stockResult;
            SharedPreferences p = GboardFlagRuntimeContext.preferencesOrNull();
            return p == null ? stockResult : applyOverriddenFlagValue(flagName, stockResult, p);
        } catch (Throwable ignored) { return stockResult; }
    }
    static Object applyOverriddenFlagValue(String flagName, Object stockResult, SharedPreferences prefs) {
        return GboardAccessPointsMenuPolicy.mirrorSwitch(flagName, stockResult, GboardAccessPointsMenuSettings.readEnabled(prefs));
    }
}
