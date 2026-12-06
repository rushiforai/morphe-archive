/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import app.mix.extension.syncforreddit.chat.data.ChatImages;
import app.mix.extension.syncforreddit.chat.data.ChatReactions;

/** One reaction: Reddit's animated Snoo emoji, or the plain emoji another client sent. */
final class ChatReactionView {
    private ChatReactionView() {}

    static View create(Context context, String key, int sizeDp) {
        String url = ChatReactions.imageUrl(key);
        int size = Chat.dp(context, sizeDp);
        if (url == null) {
            TextView emoji = Chat.line(context, sizeDp * 0.8f, Typeface.NORMAL);
            emoji.setText(key);
            emoji.setGravity(Gravity.CENTER);
            return emoji;
        }
        ImageView image = new ImageView(context);
        image.setLayoutParams(new android.widget.LinearLayout.LayoutParams(size, size));
        image.setContentDescription(ChatReactions.name(key));
        ChatImages.load(url, size, drawable -> {
            if (drawable != null) image.setImageDrawable(drawable);
        });
        return image;
    }
}
