/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Compact floating Focus Reader & Quick-Jump pill inside {@code ChatView}.
 * Attaches strictly inside the inner {@link FrameLayout} ({@code ChatFrameLayout}, never directly to
 * {@code ZaloDrawerLayout}), hides the composer (and optionally top header) with 1 tap for
 * distraction-free reading, and scrolls {@code SwipeItemListView} via structurally resolved
 * {@code TouchListView.getCount()} and {@code RecyclerView.scrollToPosition(int)}.
 */
public final class ChatFocusReader {
    private static final String TAG = "ChatFocusReader";
    private static final String PILL_TAG = "zaxor-chat-focus-pill";
    private static final String TAG_TOP_BTN = "zaxor-focus-top";
    private static final String TAG_FOCUS_BTN = "zaxor-focus-toggle";
    private static final String TAG_BOT_BTN = "zaxor-focus-bot";
    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, FocusHost> HOSTS = new WeakHashMap<>();

    private ChatFocusReader() { }

    public static String bakedInputBarField() { return "S1"; }
    public static String bakedListViewField() { return "L1"; }
    public static String bakedActionBarField() { return "p1"; }
    public static String bakedScrollToPositionMethod() { return "S0"; }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_FOCUS_READER, false);
    }

    public static boolean isHideHeaderEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_FOCUS_HIDE_HEADER, false);
    }

    public static boolean isQuickJumpEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_QUICK_JUMP, true);
    }

    /** Pure visibility helper for unit tests: calculates next focus state and target visibilities. */
    public static int computeBarVisibility(boolean focusActive, boolean shouldHide, int originalVisibility) {
        if (focusActive && shouldHide) return View.GONE;
        return originalVisibility;
    }

    private static final class FocusHost {
        final WeakReference<Object> chatViewRef;
        final WeakReference<View> rootRef;
        WeakReference<ViewGroup> overlayParentRef;
        WeakReference<LinearLayout> pillRef;
        WeakReference<TextView> focusBtnRef;
        WeakReference<TextView> topBtnRef;
        WeakReference<TextView> bottomBtnRef;
        boolean focusActive;
        int savedInputVis = View.VISIBLE;
        int savedHeaderVis = View.VISIBLE;

        FocusHost(Object chatView, View root) {
            this.chatViewRef = new WeakReference<>(chatView);
            this.rootRef = new WeakReference<>(root);
        }
    }

    /** Hooked right after {@code super.I5(View, Bundle)} in {@code ChatView.I5}. */
    public static void attachChat(Object chatView, View root) {
        if (chatView == null || root == null) return;
        root.post(() -> attachOnMain(chatView, root));
    }

    /** Live refresh called from Zaxor Settings toggles without restarting Zalo. */
    public static void refreshAll() {
        List<FocusHost> snapshot;
        synchronized (LOCK) {
            pruneClearedLocked();
            snapshot = new ArrayList<>(HOSTS.values());
        }
        if (snapshot.isEmpty()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            for (FocusHost host : snapshot) {
                syncHostUi(host);
            }
        });
    }

    private static void attachOnMain(Object chatView, View root) {
        try {
            FocusHost host;
            boolean registerListener = false;
            synchronized (LOCK) {
                pruneClearedLocked();
                host = HOSTS.get(root);
                if (host == null) {
                    host = new FocusHost(chatView, root);
                    HOSTS.put(root, host);
                    registerListener = true;
                }
            }
            if (registerListener) {
                final FocusHost tracked = host;
                final WeakReference<View> weakRoot = new WeakReference<>(root);
                root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) {
                        View r = weakRoot.get();
                        if (r != null) {
                            synchronized (LOCK) { HOSTS.put(r, tracked); }
                            syncHostUi(tracked);
                        }
                    }
                    @Override public void onViewDetachedFromWindow(View v) {
                        if (tracked.focusActive) {
                            setFocusMode(tracked, false, false);
                        }
                        View r = weakRoot.get();
                        if (r != null) {
                            synchronized (LOCK) { HOSTS.remove(r); }
                        }
                    }
                });
            }
            syncHostUi(host);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_FOCUS_READER, TAG, "attachOnMain failed", failure);
        }
    }

    /**
     * Finds the inner FrameLayout / RelativeLayout enclosing the chat list (e.g. {@code ChatFrameLayout}),
     * never attaching directly to {@code ZaloDrawerLayout} whose layout forces content children full-screen.
     */
    private static ViewGroup findOverlayParent(View root, View listView) {
        View cur = listView;
        while (cur != null && cur != root) {
            if (cur.getParent() instanceof ViewGroup) {
                ViewGroup p = (ViewGroup) cur.getParent();
                if (p instanceof FrameLayout || p instanceof RelativeLayout) {
                    return p;
                }
                cur = p;
            } else {
                break;
            }
        }
        if (root instanceof FrameLayout || root instanceof RelativeLayout) {
            return (ViewGroup) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child instanceof FrameLayout || child instanceof RelativeLayout) {
                    return (ViewGroup) child;
                }
            }
        }
        return null;
    }

    private static void syncHostUi(FocusHost host) {
        View root = host.rootRef.get();
        if (root == null) return;
        Context context = root.getContext();
        if (context == null) return;

        boolean enabled = isEnabled(context);
        if (!enabled) {
            if (host.focusActive) setFocusMode(host, false, false);
            LinearLayout pill = host.pillRef == null ? null : host.pillRef.get();
            if (pill != null) pill.setVisibility(View.GONE);
            return;
        }

        View listView = resolveViewField(host.chatViewRef.get(), bakedListViewField());
        ViewGroup overlayParent = host.overlayParentRef == null ? null : host.overlayParentRef.get();
        if (overlayParent == null) {
            overlayParent = findOverlayParent(root, listView);
            if (overlayParent == null) return;
            host.overlayParentRef = new WeakReference<>(overlayParent);
        }

        LinearLayout pill = ensurePillCreated(host, overlayParent, context);
        if (pill == null) return;
        boolean quickJump = isQuickJumpEnabled(context);
        TextView topBtn = host.topBtnRef == null ? null : host.topBtnRef.get();
        TextView botBtn = host.bottomBtnRef == null ? null : host.bottomBtnRef.get();
        if (topBtn != null) topBtn.setVisibility(quickJump ? View.VISIBLE : View.GONE);
        if (botBtn != null) botBtn.setVisibility(quickJump ? View.VISIBLE : View.GONE);
        pill.setVisibility(View.VISIBLE);
        pill.bringToFront();
        if (host.focusActive) {
            applyFocusVisibilities(host, true);
        }
        updateFocusButtonStyle(host, context);
    }

    private static LinearLayout ensurePillCreated(FocusHost host, ViewGroup parent, Context context) {
        LinearLayout existing = host.pillRef == null ? null : host.pillRef.get();
        if (existing != null && existing.getParent() == parent) return existing;
        View tagged = parent.findViewWithTag(PILL_TAG);
        if (tagged instanceof LinearLayout) {
            LinearLayout reused = (LinearLayout) tagged;
            bindExistingButtons(host, reused);
            host.pillRef = new WeakReference<>(reused);
            return reused;
        }

        boolean darkMode = ZaloUi.isDarkMode(context, parent);
        LinearLayout pill = new LinearLayout(context);
        pill.setTag(PILL_TAG);
        pill.setOrientation(LinearLayout.VERTICAL);
        pill.setGravity(Gravity.CENTER_HORIZONTAL);
        pill.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 4),
            ZaloUi.px(context, 4), ZaloUi.px(context, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(darkMode ? 0xCC1B202A : 0xD9FFFFFF);
        bg.setCornerRadius(ZaloUi.px(context, 22));
        bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0x33FFFFFF : 0x22000000);
        pill.setBackground(bg);
        pill.setElevation(ZaloUi.px(context, 6));

        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_FOCUS_READER, context);

        TextView topBtn = makePillButton(context, "↑", vi ? "Lên đầu đoạn tải" : "Jump up", darkMode, TAG_TOP_BTN);
        pill.addView(topBtn);

        TextView focusBtn = makePillButton(context, "📖", vi ? "Chế độ đọc tập trung" : "Focus reader", darkMode, TAG_FOCUS_BTN);
        pill.addView(focusBtn);

        TextView botBtn = makePillButton(context, "↓", vi ? "Xuống tin mới nhất" : "Jump to latest", darkMode, TAG_BOT_BTN);
        pill.addView(botBtn);

        int marginEnd = ZaloUi.px(context, 10);
        // Positioned above composer & MessageShield FAB so overlays never overlap.
        int marginBottom = ZaloUi.px(context, 152);
        ViewGroup.LayoutParams lp;
        if (parent instanceof FrameLayout) {
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.BOTTOM);
            flp.setMarginEnd(marginEnd);
            flp.bottomMargin = marginBottom;
            lp = flp;
        } else {
            RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.addRule(RelativeLayout.ALIGN_PARENT_END);
            rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            rlp.setMarginEnd(marginEnd);
            rlp.bottomMargin = marginBottom;
            lp = rlp;
        }

        parent.addView(pill, lp);
        bindExistingButtons(host, pill);
        host.pillRef = new WeakReference<>(pill);
        return pill;
    }

    private static void bindExistingButtons(FocusHost host, LinearLayout pill) {
        View top = pill.findViewWithTag(TAG_TOP_BTN);
        View focus = pill.findViewWithTag(TAG_FOCUS_BTN);
        View bot = pill.findViewWithTag(TAG_BOT_BTN);
        if (top instanceof TextView) {
            top.setOnClickListener(v -> jumpChat(host, true));
            host.topBtnRef = new WeakReference<>((TextView) top);
        }
        if (focus instanceof TextView) {
            focus.setOnClickListener(v -> setFocusMode(host, !host.focusActive, true));
            host.focusBtnRef = new WeakReference<>((TextView) focus);
        }
        if (bot instanceof TextView) {
            bot.setOnClickListener(v -> jumpChat(host, false));
            host.bottomBtnRef = new WeakReference<>((TextView) bot);
        }
    }

    private static TextView makePillButton(Context context, String glyph, String desc, boolean darkMode, String tag) {
        TextView tv = new TextView(context);
        tv.setTag(tag);
        tv.setText(glyph);
        tv.setContentDescription(desc);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(darkMode ? 0xFFE8EDF5 : 0xFF1E2430);
        tv.setGravity(Gravity.CENTER);
        int size = ZaloUi.px(context, 36);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.topMargin = ZaloUi.px(context, 2);
        lp.bottomMargin = ZaloUi.px(context, 2);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static void setFocusMode(FocusHost host, boolean enable, boolean showToast) {
        View root = host.rootRef.get();
        if (root == null) return;
        Context context = root.getContext();
        if (context == null) return;
        if (enable && !host.focusActive) {
            View inputBar = resolveViewField(host.chatViewRef.get(), bakedInputBarField());
            View headerBar = resolveViewField(host.chatViewRef.get(), bakedActionBarField());
            if (inputBar != null) host.savedInputVis = inputBar.getVisibility();
            if (headerBar != null) host.savedHeaderVis = headerBar.getVisibility();
        }
        host.focusActive = enable;
        applyFocusVisibilities(host, enable);
        if (enable) {
            hideSoftKeyboard(context, root);
        }
        updateFocusButtonStyle(host, context);
        Hits.chatFocusReader();
        if (showToast) {
            boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_FOCUS_READER, context);
            Toast.makeText(context,
                enable
                    ? (vi ? "Đã bật chế độ đọc tập trung (chạm lại để hiện khung nhập)"
                        : "Focus Reader ON (tap again to restore composer)")
                    : (vi ? "Đã tắt chế độ đọc tập trung" : "Focus Reader OFF"),
                Toast.LENGTH_SHORT).show();
        }
    }

    private static void applyFocusVisibilities(FocusHost host, boolean active) {
        View root = host.rootRef.get();
        Context context = root == null ? null : root.getContext();
        Object chatView = host.chatViewRef.get();
        if (chatView == null) return;
        View inputBar = resolveViewField(chatView, bakedInputBarField());
        if (inputBar != null) {
            inputBar.setVisibility(computeBarVisibility(active, true, host.savedInputVis));
        }
        View headerBar = resolveViewField(chatView, bakedActionBarField());
        if (headerBar != null) {
            boolean hideHeader = isHideHeaderEnabled(context);
            headerBar.setVisibility(computeBarVisibility(active, hideHeader, host.savedHeaderVis));
        }
    }

    private static void updateFocusButtonStyle(FocusHost host, Context context) {
        TextView btn = host.focusBtnRef == null ? null : host.focusBtnRef.get();
        if (btn == null) return;
        boolean darkMode = ZaloUi.isDarkMode(context, host.rootRef.get());
        if (host.focusActive) {
            GradientDrawable activeBg = new GradientDrawable();
            activeBg.setColor(ZaloUi.accentColor(darkMode));
            activeBg.setCornerRadius(ZaloUi.px(context, 18));
            btn.setBackground(activeBg);
            btn.setText("✕");
            btn.setTextColor(0xFFFFFFFF);
        } else {
            btn.setBackground(null);
            btn.setText("📖");
            btn.setTextColor(darkMode ? 0xFFE8EDF5 : 0xFF1E2430);
        }
    }

    private static void jumpChat(FocusHost host, boolean toTop) {
        Object chatView = host.chatViewRef.get();
        if (chatView == null) return;
        View list = resolveViewField(chatView, bakedListViewField());
        if (list == null) return;
        try {
            Hits.chatFocusReader();
            if (list instanceof AbsListView) {
                AbsListView lv = (AbsListView) list;
                int count = lv.getCount();
                if (count <= 0) return;
                lv.setSelection(toTop ? 0 : count - 1);
                return;
            }
            // TouchListView (superclass of SwipeItemListView) exposes unobfuscated getCount()I.
            int count = resolveItemCount(list);
            if (count <= 0) return;
            int targetPos = toTop ? 0 : (count - 1);

            // Invoke structurally resolved RecyclerView.scrollToPosition(int) (S0 in 26.12.01).
            Method bakedScroll = findIntMethod(list.getClass(), bakedScrollToPositionMethod());
            if (bakedScroll != null) {
                bakedScroll.invoke(list, targetPos);
                return;
            }
            Method scrollTo = findIntMethod(list.getClass(), "scrollToPosition");
            if (scrollTo != null) {
                scrollTo.invoke(list, targetPos);
                return;
            }
            Method setSelection = findIntMethod(list.getClass(), "setSelection");
            if (setSelection != null) {
                setSelection.invoke(list, targetPos);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_FOCUS_READER, TAG, "jumpChat failed", failure);
        }
    }

    private static int resolveItemCount(View list) {
        try {
            Method getCount = findNoArgMethod(list.getClass(), "getCount");
            if (getCount != null) {
                Object res = getCount.invoke(list);
                if (res instanceof Integer) return (Integer) res;
            }
            Method getAdapter = findNoArgMethod(list.getClass(), "getAdapter");
            Object adapter = getAdapter == null ? null : getAdapter.invoke(list);
            if (adapter != null) {
                for (String mName : new String[] { "getItemCount", "getCount", "o" }) {
                    Method m = findNoArgMethod(adapter.getClass(), mName);
                    if (m != null && m.getReturnType() == int.class) {
                        Object res = m.invoke(adapter);
                        if (res instanceof Integer) return (Integer) res;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return 0;
    }

    private static void hideSoftKeyboard(Context context, View root) {
        try {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && root.getWindowToken() != null) {
                imm.hideSoftInputFromWindow(root.getWindowToken(), 0);
            }
        } catch (Throwable ignored) { }
    }

    private static View resolveViewField(Object obj, String fieldName) {
        if (obj == null || fieldName == null) return null;
        try {
            for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    Object v = f.get(obj);
                    return v instanceof View ? (View) v : null;
                } catch (NoSuchFieldException ignored) { }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static Method findNoArgMethod(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }

    private static Method findIntMethod(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, int.class);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }

    private static void pruneClearedLocked() {
        Iterator<Map.Entry<View, FocusHost>> it = HOSTS.entrySet().iterator();
        while (it.hasNext()) {
            FocusHost h = it.next().getValue();
            if (h == null || h.rootRef.get() == null) it.remove();
        }
    }
}
