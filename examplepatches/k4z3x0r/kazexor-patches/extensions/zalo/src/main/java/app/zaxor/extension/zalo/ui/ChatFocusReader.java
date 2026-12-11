/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Sleek iOS 26 / Aurora Liquid Glass Focus Reader & Quick-Jump floating control capsule inside
 * {@code ChatView}.
 *
 * <p>Features 100% programmatic anti-aliased vector iconography (zero raw Unicode arrows or system
 * emojis), multi-layer blue-tinted specular frosted glass, spring tactile press feedback, smooth
 * vertical edge dragging with persisted position, and 1-swipe edge tucking into a slim frosted
 * pull-tab so it never collides with message reaction hearts ({@code ♡}).
 */
public final class ChatFocusReader {
    private static final String TAG = "ChatFocusReader";
    private static final String PILL_TAG = "zaxor-chat-focus-pill";
    private static final String TAG_TOP_BTN = "zaxor-focus-top";
    private static final String TAG_FOCUS_BTN = "zaxor-focus-toggle";
    private static final String TAG_BOT_BTN = "zaxor-focus-bot";
    private static final String TAG_DIV_TOP = "zaxor-focus-div-top";
    private static final String TAG_DIV_BOT = "zaxor-focus-div-bot";

    static final int DEFAULT_BOTTOM_MARGIN_DP = 216;
    static final int MIN_BOTTOM_MARGIN_DP = 124;
    static final int MIN_TOP_MARGIN_DP = 96;
    static final int EDGE_MARGIN_DP = 8;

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

    /**
     * Pure vertical clamp helper ensuring the dragged Focus Reader capsule always stays cleanly
     * between the chat header top zone and the bottom composer / reaction-heart zone.
     */
    public static int clampBottomMarginPx(
            int desiredBottomMarginPx,
            int parentHeightPx,
            int pillHeightPx,
            int minBottomPx,
            int minTopPx
    ) {
        int safeMinBottom = Math.max(0, minBottomPx);
        if (parentHeightPx <= 0) {
            return Math.max(safeMinBottom, desiredBottomMarginPx);
        }
        int maxBottom = Math.max(safeMinBottom, parentHeightPx - Math.max(0, pillHeightPx) - Math.max(0, minTopPx));
        return Math.max(safeMinBottom, Math.min(maxBottom, desiredBottomMarginPx));
    }

    /**
     * Pure palette resolver returning {@code { glassFill, glassBorder, iconInk, medallionFill, medallionBorder }}
     * tuned for crisp frosted Zalo Blue Liquid Glass contrast in both Light and Dark Mode.
     */
    public static int[] resolveCapsulePalette(boolean dark, int accent) {
        int rgb = accent & 0x00FFFFFF;
        if (dark) {
            return new int[] {
                0xDC131E30,
                0x7A000000 | rgb,
                0xFFEAF3FF,
                0x3A000000 | rgb,
                0x74000000 | rgb,
            };
        }
        return new int[] {
            0xEDEEF6FF,
            0x58000000 | rgb,
            0xFF000000 | rgb,
            0x1C000000 | rgb,
            0x4C000000 | rgb,
        };
    }

    private static final class FocusHost {
        final WeakReference<Object> chatViewRef;
        final WeakReference<View> rootRef;
        WeakReference<ViewGroup> overlayParentRef;
        WeakReference<FocusCapsuleContainer> pillRef;
        WeakReference<FocusVectorButton> focusBtnRef;
        WeakReference<FocusVectorButton> topBtnRef;
        WeakReference<FocusVectorButton> bottomBtnRef;
        WeakReference<View> topDividerRef;
        WeakReference<View> bottomDividerRef;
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
            FocusCapsuleContainer pill = host.pillRef == null ? null : host.pillRef.get();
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

