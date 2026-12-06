/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.NumberFormat;

import app.mix.extension.syncforreddit.chat.data.ChatRepository;

/** The participant card at the start of a request or archived private-message conversation. */
final class ChatPersonIntro {
    private ChatPersonIntro() {}

    static View create(Activity activity, String person, String avatarUrl, String peerId, String profileName) {
        LinearLayout intro = new LinearLayout(activity);
        intro.setOrientation(LinearLayout.VERTICAL);
        intro.setGravity(Gravity.CENTER_HORIZONTAL);
        intro.setPadding(Chat.dp(activity, 16), Chat.dp(activity, 24), Chat.dp(activity, 16), Chat.dp(activity, 32));
        ChatAvatar avatar = new ChatAvatar(activity, 80);
        avatar.bind(person, avatarUrl, peerId, true);
        intro.addView(avatar, new LinearLayout.LayoutParams(Chat.dp(activity, 80), Chat.dp(activity, 80)));
        TextView name = Chat.text(activity, 16, Typeface.NORMAL);
        name.setGravity(Gravity.CENTER);
        name.setText(person);
        name.setPadding(0, Chat.dp(activity, 12), 0, 0);
        intro.addView(name);
        TextView details = Chat.text(activity, 13, Typeface.NORMAL);
        details.setGravity(Gravity.CENTER);
        details.setTextColor(Chat.secondaryText(activity));
        details.setVisibility(View.GONE);
        intro.addView(details);
        if (profileName != null && !profileName.isEmpty() && !"[deleted]".equals(profileName)) {
            TextView profile = Chat.pill(activity, "View profile", false);
            profile.setOnClickListener(view -> Chat.openProfile(activity, profileName));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.topMargin = Chat.dp(activity, 12);
            intro.addView(profile, params);
            ChatRepository.profile(profileName, (found, error) -> {
                if (found == null || activity.isFinishing() || activity.isDestroyed()) return;
                details.setText(NumberFormat.getInstance().format(found.karma) + " karma · redditor for "
                        + age(found.created));
                details.setVisibility(View.VISIBLE);
                if (!found.avatar.isEmpty()) avatar.bind(person, found.avatar, peerId, true);
            });
        }
        return intro;
    }

    private static String age(long created) {
        long days = Math.max(0, (System.currentTimeMillis() / 1000 - created) / 86_400);
        long years = days / 365;
        long months = days % 365 / 30;
        if (years > 0) return months > 0 ? years + "y " + months + "m" : years + "y";
        return months > 0 ? months + "m" : days + "d";
    }
}
