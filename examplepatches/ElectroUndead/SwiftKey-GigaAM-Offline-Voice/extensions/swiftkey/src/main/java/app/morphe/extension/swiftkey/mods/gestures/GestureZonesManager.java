package app.morphe.extension.swiftkey.mods.gestures;

import android.content.Context;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages Gesture Zones persistence and intercepts keyboard window touches to trigger
 * hold, swipe-up, and swipe-down actions inside user-defined normalized zones.
 */
@SuppressWarnings("unused")
public final class GestureZonesManager {
    public static final String PREFS_NAME = "morphe_swiftkey_mods";
    public static final String KEY_ENABLED = "gesture_zones_enabled";
    public static final String KEY_ZONES_JSON = "gesture_zones_json";

    private static final long HOLD_TIMEOUT_MS = 420L;
    private static final float HOLD_SLOP_DP = 14f;
    private static final float SWIPE_MIN_DP = 32f;
    private static final float SWIPE_AXIS_RATIO = 1.35f;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static SharedPreferences cachedPrefs;
    private static volatile boolean loaded = false;
    private static volatile boolean enabled = false;
    private static volatile List<GestureZone> cachedZones = new ArrayList<>();

    // Held statically: SharedPreferences keeps weak references to listeners.
    private static final SharedPreferences.OnSharedPreferenceChangeListener PREF_LISTENER =
            (prefs, key) -> {
                if (KEY_ENABLED.equals(key) || KEY_ZONES_JSON.equals(key)) {
                    reloadFromPrefs(prefs);
                }
            };

    // Active touch tracking state (main thread only)
    private static GestureZone activeZone = null;
    private static float downRawX = 0f;
    private static float downRawY = 0f;
    private static boolean holdCancelled = false;
    private static boolean gestureTriggered = false;
    private static WeakReference<InputMethodService> activeImsRef = new WeakReference<>(null);
    private static WeakReference<View> activeInputAreaRef = new WeakReference<>(null);

    private static final Runnable HOLD_RUNNABLE = () -> {
        GestureZone zone = activeZone;
        if (zone == null || holdCancelled || gestureTriggered) return;
        if (GestureZone.ACTION_NONE.equals(zone.holdAction)) return;
        InputMethodService ims = activeImsRef.get();
        if (ims == null) return;
        if (executeAction(ims, zone.holdAction)) {
            gestureTriggered = true;
            performHaptic(activeInputAreaRef.get(), HapticFeedbackConstants.VIRTUAL_KEY);
        }
    };

    private GestureZonesManager() {
    }

    private static Context storageContext(Context context) {
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        return Build.VERSION.SDK_INT >= 24 ? app.createDeviceProtectedStorageContext() : app;
    }

