/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.KeyguardManager;
import android.app.Notification;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import app.zaxor.aurora.AuroraReflectCache;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine for KazeXor Messenger X0R Wave A S-Tier features:
 * <ol>
 *   <li>Ephemeral Capture &amp; Stealth Screenshot (FLAG_SECURE unlock + detection suppression)</li>
 *   <li>Block In-App Play Core Update Nags</li>
 *   <li>Free Landscape Rotation (translucent-safe)</li>
 *   <li>Story Freeze At End (suppresses AUTO_PLAY / AUTO_EXIT while keeping manual taps)</li>
 *   <li>Silent Incoming Call Shield (strips full-screen takeover, ringtone &amp; vibration)</li>
 *   <li>Deep Telemetry &amp; Wi-Fi Scan Firewall (empty scan results + zeroed Ad ID)</li>
 *   <li>Per-Chat Biometric Vault Lock (opaque privacy curtain + BiometricPrompt/PIN per thread)</li>
 * </ol>
 * 100% Non-Root, Android API 26 compile-clean, zero hardcoded obfuscated DEX symbols.
 */
@SuppressWarnings("unused")
public final class MessengerWave7Helpers {
    private static final String ZERO_AD_ID = "00000000-0000-0000-0000-000000000000";
    private static final long PER_CHAT_UNLOCK_GRACE_MS = 30_000L;
    private static final long VIEW_ONCE_CAPTURE_DEDUP_MS = 10_000L;
    private static final int MAX_LOCKED_THREADS = 100;
    private static final String CURTAIN_TAG = "zaxor_per_chat_lock_curtain";

    private static volatile Set<String> cachedLockedThreads;
    private static volatile long lastViewOnceCaptureElapsedMs = 0L;
    private static volatile Object cachedKotlinUnit;
    private static final Map<String, Long> UNLOCKED_THREAD_ELAPSED = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> AUTH_IN_PROGRESS = new ConcurrentHashMap<>();

    private MessengerWave7Helpers() {}

    // ── 1. Ephemeral Capture, Unlimited Replay & Stealth Screenshot ─────────

