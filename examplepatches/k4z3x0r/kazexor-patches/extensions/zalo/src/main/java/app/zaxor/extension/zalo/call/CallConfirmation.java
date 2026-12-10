/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.content.Context;
import android.os.SystemClock;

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

    private static volatile Object bypassChatView;
    private static volatile String bypassActionName;
    private static volatile long bypassAtMs;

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
            if (bypassChatView == chatView && actionName.equals(bypassActionName)
                    && now - bypassAtMs >= 0 && now - bypassAtMs <= BYPASS_WINDOW_MS) {
                bypassChatView = null;
                bypassActionName = null;
                return false;
            }
            Context context = extractContext(chatView);
            if (context == null || !isEnabled(context)) return false;

            boolean dark = ZaloUi.isDarkMode(context);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CONFIRM_BEFORE_CALL, context);
            String peerName = extractPeerName(chatView);
            String[] texts = buildDialogTexts(kind, peerName, vietnamese);

            ZaloUi.confirm(context, dark, texts[0], texts[1], texts[2], texts[3], null, () -> {
                bypassChatView = chatView;
                bypassActionName = actionName;
                bypassAtMs = SystemClock.uptimeMillis();
                try {
                    Class<?> enumType = ((Enum<?>) actionEnum).getDeclaringClass();
                    Method dispatch = findMethod(chatView.getClass(), dispatchMethodName(), enumType);
                    dispatch.invoke(chatView, actionEnum);
                } catch (ReflectiveOperationException | RuntimeException failure) {
                    bypassChatView = null;
                    bypassActionName = null;
                    ZaxorLog.e(Patch.CONFIRM_BEFORE_CALL, TAG, "confirmed call dispatch failed", failure);
                }
            });
            ZaxorLog.i(Patch.CONFIRM_BEFORE_CALL, TAG, "confirm shown kind=" + kind);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_BEFORE_CALL, TAG, "interceptChatAction failed", failure);
            return false;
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
}
