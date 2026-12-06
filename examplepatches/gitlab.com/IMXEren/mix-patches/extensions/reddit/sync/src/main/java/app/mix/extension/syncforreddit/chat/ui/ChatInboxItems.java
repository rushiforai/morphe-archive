/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatRead;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.chat.data.ChatStore;
import app.morphe.extension.shared.Utils;

/**
 * Chats with unread messages, listed in Sync's Inbox as unread messages until they are read, and opened
 * at their first unread message from there.
 */
public final class ChatInboxItems {
    private static final String ID_PREFIX = "mixchat";

    private ChatInboxItems() {}

    /** The selected account's unread chats as Inbox messages, from the saved chats. */
    public static JSONArray items() throws JSONException {
        JSONArray items = new JSONArray();
        String account = CurrentAccount.name();
        if (account == null) return items;
        Context context = Utils.getContext();
        for (ChatRepository.Room room : ChatStore.rooms(account)) {
            if (room.isRequest() || ChatRead.unread(context, account, room) <= 0) continue;
            String id = id(room.id);
            JSONObject data = new JSONObject()
                    .put("id", id)
                    .put("name", "t4_" + id)
                    .put("created_utc", (int) (room.timestamp / 1000))
                    .put("author", room.sender == null || room.sender.isEmpty() ? room.title : room.sender)
                    .put("dest", account)
                    .put("subreddit", JSONObject.NULL)
                    .put("subject", room.title)
                    .put("body", room.preview == null ? "" : room.preview)
                    .put("new", true)
                    .put("was_comment", false)
                    .put("context", "");
            items.put(new JSONObject().put("kind", "t4").put("data", data));
        }
        return items;
    }

    /** Opens [message]'s chat when it is one of these, as its notification does. */
    public static boolean open(View view, Object message) {
        String id = message == null ? null : messageId(message);
        if (id == null || !id.startsWith(ID_PREFIX)) return false;
        Context context = view.getContext();
        String account = CurrentAccount.name();
        ChatRepository.Room room = room(account, id);
        Intent intent = room == null ? new Intent(context, ChatRoomsActivity.class)
                : ChatRoomsActivity.roomExtras(new Intent(context, ChatThreadActivity.class), account, room)
                .putExtra("unread", Math.max(1, ChatRead.unread(context, account, room)));
        context.startActivity(intent);
        // Opened is read, so the row goes, as it would on the next load of the Inbox.
        show(row(view), false);
        return true;
    }

    /**
     * Sync showed [message] in the row holding [card]. Sync's list stays as loaded, so a chat read since
     * is hidden here.
     */
    public static void bind(View card, Object message) {
        String id = message == null ? null : messageId(message);
        boolean ours = id != null && id.startsWith(ID_PREFIX);
        String account = CurrentAccount.name();
        ChatRepository.Room room = ours ? room(account, id) : null;
        show(row(card), !ours || room != null && ChatRead.unread(card.getContext(), account, room) > 0);
    }

    private static ChatRepository.Room room(String account, String id) {
        if (account == null) return null;
        for (ChatRepository.Room each : ChatStore.rooms(account))
            if (id(each.id).equals(id)) return each;
        return null;
    }

    /** The list row [view] is in. */
    private static View row(View view) {
        View row = view;
        while (row.getParent() instanceof View && !isList(row.getParent())) row = (View) row.getParent();
        return row;
    }

    private static boolean isList(Object view) {
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass())
            if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) return true;
        return false;
    }

    /** Shows [row], or collapses it to nothing. Rows are reused, so a hidden one is shown again. */
    private static void show(View row, boolean shown) {
        if ((row.getVisibility() == View.VISIBLE) == shown) return;
        android.view.ViewGroup.LayoutParams params = row.getLayoutParams();
        if (shown) {
            Object height = row.getTag(HEIGHT_TAG);
            if (params != null && height instanceof Integer) params.height = (Integer) height;
            row.setVisibility(View.VISIBLE);
        } else {
            if (params != null) {
                row.setTag(HEIGHT_TAG, params.height);
                params.height = 0;
            }
            row.setVisibility(View.GONE);
        }
        if (params != null) row.setLayoutParams(params);
    }

    private static final int HEIGHT_TAG = 0x7f6d6978;

    private static String id(String roomId) {
        return ID_PREFIX + Integer.toHexString(roomId.hashCode());
    }

    /** The id Sync read for an Inbox message. Filled in by the patch. */
    private static String messageId(Object message) {
        throw new UnsupportedOperationException();
    }
}
