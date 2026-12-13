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
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Anti-snooping privacy blur ("Message Shield") for Zalo's Messages list and active Chat view,
 * backed by GPU {@code RenderEffect} on Android 12+ (API 31+) via reflection (AnimalSniffer API 26 safe)
 * and a clean frosted scrim fallback on API 26–30, plus a synced 1-tap floating toggle button.
 */
public final class MessageShield {
    private MessageShield() { }

    private static final String TAG = "MessageShield";
    private static final String FAB_TAG = "zaxor-message-shield-fab";
    private static final String VEIL_TAG = "zaxor-message-shield-veil";
    static final String CHAT_HEADER_TAG = "zaxor_chat_shield_toggle";
    private static final String CHAT_ACTION_BUTTON_CLASS = "com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton";
    private static final int SHIELD_ACTIVE_TINT = 0xFF00B8FF;
    public static final String FAB_CONTENT_DESC = "Zaxor Message Shield";
    private static final float BLUR_RADIUS_DP = 14f;
    public static final int BLUR_LIGHT_DP = 8;
    public static final int BLUR_MEDIUM_DP = 14;
    public static final int BLUR_STRONG_DP = 22;

    public static final int SCOPE_INBOX = 1;
    public static final int SCOPE_CHAT = 2;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, ShieldHost> HOSTS = new WeakHashMap<>();
    private static volatile boolean shieldActive = true;
    private static volatile boolean resumeTrackerRegistered;
    private static int startedActivityCount;
    private static boolean wentToBackground;

