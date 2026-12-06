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
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.chat.data.ChatStore;
import app.mix.extension.syncforreddit.chat.data.LegacyMessages;

/** One results screen for chat rooms, their messages, and the read-only private-message archive. */
public final class ChatSearchActivity extends Activity {
    private static final int MAX_RESULTS = 500;
    private final Map<String, Hit> hits = new LinkedHashMap<>();
    private final List<Hit> visible = new ArrayList<>();
    private final List<LegacyMessages.Conversation> legacyMessages = new ArrayList<>();
    private final List<ChatRepository.Room> rooms = new ArrayList<>();
    private String account;
    private String roomId;
    private String conversationId;
    private boolean legacy;
    private boolean legacyReady;
    private EditText input;
    private TextView status;
    private BaseAdapter adapter;
    private int generation;

    private static final class Hit {
        final ChatRepository.Room room;
        final LegacyMessages.Conversation conversation;
        final ChatRepository.Message message;
        final String from;

        Hit(ChatRepository.Room room, LegacyMessages.Conversation conversation,
            ChatRepository.Message message, String from) {
            this.room = room;
            this.conversation = conversation;
            this.message = message;
            this.from = from;
        }

        String key() {
            String id = room == null ? conversation.id : room.id;
            return id + "/" + (message == null ? "" : message.id);
        }

