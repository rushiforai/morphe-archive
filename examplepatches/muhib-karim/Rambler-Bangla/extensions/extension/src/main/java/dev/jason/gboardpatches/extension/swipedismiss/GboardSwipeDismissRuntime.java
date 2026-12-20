package dev.jason.gboardpatches.extension.swipedismiss;

import android.content.*;
import android.content.res.Resources;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.view.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardSwipeDismissRuntime {
    private static final Map<View, GboardSwipeDismissGesture> GESTURES = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> CANCELLING = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<int[]> HEADER_LOCATION = ThreadLocal.withInitial(() -> new int[2]);
    private static final String HEADER_ID_NAME = "keyboard_header_view_holder";
    private static final long SETTINGS_CACHE_MS = 500L;
    private static volatile int headerId;
    private static volatile float cachedTouchConfigDensity = -1f, cachedTouchSlop;
    private static volatile long cachedLongPressTimeout;
    private static long lastSettingsReadMs = -SETTINGS_CACHE_MS;
    private static boolean cachedEnabled;

    private GboardSwipeDismissRuntime() {}

    public static boolean onHeaderTouch(View holder, MotionEvent event) {
        if (holder == null || event == null || !isHeaderHolder(holder) || Boolean.TRUE.equals(CANCELLING.get())) return false;
        if (!GboardPatchesSettings.isUserUnlocked(holder.getContext())) { reset(); return false; }
        GboardSwipeDismissGesture g = GESTURES.get(holder); int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            if (g == null) GESTURES.put(holder, g = new GboardSwipeDismissGesture());
            g.begin(holder.isShown() && isHeaderStart(holder, event) && enabled(holder.getContext()),
                    event.getPointerId(0), event.getRawX(), event.getRawY(), event.getDownTime());
            return false;
        }
        if (g == null) return false;
        if (action == MotionEvent.ACTION_POINTER_DOWN) { if (g.isConsumed()) return true; g.reset(); return false; }
        if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP) { boolean c = g.isConsumed(); g.reset(); return c; }
        if (action != MotionEvent.ACTION_MOVE || !g.isTracking()) return g.isConsumed();
        if (!holder.isShown()) { g.reset(); return false; }
        if (g.isConsumed()) return true;
        int idx = event.findPointerIndex(event.getPointerId(0));
        if (event.getPointerCount() != 1 || idx < 0) { g.reset(); return false; }
        float density = holder.getResources().getDisplayMetrics().density;
        if (density != cachedTouchConfigDensity) {
            cachedTouchSlop = ViewConfiguration.get(holder.getContext()).getScaledTouchSlop();
            cachedLongPressTimeout = ViewConfiguration.getLongPressTimeout(); cachedTouchConfigDensity = density;
        }
        if (!g.move(event.getPointerId(idx), event.getRawX(), event.getRawY(), density, cachedTouchSlop,
                event.getEventTime(), cachedLongPressTimeout)) return false;
        MotionEvent cancel = MotionEvent.obtain(event); cancel.setAction(MotionEvent.ACTION_CANCEL);
        CANCELLING.set(true);
        try { holder.dispatchTouchEvent(cancel); } finally { CANCELLING.remove(); cancel.recycle(); }
        InputMethodService ims = resolveInputMethodService(holder); if (ims != null) ims.requestHideSelf(0);
        return true;
    }

    public static InputMethodService resolveInputMethodService(View view) {
        for (Context cur = view == null ? null : view.getContext(); cur instanceof ContextWrapper; ) {
            if (cur instanceof InputMethodService) return (InputMethodService) cur;
            Context base = ((ContextWrapper) cur).getBaseContext(); if (base == cur || base == null) break; cur = base;
        }
        return null;
    }

    private static boolean enabled(Context context) {
        long now = SystemClock.elapsedRealtime(); if (now - lastSettingsReadMs < SETTINGS_CACHE_MS) return cachedEnabled;
        lastSettingsReadMs = now; cachedEnabled = GboardSwipeDismissSettings.readEnabled(context);
        if (cachedTouchConfigDensity >= 0f) cachedLongPressTimeout = ViewConfiguration.getLongPressTimeout();
        return cachedEnabled;
    }

    private static boolean isHeaderHolder(View holder) {
        int expected = headerId, id = holder.getId();
        if (expected != 0) return id == expected;
        if (id == View.NO_ID) return false;
        try { if (HEADER_ID_NAME.equals(holder.getResources().getResourceEntryName(id))) { headerId = id; return true; } }
        catch (Resources.NotFoundException ignored) {}
        return false;
    }

    private static boolean isHeaderStart(View holder, MotionEvent event) {
        int[] loc = HEADER_LOCATION.get(); holder.getLocationOnScreen(loc);
        return GboardSwipeDismissGesture.isHeaderStart(event.getRawX(), event.getRawY(), loc[0], loc[1], loc[0] + holder.getWidth(), loc[1] + holder.getHeight());
    }

    public static void reset() {
        GESTURES.clear(); headerId = 0; cachedTouchConfigDensity = -1f; cachedTouchSlop = 0f;
        cachedLongPressTimeout = 0L; lastSettingsReadMs = -SETTINGS_CACHE_MS; cachedEnabled = false;
    }
}