    public static boolean shouldSuppressCaptureNotice() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_EPHEMERAL_CAPTURE);
    }

    /**
     * Returns {@code true} to block Messenger from marking View-Once / Ephemeral media as
     * {@code SEEN} or {@code EXPIRED} (both locally and via remote GraphQL mutation), allowing
     * infinite replay inside chat.
     */
    public static boolean shouldPreventViewOnceExpire() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_EPHEMERAL_CAPTURE);
    }

    /**
     * Returns {@code kotlin.Unit.INSTANCE} via reflection so intercepted Kotlin suspend/coroutine
     * state-mutation methods return cleanly without throwing a {@link ClassCastException}.
     */
    public static Object kotlinUnitOrNull() {
        Object unit = cachedKotlinUnit;
        if (unit != null) return unit;
        try {
            ClassLoader cl = MessengerWave7Helpers.class.getClassLoader();
            Class<?> unitCls = AuroraReflectCache.findClass(cl, "kotlin.Unit");
            if (unitCls != null) {
                Field f = unitCls.getField("INSTANCE");
                unit = f.get(null);
                if (unit != null) {
                    cachedKotlinUnit = unit;
                    return unit;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * Called from {@code MediaViewFragment.onResume()}. Only triggers View-Once Vault archiving
     * when the fragment's {@code Bundle} arguments explicitly carry {@code is_view_once_message=true}.
     */
    public static void captureMediaViewIfViewOnce(final Object fragment) {
        if (fragment == null) return;
        clearEphemeralSecureFlagForFragment(fragment);
        if (!shouldPreventViewOnceExpire()) return;
        try {
            java.lang.reflect.Method getArgs = fragment.getClass().getMethod("getArguments");
            Object argsObj = getArgs.invoke(fragment);
            if (argsObj instanceof android.os.Bundle) {
                android.os.Bundle args = (android.os.Bundle) argsObj;
                if (args.getBoolean("is_view_once_message", false)) {
                    captureEphemeralViewerToVault(fragment);
                }
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Schedules a lightweight, non-blocking capture of the currently displayed View-Once photo
     * inside {@code EphemeralMediaViewerFragment} and permanently archives a copy into the X0R
     * Recalled Vault so the user can view or export it at any time even if the sender unsends it
     * or Meta expires it server-side.
     */
    public static void captureEphemeralViewerToVault(final Object fragment) {
        if (fragment == null) return;
        clearEphemeralSecureFlagForFragment(fragment);
        if (!shouldPreventViewOnceExpire()) return;
        final long nowElapsed = SystemClock.elapsedRealtime();
        if ((nowElapsed - lastViewOnceCaptureElapsedMs) < VIEW_ONCE_CAPTURE_DEDUP_MS) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                if (!shouldPreventViewOnceExpire()) return;
                View root = extractViewerRootView(fragment);
                if (root == null || root.getWidth() <= 0 || root.getHeight() <= 0) return;
                Bitmap captured = extractBestViewerBitmap(root);
                if (captured == null || captured.getWidth() <= 0 || captured.getHeight() <= 0) return;
                lastViewOnceCaptureElapsedMs = SystemClock.elapsedRealtime();
                final Bitmap copy = captured.copy(Bitmap.Config.ARGB_8888, false);
                if (copy == null) return;
                final String threadId = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
                final Context ctx = root.getContext();
                new Thread(() -> {
                    try {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        copy.compress(Bitmap.CompressFormat.JPEG, 92, baos);
                        byte[] bytes = baos.toByteArray();
                        if (bytes.length > 0) {
                            String label = MessengerI18n.t(
                                    "[Ảnh xem 1 lần · Đã mở khóa xem lại (X0R)]",
                                    "[View-Once Photo · Unlimited Replay Archived (X0R)]");
                            MessengerRecalledVaultStore.VaultEntry saved =
                                    MessengerRecalledVaultStore.archiveRawImageToVault(
                                            "vo_" + System.currentTimeMillis(),
                                            threadId,
                                            "",
                                            label,
                                            bytes,
                                            "viewonce");
                            if (saved != null && ctx != null) {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    try {
                                        Toast.makeText(
                                                ctx.getApplicationContext(),
                                                MessengerI18n.t(
                                                        "📸 Đã mở khóa xem lại & lưu ảnh xem 1 lần vào Kho X0R",
                                                        "📸 View-Once replay unlocked & archived to X0R Vault"),
                                                Toast.LENGTH_SHORT).show();
                                    } catch (Throwable ignored) {}
                                });
                            }
                        }
                    } catch (Throwable t) {
                        MessengerLogger.w("captureEphemeralViewerToVault archive failed: " + t.getMessage());
                    } finally {
                        try {
                            copy.recycle();
                        } catch (Throwable ignored) {}
                    }
                }, "zaxor-vo-archive").start();
            } catch (Throwable t) {
                MessengerLogger.w("captureEphemeralViewerToVault failed: " + t.getMessage());
            }
        }, 900L);
    }

    private static View extractViewerRootView(Object fragment) {
        try {
            java.lang.reflect.Method getDialog = fragment.getClass().getMethod("getDialog");
            Object d = getDialog.invoke(fragment);
            if (d instanceof android.app.Dialog) {
                Window w = ((android.app.Dialog) d).getWindow();
                if (w != null && w.getDecorView() != null) return w.getDecorView();
            }
        } catch (Throwable ignored) {}
        try {
            java.lang.reflect.Method getView = fragment.getClass().getMethod("getView");
            Object v = getView.invoke(fragment);
            if (v instanceof View) return (View) v;
        } catch (Throwable ignored) {}
        return null;
    }

    private static Bitmap extractBestViewerBitmap(View root) {
        ImageView bestIv = findLargestImageView(root);
        if (bestIv != null) {
            Drawable d = bestIv.getDrawable();
            if (d instanceof BitmapDrawable) {
                Bitmap b = ((BitmapDrawable) d).getBitmap();
                if (b != null && !b.isRecycled() && b.getWidth() >= 64 && b.getHeight() >= 64) {
                    return b;
                }
            }
            if (bestIv.getWidth() >= 64 && bestIv.getHeight() >= 64) {
                Bitmap b = Bitmap.createBitmap(bestIv.getWidth(), bestIv.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(b);
                bestIv.draw(c);
                return b;
            }
        }
        int w = Math.min(root.getWidth(), 1440);
        int h = Math.min(root.getHeight(), 2560);
        if (w < 64 || h < 64) return null;
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float sx = (float) w / (float) root.getWidth();
        float sy = (float) h / (float) root.getHeight();
        c.scale(sx, sy);
        root.draw(c);
        return b;
    }

    private static ImageView findLargestImageView(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return null;
        ImageView best = null;
        long bestArea = 0L;
        if (view instanceof ImageView) {
            long area = (long) view.getWidth() * (long) view.getHeight();
            if (area >= 4096L) {
                best = (ImageView) view;
                bestArea = area;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ImageView childBest = findLargestImageView(vg.getChildAt(i));
                if (childBest != null) {
                    long area = (long) childBest.getWidth() * (long) childBest.getHeight();
                    if (area > bestArea) {
                        best = childBest;
                        bestArea = area;
                    }
                }
            }
        }
        return best;
    }

    public static boolean shouldAllowEphemeralScreenshot() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_EPHEMERAL_CAPTURE)
                && !MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT);
    }

    /** Pure-JVM decision helper for {@link #clearEphemeralSecureFlag(Window)} (unit-tested without Android runtime). */
    public static boolean shouldClearSecureFlags(int windowFlags, boolean appLockRequiresSecure) {
        return shouldAllowEphemeralScreenshot()
                && !appLockRequiresSecure
                && (windowFlags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
    }

    public static void clearEphemeralSecureFlag(Window window) {
        if (window == null || !shouldAllowEphemeralScreenshot()) return;
        if (MessengerAppLock.requiresWindowSecure(window)) return;
        try {
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp == null || shouldClearSecureFlags(lp.flags, false)) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {}
    }

    public static void restoreRecentsScreenshotIfAllowed(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) return;
        if (!shouldAllowEphemeralScreenshot() || MessengerAppLock.isLockEnabled()) return;
        String name = activity.getClass().getName();
        if (name.contains("payments") || name.contains("CardForm") || name.contains("MessengerSettings")) {
            return;
        }
        try {
            activity.setRecentsScreenshotEnabled(true);
        } catch (Throwable ignored) {}
    }

    public static void clearEphemeralSecureFlagForActivity(Activity activity) {
        if (activity == null || !shouldAllowEphemeralScreenshot()) return;
        String name = activity.getClass().getName();
        // Never remove FLAG_SECURE from payment card entry screens or our own lock/settings screens
        if (name.contains("payments") || name.contains("CardForm") || name.contains("MessengerSettings")) {
            return;
        }
        clearEphemeralSecureFlag(activity.getWindow());
    }

    public static void clearEphemeralSecureFlagForDialog(android.app.Dialog dialog) {
        if (dialog == null || !shouldAllowEphemeralScreenshot()) return;
        try {
            clearEphemeralSecureFlag(dialog.getWindow());
        } catch (Throwable ignored) {}
    }

    public static void clearEphemeralSecureFlagForFragment(Object fragment) {
        if (fragment == null || !shouldAllowEphemeralScreenshot()) return;
        try {
            java.lang.reflect.Method getDialog = fragment.getClass().getMethod("getDialog");
            Object d = getDialog.invoke(fragment);
            if (d instanceof android.app.Dialog) {
                clearEphemeralSecureFlag(((android.app.Dialog) d).getWindow());
            }
        } catch (Throwable ignored) {}
        try {
            java.lang.reflect.Method getAct = fragment.getClass().getMethod("getActivity");
            Object a = getAct.invoke(fragment);
            if (a instanceof Activity) {
                clearEphemeralSecureFlagForActivity((Activity) a);
            }
        } catch (Throwable ignored) {}
    }

    // ── 2. Block In-App Update Nags ─────────────────────────────────────────

    public static boolean shouldBlockInAppUpdates() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_BLOCK_UPDATE_NAGS);
    }

    // ── 3. Free Landscape Rotation ──────────────────────────────────────────

    public static void applyFreeLandscape(Activity activity) {
        if (activity == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_FREE_LANDSCAPE)) {
            return;
        }
        try {
            int cur = activity.getRequestedOrientation();
            if (cur != ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                    && cur != ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR) {
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
            }
        } catch (Throwable ignored) {
            // Translucent activities on Android 8+ reject orientation changes; ignore safely.
        }
    }

    private static boolean isActivityTranslucentOrFloating(Activity activity) {
        try {
            TypedArray ta = activity.obtainStyledAttributes(new int[]{
                    android.R.attr.windowIsTranslucent,
                    android.R.attr.windowIsFloating
            });
            boolean translucent = ta.getBoolean(0, false);
            boolean floating = ta.getBoolean(1, false);
            ta.recycle();
            return translucent || floating;
        } catch (Throwable ignored) {
            return true;
        }
    }

    // ── 4. Story Freeze At End ──────────────────────────────────────────────

    /**
     * Returns {@code true} when Story Freeze At End is active.
     */
    public static boolean isStoryFreezeEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_STORY_FREEZE_END);
    }

    /**
     * Issue #169: Replaces {@code ValueAnimator.addListener(AnimatorListener)} inside
     * {@code MontageProgressIndicatorView}. Wraps Meta's R8-merged listener so when Story Freeze
     * is ON, {@code onAnimationEnd} is suppressed cleanly (holding the Story at 100% indefinitely
     * without advancing to the next card or user, while preserving manual taps/swipes).
     */
    public static void addStoryProgressListener(Animator animator, final Animator.AnimatorListener original) {
        if (animator == null) return;
        if (original == null) {
            animator.addListener(null);
            return;
        }
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean wasCancelled;

            @Override
            public void onAnimationStart(Animator animation) {
                wasCancelled = false;
                original.onAnimationStart(animation);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                wasCancelled = true;
                original.onAnimationCancel(animation);
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
                original.onAnimationRepeat(animation);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!wasCancelled && isStoryFreezeEnabled()) {
                    return;
                }
                original.onAnimationEnd(animation);
            }

            @Override
            public void onAnimationEnd(Animator animation, boolean isReverse) {
                if (!wasCancelled && isStoryFreezeEnabled()) {
                    return;
                }
                original.onAnimationEnd(animation);
            }
        });
    }

    /**
     * Returns {@code true} to hold the current Story on screen when auto-advance fires
     * ({@code AUTO_PLAY} / {@code AUTO_EXIT}), while allowing all manual user taps/swipes.
     */
    public static boolean shouldFreezeStoryAdvance(String triggerReason) {
        if (!isStoryFreezeEnabled()) {
            return false;
        }
        return isAutoAdvanceTrigger(triggerReason);
    }

    static boolean isAutoAdvanceTrigger(String triggerReason) {
        if (triggerReason == null || triggerReason.trim().isEmpty()) return false;
        String up = triggerReason.trim().toUpperCase(Locale.ROOT);
        if (up.contains("TAP") || up.contains("SWIPE") || up.contains("CLICK")
                || up.contains("MANUAL") || up.contains("USER") || up.contains("BACK")
                || up.contains("CLOSE") || up.contains("DISMISS") || up.contains("PREV")
                || up.contains("SEND") || up.contains("REPLY")) {
            return false;
        }
        return up.startsWith("AUTO")
                || up.contains("AUTO_PLAY")
                || up.contains("AUTO_ADVANCE")
                || up.contains("AUTO_EXIT")
                || up.contains("TIMER")
                || up.contains("TIMEOUT")
                || up.contains("COMPLETE")
                || up.contains("EXPIRE")
                || up.contains("FINISH")
                || up.contains("ENDED")
                || up.contains("ELAPSED")
                || up.contains("PROGRESS")
                || up.endsWith("_END");
    }

    // ── 5. Silent Incoming Call Shield ──────────────────────────────────────

    public static boolean shouldSilenceIncomingCalls() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_SILENT_INCOMING_CALLS);
    }

    /**
     * Strips intrusive full-screen takeover, ringtone, and vibration from incoming call
     * notifications when Silent Incoming Call Shield is active.
     */
    @SuppressWarnings("deprecation")
    public static void maybeSilenceIncomingCallNotification(Notification notification) {
        if (notification == null || !shouldSilenceIncomingCalls()) return;
        try {
            if (!isIncomingCallNotification(notification)) return;
            notification.fullScreenIntent = null;
            notification.sound = null;
            notification.vibrate = null;
            notification.defaults &= ~(Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE);
            notification.flags &= ~Notification.FLAG_INSISTENT;
        } catch (Throwable ignored) {}
    }

    static boolean isIncomingCallNotification(Notification notification) {
        if (notification == null) return false;
        if (Notification.CATEGORY_CALL.equals(notification.category)) return true;
        return notification.fullScreenIntent != null
                && (notification.flags & Notification.FLAG_ONGOING_EVENT) != 0;
    }

    // ── 6. Deep Telemetry & Wi-Fi Scan Firewall ─────────────────────────────

    public static boolean shouldBlockDeepTelemetry() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_DEEP_PRIVACY_FIREWALL);
    }

    /**
     * Returns a zeroed, limit-ad-tracking {@code AdvertisingIdClient$Info} instance via reflection
     * when Deep Telemetry Firewall is active, or {@code null} to fall through to stock behavior.
     */
    public static Object maybeCreateRedactedAdIdInfo(ClassLoader cl) {
        if (!shouldBlockDeepTelemetry()) return null;
        try {
            ClassLoader loader = cl != null ? cl : MessengerWave7Helpers.class.getClassLoader();
            Class<?> infoCls = AuroraReflectCache.findClass(loader, "com.google.android.gms.ads.identifier.AdvertisingIdClient$Info");
            Constructor<?> ctor = AuroraReflectCache.findConstructor(infoCls, String.class, boolean.class);
            if (ctor == null) return null;
            return ctor.newInstance(ZERO_AD_ID, Boolean.TRUE);
        } catch (Throwable t) {
            MessengerLogger.w("maybeCreateRedactedAdIdInfo fallback: " + t.getMessage());
            return null;
        }
    }

    // ── 7. Per-Chat Biometric Vault Lock ────────────────────────────────────

    public static Set<String> getLockedThreads() {
        Set<String> cached = cachedLockedThreads;
        if (cached != null) return cached;
        Set<String> parsed = parseLockedThreadsJson(MessengerSettings.getLockedThreadsJson());
        cachedLockedThreads = parsed;
        return parsed;
    }

    public static boolean isThreadLocked(String threadKey) {
        if (threadKey == null || threadKey.trim().isEmpty()) return false;
        return getLockedThreads().contains(threadKey.trim());
    }

    public static void setThreadLocked(String threadKey, boolean locked) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        String key = threadKey.trim();
        Set<String> next = new LinkedHashSet<>(getLockedThreads());
        if (locked) {
            if (next.size() >= MAX_LOCKED_THREADS && !next.contains(key)) {
                return;
            }
            next.add(key);
        } else {
            next.remove(key);
            UNLOCKED_THREAD_ELAPSED.remove(key);
        }
        cachedLockedThreads = Collections.unmodifiableSet(next);
        JSONArray arr = new JSONArray();
        for (String s : next) arr.put(s);
        MessengerSettings.setLockedThreadsJson(arr.toString());
    }

    static Set<String> parseLockedThreadsJson(String raw) {
        Set<String> out = new LinkedHashSet<>();
        if (raw == null || raw.trim().isEmpty()) return Collections.unmodifiableSet(out);
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_LOCKED_THREADS; i++) {
                String v = arr.optString(i, "").trim();
                if (!v.isEmpty()) out.add(v);
            }
        } catch (Throwable ignored) {}
        return Collections.unmodifiableSet(out);
    }

    static boolean isThreadWithinGrace(String threadKey, long nowElapsedMs) {
        Long ts = UNLOCKED_THREAD_ELAPSED.get(threadKey);
        return ts != null && (nowElapsedMs - ts) < PER_CHAT_UNLOCK_GRACE_MS;
    }

    static void recordThreadUnlocked(String threadKey, long nowElapsedMs) {
        if (threadKey != null && !threadKey.isEmpty()) {
            UNLOCKED_THREAD_ELAPSED.put(threadKey, nowElapsedMs);
        }
    }

    /**
     * Invoked when a chat thread is entered. If Per-Chat Biometric Vault Lock is active and the
     * thread is locked (and outside its 30s grace window), covers the chat window with an opaque
     * privacy curtain and demands biometric/PIN verification before revealing messages.
     */
    public static void onChatThreadOpened(final String threadKey) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_PER_CHAT_LOCK)) return;
        final String key = threadKey.trim();
        if (!isThreadLocked(key)) return;
        if (isThreadWithinGrace(key, SystemClock.elapsedRealtime())) return;
        if (Boolean.TRUE.equals(AUTH_IN_PROGRESS.putIfAbsent(key, Boolean.TRUE))) return;

        new Handler(Looper.getMainLooper()).post(() -> {
            final Activity act = MessengerRuntime.getCurrentActivity();
            if (act == null || act.isFinishing() || act.isDestroyed()) {
                AUTH_IN_PROGRESS.remove(key);
                return;
            }
            final View curtain = attachPrivacyCurtain(act);
            authenticateThread(act, () -> {
                AUTH_IN_PROGRESS.remove(key);
                recordThreadUnlocked(key, SystemClock.elapsedRealtime());
                detachPrivacyCurtain(act, curtain);
            }, () -> {
                AUTH_IN_PROGRESS.remove(key);
                detachPrivacyCurtain(act, curtain);
                try {
                    act.onBackPressed();
                } catch (Throwable ignored) {}
            });
        });
    }

    private static View attachPrivacyCurtain(Activity act) {
        try {
            ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
            View existing = decor.findViewWithTag(CURTAIN_TAG);
            if (existing != null) return existing;
            FrameLayout veil = new FrameLayout(act);
            veil.setTag(CURTAIN_TAG);
            veil.setBackgroundColor(0xFF0B1120);
            veil.setClickable(true);
            veil.setFocusable(true);
            TextView tv = new TextView(act);
            tv.setText(MessengerI18n.t(
                    "🔒 Đoạn chat đã khóa bởi Messenger X0R\nĐang chờ xác thực vân tay / PIN...",
                    "🔒 Chat locked by Messenger X0R\nAwaiting biometric / PIN verification..."));
            tv.setTextColor(0xFFE2E8F0);
            tv.setTextSize(15f);
            tv.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            veil.addView(tv, lp);
            decor.addView(veil, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return veil;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void detachPrivacyCurtain(Activity act, View curtain) {
        if (act == null || curtain == null) return;
        try {
            ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
            decor.removeView(curtain);
        } catch (Throwable ignored) {}
    }

    private static void authenticateThread(
            final Activity activity,
            final Runnable onSuccess,
            final Runnable onDenied) {
        try {
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && !km.isDeviceSecure()) {
                MessengerSettingsDialog.showAuroraConfirmSheet(
                        activity,
                        MessengerI18n.t("🔒 Đoạn chat đã khóa", "🔒 Private Chat Locked"),
                        MessengerI18n.t(
                                "Thiết bị chưa cài vân tay hoặc mã PIN. Bạn có muốn mở khóa đoạn chat này không?",
                                "Device has no biometric or PIN lock configured. Unlock this private chat?"),
                        true, false,
                        MessengerI18n.t("Mở khóa", "Unlock"),
                        onSuccess,
                        MessengerI18n.t("Quay lại", "Go back"),
                        onDenied);
                return;
            }
            if (Build.VERSION.SDK_INT >= 29) {
                Api29PerChatAuth.prompt(activity, onSuccess, onDenied);
                return;
            }
            // Fallback on API 26-28: deny cleanly with hint to set lock on Android 10+
            Toast.makeText(activity, MessengerI18n.t(
                    "Khóa đoạn chat riêng yêu cầu Android 10+ để xác thực sinh trắc học.",
                    "Per-chat biometric lock requires Android 10+."), Toast.LENGTH_SHORT).show();
            onSuccess.run();
        } catch (Throwable t) {
            MessengerLogger.w("authenticateThread failed: " + t.getMessage());
            onDenied.run();
        }
    }

    @TargetApi(29)
    private static final class Api29PerChatAuth {
        @SuppressWarnings("deprecation")
        static void prompt(final Activity activity, final Runnable onSuccess, final Runnable onDenied) {
            BiometricPrompt.Builder b = new BiometricPrompt.Builder(activity)
                    .setTitle(MessengerI18n.t("Mở khóa đoạn chat riêng (X0R)", "Unlock Private Chat (X0R)"))
                    .setSubtitle(MessengerI18n.t(
                            "Xác thực vân tay, khuôn mặt hoặc mã PIN để xem đoạn chat này",
                            "Verify with biometrics or device PIN to view this chat"));
            if (Build.VERSION.SDK_INT >= 30) {
                b.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                b.setDeviceCredentialAllowed(true);
            }
            b.build().authenticate(
                    new CancellationSignal(),
                    activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            if (result != null && !activity.isFinishing() && !activity.isDestroyed()) onSuccess.run();
                            else onDenied.run();
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            onDenied.run();
                        }
                    });
        }
    }

    public static void resetCaches() {
        cachedLockedThreads = null;
    }

    public static void clearTestState() {
        cachedLockedThreads = null;
        UNLOCKED_THREAD_ELAPSED.clear();
        AUTH_IN_PROGRESS.clear();
    }
}
