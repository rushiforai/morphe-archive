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
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

    private static final Clock SYSTEM_CLOCK = System::currentTimeMillis;

    private static final MomentViewInvoker DEFAULT_MOMENT_INVOKER = (historyVm, momentId) -> {
        Method m = resolveHistoryMarkViewedMethod(historyVm.getClass());
        if (m == null) {
            throw new NoSuchMethodException("Lxe.w(String) not found on " + historyVm.getClass().getName());
        }
        m.invoke(historyVm, momentId);
    };

    private static final ChatMarkReadLauncher DEFAULT_CHAT_LAUNCHER = (chatVm, timestamp) -> {
        ClassLoader cl = chatVm.getClass().getClassLoader();
        Class<?> vmClass = chatVm.getClass();
        Class<?> vmSuper = vmClass.getSuperclass();
        Class<?> wjgClass = loadClass(cl, "jmg", vmSuper);
        Class<?> vy3Class = Class.forName("lz3", false, cl);
        Method scopeMethod = vy3Class.getMethod("W", wjgClass);
        Object scope = scopeMethod.invoke(null, chatVm);

        Class<?> m77Class = Class.forName("y77", false, cl);
        Class<?> pl3Class = Class.forName("em3", false, cl);
        Constructor<?> taskCtor = m77Class.getConstructor(vmClass, long.class, pl3Class, byte.class);
        Object task = taskCtor.newInstance(chatVm, timestamp, null, (byte) 0);

        Class<?> kodClass = Class.forName("kod", false, cl);
        Class<?> po3Class = Class.forName("ep3", false, cl);
        Class<?> ctxClass = Class.forName("kotlin.coroutines.CoroutineContext", false, cl);
        Class<?> so3Class = Class.forName("hp3", false, cl);
        Class<?> fn2Class = Class.forName("kotlin.jvm.functions.Function2", false, cl);
        Method launchMethod = kodClass.getMethod("L", po3Class, ctxClass, so3Class, fn2Class, int.class);
        launchMethod.invoke(null, scope, null, null, task, 3);
    };

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile long bypassTtlMs = DEFAULT_BYPASS_TTL_MS;
    private static volatile MomentViewInvoker momentInvoker = DEFAULT_MOMENT_INVOKER;
    private static volatile ChatMarkReadLauncher chatLauncher = DEFAULT_CHAT_LAUNCHER;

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

        ActiveChatState(Object vm, String conversationId, long latestTimestamp) {
            this.vmRef = new WeakReference<>(vm);
            this.conversationId = conversationId;
            this.latestTimestamp = latestTimestamp;
        }
    }

    private static final AtomicReference<ActiveChatState> ACTIVE_CHAT = new AtomicReference<>(null);

    // Cached reflection handles.
    private static final ConcurrentHashMap<Class<?>, Method> HISTORY_MARK_VIEWED_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field> CHAT_CONV_ID_FIELD_CACHE = new ConcurrentHashMap<>();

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
                    + chatVm.getClass().getName() + " (field b)");
            return;
        }
        LocketHistoryBridge.clearHistoryVisible();
        ActiveChatState prev = ACTIVE_CHAT.get();
        long effectiveTs = latestTimestamp;
        if (prev != null && convId.equals(prev.conversationId)) {
            effectiveTs = Math.max(prev.latestTimestamp, latestTimestamp);
        }
        ACTIVE_CHAT.set(new ActiveChatState(chatVm, convId, effectiveTs));
        LocketLogger.d(TAG, "Active chat captured: " + convId);
        scheduleChatOverlayRefresh();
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
        armChatBypassToken(convId);

        try {
            chatLauncher.launchMarkRead(chatVm, ts);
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

    private static Method resolveHistoryMarkViewedMethod(Class<?> cls) {
        Method cached = HISTORY_MARK_VIEWED_CACHE.get(cls);
        if (cached != null) {
            return cached;
        }
        try {
            Method m = cls.getMethod("w", String.class);
            m.setAccessible(true);
            HISTORY_MARK_VIEWED_CACHE.put(cls, m);
            return m;
        } catch (NoSuchMethodException | SecurityException ignored) {
        }
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Method m = cur.getDeclaredMethod("w", String.class);
                m.setAccessible(true);
                HISTORY_MARK_VIEWED_CACHE.put(cls, m);
                return m;
            } catch (NoSuchMethodException | SecurityException ignored) {
            }
        }
        return null;
    }

    private static String extractConversationId(Object chatVm) {
        try {
            Class<?> cls = chatVm.getClass();
            Field f = CHAT_CONV_ID_FIELD_CACHE.get(cls);
            if (f == null) {
                f = findField(cls, "b");
                if (f != null && f.getType() == String.class) {
                    CHAT_CONV_ID_FIELD_CACHE.put(cls, f);
                } else {
                    return null;
                }
            }
            Object value = f.get(chatVm);
            return value instanceof String ? ((String) value).trim() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findField(Class<?> cls, String name) {
        try {
            Field f = cls.getField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException | SecurityException ignored) {
        }
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException | SecurityException ignored) {
            }
        }
        return null;
    }

    private static Class<?> loadClass(ClassLoader cl, String name, Class<?> fallback) {
        try {
            return Class.forName(name, false, cl);
        } catch (ClassNotFoundException e) {
            return fallback != null ? fallback : Object.class;
        }
    }

    static void setTestHooks(Clock testClock, long testTtlMs,
            MomentViewInvoker testMomentInvoker, ChatMarkReadLauncher testChatLauncher) {
        clock = testClock != null ? testClock : SYSTEM_CLOCK;
        bypassTtlMs = testTtlMs > 0L ? testTtlMs : DEFAULT_BYPASS_TTL_MS;
        momentInvoker = testMomentInvoker != null ? testMomentInvoker : DEFAULT_MOMENT_INVOKER;
        chatLauncher = testChatLauncher != null ? testChatLauncher : DEFAULT_CHAT_LAUNCHER;
    }

    static void resetForTest() {
        clock = SYSTEM_CLOCK;
        bypassTtlMs = DEFAULT_BYPASS_TTL_MS;
        momentInvoker = DEFAULT_MOMENT_INVOKER;
        chatLauncher = DEFAULT_CHAT_LAUNCHER;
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
        HISTORY_MARK_VIEWED_CACHE.clear();
        CHAT_CONV_ID_FIELD_CACHE.clear();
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
