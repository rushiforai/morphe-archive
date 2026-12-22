package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

/** Build picker rows from local data without running a message query for each tap. */
final class ChatFilterSuggestions {
    static List<ChatSearchRows.Item> build(Context activity, ChatFilters.DraftFilter draftFilter,
            String draftInputText, ChatQuery.FilterSpec draftSelections,
            List<ChatPeople.Member> allRooms, List<ChatSearchIndex.SenderOption> allSenders, ChatNames names,
            java.util.Set<String> unread) {
        List<ChatSearchRows.Item> out = new ArrayList<>();
        String needle = ChatSearchIndex.fold(draftInputText);

        if (draftFilter == ChatFilters.DraftFilter.HAS) {
            String[][] options = {
                    {"thread", "thread_desc", "icon_chat_fill"},
                    {"link", "link_desc", "icon_link"},
                    {"image", "image_desc", "icon_image"},
                    {"gif", "gif_desc", "icon_gif"},
                    {"sticker", "sticker_desc", "icon_emoji"},
            };
            for (String[] opt : options) {
                String label = activity.getString(string(activity, opt[0]));
                String desc = activity.getString(string(activity, opt[1]));
                if (needle.isEmpty() || ChatSearchIndex.fold(label + " " + desc).contains(needle)) {
                    out.add(ChatSearchRows.Item.filterOption(
                            opt[0], label, desc, opt[2], draftSelections.types.contains(opt[0])));
                }
            }
            return out;
        }

        if (draftFilter == ChatFilters.DraftFilter.KIND) {
            for (String[] opt : ChatRoomFilter.OPTIONS) {
                String label = activity.getString(string(activity, opt[1]));
                ChatSelections only = ChatSelections.of(java.util.Collections.singleton(opt[0]));
                int count = ChatRoomFilter.filter(allRooms, only, unread).size();
                boolean chosen = draftSelections.kinds.contains(opt[0]);
                if ((count > 0 || chosen || ChatRoomFilter.UNREAD.equals(opt[0])) && (needle.isEmpty() || ChatSearchIndex.fold(label).contains(needle))) {
                    out.add(ChatSearchRows.Item.filterOption(opt[0], label,
                            activity.getResources().getQuantityString(
                                    ChatSearchUi.resource(activity, "plurals", ChatSearchUi.PREFIX + "chats"), count, count), opt[2], chosen));
                }
            }
            return out;
        }

        if (draftFilter == ChatFilters.DraftFilter.IN_CHAT) {
            for (ChatPeople.Member room : allRooms) {
                if (needle.isEmpty() || room.searchable.contains(needle)) {
                    out.add(ChatSearchRows.Item.person(room, null, draftSelections.rooms.contains(room.id)));
                }
            }
            return out;
        }

        // FROM
        for (ChatSearchIndex.SenderOption option : allSenders) {
            boolean gone = names.deleted(option.id);
            if (!needle.isEmpty() && !option.searchable.contains(needle)
                    && !(gone && ChatPeople.GONE.contains(needle))) continue;
            String title = option.self ? activity.getString(string(activity, "you")) : option.displayName;
            String sub = option.duplicateName
                    ? activity.getString(string(activity, "username"), option.username) + " · " + option.shortId()
                    : activity.getString(string(activity, "username"), option.username);
            ChatPeople.Member asMember = ChatPeople.Member.person(option.id, title, option.avatar, gone);
            out.add(ChatSearchRows.Item.person(asMember, sub, draftSelections.senders.contains(option.id)));
        }
        return out;
    }
}