        FocusCapsuleContainer pill = ensurePillCreated(host, overlayParent, context);
        if (pill == null) return;
        boolean quickJump = isQuickJumpEnabled(context);
        View topBtn = host.topBtnRef == null ? null : host.topBtnRef.get();
        View botBtn = host.bottomBtnRef == null ? null : host.bottomBtnRef.get();
        View divTop = host.topDividerRef == null ? null : host.topDividerRef.get();
        View divBot = host.bottomDividerRef == null ? null : host.bottomDividerRef.get();
        int qVis = quickJump ? View.VISIBLE : View.GONE;
        if (topBtn != null) topBtn.setVisibility(qVis);
        if (botBtn != null) botBtn.setVisibility(qVis);
        if (divTop != null) divTop.setVisibility(qVis);
        if (divBot != null) divBot.setVisibility(qVis);
        pill.setVisibility(View.VISIBLE);
        pill.bringToFront();
        if (host.focusActive) {
            applyFocusVisibilities(host, true);
        }
        updateFocusButtonStyle(host, context);
    }

    private static FocusCapsuleContainer ensurePillCreated(FocusHost host, ViewGroup parent, Context context) {
        FocusCapsuleContainer existing = host.pillRef == null ? null : host.pillRef.get();
        if (existing != null && existing.getParent() == parent) return existing;
        View tagged = parent.findViewWithTag(PILL_TAG);
        if (tagged instanceof FocusCapsuleContainer) {
            FocusCapsuleContainer reused = (FocusCapsuleContainer) tagged;
            bindExistingButtons(host, reused);
            host.pillRef = new WeakReference<>(reused);
            return reused;
        }

        boolean darkMode = ZaloUi.isDarkMode(context, parent);
        int accent = ZaloUi.accentColor(darkMode);
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_FOCUS_READER, context);

        FocusCapsuleContainer container = new FocusCapsuleContainer(context, parent, darkMode, accent);
        container.setTag(PILL_TAG);

        FocusVectorButton topBtn = new FocusVectorButton(context, FocusVectorButton.GLYPH_JUMP_TOP, darkMode, accent);
        topBtn.setTag(TAG_TOP_BTN);
        topBtn.setContentDescription(vi ? "L\u00ean \u0111\u1ea7u \u0111o\u1ea1n t\u1ea3i" : "Jump to top");

        View divTop = makeHairlineDivider(context, darkMode, accent);
        divTop.setTag(TAG_DIV_TOP);

        FocusVectorButton focusBtn = new FocusVectorButton(context, FocusVectorButton.GLYPH_FOCUS_BOOK, darkMode, accent);
        focusBtn.setTag(TAG_FOCUS_BTN);
        focusBtn.setContentDescription(vi ? "Ch\u1ebf \u0111\u1ed9 \u0111\u1ecdc t\u1eadp trung" : "Focus reader");

        View divBot = makeHairlineDivider(context, darkMode, accent);
        divBot.setTag(TAG_DIV_BOT);

        FocusVectorButton botBtn = new FocusVectorButton(context, FocusVectorButton.GLYPH_JUMP_BOTTOM, darkMode, accent);
        botBtn.setTag(TAG_BOT_BTN);
        botBtn.setContentDescription(vi ? "Xu\u1ed1ng tin m\u1edbi nh\u1ea5t" : "Jump to latest");

        container.populate(topBtn, divTop, focusBtn, divBot, botBtn);

