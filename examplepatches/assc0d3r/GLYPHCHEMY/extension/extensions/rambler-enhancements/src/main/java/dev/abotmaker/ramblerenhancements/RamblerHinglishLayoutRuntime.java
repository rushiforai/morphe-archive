/*
 * Runtime visibility controller for the optional Hindi ZWNJ/ZWJ bottom-row key.
 *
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
 * Hides Gboard's stock Hindi ZWNJ/ZWJ key (slot {@code 0x7F0B0006}) by default on the optional
 * Hinglish Devanagari keyboard and on tagged stock Hindi layouts, and restores it when the user
 * enables the setting in Rambler Enhancements > Dictation behavior.
 */
public final class RamblerHinglishLayoutRuntime {
    public static final String HINGLISH_BODY_MARKER_ID_NAME = "rambler_hinglish_body_marker";
    private static final int MAX_ANCESTOR_DEPTH = 8;
    private static final Map<View, Boolean> HIDDEN_BY_US =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Boolean> TRACKED_HINGLISH_BODIES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile int cachedMarkerId;
    private static volatile WeakReference<Resources> cachedMarkerResRef;

    private RamblerHinglishLayoutRuntime() {}

    /** Entry hook on {@code ExpandedChildLinearLayout.onMeasure(II)V}. */
    public static void beforeBottomRowMeasure(View row) {
        if (!(row instanceof ViewGroup)) return;
        try {
            View body = findTaggedHinglishBody(row);
            if (body == null) return;
            TRACKED_HINGLISH_BODIES.put(body, Boolean.TRUE);
            int zwnjId = RamblerDynamicConfig.HINGLISH_ZWNJ_VIEW_ID;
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
            View body = findTaggedHinglishBody(keyboard);
            if (body == null) return;
            TRACKED_HINGLISH_BODIES.put(body, Boolean.TRUE);
            int zwnjId = RamblerDynamicConfig.HINGLISH_ZWNJ_VIEW_ID;
            if (zwnjId == 0 || zwnjId == View.NO_ID) return;
            View key = keyboard.findViewById(zwnjId);
            if (key == null) return;
            if (applyZwnjVisibility(key, readShowPreference(keyboard.getContext()))) {
                try {
                    keyboard.post(keyboard::requestLayout);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    /** Re-applies visibility immediately on all observed Hindi/Hinglish keyboard bodies. */
    public static void onPreferenceChanged(boolean show) {
        final List<View> keyboards;
        synchronized (TRACKED_HINGLISH_BODIES) {
            if (TRACKED_HINGLISH_BODIES.isEmpty()) return;
            keyboards = new ArrayList<>(TRACKED_HINGLISH_BODIES.keySet());
        }
        Runnable task = () -> {
            int zwnjId = RamblerDynamicConfig.HINGLISH_ZWNJ_VIEW_ID;
            if (zwnjId == 0 || zwnjId == View.NO_ID) return;
            for (View keyboard : keyboards) {
                try {
                    if (keyboard == null || !isHinglishBody(keyboard)) continue;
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
            return ctx.getSharedPreferences(
                            RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                    .getBoolean(
                            RamblerEnhancementsSettings.PREF_KEY_HINGLISH_ZWNJ_KEY_ENABLED,
                            RamblerEnhancementsSettings.DEFAULT_HINGLISH_ZWNJ_KEY_ENABLED);
        } catch (Throwable ignored) {
            try {
                return RamblerEnhancementsSettings.readHinglishZwnjKeyEnabled(ctx);
            } catch (Throwable ignored2) {
                return false;
            }
        }
    }

    static boolean isHinglishBody(View view) {
        return findTaggedHinglishBody(view) != null;
    }

    private static View findTaggedHinglishBody(View view) {
        if (view == null) return null;
        if (isTaggedHinglishBody(view)) return view;
        ViewParent parent = view.getParent();
        for (int depth = 0; depth < MAX_ANCESTOR_DEPTH && parent != null; depth++) {
            if (parent instanceof View pv && isTaggedHinglishBody(pv)) return pv;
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
            int id = res.getIdentifier(HINGLISH_BODY_MARKER_ID_NAME, "id", pkg);
            cachedMarkerId = id;
            cachedMarkerResRef = new WeakReference<>(res);
            return id;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean isTaggedHinglishBody(View view) {
        if (HINGLISH_BODY_MARKER_ID_NAME.equals(view.getTag())) return true;
        try {
            int id = view.getId();
            if (id == View.NO_ID) return false;
            int markerId = resolveMarkerId(view);
            if (markerId != 0) return id == markerId;
            return HINGLISH_BODY_MARKER_ID_NAME.equals(view.getResources().getResourceEntryName(id));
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
        TRACKED_HINGLISH_BODIES.clear();
        cachedMarkerId = 0;
        cachedMarkerResRef = null;
    }
}
