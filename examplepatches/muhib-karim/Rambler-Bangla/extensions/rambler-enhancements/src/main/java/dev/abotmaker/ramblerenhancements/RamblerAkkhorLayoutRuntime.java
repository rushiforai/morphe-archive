/*
 * Runtime visibility controller for the optional Bangla ZWNJ/ZWJ bottom-row key.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Hides Gboard's stock Bangla ZWNJ/ZWJ key (slot {@code 0x7F0B0006}) by default on Akkhor and
 * stock Bangla (Bangladesh) layouts, and restores it when the user enables the setting in
 * Patches -> Layout & Toolbar -> Keyboard Layouts.
 */
public final class RamblerAkkhorLayoutRuntime {
    public static final String BANGLA_BODY_TAG = "rambler_akkhor_body";
    public static final String BANGLA_BODY_MARKER_ID_NAME = "rambler_bangla_body_marker";
    private static final int MAX_ANCESTOR_DEPTH = 8;
    private static final Map<View, Boolean> HIDDEN_BY_US = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Boolean> TRACKED_BANGLA_BODIES = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile int cachedMarkerId;
    private static volatile WeakReference<Resources> cachedMarkerResRef;

    private RamblerAkkhorLayoutRuntime() {}

    /** Entry hook on {@code ExpandedChildLinearLayout.onMeasure(II)V}. */
    public static void beforeBottomRowMeasure(View row) {
        if (!(row instanceof ViewGroup)) return;
        try {
            View body = findTaggedBanglaBody(row);
            if (body == null) return;
            TRACKED_BANGLA_BODIES.put(body, Boolean.TRUE);
            int zwnjId = RamblerDynamicConfig.AKKHOR_ZWNJ_VIEW_ID;
            if (zwnjId == 0 || zwnjId == View.NO_ID) return;
            View key = row.findViewById(zwnjId);
            if (key == null) return;
            applyZwnjVisibility(key, readShowPreference(row.getContext()));
        } catch (Throwable ignored) {}
    }

    /** Entry hook on {@code SoftKeyboardView.onLayout(ZIIII)V}. */
    public static void beforeKeyboardLayout(View keyboard) {
        if (!(keyboard instanceof ViewGroup)) return;
        try {
            View body = findTaggedBanglaBody(keyboard);
            if (body == null) return;
            TRACKED_BANGLA_BODIES.put(body, Boolean.TRUE);
            int zwnjId = RamblerDynamicConfig.AKKHOR_ZWNJ_VIEW_ID;
            if (zwnjId == 0 || zwnjId == View.NO_ID) return;
            View key = keyboard.findViewById(zwnjId);
            if (key == null) return;
            if (applyZwnjVisibility(key, readShowPreference(keyboard.getContext()))) {
                try { keyboard.post(keyboard::requestLayout); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    /** Re-applies visibility immediately on all observed Bangla/Akkhor keyboard bodies. */
    public static void onPreferenceChanged(boolean show) {
        final List<View> keyboards;
        synchronized (TRACKED_BANGLA_BODIES) {
            if (TRACKED_BANGLA_BODIES.isEmpty()) return;
            keyboards = new ArrayList<>(TRACKED_BANGLA_BODIES.keySet());
        }
        Runnable task = () -> {
            int zwnjId = RamblerDynamicConfig.AKKHOR_ZWNJ_VIEW_ID;
            if (zwnjId == 0 || zwnjId == View.NO_ID) return;
            for (View keyboard : keyboards) {
                try {
                    if (keyboard == null || !isBanglaBody(keyboard)) continue;
                    View key = keyboard.findViewById(zwnjId);
                    if (key == null) continue;
                    if (applyZwnjVisibility(key, show)) keyboard.requestLayout();
                } catch (Throwable ignored) {}
            }
        };
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) task.run();
            else new Handler(Looper.getMainLooper()).post(task);
        } catch (Throwable ignored) {
            task.run();
        }
    }

    static boolean readShowPreference(Context ctx) {
        if (ctx == null) return false;
        try {
            return ctx.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                    .getBoolean(RamblerEnhancementsSettings.PREF_KEY_AKKHOR_ZWNJ_KEY_ENABLED,
                            RamblerEnhancementsSettings.DEFAULT_AKKHOR_ZWNJ_KEY_ENABLED);
        } catch (Throwable ignored) {
            try { return RamblerEnhancementsSettings.readAkkhorZwnjKeyEnabled(ctx); }
            catch (Throwable ignored2) { return false; }
        }
    }

    static boolean isBanglaBody(View view) {
        return findTaggedBanglaBody(view) != null;
    }

    private static View findTaggedBanglaBody(View view) {
        if (view == null) return null;
        if (isTaggedBanglaBody(view)) return view;
        ViewParent parent = view.getParent();
        for (int depth = 0; depth < MAX_ANCESTOR_DEPTH && parent != null; depth++) {
            if (parent instanceof View pv && isTaggedBanglaBody(pv)) return pv;
            parent = parent.getParent();
        }
        return null;
    }

    private static int resolveMarkerId(View view) {
        try {
            Resources res = view.getResources();
            if (res == null) return 0;
            WeakReference<Resources> ref = cachedMarkerResRef;
            if (ref != null && ref.get() == res) return cachedMarkerId;
            Context ctx = view.getContext();
            String pkg = ctx == null ? null : ctx.getPackageName();
            if (pkg == null || pkg.isEmpty()) return 0;
            int id = res.getIdentifier(BANGLA_BODY_MARKER_ID_NAME, "id", pkg);
            cachedMarkerId = id;
            cachedMarkerResRef = new WeakReference<>(res);
            return id;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean isTaggedBanglaBody(View view) {
        if (BANGLA_BODY_TAG.equals(view.getTag())) return true;
        try {
            int id = view.getId();
            if (id == View.NO_ID) return false;
            int markerId = resolveMarkerId(view);
            if (markerId != 0) return id == markerId;
            return BANGLA_BODY_MARKER_ID_NAME.equals(view.getResources().getResourceEntryName(id));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean applyZwnjVisibility(View key, boolean show) {
        if (key == null) return false;
        if (!show) {
            if (key.getVisibility() != View.GONE) {
                HIDDEN_BY_US.put(key, Boolean.TRUE);
                key.setVisibility(View.GONE);
                return true;
            }
            return false;
        }
        if (HIDDEN_BY_US.remove(key) != null && key.getVisibility() == View.GONE) {
            key.setVisibility(View.VISIBLE);
            return true;
        }
        return false;
    }

    static void resetForTesting() {
        HIDDEN_BY_US.clear();
        TRACKED_BANGLA_BODIES.clear();
        cachedMarkerId = 0;
        cachedMarkerResRef = null;
    }
}
