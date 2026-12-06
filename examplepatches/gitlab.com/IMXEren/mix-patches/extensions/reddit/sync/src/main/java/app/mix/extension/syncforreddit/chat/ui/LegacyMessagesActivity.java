/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.chat.data.LegacyMessages;

/**
 * Private messages from before Reddit moved to chat, read only. Without a conversation it lists them,
 * with one it shows its messages.
 */
public final class LegacyMessagesActivity extends Activity {
    static final String CONVERSATION = "conversation";
    static final String MESSAGE = "message";
    /** The last loaded conversations, so opening one needs no second load. */
    private static List<LegacyMessages.Conversation> loaded = new ArrayList<>();
    private static String loadedFor;
    private static boolean loadedFull;
    /** A complete list is shown, so partial pages of a fresh load wait for it to finish. */
    private boolean full;

    private final List<LegacyMessages.Conversation> conversations = new ArrayList<>();
    private BaseAdapter adapter;
    private TextView status;
    /** Rows in loading shimmers while the list loads for the first time. */
    private LinearLayout skeleton;
    private static final int SKELETON_ROWS = 8;
    private String account;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        account = CurrentAccount.name();
        if (account == null) {
            finish();
            return;
        }
        String id = getIntent().getStringExtra(CONVERSATION);
        LegacyMessages.Conversation conversation = id == null ? null : find(id);
        if (id != null && conversation == null) {
            finish();
            return;
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Chat.background(this));
        String title = conversation == null ? "Legacy PMs"
                : conversation.subject.isEmpty() ? person(conversation) : conversation.subject;
        android.widget.ImageButton search = Chat.icon(this, "outline_search_24", "Search private messages");
        search.setOnClickListener(view -> {
            Intent intent = new Intent(this, ChatSearchActivity.class);
            intent.putExtra("legacy", true);
            if (conversation != null) intent.putExtra(CONVERSATION, conversation.id);
            startActivity(intent);
        });
        content.addView(Chat.withLoading(Chat.toolbar(this, title, view -> finish(), search)));
        status = Chat.text(this, 14, Typeface.NORMAL);
        status.setTextColor(Chat.secondaryText(this));
        status.setGravity(Gravity.CENTER_HORIZONTAL);
        status.setPadding(Chat.dp(this, 24), Chat.dp(this, 24), Chat.dp(this, 24), Chat.dp(this, 24));
        content.addView(status);
        skeleton = new LinearLayout(this);
        skeleton.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < SKELETON_ROWS; i++) skeleton.addView(ChatRow.placeholder(this));
        skeleton.setVisibility(View.GONE);
        content.addView(skeleton);
        ListView list = new ListView(this);
        list.setDivider(null);
        list.setSelector(android.R.color.transparent);
        list.setClipToPadding(false);
        content.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(content);
        Chat.fitWindow(this, content);
        if (conversation != null) showConversation(list, conversation);
        else showConversations(list);
    }

    static List<LegacyMessages.Conversation> snapshot(String account) {
        return account != null && account.equalsIgnoreCase(loadedFor) ? loaded : new ArrayList<>();
    }

    static boolean complete(String account) {
        return account != null && account.equalsIgnoreCase(loadedFor) && loadedFull;
    }

    private LegacyMessages.Conversation find(String id) {
        if (!account.equalsIgnoreCase(loadedFor)) return null;
        for (LegacyMessages.Conversation conversation : loaded)
            if (conversation.id.equals(id)) return conversation;
        return null;
    }

    private static String person(LegacyMessages.Conversation conversation) {
        return conversation.other == null ? "[deleted]" : conversation.other;
    }

    private void showConversations(ListView list) {
        adapter = new BaseAdapter() {
            @Override public int getCount() { return conversations.size(); }
            @Override public LegacyMessages.Conversation getItem(int position) { return conversations.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                LegacyMessages.Conversation conversation = getItem(position);
                ChatRow row = recycled == null ? new ChatRow(LegacyMessagesActivity.this) : (ChatRow) recycled.getTag();
                ChatRepository.Message newest = conversation.newest();
                String title = conversation.subject.isEmpty() ? person(conversation) : conversation.subject;
                String preview = (newest.mine ? "You" : person(conversation)) + ": " + newest.body.replace('\n', ' ');
                row.bindLegacy(title, preview, newest.timestamp, person(conversation));
                row.onClick(view -> {
                    Intent intent = new Intent(LegacyMessagesActivity.this, LegacyMessagesActivity.class);
                    intent.putExtra(CONVERSATION, conversation.id);
                    startActivity(intent);
                });
                return row.root;
            }
        };
        list.setAdapter(adapter);
        if (account.equalsIgnoreCase(loadedFor) && !loaded.isEmpty()) {
            full = loadedFull;
            show(loaded);
        } else {
            status.setVisibility(View.GONE);
            skeleton.setVisibility(View.VISIBLE);
            // Last time's full list, until the fresh one is complete.
            LegacyMessages.stored(account, (stored, done, error) -> {
                if (isFinishing() || isDestroyed() || full || stored.isEmpty()) return;
                full = true;
                remember(stored);
                show(stored);
            });
        }
        LegacyMessages.load(account, !full, (result, done, error) -> {
            if (isFinishing() || isDestroyed() || !account.equalsIgnoreCase(CurrentAccount.name())) return;
            // Pages fill the list in as they arrive, unless a full list is already shown.
            if (!done && full) return;
            if (error != null && result.isEmpty()) {
                if (conversations.isEmpty()) {
                    skeleton.setVisibility(View.GONE);
                    status.setText(error);
                    status.setVisibility(View.VISIBLE);
                }
                return;
            }
            if (done) {
                full = true;
                remember(result);
            }
            show(result);
        });
    }

    private void remember(List<LegacyMessages.Conversation> result) {
        cache(account, result, true);
    }

    static void cache(String account, List<LegacyMessages.Conversation> result, boolean complete) {
        loaded = result;
        loadedFor = account;
        loadedFull = complete;
    }

    private void show(List<LegacyMessages.Conversation> result) {
        conversations.clear();
        conversations.addAll(result);
        adapter.notifyDataSetChanged();
        skeleton.setVisibility(View.GONE);
        status.setText(conversations.isEmpty() ? "No private messages" : "");
        status.setVisibility(conversations.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showConversation(ListView list, LegacyMessages.Conversation conversation) {
        status.setVisibility(View.GONE);
        list.addHeaderView(ChatPersonIntro.create(this, person(conversation), null, null,
                conversation.other));
        List<Object> rows = new ArrayList<>();
        long previous = 0;
        for (ChatRepository.Message message : conversation.messages) {
            if (previous == 0 || !Chat.sameDay(previous, message.timestamp))
                rows.add(Chat.day(message.timestamp));
            rows.add(message);
            previous = message.timestamp;
        }
        list.setPadding(0, Chat.dp(this, 4), 0, Chat.dp(this, 16));
        // Built once per row, as the archive doesn't change, so scrolling back doesn't rebuild bubbles.
        View[] built = new View[rows.size()];
        list.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return rows.size(); }
            @Override public Object getItem(int position) { return rows.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                if (built[position] == null) built[position] = row(position);
                return built[position];
            }

            private View row(int position) {
                Object item = getItem(position);
                if (item instanceof String) return Chat.dayDivider(LegacyMessagesActivity.this, (String) item);
                ChatRepository.Message message = (ChatRepository.Message) item;
                Object before = position == 0 ? null : rows.get(position - 1);
                boolean first = !(before instanceof ChatRepository.Message)
                        || !((ChatRepository.Message) before).sender.equals(message.sender)
                        || message.timestamp - ((ChatRepository.Message) before).timestamp > 5 * 60_000L;
                return ChatBubble.create(LegacyMessagesActivity.this, message, "", first,
                        null, null, null);
            }
        });
        String target = getIntent().getStringExtra(MESSAGE);
        if (target == null) list.setSelection(list.getCount() - 1);
        else for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            if (row instanceof ChatRepository.Message && target.equals(((ChatRepository.Message) row).id)) {
                list.setSelectionFromTop(i + list.getHeaderViewsCount(), Chat.dp(this, 16));
                break;
            }
        }
    }
}
