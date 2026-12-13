/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Field;
import app.zaxor.aurora.AuroraReflectCache;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Clean-room runtime helpers for Wave 6 conversation UX patches (Confirm before Like 👍).
 *
 * <p>Uses a single reference-equality re-entry token ({@link #allowOnceEvent}) with a short expiry
 * window so intercepting both the composer event bus ({@code ComposerEvent} dispatcher) and the
 * HotLike sender plugin never triggers duplicate dialogs and never plays premature send sounds when
 * cancelled. 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerWave6Helpers {
    private static final String HOTLIKE_CLASS_NAME =
            "com.facebook.xapp.messaging.composer.hotlike.event.HotLikeSendEvent";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile String busClassName = "";
    private static volatile String busMethodName = "";
    private static volatile String pluginMethodName = "";

    private static volatile Object allowOnceEvent;
    private static volatile long allowOnceExpiresMs;

    private MessengerWave6Helpers() {}

    public static void configureHotLikeTargets(String spec) {
        if (spec == null || spec.isEmpty()) return;
        String[] parts = spec.split("\\|", -1);
        if (parts.length >= 1 && !parts[0].isEmpty()) busClassName = parts[0];
        if (parts.length >= 2 && !parts[1].isEmpty()) busMethodName = parts[1];
        if (parts.length >= 3 && !parts[2].isEmpty()) pluginMethodName = parts[2];
    }

    /**
     * Hooked at entry of the composer static event dispatcher {@code (6tp, ComposerEvent)V}.
     *
     * @return {@code true} to cancel immediate send and show confirmation dialog; {@code false} to proceed.
     */
    public static boolean shouldInterceptHotLikeBus(final Object composerBus, final Object event) {
        if (!isHotLikeEvent(event)) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.CONFIRM_BEFORE_LIKE)) return false;
        if (isAllowedOnce(event, false)) return false;

        final Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return false;

        final String emojiLabel = extractHotLikeLabel(event);
        MAIN.post(() -> showConfirmDialog(act, emojiLabel, () -> {
            grantAllowOnce(event);
            reinvokeBus(composerBus, event);
        }));
        return true;
    }

    /**
     * Hooked at entry of the HotLike sender plugin {@code E8K(Capabilities, Vsc, 6tp, ComposerEvent)V}
     * as a secondary safety net for callers that bypass the static composer bus.
     */
    public static boolean shouldInterceptHotLikePlugin(
            final Object plugin,
            final Object caps,
            final Object vsc,
            final Object composerBus,
            final Object event) {
        if (!isHotLikeEvent(event)) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.CONFIRM_BEFORE_LIKE)) return false;
        if (isAllowedOnce(event, true)) return false;

        final Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return false;

        final String emojiLabel = extractHotLikeLabel(event);
        MAIN.post(() -> showConfirmDialog(act, emojiLabel, () -> {
            grantAllowOnce(event);
            reinvokePlugin(plugin, caps, vsc, composerBus, event);
        }));
        return true;
    }

    static boolean isHotLikeEvent(Object event) {
        return event != null && HOTLIKE_CLASS_NAME.equals(event.getClass().getName());
    }

    static void grantAllowOnce(Object event) {
        allowOnceEvent = event;
        allowOnceExpiresMs = System.currentTimeMillis() + 5_000L;
    }

    static boolean isAllowedOnce(Object event, boolean consume) {
        if (event == null) return false;
        Object allowed = allowOnceEvent;
        long exp = allowOnceExpiresMs;
        if (allowed == event && exp > 0L && System.currentTimeMillis() <= exp) {
            if (consume) {
                allowOnceEvent = null;
                allowOnceExpiresMs = 0L;
            }
            return true;
        }
        return false;
    }

    private static void showConfirmDialog(final Activity activity, final String label, final Runnable onConfirm) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            boolean light = MessengerSettings.resolveUiLight(activity);
            String title = MessengerI18n.t(
                    "Gửi biểu tượng " + label + "?",
                    "Send " + label + " reaction?");
            String msg = MessengerI18n.t(
                    "Bạn có chắc muốn gửi biểu tượng cảm xúc nhanh này vào đoạn chat không?",
                    "Do you want to send this quick reaction into the conversation?");
            new AlertDialog.Builder(activity,
                    light ? android.R.style.Theme_Material_Light_Dialog_Alert : android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(title)
                    .setMessage(msg)
                    .setPositiveButton(MessengerI18n.t("Gửi", "Send"), (d, w) -> {
                        try { onConfirm.run(); } catch (Throwable t) {
                            MessengerLogger.w("ConfirmBeforeLike re-dispatch failed: " + t.getMessage());
                        }
                    })
                    .setNegativeButton(MessengerI18n.t("Hủy", "Cancel"), null)
                    .show();
        } catch (Throwable t) {
            MessengerLogger.w("ConfirmBeforeLike dialog failed: " + t.getMessage());
        }
    }

    private static void reinvokeBus(Object composerBus, Object event) {
        if (composerBus == null || event == null || busClassName.isEmpty() || busMethodName.isEmpty()) return;
        try {
            ClassLoader cl = event.getClass().getClassLoader();
            Class<?> cls = AuroraReflectCache.findClass(cl, busClassName);
            if (cls == null) return;
            for (Method m : cls.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())
                        && busMethodName.equals(m.getName())
                        && m.getParameterTypes().length == 2
                        && m.getParameterTypes()[0].isInstance(composerBus)
                        && m.getParameterTypes()[1].isInstance(event)) {
                    m.setAccessible(true);
                    m.invoke(null, composerBus, event);
                    return;
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("reinvokeBus failed: " + t.getMessage());
        }
    }

    private static void reinvokePlugin(Object plugin, Object caps, Object vsc, Object composerBus, Object event) {
        if (plugin == null || event == null || pluginMethodName.isEmpty()) return;
        try {
            for (Method m : plugin.getClass().getDeclaredMethods()) {
                if (!Modifier.isStatic(m.getModifiers())
                        && pluginMethodName.equals(m.getName())
                        && m.getParameterTypes().length == 4) {
                    m.setAccessible(true);
                    m.invoke(plugin, caps, vsc, composerBus, event);
                    return;
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("reinvokePlugin failed: " + t.getMessage());
        }
    }

    private static String extractHotLikeLabel(Object event) {
        try {
            for (Field f : event.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) continue;
                f.setAccessible(true);
                String s = (String) f.get(event);
                if (s != null && !s.isEmpty() && s.length() <= 8
                        && !"HotLikeSendEvent".equals(s)
                        && !s.startsWith("com.facebook")) {
                    // Quick check: emojis typically contain non-ASCII chars
                    for (int i = 0; i < s.length(); i++) {
                        if (s.charAt(i) > 0x7F) return s;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return "👍";
    }

    static void clearTestState() {
        allowOnceEvent = null;
        allowOnceExpiresMs = 0L;
    }
}
