package io.github.sabopura.violatv.chat;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B19. Twitch draws a reply with a line above it: "Replying to", the name and the message it answers. That
 * line is the message's header, made once when the message becomes a chat row. While the switch is on, a reply gets
 * no header, so its row is as tall as any other. A message that is not a reply keeps its header (a shared chat's
 * "Cheered in" line), since Twitch only makes that one for messages without a reply.
 */
public final class Replies {
    private static final int FEATURE = Features.CHAT_HIDE_REPLIES;

    private Replies() {
    }

    /** Hook (SkipIf at the entry of the maker of a message's header, which then makes none): true for a reply. */
    public static boolean header(Object message) {
        try {
            return on() && message != null && replyOf(message) != null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a live message's reply (null for a message that is not one). */
    static Object replyOf(Object message) {
        return null;
    }
}
