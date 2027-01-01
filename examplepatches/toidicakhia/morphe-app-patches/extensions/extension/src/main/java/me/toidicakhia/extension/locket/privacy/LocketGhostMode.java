/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.privacy;

import static me.toidicakhia.extension.locket.ui.LocketUiKit.toast;
import static me.toidicakhia.extension.locket.ui.LocketUiKit.dp;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketCameraControls;
import me.toidicakhia.extension.locket.camera.LocketCompactPreviewScale;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.history.LocketHistoryBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectProxy;

/**
 * Live Ghost Mode controller for Locket moments and chats.
 *
 * <p>Provides:
 * <ul>
 *   <li>Atomic one-shot bypass tokens with TTL expiry for manual Mark-as-Viewed
 *       ({@code Lrt5.invokeSuspend} / {@code Lxe.w}) and manual Mark-as-Read
 *       ({@code Lgd.d} / {@code Ld87} + {@code Ly77}).</li>
 *   <li>Bounded local caches of viewed moment UIDs and marked-read chat timestamps for
 *       synchronous ({@code <16ms}) UI icon flips.</li>
 *   <li>Floating Chat header Mark-as-Read eye button visible strictly while inside an active
 *       Chat screen with {@link LocketSettings#GHOST_CHAT} and
 *       {@link LocketSettings#GHOST_SHOW_MARK_ICON} enabled.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketGhostMode {

    private static final String TAG = "LocketGhostMode";
    private static final String CHAT_EYE_TAG = "locket_ghost_chat_eye_btn";

    static final int MAX_VIEWED_MOMENTS = 1000;
    static final int MAX_READ_CHATS = 500;
    static final long DEFAULT_BYPASS_TTL_MS = 15_000L;
    private static final long POLL_INTERVAL_MS = 220L;

    // Floating Chat header button geometry & palette.
    private static final int COLOR_BG_UNREAD = 0x1FFFFFFF;
    private static final int COLOR_STROKE_UNREAD = 0x2EFFFFFF;
    private static final int COLOR_BG_READ = 0x12FFFFFF;
    private static final int COLOR_STROKE_READ = 0x1AFFFFFF;
    private static final int COLOR_ICON_UNREAD = 0xD6FFFFFF;
    private static final int COLOR_ICON_READ = 0x66FFFFFF;
    private static final float CHAT_BTN_SIZE_DP = 36f;
    private static final float CHAT_BTN_TOP_OFFSET_DP = 10f;
    private static final float CHAT_BTN_RIGHT_MARGIN_DP = 58f;

    interface Clock {
        long nowMs();
    }

    interface MomentViewInvoker {
        void invokeMarkViewed(Object historyVm, String momentId) throws Throwable;
    }

    interface ChatMarkReadLauncher {
        void launchMarkRead(Object chatVm, long timestamp) throws Throwable;
    }

    interface DirectChatMarkReadLauncher {
        void launchDirectRead(Object chatVm, String peerId, String conversationId) throws Throwable;
    }

    private static final Clock SYSTEM_CLOCK = System::currentTimeMillis;

    private static final MomentViewInvoker DEFAULT_MOMENT_INVOKER = (historyVm, momentId) -> {
        ReflectMethod m = Reflect.findMethod(historyVm.getClass(), "w", String.class);
        if (m == null) {
            throw new NoSuchMethodException("Lxe.w(String) not found on " + historyVm.getClass().getName());
        }
        m.invoke(historyVm, momentId);
    };

    private static final ChatMarkReadLauncher DEFAULT_CHAT_LAUNCHER = (chatVm, timestamp) -> {
        ClassLoader cl = chatVm.getClass().getClassLoader();
        Class<?> vmClass = chatVm.getClass();
        Class<?> vmSuper = vmClass.getSuperclass();
        Class<?> wjgClass = Reflect.findClassOr("jmg", cl, vmSuper);
        Class<?> vy3Class = Reflect.loadClass("lz3", cl, false);
        ReflectMethod scopeMethod = Reflect.method(vy3Class, "W", wjgClass);
        Object scope = scopeMethod.invokeStatic(chatVm);

        Class<?> m77Class = Reflect.loadClass("y77", cl, false);
        Class<?> pl3Class = Reflect.loadClass("em3", cl, false);
        ReflectConstructor taskCtor =
                Reflect.constructor(m77Class, vmClass, long.class, pl3Class, byte.class);
        Object task = taskCtor.newInstance(chatVm, timestamp, null, (byte) 0);

        Class<?> kodClass = Reflect.loadClass("kod", cl, false);
        Class<?> po3Class = Reflect.loadClass("ep3", cl, false);
        Class<?> ctxClass = Reflect.loadClass("kotlin.coroutines.CoroutineContext", cl, false);
        Class<?> so3Class = Reflect.loadClass("hp3", cl, false);
        Class<?> fn2Class = Reflect.loadClass("kotlin.jvm.functions.Function2", cl, false);
        ReflectMethod launchMethod =
                Reflect.method(kodClass, "L", po3Class, ctxClass, so3Class, fn2Class, int.class);
        launchMethod.invokeStatic(scope, null, null, task, 3);
    };

    /**
     * Sends the 2.6.2 direct-chat READ receipt ({@code ih4} kind {@code READ}) through the
     * direct command repo ({@code Lq8.c}) on the ViewModel's coroutine scope. The receipt
     * command task is a dynamic {@code Function2} proxy because the extension cannot
     * implement the obfuscated suspend-lambda base classes directly.
     */
    private static final DirectChatMarkReadLauncher DEFAULT_DIRECT_CHAT_LAUNCHER =
            (chatVm, peerId, conversationId) -> {
                ClassLoader cl = chatVm.getClass().getClassLoader();
                Class<?> vmClass = chatVm.getClass();
                Class<?> viewModelBase = Reflect.findClassOr("jmg", cl, vmClass.getSuperclass());
                Class<?> lz3Class = Reflect.loadClass("lz3", cl, false);
                ReflectMethod scopeMethod = Reflect.method(lz3Class, "W", viewModelBase);
                Object scope = scopeMethod.invokeStatic(chatVm);

                ReflectField repoField = Reflect.findField(vmClass, "b");
                Object directRepo = repoField != null ? repoField.get(chatVm) : null;
                if (directRepo == null) {
                    throw new NoSuchFieldException("Direct chat repo field b missing on " + vmClass.getName());
                }
                Class<?> repoClass = directRepo.getClass();

                Class<?> cf4Class = Reflect.loadClass("cf4", cl, false);
                Object readKind = Reflect.field(cf4Class, "i").getStatic();
                Class<?> ih4Class = Reflect.loadClass("ih4", cl, false);
                ReflectConstructor ih4Ctor = Reflect.constructor(
                        ih4Class,
                        String.class,
                        cf4Class,
                        String.class,
                        String.class,
                        String.class);
                Object receipt = ih4Ctor.newInstance(
                        peerId == null ? "" : peerId, readKind, conversationId, null, "");

                Class<?> continuationClass = Reflect.loadClass("em3", cl, false);
                final ReflectMethod sendRead =
                        Reflect.method(repoClass, "c", ih4Class, continuationClass);
                final Object repo = directRepo;
                final Object command = receipt;
                final String readConvId = conversationId;
                ReflectProxy.Handler handler = (proxy, method, args) -> {
                    String name = method.getName();
                    if ("invoke".equals(name) && args != null && args.length == 2) {
                        try {
                            Object result = sendRead.invoke(repo, command, args[1]);
                            LocketLogger.d(TAG, "Direct chat read receipt sent for " + readConvId);
                            return result;
                        } catch (Throwable cause) {
                            LocketLogger.w(TAG, "Direct chat read receipt failed for " + readConvId, cause);
                            throw cause;
                        }
                    }
                    if ("equals".equals(name) && args != null && args.length == 1) {
                        return proxy == args[0];
                    }
                    if ("hashCode".equals(name)) {
                        return System.identityHashCode(proxy);
                    }
                    if ("toString".equals(name)) {
                        return "LocketGhostModeDirectReadReceipt";
                    }
                    return null;
                };
                Class<?> fn2Class = Reflect.loadClass("kotlin.jvm.functions.Function2", cl, false);
                Object task = ReflectProxy.newProxy(cl, fn2Class, handler);

                Class<?> kodClass = Reflect.loadClass("kod", cl, false);
                Class<?> po3Class = Reflect.loadClass("ep3", cl, false);
                Class<?> ctxClass = Reflect.loadClass("kotlin.coroutines.CoroutineContext", cl, false);
                Class<?> so3Class = Reflect.loadClass("hp3", cl, false);
                ReflectMethod launchMethod =
                        Reflect.method(kodClass, "L", po3Class, ctxClass, so3Class, fn2Class, int.class);
                launchMethod.invokeStatic(scope, null, null, task, 3);
            };

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile long bypassTtlMs = DEFAULT_BYPASS_TTL_MS;
    private static volatile MomentViewInvoker momentInvoker = DEFAULT_MOMENT_INVOKER;
    private static volatile ChatMarkReadLauncher chatLauncher = DEFAULT_CHAT_LAUNCHER;
    private static volatile DirectChatMarkReadLauncher directChatLauncher = DEFAULT_DIRECT_CHAT_LAUNCHER;

    // One-shot bypass tokens keyed by momentId / conversationId -> expiry timestamp (ms).
    private static final ConcurrentHashMap<String, Long> MOMENT_BYPASS_TOKENS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> CHAT_BYPASS_TOKENS = new ConcurrentHashMap<>();

    // Bounded local caches for instant <16ms UI state flips.
    private static final Object VIEWED_LOCK = new Object();
    private static final LinkedHashMap<String, Boolean> VIEWED_MOMENT_UIDS =
            new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_VIEWED_MOMENTS;
                }
            };

    private static final Object READ_CHAT_LOCK = new Object();
    private static final LinkedHashMap<String, Long> READ_CHAT_TIMESTAMPS =
            new LinkedHashMap<String, Long>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
                    return size() > MAX_READ_CHATS;
                }
            };

    // Captured live 2.5.2 ViewModels.
    private static final AtomicReference<WeakReference<Object>> HISTORY_VM_REF =
            new AtomicReference<>(new WeakReference<>(null));

    private static final class ActiveChatState {
        final WeakReference<Object> vmRef;
        final String conversationId;
        final long latestTimestamp;
        final boolean direct;
        final String peerId;

        ActiveChatState(Object vm, String conversationId, long latestTimestamp) {
            this(vm, conversationId, latestTimestamp, false, null);
        }

        ActiveChatState(Object vm, String conversationId, long latestTimestamp,
                boolean direct, String peerId) {
            this.vmRef = new WeakReference<>(vm);
            this.conversationId = conversationId;
            this.latestTimestamp = latestTimestamp;
            this.direct = direct;
            this.peerId = peerId;
        }
    }

    private static final AtomicReference<ActiveChatState> ACTIVE_CHAT = new AtomicReference<>(null);

    // Last observed navigation route state: null until navigation is observed, true while the
    // current route is a direct/group conversation screen, false otherwise. Captures from a
    // chat composable are refused while false, because the outgoing conversation stays
    // composed during its exit animation after Back.
    private static volatile Boolean CONVERSATION_ROUTE = null;

    // Floating Chat header overlay state.
    private static volatile Handler cachedMainHandler;
    private static final Runnable POLL_RUNNABLE = LocketGhostMode::pollChatOverlay;
    private static boolean callbacksRegistered;
    private static volatile boolean pollerPaused;
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<ChatEyeButton> chatEyeRef = new WeakReference<>(null);

    private LocketGhostMode() {}

    // ------------------------------------------------------------------
    // Pure-JVM helpers (icon visibility vs blocking independence)
    // ------------------------------------------------------------------

    /**
     * Returns whether the History pill Mark-as-Viewed eye icon should be shown.
     * Note: {@link LocketSettings#GHOST_SHOW_MARK_ICON} only controls icon visibility
     * and never affects whether Ghost Mode blocks receipts.
     */
    public static boolean shouldShowMomentMarkIcon() {
        return shouldShowMarkIcon(LocketSettings.isGhostLocketsActive(), LocketSettings.GHOST_SHOW_MARK_ICON.get());
    }

    /**
     * Returns whether the floating Chat header Mark-as-Read eye icon should be shown.
     */
    public static boolean shouldShowChatMarkIcon() {
        return shouldShowMarkIcon(LocketSettings.isGhostChatActive(), LocketSettings.GHOST_SHOW_MARK_ICON.get());
    }

    public static boolean shouldShowMarkIcon(boolean ghostActive, boolean showIconPref) {
        return ghostActive && showIconPref;
    }

    // ------------------------------------------------------------------
    // Atomic one-shot bypass checks (called from patched 2.5.2 bytecode)
    // ------------------------------------------------------------------

    /**
     * Hooked at entry of {@code Lxe.w(String)}. Peeks (without consuming) whether an auto-view
     * call should be skipped so Locket does not write {@code "view:" + momentId} into its local
     * {@code HistoryMetadata} Room DB while Ghost Lockets is active.
     */
    public static boolean shouldSkipAutoMarkMomentViewed(String momentId) {
        if (!LocketSettings.isGhostLocketsActive()) {
            return false;
        }
        return !hasUnexpiredBypassToken(MOMENT_BYPASS_TOKENS, momentId);
    }

    /**
     * Hooked inside {@code Lrt5.invokeSuspend} before {@code "markMomentAsViewed"}.
     * Returns {@code false} if Ghost Lockets is inactive, or exactly ONCE when a non-expired
     * manual bypass token is armed for {@code momentId}; returns {@code true} otherwise.
     */
    public static boolean shouldBlockMarkMomentViewed(String momentId) {
        if (!LocketSettings.isGhostLocketsActive()) {
            return false;
        }
        return !consumeBypassToken(MOMENT_BYPASS_TOKENS, momentId);
    }

    /**
     * Hooked inside {@code Lgd.d(String, long, Lem3;)} before {@code new-instance Lza;}.
     * Returns {@code false} if Ghost Chat is inactive, or exactly ONCE when a non-expired
     * manual bypass token is armed for {@code conversationId}; returns {@code true} otherwise.
     */
    public static boolean shouldBlockMarkChatRead(String conversationId) {
        if (!LocketSettings.isGhostChatActive()) {
            return false;
        }
        return !consumeBypassToken(CHAT_BYPASS_TOKENS, conversationId);
    }

    static void armMomentBypassToken(String momentId) {
        if (momentId != null && !momentId.isEmpty()) {
            pruneExpiredTokens(MOMENT_BYPASS_TOKENS);
            MOMENT_BYPASS_TOKENS.put(momentId, clock.nowMs() + bypassTtlMs);
        }
    }

    static void armChatBypassToken(String conversationId) {
        if (conversationId != null && !conversationId.isEmpty()) {
            pruneExpiredTokens(CHAT_BYPASS_TOKENS);
            CHAT_BYPASS_TOKENS.put(conversationId, clock.nowMs() + bypassTtlMs);
        }
    }

    private static boolean hasUnexpiredBypassToken(ConcurrentHashMap<String, Long> map, String id) {
        if (id == null || id.isEmpty()) {
            return false;
        }
        Long expiry = map.get(id);
        if (expiry == null) {
            return false;
        }
        if (clock.nowMs() <= expiry) {
            return true;
        }
        map.remove(id, expiry);
        return false;
    }

    private static boolean consumeBypassToken(ConcurrentHashMap<String, Long> map, String id) {
        if (id == null || id.isEmpty()) {
            return false;
        }
        Long expiry = map.remove(id);
        return expiry != null && clock.nowMs() <= expiry;
    }

    private static void pruneExpiredTokens(ConcurrentHashMap<String, Long> map) {
        if (map.size() < 32) {
            return;
        }
        long now = clock.nowMs();
        for (Map.Entry<String, Long> e : map.entrySet()) {
            Long exp = e.getValue();
            if (exp == null || now > exp) {
                map.remove(e.getKey(), exp);
            }
        }
    }

    // ------------------------------------------------------------------
    // Live ViewModel capture & manual mark-as-viewed / mark-as-read APIs
    // ------------------------------------------------------------------

    /** Hooked at end of {@code Lxe.<init>}. */
    public static void captureHistoryViewModel(Object historyVm) {
        if (historyVm != null) {
            HISTORY_VM_REF.set(new WeakReference<>(historyVm));
        }
    }

    /** Hooked at end of {@code Ld87.<init>}. */
    public static void captureActiveChat(Object chatVm) {
        captureActiveChat(chatVm, 0L);
    }

    /** Hooked inside {@code Lug0.invokeSuspend} (tag 3) right before {@code Llz3.W(Ld87)}. */
    public static void captureActiveChat(Object chatVm, long latestTimestamp) {
        if (chatVm == null) {
            return;
        }
        String convId = extractConversationId(chatVm);
        if (convId == null || convId.isEmpty()) {
            LocketLogger.w(TAG, "captureActiveChat: conversationId unreadable on "
                    + chatVm.getClass().getName() + " (fields b/e)");
            return;
        }
        if (Boolean.FALSE.equals(CONVERSATION_ROUTE)) {
            LocketLogger.d(TAG, "Active chat capture skipped: not on a conversation route (" + convId + ")");
            return;
        }
        LocketHistoryBridge.clearHistoryVisible();
        ActiveChatState prev = ACTIVE_CHAT.get();
        long effectiveTs = latestTimestamp;
        boolean unchanged = false;
        if (prev != null && convId.equals(prev.conversationId)) {
            effectiveTs = Math.max(prev.latestTimestamp, latestTimestamp);
            unchanged = prev.vmRef.get() == chatVm && prev.latestTimestamp == effectiveTs;
        }
        if (!unchanged) {
            ACTIVE_CHAT.set(new ActiveChatState(chatVm, convId, effectiveTs));
            LocketLogger.d(TAG, "Active chat captured: " + convId);
            scheduleChatOverlayRefresh();
        }
    }

    /** Hooked at end of {@code Ltf4.<init>} and entry of the direct conversation composable. */
    public static void captureDirectChat(Object chatVm) {
        if (chatVm == null) {
            return;
        }
        String convId = extractConversationId(chatVm);
        if (convId == null || convId.isEmpty()) {
            LocketLogger.w(TAG, "captureDirectChat: conversationId unreadable on "
                    + chatVm.getClass().getName() + " (field e)");
            return;
        }
        if (Boolean.FALSE.equals(CONVERSATION_ROUTE)) {
            LocketLogger.d(TAG, "Direct chat capture skipped: not on a conversation route (" + convId + ")");
            return;
        }
        String peerId = readStringField(chatVm, "d");
        LocketHistoryBridge.clearHistoryVisible();
        ActiveChatState prev = ACTIVE_CHAT.get();
        if (prev != null && prev.vmRef.get() == chatVm
                && convId.equals(prev.conversationId) && prev.direct) {
            return;
        }
        long effectiveTs = prev != null && convId.equals(prev.conversationId)
                ? prev.latestTimestamp : 0L;
        ACTIVE_CHAT.set(new ActiveChatState(chatVm, convId, effectiveTs, true, peerId));
        LocketLogger.d(TAG, "Active direct chat captured: " + convId
                + " (peer=" + (peerId != null && !peerId.isEmpty()) + ")");
        scheduleChatOverlayRefresh();
    }

    /**
     * Hooked at entry of {@code Lhk.j(Z)V} (navigation state update) after the route stack
     * has already been mutated. Clears the active chat whenever the current route is no
     * longer a conversation (direct/group) screen, so leaving a chat by Back or switching
     * tabs removes the floating eye.
     */
    public static void onNavigationRouteChanged(Object host) {
        if (host == null) {
            return;
        }
        try {
            ReflectField stackField = Reflect.findField(host.getClass(), "j");
            if (stackField == null) {
                return;
            }
            Object stack = stackField.get(host);
            if (stack == null) {
                return;
            }
            ReflectMethod currentMethod = Reflect.method(stack.getClass(), "c");
            Object route = currentMethod.invoke(stack);
            boolean onConversation = isConversationRoute(route);
            CONVERSATION_ROUTE = onConversation;
            if (onConversation) {
                return;
            }
            ActiveChatState state = ACTIVE_CHAT.get();
            if (state != null) {
                ACTIVE_CHAT.set(null);
                LocketLogger.d(TAG, "Active chat cleared: route changed");
                scheduleChatOverlayRefresh();
            }
        } catch (Throwable t) {
            LocketLogger.w(TAG, "onNavigationRouteChanged failed", t);
        }
    }

    private static boolean isConversationRoute(Object route) {
        if (route == null) {
            return false;
        }
        try {
            if (!"d7".equals(route.getClass().getSimpleName())) {
                return false;
            }
            ReflectField destField = Reflect.findField(route.getClass(), "a");
            Object destination = destField != null ? destField.get(route) : null;
            if (destination == null) {
                return false;
            }
            String name = destination.getClass().getSimpleName();
            return "qpe".equals(name) || "spe".equals(name);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Hooked at entry of {@code Lv8.a(xg4, Continuation)} (2.6.2 direct-chat READ receipt
     * sender). Returns {@code true} when the receipt must be skipped: Ghost chat is active
     * and no one-shot manual bypass token is armed for the receipt's conversation.
     */
    public static boolean shouldBlockDirectRead(Object receipt) {
        if (!LocketSettings.isGhostChatActive()) {
            return false;
        }
        String convId = readStringField(receipt, "c");
        if (convId == null || convId.isEmpty()) {
            ActiveChatState state = ACTIVE_CHAT.get();
            convId = state != null ? state.conversationId : "";
        }
        boolean blocked = !consumeBypassToken(CHAT_BYPASS_TOKENS, convId);
        if (blocked) {
            LocketLogger.d(TAG, "Blocked direct chat read receipt: " + convId);
        }
        return blocked;
    }

    /** Hooked at entry of {@code Ld87.d()} ({@code ViewModel.onCleared}). */
    public static void clearActiveChat(Object chatVm) {
        if (chatVm == null) {
            ACTIVE_CHAT.set(null);
            LocketLogger.d(TAG, "Active chat cleared");
            scheduleChatOverlayRefresh();
            return;
        }
        ActiveChatState current = ACTIVE_CHAT.get();
        if (current != null) {
            Object tracked = current.vmRef.get();
            if (tracked == null || tracked == chatVm) {
                if (ACTIVE_CHAT.compareAndSet(current, null)) {
                    LocketLogger.d(TAG, "Active chat cleared: " + current.conversationId);
                }
                scheduleChatOverlayRefresh();
            }
        }
    }

    /**
     * Marks a friend's moment as viewed right now: flips local viewed state synchronously
     * ({@code <16ms}), arms a one-shot bypass token, and invokes {@code Lxe.w(momentId)}.
     * Rolls back local state and token if the captured ViewModel is missing or throws.
     */
    public static boolean markMomentAsViewedNow(String momentId) {
        if (momentId == null || momentId.isEmpty()) {
            return false;
        }
        Object historyVm = HISTORY_VM_REF.get().get();
        if (historyVm == null) {
            LocketLogger.w(TAG, "Cannot mark moment viewed: HistoryViewModel (Lxe) not captured");
            return false;
        }

        boolean wasViewed;
        synchronized (VIEWED_LOCK) {
            wasViewed = VIEWED_MOMENT_UIDS.containsKey(momentId);
            VIEWED_MOMENT_UIDS.put(momentId, Boolean.TRUE);
        }
        armMomentBypassToken(momentId);

        try {
            momentInvoker.invokeMarkViewed(historyVm, momentId);
            return true;
        } catch (Throwable t) {
            LocketLogger.w(TAG, "markMomentAsViewedNow failed for " + momentId, t);
            MOMENT_BYPASS_TOKENS.remove(momentId);
            if (!wasViewed) {
                synchronized (VIEWED_LOCK) {
                    VIEWED_MOMENT_UIDS.remove(momentId);
                }
            }
            return false;
        }
    }

    /**
     * Marks the currently active chat as read right now: records the read timestamp synchronously
     * ({@code <16ms}), arms a one-shot bypass token, and launches {@code Ly77} (tag 0) on
     * {@code Llz3.W(Ld87)} via {@code Lkod.L(..., 3)}.
     */
    public static boolean markActiveChatAsReadNow() {
        ActiveChatState state = ACTIVE_CHAT.get();
        if (state == null || state.conversationId.isEmpty()) {
            return false;
        }
        Object chatVm = state.vmRef.get();
        if (chatVm == null) {
            ACTIVE_CHAT.compareAndSet(state, null);
            LocketLogger.w(TAG, "Cannot mark chat read: ChatViewModel (Ld87) was cleared");
            return false;
        }

        String convId = state.conversationId;
        long ts = state.latestTimestamp > 0L ? state.latestTimestamp : clock.nowMs();
        Long prevReadTs;
        synchronized (READ_CHAT_LOCK) {
            prevReadTs = READ_CHAT_TIMESTAMPS.get(convId);
            long nextReadTs = prevReadTs != null ? Math.max(prevReadTs, ts) : ts;
            READ_CHAT_TIMESTAMPS.put(convId, nextReadTs);
        }
        // The legacy group-chat flow re-enters the blocked hook (Lgd.d) and needs a one-shot
        // token to let that single call through. The 2.6.2 direct-chat flow calls the repo
        // directly (Lq8.c), so it must NOT arm a token that would later admit an automatic
        // READ receipt from the patched collector (Lv8.a).
        if (!state.direct) {
            armChatBypassToken(convId);
        }

        try {
            if (state.direct) {
                directChatLauncher.launchDirectRead(chatVm, state.peerId, convId);
            } else {
                chatLauncher.launchMarkRead(chatVm, ts);
            }
            return true;
        } catch (Throwable t) {
            LocketLogger.w(TAG, "markActiveChatAsReadNow failed for " + convId, t);
            CHAT_BYPASS_TOKENS.remove(convId);
            synchronized (READ_CHAT_LOCK) {
                if (prevReadTs == null) {
                    READ_CHAT_TIMESTAMPS.remove(convId);
                } else {
                    READ_CHAT_TIMESTAMPS.put(convId, prevReadTs);
                }
            }
            return false;
        }
    }

    public static boolean isMomentMarkedViewed(String momentId) {
        if (momentId == null || momentId.isEmpty()) {
            return false;
        }
        synchronized (VIEWED_LOCK) {
            return VIEWED_MOMENT_UIDS.containsKey(momentId);
        }
    }

    public static boolean isActiveChatMarkedRead() {
        ActiveChatState state = ACTIVE_CHAT.get();
        if (state == null || state.conversationId.isEmpty()) {
            return false;
        }
        return isChatMarkedRead(state.conversationId, state.latestTimestamp);
    }

    public static boolean isChatMarkedRead(String conversationId, long latestTimestamp) {
        if (conversationId == null || conversationId.isEmpty()) {
            return false;
        }
        Long markedTs;
        synchronized (READ_CHAT_LOCK) {
            markedTs = READ_CHAT_TIMESTAMPS.get(conversationId);
        }
        if (markedTs == null) {
            return false;
        }
        return latestTimestamp <= 0L || markedTs >= latestTimestamp;
    }

    public static boolean hasActiveChat() {
        ActiveChatState state = ACTIVE_CHAT.get();
        return state != null && !state.conversationId.isEmpty() && state.vmRef.get() != null;
    }

    public static String getActiveConversationId() {
        ActiveChatState state = ACTIVE_CHAT.get();
        return state != null && state.vmRef.get() != null ? state.conversationId : "";
    }

    static int viewedCacheSize() {
        synchronized (VIEWED_LOCK) {
            return VIEWED_MOMENT_UIDS.size();
        }
    }

    static int readChatCacheSize() {
        synchronized (READ_CHAT_LOCK) {
            return READ_CHAT_TIMESTAMPS.size();
        }
    }

    // ------------------------------------------------------------------
    // Floating Chat header Mark-as-Read eye button
    // ------------------------------------------------------------------

    /** Hooked in {@code MainActivity.onCreate} via {@code invoke-static/range {p0 .. p0}}. */
    public static void install(Activity activity) {
        if (!isAlive(activity)) {
            return;
        }
        LocketLogger.w(TAG, "GhostMode.install on " + activity.getClass().getName());
        try {
            registerLifecycleCallbacks(activity);
            if (activityRef.get() != activity) {
                Handler h = mainHandler();
                if (h != null) {
                    h.removeCallbacks(POLL_RUNNABLE);
                }
                activityRef = new WeakReference<>(activity);
                chatEyeRef = new WeakReference<>(null);
                pollerPaused = false;
            }
            scheduleChatOverlayRefresh();
        } catch (Throwable t) {
            LocketLogger.w(TAG, "Failed installing Ghost Mode chat button", t);
        }
    }

    private static Handler mainHandler() {
        Handler h = cachedMainHandler;
        if (h == null) {
            Looper looper = Looper.getMainLooper();
            if (looper == null) {
                return null;
            }
            h = new Handler(looper);
            cachedMainHandler = h;
        }
        return h;
    }

    private static void scheduleChatOverlayRefresh() {
        try {
            Handler h = mainHandler();
            if (h != null) {
                h.removeCallbacks(POLL_RUNNABLE);
                h.post(POLL_RUNNABLE);
            }
        } catch (Throwable ignored) {
            // Pure-JVM unit tests have no Android Looper.
        }
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (LocketGhostMode.class) {
            if (callbacksRegistered) {
                return;
            }
            callbacksRegistered = true;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity resumed) {
                if (resumed != null && resumed == activityRef.get()) {
                    pollerPaused = false;
                    scheduleChatOverlayRefresh();
                }
            }

            @Override
            public void onActivityPaused(Activity paused) {
                if (paused != null && paused == activityRef.get()) {
                    pollerPaused = true;
                    Handler h = mainHandler();
                    if (h != null) {
                        h.removeCallbacks(POLL_RUNNABLE);
                    }
                }
            }

            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed != null && destroyed == activityRef.get()) {
                    pollerPaused = true;
                    Handler h = mainHandler();
                    if (h != null) {
                        h.removeCallbacks(POLL_RUNNABLE);
                    }
                    detachChatEye();
                    activityRef.clear();
                    chatEyeRef.clear();
                    ACTIVE_CHAT.set(null);
                }
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {}

            @Override
            public void onActivityStarted(Activity a) {}

            @Override
            public void onActivityStopped(Activity a) {}

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        });
    }

    private static void detachChatEye() {
        ChatEyeButton btn = chatEyeRef.get();
        if (btn != null && btn.getParent() instanceof ViewGroup) {
            ((ViewGroup) btn.getParent()).removeView(btn);
        }
    }

    private static void pollChatOverlay() {
        if (pollerPaused) {
            return;
        }
        Activity activity = activityRef.get();
        if (!isAlive(activity)) {
            Handler h = mainHandler();
            if (h != null) {
                h.removeCallbacks(POLL_RUNNABLE);
            }
            return;
        }
        if (ACTIVE_CHAT.get() == null || !shouldShowChatMarkIcon()) {
            ChatEyeButton btn = chatEyeRef.get();
            if (btn != null && btn.getVisibility() != View.GONE) {
                btn.setVisibility(View.GONE);
            }
            Handler h = mainHandler();
            if (h != null) {
                h.removeCallbacks(POLL_RUNNABLE);
            }
            return;
        }
        try {
            syncChatOverlayOnMain(activity);
        } catch (Throwable t) {
            LocketLogger.w(TAG, "Ghost chat overlay sync error", t);
        }
        if (!pollerPaused && isAlive(activity) && ACTIVE_CHAT.get() != null && shouldShowChatMarkIcon()) {
            Handler h = mainHandler();
            if (h != null) {
                h.removeCallbacks(POLL_RUNNABLE);
                h.postDelayed(POLL_RUNNABLE, POLL_INTERVAL_MS);
            }
        }
    }

    private static void syncChatOverlayOnMain(Activity activity) {
        View rawContent = activity.findViewById(android.R.id.content);
        if (!(rawContent instanceof ViewGroup)) {
            return;
        }
        ViewGroup content = (ViewGroup) rawContent;
        ChatEyeButton btn = chatEyeRef.get();

        // If the user returned to Camera, Capture Review, or History, clear any lingering chat state.
        boolean onCameraOrHistory =
                LocketCameraControls.isReviewScreen() || LocketHistoryBridge.isHistoryScreenActive();
        if (!onCameraOrHistory) {
            // Only a named camera preview host counts as the camera screen. Chat screens draw
            // moment photos in a raw TextureView, which the generic preview fallback mistook for
            // the camera preview and cleared ACTIVE_CHAT on every poll (issue L117).
            Rect previewRect = LocketCameraControls.findNamedPreviewRect(content, btn);
            if (previewRect != null && previewRect.width() > 0 && previewRect.height() >= previewRect.width() * 0.45f) {
                onCameraOrHistory = true;
            }
        }
        if (onCameraOrHistory) {
            if (ACTIVE_CHAT.get() != null) {
                LocketLogger.d(TAG, "Active chat cleared: camera/review/history screen is visible");
                ACTIVE_CHAT.set(null);
            }
            if (btn != null && btn.getVisibility() != View.GONE) {
                btn.setVisibility(View.GONE);
            }
            return;
        }

        boolean shouldShow = shouldShowChatMarkIcon() && !LocketCompactPreviewScale.isCoverLayout() && hasActiveChat();

        if (!shouldShow) {
            if (btn != null && btn.getVisibility() != View.GONE) {
                btn.setVisibility(View.GONE);
            }
            return;
        }

        if (btn == null || btn.getParent() != content) {
            View existing = content.findViewWithTag(CHAT_EYE_TAG);
            if (existing != null && existing.getParent() instanceof ViewGroup) {
                ((ViewGroup) existing.getParent()).removeView(existing);
            }
            btn = new ChatEyeButton(activity);
            chatEyeRef = new WeakReference<>(btn);
            float d = density(activity);
            int size = dp(d, CHAT_BTN_SIZE_DP);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
            lp.rightMargin = dp(d, CHAT_BTN_RIGHT_MARGIN_DP);
            content.addView(btn, lp);
        }

        float d = density(activity);
        int statusBarPx = resolveStatusBarHeight(activity, content);
        int[] loc = new int[2];
        content.getLocationInWindow(loc);
        int topMargin = Math.max(0, statusBarPx - loc[1] + dp(d, CHAT_BTN_TOP_OFFSET_DP));
        int rightMargin = dp(d, CHAT_BTN_RIGHT_MARGIN_DP);

        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) btn.getLayoutParams();
        if (lp != null && (lp.topMargin != topMargin || lp.rightMargin != rightMargin)) {
            lp.topMargin = topMargin;
            lp.rightMargin = rightMargin;
            btn.setLayoutParams(lp);
        }

        boolean markedRead = isActiveChatMarkedRead();
        btn.setMarkedRead(markedRead);

        if (btn.getVisibility() != View.VISIBLE) {
            btn.setVisibility(View.VISIBLE);
            LocketLogger.d(TAG, "Ghost chat eye shown for " + getActiveConversationId());
        }
        if (content.getChildCount() > 0 && content.getChildAt(content.getChildCount() - 1) != btn) {
            btn.bringToFront();
        }
    }

    /** Crisp vector eye_slash / eye floating button for the Chat header. */
    private static final class ChatEyeButton extends View {
        private final float d;
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path eyePath = new Path();
        private boolean markedRead;

        ChatEyeButton(Context context) {
            super(context);
            this.d = density(context);
            setTag(CHAT_EYE_TAG);
            setElevation(dp(d, 8f));
            setContentDescription(LocketStrings.t("locket.mark_chat_as_read"));
            setClickable(true);
            setFocusable(true);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1.8f * d);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
            applyBackground(false);
            setOnClickListener(v -> onChatEyeTap());
        }

        void setMarkedRead(boolean read) {
            if (this.markedRead != read) {
                this.markedRead = read;
                setEnabled(!read);
                setClickable(!read);
                setContentDescription(read
                        ? LocketStrings.t("locket.chat_marked_as_read")
                        : LocketStrings.t("locket.mark_chat_as_read"));
                applyBackground(read);
                invalidate();
            } else {
                setEnabled(!read);
                setClickable(!read);
            }
        }

        private void applyBackground(boolean read) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(read ? COLOR_BG_READ : COLOR_BG_UNREAD);
            bg.setStroke(Math.max(1, dp(d, 1f)), read ? COLOR_STROKE_READ : COLOR_STROKE_UNREAD);
            setBackground(bg);
        }

        private void onChatEyeTap() {
            if (markedRead) {
                return;
            }
            boolean ok = markActiveChatAsReadNow();
            if (ok) {
                // Synchronous <16ms flip immediately on tap.
                setMarkedRead(true);
            }
            Activity a = activityRef.get();
            if (isAlive(a)) {
                toast(a, ok
                        ? LocketStrings.t("locket.marked_as_read")
                        : LocketStrings.t("locket.couldn_t_mark_as_read"));
            }
            scheduleChatOverlayRefresh();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            int color = markedRead ? COLOR_ICON_READ : COLOR_ICON_UNREAD;
            drawEyeGlyph(canvas, cx, cy, d, !markedRead, color, strokePaint, fillPaint, eyePath);
        }
    }

    /**
     * Draws a crisp vector eye icon ({@code eye_slash} when {@code slashed} is true, plain
     * {@code eye} when false) centered at {@code (cx, cy)}.
     */
    public static void drawEyeGlyph(Canvas canvas, float cx, float cy, float d, boolean slashed, int color,
            Paint strokePaint, Paint fillPaint, Path eyePath) {
        strokePaint.setColor(color);
        fillPaint.setColor(color);

        float rx = 7.6f * d;
        float ry = 5.4f * d;
        eyePath.reset();
        eyePath.moveTo(cx - rx, cy);
        eyePath.quadTo(cx, cy - ry * 1.45f, cx + rx, cy);
        eyePath.quadTo(cx, cy + ry * 1.45f, cx - rx, cy);
        eyePath.close();
        canvas.drawPath(eyePath, strokePaint);

        float pupilR = 2.3f * d;
        canvas.drawCircle(cx, cy, pupilR, strokePaint);

        if (slashed) {
            float sx = 6.2f * d;
            float sy = 6.2f * d;
            canvas.drawLine(cx - sx, cy - sy, cx + sx, cy + sy, strokePaint);
        }
    }

    // ------------------------------------------------------------------
    // Reflection & test hooks
    // ------------------------------------------------------------------

    private static String extractConversationId(Object chatVm) {
        try {
            // 2.6.2 group chat ViewModel (Ld87) keeps the conversation id in field b;
            // the direct/1:1 chat ViewModel (Ltf4) keeps it in field e (b is the repo).
            ReflectField f = findStringField(chatVm.getClass(), "b", "e");
            if (f == null) {
                return null;
            }
            Object value = f.get(chatVm);
            return value instanceof String ? ((String) value).trim() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ReflectField findStringField(Class<?> cls, String... names) {
        for (String name : names) {
            ReflectField f = Reflect.findField(cls, name);
            if (f != null && f.getType() == String.class) {
                return f;
            }
        }
        return null;
    }

    private static String readStringField(Object target, String name) {
        if (target == null) {
            return null;
        }
        try {
            ReflectField f = Reflect.findField(target.getClass(), name);
            if (f == null || f.getType() != String.class) {
                return null;
            }
            Object value = f.get(target);
            return value instanceof String ? ((String) value).trim() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void setTestHooks(Clock testClock, long testTtlMs,
            MomentViewInvoker testMomentInvoker, ChatMarkReadLauncher testChatLauncher) {
        setTestHooks(testClock, testTtlMs, testMomentInvoker, testChatLauncher, null);
    }

    static void setTestHooks(Clock testClock, long testTtlMs,
            MomentViewInvoker testMomentInvoker, ChatMarkReadLauncher testChatLauncher,
            DirectChatMarkReadLauncher testDirectChatLauncher) {
        clock = testClock != null ? testClock : SYSTEM_CLOCK;
        bypassTtlMs = testTtlMs > 0L ? testTtlMs : DEFAULT_BYPASS_TTL_MS;
        momentInvoker = testMomentInvoker != null ? testMomentInvoker : DEFAULT_MOMENT_INVOKER;
        chatLauncher = testChatLauncher != null ? testChatLauncher : DEFAULT_CHAT_LAUNCHER;
        directChatLauncher = testDirectChatLauncher != null
                ? testDirectChatLauncher : DEFAULT_DIRECT_CHAT_LAUNCHER;
    }

    static void resetForTest() {
        clock = SYSTEM_CLOCK;
        bypassTtlMs = DEFAULT_BYPASS_TTL_MS;
        momentInvoker = DEFAULT_MOMENT_INVOKER;
        chatLauncher = DEFAULT_CHAT_LAUNCHER;
        directChatLauncher = DEFAULT_DIRECT_CHAT_LAUNCHER;
        MOMENT_BYPASS_TOKENS.clear();
        CHAT_BYPASS_TOKENS.clear();
        synchronized (VIEWED_LOCK) {
            VIEWED_MOMENT_UIDS.clear();
        }
        synchronized (READ_CHAT_LOCK) {
            READ_CHAT_TIMESTAMPS.clear();
        }
        HISTORY_VM_REF.set(new WeakReference<>(null));
        ACTIVE_CHAT.set(null);
        CONVERSATION_ROUTE = null;
    }

    // ------------------------------------------------------------------
    // Window insets & small Android helpers
    // ------------------------------------------------------------------

    private static int resolveStatusBarHeight(Activity activity, View content) {
        try {
            WindowInsets insets = content != null ? content.getRootWindowInsets() : null;
            if (insets != null) {
                int top = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        ? ModernInsets.topBar(insets)
                        : readLegacyTopInset(insets);
                if (top > 0) {
                    return top;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int resId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                return activity.getResources().getDimensionPixelSize(resId);
            }
        } catch (RuntimeException ignored) {
        }
        return 0;
    }

    @SuppressWarnings("deprecation")
    private static int readLegacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class ModernInsets {
        static int topBar(WindowInsets insets) {
            Insets bars = insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout());
            return bars.top;
        }
    }


    private static float density(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        return d > 0f ? d : 1f;
    }


    private static boolean isAlive(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }
}
