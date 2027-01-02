package dev.jason.gboardpatches.extension.spacebargesture;

import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewParent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime hook invoked after {@code SoftKeyView.s(SoftKeyDef, long)Z} binds key metadata.
 * Hides or restores Gboard's language switch (Globe) key independently of spacebar swipe gestures,
 * safely restoring recycled view slots when a slot is later bound to a non-language key.
 */
public final class GboardSpacebarGlobeKeyRuntime {
    static final String GLOBE_VIEW_NAME = "key_pos_qwerty_globe";
    static final String NEXT_LANGUAGE_VIEW_NAME = "key_pos_switch_to_next_language";
    static final int KEYCODE_SWITCH_TO_NEXT_LANGUAGE = -10011;
    static final int KEYCODE_SWITCH_TO_NEXT_LANGUAGE_ALL_IMES = -10197;

    static final class TrackedGlobeState {
        int stockVisibility;
        boolean hiddenByPatch;

        TrackedGlobeState(int stockVisibility, boolean hiddenByPatch) {
            this.stockVisibility = stockVisibility;
            this.hiddenByPatch = hiddenByPatch;
        }
    }

    private static final Map<View, TrackedGlobeState> TRACKED_GLOBE_VIEWS = new WeakHashMap<>();

    private GboardSpacebarGlobeKeyRuntime() {
    }

    /**
     * Runtime ABI entry point invoked by the SoftKey family composer ({@code after_stock}).
     */
    public static void afterSoftKeyBind(View softKeyView) {
        if (softKeyView == null) {
            return;
        }
        try {
            boolean hideEnabled = GboardSpacebarGestureSettings.isHideLanguageSwitchKeyEnabled(
                    softKeyView.getContext());
            boolean hasBoundDef = GboardSpacebarKeyHitTester.hasBoundSoftKeyDef(softKeyView);
            boolean isLanguageKey = hasBoundDef && isLanguageSwitchSoftKey(softKeyView);
            applyToSoftKeyView(softKeyView, isLanguageKey, hasBoundDef, hideEnabled);
        } catch (Throwable ignored) {
            // SoftKey bind hooks must never crash keyboard inflation or layout transitions.
        }
    }

