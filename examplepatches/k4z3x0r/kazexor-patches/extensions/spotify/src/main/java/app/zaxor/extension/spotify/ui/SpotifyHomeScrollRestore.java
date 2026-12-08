// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyHomeScrollRestore.java
// Java / Android API 26+ / Live-toggleable Home vertical & carousel scroll position restoration
// Derived from sircoderin/morphe-patches (GPL-3.0), enhanced with live SpotifySettings guard.

package app.zaxor.extension.spotify.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings({"unused", "deprecation"})
public final class SpotifyHomeScrollRestore {

    private static final int ROW_SLACK = 5;
    private static final long DEADLINE_MS = 2500L;
    private static final long SAVE_BURST_MS = 1000L;
    private static final long RESTORE_ANCHOR_MS = 2000L;
    private static final long SWAP_ANCHOR_MS = 1500L;
    private static final int MAX_CORRECTIONS = 8;
    private static final int OFFSET_TOLERANCE = 2;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final LinkedHashMap<Object, Object> CAROUSEL_STATES = new LinkedHashMap<Object, Object>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Object, Object> eldest) {
            return size() > 200;
        }
    };
    private static final Map<View, State> STATES = new WeakHashMap<>();
    private static final Map<Object, WeakReference<View>> HELPERS = new WeakHashMap<>();
    private static final Map<Class<?>, Field> ROWS_FIELDS = new WeakHashMap<>();
    private static final Map<Class<?>, Field> KEY_FIELDS = new WeakHashMap<>();

    private static final class Saved {
        boolean valid;
        List<?> rows = Collections.emptyList();
        String key;
        int position;
        int offset;
    }

    private static final class Anchor {
        boolean restore;
        String key;
        int offset;
        long until;
        int corrections;
    }

    private static final class State {
        int header;
        List<?> lastList = Collections.emptyList();
        List<?> drawnRows = Collections.emptyList();
        Anchor anchor;
        WeakReference<ViewTreeObserver> hookedObserver = new WeakReference<>(null);
        boolean pending;
        int need;
        Saved target;
        Runnable deadline;
        View.OnAttachStateChangeListener detachListener;
    }

    private static Saved saved = new Saved();
    private static long lastSaveTime;

    private SpotifyHomeScrollRestore() {
    }

    public static LinkedHashMap<Object, Object> carouselStates() {
        if (!SpotifySettings.isActive("restore_home_scroll")) {
            return new LinkedHashMap<>();
        }
        return CAROUSEL_STATES;
    }

    public static boolean shouldForceCacheRestore() {
        return SpotifySettings.isActive("restore_home_scroll");
    }

    public static int onRestore(final View list, int savedCount) {
        if (!SpotifySettings.isActive("restore_home_scroll") || list == null || savedCount <= 0) {
            return savedCount;
        }
        try {
            if (!saved.valid) {
                return 0; // Unblock blank Home after process restart
            }
            final State st = state(list);
            cancelPending(st, list, false);
            st.pending = true;
            st.need = Math.max(0, savedCount - ROW_SLACK);
            st.target = saved;
            st.anchor = null;
            list.setAlpha(0f);
            st.deadline = () -> finishRestore(list, st);
            HANDLER.postDelayed(st.deadline, DEADLINE_MS);
            st.detachListener = new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    cancelPending(st, v, true);
                }
            };
            list.addOnAttachStateChangeListener(st.detachListener);
            hookPreDraw(list, st);
            nudge(list, st);
            return 0;
        } catch (Throwable t) {
            SpotifyLogger.warn("HomeScrollRestore.onRestore failed", t);
            try { cancelPending(state(list), list, true); } catch (Throwable ignored) {}
            return savedCount;
        }
    }

    /** 9.2.8+ forward-compatible ScrollRestoreHelper hook (sircoderin@ba08b4fc GPL-3.0 parity). */
    public static Bundle onRestoreHelper(Object helper, View list, Bundle bundle, int header) {
        if (helper == null || list == null) return bundle;
        try {
            HELPERS.put(helper, new WeakReference<>(list));
            state(list).header = Math.max(0, header);
            if (!SpotifySettings.isActive("restore_home_scroll") || bundle == null || !saved.valid) {
                return bundle;
            }
            final State st = state(list);
            cancelPending(st, list, false);
            st.pending = true;
            st.need = 0;
            st.target = saved;
            st.anchor = null;
            list.setAlpha(0f);
            st.deadline = () -> finishRestore(list, st);
            HANDLER.postDelayed(st.deadline, DEADLINE_MS);
            st.detachListener = new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    cancelPending(st, v, true);
                }
            };
            list.addOnAttachStateChangeListener(st.detachListener);
            hookPreDraw(list, st);
            nudge(list, st);
            return null;
        } catch (Throwable t) {
            SpotifyLogger.warn("HomeScrollRestore.onRestoreHelper failed", t);
            try { cancelPending(state(list), list, true); } catch (Throwable ignored) {}
            return bundle;
        }
    }

    public static void onRowIds(Object helper, List<?> ids) {
        if (!SpotifySettings.isActive("restore_home_scroll") || helper == null || ids == null) return;
        try {
            WeakReference<View> ref = HELPERS.get(helper);
            View list = ref != null ? ref.get() : null;
            if (list != null) {
                onEmission(list, ids);
            }
        } catch (Throwable t) {
            SpotifyLogger.warn("HomeScrollRestore.onRowIds failed", t);
        }
    }

    public static void onSaveHelper(Object helper) {
        if (!SpotifySettings.isActive("restore_home_scroll") || helper == null) return;
        try {
            WeakReference<View> ref = HELPERS.get(helper);
            View list = ref != null ? ref.get() : null;
            if (list != null) {
                onSave(list);
            }
        } catch (Throwable t) {
            SpotifyLogger.warn("HomeScrollRestore.onSaveHelper failed", t);
        }
    }

    public static void onEmission(View list, Object update) {
        if (!SpotifySettings.isActive("restore_home_scroll") || list == null) return;
        try {
            State st = state(list);
            List<?> oldRows = st.drawnRows;
            List<?> rows = rowsOf(update);
            if (rows != null) st.lastList = rows;
            hookPreDraw(list, st);
            if (st.pending) {
                if (!list.isAttachedToWindow()) {
                    cancelPending(st, list, true);
                } else if (restoreReady(st)) {
                    finishRestore(list, st);
                }
                return;
            }
            keepTopRow(list, st, oldRows, st.lastList);
        } catch (Throwable t) {
            SpotifyLogger.warn("HomeScrollRestore.onEmission failed", t);
        }
    }

    public static void onSave(View list) {
        if (!SpotifySettings.isActive("restore_home_scroll") || !(list instanceof ViewGroup)) return;
        try {
            ViewGroup group = (ViewGroup) list;
            long now = SystemClock.uptimeMillis();
            boolean first = (now - lastSaveTime) > SAVE_BURST_MS;
            lastSaveTime = now;
            if (!first || group.getChildCount() == 0) return;
            State st = state(list);
            if (st.pending) return;
            View child0 = group.getChildAt(0);
            List<?> rows = st.drawnRows.isEmpty() ? st.lastList : st.drawnRows;
            int pos = SpotifyHomeListBridge.childPosition(child0) - st.header;
            Saved s = new Saved();
            s.rows = rows;
            s.position = Math.max(0, pos);
            s.key = (pos >= 0 && pos < rows.size()) ? rowKey(rows.get(pos)) : null;
            s.offset = child0.getTop() - list.getPaddingTop();
            s.valid = true;
            saved = s;
        } catch (Throwable t) {
            SpotifyLogger.warn("HomeScrollRestore.onSave failed", t);
        }
    }

    public static void onListTouch(View list, MotionEvent event) {
        if (list == null || event == null) return;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            State st = STATES.get(list);
            if (st != null) {
                st.anchor = null;
            }
        }
    }

    private static State state(View list) {
        State st = STATES.get(list);
        if (st == null) {
            st = new State();
            STATES.put(list, st);
        }
        return st;
    }

    private static boolean restoreReady(State st) {
        if (st.target == null) return true;
        if (st.target.key != null && indexOfKey(st.lastList, st.target.key) >= 0) return true;
        return st.lastList.size() >= st.need;
    }

    private static void nudge(View list, State st) {
        HANDLER.post(() -> {
            if (!st.pending || !list.isAttachedToWindow()) return;
            int targetPos = st.target != null ? Math.max(0, Math.min(st.target.position, Math.max(0, st.lastList.size() - 1))) : 0;
            SpotifyHomeListBridge.scrollToPositionWithOffset(list, targetPos, 0, null);
        });
    }

    private static void finishRestore(View list, State st) {
        Saved target = st.target;
        cancelPending(st, list, true);
        if (target == null) return;
        int pos = target.key != null ? indexOfKey(st.lastList, target.key) : -1;
        if (pos < 0) pos = Math.min(target.position, Math.max(0, st.lastList.size() - 1));
        SpotifyHomeListBridge.scrollToPositionWithOffset(list, pos + st.header, target.offset, null);
        if (target.key != null) {
            Anchor a = new Anchor();
            a.restore = true;
            a.key = target.key;
            a.offset = target.offset;
            a.until = SystemClock.uptimeMillis() + RESTORE_ANCHOR_MS;
            st.anchor = a;
        }
    }

    private static void keepTopRow(View list, State st, List<?> oldRows, List<?> newRows) {
        if (!(list instanceof ViewGroup) || oldRows == null || oldRows.isEmpty() || newRows == null || newRows.isEmpty()) return;
        ViewGroup group = (ViewGroup) list;
        if (group.getChildCount() == 0) return;
        View child0 = group.getChildAt(0);
        int pos = SpotifyHomeListBridge.childPosition(child0);
        if (pos <= 0 || pos >= oldRows.size()) return;
        String key = rowKey(oldRows.get(pos));
        if (key == null) return;
        int newPos = indexOfKey(newRows, key);
        if (newPos >= 0 && newPos != pos) {
            int offset = child0.getTop() - list.getPaddingTop();
            SpotifyHomeListBridge.scrollToPositionWithOffset(list, newPos, offset, null);
            Anchor a = new Anchor();
            a.restore = false;
            a.key = key;
            a.offset = offset;
            a.until = SystemClock.uptimeMillis() + SWAP_ANCHOR_MS;
            st.anchor = a;
        }
    }

    private static void cancelPending(State st, View list, boolean reveal) {
        st.pending = false;
        if (st.deadline != null) {
            HANDLER.removeCallbacks(st.deadline);
            st.deadline = null;
        }
        if (st.detachListener != null) {
            list.removeOnAttachStateChangeListener(st.detachListener);
            st.detachListener = null;
        }
        if (reveal) list.setAlpha(1f);
    }

    private static void hookPreDraw(View list, State st) {
        ViewTreeObserver vto = list.getViewTreeObserver();
        if (vto == null || !vto.isAlive() || st.hookedObserver.get() == vto) return;
        st.hookedObserver = new WeakReference<>(vto);
        final WeakReference<View> listRef = new WeakReference<>(list);
        final WeakReference<ViewTreeObserver> vtoRef = new WeakReference<>(vto);
        final ViewTreeObserver.OnPreDrawListener[] listenerHolder = new ViewTreeObserver.OnPreDrawListener[1];
        listenerHolder[0] = () -> {
            View target = listRef.get();
            if (target == null || !target.isAttachedToWindow()) {
                ViewTreeObserver obs = target != null ? target.getViewTreeObserver() : vtoRef.get();
                if (obs != null && obs.isAlive() && listenerHolder[0] != null) {
                    obs.removeOnPreDrawListener(listenerHolder[0]);
                }
                if (st.hookedObserver.get() == vtoRef.get()) {
                    st.hookedObserver = new WeakReference<>(null);
                }
                return true;
            }
            st.drawnRows = st.lastList;
            Anchor a = st.anchor;
            if (a != null) {
                if (SystemClock.uptimeMillis() > a.until || a.corrections >= MAX_CORRECTIONS) {
                    st.anchor = null;
                } else if (a.key != null && target instanceof ViewGroup && ((ViewGroup) target).getChildCount() > 0) {
                    int want = indexOfKey(st.lastList, a.key);
                    View c0 = ((ViewGroup) target).getChildAt(0);
                    int cur = SpotifyHomeListBridge.childPosition(c0);
                    int curOff = c0.getTop() - target.getPaddingTop();
                    if (want >= 0 && (cur != want || Math.abs(curOff - a.offset) > OFFSET_TOLERANCE)) {
                        a.corrections++;
                        SpotifyHomeListBridge.scrollToPositionWithOffset(target, want, a.offset, null);
                    }
                }
            }
            return true;
        };
        vto.addOnPreDrawListener(listenerHolder[0]);
    }

    private static int indexOfKey(List<?> rows, String key) {
        if (rows == null || key == null) return -1;
        for (int i = 0; i < rows.size(); i++) {
            if (key.equals(rowKey(rows.get(i)))) return i;
        }
        return -1;
    }

    private static List<?> rowsOf(Object update) {
        if (update == null) return null;
        if (update instanceof List) return (List<?>) update;
        Class<?> cls = update.getClass();
        Field f = ROWS_FIELDS.get(cls);
        if (f == null) {
            for (Field cand : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(cand.getModifiers()) && List.class.isAssignableFrom(cand.getType())) {
                    cand.setAccessible(true);
                    f = cand;
                    ROWS_FIELDS.put(cls, f);
                    break;
                }
            }
        }
        if (f == null) return null;
        try {
            Object val = f.get(update);
            return val instanceof List ? (List<?>) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String rowKey(Object row) {
        if (row == null) return null;
        if (row instanceof String) return (String) row;
        Class<?> cls = row.getClass();
        Field cached = KEY_FIELDS.get(cls);
        if (cached != null) {
            try {
                Object v = cached.get(row);
                return v instanceof String ? (String) v : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(row);
                    if (v instanceof String && ((String) v).startsWith("spotify:section:")) {
                        KEY_FIELDS.put(cls, f);
                        return (String) v;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }
}
