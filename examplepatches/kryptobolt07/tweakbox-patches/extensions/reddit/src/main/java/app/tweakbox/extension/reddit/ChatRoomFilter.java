package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Room type and status: one filter and one set of labels. Choices of the same sort widen, both sorts narrow. */
final class ChatRoomFilter {
    static final String UNREAD = "status.UNREAD";

    /** Token, string suffix and icon. Types come first. */
    static final String[][] OPTIONS = {
            {"type.DIRECT", "kind_direct", "icon_user_fill"},
            {"type.GROUP", "group", "icon_users"},
            {"type.MODMAIL", "kind_modmail", "icon_chat_fill"},
            {"type.COMMUNITY", "kind_community", "icon_chat_group"},
            {"type.UNKNOWN", "kind_unknown", "icon_chat_fill"},
            {UNREAD, "status_unread", "icon_message"},
            {"status.JOINED", "status_joined", "icon_chat_fill"},
            {"status.HIDDEN", "status_hidden", "icon_incognito"},
            {"status.REQUEST", "status_request", "icon_clock"},
            {"status.LEFT", "status_left", "icon_clock"},
            {"status.BANNED", "status_banned", "icon_clock"},
            {"status.UNKNOWN", "status_unknown", "icon_clock"},
            {"status.DELETED", "status_deleted", "icon_delete"},
    };

    private ChatRoomFilter() {}

    static boolean matches(ChatPeople.Member room, ChatSelections kinds) {
        return matches(room, kinds, Collections.emptySet());
    }

    static boolean matches(ChatPeople.Member room, ChatSelections kinds, Set<String> unread) {
        boolean types = false, type = false, statuses = false, status = false;
        for (String token : kinds.ids()) {
            if (UNREAD.equals(token)) {
                if (!unread.contains(room.id)) return false;
            } else if (token.startsWith("type.")) {
                types = true;
                type |= room.type != null && token.equals("type." + room.type);
            } else {
                statuses = true;
                // Joined means visible in Reddit's own list. Hidden and deleted combine with any membership.
                status |= "status.DELETED".equals(token) ? room.gone : "status.HIDDEN".equals(token) ? room.hidden
                        : room.status != null && token.equals("status." + room.status)
                        && !(room.hidden && room.status == ChatRooms.Status.JOINED);
            }
        }
        return (!types || type) && (!statuses || status);
    }

    static List<ChatPeople.Member> filter(List<ChatPeople.Member> rooms, ChatSelections kinds) {
        return filter(rooms, kinds, Collections.emptySet());
    }

    static List<ChatPeople.Member> filter(List<ChatPeople.Member> rooms, ChatSelections kinds, Set<String> unread) {
        if (kinds.ids().isEmpty()) return rooms;
        List<ChatPeople.Member> result = new ArrayList<>();
        for (ChatPeople.Member room : rooms) if (matches(room, kinds, unread)) result.add(room);
        return result;
    }

    /** The exact rooms a search may touch. An impossible combination must not fall back to every chat. */
    static ChatSelections scope(List<ChatPeople.Member> rooms, ChatQuery.FilterSpec spec) {
        return scope(rooms, spec, Collections.emptySet());
    }

    static ChatSelections scope(List<ChatPeople.Member> rooms, ChatQuery.FilterSpec spec, Set<String> unread) {
        if (spec.kinds.ids().isEmpty()) return spec.rooms;
        List<String> ids = new ArrayList<>();
        for (ChatPeople.Member room : rooms) {
            if (matches(room, spec.kinds, unread) && (spec.inRoomId == null || spec.rooms.contains(room.id))) ids.add(room.id);
        }
        return ChatSelections.of(ids.isEmpty() ? Collections.singleton("\0") : ids);
    }

    static String label(Context context, String token) {
        for (String[] option : OPTIONS) if (option[0].equals(token)) return context.getString(string(context, option[1]));
        return "";
    }

    static String label(Context context, ChatSelections kinds) {
        int extra = kinds.ids().size() - 1;
        return label(context, kinds.latest()) + (extra > 0 ? " +" + extra : "");
    }

    /** What sets a chat apart from a plain direct chat. Empty for one of those. */
    static String badge(Context context, ChatPeople.Member room) {
        StringBuilder out = new StringBuilder();
        if (room.status != null && room.status != ChatRooms.Status.JOINED) {
            append(out, label(context, "status." + room.status));
        }
        if (room.hidden) append(out, label(context, "status.HIDDEN"));
        if (room.denied) append(out, context.getString(string(context, "status_no_history")));
        if (room.type != null && room.type != ChatRooms.Type.DIRECT) {
            append(out, label(context, "type." + room.type));
            if (!room.community.isEmpty() && !room.name.equals("r/" + room.community)) {
                append(out, "r/" + room.community);
            }
        }
        return out.toString();
    }

    private static void append(StringBuilder out, String part) {
        if (part.isEmpty()) return;
        if (out.length() > 0) out.append(" · ");
        out.append(part);
    }
}
