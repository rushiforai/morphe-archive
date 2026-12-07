package io.github.sabopura.violatv.chat;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** What the chat filters (feature E3) make of a message, for other features: nothing while they are off. */
public final class ChatVerdicts {
    public static final String HIDE = ChatFilters.HIDE;
    public static final String HIGHLIGHT = ChatFilters.HIGHLIGHT;

    private ChatVerdicts() {
    }

    /** Hide, highlight, or null for a message from [user] (shown as [name]) that reads [text]. */
    public static String of(String user, String name, String text) {
        if (!Settings.enabled(Features.CHAT_FILTERS) || Guard.failed(Features.CHAT_FILTERS)) return null;
        return ChatFilters.verdict(user, name, text);
    }

    /** What one live chat token (as Twitch prints it) shows as text (a censored word as its stars), or null for a token with none (ChatText). */
    public static String text(Object token) {
        return ChatText.part(String.valueOf(token));
    }

    /** The ID of the Twitch emote one live chat token is, or null for another token (ChatText). */
    public static String emoteId(Object token) {
        return ChatText.emoteId(String.valueOf(token));
    }

    /** What live chat [tokens] say for the lists [of] matches: a censored word as itself (ChatText.matched); never shown. */
    public static String matched(java.util.List<?> tokens) {
        return ChatText.matched(tokens);
    }
}
