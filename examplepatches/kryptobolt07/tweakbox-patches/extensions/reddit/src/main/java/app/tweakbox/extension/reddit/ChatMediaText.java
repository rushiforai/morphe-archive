package app.tweakbox.extension.reddit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The message that belongs to each picture. Reddit sends a picture with only a file name and any text typed with it as
 * a message of its own, so the text is the one its sender sent directly before or after the picture.
 */
final class ChatMediaText {
    /** Further apart than this, two messages in a row are not about each other. */
    static final long WINDOW_MS = 60_000;
    private static final int LONGEST = 256;

    private ChatMediaText() {}

    /** Text messages by the id of the picture they go with. Pictures sent in one go share it. {@code rows} is one chat in time order. */
    static Map<String, ChatSearchIndex.Message> pair(List<ChatSearchIndex.Message> rows) {
        Map<String, ChatSearchIndex.Message> found = new HashMap<>();
        for (int i = 0; i < rows.size(); i++) {
            ChatSearchIndex.Message picture = rows.get(i);
            if (!picture.isMedia() || "sticker".equals(picture.media)) continue;
            ChatSearchIndex.Message one = neighbour(rows, i, -1), other = neighbour(rows, i, 1);
            ChatSearchIndex.Message text = one == null ? other : other == null ? one
                    : distance(picture, one) < distance(picture, other) ? one : other;
            if (text != null) found.put(picture.id, text);
        }
        return found;
    }

    private static ChatSearchIndex.Message neighbour(List<ChatSearchIndex.Message> rows, int from, int step) {
        ChatSearchIndex.Message picture = rows.get(from);
        for (int i = from + step; i >= 0 && i < rows.size(); i += step) {
            ChatSearchIndex.Message row = rows.get(i);
            if (distance(picture, row) > WINDOW_MS) return null;
            // A thread is a conversation of its own, mixed into the same list.
            if (!Objects.equals(row.thread, picture.thread)) continue;
            if (!row.senderKey().equals(picture.senderKey())) return null;
            if (!row.isMedia()) return row;
        }
        return null;
    }

    private static long distance(ChatSearchIndex.Message a, ChatSearchIndex.Message b) {
        return Math.abs(a.timestamp - b.timestamp);
    }

    /** One line to show with a picture: its own caption, else the message sent with it. */
    static String of(ChatSearchIndex.Message picture, ChatSearchIndex.Message beside) {
        String own = ChatMediaRows.message(picture.body);
        if (!own.isEmpty() || beside == null) return own;
        String text = beside.body.length() > LONGEST ? beside.body.substring(0, LONGEST) : beside.body;
        return text.trim().replaceAll("\\s+", " ");
    }
}
