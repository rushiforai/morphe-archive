/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import app.mix.extension.syncforreddit.chat.data.ChatFeed;
import app.mix.extension.syncforreddit.chat.notify.ChatNotifications;
import app.mix.extension.syncforreddit.chat.data.ChatGifs;
import app.mix.extension.syncforreddit.chat.data.ChatImages;
import app.mix.extension.syncforreddit.chat.data.ChatReactions;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.chat.data.ChatRead;
import app.mix.extension.syncforreddit.chat.data.ChatStore;

import android.app.Activity;
import android.content.Intent;
import android.content.Context;
import android.util.AttributeSet;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import android.widget.LinearLayout;

import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.RecyclerViews;

/** Conversation view: day separators, aligned bubbles and a composer, styled from Sync's theme. */
public final class ChatThreadActivity extends Activity {
    // Changes arrive through the live feed. This only catches what it might miss, such as while offline.
    private static final long POLL_MS = 120_000L;
    private static final int GRID_COLUMNS = 6;
    private static final long RELOAD_AFTER_CHANGE_MS = 1_500L;
    private static final int PICK_IMAGE = 41;
    private static final int MAX_UPLOAD_MB = 20;
    private static final int GIF_COLUMNS = 3;
    private static final int STICKER_COLUMNS = 4;
    /** The sticker the sticker button shows, from Reddit's sticker set. */
    private static final String STICKER_ICON = "mxc://reddit.com/sticker_snoo";
    private ImageButton imageButton;
    /** The user's own messages ticked for deletion. Selecting while non-empty. */
    private final java.util.Set<String> selected = new java.util.LinkedHashSet<>();
    private View selectionBar;
    private TextView selectionCount;
    private View selectionDelete;
    private static final String COPY_ICON = "ic_content_copy_black_24dp";
    private android.window.OnBackInvokedCallback backCallback;
    private ImageButton gifButton;
    private ImageButton stickerButton;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<ChatRepository.Message> messages = new ArrayList<>();
    /** When the user last added or removed a reaction, to ignore reactions from older pages. */
    private long reactionChangedAt;
    private final List<Object> rows = new ArrayList<>();
    /** Reaction changes waiting for the server, by message and reaction. */
    private final java.util.Set<String> reacting = new java.util.HashSet<>();
    /** Messages taken off the screen that the server hasn't removed yet. */
    private final java.util.Set<String> deleting = new java.util.HashSet<>();
    private static final float PENDING_ALPHA = 0.6f;
    private RecyclerViews.Adapter adapter;
    private Object layout;
    /** The newest message a read receipt was sent for. */
    private String receiptFor;
    private boolean openedRead;
    /** Whether the list fills from the bottom, which it does once its rows overflow. */
    private boolean fromEnd;
    /** Whether the newest row was in view when the list last scrolled. */
    private boolean latestShown = true;
    /** Set after sending, so the next load shows the newest message. */
    private boolean toLatest;
    private TextView status;
    private ViewGroup list;
    private EditText input;
    private View formattingBar;
    private ImageButton send;
    private ImageButton jump;
    private TextView replyPreview;
    private View replyStrip;
    private ChatRepository.Message replying;
    private int unreadAtOpen;
    private long readAnchor;
    private boolean firstPositioned;
    private String searchTarget;
    private boolean searchNavigation;
    private String searchFrom;
    private boolean searchLocating;
    private ViewTreeObserver.OnPreDrawListener targetDraw;
    private int unreadSeekPages;
    private static final class UnreadMarker {}
    /** A request's introduction of who sent it, at the top of its messages. */
    private static final class Intro {}
    /** Whether this is a request not yet accepted, which shows Accept and Ignore instead of the message box. */
    private boolean request;
    private View composerView;
    private View requestPanel;
    private View introView;
    private String account;
    private String roomId;
    private String older;
    private boolean loading;
    private boolean active;

    /** New messages, reactions and edits in this chat, as they happen. */
    private final ChatFeed.Listener live = changes -> {
        if (active && changes.rooms.contains(roomId)) load();
    };

    private final Runnable poll = new Runnable() {
        @Override
        public void run() {
            if (!active) return;
            load();
            handler.postDelayed(this, POLL_MS);
        }
    };

