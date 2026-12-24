package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Precompute the empty search once per published revision, off the UI thread. */
final class ChatBrowse {
    final List<ChatSearchIndex.Match> messages;
    final List<ChatSearchIndex.Match> media = new ArrayList<>();
    final List<ChatSearchIndex.Match> pins = new ArrayList<>();
    final List<ChatSearchIndex.Match> links = new ArrayList<>();

    /** Results of a search for words. A picture is also found by the message shown with it. */
    ChatBrowse(List<ChatSearchIndex.Match> messages, ChatSearchIndex index, ChatHistoryCursor.Window window) {
        this(messages);
        Set<String> found = new HashSet<>();
        for (ChatSearchIndex.Match match : media) found.add(match.message.id);
        int before = media.size();
        for (ChatSearchIndex.Match match : messages) {
            for (ChatSearchIndex.Message picture : index.mediaWith(match.message)) {
                if (picture.timestamp >= window.from && picture.timestamp < window.until && found.add(picture.id))
                    media.add(new ChatSearchIndex.Match(picture, 0, match.matchedTerms));
            }
        }
        if (media.size() > before) media.sort((a, b) -> ChatSearchIndex.ORDER.compare(a.message, b.message));
    }

    ChatBrowse(List<ChatSearchIndex.Match> messages) {
        this.messages = messages;
        for (ChatSearchIndex.Match match : messages) {
            if (match.message.isMedia()) media.add(match);
            if (match.message.pinned) pins.add(match);
            if (match.message.hasLink()) links.add(match);
        }
    }
}
