/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.hardware.input.InputManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcelable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.List;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

public final class ChatHeadAction {
    static final String ZALO_CAMERA_VIEW_CLASS = "com.zing.zalo.camera.ZaloCameraView";
    static final int[] DEFAULT_EDITOR_MODES = { 4, 5 };
    private static final String EXTRA_INPUT_PARAMS = "extra_input_params";
    /** How long after launching the redirected camera its activity start keeps Mini Chat open. */
    static final long CAMERA_START_WINDOW_MS = 10_000L;
    /** How long after the camera starts closing Mini Chat's frame may still hide it. */
    static final long CAMERA_HIDE_WINDOW_MS = 1_000L;
    private static final String TAG = "ChatHeadAction";

    static final float DEFAULT_MAX_OBSCURING_OPACITY = 0.8f;
    static final int FLAG_DIM_BEHIND = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
    static final int FLAG_NOT_FOCUSABLE = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
    static final int FLAG_NOT_TOUCHABLE = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
    static final int FLAG_NOT_TOUCH_MODAL = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
    static final int TYPE_APPLICATION_OVERLAY = 2038;

    @SuppressWarnings("deprecation")
    static boolean isOverlayWindowType(int type) {
        return type == TYPE_APPLICATION_OVERLAY
            || type == WindowManager.LayoutParams.TYPE_PHONE
            || type == WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            || type == WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
            || type == WindowManager.LayoutParams.TYPE_PRIORITY_PHONE
            || type == WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;
    }
    private static final int CUTOUT_SHORT_EDGES = 1;
    private static final int CUTOUT_ALWAYS = 3;

    private static volatile Field cachedCameraModeField;
    private static volatile boolean cameraModeFieldResolved;
    private static volatile int[] cachedEditorModes;
    /** Uptime when Mini Chat last launched the redirected camera, or 0. */
    private static volatile long cameraRedirectAt;
    /** Set while Mini Chat is open, only hidden, behind the camera it redirected to the main activity. */
    private static volatile boolean miniChatBehindCamera;
    /** Replaces waiting for real frames in tests; {@code null} otherwise. */
    private static volatile FrameWaiter frameWaiterForTest;

    public static final boolean DEFAULT_USE_LEGACY_MINI_CHAT = true;
    public static final boolean DEFAULT_AUTO_EXPAND_INCOMING_BUBBLES = false;

    private ChatHeadAction() { }

    /**
     * Pure decision helper for Issue #77: returns {@code true} when Zalo should force its legacy
     * floating Mini Chat heads on Android 11+, or {@code false} to leave native Android Bubbles
     * intact (when toggled off or when Global Master Pause is active).
     */
    public static boolean resolveLegacyChatHeadsMode(boolean useLegacyMiniChatPref, boolean masterPaused) {
        return !masterPaused && useLegacyMiniChatPref;
    }

    /**
     * Pure decision helper for automatic incoming Android Chat Bubbles (API 30+).
     * Strictly respects Android notification/bubble permissions, master pause, call/ongoing
     * exemptions, and Notification Privacy Shield / locked-chat restrictions.
     */
    public static boolean shouldAutoExpandIncomingBubble(
            int sdkInt,
            boolean prefEnabled,
            boolean masterPaused,
            boolean notificationsEnabled,
            boolean bubblesAllowed,
            boolean hasBubbleMetadata,
            boolean isExempt,
            boolean privacyRestricted
    ) {
        return sdkInt >= 30
            && prefEnabled
            && !masterPaused
            && notificationsEnabled
            && bubblesAllowed
            && hasBubbleMetadata
            && !isExempt
            && !privacyRestricted;
    }

    /**
     * Opt-in helper invoked right before Zalo posts an incoming chat notification.
     * When enabled on Android 11+ (API 30+) and permitted by the user's Android notification and
     * bubble preferences, marks the notification's existing {@code BubbleMetadata} with
     * {@code setAutoExpandBubble(true)} so incoming messages automatically open as Chat Bubbles.
     */
    public static Notification maybeAutoExpandIncomingBubble(
            Context context,
            Notification notification,
            boolean isExempt,
            boolean privacyRestricted
    ) {
        if (context == null || notification == null || Build.VERSION.SDK_INT < 30) {
            return notification;
        }
        try {
            boolean prefEnabled = ZaxorPrefs.rawBool(
                context, ZaxorPrefs.AUTO_EXPAND_INCOMING_BUBBLES, DEFAULT_AUTO_EXPAND_INCOMING_BUBBLES);
            boolean masterPaused = ZaxorPrefs.isMasterPaused(context);
            if (!prefEnabled || masterPaused || isExempt || privacyRestricted) {
                return notification;
            }
            return Api30BubbleAutoExpand.apply(context, notification);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Auto-expand incoming chat bubble skipped", error);
            return notification;
        }
    }

    /** Outlined API 30+ helper to keep AnimalSniffer API 26 verification clean. */
    private static final class Api30BubbleAutoExpand {
        @SuppressWarnings("deprecation")
        static Notification apply(Context context, Notification notification) {
            Notification.BubbleMetadata existing = notification.getBubbleMetadata();
            if (existing == null || existing.getAutoExpandBubble()) {
                return notification;
            }
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return notification;
            boolean notificationsEnabled = nm.areNotificationsEnabled();
            boolean bubblesAllowed = Build.VERSION.SDK_INT >= 31
                ? Api31BubblePreference.areBubblesAllowed(nm)
                : nm.areBubblesAllowed();
            if (!shouldAutoExpandIncomingBubble(
                    Build.VERSION.SDK_INT, true, false, notificationsEnabled, bubblesAllowed, true, false, false)) {
                return notification;
            }
            String shortcutId = existing.getShortcutId();
            Notification.BubbleMetadata.Builder metaBuilder;
            if (shortcutId != null && !shortcutId.isEmpty()) {
                metaBuilder = new Notification.BubbleMetadata.Builder(shortcutId);
            } else {
                PendingIntent intent = existing.getIntent();
                Icon icon = existing.getIcon();
                if (intent == null || icon == null) return notification;
                metaBuilder = new Notification.BubbleMetadata.Builder(intent, icon);
            }
            if (existing.getDeleteIntent() != null) {
                metaBuilder.setDeleteIntent(existing.getDeleteIntent());
            }
            if (existing.getDesiredHeightResId() != 0) {
                metaBuilder.setDesiredHeightResId(existing.getDesiredHeightResId());
            } else if (existing.getDesiredHeight() > 0) {
                metaBuilder.setDesiredHeight(existing.getDesiredHeight());
            }
            metaBuilder.setAutoExpandBubble(true);
            metaBuilder.setSuppressNotification(false);
            Notification.Builder recovered = Notification.Builder.recoverBuilder(context, notification);
            recovered.setBubbleMetadata(metaBuilder.build());
            return recovered.build();
        }
    }

    /** Outlined API 31+ helper for {@code NotificationManager.getBubblePreference()}. */
    private static final class Api31BubblePreference {
        static boolean areBubblesAllowed(NotificationManager nm) {
            return nm.getBubblePreference() != NotificationManager.BUBBLE_PREFERENCE_NONE;
        }
    }

    /**
     * Hook invoked inside Zalo's chat-mode {@code <clinit>} before overriding native Android 11+
     * Bubbles flags. Resolves application context defensively (falling back to {@code ActivityThread}
     * if called early during process startup) so toggling off cleanly restores Android Bubbles.
     */
    public static boolean shouldUseLegacyChatHeads() {
        try {
            Context context = resolveAppContextQuietly();
            if (context == null) {
                return DEFAULT_USE_LEGACY_MINI_CHAT;
            }
            boolean pref = ZaxorPrefs.rawBool(context, ZaxorPrefs.USE_LEGACY_MINI_CHAT, DEFAULT_USE_LEGACY_MINI_CHAT);
            boolean paused = ZaxorPrefs.isMasterPaused(context);
            return resolveLegacyChatHeadsMode(pref, paused);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Failed to read legacy Mini Chat preference, keeping default", error);
            return DEFAULT_USE_LEGACY_MINI_CHAT;
        }
    }

