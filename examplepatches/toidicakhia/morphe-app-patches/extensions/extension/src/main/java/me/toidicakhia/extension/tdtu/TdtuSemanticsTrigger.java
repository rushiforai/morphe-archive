package me.toidicakhia.extension.tdtu;

import android.app.Activity;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.ActionMode;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;

/**
 * Long-press gesture trigger on Flutter semantics labels to open the native TDTU Patches sheet.
 * Uses {@link View#getAccessibilityNodeProvider()} and structural reflection without hardcoding
 * R8-obfuscated class or field names.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TdtuSemanticsTrigger {

    private static final long SEMANTICS_RETRY_DELAY_MS = 800L;
    private static final long DEFAULT_LONG_PRESS_MS = 500L;
    private static final int MAX_SEMANTICS_NODES = 512;

    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    private static final String[] TRIGGER_KEYS = {
            "caidat",
            "quanlyungdung",
            "settings",
            "manhinhtoi",
            "darkmode",
            "tdtustudent",
            "congthongtinsinhvien",
            "studentportal",
            "homnay",
            "lichtrong",
            "xemthoikhoabieu",
            "viewtimetable",
    };

    private TdtuSemanticsTrigger() {
    }

    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        Window window;
        try {
            window = activity.getWindow();
        } catch (Throwable ignored) {
            return;
        }
        if (window == null) {
            return;
        }

        Window.Callback current = window.getCallback();
        if (isM3eUiVisible(activity)) {
            if (current instanceof TriggerWindowCallback) {
                ((TriggerWindowCallback) current).cancelSemanticsRetry();
            }
            return;
        }
        if (current instanceof TriggerWindowCallback) {
            TriggerWindowCallback existing = (TriggerWindowCallback) current;
            if (!existing.semanticsEnabled) {
                enableSemanticsOnce(activity, existing, true);
            }
            return;
        }
        if (current == null) {
            return;
        }

        TriggerWindowCallback callback = new TriggerWindowCallback(activity, current);
        window.setCallback(callback);
        enableSemanticsOnce(activity, callback, true);
    }

    public static String normalizeLabel(CharSequence raw) {
        String base = TdtuTodayScheduleEngine.normalizeVietnamese(raw);
        if (base.isEmpty()) {
            return "";
        }
        return NON_ALNUM.matcher(base).replaceAll("");
    }

    public static boolean matchesTriggerLabel(CharSequence raw) {
        String normalized = normalizeLabel(raw);
        if (normalized.isEmpty()) {
            return false;
        }
        for (String key : TRIGGER_KEYS) {
            if (normalized.contains(key)) {
                return true;
            }
        }
        return false;
    }

    private static void enableSemanticsOnce(
            final Activity activity,
            final TriggerWindowCallback callback,
            boolean allowRetry
    ) {
        if (activity == null) {
            return;
        }
        if (isM3eUiVisible(activity)) {
            if (callback != null) {
                callback.cancelSemanticsRetry();
            }
            return;
        }
        if (tryEnableSemantics(activity)) {
            if (callback != null) {
                callback.semanticsEnabled = true;
                callback.cancelSemanticsRetry();
            }
            return;
        }
        if (!allowRetry) {
            return;
        }
        if (callback != null) {
            callback.cancelSemanticsRetry();
        }
        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        final WeakReference<TriggerWindowCallback> callbackRef = new WeakReference<>(callback);
        Runnable retry = new Runnable() {
            @Override
            public void run() {
                TriggerWindowCallback cb = callbackRef.get();
                if (cb != null && cb.pendingSemanticsRetry == this) {
                    cb.pendingSemanticsRetry = null;
                }
                Activity resolved = activityRef.get();
                if (resolved == null || resolved.isFinishing() || resolved.isDestroyed()) {
                    return;
                }
                if (isM3eUiVisible(resolved)) {
                    return;
                }
                if (cb != null && cb.semanticsEnabled) {
                    return;
                }
                if (tryEnableSemantics(resolved) && cb != null) {
                    cb.semanticsEnabled = true;
                }
            }
        };
        if (callback != null) {
            callback.pendingSemanticsRetry = retry;
        }
        TdtuLiveBridge.postDelayedOnMainThread(retry, SEMANTICS_RETRY_DELAY_MS);
    }

    private static boolean tryEnableSemantics(Activity activity) {
        try {
            View flutterView = TdtuLiveBridge.findFlutterView(activity);
            if (flutterView == null) {
                return false;
            }
            try {
                AccessibilityNodeProvider provider = flutterView.getAccessibilityNodeProvider();
                if (provider != null && enableAccessibilityStateListeners(provider)) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
            Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
            return invokeSetSemanticsEnabledRecursive(flutterView, visited, 0);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean enableAccessibilityStateListeners(Object provider) {
        if (provider == null) {
            return false;
        }
        boolean invoked = false;
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        for (Class<?> cur = provider.getClass(); cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            String clsName = cur.getName();
            if (clsName.startsWith("android.") || clsName.startsWith("java.")) {
                continue;
            }
            Field[] fields;
            try {
                fields = cur.getDeclaredFields();
            } catch (Throwable ignored) {
                continue;
            }
            for (Field field : fields) {
                if (field.getType().isPrimitive() || field.getType().isArray()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(provider);
                    if (value instanceof AccessibilityManager.AccessibilityStateChangeListener
                            && seen.add(value)) {
                        ((AccessibilityManager.AccessibilityStateChangeListener) value)
                                .onAccessibilityStateChanged(true);
                        invoked = true;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return invoked;
    }

    private static boolean invokeSetSemanticsEnabledRecursive(Object target, Set<Object> visited, int depth) {
        if (target == null || depth > 3 || !visited.add(target)) {
            return false;
        }
        Class<?> cls = target.getClass();
        String clsName = cls.getName();
        if (depth > 0 && (clsName.startsWith("java.")
                || clsName.startsWith("javax.")
                || clsName.startsWith("android.")
                || clsName.startsWith("androidx."))) {
            return false;
        }

        // Try direct public/declared setSemanticsEnabled(boolean)
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Method m = cur.getDeclaredMethod("setSemanticsEnabled", boolean.class);
                m.setAccessible(true);
                m.invoke(target, Boolean.TRUE);
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable ignored) {
            }
        }

        if (depth == 3) {
            return false;
        }

        // Walk declared reference fields to locate FlutterJNI / FlutterEngine / FlutterRenderer delegate
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            String curName = cur.getName();
            if (curName.startsWith("android.") || curName.startsWith("java.")) {
                continue;
            }
            Field[] fields;
            try {
                fields = cur.getDeclaredFields();
            } catch (Throwable ignored) {
                continue;
            }
            for (Field field : fields) {
                Class<?> fType = field.getType();
                if (fType.isPrimitive() || fType.isArray()) {
                    continue;
                }
                String fTypeName = fType.getName();
                if (fTypeName.startsWith("java.") || fTypeName.startsWith("android.")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object child = field.get(target);
                    if (child != null && invokeSetSemanticsEnabledRecursive(child, visited, depth + 1)) {
                        return true;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static boolean hitTestTriggerNode(
            Activity activity,
            TriggerWindowCallback callback,
            float rawX,
            float rawY
    ) {
        return hitTestTriggerNode(activity, callback, rawX, rawY, true);
    }

    private static boolean hitTestTriggerNode(
            Activity activity,
            TriggerWindowCallback callback,
            float rawX,
            float rawY,
            boolean allowEnableRetry
    ) {
        View flutterView = TdtuLiveBridge.findFlutterView(activity);
        if (flutterView == null) {
            return false;
        }
        AccessibilityNodeProvider provider;
        try {
            provider = flutterView.getAccessibilityNodeProvider();
        } catch (Throwable ignored) {
            return false;
        }
        if (provider == null) {
            if (allowEnableRetry && tryEnableSemantics(activity)) {
                if (callback != null) {
                    callback.semanticsEnabled = true;
                }
                return hitTestTriggerNode(activity, callback, rawX, rawY, false);
            }
            return false;
        }

        int viewWidth = Math.max(1, flutterView.getWidth());
        int viewHeight = Math.max(1, flutterView.getHeight());
        long maxContainerArea = (long) (viewWidth * (double) viewHeight * 0.85d);

        int touchX = Math.round(rawX);
        int touchY = Math.round(rawY);

        Set<Integer> candidateIds = new LinkedHashSet<>();
        candidateIds.add(0);
        collectSemanticsNodeIdsFromMaps(provider, candidateIds);

        Rect rect = new Rect();
        int inspected = 0;
        int resolvedNodes = 0;
        for (Integer id : candidateIds) {
            if (id == null) {
                continue;
            }
            if (++inspected > MAX_SEMANTICS_NODES) {
                break;
            }
            AccessibilityNodeInfo info = null;
            try {
                info = provider.createAccessibilityNodeInfo(id);
                if (info == null) {
                    continue;
                }
                resolvedNodes++;
                rect.setEmpty();
                info.getBoundsInScreen(rect);
                if (rect.isEmpty() || !rect.contains(touchX, touchY)) {
                    continue;
                }
                long area = (long) rect.width() * (long) rect.height();
                if (info.getChildCount() > 0 && area >= maxContainerArea) {
                    continue;
                }
                if (matchesTriggerLabel(info.getText())
                        || matchesTriggerLabel(info.getContentDescription())) {
                    return true;
                }
            } catch (Throwable ignored) {
            } finally {
                if (info != null) {
                    try {
                        info.recycle();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        if (resolvedNodes == 0 && allowEnableRetry && tryEnableSemantics(activity)) {
            if (callback != null) {
                callback.semanticsEnabled = true;
            }
            return hitTestTriggerNode(activity, callback, rawX, rawY, false);
        }
        return false;
    }

    private static void collectSemanticsNodeIdsFromMaps(AccessibilityNodeProvider provider, Set<Integer> out) {
        Set<Object> visitedMaps = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        for (Class<?> cur = provider.getClass(); cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            String clsName = cur.getName();
            if (clsName.startsWith("android.") || clsName.startsWith("java.")) {
                continue;
            }
            Field[] fields;
            try {
                fields = cur.getDeclaredFields();
            } catch (Throwable ignored) {
                continue;
            }
            for (Field field : fields) {
                if (!Map.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object raw = field.get(provider);
                    if (!(raw instanceof Map) || !visitedMaps.add(raw)) {
                        continue;
                    }
                    Map<?, ?> map = (Map<?, ?>) raw;
                    if (map.isEmpty()) {
                        continue;
                    }
                    for (Object key : map.keySet()) {
                        if (key instanceof Integer) {
                            out.add((Integer) key);
                            if (out.size() >= MAX_SEMANTICS_NODES) {
                                return;
                            }
                        } else {
                            break;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static boolean isM3eUiVisible(Activity activity) {
        if (!TdtuRuntimeConfig.m3eUiEnabled || activity == null) {
            return false;
        }
        try {
            return TdtuM3eHost.isExpressiveUiVisible(activity);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class TriggerWindowCallback implements Window.Callback {

        private final WeakReference<Activity> activityRef;
        private final Window.Callback delegate;
        private final int touchSlop;
        private final long longPressTimeoutMs;

        volatile boolean semanticsEnabled;
        Runnable pendingSemanticsRetry;

        private float downRawX;
        private float downRawY;
        private float downX;
        private float downY;
        private long downTime;
        private int downSource;
        private boolean tracking;
        private boolean triggered;

        private final Runnable longPressRunnable = new Runnable() {
            @Override
            public void run() {
                if (!tracking) {
                    return;
                }
                tracking = false;
                Activity activity = activityRef.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                if (isM3eUiVisible(activity)) {
                    return;
                }
                if (!hitTestTriggerNode(activity, TriggerWindowCallback.this, downRawX, downRawY)) {
                    return;
                }
                triggered = true;
                try {
                    Window w = activity.getWindow();
                    View decor = w != null ? w.getDecorView() : null;
                    if (decor != null) {
                        decor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    }
                } catch (Throwable ignored) {
                }

                long now = SystemClock.uptimeMillis();
                MotionEvent cancel = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_CANCEL, downX, downY, 0);
                try {
                    cancel.setSource(downSource);
                    delegate.dispatchTouchEvent(cancel);
                } catch (Throwable ignored) {
                } finally {
                    cancel.recycle();
                }

                TdtuExtraEntry.show(activity);
            }
        };

        TriggerWindowCallback(Activity activity, Window.Callback delegate) {
            this.activityRef = new WeakReference<>(activity);
            this.delegate = delegate;
            int slop = 24;
            try {
                slop = ViewConfiguration.get(activity).getScaledTouchSlop();
            } catch (Throwable ignored) {
            }
            this.touchSlop = Math.max(8, slop);
            long timeout = DEFAULT_LONG_PRESS_MS;
            try {
                long sysTimeout = ViewConfiguration.getLongPressTimeout();
                if (sysTimeout > 0) {
                    timeout = sysTimeout;
                }
            } catch (Throwable ignored) {
            }
            this.longPressTimeoutMs = timeout;
        }

        private void cancelPending() {
            tracking = false;
            TdtuLiveBridge.removeCallbacksOnMainThread(longPressRunnable);
        }

        void cancelSemanticsRetry() {
            Runnable retry = pendingSemanticsRetry;
            if (retry != null) {
                pendingSemanticsRetry = null;
                TdtuLiveBridge.removeCallbacksOnMainThread(retry);
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (isM3eUiVisible(activityRef.get())) {
                if (tracking) {
                    cancelPending();
                }
                triggered = false;
                return delegate.dispatchTouchEvent(event);
            }
            if (event != null) {
                int action = event.getActionMasked();
                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        cancelPending();
                        triggered = false;
                        if (event.getPointerCount() == 1) {
                            downRawX = event.getRawX();
                            downRawY = event.getRawY();
                            downX = event.getX();
                            downY = event.getY();
                            downTime = event.getDownTime();
                            downSource = event.getSource();
                            tracking = true;
                            TdtuLiveBridge.postDelayedOnMainThread(longPressRunnable, longPressTimeoutMs);
                        }
                        break;
                    case MotionEvent.ACTION_POINTER_DOWN:
                        cancelPending();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (triggered) {
                            return true;
                        }
                        if (tracking) {
                            if (event.getPointerCount() > 1) {
                                cancelPending();
                            } else {
                                float dx = event.getRawX() - downRawX;
                                float dy = event.getRawY() - downRawY;
                                if ((dx * dx + dy * dy) > (float) touchSlop * (float) touchSlop) {
                                    cancelPending();
                                }
                            }
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        cancelPending();
                        if (triggered) {
                            triggered = false;
                            return true;
                        }
                        break;
                    default:
                        break;
                }
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return delegate.dispatchKeyEvent(event);
        }

        @Override
        public boolean dispatchKeyShortcutEvent(KeyEvent event) {
            return delegate.dispatchKeyShortcutEvent(event);
        }

        @Override
        public boolean dispatchTrackballEvent(MotionEvent event) {
            return delegate.dispatchTrackballEvent(event);
        }

        @Override
        public boolean dispatchGenericMotionEvent(MotionEvent event) {
            return delegate.dispatchGenericMotionEvent(event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
            return delegate.dispatchPopulateAccessibilityEvent(event);
        }

        @Override
        public View onCreatePanelView(int featureId) {
            return delegate.onCreatePanelView(featureId);
        }

        @Override
        public boolean onCreatePanelMenu(int featureId, Menu menu) {
            return delegate.onCreatePanelMenu(featureId, menu);
        }

        @Override
        public boolean onPreparePanel(int featureId, View view, Menu menu) {
            return delegate.onPreparePanel(featureId, view, menu);
        }

        @Override
        public boolean onMenuOpened(int featureId, Menu menu) {
            return delegate.onMenuOpened(featureId, menu);
        }

        @Override
        public boolean onMenuItemSelected(int featureId, MenuItem item) {
            return delegate.onMenuItemSelected(featureId, item);
        }

        @Override
        public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
            delegate.onWindowAttributesChanged(attrs);
        }

        @Override
        public void onContentChanged() {
            delegate.onContentChanged();
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            if (!hasFocus) {
                cancelPending();
            }
            delegate.onWindowFocusChanged(hasFocus);
        }

        @Override
        public void onAttachedToWindow() {
            delegate.onAttachedToWindow();
        }

        @Override
        public void onDetachedFromWindow() {
            cancelPending();
            cancelSemanticsRetry();
            delegate.onDetachedFromWindow();
        }

        @Override
        public void onPanelClosed(int featureId, Menu menu) {
            delegate.onPanelClosed(featureId, menu);
        }

        @Override
        public boolean onSearchRequested() {
            return delegate.onSearchRequested();
        }

        @Override
        public boolean onSearchRequested(SearchEvent searchEvent) {
            return delegate.onSearchRequested(searchEvent);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
            return delegate.onWindowStartingActionMode(callback);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
            return delegate.onWindowStartingActionMode(callback, type);
        }

        @Override
        public void onActionModeStarted(ActionMode mode) {
            delegate.onActionModeStarted(mode);
        }

        @Override
        public void onActionModeFinished(ActionMode mode) {
            delegate.onActionModeFinished(mode);
        }
    }
}