        int savedOffsetDp = ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_FOCUS_OFFSET_Y_DP, 0);
        int marginBottom = ZaloUi.px(context, Math.max(MIN_BOTTOM_MARGIN_DP, DEFAULT_BOTTOM_MARGIN_DP + savedOffsetDp));
        int marginEnd = ZaloUi.px(context, EDGE_MARGIN_DP);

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

        parent.addView(container, lp);
        container.post(container::clampToParentBounds);
        bindExistingButtons(host, container);
        host.pillRef = new WeakReference<>(container);
        return container;
    }

    private static View makeHairlineDivider(Context context, boolean dark, int accent) {
        View divider = new View(context);
        divider.setBackgroundColor(((dark ? 0x36 : 0x26) << 24) | (accent & 0x00FFFFFF));
        divider.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ZaloUi.px(context, 16), Math.max(1, ZaloUi.px(context, 0.75f)));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.topMargin = ZaloUi.px(context, 1);
        lp.bottomMargin = ZaloUi.px(context, 1);
        divider.setLayoutParams(lp);
        return divider;
    }

    private static void bindExistingButtons(FocusHost host, FocusCapsuleContainer pill) {
        View top = pill.findViewWithTag(TAG_TOP_BTN);
        View focus = pill.findViewWithTag(TAG_FOCUS_BTN);
        View bot = pill.findViewWithTag(TAG_BOT_BTN);
        View divTop = pill.findViewWithTag(TAG_DIV_TOP);
        View divBot = pill.findViewWithTag(TAG_DIV_BOT);
        if (top instanceof FocusVectorButton) {
            top.setOnClickListener(v -> {
                hapticTick(v);
                jumpChat(host, true);
            });
            host.topBtnRef = new WeakReference<>((FocusVectorButton) top);
        }
        if (focus instanceof FocusVectorButton) {
            focus.setOnClickListener(v -> {
                hapticTick(v);
                setFocusMode(host, !host.focusActive, true);
            });
            host.focusBtnRef = new WeakReference<>((FocusVectorButton) focus);
        }
        if (bot instanceof FocusVectorButton) {
            bot.setOnClickListener(v -> {
                hapticTick(v);
                jumpChat(host, false);
            });
            host.bottomBtnRef = new WeakReference<>((FocusVectorButton) bot);
        }
        if (divTop != null) host.topDividerRef = new WeakReference<>(divTop);
        if (divBot != null) host.bottomDividerRef = new WeakReference<>(divBot);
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
                    ? (vi ? "\u0110\u00e3 b\u1eadt ch\u1ebf \u0111\u1ed9 \u0111\u1ecdc t\u1eadp trung (ch\u1ea1m l\u1ea1i \u0111\u1ec3 hi\u1ec7n khung nh\u1eadp)"
                        : "Focus Reader ON (tap again to restore composer)")
                    : (vi ? "\u0110\u00e3 t\u1eaft ch\u1ebf \u0111\u1ed9 \u0111\u1ecdc t\u1eadp trung" : "Focus Reader OFF"),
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
        boolean darkMode = ZaloUi.isDarkMode(context, host.rootRef.get());
        int accent = ZaloUi.accentColor(darkMode);
        FocusCapsuleContainer pill = host.pillRef == null ? null : host.pillRef.get();
        if (pill != null) {
            pill.updateTheme(darkMode, accent);
        }
        FocusVectorButton topBtn = host.topBtnRef == null ? null : host.topBtnRef.get();
        if (topBtn != null) topBtn.updateTheme(darkMode, accent, false);
        FocusVectorButton botBtn = host.bottomBtnRef == null ? null : host.bottomBtnRef.get();
        if (botBtn != null) botBtn.updateTheme(darkMode, accent, false);
        FocusVectorButton focusBtn = host.focusBtnRef == null ? null : host.focusBtnRef.get();
        if (focusBtn != null) {
            focusBtn.setGlyph(host.focusActive ? FocusVectorButton.GLYPH_FOCUS_CLOSE : FocusVectorButton.GLYPH_FOCUS_BOOK);
            focusBtn.updateTheme(darkMode, accent, host.focusActive);
        }
        int divColor = ((darkMode ? 0x36 : 0x26) << 24) | (accent & 0x00FFFFFF);
        View divTop = host.topDividerRef == null ? null : host.topDividerRef.get();
        if (divTop != null) divTop.setBackgroundColor(divColor);
        View divBot = host.bottomDividerRef == null ? null : host.bottomDividerRef.get();
        if (divBot != null) divBot.setBackgroundColor(divColor);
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

    private static void hapticTick(View view) {
        try {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        } catch (Throwable ignored) { }
    }

    private static boolean animatorsEnabled() {
        try {
            return Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled();
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static View resolveViewField(Object obj, String fieldName) {
        if (obj == null || fieldName == null) return null;
        Object v = ZaloReflectCache.readField(obj, fieldName);
        return v instanceof View ? (View) v : null;
    }

    private static Method findNoArgMethod(Class<?> cls, String name) {
        return ZaloReflectCache.findMethod(cls, name);
    }

    private static Method findIntMethod(Class<?> cls, String name) {
        return ZaloReflectCache.findMethod(cls, name, int.class);
    }

    private static void pruneClearedLocked() {
        Iterator<Map.Entry<View, FocusHost>> it = HOSTS.entrySet().iterator();
        while (it.hasNext()) {
            FocusHost h = it.next().getValue();
            if (h == null || h.rootRef.get() == null) it.remove();
        }
    }

    // ==================== Floating Liquid Glass Capsule Container (Drag + Swipe-to-Tuck) ====================

    private static final class FocusCapsuleContainer extends FrameLayout {
        private final WeakReference<ViewGroup> parentRef;
        private final LinearLayout expandedBody;
        private final FocusVectorButton tuckHandle;
        private final FocusCapsuleDrawable expandedBg;
        private final FocusCapsuleDrawable handleBg;
        private final int touchSlop;
        private final float density;

        private boolean tucked;
        private boolean draggingVertical;
        private boolean tracking;
        private float downRawX;
        private float downRawY;
        private int startBottomMargin;

        FocusCapsuleContainer(Context context, ViewGroup parent, boolean dark, int accent) {
            super(context);
            this.parentRef = new WeakReference<>(parent);
            this.density = context.getResources().getDisplayMetrics().density;
            this.touchSlop = Math.max(8, ViewConfiguration.get(context).getScaledTouchSlop());

            setClipChildren(false);
            setClipToPadding(false);

            expandedBody = new LinearLayout(context);
            expandedBody.setOrientation(LinearLayout.VERTICAL);
            expandedBody.setGravity(Gravity.CENTER_HORIZONTAL);
            int padH = ZaloUi.px(context, 3);
            int padV = ZaloUi.px(context, 5);
            expandedBody.setPadding(padH, padV, padH, padV);
            expandedBg = new FocusCapsuleDrawable(dark, accent, density, false);
            expandedBody.setBackground(expandedBg);
            expandedBody.setElevation(ZaloUi.px(context, 7));
            applyGlassShadowTint(expandedBody, dark, accent);
            addView(expandedBody, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.CENTER_VERTICAL));

            tuckHandle = new FocusVectorButton(context, FocusVectorButton.GLYPH_EXPAND_CHEVRON, dark, accent);
            handleBg = new FocusCapsuleDrawable(dark, accent, density, true);
            tuckHandle.setBackground(handleBg);
            tuckHandle.setElevation(ZaloUi.px(context, 5));
            applyGlassShadowTint(tuckHandle, dark, accent);
            boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_FOCUS_READER, context);
            tuckHandle.setContentDescription(vi ? "M\u1edf thanh \u0111\u1ecdc t\u1eadp trung" : "Expand focus reader");
            tuckHandle.setVisibility(View.GONE);
            tuckHandle.setOnClickListener(v -> {
                hapticTick(v);
                setTucked(false, true);
            });
            addView(tuckHandle, new FrameLayout.LayoutParams(
                ZaloUi.px(context, 20), ZaloUi.px(context, 44), Gravity.END | Gravity.CENTER_VERTICAL));
        }

        void populate(FocusVectorButton top, View divTop, FocusVectorButton focus, View divBot, FocusVectorButton bot) {
            int btnW = ZaloUi.px(getContext(), 32);
            int jumpH = ZaloUi.px(getContext(), 30);
            int focusH = ZaloUi.px(getContext(), 34);
            expandedBody.addView(top, new LinearLayout.LayoutParams(btnW, jumpH));
            expandedBody.addView(divTop);
            expandedBody.addView(focus, new LinearLayout.LayoutParams(btnW, focusH));
            expandedBody.addView(divBot);
            expandedBody.addView(bot, new LinearLayout.LayoutParams(btnW, jumpH));
        }

        void updateTheme(boolean dark, int accent) {
            expandedBg.update(dark, accent);
            handleBg.update(dark, accent);
            tuckHandle.updateTheme(dark, accent, false);
            applyGlassShadowTint(expandedBody, dark, accent);
            applyGlassShadowTint(tuckHandle, dark, accent);
        }

        void clampToParentBounds() {
            ViewGroup parent = parentRef.get();
            ViewGroup.LayoutParams lp = getLayoutParams();
            if (parent == null || !(lp instanceof ViewGroup.MarginLayoutParams)) return;
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            int clamped = clampBottomMarginPx(
                mlp.bottomMargin,
                parent.getHeight(),
                Math.max(getHeight(), ZaloUi.px(getContext(), 108)),
                ZaloUi.px(getContext(), MIN_BOTTOM_MARGIN_DP),
                ZaloUi.px(getContext(), MIN_TOP_MARGIN_DP));
            if (mlp.bottomMargin != clamped) {
                mlp.bottomMargin = clamped;
                setLayoutParams(mlp);
            }
        }

        private void setTucked(boolean nextTucked, boolean animate) {
            if (tucked == nextTucked) return;
            tucked = nextTucked;
            ViewGroup.LayoutParams lp = getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                mlp.setMarginEnd(tucked ? 0 : ZaloUi.px(getContext(), EDGE_MARGIN_DP));
                setLayoutParams(mlp);
            }
            if (tucked) {
                expandedBody.setVisibility(View.GONE);
                tuckHandle.setVisibility(View.VISIBLE);
                if (animate && animatorsEnabled()) {
                    tuckHandle.setAlpha(0f);
                    tuckHandle.setTranslationX(ZaloUi.px(getContext(), 12));
                    tuckHandle.animate().alpha(1f).translationX(0f)
                        .setDuration(190L).setInterpolator(AuroraMotion.SPRING_EXPRESSIVE).start();
                }
            } else {
                tuckHandle.setVisibility(View.GONE);
                expandedBody.setVisibility(View.VISIBLE);
                if (animate && animatorsEnabled()) {
                    expandedBody.setAlpha(0f);
                    expandedBody.setScaleX(0.86f);
                    expandedBody.setScaleY(0.86f);
                    expandedBody.setTranslationX(ZaloUi.px(getContext(), 14));
                    expandedBody.animate().alpha(1f).scaleX(1f).scaleY(1f).translationX(0f)
                        .setDuration(220L).setInterpolator(AuroraMotion.SPRING_EXPRESSIVE).start();
                }
            }
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            if (ev == null) return false;
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    tracking = true;
                    draggingVertical = false;
                    downRawX = ev.getRawX();
                    downRawY = ev.getRawY();
                    ViewGroup.LayoutParams lp = getLayoutParams();
                    startBottomMargin = (lp instanceof ViewGroup.MarginLayoutParams)
                        ? ((ViewGroup.MarginLayoutParams) lp).bottomMargin : 0;
                    return false;
                case MotionEvent.ACTION_MOVE: {
                    if (!tracking) return false;
                    float dx = ev.getRawX() - downRawX;
                    float dy = ev.getRawY() - downRawY;
                    float absDx = Math.abs(dx);
                    float absDy = Math.abs(dy);
                    if (absDy > touchSlop && absDy >= absDx) {
                        draggingVertical = true;
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                        return true;
                    }
                    if (!tucked && dx > 24f * density && dx > absDy * 1.3f) {
                        hapticTick(this);
                        setTucked(true, true);
                        tracking = false;
                        return true;
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    tracking = false;
                    draggingVertical = false;
                    return false;
                default:
                    return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (ev == null) return false;
            if (!draggingVertical) return super.onTouchEvent(ev);
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_MOVE: {
                    float dy = ev.getRawY() - downRawY;
                    int desiredBottom = startBottomMargin - Math.round(dy);
                    ViewGroup parent = parentRef.get();
                    int parentH = parent != null ? parent.getHeight() : 0;
                    int clamped = clampBottomMarginPx(
                        desiredBottom, parentH, Math.max(getHeight(), ZaloUi.px(getContext(), 108)),
                        ZaloUi.px(getContext(), MIN_BOTTOM_MARGIN_DP),
                        ZaloUi.px(getContext(), MIN_TOP_MARGIN_DP));
                    ViewGroup.LayoutParams lp = getLayoutParams();
                    if (lp instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                        if (mlp.bottomMargin != clamped) {
                            mlp.bottomMargin = clamped;
                            setLayoutParams(mlp);
                        }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    draggingVertical = false;
                    tracking = false;
                    ViewGroup.LayoutParams lp = getLayoutParams();
                    if (lp instanceof ViewGroup.MarginLayoutParams) {
                        int finalMarginDp = Math.round(((ViewGroup.MarginLayoutParams) lp).bottomMargin / Math.max(0.5f, density));
                        int offsetDp = finalMarginDp - DEFAULT_BOTTOM_MARGIN_DP;
                        ZaxorPrefs.of(getContext()).edit()
                            .putInt(ZaxorPrefs.CHAT_FOCUS_OFFSET_Y_DP, offsetDp).apply();
                    }
                    return true;
                }
                default:
                    return true;
            }
        }

        private static void applyGlassShadowTint(View v, boolean dark, int accent) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                int rgb = accent & 0x00FFFFFF;
                v.setOutlineAmbientShadowColor(dark ? 0x66000000 : (0x2E000000 | rgb));
                v.setOutlineSpotShadowColor(dark ? 0x90000000 : (0x4A000000 | rgb));
            }
        }
    }

    // ==================== Multi-Layer Blue-Tinted Liquid Glass Drawable ====================

    private static final class FocusCapsuleDrawable extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF fillRect = new RectF();
        private final RectF strokeRect = new RectF();
        private final Path shapePath = new Path();
        private final Path strokePath = new Path();
        private final float density;
        private final boolean edgeHandle;
        private boolean dark;
        private int accent;

        FocusCapsuleDrawable(boolean dark, int accent, float density, boolean edgeHandle) {
            this.dark = dark;
            this.accent = accent;
            this.density = density;
            this.edgeHandle = edgeHandle;
            fillPaint.setStyle(Paint.Style.FILL);
            sheenPaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(Math.max(1f, 1.0f * density));
            applyColors();
        }

        void update(boolean nextDark, int nextAccent) {
            if (dark == nextDark && accent == nextAccent) return;
            dark = nextDark;
            accent = nextAccent;
            applyColors();
            rebuildShaders(getBounds());
            invalidateSelf();
        }

        private void applyColors() {
            int[] palette = resolveCapsulePalette(dark, accent);
            fillPaint.setColor(palette[0]);
            borderPaint.setColor(palette[1]);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            rebuildShaders(bounds);
        }

        private void rebuildShaders(Rect bounds) {
            if (bounds == null || bounds.isEmpty()) return;
            fillRect.set(bounds);
            float halfStroke = borderPaint.getStrokeWidth() * 0.5f;
            strokeRect.set(
                bounds.left + halfStroke,
                bounds.top + halfStroke,
                bounds.right - (edgeHandle ? 0f : halfStroke),
                bounds.bottom - halfStroke);

            float r = edgeHandle ? Math.min(14f * density, bounds.height() * 0.45f) : Math.min(bounds.width(), bounds.height()) * 0.5f;
            float sr = Math.max(0f, r - halfStroke);
            shapePath.reset();
            strokePath.reset();
            if (edgeHandle) {
                float[] outerRadii = new float[] { r, r, 0f, 0f, 0f, 0f, r, r };
                float[] innerRadii = new float[] { sr, sr, 0f, 0f, 0f, 0f, sr, sr };
                shapePath.addRoundRect(fillRect, outerRadii, Path.Direction.CW);
                strokePath.addRoundRect(strokeRect, innerRadii, Path.Direction.CW);
            } else {
                shapePath.addRoundRect(fillRect, r, r, Path.Direction.CW);
                strokePath.addRoundRect(strokeRect, sr, sr, Path.Direction.CW);
            }

            int rgb = accent & 0x00FFFFFF;
            sheenPaint.setShader(new LinearGradient(
                bounds.left, bounds.top, bounds.left, bounds.bottom,
                dark ? new int[] { 0x26FFFFFF, 0x00FFFFFF, 0x1E000000 | rgb }
                     : new int[] { 0x80FFFFFF, 0x00FFFFFF, 0x1A000000 | rgb },
                new float[] { 0f, 0.48f, 1f },
                Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas canvas) {
            if (fillRect.isEmpty()) return;
            canvas.drawPath(shapePath, fillPaint);
            canvas.drawPath(shapePath, sheenPaint);
            canvas.drawPath(strokePath, borderPaint);
        }

        @Override public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            sheenPaint.setAlpha(alpha);
            borderPaint.setAlpha(alpha);
            invalidateSelf();
        }
        @Override public void setColorFilter(ColorFilter cf) {
            fillPaint.setColorFilter(cf);
            invalidateSelf();
        }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ==================== Crisp Programmatic Vector Icon Button ====================

    private static final class FocusVectorButton extends View {
        static final int GLYPH_JUMP_TOP = 1;
        static final int GLYPH_FOCUS_BOOK = 2;
        static final int GLYPH_FOCUS_CLOSE = 3;
        static final int GLYPH_JUMP_BOTTOM = 4;
        static final int GLYPH_EXPAND_CHEVRON = 5;

        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path iconPath = new Path();
        private final float density;

        private int glyph;
        private boolean dark;
        private int accent;
        private boolean active;
        private LinearGradient cachedActiveGradient;
        private int cachedGradW;
        private int cachedGradH;
        private int cachedGradAccent;

        FocusVectorButton(Context context, int glyph, boolean dark, int accent) {
            super(context);
            this.glyph = glyph;
            this.dark = dark;
            this.accent = accent;
            this.density = context.getResources().getDisplayMetrics().density;
            setClickable(true);
            setFocusable(true);

            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            strokePaint.setStrokeWidth(Math.max(1.8f, 1.85f * density));

            fillPaint.setStyle(Paint.Style.FILL);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(Math.max(1f, 0.9f * density));
        }

        void setGlyph(int nextGlyph) {
            if (glyph != nextGlyph) {
                glyph = nextGlyph;
                invalidate();
            }
        }

        void updateTheme(boolean nextDark, int nextAccent, boolean nextActive) {
            if (dark == nextDark && accent == nextAccent && active == nextActive) return;
            dark = nextDark;
            accent = nextAccent;
            active = nextActive;
            invalidate();
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            boolean pressed = isPressed();
            float targetScale = pressed ? 0.86f : 1f;
            if (animatorsEnabled()) {
                animate().cancel();
                animate().scaleX(targetScale).scaleY(targetScale)
                    .setDuration(pressed ? 85L : 185L)
                    .setInterpolator(pressed ? null : AuroraMotion.SPRING_EXPRESSIVE)
                    .start();
            } else {
                setScaleX(targetScale);
                setScaleY(targetScale);
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float cx = w * 0.5f;
            float cy = h * 0.5f;
            int[] palette = resolveCapsulePalette(dark, accent);
            int rgb = accent & 0x00FFFFFF;

            boolean isCenterMedallion = glyph == GLYPH_FOCUS_BOOK || glyph == GLYPH_FOCUS_CLOSE;
            if (isCenterMedallion) {
                float r = Math.min(w, h) * 0.44f;
                if (active) {
                    if (cachedActiveGradient == null || cachedGradW != w || cachedGradH != h || cachedGradAccent != accent) {
                        cachedActiveGradient = new LinearGradient(
                            cx, cy - r, cx, cy + r,
                            0xFF000000 | brighten(rgb, 0.16f),
                            0xFF000000 | rgb,
                            Shader.TileMode.CLAMP);
                        cachedGradW = w;
                        cachedGradH = h;
                        cachedGradAccent = accent;
                    }
                    fillPaint.setShader(cachedActiveGradient);
                    canvas.drawCircle(cx, cy, r, fillPaint);
                    fillPaint.setShader(null);
                    ringPaint.setColor(0x55FFFFFF);
                    canvas.drawCircle(cx, cy, r - ringPaint.getStrokeWidth() * 0.5f, ringPaint);
                } else {
                    fillPaint.setShader(null);
                    fillPaint.setColor(isPressed() ? ((dark ? 0x52 : 0x2E) << 24 | rgb) : palette[3]);
                    canvas.drawCircle(cx, cy, r, fillPaint);
                    ringPaint.setColor(palette[4]);
                    canvas.drawCircle(cx, cy, r - ringPaint.getStrokeWidth() * 0.5f, ringPaint);
                }
            } else if (isPressed() && glyph != GLYPH_EXPAND_CHEVRON) {
                fillPaint.setShader(null);
                fillPaint.setColor((dark ? 0x36 : 0x1E) << 24 | rgb);
                canvas.drawCircle(cx, cy, Math.min(w, h) * 0.42f, fillPaint);
            }

            strokePaint.setColor(active ? Color.WHITE : palette[2]);
            iconPath.reset();

            switch (glyph) {
                case GLYPH_JUMP_TOP: {
                    float s = 5.4f * density;
                    // Sleek top cap bar + crisp upward chevron
                    iconPath.moveTo(cx - s * 0.78f, cy - s * 0.68f);
                    iconPath.lineTo(cx + s * 0.78f, cy - s * 0.68f);
                    iconPath.moveTo(cx - s, cy + s * 0.48f);
                    iconPath.lineTo(cx, cy - s * 0.22f);
                    iconPath.lineTo(cx + s, cy + s * 0.48f);
                    canvas.drawPath(iconPath, strokePaint);
                    break;
                }
                case GLYPH_JUMP_BOTTOM: {
                    float s = 5.4f * density;
                    // Symmetrical crisp downward chevron + bottom cap bar
                    iconPath.moveTo(cx - s, cy - s * 0.48f);
                    iconPath.lineTo(cx, cy + s * 0.22f);
                    iconPath.lineTo(cx + s, cy - s * 0.48f);
                    iconPath.moveTo(cx - s * 0.78f, cy + s * 0.68f);
                    iconPath.lineTo(cx + s * 0.78f, cy + s * 0.68f);
                    canvas.drawPath(iconPath, strokePaint);
                    break;
                }
                case GLYPH_FOCUS_BOOK: {
                    // Minimalist crisp twin-page open book vector (zero emoji)
                    float hw = 6.6f * density;
                    float hh = 4.9f * density;
                    // Left page
                    iconPath.moveTo(cx, cy - hh * 0.72f);
                    iconPath.quadTo(cx - hw * 0.45f, cy - hh * 1.05f, cx - hw, cy - hh * 0.85f);
                    iconPath.lineTo(cx - hw, cy + hh * 0.85f);
                    iconPath.quadTo(cx - hw * 0.45f, cy + hh * 0.68f, cx, cy + hh * 0.96f);
                    // Right page
                    iconPath.moveTo(cx, cy - hh * 0.72f);
                    iconPath.quadTo(cx + hw * 0.45f, cy - hh * 1.05f, cx + hw, cy - hh * 0.85f);
                    iconPath.lineTo(cx + hw, cy + hh * 0.85f);
                    iconPath.quadTo(cx + hw * 0.45f, cy + hh * 0.68f, cx, cy + hh * 0.96f);
                    // Center spine
                    iconPath.moveTo(cx, cy - hh * 0.68f);
                    iconPath.lineTo(cx, cy + hh * 0.92f);
                    strokePaint.setStrokeWidth(Math.max(1.6f, 1.55f * density));
                    canvas.drawPath(iconPath, strokePaint);
                    strokePaint.setStrokeWidth(Math.max(1.8f, 1.85f * density));
                    break;
                }
                case GLYPH_FOCUS_CLOSE: {
                    float s = 4.6f * density;
                    iconPath.moveTo(cx - s, cy - s);
                    iconPath.lineTo(cx + s, cy + s);
                    iconPath.moveTo(cx + s, cy - s);
                    iconPath.lineTo(cx - s, cy + s);
                    canvas.drawPath(iconPath, strokePaint);
                    break;
                }
                case GLYPH_EXPAND_CHEVRON: {
                    float s = 4.2f * density;
                    iconPath.moveTo(cx + s * 0.4f, cy - s);
                    iconPath.lineTo(cx - s * 0.55f, cy);
                    iconPath.lineTo(cx + s * 0.4f, cy + s);
                    canvas.drawPath(iconPath, strokePaint);
                    break;
                }
                default:
                    break;
            }
        }

        private static int brighten(int rgb, float fraction) {
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            r = Math.min(255, Math.round(r + (255 - r) * fraction));
            g = Math.min(255, Math.round(g + (255 - g) * fraction));
            b = Math.min(255, Math.round(b + (255 - b) * fraction));
            return (r << 16) | (g << 8) | b;
        }
    }
}
