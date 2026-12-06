/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatStore;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;

/** New chat: add people by username, name the group when there's more than one, then create. */
public final class ChatNewActivity extends Activity {
    private static final int MIN_NAME = 3;
    // The homeserver's invite limit for a new room.
    private static final int MAX_PEOPLE = 8;

    private final List<String> recipients = new ArrayList<>();
    /** People recently chatted with one to one, newest first, offered while the username is empty. */
    private final List<ChatRepository.Room> recent = new ArrayList<>();
    private final List<ChatRepository.Room> suggestions = new ArrayList<>();
    private BaseAdapter suggestionAdapter;
    private ListView suggestionList;
    private String account;
    private EditText username;
    private EditText groupName;
    private LinearLayout chips;
    private TextView hint;
    private TextView create;
    private boolean creating;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        account = getIntent().getStringExtra("account");
        if (account == null || !account.equalsIgnoreCase(CurrentAccount.name())) {
            finish();
            return;
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Chat.background(this));
        create = Chat.pill(this, "Create", true);
        create.setOnClickListener(view -> confirm());
        LinearLayout.LayoutParams createParams = new LinearLayout.LayoutParams(-2, Chat.dp(this, 36));
        createParams.setMarginEnd(Chat.dp(this, 12));
        create.setLayoutParams(createParams);
        content.addView(Chat.withLoading(Chat.toolbar(this, "New chat", view -> finish(), create)));

        TextView intro = Chat.text(this, 14, Typeface.NORMAL);
        intro.setText("Add people by their Reddit username to chat with them.");
        intro.setTextColor(Chat.secondaryText(this));
        intro.setPadding(Chat.dp(this, 16), Chat.dp(this, 4), Chat.dp(this, 16), Chat.dp(this, 12));
        content.addView(intro);