    /**
     * Immediately applies a Settings toggle change to all live tracked language switch key views.
     */
    public static void onHidePreferenceChanged(boolean hideEnabled) {
        Runnable applyAll = () -> {
            List<Map.Entry<View, TrackedGlobeState>> snapshot;
            synchronized (TRACKED_GLOBE_VIEWS) {
                snapshot = new ArrayList<>(TRACKED_GLOBE_VIEWS.entrySet());
            }
            for (Map.Entry<View, TrackedGlobeState> entry : snapshot) {
                View view = entry.getKey();
                TrackedGlobeState state = entry.getValue();
                if (view == null || state == null) {
                    continue;
                }
                int currentVisibility = view.getVisibility();
                int targetVisibility;
                synchronized (TRACKED_GLOBE_VIEWS) {
                    targetVisibility = resolveTargetVisibility(state, currentVisibility, hideEnabled);
                }
                if (targetVisibility != currentVisibility) {
                    view.setVisibility(targetVisibility);
                    requestParentLayout(view);
                }
            }
        };

        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null && Looper.myLooper() != mainLooper) {
                new Handler(mainLooper).post(applyAll);
                return;
            }
        } catch (Throwable ignored) {
            // Fall through to synchronous execution in JVM tests without Android Looper.
        }
        applyAll.run();
    }

    static void applyToSoftKeyView(
            View softKeyView, boolean isLanguageSwitchKey, boolean hideEnabled) {
        applyToSoftKeyView(softKeyView, isLanguageSwitchKey, true, hideEnabled);
    }

    static void applyToSoftKeyView(
            View softKeyView,
            boolean isLanguageSwitchKey,
            boolean hasBoundDef,
            boolean hideEnabled) {
        if (softKeyView == null) {
            return;
        }
        if (!isLanguageSwitchKey) {
            TrackedGlobeState previous;
            synchronized (TRACKED_GLOBE_VIEWS) {
                previous = TRACKED_GLOBE_VIEWS.remove(softKeyView);
            }
            // Only restore visibility if our patch hid this slot AND stock bound a real key to it.
            // When stock unbinds the slot (hasBoundDef == false), stock already set its visibility
            // (typically GONE) and we must never force an empty slot back to VISIBLE.
            if (previous != null && previous.hiddenByPatch && hasBoundDef) {
                restoreVisibility(softKeyView, previous.stockVisibility);
            }
            return;
        }

        int currentVisibility = softKeyView.getVisibility();
        int targetVisibility;
        synchronized (TRACKED_GLOBE_VIEWS) {
            TrackedGlobeState state = TRACKED_GLOBE_VIEWS.get(softKeyView);
            if (state == null) {
                state = new TrackedGlobeState(currentVisibility, false);
                TRACKED_GLOBE_VIEWS.put(softKeyView, state);
            } else if (!state.hiddenByPatch || currentVisibility != View.GONE) {
                state.stockVisibility = currentVisibility;
                if (currentVisibility != View.GONE) {
                    state.hiddenByPatch = false;
                }
            }
            targetVisibility = resolveTargetVisibility(state, currentVisibility, hideEnabled);
        }
        if (targetVisibility != currentVisibility) {
            softKeyView.setVisibility(targetVisibility);
            requestParentLayout(softKeyView);
        }
    }

    static int resolveTargetVisibility(
            TrackedGlobeState state, int currentVisibility, boolean hideEnabled) {
        if (hideEnabled) {
            if (currentVisibility != View.GONE) {
                state.stockVisibility = currentVisibility;
                state.hiddenByPatch = true;
                return View.GONE;
            }
            return View.GONE;
        }
        if (state.hiddenByPatch) {
            state.hiddenByPatch = false;
            return state.stockVisibility;
        }
        state.stockVisibility = currentVisibility;
        return currentVisibility;
    }

    static boolean isLanguageSwitchKeyDescriptor(int pressKeycode, String resourceEntryName) {
        if (pressKeycode == KeyEvent.KEYCODE_SPACE) {
            return false;
        }
        if (pressKeycode == KEYCODE_SWITCH_TO_NEXT_LANGUAGE
                || pressKeycode == KEYCODE_SWITCH_TO_NEXT_LANGUAGE_ALL_IMES) {
            return true;
        }
        // If SoftKeyDef resolved a non-zero non-language keycode (e.g. Emoji or Comma sharing
        // the bottom-row slot), do not hide it even if the view ID mentions globe.
        if (pressKeycode != 0) {
            return false;
        }
        return GLOBE_VIEW_NAME.equals(resourceEntryName)
                || NEXT_LANGUAGE_VIEW_NAME.equals(resourceEntryName);
    }

    private static boolean isLanguageSwitchSoftKey(View softKeyView) {
        int pressKeycode = GboardSpacebarKeyHitTester.extractPressKeycode(softKeyView);
        String entryName = resolveResourceEntryName(softKeyView);
        return isLanguageSwitchKeyDescriptor(pressKeycode, entryName);
    }

    private static String resolveResourceEntryName(View view) {
        int id = view.getId();
        if (id == View.NO_ID) {
            return null;
        }
        try {
            Resources resources = view.getResources();
            return resources == null ? null : resources.getResourceEntryName(id);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void restoreVisibility(View view, int targetVisibility) {
        if (view.getVisibility() != targetVisibility) {
            view.setVisibility(targetVisibility);
            requestParentLayout(view);
        }
    }

    private static void requestParentLayout(View view) {
        try {
            ViewParent parent = view.getParent();
            if (parent != null) {
                parent.requestLayout();
            }
        } catch (Throwable ignored) {
            // Safe in unit tests or detached views.
        }
    }

    static void resetForTesting() {
        synchronized (TRACKED_GLOBE_VIEWS) {
            TRACKED_GLOBE_VIEWS.clear();
        }
    }
}
