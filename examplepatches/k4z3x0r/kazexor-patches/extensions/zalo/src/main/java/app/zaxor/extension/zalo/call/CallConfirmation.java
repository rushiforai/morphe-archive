/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Prompts a native confirmation dialog before placing an outgoing voice, video, or group call
 * from the chat header so accidental taps never ring the other side.
 */
public final class CallConfirmation {
    private CallConfirmation() { }

    private static final String TAG = "CallConfirmation";
    private static final long BYPASS_WINDOW_MS = 2500L;

    private static volatile WeakReference<Object> bypassChatView;
    private static volatile String bypassActionName;
    private static volatile long bypassAtMs;
    private static volatile WeakReference<Dialog> activeDialogRef;
    private static volatile WeakReference<View> bypassContactViewRef;
    private static volatile long bypassContactAtMs;

    public enum CallKind {
        NONE,
        VOICE,
        VIDEO,
        GROUP
    }

    /** Replaced at patch time with ChatView's exact action-dispatch method name (e.g. "Fa"). */
    static String dispatchMethodName() {
        return "Fa";
    }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CONFIRM_BEFORE_CALL, true);
    }

    /** Pure action classifier (unit-tested directly). */
    public static CallKind classifyAction(String enumName) {
        if ("BTN_VOICE_CALL".equals(enumName)) return CallKind.VOICE;
        if ("BTN_VIDEO_CALL".equals(enumName)) return CallKind.VIDEO;
        if ("BTN_GROUP_CALL".equals(enumName)) return CallKind.GROUP;
        return CallKind.NONE;
    }

    /** Pure dialog copy builder returning {@code [title, message, negative, positive]}. */
    public static String[] buildDialogTexts(CallKind kind, String peerName, boolean vietnamese) {
        String cleanPeer = peerName == null ? "" : peerName.trim();
        boolean hasPeer = !cleanPeer.isEmpty();
        String cancel = vietnamese ? "Hủy" : "Cancel";
        String callNow = vietnamese ? "Gọi ngay" : "Call now";
        switch (kind) {
            case VIDEO:
                return new String[] {
                    vietnamese ? "Xác nhận gọi video" : "Confirm video call",
                    hasPeer
                        ? (vietnamese ? "Bạn muốn gọi video cho " + cleanPeer + "?" : "Start a video call with " + cleanPeer + "?")
                        : (vietnamese ? "Bạn có chắc muốn bắt đầu cuộc gọi video không?" : "Start this video call?"),
                    cancel,
                    callNow
                };
            case GROUP:
                return new String[] {
                    vietnamese ? "Xác nhận gọi nhóm" : "Confirm group call",
                    hasPeer
                        ? (vietnamese ? "Bạn muốn bắt đầu cuộc gọi trong nhóm " + cleanPeer + "?" : "Start a group call in " + cleanPeer + "?")
                        : (vietnamese ? "Bạn có chắc muốn bắt đầu cuộc gọi nhóm không?" : "Start this group call?"),
                    cancel,
                    callNow
                };
            case VOICE:
            default:
                return new String[] {
                    vietnamese ? "Xác nhận gọi thoại" : "Confirm voice call",
                    hasPeer
                        ? (vietnamese ? "Bạn muốn gọi thoại cho " + cleanPeer + "?" : "Start a voice call with " + cleanPeer + "?")
                        : (vietnamese ? "Bạn có chắc muốn bắt đầu cuộc gọi thoại không?" : "Start this voice call?"),
                    cancel,
                    callNow
                };
        }
    }

    /**
     * Hooked at the entry of ChatView's header action dispatcher (Fa(Lbr4;)V).
     * Returns {@code true} when a confirmation dialog was shown and the call should wait for confirm.
     */
    public static boolean interceptChatAction(Object chatView, Object actionEnum) {
        if (chatView == null || !(actionEnum instanceof Enum)) return false;
        String actionName = ((Enum<?>) actionEnum).name();
        CallKind kind = classifyAction(actionName);
        if (kind == CallKind.NONE) return false;
        try {
            long now = SystemClock.uptimeMillis();
            if (bypassChatView != null && bypassChatView.get() == chatView && actionName.equals(bypassActionName)
                    && now - bypassAtMs >= 0 && now - bypassAtMs <= BYPASS_WINDOW_MS) {
                bypassChatView = null;
                bypassActionName = null;
                return false;
            }
            View origin = ChatCallWindow.root(chatView);
            Context context = origin != null ? origin.getContext() : extractContext(chatView);
            if (context == null || !isEnabled(context)) return false;
            // Already confirmed by the touch guard a moment ago: do not ask twice for one tap.
            if (bypassContactViewRef != null && now - bypassContactAtMs >= 0 && now - bypassContactAtMs <= BYPASS_WINDOW_MS) {
                bypassContactViewRef = null;
                return false;
            }

            boolean dark = ZaloUi.isDarkMode(context);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CONFIRM_BEFORE_CALL, context);
            String peerName = extractPeerName(chatView);
            String[] texts = buildDialogTexts(kind, peerName, vietnamese);

            Runnable approved = () -> {
                if (!isEnabled(context) || !peerName.equals(extractPeerName(chatView))) return;
                bypassChatView = new WeakReference<>(chatView);
                bypassActionName = actionName;
                bypassAtMs = SystemClock.uptimeMillis();
                try {
                    Class<?> enumType = ((Enum<?>) actionEnum).getDeclaringClass();
                    Method dispatch = findMethod(chatView.getClass(), dispatchMethodName(), enumType);
                    dispatch.invoke(chatView, actionEnum);
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    ZaxorLog.e(Patch.CONFIRM_BEFORE_CALL, TAG, "confirmed call dispatch failed", failure);
                } finally {
                    bypassChatView = null;
                    bypassActionName = null;
                }
            };
            Dialog shown = ChatCallWindow.show(chatView, dark, texts, approved);
            if (shown == null) {
                String msg = vietnamese
                        ? "Mở cửa sổ chat đầy đủ để xác nhận cuộc gọi"
                        : "Open full chat window to confirm call";
                Toast.makeText(context.getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
                ZaxorLog.i(Patch.CONFIRM_BEFORE_CALL, TAG, "blocked call without valid activity token kind=" + kind);
                return true;
            }
            ZaxorLog.i(Patch.CONFIRM_BEFORE_CALL, TAG, "confirm shown kind=" + kind);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_BEFORE_CALL, TAG, "interceptChatAction failed", failure);
            return true;
        }
    }

    private static Context extractContext(Object chatView) {
        try {
            Method m = findMethod(chatView.getClass(), "P5");
            Object res = m.invoke(chatView);
            if (res instanceof Context) return (Context) res;
        } catch (Throwable ignored) { }
        try {
            Method m = findMethod(chatView.getClass(), "getContext");
            Object res = m.invoke(chatView);
            if (res instanceof Context) return (Context) res;
        } catch (Throwable ignored) { }
        return null;
    }

    private static String extractPeerName(Object chatView) {
        try {
            Field barField = findField(chatView.getClass(), "p1");
            Object bar = barField.get(chatView);
            if (bar != null) {
                Object title = bar.getClass().getMethod("getMiddleTitle").invoke(bar);
                if (title instanceof CharSequence) {
                    return title.toString().trim();
                }
            }
        } catch (Throwable ignored) { }
        return "";
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(cls.getName() + "." + name);
    }

    /** Pure classifier for Contacts / Profile / Recent Call buttons (unit-tested, zero obfuscated pins). */
    public static CallKind classifyContactsCallView(String resEntryName, String contentDesc) {
        String id = resEntryName == null ? "" : resEntryName.toLowerCase(Locale.ROOT);
        String cd = contentDesc == null ? "" : contentDesc.toLowerCase(Locale.ROOT).trim();
        if (id.contains("video_call") || id.contains("videocall") || id.contains("call_video")
                || cd.equals("gọi video") || cd.equals("video call")) {
            return CallKind.VIDEO;
        }
        if (id.contains("voice_call") || id.contains("audio_call") || id.contains("btn_call")
                || id.contains("ic_call") || id.contains("call_btn") || id.endsWith("_call")
                || cd.equals("gọi thoại") || cd.equals("gọi") || cd.equals("voice call") || cd.equals("call")) {
            return CallKind.VOICE;
        }
        return CallKind.NONE;
    }

    /**
     * Installs a lightweight Window.Callback touch guard on Zalo Activities (excluding active in-call
     * screens and ChatView headers handled by {@link #interceptChatAction}) so tapping Call icons in
     * the Contacts tab, Contact Profile, or Recent Calls prompts confirmation before ringing (ZALO-NEW-08).
     */
    public static void attachContactsCallGuard(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String clsName = activity.getClass().getName();
        if (clsName.contains("InCall") || clsName.contains("GroupCall") || clsName.contains("Voip")) return;
        final Window window = activity.getWindow();
        if (window == null) return;
        final Window.Callback orig = window.getCallback();
        if (orig == null || orig instanceof ContactsCallWindowCallback) return;
        window.setCallback(new ContactsCallWindowCallback(activity, orig));
    }

    private static View findTappedCallButton(View root, float rawX, float rawY, int maxIconPx, int[] loc) {
        if (root == null || !root.isShown() || root.getVisibility() != View.VISIBLE) return null;
        if (root.getClass().getName().endsWith(".ChatView")) return null;
        root.getLocationOnScreen(loc);
        int l = loc[0], t = loc[1], r = l + root.getWidth(), b = t + root.getHeight();
        if (rawX < l || rawX > r || rawY < t || rawY > b) return null;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View hit = findTappedCallButton(vg.getChildAt(i), rawX, rawY, maxIconPx, loc);
                if (hit != null) return hit;
            }
        }
        if (root.isClickable() && root.getWidth() > 0 && root.getWidth() <= maxIconPx
                && root.getHeight() > 0 && root.getHeight() <= maxIconPx) {
            String resName = "";
            if (root.getId() != View.NO_ID) {
                try {
                    resName = root.getResources().getResourceEntryName(root.getId());
                } catch (Throwable ignored) { }
            }
            CharSequence cd = root.getContentDescription();
            if (classifyContactsCallView(resName, cd != null ? cd.toString() : "") != CallKind.NONE) {
                return root;
            }
        }
        return null;
    }

    private static final class ContactsCallWindowCallback implements Window.Callback {
        private final WeakReference<Activity> actRef;
        private final Window.Callback delegate;
        private final int[] loc = new int[2];
        private float downX, downY;

        ContactsCallWindowCallback(Activity activity, Window.Callback delegate) {
            this.actRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            Activity act = actRef.get();
            if (act != null && event != null && isEnabled(act)) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downX = event.getRawX();
                    downY = event.getRawY();
                } else if (action == MotionEvent.ACTION_UP) {
                    float d = act.getResources().getDisplayMetrics().density;
                    float slop = 14f * d;
                    if (Math.abs(event.getRawX() - downX) <= slop && Math.abs(event.getRawY() - downY) <= slop) {
                        View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
                        View target = findTappedCallButton(decor, event.getRawX(), event.getRawY(), Math.round(64f * d), loc);
                        if (target != null) {
                            long now = SystemClock.uptimeMillis();
                            View bypassed = bypassContactViewRef != null ? bypassContactViewRef.get() : null;
                            if (bypassed == target && now - bypassContactAtMs >= 0 && now - bypassContactAtMs <= BYPASS_WINDOW_MS) {
                                bypassContactViewRef = null;
                                return delegate.dispatchTouchEvent(event);
                            }
                            String resName = "";
                            if (target.getId() != View.NO_ID) {
                                try { resName = target.getResources().getResourceEntryName(target.getId()); } catch (Throwable ignored) { }
                            }
                            CharSequence cd = target.getContentDescription();
                            CallKind kind = classifyContactsCallView(resName, cd != null ? cd.toString() : "");
                            if (kind != CallKind.NONE) {
                                MotionEvent cancel = MotionEvent.obtain(event);
                                cancel.setAction(MotionEvent.ACTION_CANCEL);
                                delegate.dispatchTouchEvent(cancel);
                                cancel.recycle();

                                Dialog existing = activeDialogRef != null ? activeDialogRef.get() : null;
                                if (existing != null && existing.isShowing()) return true;

                                boolean dark = ZaloUi.isDarkMode(act);
                                boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_BEFORE_CALL, act);
                                String[] texts = buildDialogTexts(kind, "", vi);
                                final WeakReference<View> tRef = new WeakReference<>(target);
                                Dialog shown = ZaloUi.confirm(act, dark, texts[0], texts[1], texts[2], texts[3],
                                        () -> activeDialogRef = null,
                                        () -> {
                                            activeDialogRef = null;
                                            View v = tRef.get();
                                            if (v != null && v.isAttachedToWindow()) {
                                                bypassContactViewRef = new WeakReference<>(v);
                                                bypassContactAtMs = SystemClock.uptimeMillis();
                                                v.performClick();
                                            }
                                        });
                                if (shown != null) activeDialogRef = new WeakReference<>(shown);
                                return true;
                            }
                        }
                    }
                }
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override public boolean dispatchKeyEvent(android.view.KeyEvent e) { return delegate.dispatchKeyEvent(e); }
        @Override public boolean dispatchKeyShortcutEvent(android.view.KeyEvent e) { return delegate.dispatchKeyShortcutEvent(e); }
        @Override public boolean dispatchTrackballEvent(MotionEvent e) { return delegate.dispatchTrackballEvent(e); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { return delegate.dispatchGenericMotionEvent(e); }
        @Override public boolean dispatchPopulateAccessibilityEvent(android.view.accessibility.AccessibilityEvent e) { return delegate.dispatchPopulateAccessibilityEvent(e); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, android.view.Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, android.view.Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, android.view.Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, android.view.MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(android.view.WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, android.view.Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(android.view.SearchEvent e) { return delegate.onSearchRequested(e); }
        @Override public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback cb) { return delegate.onWindowStartingActionMode(cb); }
        @Override public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback cb, int type) { return delegate.onWindowStartingActionMode(cb, type); }
        @Override public void onActionModeStarted(android.view.ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(android.view.ActionMode mode) { delegate.onActionModeFinished(mode); }
    }
}