    private static volatile boolean renderEffectProbed;
    private static volatile Method createBlurEffectMethod;
    private static volatile Method setRenderEffectMethod;

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD, false);
    }

    public static boolean isInboxShieldEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_INBOX, true);
    }

    public static boolean isChatShieldEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_CHAT, true);
    }

    public static boolean isFabEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_FAB, true);
    }

    public static boolean isChatHeaderToggleEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_CHAT_HEADER, true);
    }

    public static int normalizeBlurDp(int dp) {
        if (dp <= 10) return BLUR_LIGHT_DP;
        if (dp >= 18) return BLUR_STRONG_DP;
        return BLUR_MEDIUM_DP;
    }

    public static int blurRadiusDp(Context context) {
        if (context == null) return BLUR_MEDIUM_DP;
        return normalizeBlurDp(ZaxorPrefs.integer(context, ZaxorPrefs.MESSAGE_SHIELD_BLUR_DP, BLUR_MEDIUM_DP));
    }

    public static boolean isAutoBlurOnResumeEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_AUTO_RESUME, false);
    }

    private static void ensureResumeTracker(Context context) {
        if (resumeTrackerRegistered || context == null) return;
        android.app.Application app = context instanceof android.app.Application
            ? (android.app.Application) context
            : (context.getApplicationContext() instanceof android.app.Application
                ? (android.app.Application) context.getApplicationContext()
                : null);
        if (app == null) return;
        synchronized (MessageShield.class) {
            if (resumeTrackerRegistered) return;
            resumeTrackerRegistered = true;
            // When lazily attached from an already-running Activity/View, seed count=1 so opening a
            // second Activity does not look like a cold background-to-foreground resume.
            if (!(context instanceof android.app.Application) && startedActivityCount == 0) {
                startedActivityCount = 1;
            }
            app.registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) { }
                @Override public void onActivityStarted(android.app.Activity a) {
                    if (recordActivityStarted() && isEnabled(a) && isAutoBlurOnResumeEnabled(a)) {
                        setActive(true);
                    }
                }
                @Override public void onActivityResumed(android.app.Activity a) { }
                @Override public void onActivityPaused(android.app.Activity a) { }
                @Override public void onActivityStopped(android.app.Activity a) {
                    recordActivityStopped(a.isChangingConfigurations());
                }
                @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) { }
                @Override public void onActivityDestroyed(android.app.Activity a) { }
            });
        }
    }

    /** Pure lifecycle state step: returns true iff the app just returned from genuine background. */
    public static synchronized boolean recordActivityStarted() {
        startedActivityCount++;
        if (wentToBackground) {
            wentToBackground = false;
            return true;
        }
        return false;
    }

    /** Pure lifecycle state step: decrements count even across configuration changes (rotations). */
    public static synchronized void recordActivityStopped(boolean changingConfigurations) {
        startedActivityCount = Math.max(0, startedActivityCount - 1);
        if (changingConfigurations) return;
        if (startedActivityCount == 0) {
            wentToBackground = true;
        }
    }

    /** Resets resume lifecycle counters (for unit tests). */
    public static synchronized void resetLifecycleForTest(int initialStartedCount) {
        startedActivityCount = Math.max(0, initialStartedCount);
        wentToBackground = false;
    }

    public static boolean isShieldActive() {
        return shieldActive;
    }

    /** Pure decision helper for unit tests. */
    public static boolean shouldBlurScope(boolean masterEnabled, boolean scopeEnabled, boolean active) {
        return masterEnabled && scopeEnabled && active;
    }

    /** Pure decision helper for chat title-bar quick eye button visibility (Issue #110). */
    public static boolean shouldShowChatHeaderToggle(boolean masterEnabled, boolean chatScopeEnabled, boolean headerPref) {
        return masterEnabled && chatScopeEnabled && headerPref;
    }

    /**
     * Pure decision helper for floating bottom-right shield pill visibility: automatically suppresses
     * the floating pill inside Chat when the native chat title-bar eye button is mounted so users do
     * not see duplicate controls, while preserving the Inbox pill and Chat fallback.
     */
    public static boolean shouldShowFloatingFab(
            boolean masterEnabled, boolean scopeEnabled, boolean fabPref, int scope, boolean chatHeaderMounted) {
        if (!masterEnabled || !scopeEnabled || !fabPref) return false;
        return scope != SCOPE_CHAT || !chatHeaderMounted;
    }

    /** Toggles the live shield state and syncs every attached Inbox and Chat view immediately. */
    public static void toggleActive() {
        shieldActive = !shieldActive;
        ZaxorLog.i(Patch.MESSAGE_SHIELD, TAG, "shield toggled active=" + shieldActive);
        refreshAll();
    }

    public static void setActive(boolean active) {
        shieldActive = active;
        refreshAll();
    }

    /** Called by Settings toggles to apply or remove blur immediately without restarting Zalo. */
    public static void refreshAll() {
        List<ShieldHost> snapshot;
        synchronized (LOCK) {
            pruneClearedLocked();
            snapshot = new ArrayList<>(HOSTS.values());
        }
        if (snapshot.isEmpty()) return;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            for (ShieldHost host : snapshot) {
                applyHost(host);
            }
            return;
        }
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            for (ShieldHost host : snapshot) {
                applyHost(host);
            }
        });
    }

    /** Hooked before return of {@code MessagesView.o5(...)}. */
    public static void attachInbox(View root) {
        attach(root, SCOPE_INBOX);
    }

    /** Hooked after {@code super.I5} in {@code ChatView.I5(View, Bundle)}. */
    public static void attachChat(View root) {
        attach(root, SCOPE_CHAT);
    }

    private static void attach(View root, int scope) {
        if (root == null) return;
        try {
            // Mount synchronously on the main thread when the hierarchy is ready so the Chat header
            // eye toggle is present on Frame 0 instead of popping in 1 frame late (Issue #115).
            if (Looper.myLooper() == Looper.getMainLooper()) {
                attachOnMain(root, scope);
                if (scope == SCOPE_CHAT) {
                    ShieldHost host;
                    synchronized (LOCK) {
                        host = HOSTS.get(root);
                    }
                    if (host != null && host.headerButton() != null) {
                        return;
                    }
                } else {
                    synchronized (LOCK) {
                        if (HOSTS.containsKey(root)) return;
                    }
                }
            }
            root.post(() -> attachOnMain(root, scope));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "attach post failed", failure);
        }
    }

    private static void attachOnMain(View root, int scope) {
        try {
            Context context = root.getContext();
            if (context == null) return;
            View target = findTargetView(root, context, scope);
            if (target == null) return;

            ShieldHost existing;
            synchronized (LOCK) {
                pruneClearedLocked();
                existing = HOSTS.get(root);
            }
            if (existing != null && existing.target() == target) {
                applyHost(existing);
                return;
            }

            ShieldHost host = new ShieldHost(root, target, scope);
            View.OnAttachStateChangeListener detachListener = new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    synchronized (LOCK) {
                        HOSTS.put(v, host);
                    }
                    applyHost(host);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    synchronized (LOCK) {
                        HOSTS.remove(v);
                    }
                }
            };
            root.addOnAttachStateChangeListener(detachListener);
            synchronized (LOCK) {
                HOSTS.put(root, host);
            }
            applyHost(host);
            ZaxorLog.i(Patch.MESSAGE_SHIELD, TAG, "attached scope=" + (scope == SCOPE_INBOX ? "inbox" : "chat")
                + " renderEffect=" + supportsRenderEffect());
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "attachOnMain failed", failure);
        }
    }

    private static void applyHost(ShieldHost host) {
        try {
            View root = host.root();
            View target = host.target();
            if (root == null || target == null) return;
            Context context = root.getContext();
            if (context == null) return;
            ensureResumeTracker(context);
            boolean master = isEnabled(context);
            boolean scopeEnabled = host.scope == SCOPE_INBOX
                ? ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_INBOX, true)
                : ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_CHAT, true);
            boolean blur = shouldBlurScope(master, scopeEnabled, shieldActive);
            boolean chatHeaderMounted = false;
            if (host.scope == SCOPE_CHAT) {
                boolean wantHeader = shouldShowChatHeaderToggle(master, scopeEnabled,
                    ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_CHAT_HEADER, true));
                chatHeaderMounted = syncChatHeaderToggle(host, root, context, wantHeader);
            }
            boolean showFab = shouldShowFloatingFab(master, scopeEnabled,
                ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_FAB, true), host.scope, chatHeaderMounted);

            // Lazily allocate overlay views only once Message Shield is actually enabled, avoiding
            // unnecessary view hierarchy overhead while opt-in Message Shield stays OFF.
            if (master && (showFab || !supportsRenderEffect())) {
                ensureOverlays(host, root, target, context);
            }

            View veil = host.veil();
            if (supportsRenderEffect()) {
                applyRenderEffectBlur(target, blur ? ZaloUi.px(context, blurRadiusDp(context)) : 0f);
                if (veil != null) veil.setVisibility(View.GONE);
            } else if (veil != null) {
                veil.setVisibility(blur ? View.VISIBLE : View.GONE);
            }

            TextView fab = host.fab();
            if (fab != null) {
                fab.setVisibility(showFab ? View.VISIBLE : View.GONE);
                if (showFab) {
                    styleFab(fab, context, ZaloUi.isDarkMode(context, root), shieldActive);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "applyHost failed", failure);
        }
    }

    private static void ensureOverlays(ShieldHost host, View root, View target, Context context) {
        TextView fab = host.fab();
        View veil = host.veil();
        boolean needVeil = !supportsRenderEffect();
        if (fab != null && (!needVeil || veil != null)) return;

        ViewGroup overlayParent = findOverlayParent(root, target);
        if (overlayParent == null) return;
        boolean darkMode = ZaloUi.isDarkMode(context, root);
        if (fab == null) {
            View oldFab = overlayParent.findViewWithTag(FAB_TAG);
            if (oldFab instanceof TextView) {
                fab = (TextView) oldFab;
            } else {
                fab = buildFab(context, darkMode, host.scope);
                overlayParent.addView(fab, buildFabParams(context, overlayParent, host.scope));
            }
            host.setFab(fab);
        }
        if (needVeil && veil == null) {
            View oldVeil = overlayParent.findViewWithTag(VEIL_TAG);
            if (oldVeil != null) {
                veil = oldVeil;
            } else {
                veil = buildVeil(context, darkMode);
                int insertIdx = overlayParent.indexOfChild(fab);
                overlayParent.addView(veil, Math.max(0, insertIdx), new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            host.setVeil(veil);
        }
    }

    private static void pruneClearedLocked() {
        Iterator<Map.Entry<View, ShieldHost>> it = HOSTS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<View, ShieldHost> entry = it.next();
            ShieldHost h = entry.getValue();
            if (entry.getKey() == null || h == null || h.root() == null || h.target() == null) {
                it.remove();
            }
        }
    }

    private static View findTargetView(View root, Context context, int scope) {
        String pkg = context.getPackageName();
        String[] candidateIds = scope == SCOPE_INBOX
            ? new String[] { "recycler_view_msgList", "messageslist" }
            : new String[] { "chatlinelist", "chat_list_view" };
        for (String name : candidateIds) {
            int id = context.getResources().getIdentifier(name, "id", pkg);
            if (id == 0 && !"com.zing.zalo".equals(pkg)) {
                id = context.getResources().getIdentifier(name, "id", "com.zing.zalo");
            }
            if (id != 0) {
                View found = root.findViewById(id);
                if (found != null) return found;
            }
        }
        return findFirstScrollList(root);
    }

    private static View findFirstScrollList(View view) {
        if (view == null) return null;
        String cls = view.getClass().getName();
        if (cls.contains("RecyclerView") || cls.contains("ListView")) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findFirstScrollList(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static ViewGroup findOverlayParent(View root, View target) {
        View cur = target;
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
        return null;
    }

    private static TextView buildFab(Context context, boolean darkMode, int scope) {
        TextView fab = ZaloUi.text(context, "", darkMode);
        fab.setTag(FAB_TAG);
        fab.setContentDescription(FAB_CONTENT_DESC);
        fab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        fab.setTypeface(Typeface.DEFAULT_BOLD);
        fab.setGravity(Gravity.CENTER);
        fab.setSingleLine(true);
        fab.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 7),
            ZaloUi.px(context, 12), ZaloUi.px(context, 7));
        fab.setElevation(ZaloUi.px(context, 6));
        fab.setClickable(true);
        fab.setFocusable(true);
        fab.setOnClickListener(v -> toggleActive());
        styleFab(fab, context, darkMode, shieldActive);
        return fab;
    }

    private static void styleFab(TextView fab, Context context, boolean darkMode, boolean active) {
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.MESSAGE_SHIELD, context);
        String label = active
            ? (vietnamese ? "\uD83D\uDEE1 Đang che" : "\uD83D\uDEE1 Shielded")
            : (vietnamese ? "\uD83D\uDC41 Đang mở" : "\uD83D\uDC41 Visible");
        fab.setText(label);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 18));
        if (active) {
            bg.setColor(ZaloUi.accentColor(darkMode));
            fab.setTextColor(ZaloUi.onAccentColor(darkMode));
        } else {
            bg.setColor(darkMode ? 0xE6252A32 : 0xE6FFFFFF);
            bg.setStroke(Math.max(1, ZaloUi.px(context, 1)), ZaloUi.divider(context, darkMode));
            fab.setTextColor(ZaloUi.primaryText(context, darkMode));
        }
        fab.setBackground(bg);
    }

    private static ViewGroup.LayoutParams buildFabParams(Context context, ViewGroup parent, int scope) {
        int marginEnd = ZaloUi.px(context, 14);
        int marginBottom = ZaloUi.px(context, scope == SCOPE_INBOX ? 92 : 76);
        if (parent instanceof FrameLayout) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.END | Gravity.BOTTOM;
            lp.setMarginEnd(marginEnd);
            lp.bottomMargin = marginBottom;
            return lp;
        }
        if (parent instanceof RelativeLayout) {
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.addRule(RelativeLayout.ALIGN_PARENT_END);
            lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            lp.setMarginEnd(marginEnd);
            lp.bottomMargin = marginBottom;
            return lp;
        }
        return new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static View buildVeil(Context context, boolean darkMode) {
        View veil = new View(context);
        veil.setTag(VEIL_TAG);
        veil.setBackgroundColor(darkMode ? 0xD9121418 : 0xD9F2F4F8);
        veil.setClickable(false);
        veil.setFocusable(false);
        veil.setVisibility(View.GONE);
        return veil;
    }

    private static boolean supportsRenderEffect() {
        if (Build.VERSION.SDK_INT < 31) return false;
        if (!renderEffectProbed) {
            synchronized (LOCK) {
                if (!renderEffectProbed) {
                    Method createBlur = null;
                    Method setEffect = null;
                    try {
                        Class<?> effectCls = Class.forName("android.graphics.RenderEffect");
                        createBlur = effectCls.getMethod("createBlurEffect",
                            float.class, float.class, Shader.TileMode.class);
                        setEffect = View.class.getMethod("setRenderEffect", effectCls);
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "RenderEffect unavailable", failure);
                    }
                    createBlurEffectMethod = createBlur;
                    setRenderEffectMethod = setEffect;
                    // Publish probed flag strictly AFTER assigning both method handles.
                    renderEffectProbed = true;
                }
            }
        }
        return createBlurEffectMethod != null && setRenderEffectMethod != null;
    }

    private static void applyRenderEffectBlur(View view, float radiusPx) {
        if (view == null || setRenderEffectMethod == null || createBlurEffectMethod == null) return;
        try {
            Object effect = radiusPx > 0.5f
                ? createBlurEffectMethod.invoke(null, radiusPx, radiusPx, Shader.TileMode.CLAMP)
                : null;
            setRenderEffectMethod.invoke(view, effect);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "setRenderEffect failed", failure);
        }
    }

    /**
     * Synchronously ensures the Chat title-bar eye toggle is present (or removed) inside the
     * given action-bar container immediately after Zalo's {@code ChatView} drawer/action-bar
     * refresh runs. Keeps an already-mounted button in place with zero remove/add churn so the
     * header never flickers, while immediately restoring the button whenever Zalo rebuilds the
     * action bar in 1:1 or group chats (Issue #115).
     */
    public static void ensureChatHeaderSynced(ViewGroup container) {
        if (container == null) return;
        try {
            Context context = container.getContext();
            if (context == null) return;
            boolean master = isEnabled(context);
            boolean chatScope = ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_CHAT, true);
            boolean wantHeader = shouldShowChatHeaderToggle(master, chatScope,
                ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_CHAT_HEADER, true));
            View existing = findDirectChildByTag(container, CHAT_HEADER_TAG);
            if (!wantHeader) {
                if (existing != null) {
                    container.removeView(existing);
                }
                syncMatchingChatHosts(container, null, false);
                return;
            }
            View button = existing;
            boolean newlyMounted = false;
            if (button == null) {
                button = createChatHeaderButton(context);
                if (button == null) return;
                bindChatHeaderButton(button, context);
                int insertAt = resolveChatHeaderInsertIndex(container);
                container.addView(button, insertAt);
                newlyMounted = true;
            } else if (!Boolean.valueOf(shieldActive).equals(button.getTag(HEADER_STATE_TAG_KEY))) {
                bindChatHeaderButton(button, context);
            }
            if (newlyMounted) {
                syncMatchingChatHosts(container, button, true);
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "ensureChatHeaderSynced failed", failure);
        }
    }

    private static final int HEADER_STATE_TAG_KEY = 0x5A584D53;

    private static View findDirectChildByTag(ViewGroup container, Object tag) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (tag.equals(child.getTag())) return child;
        }
        return null;
    }

    private static void syncMatchingChatHosts(ViewGroup container, View button, boolean mounted) {
        List<ShieldHost> snapshot;
        synchronized (LOCK) {
            pruneClearedLocked();
            snapshot = new ArrayList<>(HOSTS.values());
        }
        for (ShieldHost host : snapshot) {
            if (host.scope != SCOPE_CHAT) continue;
            View root = host.root();
            if (root == null || !isDescendantOf(container, root)) continue;
            host.setHeaderButton(mounted ? button : null);
            TextView fab = host.fab();
            if (fab != null && mounted) {
                fab.setVisibility(View.GONE);
            }
        }
    }

    private static boolean isDescendantOf(View view, View ancestor) {
        for (View cur = view; cur != null; ) {
            if (cur == ancestor) return true;
            android.view.ViewParent parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    private static void bindChatHeaderButton(View button, Context context) {
        updateChatHeaderButtonVisual(button, context, shieldActive);
        button.setTag(HEADER_STATE_TAG_KEY, shieldActive);
        button.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            toggleActive();
            Context ctx = v.getContext();
            if (ctx != null) {
                boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_SHIELD, ctx);
                Toast.makeText(ctx,
                    shieldActive
                        ? (vi ? "\uD83D\uDEE1 Đã BẬT che mờ tin nhắn" : "\uD83D\uDEE1 Message blur shield: ON")
                        : (vi ? "\uD83D\uDC41 Đã HIỆN nội dung tin nhắn" : "\uD83D\uDC41 Message blur shield: OFF"),
                    Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static boolean syncChatHeaderToggle(ShieldHost host, View root, Context context, boolean wantHeader) {
        try {
            View existing = host.headerButton();
            if (existing == null && root != null) {
                existing = root.findViewWithTag(CHAT_HEADER_TAG);
            }
            if (!wantHeader) {
                if (existing != null && existing.getParent() instanceof ViewGroup) {
                    ((ViewGroup) existing.getParent()).removeView(existing);
                }
                host.setHeaderButton(null);
                return false;
            }

            ViewGroup container = findChatActionBarContainer(root);
            if (container == null) {
                if (!host.headerRetryScheduled && root != null) {
                    host.headerRetryScheduled = true;
                    root.postDelayed(() -> applyHost(host), 220L);
                }
                return false;
            }

            View button = existing;
            if (button == null) {
                button = createChatHeaderButton(context);
            }
            if (button == null) return false;

            bindChatHeaderButton(button, context);

            if (button.getParent() != container) {
                if (button.getParent() instanceof ViewGroup) {
                    ((ViewGroup) button.getParent()).removeView(button);
                }
                int insertAt = resolveChatHeaderInsertIndex(container);
                container.addView(button, insertAt);
            }
            host.setHeaderButton(button);
            return true;
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "syncChatHeaderToggle failed", failure);
            return false;
        }
    }

    private static ViewGroup findChatActionBarContainer(View node) {
        if (!(node instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) node;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (CHAT_ACTION_BUTTON_CLASS.equals(child.getClass().getName())
                    && !CHAT_HEADER_TAG.equals(child.getTag())) {
                return vg;
            }
        }
        for (int i = 0; i < vg.getChildCount(); i++) {
            ViewGroup hit = findChatActionBarContainer(vg.getChildAt(i));
            if (hit != null) return hit;
        }
        return null;
    }

    private static int resolveChatHeaderInsertIndex(ViewGroup container) {
        int rightmostNative = -1;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (CHAT_ACTION_BUTTON_CLASS.equals(child.getClass().getName())
                    && !CHAT_HEADER_TAG.equals(child.getTag())
                    && child.getVisibility() == View.VISIBLE) {
                rightmostNative = i;
            }
        }
        return rightmostNative >= 0 ? rightmostNative : Math.max(0, container.getChildCount() - 1);
    }

    private static View createChatHeaderButton(Context context) {
        try {
            Class<?> btnClass = ZaloReflectCache.findClass(CHAT_ACTION_BUTTON_CLASS);
            Constructor<?> ctor = ZaloReflectCache.findConstructor(btnClass, Context.class, android.util.AttributeSet.class);
            if (ctor == null) return null;
            View button = (View) ctor.newInstance(context, null);
            button.setTag(CHAT_HEADER_TAG);
            return button;
        } catch (ReflectiveOperationException | RuntimeException error) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "createChatHeaderButton failed", error);
            return null;
        }
    }

    private static void updateChatHeaderButtonVisual(View button, Context context, boolean active) {
        try {
            boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_SHIELD, context);
            Resources resources = context.getResources();
            String pkg = context.getPackageName();
            String iconName = active ? "zds_ic_hide_line_24" : "zds_ic_unhide_line_24";
            int iconId = resources.getIdentifier(iconName, "drawable", pkg);
            if (iconId == 0 && !"com.zing.zalo".equals(pkg)) {
                iconId = resources.getIdentifier(iconName, "drawable", "com.zing.zalo");
            }
            Drawable drawable = iconId != 0 ? context.getDrawable(iconId) : null;
            Drawable iconDrawable;
            if (drawable != null) {
                iconDrawable = drawable.mutate();
                if (active) {
                    iconDrawable.setTint(SHIELD_ACTIVE_TINT);
                }
            } else {
                boolean dark = ZaloUi.isDarkMode(context, button);
                int strokeColor = active ? SHIELD_ACTIVE_TINT : (dark ? 0xFFE8EEF8 : 0xFF0E1B30);
                iconDrawable = new EyeVectorDrawable(active, strokeColor, ZaloUi.px(context, 24));
            }
            Method setIcon = ZaloReflectCache.findPublicMethod(button.getClass(), "setIconDrawable", Drawable.class);
            if (setIcon != null) {
                setIcon.invoke(button, iconDrawable);
            }
            button.setAlpha(active ? 1.0f : 0.80f);
            CharSequence label = active
                ? (vi ? "Đang che mờ tin nhắn (chạm để hiện)" : "Message blur shield ON (tap to reveal)")
                : (vi ? "Đang hiện tin nhắn (chạm để che mờ)" : "Message blur shield OFF (tap to blur)");
            button.setContentDescription(label);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                button.setTooltipText(label);
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            ZaxorLog.swallowedOnce(Patch.MESSAGE_SHIELD, TAG, "updateChatHeaderButtonVisual failed", error);
        }
    }

    /** Zero-hardcoded-resource fallback vector eye drawable (slashed when blurred, open when visible). */
    private static final class EyeVectorDrawable extends Drawable {
        private final boolean slashed;
        private final int sizePx;
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path eyePath = new Path();

        EyeVectorDrawable(boolean slashed, int color, int sizePx) {
            this.slashed = slashed;
            this.sizePx = Math.max(16, sizePx);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            strokePaint.setColor(color);
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width();
            float h = b.height();
            if (w <= 0f || h <= 0f) return;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float rx = w * 0.36f;
            float ry = h * 0.24f;
            strokePaint.setStrokeWidth(Math.max(1.5f, Math.min(w, h) * 0.085f));
            eyePath.reset();
            eyePath.moveTo(cx - rx, cy);
            eyePath.quadTo(cx, cy - ry * 1.45f, cx + rx, cy);
            eyePath.quadTo(cx, cy + ry * 1.45f, cx - rx, cy);
            canvas.drawPath(eyePath, strokePaint);
            canvas.drawCircle(cx, cy, Math.min(w, h) * 0.11f, strokePaint);
            if (slashed) {
                float d = Math.min(w, h) * 0.32f;
                canvas.drawLine(cx - d, cy - d, cx + d, cy + d, strokePaint);
            }
        }

        @Override public void setAlpha(int alpha) { strokePaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { strokePaint.setColorFilter(cf); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class ShieldHost {
        final WeakReference<View> rootRef;
        final WeakReference<View> targetRef;
        volatile WeakReference<TextView> fabRef;
        volatile WeakReference<View> veilRef;
        volatile WeakReference<View> headerButtonRef;
        volatile boolean headerRetryScheduled;
        final int scope;

        ShieldHost(View root, View target, int scope) {
            this.rootRef = new WeakReference<>(root);
            this.targetRef = new WeakReference<>(target);
            this.scope = scope;
        }

        View root() {
            return rootRef.get();
        }

        View target() {
            return targetRef.get();
        }

        TextView fab() {
            WeakReference<TextView> ref = fabRef;
            return ref == null ? null : ref.get();
        }

        void setFab(TextView fab) {
            this.fabRef = fab == null ? null : new WeakReference<>(fab);
        }

        View veil() {
            WeakReference<View> ref = veilRef;
            return ref == null ? null : ref.get();
        }

        void setVeil(View veil) {
            this.veilRef = veil == null ? null : new WeakReference<>(veil);
        }

        View headerButton() {
            WeakReference<View> ref = headerButtonRef;
            return ref == null ? null : ref.get();
        }

        void setHeaderButton(View button) {
            this.headerButtonRef = button == null ? null : new WeakReference<>(button);
        }
    }
}
