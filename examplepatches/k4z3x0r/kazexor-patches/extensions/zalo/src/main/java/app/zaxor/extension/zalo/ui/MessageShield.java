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
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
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
            boolean showFab = master && scopeEnabled && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_SHIELD_FAB, true);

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

    private static final class ShieldHost {
        final WeakReference<View> rootRef;
        final WeakReference<View> targetRef;
        volatile WeakReference<TextView> fabRef;
        volatile WeakReference<View> veilRef;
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
    }
}
