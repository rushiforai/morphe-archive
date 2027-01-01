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
import android.os.Handler;
import android.os.Looper;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import android.widget.BaseAdapter;

import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatFeed;
import app.mix.extension.syncforreddit.chat.data.ChatStore;
import app.mix.extension.syncforreddit.chat.data.ChatRead;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.settings.SyncPreferences;

/** Chats home: Messages, Requests and Threads, laid out like Reddit's Chats tab in Sync's colours. */
public final class ChatRoomsActivity extends Activity {
    private static final int RESOLVE_GAP_MS = 350;
    private static final int MESSAGES = 0;
    private static final int REQUESTS = 1;
    /** Opens on the Requests tab. */
    public static final String EXTRA_REQUESTS = "requests";
    /** A request that can still be accepted or ignored. */
    static final String EXTRA_ANSWERABLE = "answerable";
    private static final int THREADS = 2;
    private static final String[] FILTERS = {"Direct", "Groups", "Modmail", "Unread"};
    /** Requests waiting for an answer, turned down by leaving, and hidden, as Ignore does. */
    private static final String[] REQUEST_FILTERS = {"Open", "Closed", "Hidden"};
    private static final boolean[] REQUEST_DEFAULTS = {true, false, false};
    private static final int UNREAD = 3;
    private static final String ACCEPT_ICON = "outline_person_add_24";
    private static final String[] TAB_ICONS = {"outline_mode_comment_24", "outline_person_add_24", "outline_forum_24"};
    private static final String IGNORE_ICON = "outline_close_24";

    private final List<ChatRepository.Room> rooms = new ArrayList<>();
    private final List<ChatRepository.Room> visibleRooms = new ArrayList<>();
    private final List<ChatRepository.ThreadInfo> threads = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    // Changes that come together, such as a message and its read, refresh the list once.
    private static final long LIVE_SETTLE_MS = 400;
    private final Runnable liveRefresh = this::load;
    /**
     * New messages and reads, as they happen, update their rows in place. A new chat, one left, pinned
     * or hidden loads the list again.
     */
    private final ChatFeed.Listener live = changes -> {
        if (!changes.structure && update(changes)) return;
        handler.removeCallbacks(liveRefresh);
        handler.postDelayed(liveRefresh, LIVE_SETTLE_MS);
    };

    /** Applies [changes] to the rows they touch. False when a chat isn't listed yet. */
    private boolean update(ChatFeed.Changes changes) {
        java.util.Set<String> touched = new java.util.HashSet<>(changes.latest.keySet());
        touched.addAll(changes.unread.keySet());
        if (touched.isEmpty()) return true;
        java.util.Map<String, Integer> index = new java.util.HashMap<>();
        for (int i = 0; i < rooms.size(); i++) index.put(rooms.get(i).id, i);
        for (String id : touched) if (!index.containsKey(id)) return false;
        String visibleId = visibleRoom();
        int top = list.getChildCount() == 0 ? list.getPaddingTop() : list.getChildAt(0).getTop();
        for (String id : touched) {
            int position = index.get(id);
            ChatRepository.Room room = rooms.get(position)
                    .changed(changes.latest.get(id), changes.unread.get(id), account);
            rooms.set(position, room);
            ChatStore.put(account, room);
        }
        sortRooms();
        filterRooms();
        restorePosition(visibleId, top);
        ChatBadges.update(totalUnread());
        return true;
    }
    private final TextView[] tabs = new TextView[3];
    private ChatSwipe.Action pinAction;
    private ChatSwipe.Action unpinAction;
    private ChatSwipe.Action muteAction;
    private ChatSwipe.Action unmuteAction;
    private ChatSwipe.Action acceptAction;
    private ChatSwipe.Action ignoreAction;
    private BaseAdapter adapter;
    private BaseAdapter threadAdapter;
    private TextView status;
    /** Rows in loading shimmers, shown instead of a message while a list loads for the first time. */
    private LinearLayout skeleton;
    private static final int SKELETON_ROWS = 8;
    /** One dismissable chip per filter changed from its default, in a row that scrolls sideways. */
    private LinearLayout filterChips;
    private View filterRow;

    private View createButton;
    private ChatQuickReturn quickReturn;
    private boolean autohide;
    private static final String SYNC_TOOLBAR_AUTOHIDE = "toolbar_autohide_preference";
    private static final String SYNC_FAB_AUTOHIDE = "main_fab_hide";
    // Sync's own default for both, from its settings screen.
    private static final boolean SYNC_AUTOHIDE_DEFAULT = true;
    private ListView list;
    private ListView threadList;

