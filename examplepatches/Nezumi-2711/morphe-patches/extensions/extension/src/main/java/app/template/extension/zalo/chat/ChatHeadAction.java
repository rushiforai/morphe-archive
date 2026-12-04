package app.template.extension.zalo.chat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

public final class ChatHeadAction {
    private ChatHeadAction() { }

    public static void registerMiniChatReceiver(Context context, BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            context.registerReceiver(receiver, filter);
        }
    }

    public static boolean canObservePosture(Context context) {
        boolean allowed = Build.VERSION.SDK_INT < 31 || context.isUiContext();
        if (!allowed) NezumiLog.i(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, "ChatHeadAction", "Skipping posture listener for non-UI context");
        return allowed;
    }
}
