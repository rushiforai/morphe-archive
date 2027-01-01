/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public final class ChatEntry {
    private ChatEntry() {}

    public static boolean blockEditorImage(View editor) {
        Context context = editor.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity))
            context = ((ContextWrapper) context).getBaseContext();
        return context instanceof ChatThreadActivity;
    }

    /**
     * Turns the Inbox's "New message" chip into Chat, as a private message now starts a chat anyway.
     * The chip keeps Sync's own look, and New chat inside Chat takes its place.
     */
    public static void install(ViewGroup group) {
        Context context = group.getContext();
        View chip = group.findViewById(Chat.resOrZero(context, "id", "chip_message"));
        if (chip instanceof TextView) {
            int icon = Chat.resOrZero(context, "drawable", "outline_forum_24");
            if (icon != 0) chipIcon(chip, icon);
            ChatBadges.chip((TextView) chip);
        }
    }

    /** Replaces the chip's "New message" action, opening Chat. */
    public static void open(View chip) {
        Context context = chip.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity))
            context = ((ContextWrapper) context).getBaseContext();
        if (context instanceof Activity) context.startActivity(new Intent(context, ChatRoomsActivity.class));
    }

    /** Builds the notification route without using Sync's no-history launcher activity as a parent. */
    public static Intent[] notificationStack(Context context, Intent screen, boolean switchedAccount) {
        Intent home = new Intent().setClassName(context,
                "com.laurencedawson.reddit_sync.ui.activities.MainActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | (switchedAccount ? Intent.FLAG_ACTIVITY_CLEAR_TASK
                        : Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        if (ChatRoomsActivity.class.getName().equals(screen.getComponent().getClassName()))
            return new Intent[]{home, screen};
        return new Intent[]{home, new Intent(context, ChatRoomsActivity.class), screen};
    }

    /** Sets a chip's icon the way Sync sets its section chip's. Filled in by the patch. */
    public static void chipIcon(View chip, int icon) {
        throw new UnsupportedOperationException();
    }
}
