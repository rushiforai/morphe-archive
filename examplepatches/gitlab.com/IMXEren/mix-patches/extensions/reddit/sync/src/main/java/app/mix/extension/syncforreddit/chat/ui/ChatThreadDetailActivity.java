/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;

import java.util.ArrayList;
import java.util.List;

public final class ChatThreadDetailActivity extends Activity {
    private final List<ChatRepository.Message> messages = new ArrayList<>();
    private BaseAdapter adapter;
    private TextView status;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        String account = CurrentAccount.name();
        String roomId = getIntent().getStringExtra("room_id");
        String rootId = getIntent().getStringExtra("root_id");
        String title = getIntent().getStringExtra("title");
        if (account == null || roomId == null || rootId == null) {
            finish();
            return;
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Chat.background(this));
        content.addView(Chat.withLoading(Chat.toolbar(this, title == null ? "Thread" : title, view -> finish())));
        status = Chat.text(this, 14, android.graphics.Typeface.NORMAL);
        status.setTextColor(Chat.secondaryText(this));
        status.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        status.setPadding(Chat.dp(this, 24), Chat.dp(this, 24),
                Chat.dp(this, 24), Chat.dp(this, 24));
        status.setText("Loading thread…");
        content.addView(status);
        ListView list = new ListView(this);
        list.setDivider(null);
        list.setSelector(android.R.color.transparent);
        list.setClipToPadding(false);
        list.setPadding(0, Chat.dp(this, 4), 0, Chat.dp(this, 16));
        adapter = new BaseAdapter() {
            @Override public int getCount() { return messages.size(); }
            @Override public ChatRepository.Message getItem(int position) {
                return messages.get(position);
            }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                ChatRepository.Message message = getItem(position);
                boolean first = position == 0 || !messages.get(position - 1).sender.equals(message.sender);
                return ChatBubble.create(ChatThreadDetailActivity.this, message, "",
                        first, null, null, null);
            }
        };
        list.setAdapter(adapter);
        content.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(content);
        Chat.fitWindow(this, content);
        ChatRepository.showLoading();
        ChatRepository.threadMessages(account, roomId, rootId, (result, error) -> {
            if (isFinishing() || isDestroyed() || !account.equalsIgnoreCase(CurrentAccount.name()))
                return;
            if (error != null) { status.setText(error); return; }
            messages.clear();
            if (result != null) messages.addAll(result);
            adapter.notifyDataSetChanged();
            status.setText(messages.isEmpty() ? "Thread has no messages" : "");
            status.setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
