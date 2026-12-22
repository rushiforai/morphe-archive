package app.tweakbox.extension.reddit;

import java.util.List;

/**
 * Follows one jump to a message. Reddit loads an old message before the ones after it. It then has nothing to put below
 * the message, so the message ends up at the bottom of the screen and stays there. Sending the jump again once the later
 * messages have arrived puts it where every other jump does.
 */
final class ChatJump {
    /** Enough messages to fill the screen below the target. */
    static final int BELOW = 12;
    /** The user may have scrolled on by then. */
    private static final long LIMIT_MS = 1500;

    final String room, event;
    /** How many later messages the chat has, as far as search knows. */
    private final int newer;
    private final long started = System.currentTimeMillis();
    private static final long LOAD_LIMIT_MS = 10000;
    private int below = -1;
    private int placed = -1;
    private long found;

    ChatJump(String room, String event, int newer) {
        this.room = room;
        this.event = event;
        this.newer = Math.min(BELOW, newer);
    }

    /** How many messages search knows after this one. Their list starts with the newest. */
    static int later(ChatCache cache, String room, String event) {
        List<ChatSearchIndex.Message> known = cache == null ? null : cache.index.byRoom.get(room);
        for (int i = 0; known != null && i < Math.min(known.size(), BELOW); i++) {
            if (known.get(i).id.equals(event)) return i;
        }
        return known == null ? 0 : BELOW;
    }

    /** The chat shows these messages now. True when the jump has to be sent again. */
    boolean offer(List<?> messages) {
        if (over()) return false;
        return count(below(messages), System.currentTimeMillis());
    }

    boolean centers(String id, long time) {
        return event.equals(id) && time - started <= LOAD_LIMIT_MS && (found == 0 || time - found <= LIMIT_MS);
    }

    boolean count(int now, long time) {
        if (now < 0) return false;
        if (found == 0) found = time;
        below = now;
        if (placed < 0) {
            // Reddit places the message itself the first time.
            placed = now;
            return false;
        }
        if (placed >= BELOW || now <= placed || time - found > LIMIT_MS) return false;
        placed = now;
        return true;
    }

    /** Messages after the target, or -1 while the chat does not show it. */
    private int below(List<?> messages) {
        long sent = -1;
        for (int i = messages.size() - 1; i >= 0 && sent < 0; i--) {
            ChatSearchIndex.VisibleEvent row = ChatSearchIndex.readMessage(messages.get(i), room);
            if (row != null && event.equals(row.id)) sent = row.timestamp;
        }
        if (sent < 0) return -1;
        int after = 0;
        for (Object message : messages) {
            ChatSearchIndex.VisibleEvent row = ChatSearchIndex.readMessage(message, room);
            if (row != null && row.timestamp > sent && ++after >= BELOW) break;
        }
        return after;
    }

    boolean loaded() { return below >= 0; }

    /** Nothing more will move this message. */
    boolean settled() { return settled(System.currentTimeMillis()); }

    boolean settled(long time) { return loaded() && (below >= newer || time - found > LIMIT_MS / 2); }

    boolean over() { return placed >= BELOW || !centers(event, System.currentTimeMillis()); }
}
