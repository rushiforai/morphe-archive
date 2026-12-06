/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.notify;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** A chat notification's Mute action, and its dismissal. */
public final class ChatNotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String account = intent.getStringExtra(ChatNotifications.EXTRA_ACCOUNT);
        String room = intent.getStringExtra(ChatNotifications.EXTRA_ROOM);
        if (account == null || room == null) return;
        if (ChatNotifications.ACTION_MUTE.equals(intent.getAction())) ChatNotifications.mute(account, room);
        else if (ChatNotifications.ACTION_DISMISSED.equals(intent.getAction())) ChatNotifications.dismissed(account, room);
    }
}
