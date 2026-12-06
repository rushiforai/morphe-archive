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
import android.widget.LinearLayout;
import android.widget.TextView;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;

/** A borderless room row: avatar, name with time, and a one-line sender-prefixed preview. */
final class ChatRow {
    private static final String NO_MESSAGES = "No messages yet";
    static final String PIN_ICON = "ic_pin_black_24dp";
    static final String MUTE_ICON = "ic_volume_mute_white_24dp";

    final LinearLayout root;
    private final ChatAvatar avatar;
    private final TextView title;
    private final TextView time;
    private final TextView preview;
    private final TextView badge;

    ChatRow(Context context) {
        root = new LinearLayout(context);
        root.setTag(this);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setBackgroundColor(Chat.background(context));
        root.setForeground(Chat.themeDrawable(context, android.R.attr.selectableItemBackground));
        root.setPadding(Chat.dp(context, 16), Chat.dp(context, 10),
                Chat.dp(context, 16), Chat.dp(context, 10));
        root.setMinimumHeight(Chat.dp(context, 68));

        avatar = new ChatAvatar(context, 40);
        root.addView(avatar, new LinearLayout.LayoutParams(Chat.dp(context, 40), Chat.dp(context, 40)));

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams labelsParams = new LinearLayout.LayoutParams(0, -2, 1);
        labelsParams.setMarginStart(Chat.dp(context, 12));
        root.addView(labels, labelsParams);

        LinearLayout heading = new LinearLayout(context);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        labels.addView(heading);
        title = Chat.line(context, 16, Typeface.NORMAL);
        heading.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        time = Chat.line(context, 13, Typeface.NORMAL);
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(-2, -2);
        timeParams.setMarginStart(Chat.dp(context, 8));
        heading.addView(time, timeParams);

        LinearLayout detail = new LinearLayout(context);
        detail.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, -2);
        detailParams.topMargin = Chat.dp(context, 2);
        labels.addView(detail, detailParams);
        preview = Chat.line(context, 14, Typeface.NORMAL);
        detail.addView(preview, new LinearLayout.LayoutParams(0, -2, 1));
        badge = Chat.line(context, 11, Typeface.BOLD);
        badge.setTextColor(Chat.background(context));
        badge.setGravity(Gravity.CENTER);
        badge.setMinWidth(Chat.dp(context, 18));
        badge.setMinHeight(Chat.dp(context, 18));
        badge.setPadding(Chat.dp(context, 5), 0, Chat.dp(context, 5), 0);
        badge.setBackground(Chat.rounded(context, Chat.accent(context), 9));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(-2, -2);
        badgeParams.setMarginStart(Chat.dp(context, 8));
        detail.addView(badge, badgeParams);
    }

    void bind(ChatRepository.Room room, int unread) {
        Context context = root.getContext();
        boolean bold = unread > 0;
        int primary = Chat.primaryText(context);
        int secondary = Chat.secondaryText(context);
        int style = bold ? Typeface.BOLD : Typeface.NORMAL;
        // A chat with new messages is bold throughout, and only its count is in the accent colour.
        int timeColor = bold ? primary : secondary;

        title.setText(room.title);
        Chat.style(title, style);
        title.setTextColor(primary);
        android.text.SpannableStringBuilder label = new android.text.SpannableStringBuilder();
        if (room.pinned) icon(label, context, PIN_ICON, timeColor);
        if (room.muted) icon(label, context, MUTE_ICON, timeColor);
        label.append(Chat.when(context, room.timestamp));
        time.setText(label);
        Chat.style(time, style);
        time.setTextColor(timeColor);
        preview.setText(previewText(room));
        Chat.style(preview, style);
        preview.setTextColor(bold ? primary : secondary);
        badge.setVisibility(bold ? View.VISIBLE : View.GONE);
        badge.setText(unread > 99 ? "99+" : Integer.toString(unread));
        String peer = ChatRepository.directPeer(room.id);
        if (peer == null && room.people.size() > 1) avatar.bindGroup(room.title, room.avatar, room.people);
        else avatar.bind(room.title, room.avatar, peer, "direct".equals(room.kind));
    }

    /** A legacy private message conversation, read so never bold, pictured by its [person]. */
    void bindLegacy(String subject, String last, long timestamp, String person) {
        Context context = root.getContext();
        title.setText(subject);
        Chat.style(title, Typeface.NORMAL);
        title.setTextColor(Chat.primaryText(context));
        time.setText(Chat.when(context, timestamp));
        Chat.style(time, Typeface.NORMAL);
        time.setTextColor(Chat.secondaryText(context));
        preview.setText(last);
        Chat.style(preview, Typeface.NORMAL);
        preview.setTextColor(Chat.secondaryText(context));
        badge.setVisibility(View.GONE);
        avatar.bind(person, null, null, true);
    }

    /** Sync's own pin or mute icon, sized to the time label, ahead of the time. */
    private void icon(android.text.SpannableStringBuilder label, Context context, String name, int color) {
        android.graphics.drawable.Drawable drawable = Chat.drawable(context, name, color);
        if (drawable == null) return;
        int size = Math.round(time.getTextSize());
        drawable.setBounds(0, 0, size, size);
        int start = label.length();
        label.append("\u00a0 ");
        label.setSpan(new android.text.style.ImageSpan(drawable, android.text.style.DynamicDrawableSpan.ALIGN_BASELINE),
                start, start + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private static String previewText(ChatRepository.Room room) {
        if (room.preview == null || room.preview.isEmpty()) return NO_MESSAGES;
        if (room.sender == null || room.sender.isEmpty()) return room.preview;
        String sender = room.sender.replaceFirst("(?i)^u/", "");
        if (sender.equalsIgnoreCase(CurrentAccount.name())) return "You: " + room.preview;
        if ("private_group".equals(room.kind) || "reddit_modmail".equals(room.kind))
            return sender + ": " + room.preview;
        return room.preview;
    }

    /** A row's shape in loading shimmers, shown while the list has nothing yet. */
    static View placeholder(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Chat.dp(context, 16), Chat.dp(context, 10), Chat.dp(context, 16), Chat.dp(context, 10));
        row.setMinimumHeight(Chat.dp(context, 68));
        int color = Chat.primaryText(context);
        View picture = new View(context);
        picture.setBackground(app.mix.extension.syncforreddit.ui.Shimmer.oval(color));
        row.addView(picture, new LinearLayout.LayoutParams(Chat.dp(context, 40), Chat.dp(context, 40)));
        LinearLayout lines = new LinearLayout(context);
        lines.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams linesParams = new LinearLayout.LayoutParams(0, -2, 1);
        linesParams.setMarginStart(Chat.dp(context, 12));
        row.addView(lines, linesParams);
        lines.addView(bar(context, color, 14, 0.55f));
        View second = bar(context, color, 12, 0.85f);
        ((LinearLayout.LayoutParams) second.getLayoutParams()).topMargin = Chat.dp(context, 8);
        lines.addView(second);
        return row;
    }

    /** A text line's shimmer, [heightDp] tall and [share] of the width. */
    private static View bar(Context context, int color, int heightDp, float share) {
        LinearLayout line = new LinearLayout(context);
        line.setLayoutParams(new LinearLayout.LayoutParams(-1, Chat.dp(context, heightDp)));
        View filled = new View(context);
        filled.setBackground(app.mix.extension.syncforreddit.ui.Shimmer.rounded(color, Chat.dp(context, 4)));
        line.addView(filled, new LinearLayout.LayoutParams(0, -1, share));
        line.addView(new View(context), new LinearLayout.LayoutParams(0, -1, 1 - share));
        return line;
    }

    void onClick(View.OnClickListener action) { root.setOnClickListener(action); }
    void onLongClick(View.OnLongClickListener action) { root.setOnLongClickListener(action); }
}