    private static Context resolveAppContextQuietly() {
        try {
            Context ctx = ZaloEnv.appContext(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES);
            if (ctx != null) return ctx;
        } catch (Throwable ignored) { }
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) return (Context) app;
        } catch (Throwable ignored) { }
        return null;
    }

    /**
     * Resolves Android 12+ (API 31+) maximum obscuring opacity permitted for passthrough
     * {@code TYPE_APPLICATION_OVERLAY} windows without triggering {@code InputDispatcher}'s
     * untrusted-touch block on surrounding controls.
     */
    static float resolveMaxObscuringOpacity(Context context) {
        float cached = sCachedMaxObscuringOpacity;
        if (!Float.isNaN(cached)) {
            return cached;
        }
        if (Build.VERSION.SDK_INT >= 31 && context != null) {
            try {
                float sysMax = Api31InputManager.getMaxObscuringOpacity(context);
                if (sysMax > 0.0f && sysMax <= 1.0f) {
                    float resolved = Math.min(sysMax, DEFAULT_MAX_OBSCURING_OPACITY);
                    sCachedMaxObscuringOpacity = resolved;
                    return resolved;
                }
            } catch (Throwable ignored) { }
        }
        return DEFAULT_MAX_OBSCURING_OPACITY;
    }

    /** System maximum obscuring opacity, read once: the overlay guard asks for it on every frame. */
    private static volatile float sCachedMaxObscuringOpacity = Float.NaN;

    /**
     * Computes safe {@link WindowManager.LayoutParams#flags} for Mini Chat / Chat Head overlay
     * windows so surrounding controls remain interactive and hidden windows never steal input.
     */
    static int computeSafeOverlayFlags(int flags, int width, int height, boolean isVisible) {
        if (!isVisible) {
            return (flags | FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE)
                & ~(FLAG_NOT_TOUCH_MODAL | FLAG_DIM_BEHIND);
        }
        boolean notTouchable = (flags & FLAG_NOT_TOUCHABLE) != 0;
        if (notTouchable) {
            // Passthrough overlays must never hold input focus or dim behind surrounding UI.
            return (flags | FLAG_NOT_FOCUSABLE) & ~FLAG_DIM_BEHIND;
        }
        boolean focusable = (flags & FLAG_NOT_FOCUSABLE) == 0;
        boolean fullScreen = (width == ViewGroup.LayoutParams.MATCH_PARENT
            && height == ViewGroup.LayoutParams.MATCH_PARENT);
        if (focusable && !fullScreen) {
            // Non-fullscreen focusable floating chats must stay non-touch-modal so taps outside
            // reach surrounding interface controls while keyboard input still works inside.
            return flags | FLAG_NOT_TOUCH_MODAL;
        }
        return flags;
    }

    /**
     * Computes safe {@link WindowManager.LayoutParams#alpha} so Android 12–18's untrusted-touch
     * filter never blocks taps to surrounding UI controls behind passthrough Mini Chat overlays.
     */
    static float computeSafeOverlayAlpha(
            int sdkInt,
            float currentAlpha,
            float maxObscuringOpacity,
            boolean isNotTouchable,
            boolean isVisible,
            boolean isEmptyTouchProxy
    ) {
        if (!isVisible) {
            return 0.0f;
        }
        float clampedMax = (maxObscuringOpacity > 0.0f && maxObscuringOpacity <= 1.0f)
            ? maxObscuringOpacity
            : DEFAULT_MAX_OBSCURING_OPACITY;
        if (isNotTouchable) {
            if (isEmptyTouchProxy) {
                return 0.0f;
            }
            float base = (currentAlpha <= 0.0f || Float.isNaN(currentAlpha)) ? 1.0f : currentAlpha;
            if (sdkInt >= 31) {
                return Math.min(base, clampedMax);
            }
            return base;
        }
        // Active touchable Mini Chat window: restore crisp 1.0f alpha if previously zeroed or capped.
        if ((currentAlpha <= clampedMax + 0.01f && currentAlpha >= 0.0f) || Float.isNaN(currentAlpha)) {
            return 1.0f;
        }
        return currentAlpha;
    }

    /**
     * Flags, size and alpha for one overlay window. {@code inoutFlagsWH} is
     * {@code [flags, width, height]}; {@code inoutAlpha} is {@code [alpha]}. Nothing is remembered
     * between calls: Zalo's own params are never changed for longer than one WindowManager call
     * (see {@link #applyWindowPolicy}), so there is no earlier state to restore when a hidden
     * window is shown again.
     */
    static void applyOverlaySanitization(
            int sdkInt,
            float maxOpacity,
            boolean isVisible,
            boolean isPlainViewClass,
            int[] inoutFlagsWH,
            float[] inoutAlpha
    ) {
        int safeFlags = computeSafeOverlayFlags(inoutFlagsWH[0], inoutFlagsWH[1], inoutFlagsWH[2], isVisible);
        boolean notTouchable = (safeFlags & FLAG_NOT_TOUCHABLE) != 0;
        boolean isEmptyTouchProxy = (isPlainViewClass && notTouchable);
        inoutFlagsWH[0] = safeFlags;
        if (isEmptyTouchProxy) {
            inoutFlagsWH[1] = 0;
            inoutFlagsWH[2] = 0;
        }
        inoutAlpha[0] = computeSafeOverlayAlpha(
            sdkInt, inoutAlpha[0], maxOpacity, notTouchable, isVisible, isEmptyTouchProxy
        );
    }

    /**
     * Opacity kept in reserve below the system maximum. InputDispatcher blocks a touch when the
     * combined opacity is strictly greater than the maximum, but SurfaceFlinger keeps layer alpha at
     * reduced precision, so landing exactly on the maximum is not reliable.
     */
    static final float OBSCURING_OPACITY_MARGIN = 0.05f;
    private static final float ALPHA_EPSILON = 0.002f;

    /**
     * Largest alpha each of {@code passthroughWindows} {@code FLAG_NOT_TOUCHABLE} overlay windows may
     * use. Android 12+ combines the opacity of every passthrough window of one app above a touch as
     * {@code 1 - (1 - a1)(1 - a2)...} and drops the touch when the total exceeds the maximum
     * obscuring opacity, so capping each window to the maximum on its own still blocks taps as soon
     * as two Mini Chat windows (bubble host plus a drag/dismiss layer, for example) are stacked.
     */
    static float passthroughAlphaBudget(float maxObscuringOpacity, int passthroughWindows) {
        float max = (maxObscuringOpacity > 0.0f && maxObscuringOpacity <= 1.0f)
            ? maxObscuringOpacity
            : DEFAULT_MAX_OBSCURING_OPACITY;
        float total = Math.max(0.0f, max - OBSCURING_OPACITY_MARGIN);
        if (passthroughWindows <= 1) {
            return total;
        }
        return (float) (1.0 - Math.pow(1.0 - total, 1.0 / passthroughWindows));
    }

    /** Clamps an alpha requested by Zalo into {@code [0, 1]}; {@code NaN} means fully opaque. */
    static float sanitizeRequestedAlpha(float alpha) {
        if (Float.isNaN(alpha) || alpha > 1.0f) return 1.0f;
        return Math.max(0.0f, alpha);
    }

    /**
     * Window alpha for one Zalo overlay window. Touchable windows receive their own touches and never
     * occlude, so they keep Zalo's alpha. A passthrough window that draws nothing gets alpha 0, which
     * InputDispatcher never counts as occluding. Any other passthrough window shares {@code budget}.
     */
    static float resolveOverlayWindowAlpha(
            int sdkInt,
            float requestedAlpha,
            boolean notTouchable,
            boolean drawsNothing,
            float budget
    ) {
        float requested = sanitizeRequestedAlpha(requestedAlpha);
        if (!notTouchable) {
            return requested;
        }
        if (drawsNothing) {
            return 0.0f;
        }
        if (sdkInt < 31) {
            return requested;
        }
        return Math.min(requested, budget);
    }

    /** Overlay windows Zalo has added in this process, with the alpha Zalo asked for. */
    static final class OverlayWindow {
        final WeakReference<View> view;
        WeakReference<ViewManager> manager = new WeakReference<>(null);
        float requestedAlpha;
        float appliedAlpha;
        /** View visibility the WindowManager last got this window's params for; -1 before the first. */
        int sentVisibility = -1;
        ViewTreeObserver.OnPreDrawListener guard;
        /** Keyboard inset and top of the visible frame the chat was last laid out for; -1 before the first frame. */
        int keyboardInset = -1;
        int keyboardTop = -1;
        final Rect visibleFrame = new Rect();

        OverlayWindow(View view, float requestedAlpha, float appliedAlpha) {
            this.view = new WeakReference<>(view);
            this.requestedAlpha = requestedAlpha;
            this.appliedAlpha = appliedAlpha;
        }
    }

    private static final WeakHashMap<View, OverlayWindow> OVERLAY_WINDOWS = new WeakHashMap<>();
    /** Alpha Zalo set on LayoutParams that the initial helper hook already sanitized, keyed by instance. */
    private static final WeakHashMap<WindowManager.LayoutParams, Float> PENDING_REQUESTED_ALPHA = new WeakHashMap<>();

    private static boolean isOverlayParams(ViewGroup.LayoutParams rawLp) {
        return rawLp instanceof WindowManager.LayoutParams
            && isOverlayWindowType(((WindowManager.LayoutParams) rawLp).type);
    }

    /**
     * True when {@code view} puts no pixels on screen: hidden, fully transparent, or an empty
     * container without a visible background or foreground and without drawing code of its own.
     * A fully transparent color background (Zalo's {@code HostFrameLayout} sets one) draws nothing.
     * Conservative: any view that might draw (an {@code ImageView}, a custom view) counts.
     */
    static boolean drawsNothing(View view) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.0f) return true;
        if (MiniChatRestMode.drawsOwnContent(view)) return false;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                if (!drawsNothing(group.getChildAt(i))) return false;
            }
            return true;
        }
        return true;
    }

    /**
     * What {@link #applyWindowPolicy} changed in Zalo's {@link WindowManager.LayoutParams} for one
     * WindowManager call, so {@link #restoreZaloParams} can give Zalo its own values back.
     */
    private static final class SentParams {
        final int addedFlags;
        final int clearedFlags;
        final int sentWidth;
        final int sentHeight;
        final int zaloWidth;
        final int zaloHeight;

        SentParams(int zaloFlags, int sentFlags, int zaloWidth, int zaloHeight, int sentWidth, int sentHeight) {
            this.addedFlags = sentFlags & ~zaloFlags;
            this.clearedFlags = zaloFlags & ~sentFlags;
            this.zaloWidth = zaloWidth;
            this.zaloHeight = zaloHeight;
            this.sentWidth = sentWidth;
            this.sentHeight = sentHeight;
        }
    }

    /** Flags the window really gets for Zalo's {@code lp}: what {@link #applyWindowPolicy} sends. */
    private static int effectiveOverlayFlags(View view, WindowManager.LayoutParams lp) {
        boolean isVisible = (view == null || view.getVisibility() == View.VISIBLE);
        return computeSafeOverlayFlags(lp.flags, lp.width, lp.height, isVisible);
    }

    /**
     * Writes the flag and size rules for Mini Chat overlay windows into {@code lp} for one
     * WindowManager call; alpha is left to {@link #reconcileOverlayWindows}. The window copies the
     * params during the call, so the caller hands Zalo its own flags and size back with
     * {@link #restoreZaloParams} right after it. Zalo changes its flags with bit operations
     * ({@code flags |= ...}, {@code flags &= ~...}); if a hidden window's passthrough flags stayed in
     * Zalo's params, a chat Zalo opens while it is hidden (the Zalo app in front) would come back
     * passthrough: see-through, with taps reaching the app below. Keeping Zalo's params as Zalo
     * wrote them also means there is nothing to save and restore when the window is shown again.
     */
    private static SentParams applyWindowPolicy(View view, WindowManager.LayoutParams lp) {
        boolean isVisible = (view == null || view.getVisibility() == View.VISIBLE);
        boolean isPlainViewClass = (view != null && view.getClass() == View.class);
        int zaloFlags = lp.flags;
        int zaloWidth = lp.width;
        int zaloHeight = lp.height;
        int[] fwh = { zaloFlags, zaloWidth, zaloHeight };
        float[] unusedAlpha = { lp.alpha };
        applyOverlaySanitization(
            Build.VERSION.SDK_INT, DEFAULT_MAX_OBSCURING_OPACITY, isVisible, isPlainViewClass, fwh, unusedAlpha);
        lp.flags = fwh[0];
        lp.width = fwh[1];
        lp.height = fwh[2];
        if (Build.VERSION.SDK_INT >= 30) {
            Api30Cutout.upgradeShortEdgesToAlways(lp);
        }
        guardOverlayBounds(view != null ? view.getContext() : null, isVisible, lp);
        return new SentParams(zaloFlags, fwh[0], zaloWidth, zaloHeight, fwh[1], fwh[2]);
    }

    /**
     * Undoes {@link #applyWindowPolicy} on Zalo's params after the WindowManager call. Only the
     * flag bits the policy changed are undone, so a flag the system adds during the call stays.
     */
    private static void restoreZaloParams(WindowManager.LayoutParams lp, SentParams sent) {
        if (lp == null || sent == null) return;
        lp.flags = (lp.flags & ~sent.addedFlags) | sent.clearedFlags;
        if (lp.width == sent.sentWidth && lp.height == sent.sentHeight) {
            lp.width = sent.zaloWidth;
            lp.height = sent.zaloHeight;
        }
    }

    /** Sends {@code lp} with the window policy for an attached tracked window, then restores Zalo's values. */
    private static void sendWindowUpdate(OverlayWindow window, View view, WindowManager.LayoutParams lp) {
        ViewManager manager = window.manager.get();
        if (manager == null) {
            Context ctx = view.getContext();
            manager = ctx != null ? (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE) : null;
        }
        if (manager == null) return;
        SentParams sent = applyWindowPolicy(view, lp);
        window.sentVisibility = view.getVisibility();
        try {
            manager.updateViewLayout(view, lp);
        } catch (Throwable ignored) {
        } finally {
            restoreZaloParams(lp, sent);
        }
    }

    private static OverlayWindow trackOverlayWindow(View view, ViewManager manager, WindowManager.LayoutParams lp) {
        OverlayWindow window;
        synchronized (OVERLAY_WINDOWS) {
            window = OVERLAY_WINDOWS.get(view);
            if (window == null) {
                Float pending = PENDING_REQUESTED_ALPHA.remove(lp);
                window = new OverlayWindow(
                    view, sanitizeRequestedAlpha(pending != null ? pending : lp.alpha), lp.alpha);
                OVERLAY_WINDOWS.put(view, window);
            }
            if (manager != null) {
                window.manager = new WeakReference<>(manager);
            }
        }
        installOverlayGuard(window, view);
        MiniChatRestMode.onWindowTracked(view);
        return window;
    }

    private static void untrackOverlayWindow(View view) {
        OverlayWindow window;
        synchronized (OVERLAY_WINDOWS) {
            window = OVERLAY_WINDOWS.remove(view);
        }
        if (window != null && window.guard != null) {
            try {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(window.guard);
            } catch (Throwable ignored) { }
            window.guard = null;
        }
        MiniChatRestMode.onWindowReleased(view);
    }

    /** Views of the attached overlay windows that receive their own touches. */
    static java.util.List<View> touchableOverlayViews() {
        java.util.List<View> views = new java.util.ArrayList<>();
        synchronized (OVERLAY_WINDOWS) {
            for (View view : OVERLAY_WINDOWS.keySet()) {
                if (view == null || !view.isAttachedToWindow() || view.getVisibility() != View.VISIBLE) continue;
                ViewGroup.LayoutParams rawLp = view.getLayoutParams();
                if (isOverlayParams(rawLp) && (((WindowManager.LayoutParams) rawLp).flags & FLAG_NOT_TOUCHABLE) == 0) {
                    views.add(view);
                }
            }
        }
        return views;
    }

    /**
     * Hook at the start of {@code HostFrameLayout.dispatchTouchEvent}: Mini Chat edge-swipe back.
     * Returns true to keep the event from Zalo: the rest of an edge swipe taken from the chat.
     */
    public static boolean onHostTouchEvent(View host, android.view.MotionEvent event) {
        if (host == null || event == null) return false;
        try {
            return MiniChatEdgeBack.onTouch(host, event);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat edge swipe tracking failed", error);
            return false;
        }
    }

    /**
     * Hook at the start of {@code HostFrameLayout.dispatchKeyEvent}. Returns true to drop the event:
     * only a late system back after {@link MiniChatEdgeBack} already sent one.
     */
    public static boolean onHostKeyEvent(View host, android.view.KeyEvent event) {
        if (host == null || event == null) return false;
        try {
            return MiniChatEdgeBack.onKey(host, event);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat edge swipe key check failed", error);
            return false;
        }
    }

    /** View Zalo is measuring the keyboard for, set by {@link #beginKeyboardHeight}. */
    private static WeakReference<View> sKeyboardView;
    /** Last values {@link #miniChatKeyboardHeight} logged, so a steady keyboard is logged once. */
    private static String sLoggedMiniChatKeyboard;
    /** Smallest share of the window a keyboard covers; less is the navigation bar, not a keyboard. */
    static final float MIN_KEYBOARD_FRACTION = 0.15f;
    /** Largest share of the window Zalo accepts as a keyboard. */
    static final float MAX_KEYBOARD_FRACTION = 0.8f;

    /** Hook at the start of Zalo's keyboard height method: the view it measures the keyboard for. */
    public static void beginKeyboardHeight(View view) {
        sKeyboardView = view != null ? new WeakReference<>(view) : null;
    }

    /**
     * Hook after Zalo computes the soft keyboard height ({@code zaloHeight}, in pixels) for the view
     * given to {@link #beginKeyboardHeight}. A chat screen places its composer that far above its own
     * bottom. Zalo takes the status bar and navigation bar insets out of its height, which fits an
     * activity, whose content ends at the navigation bar. The Mini Chat window covers the whole
     * screen, so its composer stayed partly under the keyboard. In the Mini Chat window, while a
     * keyboard is up, the height becomes the distance from the view's bottom on screen down to the
     * top of the keyboard (the bottom of the window's visible frame). Any other window, a closed
     * keyboard and Android 10 and older keep Zalo's height.
     */
    public static int miniChatKeyboardHeight(View root, int zaloHeight) {
        WeakReference<View> ref = sKeyboardView;
        sKeyboardView = null;
        View view = ref != null ? ref.get() : null;
        if (root == null || view == null || Build.VERSION.SDK_INT < 30) return zaloHeight;
        try {
            if (!MiniChatRestMode.isHost(root)) return zaloHeight;
            int viewBottom = bottomOnScreen(view, root);
            Rect visible = new Rect();
            view.getWindowVisibleDisplayFrame(visible);
            int height = keyboardHeightFromGeometry(zaloHeight, viewBottom, visible.bottom, root.getHeight());
            logMiniChatKeyboard(root, zaloHeight, height, viewBottom, visible.bottom);
            return height;
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat keyboard height failed", error);
            return zaloHeight;
        }
    }

    /**
     * The keyboard height for a view whose bottom is {@code viewBottom} on screen, with the top of
     * the keyboard at {@code visibleBottom}: the distance between them, when that is the size of a
     * keyboard in a window {@code rootHeight} tall. Otherwise (no keyboard, or a position that is
     * not known) Zalo's own height.
     */
    static int keyboardHeightFromGeometry(int zaloHeight, int viewBottom, int visibleBottom, int rootHeight) {
        if (rootHeight <= 0 || viewBottom == Integer.MIN_VALUE) return zaloHeight;
        int height = viewBottom - visibleBottom;
        if (height < rootHeight * MIN_KEYBOARD_FRACTION || height > rootHeight * MAX_KEYBOARD_FRACTION) {
            return zaloHeight;
        }
        return height;
    }

    /**
     * Bottom of {@code view}'s laid-out frame on screen, or {@link Integer#MIN_VALUE} when it has no
     * size yet or is not inside {@code root}. Translations are left out: Zalo places the composer
     * from layout positions, and an opening animation must not move the keyboard height.
     */
    static int bottomOnScreen(View view, View root) {
        if (view.getHeight() <= 0) return Integer.MIN_VALUE;
        int y = view.getHeight();
        View current = view;
        while (current != root) {
            ViewParent parent = current.getParent();
            if (!(parent instanceof View)) return Integer.MIN_VALUE;
            y += current.getTop() - ((View) parent).getScrollY();
            current = (View) parent;
        }
        int[] location = new int[2];
        root.getLocationOnScreen(location);
        return location[1] + y;
    }

    private static void logMiniChatKeyboard(View root, int zaloHeight, int height, int viewBottom, int visibleBottom) {
        if (zaloHeight <= 0 && height <= 0) return;
        String values = zaloHeight + "/" + height + "/" + viewBottom + "/" + visibleBottom;
        if (values.equals(sLoggedMiniChatKeyboard)) return;
        sLoggedMiniChatKeyboard = values;
        ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
            "Mini Chat keyboard: Zalo " + zaloHeight + " px, " + (height == zaloHeight ? "kept" : "set " + height + " px")
                + " (chat bottom " + viewBottom + ", keyboard top " + visibleBottom
                + ", IME inset " + Api30Insets.imeBottom(root) + ", navigation inset " + Api30Insets.navigationBottom(root)
                + ", window " + root.getHeight() + ")");
    }

    /** Class of the layout that places Zalo's chat header, message list and composer. */
    static final String CHAT_FRAME_LAYOUT_CLASS = "com.zing.zalo.ui.chat.ChatFrameLayout";
    /** Keyboard state {@link #relayoutChatOnKeyboardChange} last logged: "open"/"closed" and the layout count. */
    private static String sLoggedChatRelayout;

    /**
     * Mini Chat windows are not resized for the keyboard, so nothing makes Zalo measure the chat
     * again when the keyboard opens or closes: {@code ChatFrameLayout} reads the keyboard height only
     * in its own measure and layout passes, and moves the composer only when something else in the
     * chat happens to ask for a layout. In an Activity the resized window does that at once.
     * When the keyboard inset or the visible frame of a Mini Chat window changes, ask every
     * {@code ChatFrameLayout} in it for a new layout, so the composer follows the keyboard in the
     * next frame.
     */
    static void relayoutChatOnKeyboardChange(OverlayWindow window, View view) {
        if (Build.VERSION.SDK_INT < 30 || !view.isAttachedToWindow() || !MiniChatRestMode.isHost(view)) return;
        view.getWindowVisibleDisplayFrame(window.visibleFrame);
        int inset = Api30Insets.imeBottom(view);
        int top = window.visibleFrame.bottom;
        if (!keyboardChanged(window, inset, top)) return;
        int layouts = requestChatLayouts(view);
        String state = (inset > 0 ? "open" : "closed") + " " + layouts;
        if (state.equals(sLoggedChatRelayout)) return;
        sLoggedChatRelayout = state;
        ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
            "Mini Chat keyboard " + (inset > 0 ? "opened" : "closed") + " (IME inset " + inset
                + ", keyboard top " + top + ", window " + view.getHeight() + "): asked "
                + layouts + " chat layout" + (layouts == 1 ? "" : "s") + " to measure again");
    }

    /**
     * Records the keyboard inset and visible frame bottom {@code window} is laid out for. True when
     * either changed since the last frame; false on the first frame, which Zalo lays out itself.
     */
    static boolean keyboardChanged(OverlayWindow window, int inset, int top) {
        boolean first = window.keyboardInset < 0;
        boolean changed = inset != window.keyboardInset || top != window.keyboardTop;
        window.keyboardInset = inset;
        window.keyboardTop = top;
        return changed && !first;
    }

    /** Requests a layout of every {@code ChatFrameLayout} in {@code view}'s tree; returns how many. */
    static int requestChatLayouts(View view) {
        if (CHAT_FRAME_LAYOUT_CLASS.equals(view.getClass().getName())) {
            view.requestLayout();
            return 1;
        }
        if (!(view instanceof ViewGroup)) return 0;
        ViewGroup group = (ViewGroup) view;
        int count = 0;
        for (int i = 0, children = group.getChildCount(); i < children; i++) {
            count += requestChatLayouts(group.getChildAt(i));
        }
        return count;
    }

    /** {@link MiniChatRestMode} started or stopped holding {@code view}'s window at alpha 0. */
    static void onRestModeChanged(View view) {
        reconcileOverlayWindows(view.getContext(), null, null);
    }

    /**
     * Re-checks the windows before every frame, so the opacity budget follows what the windows
     * actually draw, and a window whose visibility changed through a path no hook covers gets the
     * flags for its new visibility.
     */
    private static void installOverlayGuard(OverlayWindow window, View view) {
        if (window.guard != null) return;
        final WeakReference<View> viewRef = new WeakReference<>(view);
        window.guard = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                View current = viewRef.get();
                if (current != null) {
                    try {
                        reconcileOverlayWindows(current.getContext(), null, null);
                    } catch (Throwable error) {
                        ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                            "Mini Chat overlay guard failed", error);
                    }
                    try {
                        relayoutChatOnKeyboardChange(window, current);
                    } catch (Throwable error) {
                        ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                            "Mini Chat keyboard relayout failed", error);
                    }
                }
                return true;
            }
        };
        try {
            view.getViewTreeObserver().addOnPreDrawListener(window.guard);
        } catch (Throwable ignored) {
            window.guard = null;
        }
    }

    /**
     * Applies the alpha policy to every tracked overlay window. {@code pendingView} is the window a
     * hooked add/update call is about to send to the WindowManager with {@code pendingLp}: it counts
     * as present and {@code pendingLp} is edited in place, but it is not updated here. Other windows
     * are updated only when their alpha has to change or their view's visibility is not the one the
     * window was last sent with.
     */
    static void reconcileOverlayWindows(Context context, View pendingView, WindowManager.LayoutParams pendingLp) {
        java.util.List<OverlayWindow> windows;
        synchronized (OVERLAY_WINDOWS) {
            windows = new java.util.ArrayList<>(OVERLAY_WINDOWS.values());
        }
        int count = windows.size();
        View[] views = new View[count];
        WindowManager.LayoutParams[] params = new WindowManager.LayoutParams[count];
        boolean[] notTouchable = new boolean[count];
        boolean[] empty = new boolean[count];
        int passthroughWindows = 0;
        for (int i = 0; i < count; i++) {
            OverlayWindow window = windows.get(i);
            View view = window.view.get();
            if (view == null) continue;
            ViewGroup.LayoutParams rawLp = (view == pendingView && pendingLp != null) ? pendingLp : view.getLayoutParams();
            if (!isOverlayParams(rawLp)) continue;
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
            if (Math.abs(lp.alpha - window.appliedAlpha) > ALPHA_EPSILON) {
                // Zalo changed the alpha itself since we last set it: follow its request.
                window.requestedAlpha = sanitizeRequestedAlpha(lp.alpha);
            }
            boolean present = view == pendingView || view.isAttachedToWindow();
            views[i] = view;
            params[i] = lp;
            notTouchable[i] = (effectiveOverlayFlags(view, lp) & FLAG_NOT_TOUCHABLE) != 0;
            // A resting bubble window shows nothing itself: its copy is in the touch window.
            empty[i] = notTouchable[i] && (MiniChatRestMode.keepsTransparent(view) || drawsNothing(view));
            if (present && notTouchable[i] && !empty[i] && window.requestedAlpha > 0.0f) {
                passthroughWindows++;
            }
        }
        float budget = passthroughAlphaBudget(resolveMaxObscuringOpacity(context), passthroughWindows);
        int sdkInt = Build.VERSION.SDK_INT;
        for (int i = 0; i < count; i++) {
            View view = views[i];
            if (view == null) continue;
            OverlayWindow window = windows.get(i);
            WindowManager.LayoutParams lp = params[i];
            // Issue #78: An open, touchable Mini Chat HostFrameLayout must never remain stuck at a capped
            // passthrough alpha (e.g. ~0.75f) after screen rotation or window flag transitions.
            if (!notTouchable[i] && MiniChatRestMode.isHost(view) && window.requestedAlpha > 0.0f && window.requestedAlpha < 1.0f) {
                window.requestedAlpha = 1.0f;
            }
            float target = resolveOverlayWindowAlpha(sdkInt, window.requestedAlpha, notTouchable[i], empty[i], budget);
            boolean attached = view != pendingView && view.isAttachedToWindow();
            boolean visibilityChanged = attached && window.sentVisibility != view.getVisibility();
            if (Math.abs(lp.alpha - target) <= ALPHA_EPSILON) {
                window.appliedAlpha = lp.alpha;
                if (!visibilityChanged) continue;
            } else {
                lp.alpha = target;
                window.appliedAlpha = target;
            }
            if (attached) {
                sendWindowUpdate(window, view, lp);
            }
        }
    }

    /**
     * Sanitizes the {@link WindowManager.LayoutParams} Zalo's overlay helper has just built, before
     * any window exists for them. The windows themselves get their flags, size and alpha from
     * {@link #applyWindowPolicy} and {@link #reconcileOverlayWindows} on every WindowManager call.
     */
    private static void sanitizeOverlayLayoutParams(Context context, WindowManager.LayoutParams lp) {
        if (lp == null || !isOverlayWindowType(lp.type)) return;
        // Remember Zalo's own alpha before the cap below, so the window can return to it later.
        synchronized (OVERLAY_WINDOWS) {
            if (!PENDING_REQUESTED_ALPHA.containsKey(lp)) {
                PENDING_REQUESTED_ALPHA.put(lp, lp.alpha);
            }
        }
        float maxOpacity = resolveMaxObscuringOpacity(context);
        int[] fwh = { lp.flags, lp.width, lp.height };
        float[] alphaArr = { lp.alpha };
        applyOverlaySanitization(Build.VERSION.SDK_INT, maxOpacity, true, false, fwh, alphaArr);
        lp.flags = fwh[0];
        lp.width = fwh[1];
        lp.height = fwh[2];
        lp.alpha = resolveOverlayWindowAlpha(Build.VERSION.SDK_INT, alphaArr[0], (lp.flags & FLAG_NOT_TOUCHABLE) != 0,
            false, passthroughAlphaBudget(maxOpacity, 1));
        if (Build.VERSION.SDK_INT >= 30) {
            Api30Cutout.upgradeShortEdgesToAlways(lp);
        }
        guardOverlayBounds(context, true, lp);
    }

    /** Keeps a visible overlay on screen when the Mini Chat bounds guard is on. */
    private static void guardOverlayBounds(Context context, boolean isVisible, WindowManager.LayoutParams lp) {
        if (isVisible && context != null && WaveVZaloSuite.isMiniChatBoundsGuardEnabled(context)) {
            try {
                android.util.DisplayMetrics dm = context.getResources().getDisplayMetrics();
                if (dm != null && dm.widthPixels > 0 && dm.heightPixels > 0) {
                    int minVisiblePx = Math.max(24, Math.round(48f * dm.density));
                    int[] clamped = WaveVZaloSuite.clampOverlayCoordinates(
                        lp.x, lp.y, lp.width, lp.height, dm.widthPixels, dm.heightPixels, minVisiblePx, lp.gravity
                    );
                    lp.x = clamped[0];
                    lp.y = clamped[1];
                }
            } catch (Throwable ignored) { }
        }
    }

    private static volatile WeakReference<Context> sOverlayContextRef = new WeakReference<>(null);

    /** Captures application context at entry of Zalo's overlay LayoutParams helper before D8 reuses p0. */
    public static void rememberOverlayContext(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        sOverlayContextRef = new WeakReference<>(app != null ? app : context);
    }

    /** Hook invoked after Zalo's initial overlay LayoutParams helper finishes (D8-p0-reuse safe). */
    public static void sanitizeInitialOverlayParams(WindowManager.LayoutParams lp) {
        WeakReference<Context> ref = sOverlayContextRef;
        sanitizeOverlayLayoutParams(ref != null ? ref.get() : null, lp);
    }

    /** Hook invoked after Zalo's initial overlay LayoutParams helper finishes. */
    public static void sanitizeInitialOverlayParams(Context context, WindowManager.LayoutParams lp) {
        rememberOverlayContext(context);
        sanitizeOverlayLayoutParams(context, lp);
    }

    /**
     * Applies flags, tracking and the shared opacity budget to {@code view} before a WindowManager
     * call. A failure here is logged and never stops Zalo's own call. The caller passes the result
     * to {@link #restoreZaloParams} once the call returns.
     */
    private static SentParams prepareOverlayWindow(ViewManager manager, View view, WindowManager.LayoutParams lp) {
        SentParams sent = null;
        try {
            sent = applyWindowPolicy(view, lp);
            OverlayWindow window = trackOverlayWindow(view, manager, lp);
            window.sentVisibility = view.getVisibility();
            reconcileOverlayWindows(view.getContext(), view, lp);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay policy failed", error);
        }
        return sent;
    }

    /** Stops tracking {@code view}; call before its window goes away, then {@link #rebalanceAfterRemoval}. */
    private static void releaseOverlayWindow(View view) {
        try {
            untrackOverlayWindow(view);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay release failed", error);
        }
    }

    /**
     * Undoes the tracking of a failed add. A view that still has a parent is a live window from an
     * earlier add (Zalo added it twice) and stays tracked.
     */
    private static void forgetFailedAdd(View view) {
        if (view.getParent() != null) return;
        releaseOverlayWindow(view);
        rebalanceAfterRemoval(view);
    }

    /** Gives the remaining overlay windows the opacity budget {@code view}'s window no longer uses. */
    private static void rebalanceAfterRemoval(View view) {
        try {
            reconcileOverlayWindows(view.getContext(), null, null);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay rebalance failed", error);
        }
    }

    /**
     * Replaces {@link ViewManager#addView} in classes known to manage Mini Chat windows. Non-overlay
     * windows pass straight through, errors included; overlay windows get the Mini Chat policy and
     * a failed add is logged instead of crashing Zalo.
     */
    public static void safeAddOverlayView(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        if (!isOverlayParams(rawLp)) {
            vm.addView(view, rawLp);
            return;
        }
        if (vm == null || view == null) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
        SentParams sent = prepareOverlayWindow(vm, view, lp);
        try {
            vm.addView(view, rawLp);
        } catch (Throwable error) {
            forgetFailedAdd(view);
            ZaxorLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "safeAddOverlayView failed", error);
        } finally {
            restoreZaloParams(lp, sent);
        }
    }

    /** Replaces {@link ViewManager#updateViewLayout} in known Mini Chat managers; see {@link #safeAddOverlayView}. */
    public static void safeUpdateOverlayLayout(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        if (!isOverlayParams(rawLp)) {
            vm.updateViewLayout(view, rawLp);
            return;
        }
        if (vm == null || view == null) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
        SentParams sent = prepareOverlayWindow(vm, view, lp);
        try {
            vm.updateViewLayout(view, rawLp);
        } catch (IllegalArgumentException detached) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Ignored updateViewLayout on detached Mini Chat overlay", detached);
        } catch (Throwable error) {
            ZaxorLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "safeUpdateOverlayLayout failed", error);
        } finally {
            restoreZaloParams(lp, sent);
        }
    }

    /** Replaces {@link ViewManager#removeView} in known Mini Chat managers; see {@link #safeAddOverlayView}. */
    public static void safeRemoveOverlayView(ViewManager vm, View view) {
        if (view == null || !isOverlayParams(view.getLayoutParams())) {
            vm.removeView(view);
            return;
        }
        if (vm == null) return;
        releaseOverlayWindow(view);
        try {
            vm.removeView(view);
        } catch (IllegalArgumentException ignored) {
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Ignored removeView error on Mini Chat overlay", error);
        }
        rebalanceAfterRemoval(view);
    }

    /** Replaces {@link WindowManager#removeViewImmediate} in known Mini Chat managers; see {@link #safeAddOverlayView}. */
    public static void safeRemoveOverlayViewImmediate(WindowManager wm, View view) {
        if (view == null || !isOverlayParams(view.getLayoutParams())) {
            wm.removeViewImmediate(view);
            return;
        }
        if (wm == null) return;
        releaseOverlayWindow(view);
        try {
            wm.removeViewImmediate(view);
        } catch (IllegalArgumentException ignored) {
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Ignored removeViewImmediate error on Mini Chat overlay", error);
        }
        rebalanceAfterRemoval(view);
    }

    /**
     * Replaces {@link ViewManager#addView} in every other Zalo class. Overlay windows get the same
     * policy as {@link #safeAddOverlayView}, but every error reaches Zalo exactly as without the patch,
     * so code that catches a failed add (for example a missing overlay permission) still sees it.
     */
    public static void addOverlayWindow(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        boolean overlay = vm != null && view != null && isOverlayParams(rawLp);
        SentParams sent = overlay ? prepareOverlayWindow(vm, view, (WindowManager.LayoutParams) rawLp) : null;
        try {
            vm.addView(view, rawLp);
        } catch (RuntimeException | Error error) {
            if (overlay) forgetFailedAdd(view);
            throw error;
        } finally {
            if (overlay) restoreZaloParams((WindowManager.LayoutParams) rawLp, sent);
        }
    }

    /** Replaces {@link ViewManager#updateViewLayout} in every other Zalo class; see {@link #addOverlayWindow}. */
    public static void updateOverlayWindow(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        boolean overlay = vm != null && view != null && isOverlayParams(rawLp);
        SentParams sent = overlay ? prepareOverlayWindow(vm, view, (WindowManager.LayoutParams) rawLp) : null;
        try {
            vm.updateViewLayout(view, rawLp);
        } finally {
            if (overlay) restoreZaloParams((WindowManager.LayoutParams) rawLp, sent);
        }
    }

    /** Replaces {@link ViewManager#removeView} in every other Zalo class; see {@link #addOverlayWindow}. */
    public static void removeOverlayWindow(ViewManager vm, View view) {
        boolean overlay = vm != null && view != null && isOverlayParams(view.getLayoutParams());
        if (overlay) releaseOverlayWindow(view);
        try {
            vm.removeView(view);
        } finally {
            if (overlay) rebalanceAfterRemoval(view);
        }
    }

    /** Replaces {@link WindowManager#removeViewImmediate} in every other Zalo class; see {@link #addOverlayWindow}. */
    public static void removeOverlayWindowImmediate(WindowManager wm, View view) {
        boolean overlay = wm != null && view != null && isOverlayParams(view.getLayoutParams());
        if (overlay) releaseOverlayWindow(view);
        try {
            wm.removeViewImmediate(view);
        } finally {
            if (overlay) rebalanceAfterRemoval(view);
        }
    }

    /**
     * Drop-in replacement for {@link View#setVisibility(int)} on Mini Chat overlay roots so hiding
     * the floating chat immediately enforces passthrough flags and zero alpha on WindowManager.
     */
    public static void setOverlayVisibilityAndSync(View view, int visibility) {
        if (view == null) return;
        view.setVisibility(visibility);
        ViewGroup.LayoutParams rawLp = view.getLayoutParams();
        if (!isOverlayParams(rawLp)) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
        Context ctx = view.getContext();
        try {
            OverlayWindow window = trackOverlayWindow(view, null, lp);
            reconcileOverlayWindows(ctx, view, lp);
            if (ctx != null && view.isAttachedToWindow()) {
                sendWindowUpdate(window, view, lp);
            }
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay visibility sync failed", error);
        }
    }

    private static final class Api31InputManager {
        static float getMaxObscuringOpacity(Context context) {
            InputManager im = (InputManager) context.getSystemService(Context.INPUT_SERVICE);
            return im != null ? im.getMaximumObscuringOpacityForTouch() : DEFAULT_MAX_OBSCURING_OPACITY;
        }
    }

    private static final class Api30Insets {
        /** Height of the soft keyboard over the bottom of {@code view}'s window, or 0. */
        static int imeBottom(View view) {
            android.view.WindowInsets insets = view.getRootWindowInsets();
            return insets != null ? insets.getInsets(android.view.WindowInsets.Type.ime()).bottom : 0;
        }

        /** Height of the navigation bar over the bottom of {@code view}'s window, or 0. */
        static int navigationBottom(View view) {
            android.view.WindowInsets insets = view.getRootWindowInsets();
            return insets != null ? insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom : 0;
        }
    }

    private static final class Api30Cutout {
        static void upgradeShortEdgesToAlways(WindowManager.LayoutParams lp) {
            if (lp.layoutInDisplayCutoutMode == CUTOUT_SHORT_EDGES) {
                lp.layoutInDisplayCutoutMode = CUTOUT_ALWAYS;
            }
        }
    }

    /** Replaced at patch time with the mode field name on {@code CameraInputParams}. */
    private static String cameraModeFieldName() {
        return "";
    }

    /** Replaced at patch time with the editor-only mode array field name on {@code ZaloCameraView}. */
    private static String editorModesFieldName() {
        return "";
    }

    public static void registerMiniChatReceiver(Context context, BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            context.registerReceiver(receiver, filter);
        }
    }

    public static boolean canObservePosture(Context context) {
        boolean allowed = Build.VERSION.SDK_INT < 31 || context.isUiContext();
        if (!allowed) ZaxorLog.i(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "Skipping posture listener for non-UI context");
        return allowed;
    }

    /**
     * Android 11+ restricts live camera hardware access from background overlay services
     * ({@code MiniChatService}) when the app has no top-resumed foreground Activity. Gallery
     * photo/video editor modes ({@code editorModes}, normally 4 and 5) do not open the camera
     * hardware and should stay inside the mini chat overlay.
     */
    static boolean shouldRedirectCamera(int sdkInt, String viewClassName, int cameraMode, int[] editorModes) {
        if (sdkInt < 30 || !ZALO_CAMERA_VIEW_CLASS.equals(viewClassName)) return false;
        if (editorModes != null) {
            for (int editorMode : editorModes) {
                if (editorMode == cameraMode) return false;
            }
        }
        return true;
    }

    /**
     * Called from mini chat's view router before opening a view. Returns a cloned {@link Bundle}
     * when a live {@code ZaloCameraView} capture/video request should be redirected to the main
     * foreground Activity, or {@code null} to let the overlay handle the view itself.
     */
    public static Bundle prepareCameraRedirectBundle(Class<?> viewClass, Bundle bundle) {
        if (Build.VERSION.SDK_INT < 30 || viewClass == null) return null;
        String viewClassName = viewClass.getName();
        if (!ZALO_CAMERA_VIEW_CLASS.equals(viewClassName)) return null;

        int cameraMode = readCameraMode(bundle);
        int[] editorModes = readEditorModes(viewClass);
        if (!shouldRedirectCamera(Build.VERSION.SDK_INT, viewClassName, cameraMode, editorModes)) {
            return null;
        }
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Redirecting mini chat camera to main activity mode=" + cameraMode
        );
        return bundle != null ? new Bundle(bundle) : new Bundle();
    }

    /**
     * Launches the redirected camera Intent from the mini chat context with
     * {@link Intent#FLAG_ACTIVITY_NEW_TASK}. That context is Zalo's application, whose
     * {@code startActivity} also collapses Mini Chat, so the Intent goes through its base context:
     * Mini Chat stays open and Zalo only hides it once the camera activity starts. Returns
     * {@code false} if launching fails so the caller can fall back without crashing.
     */
    public static boolean launchRedirectIntent(Context context, Intent intent) {
        if (context == null || intent == null) return false;
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            starterContext(context).startActivity(intent);
            cameraRedirectAt = SystemClock.uptimeMillis();
            return true;
        } catch (Throwable error) {
            ZaxorLog.w(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Failed to redirect mini chat camera to main activity",
                error
            );
            return false;
        }
    }

    /**
     * Called in Zalo's "activity started" tracker, right before it collapses Mini Chat to its bubble.
     * The tracker first hides Mini Chat, then collapses it, whenever a Zalo activity starts. Returns
     * {@code true} once for the start of the camera that Mini Chat just redirected to the main
     * activity, so Mini Chat is only hidden behind the camera and comes back on the same chat.
     */
    public static boolean keepMiniChatOpenBehindCamera() {
        // Any other activity start collapses Mini Chat again.
        miniChatBehindCamera = false;
        long launchedAt = cameraRedirectAt;
        if (launchedAt == 0L) return false;
        cameraRedirectAt = 0L;
        if (SystemClock.uptimeMillis() - launchedAt > CAMERA_START_WINDOW_MS) return false;
        miniChatBehindCamera = true;
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Keeping Mini Chat open behind the camera"
        );
        return true;
    }

    /**
     * Called from Zalo's "activity stopped" tracker when its own check finds the app still in the
     * foreground. That check uses {@code getRunningTasks(1)}, which returns only Zalo's own tasks
     * that still have an activity that is not finishing. Closing the camera that Mini Chat
     * redirected to the main activity finishes Zalo's last task, so the list is empty and Zalo
     * takes the app for still in the foreground: it never marks the app stopped and never shows
     * Mini Chat again. Returns {@code true} in exactly that case, so the tracker does everything it
     * does when the app leaves the foreground. With Zalo's own Android Bubbles in use (Mini Chat
     * heads off, or all patches paused), Zalo's check is left as it was.
     */
    public static boolean leftForegroundByClosingLastTask(Activity activity) {
        if (activity == null || !activity.isFinishing()) return false;
        if (!shouldUseLegacyChatHeads() || !closesLastTask(activity)) return false;
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Zalo's last task closed: the app left the foreground"
        );
        return true;
    }

    /**
     * Called first in Zalo's activity {@code onPause()}. Zalo shows Mini Chat again only once the
     * closed camera has stopped, after its close animation, so the home screen shows in between.
     * Returns {@code true} once, when the camera Mini Chat is open behind starts closing Zalo's last
     * task, so the patch shows Mini Chat right away and the camera closes underneath it. Zalo's
     * "activity stopped" tracker still marks the app stopped once the camera has stopped.
     */
    public static boolean showMiniChatAsCameraCloses(Activity activity) {
        if (!miniChatBehindCamera || activity == null || !activity.isFinishing()) return false;
        miniChatBehindCamera = false;
        if (!closesLastTask(activity)) return false;
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Camera closing: showing Mini Chat"
        );
        hideCameraOnceMiniChatDraws(activity);
        return true;
    }

    /**
     * The launcher's close animation shrinks the camera into Zalo's icon under Mini Chat, and it shows
     * through the parts of Mini Chat's full-screen window that are transparent: the status bar and the
     * row of chat heads. Once Mini Chat has drawn over the closing camera, make the camera's window
     * transparent, so the home screen shows there instead. Waiting for Mini Chat's second frame keeps
     * the camera until Mini Chat is on screen; the launcher draws under it by then.
     */
    private static void hideCameraOnceMiniChatDraws(Activity camera) {
        try {
            if (Build.VERSION.SDK_INT < 29 || camera.isInMultiWindowMode()) return;
            View host = attachedMiniChatHost();
            if (host == null) return;
            long closingAt = SystemClock.uptimeMillis();
            WeakReference<Activity> cameraRef = new WeakReference<>(camera);
            WeakReference<View> hostRef = new WeakReference<>(host);
            afterNextFrame(host, () -> {
                View drawn = hostRef.get();
                if (drawn == null) return;
                afterNextFrame(drawn, () -> hideClosingCamera(cameraRef.get(), hostRef.get(), closingAt));
                drawn.invalidate();
            });
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not wait for Mini Chat to hide the closing camera",
                error
            );
        }
    }

    /**
     * Makes the closing {@code camera}'s window transparent while Mini Chat's window {@code host} is
     * shown over it. Returns whether it did.
     */
    static boolean hideClosingCamera(Activity camera, View host, long closingAt) {
        try {
            if (camera == null || host == null) return false;
            if (!camera.isFinishing() || camera.isDestroyed()) return false;
            long sinceClosing = SystemClock.uptimeMillis() - closingAt;
            if (sinceClosing > CAMERA_HIDE_WINDOW_MS) return false;
            if (!host.isAttachedToWindow() || !host.isShown()) return false;
            ViewGroup.LayoutParams hostParams = host.getLayoutParams();
            if (!(hostParams instanceof WindowManager.LayoutParams)
                || ((WindowManager.LayoutParams) hostParams).alpha <= 0.0f) {
                return false;
            }
            Window window = camera.getWindow();
            if (window == null) return false;
            WindowManager.LayoutParams params = window.getAttributes();
            if (params.alpha <= 0.0f) return false;
            params.alpha = 0.0f;
            window.setAttributes(params);
            ZaxorLog.i(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Camera hidden behind Mini Chat " + sinceClosing + " ms after it started closing"
            );
            return true;
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not hide the closing camera",
                error
            );
            return false;
        }
    }

    /** Mini Chat's full-screen window, if Zalo has added it. */
    private static View attachedMiniChatHost() {
        synchronized (OVERLAY_WINDOWS) {
            for (View view : OVERLAY_WINDOWS.keySet()) {
                if (view != null && view.isAttachedToWindow() && MiniChatRestMode.isHost(view)) return view;
            }
        }
        return null;
    }

    /** Waits for a window's next frame; replaced in tests. */
    interface FrameWaiter {
        /** Runs {@code action} on the main thread once {@code view}'s window has submitted its next frame. */
        void afterNextFrame(View view, Runnable action);
    }

    static void setFrameWaiterForTest(FrameWaiter waiter) {
        frameWaiterForTest = waiter;
    }

    private static void afterNextFrame(View view, Runnable action) {
        FrameWaiter waiter = frameWaiterForTest;
        if (waiter != null) {
            waiter.afterNextFrame(view, action);
        } else {
            Api29FrameCommit.afterNextFrame(view, action);
        }
    }

    /** Android 10+ frame callbacks, kept apart so older devices never load them. */
    private static final class Api29FrameCommit {
        static void afterNextFrame(View view, Runnable action) {
            view.getViewTreeObserver().registerFrameCommitCallback(() -> {
                if (Looper.myLooper() == Looper.getMainLooper()) {
                    action.run();
                } else {
                    view.post(action);
                }
            });
        }
    }

    /** Whether no task of Zalo's is left once {@code activity}, which is finishing, is gone. */
    private static boolean closesLastTask(Activity activity) {
        try {
            ActivityManager manager = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return false;
            @SuppressWarnings("deprecation")
            List<ActivityManager.RunningTaskInfo> tasks = manager.getRunningTasks(1);
            return lastTaskClosed(true, tasks);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not check Zalo's running tasks",
                error
            );
            return false;
        }
    }

    static Context starterContext(Context context) {
        if (context instanceof ContextWrapper) {
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base != null) return base;
        }
        return context;
    }

    static boolean lastTaskClosed(boolean finishing, List<?> runningTasks) {
        return finishing && (runningTasks == null || runningTasks.isEmpty());
    }

    @SuppressWarnings("deprecation")
    private static int readCameraMode(Bundle bundle) {
        if (bundle == null) return 0;
        String fieldName = cameraModeFieldName();
        if (fieldName.isEmpty()) return 0;
        try {
            Parcelable params = bundle.getParcelable(EXTRA_INPUT_PARAMS);
            if (params == null) return 0;
            Field field;
            if (!cameraModeFieldResolved) {
                Field resolved = params.getClass().getDeclaredField(fieldName);
                resolved.setAccessible(true);
                cachedCameraModeField = resolved;
                cameraModeFieldResolved = true;
                field = resolved;
            } else {
                field = cachedCameraModeField;
            }
            return field != null ? field.getInt(params) : 0;
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not read mini chat camera mode",
                error
            );
            return 0;
        }
    }

    private static int[] readEditorModes(Class<?> viewClass) {
        int[] modes = cachedEditorModes;
        if (modes != null) return modes;
        String fieldName = editorModesFieldName();
        if (!fieldName.isEmpty()) {
            try {
                Field field = viewClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(null);
                if (value instanceof int[]) {
                    int[] resolved = (int[]) value;
                    cachedEditorModes = resolved;
                    return resolved;
                }
            } catch (Throwable error) {
                ZaxorLog.swallowedOnce(
                    Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                    TAG,
                    "Could not read camera editor modes",
                    error
                );
            }
        }
        cachedEditorModes = DEFAULT_EDITOR_MODES;
        return DEFAULT_EDITOR_MODES;
    }
}