    @Override
    public void finish() {
        // Not when switching accounts, which already restarts Sync under this screen.
        if (account != null) Chat.backToSync(this);
        super.finish();
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        // A notification for another account opens its chat after switching to that account.
        if (state == null && AccountSwitch.openAs(this, getIntent())) return;
        account = getIntent().getStringExtra("account");
        roomId = getIntent().getStringExtra("room_id");
        request = getIntent().getBooleanExtra("request", false);
        unreadAtOpen = getIntent().getIntExtra("unread", 0);
        searchTarget = getIntent().getStringExtra("search_id");
        searchFrom = getIntent().getStringExtra("search_from");
        if (searchTarget != null) {
            unreadAtOpen = 0;
            searchNavigation = true;
            latestShown = false;
        }
        readAnchor = ChatRead.lastRead(this, account, roomId);
        String current = CurrentAccount.name();
        if (roomId == null || account == null
                || (current != null && !account.equalsIgnoreCase(current))) {
            finish();
            return;
        }
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Chat.background(this));
        String title = getIntent().getStringExtra("title");
        ImageButton menu = Chat.icon(this, "outline_more_vert_24", "More options");
        menu.setOnClickListener(view -> overflow());
        ImageButton search = Chat.icon(this, "outline_search_24", "Search this chat");
        search.setOnClickListener(view -> {
            Intent intent = new Intent(this, ChatSearchActivity.class);
            intent.putExtra("room_id", roomId);
            intent.putExtra("title", title);
            startActivity(intent);
        });
        LinearLayout header = Chat.toolbar(this, title, view -> finish(), search, menu);
        ChatAvatar avatar = new ChatAvatar(this, 32);
        avatar.bind(title, getIntent().getStringExtra("avatar"), ChatRepository.directPeer(roomId),
                "direct".equals(getIntent().getStringExtra("kind")));
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                Chat.dp(this, 32), Chat.dp(this, 32));
        avatarParams.setMarginStart(Chat.dp(this, 4));
        header.addView(avatar, 1, avatarParams);
        // A chat with one other person opens their profile, a group its settings.
        View.OnClickListener open = view -> {
            String person = otherPerson();
            if (person != null) Chat.openProfile(this, person);
            else openSettings();
        };
        header.getChildAt(2).setOnClickListener(open);
        avatar.setOnClickListener(open);
        // Holding the header opens the chat's settings, whichever kind of chat it is.
        View.OnLongClickListener settings = view -> {
            Chat.haptic(view, android.view.HapticFeedbackConstants.LONG_PRESS);
            openSettings();
            return true;
        };
        header.getChildAt(2).setOnLongClickListener(settings);
        avatar.setOnLongClickListener(settings);
        header.setOnLongClickListener(settings);
        content.addView(Chat.withLoading(header));
        content.addView(selectionBar());
        status = Chat.text(this, 13, android.graphics.Typeface.NORMAL);
        status.setTextColor(Chat.secondaryText(this));
        status.setGravity(Gravity.CENTER);
        status.setPadding(Chat.dp(this, 16), Chat.dp(this, 8), Chat.dp(this, 16), Chat.dp(this, 8));
        content.addView(status);
        // Sync's RecyclerView. A chat that fits starts at the top. Once it overflows it fills from the
        // bottom like chat apps, so the newest message keeps its place as the keyboard opens and as
        // earlier messages or pictures above it load.
        adapter = new RecyclerViews.Adapter(new RecyclerViews.Rows() {
            @Override
            public int count() {
                return rows.size();
            }

            @Override
            public int type(int position) {
                Object item = rows.get(position);
                return item instanceof String ? 0 : item instanceof UnreadMarker ? 2 : item instanceof Intro ? 3 : 1;
            }

            @Override
            public View create(ViewGroup parent, int type) {
                return new FrameLayout(ChatThreadActivity.this);
            }

            @Override
            public void bind(View view, int position) {
                FrameLayout row = (FrameLayout) view;
                row.removeAllViews();
                row.setTag(position);
                View content = row(position);
                if (content.getParent() != null) ((ViewGroup) content.getParent()).removeView(content);
                row.addView(content);
            }
        });
        layout = RecyclerViews.layout(this, false);
        list = RecyclerViews.list(this, layout, adapter);
        list.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            boolean overflow = list.canScrollVertically(-1) || list.canScrollVertically(1);
            if (overflow == fromEnd) return;
            fromEnd = overflow;
            RecyclerViews.fromEnd(layout, overflow);
            // Content that just stopped fitting, as when the keyboard opens, keeps the newest in view.
            if (overflow && latestShown && !searchNavigation) scrollToLatest();
        });
        list.setPadding(0, Chat.dp(this, 4), 0, Chat.dp(this, 12));
        list.setClipToPadding(false);
        list.setOnScrollChangeListener((view, x, y, oldX, oldY) -> scrolled());
        FrameLayout stage = new FrameLayout(this);
        stage.addView(list, new FrameLayout.LayoutParams(-1, -1));
        jump = new ImageButton(this);
        jump.setImageDrawable(Chat.drawable(this, "outline_arrow_downward_24", Chat.primaryText(this)));
        jump.setContentDescription("Jump to latest");
        jump.setBackground(Chat.oval(Chat.raised(this)));
        jump.setElevation(Chat.dp(this, 2));
        jump.setVisibility(View.GONE);
        jump.setOnClickListener(view -> scrollToLatest());
        FrameLayout.LayoutParams jumpParams = new FrameLayout.LayoutParams(Chat.dp(this, 40),
                Chat.dp(this, 40), Gravity.END | Gravity.BOTTOM);
        jumpParams.setMargins(0, 0, Chat.dp(this, 16), Chat.dp(this, 12));
        stage.addView(jump, jumpParams);
        content.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        content.addView(Chat.divider(this));
        composerView = composer();
        content.addView(composerView);
        requestPanel = requestPanel(title);
        content.addView(requestPanel);
        showRequest(request);
        // Looked at, a request stops counting but stays open to accept or ignore.
        if (request) ChatRead.markRead(this, account, roomId, System.currentTimeMillis());
        setContentView(content);
        Chat.fitWindow(this, content);
        // What this chat or request showed last time, at once, while its newest messages load.
        ChatStore.messages(account, roomId, (stored, error) -> {
            if (isFinishing() || isDestroyed() || stored.isEmpty() || !messages.isEmpty()) return;
            messages.addAll(stored);
            rebuild();
            if (searchTarget != null) positionTarget();
            else if (unreadAtOpen > 0) positionUnread();
            else scrollToLatest();
            if (searchTarget == null) firstPositioned = true;
            showStatus("");
        });
        load();
    }

    /** Shown instead of nothing while selecting: how many are selected, Delete, and a way out. */
    private View selectionBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Chat.dp(this, 4), 0, Chat.dp(this, 4), 0);
        bar.setBackgroundColor(Chat.raised(this));
        ImageButton close = Chat.icon(this, "outline_close_24", "Cancel selection");
        close.setOnClickListener(view -> clearSelection());
        bar.addView(close);
        selectionCount = Chat.line(this, 16, android.graphics.Typeface.BOLD);
        bar.addView(selectionCount, new LinearLayout.LayoutParams(0, -2, 1));
        ImageButton copy = Chat.icon(this, COPY_ICON, "Copy selected messages");
        copy.setOnClickListener(view -> copySelected());
        bar.addView(copy);
        selectionDelete = Chat.icon(this, "outline_delete_24", "Delete selected messages");
        selectionDelete.setOnClickListener(view -> confirmDeleteSelected());
        bar.addView(selectionDelete);
        bar.setVisibility(View.GONE);
        selectionBar = bar;
        return bar;
    }

    private void startSelection(ChatRepository.Message message) {
        Chat.haptic(list, android.view.HapticFeedbackConstants.LONG_PRESS);
        selected.clear();
        toggleSelection(message);
    }

    /** Any message can be selected for copying. Delete shows only while every selected one is the user's. */
    private void toggleSelection(ChatRepository.Message message) {
        if (!selected.remove(message.id)) selected.add(message.id);
        Chat.haptic(list, android.view.HapticFeedbackConstants.CLOCK_TICK);
        updateSelection();
    }

    private void clearSelection() {
        selected.clear();
        updateSelection();
    }

    private void updateSelection() {
        selectionBar.setVisibility(selected.isEmpty() ? View.GONE : View.VISIBLE);
        selectionCount.setText(selected.size() + " selected");
        boolean allMine = true;
        for (ChatRepository.Message message : messages)
            if (selected.contains(message.id) && !message.mine) allMine = false;
        selectionDelete.setVisibility(allMine ? View.VISIBLE : View.GONE);
        // Selection changes how every bubble looks and what a tap does.
        built.clear();
        RecyclerViews.changed(adapter);
        backClearsSelection(!selected.isEmpty());
    }

    /** One message copies as its text, several as "sender: text" lines in the order they were sent. */
    private void copySelected() {
        List<String> lines = new ArrayList<>();
        for (ChatRepository.Message message : messages) {
            if (!selected.contains(message.id)) continue;
            lines.add(selected.size() == 1 ? message.body : message.senderName + ": " + message.body);
        }
        copy(android.text.TextUtils.join("\n", lines));
        Chat.haptic(list, android.view.HapticFeedbackConstants.CONFIRM);
        clearSelection();
    }

    /** While selecting, back ends the selection instead of leaving the chat. */
    private void backClearsSelection(boolean active) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) return;
        if (active && backCallback == null) {
            backCallback = this::clearSelection;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback);
        } else if (!active && backCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
            backCallback = null;
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        // Android 12 and older deliver back as a key.
        if (keyCode == android.view.KeyEvent.KEYCODE_BACK && !selected.isEmpty()) {
            clearSelection();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void confirmDeleteSelected() {
        List<String> ids = new ArrayList<>(selected);
        new android.app.AlertDialog.Builder(this)
                .setTitle(ids.size() == 1 ? "Delete message?" : "Delete " + ids.size() + " messages?")
                .setMessage("This removes them for everyone in this chat.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    clearSelection();
                    removeShown(ids);
                    deleteNext(ids, 0);
                })
                .show();
    }

    /** Takes messages [ids] off the screen at once, before the server removes them. */
    private void removeShown(List<String> ids) {
        for (java.util.Iterator<ChatRepository.Message> it = messages.iterator(); it.hasNext(); ) {
            ChatRepository.Message shown = it.next();
            if (!ids.contains(shown.id)) continue;
            deleting.add(shown.id);
            it.remove();
            built.remove(shown);
        }
        rebuild();
    }

    /** One at a time, as the chat server limits how fast messages can be removed. */
    private void deleteNext(List<String> ids, int index) {
        if (isFinishing() || isDestroyed()) return;
        if (index == ids.size()) {
            deleting.removeAll(ids);
            load();
            return;
        }
        ChatRepository.deleteMessage(account, roomId, ids.get(index), (event, error) -> {
            if (error != null) {
                // The server's copy brings back what it didn't remove.
                deleting.removeAll(ids);
                showStatus(error);
                load();
                return;
            }
            deleteNext(ids, index + 1);
        });
    }

    private void overflow() {
        new ChatSheet(this, null)
                .item("outline_settings_24", "Chat settings", this::openSettings)
                .item("outline_done_all_24", "Mark as read", this::markLatestRead)
                .show();
    }

    private void markLatestRead() {
        if (messages.isEmpty()) return;
        ChatRepository.Message latest = messages.get(messages.size() - 1);
        ChatRead.markRead(this, account, roomId, latest.timestamp);
        readAnchor = latest.timestamp;
        unreadAtOpen = 0;
        rebuild();
        ChatRepository.markRead(account, roomId, latest.id, (marked, error) -> {
            if (error != null) showStatus(error);
        });
    }

    private void openSettings() {
        android.content.Intent intent = new android.content.Intent(this, ChatRoomSettingsActivity.class);
        for (String key : new String[]{"account", "room_id", "title", "avatar", "kind"})
            intent.putExtra(key, getIntent().getStringExtra(key));
        intent.putExtra("pinned", getIntent().getBooleanExtra("pinned", false));
        intent.putExtra("muted", getIntent().getBooleanExtra("muted", false));
        startActivity(intent);
    }

    /** Swaps the message box for the request's Accept and Ignore while [pending]. */
    private void showRequest(boolean pending) {
        request = pending;
        composerView.setVisibility(pending ? View.GONE : View.VISIBLE);
        // A closed or hidden request is only read, with neither the message box nor Accept and Ignore.
        boolean answerable = getIntent().getBooleanExtra(ChatRoomsActivity.EXTRA_ANSWERABLE, true);
        requestPanel.setVisibility(pending && answerable ? View.VISIBLE : View.GONE);
    }

    /** Reddit's request footer: who invited you to what, then Ignore and Accept. */
    private View requestPanel(String title) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(Chat.dp(this, 16), Chat.dp(this, 16), Chat.dp(this, 16), Chat.dp(this, 12));
        String inviter = ChatRepository.inviter(roomId);
        TextView heading = Chat.text(this, 17, android.graphics.Typeface.BOLD);
        heading.setText(inviter == null ? "You're invited to " + title
                : inviter.equalsIgnoreCase(title) ? inviter + " has invited you to chat"
                : inviter + " has invited you to " + title);
        panel.addView(heading);
        TextView hint = Chat.text(this, 14, android.graphics.Typeface.NORMAL);
        hint.setTextColor(Chat.secondaryText(this));
        hint.setText("Accept their invite to start chatting");
        hint.setPadding(0, Chat.dp(this, 4), 0, Chat.dp(this, 16));
        panel.addView(hint);
        LinearLayout buttons = new LinearLayout(this);
        TextView ignore = Chat.pill(this, "Ignore", false);
        TextView accept = Chat.pill(this, "Accept", true);
        LinearLayout.LayoutParams ignoreParams = new LinearLayout.LayoutParams(0, Chat.dp(this, 44), 1);
        ignoreParams.setMarginEnd(Chat.dp(this, 12));
        buttons.addView(ignore, ignoreParams);
        buttons.addView(accept, new LinearLayout.LayoutParams(0, Chat.dp(this, 44), 1));
        ignore.setOnClickListener(view -> respond(false));
        accept.setOnClickListener(view -> respond(true));
        panel.addView(buttons);
        return panel;
    }

    private void respond(boolean accept) {
        android.content.Context app = getApplicationContext();
        // An ignored request closes at once. An accepted one stays open, now able to reply and react.
        if (accept) {
            showRequest(false);
            // The sender's introduction belongs to the request.
            rebuild();
        } else finish();
        ChatRepository.respondToRequest(account, roomId, accept, (done, error) -> {
            if (error != null) {
                if (isFinishing() || isDestroyed()) {
                    android.widget.Toast.makeText(app, error, android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                showRequest(true);
                showStatus(error);
                return;
            }
            if (!isFinishing() && !isDestroyed()) load();
        });
    }

    /** Reddit's introduction of a request's sender. */
    private View intro() {
        if (introView == null) {
            String inviter = ChatRepository.inviter(roomId);
            introView = ChatPersonIntro.create(this,
                    inviter == null ? getIntent().getStringExtra("title") : inviter,
                    getIntent().getStringExtra("avatar"), ChatRepository.directPeer(roomId), inviter);
        }
        return introView;
    }

    private View composer() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        LinearLayout reply = new LinearLayout(this);
        reply.setGravity(Gravity.CENTER_VERTICAL);
        reply.setPadding(Chat.dp(this, 16), Chat.dp(this, 6), Chat.dp(this, 4), 0);
        View bar = new View(this);
        bar.setBackground(Chat.rounded(this, Chat.accent(this), 2));
        reply.addView(bar, new LinearLayout.LayoutParams(Chat.dp(this, 3), Chat.dp(this, 32)));
        replyPreview = Chat.text(this, 13, android.graphics.Typeface.NORMAL);
        replyPreview.setTextColor(Chat.secondaryText(this));
        replyPreview.setMaxLines(2);
        replyPreview.setEllipsize(android.text.TextUtils.TruncateAt.END);
        replyPreview.setPadding(Chat.dp(this, 10), 0, 0, 0);
        reply.addView(replyPreview, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageButton cancel = Chat.icon(this, "outline_close_24", "Cancel reply");
        cancel.setOnClickListener(view -> replyTo(null));
        reply.addView(cancel);
        replyStrip = reply;
        replyStrip.setVisibility(View.GONE);
        container.addView(replyStrip);
        LinearLayout composer = new LinearLayout(this);
        composer.setOrientation(LinearLayout.HORIZONTAL);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(Chat.dp(this, 12), Chat.dp(this, 4), Chat.dp(this, 4), Chat.dp(this, 4));
        View editor = syncEditor();
        ImageButton expand = new ImageButton(this);
        expand.setImageDrawable(Chat.drawable(this, "outline_add_24", Chat.primaryText(this)));
        expand.setContentDescription("Show more");
        expand.setBackground(Chat.oval(Chat.raised(this)));
        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.VERTICAL);
        tools.setVisibility(View.GONE);
        expand.setOnClickListener(view -> {
            boolean visible = tools.getVisibility() == View.VISIBLE;
            tools.setVisibility(visible ? View.GONE : View.VISIBLE);
            expand.animate().rotation(visible ? 0 : 45).setDuration(150).start();
            expand.setContentDescription(visible ? "Show more" : "Hide more");
        });
        composer.addView(expand, new LinearLayout.LayoutParams(Chat.dp(this, 32), Chat.dp(this, 32)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        params.setMarginStart(Chat.dp(this, 4));
        composer.addView(editor, params);
        send = Chat.icon(this, "outline_send_24", "Send");
        send.setOnClickListener(view -> submit());
        composer.addView(send);
        input.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable value) { updateSend(); }
        });
        updateSend();
        container.addView(composer);
        tools.addView(mediaRow());
        if (formattingBar != null) {
            ((ViewGroup) formattingBar.getParent()).removeView(formattingBar);
            tools.addView(formattingBar);
        }
        container.addView(tools);
        return container;
    }

    /** Image, GIF and sticker buttons, shown only where the room allows them, as on Reddit. */
    private View mediaRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Chat.dp(this, 8), 0, Chat.dp(this, 8), Chat.dp(this, 4));
        imageButton = Chat.icon(this, "outline_image_24", "Send an image");
        imageButton.setOnClickListener(view -> startActivityForResult(Intent.createChooser(
                new Intent(Intent.ACTION_GET_CONTENT).setType("image/*")
                        .addCategory(Intent.CATEGORY_OPENABLE), null), PICK_IMAGE));
        row.addView(imageButton);
        gifButton = Chat.icon(this, "outline_gif_24", "Send a GIF");
        gifButton.setOnClickListener(view -> gifPicker());
        row.addView(gifButton);
        stickerButton = new ImageButton(this);
        stickerButton.setBackground(null);
        stickerButton.setContentDescription("Send a sticker");
        stickerButton.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        stickerButton.setPadding(Chat.dp(this, 10), Chat.dp(this, 10), Chat.dp(this, 10), Chat.dp(this, 10));
        ChatImages.load(ChatRepository.mediaUrl(STICKER_ICON), Chat.dp(this, 24), drawable -> {
            if (drawable != null) stickerButton.setImageDrawable(drawable);
        });
        stickerButton.setOnClickListener(view -> stickerPicker());
        row.addView(stickerButton, new LinearLayout.LayoutParams(Chat.dp(this, 48), Chat.dp(this, 48)));
        return row;
    }

    private void applyMediaRules(ChatRepository.Page page) {
        if (imageButton == null) return;
        imageButton.setVisibility(page.images ? View.VISIBLE : View.GONE);
        gifButton.setVisibility(page.images ? View.VISIBLE : View.GONE);
        stickerButton.setVisibility(page.stickers ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_IMAGE || result != RESULT_OK || data == null || data.getData() == null) return;
        android.net.Uri uri = data.getData();
        showStatus("Sending image…");
        new Thread(() -> {
            byte[] bytes = null;
            try (java.io.InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) bytes = readLimited(in);
            } catch (java.io.IOException | SecurityException unreadable) {
                bytes = null;
            }
            byte[] image = bytes;
            String type = getContentResolver().getType(uri);
            handler.post(() -> {
                if (image == null) {
                    showStatus("Couldn't read the image, or it is over " + MAX_UPLOAD_MB + " MB");
                    return;
                }
                sendImage(image, type == null || !type.startsWith("image/") ? "image/jpeg" : type);
            });
        }, "chat-image").start();
    }

    private static byte[] readLimited(java.io.InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[64 * 1024];
        for (int read; (read = in.read(buffer)) != -1; ) {
            out.write(buffer, 0, read);
            if (out.size() > MAX_UPLOAD_MB * 1024 * 1024) return null;
        }
        return out.toByteArray();
    }

    private void sendImage(byte[] bytes, String type) {
        android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        showStatus("Sending image…");
        // An upload takes a while, so the loading line shows it.
        ChatRepository.showLoading();
        ChatRepository.sendImage(account, roomId, bytes, type, bounds.outWidth, bounds.outHeight, this::afterMediaSent);
    }

    private void afterMediaSent(String event, String error) {
        if (isFinishing() || isDestroyed()) return;
        if (error != null) {
            showStatus(error);
            return;
        }
        showStatus("");
        load();
    }

    /** Giphy search, trending until something is typed, like Reddit's GIF picker. */
    private void gifPicker() {
        ChatSheet sheet = new ChatSheet(this, "GIFs");
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        EditText search = Chat.input(this, "Search GIPHY");
        search.setSingleLine(true);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, -2);
        searchParams.setMargins(Chat.dp(this, 16), 0, Chat.dp(this, 16), Chat.dp(this, 8));
        content.addView(search, searchParams);
        android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(GIF_COLUMNS);
        grid.setPadding(Chat.dp(this, 12), 0, Chat.dp(this, 12), Chat.dp(this, 12));
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(grid);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, Chat.dp(this, 360)));
        Runnable query = () -> ChatGifs.search(search.getText().toString(), (gifs, error) -> {
            grid.removeAllViews();
            if (gifs == null) {
                showStatus(error);
                return;
            }
            for (ChatGifs.Gif gif : gifs) grid.addView(gifTile(gif, sheet), tileParams(Chat.dp(this, 96)));
        });
        search.setOnEditorActionListener((view, action, event) -> {
            query.run();
            return true;
        });
        sheet.view(content);
        sheet.show();
        query.run();
    }

    private View gifTile(ChatGifs.Gif gif, ChatSheet sheet) {
        android.widget.ImageView tile = new android.widget.ImageView(this);
        tile.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        tile.setBackground(Chat.rounded(this, Chat.raised(this), 6));
        tile.setClipToOutline(true);
        ChatImages.load(gif.preview, Chat.dp(this, 120), drawable -> {
            if (drawable != null) tile.setImageDrawable(drawable);
        });
        tile.setOnClickListener(view -> {
            sheet.dismiss();
            showStatus("Sending GIF…");
            ChatGifs.download(gif, (bytes, error) -> {
                if (isFinishing() || isDestroyed()) return;
                if (bytes == null) {
                    showStatus(error);
                    return;
                }
                ChatRepository.showLoading();
                ChatRepository.sendImage(account, roomId, bytes, "image/gif", gif.width, gif.height,
                        this::afterMediaSent);
            });
        });
        return tile;
    }

    private void stickerPicker() {
        ChatSheet sheet = new ChatSheet(this, "Stickers");
        android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(STICKER_COLUMNS);
        grid.setPadding(Chat.dp(this, 12), 0, Chat.dp(this, 12), Chat.dp(this, 12));
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(grid);
        sheet.view(scroll);
        sheet.show();
        ChatRepository.stickers(account, (stickers, error) -> {
            if (stickers == null) {
                showStatus(error);
                return;
            }
            for (ChatRepository.Sticker sticker : stickers) {
                android.widget.ImageView tile = new android.widget.ImageView(this);
                tile.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                tile.setContentDescription(sticker.key);
                ChatImages.load(ChatRepository.mediaUrl(sticker.url), Chat.dp(this, 72), drawable -> {
                    if (drawable != null) tile.setImageDrawable(drawable);
                });
                tile.setOnClickListener(view -> {
                    sheet.dismiss();
                    ChatRepository.showLoading();
                    ChatRepository.sendSticker(account, roomId, sticker, this::afterMediaSent);
                });
                grid.addView(tile, tileParams(Chat.dp(this, 72)));
            }
        });
    }

    private android.widget.GridLayout.LayoutParams tileParams(int height) {
        android.widget.GridLayout.LayoutParams params = new android.widget.GridLayout.LayoutParams(
                android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f),
                android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f));
        params.width = 0;
        params.height = height;
        params.setMargins(Chat.dp(this, 3), Chat.dp(this, 3), Chat.dp(this, 3), Chat.dp(this, 3));
        return params;
    }

    /** Send is highlighted only when there is something to send, like Reddit's composer. */
    private void updateSend() {
        boolean ready = send.isEnabled() && !input.getText().toString().trim().isEmpty();
        send.setImageTintList(android.content.res.ColorStateList.valueOf(
                ready ? Chat.accent(this) : Chat.secondaryText(this)));
    }

    private View syncEditor() {
        try {
            Class<?> type = Class.forName(
                    "com.laurencedawson.reddit_sync.ui.views.editor.SubmitEditorView");
            View editor = (View) type.getConstructor(Context.class, AttributeSet.class)
                    .newInstance(this, null);
            input = editor.findViewById(Chat.resOrZero(this, "id", "editor_input"));
            formattingBar = editor.findViewById(Chat.resOrZero(this, "id", "formatting_wrapper"));
            if (input == null || formattingBar == null)
                throw new IllegalStateException("Sync editor controls missing");
            for (String control : new String[]{"format_preview", "format_draft", "format_image",
                    "format_album", "format_promo", "format_info", "format_bug_report",
                    "format_settings"}) {
                View button = editor.findViewById(Chat.resOrZero(this, "id", control));
                if (button != null) button.setVisibility(View.GONE);
            }
            View panel = (View) input.getParent();
            panel.setMinimumHeight(0);
            ViewGroup.LayoutParams size = input.getLayoutParams();
            size.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            input.setLayoutParams(size);
            input.setHint("Message");
            input.setBackground(null);
            editor.setBackground(null);
            input.setMinHeight(Chat.dp(this, 44));
            input.setMaxHeight(Chat.dp(this, 112));
            return editor;
        } catch (ReflectiveOperationException | ClassCastException | IllegalStateException error) {
            android.util.Log.w("MixChat", "Sync editor unavailable", error);
            formattingBar = null;
            input = Chat.input(this, "Message");
            return input;
        }
    }

    private String quoted(ChatRepository.Message message) {
        for (ChatRepository.Message earlier : messages) {
            if (earlier.id.equals(message.replyId))
                return earlier.senderName + ": " + earlier.body;
        }
        return "Reply to message";
    }

    private void replyTo(ChatRepository.Message message) {
        // Replying, reacting and the message menu wait until a request is accepted.
        if (request && message != null) return;
        replying = message;
        replyStrip.setVisibility(message == null ? View.GONE : View.VISIBLE);
        if (message == null) return;
        replyPreview.setText("Replying to " + message.senderName + "\n" + message.body);
        input.requestFocus();
        ((android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                .showSoftInput(input, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }

    private void copy(String text) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                getSystemService(CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Chat message", text));
    }

    /** Long-press sheet: a quick reaction row above Reply, Copy, Share and Delete, as in Reddit. */
    private void messageActions(ChatRepository.Message message) {
        if (request || message.isPending()) return;
        java.util.regex.Matcher urls = java.util.regex.Pattern.compile("https?://[^\\s<>]+")
                .matcher(message.body);
        String link = urls.find() ? urls.group().replaceFirst("[.,!?)]*$", "") : null;
        ChatSheet sheet = new ChatSheet(this, null);
        sheet.view(reactionRow(message, sheet));
        sheet.item("outline_reply", "Reply", () -> replyTo(message))
                .item(COPY_ICON, "Copy text", () -> copy(message.body));
        if (link != null) sheet.item("outline_link_24", "Copy link", () -> copy(link));
        sheet.item("outline_share_24", "Share", () -> startActivity(android.content.Intent.createChooser(
                new android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(android.content.Intent.EXTRA_TEXT, message.body), null)));
        sheet.item("outline_check_24", "Select", () -> startSelection(message));
        if (message.mine) sheet.danger("outline_delete_24", "Delete", () -> confirmDelete(message));
        sheet.show();
    }

    /** Reddit's five quick reactions and a button for the rest, as in Reddit's message menu. */
    private View reactionRow(ChatRepository.Message message, ChatSheet sheet) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setPadding(Chat.dp(this, 12), Chat.dp(this, 4), Chat.dp(this, 12), Chat.dp(this, 8));
        for (int i = 0; i < ChatReactions.QUICK; i++) {
            String key = ChatReactions.ALL[i][0];
            row.addView(reactionButton(message, key, sheet), reactionParams());
        }
        ImageButton more = new ImageButton(this);
        more.setImageDrawable(Chat.drawable(this, "outline_add_24", Chat.primaryText(this)));
        more.setBackground(Chat.oval(Chat.raised(this)));
        more.setContentDescription("More reactions");
        more.setOnClickListener(view -> {
            sheet.dismiss();
            allReactions(message);
        });
        row.addView(more, reactionParams());
        return row;
    }

    private void allReactions(ChatRepository.Message message) {
        ChatSheet sheet = new ChatSheet(this, "Reactions");
        android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(GRID_COLUMNS);
        grid.setPadding(Chat.dp(this, 12), 0, Chat.dp(this, 12), Chat.dp(this, 12));
        for (String[] reaction : ChatReactions.ALL) {
            android.widget.GridLayout.LayoutParams params = new android.widget.GridLayout.LayoutParams(
                    android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f),
                    android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f));
            params.width = 0;
            params.height = Chat.dp(this, 52);
            grid.addView(reactionButton(message, reaction[0], sheet), params);
        }
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(grid);
        sheet.view(scroll);
        sheet.show();
    }

    private View reactionButton(ChatRepository.Message message, String key, ChatSheet sheet) {
        FrameLayout button = new FrameLayout(this);
        if (message.myReactions.containsKey(key))
            button.setBackground(Chat.oval(Chat.raised(this)));
        View image = ChatReactionView.create(this, key, 32);
        button.addView(image, new FrameLayout.LayoutParams(Chat.dp(this, 32), Chat.dp(this, 32), Gravity.CENTER));
        button.setContentDescription("React with " + ChatReactions.name(key));
        button.setOnClickListener(view -> {
            sheet.dismiss();
            toggleReaction(message, key);
        });
        return button;
    }

    private LinearLayout.LayoutParams reactionParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(Chat.dp(this, 44), Chat.dp(this, 44));
        params.setMargins(Chat.dp(this, 3), 0, Chat.dp(this, 3), 0);
        return params;
    }

    /** Reacting again with the same reaction removes it, as on Reddit. */
    private void toggleReaction(ChatRepository.Message message, String key) {
        if (request || message.isPending()) return;
        // One change at a time per reaction: removing needs the id the server gives the reaction.
        String change = message.id + '\u0000' + key;
        if (!reacting.add(change)) return;
        String own = message.myReactions.get(key);
        boolean adding = own == null;
        // Shown at once, and undone if the server refuses it.
        react(message.id, key, adding, "");
        ChatRepository.Callback<String> done = (event, error) -> {
            reacting.remove(change);
            if (isFinishing() || isDestroyed()) return;
            if (error != null) {
                react(message.id, key, !adding, own);
                showStatus(error);
                return;
            }
            if (adding) react(message.id, key, true, event == null ? "" : event);
            handler.postDelayed(this::load, RELOAD_AFTER_CHANGE_MS);
        };
        if (own != null) ChatRepository.unreact(account, roomId, own, done);
        else ChatRepository.react(account, roomId, message.id, key, done);
    }

    /** Adds the user's [key] reaction, with its [event] id, to message [id], or removes it. */
    private void react(String id, String key, boolean add, String event) {
        // A poll already in flight would return the room from before the change.
        reactionChangedAt = SystemClock.elapsedRealtime();
        for (ChatRepository.Message shown : messages) {
            if (!shown.id.equals(id)) continue;
            // Rows are kept per message, so the changed message must not reuse its old bubble.
            built.remove(shown);
            boolean had = shown.myReactions.containsKey(key);
            if (add) {
                shown.myReactions.put(key, event);
                if (!had) shown.reactions.put(key, ChatRepository.valueOr(shown.reactions, key, 0) + 1);
            } else if (had) {
                shown.myReactions.remove(key);
                int count = ChatRepository.valueOr(shown.reactions, key, 1) - 1;
                if (count > 0) shown.reactions.put(key, count);
                else shown.reactions.remove(key);
            }
        }
        rebuild();
    }

    private void confirmDelete(ChatRepository.Message message) {
        if (!message.mine) return;
        new android.app.AlertDialog.Builder(this).setTitle("Delete message?")
                .setMessage("This redacts your message for everyone in this room.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    removeShown(java.util.Collections.singletonList(message.id));
                    ChatRepository.deleteMessage(account, roomId, message.id, (event, error) -> {
                        deleting.remove(message.id);
                        if (isFinishing() || isDestroyed()) return;
                        if (error != null) showStatus(error);
                        load();
                    });
                }).show();
    }

    private void showStatus(String text) {
        status.setText(text);
        status.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        String current = CurrentAccount.name();
        if (account == null || (current != null && !account.equalsIgnoreCase(current))) {
            finish();
            return;
        }
        active = true;
        ChatNotifications.showing(account, roomId);
        ChatFeed.listen(account, live, true);
        handler.removeCallbacks(poll);
        handler.postDelayed(poll, POLL_MS);
    }

    @Override
    protected void onPause() {
        active = false;
        ChatNotifications.showing(null, null);
        ChatFeed.listen(account, live, false);
        handler.removeCallbacks(poll);
        super.onPause();
    }

    private void load() {
        if (loading || searchLocating) return;
        loading = true;
        if (messages.isEmpty()) {
            showStatus("Loading messages…");
            ChatRepository.showLoading();
        }
        long requestedAt = SystemClock.elapsedRealtime();
        ChatRepository.messages(account, roomId, null, (page, error) -> {
            loading = false;
            if (isFinishing() || isDestroyed()) return;
            String current = CurrentAccount.name();
            if (current != null && !account.equalsIgnoreCase(current)) {
                finish();
                return;
            }
            if (error != null) {
                showStatus(error);
                return;
            }
            boolean follow = !searchNavigation && (atLatest() || toLatest);
            toLatest = false;
            Object anchor = visibleRow();
            int top = visibleTop();
            applyMediaRules(page);
            boolean added = merge(page, requestedAt, true);
            older = page.older;
            loadThreadReplies();
            if (added) {
                rebuild();
                if (searchTarget != null) positionTarget();
                else if (!firstPositioned && unreadAtOpen > 0) positionUnread();
                else if (follow) scrollToLatest();
                else restorePosition(anchor, top);
            } else if (searchTarget != null) positionTarget();
            else if (!firstPositioned && unreadAtOpen > 0) positionUnread();
            if (unreadAtOpen == 0 && searchTarget == null) firstPositioned = true;
            // Opening a chat reads it, as on Reddit. Later messages are read once scrolled to.
            if (!openedRead && !messages.isEmpty()) {
                openedRead = true;
                markSeen();
            } else if (!openedRead && !request && page.newestEvent != null) {
                // Nothing Reddit lets us show, such as a removed message, can still count as unread.
                openedRead = true;
                ChatRead.markRead(this, account, roomId, System.currentTimeMillis());
                ChatRepository.markRead(account, roomId, page.newestEvent, (marked, failure) -> {
                });
            }
            if (firstPositioned) list.post(this::scrolled);
            showStatus(searchTarget != null ? "Finding message…" : !firstPositioned
                    ? "Locating unread messages…" : messages.isEmpty() ? "No messages yet" : "");
        });
    }

    /**
     * Adds only unseen events, so polling and paging cannot repeat a message. A page requested before
     * the user's last reaction change keeps the reactions already shown, as it predates the change.
     */
    private boolean merge(ChatRepository.Page page, long requestedAt, boolean newest) {
        boolean added = false;
        // The newest page is the truth for the time it covers: a message shown there that it no longer
        // has, such as one kept from last time, was deleted.
        if (newest && !page.messages.isEmpty()) {
            java.util.Set<String> ids = new java.util.HashSet<>();
            long oldest = Long.MAX_VALUE;
            for (ChatRepository.Message message : page.messages) {
                ids.add(message.id);
                oldest = Math.min(oldest, message.timestamp);
            }
            for (java.util.Iterator<ChatRepository.Message> it = messages.iterator(); it.hasNext(); ) {
                ChatRepository.Message shown = it.next();
                // Thread replies aren't in Reddit's timeline, so the page can't say they were deleted.
                if (!shown.id.isEmpty() && shown.timestamp >= oldest && !ids.contains(shown.id)
                        && !threadReplyIds.contains(shown.id) && !shown.isPending()) {
                    it.remove();
                    added = true;
                }
            }
        }
        java.util.Map<String, Integer> known = new java.util.HashMap<>();
        for (int i = 0; i < messages.size(); i++) known.put(messages.get(i).id, i);
        boolean stale = requestedAt < reactionChangedAt;
        for (ChatRepository.Message message : page.messages) {
            if (deleting.contains(message.id)) continue;
            Integer existing = known.get(message.id);
            if (existing == null || message.id.isEmpty()) {
                messages.add(message);
                known.put(message.id, messages.size() - 1);
                added = true;
            } else {
                ChatRepository.Message previous = messages.get(existing);
                if (stale) {
                    message.reactions.clear();
                    message.reactions.putAll(previous.reactions);
                    message.myReactions.clear();
                    message.myReactions.putAll(previous.myReactions);
                }
                if (!previous.body.equals(message.body)
                        || !previous.senderName.equals(message.senderName)
                        || !java.util.Objects.equals(previous.html, message.html)
                        || !java.util.Objects.equals(previous.richText, message.richText)
                        || !previous.reactions.equals(message.reactions)
                        || !previous.myReactions.equals(message.myReactions)
                        || previous.threadReplies != message.threadReplies) {
                    messages.set(existing, message);
                    added = true;
                }
            }
        }
        java.util.Collections.sort(messages, (a, b) -> Long.compare(a.timestamp, b.timestamp));
        return added;
    }

    private void loadOlder() {
        final String from = older;
        if (from == null || from.isEmpty()) return;
        loading = true;
        long requestedAt = SystemClock.elapsedRealtime();
        // Scrolled up to older messages, which are on their way.
        ChatRepository.showLoading();
        ChatRepository.messages(account, roomId, from, (page, error) -> {
            loading = false;
            if (isFinishing() || isDestroyed()) return;
            if (error != null) {
                unreadSeekPages = 5;
                if (!firstPositioned && unreadAtOpen > 0) positionUnread();
                showStatus(error);
                return;
            }
            String current = CurrentAccount.name();
            if (current != null && !account.equalsIgnoreCase(current)) {
                finish();
                return;
            }
            Object anchor = visibleRow();
            int top = visibleTop();
            older = from.equals(page.older) ? null : page.older;
            if (merge(page, requestedAt, false)) {
                rebuild();
                if (!firstPositioned && unreadAtOpen > 0) positionUnread();
                else restorePosition(anchor, top);
            } else if (!firstPositioned && unreadAtOpen > 0) positionUnread();
        });
    }

    /** Goes to the message [id], loading older pages until it is found, and flashes it, as WhatsApp does. */
    private void jumpTo(String id) {
        if (id == null || id.isEmpty() || searchLocating) return;
        searchTarget = id;
        searchFrom = null;
        flashTarget = id;
        positionTarget();
    }

    /** Briefly tints the row [position] shows, so the message gone to stands out. */
    private void flash(View row) {
        android.graphics.drawable.ColorDrawable tint = new android.graphics.drawable.ColorDrawable(
                Chat.accent(this) & 0x00FFFFFF | FLASH_ALPHA << 24);
        row.setForeground(tint);
        android.animation.ObjectAnimator fade = android.animation.ObjectAnimator.ofInt(tint, "alpha", 255, 0);
        fade.setStartDelay(FLASH_HOLD_MS);
        fade.setDuration(FLASH_FADE_MS);
        fade.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                if (row.getForeground() == tint) row.setForeground(null);
            }
        });
        fade.start();
    }

    private void positionTarget() {
        if (targetPosition() >= 0) {
            if (targetDraw == null) {
                targetDraw = () -> {
                    int position = targetPosition();
                    if (position < 0 || isFinishing() || isDestroyed()) {
                        stopTargetDraw();
                        return true;
                    }
                    for (int i = 0; i < list.getChildCount(); i++) {
                        View child = list.getChildAt(i);
                        if (Integer.valueOf(position).equals(child.getTag())
                                && child.getBottom() > list.getPaddingTop()
                                && child.getTop() < list.getHeight() - list.getPaddingBottom()
                                && (child.getTop() <= list.getPaddingTop() + Chat.dp(this, 17)
                                || !list.canScrollVertically(1))) {
                            stopTargetDraw();
                            if (searchTarget.equals(flashTarget)) flash(child);
                            flashTarget = null;
                            searchTarget = null;
                            firstPositioned = true;
                            showStatus("");
                            return true;
                        }
                    }
                    RecyclerViews.scrollTo(layout, position, Chat.dp(this, 16));
                    return true;
                };
                list.getViewTreeObserver().addOnPreDrawListener(targetDraw);
            }
            RecyclerViews.scrollTo(layout, targetPosition(), Chat.dp(this, 16));
            return;
        }
        if (!loading && !searchLocating) {
            searchLocating = true;
            showStatus("Finding message…");
            seekTarget(searchFrom == null ? older : searchFrom);
        }
    }

    private int targetPosition() {
        if (searchTarget == null) return -1;
        for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            if (row instanceof ChatRepository.Message
                    && searchTarget.equals(((ChatRepository.Message) row).id)) return i;
        }
        return -1;
    }

    private void stopTargetDraw() {
        if (targetDraw == null) return;
        if (list.getViewTreeObserver().isAlive())
            list.getViewTreeObserver().removeOnPreDrawListener(targetDraw);
        targetDraw = null;
    }

    private void seekTarget(String from) {
        if (from == null || from.isEmpty()) {
            searchLocating = false;
            searchTarget = null;
            firstPositioned = true;
            showStatus("Message no longer available");
            return;
        }
        ChatRepository.messages(account, roomId, from, false, (page, error) -> {
            if (isFinishing() || isDestroyed() || searchTarget == null) return;
            if (error != null) {
                if (searchFrom != null && searchFrom.equals(from)) {
                    searchFrom = null;
                    seekTarget(older);
                } else {
                    searchLocating = false;
                    searchTarget = null;
                    firstPositioned = true;
                    showStatus(error);
                }
                return;
            }
            for (ChatRepository.Message message : page.messages) {
                if (!searchTarget.equals(message.id)) continue;
                merge(page, SystemClock.elapsedRealtime(), false);
                older = page.older;
                rebuild();
                searchLocating = false;
                positionTarget();
                return;
            }
            if (from.equals(page.older)) seekTarget(null);
            else seekTarget(page.older);
        });
    }

    private void positionUnread() {
        // Seeking ends with no older page, even when the unread count promised more messages.
        if (older != null && !older.isEmpty() && unreadSeekPages < 5 && messages.size() < unreadAtOpen
                && (messages.isEmpty() || readAnchor == 0
                || messages.get(0).timestamp > readAnchor)) {
            unreadSeekPages++;
            showStatus("Locating unread messages…");
            handler.postDelayed(() -> {
                if (!isFinishing() && !isDestroyed() && !loading) loadOlder();
            }, 350);
            return;
        }
        int marker = unreadMarkerPosition();
        if (marker >= 0) RecyclerViews.scrollTo(layout, marker, Chat.dp(this, 8));
        firstPositioned = true;
    }

    /**
     * The one other person in this chat, or null for a group. A chat started as a private message is
     * named after its subject, so its person comes from who sent its messages.
     */
    private String otherPerson() {
        String kind = getIntent().getStringExtra("kind");
        if ("direct".equals(kind)) return getIntent().getStringExtra("title");
        if ("private_group".equals(kind) || "reddit_modmail".equals(kind)) return null;
        String person = null;
        for (ChatRepository.Message message : messages) {
            if (message.mine) continue;
            if (person != null && !person.equalsIgnoreCase(message.senderName)) return null;
            person = message.senderName;
        }
        if (person == null) person = ChatRepository.inviter(roomId);
        return person;
    }

    /** A built message row, and whether it was built as the first of its sender's run. */
    private static final class Built {
        final View view;
        final boolean first;

        Built(View view, boolean first) {
            this.view = view;
            this.first = first;
        }
    }

    /**
     * Message rows already built, by message. A message only gets a new object when it changes, so a
     * refresh rebinds unchanged rows with the same view: no rebuilt bubble, reloaded picture or height
     * change that would move the chat.
     */
    private final java.util.Map<ChatRepository.Message, Built> built = new java.util.IdentityHashMap<>();
    /** Reply counts of the threads whose replies are shown, by the thread's first message. */
    private final java.util.Map<String, Integer> threadsLoaded = new java.util.HashMap<>();
    private final java.util.Set<String> threadReplyIds = new java.util.HashSet<>();
    /** The quoted message being gone to, flashed once it shows. */
    private String flashTarget;
    private static final int FLASH_ALPHA = 0x40;
    private static final long FLASH_HOLD_MS = 600;
    private static final long FLASH_FADE_MS = 600;

    private View row(int position) {
        Object item = rows.get(position);
        if (item instanceof String) return Chat.dayDivider(this, (String) item);
        if (item instanceof UnreadMarker) return unreadBanner();
        if (item instanceof Intro) return intro();
        ChatRepository.Message message = (ChatRepository.Message) item;
        Object previous = position == 0 ? null : rows.get(position - 1);
        boolean first = !(previous instanceof ChatRepository.Message)
                || !((ChatRepository.Message) previous).sender.equals(message.sender)
                || message.timestamp - ((ChatRepository.Message) previous).timestamp > 5 * 60_000L;
        Built known = built.get(message);
        if (known != null && known.first == first) return known.view;
        Runnable tap = selected.isEmpty() ? null : () -> toggleSelection(message);
        View view = ChatBubble.create(this, message, quoted(message), first,
                () -> replyTo(message), () -> messageActions(message),
                key -> toggleReaction(message, key), tap, selected.contains(message.id),
                () -> jumpTo(message.replyId));
        // Faded until the server has it.
        if (message.isPending()) view.setAlpha(PENDING_ALPHA);
        built.put(message, new Built(view, first));
        return view;
    }

    /**
     * Loads the replies of threads started by shown messages and shows them in the conversation, each
     * quoting the thread's first message, as WhatsApp shows replies. Reddit's timeline leaves them out.
     */
    private void loadThreadReplies() {
        for (ChatRepository.Message root : new java.util.ArrayList<>(messages)) {
            if (root.threadReplies <= 0) continue;
            Integer loaded = threadsLoaded.get(root.id);
            if (loaded != null && loaded == root.threadReplies) continue;
            threadsLoaded.put(root.id, root.threadReplies);
            ChatRepository.threadMessages(account, roomId, root.id, (thread, error) -> {
                if (thread == null || isFinishing() || isDestroyed()) return;
                java.util.Map<String, Integer> known = new java.util.HashMap<>();
                for (int i = 0; i < messages.size(); i++) known.put(messages.get(i).id, i);
                boolean changed = false;
                for (ChatRepository.Message reply : thread) {
                    if (reply.id.isEmpty() || reply.id.equals(root.id)) continue;
                    ChatRepository.Message shown = ChatRepository.inThread(reply, root.id);
                    threadReplyIds.add(shown.id);
                    Integer existing = known.get(shown.id);
                    if (existing == null) messages.add(shown);
                    else if (!messages.get(existing).body.equals(shown.body)
                            || !messages.get(existing).reactions.equals(shown.reactions)) messages.set(existing, shown);
                    else continue;
                    changed = true;
                }
                if (!changed) return;
                boolean follow = atLatest();
                Object anchor = visibleRow();
                int top = visibleTop();
                java.util.Collections.sort(messages, (a, b) -> Long.compare(a.timestamp, b.timestamp));
                rebuild();
                if (follow) scrollToLatest();
                else restorePosition(anchor, top);
            });
        }
    }

    /** The topmost row showing, whose position its view was bound with. */
    private View firstShown() {
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child.getBottom() > list.getPaddingTop() && child.getTag() instanceof Integer) return child;
        }
        return null;
    }

    private int lastVisiblePosition() {
        for (int i = list.getChildCount() - 1; i >= 0; i--) {
            View child = list.getChildAt(i);
            if (child.getTop() < list.getHeight() - list.getPaddingBottom() && child.getTag() instanceof Integer)
                return (Integer) child.getTag();
        }
        return -1;
    }

    private boolean atLatest() {
        return rows.isEmpty() || lastVisiblePosition() >= rows.size() - 1;
    }

    private void scrolled() {
        View first = firstShown();
        if (first != null && (Integer) first.getTag() == 0 && older != null && !loading && firstPositioned) loadOlder();
        boolean latest = atLatest();
        // A resize reports a scroll too. What counts is whether the newest was in view before it.
        if (!list.isInLayout() && !searchNavigation) latestShown = latest;
        jump.setVisibility(latest ? View.GONE : View.VISIBLE);
        if (latest) markSeen();
    }

    private void scrollToLatest() {
        searchNavigation = false;
        if (!rows.isEmpty()) RecyclerViews.scrollTo(layout, rows.size() - 1, 0);
    }

    /**
     * Sends the read receipt for the newest message once it has been seen, as Reddit does on opening a
     * chat. The unread line stays where it was until the chat is opened again.
     */
    private void markSeen() {
        if (request || messages.isEmpty()) return;
        ChatRepository.Message latest = messages.get(messages.size() - 1);
        if (latest.id.isEmpty() || latest.id.equals(receiptFor)) return;
        receiptFor = latest.id;
        ChatRead.markRead(this, account, roomId, latest.timestamp);
        if (latest.mine) return;
        ChatRepository.markRead(account, roomId, latest.id, (marked, error) -> {
            if (error != null) receiptFor = null;
        });
    }

    private Object visibleRow() {
        View first = firstShown();
        return first == null ? null : rows.get(Math.min((Integer) first.getTag(), rows.size() - 1));
    }

    private int visibleTop() {
        View first = firstShown();
        return first == null ? 0 : first.getTop() - list.getPaddingTop();
    }

    private void restorePosition(Object anchor, int top) {
        if (anchor == null) return;
        int index = rows.indexOf(anchor);
        if (index >= 0) RecyclerViews.scrollTo(layout, index, top);
    }

    private int unreadMarkerPosition() {
        for (int i = 0; i < rows.size(); i++)
            if (rows.get(i) instanceof UnreadMarker) return i;
        return -1;
    }

    /** "New messages" rule above the first unread. Tapping it sends the read receipt. */
    private View unreadBanner() {
        LinearLayout banner = new LinearLayout(this);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(Chat.dp(this, 16), Chat.dp(this, 12), Chat.dp(this, 16), Chat.dp(this, 4));
        View rule = new View(this);
        rule.setBackgroundColor(Chat.accent(this));
        banner.addView(rule, new LinearLayout.LayoutParams(0, Math.max(1, Chat.dp(this, 1)), 1));
        TextView label = Chat.line(this, 12, android.graphics.Typeface.BOLD);
        label.setText(unreadAtOpen + " new · Mark read");
        label.setTextColor(Chat.accent(this));
        label.setPadding(Chat.dp(this, 8), 0, 0, 0);
        banner.addView(label);
        banner.setOnClickListener(view -> markLatestRead());
        return banner;
    }

    /** Flattens messages into days and positions the unread divider before the first unread. */
    private void rebuild() {
        rows.clear();
        long previous = 0;
        int unreadStart = -1;
        if (unreadAtOpen > 0 && !messages.isEmpty()) {
            for (int i = 0; i < messages.size(); i++) {
                if (messages.get(i).timestamp > readAnchor) { unreadStart = i; break; }
            }
            if (unreadStart < 0) unreadStart = Math.max(0, messages.size() - unreadAtOpen);
        }
        if (request) rows.add(new Intro());
        for (int i = 0; i < messages.size(); i++) {
            ChatRepository.Message message = messages.get(i);
            if (previous == 0 || !Chat.sameDay(previous, message.timestamp))
                rows.add(Chat.day(message.timestamp));
            if (i == unreadStart) rows.add(new UnreadMarker());
            rows.add(message);
            previous = message.timestamp;
        }
        java.util.Set<ChatRepository.Message> shown = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        shown.addAll(messages);
        built.keySet().retainAll(shown);
        RecyclerViews.changed(adapter);
    }

    private void submit() {
        String text = input.getText().toString().trim();
        String current = CurrentAccount.name();
        if (text.isEmpty() || (current != null && !account.equalsIgnoreCase(current))) return;
        ChatRepository.Message reply = replying;
        // Shown at once, and replaced by the server's copy once it is sent.
        String me = "";
        for (int i = messages.size() - 1; i >= 0 && me.isEmpty(); i--)
            if (messages.get(i).mine) me = messages.get(i).sender;
        ChatRepository.Message pending = ChatRepository.Message.pending(me, account, text,
                reply == null ? null : reply.id);
        messages.add(pending);
        input.setText("");
        replyTo(null);
        rebuild();
        scrollToLatest();
        ChatRepository.send(account, roomId, text, pending.replyId, (eventId, error) -> {
            if (isFinishing() || isDestroyed()) return;
            String now = CurrentAccount.name();
            if (now != null && !account.equalsIgnoreCase(now)) {
                finish();
                return;
            }
            int index = messages.indexOf(pending);
            if (error != null) {
                // Not sent: the text goes back to the box to try again.
                if (index >= 0) messages.remove(index);
                built.remove(pending);
                rebuild();
                if (input.getText().length() == 0) {
                    input.setText(text);
                    input.setSelection(text.length());
                    if (reply != null) replyTo(reply);
                }
                showStatus(error);
                return;
            }
            if (index >= 0 && eventId != null && !eventId.isEmpty()) {
                messages.set(index, pending.sent(eventId));
                built.remove(pending);
            }
            toLatest = true;
            load();
        });
    }
}
