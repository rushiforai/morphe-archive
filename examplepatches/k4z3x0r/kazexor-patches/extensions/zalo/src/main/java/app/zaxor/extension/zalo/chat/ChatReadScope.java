/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/** Per-request account and conversation guard, not a substitute for native access checks. */
final class ChatReadScope {
    private final Patch patch;
    private final String account;
    private final String conversation;

    private ChatReadScope(Patch patch, String account, String conversation) {
        this.patch = patch;
        this.account = account;
        this.conversation = conversation;
    }

    static ChatReadScope capture(Patch patch, String conversation) {
        String account = ZaloEnv.currentAccount(patch);
        if (!matchesAccount(account, account) || conversation == null || conversation.trim().isEmpty()) return null;
        return new ChatReadScope(patch, account, conversation);
    }

    boolean canRead(Context context, boolean authorized) {
        return context != null && matchesAccount(account, ZaloEnv.currentAccount(patch))
                && (authorized || !BiometricLock.locksChats(context) || !BiometricLock.isChatLocked(context, conversation));
    }

    static boolean matchesAccount(String expected, String current) {
        return expected != null && !expected.trim().isEmpty() && expected.equals(current);
    }
}