    private String account;
    private boolean refreshing;
    private int resolveGeneration;
    /** Shown chat kinds, all by default, and Unread, off by default, which narrows them further. */
    private final boolean[] filters = defaultFilters();
    private final boolean[] requestFilters = REQUEST_DEFAULTS.clone();
    private int tab;
    /** This screen lists only the requests Reddit marks as possibly spam, like its "Additional requests". */
    private boolean additional;
    private View additionalRow;

    private TextView additionalCount;

    @Override
    public void finish() {
        // Not when switching accounts, which already restarts Sync under this screen.
        if (account != null) Chat.backToSync(this);
        super.finish();
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        // A request notification for another account opens Requests after switching to that account.
        if (state == null && AccountSwitch.openAs(this, getIntent())) return;
        account = CurrentAccount.name();
        additional = getIntent().getBooleanExtra("additional", false);
        int accent = Chat.accent(this);
        pinAction = new ChatSwipe.Action("Pin", ChatRow.PIN_ICON, accent);
        unpinAction = new ChatSwipe.Action("Unpin", ChatRow.PIN_ICON, accent);
        muteAction = new ChatSwipe.Action("Mute", ChatRow.MUTE_ICON, accent);
        unmuteAction = new ChatSwipe.Action("Unmute", ChatRow.MUTE_ICON, accent);
        acceptAction = new ChatSwipe.Action("Accept", ACCEPT_ICON, accent);
        ignoreAction = new ChatSwipe.Action("Ignore", IGNORE_ICON, Chat.DANGER);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setFocusableInTouchMode(true);
        content.setBackgroundColor(Chat.background(this));

        ImageButton searchButton = Chat.icon(this, "outline_search_24", "Search chats");
        searchButton.setOnClickListener(view -> startActivity(new Intent(this, ChatSearchActivity.class)));
        ImageButton more = Chat.icon(this, "outline_more_vert_24", "More options");
        more.setOnClickListener(view -> overflow());
        // Everything above the lists, which slides away as they scroll.
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackgroundColor(Chat.background(this));
        if (additional) header.addView(Chat.withLoading(Chat.toolbar(this, "Additional requests", view -> finish())));
        else header.addView(Chat.withLoading(Chat.toolbar(this, "Chats", view -> finish(), searchButton, more)));

        View tabRow = tabRow();
        if (additional) tabRow.setVisibility(View.GONE);
        header.addView(tabRow);
        header.addView(additionalRow());

        filterChips = new LinearLayout(this);
        filterChips.setPadding(Chat.dp(this, 16), 0, Chat.dp(this, 16), 0);
        android.widget.HorizontalScrollView filterScroll = new android.widget.HorizontalScrollView(this);
        filterScroll.setHorizontalScrollBarEnabled(false);
        filterScroll.addView(filterChips);
        filterRow = filterScroll;
        LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(-1, -2);
        chipParams.setMargins(0, 0, 0, Chat.dp(this, 4));
        header.addView(filterRow, chipParams);

        status = Chat.text(this, 14, Typeface.NORMAL);
        status.setTextColor(Chat.secondaryText(this));
        status.setGravity(Gravity.CENTER_HORIZONTAL);
        status.setPadding(Chat.dp(this, 24), Chat.dp(this, 24), Chat.dp(this, 24), Chat.dp(this, 24));
        header.addView(status);
        skeleton = new LinearLayout(this);
        skeleton.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < SKELETON_ROWS; i++) skeleton.addView(ChatRow.placeholder(this));
        skeleton.setVisibility(View.GONE);
        header.addView(skeleton);
        FrameLayout body = new FrameLayout(this);
        list = list();
        adapter = new BaseAdapter() {
            @Override public int getCount() { return visibleRooms.size(); }
            @Override public ChatRepository.Room getItem(int position) { return visibleRooms.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                ChatRepository.Room room = getItem(position);
                ChatSwipe swipe = recycled == null ? new ChatSwipe(ChatRoomsActivity.this) : (ChatSwipe) recycled;
                ChatRow row = swipe.row() == null ? new ChatRow(ChatRoomsActivity.this) : swipe.row();
                // Closed and hidden requests can no longer be answered, so they don't swipe.
                if (room.isRequest()) swipe.bind(row, acceptAction, ignoreAction,
                        room.isOpenRequest() ? right -> respondToRequest(room.id, right) : null);
                else swipe.bind(row, room.pinned ? unpinAction : pinAction, room.muted ? unmuteAction : muteAction,
                        right -> roomSwipe(room, right));
                row.bind(room, unread(room));
                row.onClick(view -> open(room));
                row.onLongClick(view -> {
                    roomActions(room);
                    return true;
                });
                return swipe;
            }
        };
        list.setAdapter(adapter);
        body.addView(list, new FrameLayout.LayoutParams(-1, -1));