    private static synchronized SharedPreferences getPrefs(Context context) {
        if (cachedPrefs == null && context != null) {
            cachedPrefs = storageContext(context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            cachedPrefs.registerOnSharedPreferenceChangeListener(PREF_LISTENER);
            reloadFromPrefs(cachedPrefs);
        }
        return cachedPrefs;
    }

    private static void reloadFromPrefs(SharedPreferences prefs) {
        if (prefs == null) return;
        enabled = prefs.getBoolean(KEY_ENABLED, false);
        String json = prefs.getString(KEY_ZONES_JSON, null);
        if (json == null) {
            cachedZones = defaultZones();
        } else {
            cachedZones = GestureZone.fromJsonArray(json);
        }
        loaded = true;
    }

    public static boolean isEnabled(Context context) {
        if (!loaded && context != null) {
            getPrefs(context);
        }
        return enabled;
    }

    public static void setEnabled(Context context, boolean value) {
        SharedPreferences prefs = getPrefs(context);
        enabled = value;
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_ENABLED, value).apply();
        }
    }

    public static List<GestureZone> loadZones(Context context) {
        if (!loaded && context != null) {
            getPrefs(context);
        }
        List<GestureZone> copy = new ArrayList<>(cachedZones.size());
        for (GestureZone z : cachedZones) {
            copy.add(z.copy());
        }
        return copy;
    }

    public static void saveZones(Context context, List<GestureZone> zones) {
        List<GestureZone> clean = new ArrayList<>();
        if (zones != null) {
            for (GestureZone z : zones) {
                if (z != null) clean.add(z.copy());
            }
        }
        cachedZones = clean;
        loaded = true;
        SharedPreferences prefs = getPrefs(context);
        if (prefs != null) {
            prefs.edit().putString(KEY_ZONES_JSON, GestureZone.toJsonArray(clean)).apply();
        }
    }

    public static List<GestureZone> defaultZones() {
        List<GestureZone> defaults = new ArrayList<>();
        defaults.add(new GestureZone(
                1,
                "Zone 1",
                true,
                0.02f, 0.04f, 0.24f, 0.72f,
                GestureZone.ACTION_SELECT_ALL,
                GestureZone.ACTION_COPY,
                GestureZone.ACTION_PASTE
        ));
        defaults.add(new GestureZone(
                2,
                "Zone 2",
                true,
                0.76f, 0.04f, 0.98f, 0.72f,
                GestureZone.ACTION_DELETE_WORD,
                GestureZone.ACTION_UNDO,
                GestureZone.ACTION_HIDE_KEYBOARD
        ));
        return defaults;
    }

    /**
     * Intercepts touch events on the IME window. Returns true only when a gesture action
     * was actually triggered so normal typing passes through untouched.
     */
    public static boolean handleWindowTouch(InputMethodService ims, Window win, MotionEvent ev) {
        if (ims == null || win == null || ev == null) return false;
        if (!isEnabled(ims)) {
            resetTracking();
            return false;
        }

        int action = ev.getActionMasked();
        float density = ims.getResources().getDisplayMetrics().density;

        if (action == MotionEvent.ACTION_DOWN) {
            resetTracking();
            View decor = win.getDecorView();
            if (decor == null) return false;
            View inputArea = decor.findViewById(android.R.id.inputArea);
            if (inputArea == null || inputArea.getWidth() <= 0 || inputArea.getHeight() <= 0) {
                return false;
            }

            int[] loc = new int[2];
            inputArea.getLocationOnScreen(loc);
            float nx = (ev.getRawX() - loc[0]) / (float) inputArea.getWidth();
            float ny = (ev.getRawY() - loc[1]) / (float) inputArea.getHeight();
            if (nx < 0f || nx > 1f || ny < 0f || ny > 1f) {
                return false;
            }

            GestureZone hit = findEnabledZone(nx, ny);
            if (hit == null || !hit.hasAnyAction()) {
                return false;
            }

            activeZone = hit;
            downRawX = ev.getRawX();
            downRawY = ev.getRawY();
            holdCancelled = false;
            gestureTriggered = false;
            activeImsRef = new WeakReference<>(ims);
            activeInputAreaRef = new WeakReference<>(inputArea);

            if (!GestureZone.ACTION_NONE.equals(hit.holdAction)) {
                HANDLER.postDelayed(HOLD_RUNNABLE, HOLD_TIMEOUT_MS);
            }
            return false;
        }

        if (activeZone == null) {
            return false;
        }

        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            // Multi-touch cancels single-finger zone gesture.
            cancelHold();
            if (!gestureTriggered) {
                activeZone = null;
            }
            return gestureTriggered;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            if (gestureTriggered) {
                return true;
            }
            float dx = ev.getRawX() - downRawX;
            float dy = ev.getRawY() - downRawY;
            float dist = (float) Math.hypot(dx, dy);

            if (!holdCancelled && dist >= HOLD_SLOP_DP * density) {
                cancelHold();
            }

            float absDx = Math.abs(dx);
            float absDy = Math.abs(dy);
            if (absDy >= SWIPE_MIN_DP * density && absDy > absDx * SWIPE_AXIS_RATIO) {
                String swipeAction = dy < 0f ? activeZone.swipeUpAction : activeZone.swipeDownAction;
                if (!GestureZone.ACTION_NONE.equals(swipeAction)) {
                    cancelHold();
                    if (executeAction(ims, swipeAction)) {
                        gestureTriggered = true;
                        performHaptic(activeInputAreaRef.get(), HapticFeedbackConstants.VIRTUAL_KEY);
                        return true;
                    }
                }
            }
            return false;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            boolean wasTriggered = gestureTriggered;
            resetTracking();
            return wasTriggered;
        }

        return false;
    }

    private static GestureZone findEnabledZone(float nx, float ny) {
        List<GestureZone> zones = cachedZones;
        // Iterate from top-most (last) to bottom-most so overlapping zones match visual z-order.
        for (int i = zones.size() - 1; i >= 0; i--) {
            GestureZone z = zones.get(i);
            if (z != null && z.enabled && z.contains(nx, ny)) {
                return z;
            }
        }
        return null;
    }

    private static void cancelHold() {
        holdCancelled = true;
        HANDLER.removeCallbacks(HOLD_RUNNABLE);
    }

    private static void resetTracking() {
        HANDLER.removeCallbacks(HOLD_RUNNABLE);
        activeZone = null;
        holdCancelled = false;
        gestureTriggered = false;
        activeImsRef = new WeakReference<>(null);
        activeInputAreaRef = new WeakReference<>(null);
    }

    private static void performHaptic(View view, int feedbackConstant) {
        if (view != null) {
            try {
                view.performHapticFeedback(feedbackConstant);
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean executeAction(InputMethodService ims, String actionId) {
        if (ims == null || actionId == null || GestureZone.ACTION_NONE.equals(actionId)) {
            return false;
        }
        if (GestureZone.ACTION_HIDE_KEYBOARD.equals(actionId)) {
            ims.requestHideSelf(0);
            return true;
        }

        InputConnection ic = ims.getCurrentInputConnection();
        if (ic == null) return false;

        switch (actionId) {
            case GestureZone.ACTION_SELECT_ALL:
                return ic.performContextMenuAction(android.R.id.selectAll);
            case GestureZone.ACTION_COPY:
                return ic.performContextMenuAction(android.R.id.copy);
            case GestureZone.ACTION_PASTE:
                return ic.performContextMenuAction(android.R.id.paste);
            case GestureZone.ACTION_CUT:
                return ic.performContextMenuAction(android.R.id.cut);
            case GestureZone.ACTION_UNDO:
                return ic.performContextMenuAction(android.R.id.undo);
            case GestureZone.ACTION_REDO:
                return ic.performContextMenuAction(android.R.id.redo);
            case GestureZone.ACTION_DELETE_WORD:
                return deletePreviousWord(ic);
            case GestureZone.ACTION_CURSOR_START:
                return ic.setSelection(0, 0);
            case GestureZone.ACTION_CURSOR_END:
                return moveCursorToEnd(ic);
            default:
                return false;
        }
    }

    private static boolean deletePreviousWord(InputConnection ic) {
        CharSequence before = ic.getTextBeforeCursor(64, 0);
        if (before == null || before.length() == 0) return false;
        int len = before.length();
        int idx = len - 1;
        while (idx >= 0 && Character.isWhitespace(before.charAt(idx))) {
            idx--;
        }
        while (idx >= 0 && !Character.isWhitespace(before.charAt(idx))) {
            idx--;
        }
        int deleteCount = len - (idx + 1);
        if (deleteCount <= 0) return false;
        return ic.deleteSurroundingText(deleteCount, 0);
    }

    private static boolean moveCursorToEnd(InputConnection ic) {
        ExtractedText et = ic.getExtractedText(new ExtractedTextRequest(), 0);
        if (et != null && et.text != null) {
            int end = et.text.length();
            return ic.setSelection(end, end);
        }
        CharSequence after = ic.getTextAfterCursor(4096, 0);
        if (after != null && after.length() > 0) {
            CharSequence before = ic.getTextBeforeCursor(4096, 0);
            int pos = (before != null ? before.length() : 0) + after.length();
            return ic.setSelection(pos, pos);
        }
        return false;
    }
}