        long timestamp() {
            return message == null ? room == null ? conversation.newest().timestamp : room.timestamp
                    : message.timestamp;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        account = CurrentAccount.name();
        if (account == null) { finish(); return; }
        legacy = getIntent().getBooleanExtra("legacy", false);
        roomId = getIntent().getStringExtra("room_id");
        conversationId = getIntent().getStringExtra(LegacyMessagesActivity.CONVERSATION);
        if (legacy) {
            legacyMessages.addAll(LegacyMessagesActivity.snapshot(account));
            legacyReady = LegacyMessagesActivity.complete(account);
            if (!legacyReady) LegacyMessages.stored(account, (saved, done, error) -> {
                if (isFinishing() || isDestroyed() || !account.equalsIgnoreCase(CurrentAccount.name())) return;
                if (!saved.isEmpty()) setLegacy(saved, true);
                else LegacyMessages.load(account, true, (loaded, complete, failure) -> {
                    if (!isFinishing() && !isDestroyed() && account.equalsIgnoreCase(CurrentAccount.name()))
                        setLegacy(loaded, complete);
                });
            });
        } else {
            rooms.addAll(ChatStore.rooms(account));
            if (roomId != null && room(roomId) == null) {
                String title = getIntent().getStringExtra("title");
                rooms.add(new ChatRepository.Room(roomId, title == null ? "Chat" : title, "", 0,
                        null, 0, null, "", false, false));
            }
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Chat.background(this));
        String title = legacy ? "Search private messages" : roomId == null ? "Search chats" : "Search this chat";
        content.addView(Chat.withLoading(Chat.toolbar(this, title, view -> finish())));
        input = Chat.input(this, "Search messages or people");
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setPadding(Chat.dp(this, 16), 0, Chat.dp(this, 16), 0);
        input.setBackground(Chat.rounded(this, Chat.raised(this), 20));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, Chat.dp(this, 44));
        searchParams.setMargins(Chat.dp(this, 16), Chat.dp(this, 8), Chat.dp(this, 16), Chat.dp(this, 8));
        content.addView(input, searchParams);
        status = Chat.text(this, 13, Typeface.NORMAL);
        status.setTextColor(Chat.secondaryText(this));
        status.setPadding(Chat.dp(this, 16), Chat.dp(this, 4), Chat.dp(this, 16), Chat.dp(this, 8));
        status.setText("Type to search");
        content.addView(status);
        ListView list = new ListView(this);
        list.setDivider(null);
        list.setSelector(android.R.color.transparent);
        adapter = new BaseAdapter() {
            @Override public int getCount() { return visible.size(); }
            @Override public Hit getItem(int position) { return visible.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                Hit hit = getItem(position);
                ChatRow row = recycled == null ? new ChatRow(ChatSearchActivity.this) : (ChatRow) recycled.getTag();
                String name = hit.conversation == null ? hit.room.title
                        : hit.conversation.subject.isEmpty() ? hit.conversation.other : hit.conversation.subject;
                if (name == null) name = "[deleted]";
                String preview = hit.message == null
                        ? hit.conversation == null ? hit.room.preview
                                : excerpt(hit.conversation.newest().body, query())
                        : hit.message.senderName + ": " + excerpt(hit.message.body, query());
                if (hit.conversation != null)
                    row.bindLegacy(name, preview, hit.timestamp(), hit.conversation.other);
                else row.bind(new ChatRepository.Room(hit.room.id, name, preview, hit.timestamp(),
                        hit.room.avatar, 0, null, hit.room.kind, false, false), 0);
                row.onClick(view -> open(hit));
                return row.root;
            }
        };
        list.setAdapter(adapter);
        content.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(content);
        Chat.fitWindow(this, content);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { search(false); }
            @Override public void afterTextChanged(Editable text) {}
        });
        input.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(input.getWindowToken(), 0);
            search(true);
            return true;
        });
        if (!legacy && roomId == null && rooms.isEmpty())
            ChatRepository.rooms(account, (loaded, error) -> {
                if (isFinishing() || isDestroyed() || !account.equalsIgnoreCase(CurrentAccount.name())) return;
                if (loaded != null) {
                    rooms.addAll(loaded);
                    search(false);
                }
            });
    }

    private void setLegacy(List<LegacyMessages.Conversation> found, boolean complete) {
        legacyReady = complete;
        legacyMessages.clear();
        legacyMessages.addAll(found);
        LegacyMessagesActivity.cache(account, found, complete);
        search(false);
    }

    private String query() { return input.getText().toString().trim().toLowerCase(Locale.ROOT); }

    private void search(boolean history) {
        int current = ++generation;
        String query = query();
        hits.clear();
        visible.clear();
        adapter.notifyDataSetChanged();
        if (query.isEmpty()) { status.setText("Type to search"); return; }
        if (legacy) {
            if (legacyMessages.isEmpty() && !legacyReady) {
                status.setText("Loading private messages…");
                return;
            }
            for (LegacyMessages.Conversation conversation : legacyMessages) {
                if (conversationId != null && !conversationId.equals(conversation.id)) continue;
                if (contains(conversation.subject, query) || contains(conversation.other, query))
                    add(new Hit(null, conversation, null, null));
                for (ChatRepository.Message message : conversation.messages)
                    if (matches(message, query)) add(new Hit(null, conversation, message, null));
            }
            render();
            status.setText(hits.size() >= MAX_RESULTS ? "First 500 results · narrow your search"
                    : visible.isEmpty() ? "No matching private messages" : "Private-message results");
            return;
        }
        if (roomId == null) for (ChatRepository.Room room : rooms)
            if (contains(room.title, query) || contains(room.sender, query))
                add(new Hit(room, null, null, null));
        ChatStore.search(account, roomId, query, (stored, error) -> {
            if (current != generation || isFinishing() || isDestroyed()) return;
            for (ChatStore.SearchHit hit : stored) {
                ChatRepository.Room room = room(hit.roomId);
                if (room != null) add(new Hit(room, null, hit.message, null));
            }
            render();
            status.setText(history ? "Searching older messages…" : visible.isEmpty()
                    ? "No saved matches · Press Search to include older messages"
                    : "Saved results · Press Search to include older messages");
            if (history) scan(current, query, 0, null);
        });
    }

    private void scan(int current, String query, int index, String from) {
        if (current != generation || isFinishing() || isDestroyed()) return;
        List<ChatRepository.Room> scope = new ArrayList<>();
        if (roomId != null) {
            ChatRepository.Room room = room(roomId);
            if (room != null) scope.add(room);
        } else scope.addAll(rooms);
        if (index >= scope.size() || hits.size() >= MAX_RESULTS) {
            status.setText(hits.size() >= MAX_RESULTS ? "First 500 results · narrow your search"
                    : visible.isEmpty() ? "No matching messages" : "Search complete");
            return;
        }
        ChatRepository.Room room = scope.get(index);
        status.setText("Searching older messages · " + (index + 1) + "/" + scope.size());
        ChatRepository.messages(account, room.id, from, false, (page, error) -> {
            if (current != generation || isFinishing() || isDestroyed()) return;
            if (!account.equalsIgnoreCase(CurrentAccount.name())) { finish(); return; }
            if (error != null) {
                status.setText("Could not search all chats · " + (index + 1) + "/" + scope.size());
                return;
            }
            for (ChatRepository.Message message : page.messages)
                if (matches(message, query)) add(new Hit(room, null, message, from));
            render();
            if (page.older == null || page.older.isEmpty() || page.older.equals(from))
                scan(current, query, index + 1, null);
            else scan(current, query, index, page.older);
        });
    }

    private ChatRepository.Room room(String id) {
        for (ChatRepository.Room room : rooms) if (room.id.equals(id)) return room;
        return null;
    }

    private void add(Hit hit) {
        if (hits.size() < MAX_RESULTS && !hits.containsKey(hit.key())) hits.put(hit.key(), hit);
    }

    private void render() {
        visible.clear();
        visible.addAll(hits.values());
        // Room matches first, then newest first.
        java.util.Collections.sort(visible, (a, b) -> a.message == null != (b.message == null)
                ? (a.message == null ? -1 : 1) : Long.compare(b.timestamp(), a.timestamp()));
        adapter.notifyDataSetChanged();
    }

    private void open(Hit hit) {
        if (hit.conversation != null) {
            Intent intent = new Intent(this, LegacyMessagesActivity.class);
            intent.putExtra(LegacyMessagesActivity.CONVERSATION, hit.conversation.id);
            if (hit.message != null) intent.putExtra(LegacyMessagesActivity.MESSAGE, hit.message.id);
            startActivity(intent);
            return;
        }
        Intent intent = new Intent(this, ChatThreadActivity.class);
        intent.putExtra("account", account);
        intent.putExtra("room_id", hit.room.id);
        intent.putExtra("title", hit.room.title);
        intent.putExtra("avatar", hit.room.avatar);
        intent.putExtra("kind", hit.room.kind);
        intent.putExtra("request", hit.room.isRequest());
        intent.putExtra(ChatRoomsActivity.EXTRA_ANSWERABLE, hit.room.isOpenRequest());
        if (hit.message != null) {
            intent.putExtra("search_id", hit.message.id);
            intent.putExtra("search_from", hit.from);
        }
        startActivity(intent);
    }

    private static boolean contains(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }

    private static boolean matches(ChatRepository.Message message, String query) {
        return contains(message.body, query) || contains(message.senderName, query);
    }

    private static String excerpt(String body, String query) {
        String plain = body.replaceAll("\\s+", " ").trim();
        if (plain.length() <= 110) return plain;
        int match = plain.toLowerCase(Locale.ROOT).indexOf(query);
        int start = Math.max(0, match < 0 ? 0 : match - 30);
        int end = Math.min(plain.length(), start + 110);
        return (start > 0 ? "…" : "") + plain.substring(start, end) + (end < plain.length() ? "…" : "");
    }

    @Override protected void onStop() {
        generation++;
        if (input != null && !legacy && !query().isEmpty())
            status.setText("Search paused · press Search to scan older messages");
        super.onStop();
    }
}