        threadList = list();
        threadAdapter = new BaseAdapter() {
            @Override public int getCount() { return threads.size(); }
            @Override public ChatRepository.ThreadInfo getItem(int position) { return threads.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                ChatRepository.ThreadInfo thread = getItem(position);
                ChatRow row = recycled == null ? new ChatRow(ChatRoomsActivity.this) : (ChatRow) recycled.getTag();
                ChatRepository.Room room = room(thread.roomId);
                row.bind(new ChatRepository.Room(thread.roomId, room == null ? thread.title : room.title,
                        "View thread replies", thread.timestamp, room == null ? thread.avatar : room.avatar,
                        0, null, room == null ? "thread" : room.kind, false, false), 0);
                row.onClick(view -> openThread(thread));
                return row.root;
            }
        };
        threadList.setAdapter(threadAdapter);
        body.addView(threadList, new FrameLayout.LayoutParams(-1, -1));

        // Sync's own button, so its shape and colours match the rest of Sync.
        android.widget.ImageView create = app.mix.extension.syncforreddit.SyncViews.fab(this);
        create.setImageResource(Chat.resOrZero(this, "drawable", "outline_edit_24"));
        create.setContentDescription("New chat");
        create.setOnClickListener(view -> newChat());
        FrameLayout.LayoutParams createParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.BOTTOM);
        createParams.setMargins(0, 0, Chat.dp(this, 24), Chat.dp(this, 24));
        body.addView(create, createParams);
        createButton = create;
        body.addView(header, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
        // Follows Sync's own Autohide Toolbar and Autohide FAB settings.
        android.content.SharedPreferences settings = SyncPreferences.active();
        quickReturn = new ChatQuickReturn(header,
                settings.getBoolean(SYNC_FAB_AUTOHIDE, SYNC_AUTOHIDE_DEFAULT) ? create : null, list, threadList);
        autohide = settings.getBoolean(SYNC_TOOLBAR_AUTOHIDE, SYNC_AUTOHIDE_DEFAULT);
        quickReturn.setEnabled(autohide);
        content.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(content);

        Chat.fitWindow(this, content);
        content.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        selectTab(additional || getIntent().getBooleanExtra(EXTRA_REQUESTS, false) ? REQUESTS : MESSAGES);
        // The chats shown last time, at once, while the sync brings them up to date.
        if (account != null) {
            rooms.addAll(ChatStore.rooms(account));
            sortRooms();
            filterRooms();
            ChatBadges.update(totalUnread());
        }
        if (account == null) awaitAccount(0);
        else load();
    }

    private ListView list() {
        ListView view = new ListView(this);
        view.setDivider(null);
        view.setSelector(android.R.color.transparent);
        view.setClipToPadding(false);
        view.setPadding(0, 0, 0, Chat.dp(this, 84));
        return view;
    }

    private View tabRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Chat.dp(this, 4), 0, Chat.dp(this, 8));
        ImageButton filter = Chat.icon(this, "outline_filter_list_24", "Filter chats");
        filter.setOnClickListener(view -> chooseFilter());
        // The filter button and chips scroll sideways together when they don't fit.
        LinearLayout chips = new LinearLayout(this);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        chips.setPaddingRelative(Chat.dp(this, 8), 0, Chat.dp(this, 16), 0);
        chips.addView(filter);
        String[] labels = {"Messages", "Requests", "Threads"};
        for (int i = 0; i < labels.length; i++) {
            int index = i;
            TextView pill = Chat.chip(this, labels[i], false);
            Chat.chipIcon(pill, TAB_ICONS[i]);
            pill.setOnClickListener(view -> selectTab(index));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, Chat.dp(this, 40));
            params.setMarginStart(Chat.dp(this, i == 0 ? 4 : 6));
            chips.addView(pill, params);
            tabs[i] = pill;
        }
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(chips);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -2, 1));
        return row;
    }

    /**
     * Messages shows how many chats have unread messages and Requests how many requests are waiting,
     * each in the accent colour, like Reddit's badges.
     */
    private void updateTabBadges() {
        if (tabs[REQUESTS] == null) return;
        int unreadChats = 0;
        int waiting = 0;
        int possiblySpam = 0;
        for (ChatRepository.Room room : rooms) {
            if (ChatRepository.SPAM_REQUEST.equals(room.kind)) possiblySpam++;
            if (room.isRequest()) waiting += unread(room);
            else if (unread(room) > 0) unreadChats++;
        }
        additionalCount.setText(String.valueOf(possiblySpam));
        badge(MESSAGES, "Messages", unreadChats);
        // Additional requests not yet looked at count towards Requests too.
        badge(REQUESTS, "Requests", waiting);
    }

    /** Labels the tab [index] [name], with [count] in a badge when there is any. */
    private void badge(int index, String name, int count) {
        if (count == 0) {
            tabs[index].setText(name);
            if (tab != index) Chat.style(tabs[index], Typeface.NORMAL);
            return;
        }
        String number = count > 99 ? "99+" : String.valueOf(count);
        android.text.SpannableString label = new android.text.SpannableString(name + " " + number);
        label.setSpan(new CountBadge(Chat.accent(this), Chat.background(this)), label.length() - number.length(),
                label.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tabs[index].setText(label);
        // A count makes the whole tab bold, with only the badge in the accent colour.
        if (tab != index) Chat.style(tabs[index], Typeface.BOLD);
    }

    /** Leads from Requests to the requests Reddit marks as possibly spam, with how many there are. */
    private View additionalRow() {
        additionalCount = Chat.line(this, 14, Typeface.NORMAL);
        additionalRow = linkRow("Additional requests", additionalCount, view -> {
            Intent intent = new Intent(this, ChatRoomsActivity.class);
            intent.putExtra("additional", true);
            startActivity(intent);
        });
        return additionalRow;
    }

    /** A row naming another list, with an optional [count], that opens it. */
    private View linkRow(String name, TextView count, View.OnClickListener open) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Chat.dp(this, 52));
        row.setPadding(Chat.dp(this, 16), 0, Chat.dp(this, 8), 0);
        TextView label = Chat.line(this, 16, Typeface.NORMAL);
        label.setText(name);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        if (count != null) {
            count.setTextColor(Chat.secondaryText(this));
            row.addView(count);
        }
        android.widget.ImageView next = new android.widget.ImageView(this);
        next.setImageDrawable(Chat.drawable(this, "material_ic_keyboard_arrow_right_black_24dp", Chat.secondaryText(this)));
        row.addView(next, new LinearLayout.LayoutParams(Chat.dp(this, 24), Chat.dp(this, 24)));
        row.setBackground(Chat.themeDrawable(this, android.R.attr.selectableItemBackground));
        row.setOnClickListener(open);
        row.setVisibility(View.GONE);
        return row;
    }

    private void selectTab(int selected) {
        tab = selected;
        if (quickReturn != null) quickReturn.show();
        for (int i = 0; i < tabs.length; i++) {
            boolean active = i == selected;
            Chat.select(tabs[i], active);
            Chat.style(tabs[i], active ? Typeface.BOLD : Typeface.NORMAL);
        }
        updateTabBadges();
        additionalRow.setVisibility(selected == REQUESTS && !additional ? View.VISIBLE : View.GONE);

        boolean messages = selected == MESSAGES;
        list.setVisibility(selected == THREADS ? View.GONE : View.VISIBLE);
        threadList.setVisibility(selected == THREADS ? View.VISIBLE : View.GONE);
        createButton.setVisibility(messages ? View.VISIBLE : View.GONE);

        applyFilters();
        if (selected == THREADS) {
            if (threads.isEmpty()) {
                showLoading();
                ChatRepository.showLoading();
            }
            loadThreads();
        } else filterRooms();
    }

    private void loadThreads() {
        if (account == null) {
            showStatus("Select a Reddit account first");
            return;
        }
        ChatRepository.threads(account, (result, error) -> {
            if (isFinishing() || isDestroyed() || !account.equalsIgnoreCase(CurrentAccount.name())) return;
            if (tab != THREADS) return;
            if (error != null) {
                showStatus(error);
                return;
            }
            threads.clear();
            if (result != null) threads.addAll(result);
            threadAdapter.notifyDataSetChanged();
            showStatus(threads.isEmpty() ? "No threads yet\nReplies in threads you take part in show up here" : "");
        });
    }

    /** The thread list carries only room ids, so names come from the rooms already loaded. */
    private ChatRepository.Room room(String id) {
        for (ChatRepository.Room room : rooms) if (room.id.equals(id)) return room;
        return null;
    }

    private void openThread(ChatRepository.ThreadInfo thread) {
        ChatRepository.Room room = room(thread.roomId);
        Intent intent = new Intent(this, ChatThreadDetailActivity.class);
        intent.putExtra("room_id", thread.roomId);
        intent.putExtra("root_id", thread.rootId);
        intent.putExtra("title", room == null ? thread.title : room.title);
        intent.putExtra("avatar", thread.avatar);
        startActivity(intent);
    }

    private void chooseFilter() {
        ChatSheet sheet = new ChatSheet(this, "Show");
        boolean requests = tab == REQUESTS;
        String[] names = requests ? REQUEST_FILTERS : FILTERS;
        boolean[] shown = requests ? requestFilters : filters;
        for (int i = 0; i < names.length; i++) {
            int index = i;
            sheet.check(names[i], shown[i], checked -> {
                shown[index] = checked;
                applyFilters();
            });
        }
        sheet.show();
    }

    private static boolean[] defaultFilters() {
        boolean[] defaults = new boolean[FILTERS.length];
        java.util.Arrays.fill(defaults, 0, UNREAD, true);
        return defaults;
    }

    private void applyFilters() {
        boolean requests = tab == REQUESTS;
        String[] names = requests ? REQUEST_FILTERS : FILTERS;
        boolean[] shown = requests ? requestFilters : filters;
        boolean[] defaults = requests ? REQUEST_DEFAULTS : defaultFilters();
        filterChips.removeAllViews();
        for (int i = 0; i < names.length; i++) {
            if (shown[i] == defaults[i]) continue;
            int index = i;
            // A filter on by default and switched off reads as its negation.
            filterChips.addView(filterChip(shown[i] ? names[i] : "Not " + names[i], () -> {
                shown[index] = defaults[index];
                applyFilters();
            }));
        }
        filterRow.setVisibility(filterChips.getChildCount() > 0 && tab != THREADS && !additional
                ? View.VISIBLE : View.GONE);
        filterRooms();
        list.setSelection(0);
    }

    /** A chip naming one changed filter, which tapping puts back to its default. */
    private TextView filterChip(String label, Runnable dismiss) {
        TextView chip = Chat.chip(this, label, true);
        Chat.style(chip, Typeface.NORMAL);
        chip.setMinHeight(Chat.dp(this, 32));
        chip.setCompoundDrawablePadding(Chat.dp(this, 6));
        chip.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                Chat.drawable(this, "outline_close_24", Chat.primaryText(this)), null);
        chip.setOnClickListener(view -> dismiss.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMarginEnd(Chat.dp(this, 8));
        chip.setLayoutParams(params);
        return chip;
    }

    /** The account name is resolved lazily by Sync, so an early screen waits instead of closing. */
    private void awaitAccount(int attempt) {
        if (isFinishing() || isDestroyed()) return;
        handler.postDelayed(() -> {
            account = CurrentAccount.name();
            if (account != null) load();
            else if (attempt < 20) awaitAccount(attempt + 1);
            else showStatus("Select a Reddit account first");
        }, 500);
    }

    @Override
    protected void onResume() {
        super.onResume();
        String current = CurrentAccount.name();
        if (account != null && current != null && !account.equalsIgnoreCase(current)) {
            finish();
            return;
        }
        if (account != null && !rooms.isEmpty()) {
            // A request looked at meanwhile stops counting at once, before the reload.
            List<ChatRepository.Room> previous = new ArrayList<>(rooms);
            String visibleId = visibleRoom();
            int top = list.getChildCount() == 0 ? list.getPaddingTop() : list.getChildAt(0).getTop();
            rooms.clear();
            rooms.addAll(ChatStore.rooms(account));
            sortRooms();
            if (rooms.equals(previous)) updateTabBadges();
            else {
                filterRooms();
                restorePosition(visibleId, top);
            }
            load();
        }
        if (account != null) ChatFeed.listen(account, live, true);
    }

    @Override
    protected void onPause() {
        ChatFeed.listen(account, live, false);
        handler.removeCallbacks(liveRefresh);
        super.onPause();
    }

    private void open(ChatRepository.Room room) {
        Intent intent = roomExtras(new Intent(this, ChatThreadActivity.class), account, room);
        intent.putExtra("unread", unread(room));
        // A request opens like Reddit's: its messages, who sent it, and Accept or Ignore.
        intent.putExtra("request", room.isRequest());
        // A closed or hidden request opens to read only, with no Accept or Ignore.
        intent.putExtra(EXTRA_ANSWERABLE, room.isOpenRequest());
        startActivity(intent);
    }

    /** What a chat screen needs to open [room] of [account]. */
    public static Intent roomExtras(Intent intent, String account, ChatRepository.Room room) {
        intent.putExtra("account", account);
        intent.putExtra("room_id", room.id);
        intent.putExtra("title", room.title);
        intent.putExtra("avatar", room.avatar);
        intent.putExtra("kind", room.kind);
        intent.putExtra("pinned", room.pinned);
        intent.putExtra("muted", room.muted);
        return intent;
    }

    private void requestActions(ChatRepository.Room room) {
        new ChatSheet(this, room.title)
                .item(ACCEPT_ICON, "Accept", () -> respondToRequest(room.id, true))
                .danger(IGNORE_ICON, "Ignore", () -> respondToRequest(room.id, false))
                .show();
    }

    private void overflow() {
        new ChatSheet(this, null)
                .item("outline_edit_24", "New chat", this::newChat)
                .item("outline_done_all_24", "Mark all as read", this::markAll)
                // Private messages from before Reddit moved to chat.
                .item("outline_email_24", "Legacy PMs",
                        () -> startActivity(new Intent(this, LegacyMessagesActivity.class)))
                .show();
    }

    private void newChat() {
        Intent intent = new Intent(this, ChatNewActivity.class);
        intent.putExtra("account", account);
        startActivity(intent);
    }

    private void markAll() {
        List<ChatRepository.Room> unreadRooms = new ArrayList<>();
        for (ChatRepository.Room room : rooms)
            if (!room.isRequest() && unread(room) > 0) unreadRooms.add(room);
        if (unreadRooms.isEmpty()) {
            toast("No unread chats");
            return;
        }
        new android.app.AlertDialog.Builder(this).setTitle("Mark all as read?")
                .setMessage("This sends read receipts for " + unreadRooms.size() + " chats.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Mark read", (dialog, which) -> {
                    // Read here at once. The receipts follow one at a time, and a reload settles any refused.
                    for (ChatRepository.Room room : unreadRooms) {
                        ChatRead.markRead(this, account, room.id, Math.max(room.timestamp, System.currentTimeMillis()));
                        updateRoom(room.id, null, null, 0);
                    }
                    toast("All chats marked read");
                    markNext(unreadRooms, 0);
                })
                .show();
    }

    private void markNext(List<ChatRepository.Room> unreadRooms, int index) {
        if (index == unreadRooms.size()) return;
        ChatRepository.Room room = unreadRooms.get(index);
        ChatRepository.markRoomRead(account, room.id, (timestamp, error) -> {
            if (error != null) {
                toast("Stopped marking chats: " + error);
                load();
                return;
            }
            handler.postDelayed(() -> markNext(unreadRooms, index + 1), RESOLVE_GAP_MS);
        });
    }

    private void respondToRequest(String roomId, boolean accept) {
        // Moved to Messages, or gone, at once. The reload after the server answers settles it.
        String visible = visibleRoom();
        int top = list.getChildCount() == 0 ? list.getPaddingTop() : list.getChildAt(0).getTop();
        for (int i = 0; i < rooms.size(); i++) {
            ChatRepository.Room room = rooms.get(i);
            if (!room.id.equals(roomId)) continue;
            if (accept) {
                // Accepted without opening it, so its messages are still to be read.
                ChatRead.markUnseen(this, account, roomId);
                ChatRepository.Room joined = new ChatRepository.Room(room.id, room.title, room.preview,
                        room.timestamp, room.avatar, room.unread, room.sender, "", room.pinned, room.muted);
                joined.people.addAll(room.people);
                rooms.set(i, joined);
            } else rooms.remove(i);
            break;
        }
        filterRooms();
        restorePosition(visible, top);
        ChatRepository.respondToRequest(account, roomId, accept, (done, error) -> {
            if (error != null) toast(error);
            load();
        });
    }

    /** Pins or mutes [room] at once, and puts it back if the server refuses. */
    private void roomSwipe(ChatRepository.Room room, boolean right) {
        if (right) {
            updateRoom(room.id, !room.pinned, null, null);
            toast(!room.pinned ? "Chat pinned" : "Chat unpinned");
            ChatRepository.togglePin(account, room.id, (pinned, error) -> {
                if (error != null) toast(error);
                boolean actual = error != null || pinned == null ? room.pinned : pinned;
                if (actual == room.pinned) updateRoom(room.id, actual, null, null);
            });
        } else {
            updateRoom(room.id, null, !room.muted, null);
            toast(!room.muted ? "Notifications muted" : "Notifications unmuted");
            ChatRepository.toggleMute(account, room.id, (muted, error) -> {
                if (error != null) toast(error);
                boolean actual = error != null || muted == null ? room.muted : muted;
                if (actual == room.muted) updateRoom(room.id, null, actual, null);
            });
        }
    }

    private void updateRoom(String id, Boolean pinned, Boolean muted, Integer unread) {
        String visible = visibleRoom();
        int top = list.getChildCount() == 0 ? list.getPaddingTop() : list.getChildAt(0).getTop();
        for (int i = 0; i < rooms.size(); i++) {
            ChatRepository.Room room = rooms.get(i);
            if (!room.id.equals(id)) continue;
            ChatRepository.Room updated = new ChatRepository.Room(room.id, room.title, room.preview,
                    room.timestamp, room.avatar, unread == null ? room.unread : unread,
                    room.sender, room.kind, pinned == null ? room.pinned : pinned,
                    muted == null ? room.muted : muted);
            updated.people.addAll(room.people);
            rooms.set(i, updated);
            break;
        }
        if (pinned != null) sortRooms();
        filterRooms();
        restorePosition(visible, top);
        ChatBadges.update(totalUnread());
    }

    private void roomActions(ChatRepository.Room room) {
        if (room.isRequest()) {
            if (room.isOpenRequest()) requestActions(room);
            return;
        }
        new ChatSheet(this, room.title)
                .item(ChatRow.PIN_ICON, room.pinned ? "Unpin" : "Pin", () -> roomSwipe(room, true))
                .item(ChatRow.MUTE_ICON, room.muted ? "Unmute" : "Mute", () -> roomSwipe(room, false))
                .item("outline_settings_24", "Chat settings", () -> {
                    startActivity(roomExtras(new Intent(this, ChatRoomSettingsActivity.class), account, room));
                })
                .show();
    }

    private void showStatus(String text) {
        skeleton.setVisibility(View.GONE);
        status.setText(text);
        status.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showLoading() {
        status.setVisibility(View.GONE);
        skeleton.setVisibility(View.VISIBLE);
    }

    private void toast(String text) {
        android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_SHORT).show();
    }

    private void load() {
        if (account == null) {
            showStatus("Select a Reddit account first");
            return;
        }
        if (refreshing) return;
        refreshing = true;
        if (rooms.isEmpty() && tab != THREADS) {
            showLoading();
            ChatRepository.showLoading();
        }
        long startedAt = System.currentTimeMillis();
        ChatRepository.rooms(account, (result, error) -> {
            refreshing = false;
            if (isFinishing() || isDestroyed()) return;
            String current = CurrentAccount.name();
            if (current != null && !account.equalsIgnoreCase(current)) {
                finish();
                return;
            }
            if (error != null) {
                if (tab != THREADS) showStatus(error);
                return;
            }
            String visibleId = visibleRoom();
            int top = list.getChildCount() == 0 ? list.getPaddingTop() : list.getChildAt(0).getTop();
            rooms.clear();
            if (result != null) rooms.addAll(ChatStore.replace(account, result, startedAt));
            sortRooms();
            filterRooms();
            restorePosition(visibleId, top);
            ChatBadges.update(totalUnread());
            resolveMissing();
            if (tab == THREADS) loadThreads();
        });
    }

    private void filterRooms() {
        updateTabBadges();
        visibleRooms.clear();
        for (ChatRepository.Room room : rooms)
            if (matchesFilter(room)) visibleRooms.add(room);

        adapter.notifyDataSetChanged();
        if (tab == THREADS || refreshing && rooms.isEmpty()) return;
        showStatus(!visibleRooms.isEmpty() ? ""
                : tab == REQUESTS ? "No chat requests\nRequests from people you haven't chatted with show up here"
                : rooms.isEmpty() ? "No chats yet\nStart one with the button below"
                : "No matching chats");
    }

    private boolean matchesFilter(ChatRepository.Room room) {
        String kind = room.kind;
        // Requests Reddit marks as spam or unverified are listed on their own, under Additional requests.
        if (additional) return ChatRepository.SPAM_REQUEST.equals(room.kind);
        if (tab == REQUESTS) {
            if (ChatRepository.REQUEST.equals(room.kind)) return requestFilters[0];
            if (ChatRepository.CLOSED_REQUEST.equals(room.kind)) return requestFilters[1];
            if (ChatRepository.HIDDEN_REQUEST.equals(room.kind)) return requestFilters[2];
            return false;
        }
        if (room.isRequest()) return false;
        if (filters[UNREAD] && unread(room) <= 0) return false;
        if ("direct".equals(kind) || "reddit_titled_direct".equals(kind)) return filters[0];
        if ("private_group".equals(kind)) return filters[1];
        if ("reddit_modmail".equals(kind)) return filters[2];
        return true;
    }

    private String visibleRoom() {
        int first = list.getFirstVisiblePosition();
        if (first == 0 && list.getChildCount() > 0 && list.getChildAt(0).getTop() >= list.getPaddingTop()) return null;
        return first >= 0 && first < visibleRooms.size() ? visibleRooms.get(first).id : null;
    }

    private void restorePosition(String id, int top) {
        if (id == null) return;
        for (int i = 0; i < visibleRooms.size(); i++) {
            if (id.equals(visibleRooms.get(i).id)) {
                list.setSelectionFromTop(i, top);
                return;
            }
        }
    }

    /**
     * Pinned first, then newest first. Done after rooms the sync left undated get their saved or
     * worked-out time, so they don't move between refreshes. Ties keep a fixed order.
     */
    private void sortRooms() {
        java.util.Collections.sort(rooms, (a, b) -> a.pinned != b.pinned ? (a.pinned ? -1 : 1)
                : a.timestamp != b.timestamp ? Long.compare(b.timestamp, a.timestamp)
                : a.id.compareTo(b.id));
    }

    /** Homeserver counters when present, otherwise a dot for anything newer than the local read mark. */
    /** An open request not yet looked at counts as one, whatever it holds. Other requests don't. */
    private int unread(ChatRepository.Room room) {
        if (room.isRequest()) return ChatRead.newRequest(this, account, room) ? 1 : 0;
        return ChatRead.unread(this, account, room);
    }

    private int totalUnread() {
        int total = 0;
        for (ChatRepository.Room room : rooms) {
            if (room.isRequest()) continue;
            int count = unread(room);
            if (count > 0) total += count;
        }
        return total;
    }

    /**
     * Resolves the rooms the initial sync left unnamed or without a known kind, one at a time, which also
     * finds the other person whose picture a one-to-one chat shows. Firing them together trips the
     * homeserver's M_LIMIT_EXCEEDED, and a 429 on every row is worse than a name arriving late.
     */
    private void resolveMissing() {
        List<String> pending = new ArrayList<>();
        for (ChatRepository.Room room : rooms)
            if (!room.isRequest() && (room.title.equals(room.id) || room.timestamp == 0
                    || room.kind.isEmpty() && ChatRepository.directPeer(room.id) == null))
                pending.add(room.id);
        resolveNext(pending, 0, ++resolveGeneration);
    }

    private void resolveNext(List<String> pending, int index, int generation) {
        if (generation != resolveGeneration || index >= pending.size() || isFinishing() || isDestroyed()) return;
        ChatRepository.describeRoom(account, pending.get(index), (resolved, error) -> {
            if (generation != resolveGeneration || isFinishing() || isDestroyed()) return;
            String current = CurrentAccount.name();
            if (current != null && !account.equalsIgnoreCase(current)) return;
            if (resolved != null && error == null) {
                for (int i = 0; i < rooms.size(); i++) {
                    ChatRepository.Room original = rooms.get(i);
                    if (!original.id.equals(resolved.id)) continue;
                    ChatRepository.Room merged = new ChatRepository.Room(resolved.id,
                            resolved.title.equals(resolved.id) ? original.title : resolved.title,
                            resolved.timestamp == 0 ? original.preview : resolved.preview,
                            resolved.timestamp == 0 ? original.timestamp : resolved.timestamp,
                            resolved.avatar == null || resolved.avatar.isEmpty()
                                    ? original.avatar : resolved.avatar,
                            original.unread, resolved.sender == null ? original.sender : resolved.sender,
                            resolved.kind.isEmpty() ? original.kind : resolved.kind,
                            original.pinned, original.muted);
                    merged.people.addAll(resolved.people.isEmpty() ? original.people : resolved.people);
                    rooms.set(i, merged);
                    ChatStore.put(account, merged);
                    break;
                }
                sortRooms();
                String visibleId = visibleRoom();
                int top = list.getChildCount() == 0 ? list.getPaddingTop() : list.getChildAt(0).getTop();
                filterRooms();
                restorePosition(visibleId, top);
                ChatBadges.update(totalUnread());
            }
            handler.postDelayed(() -> resolveNext(pending, index + 1, generation), RESOLVE_GAP_MS);
        });
    }
}
