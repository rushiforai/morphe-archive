package app.morphe.extension.syncforreddit.ui.messages;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Lets a message to a person be sent without a subject.
 *
 * <p>Reddit delivers a new message as a Reddit Chat message, where a subject is never shown to
 * anyone. Sync's editor still refuses to send without one, so writing to somebody means
 * inventing a line that no one will ever read.
 *
 * <p><b>A message to a subreddit's moderators is left alone.</b> That one is still an old-style
 * message, the subject is what moderators see in their queue, and a message filed under
 * <i>Message</i> is worse than being asked for a subject.
 *
 * @noinspection unused
 */
public final class Messages {
    /** What an unwritten subject becomes, where one is needed but not read. */
    private static final String ANYTHING = "Message";

    private Messages() {}

    /**
     * Called where the editor is about to refuse an empty subject.
     *
     * @param typed What the reader wrote, which may be nothing.
     * @param to    Who it is going to, as the editor's own field holds it.
     * @return The subject to send, or what was typed where the demand should stand.
     */
    public static String subjectFor(@Nullable String typed, @Nullable String to) {
        if (typed != null && !typed.trim().isEmpty()) {
            return typed;
        }
        if (toModerators(to)) {
            Logger.printDebug(() -> "messages: a subject is still wanted for " + to);
            return typed == null ? "" : typed;
        }
        Logger.printDebug(() -> "messages: sending to " + to + " without a subject");
        return ANYTHING;
    }

    private static boolean toModerators(@Nullable String to) {
        if (to == null) {
            return false;
        }
        String named = to.trim().toLowerCase(java.util.Locale.ROOT);
        return named.startsWith("r/") || named.startsWith("/r/");
    }
}
