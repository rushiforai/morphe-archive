/*
 * Copyright (C) 2026 Jellyfinsta / HushGram contributors
 *
 * Derived from SysAdminDoc/HushGram PreviewMessages (GPLv3).
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.direct;

import java.util.List;

/**
 * Runtime bridges read and written at patch time by {@code PreviewChatsPatch}.
 * Every method returns a safe fallback or no-ops until its body is populated by the patcher.
 */
@SuppressWarnings({"unused", "SameReturnValue"})
public final class PreviewMessages {
    private PreviewMessages() {}

    public static List<Object> messages(Object session, Object key, boolean sorted) {
        return null;
    }

    public static void send(Object session, Object key, String text, String spare) {}

    public static String accountId(Object session) {
        return null;
    }

    public static String threadId(Object key) {
        return null;
    }

    public static void sendSeen(
            Object session,
            Object disappearing,
            String threadId,
            String messageId,
            String senderId
    ) {}

    public static void markUnread(Object session, Object key, boolean unread) {}

    public static boolean hasMarkReadHooks() {
        return false;
    }

    public static boolean isMessage(Object candidate) {
        return false;
    }

    public static String id(Object message) {
        return null;
    }

    public static String sender(Object message) {
        return null;
    }

    public static String text(Object message) {
        return null;
    }

    public static String time(Object message) {
        return null;
    }

    public static String kind(Object message) {
        return null;
    }

    public static boolean sentByViewer(Object message) {
        return false;
    }

    public static boolean canOpenThread() {
        return false;
    }

    public static boolean openThread(
            Object activity,
            Object analyticsModule,
            Object session,
            Object key
    ) {
        return false;
    }
}
