package app.tweakbox.extension.reddit;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** What the last query, restore or warm browse produced. The controller reads it; only this class fills it. */
final class ChatSearchResults {
    /** Bumped on every new answer so pages know to rebuild their rows. */
    int version;
    List<ChatSearchIndex.Match> messages = Collections.emptyList();
    List<ChatSearchIndex.Match> media = Collections.emptyList();
    List<ChatSearchIndex.Match> pins = Collections.emptyList();
    List<ChatSearchIndex.Match> links = Collections.emptyList();
    List<String> unresolvedPins = Collections.emptyList();
    List<ChatPeople.Member> peopleOrChats = Collections.emptyList();
    List<String> highlightTerms = Collections.emptyList();
    Set<String> eligibleIds = Collections.emptySet();
    int totalAvailableMessages;
    String warningKey;
    String warningArg;
    List<ChatPeople.Member> allRooms = Collections.emptyList();
    Map<String, ChatPeople.Member> roomById = Collections.emptyMap();
    String currentUserId;
    List<ChatSearchIndex.SenderOption> allSenders = Collections.emptyList();
    Map<String, Integer> roomMatchCounts = Collections.emptyMap();
    ChatNames currentNames = new ChatNames();

    /** Loads the warm browse lists of a cache. The caller checked {@code observed.browse != null}. */
    void warm(ChatCache observed) {
        version++;
        totalAvailableMessages = observed.index.totalMessages();
        eligibleIds = observed.index.ids;
        messages = observed.browse.messages;
        media = observed.browse.media;
        links = observed.browse.links;
        pins = observed.browse.pins;
        peopleOrChats = allRooms = observed.rooms;
        roomById = observed.roomById;
        allSenders = observed.index.senders;
        currentUserId = observed.currentUserId;
        currentNames = observed.names;
    }

    /** Takes back the answer that was on screen when the user left. Room match counts and warning follow below. */
    void restore(ChatResultSet snap) {
        version++;
        totalAvailableMessages = snap.cache.index.totalMessages();
        eligibleIds = snap.cache.index.ids;
        messages = snap.messageMatches;
        media = snap.mediaMatches;
        pins = snap.pinMatches;
        links = snap.linkMatches;
        unresolvedPins = snap.unresolvedPins;
        peopleOrChats = snap.peopleOrChats;
        allRooms = snap.cache.rooms;
        roomById = snap.cache.roomById;
        currentUserId = snap.cache.currentUserId;
        currentNames = snap.cache.names;
        allSenders = snap.allSenders;
    }

    /** Second half of a restore. The pills are redrawn between the two halves, as before. */
    void restoreTail(ChatResultSet snap) {
        roomMatchCounts = snap.roomMatchCounts;
        highlightTerms = snap.highlightTerms;
        warningKey = snap.warningKey;
        warningArg = snap.warningArg;
    }

    /** Applies a finished batch. Returns true when the room portraits were replaced. */
    boolean apply(ChatCache loaded, ChatSearchBatch batch) {
        version++;
        totalAvailableMessages = batch.available;
        eligibleIds = batch.highlighted;
        messages = batch.matches.messages;
        media = batch.matches.media;
        pins = batch.matches.pins;
        links = batch.matches.links;
        unresolvedPins = batch.parsed.hasCriteria ? Collections.emptyList() : loaded.unresolvedPinIds;
        peopleOrChats = batch.directory;
        boolean newPortraits = roomById != loaded.roomById;
        allRooms = loaded.rooms;
        roomById = loaded.roomById;
        currentUserId = loaded.currentUserId;
        currentNames = loaded.names;
        allSenders = batch.senderOptions;
        return newPortraits;
    }

    /** Second half of apply: the parts that the pill redraw does not read. */
    void applyTail(ChatSearchBatch batch) {
        roomMatchCounts = batch.activeRoomCounts;
        highlightTerms = batch.parsed.positiveTerms;
        warningKey = batch.parsed.warningKey;
        warningArg = batch.parsed.warningArg;
    }

    void fail() {
        version++;
        messages = Collections.emptyList();
        media = Collections.emptyList();
        pins = Collections.emptyList();
        links = Collections.emptyList();
        peopleOrChats = Collections.emptyList();
    }

    List<ChatSearchIndex.Match> active(ChatSearchMode.Tab tab) {
        return tab == ChatSearchMode.Tab.MEDIA ? media
                : tab == ChatSearchMode.Tab.PINS ? pins
                : tab == ChatSearchMode.Tab.LINKS ? links : messages;
    }

    int categoryCount(ChatSearchMode.Tab tab) {
        switch (tab) {
            case MEDIA: return media.size();
            case PINS: return pins.size();
            case LINKS: return links.size();
            case ALL: return peopleOrChats.size() + messages.size();
            case MESSAGES:
            default: return messages.size();
        }
    }

    ChatResultSet snapshot(ChatCache cache) {
        return new ChatResultSet(cache, messages, media, pins, links, unresolvedPins, peopleOrChats,
                roomMatchCounts, allSenders, highlightTerms, warningKey, warningArg);
    }
}
