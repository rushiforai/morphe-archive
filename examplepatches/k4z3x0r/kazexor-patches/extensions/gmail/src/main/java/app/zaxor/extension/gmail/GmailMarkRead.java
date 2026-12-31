/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailMarkRead.java
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0): org.ungoogled.gmail.MarkRead
// Modified by https://github.com/k4z3x0r/kazexor-patches
// Upgraded for Gmail X0R with live Settings toggle.

package app.zaxor.extension.gmail;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Parcelable;

import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings("unused")
public final class GmailMarkRead {

    private static final String SERVICE = "com.google.android.apps.gmail.libraries.intent.GmailIntentService";
    private static final String ACTION = "com.android.mail.action.MARK_READ_RESEND_NOTIFICATIONS";
    private static final int KEEP = 64;

    private static final Map<Integer, Object[]> CONVERSATIONS = new LinkedHashMap<Integer, Object[]>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Object[]> eldest) {
            return size() > KEEP;
        }
    };

    private GmailMarkRead() {
    }

    public static void remember(int id, Parcelable account, Parcelable folder, Uri conversation) {
        if (account == null || folder == null || conversation == null) return;
        synchronized (CONVERSATIONS) {
            CONVERSATIONS.put(id, new Object[]{account, folder, conversation});
        }
    }

    public static void add(Context context, int id, Notification notification, int icon, int label) {
        if (!GmailSettings.isActive(GmailPatchFeature.MARK_AS_READ_NOTIFICATION)) return;
        try {
            Object[] conversation;
            synchronized (CONVERSATIONS) {
                conversation = CONVERSATIONS.get(id);
            }
            if (conversation == null || notification == null || context == null) return;
            Intent intent = new Intent(ACTION)
                    .setComponent(new ComponentName(context, SERVICE))
                    .setData((Uri) conversation[2])
                    .putExtra("mail_account", (Parcelable) conversation[0])
                    .putExtra("folder", (Parcelable) conversation[1])
                    .putExtra("conversationUri", (Uri) conversation[2]);
            PendingIntent pending = PendingIntent.getService(context, id, intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            Notification.Action.Builder builder = new Notification.Action.Builder(
                    Icon.createWithResource(context, icon), context.getString(label), pending);
            if (Build.VERSION.SDK_INT >= 28) {
                builder.setSemanticAction(Notification.Action.SEMANTIC_ACTION_MARK_AS_READ);
            }
            Notification.Action action = builder.build();
            Notification.Action[] old = notification.actions == null ? new Notification.Action[0] : notification.actions;
            Notification.Action[] actions = new Notification.Action[old.length + 1];
            int at = Math.min(1, old.length);
            System.arraycopy(old, 0, actions, 0, at);
            actions[at] = action;
            System.arraycopy(old, at, actions, at + 1, old.length - at);
            notification.actions = actions;
        } catch (Throwable t) {
            GmailLogger.warn("GmailMarkRead", "Failed to add Mark-as-Read notification action", t);
        }
    }
}
