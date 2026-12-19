package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.List;

/** Precompute the empty search once per published revision, off the UI thread. */
final class ChatBrowse {
    final List<ChatSearchIndex.Match> messages;
    final List<ChatSearchIndex.Match> media = new ArrayList<>();
    final List<ChatSearchIndex.Match> pins = new ArrayList<>();
    final List<ChatSearchIndex.Match> links = new ArrayList<>();

    ChatBrowse(List<ChatSearchIndex.Match> messages) {
        this.messages = messages;
        for (ChatSearchIndex.Match match : messages) {
            if (match.message.isMedia()) media.add(match);
            if (match.message.pinned) pins.add(match);
            if (match.message.hasLink()) links.add(match);
        }
    }
}
