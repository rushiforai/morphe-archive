/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.chat.data.ChatRead;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.mix.extension.syncforreddit.CurrentAccount;

/** A dedicated room-settings screen; only confirmed server writes change the displayed state. */
public final class ChatRoomSettingsActivity extends Activity {
    private String account;
    private String roomId;
    private String title;
    private boolean pinned;
    private boolean muted;
    private Switch pinSwitch;
    private Switch muteSwitch;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        account = getIntent().getStringExtra("account");
        roomId = getIntent().getStringExtra("room_id");
        title = getIntent().getStringExtra("title");
        if (account == null || roomId == null || !account.equalsIgnoreCase(CurrentAccount.name())) {
            finish();
            return;
        }
        pinned = getIntent().getBooleanExtra("pinned", false);
        muted = getIntent().getBooleanExtra("muted", false);
        String kind = getIntent().getStringExtra("kind");
        boolean group = "private_group".equals(kind) || "reddit_modmail".equals(kind);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Chat.background(this));
        content.addView(Chat.withLoading(Chat.toolbar(this, group ? "Group chat settings" : "Chat settings",
                view -> finish())));
        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.addView(identity());
        body.addView(Chat.divider(this));
        // Switches move at once, and back if the server refuses.
        muteSwitch = toggle(body, "Mute notifications", muted, view -> {
            boolean before = muted;
            muted = !before;
            muteSwitch.setChecked(muted);
            ChatRepository.toggleMute(account, roomId, (value, error) -> {
                if (!current()) return;
                if (error != null) showStatus(error);
                muted = error != null || value == null ? before : value;
                muteSwitch.setChecked(muted);
            });
        });
        pinSwitch = toggle(body, "Pin chat", pinned, view -> {
            boolean before = pinned;
            pinned = !before;
            pinSwitch.setChecked(pinned);
            ChatRepository.togglePin(account, roomId, (value, error) -> {
                if (!current()) return;
                if (error != null) showStatus(error);
                pinned = error != null || value == null ? before : value;
                pinSwitch.setChecked(pinned);
            });
        });
        // The room's current setting can't be read with this session, so it's set explicitly.
        setting(body, "Persistent messaging", "When on, people can't delete messages they send",
                false, view -> new android.app.AlertDialog.Builder(this)
                        .setTitle("Persistent messaging")
                        .setMessage("When enabled, participants cannot delete messages. "
                                + "This changes the room for everyone.")
                        .setNegativeButton("Cancel", null)
                        .setNeutralButton("Disable", (dialog, which) -> persistence(false))
                        .setPositiveButton("Enable", (dialog, which) -> persistence(true)).show());
        setting(body, "Mark chat as read", null, false, view -> {
            ChatRead.markRead(this, account, roomId, System.currentTimeMillis());
            showStatus("Chat marked read");
            ChatRepository.markRoomRead(account, roomId, (timestamp, error) -> {
                if (current() && error != null) showStatus(error);
            });
        });
        setting(body, group ? "Leave chat" : "Hide chat",
                group ? "You leave the group; others keep their messages"
                        : "Keep the conversation, but remove it from your list",
                true, view -> new android.app.AlertDialog.Builder(this)
                        .setTitle(group ? "Leave chat?" : "Hide chat from your list?")
                        .setMessage(group ? "You will leave this group. Other members keep their messages."
                                : "The chat remains available if you open it again.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton(group ? "Leave" : "Hide", (dialog, which) -> {
                            // Closed at once. A refusal still says so, after the screen has gone.
                            android.content.Context app = getApplicationContext();
                            ChatRepository.Callback<Boolean> done = (result, error) -> {
                                if (error != null) android.widget.Toast.makeText(app, error,
                                        android.widget.Toast.LENGTH_SHORT).show();
                            };
                            finish();
                            if (group) ChatRepository.leaveRoom(account, roomId, done);
                            else ChatRepository.setHidden(account, roomId, true, done);
                        }).show());
        status = Chat.text(this, 13, android.graphics.Typeface.NORMAL);
        status.setTextColor(Chat.secondaryText(this));
        status.setPadding(Chat.dp(this, 20), Chat.dp(this, 14),
                Chat.dp(this, 20), Chat.dp(this, 14));
        body.addView(status);
        scroll.addView(body);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(content);
        Chat.fitWindow(this, content);
    }

    @Override protected void onResume() {
        super.onResume();
        if (!current()) finish();
    }

    private boolean current() {
        return !isFinishing() && account != null
                && account.equalsIgnoreCase(CurrentAccount.name());
    }

    private View identity() {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setGravity(Gravity.CENTER);
        wrapper.setPadding(0, Chat.dp(this, 24), 0, Chat.dp(this, 24));
        ChatAvatar avatar = new ChatAvatar(this, 80);
        avatar.bind(title, getIntent().getStringExtra("avatar"), ChatRepository.directPeer(roomId),
                "direct".equals(getIntent().getStringExtra("kind")));
        wrapper.addView(avatar, new LinearLayout.LayoutParams(Chat.dp(this, 80), Chat.dp(this, 80)));
        TextView name = Chat.text(this, 18, android.graphics.Typeface.BOLD);
        name.setText(title);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-2, -2);
        nameParams.topMargin = Chat.dp(this, 14);
        wrapper.addView(name, nameParams);
        return wrapper;
    }

    private LinearLayout setting(LinearLayout parent, String label, String detail, boolean destructive,
                                 View.OnClickListener action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Chat.dp(this, 20), Chat.dp(this, 14),
                Chat.dp(this, 20), Chat.dp(this, 14));
        row.setMinimumHeight(Chat.dp(this, 56));
        row.setBackground(Chat.themeDrawable(this, android.R.attr.selectableItemBackground));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = Chat.text(this, 16, android.graphics.Typeface.NORMAL);
        titleView.setText(label);
        if (destructive) titleView.setTextColor(Chat.DANGER);
        labels.addView(titleView);
        if (detail != null) {
            TextView subtitle = Chat.text(this, 13, android.graphics.Typeface.NORMAL);
            subtitle.setTextColor(Chat.secondaryText(this));
            subtitle.setText(detail);
            labels.addView(subtitle);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        row.setOnClickListener(action);
        parent.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    /** A switch row that shows only confirmed server state, so the switch itself isn't touchable. */
    private Switch toggle(LinearLayout parent, String label, boolean checked, View.OnClickListener action) {
        Switch toggle = new Switch(this);
        toggle.setChecked(checked);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        int[][] states = {{android.R.attr.state_checked}, {}};
        toggle.setThumbTintList(new ColorStateList(states,
                new int[]{Chat.accent(this), Chat.primaryText(this)}));
        toggle.setTrackTintList(new ColorStateList(states,
                new int[]{Chat.accent(this), Chat.secondaryText(this)}));
        setting(parent, label, null, false, action).addView(toggle);
        return toggle;
    }

    private void persistence(boolean enabled) {
        ChatRepository.setPersistence(account, roomId, enabled, (value, error) -> {
            if (!current()) return;
            showStatus(error != null ? error
                    : value ? "Persistent messaging enabled" : "Persistent messaging disabled");
        });
    }

    private void showStatus(String message) {
        if (status != null) status.setText(message);
    }
}