        username = field("Add people", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        username.setImeOptions(EditorInfo.IME_ACTION_DONE);
        username.setOnEditorActionListener((view, action, event) -> {
            addRecipient();
            return true;
        });
        username.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable value) {
                int comma = value.toString().indexOf(',');
                if (comma >= 0) {
                    value.delete(comma, comma + 1);
                    addRecipient();
                }
                refresh();
            }
        });
        content.addView(username, fieldParams());

        hint = Chat.text(this, 13, Typeface.NORMAL);
        hint.setTextColor(Chat.secondaryText(this));
        hint.setPadding(Chat.dp(this, 20), Chat.dp(this, 8), Chat.dp(this, 20), Chat.dp(this, 8));
        content.addView(hint);

        HorizontalScrollView chipScroll = new HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chips = new LinearLayout(this);
        chips.setPadding(Chat.dp(this, 16), 0, Chat.dp(this, 16), Chat.dp(this, 8));
        chipScroll.addView(chips);
        content.addView(chipScroll);

        groupName = field("Group name", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        groupName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable value) { refresh(); }
        });
        content.addView(groupName, fieldParams());

        suggestionList = new ListView(this);
        suggestionList.setDivider(null);
        suggestionList.setSelector(android.R.color.transparent);
        suggestionAdapter = new BaseAdapter() {
            @Override public int getCount() { return suggestions.size(); }
            @Override public ChatRepository.Room getItem(int position) { return suggestions.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                return suggestion(getItem(position));
            }
        };
        suggestionList.setAdapter(suggestionAdapter);
        content.addView(suggestionList, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(content);
        Chat.fitWindow(this, content);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        username.requestFocus();
        refresh();
        // The chats list's saved rooms show at once, the live list then adds anything newer.
        showRecent(ChatStore.rooms(account));
        ChatRepository.rooms(account, (rooms, error) -> {
            if (rooms == null || isFinishing() || isDestroyed()) return;
            List<ChatRepository.Room> merged = new ArrayList<>();
            for (ChatRepository.Room room : rooms) {
                ChatRepository.Room cached = ChatStore.room(account, room.id);
                merged.add(cached == null || !room.title.equals(room.id) && !room.kind.isEmpty() ? room
                        : new ChatRepository.Room(room.id, room.title.equals(room.id) ? cached.title : room.title,
                        room.preview, Math.max(room.timestamp, cached.timestamp), room.avatar, 0, null,
                        room.kind.isEmpty() ? cached.kind : room.kind, false, false));
            }
            showRecent(merged);
        });
    }

    /** The one-to-one chats among [rooms], newest first. */
    private void showRecent(List<ChatRepository.Room> rooms) {
        recent.clear();
        java.util.Set<String> names = new java.util.HashSet<>();
        for (ChatRepository.Room room : rooms) {
            // Deleted accounts and unresolved ids can't be invited.
            // A chat of unknown kind named like a username is that person's, as groups are named or list several.
            boolean direct = "direct".equals(room.kind) || room.kind.isEmpty() && room.people.size() <= 1;
            if (!direct || room.isRequest() || !room.title.matches("[A-Za-z0-9_-]{3,20}")
                    || room.title.startsWith("t2_") || !names.add(room.title.toLowerCase(java.util.Locale.ROOT)))
                continue;
            recent.add(room);
        }
        java.util.Collections.sort(recent, (a, b) -> Long.compare(b.timestamp, a.timestamp));
        refresh();
        // Deleted accounts can't be invited. Their profile lookup, shared with the pictures, gives them away.
        for (ChatRepository.Room room : new ArrayList<>(recent))
            ChatRepository.profileAvatar(account, ChatRepository.directPeer(room.id), room.title, (avatar, error) -> {
                if (ChatRepository.DELETED_AVATAR.equals(avatar) && recent.remove(room)) refresh();
            });
    }

    private View suggestion(ChatRepository.Room room) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Chat.dp(this, 16), Chat.dp(this, 8), Chat.dp(this, 16), Chat.dp(this, 8));
        row.setBackground(Chat.themeDrawable(this, android.R.attr.selectableItemBackground));
        ChatAvatar avatar = new ChatAvatar(this, 40);
        avatar.bind(room.title, room.avatar, ChatRepository.directPeer(room.id), true);
        row.addView(avatar, new LinearLayout.LayoutParams(Chat.dp(this, 40), Chat.dp(this, 40)));
        TextView name = Chat.line(this, 16, Typeface.NORMAL);
        name.setText(room.title);
        name.setPadding(Chat.dp(this, 12), 0, 0, 0);
        row.addView(name);
        row.setOnClickListener(view -> {
            username.setText(room.title);
            addRecipient();
        });
        return row;
    }

    private EditText field(String hintText, int type) {
        EditText field = Chat.input(this, hintText);
        field.setSingleLine(true);
        field.setInputType(type);
        field.setPadding(Chat.dp(this, 16), 0, Chat.dp(this, 16), 0);
        field.setBackground(Chat.rounded(this, Chat.raised(this), 20));
        return field;
    }

    private LinearLayout.LayoutParams fieldParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, Chat.dp(this, 44));
        params.setMargins(Chat.dp(this, 16), Chat.dp(this, 4), Chat.dp(this, 16), Chat.dp(this, 4));
        return params;
    }

    private void addRecipient() {
        String name = username.getText().toString().trim().replaceFirst("(?i)^/?u/", "");
        if (name.length() < MIN_NAME) return;
        for (String existing : recipients) if (existing.equalsIgnoreCase(name)) name = null;
        if (name != null && !name.equalsIgnoreCase(account)) recipients.add(name);
        username.setText("");
        renderChips();
        refresh();
    }

    private void renderChips() {
        chips.removeAllViews();
        for (String name : recipients) {
            TextView chip = Chat.pill(this, name, false);
            chip.setTypeface(Typeface.DEFAULT);
            chip.setMinHeight(Chat.dp(this, 32));
            chip.setCompoundDrawablePadding(Chat.dp(this, 6));
            chip.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                    Chat.drawable(this, "outline_close_24", Chat.primaryText(this)), null);
            chip.setContentDescription("Remove " + name);
            chip.setOnClickListener(view -> {
                recipients.remove(name);
                renderChips();
                refresh();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.setMarginEnd(Chat.dp(this, 8));
            chips.addView(chip, params);
        }
    }

    /** Pending text counts as a recipient so a single direct chat needs no extra step. */
    private List<String> pending() {
        List<String> all = new ArrayList<>(recipients);
        String typed = username.getText().toString().trim().replaceFirst("(?i)^/?u/", "");
        boolean known = false;
        for (String name : all) known |= name.equalsIgnoreCase(typed);
        if (typed.length() >= MIN_NAME && !known && !typed.equalsIgnoreCase(account)) all.add(typed);
        return all;
    }

    private void refresh() {
        List<String> all = pending();
        boolean group = all.size() > 1;
        groupName.setVisibility(group ? View.VISIBLE : View.GONE);
        String typed = username.getText().toString().trim();
        hint.setText(typed.length() > 0 && typed.length() < MIN_NAME
                ? "Type at least " + MIN_NAME + " characters"
                : all.isEmpty() ? "Separate names with a comma to start a group"
                : all.size() > MAX_PEOPLE ? "A group can start with at most " + MAX_PEOPLE + " people"
                : group ? "Group chat with " + all.size() + " people" : "Direct chat with " + all.get(0));
        boolean ready = !creating && !all.isEmpty() && all.size() <= MAX_PEOPLE
                && (!group || !groupName.getText().toString().trim().isEmpty());
        create.setEnabled(ready);
        create.setAlpha(ready ? 1f : 0.4f);
        suggestions.clear();
        if (typed.isEmpty() && all.size() < MAX_PEOPLE) for (ChatRepository.Room room : recent) {
            boolean added = false;
            for (String name : recipients) added |= name.equalsIgnoreCase(room.title);
            if (!added) suggestions.add(room);
        }
        if (suggestionAdapter != null) suggestionAdapter.notifyDataSetChanged();
    }

    private void confirm() {
        List<String> all = pending();
        if (all.isEmpty()) return;
        String title = groupName.getText().toString().trim();
        new AlertDialog.Builder(this).setTitle("Start chat?")
                .setMessage("Invite " + TextUtils.join(", ", all)
                        + (all.size() == 1 ? " to a direct chat?" : " to the group “" + title + "”?"))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Create", (dialog, which) -> createRoom(all, title))
                .show();
    }

    private void createRoom(List<String> all, String title) {
        creating = true;
        refresh();
        ChatRepository.createRoom(account, all, title, (id, error) -> {
            creating = false;
            if (isFinishing() || isDestroyed()) return;
            if (error != null) {
                refresh();
                android.widget.Toast.makeText(this, error, android.widget.Toast.LENGTH_LONG).show();
                return;
            }
            Intent intent = new Intent(this, ChatThreadActivity.class);
            intent.putExtra("account", account);
            intent.putExtra("room_id", id);
            intent.putExtra("title", all.size() == 1 ? all.get(0) : title);
            intent.putExtra("kind", all.size() == 1 ? "direct" : "private_group");
            startActivity(intent);
            finish();
        });
    }
}
